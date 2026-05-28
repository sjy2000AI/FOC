package com.ruoyi.common.security.service;

import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.utils.JwtUtils;
import com.ruoyi.common.core.utils.ServletUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.ip.IpUtils;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.model.LoginUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * token验证处理
 *
 * @author ruoyi
 */
@Component
public class TokenService {
    protected static final long MILLIS_SECOND = 1000;
    protected static final long MILLIS_MINUTE = 60 * MILLIS_SECOND;
    private static final Long MILLIS_MINUTE_TEN = CacheConstants.REFRESH_TIME * MILLIS_MINUTE;
    private static final Long MILLIS_MINUTE_ONE = MILLIS_MINUTE;
    private static final Logger log = LoggerFactory.getLogger(TokenService.class);
    private static final long DEFAULT_TTL = CacheConstants.EXPIRATION;
    /**
     * 外部系统token有效期
     */
    private static final long EXPIRE_TIME_OUTER = 60;
    private static final String ACCESS_TOKEN = CacheConstants.LOGIN_TOKEN_KEY;
    private final RedisService redisService;

    //支付任务池令牌有效期（分钟）
    @Value("${paymentPool.tokenTtl}")
    private long paymentPoolTokenTtl;

    @Autowired
    public TokenService(RedisService redisService) {
        this.redisService = redisService;
    }

    /**
     * 创建令牌
     */
    public Map<String, Object> createToken(LoginUser loginUser) {
        return buildTokenResp(loginUser, DEFAULT_TTL);
    }

    /**
     * 创建令牌
     */
    public Map<String, Object> createPayMangerToken(LoginUser loginUser) {
        return buildTokenResp(loginUser, paymentPoolTokenTtl);
    }

    /**
     * 返回给企业微信小程序的token
     *
     * @param loginUser 登录用户信息
     * @param token     企业微信小程序返回的token
     * @return: java.util.Map<java.lang.String, java.lang.Object>
     * @author: zhanliangliang
     * @time: 2024/8/12 10:50
     */
    public Map<String, Object> createMiniAppToken(LoginUser loginUser, String token) {
        return buildTokenResp(loginUser, token, DEFAULT_TTL);
    }

    /**
     * 提供给外部系统创建token的方法
     *
     * @param clientId     应用id
     * @param clientSecret 应用秘钥
     * @return: java.util.Map<java.lang.String, java.lang.Object>
     * @author: zhanliangliang
     * @time: 2023/12/8 15:17
     */
    public Map<String, Object> createOuterToken(String clientId, String clientSecret) {
        String token = IdUtils.fastUUID();
        LoginUser loginUser = new LoginUser();
        loginUser.setToken(token);
        loginUser.setUserid(-1L);
        loginUser.setUsername(clientId);
        loginUser.setIpaddr(IpUtils.getIpAddr());
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setExpireTime(loginUser.getLoginTime() + EXPIRE_TIME_OUTER * MILLIS_MINUTE);
        redisService.setCacheObject(getTokenKey(token), loginUser, EXPIRE_TIME_OUTER, TimeUnit.MINUTES);
        // Jwt存储信息
        Map<String, Object> claimsMap = new HashMap<>();
        claimsMap.put(SecurityConstants.USER_KEY, token);
        claimsMap.put(SecurityConstants.DETAILS_USER_ID, clientId);
        claimsMap.put(SecurityConstants.DETAILS_USERNAME, clientSecret);

        // 接口返回信息
        Map<String, Object> rspMap = new HashMap<>();
        rspMap.put("access_token", JwtUtils.createToken(claimsMap));
        rspMap.put("expires_in", EXPIRE_TIME_OUTER);
        return rspMap;
    }

    /**
     * 获取用户身份信息
     *
     * @return 用户信息
     */
    public LoginUser getLoginUser() {
        return getLoginUser(ServletUtils.getRequest());
    }

    /**
     * 设置用户身份信息
     */
    public void setLoginUser(LoginUser loginUser) {
        if (StringUtils.isNotNull(loginUser) && StringUtils.isNotEmpty(loginUser.getToken())) {
            refreshToken(loginUser);
        }
    }

    /**
     * 获取用户身份信息
     *
     * @return 用户信息
     */
    public LoginUser getLoginUser(HttpServletRequest request) {
        // 获取请求携带的令牌
        String token = SecurityUtils.getToken(request);
        return getLoginUser(token);
    }

    /**
     * 获取用户身份信息
     *
     * @return 用户信息
     */
    public LoginUser getLoginUser(String token) {
        LoginUser user = null;
        try {
            if (StringUtils.isNotEmpty(token)) {
                String userKey = JwtUtils.getUserKey(token);
                user = redisService.getCacheObject(getTokenKey(userKey));
            }
        } catch (Exception e) {
            log.error("获取用户信息异常'{}'", e.getMessage());
        }

        return user;
    }

    /**
     * 删除用户缓存信息
     */
    public void delLoginUser(String token) {
        if (StringUtils.isNotEmpty(token)) {
            String userKey = JwtUtils.getUserKey(token);
            redisService.deleteObject(getTokenKey(userKey));
        }
    }

    /**
     * 验证令牌有效期，相差不足120分钟，自动刷新缓存
     *
     * @param loginUser 登录信息
     */
    public void verifyToken(LoginUser loginUser) {
        final long expireTime = loginUser.getExpireTime();
        final long remainingTime = expireTime - System.currentTimeMillis();
        final String loginFrom = loginUser.getLoginFrom();
        //财务经理1分钟前刷新token zhouming 2025年3月24日 18:20
        final long refreshThreshold = SecurityConstants.LOGIN_FROM_MANAGER_APP.equals(loginFrom) ? MILLIS_MINUTE_ONE : MILLIS_MINUTE_TEN;
        if (remainingTime <= refreshThreshold) {
            refreshToken(loginUser);
        }
    }

    /**
     * 刷新令牌有效期
     *
     * @param loginUser 登录信息
     */
    public void refreshToken(LoginUser loginUser) {
        long tokenTtl = SecurityConstants.LOGIN_FROM_MANAGER_APP.equals(loginUser.getLoginFrom()) ? paymentPoolTokenTtl : DEFAULT_TTL;
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setExpireTime(loginUser.getLoginTime() + tokenTtl * MILLIS_MINUTE);
        // 根据uuid将loginUser缓存
        String userKey = getTokenKey(loginUser.getToken());
        redisService.setCacheObject(userKey, loginUser, tokenTtl, TimeUnit.MINUTES);
    }

    /**
     * 构建令牌响应公共方法
     */
    private Map<String, Object> buildTokenResp(LoginUser loginUser, long expireTime) {
        return buildTokenResp(loginUser, IdUtils.fastUUID(), expireTime);
    }

    /**
     * 构建令牌响应公共方法
     */
    private Map<String, Object> buildTokenResp(LoginUser loginUser, String token, long expireTime) {
        loginUser.setToken(token);
        loginUser.setUserid(loginUser.getSysUser().getUserId());
        loginUser.setUsername(loginUser.getSysUser().getUserName());
        loginUser.setIpaddr(IpUtils.getIpAddr());
        refreshToken(loginUser);
        // Jwt存储信息
        Map<String, Object> claimsMap = new HashMap<>();
        claimsMap.put(SecurityConstants.USER_KEY, loginUser.getToken());
        claimsMap.put(SecurityConstants.DETAILS_USER_ID, loginUser.getUserid());
        claimsMap.put(SecurityConstants.DETAILS_USERNAME, loginUser.getUsername());

        // 接口返回信息
        Map<String, Object> rspMap = new HashMap<>();
        rspMap.put("access_token", JwtUtils.createToken(claimsMap));
        rspMap.put("expires_in", expireTime);
        rspMap.put("wxUserId", loginUser.getWxUserId());
        return rspMap;
    }

    private String getTokenKey(String token) {
        return ACCESS_TOKEN + token;
    }
}

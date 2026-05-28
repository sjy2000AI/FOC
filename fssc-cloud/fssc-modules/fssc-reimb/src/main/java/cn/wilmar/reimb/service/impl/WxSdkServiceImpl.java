package cn.wilmar.reimb.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.auth.api.RemoteWxTokenService;
import cn.wilmar.reimb.constant.Constants;
import cn.wilmar.reimb.domain.vo.JsSdkConfig;
import cn.wilmar.reimb.domain.vo.WechatTicketBody;
import cn.wilmar.reimb.service.IWxSdkService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Formatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * @author zhouming
 * @version 1.0
 * @description: 移动端扫一扫获取js sdk参数
 * @date 2024年11月27日 17:24
 */
@Slf4j
@Service
public class WxSdkServiceImpl implements IWxSdkService {

    private final RemoteWxTokenService remoteWxTokenService;

    private final RedisService redisService;

    /**
     * 企业的CorpID
     */
    @Value("${wechat.corpId}")
    private String wechatCorpId;

    /**
     * 应用的AgentId
     */
    @Value("${wechat.agentId}")
    private String wechatAgentId;

    /**
     * 企业的获取js sdk ticket接口地址
     */
    @Value("${wechat.ticketUrl}")
    private String wxTicketUrl;

    /**
     * 企业的获取js sdk ticket接口地址
     */
    @Value("${wechat.agentTicketUrl}")
    private String wxAgentTicketUrl;

    @Autowired
    public WxSdkServiceImpl(RemoteWxTokenService remoteWxTokenService, RedisService redisService) {
        this.remoteWxTokenService = remoteWxTokenService;
        this.redisService = redisService;
    }

    /**
     * 获取js sdk参数配置
     * @param url 当前页面url
     * @param ticketType jsapi_ticket类型, 空默认为企业的jsapi_ticket；agent_config 应用的jsapi_ticket
     * @return: cn.wilmar.reimb.domain.vo.JsSdkConfig
     * @author: zhouming
     * @date: 2024年11月27日 17:25
     */
    @Override
    public JsSdkConfig getJsSdkConfig(String url, String ticketType) {
        JsSdkConfig config = new JsSdkConfig();
        config.setCorpId(wechatCorpId);
        config.setAgentId(wechatAgentId);
        try {
            String ticket;
            if(StringUtils.isNotEmpty(ticketType)){
                ticket = getAgentTicketInfo(ticketType);
            }else{
                ticket = getTicketInfo();
            }

            // 随机串
            config.setNonce_str(createNonceStr());
            // 时间戳
            config.setTimestamp(createTimestamp());
            // 参数名必须全部小写，且必须有序
            String str = "jsapi_ticket=" + ticket + "&noncestr=" + config.getNonce_str() +
                    "&timestamp=" + config.getTimestamp() + "&url=" + url;
            MessageDigest crypt = MessageDigest.getInstance("SHA-1");
            crypt.reset();
            crypt.update(str.getBytes(StandardCharsets.UTF_8));
            //签名
            config.setSignature(byteToHex(crypt.digest()));
            return config;
        } catch (Exception e) {
            log.error("WxSdkService getJsSdkConfig异常, {}", e.getMessage());
            throw new ServiceException("获取企业微信js api ticket出现失败!");
        }
    }

    /**
     * 获取js api ticket
     * @return: ticket
     * @author: zhouming
     * @date: 2024/7/24 15:00
     */
    public String getTicketInfo() {
        //先从缓存取token信息，没有再调用企业微信接口
        String cachedTicket = redisService.getCacheObject(Constants.WECHAT_JSAPI_TICKET);
        if (StringUtils.isNotEmpty(cachedTicket)) {
            return cachedTicket;
        }

        Map<String, Object> params = HashMap.newHashMap(1);
        //企业微信接口固定参数，这里可以hard code
        params.put("access_token", getAccessToken());
        String responseBody = HttpUtil.get(this.wxTicketUrl, params);
        WechatTicketBody ticketBody = JSONUtil.toBean(responseBody, WechatTicketBody.class);
        //出错返回码，为0表示成功，非0表示调用失败
        int errorCode = ticketBody.getErrorCode();
        if (errorCode == 0) {
            String ticket = ticketBody.getTicket();
            Long expireIn = ticketBody.getExpireIn();
            //缓存过期时间比企业微信返回的过期时间少5s，避免出现恰巧过期的情况
            redisService.setCacheObject(Constants.WECHAT_JSAPI_TICKET, ticket, expireIn - 5L, TimeUnit.SECONDS);
            return ticket;
        }

        throw new ServiceException(StringUtils.format("获取企业微信js api ticket出现异常，{}", ticketBody.getErrorMsg()));
    }

    /**
     * 获取js api ticket
     * @return: ticket
     * @author: zhouming
     * @date: 2024/7/24 15:00
     */
    public String getAgentTicketInfo(String ticketType) {
        //先从缓存取token信息，没有再调用企业微信接口
        String cachedAgentTicket = redisService.getCacheObject(Constants.WECHAT_JSAPI_AGENT_TICKET);
        if (StringUtils.isNotEmpty(cachedAgentTicket)) {
            return cachedAgentTicket;
        }

        Map<String, Object> params = HashMap.newHashMap(1);
        //企业微信接口固定参数，这里可以hard code
        params.put("access_token", getAccessToken());
        params.put("type", ticketType);
        String responseBody = HttpUtil.get(this.wxAgentTicketUrl, params);
        WechatTicketBody ticketBody = JSONUtil.toBean(responseBody, WechatTicketBody.class);
        //出错返回码，为0表示成功，非0表示调用失败
        int errorCode = ticketBody.getErrorCode();
        if (errorCode == 0) {
            String ticket = ticketBody.getTicket();
            Long expireIn = ticketBody.getExpireIn();
            //缓存过期时间比企业微信返回的过期时间少5s，避免出现恰巧过期的情况
            redisService.setCacheObject(Constants.WECHAT_JSAPI_AGENT_TICKET, ticket, expireIn - 5L, TimeUnit.SECONDS);
            return ticket;
        }

        throw new ServiceException(StringUtils.format("获取企业微信js api ticket出现异常，{}", ticketBody.getErrorMsg()));
    }

    /**
     * 获取wx access token
     * @return: access_token
     * @author: zhouming
     * @date: 2024/7/24 15:00
     */
    public String getAccessToken() {
        //1.获取企业微信access token
        R<String> accessTokenRe = remoteWxTokenService.getAccessToken(SecurityConstants.INNER);
        if(R.FAIL == accessTokenRe.getCode()){
            throw new ServiceException("获取企业微信access token失败，{}" + accessTokenRe.getMsg());
        }

        return accessTokenRe.getData();
    }

    private String byteToHex(final byte[] hash) {
        Formatter formatter = new Formatter();
        for (byte b : hash){
            formatter.format("%02x", b);
        }
        String result = formatter.toString();
        formatter.close();
        return result;
    }

    private String createNonceStr() {
        return UUID.randomUUID().toString();
    }

    private String createTimestamp() {
        return Long.toString(System.currentTimeMillis()/1000);
    }

}

package com.ruoyi.auth.service;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ruoyi.auth.config.properties.IamProperties;
import com.ruoyi.auth.constant.Constants;
import com.ruoyi.auth.form.Code2SessionBody;
import com.ruoyi.auth.form.WechatTokenBody;
import com.ruoyi.auth.form.WechatUserInfoBody;
import com.ruoyi.auth.form.WxLoginBody;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.enums.UserStatus;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.AESUtil;
import com.ruoyi.common.security.utils.iam.BodyDataEncryptUtils;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigInteger;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 移动端登录服务
 * @date 2024/7/23 15:23
 */
@Slf4j
@Service
public class MobileLoginService {

    private final RedisService redisService;
    private final RemoteUserService remoteUserService;
    private final SysRecordLogService recordLogService;

    private final IamProperties iamProperties;
    private final HttpMuleService httpMuleService;
    /**
     * 企业的CorpID
     */
    @Value("${wechat.corpId}")
    private String wechatCorpId;
    /**
     * 企业微信应用的agent id
     */
    @Value("${wechat.app.agentId}")
    private String wechatAgentId;
    /**
     * 企业微信应用的secret id
     */
    @Value("${wechat.app.secretId}")
    private String wechatSecretId;
    /**
     * 企业微信oauth2认证接口
     */
    @Value("${wechat.login.oauth2Url}")
    private String wechatOauth2Url;
    /**
     * 企业微信获取人员信息的接口
     */
    @Value("${wechat.login.userInfoUrl}")
    private String wechatUserInfoUrl;
    /**
     * 企业微信获取access token的接口
     */
    @Value("${wechat.login.accessTokenUrl}")
    private String wechatAccessTokenUrl;
    /**
     * 企业微信小程序 临时登录凭证校验接口
     */
    @Value("${wechat.login.code2SessionUrl}")
    private String code2SessionUrl;


    @Autowired
    public MobileLoginService(RedisService redisService, RemoteUserService remoteUserService, SysRecordLogService recordLogService, IamProperties iamProperties, HttpMuleService httpMuleService) {
        this.redisService = redisService;
        this.remoteUserService = remoteUserService;
        this.recordLogService = recordLogService;
        this.iamProperties = iamProperties;
        this.httpMuleService = httpMuleService;
    }

    /**
     * 构建oauth2链接
     *
     * @param redirectUrl 授权登录后要重定向的地址
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2024/7/24 13:51
     */
    public String wechatAuth(String redirectUrl) {

        /*
         * 参数	            必须	说明
         * appid	            是	    企业的CorpID
         * redirect_uri	    是	    授权后重定向的回调链接地址，请使用urlencode对链接进行处理
         * response_type	    是	    返回类型，此时固定为：code
         * scope	            是	    应用授权作用域。snsapi_base：静默授权，可获取成员的基础信息（UserId）；snsapi_privateinfo：手动授权，可获取成员的详细信息，包含头像、二维码等敏感信息。
         * state	            否	    重定向后会带上state参数，企业可以填写a-zA-Z0-9的参数值，长度不可超过128个字节
         * agentid	        是	    应用agentid，建议填上该参数（对于第三方应用和代开发自建应用，在填写该参数的情况下或者在工作台、聊天工具栏、应用会话内发起oauth2请求的场景中，会触发接口许可的自动激活）。snsapi_privateinfo时必填否则报错；
         * #wechat_redirect	是	    终端使用此参数判断是否需要带上身份信息
         */
        return this.wechatOauth2Url +
                "?appid=" + this.wechatCorpId +
                "&redirect_uri=" + redirectUrl +
                "&response_type=code" +
                "&scope=snsapi_privateinfo" +
                "&agentid=" + this.wechatAgentId +
                "&state=" +
                "#wechat_redirect";
    }

    /**
     * 获取访问用户身份
     *
     * @param accessToken 企业微信access token
     * @param code        通过成员授权获取到的code，最大为512字节。每次成员授权带上的code将不一样，code只能使用一次，5分钟未被使用自动过期。
     * @return: java.lang.String 返回的企业微信用户ID
     * @author: zhanliangliang
     * @time: 2024/7/24 9:12
     */
    public String getUserInfo(String accessToken, String code) {
        Map<String, Object> params = HashMap.newHashMap(2);
        params.put("access_token", accessToken);
        params.put("code", code);
        log.info("获取企业微信人员信息参数access_token={},code={}", accessToken, code);
        String responseBody = HttpUtil.get(this.wechatUserInfoUrl, params);
        log.info("获取企业微信人员信息返回消息{}", responseBody);
        WechatUserInfoBody userInfoBody = JSONUtil.toBean(responseBody, WechatUserInfoBody.class);
        int errorCode = userInfoBody.getErrorCode();
        if (errorCode == 0) {
            return userInfoBody.getUserId();
        }
        throw new ServiceException(StringUtils.format("获取企业微信用户身份失败，{}", userInfoBody.getErrorMsg()));
    }

    /**
     * 获取企业微信access token
     *
     * @return: java.lang.String 返回的access token
     * @author: zhanliangliang
     * @time: 2024/7/24 8:54
     */
    public String getWxAccessToken() {
        //先从缓存取token信息，没有再调用企业微信接口
        String cachedToken = redisService.getCacheObject(Constants.WECHAT_TOKEN_KEY);
        if (StringUtils.isNotEmpty(cachedToken)) {
            return cachedToken;
        }
        Map<String, Object> params = HashMap.newHashMap(2);
        //企业微信token接口固定参数，这里可以hard code
        params.put("corpid", this.wechatCorpId);
        params.put("corpsecret", this.wechatSecretId);
        String responseBody = HttpUtil.get(this.wechatAccessTokenUrl, params);
        WechatTokenBody tokenBody = JSONUtil.toBean(responseBody, WechatTokenBody.class);
        //出错返回码，为0表示成功，非0表示调用失败
        int errorCode = tokenBody.getErrorCode();
        if (errorCode == 0) {
            String accessToken = tokenBody.getAccessToken();
            Long expireIn = tokenBody.getExpireIn();
            //缓存过期时间比企业微信返回的过期时间少5s，避免出现恰巧过期的情况
            redisService.setCacheObject(Constants.WECHAT_TOKEN_KEY, accessToken, expireIn - 5L, TimeUnit.SECONDS);
            return accessToken;
        }
        throw new ServiceException(StringUtils.format("获取企业微信access token出现异常，{}", tokenBody.getErrorMsg()));
    }

    /**
     * 登录操作
     *
     * @param userId 企业微信账号
     * @return: com.ruoyi.system.api.model.LoginUser 登录用户信息
     * @author: zhanliangliang
     * @time: 2024/7/24 15:00
     */
    public LoginUser login(String userId) {
        //根据企业微信账号查询用户信息
        R<LoginUser> userResult = remoteUserService.getUserInfoByWxUserId(userId, SecurityConstants.INNER);
        if (StringUtils.isNull(userResult) || StringUtils.isNull(userResult.getData())) {
            recordLogService.recordLogininfor(userId, com.ruoyi.common.core.constant.Constants.LOGIN_FAIL, "登录用户不存在");
            throw new ServiceException("登录用户：" + userId + " 不存在", HttpStatus.NOT_FOUND);
        }

        if (R.FAIL == userResult.getCode()) {
            throw new ServiceException(userResult.getMsg());
        }

        LoginUser userInfo = userResult.getData();
        SysUser user = userResult.getData().getSysUser();
        if (UserStatus.DELETED.getCode().equals(user.getDelFlag())) {
            recordLogService.recordLogininfor(userId, com.ruoyi.common.core.constant.Constants.LOGIN_FAIL, "对不起，您的账号已被删除");
            throw new ServiceException("对不起，您的账号：" + userId + " 已被删除");
        }
        if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
            recordLogService.recordLogininfor(userId, com.ruoyi.common.core.constant.Constants.LOGIN_FAIL, "用户已停用，请联系管理员");
            throw new ServiceException("对不起，您的账号：" + userId + " 已停用");
        }
        recordLogService.recordLogininfor(userId, com.ruoyi.common.core.constant.Constants.LOGIN_SUCCESS, "登录成功");
        return userInfo;
    }

    /**
     * @param code        登录时获取的 code
     * @param accessToken 调用接口凭证
     * @return Code2SessionBody
     * @author zhanliangliang
     * @time 2024/8/12 10:19
     */
    public Code2SessionBody code2Session(String code, String accessToken) {
        Map<String, Object> params = HashMap.newHashMap(3);
        //调用接口凭证(注意，此处的access_token 是企业微信应用的access_token
        params.put("access_token", accessToken);
        //登录时获取的 code
        params.put("js_code", code);
        //此处固定为authorization_code，这里可以hard code
        params.put("grant_type", "authorization_code");
        String responseBody = HttpUtil.get(this.code2SessionUrl, params);
        Code2SessionBody sessionBody = JSONUtil.toBean(responseBody, Code2SessionBody.class);
        //执行成功
        if (sessionBody.getErrorCode() == 0) {
            if (!this.wechatCorpId.equals(sessionBody.getCorpId())) {
                throw new ServiceException("corpid不正确，访问被拒绝！");
            }
            return sessionBody;
        }
        throw new ServiceException(StringUtils.format("企业微信小程序获取临时登录凭证校验接口出现异常：{}", sessionBody.getErrorMsg()));
    }

    /**
     * 根据用户名密码去IAM进行认证
     *
     * @param loginBody 登录表单
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2025/4/2 16:31
     */
    public boolean iamAuth(WxLoginBody loginBody) throws IOException {
        String account = loginBody.getUsername();
        String encryptedPwd = loginBody.getPassword();
        String password = AESUtil.decrypt(encryptedPwd);
        Map<String, String> map = Map.of("account", account, "password", password);
        String iamToken = getIamToken();
        Map<String, String> headers = Map.of("Authorization", iamToken);
        String encryptBody = BodyDataEncryptUtils.encryptData(JSONUtil.toJsonStr(map), iamProperties.getClientSecret(), "");
        Map<String, String> encryptBodyMap = Map.of("encryptBody", encryptBody);
        String response = HttpRequest.post(iamProperties.getAuthUrl())
                .addHeaders(headers)
                .contentType(ContentType.JSON.getValue())
                .charset(CharsetUtil.CHARSET_UTF_8)
                .body(JSONUtil.toJsonStr(encryptBodyMap))
                .execute()
                .body();
        if (StringUtils.isNotEmpty(response)) {
            JSONObject jsonObj = JSONUtil.parseObj(response);
            return ObjectUtil.equals(Constants.IAM_SUCCESS_CODE, jsonObj.get("code"));
        }
        return false;
    }

    /**
     * IAM token获取（返回的token已经自动了token头，不需要在添加）
     *
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2025/4/7 11:17
     */
    public String getIamToken() throws IOException {
        String iamToken = redisService.getCacheObject(CacheConstants.KEY_IAM_TOKEN);
        if (StringUtils.isNotEmpty(iamToken)) {
            return iamToken;
        }
        String encryptBody = BodyDataEncryptUtils.encryptData("{\"grantType\": \"client_credentials\"}", iamProperties.getClientSecret(), "");
        Map<String, String> encryptBodyMap = Map.of("encryptBody", encryptBody);
        String url = StringUtils.format(iamProperties.getTokenUrl() +
                        "?clientId={}&clientSecret={}",
                iamProperties.getClientId(),
                URLEncoder.encode(iamProperties.getClientSecret()));
        String response =
                HttpRequest.post(url)
                        .contentType(ContentType.JSON.getValue())
                        .charset(CharsetUtil.CHARSET_UTF_8)
                        .body(JSONUtil.toJsonStr(encryptBodyMap))
                        .execute()
                        .body();
        if (StringUtils.isNotEmpty(response)) {
            JSONObject jsonObj = JSONUtil.parseObj(response);
            if (ObjectUtil.notEqual(Constants.IAM_SUCCESS_CODE, jsonObj.get("code"))) {
                throw new ServiceException(StringUtils.format("获取IAM token失败：{}", jsonObj.get("msg")));
            }
            String encryptedData = jsonObj.getStr("data");
            if (null != encryptedData) {
                String decryptedData = BodyDataEncryptUtils.decryptDataNew(encryptedData, iamProperties.getClientSecret(), "");
                JSONObject data = JSONUtil.parseObj(decryptedData);
                String token = data.getStr("token");
                String tokenHead = data.getStr("tokenHead");
                BigInteger expiresIn = data.getBigInteger("expiresIn");
                iamToken = tokenHead + token;
                //缓存token并返回
                redisService.setCacheObject(CacheConstants.KEY_IAM_TOKEN, iamToken, expiresIn.longValue() - 5L, TimeUnit.SECONDS);
                return iamToken;
            }
        }
        throw new ServiceException("获取IAM token失败!");
    }
}

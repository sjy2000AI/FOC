package cn.wilmar.work.util;


import com.ruoyi.common.core.constant.SsoConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.redis.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

import static com.ruoyi.common.core.utils.http.HttpUtil.doPost;

/**
 * TODO SSO单点登录工具类
 * @author KongJie
 */
@Component
public class SsoUtil {

    private static RedisService redisService;

    @Autowired
    ApplicationContext applicationContext;
    @PostConstruct
    public void init() {
        SsoUtil.redisService = applicationContext.getBean(RedisService.class);
    }


    /**
     * TODO 票易通单点登录工具类 获取登录token并拼接SSO跳转的URL地址
     * @return 单次sso跳转的url
     * @author KongJie
     */
    public static String getSSOUrl(String adAccount) throws Exception{

        //票易通分配给益海嘉里的 注册应用时颁发的ID和密钥
        String clientId = redisService.getCacheObject(SsoConstants.XFORCE_SSO_CLIENT_ID);
        if (StringUtils.isEmpty(clientId)){
            clientId = "tg_wilmar_sit";
        }
        String clientSecret = redisService.getCacheObject(SsoConstants.XFORCE_SSO_CLIENT_SECRET);
        if(StringUtils.isEmpty(clientSecret)){
            clientSecret = "5fAys268Gq";
        }
        //整合post请求的参数
        Map<String, String> param = new HashMap<String, String>();
        param.put("clientId", clientId);
        param.put("clientSecret", clientSecret);
        param.put("username", adAccount);
        //获取token的接口URL
        String tokenUrl = redisService.getCacheObject(SsoConstants.XFORCE_SSO_TOKEN_URL);
        if (StringUtils.isEmpty(tokenUrl)){
            tokenUrl = "http://paas-s.xforceplus.com/oidc/user-token";
        }

        Map<String, Object> resultMap = doPost(tokenUrl, null, param, null);

//        logger.infoT("===票易通单点登录 获取token返回参数：" + resData);
        StringBuffer buffer = new StringBuffer();
        if(null != resultMap){
            String code = String.valueOf((resultMap.get("code")));//返回代码 1-成功  其他代表失败
            String message = String.valueOf(resultMap.get("message"));
            String token = String.valueOf(resultMap.get("accessToken"));//code为1时返回，生成的token
            if("1".equals(code)){
                //调整到票易通登录界面
                String ssoUrl = redisService.getCacheObject(SsoConstants.XFORCE_SSO_URL);
                if (StringUtils.isEmpty(ssoUrl)){
                    ssoUrl = "https://fsscscpuat-web.wilmar.cn/api/sso/login";
                }
                buffer.append(ssoUrl).append("?access_token=").append(token);
            }else{//其他情况跳转到票易通的失败页面
                String sso500Url = redisService.getCacheObject(SsoConstants.XFORCE_SSO_URL_500);
                if (StringUtils.isEmpty(sso500Url)){
                    sso500Url = "https://oa.wilmar.cn";
                }
                buffer.append(sso500Url);
            }
        }
        return buffer.toString();
    }


    public static void main(String[] args) {
        try {
//            String ssoUrl = getSSOUrl("zhanliangliang");
//            System.out.println("ssoUrl = " + ssoUrl);
            String res = redisService.getCacheObject(SsoConstants.XFORCE_SSO_CLIENT_ID);
            System.out.println(res);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}


package cn.wilmar.train.util;

import com.alibaba.nacos.common.codec.Base64;
import com.ruoyi.common.core.constant.SsoConstants;
import com.ruoyi.common.redis.service.RedisService;
import org.apache.commons.codec.digest.HmacAlgorithms;
import org.apache.commons.codec.digest.HmacUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.*;

/**
 * TODO 高顿单点登录工具类
 * @author KongJie
 */
@Component
public class GaodunSsoUtil {

    @Autowired
    ApplicationContext applicationContext;

    private static String GAODUN_SSO_URL;
    @Value("${gaodun.sso.url}")
    public void setGaodunSsoUrl(String url){
        GAODUN_SSO_URL=url;
    }

    private static String GAODUN_APPKEY;
    @Value("${gaodun.sso.appkey}")
    public void setGaodunAppkey(String appkey){
        GAODUN_APPKEY=appkey;
    }

    private static String GAODUN_APPID;
    @Value("${gaodun.sso.appid}")
    public void setGaodunAppid(String appid){
        GAODUN_APPID=appid;
    }

    @PostConstruct
    public void init() {
    }


    public static String getGaodunSsoUrl(String username) throws Exception{

        //获得当前的时间戳（毫秒级）
        long timestamp = Calendar.getInstance().getTimeInMillis();
        //获得sign
        Map map = new HashMap();
        map.put("appid", GAODUN_APPID);
        map.put("auth", username);
        map.put("timestamp", String.valueOf(timestamp));
        String outSignData = getSignData(map);
        byte[] hmac = new HmacUtils(HmacAlgorithms.HMAC_SHA_1, GAODUN_APPKEY).hmac(outSignData);
        String sign = new String(Base64.encodeBase64(hmac));
        //拼接param，发get请求
        String param = "appid="+ GAODUN_APPID +"&sign="+sign+"&auth="+username+"&timestamp="+timestamp;
        return GAODUN_SSO_URL+"?"+param;
    }

    public static String getSignData(Map<String, String> params) {
        StringBuilder content = new StringBuilder();
        // key自然排序
        List<String> keys = new ArrayList<>(params.keySet());
        Collections.sort(keys);
        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            if ("sign".equals(key)) {
                continue;
            }
            String value = params.get(key);
            if (value != null) {
                content.append(i == 0 ? "" : "&").append(key).append("=").append(value);
            } else {
                content.append(i == 0 ? "" : "&").append(key).append("=");
            }
        }
        return content.toString();
    }

}

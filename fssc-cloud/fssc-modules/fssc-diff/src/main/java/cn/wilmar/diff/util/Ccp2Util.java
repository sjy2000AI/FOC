package cn.wilmar.diff.util;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import cn.wilmar.diff.constant.KmisConstant;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.redis.service.RedisService;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.Base64Utils;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description: ccp2处理类
 * @Author: xinpu
 * @Date: 2024-03-28 18:51
 * @Version: v1.0
 **/
@Component
@Slf4j
public class Ccp2Util {
    @Setter
    private static RedisService redisService;

    @Autowired
    public void init(RedisService rs) {
        synchronized (Ccp2Util.class) {
            if (redisService == null) {
                setRedisService(rs);
            }
        }
    }

    private Ccp2Util() {

    }

    /**
     * @Description 同步数据到CCP2
     * @param serviceName 服务名
     * @param header 表头
     * @param jsonBody 报文
     * @return void
     * @Author xinpu
     * @Date 2024-03-29 9:58
     */
    public static void callCcp2Service(String serviceName, Map<String, String> header, String jsonBody) {
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + serviceName);
        // 发起调用
        HttpRequest.post(url)
                .addHeaders(header)
                .contentType(ContentType.JSON.getValue())
                .charset(CharsetUtil.CHARSET_UTF_8)
                .body(jsonBody)
                .execute()
                .body();
    }

    /**
     * @Description 获取CCP接口服务认证表头
     * @return java.util.Map<java.lang.String, java.lang.String>
     * @Author xinpu
     * @Date 2024-03-29 9:59
     */
    public static Map<String, String> getBasicAuthHeader() {
        String username = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + KmisConstant.CCP2_SERVICE_UID);
        String password = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + KmisConstant.CCP2_SERVICE_PWD);
        String credentials = username + ":" + password;
        String encodedCredentials = Base64Utils.encodeToString(credentials.getBytes());
        Map<String, String> header = new HashMap<>();
        // 设置头部信息
        header.put("Authorization", "Basic " + encodedCredentials);

        return header;
    }

}
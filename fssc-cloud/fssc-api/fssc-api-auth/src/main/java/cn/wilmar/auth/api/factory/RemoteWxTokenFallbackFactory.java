package cn.wilmar.auth.api.factory;

import cn.wilmar.auth.api.RemoteWxTokenService;
import com.ruoyi.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 认证授权服务降级处理
 * 
 * @author ruoyi
 */
@Slf4j
@Component
public class RemoteWxTokenFallbackFactory implements FallbackFactory<RemoteWxTokenService> {

    @Override
    public RemoteWxTokenService create(Throwable cause) {
       return new RemoteWxTokenService() {
            @Override
            public R<String> getAccessToken(String source) {
                return R.fail("获取企业微信AccessToken失败：{}" + cause.getMessage());
            }
        };
    }
}

package cn.wilmar.auth.api;


import cn.wilmar.auth.api.factory.RemoteWxTokenFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 认证授权服务
 * 
 * @author ruoyi
 */
@FeignClient(contextId = "remoteWxTokenService", value = ServiceNameConstants.AUTH_SERVICE, fallbackFactory = RemoteWxTokenFallbackFactory.class)
public interface RemoteWxTokenService
{

    /**
     * 获取企业微信AccessToken
     * @return wxAccessToken
     */
    @GetMapping("/wx/accessToken")
    R<String> getAccessToken(@RequestHeader(SecurityConstants.FROM_SOURCE) String source);

}

package cn.wilmar.diff.api;

import cn.wilmar.diff.api.domain.vo.SpreadVo;
import cn.wilmar.diff.api.factory.RemoteSpreadFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * @Description: 价差流程外部服务
 * @Author: xinpu
 * @Date: 2024-03-02 15:24
 * @Version: v1.0
 **/
@FeignClient(contextId = "remoteSpreadService", value = ServiceNameConstants.DIFF_SERVICE, fallbackFactory = RemoteSpreadFallbackFactory.class)
public interface RemoteSpreadService {
    /**
     * @param data   价差流程数据
     * @param source 请求源
     * @return com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @Description 生成价差流程单据
     * @Author xinpu
     * @Date 2024-03-02 15:29
     */
    @PostMapping("/spread/form")
    R<Boolean> createForm(@RequestBody SpreadVo data, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}

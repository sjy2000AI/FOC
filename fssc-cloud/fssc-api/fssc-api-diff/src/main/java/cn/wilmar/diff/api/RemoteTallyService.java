package cn.wilmar.diff.api;

import cn.wilmar.diff.api.domain.vo.TallyVo;
import cn.wilmar.diff.api.factory.RemoteTallyFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * @Description: 对账和差异处理表头外部服务
 * @Author: xinpu
 * @Date: 2023-12-27 09:56
 * @Version: v1.0
 **/
@FeignClient(contextId = "remoteTallyService", value = ServiceNameConstants.DIFF_SERVICE, fallbackFactory = RemoteTallyFallbackFactory.class)
public interface RemoteTallyService {
    /**
     * @param data   未理货流程数据
     * @param source 请求来源
     * @return com.ruoyi.common.core.domain.R<java.lang.Boolean>
     * @Description 创建未理货流程表单
     * @Author xinpu
     * @Date 2024-01-22 9:44
     */
    @PostMapping("/tally/form")
    R<Boolean> createForm(@RequestBody TallyVo data, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

}

package cn.wilmar.acrc.api;

import cn.wilmar.acrc.api.factory.RemoteAcrcFlowEventFallbackFactory;
import cn.wilmar.flowable.api.domain.FlowEvent;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.api
 * @InterfaceName: RemoteAcrcFlowEventService
 * @Description: 对账模块流程事件远程服务类
 * @Author: yangmingrui
 * @CreateAt: 2024-11-11 21:05
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-11-11 21:05
 * @Comments: 提供对账模块流程事件远程服务处理方法
 * @version: V1.0
 */
@FeignClient(contextId = "remoteAcrcFlowEventService", value = ServiceNameConstants.ACRC_SERVICE, fallbackFactory = RemoteAcrcFlowEventFallbackFactory.class)
public interface RemoteAcrcFlowEventService {

    @ApiOperation(value = "对账模块流程事件校验", notes = "流程相关事件校验方法", httpMethod = "POST")
    @PostMapping("/acrcFlowEvent/verify")
    R<String> verifyFlowEvent(@RequestBody FlowEvent flowEvent, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

}

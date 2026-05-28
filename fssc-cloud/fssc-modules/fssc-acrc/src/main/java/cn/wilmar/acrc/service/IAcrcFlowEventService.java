package cn.wilmar.acrc.service;

import cn.wilmar.flowable.api.domain.FlowEvent;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IAcrcFlowEventService
 * @Description: 对账模块流程事件处理服务
 * @Author: yangmingrui
 * @CreateAt: 2024-11-08 15:52
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-11-08 15:52
 * @Comments: 提供对账模块关于流程事件的处理方法
 * @version: V1.0
 */
public interface IAcrcFlowEventService {

    /**
     * @MethodName: verifyFlowEvent
     * @Description: 流程事件校验
     * @Author: yangmingrui
     * @Date: 2024/11/8 16:14
     * @param: flowEvent 流程事件对象
     * @return: java.lang.String
     */
    String verifyFlowEvent(FlowEvent flowEvent);
}



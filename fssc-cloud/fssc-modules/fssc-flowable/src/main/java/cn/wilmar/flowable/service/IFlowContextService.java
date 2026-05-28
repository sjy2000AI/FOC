package cn.wilmar.flowable.service;

import cn.wilmar.flowable.domain.FlowContext;
import cn.wilmar.flowable.domain.FormContext;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author zhouming
* @description 针对表【flow_context(流程上下文)】的数据库操作Service
* @date 2024-07-16 17:37:29
*/
public interface IFlowContextService extends IService<FlowContext> {

    /**
     * @param instanceId 流程实例ID
     * @return 流程上下文数据
     * @MethodName selectInstanceById
     * @description 根据流程实例ID查询流程上下文数据
     * @author zhoum
     * @date 2024年7月16日 17:52
     */
    FormContext selectInstanceById(String instanceId);

    boolean saveFlowContext(FormContext formContext);

}

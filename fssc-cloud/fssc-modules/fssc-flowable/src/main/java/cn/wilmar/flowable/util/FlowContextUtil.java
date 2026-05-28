package cn.wilmar.flowable.util;

import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.domain.FormContext;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.service.IFlowContextService;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;

/**
 * @description 流程上下文相关操作
 * @author zhouming
 * @date 2024年7月19日 14:11
 **/
public class FlowContextUtil {

    public static FormContext getFormContext(FlowServiceFactory flowServiceFactory,
                                               FlowInstance flowInstance) {
        String flowInstanceId = flowInstance.getFlowInstanceId();
        IFlowContextService flowCtxService = flowServiceFactory.getFlowCtxService();
        FormContext formContext = flowCtxService.selectInstanceById(flowInstanceId);
        if(formContext == null){
            formContext = new FormContext();
        }

        Integer pushFocTimes = formContext.getPushFocTimes();
        if(pushFocTimes == null){
            pushFocTimes = flowInstance.getSubmitRound();
        }

        formContext.setPushFocTimes(pushFocTimes);
        formContext.setFlowInstanceId(flowInstanceId);
        formContext.setBusinessId(flowInstance.getBusinessId());
        return formContext;
    }

    /**
     * @description 例：创建人 → FOC → 审批完成
     *           创建流程超时, 接收OA FOC通知时只有流程号, 此时还流程实例表还没有数据；根据流程号将节点设置到共享
     * @param flowServiceFactory 封装的多个服务接口
     * @param flowInstanceId OA的流程号
     * @author zhouming
     * @date 2024年9月28日 10:32
     */
    public static void setFormCtxToFsscByPid(FlowServiceFactory flowServiceFactory, String flowInstanceId) {
        if(StringUtils.isEmpty(flowInstanceId)){
            return;
        }

        IFlowContextService flowCtxService = flowServiceFactory.getFlowCtxService();
        FormContext formContext = flowCtxService.selectInstanceById(flowInstanceId);
        if(formContext == null){
            formContext = new FormContext();
        }

        formContext.setFlowInstanceId(flowInstanceId);
        formContext.setTaskNodeType(ProcessConstants.NodeType.ACCOUNT_TASK.getState());
        boolean saveFlowContext = flowCtxService.saveFlowContext(formContext);
        if (!saveFlowContext) {
            throw new ServiceException(MsgPoolCode.E_SAVE_FLOW_CONTEXT.getMsg());
        }
    }

}

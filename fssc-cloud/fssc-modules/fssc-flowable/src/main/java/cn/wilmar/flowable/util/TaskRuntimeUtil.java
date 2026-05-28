package cn.wilmar.flowable.util;

import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.flowable.common.constant.OAConstants;
import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.domain.FlowTaskInstance;
import cn.wilmar.flowable.domain.oa.SubmitFlowRequest;
import cn.wilmar.flowable.domain.oa.WorkflowMainTableInfo;
import cn.wilmar.flowable.domain.oa.WorkflowTableField;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.service.IFlowFormDataService;
import cn.wilmar.flowable.service.IOaService;
import cn.wilmar.flowable.service.ITaskHistoryService;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhoum
 * @description 任务相关工具类
 * @date 2024年5月21日 20:36
 */
@Slf4j
public class TaskRuntimeUtil {

    public static String completeTask(FlowServiceFactory flowServiceFactory, FlowInstance flowInstance, FlowTaskVo taskVo) {
        ITaskHistoryService taskHisService = flowServiceFactory.getTaskHistoryService();
        //1、更新task表记录
        final FlowTaskInstance taskInstance = FlowUtils.builderTaskVo2Dao(flowServiceFactory, taskVo);
        taskInstance.setApproveResult(ProcessConstants.AppResult.Y.getState());
        taskInstance.setSubmitRound(flowInstance.getSubmitRound());
        final boolean addedTaskRes = taskHisService.saveOrUpdate(taskInstance);
        if (!addedTaskRes) {
            throw new ServiceException(MsgPoolCode.E_TASK_SAVE.getMsg());
        }

        IOaService oaService = flowServiceFactory.getOaService();
        Long userId = oaService.getUserInfo(taskVo.getCompletedBy());
        //2、调用OA提交接口, 返回失败回滚
        String operateType = OAConstants.WORKFLOW_TYPE_SUBMIT;
        //提交失败再查询一次OA当前节点接口, 如果节点不一致认为OA已成功流转下一节点
        return submitWorkFlow(flowServiceFactory, userId, operateType, flowInstance);
    }

    /**
     * @param flowServiceFactory 请求参数
     * @param flowInstance       请求参数
     * @param taskVoList         请求参数
     * @param isRecursive        请求参数
     * @throws ServiceException 处理失败、接口调用失败抛出异常
     * @description 批量结束流程, 会签节点循环调用OA接口; 非会签取第一条记录
     */
    public static void completeTaskBatch(FlowServiceFactory flowServiceFactory,
                                         FlowInstance flowInstance,
                                         List<FlowTaskVo> taskVoList,
                                         boolean isRecursive) {
        ITaskHistoryService taskHisService = flowServiceFactory.getTaskHistoryService();
        //1、更新task表记录
        List<FlowTaskInstance> taskInstList = new ArrayList<>();
        for (FlowTaskVo taskVo : taskVoList) {
            FlowTaskInstance taskInstance = FlowUtils.builderTaskVo2Dao(flowServiceFactory, taskVo);
            taskInstance.setSubmitRound(flowInstance.getSubmitRound());
            taskInstance.setApproveResult(ProcessConstants.AppResult.Y.getState());
            taskInstList.add(taskInstance);
        }

        boolean addedTaskRes = taskHisService.saveOrUpdateBatch(taskInstList);
        if (!addedTaskRes) {
            throw new ServiceException(MsgPoolCode.E_TASK_SAVE.getMsg());
        }

        IOaService oaService = flowServiceFactory.getOaService();
        //2、调用OA提交接口, 返回失败回滚
        String operateType = OAConstants.WORKFLOW_TYPE_SUBMIT;
        //会签多次调用提交接口
        if (isRecursive) {
            for (FlowTaskVo taskVo : taskVoList) {
                Long userId = oaService.getUserInfo(taskVo.getCreatedBy());
                submitWorkFlow(flowServiceFactory, userId, operateType, flowInstance);
            }
        } else {
            //提交失败再查询一次OA当前节点接口, 如果节点不一致认为OA已成功流转下一节点
            Long userId = oaService.getUserInfo(taskVoList.getFirst().getCreatedBy());
            submitWorkFlow(flowServiceFactory, userId, operateType, flowInstance);
        }
    }

    public static String submitWorkFlow(FlowServiceFactory flowServiceFactory,
                                        Long operator,
                                        String operateType,
                                        FlowInstance flowInstance) {
        //获取单据信息
        String businessId = flowInstance.getBusinessId();
        IFlowFormDataService flowFormDataService = flowServiceFactory.getFlowFormDataService();
        FlowFormData flowFormData = flowFormDataService.getMasterDataByBid(businessId);
        if (flowFormData == null) {
            log.error("流程表单的公共数据和流程参数为空，单据号{}", businessId);
        }

        //OA单据字段赋值
        List<WorkflowTableField> oaFieldList = FormConverter.getFlowOaField(flowFormData);
        WorkflowMainTableInfo.RequestRecord requestRecord = new WorkflowMainTableInfo.RequestRecord();
        requestRecord.setWorkflowRequestTableFields(oaFieldList);
        WorkflowMainTableInfo mainTableInfo = new WorkflowMainTableInfo();
        mainTableInfo.setRequestRecords(List.of(requestRecord));
        //2、调用OA提交接口, 返回失败回滚
        SubmitFlowRequest submitFlow = new SubmitFlowRequest();
        submitFlow.setUserId(operator);
        submitFlow.setType(operateType);
        submitFlow.setRequestId(flowInstance.getFlowInstanceId());
        submitFlow.setWorkflowBaseInfo(flowInstance.getFlowDefId());
        submitFlow.getWorkflowRequestInfo().setWorkflowMainTableInfo(mainTableInfo);
        //提交流程
        IOaService oaService = flowServiceFactory.getOaService();
        final String submitFlowRes = oaService.submitWorkFlow(submitFlow);
        if (!OAConstants.WORKFLOW_SUBMIT_SUCCESS.equals(submitFlowRes)) {
            throw new ServiceException(MsgPoolCode.E_SUBMIT_FLOW.getMsg());
        }

        return submitFlowRes;
    }

}

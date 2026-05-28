package cn.wilmar.flowable.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqWorkflowCompleteConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.flowable.api.domain.vo.FlowPreviewVo;
import cn.wilmar.flowable.api.domain.vo.FlowStartVo;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.rabbitmq.WorkflowCompleteProducer;
import cn.wilmar.flowable.service.IFlowInstanceService;
import cn.wilmar.flowable.util.FlowUtils;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.log.enums.InterfaceType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>工作流流程实例管理<p>
 *
 * @author zhoum
 * @date 2021-04-03
 */
@Slf4j
@Api(tags = "工作流流程实例管理")
@RestController
@RequestMapping("/instance")
public class FlowInstanceController extends BaseController {

    private final IFlowInstanceService flowInstanceService;

    private final FlowServiceFactory flowServiceFactory;

    private final WorkflowCompleteProducer workflowCompleteProducer;

    @Autowired
    public FlowInstanceController(IFlowInstanceService flowInstanceService, FlowServiceFactory flowServiceFactory, WorkflowCompleteProducer workflowCompleteProducer) {
        this.flowInstanceService = flowInstanceService;
        this.flowServiceFactory = flowServiceFactory;
        this.workflowCompleteProducer = workflowCompleteProducer;
    }

    @ApiOperation(value = "根据单据号获取流程实例")
    @GetMapping(value = "/{businessId}")
    public R<FlowInstance> getInfo(@PathVariable("businessId") String businessId) {
        //1、查询流程实例信息
        FlowInstance flowInstance = flowInstanceService.selectInstanceByBid(businessId);
        if (flowInstance == null) {
            throw new ServiceException(MsgPoolCode.E_PROC_DATA_NULL.getMsg());
        }

        //2、获取当前节点信息, 无则空
        String flowInstanceId = flowInstance.getFlowInstanceId();
        flowInstance.setCurrentNode(FlowUtils.getCurrentNode(flowServiceFactory, flowInstanceId));
        return R.ok(flowInstance);
    }

    @Log(title = "启动流程实例", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "启动流程实例")
    @PostMapping("/start")
    public R<String> startProc(@RequestBody @Validated FlowStartVo flowStartVo) {
        return R.ok(flowInstanceService.startProc(flowStartVo));
    }

    @Log(title = "启动流程实例", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "启动流程实例")
    @PostMapping("/startProcWithFormData")
    public R<String> startProcWithFormData(@RequestBody @Validated FlowStartVo flowStartVo) {
        return R.ok(flowInstanceService.startProcWithFormData(flowStartVo));
    }

    @Log(title = "提交流程", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "根据流程号提交流程")
    @GetMapping("/{flowInstanceId}/submit")
    public R<String> submitProcById(@PathVariable("flowInstanceId") String flowInstanceId) {
        flowInstanceService.submitProcById(flowInstanceId);
        return R.ok();
    }

    @ApiOperation(value = "审批链预览")
    @PostMapping(value = "/{flowInstanceId}/preview")
    public R<List<FlowPreviewVo>> preview(@ApiParam(value = "流程实例ID", required = true) @PathVariable("flowInstanceId") String flowInstanceId) {
        return R.ok(flowInstanceService.previewWorkflow(flowInstanceId));
    }

    @Log(title = "作废流程", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "根据流程号作废流程")
    @GetMapping("/{flowInstanceId}/cancel")
    public R<String> cancelProcess(@PathVariable("flowInstanceId") String flowInstanceId) {
        FlowTaskVo taskVo = new FlowTaskVo();
        taskVo.setFlowInstanceId(flowInstanceId);
        flowInstanceService.cancelWorkflow(taskVo);
        return R.ok();
    }

    @Log(title = "根据流程号作废流程", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "根据流程号作废流程")
    @PostMapping("/cancelProcessByTask")
    public R<String> cancelProcessByTask(@RequestBody FlowTaskVo taskVo) {
        flowInstanceService.cancelWorkflow(taskVo);
        return R.ok();
    }

    @ApiOperation(value = "根据单据号获取流程状态")
    @GetMapping("/{businessId}/state")
    public R<String> getProcState(@PathVariable("businessId") String businessId) {
        return R.ok(flowInstanceService.getStatus(businessId));
    }

    @ApiOperation(value = "根据单据号获取流程实例")
    @GetMapping("/list/{businessIds}")
    public R<List<FlowInstance>> getProcInstByBids(@PathVariable("businessIds") String[] businessIds) {
        return R.ok(flowInstanceService.getProcInstByBIds(businessIds));
    }

    @ExiLog(title = "OA审批结果回传接口", type = InterfaceType.OA_WORKFLOW)
    @ApiOperation(value = "OA审批结果回传接口")
    @PostMapping("/completeWorkflow")
    public R<String> approvalResult(@RequestBody FlowTaskResult taskResult) {
        RabbitmqMessageEntity<FlowTaskResult> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceDescription("流程结束");
        messageEntity.setData(taskResult);
        messageEntity.setRoutingKey(RabbitmqWorkflowCompleteConfig.ROUTING_KEY);
        workflowCompleteProducer.sendMessage(messageEntity);
        return R.ok();
    }

    @ApiOperation(value = "根据流程ID获取流程实例")
    @GetMapping("/instById/{flowInstanceId}")
    public R<FlowInstance> getInstanceByFlowId(@ApiParam(value = "流程实例ID", required = true)
                                               @PathVariable("flowInstanceId") String flowInstanceId){
        return R.ok(flowInstanceService.getInstanceByFlowId(flowInstanceId));
    }

}

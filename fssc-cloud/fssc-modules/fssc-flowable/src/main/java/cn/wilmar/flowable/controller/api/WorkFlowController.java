package cn.wilmar.flowable.controller.api;

import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.flowable.common.constant.WorkFlowAPIConstants;
import cn.wilmar.flowable.domain.FlowCfgNodeInfo;
import cn.wilmar.flowable.domain.itportal.FlowInstanceDto;
import cn.wilmar.flowable.domain.itportal.FlowInstanceVo;
import cn.wilmar.flowable.domain.itportal.TaskInstanceVo;
import cn.wilmar.flowable.service.FlowCfgNodeInfoService;
import cn.wilmar.flowable.service.IFlowInstanceService;
import cn.wilmar.flowable.service.IFlowTaskService;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 对外提供流程相关的服务
 * @date 2026/1/30 13:05
 */
@Api(tags = "提供给IT Portal待办中心的流程相关的服务")
@RestController
@RequestMapping("/todo-center")
public class WorkFlowController extends BaseController {

    private final IFlowTaskService flowTaskService;

    private final IFlowInstanceService flowInstanceService;

    private final FlowCfgNodeInfoService flowCfgNodeInfoService;

    private final RemoteUserService userService;

    public WorkFlowController(IFlowTaskService flowTaskService, IFlowInstanceService flowInstanceService, FlowCfgNodeInfoService flowCfgNodeInfoService, RemoteUserService userService) {
        this.flowTaskService = flowTaskService;
        this.flowInstanceService = flowInstanceService;
        this.flowCfgNodeInfoService = flowCfgNodeInfoService;
        this.userService = userService;
    }

    @ExiLog(title = "获取流程实例信息，ITPortal的待办中心需求", type = InterfaceType.ITPORTAL_SERVICE)
    @ApiOperation(value = "获取流程实例信息，ITPortal的待办中心需求")
    @PostMapping("/flowInstance")
    public R<List<FlowInstanceDto>> getFlowInstanceDto(@RequestBody FlowInstanceVo flowInstanceVo) {
        //由于接口定义的0是第一页，所以需要+1
        PageHelper.startPage(flowInstanceVo.getPageNo() + 1, flowInstanceVo.getPageSize());
        return R.ok(flowInstanceService.getFlowInstanceInfo(flowInstanceVo));
    }

    @ExiLog(title = "ITPortal的待办中心审批or拒绝", type = InterfaceType.ITPORTAL_SERVICE)
    @ApiOperation(value = "ITPortal的待办中心审批or拒绝")
    @PostMapping("/executeTask")
    public R<String> executeTask(@Valid @RequestBody TaskInstanceVo taskInstanceVo) {
        FlowTaskVo flowTaskVo = new FlowTaskVo();
        flowTaskVo.setTaskId(taskInstanceVo.getItemId());
        flowTaskVo.setFlowInstanceId(taskInstanceVo.getFlowInstanceId());
        flowTaskVo.setAction(ProcessConstants.Action.SUBMIT.getState());
        flowTaskVo.setApproveComments(taskInstanceVo.getOpinion());
        flowTaskVo.setCreatedBy(taskInstanceVo.getApprover());
        flowTaskVo.setCompletedBy(taskInstanceVo.getApprover());
        if (StringUtils.isNotEmpty(taskInstanceVo.getApprover())) {
            R<SysUser> completeUser = userService.getUserByAd(taskInstanceVo.getApprover(), SecurityConstants.INNER);
            if (null != completeUser && null != completeUser.getData()) {
                flowTaskVo.setCompletedByTxt(completeUser.getData().getNickName());
            }
        }
        flowTaskVo.setTaskNodeId(taskInstanceVo.getNodeId());
        FlowCfgNodeInfo nodeInfo = flowCfgNodeInfoService.getNodeInfoByNodeId(taskInstanceVo.getNodeId());
        if (nodeInfo != null) {
            flowTaskVo.setTaskNodeName(nodeInfo.getTaskNodeName());
        }
        //ITPORTAL 待办中心
        flowTaskVo.setApproveFrom(WorkFlowAPIConstants.APPROVE_FROM);
        String result = "";
        try {
            if (StringUtils.equals(WorkFlowAPIConstants.ACTION_AGREE, taskInstanceVo.getAction())) {
                flowTaskVo.setApproveResult(ProcessConstants.AppResult.Y.getState());
                result = flowTaskService.complete(flowTaskVo);
            } else if (StringUtils.equals(WorkFlowAPIConstants.ACTION_REJECT, taskInstanceVo.getAction())) {
                flowTaskVo.setApproveResult(ProcessConstants.AppResult.N.getState());
                result = flowTaskService.taskReject(flowTaskVo);
            }
        } catch (Exception e) {
            return R.fail("操作失败：" + e.getMessage());
        }
        return R.ok(result);
    }

}

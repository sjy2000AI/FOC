package cn.wilmar.flowable.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqNotifyFocConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.FocResultRequest;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.common.constant.RedisPrefixConstants;
import cn.wilmar.flowable.domain.dto.FlowFinishDto;
import cn.wilmar.flowable.domain.dto.MasterData;
import cn.wilmar.flowable.domain.fssc2.*;
import cn.wilmar.flowable.domain.vo.*;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.rabbitmq.NotifyFocProducer;
import cn.wilmar.flowable.service.IFlowInstanceService;
import cn.wilmar.flowable.service.IFlowTaskService;
import cn.wilmar.flowable.service.IFssc2Service;
import cn.wilmar.flowable.util.FlowContextUtil;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.domain.SysDictData;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * <p>工作流任务管理<p>
 *
 * @author Tony
 * @date 2021-04-03
 */
@Slf4j
@Api(tags = "工作流任务管理")
@RestController
@RequestMapping("/task")
public class FlowTaskController extends BaseController {

    private final FlowServiceFactory flowServiceFactory;

    private final IFlowInstanceService flowInstService;

    private final IFlowTaskService flowTaskService;

    private final NotifyFocProducer notifyFocProducer;

    private final RedisService redisService;

    private final IFssc2Service fssc2Service;

    @Autowired
    public FlowTaskController(FlowServiceFactory flowServiceFactory,
                              IFlowInstanceService flowInstService,
                              IFlowTaskService flowTaskService,
                              NotifyFocProducer notifyFocProducer,
                              RedisService redisService,
                              IFssc2Service fssc2Service) {
        this.flowServiceFactory = flowServiceFactory;
        this.flowInstService = flowInstService;
        this.flowTaskService = flowTaskService;
        this.notifyFocProducer = notifyFocProducer;
        this.redisService = redisService;
        this.fssc2Service = fssc2Service;
    }

    @ApiOperation(value = "获取待办列表", httpMethod = "POST")
    @PostMapping(value = "/todoList")
    public TableDataInfo<FlowTodoVo> todoList(@RequestParam(value = "pageNum", required = true) @NotNull String pageNum,
                                              @RequestParam(value = "pageSize", required = true) @NotNull String pageSize,
                                              @RequestBody @Validated FlowQueryVo queryVo) {
        queryVo.setPageNum(Convert.toInt(pageNum, 1));
        queryVo.setPageSize(Convert.toInt(pageSize, 10));
        return flowTaskService.todoList(queryVo);
    }

    @PostMapping(value = "/notifyFocApprove")
    public AjaxResult test(@RequestBody @Validated FlowTaskResult taskResult) {
        return flowTaskService.notifyFocApprove(taskResult);
    }

    @ApiOperation(value = "获取移动端待办列表", httpMethod = "POST")
    @Log(title = "移动端待办查询", businessType = BusinessType.OTHER)
    @PostMapping(value = "/mobile/todoList")
    public R<MobileTodoVo> mobileTodoList(@RequestBody @Validated FlowQueryVo queryVo) {
        return R.ok(flowTaskService.mobileTodoList(queryVo));
    }

    @ApiOperation(value = "获取移动端待办数量", httpMethod = "GET")
    @GetMapping("/mobileAndPC/todo/count")
    public R<Map<String, Integer>> mobileAndPCTodoCount() {
        return R.ok(flowTaskService.countMobileAndPCTodo());
    }

    @ApiOperation(value = "获取移动端待办列表数量", httpMethod = "POST")
    @GetMapping(value = "/mobile/todo/count")
    public R<Integer> countMobileTodo() {
        return R.ok(flowTaskService.countMobileTodo());
    }

    @ApiOperation(value = "查询移动端待办分组信息")
    @GetMapping("/mobile/todoList/group")
    public R<List<MasterData>> getMobileFormGroup() {
        List<SysDictData> data = DictUtils.getDictCache(RedisPrefixConstants.MOBILE_FORM_GROUP_KEY);
        //将List<SysDictData> data根据dictSort升序排列 在组装成MasterData
        if (CollUtil.isNotEmpty(data)) {
            return R.ok(data.stream()
                    .sorted(Comparator.comparing(SysDictData::getDictSort))
                    .map(item -> new MasterData(item.getDictValue(), item.getDictLabel()))
                    .toList());
        }
        return R.fail("未查询到移动端待办分组信息！");
    }

    @ApiOperation(value = "审批任务")
    @PostMapping(value = "/complete")
    public R<String> complete(@RequestBody @Validated FlowTaskVo flowTaskVo) {
        return R.ok(flowTaskService.complete(flowTaskVo));
    }

    @ApiOperation(value = "根据流程自动完成当前任务")
    @PostMapping(value = "/autoComplete")
    public R<String> autoComplete(@RequestBody FlowTaskVo flowTaskVo) {
        return R.ok(flowTaskService.autoComplete(flowTaskVo));
    }

    @ApiOperation(value = "完成等待的任务")
    @PostMapping(value = "/completeWaitTask")
    public R<String> completeWaitTask(@RequestBody FlowTaskVo flowTaskVo) {
        return R.ok(flowTaskService.autoComplete(flowTaskVo));
    }

    @ApiOperation(value = "结束等待任务并保存草稿数据")
    @PostMapping(value = "/completeWaitTaskWithFormData")
    public R<String> completeWaitTaskWithFormData(@RequestBody FlowTaskVo flowTaskVo) {
        return R.ok(flowTaskService.autoCompleteWithFormData(flowTaskVo));
    }

    @ApiOperation(value = "驳回任务")
    @PostMapping(value = "/reject")
    public R<String> taskReject(@RequestBody @Validated FlowTaskVo flowTaskVo) {
        return R.ok(flowTaskService.taskReject(flowTaskVo));
    }

    @ApiOperation(value = "我的申请")
    @PostMapping(value = "/myProcess")
    public TableDataInfo<FlowInstance> myProcess(@RequestBody FlowQueryVo queryVo) {
        startPage();
        return getDataTable(flowInstService.getMyProcess(queryVo));
    }

    @ApiOperation(value = "撤回流程")
    @PostMapping(value = "/revokeProcess/{flowInstanceId}")
    public R<String> revokeProcess(@PathVariable("flowInstanceId") String flowInstanceId) {
        if (flowTaskService.revokeProcess(flowInstanceId)) {
            return R.ok();
        }
        return R.fail("流程撤回失败，请联系系统管理员！");
    }

    @ApiOperation(value = "取消申请")
    @PostMapping(value = "/stopProcess")
    public R<String> stopProcess(@RequestBody FlowTaskVo flowTaskVo) {
        if (flowInstService.cancelWorkflow(flowTaskVo)) {
            return R.ok();
        }

        return R.fail("流程删除失败，请联系系统管理员！");
    }

    @ApiOperation(value = "获取已办任务")
    @PostMapping(value = "/finishedList")
    public TableDataInfo<FlowFinishDto> finishedList(@RequestBody FlowQueryVo queryVo) {
        startPage();
        //获取当前登录用户
        String currentUser = SecurityContextHolder.getUserName();
        queryVo.setTaskCompleteBy(currentUser);
        return getDataTable(flowTaskService.finishedList(queryVo));
    }

    @ApiOperation(value = "获取已办任务(移动端)", httpMethod = "POST")
    @PostMapping(value = "/mobile/finishedList")
    public R<MobileFinishVo> mobileFinishedList(@RequestParam(value = "pageNum", required = true) @NotNull String pageNum,
                                                @RequestParam(value = "pageSize", required = true) @NotNull String pageSize,
                                                @RequestBody @Validated MobileFilterVo filterVo) {
        startPage();
        filterVo.setPageNum(pageNum);
        filterVo.setPageSize(pageSize);
        //当前登录用户
        String adAccount = SecurityUtils.getUsername();
        filterVo.setTaskCompleteBy(adAccount);
        //3.0已办
        TableDataInfo<FlowFinishDto> fssc3finishedList = getDataTable(flowTaskService.mobileFinishedList(filterVo));
        long fssc3Total = fssc3finishedList.getTotal();
        List<FlowFinishDto> fssc3Finishes = fssc3finishedList.getRows();
        //2.0已办
        IFssc2Service fssc2Service = flowServiceFactory.getFssc2Service();
        long fssc2Total = 0;
        List<FlowFinishDto> fssc2Finishes = fssc2Service.getFinishedList(filterVo);
        if (CollUtil.isNotEmpty(fssc2Finishes)) {
            BigDecimal total = fssc2Finishes.getFirst().getTotal();
            fssc2Total = total != null ? total.longValue() : 0;
        }

        //返回前端
        MobileFinishVo finishVo = MobileFinishVo.builder()
                .allTotal(fssc3Total + fssc2Total)
                .fssc3Total(fssc3Total)
                .fssc3Finishes(fssc3Finishes)
                .fssc2Total(fssc2Total)
                .fssc2Finishes(fssc2Finishes)
                .build();
        return R.ok(finishVo);
    }

    @ApiOperation(value = "FOC审核完成通知共享3.0")
    @PostMapping("/focFinish")
    @ExiLog(title = "FOC审核完成通知共享3.0", type = InterfaceType.OA_WORKFLOW)
    public R<Boolean> notifyOaOuterNode(@Validated @RequestBody FocResultRequest focResultRequest) {
        return R.ok(flowTaskService.handleFocTask(focResultRequest));
    }

    @ApiOperation(value = "OA提交到FOC进行共享审核")
    @PostMapping("/notifyFoc")
    @ExiLog(title = "OA提交到FOC进行共享审核", type = InterfaceType.OA_WORKFLOW)
    public R<String> notifyFocApprove(@RequestBody FlowTaskResult taskResult) {
        //OA创建流程时，会直接到FOC节点; 此时流程实例表尚未保存戝功；使用延时队列通知FOC
        RabbitmqMessageEntity<FlowTaskResult> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceDescription("提交到FOC进行共享审核");
        messageEntity.setData(taskResult);
        messageEntity.setRoutingKey(RabbitmqNotifyFocConfig.ROUTING_KEY_NOTIFY_FOC);
        notifyFocProducer.sendMessage(messageEntity);
        //延时队列先记录共享节点状态, 到达共享的坕杮丝能撤回; 用于申请人撤回校验
        FlowContextUtil.setFormCtxToFsscByPid(flowServiceFactory, taskResult.getOaRequestId());
        return R.ok();
    }

    /**
     * 导出我的代办
     *
     * @param response
     * @param queryVo  查询条件
     * @return void
     * @author zhouming
     * @date 2024/6/28 17:25
     */
    @ApiOperation(value = "导出我的代办")
    @PostMapping("/export/todoList")
    public void exportTodoList(HttpServletResponse response, @RequestBody FlowQueryVo queryVo) {
        queryVo.setPageNum(1);
        String cfgKey = FlowConstant.OA_TODO_EXPORT_MAX_ROW;
        String maxRow = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + cfgKey);
        queryVo.setPageSize(Convert.toInt(maxRow, 500));
        TableDataInfo<FlowTodoVo> tableInfo = flowTaskService.todoList(queryVo);
        ExcelUtil<FlowTodoVo> util = new ExcelUtil<>(FlowTodoVo.class);
        util.exportExcel(response, tableInfo.getRows(), "我的代办");
    }

    /**
     * 导出我的申请
     *
     * @param response
     * @param queryVo  查询条件
     * @return void
     * @author zhoum
     * @date 2024/6/28 17:25
     */
    @ApiOperation(value = "导出我的申请")
    @PostMapping("/export/myProcess")
    public void exportMyProcess(HttpServletResponse response, @RequestBody FlowQueryVo queryVo) {
        List<FlowInstance> myProcess = flowInstService.getMyProcess(queryVo);
        ExcelUtil<FlowInstance> util = new ExcelUtil<>(FlowInstance.class);
        util.exportExcel(response, myProcess, "我的申请");
    }

    /**
     * 导出我的已办
     *
     * @param response
     * @param queryVo  查询条件
     * @return void
     * @author zhoum
     * @date 2024/6/28 17:25
     */
    @ApiOperation(value = "导出我的已办")
    @PostMapping("/export/finishedList")
    public void exportFinishedList(HttpServletResponse response, @RequestBody FlowQueryVo queryVo) {
        //获取当前登录用户
        String currentUser = SecurityContextHolder.getUserName();
        queryVo.setTaskCompleteBy(currentUser);
        List<FlowFinishDto> flowFinishDtoList = flowTaskService.finishedList(queryVo);
        ExcelUtil<FlowFinishDto> util = new ExcelUtil<>(FlowFinishDto.class);
        util.exportExcel(response, flowFinishDtoList, "我的已办");
    }

    /**
     * 是否有权限审批当前任务
     *
     * @param flowInstanceId 流程号
     * @return void
     * @author zhoum
     * @date 2024/6/28 17:25
     */
    @ApiOperation(value = "是否有权限审批当前节点")
    @GetMapping("/permission/approval")
    public R<Boolean> hasAuthToApprove(@RequestParam(value = "flowInstanceId", required = true) @NotNull String flowInstanceId,
                                       @RequestParam(value = "nodeId", required = true) @NotNull String nodeId) {
        return R.ok(flowTaskService.hasAuthToApprove(flowInstanceId, nodeId));
    }

    /**
     * @MethodName: queryFssc2ApproveList
     * @Description: 查询Fss2.0单据审批记录
     * @Author: yangmingrui
     * @Date: 2025/4/27 16:21
     * @param: filter 查询条件
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.fssc2.Fssc2TaskInstanceVO>>
     */
    @ApiOperation(value = "查询Fss2.0单据审批记录")
    @PostMapping("/fssc2/approveList")
    public R<List<Fssc2TaskInstanceVO>> queryFssc2ApproveList(@RequestBody Fssc2ProcHistoryFilterVO filter) {
        if (ObjectUtil.isNotEmpty(filter) && StringUtils.isNotEmpty(filter.getPiid())) {
            return R.ok(fssc2Service.getTaskInstanceList(filter));
        }
        return R.fail("查询条件不能为空!");
    }

    /**
     * @MethodName: queryCountersignList
     * @Description: 查询2.0加签人信息
     * @Author: yangmingrui
     * @Date: 2025/4/27 21:09
     * @param: filter
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.fssc2.Fssc2RoleEmplVO>>
     */
    @ApiOperation(value = "查询Fss2.0加签人信息")
    @PostMapping("/fssc2/countersignList")
    public R<List<Fssc2RoleEmplVO>> queryCountersignList(@RequestBody Fssc2EmpFilter filter) {
        if (ObjectUtil.isEmpty(filter) || StringUtils.isAllEmpty(filter.getEmpId(), filter.getEmpName(),
                filter.getDeptId(), filter.getDeptName())) {
            return R.fail("请输入一个查询条件!");
        }
        return R.ok(fssc2Service.queryCountersignList(filter));
    }

    /**
     * @MethodName: queryMbCountersignList
     * @Description: 查询2.0移动端加签人信息
     * @Author: yangmingrui
     * @Date: 2025/5/7 20:54
     * @param: filter
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.fssc2.Fssc2CounterSignUserVO>>
     */
    @ApiOperation(value = "查询Fss2.0移动端加签人信息")
    @PostMapping("/fssc2/mb/countersignList")
    public R<List<Fssc2CounterSignUserVO>> queryMbCountersignList(@RequestBody Fssc2EmpFilter filter) {
        if (ObjectUtil.isEmpty(filter) || StringUtils.isAllEmpty(filter.getEmpName())) {
            return R.fail("请输入一个查询条件!");
        }
        return R.ok(fssc2Service.queryMbCountersignList(filter));
    }

    /**
     * @MethodName: fssc2MobileApprove
     * @Description: 2.0移动审批接口
     * @Author: yangmingrui
     * @Date: 2025/4/28 16:51
     * @param: approveConditionVO
     * @return: com.ruoyi.common.core.domain.R
     */
    @ExiLog(title = "2.0移动审批", type = InterfaceType.FSSC2_SERVICE)
    @ApiOperation(value = "Fss2.0移动端审批")
    @PostMapping("/fssc2/mb/approve")
    public R fssc2Approve(@RequestBody Fssc2ApproveConditionVO approveConditionVO) {
        if (ObjectUtil.isEmpty(approveConditionVO)) {
            return R.fail("请输入一个查询条件!");
        }
        //调用2.0审批接口
        Fssc2ApproveResponseVO response = fssc2Service.fssc2WxApprove(approveConditionVO);
        if (ObjectUtil.isEmpty(response)) {
            return R.fail("审批服务返回空结果！");
        }
        if (response.isResult()) {
            return R.ok();
        } else {
            return R.fail(response.getMessage());
        }
    }

    /**
     * 加签/转办/转发
     *
     * @param req
     * @return R<Boolean>
     */
    @ApiOperation(value = "加签接口")
    @PostMapping("/addSign")
    public R<Boolean> addSign(@RequestBody FlowForwardReqVo req) {
        return R.ok(flowTaskService.addSign(req));
    }


    /**
     * 获取SSO待办详情
     *
     * @param formSsoQueryVo 查询条件
     * @return: cn.wilmar.flowable.domain.FlowTodoVo
     * @author: zhanliangliang
     * @time: 2026/3/19 17:04
     */
    @ApiOperation(value = "SSO待办详情")
    @PostMapping("/ssoTodoDetail")
    public R<FlowTodoVo> ssoTodoDetail(@RequestBody FormSsoQueryVo formSsoQueryVo) {
        return R.ok(flowTaskService.formSsoTodoInfo(formSsoQueryVo));
    }

}

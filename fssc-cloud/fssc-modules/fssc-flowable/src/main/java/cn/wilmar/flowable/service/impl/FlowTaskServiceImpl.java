package cn.wilmar.flowable.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.RemoteAcrcHeadService;
import cn.wilmar.acrc.api.domain.InvoiceRequireDTO;
import cn.wilmar.api.fop.work.RemoteFopWorkService;
import cn.wilmar.api.fop.work.domain.FormData;
import cn.wilmar.flowable.api.domain.*;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult.NextOperatorNodeInfosDTO;
import cn.wilmar.flowable.api.domain.vo.FlowNodeInfoVo;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.common.constant.OAConstants;
import cn.wilmar.flowable.common.enums.FlowForwardFlagEnum;
import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.domain.FlowTaskInstance;
import cn.wilmar.flowable.domain.FormContext;
import cn.wilmar.flowable.domain.dto.FlowFinishDto;
import cn.wilmar.flowable.domain.oa.CurrentApproverResp;
import cn.wilmar.flowable.domain.oa.CurrentApproverResp.CurrentUser;
import cn.wilmar.flowable.domain.oa.WorkflowTodo;
import cn.wilmar.flowable.domain.oa.WorkflowTodoResp;
import cn.wilmar.flowable.domain.vo.*;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.mapper.FlowTaskInstanceMapper;
import cn.wilmar.flowable.service.*;
import cn.wilmar.flowable.util.CacheHelper;
import cn.wilmar.flowable.util.FlowContextUtil;
import cn.wilmar.flowable.util.FlowUtils;
import cn.wilmar.flowable.util.TaskRuntimeUtil;
import com.ruoyi.common.core.constant.*;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysDictData;
import com.ruoyi.system.api.domain.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutableTriple;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author Tony
 * @date 2021-04-03
 **/
@Service
@Slf4j
public class FlowTaskServiceImpl implements IFlowTaskService {

    private final FlowServiceFactory flowServiceFactory;

    private final IFlowInstanceService flowInstService;

    private final ITaskHistoryService taskHistoryService;

    private final RemoteUserService userService;

    private final RemoteFopWorkService remoteFopWorkService;

    private final IFlowFormDataService flowFormDataService;

    private final FlowTaskInstanceMapper flowTaskInstanceMapper;

    private final FlowCfgNodeInfoService flowCfgNodeInfoService;

    private final IFlowCfgApprovePriorityService flowCfgApprovePriorityService;

    private final ISysFormService sysFormService;

    private final ThreadPoolTaskExecutor flowTaskExecutor;

    private final RedisService redisService;
    private final RemoteAcrcHeadService acrcHeadService;

    @Autowired
    public FlowTaskServiceImpl(FlowServiceFactory flowServiceFactory, IFlowInstanceService flowInstService, ITaskHistoryService taskHistoryService,
                               RemoteUserService userService, RemoteFopWorkService remoteFopWorkService, IFlowFormDataService flowFormDataService,
                               FlowTaskInstanceMapper flowTaskInstanceMapper, FlowCfgNodeInfoService flowCfgNodeInfoService, IFlowCfgApprovePriorityService flowCfgApprovePriorityService,
                               ISysFormService sysFormService, ThreadPoolTaskExecutor flowTaskExecutor, RedisService redisService, RemoteAcrcHeadService acrcHeadService) {
        this.flowServiceFactory = flowServiceFactory;
        this.flowInstService = flowInstService;
        this.taskHistoryService = taskHistoryService;
        this.userService = userService;
        this.remoteFopWorkService = remoteFopWorkService;
        this.flowFormDataService = flowFormDataService;
        this.flowTaskInstanceMapper = flowTaskInstanceMapper;
        this.flowCfgNodeInfoService = flowCfgNodeInfoService;
        this.flowCfgApprovePriorityService = flowCfgApprovePriorityService;
        this.sysFormService = sysFormService;
        this.flowTaskExecutor = flowTaskExecutor;
        this.redisService = redisService;
        this.acrcHeadService = acrcHeadService;
    }

    @Override
    public TableDataInfo<FlowTodoVo> todoList(FlowQueryVo queryVo) {
        //当前用户对应的代办
        return todoList(queryVo, SecurityUtils.getUsername());
    }

    /**
     * 代办任务列表
     *
     * @param queryVo 请求参数
     * @return List<FlowTodoVo> 代办列表
     */
    public TableDataInfo<FlowTodoVo> todoList(FlowQueryVo queryVo, String adAccount) {
        //默认的返回
        TableDataInfo<FlowTodoVo> rspData = new TableDataInfo<>();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setMsg("查询成功");
        IOaService oaService = flowServiceFactory.getOaService();
        final Long userId = oaService.getUserInfo(adAccount);
        if (Objects.equals(userId, OAConstants.OA_NOT_EXISTS_USER)) {
            throw new ServiceException(MsgPoolCode.E_USER_NOT_EXISTS.getMsg(adAccount));
        }
        final WorkflowTodoResp oaTodoResp = oaService.getTodoList(userId, queryVo);
        if (oaTodoResp == null) {
            throw new ServiceException(MsgPoolCode.E_PARA_NULL.getMsg());
        }

        final List<WorkflowTodo> oaTodoList = oaTodoResp.getResult();
        if (CollectionUtils.isEmpty(oaTodoList)) {
            return rspData;
        }

        //获取流程基本信息
        List<String> requestIds = oaTodoList.stream().map(WorkflowTodo::getRequestId).collect(
                Collectors.toList()
        );
        final List<FlowInstance> procInstList = flowInstService.getProcInstByIds(requestIds);
        Map<String, FlowInstance> procInstMap = procInstList.stream().collect(
                Collectors.toMap(FlowInstance::getFlowInstanceId, Function.identity())
        );

        //公司描述
        final Map<String, String> bukrsMap = CacheHelper.loadBukrsMap(flowServiceFactory.getRemoteMdmBukrsService());
        //单据类型描述
        final Map<String, SysDictData> formTyeeMap = CacheHelper.loadDictMap(flowServiceFactory.getRedisService(),
                FlowConstant.FORM_TYPE);
        //单据分类
        Map<Integer, String> formCategoryMap = flowServiceFactory.getSysFormService().listAllFormCategory();
        ArrayList<FlowTodoVo> todoLists = new ArrayList<>();
        //当前时间
        DateTime now = DateUtil.date();
        //将OA返回代办转换后返回前端
        oaTodoList.forEach(oaTodo -> {
            FlowTodoVo flowTodoVo = new FlowTodoVo();
            flowTodoVo.setTaskId(oaTodo.getCid());
            //任务创建时间
            final String receiveTimeStr = oaTodo.getReceiveTime();
            flowTodoVo.setCreateTime(receiveTimeStr);
            flowTodoVo.setTaskCreatedAt(receiveTimeStr);
            flowTodoVo.setCreateBy(oaTodo.getUserid());
            flowTodoVo.setCreateByTxt(oaTodo.getUserName());
            //代办天数
            if (StringUtils.isNotEmpty(receiveTimeStr)) {
                DateTime createTime = DateUtil.parseDateTime(receiveTimeStr);
                long millisBetween = now.getTime() - createTime.getTime(); // 计算毫秒差
                double daysBetween = millisBetween / (1000.0 * 60 * 60 * 24); // 转换为天数，保留小数
                // 保留两位小数
                DecimalFormat df = new DecimalFormat("#.##");
                flowTodoVo.setTodoDays(df.format(daysBetween));
            }

            //流程ID
            final String requestId = oaTodo.getRequestId();
            flowTodoVo.setProcessId(requestId);
            //流程描述
            flowTodoVo.setFlowDisplayName(oaTodo.getRequestName());
            //流程基本信息
            final FlowInstance flowInstance = procInstMap.get(requestId);
            if (flowInstance != null) {
                //单据号
                flowTodoVo.setBusinessId(flowInstance.getBusinessId());
                //公司、描述
                flowTodoVo.setBukrs(flowInstance.getBukrs());
                flowTodoVo.setBukrsTxt(bukrsMap.get(flowInstance.getBukrs()));
                //流程类型(单据编码)
                flowTodoVo.setFormId(flowInstance.getFormId());
                final String formCode = flowInstance.getFormCode();
                flowTodoVo.setFormCode(formCode);
                flowTodoVo.setFormCodeTxt(CacheHelper.getDictDesc(formTyeeMap, formCode));
                flowTodoVo.setFormCategory(formCategoryMap.get(flowInstance.getFormId()));
                //单据类型描述
                flowTodoVo.setFormName(flowInstance.getFormName());
                //业务类型
                flowTodoVo.setBusinessType(flowInstance.getBusinessType());
                flowTodoVo.setBusinessTypeTxt(flowInstance.getBusinessTypeTxt());
                //单据提交时间
                flowTodoVo.setSubmitTime(DateUtil.formatDateTime(flowInstance.getCreateTime()));
                //提单人
                flowTodoVo.setSubmitor(flowInstance.getCreateBy());
                flowTodoVo.setSubmitorTxt(flowInstance.getCreateByTxt());
            }

            flowTodoVo.setNodeId(oaTodo.getCurrentNodeId());
            flowTodoVo.setNodeName(oaTodo.getCurrentNodeName());
            flowTodoVo.setNodeType(oaTodo.getCurrentnodetype());
            flowTodoVo.setIsMobile(CommonConstants.NO_FLAG);
            flowTodoVo.setSystemId(SystemIdConstants.FSSC3);
            //节是否是意见征询, 赋值点类型
            String isRemark = oaTodo.getIsremark();
            String takIsRemark = oaTodo.getTakisremark();
            if ("1".equals(isRemark) || "2".equals(takIsRemark)) {
                flowTodoVo.setTaskNodeType(ProcessConstants.NodeType.ADD_SIGN.getState());
            }
            todoLists.add(flowTodoVo);
        });

        //暂时正序，便于测试
        todoLists.sort(Comparator.comparing(FlowTodoVo::getCreateTime).reversed());
        rspData.setTotal(Long.parseLong(oaTodoResp.getTotal()));
        rspData.setRows(todoLists);
        return rspData;
    }

    /**
     * 移动端代办任务列表
     *
     * @param queryVo 请求参数
     */
    @Override
    public MobileTodoVo mobileTodoList(FlowQueryVo queryVo) {
        //根据formCategory判断是查2.0待办还是OA待办
        List<FlowTodoVo> allPhoneTodos = new ArrayList<>();
        List<FlowTodoVo> allPCTodos = new ArrayList<>();
        //OA接口查询3.0代办
        queryVo.setPageNum(1);
        String maxPageSize = flowServiceFactory.getRedisService().getCacheObject(CacheConstants.SYS_CONFIG_KEY + FlowConstant.OA_TODO_MAX_PAGE_SIZE);
        queryVo.setPageSize(Integer.parseInt(maxPageSize));
        String adAccount = SecurityUtils.getUsername();
        //新启个线程查询OA待办
        CompletableFuture<Void> oaTodoTask = CompletableFuture.supplyAsync(
                () -> todoList(queryVo, adAccount),
                flowTaskExecutor
        ).thenAccept(
                oaTodos -> {
                    List<FlowTodoVo> oaTodosRows = oaTodos.getRows();
                    if (CollUtil.isNotEmpty(oaTodosRows)) {
                        //设置是否支持移动审批
                        FlowUtils.buildMobileTodo(flowCfgNodeInfoService, flowCfgApprovePriorityService, oaTodosRows, adAccount);
                        Map<String, List<FlowTodoVo>> groupedTodo = oaTodosRows.stream()
                                .collect(Collectors.groupingBy(FlowTodoVo::getIsMobile));
                        allPhoneTodos.addAll(groupedTodo.getOrDefault(CommonConstants.YES_FLAG, Collections.emptyList()));
                        allPCTodos.addAll(groupedTodo.getOrDefault(CommonConstants.NO_FLAG, Collections.emptyList()));
                    }
                }
        );
        //新启个线程查询fssc2.0待办
        CompletableFuture<Void> fssc2TodoTask = CompletableFuture.supplyAsync(
                () -> flowServiceFactory.getFssc2Service().getTodoList(adAccount, queryVo),
                flowTaskExecutor
        ).thenAccept(
                fssc2Todos -> {
                    if (CollUtil.isNotEmpty(fssc2Todos)) {
                        Map<String, List<FlowTodoVo>> groupedTodo = fssc2Todos.stream()
                                .collect(Collectors.groupingBy(FlowTodoVo::getIsMobile));
                        allPhoneTodos.addAll(groupedTodo.getOrDefault(CommonConstants.YES_FLAG, Collections.emptyList()));
                        allPCTodos.addAll(groupedTodo.getOrDefault(CommonConstants.NO_FLAG, Collections.emptyList()));
                    }
                }
        );
        CompletableFuture.allOf(oaTodoTask, fssc2TodoTask).join();
        return MobileTodoVo.builder().phoneTodos(allPhoneTodos).pcTodos(allPCTodos).build();
    }

    @Override
    public FlowTodoVo formSsoTodoInfo(FormSsoQueryVo queryVo) {
        //查询流程实例信息
        FlowInstance flowInstance = flowInstService.getInstanceByFlowId(queryVo.getProcessId());
        //公司描述
        final Map<String, String> bukrsMap = CacheHelper.loadBukrsMap(flowServiceFactory.getRemoteMdmBukrsService());
        //单据类型描述
        final Map<String, SysDictData> formTyeeMap = CacheHelper.loadDictMap(flowServiceFactory.getRedisService(),
                FlowConstant.FORM_TYPE);
        //单据分类
        Map<Integer, String> formCategoryMap = flowServiceFactory.getSysFormService().listAllFormCategory();
        //当前时间
        DateTime now = DateUtil.date();
        //将OA返回代办转换后返回前端
        FlowTodoVo flowTodoVo = new FlowTodoVo();
        flowTodoVo.setTaskId(queryVo.getTaskId());
        //任务创建时间
        Date taskCreatAt = queryVo.getTaskCreatAt();

        if (StringUtils.isNotEmpty(queryVo.getTaskCreateBy())) {
            IOaService oaService = flowServiceFactory.getOaService();
            final Long userId = oaService.getUserInfo(queryVo.getTaskCreateBy());
            flowTodoVo.setCreateBy(userId.toString());
            R<SysUser> userResult = userService.getUserByAd(queryVo.getTaskCreateBy(), SecurityConstants.INNER);
            if (Boolean.TRUE.equals(R.isSuccess(userResult)) && ObjectUtil.isNotNull(userResult.getData())) {
                flowTodoVo.setCreateByTxt(userResult.getData().getNickName());
            }
        }
        //代办天数
        if (ObjectUtil.isNotNull(taskCreatAt)) {
            flowTodoVo.setCreateTime(DateUtil.formatDateTime(taskCreatAt));
            flowTodoVo.setTaskCreatedAt(DateUtil.formatDateTime(taskCreatAt));
            long millisBetween = now.getTime() - taskCreatAt.getTime(); // 计算毫秒差
            double daysBetween = millisBetween / (1000.0 * 60 * 60 * 24); // 转换为天数，保留小数
            // 保留两位小数
            DecimalFormat df = new DecimalFormat("#.##");
            flowTodoVo.setTodoDays(df.format(daysBetween));
        }

        //流程ID
        flowTodoVo.setProcessId(queryVo.getProcessId());
        //流程基本信息
        if (flowInstance != null) {
            //流程描述
            flowTodoVo.setFlowDisplayName(flowInstance.getFlowDisplayName());
            //单据号
            flowTodoVo.setBusinessId(flowInstance.getBusinessId());
            //公司、描述
            flowTodoVo.setBukrs(flowInstance.getBukrs());
            flowTodoVo.setBukrsTxt(bukrsMap.get(flowInstance.getBukrs()));
            //流程类型(单据编码)
            flowTodoVo.setFormId(flowInstance.getFormId());
            final String formCode = flowInstance.getFormCode();
            flowTodoVo.setFormCode(formCode);
            flowTodoVo.setFormCodeTxt(CacheHelper.getDictDesc(formTyeeMap, formCode));
            flowTodoVo.setFormCategory(formCategoryMap.get(flowInstance.getFormId()));
            //单据类型描述
            flowTodoVo.setFormName(flowInstance.getFormName());
            //业务类型
            flowTodoVo.setBusinessType(flowInstance.getBusinessType());
            flowTodoVo.setBusinessTypeTxt(flowInstance.getBusinessTypeTxt());
            //单据提交时间
            flowTodoVo.setSubmitTime(DateUtil.formatDateTime(flowInstance.getCreateTime()));
            //提单人
            flowTodoVo.setSubmitor(flowInstance.getCreateBy());
            flowTodoVo.setSubmitorTxt(flowInstance.getCreateByTxt());
        }

        flowTodoVo.setNodeId(queryVo.getTaskNodeId());
        flowTodoVo.setNodeName(queryVo.getTaskNodeName());
        flowTodoVo.setIsMobile(CommonConstants.YES_FLAG);
        flowTodoVo.setSystemId(SystemIdConstants.FSSC3);
        return flowTodoVo;
    }

    @Override
    public Integer countMobileTodo() {
        FlowQueryVo queryVo = new FlowQueryVo();
        //3.0 OA代办
        queryVo.setPageNum(1);
        queryVo.setPageSize(1);
        TableDataInfo<FlowTodoVo> oaTodos = todoList(queryVo);
        Long fssc3Total = oaTodos.getTotal();
        //2.0代办
        String adAccount = SecurityUtils.getUsername();
        List<FlowTodoVo> fssc2Todos = flowServiceFactory.getFssc2Service().getTodoList(adAccount,
                queryVo);
        Integer fssc2Total = 0;
        if (CollUtil.isNotEmpty(fssc2Todos)) {
            fssc2Total = fssc2Todos.size();
        }

        return fssc3Total.intValue() + fssc2Total;
    }

    /**
     * 已办任务列表
     *
     * @param queryVo 请求参数
     * @return 返回已办列表
     */
    @Slave
    @Override
    public List<FlowFinishDto> finishedList(FlowQueryVo queryVo) {
        //获取当前登录用户
        String currentUser = SecurityContextHolder.getUserName();
        queryVo.setTaskCompleteBy(currentUser);
        return FlowUtils.buildFssc3FinishList(flowServiceFactory, flowTaskInstanceMapper.selectFinishList(queryVo));
    }

    /**
     * 移动端已办任务列表
     *
     * @param filterVo 请求参数
     */
    @Override
    public List<FlowFinishDto> mobileFinishedList(MobileFilterVo filterVo) {
        //3.0已办
        return FlowUtils.buildFssc3FinishList(flowServiceFactory, flowTaskInstanceMapper.selectMobileFinishList(filterVo));
    }

    /**
     * 审批任务
     *
     * @param taskVo 请求实体参数
     */
    @Transactional(rollbackFor = {Exception.class})
    @Override
    public String complete(FlowTaskVo taskVo) {
        //当前用户
        String adAccount = SecurityUtils.getUsername();
        if (StringUtils.isEmpty(taskVo.getCreatedBy())) {
            taskVo.setCreatedBy(adAccount);
        }
        if (StringUtils.isEmpty(taskVo.getCompletedBy())) {
            taskVo.setCompletedBy(adAccount);
        }
        //获取流程实例
        FlowInstance flowInstance = flowInstService.selectInstanceById(taskVo.getFlowInstanceId());
        //结束任务
        String result = TaskRuntimeUtil.completeTask(flowServiceFactory, flowInstance, taskVo);
        // 缓存当前节点
        this.cacheNodeId(flowInstance.getBusinessId(), taskVo.getTaskNodeId());
        return result;
    }

    @Transactional(rollbackFor = {Exception.class})
    @Override
    public String autoComplete(FlowTaskVo taskParam) {
        //1、获取流程信息
        String flowInstanceId = taskParam.getFlowInstanceId();
        if (StringUtils.isEmpty(flowInstanceId)) {
            throw new ServiceException(MsgPoolCode.E_FLOW_ID_NULL.getMsg());
        }

        FlowInstance flowInstance = flowInstService.selectInstanceById(flowInstanceId);
        //获取流程上下文
        FormContext formContext = flowServiceFactory.getFlowCtxService().selectInstanceById(flowInstanceId);
        if (formContext != null && ProcessConstants.NodeType.ACCOUNT_TASK.getState().equals(formContext.getTaskNodeType())) {
            throw new ServiceException(MsgPoolCode.E_AUTO_COMPLETE_FOC_TASK.getMsg());
        }

        //2、先查询OA接口获取当前节点信息
        CurrentApproverResp currentApprover = flowServiceFactory.getOaService().getCurrentApprover(flowInstanceId);
        List<FlowTaskVo> taskVoList = FlowUtils.buildTaskVoUseCurrNode(flowInstance, currentApprover);
        try {
            //赋值任务信息
            for (FlowTaskVo taskVo : taskVoList) {
                ProcessConstants.Action autoAppr = ProcessConstants.Action.AUTO_APPR;
                //在已办要查到, 赋值任务创建人
                taskVo.setAction(autoAppr.getState());
                taskVo.setCompletedBy(taskVo.getCreatedBy());
                taskVo.setCompletedByTxt(taskVo.getCreatedByTxt());
                taskVo.setApproveComments(autoAppr.getName());
                taskVo.setIsFocPool(taskParam.getIsFocPool());
                taskVo.setStacStatus(taskParam.getStacStatus());
                taskVo.setLoanStatus(taskParam.getLoanStatus());
            }

            //0 非会签，1 会签
            boolean isRecursive = OAConstants.RECURSIVE_NODE.equals(currentApprover.getCurrentGroupType());
            TaskRuntimeUtil.completeTaskBatch(flowServiceFactory, flowInstance, taskVoList,
                    isRecursive);
            return OAConstants.WORKFLOW_SUBMIT_SUCCESS;
        } catch (Exception e) {
            log.error("系统自动结束任务异常，", e);
            throw new ServiceException(MsgPoolCode.E_AUTO_COMPLETE_TASK.getMsg());
        }
    }

    @Transactional(rollbackFor = {Exception.class})
    @Override
    public String autoCompleteWithFormData(FlowTaskVo taskParam) {
        FlowFormData flowFormData = taskParam.getFlowFormData();
        if (Objects.nonNull(flowFormData)) {
            FlowFormData formData = flowFormDataService.getByBusinessId(flowFormData.getBusinessId());
            if (null != formData && formData.getId() > 0) {
                //存在数据则更新
                flowFormData.setId(formData.getId());
            }
            flowFormDataService.saveOrUpdate(flowFormData);
        }
        return this.autoComplete(taskParam);
    }

    /**
     * 完成等待任务
     *
     * @param flowTaskVo 任务信息
     */
    @Override
    public String completeWaitTask(FlowTaskVo flowTaskVo) {
        return OAConstants.WORKFLOW_SUBMIT_SUCCESS;
    }

    /**
     * 驳回任务
     *
     * @param taskVo 任务参数
     */
    @Transactional(rollbackFor = {Exception.class})
    @Override
    public String taskReject(FlowTaskVo taskVo) {
        //当前用户
        String adAccount = SecurityUtils.getUsername();
        //1、更新task表记录
        if (StringUtils.isEmpty(taskVo.getCreatedBy())) {
            taskVo.setCreatedBy(adAccount);
        }
        if (StringUtils.isEmpty(taskVo.getCompletedBy())) {
            taskVo.setCompletedBy(adAccount);
        }
        final String flowInstanceId = taskVo.getFlowInstanceId();
        //获取流程实例
        final FlowInstance flowInstance = flowInstService.selectInstanceById(flowInstanceId);
        final Integer submitRound = flowInstance.getSubmitRound();

        taskVo.setApproveResult(ProcessConstants.AppResult.N.getState());
        taskVo.setSubmitRound(flowInstance.getSubmitRound());
        final FlowTaskInstance taskInstance = FlowUtils.builderTaskVo2Dao(flowServiceFactory, taskVo);
        final boolean addedTaskRes = taskHistoryService.saveOrUpdate(taskInstance);
        if (!addedTaskRes) {
            throw new ServiceException(MsgPoolCode.E_TASK_SAVE.getMsg());
        }

        //2、更新流程状态已驳回
        flowInstance.setSubmitRound(submitRound + 1);
        //flowInstance.setStatus(ProcessConstants.Status.REJECTED.getState());
        boolean updatedProc = flowInstService.updateById(flowInstance);
        if (!updatedProc) {
            throw new ServiceException(MsgPoolCode.E_UPDATE_FLOW.getMsg());
        }

        //3、调用OA提交接口, 返回失败回滚
        Long oaUserId = flowServiceFactory.getOaService().getUserInfo(taskVo.getCompletedBy());
        String operateType = OAConstants.WORKFLOW_TYPE_REJECT;
        String result = TaskRuntimeUtil.submitWorkFlow(flowServiceFactory, oaUserId, operateType,
                flowInstance);

        // 缓存当前节点
        this.cacheNodeId(flowInstance.getBusinessId(), taskVo.getTaskNodeId());
        return result;
    }

    @Transactional(rollbackFor = {Exception.class})
    @Override
    public boolean handleFocTask(FocResultRequest focResultRequest) {
        String businessId = focResultRequest.getDocumentNumber();
        //获取流程实例
        FlowInstance flowInstance = flowInstService.selectInstanceByBid(businessId);
        //1、更新task表记录
        List<FocResultRequest.FocTaskRecord> records = focResultRequest.getApprovers();
        if (CollUtil.isNotEmpty(records)) {
            List<FlowTaskInstance> taskInstances = records.stream().map(taskRecord ->
                    FlowUtils.buildFsscTaskInst(flowInstance, taskRecord)
            ).toList();
            boolean result = taskHistoryService.saveBatch(taskInstances);
            if (!result) {
                throw new ServiceException(MsgPoolCode.E_TASK_SAVE.getMsg());
            }
        }

        //2、更新流程上下文
        FormContext formContext = FlowContextUtil.getFormContext(flowServiceFactory, flowInstance);
        formContext.setPushFocTimes(formContext.getPushFocTimes() + 1);
        formContext.setTaskNodeType(ProcessConstants.NodeType.HUMAN_TASK.getState());
        IFlowContextService flowCtxService = flowServiceFactory.getFlowCtxService();
        boolean saveFlowContext = flowCtxService.saveFlowContext(formContext);
        if (!saveFlowContext) {
            throw new ServiceException(MsgPoolCode.E_SAVE_FLOW_CONTEXT.getMsg());
        }

        //获取OA共享节点对应的账户
        String cfgKey = FlowConstant.OA_FSSC3_USER;
        final String oaFsscUser = flowServiceFactory.getRedisService().getCacheObject(CacheConstants.SYS_CONFIG_KEY + cfgKey);
        if (!StringUtils.isNumeric(oaFsscUser)) {
            throw new ServiceException(MsgPoolCode.E_OA_USER_CONFIG.getMsg());
        }

        //默认同意
        String operateType = OAConstants.WORKFLOW_TYPE_SUBMIT;
        //驳回
        if (!CommonConstants.YES_FLAG.equalsIgnoreCase(focResultRequest.getApproveResult())) {
            operateType = OAConstants.WORKFLOW_TYPE_REJECT;
            //更新流程状态已驳回
            flowInstance.setSubmitRound(flowInstance.getSubmitRound() + 1);
            //flowInstance.setStatus(ProcessConstants.Status.REJECTED.getState());
            boolean updatedProc = flowInstService.updateById(flowInstance);
            if (!updatedProc) {
                throw new ServiceException(MsgPoolCode.E_UPDATE_FLOW.getMsg());
            }
        }

        Long operator = Long.parseLong(oaFsscUser);
        TaskRuntimeUtil.submitWorkFlow(flowServiceFactory, operator, operateType,
                flowInstance);
        return true;
    }

    /**
     * 撤回流程
     *
     * @param flowInstanceId 流程ID
     * @return 成功 true
     * @throws ServiceException 失败
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean revokeProcess(String flowInstanceId) {
        final FlowInstance flowInstance = flowInstService.selectInstanceById(flowInstanceId);
        if (flowInstance == null) {
            throw new ServiceException(MsgPoolCode.E_PROC_DATA_NULL.getMsg());
        }

        //单据当前流程状态不是审批中，不允许撤回！
        if (!ProcessConstants.Status.IN_PROCESS.getState().equals(flowInstance.getStatus())) {
            throw new ServiceException(MsgPoolCode.E_REVOKE_FLOW_NOT_IN_PROCESS.getMsg());
        }

        //已进入共享的单据不允许撤回
        FormContext formContext = flowServiceFactory.getFlowCtxService().selectInstanceById(flowInstanceId);
        if (formContext != null && ProcessConstants.NodeType.ACCOUNT_TASK.getState().equals(formContext.getTaskNodeType())) {
            throw new ServiceException(MsgPoolCode.E_REVOKE_FOC_FLOW.getMsg());
        }

        //更新流程状态为2、退回
        //flowInstance.setStatus(ProcessConstants.Status.REJECTED.getState());
        flowInstance.setSubmitRound(flowInstance.getSubmitRound() + 1);
        final boolean updatedProc = flowInstService.updateById(flowInstance);
        if (!updatedProc) {
            throw new ServiceException(MsgPoolCode.E_UPDATE_FLOW.getMsg());
        }

        //当前用户
        String adAccount = SecurityUtils.getUsername();
        IOaService oaService = flowServiceFactory.getOaService();
        Long userId = oaService.getUserInfo(adAccount);
        boolean revokeWorkFlow = oaService.revokeWorkFlow(userId.toString(), flowInstanceId);
        if (!revokeWorkFlow) {
            throw new ServiceException(MsgPoolCode.E_UPDATE_FLOW.getMsg());
        }

        return true;
    }

    @Transactional(rollbackFor = {Exception.class})
    @Override
    public AjaxResult notifyFocApprove(FlowTaskResult taskResult) {
        String flowInstanceId = taskResult.getOaRequestId();
        //根据流程号查询业务数据
        final FlowInstance flowInstance = flowInstService.selectInstanceById(flowInstanceId);
        //获取流程上下文数据更新成共享中心
        FormContext formContext = FlowContextUtil.getFormContext(flowServiceFactory, flowInstance);
        formContext.setTaskNodeType(ProcessConstants.NodeType.ACCOUNT_TASK.getState());
        boolean saveFlowContext = flowServiceFactory.getFlowCtxService().saveFlowContext(formContext);
        if (!saveFlowContext) {
            throw new ServiceException(MsgPoolCode.E_SAVE_FLOW_CONTEXT.getMsg());
        }

        //将数据推送到FOC审核
        String businessId = flowInstance.getBusinessId();
        FormData formData = new FormData();
        //申请人
        formData.setApplicant(flowInstance.getApplicant());
        formData.setApplicantDesc(flowInstance.getApplicantTxt());
        SysUser user = FlowUtils.getLoggedSysUser(userService);
        formData.setApplicantLevel(user.getEmpLevel());
        //提单人
        formData.setSubmitter(flowInstance.getCreateBy());
        formData.setSubmitterDesc(flowInstance.getCreateByTxt());
        //来源系统:2.0 EPM, 3.0 FSSC3.0
        formData.setSource(SystemIdConstants.FSSC3);
        formData.setTaskName(taskResult.getCurrentOperatorNodeInfo().getActionNode());
        //公司代码
        formData.setCompanyId(flowInstance.getBukrs());
        //提交到FOC的次数
        Integer pushFocTimes = formContext.getPushFocTimes();
        formData.setPushTimes(pushFocTimes);
        formData.setDocumentNumber(businessId);
        //流程类型、描述
        Map<String, SysDictData> formTyeeMap = CacheHelper.loadDictMap(flowServiceFactory.getRedisService(),
                FlowConstant.FORM_TYPE);
        String formCode = flowInstance.getFormCode();
        formData.setProcessType(formCode);
        formData.setProcesstypeDesc(CacheHelper.getDictDesc(formTyeeMap, formCode));
        //单据提交时间
        formData.setApplyDate(flowInstance.getCreateTime());
        formData.setIsCvm1(CommonConstants.NO_FLAG);
        formData.setIsCvm2(CommonConstants.NO_FLAG);
        //单据ID
        formData.setFormId(flowInstance.getFormId());
        //节点ID
        String taskNodeId = FlowConstant.FSSC_TASK_NODE;
        List<NextOperatorNodeInfosDTO> nextNodeInfos = taskResult.getNextOperatorNodeInfos();
        if (CollectionUtils.isNotEmpty(nextNodeInfos)) {
            //共享只有一个节点 zhoum 2024年9月27日 16:09
            taskNodeId = nextNodeInfos.getFirst().getNextNodeId();
        }

        formData.setTaskNodeId(taskNodeId);
        //单据是否重提
        formData.setIsResubmit(pushFocTimes != null && pushFocTimes > 0);
        FlowFormData flowFormData = flowFormDataService.getByBusinessId(businessId);
        if (flowFormData != null) {
            FormCommonData formCommonData = JSONUtil.toBean(flowFormData.getCommData(), FormCommonData.class);
            //客户名称
            formData.setClient(formCommonData.getKunnr());
            formData.setClientName(formCommonData.getKunnrTxt());
            //集团代码
            formData.setGroupName(formCommonData.getGroupId());
            //销售组织
            formData.setSellOrg(formCommonData.getSalesOrgId());
            formData.setSellOrgName(formCommonData.getSalesOrgTxt());
            //系统
            formData.setSystemCode(formCommonData.getSystemId());
            formData.setSystemName(formCommonData.getSystemTxt());
            //事业部
            formData.setBusinessDept(formCommonData.getBu());
            formData.setBusinessDeptName(formCommonData.getBuTxt());
            //开票方式
            formData.setInvoiceMethod(formCommonData.getInvoiceMethod());
            formData.setInvoiceMethodTxt(formCommonData.getInvoiceMethodTxt());
            //公司名称
            formData.setCompanyDesc(formCommonData.getCompanyName());
            formData.setBusinessType(formCommonData.getBusinessType());
            formData.setBusinessTypeDesc(formCommonData.getBusinessTypeTxt());
            formData.setTotalAmount(formCommonData.getTotalPaymentAmount());
            //对账批次号
            formData.setDocumentBatchNo(formCommonData.getBatchNo());
            List<PaymentInfo> paymentInfo = formCommonData.getPaymentInfo();
            //如果paymentInfo不为空，将paymentInfo中的payeeTxt字段按照逗号拼接
            if (CollUtil.isNotEmpty(paymentInfo)) {
                List<String> payeeList = paymentInfo.stream().map(PaymentInfo::getPayeeTxt).collect(Collectors.toList());
                formData.setPayee(String.join(FlowConstant.splitStr, payeeList));
            }

            //事由
            formData.setReason(formCommonData.getReason());
            List<CostTypeInfo> costTypeInfo = formCommonData.getCostTypeInfo();
            if (CollUtil.isNotEmpty(costTypeInfo)) {
                List<String> costTypeList = costTypeInfo.stream().map(CostTypeInfo::getCostSubType).toList();
                formData.setCostType(String.join(",", costTypeList));
                List<String> costTypeDescList = costTypeInfo.stream().map(CostTypeInfo::getCostSubTypeTxt).toList();
                formData.setCostTypeDesc(String.join(",", costTypeDescList));
            }
        }

        // 销项开票
        List<String> businessTypeList = Arrays.asList("AR1501", "AR1601", "AR1701");
        if (StringUtils.isNotBlank(flowInstance.getBusinessType()) && businessTypeList.contains(flowInstance.getBusinessType())) {
            R<InvoiceRequireDTO> r = acrcHeadService.getRequireAndBizOrderList(businessId, SecurityConstants.INNER);
            if (Objects.nonNull(r) && R.isSuccess(r) && Objects.nonNull(r.getData())) {
                formData.setInvoiceRequire(r.getData().getRequire());
                formData.setInvoicePlatformBizOrderList(r.getData().getInvoicePlatformBizOrder());
                formData.setInvoiceProcParam(r.getData().getInvoiceProcParam());
                formData.setCustomerBizOrderCategory(r.getData().getCustomerBizOrderCategory());
            }
        }

        //查询审批任务历史信息
        List<FlowTaskInstance> taskHistoryList = taskHistoryService.queryTaskHistory(flowInstanceId);
        if (CollUtil.isNotEmpty(taskHistoryList)) {
            //将taskHistoryList组合为一个新的List<FormData.TurnoverDTO>
            List<FormData.TurnoverDTO> turnOvers = taskHistoryList.stream()
                    .map(taskHistory -> {
                        FormData.TurnoverDTO turnoverDTO = new FormData.TurnoverDTO();
                        //审批人
                        turnoverDTO.setApprover(taskHistory.getCompletedBy());
                        //任务创建时间
                        turnoverDTO.setTaskTime(taskHistory.getCreatedAt());
                        //节点名称
                        turnoverDTO.setBussNodeName(taskHistory.getTaskNodeName());
                        //审批时间
                        turnoverDTO.setApproveTime(taskHistory.getCompletedAt());
                        //审批结果
                        turnoverDTO.setApproveRes(taskHistory.getApproveResult());
                        //审批意见
                        turnoverDTO.setApproveComment(taskHistory.getApproveComments());
                        return turnoverDTO;
                    }).toList();
            formData.setTurnOver(turnOvers);
        }

        log.error("推送FOC单据信息: {}", JSONUtil.toJsonStr(formData));
        AjaxResult notifyFoc = remoteFopWorkService.notifyFocApprove(List.of(formData),
                SecurityConstants.INNER);
        if (notifyFoc.isError()) {
            throw new ServiceException(MsgPoolCode.E_SAVE_FLOW_CONTEXT.getMsg());
        }

        return notifyFoc;
    }

    /**
     * 获取节点信息
     *
     * @param businessId 单据号
     * @param taskId     任务ID
     * @return FlowNodeInfoVo 节点信息
     */
    @Override
    public FlowNodeInfoVo getNodeInfo(String businessId, String taskId) {
        //获取流程实例信息
        FlowInstance flowInstance = flowInstService.selectInstanceByBid(businessId);
        if (flowInstance == null) {
            return null;
        }

        String flowInstanceId = flowInstance.getFlowInstanceId();
        //获取单据节点信息, 无则查询历史信息
        if (StringUtils.isEmpty(taskId)) {
            return FlowUtils.getCurrentNodeUsePreview(flowServiceFactory,
                    flowInstanceId);
        } else {
            //2、获取历史节点信息, 无则空
            List<FlowTaskInstance> taskInstList = flowServiceFactory.getTaskHistoryService().getTaskInfo(
                    flowInstanceId, taskId);
            if (CollUtil.isNotEmpty(taskInstList)) {
                FlowTaskInstance taskInst = taskInstList.getFirst();
                FlowNodeInfoVo taskNode = new FlowNodeInfoVo();
                taskNode.setNodeId(taskInst.getTaskNodeId());
                taskNode.setNodeName(taskInst.getTaskNodeName());
                return taskNode;
            }
        }

        return null;
    }

    /**
     * 是否有权限审批当前节点
     *
     * @param flowInstanceId 流程号
     * @param nodeId         节点id
     * @return com.ruoyi.common.core.web.domain.AjaxResult
     * @author zhouming
     * @date 2024年10月17日 08:44
     */
    @Override
    public boolean hasAuthToApprove(String flowInstanceId, String nodeId) {
        if (StringUtils.isEmpty(flowInstanceId) || StringUtils.isEmpty(nodeId)) {
            return false;
        }

        //获取OA当前节点对应的审批人
        IOaService oaService = flowServiceFactory.getOaService();
        CurrentApproverResp approverResp = oaService.getCurrentApprover(flowInstanceId);
        if (approverResp == null || !approverResp.isSuccess()) {
            return false;
        }

        List<CurrentUser> approverList = approverResp.getCurrentUser();
        if (CollUtil.isEmpty(approverList)) {
            return false;
        }

        //OA返回的当前节点ID
        String currentNodeId = approverResp.getCurrentNodeId();
        if (!nodeId.equals(currentNodeId)) {
            return false;
        }

        //当前登录人是否是当前节点审批人
        String adAccount = SecurityUtils.getUsername();
        for (CurrentUser approver : approverList) {
            String approverAd = approver.getAd();
            if (StringUtils.compareIgnoreCase(adAccount, approverAd) == 0) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Map<String, Integer> countMobileAndPCTodo() {
        Map<String, Integer> fssc2CountMap = new HashMap<>();
        //1.先启一个线程获取2.0的待办数量
        String adAccount = SecurityUtils.getUsername();
        CompletableFuture<Void> fssc2Task = CompletableFuture.supplyAsync(
                () -> flowServiceFactory.getFssc2Service().getTodoCount(adAccount),
                flowTaskExecutor
        ).thenAccept(
                fssc2CountMap::putAll
        );

        Map<String, Integer> oaCountMap = new HashMap<>();
        FlowQueryVo queryVo = new FlowQueryVo();
        //再启一个线程获取OA接口查询3.0代办数量
        queryVo.setPageNum(1);
        String maxPageSize = flowServiceFactory.getRedisService().getCacheObject(CacheConstants.SYS_CONFIG_KEY + FlowConstant.OA_TODO_MAX_PAGE_SIZE);
        queryVo.setPageSize(Integer.parseInt(maxPageSize));
        CompletableFuture<Void> oaTask = CompletableFuture.supplyAsync(
                () -> todoList(queryVo, adAccount),
                flowTaskExecutor
        ).thenAccept(
                oaTodos -> {
                    List<FlowTodoVo> oaTodosRows = oaTodos.getRows();
                    if (CollUtil.isNotEmpty(oaTodosRows)) {
                        //设置是否支持移动审批
                        FlowUtils.buildMobileTodo(flowCfgNodeInfoService, flowCfgApprovePriorityService, oaTodosRows, adAccount);
                        Map<String, List<FlowTodoVo>> groupedTodo = oaTodosRows.stream()
                                .collect(Collectors.groupingBy(FlowTodoVo::getIsMobile));
                        List<FlowTodoVo> oaMobileTodos = groupedTodo.getOrDefault(CommonConstants.YES_FLAG, Collections.emptyList());
                        List<FlowTodoVo> oaPCTodos = groupedTodo.getOrDefault(CommonConstants.NO_FLAG, Collections.emptyList());
                        int mobileTodoCount = CollUtil.isNotEmpty(oaMobileTodos) ? oaMobileTodos.size() : 0;
                        int pcTodoCount = CollUtil.isNotEmpty(oaPCTodos) ? oaPCTodos.size() : 0;
                        oaCountMap.put("mobileCount", mobileTodoCount);
                        oaCountMap.put("pcCount", pcTodoCount);
                    }
                }
        );
        CompletableFuture.allOf(fssc2Task, oaTask).join();

        int mobileTodoCount = ObjectUtil.isNotNull(fssc2CountMap.get("mobileCount")) ? fssc2CountMap.get("mobileCount") : 0;
        int pcTodoCount = ObjectUtil.isNotNull(fssc2CountMap.get("pcCount")) ? fssc2CountMap.get("pcCount") : 0;

        mobileTodoCount += ObjectUtil.isNotNull(oaCountMap.get("mobileCount")) ? oaCountMap.get("mobileCount") : 0;
        pcTodoCount += ObjectUtil.isNotNull(oaCountMap.get("pcCount")) ? oaCountMap.get("pcCount") : 0;

        return Map.of("mobileTodoCount", mobileTodoCount, "pcTodoCount", pcTodoCount);
    }

    /**
     * 缓存当前任务节点ID
     *
     * @param businessId 单据号
     * @param taskNodeId 任务节点ID
     */
    private void cacheNodeId(String businessId, String taskNodeId) {

        Set<String> cacheSet = redisService.getCacheSet(CacheConstants.APPROVED_FLOW_TASK_KEY + businessId);
        if (CollUtil.isEmpty(cacheSet)) {
            synchronized (this) {
                cacheSet = redisService.getCacheSet(CacheConstants.APPROVED_FLOW_TASK_KEY + businessId);
                if (CollUtil.isEmpty(cacheSet)) {
                    cacheSet = new HashSet<>();
                }
            }
        }
        cacheSet.add(taskNodeId);
        redisService.setCacheSet(CacheConstants.APPROVED_FLOW_TASK_KEY + businessId, cacheSet);
        redisService.expire(CacheConstants.APPROVED_FLOW_TASK_KEY + businessId, 365, TimeUnit.DAYS);
    }

    @Override
    public Boolean addSign(FlowForwardReqVo reqVo) {
        if (null == reqVo.getRequestId()) {
            throw new ServiceException("流程编号不能为空");
        }

        List<String> addSignUsers = reqVo.getAddSignUsers();
        if (CollUtil.isEmpty(addSignUsers)) {
            throw new ServiceException("接收人不能为空");
        }

        // 意见征询
        reqVo.setForwardFlag(FlowForwardFlagEnum.OPINION.getValue());
        //获取OA当前节点对应的审批人
        IOaService oaService = flowServiceFactory.getOaService();
        Long userId = oaService.getUserInfo(SecurityUtils.getUsername());
        if (-1 == userId) {
            throw new ServiceException("加签人在OA系统不存在");
        }

        //可能存在多个，使用,分割
        List<Long> addSignOAUsers = new ArrayList<>();
        for (String addSignUser : addSignUsers) {
            Long addSignOAUser = oaService.getUserInfo(addSignUser);
            if (-1 == addSignOAUser) {
                throw new ServiceException(String.format("接收人%s在OA系统不存在", addSignUser));
            }

            addSignOAUsers.add(addSignOAUser);
        }

        String addSignOAUsersStr = addSignOAUsers.stream().map(String::valueOf).collect(Collectors.joining(FlowConstant.splitStr));
        reqVo.setUserId(userId.toString());
        reqVo.setForwardResourceIds(addSignOAUsersStr);
        // 调用接口
        FlowForwardRespVo respVo = oaService.forward(reqVo);
        if (!CommonConstants.SUCCESS.equals(respVo.getStatus())) {
            throw new ServiceException(StringUtils.isNotBlank(respVo.getMessage()) ? respVo.getMessage() : "加签失败");
        }
        return true;
    }
}

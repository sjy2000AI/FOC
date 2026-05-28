package cn.wilmar.flowable.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqOaBroadcastConfig;
import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult.CurrentOperatorNodeInfoDTO;
import cn.wilmar.flowable.api.domain.vo.FlowPreviewVo;
import cn.wilmar.flowable.api.domain.vo.FlowStartVo;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.common.constant.OAConstants;
import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.common.enums.OAErrorType;
import cn.wilmar.flowable.common.enums.OaApprovalResult;
import cn.wilmar.flowable.domain.FlowTaskInstance;
import cn.wilmar.flowable.domain.FormContext;
import cn.wilmar.flowable.domain.itportal.FlowInstanceDto;
import cn.wilmar.flowable.domain.itportal.FlowInstanceVo;
import cn.wilmar.flowable.domain.oa.*;
import cn.wilmar.flowable.domain.oa.WorkflowDto.WorkflowRequestInfo;
import cn.wilmar.flowable.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.listener.FlowEventMulticaster;
import cn.wilmar.flowable.mapper.FlowInstanceMapper;
import cn.wilmar.flowable.rabbitmq.OaBroadcastProducer;
import cn.wilmar.flowable.rabbitmq.WorkflowInvalidProducer;
import cn.wilmar.flowable.service.IFlowFormDataService;
import cn.wilmar.flowable.service.IFlowInstanceService;
import cn.wilmar.flowable.service.IOaService;
import cn.wilmar.flowable.service.ITaskHistoryService;
import cn.wilmar.flowable.util.CacheHelper;
import cn.wilmar.flowable.util.FlowUtils;
import cn.wilmar.flowable.util.FormConverter;
import cn.wilmar.flowable.util.RabbitMqUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.ProcessConstants.AppResult;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.datasource.annotation.Master;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import com.ruoyi.system.api.domain.SysDictData;
import com.ruoyi.system.api.domain.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <p>工作流流程实例管理<p>
 *
 * @author zhouming
 * @description 针对表【flow_instance】的数据库操作Service实现
 * @date 2024-03-18 13:13:20
 */
@Service
@Slf4j
public class FlowInstanceServiceImpl extends ServiceImpl<FlowInstanceMapper, FlowInstance>
        implements IFlowInstanceService {

    private final FlowInstanceMapper flowInstanceMapper;

    private final FlowServiceFactory flowServiceFactory;

    private final RemoteMdmSapBukrsService remoteMdmBukrsService;

    private final RedisService redisService;

    private final OaBroadcastProducer oaBroadcastProducer;

    private final WorkflowInvalidProducer workflowInvalidProducer;

    private final FlowEventMulticaster flowEventMulticaster;

    private final IFlowFormDataService flowFormDataService;

    @Autowired
    public FlowInstanceServiceImpl(FlowInstanceMapper flowInstanceMapper,
                                   FlowServiceFactory flowServiceFactory,
                                   RemoteMdmSapBukrsService remoteMdmSapBukrsService,
                                   RedisService redisService,
                                   OaBroadcastProducer oaBroadcastProducer,
                                   WorkflowInvalidProducer workflowInvalidProducer,
                                   FlowEventMulticaster flowEventMulticaster, IFlowFormDataService flowFormDataService) {
        this.flowInstanceMapper = flowInstanceMapper;
        this.flowServiceFactory = flowServiceFactory;
        this.remoteMdmBukrsService = remoteMdmSapBukrsService;
        this.redisService = redisService;
        this.oaBroadcastProducer = oaBroadcastProducer;
        this.workflowInvalidProducer = workflowInvalidProducer;
        this.flowEventMulticaster = flowEventMulticaster;
        this.flowFormDataService = flowFormDataService;
    }

    @Override
    public String startProc(FlowStartVo flowStartVo) {
        if (flowStartVo == null) {
            throw new ServiceException(MsgPoolCode.E_PARA_NULL.getMsg());
        }

        String businessId = flowStartVo.getBusinessId();
        //当前用户
        String createBy = flowStartVo.getCreateBy();
        final IOaService oaService = flowServiceFactory.getOaService();
        //发起人取单据传过来的创建人
        final Long userId = oaService.getUserInfo(createBy);
        log.error("startProc的createBy：{}, OA userId:：{}", createBy, userId);
        //如果返回-1，则代表该人员在OA中未找到；不允许发起流程
        if (OAConstants.OA_NOT_EXISTS_USER == userId) {
            throw new ServiceException(MsgPoolCode.E_OA_USER_NOT_FOUND.getMsg(createBy));
        }

        //1、获取单据信息
        IFlowFormDataService flowFormDataService = flowServiceFactory.getFlowFormDataService();
        FlowFormData flowFormData = flowFormDataService.getMasterDataByBid(businessId);
        if (flowFormData == null) {
            log.error("流程表单的公共数据和流程参数为空，单据号{}", businessId);
        }

        //2、赋值流程基本信息
        final FlowInstance flowInstance = FlowUtils.builderFlowStartVo2Dao(flowServiceFactory,
                flowStartVo, flowFormData);
        //推送数据root节点
        WorkflowDto workflowDto = new WorkflowDto();
        workflowDto.setUserId(userId);
        //审批流基本信息
        String flowDefId = flowInstance.getFlowDefId();
        WorkflowBaseInfo workflowBaseInfo = WorkflowBaseInfo.builder().workflowId(flowDefId).build();
        //审批流请求信息
        WorkflowRequestInfo workflowRequestInfo = new WorkflowRequestInfo();
        workflowRequestInfo.setRequestName(flowInstance.getFlowDisplayName());
        workflowRequestInfo.setWorkflowBaseInfo(workflowBaseInfo);
        //单据主表字段赋值
        List<WorkflowTableField> fieldsList = FormConverter.getFlowStarField(flowServiceFactory,
                flowStartVo, flowFormData);
        WorkflowMainTableInfo.RequestRecord requestRecord = new WorkflowMainTableInfo.RequestRecord();
        requestRecord.setWorkflowRequestTableFields(fieldsList);
        WorkflowMainTableInfo mainTableInfo = new WorkflowMainTableInfo();
        mainTableInfo.setRequestRecords(List.of(requestRecord));
        workflowRequestInfo.setWorkflowMainTableInfo(mainTableInfo);
        workflowDto.setWorkflowRequestInfo(workflowRequestInfo);
        //4、推送OA启动流程
        final String createFlowRes = oaService.createWorkFlow(workflowDto);
        final Optional<OAErrorType> oaErrorType = Arrays.stream(OAErrorType.values())
                .filter(type -> type.getResult().equals(createFlowRes))
                .findFirst();
        //发起流程OA返回明确错误, 直接将错误消息返回; 删除缓存
        String unknownFlowCacheKey = CacheHelper.getUnknownFlowCacheKey(businessId);
        if (oaErrorType.isPresent()) {
            redisService.deleteObject(unknownFlowCacheKey);
            throw new ServiceException(oaErrorType.get().getMsg());
        }

        /*
         * OA返回的不是整数表示失败
         * 旧逻辑：超时先将单据号、状态存入redis; 删除草稿时校验不能删除；流程发起成功移除
         * 新逻辑：超时直接调用OA接口删除流程, 后续重新发起流程重新生成流程号(异步) 2024年11月13日 11:01
         */
        if (!StringUtils.isNumeric(createFlowRes)) {
            oaService.cancelWorkFlow(businessId, flowDefId);
            throw new ServiceException(MsgPoolCode.E_START_FLOW.getMsg());
        } else {
            redisService.deleteObject(unknownFlowCacheKey);
        }

        //5、返回成功保存流程实例表
        flowInstance.setFlowInstanceId(createFlowRes);
        boolean addProcInstRe = save(flowInstance);
        if (!addProcInstRe) {
            throw new ServiceException(MsgPoolCode.E_START_FLOW.getMsg());
        }

        return createFlowRes;
    }

    @Override
    @Transactional(rollbackFor = {Exception.class})
    public String startProcWithFormData(FlowStartVo flowStartVo) {
        FlowFormData flowFormData = flowStartVo.getFlowFormData();
        if (Objects.nonNull(flowFormData)) {
            FlowFormData formData = flowFormDataService.getByBusinessId(flowFormData.getBusinessId());
            if (null != formData && formData.getId() > 0) {
                //存在数据则更新
                flowFormData.setId(formData.getId());
            }
            flowFormDataService.saveOrUpdate(flowFormData);
        }
        return this.startProc(flowStartVo);
    }

    @Override
    @Slave
    public List<FlowInstance> getProcInstByIds(List<String> instanceIds) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partition = ListUtil.partition(instanceIds, 1000);
        // 创建LambdaQueryWrapper对象
        LambdaQueryWrapper<FlowInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(o -> partition.forEach(sublist -> o.or().in(FlowInstance::getFlowInstanceId, sublist)));

        // 执行查询
        return flowInstanceMapper.selectList(queryWrapper);
    }

    @Override
    @Slave
    public List<FlowInstance> getProcInstByBIds(String[] businessIds) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partition = ListUtil.partition(Arrays.asList(businessIds), 1000);
        // 创建LambdaQueryWrapper对象
        LambdaQueryWrapper<FlowInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(o -> partition.forEach(sublist -> o.or().in(FlowInstance::getBusinessId, sublist)));

        // 执行查询
        return flowInstanceMapper.selectList(queryWrapper);
    }

    @Override
    @Slave
    public String getStatus(String businessId) {
        LambdaQueryWrapper<FlowInstance> queryWrapper = new LambdaQueryWrapper<>();
        //根据businessId查询
        queryWrapper.eq(FlowInstance::getBusinessId, businessId);
        //查询status字段
        queryWrapper.select(FlowInstance::getStatus);
        //执行查询，并获取结果集中的第一个对象
        final FlowInstance flowInstance = flowInstanceMapper.selectOne(queryWrapper);
        if (flowInstance == null) {
            throw new ServiceException(MsgPoolCode.E_PROC_DATA_NULL.getMsg());
        }

        return flowInstance.getStatus();
    }

    /**
     * @param flowInstanceId 流程号
     * @return 流程提交次数
     * @MethodName getSubmitRound
     * @description 根据单据号查询流程提交次数
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    @Override
    public Integer getSubmitRound(String flowInstanceId) {
        LambdaQueryWrapper<FlowInstance> queryWrapper = new LambdaQueryWrapper<>();
        //根据businessId查询
        queryWrapper.eq(FlowInstance::getFlowInstanceId, flowInstanceId);
        //查询submitRound字段
        queryWrapper.select(FlowInstance::getSubmitRound);
        //执行查询，并获取结果集中的第一个对象
        FlowInstance flowInstance = flowInstanceMapper.selectOne(queryWrapper);
        return flowInstance != null ? flowInstance.getSubmitRound() : 0;
    }

    @Override
    @Slave
    public String getStatusByPid(String flowInstanceId) {
        LambdaQueryWrapper<FlowInstance> queryWrapper = new LambdaQueryWrapper<>();
        //根据businessId查询
        queryWrapper.eq(FlowInstance::getFlowInstanceId, flowInstanceId);
        //查询status字段
        queryWrapper.select(FlowInstance::getStatus);
        //执行查询，并获取结果集中的第一个对象
        final FlowInstance flowInstance = flowInstanceMapper.selectOne(queryWrapper);
        if (flowInstance == null) {
            throw new ServiceException(MsgPoolCode.E_PROC_DATA_NULL.getMsg());
        }

        return flowInstance.getStatus();
    }

    @Override
    @Slave
    public FlowInstance selectInstanceByBid(String businessId) {
        LambdaQueryWrapper<FlowInstance> queryWrapper = new LambdaQueryWrapper<>();
        //根据businessId查询
        queryWrapper.eq(FlowInstance::getBusinessId, businessId);
        //执行查询，并获取结果集中的第一个对象
        FlowInstance flowInstance = flowInstanceMapper.selectOne(queryWrapper);
        //单据类型描述
        final Map<String, SysDictData> formTyeeMap = CacheHelper.loadDictMap(flowServiceFactory.getRedisService(),
                FlowConstant.FORM_TYPE);
        if (flowInstance != null) {
            flowInstance.setFormCodeTxt(CacheHelper.getDictDesc(formTyeeMap, flowInstance.getFormCode()));
        }

        return flowInstance;
    }

    /**
     * @param instanceId 流程号
     * @return 流程数据
     * @throws ServiceException 流程实例数据为空！
     * @MethodName getInstanceByFlowId
     * @description 根据流程号查询流程数据
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    @Override
    @Master
    public FlowInstance getInstanceByFlowId(String instanceId) {
        LambdaQueryWrapper<FlowInstance> queryWrapper = new LambdaQueryWrapper<>();
        //instanceId
        queryWrapper.eq(FlowInstance::getFlowInstanceId, instanceId);
        //执行查询，并获取结果集中的第一个对象
        FlowInstance flowInstance = flowInstanceMapper.selectOne(queryWrapper);
        //单据类型描述
        final Map<String, SysDictData> formTyeeMap = CacheHelper.loadDictMap(flowServiceFactory.getRedisService(),
                FlowConstant.FORM_TYPE);
        if (flowInstance != null) {
            flowInstance.setFormCodeTxt(CacheHelper.getDictDesc(formTyeeMap, flowInstance.getFormCode()));
        }

        return flowInstance;
    }

    /**
     * @param instanceId 流程号
     * @return 流程数据
     * @throws ServiceException 流程实例数据为空！
     * @MethodName selectInstanceById
     * @description 根据流程号查询流程数据
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    @Override
    @Master
    public FlowInstance selectInstanceById(String instanceId) {
        LambdaQueryWrapper<FlowInstance> queryWrapper = new LambdaQueryWrapper<>();
        //instanceId
        queryWrapper.eq(FlowInstance::getFlowInstanceId, instanceId);
        //执行查询，并获取结果集中的第一个对象
        final FlowInstance flowInstance = flowInstanceMapper.selectOne(queryWrapper);
        if (flowInstance == null) {
            throw new ServiceException(MsgPoolCode.E_PROC_DATA_NULL.getMsg());
        }

        return flowInstance;
    }

    /**
     * @param queryVo 查询参数
     * @return 流程数据
     * @MethodName getMyProcess
     * @description 获取登录人申请的流程
     * @author zhoum
     * @date 2024年3月17日 10:45
     */
    @Override
    public List<FlowInstance> getMyProcess(FlowQueryVo queryVo) {
        //申请人、创建人
        SysUser sysUser = FlowUtils.getLoggedSysUser(flowServiceFactory.getRemoteUserService());
        final String adAccount = sysUser.getUserName();
        //流程号
        final String instanceId = queryVo.getFlowInstanceId();
        //单据号
        final String businessId = queryVo.getBusinessId();
        //公司
        String bukrs = queryVo.getBukrs();
        //流程描述
        String flowDisplayName = queryVo.getFlowDisplayName();
        //单据编码名称
        final String formCode = queryVo.getFormCode();
        //业务类型
        String businessType = queryVo.getBusinessType();
        //提单人
        String createBy = queryVo.getCreateBy();
        //流程提交时间从
        Date workflowCreateFrom = queryVo.getWorkflowCreateTimeFrom();
        //流程提交时间至
        Date workflowCreateTo = queryVo.getWorkflowCreateTimeTo();
        //流程状态
        String status = queryVo.getStatus();
        // 执行查询
        List<FlowInstance> flowInstances = flowInstanceMapper.selectList(
                new LambdaQueryWrapper<FlowInstance>()
                        .eq(StringUtils.isNotBlank(adAccount), FlowInstance::getApplicant, adAccount)
                        .eq(StringUtils.isNotBlank(instanceId), FlowInstance::getFlowInstanceId, instanceId)
                        .eq(StringUtils.isNotBlank(businessId), FlowInstance::getBusinessId, businessId)
                        .eq(StringUtils.isNotBlank(formCode), FlowInstance::getFormCode, formCode)
                        .eq(StringUtils.isNotBlank(bukrs), FlowInstance::getBukrs, bukrs)
                        .like(StringUtils.isNotBlank(flowDisplayName), FlowInstance::getFlowDisplayName, flowDisplayName)
                        .eq(StringUtils.isNotBlank(createBy), FlowInstance::getCreateBy, createBy)
                        .eq(StringUtils.isNotBlank(status), FlowInstance::getStatus, status)
                        .eq(StringUtils.isNotBlank(businessType), FlowInstance::getBusinessType, businessType)
                        .between(workflowCreateFrom != null && workflowCreateTo != null,
                                FlowInstance::getCreateTime, workflowCreateFrom, workflowCreateTo)
                        //倒序
                        .orderByDesc(FlowInstance::getCreateTime)
        );
        if (CollUtil.isEmpty(flowInstances)) {
            return flowInstances;
        }

        //流程状态
        Map<String, SysDictData> statusDicMap = CacheHelper.loadDictMap(redisService, FlowConstant.FLOW_STATUS);
        //公司描述
        final Map<String, String> bukrsMap = CacheHelper.loadBukrsMap(remoteMdmBukrsService);
        //单据类型描述
        final Map<String, SysDictData> formTyeeMap = CacheHelper.loadDictMap(redisService,
                FlowConstant.FORM_TYPE);
        //我的申请列表
        flowInstances.forEach(element -> {
            //流程状态
            element.setStatusTxt(statusDicMap.get(element.getStatus()).getDictLabel());
            //公司描述
            element.setBukrsTxt(bukrsMap.get(element.getBukrs()));
            //单据类型描述
            element.setFormCodeTxt(CacheHelper.getDictDesc(formTyeeMap, element.getFormCode()));
        });

        return flowInstances;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean completeWorkflow(FlowTaskResult taskResult) {
        String flowInstanceId = taskResult.getOaRequestId();
        CurrentOperatorNodeInfoDTO currentNodeInfo = taskResult.getCurrentOperatorNodeInfo();
        //更新流程状态
        FlowInstance flowInstance = new FlowInstance();
        flowInstance.setFlowInstanceId(flowInstanceId);
        if (OaApprovalResult.FINISH.getCode().equals(currentNodeInfo.getAction())) {
            flowInstance.setStatus(ProcessConstants.Status.COMPLETED.getState());
        } else if (OaApprovalResult.REJECT.getCode().equals(currentNodeInfo.getAction())) {
            flowInstance.setStatus(ProcessConstants.Status.CANCELED.getState());
        }

        //完成时间
        flowInstance.setCompletedTime(DateUtil.date());
        boolean result = super.updateById(flowInstance);
        //流程状态更新成功推送审核完成通知
        if (result) {
            RabbitMqUtil.produceOaBroadcast(oaBroadcastProducer, taskResult,
                    RabbitmqOaBroadcastConfig.ROUTING_KEY_WX_NOTIFICATION);
        }

        flowInstance = super.getById(flowInstanceId);
        if (Objects.nonNull(flowInstance) && StringUtils.isNotBlank(flowInstance.getBusinessId())) {
            // 清除缓存
            redisService.deleteObject(CacheConstants.APPROVED_FLOW_TASK_KEY + flowInstance.getBusinessId());
        }
        return result;
    }

    /**
     * @param flowInstanceId 单据号
     * @MethodName submitProcById
     * @description 提交OA工作流
     * @author zhoum
     * @date 2024年4月21日 12:25
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void submitProcById(String flowInstanceId) {
        //获取流程实例
        final FlowInstance flowInstance = selectInstanceById(flowInstanceId);
        //2、更新流程状态审批中、流程标题
        flowInstance.setStatus(ProcessConstants.Status.IN_PROCESS.getState());
        boolean updatedProc = updateById(flowInstance);
        if (!updatedProc) {
            throw new ServiceException(MsgPoolCode.E_UPDATE_FLOW.getMsg());
        }

        //2、更新task表记录
        ITaskHistoryService taskHistoryService = flowServiceFactory.getTaskHistoryService();
        FlowTaskInstance taskInstance = FlowUtils.buildApplHisTask(flowServiceFactory, flowInstance);
        taskInstance.setApproveResult(ProcessConstants.AppResult.S.getState());
        taskInstance.setAction(ProcessConstants.Action.SUBMIT.getState());
        final boolean addedTaskRes = taskHistoryService.addTaskInstance(taskInstance);
        if (!addedTaskRes) {
            throw new ServiceException(MsgPoolCode.E_TASK_SAVE.getMsg());
        }

        //3、调用OA提交接口, 返回失败回滚
        //当前用户
        String adAccount = SecurityUtils.getUsername();
        final IOaService oaService = flowServiceFactory.getOaService();
        final Long userId = oaService.getUserInfo(adAccount);
        SubmitFlowRequest submitFlow = new SubmitFlowRequest();
        submitFlow.setUserId(userId);
        submitFlow.setRequestId(flowInstanceId);
        submitFlow.setType(OAConstants.WORKFLOW_TYPE_SUBMIT);
        submitFlow.setWorkflowBaseInfo(flowInstance.getFlowDefId());
        //获取单据信息
        String businessId = flowInstance.getBusinessId();
        IFlowFormDataService flowFormDataService = flowServiceFactory.getFlowFormDataService();
        FlowFormData flowFormData = flowFormDataService.getMasterDataByBid(businessId);
        //单据数据
        List<WorkflowTableField> tableFields = FormConverter.getFlowOaField(flowFormData);
        WorkflowMainTableInfo.RequestRecord requestRecord = new WorkflowMainTableInfo.RequestRecord();
        requestRecord.setWorkflowRequestTableFields(tableFields);
        WorkflowMainTableInfo mainTableInfo = new WorkflowMainTableInfo();
        mainTableInfo.setRequestRecords(List.of(requestRecord));
        submitFlow.getWorkflowRequestInfo().setWorkflowMainTableInfo(mainTableInfo);
        final String submitFlowRes = oaService.submitWorkFlow(submitFlow);
        if (!OAConstants.WORKFLOW_SUBMIT_SUCCESS.equals(submitFlowRes)) {
            throw new ServiceException(MsgPoolCode.E_SUBMIT_FLOW.getMsg());
        }
    }

    /**
     * 取消流程
     *
     * @param taskVo 任务参数
     * @return boolean
     * @author zhoum
     * @date 2024年4月23日 15:37
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean cancelWorkflow(FlowTaskVo taskVo) {
        String flowInstanceId = taskVo.getFlowInstanceId();
        //已进入共享的单据不允许作废
        FormContext formContext = flowServiceFactory.getFlowCtxService().selectInstanceById(flowInstanceId);
        if (formContext != null && ProcessConstants.NodeType.ACCOUNT_TASK.getState().equals(formContext.getTaskNodeType())) {
            throw new ServiceException(MsgPoolCode.E_CANCEL_FOC_FLOW.getMsg());
        }

        //获取流程实例
        final FlowInstance flowInstance = selectInstanceById(flowInstanceId);
        //通知表单服务 zhoum 2024年11月8日 11:03
        R<String> cancelEventRes = flowEventMulticaster.cancel(flowInstance);
        if (Constants.SUCCESS != cancelEventRes.getCode()) {
            throw new ServiceException(cancelEventRes.getMsg());
        }

        //更新流程作废状态、时间
        flowInstance.setStatus(ProcessConstants.Status.CANCELED.getState());
        flowInstance.setCanceledTime(DateUtil.date());
        final boolean updatedProc = updateById(flowInstance);
        if (!updatedProc) {
            throw new ServiceException(MsgPoolCode.E_UPDATE_FLOW.getMsg());
        }

        //增加作废记录
        final FlowTaskInstance taskInstance = FlowUtils.buildCancelHisTask(flowServiceFactory, flowInstance, taskVo);
        boolean addedTaskRes = flowServiceFactory.getTaskHistoryService().addTaskInstance(taskInstance);
        if (!addedTaskRes) {
            throw new ServiceException(MsgPoolCode.E_TASK_SAVE.getMsg());
        }

        //删除流程
        boolean cancelWorkFlow = flowServiceFactory.getOaService().cancelWorkFlow(flowInstanceId);
        if (!cancelWorkFlow) {
            throw new ServiceException(MsgPoolCode.E_UPDATE_FLOW.getMsg());
        }

        // 推送流程作废MQ
        RabbitMqUtil.produceWorkflowInvalid(workflowInvalidProducer, taskVo);
        return true;
    }

    /**
     * 获取审批历史; OA流程预测数据 + 3.0记录的任务 = 前端显示数据
     * 1、3.0自己记录的审批历史
     * 2、OA预测接口返回的审批信息
     *
     * @param flowInstanceId 流程ID
     * @return List<FlowPreviewVo> 组装后的流程预测数据
     */
    @Override
    public List<FlowPreviewVo> previewWorkflow(String flowInstanceId) {
        List<FlowPreviewVo> previewTasks = new ArrayList<>();
        if (StringUtils.isEmpty(flowInstanceId)) {
            return previewTasks;
        }

        //增加申请人节点审批信息
        FlowInstance flowInstance = flowInstanceMapper.selectOne(
                Wrappers.<FlowInstance>lambdaQuery()
                        .eq(FlowInstance::getFlowInstanceId, flowInstanceId));
        if (null != flowInstance) {
            FlowPreviewVo previewVo = new FlowPreviewVo();
            previewVo.setFlowInstanceId(flowInstanceId);
            previewVo.setCompletedBy(flowInstance.getCreateBy());
            previewVo.setCompletedByTxt(flowInstance.getCreateByTxt());
            previewVo.setCreatedAt(flowInstance.getCreateTime());
            previewVo.setCompletedAt(flowInstance.getCreateTime());
            previewVo.setApproveResult(AppResult.Y.getState());
            previewVo.setApproveResultTxt("提交单据");
            previewVo.setTaskNodeType(OAConstants.NODE_TYPE_PASSE);
            previewVo.setTaskNodeId(FlowConstant.APPL_TASK_NODE);
            previewVo.setTaskNodeName(FlowConstant.APPL_TASK_NODE_NAME);
            previewTasks.add(previewVo);
        }
        //1、因为流程预测没有taskId, 多轮匹配无法和3.0记录的匹配；已经过节点使用3.0自己记录的
        List<FlowTaskInstance> taskHisList = flowServiceFactory.getTaskHistoryService().queryTaskHistory(flowInstanceId);
        Map<String, FlowPreviewVo> mergeTaskMap = new HashMap<>();
        taskHisList.forEach(element -> {
            FlowPreviewVo previewVo = new FlowPreviewVo();
            previewVo.setFlowInstanceId(flowInstanceId);
            previewVo.setTaskNodeId(element.getTaskNodeId());
            previewVo.setTaskNodeName(element.getTaskNodeName());
            String action = element.getAction();
            //加签待办的审批
            if (ProcessConstants.Action.ADD_SIGN_AGREE.getState().equals(action)) {
                previewVo.setTaskNodeName(element.getTaskNodeName() + "（加签）");
            }
            //审批结果、描述
            String approveResult = element.getApproveResult();
            previewVo.setApproveResult(approveResult);
            if (ProcessConstants.Action.ADD_SIGN_AGREE.getState().equals(action)) {
                //加签待办的审批
                previewVo.setApproveResultTxt(MsgPoolCode.T_FLOW_ADD_SIGN_AGREE.getMsg());
            } else {
                previewVo.setApproveResultTxt(AppResult.getName(approveResult));
            }
            //审批失效(前端计算)
            previewVo.setCreatedAt(element.getCreatedAt());
            previewVo.setCompletedAt(element.getCompletedAt());
            previewVo.setApproveComments(element.getApproveComments());
            previewVo.setTaskNodeType(OAConstants.NODE_TYPE_PASSE);
            //代理人
            previewVo.setAgentBy(element.getAgentBy());
            previewVo.setAgentByTxt(element.getAgentByTxt());
            //完成人
            String completedBy = previewVo.getCompletedBy();
            String completedByTxt = element.getCompletedByTxt();
            previewVo.setCompletedBy(completedBy);
            previewVo.setCompletedByTxt(completedByTxt);
            //根据taskNode, action、 submitRound分组
            String taskNodeId = element.getTaskNodeId();
            Integer submitRound = element.getSubmitRound();
            String groupKey = StringUtils.join(taskNodeId, action, submitRound);
            if (ProcessConstants.Action.AUTO_APPR.getState().equals(action)
                    || ProcessConstants.Action.CC.getState().equals(action)) {
                FlowPreviewVo mergeTask = mergeTaskMap.get(groupKey);
                if (mergeTask != null) {
                    mergeTask.setCompletedBy(StringUtils.join(Arrays.asList(mergeTask.getCompletedBy(), completedBy), OAConstants.MULTIPLE_JOINER));
                    mergeTask.setCompletedByTxt(StringUtils.join(Arrays.asList(mergeTask.getCompletedByTxt(), completedByTxt), OAConstants.MULTIPLE_JOINER));
                } else {
                    mergeTaskMap.put(groupKey, previewVo);
                    previewTasks.add(previewVo);
                }
            } else {
                previewTasks.add(previewVo);
            }
        });

        //2、OA预测接口返回的审批信息
        IOaService oaService = flowServiceFactory.getOaService();
        List<PreviewFlowNodeInfo> previewNodeInfos = oaService.previewWorkFlow(flowInstanceId);
        if (CollUtil.isEmpty(previewNodeInfos)) {
            return previewTasks;
        }

        //获取当前流程状态
        String procStatus = getStatusByPid(flowInstanceId);
        for (PreviewFlowNodeInfo nodeInfoEle : previewNodeInfos) {
            //节点类型 0--已经经过的节点 1--当前节点 3--预测的
            final Integer nodeType = nodeInfoEle.getNodeType();
            //1、历史节点
            if (OAConstants.NODE_TYPE_PASSE.equals(nodeType)) {
                continue;
            }

            //操作人
            List<PreviewFlowNodeInfo.OperatorInfo> operatorInfos = nodeInfoEle.getOperatorInfo();
            String operator = operatorInfos.stream().map(info -> {
                String loginId = info.getLoginId();
                String agentId = info.getAgentLoginId();
                // 两个字段都为空或null，则返回null，之后会被filter过滤掉
                if (StringUtils.isEmpty(loginId) && StringUtils.isEmpty(agentId)) {
                    return null;
                } else if (StringUtils.isNotEmpty(loginId) && StringUtils.isNotEmpty(agentId)) {
                    return StringUtils.join(Arrays.asList(loginId, agentId), "->");
                } else {
                    return loginId;
                }
            }).filter(Objects::nonNull).distinct().collect(Collectors.joining(OAConstants.MULTIPLE_JOINER));

            String operatorName = operatorInfos.stream().map(info -> {
                String loginName = info.getOperatorName();
                String agentName = info.getAgentOperatorName();
                // 两个字段都为空或null，则返回null，之后会被filter过滤掉
                if (StringUtils.isEmpty(loginName) && StringUtils.isEmpty(agentName)) {
                    return null;
                } else if (StringUtils.isNotEmpty(loginName) && StringUtils.isNotEmpty(agentName)) {
                    return StringUtils.join(Arrays.asList(loginName, agentName), "->");
                } else {
                    return loginName;
                }

            }).filter(Objects::nonNull).distinct().collect(Collectors.joining(OAConstants.MULTIPLE_JOINER));

            //组装数据
            FlowPreviewVo previewVo = new FlowPreviewVo();
            previewVo.setFlowInstanceId(flowInstanceId);
            previewVo.setTaskNodeId(nodeInfoEle.getNodeId());
            previewVo.setTaskNodeName(nodeInfoEle.getNodeName());
            previewVo.setCompletedBy(operator);
            previewVo.setCompletedByTxt(operatorName);
            previewVo.setTaskNodeType(nodeType);
            //2、当前节点
            if (OAConstants.NODE_TYPE_CURRENT.equals(nodeType)) {
                previewVo.setApproveResultTxt(MsgPoolCode.T_FLOW_PREVIEW_CURRENT.getMsg());
            }

            //3、归档节点
            if (OAConstants.NODE_TYPE_ARCHIVE.equals(nodeType)) {
                previewVo.setApproveResultTxt(MsgPoolCode.T_FLOW_PREVIEW_ARCHIVE.getMsg());
            }

            previewTasks.add(previewVo);
        }

        return previewTasks;
    }

    @Slave
    @Override
    public List<FlowInstanceDto> getFlowInstanceInfo(FlowInstanceVo flowInstanceVo) {
        List<FlowInstance> resultList = this.lambdaQuery()
                .and(qw -> qw.ge(FlowInstance::getCreateTime, flowInstanceVo.getBeginUpdateTime())
                        .or()
                        .ge(FlowInstance::getCompletedTime, flowInstanceVo.getBeginUpdateTime())
                        .or()
                        .ge(FlowInstance::getCanceledTime, flowInstanceVo.getBeginUpdateTime()))
                .in(CollUtil.isNotEmpty(flowInstanceVo.getFlowDefIdList()), FlowInstance::getFlowDefId,
                        flowInstanceVo.getFlowDefIdList())
                .list();
        //resultList不为空，则进行转换
        return CollUtil.isNotEmpty(resultList) ? resultList.stream().map(m -> FlowInstanceDto.builder()
                .flowInstanceId(m.getFlowInstanceId())
                .flowDefId(m.getFlowDefId())
                .title(m.getFormName())
                .applyUser(m.getApplicant())
                .billId(m.getBusinessId())
                .billNo(m.getBusinessId())
                .flowStatus(m.getStatus())
                .summary(m.getFlowDisplayName())
                .createTime(m.getCreateTime())
                .updateTime(CollUtil.max(
                        Stream.of(m.getCreateTime(), m.getCompletedTime(), m.getCanceledTime()).filter(Objects::nonNull).toList()
                ))
                .build()).toList() : ListUtil.empty();
    }
}




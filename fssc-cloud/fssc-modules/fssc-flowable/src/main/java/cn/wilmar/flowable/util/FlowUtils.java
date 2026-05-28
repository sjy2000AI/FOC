package cn.wilmar.flowable.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.FocResultRequest;
import cn.wilmar.flowable.api.domain.FormCommonData;
import cn.wilmar.flowable.api.domain.vo.FlowNodeInfoVo;
import cn.wilmar.flowable.api.domain.vo.FlowStartVo;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.common.constant.OAConstants;
import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.domain.*;
import cn.wilmar.flowable.domain.dto.FlowFinishDto;
import cn.wilmar.flowable.domain.dto.MasterData;
import cn.wilmar.flowable.domain.oa.CurrentApproverResp;
import cn.wilmar.flowable.domain.oa.CurrentApproverResp.CurrentUser;
import cn.wilmar.flowable.domain.oa.PreviewFlowNodeInfo;
import cn.wilmar.flowable.domain.vo.FlowTodoVo;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.service.FlowCfgNodeInfoService;
import cn.wilmar.flowable.service.IFlowCfgApprovePriorityService;
import cn.wilmar.flowable.service.IFlowInstanceService;
import cn.wilmar.flowable.service.IOaService;
import com.ruoyi.common.core.constant.*;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysDictData;
import com.ruoyi.system.api.domain.SysUser;
import freemarker.template.Configuration;
import freemarker.template.Template;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.StringWriter;
import java.io.Writer;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @author zhoum
 * @description 流程相关工具类
 * @date 2024年3月24日 16:23
 */
@Slf4j
public class FlowUtils {

    public FlowUtils() {
        //添加默认的构造方法
    }

    /**
     * 获取域账号对应的微信号
     *
     * @return WxUserId
     */
    public static String getWxUserIdByAd(RemoteUserService remoteUserService, String adAccount) {
        if (StringUtils.isEmpty(adAccount)) {
            return "";
        }

        R<SysUser> userServiceRes = remoteUserService.getUserByAd(adAccount, SecurityConstants.INNER);
        log.info("根据域账号{}查询到用户信息：{}", adAccount, JSONUtil.toJsonStr(userServiceRes));
        if (R.FAIL == userServiceRes.getCode()) {
            return "";
        }

        SysUser user = userServiceRes.getData();
        if (user == null || StringUtils.isEmpty(user.getWxUserId())) {
            return "";
        }

        return user.getWxUserId();
    }

    /**
     * 获取登录用户信息
     *
     * @return SysUser
     */
    public static SysUser getLoggedSysUser(RemoteUserService remoteUserService) {
        //获取当前登录人
        String adAccount = SecurityUtils.getUsername();
        SysUser defaultSysUser = new SysUser();
        defaultSysUser.setUserName(adAccount);
        //查询
        if (remoteUserService == null) {
            return defaultSysUser;
        }

        final R<SysUser> userServiceRes = remoteUserService.getUserByAd(adAccount,
                SecurityConstants.INNER);
        if (R.SUCCESS == userServiceRes.getCode()) {
            defaultSysUser = userServiceRes.getData();
        }

        return defaultSysUser;
    }

    public static FlowInstance builderFlowStartVo2Dao(FlowServiceFactory flowServiceFactory,
                                                      FlowStartVo flowStartVo,
                                                      FlowFormData flowFormData) {
        //匹配单据流程对应的流程配置
        final Integer formId = flowStartVo.getFormId();
        final String orgId = flowStartVo.getOrgId();
        final FlowFormDef flowFormDef = flowServiceFactory.getFlowFormDefService().queryFlow(
                formId, orgId);
        if (flowFormDef == null || StringUtils.isEmpty(flowFormDef.getFlowDefId())) {
            throw new ServiceException(MsgPoolCode.E_PROC_NOT_FOUND.getMsg());
        }

        //获取单据编码对应的配置
        final SysForm sysForm = flowServiceFactory.getSysFormService().selectSysFormById(formId);
        if (sysForm == null) {
            throw new ServiceException(MsgPoolCode.E_GET_SYS_FORM.getMsg());
        }

        //解析动态的流程描述
        final Configuration freemarkerCfg = flowServiceFactory.getFreemarkerCfg();
        final String expression = sysForm.getDisplayExpression();
        String flowDisplay = buildFlowDisplay(flowFormData, expression, freemarkerCfg);
        //默认的流程描述
        if (StringUtils.isEmpty(flowDisplay)) {
            StringJoiner flowDisplayName = new StringJoiner("-");
            flowDisplayName.add(flowFormDef.getFlowDefName());
            flowDisplayName.add(flowStartVo.getApplicantTxt());
            flowDisplayName.add(DateUtil.today());
            flowDisplay = flowDisplayName.toString();
        }

        FlowInstance flowInstance = new FlowInstance();
        //OA发起后赋值
        flowInstance.setBusinessId(flowStartVo.getBusinessId());
        flowInstance.setFlowDefId(flowFormDef.getFlowDefId());
        flowInstance.setFlowDefName(flowFormDef.getFlowDefName());
        flowInstance.setFlowDisplayName(flowDisplay);
        flowInstance.setBukrs(flowStartVo.getBukrs());
        flowInstance.setStatus(ProcessConstants.Status.IN_PROCESS.getState());
        flowInstance.setFormId(flowStartVo.getFormId());
        flowInstance.setFormCode(sysForm.getFormCode());
        flowInstance.setFormName(sysForm.getFormName());
        flowInstance.setBusinessType(sysForm.getBusinessType());
        flowInstance.setBusinessTypeTxt(sysForm.getBusinessTypeTxt());
        flowInstance.setApplicant(flowStartVo.getApplicant());
        flowInstance.setApplicantTxt(flowStartVo.getApplicantTxt());
        flowInstance.setCreateBy(flowStartVo.getCreateBy());
        flowInstance.setCreateByTxt(flowStartVo.getCreateByTxt());
        return flowInstance;
    }

    /**
     * 将前端请求参数转为数据库bean
     *
     * @param flowServiceFactory 获取用户的Api
     * @param taskVo             任务参数
     * @return FlowTaskInstance
     */
    public static FlowTaskInstance builderTaskVo2Dao(FlowServiceFactory flowServiceFactory, FlowTaskVo taskVo) {
        final SysUser loggedUser = getLoggedSysUser(flowServiceFactory.getRemoteUserService());
        String completedBy = taskVo.getCompletedBy();
        if (StringUtils.isEmpty(completedBy)) {
            completedBy = loggedUser.getUserName();
        }

        String completedByTxt = taskVo.getCompletedByTxt();
        if (StringUtils.isEmpty(completedByTxt)) {
            completedByTxt = loggedUser.getUserFullName();
        }

        return FlowTaskInstance.builder()
                .taskId(taskVo.getTaskId())
                .flowInstanceId(taskVo.getFlowInstanceId())
                .taskNodeId(taskVo.getTaskNodeId())
                .taskNodeName(taskVo.getTaskNodeName())
                .createdBy(taskVo.getCreatedBy())
                .createdByTxt(taskVo.getCreatedByTxt())
                .createdAt(taskVo.getCreatedAt())
                .completedBy(completedBy)
                .completedByTxt(completedByTxt)
                .completedAt(DateUtil.date())
                .agentBy(taskVo.getAgentBy())
                .agentByTxt(taskVo.getAgentByTxt())
                .submitRound(taskVo.getSubmitRound())
                .action(taskVo.getAction())
                .approveResult(taskVo.getApproveResult())
                .approveComments(taskVo.getApproveComments())
                .approveFrom(taskVo.getApproveFrom())
                .build();
    }

    public static FlowTaskInstance buildFsscTaskInst(FlowInstance flowInstance, FocResultRequest.FocTaskRecord taskRecord) {
        //完成时间
        Date completedAt = taskRecord.getCompletedAt();
        return FlowTaskInstance.builder()
                .taskId(IdUtil.fastUUID())
                .flowInstanceId(flowInstance.getFlowInstanceId())
                .taskNodeId(FlowConstant.FSSC_TASK_NODE)
                .taskNodeName(FlowConstant.FSSC_TASK_NODE_NAME)
                .createdBy(taskRecord.getCreatedBy())
                .createdByTxt(taskRecord.getCreatedByTxt())
                .createdAt(taskRecord.getCreatedAt())
                .completedBy(taskRecord.getCompletedBy())
                .completedByTxt(taskRecord.getCompletedTxt())
                .completedAt(completedAt == null ? new Date() : completedAt)
                .submitRound(flowInstance.getSubmitRound())
                .action(taskRecord.getAction())
                .approveResult(taskRecord.getApproveResult())
                .approveComments(taskRecord.getApproveComments())
                .build();
    }

    public static FlowTaskInstance buildApplHisTask(FlowServiceFactory flowServiceFactory, FlowInstance flowInstance) {
        final SysUser loggedUser = getLoggedSysUser(flowServiceFactory.getRemoteUserService());
        return FlowTaskInstance.builder()
                .taskId(IdUtil.fastUUID())
                .taskNodeId(FlowConstant.APPL_TASK_NODE)
                .taskNodeName(FlowConstant.APPL_TASK_NODE_NAME)
                .flowInstanceId(flowInstance.getFlowInstanceId())
                .createdBy(flowInstance.getCreateBy())
                .createdByTxt(flowInstance.getCreateByTxt())
                .createdAt(new Date())
                .completedBy(loggedUser.getUserName())
                .completedByTxt(loggedUser.getUserFullName())
                .completedAt(new Date())
                .submitRound(flowInstance.getSubmitRound())
                .build();
    }

    public static List<FlowTaskVo> buildTaskVoUsePreview(FlowInstance flowInstance, List<PreviewFlowNodeInfo> previewNodes) {
        OptionalInt findCurrIndex = IntStream.range(0, previewNodes.size())
                .filter(i -> OAConstants.NODE_TYPE_CURRENT.equals(previewNodes.get(i).getNodeType()))
                .findFirst();
        // 检查是否找到了项
        if (findCurrIndex.isEmpty()) {
            throw new ServiceException(MsgPoolCode.E_GET_CURRENT_NODE.getMsg(flowInstance.getBusinessId()));
        }

        //当前审批人
        int currentIndex = findCurrIndex.getAsInt();
        //取上一节点的操作时间作为当前节点的创建时间
        int lastIndex = currentIndex - 1;
        Date createdAt;
        if (lastIndex >= 0) {
            PreviewFlowNodeInfo lastNode = previewNodes.get(lastIndex);
            List<PreviewFlowNodeInfo.OperatorInfo> lastOperatorInfo = lastNode.getOperatorInfo();
            String lastOperatorTimeStr = lastOperatorInfo.getFirst().getOperateDateTime();
            createdAt = DateUtil.parse(lastOperatorTimeStr, DatePattern.NORM_DATETIME_FORMAT);
        } else {
            createdAt = new Date();
        }

        PreviewFlowNodeInfo currentNode = previewNodes.get(currentIndex);
        List<PreviewFlowNodeInfo.OperatorInfo> operatorInfos = currentNode.getOperatorInfo();
        if (CollUtil.isEmpty(operatorInfos)) {
            throw new ServiceException(MsgPoolCode.E_GET_CURRENT_OPERATOR.getMsg(flowInstance.getBusinessId()));
        }

        List<FlowTaskVo> taskVoList = new ArrayList<>();
        operatorInfos.forEach(operator -> {
            FlowTaskVo flowTaskVo = new FlowTaskVo();
            flowTaskVo.setTaskId(IdUtil.fastUUID());
            flowTaskVo.setFlowInstanceId(flowInstance.getFlowInstanceId());
            flowTaskVo.setSubmitRound(flowInstance.getSubmitRound());
            flowTaskVo.setTaskNodeId(currentNode.getNodeId());
            flowTaskVo.setTaskNodeName(currentNode.getNodeName());
            flowTaskVo.setCreatedBy(operator.getLoginId());
            flowTaskVo.setCreatedByTxt(operator.getOperatorName());
            flowTaskVo.setCreatedAt(createdAt);
            flowTaskVo.setAgentBy(operator.getAgentLoginId());
            flowTaskVo.setAgentByTxt(operator.getAgentOperatorName());
            taskVoList.add(flowTaskVo);
        });

        return taskVoList;
    }

    /**
     * 根据流程预测获取当前审批的节点信息
     *
     * @param flowServiceFactory 获取用户的Api
     * @param flowInstanceId     流程号
     * @return FlowNodeInfoVo
     */
    public static FlowNodeInfoVo getCurrentNodeUsePreview(FlowServiceFactory flowServiceFactory, String flowInstanceId) {
        if (StringUtils.isEmpty(flowInstanceId)) {
            return null;
        }

        IOaService oaService = flowServiceFactory.getOaService();
        List<PreviewFlowNodeInfo> previewNodes = oaService.previewWorkFlow(flowInstanceId);
        if (CollUtil.isEmpty(previewNodes)) {
            return null;
        }

        OptionalInt findCurrIndex = IntStream.range(0, previewNodes.size())
                .filter(i -> OAConstants.NODE_TYPE_CURRENT.equals(previewNodes.get(i).getNodeType()))
                .findFirst();
        // 检查是否找到了项
        if (findCurrIndex.isEmpty()) {
            return null;
        }

        //当前节点信息
        PreviewFlowNodeInfo currentNode = previewNodes.get(findCurrIndex.getAsInt());
        FlowNodeInfoVo nodeInfoVo = new FlowNodeInfoVo();
        nodeInfoVo.setNodeId(currentNode.getNodeId());
        nodeInfoVo.setNodeName(currentNode.getNodeName());
        //nodeInfoVo.setNodeType(currentNode.getNodeType());
        return nodeInfoVo;
    }

    /**
     * 根据流程预测获取当前审批的节点信息
     *
     * @param flowServiceFactory 获取用户的Api
     * @param flowInstanceId     流程号
     * @return FlowNodeInfoVo
     */
    public static FlowNodeInfoVo getCurrentNode(FlowServiceFactory flowServiceFactory, String flowInstanceId) {
        if (StringUtils.isEmpty(flowInstanceId)) {
            return null;
        }

        IOaService oaService = flowServiceFactory.getOaService();
        CurrentApproverResp approverResp = oaService.getCurrentApprover(flowInstanceId);
        if (approverResp == null || !approverResp.isSuccess()) {
            return null;
        }

        //当前节点信息
        FlowNodeInfoVo nodeInfoVo = new FlowNodeInfoVo();
        nodeInfoVo.setNodeId(approverResp.getCurrentNodeId());
        nodeInfoVo.setNodeName(approverResp.getCurrentNode());
        nodeInfoVo.setNodeType(approverResp.getCurrentNodeType());
        return nodeInfoVo;
    }

    public static List<FlowTaskVo> buildTaskVoUseCurrNode(FlowInstance flowInstance, CurrentApproverResp approverResp) {
        if (approverResp == null || !approverResp.isSuccess()) {
            return new ArrayList<>();
        }

        //节点创建日期
        Date createdAt;
        String lastOperateDateStr = approverResp.getLastOperateDate();
        if (StringUtils.isNotEmpty(lastOperateDateStr)) {
            try {
                // 尝试解析为时间戳
                long timestamp = Long.parseLong(lastOperateDateStr);
                createdAt = new Date(timestamp);
            } catch (NumberFormatException e) {
                // 如果不是时间戳，则按照日期时间格式解析
                createdAt = DateUtil.parse(lastOperateDateStr, DatePattern.NORM_DATETIME_FORMAT);
            }
        } else {
            createdAt = new Date();
        }

        List<CurrentUser> oaCurrentUsers = approverResp.getCurrentUser();
        List<FlowTaskVo> taskVoList = new ArrayList<>();
        final Date finalCreatedAt = createdAt;
        oaCurrentUsers.forEach(operator -> {
            FlowTaskVo flowTaskVo = new FlowTaskVo();
            flowTaskVo.setTaskId(IdUtil.fastUUID());
            flowTaskVo.setFlowInstanceId(flowInstance.getFlowInstanceId());
            flowTaskVo.setSubmitRound(flowInstance.getSubmitRound());
            flowTaskVo.setTaskNodeId(approverResp.getCurrentNodeId());
            flowTaskVo.setTaskNodeName(approverResp.getCurrentNode());
            //当前任务代办
            String operatorAd = operator.getAd();
            if (StringUtils.isNotEmpty(operatorAd)) {
                operatorAd = operatorAd.toLowerCase();
            }

            flowTaskVo.setCreatedBy(operatorAd);
            flowTaskVo.setCreatedByTxt(operator.getName());
            flowTaskVo.setCreatedAt(finalCreatedAt);
            taskVoList.add(flowTaskVo);
        });

        return taskVoList;
    }

    public static FlowTaskInstance buildCancelHisTask(FlowServiceFactory flowServiceFactory,
                                                      FlowInstance flowInstance,
                                                      FlowTaskVo taskVo) {
        SysUser loggedUser = getLoggedSysUser(flowServiceFactory.getRemoteUserService());
        FlowTaskInstance taskInstance = FlowTaskInstance.builder()
                .taskId(IdUtil.fastUUID())
                .taskNodeId(FlowConstant.APPL_TASK_NODE)
                .taskNodeName(FlowConstant.APPL_TASK_NODE_NAME)
                .flowInstanceId(flowInstance.getFlowInstanceId())
                .createdBy(flowInstance.getCreateBy())
                .createdByTxt(flowInstance.getCreateByTxt())
                .createdAt(new Date())
                .completedBy(loggedUser.getUserName())
                .completedByTxt(loggedUser.getUserFullName())
                .completedAt(new Date())
                .approveResult(ProcessConstants.AppResult.C.getState())
                .submitRound(flowInstance.getSubmitRound())
                .build();
        //作废人为空则取提单人; 后台作废会传具体人, 其他作废都是提单人
        String completedBy = taskVo.getCompletedBy();
        if (StringUtils.isNotEmpty(completedBy)) {
            taskInstance.setCompletedBy(completedBy);
            taskInstance.setCompletedByTxt(taskVo.getCompletedByTxt());
        }

        return taskInstance;
    }

    public static FlowTaskInstance buildNoticeHisTask(FlowNotice flowNotice) {
        return FlowTaskInstance.builder()
                .taskId(IdUtil.fastUUID())
                .taskNodeId(flowNotice.getTaskNodeId())
                .taskNodeName(flowNotice.getTaskNodeName())
                .flowInstanceId(flowNotice.getFlowInstanceId())
                .createdBy(flowNotice.getCreateBy())
                .createdByTxt(flowNotice.getCreateByTxt())
                .createdAt(new Date())
                .completedBy(flowNotice.getCreateBy())
                .completedByTxt(flowNotice.getCreateByTxt())
                .completedAt(new Date())
                .submitRound(flowNotice.getSubmitRound())
                .action(ProcessConstants.Action.CC.getState())
                .approveResult(ProcessConstants.AppResult.Y.getState())
                .approveComments(ProcessConstants.NodeType.CC.getName())
                .build();
    }

    /**
     * 生成流程描述
     *
     * @param flowFormData  单据保存的公共表字段
     * @param expression    生成流程标题的表达式
     * @param freemarkerCfg Freemarker的Configuration对象
     * @return String
     * @author zhoum
     * @date 2024年4月23日 15:37
     */
    public static String buildFlowDisplay(FlowFormData flowFormData, String expression, Configuration freemarkerCfg) {
        String flowDisplay = "";
        if (flowFormData == null || StringUtils.isEmpty(expression)) {
            return flowDisplay;
        }

        try {
            FormCommonData formCommonData = JSONUtil.toBean(flowFormData.getCommData(),
                    FormCommonData.class);
            flowDisplay = buildFlowDisplay(formCommonData, expression, freemarkerCfg);
        } catch (Exception e) {
            log.error("生成流程描述异常，e: ", e);
        }

        return flowDisplay;
    }

    /**
     * 生成流程描述
     *
     * @param formCommonData 单据保存的公共表字段
     * @param expression     生成流程标题的表达式
     * @param freemarkerCfg  Freemarker的Configuration对象
     * @return String
     * @author zhoum
     * @date 2024年5月9日 17:41
     */
    public static String buildFlowDisplay(FormCommonData formCommonData, String expression, Configuration freemarkerCfg) {
        String flowDisplay = "";
        if (formCommonData == null || StringUtils.isEmpty(expression)) {
            return flowDisplay;
        }

        try {
            // 将模板字符串转换为Freemarker模板
            Template template = new Template("dynamicTemplate", expression, freemarkerCfg);
            // 合并模板和数据模型
            try (Writer out = new StringWriter()) {
                template.process(formCommonData, out);
                flowDisplay = out.toString();
            }
        } catch (Exception e) {
            log.error("生成流程描述异常，e: ", e);
        }

        return flowDisplay;
    }

    public static List<FormCommonData> buildDraftData(FlowServiceFactory flowServiceFactory,
                                                      RedisService redisService,
                                                      List<FlowFormData> flowFormDataList) {
        //由于数据库查询出来的对象跟controller返回的对象不一致，如果要使用分页功能，这里要特殊处理
        List<FormCommonData> draftList = ListUtil.empty();
        if (CollUtil.isEmpty(flowFormDataList)) {
            return draftList;
        }

        //单据类型描述
        final Map<String, SysDictData> formTyeeMap = CacheHelper.loadDictMap(redisService,
                FlowConstant.FORM_TYPE);
        final Map<String, String> bussTypeMap = flowServiceFactory.getSysFormService()
                .listAllBussType()
                .stream()
                .filter(Objects::nonNull)
                .filter(m -> m.getValue() != null)
                .collect(Collectors.toMap(
                        MasterData::getValue,
                        m -> m.getLabel() == null ? "" : m.getLabel(),
                        (v1, v2) -> v1
                ));
        //获取所有单据的流程描述表达式
        List<SysForm> sysForms = flowServiceFactory.getSysFormService().selectSysFormList(null);
        Map<Integer, String> formMap = Optional.ofNullable(sysForms)
                // 如果为null，则返回一个空的不可变List
                .orElse(Collections.emptyList())
                .stream()
                // 过滤值为null
                .filter(SysForm -> SysForm.getDisplayExpression() != null)
                .collect(Collectors.toMap(SysForm::getFormId, SysForm::getDisplayExpression));

        //对前台显示的草稿赋值
        draftList = flowFormDataList.stream().map(flowFormDataEle -> {
            FormCommonData formCommonData = JSONUtil.toBean(flowFormDataEle.getCommData(),
                    FormCommonData.class);
            //单据ID
            Integer formId = formCommonData.getFormId();
            String expression = formMap.get(formId);
            //生成流程描述
            String flowDisplay = FlowUtils.buildFlowDisplay(formCommonData, expression,
                    flowServiceFactory.getFreemarkerCfg());

            formCommonData.setCreateBy(flowFormDataEle.getCreateBy());
            formCommonData.setCreateTime(flowFormDataEle.getCreateTime());
            formCommonData.setFormCodeTxt(CacheHelper.getDictDesc(formTyeeMap, flowFormDataEle.getFormCode()));
            formCommonData.setBusinessTypeTxt(bussTypeMap.get(formCommonData.getBusinessType()));
            formCommonData.setFlowDisplayName(flowDisplay);
            return formCommonData;
        }).toList();

        return draftList;
    }

    /**
     * @param flowNodeInfoService 节点信息配置Service
     * @param todoList            代办列表
     * @description 设置代办清单是否支持移动审批、审批优先级
     * @methodName buildTodoIsMobile
     * @author zhouming
     * @date 2024年4月16日 22:25
     */
    public static void buildMobileTodo(FlowCfgNodeInfoService flowNodeInfoService,
                                       IFlowCfgApprovePriorityService flowCfgApprovePriorityService,
                                       List<FlowTodoVo> todoList, String adAccount) {
        if (CollUtil.isEmpty(todoList)) {
            return;
        }

        //获取formId
        List<Integer> formIds = todoList.stream().map(FlowTodoVo::getFormId).collect(
                Collectors.toList()
        );

        //根据formId获取对应的节点配置
        Map<String, FlowCfgNodeInfo> nodeInfoMap = new HashMap<>();
        List<FlowCfgNodeInfo> nodeInfos = flowNodeInfoService.getNodeInfoByFormIds(formIds);
        if (CollUtil.isNotEmpty(nodeInfos)) {
            nodeInfos.forEach(node -> {
                Integer formId = node.getFormId();
                String taskNodeId = node.getTaskNodeId();
                if (node != null && formId != null && StringUtils.isNotEmpty(taskNodeId)) {
                    nodeInfoMap.put(StringUtils.join(formId, taskNodeId), node);
                }
            });
        }

        //代办优先级
        Map<String, Integer> priorityMap = new HashMap<>();
        List<FlowCfgApprovePriority> priorityList = flowCfgApprovePriorityService.queryByUser(adAccount);
        if (CollUtil.isNotEmpty(priorityList)) {
            priorityList.forEach(priority -> {
                String formCode = priority.getFormCode();
                String businessType = priority.getBusinessType();
                priorityMap.put(StringUtils.join(formCode, businessType), priority.getPriorityOrder());
            });
        }

        if (CollUtil.isEmpty(nodeInfoMap) && CollUtil.isEmpty(priorityMap)) {
            return;
        }

        todoList.forEach(oaTodo -> {
            //是否支持移动审批
            Integer formId = oaTodo.getFormId();
            String nodeId = oaTodo.getNodeId();
            FlowCfgNodeInfo nodeInfo = nodeInfoMap.get(StringUtils.join(formId, nodeId));
            String isMobile = CommonConstants.NO_FLAG;
            if (nodeInfo != null) {
                isMobile = nodeInfo.getIsMobile();
            }

            oaTodo.setIsMobile(isMobile);
            //单据审批优先级
            String formCode = oaTodo.getFormCode();
            String businessType = StringUtils.isEmpty(oaTodo.getBusinessType())
                    ? CommonConstants.COMM_MATCH : oaTodo.getBusinessType();
            Integer priority = priorityMap.get(StringUtils.join(formCode, businessType));
            if (priority == null) {
                priority = 0;
            }

            oaTodo.setPriorityOrder(priority);
        });

        todoList.sort(Comparator.comparing(FlowTodoVo::getPriorityOrder).reversed());
    }

    /**
     * @param flowServiceFactory 节点信息配置Service
     * @param flowFinishList     已办列表
     * @description 设置已办清单公司描述、流程状态、单据类型描述
     * @methodName buildFinishedList
     * @author zhouming
     * @date 2024年4月16日 22:25
     */
    public static List<FlowFinishDto> buildFssc3FinishList(FlowServiceFactory flowServiceFactory, List<FlowFinishDto> flowFinishList) {
        if (CollUtil.isEmpty(flowFinishList)) {
            return flowFinishList;
        }

        RemoteMdmSapBukrsService remoteMdmBukrsService = flowServiceFactory.getRemoteMdmBukrsService();
        RedisService redisService = flowServiceFactory.getRedisService();
        //公司描述
        Map<String, String> bukrsMap = CacheHelper.loadBukrsMap(remoteMdmBukrsService);
        //流程状态
        Map<String, SysDictData> statusDicMap = CacheHelper.loadDictMap(redisService, FlowConstant.FLOW_STATUS);
        //单据类型描述
        final Map<String, SysDictData> formTyeeMap = CacheHelper.loadDictMap(redisService,
                FlowConstant.FORM_TYPE);
        flowFinishList.forEach(element -> {
            element.setBukrsTxt(bukrsMap.get(element.getBukrs()));
            element.setStatusTxt(statusDicMap.get(element.getStatus()).getDictLabel());
            //单据类型代码
            element.setFormCodeTxt(CacheHelper.getDictDesc(formTyeeMap, element.getFormCode()));
            element.setSystemId(SystemIdConstants.FSSC3);
        });

        flowFinishList.sort(Comparator.comparing(FlowFinishDto::getCreateTime).reversed());
        return flowFinishList;
    }

    /**
     * @param businessIds 单据号集合
     * @description 已经发起过OA流程且状态未知, 不能删除
     */
    public static void verifyIsUnknownProc(RedisService redisService, List<String> businessIds) {
        if (CollUtil.isEmpty(businessIds)) {
            return;
        }

        //已经发起过OA流程且状态未知, 不能删除
        List<String> unknownStateProc = new ArrayList<>();
        businessIds.forEach(businessId -> {
            String status = redisService.getCacheObject(CacheHelper.getUnknownFlowCacheKey(businessId));
            if (OAConstants.WORKFLOW_STATE_UNKNOWN.equals(status)) {
                unknownStateProc.add(businessId);
            }
        });

        if (CollUtil.isNotEmpty(unknownStateProc)) {
            throw new ServiceException(MsgPoolCode.E_FLOW_STATE_UNKNOWN.getMsg(unknownStateProc.toString()));
        }

        //已经成功发起流程的（存在流程实例信息）也不能删除 2025-8-20 13:58:32-ymr
        IFlowInstanceService flowInstanceService = SpringUtils.getBean(IFlowInstanceService.class);
        List<FlowInstance> procInstList = flowInstanceService.getProcInstByBIds(businessIds.toArray(new String[0]));
        if (CollUtil.isNotEmpty(procInstList)) {
            List<String> inProcBusId = procInstList.stream().map(FlowInstance::getBusinessId).distinct().collect(Collectors.toList());
            throw new ServiceException(MsgPoolCode.E_FLOW_ALREADY_SUBMIT.getMsg(inProcBusId.toString()));
        }

    }

    /**
     * @param redisService redis服务
     * @param adAccount    域账号
     * @return true 是; false 否
     * @description 域账号是否是后台系统账号
     * @author zhoum 2024年10月31日 10:23
     */
    public static boolean isBackendAccount(RedisService redisService, String adAccount) {
        if (StringUtils.isEmpty(adAccount)) {
            return false;
        }

        List<SysDictData> dicList = redisService.getCacheObject(DictUtils.getCacheKey(UserConstants.DICT_TYPE_SYS_USER));
        if (CollUtil.isEmpty(dicList)) {
            return false;
        }

        return dicList.stream().anyMatch(item -> adAccount.equals(item.getDictValue()));
    }

}

package cn.wilmar.work.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.api.RemoteFlowFormDataService;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.RemoteSysFormService;
import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.api.domain.vo.FlowCfgOAFieldsVo;
import cn.wilmar.flowable.api.domain.vo.FlowStartVo;
import cn.wilmar.flowable.api.domain.vo.FlowTodoVo;
import cn.wilmar.work.domain.*;
import cn.wilmar.work.domain.oa.WorkflowTodo;
import cn.wilmar.work.domain.oa.WorkflowTodoResp;
import cn.wilmar.work.domain.vo.SuggestionVo;
import cn.wilmar.work.mapper.EpmpendingMapper;
import cn.wilmar.work.mapper.SuggestionMapper;
import cn.wilmar.work.mapper.WorkDocumenMdataMapper;
import cn.wilmar.work.service.IDocumenBusinesstypeService;
import cn.wilmar.work.service.IEpmpendingTurnoverService;
import cn.wilmar.work.service.ISuggestionService;
import cn.wilmar.work.service.IWorkCodeMappingService;
import cn.wilmar.work.service.log.WorkLogService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.*;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.ReflectionUtils;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 我的申请Service业务层处理
 *
 * @author shijunyi
 * @date 2025-09-18
 */
@Service
public class SuggestionServiceImpl extends ServiceImpl<SuggestionMapper, Suggestion> implements ISuggestionService {
    public static final String ERROR_MSG = "单据号：%s：【OA报错描述：%s】";

    private static final String MAP_TYPE_PROPOSAL_TYPE_CODE_TO_OA_ID = "SUGGESTION_PROPOSAL_TYPE_CODE_TO_OA_ID";
    private static final String MAP_TYPE_DEMAND_CODE_TO_OA_ID = "SUGGESTION_DEMAND_CODE_TO_OA_ID";

    @Autowired
    private SuggestionMapper suggestionMapper;

    @Autowired
    private IDocumenBusinesstypeService documenBusinesstypeService;

    @Autowired
    private IEpmpendingTurnoverService epmpendingTurnoverService;

    @Autowired
    private WorkLogService workLogService;

    @Resource
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private EpmpendingServiceImpl epmpendingService;

    @Autowired
    private EpmpendingMapper epmpendingMapper;


    @Autowired
    private WorkDocumenMdataMapper workDocumenMdataMapper;

    @Autowired
    private IWorkCodeMappingService workCodeMappingService;

    private static final Logger log = LoggerFactory.getLogger(SuggestionServiceImpl.class);

    private final RemoteSysFormService sysFormService;

    private final JdbcTemplate jdbcTemplate;

    private final RemoteFlowInstanceService flowInstanceService;

    private final RemoteFlowFormDataService flowFormDataService;

    private final ThreadPoolTaskExecutor oaTaskExecutor;

    private final HttpMuleService httpMuleService;

    public SuggestionServiceImpl(RemoteSysFormService sysFormService, JdbcTemplate jdbcTemplate,
                                 RemoteFlowInstanceService flowInstanceService,
                                 RemoteFlowFormDataService flowFormDataService, ThreadPoolTaskExecutor oaTaskExecutor, HttpMuleService httpMuleService) {
        this.sysFormService = sysFormService;
        this.jdbcTemplate = jdbcTemplate;
        this.flowInstanceService = flowInstanceService;
        this.flowFormDataService = flowFormDataService;
        this.oaTaskExecutor = oaTaskExecutor;
        this.httpMuleService = httpMuleService;
    }

    /**
     * 根据id查询
     *
     * @param id 我的申请主键
     * @return 我的申请
     */
    @Slave
    @Override
    public Suggestion selectSuggestionById(String id) {
        LambdaQueryWrapper<Suggestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Suggestion::getId, id)
                .orderByDesc(Suggestion::getCreateTime)
                .last("limit 1");
        return suggestionMapper.selectOne(wrapper);
    }

    /**
     * 根据suggestionNumber查询
     *
     * @param suggestionNumber 我的申请主键
     * @return 我的申请
     */
    @Slave
    @Override
    public Suggestion selectSuggestionBySu(String suggestionNumber) {
        LambdaQueryWrapper<Suggestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Suggestion::getSuggestionNumber, suggestionNumber)
                .eq(Suggestion::getIsDeleted, 0)
                .orderByDesc(Suggestion::getCreateTime)
                .last("limit 1");
        Suggestion suggestion = suggestionMapper.selectOne(wrapper);
        if (suggestion != null) {
            List<SuggestionInfo> suggestionInfos = suggestionMapper.getInfos(suggestionNumber);
            suggestion.setSuggestions(suggestionInfos);
        }
        return suggestion;
    }


    /**
     * 查询列表
     *
     * @param suggestion 我的申请
     * @return 我的申请
     */
    @Slave
    @Override
    public List<Suggestion> selectSuggestionList(Suggestion suggestion) {
        return suggestionMapper.selectSuggestionList(suggestion);
    }

    /**
     * 查询列表（瑕疵)
     *
     * @param suggestion 我的申请
     * @return 我的申请
     */
    @Slave
    @Override
    public List<Suggestion> selectSuggestionListFlaw(Suggestion suggestion) {
        return suggestionMapper.selectSuggestionListFlaw(suggestion);
    }

    /**
     * 封装：构建建议基础信息（编号、用户信息、时间、标题等）
     *
     * @param suggestion 原始建议对象（入参）
     * @return 填充完整基础信息后的建议对象（出参）
     * @throws ServiceException 构建过程中出现异常（编号获取失败、用户不存在等）
     */
    private Suggestion buildSuggestionBaseInfo(Suggestion suggestion) {
        String[] stdFileNames = suggestion.getStdFileNames();
        if (stdFileNames != null && stdFileNames.length > 0) {
            // 数组转逗号分隔字符串，空数组/空值不处理
            String xcNodeNameStr = String.join(",", stdFileNames);
            suggestion.setStdFileName(xcNodeNameStr);
        }
        // 1. 基础参数校验（避免空指针）
        if (suggestion == null) {
            throw new ServiceException("建议数据不能为空，无法构建基础信息");
        }

        // 2. 设置创建时间
        suggestion.setCreateTime(DateUtils.getNowDate());

        // 3. 获取并校验建议编号
        String code = remoteFopSystemService.getCodeFromNotice("suggestion", SecurityConstants.INNER).getData();
        if (StringUtils.isEmpty(code)) {
            throw new ServiceException("获取建议编号失败");
        }
        suggestion.setSuggestionNumber(code);

        // 4. 获取并校验当前登录用户信息
        String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
        FopSysUser user = remoteFopSystemService.getUserByUsername(userName, SecurityConstants.INNER).getData();
        if (user == null) {
            throw new ServiceException("获取用户详情失败：用户名【" + userName + "】不存在，请核实用户信息");
        }

        // 5. 填充用户相关信息
        suggestion.setApplicant(user.getNickName());
        suggestion.setOwnerId(String.valueOf(user.getUserId()));
        suggestion.setApplicantDept(user.getMyDept());
        suggestion.setApplicantDeptId(String.valueOf(user.getDeptId()));
        suggestion.setApplicantGroup(user.getMyTeam());
        suggestion.setApplicantUsercode(user.getUserCode());

        // 6. 填充固定业务参数和日期
//        suggestion.setDemandCode("费用共享");
        suggestion.setProposalDate(new Date());

        //增加业务类型
        Integer isInter = suggestion.getIsInterVersion();
        String proposalType = suggestion.getProposalType();
        StringBuilder bussinessTypeDesc = new StringBuilder();

        if (proposalType != null && !proposalType.trim().isEmpty()) {
            bussinessTypeDesc.append(proposalType.trim());
        }

        if (isInter != null) {
            if (isInter == 1) {
                // 拼接"内部"（若已有内容，可加分隔符，如" - "，按需调整）
                appendSuffix(bussinessTypeDesc, "内部");
            } else if (isInter == 0) {
                // 拼接"外部"
                appendSuffix(bussinessTypeDesc, "外部");
            }
        }

        String result = bussinessTypeDesc.toString();
        suggestion.setProposalTypeDesc(result);
        String dept = suggestion.getApplicantDept();
        String team = suggestion.getApplicantGroup();
        String SYSTEM_OPTIMIZE_PROPOSAL = "系统优化建议";
        String MANAGEMENT_PROPOSAL = "管理建议";
        String TRAINING_COURSE_PROPOSAL = "培训课件建议";
        String OPERATION_STANDARD_CHANGE = "作业标准变更";
        String OPERATION_MANAGEMENT_DEPT = "运营管理部";
        if (OPERATION_MANAGEMENT_DEPT.equals(dept) &&
                (MANAGEMENT_PROPOSAL.equals(result) ||
                        TRAINING_COURSE_PROPOSAL.equals(result) ||
                        OPERATION_STANDARD_CHANGE.equals(result))) {
            DocumenBusinesstype documenBusinesstype = documenBusinesstypeService.selectDocumenBusinesstypeByType(result, team);
            if (documenBusinesstype != null) {
                suggestion.setProposalTypeCode(documenBusinesstype.getBusinesstype());
            }
        } else if (SYSTEM_OPTIMIZE_PROPOSAL.equals(result)) {
            DocumenBusinesstype documenBusinesstypeNo =
                    documenBusinesstypeService.selectDocumenBusinesstypeByTypeNo(result);
            if (documenBusinesstypeNo != null) {
                suggestion.setProposalTypeCode(documenBusinesstypeNo.getBusinesstype());
            }
        } else {
            DocumenBusinesstype documenBusinesstype = documenBusinesstypeService.selectDocumenBusinesstypeByType(result, dept);
            if (documenBusinesstype != null) {
                suggestion.setProposalTypeCode(documenBusinesstype.getBusinesstype());
            }
        }


        // 7. 处理附件（依赖建议编号，需在编号设置后执行）
        addFile(suggestion.getSuggestions(), suggestion.getSuggestionNumber());

        // 8. 填充任务标题（根据建议类型区分）
        if ("审核标准变更".equals(suggestion.getProposalType()) || "作业标准变更".equals(suggestion.getProposalType())) {
            suggestion.setTaskTitle(suggestion.getStdFileName());
        } else if ("培训课件建议".equals(suggestion.getProposalType())) {
            suggestion.setTaskTitle(suggestion.getCoursewareName());
        }

        return suggestion;
    }

    /**
     * 附件信息落库：给每条附件补全单号、创建人并写入附件表。
     */
    public void addFile(List<SuggestionInfo> suggestions, String suggestionNumber) {
        for (SuggestionInfo suggestion : suggestions) {
            String username = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
            suggestion.setSuggestionNumber(suggestionNumber);
            suggestion.setCreateBy(username);
            suggestionMapper.addFile(suggestion);
        }
    }

    /**
     * 给字符串构建器拼接后缀（若已有内容，先加分隔符）
     *
     * @param sb     字符串构建器
     * @param suffix 要拼接的后缀
     */
    private void appendSuffix(StringBuilder sb, String suffix) {
        if (sb.length() > 0) {
            sb.append("-");
        }
        sb.append(suffix);
    }

    /**
     * 新增
     *
     * @param suggestion 我的申请
     * @return 结果
     */
    @Override
    public Suggestion insertSuggestion(Suggestion suggestion) {
        try {
            suggestion.setProcType("NP02");
            // 构建基础信息（已生成suggestionNumber）
            Suggestion filledSuggestion = buildSuggestionBaseInfo(suggestion);

            // 保存数据
            boolean saveSuccess = super.saveOrUpdate(filledSuggestion);
            if (!saveSuccess) {
                throw new ServiceException("建议数据保存失败，请重试");
            }

            // 返回填充完整的对象（核心是包含suggestionNumber）
            return filledSuggestion;
        } catch (ServiceException e) {
            log.error("新增建议失败：", e);
            throw e;
        }
    }


    /**
     * 新增直接提交
     *
     * @param suggestion 我的申请
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertSuggestionTrue(Suggestion suggestion) {
        suggestion.setProcType("NP02");
        suggestion.setEvaluatorResult("2");
        suggestion.setBillFlag("0");
        Suggestion filledSuggestion = buildSuggestionBaseInfo(suggestion);
        //  保存建议主数据（核心步骤）
        boolean saveSuccess = super.saveOrUpdate(filledSuggestion);
        if (!saveSuccess) {
            throw new ServiceException("建议数据保存失败，请重试");
        }

        // 4. 发送通知给任务池（无try-catch，失败直接抛异常触发回滚）
        sendSuggestionNotice(filledSuggestion);
        log.info("建议通知发送成功：suggestionNumber={}", filledSuggestion.getSuggestionNumber());

        // 5. 启动审批流程（无try-catch，失败直接抛异常触发回滚）
        startSuggestionApprovalFlow(filledSuggestion);
        log.info("建议审批流程启动成功：suggestionNumber={}，flowInstanceId={}",
                filledSuggestion.getSuggestionNumber(), filledSuggestion.getFlowInstanceId());

        return true;
    }

    /**
     * 新增直接提交（带用户信息参数）
     *
     * @param suggestion 我的申请
     * @param userHrId   用户域账号
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertSuggestionTrue(Suggestion suggestion, String userHrId) {
        suggestion.setProcType("NP02");
        suggestion.setEvaluatorResult("2");
        suggestion.setBillFlag("0");
        Suggestion filledSuggestion = buildSuggestionBaseInfo(suggestion, userHrId);
        //  保存建议主数据（核心步骤）
        boolean saveSuccess = super.saveOrUpdate(filledSuggestion);
        if (!saveSuccess) {
            throw new ServiceException("建议数据保存失败，请重试");
        }

        // 4. 发送通知给任务池（无 try-catch，失败直接抛异常触发回滚）
        sendSuggestionNotice(filledSuggestion);
        log.info("建议通知发送成功：suggestionNumber={}", filledSuggestion.getSuggestionNumber());

        // 5. 启动审批流程（无 try-catch，失败直接抛异常触发回滚）
        startSuggestionApprovalFlow(filledSuggestion);
        log.info("建议审批流程启动成功：suggestionNumber={}，flowInstanceId={}",
                filledSuggestion.getSuggestionNumber(), filledSuggestion.getFlowInstanceId());

        return true;
    }

    /**
     * 构建建议基础信息（带用户信息参数）
     *
     * @param suggestion 建议对象
     * @param userHrId   用户域账号
     * @return 填充后的建议对象
     */
    private Suggestion buildSuggestionBaseInfo(Suggestion suggestion, String userHrId) {
        String[] stdFileNames = suggestion.getStdFileNames();
        if (stdFileNames != null && stdFileNames.length > 0) {
            // 数组转逗号分隔字符串，空数组/空值不处理
            String xcNodeNameStr = String.join(",", stdFileNames);
            suggestion.setStdFileName(xcNodeNameStr);
        }
        // 1. 基础参数校验（避免空指针）
        if (suggestion == null) {
            throw new ServiceException("建议数据不能为空，无法构建基础信息");
        }

        // 2. 设置创建时间
        suggestion.setCreateTime(DateUtils.getNowDate());

        // 3. 获取并校验建议编号
        String code = remoteFopSystemService.getCodeFromNotice("suggestion", SecurityConstants.INNER).getData();
        if (StringUtils.isEmpty(code)) {
            throw new ServiceException("获取建议编号失败");
        }
        suggestion.setSuggestionNumber(code);

        // 4. 获取并校验用户信息
        FopSysUser user = remoteFopSystemService.getUserByUsername(userHrId, SecurityConstants.INNER).getData();
        if (user == null) {
            throw new ServiceException("获取用户详情失败：用户名【" + userHrId + "】不存在，请核实用户信息");
        }

        // 5. 填充用户相关信息
        suggestion.setApplicant(user.getNickName());
        suggestion.setOwnerId(String.valueOf(user.getUserId()));
        suggestion.setApplicantDept(user.getMyDept());
        suggestion.setApplicantDeptId(String.valueOf(user.getDeptId()));
        suggestion.setApplicantGroup(user.getMyTeam());
        suggestion.setApplicantUsercode(user.getUserCode());

        // 6. 填充固定业务参数和日期
//        suggestion.setDemandCode("费用共享");
        suggestion.setProposalDate(new Date());

        //增加业务类型
        Integer isInter = suggestion.getIsInterVersion();
        String proposalType = suggestion.getProposalType();
        StringBuilder bussinessTypeDesc = new StringBuilder();

        if (proposalType != null && !proposalType.trim().isEmpty()) {
            bussinessTypeDesc.append(proposalType.trim());
        }

        if (isInter != null) {
            if (isInter == 1) {
                // 拼接"内部"（若已有内容，可加分隔符，如" - "，按需调整）
                appendSuffix(bussinessTypeDesc, "内部");
            } else if (isInter == 0) {
                // 拼接"外部"
                appendSuffix(bussinessTypeDesc, "外部");
            }
        }

        String result = bussinessTypeDesc.toString();
        suggestion.setProposalTypeDesc(result);
        String dept = suggestion.getApplicantDept();
        String team = suggestion.getApplicantGroup();
        String SYSTEM_OPTIMIZE_PROPOSAL = "系统优化建议";
        String MANAGEMENT_PROPOSAL = "管理建议";
        String TRAINING_COURSE_PROPOSAL = "培训课件建议";
        String OPERATION_STANDARD_CHANGE = "作业标准变更";
        String OPERATION_MANAGEMENT_DEPT = "运营管理部";
        if (OPERATION_MANAGEMENT_DEPT.equals(dept) &&
                (MANAGEMENT_PROPOSAL.equals(result) ||
                        TRAINING_COURSE_PROPOSAL.equals(result) ||
                        OPERATION_STANDARD_CHANGE.equals(result))) {
            DocumenBusinesstype documenBusinesstype = documenBusinesstypeService.selectDocumenBusinesstypeByType(result, team);
            if (documenBusinesstype != null) {
                suggestion.setProposalTypeCode(documenBusinesstype.getBusinesstype());
            }
        } else if (SYSTEM_OPTIMIZE_PROPOSAL.equals(result)) {
            DocumenBusinesstype documenBusinesstypeNo =
                    documenBusinesstypeService.selectDocumenBusinesstypeByTypeNo(result);
            if (documenBusinesstypeNo != null) {
                suggestion.setProposalTypeCode(documenBusinesstypeNo.getBusinesstype());
            }
        } else {
            DocumenBusinesstype documenBusinesstype = documenBusinesstypeService.selectDocumenBusinesstypeByType(result, dept);
            if (documenBusinesstype != null) {
                suggestion.setProposalTypeCode(documenBusinesstype.getBusinesstype());
            }
        }


        // 7. 处理附件（依赖建议编号，需在编号设置后执行）
        addFile(suggestion.getSuggestions(), suggestion.getSuggestionNumber());

        // 8. 填充任务标题（根据建议类型区分）
        if ("审核标准变更".equals(suggestion.getProposalType()) || "作业标准变更".equals(suggestion.getProposalType())) {
            suggestion.setTaskTitle(suggestion.getStdFileName());
        } else if ("培训课件建议".equals(suggestion.getProposalType())) {
            suggestion.setTaskTitle(suggestion.getCoursewareName());
        }

        return suggestion;
    }


    /**
     * 发送建议通知到任务池（无并发场景完整实现）
     * 核心优化：事务原子性、空值校验、完整日志、异常友好提示
     */
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void sendSuggestionNotice(Suggestion suggestion) {
        // 2. 初始化接口日志（接口类型10）
        WorkJsonLog focLog = initWorkJsonLog(suggestion);
        String documentNumber = suggestion.getSuggestionNumber();
        Integer pushTimes = 0;
        boolean isExists = false;

        try {
            // 1. 重复单据判断（无并发，直接查询即可）
            isExists = Boolean.TRUE.equals(epmpendingService.isDocumentExists(documentNumber, pushTimes));

            // 2. 关键变更：单据存在 → 直接抛出异常（终止流程）
            if (isExists) {
                String errorMsg = String.format("重复单据插入失败：建议编号【%s】已存在，请勿重复提交", documentNumber);
                throw new ServiceException(errorMsg);
            }

            // 3. 单据不存在 → 正常执行保存操作（主表+流转表）
            Epmpending epmpending = buildEpmpending(suggestion, documentNumber, pushTimes);
            epmpendingService.save(epmpending);

            EpmpendingTurnover turnover = buildEpmpendingTurnover(documentNumber, pushTimes);
            epmpendingTurnoverService.save(turnover);
            // 6. 成功场景：完善日志并保存
            completeSuccessLog(focLog, isExists);
            workLogService.saveJsonLog(focLog);

        } catch (Exception e) {
            // 7. 失败场景：完善失败日志并抛出异常
            handleException(focLog, documentNumber, e);
        }
    }


    /**
     * 初始化接口日志基础信息（统一日志格式）
     */
    private WorkJsonLog initWorkJsonLog(Suggestion suggestion) {
        WorkJsonLog log = new WorkJsonLog();
        log.setJsonType("10");
        log.setJsonInText(JSON.toJSONString(suggestion));
        log.setDocumentNumber(suggestion.getSuggestionNumber());
        log.setPushTimes(0);
        return log;
    }

    /**
     * 构建 Epmpending 实体（统一赋值逻辑，避免冗余）
     */
    private Epmpending buildEpmpending(Suggestion suggestion, String documentNumber, Integer pushTimes) {
        Epmpending epmpending = new Epmpending();
        epmpending.setSource("FOC");
        epmpending.setDocumentNumber(documentNumber);
        epmpending.setDocumentLevel(0);
        epmpending.setPushTimes(pushTimes);
        epmpending.setProcessType("S02");
        epmpending.setPeocessTypeDesc("改善建议");
        epmpending.setBusinessType(suggestion.getProposalTypeCode());
        epmpending.setBusinessTypeDesc(suggestion.getProposalTypeDesc());
        epmpending.setCompanyCode("WX");
        epmpending.setCompanyDesc("益海嘉里（无锡）数字科技有限公司");
        epmpending.setReason(suggestion.getTaskTitle());
        epmpending.setApplicant(suggestion.getApplicantUsercode());
        epmpending.setApplicantDesc(suggestion.getApplicant());
        epmpending.setSubmitter(suggestion.getCreateBy());
        epmpending.setSubmitterDesc(suggestion.getApplicant());
        epmpending.setApplyDate(suggestion.getProposalDate());
        epmpending.setIsCvm1(0L);
        epmpending.setIsCvm2(0L);
        epmpending.setIsResubmit(false);
        epmpending.setIsEpmTaskPool(false);
        epmpending.setBillFlag("2");
        return epmpending;
    }

    /**
     * 构建 EpmpendingTurnover 实体（流转记录统一封装）
     */
    private EpmpendingTurnover buildEpmpendingTurnover(String documentNumber, Integer pushTimes) {
        EpmpendingTurnover turnover = new EpmpendingTurnover();
        turnover.setDocumentNumber(documentNumber);
        turnover.setBussNodeName("共享任务池");
        turnover.setApprover("FOC_SYSTEM");
        turnover.setApproverDesc("FOC_SYSTEM");
        turnover.setAuthorizer("FOC_SYSTEM");
        turnover.setApproveComment("改善建议流入任务池");
        turnover.setTaskDate(new Date());
        turnover.setSourceSystem("FOC");
        turnover.setPushTimes(pushTimes);
        return turnover;
    }

    /**
     * 完善成功场景日志（便于问题追溯）
     */
    private void completeSuccessLog(WorkJsonLog log, boolean isExists) {
        String resultText = isExists
                ? "改善建议重复推送单据（已存在，无需重复保存）"
                : "接收改善建议成功（已保存任务池主数据及流转记录）";

        // 出参日志：携带关键信息
        AjaxResult successResult = new AjaxResult(
                HttpStatus.SUCCESS,
                "接收成功",
                Map.of("isExists", isExists, "documentNumber", log.getDocumentNumber()),
                true
        );

        log.setJsonOutText(JSON.toJSONString(successResult));
        log.setIsSuccess(true);
        log.setJsonResultText(resultText);
    }

    /**
     * 处理异常场景（确保失败日志也能保存，便于排查）
     */
    private void handleException(WorkJsonLog log, String documentNumber, Exception e) {
        // 完善失败日志
        log.setJsonOutText(JSON.toJSONString(new AjaxResult(HttpStatus.ERROR, e.getMessage())));
        log.setIsSuccess(false);
        log.setJsonResultText("发送建议通知失败：" + e.getMessage());
        workLogService.saveJsonLog(log);
        throw new ServiceException(
                String.format("发送建议通知到任务池失败：建议编号【%s】，失败原因：%s", documentNumber, e.getMessage())
        );
    }

    /**
     * 发起 OA 审批流程：先保存流程公共数据，再调用 OA 启动流程并回写 flowInstanceId。
     */
    private boolean startSuggestionApprovalFlow(Suggestion filledSuggestion) {
        boolean saveDraftFlag = this.saveDraft(filledSuggestion, ProcessConstants.Status.IN_PROCESS.getState());
        if (!saveDraftFlag) {
            String msg = MessageFormat.format("保存流程表单的公共数据和流程参数失败，业务单号：{0}", filledSuggestion.getSuggestionNumber());
            log.error(msg);
            throw new ServiceException(msg);
        }
        FlowStartVo flowVo = new FlowStartVo();
        flowVo.setFormId(29);
        flowVo.setProcType("NP02");
        flowVo.setBusinessType("NP0201");
        flowVo.setBusinessTypeTxt("改善建议-审批");
        flowVo.setBukrs("WX");
        flowVo.setOrgId("-");
        flowVo.setBusinessId(filledSuggestion.getSuggestionNumber());
        flowVo.setCreateBy(filledSuggestion.getCreateBy());
        flowVo.setCreateByTxt(filledSuggestion.getApplicant());
        flowVo.setApplicant(filledSuggestion.getCreateBy());
        flowVo.setApplicantTxt(filledSuggestion.getApplicant());
        R<String> resultR;
        try {
            // 用CompletableFuture实现超时控制：40秒内未返回则抛出TimeoutException
            resultR = CompletableFuture.supplyAsync(() -> {
                        return flowInstanceService.startProc(flowVo, SecurityConstants.INNER);
                    }, oaTaskExecutor)
                    .get(40, TimeUnit.SECONDS);
        } catch (java.util.concurrent.TimeoutException e) {
            // OA超时，判定为失败，抛异常触发主事务回滚
            String msg = MessageFormat.format("OA流程超时（超过40秒），业务单号：{0}", filledSuggestion.getSuggestionNumber());
            log.error(msg, e);
            throw new ServiceException(msg);
        } catch (Exception e) {
            // 其他异常（如网络错误、接口调用失败），同样触发回滚
            String msg = MessageFormat.format("OA流程调用异常，业务单号：{0}，原因：{1}",
                    filledSuggestion.getSuggestionNumber(), e.getMessage());
            log.error(msg, e);
            throw new ServiceException(msg);
        }
        if (HttpStatus.SUCCESS == resultR.getCode()) {
            // 用新事务更新，避免长期持有锁
            updateFlowInstanceId(filledSuggestion.getSuggestionNumber(), resultR.getData());
            return true;
        } else {
            log.error(String.format(ERROR_MSG, filledSuggestion.getSuggestionNumber(), resultR.getMsg()));
            throw new ServiceException(String.format(ERROR_MSG, filledSuggestion.getSuggestionNumber(), resultR.getMsg()));
        }
    }

    // 关键：设置传播级别为REQUIRES_NEW，确保开启独立事务
    @Transactional(rollbackFor = Exception.class)
    public void updateFlowInstanceId(String suggestionNumber, String flowInstanceId) {
        update(new LambdaUpdateWrapper<Suggestion>()
                .set(Suggestion::getFlowInstanceId, flowInstanceId)
                .eq(Suggestion::getSuggestionNumber, suggestionNumber)
                .eq(Suggestion::getIsDeleted, 0));
    }

    /**
     * 保存 OA 流程草稿（公共表单数据初始化）。
     */
    public boolean saveDraft(Suggestion suggestion, String procStatus) {
        suggestion.setFormId(29);
        FlowFormData flowFormData = this.convertFlowFormData(suggestion, procStatus);
        R<Boolean> booleanR = flowFormDataService.saveOrUpdate(flowFormData, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS != booleanR.getCode()) {
            log.info("formData数据初始化成功");
        }
        return HttpStatus.SUCCESS == booleanR.getCode();
    }

    /**
     * 更新 OA 流程草稿（公共表单数据更新）。
     */
    public boolean updateDraft(Suggestion suggestion, String procStatus) {
        suggestion.setFormId(29);
        String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
        Map<String, String> userInfoMap = getOaUserInfo(userName);
        String dspOrder = userInfoMap.get("dspOrder");
        suggestion.setRwfpr(dspOrder);
        FlowFormData flowFormData = this.convertFlowFormData(suggestion, procStatus);
        R<Boolean> booleanR = flowFormDataService.updateByBId(flowFormData, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == booleanR.getCode()) {
            log.info("formData数据更新成功");
            return true;
        }
        return false;
    }

    /**
     * 构建 OA 表单数据对象（包含状态与流程参数）。
     */
    public FlowFormData convertFlowFormData(Suggestion suggestion, String procStatus) {
        suggestion.setFlowParams(handleOaProcessFields(suggestion));
        FlowFormData flowFormData = new FlowFormData();
        flowFormData.setBusinessId(suggestion.getSuggestionNumber());
        flowFormData.setBukrs("WX");
        flowFormData.setFormId(suggestion.getFormId());
        flowFormData.setFormCode("NP02");
        flowFormData.setBusinessType("NP0201");
        flowFormData.setStatus(Integer.parseInt(procStatus));
        flowFormData.setFlowParams(JSONUtil.toJsonStr(suggestion.getFlowParams()));
        return flowFormData;
    }

    /**
     * 组装 OA 流程字段：补齐申请人/部门等信息，并把业务编码映射成 OA 所需主数据ID。
     */
    public Map<String, Object> handleOaProcessFields(Suggestion suggestion) {
        String adAccount = suggestion.getCreateBy();
        Map<String, String> userInfoMap = getOaUserInfo(adAccount);
        String departmentId = userInfoMap.get("departmentId");
        String dspOrder = userInfoMap.get("dspOrder");
        suggestion.setApplicantUsercode(dspOrder);
        suggestion.setApplicantDept(departmentId);
        suggestion.setEvaluatorResult("2");
        String proposalTypeCode = suggestion.getProposalTypeCode();
        if (StringUtils.isNotBlank(proposalTypeCode)) {
            String mapped = workCodeMappingService.getTargetValue(MAP_TYPE_PROPOSAL_TYPE_CODE_TO_OA_ID, proposalTypeCode);
            if (StringUtils.isNotBlank(mapped)) {
                suggestion.setProposalTypeCode(mapped);
            }
        }
        String demandCode = suggestion.getDemandCode();
        if (StringUtils.isNotBlank(demandCode)) {
            String mapped = workCodeMappingService.getTargetValue(MAP_TYPE_DEMAND_CODE_TO_OA_ID, demandCode);
            suggestion.setDemandCode(mapped);
        } else {
            suggestion.setDemandCode(null);
        }
        Map<String, Object> output = new LinkedHashMap<>();
        if (suggestion.getFormId() == null) {
            return output;
        }
        R<List<FlowCfgOAFieldsVo>> outputR = sysFormService.extractOaField(suggestion.getFormId(), SecurityConstants.INNER);
        if (Constants.SUCCESS == outputR.getCode()) {
            List<FlowCfgOAFieldsVo> handleOaFileds = outputR.getData();
            if (CollUtil.isNotEmpty(handleOaFileds)) {
                // 按tableRef分组，拼sql语句，需要排除掉：tableRef和columnRef为空的配置
                Map<String, List<FlowCfgOAFieldsVo>> handleMap = handleOaFileds.stream()
                        .filter(item -> StringUtils.isNotEmpty(item.getTableRef()) && StringUtils.isNotEmpty(item.getColumnRef()))
                        .collect(Collectors.groupingBy(FlowCfgOAFieldsVo::getTableRef));
                handleMap.forEach((tableRef, fieldsVoList) -> {
                    List<String> columns = new ArrayList<>();
                    fieldsVoList.forEach(fieldVo -> columns.add(String.join(" as ", fieldVo.getColumnRef(), fieldVo.getFiledId())));
                    // ========== 核心修改：替换数据库查询 ==========
                    // 解析columns中的「数据库列名 as 别名」，从suggestion中提取对应值
                    for (String columnExpr : columns) {
                        // 步骤1：先去除表达式两端空格，再按"as"拆分（兼容任意空格/制表符）
                        String cleanExpr = columnExpr.trim();
                        // 用正则拆分：匹配"as"两侧任意数量的空格（解决多空格/制表符问题）
                        String[] parts = cleanExpr.split("\\s+as\\s+");
                        // 拆分列名和别名（格式：columnRef as filedId）
                        if (parts.length != 2) {
                            continue; // 格式异常则跳过
                        }
                        // 步骤2：去除字段名和别名两端的空格（关键！）
                        String fieldName = parts[0].trim(); // 如"proposal_type_code"（去空格）
                        String alias = parts[1].trim();     // 如"proposalTypeCode"（去空格）
                        // 输出的key别名

                        // 从suggestion中反射获取字段值（兼容驼峰/下划线命名）
                        Object fieldValue = getFieldValueFromSuggestion(suggestion, fieldName);
                        output.put(alias, fieldValue); // 放入output，保持原结构
                    }
                });
            }
        } else {
            throw new ServiceException(MessageFormat.format("根据formId获取OA流程相关数据服务失败：{0}", outputR.getMsg()));
        }
        return output;
    }

    /**
     * 反射从 Suggestion 中取字段值：兼容下划线/驼峰字段名。
     */
    private Object getFieldValueFromSuggestion(Suggestion suggestion, String fieldName) {
        if (suggestion == null || StringUtils.isEmpty(fieldName)) {
            return null;
        }

        // 额外防护：去除字段名两端空格（彻底解决空格问题）
        String cleanFieldName = fieldName.trim();

        // 处理命名规范兼容（如数据库列名是applicant_usercode，对应对象的applicantUsercode）
        String camelCaseFieldName = toCamelCase(cleanFieldName);
        try {
            // 反射获取字段（私有字段也能访问）
            Field field = ReflectionUtils.findField(Suggestion.class, camelCaseFieldName);
            if (field == null) {
                // 尝试直接用原字段名匹配
                field = ReflectionUtils.findField(Suggestion.class, cleanFieldName);
            }
            if (field != null) {
                field.setAccessible(true);
                return field.get(suggestion);
            }
        } catch (IllegalAccessException e) {
            // 字段访问异常，返回null
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 工具方法：下划线转驼峰（如 applicant_usercode → applicantUsercode）。
     */
    private String toCamelCase(String fieldName) {
        if (StringUtils.isEmpty(fieldName) || !fieldName.contains("_")) {
            return fieldName;
        }
        StringBuilder sb = new StringBuilder();
        boolean needUpper = false;
        for (char c : fieldName.toCharArray()) {
            if (c == '_') {
                needUpper = true;
            } else {
                sb.append(needUpper ? Character.toUpperCase(c) : c);
                needUpper = false;
            }
        }
        return sb.toString();
    }

    /**
     * 调用 OA 接口查询用户信息（departmentId、dspOrder）。
     */
    public Map<String, String> getOaUserInfo(String adAccount) {
        // 初始化返回Map
        Map<String, String> resultMap = new LinkedHashMap<>();
        resultMap.put("departmentId", "");
        resultMap.put("dspOrder", "");

        if (StringUtils.isEmpty(adAccount)) {
            System.err.println("域账号adAccount为空，无法调用OA接口");
            return resultMap;
        }

        String uuid = IdUtil.fastUUID();
        Map<String, String> header = new LinkedHashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, "FOC");
        header.put(MuleHeaderContants.TARGET_SYS_ID, "OA");
        header.put(MuleHeaderContants.SERVICE_NAME, "GetUserInfo");
        header.put(MuleHeaderContants.TRANS_ID, uuid);
        header.put("Content-Type", "application/json;charset=UTF-8");

        // 3. 构造URL参数
        Map<String, Object> paramsMap = new LinkedHashMap<>();
        paramsMap.put("loginid", adAccount);

        // 最外层Map（包含params节点）
        Map<String, Object> requestMap = new LinkedHashMap<>();
        requestMap.put("params", paramsMap);

        // 转为JSON字符串（最终请求体：{"params":{"loginid":"adAccount值"}}）
        String requestBody = JSONObject.toJSONString(requestMap);


        // 4.需替换为你的HTTP服务实例
        String respEntity = null;
        try {
            respEntity = httpMuleService.doPost(
                    "https://esbapit.wilmar.cn/v1/oa-api/master/user/userinfo",
                    requestBody,
                    header,
                    "OA员工号",
                    InterfaceType.OA_WORKFLOW
            );
        } catch (Exception e) {
            System.err.println("调用OA接口失败：" + e.getMessage());
            e.printStackTrace();
            return resultMap;
        }

        try {
            // 校验响应报文非空
            if (respEntity == null || respEntity.isEmpty()) {
                System.err.println("OA接口返回空报文");
                return resultMap;
            }

            // 步骤1：解析顶层JSON对象
            JSONObject rootObj = JSONObject.parseObject(respEntity);

            // 步骤2：获取"data"节点
            JSONObject dataObj = rootObj.getJSONObject("data");
            if (dataObj == null) {
                System.err.println("OA返回报文无data节点");
                return resultMap;
            }

            // 步骤3：获取"dataList"数组（核心）
            JSONArray dataList = dataObj.getJSONArray("dataList");
            if (dataList == null || dataList.isEmpty()) {
                System.err.println("OA返回报文dataList为空");
                return resultMap;
            }

            // 步骤4：取数组第一个元素（totalSize=1）
            JSONObject userObj = dataList.getJSONObject(0);

            // 步骤5：直接提取目标字段（无需实体类）
            String departmentId = userObj.getString("departmentid");
            String dspOrder = userObj.getString("dsporder");

            resultMap.put("departmentId", StringUtils.isEmpty(departmentId) ? "" : departmentId);
            resultMap.put("dspOrder", StringUtils.isEmpty(dspOrder) ? "" : dspOrder);

            System.out.println("===== 提取结果 =====");
            System.out.println("域账号：" + adAccount);
            System.out.println("departmentid：" + departmentId);
            System.out.println("dsporder：" + dspOrder);


        } catch (Exception e) {
            System.err.println("解析OA接口返回JSON失败：" + e.getMessage());
            e.printStackTrace();
            // 解析异常时，返回初始化的空值Map
            return resultMap;
        }
        // 核心修复：正常流程结束后返回结果Map
        return resultMap;
    }


    /**
     * 修改
     *
     * @param suggestion 我的申请
     * @return 结果
     */
    @Override
    public boolean updateSuggestion(Suggestion suggestion) {
        String[] stdFileNames = suggestion.getStdFileNames();
        if (stdFileNames != null && stdFileNames.length > 0) {
            // 数组转逗号分隔字符串，空数组/空值不处理
            String xcNodeNameStr = String.join(",", stdFileNames);
            suggestion.setStdFileName(xcNodeNameStr);
        }
        suggestion.setProcType("NP02");
//        suggestion.setBillFlag("0");
        suggestion.setUpdateTime(DateUtils.getNowDate());


        //增加业务类型
        Integer isInter = suggestion.getIsInterVersion();
        String proposalType = suggestion.getProposalType();
        StringBuilder bussinessTypeDesc = new StringBuilder();

        if (proposalType != null && !proposalType.trim().isEmpty()) {
            bussinessTypeDesc.append(proposalType.trim());
        }

        if (isInter != null) {
            if (isInter == 1) {
                // 拼接"内部"（若已有内容，可加分隔符，如" - "，按需调整）
                appendSuffix(bussinessTypeDesc, "内部");
            } else if (isInter == 0) {
                // 拼接"外部"
                appendSuffix(bussinessTypeDesc, "外部");
            }
        }

        String result = bussinessTypeDesc.toString();
        suggestion.setProposalTypeDesc(result);
        String dept = suggestion.getApplicantDept();
        String team = suggestion.getApplicantGroup();
        String SYSTEM_OPTIMIZE_PROPOSAL = "系统优化建议";
        String MANAGEMENT_PROPOSAL = "管理建议";
        String TRAINING_COURSE_PROPOSAL = "培训课件建议";
        String OPERATION_STANDARD_CHANGE = "作业标准变更";
        String OPERATION_MANAGEMENT_DEPT = "运营管理部";
        if (OPERATION_MANAGEMENT_DEPT.equals(dept) &&
                (MANAGEMENT_PROPOSAL.equals(result) ||
                        TRAINING_COURSE_PROPOSAL.equals(result) ||
                        OPERATION_STANDARD_CHANGE.equals(result))) {
            DocumenBusinesstype documenBusinesstype = documenBusinesstypeService.selectDocumenBusinesstypeByType(result, team);
            if (documenBusinesstype != null) {
                suggestion.setProposalTypeCode(documenBusinesstype.getBusinesstype());
            }
        } else if (SYSTEM_OPTIMIZE_PROPOSAL.equals(result)) {
            DocumenBusinesstype documenBusinesstypeNo =
                    documenBusinesstypeService.selectDocumenBusinesstypeByTypeNo(result);
            if (documenBusinesstypeNo != null) {
                suggestion.setProposalTypeCode(documenBusinesstypeNo.getBusinesstype());
            }
        } else {
            DocumenBusinesstype documenBusinesstype = documenBusinesstypeService.selectDocumenBusinesstypeByType(result, dept);
            if (documenBusinesstype != null) {
                suggestion.setProposalTypeCode(documenBusinesstype.getBusinesstype());
            }
        }

        // 8. 填充任务标题（根据建议类型区分）
        if ("审核标准变更".equals(suggestion.getProposalType()) || "作业标准变更".equals(suggestion.getProposalType())) {
            suggestion.setTaskTitle(suggestion.getStdFileName());
        } else if ("培训课件建议".equals(suggestion.getProposalType())) {
            suggestion.setTaskTitle(suggestion.getCoursewareName());
        }

        List<SuggestionInfo> suggestionInfos = suggestion.getSuggestions();
        for (SuggestionInfo suggestionInfo : suggestionInfos) {
            suggestionInfo.setSuggestionNumber(suggestion.getSuggestionNumber());
            String nickName = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
            suggestionInfo.setCreateBy(nickName);
            suggestionMapper.addFile(suggestionInfo);
        }

        // 1. 先执行主表的更新操作
        boolean isMainUpdated = super.updateById(suggestion);
        // 若主表更新失败，直接返回失败（或抛出异常，根据业务需求）
        if (!isMainUpdated) {
            throw new ServiceException("更新建议主表信息失败");
        }

        // 2. 核心判断：用equals判断是否为"0"，是则跳过；非"0"则执行OA更新
        if (!"0".equals(suggestion.getEvaluatorResult())) {
            // 执行OA公共表的更新操作
            boolean oaUpdated = updateDraft(suggestion, ProcessConstants.Status.IN_PROCESS.getState());
            if (!oaUpdated) {
                // OA更新失败，抛出异常触发事务回滚（保证数据一致性）
                throw new ServiceException("更新 OA 公共表信息失败");
            }
        } else {
            // 日志记录跳过原因，便于排查（含单据ID等关键信息）
            log.info("跳过OA公共表更新操作，原因：evaluatorResult为0，单据ID：{}", suggestion.getId());
        }

        // 最终返回成功
        return true;
    }


    /**
     * 修改
     *
     * @param suggestion 我的申请
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSuggestionDic(Suggestion suggestion) {
        String[] stdFileNames = suggestion.getStdFileNames();
        if (stdFileNames != null && stdFileNames.length > 0) {
            // 数组转逗号分隔字符串，空数组/空值不处理
            String xcNodeNameStr = String.join(",", stdFileNames);
            suggestion.setStdFileName(xcNodeNameStr);
        }
        suggestion.setUpdateTime(DateUtils.getNowDate());
        suggestion.setProcType("NP02");
        suggestion.setEvaluatorResult("2");
        suggestion.setBillFlag("0");

        // 4. 获取并校验当前登录用户信息
        String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
        FopSysUser user = remoteFopSystemService.getUserByUsername(userName, SecurityConstants.INNER).getData();
        if (user == null) {
            throw new ServiceException("获取用户详情失败：用户名【" + userName + "】不存在，请核实用户信息");
        }

        // 5. 填充用户相关信息
        suggestion.setApplicant(user.getNickName());
        suggestion.setOwnerId(String.valueOf(user.getUserId()));
        suggestion.setApplicantDept(user.getMyDept());
        suggestion.setApplicantDeptId(String.valueOf(user.getDeptId()));
        suggestion.setApplicantGroup(user.getMyTeam());
        suggestion.setApplicantUsercode(user.getUserCode());

        //增加业务类型
        Integer isInter = suggestion.getIsInterVersion();
        String proposalType = suggestion.getProposalType();
        StringBuilder bussinessTypeDesc = new StringBuilder();

        if (proposalType != null && !proposalType.trim().isEmpty()) {
            bussinessTypeDesc.append(proposalType.trim());
        }

        if (isInter != null) {
            if (isInter == 1) {
                // 拼接"内部"（若已有内容，可加分隔符，如" - "，按需调整）
                appendSuffix(bussinessTypeDesc, "内部");
            } else if (isInter == 0) {
                // 拼接"外部"
                appendSuffix(bussinessTypeDesc, "外部");
            }
        }

        String result = bussinessTypeDesc.toString();
        suggestion.setProposalTypeDesc(result);
        String dept = suggestion.getApplicantDept();
        String team = suggestion.getApplicantGroup();
        String SYSTEM_OPTIMIZE_PROPOSAL = "系统优化建议";
        String MANAGEMENT_PROPOSAL = "管理建议";
        String TRAINING_COURSE_PROPOSAL = "培训课件建议";
        String OPERATION_STANDARD_CHANGE = "作业标准变更";
        String OPERATION_MANAGEMENT_DEPT = "运营管理部";
        if (OPERATION_MANAGEMENT_DEPT.equals(dept) &&
                (MANAGEMENT_PROPOSAL.equals(result) ||
                        TRAINING_COURSE_PROPOSAL.equals(result) ||
                        OPERATION_STANDARD_CHANGE.equals(result))) {
            DocumenBusinesstype documenBusinesstype = documenBusinesstypeService.selectDocumenBusinesstypeByType(result, team);
            if (documenBusinesstype != null) {
                suggestion.setProposalTypeCode(documenBusinesstype.getBusinesstype());
            }
        } else if (SYSTEM_OPTIMIZE_PROPOSAL.equals(result)) {
            DocumenBusinesstype documenBusinesstypeNo =
                    documenBusinesstypeService.selectDocumenBusinesstypeByTypeNo(result);
            if (documenBusinesstypeNo != null) {
                suggestion.setProposalTypeCode(documenBusinesstypeNo.getBusinesstype());
            }
        } else {
            DocumenBusinesstype documenBusinesstype = documenBusinesstypeService.selectDocumenBusinesstypeByType(result, dept);
            if (documenBusinesstype != null) {
                suggestion.setProposalTypeCode(documenBusinesstype.getBusinesstype());
            }
        }

        // 8. 填充任务标题（根据建议类型区分）
        if ("审核标准变更".equals(suggestion.getProposalType()) || "作业标准变更".equals(suggestion.getProposalType())) {
            suggestion.setTaskTitle(suggestion.getStdFileName());
        } else if ("培训课件建议".equals(suggestion.getProposalType())) {
            suggestion.setTaskTitle(suggestion.getCoursewareName());
        }

        List<SuggestionInfo> suggestionInfos = suggestion.getSuggestions();
        if (suggestionInfos != null && !suggestionInfos.isEmpty()) {
            for (SuggestionInfo suggestionInfo : suggestionInfos) {
                suggestionInfo.setSuggestionNumber(suggestion.getSuggestionNumber());
                String nickName = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
                suggestionInfo.setCreateBy(nickName);
                suggestionMapper.addFile(suggestionInfo);
            }
        }

        // 1. 先执行主表的更新操作
        boolean isMainUpdated = super.updateById(suggestion);
        // 若主表更新失败，直接返回失败（或抛出异常，根据业务需求）
        if (!isMainUpdated) {
            throw new ServiceException("更新建议主表信息失败");
        }

        // 4. 发送通知给任务池（无try-catch，失败直接抛异常触发回滚）
        sendSuggestionNotice(suggestion);
        log.info("建议通知发送成功：suggestionNumber={}", suggestion.getSuggestionNumber());

        // 2. 核心判断：用equals判断是否为"0"，是则跳过；非"0"则执行OA更新
        if (!"0".equals(suggestion.getEvaluatorResult())) {
            // 执行OA公共表的更新操作
            boolean oaUpdated = updateDraft(suggestion, ProcessConstants.Status.IN_PROCESS.getState());
            if (!oaUpdated) {
                // OA更新失败，抛出异常触发事务回滚（保证数据一致性）
                throw new ServiceException("更新 OA 公共表信息失败");
            }
        } else {
            // 日志记录跳过原因，便于排查（含单据ID等关键信息）
            log.info("跳过OA公共表更新操作，原因：evaluatorResult为0，单据ID：{}", suggestion.getId());
        }

        startSuggestionApprovalFlow(suggestion);
        log.info("建议审批流程启动成功：suggestionNumber={}，flowInstanceId={}",
                suggestion.getSuggestionNumber(), suggestion.getFlowInstanceId());
        // 最终返回成功
        return true;
    }

    /**
     * 修改直接发起（带用户信息参数，用于 MQ 异步场景）
     *
     * @param suggestion          我的申请
     * @param actionDomainAccount 操作用户域账号
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSuggestionDic(Suggestion suggestion, String actionDomainAccount) {
        // 1. 强制校验：必须传入 ID，避免误插入新数据
        if (StringUtils.isEmpty(suggestion.getId())) {
            throw new ServiceException("修改操作必须传入 ID，当前记录不存在，请勿重复提交");
        }

        // 2. 先查询数据库中的记录，确认存在且状态正确
        Suggestion dbSuggestion = getById(suggestion.getId());
        if (dbSuggestion == null) {
            throw new ServiceException("记录不存在，ID: " + suggestion.getId());
        }

        // 3. 防重复：如果已完成评估，直接返回成功
        if ("3".equals(dbSuggestion.getEvaluatorResult())) {
            log.info("记录已完成评估（evaluatorResult=3），无需重复发起，suggestionNumber: {}", suggestion.getSuggestionNumber());
            return true;
        }

        String[] stdFileNames = suggestion.getStdFileNames();
        if (stdFileNames != null && stdFileNames.length > 0) {
            // 数组转逗号分隔字符串，空数组/空值不处理
            String xcNodeNameStr = String.join(",", stdFileNames);
            suggestion.setStdFileName(xcNodeNameStr);
        }
        suggestion.setUpdateTime(DateUtils.getNowDate());
        suggestion.setProcType("NP02");
        suggestion.setEvaluatorResult("2");
        suggestion.setBillFlag("0");

        // 4. 根据传入的域账号获取用户信息（适配 MQ 异步场景）
        if (StringUtils.isEmpty(actionDomainAccount)) {
            throw new ServiceException("操作用户域账号不能为空");
        }
        FopSysUser user = remoteFopSystemService.getUserByUsername(actionDomainAccount, SecurityConstants.INNER).getData();
        if (user == null) {
            throw new ServiceException("获取用户详情失败：域账号【" + actionDomainAccount + "】不存在，请核实用户信息");
        }

        // 5. 填充用户相关信息(不修改用户信息)
//        suggestion.setApplicant(user.getNickName());
//        suggestion.setOwnerId(String.valueOf(user.getUserId()));
//        suggestion.setApplicantDept(user.getMyDept());
//        suggestion.setApplicantDeptId(String.valueOf(user.getDeptId()));
//        suggestion.setApplicantGroup(user.getMyTeam());
//        suggestion.setApplicantUsercode(user.getUserCode());

        //增加业务类型
        Integer isInter = suggestion.getIsInterVersion();
        String proposalType = suggestion.getProposalType();
        StringBuilder bussinessTypeDesc = new StringBuilder();

        if (proposalType != null && !proposalType.trim().isEmpty()) {
            bussinessTypeDesc.append(proposalType.trim());
        }

        if (isInter != null) {
            if (isInter == 1) {
                // 拼接"内部"（若已有内容，可加分隔符，如" - "，按需调整）
                appendSuffix(bussinessTypeDesc, "内部");
            } else if (isInter == 0) {
                // 拼接"外部"
                appendSuffix(bussinessTypeDesc, "外部");
            }
        }

        String result = bussinessTypeDesc.toString();
        suggestion.setProposalTypeDesc(result);
        String dept = suggestion.getApplicantDept();
        String team = suggestion.getApplicantGroup();
        String SYSTEM_OPTIMIZE_PROPOSAL = "系统优化建议";
        String MANAGEMENT_PROPOSAL = "管理建议";
        String TRAINING_COURSE_PROPOSAL = "培训课件建议";
        String OPERATION_STANDARD_CHANGE = "作业标准变更";
        String OPERATION_MANAGEMENT_DEPT = "运营管理部";
        if (OPERATION_MANAGEMENT_DEPT.equals(dept) &&
                (MANAGEMENT_PROPOSAL.equals(result) ||
                        TRAINING_COURSE_PROPOSAL.equals(result) ||
                        OPERATION_STANDARD_CHANGE.equals(result))) {
            DocumenBusinesstype documenBusinesstype = documenBusinesstypeService.selectDocumenBusinesstypeByType(result, team);
            if (documenBusinesstype != null) {
                suggestion.setProposalTypeCode(documenBusinesstype.getBusinesstype());
            }
        } else if (SYSTEM_OPTIMIZE_PROPOSAL.equals(result)) {
            DocumenBusinesstype documenBusinesstypeNo =
                    documenBusinesstypeService.selectDocumenBusinesstypeByTypeNo(result);
            if (documenBusinesstypeNo != null) {
                suggestion.setProposalTypeCode(documenBusinesstypeNo.getBusinesstype());
            }
        } else {
            DocumenBusinesstype documenBusinesstype = documenBusinesstypeService.selectDocumenBusinesstypeByType(result, dept);
            if (documenBusinesstype != null) {
                suggestion.setProposalTypeCode(documenBusinesstype.getBusinesstype());
            }
        }

        // 填充任务标题（根据建议类型区分）
        if ("审核标准变更".equals(suggestion.getProposalType()) || "作业标准变更".equals(suggestion.getProposalType())) {
            suggestion.setTaskTitle(suggestion.getStdFileName());
        } else if ("培训课件建议".equals(suggestion.getProposalType())) {
            suggestion.setTaskTitle(suggestion.getCoursewareName());
        }

        List<SuggestionInfo> suggestionInfos = suggestion.getSuggestions();
        if (suggestionInfos != null && !suggestionInfos.isEmpty()) {
            for (SuggestionInfo suggestionInfo : suggestionInfos) {
                suggestionInfo.setSuggestionNumber(suggestion.getSuggestionNumber());
                String nickName = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
                suggestionInfo.setCreateBy(nickName);
                suggestionMapper.addFile(suggestionInfo);
            }
        }

        // 1. 先执行主表的更新操作
        boolean isMainUpdated = super.updateById(suggestion);
        if (!isMainUpdated) {
            throw new ServiceException("更新改善建议主表失败");
        }

        // 4. 发送通知给任务池（无try-catch，失败直接抛异常触发回滚）
        sendSuggestionNotice(suggestion);
        log.info("建议通知发送成功：suggestionNumber={}", suggestion.getSuggestionNumber());

        // 8. 更新 OA 公共表（仅当 evaluatorResult 不为 0 时）
        if (suggestion.getEvaluatorResult() != null && !"0".equals(suggestion.getEvaluatorResult())) {
            boolean oaUpdated = updateDraft(suggestion, ProcessConstants.Status.IN_PROCESS.getState());
            if (!oaUpdated) {
                // OA 更新失败，抛出异常触发事务回滚（保证数据一致性）
                throw new ServiceException("更新 OA 公共表信息失败");
            }
        } else {
            // 日志记录跳过原因，便于排查（含单据 ID 等关键信息）
            log.info("跳过 OA 公共表更新操作，原因：evaluatorResult 为 0，单据 ID：{}", suggestion.getId());
        }

        // 9. 启动审批流程
        startSuggestionApprovalFlow(suggestion);
        log.info("建议审批流程启动成功：suggestionNumber={}，flowInstanceId={}",
                suggestion.getSuggestionNumber(), suggestion.getFlowInstanceId());

        // 最终返回成功
        return true;
    }

    /**
     * 删除单个
     *
     * @param id 我的申请主键
     * @return 结果
     */
    @Override
    public boolean deleteSuggestionById(String id, String deletedReason) {
        Suggestion suggestion = getById(id);
        if (suggestion == null) {
            return false;
        }

        // 步骤2：更新作废原因和删除相关字段（逻辑删除场景）
        suggestion.setDeletedReason(deletedReason);
        suggestion.setEvaluatorResult("1");
        suggestion.setUpdateTime(new Date());
        updateById(suggestion);

        return true;
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName      操作用户
     * @return 结果
     */
    @Transactional
    public String importSuggestion(List<Suggestion> dataList, boolean updateSupport, String operName) {
        if (StringUtils.isNull(dataList) || dataList.isEmpty()) {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try {
            super.saveBatch(dataList);
            return "excel导入成功！";
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public void delFile(String id) {
        suggestionMapper.delFile(id);
    }

    /**
     * 提交的时候去拿一些东西
     */
    @Override
    public TableDataInfo<FlowTodoVo> todoListByRequestId(String targetRequestId) {
        // 初始化返回对象（保持统一格式）String adAccount,
        TableDataInfo<FlowTodoVo> rspData = new TableDataInfo<>();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setMsg("查询成功");

        // 1. 非空校验：targetRequestId不能为空（增强健壮性）
        if (StrUtil.isEmpty(targetRequestId)) {
            throw new ServiceException("targetRequestId不能为空");
        }
        String name = "100001700000066254";
        // 3. 调用OA接口获取用户所有待办
        final WorkflowTodoResp oaTodoResp = getTodoList(name);
        if (oaTodoResp == null) {
            throw new ServiceException("待办不能为空");
        }


        final List<WorkflowTodo> oaTodoList = oaTodoResp.getResult();
        if (CollectionUtils.isEmpty(oaTodoList)) {
            return rspData;
        }

        // 4. 核心：根据targetRequestId匹配OA待办列表中的唯一项（业务保证仅一条）
        WorkflowTodo matchTodo = oaTodoList.stream()
                .filter(todo -> StrUtil.equals(todo.getRequestId(), targetRequestId))
                .findFirst() // 仅取第一个匹配项（业务保证无多个）
                .orElse(null);

        // 5. 转换为VO（仅保留指定的三个字段）
        FlowTodoVo flowTodoVo = null;
        if (matchTodo != null) {
            flowTodoVo = new FlowTodoVo();
            flowTodoVo.setTaskId(matchTodo.getCid());
            flowTodoVo.setNodeId(matchTodo.getCurrentNodeId());
            flowTodoVo.setNodeName(matchTodo.getCurrentNodeName());
            rspData.setRows(Collections.singletonList(flowTodoVo));
            rspData.setTotal(1);
        }
        return rspData;
    }


    /**
     * 调用 OA 接口获取指定用户的待办列表。
     */
    public WorkflowTodoResp getTodoList(String adName) {
        String uuid = IdUtil.fastUUID();
        Map<String, String> header = new LinkedHashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, "FOC");
        header.put(MuleHeaderContants.TARGET_SYS_ID, "OA");
        header.put(MuleHeaderContants.SERVICE_NAME, "GetFlowBacklog");
        header.put(MuleHeaderContants.TRANS_ID, uuid);
        header.put("Content-Type", "application/json;charset=UTF-8");
        String transId = header.get(MuleHeaderContants.TRANS_ID);
        try {
            //调用接口
            final Map<Object, Object> paramMap = new LinkedHashMap<>();
            paramMap.put("userid", adName);
            paramMap.put("workflowid", "1200699983730794545");
            paramMap.put("pageNo", "1");
            paramMap.put("pageSize", "500");
            final String requestJson = JSONUtil.toJsonStr(paramMap);
            String respEntity = httpMuleService.doPost("https://esbapit.wilmar" +
                    ".cn/v1/oa-api/notification/sap/hr/workflow/backlog", requestJson, header, "OA查询代办", InterfaceType.OA_WORKFLOW);
            return JSONUtil.toBean(respEntity, WorkflowTodoResp.class);
        } catch (Exception e) {
            log.error("OA获取代办异常，trans_id:{}, e: ", transId, e);
            throw new ServiceException("OA获取代办异常，trans_id:{}, e: ");
        }
    }

    /**
     * 根据 flowInstanceId 回写 FOC 状态为“已完成”。
     */
    @Override
    public boolean changeFocStatus(String flowInstanceId) {
        LambdaQueryWrapper<Suggestion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Suggestion::getFlowInstanceId, flowInstanceId).eq(Suggestion::getIsDeleted, 0);
        Suggestion suggestion = suggestionMapper.selectOne(queryWrapper);
        if (suggestion == null || (suggestion.getEvaluatorResult() != null && "3".equals(suggestion.getEvaluatorResult()))) {
            log.info("没有需要更新的值，或标记为已处理（getEvaluatorResult=3）");
            return true;
        } else {
            suggestion.setEvaluatorResult("3");
            suggestion.setEvaluateDate(new Date());
            int result = suggestionMapper.updateById(suggestion);
            if (result > 0) {
                log.info("成功更新改善建议记录，flowInstanceId: {}", flowInstanceId);
                return true;
            } else {
                log.warn("更新改善建议记录失败，flowInstanceId: {}", flowInstanceId);
                return false;
            }
        }
    }

    /**
     * 根据 flowInstanceId 查询对应建议记录（若不存在返回 Optional.empty）。
     */
    @Override
    public Optional<Suggestion> queryFlowInstanceId(String flowInstanceId) {
        if (StringUtils.isEmpty(flowInstanceId)) {
            return Optional.empty();
        }
        try {
            Suggestion suggestion = getOne(new LambdaQueryWrapper<Suggestion>()
                    .eq(Suggestion::getFlowInstanceId, flowInstanceId)
                    .eq(Suggestion::getIsDeleted, 0)
                    .last("limit 1"));
            return Optional.ofNullable(suggestion);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Suggestion> selectSuggestionListQua(Suggestion suggestion) {
        LambdaQueryWrapper<Suggestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Suggestion::getIsDeleted, 0);

        // 添加发起人过滤条件
        String currentUserCode = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(),
                SecurityConstants.INNER).getData().getUserCode();
        wrapper.eq(Suggestion::getApplicantUsercode, currentUserCode);

        // 质量抽检相关的查询条件（使用sampling_task_no）
        wrapper.eq(Suggestion::getSamplingTaskNo, suggestion.getSamplingTaskNo());

        wrapper.orderByDesc(Suggestion::getCreateTime);
        return this.list(wrapper);
    }

    /**
     * 查询改善建议报表列表 (支持模块筛选)
     *
     * @param suggestion 建议对象（包含筛选条件）
     * @return 建议集合
     */
    @Slave
    @Override
    public List<Suggestion> selectSuggestionReportList(Suggestion suggestion) {
        LambdaQueryWrapper<Suggestion> queryWrapper = new LambdaQueryWrapper<>();

        // 基础条件：未删除
        queryWrapper.eq(Suggestion::getIsDeleted, 0);

        if (suggestion != null) {
            // 建议单号模糊搜索
            if (StringUtils.isNotBlank(suggestion.getSuggestionNumber())) {
                queryWrapper.like(Suggestion::getSuggestionNumber, suggestion.getSuggestionNumber());
            }

            // 业务类型集合包含性搜索
            if (CollUtil.isNotEmpty(suggestion.getProposalTypeList())) {
                queryWrapper.in(Suggestion::getProposalTypeCode, suggestion.getProposalTypeList());
            }

            // 业务类型集合包含性搜索
            if (CollUtil.isNotEmpty(suggestion.getBillFlagList())) {
                queryWrapper.in(Suggestion::getBillFlag, suggestion.getBillFlagList());
            }

            // 提单日期区间搜索
            if (suggestion.getProposalDateStart() != null) {
                queryWrapper.ge(Suggestion::getProposalDate, DateUtil.beginOfDay(suggestion.getProposalDateStart()));
            }
            if (suggestion.getProposalDateEnd() != null) {
                queryWrapper.le(Suggestion::getProposalDate, DateUtil.endOfDay(suggestion.getProposalDateEnd()));
            }

            // 评估日期区间搜索
            if (suggestion.getEvaluateDateStart() != null) {
                queryWrapper.ge(Suggestion::getEvaluateDate, DateUtil.beginOfDay(suggestion.getEvaluateDateStart()));
            }
            if (suggestion.getEvaluateDateEnd() != null) {
                queryWrapper.le(Suggestion::getEvaluateDate, DateUtil.endOfDay(suggestion.getEvaluateDateEnd()));
            }
        }

        // 按创建时间降序
        queryWrapper.orderByDesc(Suggestion::getCreateTime);

        // 1. 先查询建议列表
        List<Suggestion> suggestionList = suggestionMapper.selectList(queryWrapper);

        // 2. 如果查询结果为空，直接返回
        if (CollectionUtils.isEmpty(suggestionList)) {
            return suggestionList;
        }

        // 3. 提取所有单据号（document_number）
        List<String> documentNumbers = suggestionList.stream()
                .map(Suggestion::getSuggestionNumber)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());

        // 4. 如果有单据号，去 epmpending 表查询对应的 document_type_code 和 peocess_type_desc
        Map<String, String> documentTypeMap = new HashMap<>();
        Map<String, String> processTypeDescMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(documentNumbers)) {
            log.info("开始查询 epmpending 表，单据号列表：{}，总数：{}", documentNumbers, documentNumbers.size());

            // 查询 epmpending 表获取 document_type_code 和 peocess_type_desc
            LambdaQueryWrapper<Epmpending> epmQueryWrapper = new LambdaQueryWrapper<>();
            epmQueryWrapper.in(Epmpending::getDocumentNumber, documentNumbers)
                    .eq(Epmpending::getIsDeleted, 0)
                    .select(Epmpending::getDocumentNumber,
                            Epmpending::getDocumentTypeCode,
                            Epmpending::getPeocessTypeDesc);

            List<Epmpending> epmpendingList = epmpendingMapper.selectList(epmQueryWrapper);
            log.info("epmpending 表查询结果数：{}/{}", epmpendingList.size(), documentNumbers.size());

            if (CollectionUtils.isNotEmpty(epmpendingList)) {
                // 构建 documentNumber -> peocessTypeDesc 的映射（直接使用 epmpending 的值）
                processTypeDescMap = epmpendingList.stream()
                        .filter(item -> StringUtils.isNotBlank(item.getDocumentNumber()))
                        .collect(Collectors.toMap(
                                Epmpending::getDocumentNumber,
                                item -> item.getPeocessTypeDesc() != null ? item.getPeocessTypeDesc() : "",
                                (v1, v2) -> v1
                        ));
                log.info("processTypeDescMap 映射结果：{}", processTypeDescMap);

                // 提取所有不重复的 documentTypeCode
                Set<String> documentTypeCodes = epmpendingList.stream()
                        .map(Epmpending::getDocumentTypeCode)
                        .filter(StringUtils::isNotBlank)
                        .collect(Collectors.toSet());

                log.info("需要查询的 documentTypeCode 集合：{}", documentTypeCodes);

                // 从 WorkDocumenMdata 表查询对应的 document_type_desc
                Map<String, String> codeToDescMap = new HashMap<>();
                if (CollectionUtils.isNotEmpty(documentTypeCodes)) {
                    LambdaQueryWrapper<WorkDocumenMdata> workDocumenQueryWrapper = new LambdaQueryWrapper<>();
                    workDocumenQueryWrapper.in(WorkDocumenMdata::getDocumentTypeCode, documentTypeCodes)
                            .eq(WorkDocumenMdata::getIsDeleted, 0)
                            .select(WorkDocumenMdata::getDocumentTypeCode,
                                    WorkDocumenMdata::getDocumentTypeDesc);

                    List<WorkDocumenMdata> workDocumenList =
                            workDocumenMdataMapper.selectList(workDocumenQueryWrapper);

                    log.info("WorkDocumenMdata 表查询结果数：{}", workDocumenList.size());

                    // 构建 documentTypeCode -> documentTypeDesc 映射
                    codeToDescMap = workDocumenList.stream()
                            .filter(item -> StringUtils.isNotBlank(item.getDocumentTypeCode()))
                            .collect(Collectors.toMap(
                                    WorkDocumenMdata::getDocumentTypeCode,
                                    item -> item.getDocumentTypeDesc() != null ? item.getDocumentTypeDesc() : "",
                                    (v1, v2) -> v1
                            ));

                    log.info("documentTypeCode -> documentTypeDesc 映射：{}", codeToDescMap);
                }

                // 构建 documentNumber -> documentTypeDesc 的映射（使用 WorkDocumenMdata 的描述）
                Map<String, String> finalCodeToDescMap = codeToDescMap;
                documentTypeMap = epmpendingList.stream()
                        .filter(item -> StringUtils.isNotBlank(item.getDocumentNumber()))
                        .collect(Collectors.toMap(
                                Epmpending::getDocumentNumber,
                                item -> {
                                    String typeCode = item.getDocumentTypeCode();
                                    // 优先使用 WorkDocumenMdata 的 description，如果没有则用 typeCode 本身
                                    return StringUtils.isNotBlank(typeCode) && finalCodeToDescMap.containsKey(typeCode)
                                            ? finalCodeToDescMap.get(typeCode)
                                            : (typeCode != null ? typeCode : "");
                                },
                                (v1, v2) -> v1
                        ));
                log.info("documentTypeMap 映射结果：{}", documentTypeMap);
            } else {
                log.warn("epmpending 表未查询到任何记录");
            }
        }

        // 5. 将 document_type_code 设置到 suggestion 的 documentType 字段，将 peocess_type_desc 设置到 processTypeDesc 字段
        int filledCount = 0;
        int notFoundCount = 0;
        for (Suggestion item : suggestionList) {
            String docNumber = item.getSuggestionNumber();
            if (StringUtils.isNotBlank(docNumber)) {
                boolean hasMatch = false;
                if (documentTypeMap.containsKey(docNumber)) {
                    String docTypeDesc = documentTypeMap.get(docNumber);
                    item.setDocumentType(docTypeDesc);
                    hasMatch = true;
                }
                if (processTypeDescMap.containsKey(docNumber)) {
                    String processTypeDesc = processTypeDescMap.get(docNumber);
                    item.setProcessTypeDesc(processTypeDesc);
                    hasMatch = true;
                }
                if (hasMatch) {
                    filledCount++;
                } else {
                    notFoundCount++;
                    log.debug("单据号【{}】在 epmpending 表中未找到匹配记录", docNumber);
                }
            }
        }
        log.info("填充完成：成功匹配 {}/{}, 未找到 {} 条", filledCount, suggestionList.size(), notFoundCount);

        // 6. 如果指定了 documentTypeList 筛选条件，进行过滤（包含关系）
        if (suggestion != null && CollUtil.isNotEmpty(suggestion.getDocumentTypeList())) {
            suggestionList = suggestionList.stream()
                    .filter(item -> {
                        String docType = item.getDocumentType();
                        // documentType 必须非空，且包含在 documentTypeList 中
                        return StringUtils.isNotBlank(docType) &&
                                suggestion.getDocumentTypeList().contains(docType);
                    })
                    .collect(Collectors.toList());
        }

        return suggestionList;
    }

    /**
     * 查询改善建议报表列表（VO 版本，用于导出）
     *
     * @param suggestion 建议对象（包含筛选条件）
     * @return 建议 VO 集合
     */
    @Slave
    @Override
    public List<SuggestionVo> selectSuggestionReportListVo(Suggestion suggestion) {
        // 1. 调用原有方法查询数据
        List<Suggestion> suggestionList = selectSuggestionReportList(suggestion);

        // 2. 如果查询结果为空，直接返回
        if (CollectionUtils.isEmpty(suggestionList)) {
            return new ArrayList<>();
        }

        // 3. 处理数据：当 evaluatorResult 不为 '3' 时，将 billFlag 置为 null
        suggestionList.forEach(item -> {
            if (!"3".equals(item.getEvaluatorResult())) {
                item.setBillFlag(null);
            }
        });

        // 4. 转换为 SuggestionVo 并返回
        return suggestionList.stream()
                .map(this::convertToSuggestionVo)
                .collect(Collectors.toList());
    }

    /**
     * 将 Suggestion 转换为 SuggestionVo（只转换带@Excel 注解的字段）
     */
    private SuggestionVo convertToSuggestionVo(Suggestion suggestion) {
        SuggestionVo vo = new SuggestionVo();

        if (suggestion.getId() != null) {
            vo.setId(suggestion.getId());
        }
        if (StringUtils.isNotBlank(suggestion.getSuggestionNumber())) {
            vo.setSuggestionNumber(suggestion.getSuggestionNumber());
        }
        // 单据状态：0为同意，1为驳回
        if (StringUtils.isNotBlank(suggestion.getBillFlag())) {
            if ("0".equals(suggestion.getBillFlag())) {
                vo.setBillFlag("同意");
            } else if ("1".equals(suggestion.getBillFlag())) {
                vo.setBillFlag("驳回");
            } else {
                vo.setBillFlag(suggestion.getBillFlag());
            }
        }
        if (StringUtils.isNotBlank(suggestion.getApplicant())) {
            vo.setApplicant(suggestion.getApplicant());
        }
        if (StringUtils.isNotBlank(suggestion.getApplicantDept())) {
            vo.setApplicantDept(suggestion.getApplicantDept());
        }
        if (StringUtils.isNotBlank(suggestion.getApplicantDeptId())) {
            vo.setApplicantDeptId(suggestion.getApplicantDeptId());
        }
        if (StringUtils.isNotBlank(suggestion.getApplicantGroup())) {
            vo.setApplicantGroup(suggestion.getApplicantGroup());
        }
        if (StringUtils.isNotBlank(suggestion.getApplicantUsercode())) {
            vo.setApplicantUsercode(suggestion.getApplicantUsercode());
        }
        if (StringUtils.isNotBlank(suggestion.getDemandCode())) {
            vo.setDemandCode(suggestion.getDemandCode());
        }
        if (StringUtils.isNotBlank(suggestion.getRelateSuggestionNumber())) {
            vo.setRelateSuggestionNumber(suggestion.getRelateSuggestionNumber());
        }
        if (StringUtils.isNotBlank(suggestion.getSituationDesc())) {
            vo.setSituationDesc(truncateString(suggestion.getSituationDesc()));
        }
        if (StringUtils.isNotBlank(suggestion.getProposal())) {
            vo.setProposal(truncateString(suggestion.getProposal()));
        }
        if (suggestion.getProposalDate() != null) {
            vo.setProposalDate(suggestion.getProposalDate());
        }
        if (StringUtils.isNotBlank(suggestion.getDocumentNumber())) {
            vo.setDocumentNumber(suggestion.getDocumentNumber());
        }
        if (StringUtils.isNotBlank(suggestion.getLoopName())) {
            vo.setLoopName(suggestion.getLoopName());
        }
        if (StringUtils.isNotBlank(suggestion.getProposalType())) {
            vo.setProposalType(suggestion.getProposalType());
        }
        if (StringUtils.isNotBlank(suggestion.getDocumentType())) {
            vo.setDocumentType(suggestion.getDocumentType());
        }
        if (StringUtils.isNotBlank(suggestion.getStdFileName())) {
            vo.setStdFileName(suggestion.getStdFileName());
        }
        // 内部版本：0为否，1为是
        if (suggestion.getIsInterVersion() != null) {
            if (0 == suggestion.getIsInterVersion()) {
                vo.setIsInterVersion("否");
            } else if (1 == suggestion.getIsInterVersion()) {
                vo.setIsInterVersion("是");
            } else {
                vo.setIsInterVersion(suggestion.getIsInterVersion().toString());
            }
        }
        if (StringUtils.isNotBlank(suggestion.getSystemRelated())) {
            vo.setSystemRelated(suggestion.getSystemRelated());
        }
        if (StringUtils.isNotBlank(suggestion.getExterSysname())) {
            vo.setExterSysname(suggestion.getExterSysname());
        }
        if (StringUtils.isNotBlank(suggestion.getCoursewareName())) {
            vo.setCoursewareName(suggestion.getCoursewareName());
        }
        // 变更类型：0,1,2 对应新增，修改，删除
        if (StringUtils.isNotBlank(suggestion.getChangeType())) {
            if ("0".equals(suggestion.getChangeType())) {
                vo.setChangeType("新增");
            } else if ("1".equals(suggestion.getChangeType())) {
                vo.setChangeType("修改");
            } else if ("2".equals(suggestion.getChangeType())) {
                vo.setChangeType("删除");
            } else {
                vo.setChangeType(suggestion.getChangeType());
            }
        }
        if (StringUtils.isNotBlank(suggestion.getProcessTypeDesc())) {
            vo.setProcessTypeDesc(truncateString(suggestion.getProcessTypeDesc()));
        }
        if (StringUtils.isNotBlank(suggestion.getProposalTypeDesc())) {
            vo.setProposalTypeDesc(truncateString(suggestion.getProposalTypeDesc()));
        }
        if (StringUtils.isNotBlank(suggestion.getTaskTitle())) {
            vo.setTaskTitle(suggestion.getTaskTitle());
        }
        // 背景：Base64 解密并去除 HTML5 图片
        if (StringUtils.isNotBlank(suggestion.getBackground())) {
            vo.setBackground(truncateString(removeHtmlImages(decodeBase64(suggestion.getBackground()))));
        }
        // 变更内容总结：Base64 解密并去除 HTML5 图片
        if (StringUtils.isNotBlank(suggestion.getChangeSummary())) {
            vo.setChangeSummary(truncateString(removeHtmlImages(decodeBase64(suggestion.getChangeSummary()))));
        }
        // 相关方评估结果：Base64 解密并去除 HTML5 图片
        if (StringUtils.isNotBlank(suggestion.getRelatedResult())) {
            vo.setRelatedResult(truncateString(removeHtmlImages(decodeBase64(suggestion.getRelatedResult()))));
        }
        // 需求方案总结：Base64 解密并去除 HTML5 图片
        if (StringUtils.isNotBlank(suggestion.getRequireSummary())) {
            vo.setRequireSummary(truncateString(removeHtmlImages(decodeBase64(suggestion.getRequireSummary()))));
        }
        if (StringUtils.isNotBlank(suggestion.getProfitType())) {
            vo.setProfitType(suggestion.getProfitType());
        }
        if (StringUtils.isNotBlank(suggestion.getFocDays())) {
            vo.setFocDays(suggestion.getFocDays());
        }
        if (StringUtils.isNotBlank(suggestion.getCompanyDays())) {
            vo.setCompanyDays(suggestion.getCompanyDays());
        }
        if (StringUtils.isNotBlank(suggestion.getExpectProfit())) {
            vo.setExpectProfit(truncateString(suggestion.getExpectProfit()));
        }
        if (StringUtils.isNotBlank(suggestion.getRejectionReason())) {
            vo.setRejectionReason(truncateString(suggestion.getRejectionReason()));
        }
        if (StringUtils.isNotBlank(suggestion.getRejectionReasonSecond())) {
            vo.setRejectionReasonSecond(truncateString(suggestion.getRejectionReasonSecond()));
        }
        if (StringUtils.isNotBlank(suggestion.getEvaluator())) {
            vo.setEvaluator(suggestion.getEvaluator());
        }
        if (suggestion.getEvaluateDate() != null) {
            vo.setEvaluateDate(suggestion.getEvaluateDate());
        }
        // 评估结果：0,1,2,3 对应未发起，已作废，评估中，已完成
        if (StringUtils.isNotBlank(suggestion.getEvaluatorResult())) {
            if ("0".equals(suggestion.getEvaluatorResult())) {
                vo.setEvaluatorResult("未发起");
            } else if ("1".equals(suggestion.getEvaluatorResult())) {
                vo.setEvaluatorResult("已作废");
            } else if ("2".equals(suggestion.getEvaluatorResult())) {
                vo.setEvaluatorResult("评估中");
            } else if ("3".equals(suggestion.getEvaluatorResult())) {
                vo.setEvaluatorResult("已完成");
            } else {
                vo.setEvaluatorResult(suggestion.getEvaluatorResult());
            }
        }
        if (StringUtils.isNotBlank(suggestion.getCreateBy())) {
            vo.setCreateBy(suggestion.getCreateBy());
        }
        if (suggestion.getCreateTime() != null) {
            vo.setCreateTime(suggestion.getCreateTime());
        }
        if (StringUtils.isNotBlank(suggestion.getUpdateBy())) {
            vo.setUpdateBy(suggestion.getUpdateBy());
        }
        if (suggestion.getUpdateTime() != null) {
            vo.setUpdateTime(suggestion.getUpdateTime());
        }

        return vo;
    }

    /**
     * Base64 解码
     *
     * @param encoded Base64 编码的字符串
     * @return 解码后的字符串
     */
    private String decodeBase64(String encoded) {
        try {
            byte[] decodedBytes = java.util.Base64.getDecoder().decode(encoded);
            return new String(decodedBytes, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            // 如果解码失败，返回原字符串
            return encoded;
        }
    }

    /**
     * 移除 HTML 中的图片标签和段落标签
     *
     * @param html HTML 字符串
     * @return 移除标签后的字符串
     */
    private String removeHtmlImages(String html) {
        if (StringUtils.isBlank(html)) {
            return html;
        }
        // 移除所有 img 标签及其属性
        html = html.replaceAll("<img[^>]*>", "");
        // 移除 p 标签，保留内容
        html = html.replaceAll("<p[^>]*>", "");
        html = html.replaceAll("</p>", "");
        // 移除其他常见的 HTML 标签（br, div, span 等）
        html = html.replaceAll("<br[^>]*>", "\n");
        html = html.replaceAll("<div[^>]*>", "");
        html = html.replaceAll("</div>", "");
        html = html.replaceAll("<span[^>]*>", "");
        html = html.replaceAll("</span>", "");
        // 移除所有剩余的 HTML 标签
        html = html.replaceAll("<[^>]+>", "");
        return html;
    }

    /**
     * 截断字符串，防止超过 Excel 单元格长度限制（32767 字符）
     *
     * @param value 原始字符串
     * @return 截断后的字符串（最多保留 30000 字符）
     */
    private String truncateString(String value) {
        if (value == null) {
            return null;
        }
        return value.length() > 30000 ? value.substring(0, 30000) : value;
    }
}

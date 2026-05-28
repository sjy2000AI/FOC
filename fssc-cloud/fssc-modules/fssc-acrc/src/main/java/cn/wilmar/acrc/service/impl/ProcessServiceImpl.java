package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.exception.GenerateBarcodeException;
import cn.wilmar.acrc.service.IAcrcFormOperationLogService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.api.fop.work.RemoteFopWorkService;
import cn.wilmar.api.fop.work.domain.vo.DocumentCommitVO;
import cn.wilmar.flowable.api.RemoteFlowFormDataService;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.RemoteFlowTaskService;
import cn.wilmar.flowable.api.RemoteSysFormService;
import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.FormCommonData;
import cn.wilmar.flowable.api.domain.vo.FlowCfgOAFieldsVo;
import cn.wilmar.flowable.api.domain.vo.FlowPreviewVo;
import cn.wilmar.flowable.api.domain.vo.FlowStartVo;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.*;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.system.api.RemoteSysCommonService;
import com.ruoyi.system.api.domain.SysDept;
import com.ruoyi.system.api.domain.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotEmpty;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 流程服务实现类
 * @Author: xinpu
 * @Date: 2024-04-09 9:09
 * @version: v1.0
 **/
@Service
@Slf4j
public class ProcessServiceImpl implements IProcessService {
    public static final String ERROR_MSG = "单据号：%s：【OA报错描述：%s】";
    private final ICommCcpHeadService headService;
    private final IAcrcMdmService acrcMdmService;
    private final RemoteSysCommonService sysCommonService;
    private final RemoteFlowInstanceService flowInstanceService;
    private final RemoteFlowFormDataService flowFormDataService;
    private final RemoteFlowTaskService flowTaskService;
    private final IAcrcFormOperationLogService logService;
    private final RemoteFopWorkService fopWorkService;
    private final RemoteSysFormService sysFormService;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ProcessServiceImpl(ICommCcpHeadService headService,
                              IAcrcMdmService acrcMdmService,
                              RemoteSysCommonService sysCommonService,
                              RemoteFlowInstanceService flowInstanceService,
                              RemoteFlowFormDataService flowFormDataService,
                              RemoteFlowTaskService flowTaskService,
                              IAcrcFormOperationLogService logService,
                              RemoteFopWorkService fopWorkService,
                              RemoteSysFormService sysFormService,
                              JdbcTemplate jdbcTemplate) {
        this.headService = headService;
        this.acrcMdmService = acrcMdmService;
        this.sysCommonService = sysCommonService;
        this.flowInstanceService = flowInstanceService;
        this.flowFormDataService = flowFormDataService;
        this.flowTaskService = flowTaskService;
        this.logService = logService;
        this.fopWorkService = fopWorkService;
        this.sysFormService = sysFormService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public String generateBusinessId(CommCcpHead head) {
        String businessId = sysCommonService.generateBarcode(
                        head.getBukrs(),
                        head.getProcType(),
                        SecurityConstants.INNER)
                .getData();
        if (StringUtils.isEmpty(businessId)) {
            // 生成业务单号失败
            log.error("生成业务单号失败，流程类型编码：{}，公司编码：{}", head.getProcType(), head.getBukrs());
            throw new GenerateBarcodeException(head);
        }
        head.setBusinessId(businessId);
        return businessId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startProc(CommCcpHead head) {
        // #7685提交流程事务管理逻辑优化 xinpu 20250113
        //保存草稿
        /*boolean saveDraftFlag = this.saveDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        if (!saveDraftFlag) {
            String msg = MessageFormat.format("保存流程表单的公共数据和流程参数失败，业务单号：{0}", head.getBusinessId());
            log.error(msg);
            throw new ServiceException(msg);
        }*/
        FlowFormData flowFormData = this.handleStartProcDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        FlowStartVo flowVo = new FlowStartVo();
        flowVo.setBukrs(head.getBukrs());
        flowVo.setFormId(head.getFormId());
        flowVo.setProcType(head.getProcType());
        flowVo.setBusinessType(head.getBusinessType());
        flowVo.setBusinessTypeTxt(head.getBusinessTypeTxt());
        flowVo.setBusinessId(head.getBusinessId());
        flowVo.setApplicant(head.getApplicant());
        flowVo.setApplicantTxt(head.getApplicantTxt());
        flowVo.setCreateBy(head.getCreateBy());
        flowVo.setCreateByTxt(head.getCreateByTxt());
        flowVo.setOrgId(head.getOrgId());
        // 赋值OA流程相关数据，注意：将公共表字段转换成流程表单的公共数据和流程参数时赋值到head
        flowVo.setVariables(head.getFlowParams());
        // #7685提交流程事务管理逻辑优化 xinpu 20250113
        // R<String> resultR = flowInstanceService.startProc(flowVo, SecurityConstants.INNER);
        flowVo.setFlowFormData(flowFormData);
        R<String> resultR = flowInstanceService.startProcWithFormData(flowVo, SecurityConstants.INNER);
        //保存日志
        logService.saveLogs(JSONUtil.toJsonStr(resultR), head.getBusinessId(), head.getBatchNo(), head.getProcType(), head.getProcTypeTxt(), AcrcConstant.MSG_TYPE_INFO);
        if (HttpStatus.SUCCESS == resultR.getCode()) {
            //发起流程成功，按业务单号，返回的流程实例号，更新CCP公共表字段中的流程实例编号
            headService.update(new LambdaUpdateWrapper<CommCcpHead>()
                    .set(CommCcpHead::getFlowInstanceId, resultR.getData())
                    .eq(CommCcpHead::getBusinessId, head.getBusinessId()));
            return true;
        } else {
            log.error(String.format(ERROR_MSG, head.getBusinessId(), resultR.getMsg()));
            throw new ServiceException(String.format(ERROR_MSG, head.getBusinessId(), resultR.getMsg()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startProc(CommCcpHead head, List<String> approvers) {
        // #7685提交流程事务管理逻辑优化 xinpu 20250113
        //保存草稿
        /*boolean saveDraftFlag = this.saveDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        if (!saveDraftFlag) {
            String msg = MessageFormat.format("保存流程表单的公共数据和流程参数失败，业务单号：{0}", head.getBusinessId());
            log.error(msg);
            throw new ServiceException(msg);
        }*/
        FlowFormData flowFormData = this.handleStartProcDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        FlowStartVo flowVo = new FlowStartVo();
        flowVo.setBukrs(head.getBukrs());
        flowVo.setFormId(head.getFormId());
        flowVo.setProcType(head.getProcType());
        flowVo.setBusinessType(head.getBusinessType());
        flowVo.setBusinessTypeTxt(head.getBusinessTypeTxt());
        flowVo.setBusinessId(head.getBusinessId());
        flowVo.setApplicant(head.getApplicant());
        flowVo.setApplicantTxt(head.getApplicantTxt());
        flowVo.setCreateBy(head.getCreateBy());
        flowVo.setCreateByTxt(head.getCreateByTxt());
        if (CollUtil.isNotEmpty(approvers)) {
            flowVo.setSaleEmployees(approvers);
        }
        flowVo.setOrgId(head.getOrgId());
        // 赋值OA流程相关数据，注意：将公共表字段转换成流程表单的公共数据和流程参数时赋值到head
        flowVo.setVariables(head.getFlowParams());
        // #7685提交流程事务管理逻辑优化 xinpu 20250113
        // R<String> resultR = flowInstanceService.startProc(flowVo, SecurityConstants.INNER);
        flowVo.setFlowFormData(flowFormData);
        R<String> resultR = flowInstanceService.startProcWithFormData(flowVo, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == resultR.getCode()) {
            //发起流程成功，按业务单号，返回的流程实例号，更新CCP公共表字段中的流程实例编号
            headService.update(new LambdaUpdateWrapper<CommCcpHead>()
                    .set(CommCcpHead::getFlowInstanceId, resultR.getData())
                    .eq(CommCcpHead::getBusinessId, head.getBusinessId()));
            return true;
        } else {
            log.error(String.format(ERROR_MSG, head.getBusinessId(), resultR.getMsg()));
            //保存日志
            logService.saveLogs(resultR.getMsg(), head.getBusinessId(), head.getBatchNo(), head.getProcType(), head.getProcTypeTxt(), AcrcConstant.MSG_TYPE_ERROR);
            throw new ServiceException(String.format(ERROR_MSG, head.getBusinessId(), resultR.getMsg()));
        }
    }

    @Override
    public boolean resubmit(String businessId) {
        CommCcpHead ccpHead = headService.searchHeadByBusinessId(businessId);
        if (ObjectUtil.isNotEmpty(ccpHead) && StringUtils.isNotEmpty(ccpHead.getFlowInstanceId())) {
            // 更新：流程表单的公共数据和流程参数
            this.updateDraft(ccpHead, ProcessConstants.Status.IN_PROCESS.getState());
            R<String> resultR = flowInstanceService.submitProcById(ccpHead.getFlowInstanceId(), SecurityConstants.INNER);
            if (HttpStatus.SUCCESS == resultR.getCode()) {
                //重新发起流程，不需要再更新公共表字段
                return true;
            } else {
                log.error("发起流程失败，业务单号：{}", businessId);
                throw new ServiceException(MessageFormat.format("单据{0}发起流程失败，原因：{1}", businessId, resultR.getMsg()));
            }
        }
        return false;
    }

    @Override
    public boolean cancelProcess(String businessId) {
        CommCcpHead ccpHead = headService.searchHeadByBusinessId(businessId);
        if (ObjectUtil.isNotEmpty(ccpHead) && StringUtils.isNotEmpty(ccpHead.getFlowInstanceId())) {
            R<String> resultR = flowInstanceService.cancelProcess(ccpHead.getFlowInstanceId(), SecurityConstants.INNER);
            if (HttpStatus.SUCCESS == resultR.getCode()) {
                //根据流程号先撤回再作废流程成功
                return true;
            } else {
                log.error("根据流程号先撤回再作废流程失败，业务单号：{}", businessId);
                throw new ServiceException("单据" + businessId + "根据流程号先撤回再作废流程失败");
            }
        }
        return false;
    }

    @Override
    public boolean cancelProcessByTask(FlowTaskVo taskVo) {
        if (ObjectUtil.isNull(taskVo)) {
            throw new ServiceException("taskVo为空，不能先撤回再作废流程！");
        }
        R<String> stringR = flowInstanceService.cancelProcessByTask(taskVo, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == stringR.getCode()) {
            //根据流程号先撤回再作废流程成功
            return true;
        } else {
            log.error("根据任务参数作废流程失败，原因：{}", stringR.getMsg());
            throw new ServiceException(MessageFormat.format("根据任务参数作废流程失败，原因：{0}", stringR.getMsg()));
        }
    }

    @Override
    public Optional<CommCcpHead> queryBusinessId(String flowInsId) {
        if (StringUtils.isEmpty(flowInsId)) {
            return Optional.empty();
        }
        try {
            // 通过SQL直接限制只返回一条记录
            CommCcpHead ccpHead = headService.getOne(new LambdaQueryWrapper<CommCcpHead>()
                    .eq(CommCcpHead::getFlowInstanceId, flowInsId)
                    .last("limit 1"));
            // 使用Optional处理可能的空值情况
            return Optional.ofNullable(ccpHead);
        } catch (Exception e) {
            // 异常处理逻辑，可以记录日志等
            return Optional.empty();
        }
    }

    @Override
    public boolean saveDraft(CommCcpHead ccpHead, String procStatus) {
        //设置创建人名称
        String createBy = ccpHead.getCreateBy();
        if (StringUtils.isEmpty(ccpHead.getCreateByTxt())) {
            SysUser sysUser = acrcMdmService.querySysUser(createBy);
            if (ObjectUtil.isNotNull(sysUser)) {
                ccpHead.setCreateByTxt(sysUser.getUserFullName());
            } else {
                ccpHead.setCreateByTxt(createBy);
            }
        }
        //设置申请人名称
        String applicant = ccpHead.getApplicant();
        if (StringUtils.isEmpty(ccpHead.getApplicantTxt())) {
            SysUser sysUser = acrcMdmService.querySysUser(applicant);
            if (ObjectUtil.isNotNull(sysUser)) {
                ccpHead.setApplicantTxt(sysUser.getUserFullName());
            } else {
                ccpHead.setApplicantTxt(createBy);
            }
        }
        // 取流程描述和业务类型描述
        ccpHead.setProcTypeTxt(getProcTypeDesc(ccpHead.getProcType()));
        ccpHead.setBusinessTypeTxt(getBussTypeDesc(ccpHead.getBusinessType()));
        //设置orgId
        ccpHead.setOrgId(acrcMdmService.queryOrgId(ccpHead.getBukrs(), ccpHead.getSalesOrg()));
        headService.saveOrUpdate(ccpHead);
        FlowFormData flowFormData = this.convertFlowFormData(ccpHead, procStatus);
        R<Boolean> booleanR = flowFormDataService.saveOrUpdate(flowFormData, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS != booleanR.getCode()) {
            //保存日志
            logService.saveLogs(JSONUtil.toJsonStr(booleanR), ccpHead.getBusinessId(), ccpHead.getBatchNo(), ccpHead.getProcType(), ccpHead.getProcTypeTxt(), AcrcConstant.MSG_TYPE_INFO);
        }
        return HttpStatus.SUCCESS == booleanR.getCode();
    }

    @Override
    public FlowFormData updateCommCcpHead(CommCcpHead ccpHead, String procStatus) {
        //设置创建人名称
        String createBy = ccpHead.getCreateBy();
        if (StringUtils.isEmpty(ccpHead.getCreateByTxt())) {
            SysUser sysUser = acrcMdmService.querySysUser(createBy);
            if (ObjectUtil.isNotNull(sysUser)) {
                ccpHead.setCreateByTxt(sysUser.getUserFullName());
            } else {
                ccpHead.setCreateByTxt(createBy);
            }
        }
        //设置申请人名称
        String applicant = ccpHead.getApplicant();
        if (StringUtils.isEmpty(ccpHead.getApplicantTxt())) {
            SysUser sysUser = acrcMdmService.querySysUser(applicant);
            if (ObjectUtil.isNotNull(sysUser)) {
                ccpHead.setApplicantTxt(sysUser.getUserFullName());
            } else {
                ccpHead.setApplicantTxt(createBy);
            }
        }
        // 取流程描述和业务类型描述
        ccpHead.setProcTypeTxt(getProcTypeDesc(ccpHead.getProcType()));
        ccpHead.setBusinessTypeTxt(getBussTypeDesc(ccpHead.getBusinessType()));
        //设置orgId
        ccpHead.setOrgId(acrcMdmService.queryOrgId(ccpHead.getBukrs(), ccpHead.getSalesOrg()));
        headService.saveOrUpdate(ccpHead);
        return this.convertFlowFormData(ccpHead, procStatus);
    }

    @Override
    public boolean updateDraft(CommCcpHead ccpHead, String procStatus) {
        FlowFormData flowFormData = this.convertFlowFormData(ccpHead, procStatus);
        R<Boolean> booleanR = flowFormDataService.updateByBId(flowFormData, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == booleanR.getCode()) {
            return booleanR.getData();
        }
        return false;
    }

    @Override
    public R<String> autoComplete(@NotEmpty String flowInstanceId) {
        // 审批同意-暴露出来主要用于自动提交结束流程
        if (StringUtils.isEmpty(flowInstanceId)) {
            return R.fail("flowInstanceId不能为空，不能审批单据！");
        }
        FlowTaskVo taskVo = new FlowTaskVo();
        taskVo.setFlowInstanceId(flowInstanceId);
        return flowTaskService.autoComplete(taskVo, SecurityConstants.INNER);
    }


    @Override
    public R<String> completeWaitTask(String flowInstanceId, String isFocPool) {
        if (StringUtils.isEmpty(flowInstanceId)) {
            return R.fail("flowInstanceId不能为空，不能审批单据！");
        }
        FlowTaskVo taskVo = new FlowTaskVo();
        taskVo.setFlowInstanceId(flowInstanceId);
        //默认进入FOC任务池
        taskVo.setIsFocPool(StringUtils.isNotEmpty(isFocPool) ? isFocPool : CommonConstants.YES_FLAG);
        //是否清账成功, 0-false, 1-true 用于自动结束的判断
        //默认：清账失败0
        taskVo.setStacStatus(StacConstant.STAC_DOING);
        if (StacConstant.COMM_RESULT_N.equals(isFocPool)) {
            //清账成功，1，不入任务池
            taskVo.setStacStatus(StacConstant.STAC_DONE);
        }
        // #7686结束等待接点方法优化 xinpu 20260113
        // return flowTaskService.completeWaitTask(taskVo, SecurityConstants.INNER);
        CommCcpHead ccpHead = headService.searchHeadByFlowInstanceId(flowInstanceId);
        if (ccpHead != null) {
            taskVo.setFlowFormData(this.convertFlowFormData(ccpHead, ProcessConstants.Status.IN_PROCESS.getState()));
        }
        return flowTaskService.completeWaitTaskWithFormData(taskVo, SecurityConstants.INNER);
    }

    @Override
    public boolean autoCompleteWaitTask(FlowTaskVo taskVo) {
        if (ObjectUtil.isEmpty(taskVo)) {
            throw new ServiceException("taskVo为空，不能审批单据！");
        }
        // #7686结束等待接点方法优化 xinpu 20260113
        // R<String> stringR = flowTaskService.completeWaitTask(taskVo, SecurityConstants.INNER);
        String flowInstanceId = taskVo.getFlowInstanceId();
        if (StringUtils.isNotEmpty(flowInstanceId)) {
            CommCcpHead ccpHead = headService.searchHeadByFlowInstanceId(flowInstanceId);
            if (ccpHead != null) {
                taskVo.setFlowFormData(this.convertFlowFormData(ccpHead, ProcessConstants.Status.IN_PROCESS.getState()));
            }
        }
        
        R<String> stringR = flowTaskService.completeWaitTaskWithFormData(taskVo, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == stringR.getCode()) {
            return true;
        } else {
            throw new ServiceException(MessageFormat.format("流程号结束等待节点失败，原因：{0}", stringR.getMsg()));
        }
    }

    @Override
    public void completeFocTask(FlowInstance flowInstance, String opinion) {
        if (ObjectUtil.isEmpty(flowInstance)) {
            log.info("流程实例为空，不能审批FOC单据！");
            return;
        }
        String businessId = flowInstance.getBusinessId();
        DocumentCommitVO documentCommitVO = new DocumentCommitVO();
        documentCommitVO.setDocumentNumber(businessId);
        documentCommitVO.setPushTimes(flowInstance.getSubmitRound());
        documentCommitVO.setIsPass(true);
        documentCommitVO.setOpinion(opinion);
        AjaxResult ajaxResult = fopWorkService.remoteCommit(documentCommitVO);
        String msg;
        String msgType;
        if (ajaxResult.isSuccess()) {
            msg = "业务单号：" + businessId + "FOC待办审批完成";
            log.info(msg);
            msgType = AcrcConstant.MSG_TYPE_INFO;
        } else {
            msg = "业务单号：" + businessId + "FOC待办审批完成异常：" + ajaxResult.get(AjaxResult.MSG_TAG).toString();
            log.info(msg);
            msgType = AcrcConstant.MSG_TYPE_ERROR;
        }
        logService.saveLogs(msg, businessId, null, flowInstance.getFormCode(), "", msgType);
    }

    @Override
    public List<FlowPreviewVo> previewApprover(String flowInstanceId) {
        R<List<FlowPreviewVo>> previewR = flowInstanceService.preview(flowInstanceId, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == previewR.getCode()) {
            return previewR.getData();
        } else {
            return new ArrayList<>();
        }
    }

    @Override
    public String getProcTypeDesc(String procType) {
        R<String> stringR = sysFormService.getProcTypeDesc(procType, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == stringR.getCode()) {
            return stringR.getData();
        } else {
            return null;
        }
    }

    @Override
    public String getBussTypeDesc(String businessType) {
        R<String> stringR = sysFormService.getBussTypeDesc(businessType, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == stringR.getCode()) {
            return stringR.getData();
        } else {
            return null;
        }
    }

    /**
     * @param ccpHead    对账模块公共表头
     * @param procStatus 流程状态
     * @return cn.wilmar.flowable.api.domain.FlowFormData
     * @Description 将公共表字段转换成流程表单的公共数据和流程参数
     */
    public FlowFormData convertFlowFormData(CommCcpHead ccpHead, String procStatus) {
        FormCommonData commonData = new FormCommonData();
        commonData.setAdAccount(ccpHead.getApplicant());
        SysUser sysUser = acrcMdmService.querySysUser(ccpHead.getApplicant());
        if (ObjectUtil.isNotEmpty(sysUser)) {
            commonData.setApplicant(sysUser.getUserHrId());
            commonData.setApplicantTxt(sysUser.getUserFullName());
            SysDept dept = sysUser.getDept();
            if (ObjectUtil.isNotEmpty(dept)) {
                commonData.setDepartment(dept.getDeptId());
                commonData.setDepartmentTxt(dept.getDeptName());
            }
        }

        commonData.setCreateBy(ccpHead.getCreateBy());
        commonData.setBusinessId(ccpHead.getBusinessId());
        commonData.setFlowInstanceId(ccpHead.getFlowInstanceId());
        commonData.setPreFormNo(ccpHead.getParentBusinessId());
        commonData.setSubmitTime(DateUtil.date());
        commonData.setCompanyCode(ccpHead.getBukrs());
        commonData.setCompanyName(ccpHead.getBukrsTxt());
        commonData.setHrOrgId(ccpHead.getOrgId());
        commonData.setHrOrgTxt(ccpHead.getOrgTxt());
        commonData.setFormCode(ccpHead.getProcType());
        commonData.setFormName(ccpHead.getProcTypeTxt());
        commonData.setBusinessType(ccpHead.getBusinessType());
        commonData.setBusinessTypeTxt(ccpHead.getBusinessTypeTxt());
        commonData.setSalesOrgId(ccpHead.getSalesOrg());
        commonData.setSalesOrgTxt(ccpHead.getSalesOrgTxt());
        commonData.setBu(ccpHead.getBu());
        String buTxt = ccpHead.getBuTxt();
        if (StringUtils.isEmpty(buTxt)) {
            buTxt = acrcMdmService.queryBuTxt(ccpHead.getBu());
        }
        commonData.setBuTxt(buTxt);
        commonData.setGroupId(ccpHead.getGrpDesc());
        commonData.setSystemId(ccpHead.getSysCode());
        String sysTxt = ccpHead.getSysTxt();
        if (StringUtils.isEmpty(sysTxt)) {
            sysTxt = acrcMdmService.queryKdgrpTxt(ccpHead.getSysCode());
        }
        commonData.setSystemTxt(sysTxt);
        commonData.setKunnr(ccpHead.getCustomer());
        commonData.setKunnrTxt(ccpHead.getCustomerTxt());
        if (ObjectUtil.isEmpty(ccpHead.getFormId())) {
            // 从配置表中获取业务类型编码对应的formId
            Integer formId = Optional.ofNullable(
                            sysFormService.getFormId(ccpHead.getProcType(), ccpHead.getBusinessType(), SecurityConstants.INNER))
                    .map(R::getData).orElse(null);
            if (ObjectUtil.isEmpty(formId)) {
                throw new ServiceException("业务类型编码： " + ccpHead.getBusinessType() + "不存在对应的formId");
            }
            ccpHead.setFormId(formId);
        }
        // 赋值表头：OA流程参数数据
        ccpHead.setFlowParams(handleOaProcessFields(ccpHead.getBusinessId(), ccpHead.getFormId()));
        commonData.setFormId(ccpHead.getFormId());
        DiffFormBatchHead diffFormBatchHead = ccpHead.getDiffFormBatchHead();
        if (ObjectUtil.isNotNull(diffFormBatchHead)) {
            // 赋值价差流程相关字段：是否关联价策，是否都为尾差，借贷项是否创建完成
            commonData.setRppiFlag(diffFormBatchHead.getRppiFlag());
            commonData.setAllTailFlag(diffFormBatchHead.getAllTailFlag());
            commonData.setLoanStatus(diffFormBatchHead.getLoanStatus());
            // 价差流程：差异总金额
            commonData.setTotalDiff(diffFormBatchHead.getTotalDiff());
            // 价差流程：低验总金额
            commonData.setTotalDiffLow(diffFormBatchHead.getTotalDiffLow());
            // 价差流程：尾差外低验总金额
            commonData.setTotalDiffLowNotail(diffFormBatchHead.getTotalDiffLowNotail());
            // 价差流程：特价时间差总金额
            commonData.setTotalDiffSotime(diffFormBatchHead.getTotalDiffSotime());
            // 价差流程：退货差异总金额
            commonData.setTotalDiffReturn(diffFormBatchHead.getTotalDiffReturn());
            // 价差流程：做单有误总金额
            commonData.setTotalDiffErrOrder(diffFormBatchHead.getTotalDiffErrOrder());
            // 价差流程：价格有误总金额
            commonData.setTotalDiffErrPrice(diffFormBatchHead.getTotalDiffErrPrice());
            // 价差流程：真实错扣总金额
            commonData.setTotalDiffRealError(diffFormBatchHead.getTotalDiffRealError());
            // 价差流程：客户结算总金额
            commonData.setTotalMatchAmount(diffFormBatchHead.getTotalMatchAmount());
            // 价差流程：结算尾差金额
            commonData.setTotalSettlementTail(diffFormBatchHead.getTotalSettlementTail());
        }
        //盘盈亏触发类型：1：系统触发，0：批量触发
        commonData.setAttr1(ccpHead.getAttr1());
        //对账批次号
        commonData.setBatchNo(ccpHead.getBatchNo());

        //赋值开票方式字段
        commonData.setInvoiceMethod(ccpHead.getInvoiceMethod());
        commonData.setInvoiceMethodTxt(ccpHead.getInvoiceMethodTxt());

        FlowFormData flowFormData = new FlowFormData();
        flowFormData.setBusinessId(ccpHead.getBusinessId());
        flowFormData.setBukrs(ccpHead.getBukrs());
        flowFormData.setFormId(ccpHead.getFormId());
        flowFormData.setFormCode(ccpHead.getProcType());
        flowFormData.setBusinessType(ccpHead.getBusinessType());
        flowFormData.setCommData(JSONUtil.toJsonStr(commonData));
        // 赋值OA流程参数：根据formId获取OA流程相关数据
        flowFormData.setFlowParams(JSONUtil.toJsonStr(ccpHead.getFlowParams()));
        flowFormData.setStatus(Integer.parseInt(procStatus));
        return flowFormData;
    }

    @Override
    public Map<String, Object> handleOaProcessFields(String businessId, Integer formId) {
        Map<String, Object> output = new HashMap<>();
        if (formId == null) {
            return output;
        }
        R<List<FlowCfgOAFieldsVo>> outputR = sysFormService.extractOaField(formId, SecurityConstants.INNER);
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
                    String sql = String.format("select %s from %s where business_id = ? limit 1 ", String.join(",", columns), tableRef);
                    log.info("handleOaProcessFields businessId={} formId={} sql={}", businessId, formId, sql);
                    output.putAll(jdbcTemplate.queryForMap(sql, businessId));
                });
            }
        } else {
            throw new ServiceException(MessageFormat.format("根据formId获取OA流程相关数据服务失败：{0}", outputR.getMsg()));
        }

        return output;
    }

    @Override
    public boolean completeLoanWaitTask(String businessId, int loanStatus, String isFocPool) {
        // 调用流程引擎结束等待节点
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        if (head != null) {
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setFlowInstanceId(head.getFlowInstanceId());
            // 是否进入FOC任务池, Y-是, N-否
            taskVo.setIsFocPool(isFocPool);
            // 赋值流程相关参数参数：借贷项是否创建完成，0-false, 1-true
            taskVo.setLoanStatus(loanStatus);
            if (autoCompleteWaitTask(taskVo)) {
                log.info("单据号：{}自动完成流程", businessId);
                return true;
            } else {
                log.error("单据号：{}自动完成流程失败", businessId);
                return false;
            }
        }
        return false;
    }

    private FlowFormData handleStartProcDraft(CommCcpHead ccpHead, String procStatus) {
        //设置创建人名称
        String createBy = ccpHead.getCreateBy();
        if (StringUtils.isEmpty(ccpHead.getCreateByTxt())) {
            SysUser sysUser = acrcMdmService.querySysUser(createBy);
            if (ObjectUtil.isNotNull(sysUser)) {
                ccpHead.setCreateByTxt(sysUser.getUserFullName());
            } else {
                ccpHead.setCreateByTxt(createBy);
            }
        }
        //设置申请人名称
        String applicant = ccpHead.getApplicant();
        if (StringUtils.isEmpty(ccpHead.getApplicantTxt())) {
            SysUser sysUser = acrcMdmService.querySysUser(applicant);
            if (ObjectUtil.isNotNull(sysUser)) {
                ccpHead.setApplicantTxt(sysUser.getUserFullName());
            } else {
                ccpHead.setApplicantTxt(createBy);
            }
        }
        // 取流程描述和业务类型描述
        ccpHead.setProcTypeTxt(getProcTypeDesc(ccpHead.getProcType()));
        ccpHead.setBusinessTypeTxt(getBussTypeDesc(ccpHead.getBusinessType()));
        //设置orgId
        ccpHead.setOrgId(acrcMdmService.queryOrgId(ccpHead.getBukrs(), ccpHead.getSalesOrg()));
        headService.saveOrUpdate(ccpHead);
        FlowFormData flowFormData = this.convertFlowFormData(ccpHead, procStatus);
        return flowFormData;
    }
}

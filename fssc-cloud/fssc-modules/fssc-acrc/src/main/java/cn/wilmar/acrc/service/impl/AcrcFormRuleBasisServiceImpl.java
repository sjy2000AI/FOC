package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.AcrcFormRuleContacts;
import cn.wilmar.acrc.api.domain.AcrcFormRuleItem;
import cn.wilmar.acrc.api.domain.AcrcFormRuleTime;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.dto.RuleBasisExcelDTO;
import cn.wilmar.acrc.domain.dto.RuleInvoiceExcelDTO;
import cn.wilmar.acrc.domain.dto.VkorgDTO;
import cn.wilmar.acrc.domain.rfc.ItKpgz;
import cn.wilmar.acrc.domain.rfc.ItQzfs;
import cn.wilmar.acrc.domain.vo.OrgBuCustomerVO;
import cn.wilmar.acrc.mapper.AcrcFormRuleBasisMapper;
import cn.wilmar.acrc.service.IAcrcFormRuleBasisService;
import cn.wilmar.acrc.service.IAcrcFormRuleItemService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.bean.BeanUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import com.ruoyi.system.api.domain.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author guofeng5
 * @description 针对表【acrc_form_rule_basis(智能对账系统配置基础表)】的数据库操作Service实现
 * @createDate 2023-12-25 16:42:30
 */
@Slf4j
@Service
public class AcrcFormRuleBasisServiceImpl extends ServiceImpl<AcrcFormRuleBasisMapper, AcrcFormRuleBasis>
        implements IAcrcFormRuleBasisService {
    private final AcrcFormRuleBasisMapper ruleBasisMapper;
    private final IAcrcFormRuleItemService ruleItemService;
    private final IAcrcMdmService acrcMdmService;

    @Autowired
    public AcrcFormRuleBasisServiceImpl(AcrcFormRuleBasisMapper ruleBasisMapper,
                                        IAcrcFormRuleItemService ruleItemService,
                                        IAcrcMdmService acrcMdmService) {
        this.ruleBasisMapper = ruleBasisMapper;
        this.ruleItemService = ruleItemService;
        this.acrcMdmService = acrcMdmService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBatchCustBaseById(List<AcrcFormRuleBasis> list) {
        ruleBasisMapper.updateBatchCustBaseById(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBatchCustBaseByKey(List<AcrcFormRuleBasis> list) {
        ruleBasisMapper.updateBatchCustBaseByKey(list);
    }

    @Slave
    @Override
    public List<String> checkRuleBasisData(AcrcFormRuleBasis ruleBasis, List<AcrcFormRuleTime> ruleTimeList, boolean isImport) {
        List<String> errorMsg = new ArrayList<>();
        String invoiceMethod = ruleBasis.getInvoiceMethod();
        //如果是新增客户结算规则配置，需要判断是否包含已生效数据
        List<AcrcFormRuleBasis> hisList = ruleBasisMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleBasis>()
                        .eq(AcrcFormRuleBasis::getSalesOrg, ruleBasis.getSalesOrg())
                        .eq(AcrcFormRuleBasis::getBu, ruleBasis.getBu())
                        .eq(AcrcFormRuleBasis::getCustomer, ruleBasis.getCustomer())
                        .in(AcrcFormRuleBasis::getRuleStatus, AcrcRuleUtil.ruleStatus())
                        .ne(StringUtils.isNotEmpty(ruleBasis.getBusinessId()), AcrcFormRuleBasis::getBusinessId, ruleBasis.getBusinessId())
                        .select(AcrcFormRuleBasis::getBusinessId, AcrcFormRuleBasis::getRuleStatus));
        if (CollUtil.isNotEmpty(hisList)) {
            if (AcrcRuleConstant.BUS_TYPE_NEW.equals(ruleBasis.getBusinessType())) {
                if (hisList.stream().anyMatch(item -> AcrcRuleConstant.RULE_STATUS_A.equals(item.getRuleStatus()))) {
                    List<String> busIdList = hisList.stream().map(AcrcFormRuleBasis::getBusinessId).toList();
                    errorMsg.add(MessageUtil.getMessageParam(AcrcRuleConstant.EXIST_DATA, ruleBasis.getSalesOrg(), ruleBasis.getBu(), ruleBasis.getCustomer(), busIdList.toString()));
                    return errorMsg;
                } else {
                    List<FlowInstance> flowInstances = acrcMdmService.queryProcStatusMap(hisList.stream().map(AcrcFormRuleBasis::getBusinessId).toList());
                    //新增检查是否包含已生效数据
                    List<FlowInstance> list = flowInstances.stream().filter(item -> ProcessConstants.Status.IN_PROCESS.getState().equals(item.getStatus()) ||
                            ProcessConstants.Status.COMPLETED.getState().equals(item.getStatus())).toList();
                    if (CollUtil.isNotEmpty(list)) {
                        List<String> busIdList = list.stream().map(FlowInstance::getBusinessId).toList();
                        errorMsg.add(MessageUtil.getMessageParam(AcrcRuleConstant.EXIST_DATA, ruleBasis.getSalesOrg(), ruleBasis.getBu(), ruleBasis.getCustomer(), busIdList.toString()));
                        return errorMsg;
                    }
                }
            } else if (AcrcRuleConstant.BUS_TYPE_MODIFY.equals(ruleBasis.getBusinessType()) && !isImport) {
                //如果是修改流程，修改内容不能为空
                if (StringUtils.isEmpty(ruleBasis.getRemarks())) {
                    errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, AcrcRuleConstant.MODIFY_CONTENT, AcrcRuleConstant.CAN_NOT_EMPTY));
                    return errorMsg;
                }
                //如果是修改，则检查是否包含在途单据
                List<FlowInstance> flowInstances = acrcMdmService.queryProcStatusMap(hisList.stream().map(AcrcFormRuleBasis::getBusinessId).toList());
                List<FlowInstance> list = flowInstances.stream().filter(item -> ProcessConstants.Status.IN_PROCESS.getState().equals(item.getStatus())).toList();
                if (CollUtil.isNotEmpty(list)) {
                    List<String> busIdList = list.stream().map(FlowInstance::getBusinessId).toList();
                    errorMsg.add(MessageUtil.getMessageParam(AcrcRuleConstant.EXIST_DATA, ruleBasis.getSalesOrg(), ruleBasis.getBu(), ruleBasis.getCustomer(), busIdList.toString()));
                    return errorMsg;
                }
            }

        }

        if (AcrcRuleConstant.BUS_TYPE_NEW.equals(ruleBasis.getBusinessType())) {
            //如果是新增，则对账，开票，清账字段不能为空
            if(StringUtils.isEmpty(ruleBasis.getAcctRemarks())){
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.ACCOUNT_REMARKS, AcrcRuleConstant.CAN_NOT_EMPTY));
            }
            if(StringUtils.isEmpty(ruleBasis.getBillRemarks())){
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.BILL_REMARKS, AcrcRuleConstant.CAN_NOT_EMPTY));
            }
            if(StringUtils.isEmpty(ruleBasis.getStacRemarks())){
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.STAC_REMARKS, AcrcRuleConstant.CAN_NOT_EMPTY));
            }
        }

        //对账信息来源
        String balanceAccountSource = ruleBasis.getBalanceAccountSource();
        if (AcrcRuleConstant.ACRC_ACCOUNT_SOURCE_WEBSITE.equalsIgnoreCase(balanceAccountSource) && StringUtils.isEmpty(ruleBasis.getSiteAccount())) {
            errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.SITE_ACCOUNT, AcrcRuleConstant.CAN_NOT_EMPTY));
        } else if (AcrcRuleConstant.ACRC_ACCOUNT_SOURCE_EMAIL.equalsIgnoreCase(balanceAccountSource)) {
            //邮箱校验
            String emailStr = ruleBasis.getEmail();
            if(StringUtils.isNotEmpty(emailStr)){
                String[] array1 = emailStr.split(AcrcRuleConstant.SEMICOLON);
                for (int i = 0; i < array1.length; i++) {
                    String itemEmail = array1[i];
                    if (!Validator.isEmail(itemEmail)){
                        errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.EMAIL, AcrcRuleConstant.INCORRECT_FORMAT));
                        break;
                    }
                 }
            }else{
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.EMAIL, AcrcRuleConstant.INCORRECT_FORMAT));
            }
        } else if (AcrcRuleConstant.ACRC_ACCOUNT_SOURCE_OTHER.equalsIgnoreCase(balanceAccountSource) && StringUtils.isEmpty(ruleBasis.getCommunicateTools())) {
            errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.COMMUNICATE_TOOLS, AcrcRuleConstant.CAN_NOT_EMPTY));
        }
        //判断是否存在账单时间
        List<AcrcFormRuleTime> billTimeList = ruleTimeList.stream().filter(item -> AcrcRuleConstant.ACRC_RULE_BILL_TIME == item.getCategory()).toList();
        //如果开票方式-对账开票，则账单时间不能为空
        if (AcrcRuleConstant.INVOICE_METHOD_02.equals(invoiceMethod) && CollUtil.isEmpty(billTimeList)) {
            //账单时间不能为空
            errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.BILL_TIMES, AcrcRuleConstant.CAN_NOT_EMPTY));
        } else {
            //验证推送时间、账单时间是否满足要求，新增：anytime校验，实时|不固定
            // #6597 #7174 新增时间类型字段替换anytime
            if (billTimeList.stream()
                    .anyMatch(item -> StringUtils.isEmpty(item.getTimeType()) &&
                            (AcrcRuleUtil.isValidBillPushTime(item.getDays(), AcrcRuleConstant.MAX_DAY) ||
                                    AcrcRuleUtil.isValidBillPushTime(item.getWeeks(), AcrcRuleConstant.MAX_WEEK) ||
                                    AcrcRuleUtil.isValidBillPushTime(item.getEvenWeeks(), AcrcRuleConstant.MAX_WEEK) ||
                                    AcrcRuleUtil.isValidBillPushTime(item.getTimes(), AcrcRuleConstant.MAX_TIME)))) {
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.BILL_TIMES, AcrcRuleConstant.INCORRECT_FORMAT));
            }
        }
        if (CollUtil.isNotEmpty(ruleTimeList) && ruleTimeList.stream().anyMatch(item -> AcrcRuleConstant.ACRC_RULE_PUSH_TIME == item.getCategory())) {
            List<AcrcFormRuleTime> pushTimeList = ruleTimeList.stream().filter(item -> AcrcRuleConstant.ACRC_RULE_PUSH_TIME == item.getCategory()).toList();
            if (pushTimeList.stream()
                    .anyMatch(item -> AcrcRuleUtil.isValidBillPushTime(item.getDays(), AcrcRuleConstant.MAX_DAY) ||
                            AcrcRuleUtil.isValidBillPushTime(item.getWeeks(), AcrcRuleConstant.MAX_WEEK) ||
                            AcrcRuleUtil.isValidBillPushTime(item.getTimes(), AcrcRuleConstant.MAX_TIME))) {
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.PUSH_TIMES, AcrcRuleConstant.INCORRECT_FORMAT));
            }
        }
        // 增加交票时间 USER STORY 137645 TASK 138420
        List<AcrcFormRuleTime> submitInvoiceTimeList = ruleTimeList.stream().filter(item -> AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME == item.getCategory()).toList();
        if (AcrcRuleConstant.INVOICE_METHOD_02.equals(invoiceMethod) && CollUtil.isEmpty(submitInvoiceTimeList)) {
            errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.SUBMIT_INVOICE_TIMES, AcrcRuleConstant.CAN_NOT_EMPTY));
        } else {
            //验证推送时间、账单时间是否满足要求，新增：anytime校验，实时|不固定
            // #6597 #7174 新增时间类型字段替换anytime
            if (submitInvoiceTimeList.stream()
                    .anyMatch(item -> StringUtils.isEmpty(item.getTimeType()) &&
                            (AcrcRuleUtil.isValidBillPushTime(item.getDays(), AcrcRuleConstant.MAX_DAY) ||
                                    AcrcRuleUtil.isValidBillPushTime(item.getWeeks(), AcrcRuleConstant.MAX_WEEK) ||
                                    AcrcRuleUtil.isValidBillPushTime(item.getTimes(), AcrcRuleConstant.MAX_TIME)))) {
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.SUBMIT_INVOICE_TIMES, AcrcRuleConstant.INCORRECT_FORMAT));
            }
        }
        //对账类型
        String balanceAccountType = ruleBasis.getBalanceAccountType();
        if (AcrcRuleConstant.ACRC_ACCOUNT_TYPE.equalsIgnoreCase(balanceAccountType) && StringUtils.isEmpty(ruleBasis.getBusinessReasons())) {
            errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.ACCOUNT_TYPE_BUS_SELECT, AcrcRuleConstant.NOT_IN_CFG_DATA));
        }
        //包含收票容差
        if (ObjectUtil.isEmpty(ruleBasis.getTicketTolerance())) {
            ruleBasis.setTicketTolerance(AcrcRuleConstant.TICKET_TOLERANCE_FALSE);
        }
        if (AcrcRuleConstant.TICKET_TOLERANCE_TRUE == ruleBasis.getTicketTolerance()) {
            BigDecimal ticketToleranceL = ruleBasis.getTicketToleranceL();
            BigDecimal ticketToleranceH = ruleBasis.getTicketToleranceH();
            if (ObjectUtil.isEmpty(ticketToleranceL)) {
                //包含收票容差时，收票容差起不能为空
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.HAS_TICKET_TOLERANCE, RuleFieldConstant.TICKET_TOLERANCE_START, AcrcRuleConstant.CAN_NOT_EMPTY));
            }
            if (ObjectUtil.isEmpty(ticketToleranceH)) {
                //包含收票容差时，收票容差止不能为空
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.HAS_TICKET_TOLERANCE, RuleFieldConstant.TICKET_TOLERANCE_END, AcrcRuleConstant.CAN_NOT_EMPTY));
            }
            if (ObjectUtil.isNotEmpty(ticketToleranceL) && ObjectUtil.isNotEmpty(ticketToleranceH)) {
                if (ticketToleranceL.compareTo(BigDecimal.ZERO) > 0) {
                    //收票容差起不能大于0
                    errorMsg.add(MessageUtil.getMessage(StacConstant.EMPTY_STR, RuleFieldConstant.TICKET_TOLERANCE_START, RuleFieldConstant.GREATER_THAN_ZERO));
                }
                if (ticketToleranceH.compareTo(BigDecimal.ZERO) < 0) {
                    //收票容差止不能小于0
                    errorMsg.add(MessageUtil.getMessage(StacConstant.EMPTY_STR, RuleFieldConstant.TICKET_TOLERANCE_END, RuleFieldConstant.LESS_THAN_ZERO));
                }
                if (ticketToleranceL.compareTo(ticketToleranceH) == 0) {
                    //收票容差起止不能相等 CAN_NOT_EQUAL
                    errorMsg.add(MessageUtil.getMessage(StacConstant.EMPTY_STR, RuleFieldConstant.TICKET_TOLERANCE_START, RuleFieldConstant.TICKET_TOLERANCE_END, RuleFieldConstant.CAN_NOT_EQUAL));
                }
            }
            if (StringUtils.isEmpty(ruleBasis.getTicketToleranceType())) {
                //包含收票容差时，收票容差类型不能为空
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.HAS_TICKET_TOLERANCE, RuleFieldConstant.TICKET_TOLERANCE_TYPE, AcrcRuleConstant.CAN_NOT_EMPTY));
            }
            if (StringUtils.isEmpty(ruleBasis.getTicketToleranceCondition())) {
                //包含收票容差时，收票容差维度不能为空
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.HAS_TICKET_TOLERANCE, RuleFieldConstant.TICKET_TOLERANCE_CONDITION, AcrcRuleConstant.CAN_NOT_EMPTY));
            }
        }
        // 数量容差起止绝对值不能超过1
        BigDecimal quantityToleranceL = ruleBasis.getQuantityToleranceL();
        BigDecimal quantityToleranceH = ruleBasis.getQuantityToleranceH();
        if (ObjectUtil.isNotEmpty(quantityToleranceL) || ObjectUtil.isNotEmpty(quantityToleranceH)) {
            boolean hasQL = ObjectUtil.isNotEmpty(quantityToleranceL);
            boolean hasQH = ObjectUtil.isNotEmpty(quantityToleranceH);
            if (hasQL != hasQH) {
                errorMsg.add(hasQL ? "数量容差止不能为空(数量容差起止必须同时维护)" : "数量容差起不能为空(数量容差起止必须同时维护)");
            } else {
                if (quantityToleranceL.abs().compareTo(BigDecimal.ONE) > 0) {
                    errorMsg.add("数量容差起的绝对值不能超过1");
                }
                if (quantityToleranceH.abs().compareTo(BigDecimal.ONE) > 0) {
                    errorMsg.add("数量容差止的绝对值不能超过1");
                }
                if (ObjectUtil.isEmpty(errorMsg) || errorMsg.stream().noneMatch(m -> m.contains("数量容差"))) {
                    if (quantityToleranceL.compareTo(quantityToleranceH) > 0) {
                        errorMsg.add("数量容差起不能大于数量容差止");
                    }
                }
            }
        }
        if (AcrcRuleConstant.ACRC_SEPAR_INVOICE == ruleBasis.getSeparInvoice() &&
                StringUtils.isEmpty(ruleBasis.getSeparInvoiceRemark())) {
            //借项单独开票则为是时，借项单独开票原因不能为空；
            errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.SEPAR_INVOICE_TRUE, RuleFieldConstant.SEPAR_INVOICE_REMARK, AcrcRuleConstant.CAN_NOT_EMPTY));
        }

        //开票前置 暂时不验证是否显示折扣行
        // if (AcrcRuleConstant.ACRC_RULE_PRE_INVOICE == ruleBasis.getPreInvoice() && Validator.isEmpty(ruleBasis.getDisplayDiscountLine())) {
        //开票前置，不能为空
        // errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.DISPLAY_DISCOUNT_LINE, AcrcRuleConstant.CAN_NOT_EMPTY));
        // }

        //单张发票拆分规则按金额拆分时，是否显示折扣行
        String singleInvoiceSplit = ruleBasis.getSingleInvoiceSplit();
        if (AcrcRuleConstant.ACRC_SINGLE_INVOICE_SPLIT_AMOUNT.equalsIgnoreCase(singleInvoiceSplit)) {
            //按金额拆分
            if (ObjectUtil.isEmpty(ruleBasis.getInvoiceLimit())) {
                //单张发票拆分规则按金额拆分时，客户开票限额不能为空；
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.SINGLE_INVOICE_SPLIT_AMOUNT, RuleFieldConstant.CUSTOMER_INVOICING_LIMIT_AMOUNT, AcrcRuleConstant.CAN_NOT_EMPTY));
            }
        } else if (AcrcRuleConstant.ACRC_SINGLE_INVOICE_SPLIT_NUM.equalsIgnoreCase(singleInvoiceSplit)) {
            //按数量拆分
            if (ObjectUtil.isEmpty(ruleBasis.getLimitNum())) {
                //单张发票拆分规则按数量拆分时，客户开票限量不能为空
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.SINGLE_INVOICE_SPLIT_QUANTITY, RuleFieldConstant.CUSTOMER_INVOICING_LIMIT_QUANTITY, AcrcRuleConstant.CAN_NOT_EMPTY));
            }
            if (Validator.isEmpty(ruleBasis.getLimitUnit())) {
                //单张发票拆分规则按数量拆分时，限量单位不能为空
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.SINGLE_INVOICE_SPLIT_QUANTITY, RuleFieldConstant.LIMIT_UNIT, AcrcRuleConstant.CAN_NOT_EMPTY));
            }
        }
        //是否需要交票附件为是时，交票附件盖章要求不能为空
        if (AcrcRuleConstant.ACRC_COMMON_YES == NumberUtil.nullToZero(ruleBasis.getIsTicketSubmitAttachment()) && Validator.isEmpty(ruleBasis.getTicketAttachmentType())) {
            //是否需要交票附件为是时，交票附件盖章要求不能为空；
            errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.IS_TICKET_SUBMIT_ATTACHMENT_TRUE, RuleFieldConstant.TICKET_ATTACHMENT_TYPE, AcrcRuleConstant.CAN_NOT_EMPTY));
        }

        //是否需录票，为2是-企业时，企业录票原因不能为空 ticketRecordingRemark
        if (AcrcRuleConstant.ACRC_NEED_ENTERPRISE_TICKET_RECORDING == NumberUtil.nullToZero(ruleBasis.getIsNeedTicketRecording()) &&
                StringUtils.isEmpty(ruleBasis.getTicketRecordingRemark())) {
            errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, RuleFieldConstant.IS_NEED_TICKET_RECORDING_TRUE, RuleFieldConstant.TICKET_RECORDING_REMARK, AcrcRuleConstant.CAN_NOT_EMPTY));
        }
        return errorMsg;
    }

    @Override
    public List<String> checkModifyStartProcess(AcrcFormRuleBasis ruleBasis) {
        List<String> errorMsg = new ArrayList<>();
        //如果是新增客户结算规则配置，需要判断是否包含已生效数据
        List<AcrcFormRuleBasis> hisList = ruleBasisMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleBasis>()
                        .eq(AcrcFormRuleBasis::getSalesOrg, ruleBasis.getSalesOrg())
                        .eq(AcrcFormRuleBasis::getBu, ruleBasis.getBu())
                        .eq(AcrcFormRuleBasis::getCustomer, ruleBasis.getCustomer())
                        .in(AcrcFormRuleBasis::getRuleStatus, AcrcRuleUtil.ruleStatus())
                        .ne(StringUtils.isNotEmpty(ruleBasis.getBusinessId()), AcrcFormRuleBasis::getBusinessId, ruleBasis.getBusinessId())
                        .select(AcrcFormRuleBasis::getBusinessId, AcrcFormRuleBasis::getRuleStatus));
        if (CollUtil.isNotEmpty(hisList)) {
            //如果是修改流程，修改内容不能为空
            if (StringUtils.isEmpty(ruleBasis.getRemarks())) {
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, AcrcRuleConstant.MODIFY_CONTENT, AcrcRuleConstant.CAN_NOT_EMPTY));
            }

            //校验非空字段：联系人信息：业务员姓名、客户联系信息姓名、接收税票/询证、邮箱必填。开票、清账文本框必填，对账文本框非必填。


            //如果是修改，则检查是否包含在途单据
            List<FlowInstance> flowInstances = acrcMdmService.queryProcStatusMap(hisList.stream().map(AcrcFormRuleBasis::getBusinessId).toList());
            List<FlowInstance> list = flowInstances.stream().filter(item -> ProcessConstants.Status.IN_PROCESS.getState().equals(item.getStatus())).toList();
            if (CollUtil.isNotEmpty(list)) {
                List<String> busIdList = list.stream().map(FlowInstance::getBusinessId).toList();
                errorMsg.add(MessageUtil.getMessageParam(AcrcRuleConstant.EXIST_DATA, ruleBasis.getSalesOrg(), ruleBasis.getBu(), ruleBasis.getCustomer(), busIdList.toString()));
            }
        }

        //9579 客户结算规则新增/修改时，取消81事业部“订单渠道”必填性控制
//        //592 如果是81事业部，则订单渠道不能为空
//        if(AcrcConstant.SAP_BUSINESS_UNIT_81.equals(ruleBasis.getBu()) && !StringUtils.isNotEmpty(ruleBasis.getOrderChannel())){
//            errorMsg.add(MessageUtil.getMessage(MessageConstant.RULE_ORDER_CHANNEL_EMPTY));
//        }

        return errorMsg;
    }

    @Override
    public List<String> checkModifyStartProcess(AcrcRuleForm ruleForm) {
        List<String> errorMsg = new ArrayList<>();
        AcrcFormRuleBasis ruleBasis = new AcrcFormRuleBasis();
        BeanUtils.copyBeanProp(ruleBasis, ruleForm);
        //如果是新增客户结算规则配置，需要判断是否包含已生效数据
        List<AcrcFormRuleBasis> hisList = ruleBasisMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleBasis>()
                        .eq(AcrcFormRuleBasis::getSalesOrg, ruleBasis.getSalesOrg())
                        .eq(AcrcFormRuleBasis::getBu, ruleBasis.getBu())
                        .eq(AcrcFormRuleBasis::getCustomer, ruleBasis.getCustomer())
                        .in(AcrcFormRuleBasis::getRuleStatus, AcrcRuleUtil.ruleStatus())
                        .ne(StringUtils.isNotEmpty(ruleBasis.getBusinessId()), AcrcFormRuleBasis::getBusinessId, ruleBasis.getBusinessId())
                        .select(AcrcFormRuleBasis::getBusinessId, AcrcFormRuleBasis::getRuleStatus));
        if (CollUtil.isNotEmpty(hisList)) {
            //如果是修改流程，修改内容不能为空
            if (StringUtils.isEmpty(ruleBasis.getRemarks())) {
                errorMsg.add(MessageUtil.getMessage(AcrcRuleConstant.DELIMITER, AcrcRuleConstant.MODIFY_CONTENT, AcrcRuleConstant.CAN_NOT_EMPTY));
            }

            //校验非空字段：联系人信息：业务员姓名、客户联系信息姓名、接收税票/询证、邮箱必填。开票、清账文本框必填，对账文本框非必填。
            List<AcrcFormRuleContacts> salesMan = ruleForm.getSalesMan();
            if (CollUtil.isEmpty(salesMan)) {
                errorMsg.add("业务员信息不能为空！");
            }else if(salesMan.stream().anyMatch(item -> StringUtils.isEmpty(item.getContactsName()))){
                errorMsg.add("业务员姓名不能为空！");
            }

            List<AcrcFormRuleContacts> customContactors = ruleForm.getCustomContactors();
            if (CollUtil.isEmpty(customContactors)) {
                errorMsg.add("客户联系信息不能为空！");
            }else if(customContactors.stream().anyMatch(item -> StringUtils.isEmpty(item.getContactsName()))){
                errorMsg.add("客户联系信息姓名不能为空！");
            }else if(customContactors.stream().anyMatch(item -> null == item.getContactsType())){
                errorMsg.add("客户联系人类型不能为空！");
            }

            //修改业务类型，不做校验
//            if(StringUtils.isEmpty(ruleBasis.getBillRemarks())){
//                errorMsg.add("开票信息不能为空！");
//            }
//            if(StringUtils.isEmpty(ruleBasis.getStacRemarks())){
//                errorMsg.add("清账信息不能为空！");
//            }

            //如果是修改，则检查是否包含在途单据
            List<FlowInstance> flowInstances = acrcMdmService.queryProcStatusMap(hisList.stream().map(AcrcFormRuleBasis::getBusinessId).toList());
            List<FlowInstance> list = flowInstances.stream().filter(item -> ProcessConstants.Status.IN_PROCESS.getState().equals(item.getStatus())).toList();
            if (CollUtil.isNotEmpty(list)) {
                List<String> busIdList = list.stream().map(FlowInstance::getBusinessId).toList();
                errorMsg.add(MessageUtil.getMessageParam(AcrcRuleConstant.EXIST_DATA, ruleBasis.getSalesOrg(), ruleBasis.getBu(), ruleBasis.getCustomer(), busIdList.toString()));
            }
        }

        return errorMsg;
    }

    /**
     * 验证下拉选择数据是否有效
     *
     * @author: guof
     * 2024年1月17日16:46:15
     */
    @Override
    public List<String> checkOptionValid(AcrcRuleForm ruleForm) {
        List<String> errorMsg = new ArrayList<>();
        //不在配置数据中
        String notInCfgData = MessageUtil.getMessage(AcrcRuleConstant.NOT_IN_CFG_DATA);
        //验证是否
        Map<String, String> yesOrNoMap = acrcMdmService.loadDictDataMap(DictConstant.ACRC_YES_NO);
        //开票前置
        AcrcRuleUtil.vaildOption(ruleForm.getPreInvoice() + "", yesOrNoMap, MessageUtil.getMessage(RuleFieldConstant.PRE_INVOICE), errorMsg, notInCfgData);
        //对账信息来源
        AcrcRuleUtil.vaildOption(ruleForm.getBalanceAccountSource(), acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_SOURCE), MessageUtil.getMessage(RuleFieldConstant.BALANCE_ACCOUNT_SOURCE), errorMsg, notInCfgData);
        //对账类型
        AcrcRuleUtil.vaildOption(ruleForm.getBalanceAccountType(), acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_TYPE), MessageUtil.getMessage(RuleFieldConstant.BALANCE_ACCOUNT_TYPE), errorMsg, notInCfgData);

        //对账规则
        Map<String, String> ruleMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_RULE);
        List<AcrcFormRuleItem> ruleItemList = ruleForm.getRuleItemList();
        if (CollUtil.isNotEmpty(ruleItemList)) {
            ruleItemList.forEach(item -> {
                String ruleItem = item.getBalanceAccountRule();
                if (ruleItem.contains(",")) {
                    String[] split = ruleItem.split(",");
                    Arrays.stream(split).forEach(ruleItems ->
                            AcrcRuleUtil.vaildOption(ruleItems, ruleMap, MessageUtil.getMessage(RuleFieldConstant.RULE_ITEM), errorMsg, notInCfgData)
                    );
                } else {
                    AcrcRuleUtil.vaildOption(ruleItem, ruleMap, MessageUtil.getMessage(RuleFieldConstant.RULE_ITEM), errorMsg, notInCfgData);
                }
            });
        }
        //对账数量比较
        AcrcRuleUtil.vaildOption(ruleForm.getBalanceCompareNumberType(), acrcMdmService.loadDictDataMap(DictConstant.BALANCE_COMPARE_NUMBER_TYPE), MessageUtil.getMessage(RuleFieldConstant.BALANCE_COMPARE_NUMBER), errorMsg, notInCfgData);
        //对账金额比较
        AcrcRuleUtil.vaildOption(ruleForm.getBalanceCompareAmountType(), acrcMdmService.loadDictDataMap(DictConstant.BALANCE_COMPARE_AMOUNT_TYPE), MessageUtil.getMessage(RuleFieldConstant.BALANCE_COMPARE_AMOUNT), errorMsg, notInCfgData);
        //PGI日期
        AcrcRuleUtil.vaildOption(ruleForm.getPgiDay(), acrcMdmService.loadDictDataMap(DictConstant.PGI_DAY), MessageUtil.getMessage(RuleFieldConstant.PGI_DAY), errorMsg, notInCfgData);
        //收票容差类型
        AcrcRuleUtil.vaildOption(ruleForm.getTicketToleranceType(), acrcMdmService.loadDictDataMap(DictConstant.TICKET_TOLERANCE_TYPE), MessageUtil.getMessage(RuleFieldConstant.TICKET_TOLERANCE_TYPE), errorMsg, notInCfgData);
        //收票容差维度
        AcrcRuleUtil.vaildOption(ruleForm.getTicketToleranceCondition(), acrcMdmService.loadDictDataMap(DictConstant.TICKET_TOLERANCE_CONDITION), MessageUtil.getMessage(RuleFieldConstant.TICKET_TOLERANCE_CONDITION), errorMsg, notInCfgData);
        //开票方式
        AcrcRuleUtil.vaildOption(ruleForm.getInvoiceMethod(), acrcMdmService.loadDictDataMap(DictConstant.INVOICE_METHOD), MessageUtil.getMessage(RuleFieldConstant.INVOICE_METHOD), errorMsg, notInCfgData);
        //开票类型
        AcrcRuleUtil.vaildOption(ruleForm.getInvoiceType(), acrcMdmService.loadDictDataMap(DictConstant.INVOICE_TYPE), MessageUtil.getMessage(RuleFieldConstant.INVOICE_TYPE), errorMsg, notInCfgData);
        //单张发票合并规则
        String singleInvoiceMerge = ruleForm.getSingleInvoiceMerge();
        if (StringUtils.isNotEmpty(singleInvoiceMerge)) {
            if (singleInvoiceMerge.contains(AcrcRuleConstant.DELIMITER)) {
                String[] split = singleInvoiceMerge.split(AcrcRuleConstant.DELIMITER);
                for (String str : split) {
                    AcrcRuleUtil.vaildOption(str, acrcMdmService.loadDictDataMap(DictConstant.SINGLE_INVOICE_MERGE), MessageUtil.getMessage(RuleFieldConstant.SINGLE_INVOICE_MERGE), errorMsg, notInCfgData);
                }
            } else {
                AcrcRuleUtil.vaildOption(ruleForm.getSingleInvoiceMerge(), acrcMdmService.loadDictDataMap(DictConstant.SINGLE_INVOICE_MERGE), MessageUtil.getMessage(RuleFieldConstant.SINGLE_INVOICE_MERGE), errorMsg, notInCfgData);
            }
        }
        //借项单独开票
        AcrcRuleUtil.vaildOption(ruleForm.getSeparInvoice() + "", yesOrNoMap, MessageUtil.getMessage(RuleFieldConstant.SEPAR_INVOICE), errorMsg, notInCfgData);
        //是否显示折扣行
        if (ObjectUtil.isNotEmpty(ruleForm.getDisplayDiscountLine())) {
            AcrcRuleUtil.vaildOption(ruleForm.getDisplayDiscountLine() + "", yesOrNoMap, MessageUtil.getMessage(RuleFieldConstant.DISPLAY_DISCOUNT_LINE), errorMsg, notInCfgData);
        }
        //发票行项目合并规则
        AcrcRuleUtil.vaildOption(ruleForm.getItemsInvoiceMerge(), yesOrNoMap, MessageUtil.getMessage(RuleFieldConstant.ITEMS_INVOICE_MERGE), errorMsg, notInCfgData);
        //单张发票拆分规则
        AcrcRuleUtil.vaildOption(ruleForm.getSingleInvoiceSplit(), acrcMdmService.loadDictDataMap(DictConstant.SINGLE_INVOICE_SPLIT), MessageUtil.getMessage(RuleFieldConstant.SINGLE_INVOICE_SPLIT), errorMsg, notInCfgData);
        //限量单位
        AcrcRuleUtil.vaildOption(ruleForm.getLimitUnit(), acrcMdmService.loadDictDataMap(DictConstant.LIMIT_UNIT), MessageUtil.getMessage(RuleFieldConstant.LIMIT_UNIT), errorMsg, notInCfgData);
        //是否需要交票附件
        AcrcRuleUtil.vaildOption(ruleForm.getIsTicketSubmitAttachment() + "", yesOrNoMap, MessageUtil.getMessage(RuleFieldConstant.IS_TICKET_SUBMIT_ATTACHMENT), errorMsg, notInCfgData);
        //客户是否反馈收票证明
        AcrcRuleUtil.vaildOption(ruleForm.getTicketAttachmentFeedback() + "", yesOrNoMap, MessageUtil.getMessage(RuleFieldConstant.TICKET_ATTACHMENT_FEEDBACK), errorMsg, notInCfgData);
        //收票附件类型
        AcrcRuleUtil.vaildOption(ruleForm.getTicketAttachmentType(), acrcMdmService.loadDictDataMap(DictConstant.TICKET_ATTACHMENT_TYPE), MessageUtil.getMessage(RuleFieldConstant.TICKET_ATTACHMENT_TYPE), errorMsg, notInCfgData);
        //是否需录票
        AcrcRuleUtil.vaildOption(ruleForm.getIsNeedTicketRecording() + "", acrcMdmService.loadDictDataMap(DictConstant.IS_NEED_TICKET_RECORDING), MessageUtil.getMessage(RuleFieldConstant.IS_NEED_TICKET_RECORDING), errorMsg, notInCfgData);
        return errorMsg;
    }


    /**
     * @MethodName: convertRuleForm
     * @Description: 将导入模板的数据转换成bean
     * @Author: guofeng5
     * @Date: 2024/1/10 9:15
     * @param: basisDto
     * @return: cn.wilmar.acrc.domain.dto.AcrcRuleForm
     */
    @Override
    public AcrcRuleForm convertRuleForm(RuleBasisExcelDTO basisDto, Map<String, Long> cfgCreditInvoiceMap) {
        AcrcRuleForm ruleForm = new AcrcRuleForm();
        BeanUtils.copyBeanProp(ruleForm, basisDto);
        ruleForm.setBusinessType(AcrcRuleConstant.BUS_TYPE_NEW);
        //设置下拉框，获取key
        ruleForm.setSalesOrg(AcrcRuleUtil.queryStrKey(basisDto.getSalesOrg()));
        if (StringUtils.isNotEmpty(ruleForm.getSalesOrg())) {
            MdmSapBukrs bukrsData = acrcMdmService.queryBukrsByVkorg(basisDto.getSalesOrg());
            if (ObjectUtil.isNotEmpty(bukrsData)) {
                ruleForm.setBukrs(bukrsData.getBukrs());
                ruleForm.setBukrsTxt(bukrsData.getName1());
            }
            ruleForm.setSalesOrgTxt(acrcMdmService.queryVkorgTxt(ruleForm.getSalesOrg()));
        }
        //获取公司代码，公司名称，销售组织名称
        ruleForm.setBu(AcrcRuleUtil.queryStrKey(basisDto.getBu()));
        if (StringUtils.isNotEmpty(ruleForm.getBu())) {
            ruleForm.setBuTxt(acrcMdmService.queryBuTxt(ruleForm.getBu()));
        }
        // 处理系统
        ruleForm.setSysCode(AcrcRuleUtil.queryStrKey(basisDto.getSysCode()));
        // 获取系统名称
        ruleForm.setSysTxt(acrcMdmService.queryKdgrpTxt(ruleForm.getSysCode()));
        //获取客户编码
        ruleForm.setCustomer(AcrcRuleUtil.queryStrKey(basisDto.getCustomer()));
        //获取客户名称
        ruleForm.setCustomerTxt(acrcMdmService.queryCustomerName(ruleForm.getCustomer()));
        //开票前置
        ruleForm.setPreInvoice(AcrcRuleUtil.queryNumKey(basisDto.getPreInvoice()));
        //对账信息来源不能为空 balanceAccountSource
        String balanceAccountSource = basisDto.getBalanceAccountSource();
        if (StringUtils.isNotEmpty(balanceAccountSource)) {
            ruleForm.setBalanceAccountSource(AcrcRuleUtil.queryStrKey(balanceAccountSource));
        }
        //对账类型
        String balanceAccountType = basisDto.getBalanceAccountType();
        if (StringUtils.isNotEmpty(balanceAccountType)) {
            ruleForm.setBalanceAccountType(AcrcRuleUtil.queryStrKey(balanceAccountType));
        }
        String ruleItem = basisDto.getRuleItem();
        if (StringUtils.isNotEmpty(ruleItem)) {
            List<AcrcFormRuleItem> ruleItemList = new ArrayList<>();
            AcrcFormRuleItem formRuleItem = new AcrcFormRuleItem();
            formRuleItem.setBalanceAccountRule(ruleItem);
            ruleItemList.add(formRuleItem);
            ruleForm.setRuleItemList(ruleItemList);
        }
        //对账数量比较
        ruleForm.setBalanceCompareNumberType(AcrcRuleUtil.queryStrKey(basisDto.getBalanceCompareNumberType()));
        //对账金额比较
        ruleForm.setBalanceCompareAmountType(AcrcRuleUtil.queryStrKey(basisDto.getBalanceCompareAmountType()));
        //PGI日期
        ruleForm.setPgiDay(AcrcRuleUtil.queryStrKey(basisDto.getPgiDay()));
        ruleForm.setTicketToleranceL(basisDto.getTicketToleranceL());
        ruleForm.setTicketToleranceH(basisDto.getTicketToleranceH());
        //收票容差类型
        ruleForm.setTicketToleranceType(AcrcRuleUtil.queryStrKey(basisDto.getTicketToleranceType()));
        //收票容差维度
        ruleForm.setTicketToleranceCondition(AcrcRuleUtil.queryStrKey(basisDto.getTicketToleranceCondition()));
        ruleForm.setTicketTolerance(AcrcRuleConstant.TICKET_TOLERANCE_FALSE);
        if (ObjectUtil.isNotEmpty(ruleForm.getTicketToleranceL()) && ObjectUtil.isNotEmpty(ruleForm.getTicketToleranceH())) {
            ruleForm.setTicketTolerance(AcrcRuleConstant.TICKET_TOLERANCE_TRUE);
        }
        // 是否有票折费用
        ruleForm.setHaveBillDiscount(AcrcRuleUtil.queryNumKey(basisDto.getHaveBillDiscount()));
        ruleForm.setAcctInfoShare(NumberUtil.parseInt(basisDto.getAcctInfoShare()));
        ruleForm.setDisplayDiscount(AcrcRuleUtil.queryNumKey(basisDto.getDisplayDiscount()));

        //红字发票
        ruleForm.setExistCreditInvoice(AcrcRuleUtil.queryNumKey(basisDto.getExistCreditInvoice()));
        ruleForm.setSellerApplyCreditInvoice(AcrcRuleUtil.queryNumKey(basisDto.getSellerApplyCreditInvoice()));
        ruleForm.setCreditInvoiceMrtlRequest(cfgCreditInvoiceMap.get(basisDto.getCreditInvoiceMrtlRequestTxt()));
        // 数量容差
        ruleForm.setQuantityToleranceL(basisDto.getQuantityToleranceL());
        ruleForm.setQuantityToleranceH(basisDto.getQuantityToleranceH());
        if (ObjectUtil.isNotEmpty(basisDto.getQuantityToleranceL()) && ObjectUtil.isNotEmpty(basisDto.getQuantityToleranceH())) {
            ruleForm.setQuantityTolerance(AcrcRuleConstant.TICKET_TOLERANCE_TRUE);
        } else {
            ruleForm.setQuantityTolerance(AcrcRuleConstant.TICKET_TOLERANCE_FALSE);
        }
        return ruleForm;
    }

    /**
     * @MethodName: convertRuleForm
     * @Description: 将导入模板的数据转换成bean
     * @Author: guofeng5
     * @Date: 2024/1/10 9:15
     * @param: basisDto
     * @return: cn.wilmar.acrc.domain.dto.AcrcRuleForm
     */
    @Override
    public void convertRuleFormInvoice(AcrcRuleForm ruleForm, RuleInvoiceExcelDTO invoiceExcelDto) {
        if (ObjectUtil.isEmpty(invoiceExcelDto)) {
            return;
        }
        //开票方式
        ruleForm.setInvoiceMethod(AcrcRuleUtil.addPreZero(invoiceExcelDto.getInvoiceMethod(), 2));
        //*单张发票合并规则
        ruleForm.setSingleInvoiceMerge(AcrcRuleUtil.queryStrKey(invoiceExcelDto.getSingleInvoiceMerge()));
        //*借项单独开票
        String separInvoice = invoiceExcelDto.getSeparInvoice();
        if (StringUtils.isNotEmpty(separInvoice)) {
            ruleForm.setSeparInvoice(AcrcRuleUtil.queryNumKey(separInvoice));
        }
        //原因
        ruleForm.setSeparInvoiceRemark(invoiceExcelDto.getSeparInvoiceRemark());
        //是否人工修改开票
        ruleForm.setManualModifyInvoice(AcrcRuleUtil.queryNumKey(invoiceExcelDto.getManualModifyInvoice()));
        //人工开票要求
        ruleForm.setManualInvoiceRequirement(invoiceExcelDto.getManualInvoiceRequirement());
        //是否显示折扣行
        String displayDiscountLine = invoiceExcelDto.getDisplayDiscountLine();
        if (StringUtils.isNotEmpty(displayDiscountLine)) {
            ruleForm.setDisplayDiscountLine(AcrcRuleUtil.queryNumKey(displayDiscountLine));
        }
        //发票行项目合并规则
        ruleForm.setItemsInvoiceMerge(AcrcRuleUtil.queryStrKey(invoiceExcelDto.getItemsInvoiceMerge()));
        //单张发票拆分规则
        ruleForm.setSingleInvoiceSplit(AcrcRuleUtil.queryStrKey(invoiceExcelDto.getSingleInvoiceSplit()));
        //客户开票限额
        ruleForm.setInvoiceLimit(invoiceExcelDto.getInvoiceLimit());
        //限量单位
        ruleForm.setLimitUnit(AcrcRuleUtil.queryStrKey(invoiceExcelDto.getLimitUnit()));
        //客户开票限量
        ruleForm.setLimitNum(invoiceExcelDto.getLimitNum());
        //发票备注内容
        ruleForm.setInvoiceRemarkTxt(invoiceExcelDto.getInvoiceRemark());
        //*是否需要交票附件
        ruleForm.setIsTicketSubmitAttachment(AcrcRuleUtil.queryNumKey(invoiceExcelDto.getIsTicketSubmitAttachment()));
        //交票附件盖章类型
        ruleForm.setTicketAttachmentType(invoiceExcelDto.getTicketAttachmentType());
        //交票附件盖章要求  TicketAttachmentRequirement
        ruleForm.setTicketAttachmentRequirement(invoiceExcelDto.getTicketAttachmentRequirement());
        //*客户是否反馈收票证明
        ruleForm.setTicketAttachmentFeedback(AcrcRuleUtil.queryNumKey(invoiceExcelDto.getTicketAttachmentFeedback()));
        //*是否需录票
        ruleForm.setIsNeedTicketRecording(AcrcRuleUtil.queryNumKey(invoiceExcelDto.getIsNeedTicketRecording()));
        //企业录票原因
        ruleForm.setTicketRecordingRemark(invoiceExcelDto.getTicketRecordingRemark());
        //发票备注
        ruleForm.setInvoiceRemark(invoiceExcelDto.getInvoiceRemark());
    }

    @Override
    public RuleBasisExcelDTO exportConvertRuleBasis(AcrcRuleForm ruleForm) {
        RuleBasisExcelDTO dao = new RuleBasisExcelDTO();
        BeanUtils.copyBeanProp(dao, ruleForm);
        //是否
        Map<String, String> acrcYesNoMap = acrcMdmService.loadDictDataMap(DictConstant.ACRC_YES_NO);
        //销售组织
        dao.setSalesOrg(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getSalesOrg(), ruleForm.getSalesOrgTxt()));
        //事业部
        dao.setBu(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getBu(), ruleForm.getBuTxt()));
        //客户
        dao.setCustomer(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getCustomer(), ruleForm.getCustomerTxt()));
        //开票前置
        dao.setPreInvoice(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getPreInvoice(), acrcYesNoMap.get(ruleForm.getPreInvoice() + "")));
        //对账信息来源
        dao.setBalanceAccountSource(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getBalanceAccountSource(), acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_SOURCE).get(ruleForm.getBalanceAccountSource())));
        //推送时间
        dao.setPustTime(AcrcRuleUtil.queryExportRuleTimeDesc(ruleForm.getPushTimes()));
        //账单时间
        dao.setBillTime(AcrcRuleUtil.queryExportRuleTimeDesc(ruleForm.getBillTimes()));
        //对账类型
        dao.setBalanceAccountType(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getBalanceAccountType(), acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_TYPE).get(ruleForm.getBalanceAccountType())));
        //对账规则
        dao.setRuleItem(ruleItemService.exportConvertRuleItem(ruleForm, acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_RULE)));
        //对账数量比较
        dao.setBalanceCompareNumberType(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getBalanceCompareNumberType(), acrcMdmService.loadDictDataMap(DictConstant.BALANCE_COMPARE_NUMBER_TYPE).get(ruleForm.getBalanceCompareNumberType())));
        //对账金额比较
        dao.setBalanceCompareAmountType(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getBalanceCompareAmountType(), acrcMdmService.loadDictDataMap(DictConstant.BALANCE_COMPARE_AMOUNT_TYPE).get(ruleForm.getBalanceCompareAmountType())));
        //PGI日期
        dao.setPgiDay(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getPgiDay(), acrcMdmService.loadDictDataMap(DictConstant.PGI_DAY).get(ruleForm.getPgiDay())));
        //收票容差类型
        dao.setTicketToleranceType(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getTicketToleranceType(), acrcMdmService.loadDictDataMap(DictConstant.TICKET_TOLERANCE_TYPE).get(ruleForm.getTicketToleranceType())));
        //收票容差维度
        dao.setTicketToleranceCondition(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getTicketToleranceCondition(), acrcMdmService.loadDictDataMap(DictConstant.TICKET_TOLERANCE_CONDITION).get(ruleForm.getTicketToleranceCondition())));
        // 票折费用 TASK 143074 20241216
        dao.setHaveBillDiscount(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getHaveBillDiscount(), acrcYesNoMap.get(ruleForm.getHaveBillDiscount() + "")));
        // 增加交票时间 USER STORY 137645 TASK 138420
        dao.setSubmitInvoiceTimes(AcrcRuleUtil.queryExportRuleTimeDesc(ruleForm.getSubmitInvoiceTimes()));
        return dao;
    }

    @Override
    public RuleInvoiceExcelDTO exportConvertRuleInvoice(AcrcRuleForm ruleForm) {
        RuleInvoiceExcelDTO dao = new RuleInvoiceExcelDTO();
        BeanUtils.copyBeanProp(dao, ruleForm);
        //是否
        Map<String, String> acrcYesNoMap = acrcMdmService.loadDictDataMap(DictConstant.ACRC_YES_NO);
        //销售组织
        dao.setSalesOrg(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getSalesOrg(), ruleForm.getSalesOrgTxt()));
        //事业部
        dao.setBu(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getBu(), ruleForm.getBuTxt()));
        //客户
        dao.setCustomer(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getCustomer(), ruleForm.getCustomerTxt()));
        //标准系统
        dao.setSysCode(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getSysCode(), ruleForm.getSysTxt()));
        //开票前置
        dao.setPreInvoice(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getPreInvoice(), acrcYesNoMap.get(ruleForm.getPreInvoice() + "")));
        //开票方式
        dao.setInvoiceMethod(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getInvoiceMethod(), acrcMdmService.loadDictDataMap(DictConstant.INVOICE_METHOD).get(ruleForm.getInvoiceMethod())));
        //开票类型
        dao.setInvoiceType(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getInvoiceType(), acrcMdmService.loadDictDataMap(DictConstant.INVOICE_TYPE).get(ruleForm.getInvoiceType())));
        //单张发票合并规则
        dao.setSingleInvoiceMerge(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getSingleInvoiceMerge(), acrcYesNoMap.get(ruleForm.getSingleInvoiceMerge())));
        //借项单独开票
        dao.setSeparInvoice(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getSeparInvoice(), acrcYesNoMap.get(ruleForm.getSeparInvoice() + "")));
        //是否显示折扣行
        dao.setDisplayDiscountLine(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getDisplayDiscountLine(), acrcYesNoMap.get(ruleForm.getDisplayDiscountLine() + "")));
        //发票行项目合并规则
        dao.setItemsInvoiceMerge(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getItemsInvoiceMerge(), acrcYesNoMap.get(ruleForm.getItemsInvoiceMerge())));
        //单张发票拆分规则
        dao.setSingleInvoiceSplit(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getSingleInvoiceSplit(), acrcYesNoMap.get(ruleForm.getSingleInvoiceSplit())));
        //限量单位
        dao.setLimitUnit(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getLimitUnit(), acrcMdmService.loadDictDataMap(DictConstant.LIMIT_UNIT).get(ruleForm.getLimitUnit())));
        //是否需要交票附件
        dao.setIsTicketSubmitAttachment(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getIsTicketSubmitAttachment(), acrcYesNoMap.get(ruleForm.getIsTicketSubmitAttachment() + "")));
        //客户是否反馈收票证明
        dao.setTicketAttachmentFeedback(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getTicketAttachmentFeedback(), acrcYesNoMap.get(ruleForm.getTicketAttachmentFeedback() + "")));
        //是否需录票
        dao.setIsNeedTicketRecording(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getIsNeedTicketRecording(), acrcMdmService.loadDictDataMap(DictConstant.IS_NEED_TICKET_RECORDING).get(ruleForm.getIsNeedTicketRecording() + "")));
        //是否人工修改开票
        dao.setManualModifyInvoice(AcrcRuleUtil.queryExportFieldDesc(ruleForm.getManualModifyInvoice(), acrcYesNoMap.get(ruleForm.getManualModifyInvoice() + "")));
        return dao;
    }

    @Slave
    @Override
    public List<AcrcFormRuleBasis> querySynRuleBasis(List<String> busIdList) {
        List<List<String>> lists = ListUtil.partition(busIdList, 1000);
        LambdaQueryWrapper<AcrcFormRuleBasis> queryWrapper = new LambdaQueryWrapper<>();
        for (List<String> busIds : lists) {
            queryWrapper.or().in(AcrcFormRuleBasis::getBusinessId, busIds);
        }
        //获取智能对账系统配置信息
        List<AcrcFormRuleBasis> ruleBasisList = new ArrayList<>();
        List<AcrcFormRuleBasis> ruleBases = ruleBasisMapper.selectList(queryWrapper);
        if (CollUtil.isNotEmpty(ruleBases)) {
            ruleBasisList.addAll(ruleBases);
        }
        return ruleBasisList;
    }

    @Slave
    @Override
    public String queryModifyBusinessId(String salesOrg, String bu, String customer) {
        String businessId = "";
        List<AcrcFormRuleBasis> list = super.list(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                .select(AcrcFormRuleBasis::getBusinessId)
                .eq(AcrcFormRuleBasis::getSalesOrg, salesOrg)
                .eq(AcrcFormRuleBasis::getBu, bu)
                .eq(AcrcFormRuleBasis::getCustomer, customer)
                .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A));
        if (CollUtil.isNotEmpty(list) && ObjectUtil.isNotEmpty(list.getFirst())) {
            businessId = list.getFirst().getBusinessId();
        }
        return businessId;
    }

    @Override
    public List<ItKpgz> convertSynRuleBasis(List<AcrcFormRuleBasis> ruleBasisList, List<String> busIdList, List<ItQzfs> itQzfs) {
        Map<String, ItQzfs> itQzfsMap = itQzfs.stream().collect(Collectors.toMap(ItQzfs::getBusinessId, item -> item, (key1, key2) -> key1));
        List<ItKpgz> list = new ArrayList<>();
        ruleBasisList.forEach(item -> {
            ItKpgz bean = new ItKpgz();
            //公司
            bean.setBukrs(item.getBukrs());
            //销售组织
            bean.setVkorg(item.getSalesOrg());
            //客户代码
            bean.setKunnr(item.getCustomer());
            //客户名称
            bean.setKname(item.getCustomerTxt());
            //组代码 （集团）
            bean.setKonzs(item.getGrpDesc());
            //客户组 （系统）
            bean.setKdgrp(item.getSysCode());
            //名称（系统）
            bean.setKtext(item.getSysTxt());
            //事业部
            bean.setSyb(item.getBu());
            String invoiceMethod = item.getInvoiceMethod();
            //开票方式
            bean.setBsource(invoiceMethod);
            //开票类型
            bean.setFkart(item.getInvoiceType());
            if (itQzfsMap.containsKey(item.getBusinessId())) {
                //触发回款清账流程
                bean.setTriggerProcess(itQzfsMap.get(item.getBusinessId()).getTriggerProcess());
            }
            //对账方式为01-对账开票，是否需要开票前对账传输01是，否则传输02否
            bean.setKpdz(AcrcRuleConstant.KPDZ_NO);
            if (AcrcRuleConstant.INVOICE_METHOD_02.equals(invoiceMethod)) {
                bean.setKpdz(AcrcRuleConstant.KPDZ_YES);
            }
            //删除标记
            bean.setDelflag(item.getRuleStatus());
            // 新增传输字段：TIMES-创建时间，UNAME-用户名：员工编号,DATUM-创建日期，TIMES1-最近修改时间,DATUM1-最新修改日期，UNAME1-最近修改人姓名：员工编号
            String uname = item.getCreateBy();
            String uname1 = item.getUpdateBy();
            // 域账号转员工编码
            SysUser tempSysUser = acrcMdmService.querySysUser(uname);
            if (tempSysUser != null) {
                uname = tempSysUser.getUserHrId();
            }
            tempSysUser = acrcMdmService.querySysUser(uname1);
            if (tempSysUser != null) {
                uname1 = tempSysUser.getUserHrId();
            }
            bean.setTimes(DateUtils.parseDateToStr(AcrcConstant.SAP_TIME_FORMAT, item.getCreateTime()));
            bean.setUname(uname);
            bean.setDatum(DateUtils.parseDateToStr(AcrcConstant.SAP_DATE_FORMAT, item.getCreateTime()));
            bean.setTimes1(DateUtils.parseDateToStr(AcrcConstant.SAP_TIME_FORMAT, item.getUpdateTime()));
            bean.setDatum1(DateUtils.parseDateToStr(AcrcConstant.SAP_DATE_FORMAT, item.getUpdateTime()));
            bean.setUname1(uname1);
            // 客户结算规则，增加字段“是否修改票面”MDTXT，值均为01，“是”，USER STORY 137604，TASK 137605
            bean.setMdtxt(AcrcRuleConstant.MDTXT_YES);
            list.add(bean);
        });
        return list;
    }

    @Slave
    @Override
    public List<String> queryBusIdByRuleKey(List<RuleBasisExcelDTO> list) {
        List<String> busIdList = new ArrayList<>();
        //将数据转换成对账规则
        List<AcrcFormRuleBasis> ruleBasisList = list.stream().map(item -> {
            AcrcFormRuleBasis bean = new AcrcFormRuleBasis();
            bean.setSalesOrg(item.getSalesOrg());
            bean.setBu(item.getBu());
            bean.setCustomer(item.getCustomer());
            return bean;
        }).toList();
        List<List<AcrcFormRuleBasis>> partition = ListUtil.partition(ruleBasisList, 1000);
        partition.forEach(item -> {
            List<AcrcFormRuleBasis> ruleBases = ruleBasisMapper.queryBusIdByRuleKey(item);
            if (CollUtil.isNotEmpty(ruleBases)) {
                busIdList.addAll(ruleBases.stream().map(AcrcFormRuleBasis::getBusinessId).toList());
            }
        });
        return busIdList;
    }

    @Slave
    @Override
    public List<AcrcFormRuleBasis> queryRuleKey(List<AcrcFormRuleBasis> list) {
        List<AcrcFormRuleBasis> ruleKeyList = new ArrayList<>();
        //将数据转换成对账规则
        List<AcrcFormRuleBasis> ruleBasisList = list.stream().map(item -> {
            AcrcFormRuleBasis bean = new AcrcFormRuleBasis();
            bean.setSalesOrg(item.getSalesOrg());
            bean.setBu(item.getBu());
            bean.setCustomer(item.getCustomer());
            return bean;
        }).toList();
        List<List<AcrcFormRuleBasis>> partition = ListUtil.partition(ruleBasisList, 1000);
        partition.forEach(item -> {
            List<AcrcFormRuleBasis> ruleBases = ruleBasisMapper.queryRuleKey(item);
            if (CollUtil.isNotEmpty(ruleBases)) {
                ruleKeyList.addAll(ruleBases);
            }
        });
        return ruleKeyList;
    }

    @Slave
    @Override
    public List<MasterData> getCustomer(String filter) {
        List<AcrcFormRuleBasis> list = list(
                new QueryWrapper<AcrcFormRuleBasis>()
                        .select("distinct customer,customer_txt")
                        .like(CharSequenceUtil.isNotBlank(filter), "customer", filter)
                        .or()
                        .like(CharSequenceUtil.isNotBlank(filter), "customer_txt", filter)
        );
        List<MasterData> masterDataList = new ArrayList<>();
        Map<String, String> map = new HashMap<>();
        Optional.ofNullable(list).ifPresent(
                listItem -> listItem.forEach(item -> {
                    if (null != item) {
                        String customer = item.getCustomer();
                        String customerTxt = item.getCustomerTxt();
                        //排除掉code相同，但是value为空的数据
                        if (!map.containsKey(customer) || StringUtils.isEmpty(map.get(customer))) {
                            map.put(customer, customerTxt);
                        }
                    }
                })
        );
        if (!map.isEmpty()) {
            map.forEach((key, value) -> {
                MasterData masterData = new MasterData();
                masterData.setValue(key);
                masterData.setLabel(value);
                masterDataList.add(masterData);
            });
        }
        return masterDataList.stream().filter(item -> StringUtils.isNotEmpty(item.getValue())).toList();
    }

    @Slave
    @Override
    public List<MasterData> getCustomer(String grp, String system, String filter) {
        List<AcrcFormRuleBasis> list = list(
                new QueryWrapper<AcrcFormRuleBasis>()
                        .select("distinct customer,customer_txt")
                        .and(item -> item.like(CharSequenceUtil.isNotBlank(filter), "customer", filter).or().like(CharSequenceUtil.isNotBlank(filter), "customer_txt", filter))
                        .eq(CharSequenceUtil.isNotBlank(grp), "grp_desc", grp)
                        .eq(CharSequenceUtil.isNotBlank(system), "sys_code", system)
        );
        List<MasterData> masterDataList = new ArrayList<>();
        Map<String, String> map = new HashMap<>();
        Optional.ofNullable(list).ifPresent(
                listItem -> listItem.forEach(item -> {
                    if (null != item) {
                        String customer = item.getCustomer();
                        String customerTxt = item.getCustomerTxt();
                        //排除掉code相同，但是value为空的数据
                        if (!map.containsKey(customer) || StringUtils.isEmpty(map.get(customer))) {
                            map.put(customer, customerTxt);
                        }
                    }
                })
        );
        if (!map.isEmpty()) {
            map.forEach((key, value) -> {
                MasterData masterData = new MasterData();
                masterData.setValue(key);
                masterData.setLabel(value);
                masterDataList.add(masterData);
            });
        }
        return masterDataList.stream().filter(item -> StringUtils.isNotEmpty(item.getValue())).toList();
    }

    @Slave
    @Override
    public List<MasterData> getAllSystem() {
        List<AcrcFormRuleBasis> list = list(
                new QueryWrapper<AcrcFormRuleBasis>()
                        .select("distinct sys_code, sys_txt")
        );
        //会存在行项目为空的数据，要过滤掉
        List<MasterData> masterDataList = new ArrayList<>();
        Map<String, String> map = new HashMap<>();
        Optional.ofNullable(list).ifPresent(
                listItem -> listItem.forEach(item -> {
                    if (null != item) {
                        String sysCode = item.getSysCode();
                        String sysTxt = item.getSysTxt();
                        //排除掉code相同，但是value为空的数据
                        if (!map.containsKey(sysCode) || StringUtils.isEmpty(map.get(sysCode))) {
                            map.put(sysCode, sysTxt);
                        }
                    }
                })
        );
        if (!map.isEmpty()) {
            map.forEach((key, value) -> {
                MasterData masterData = new MasterData();
                masterData.setValue(key);
                masterData.setLabel(value);
                masterDataList.add(masterData);
            });
        }
        return masterDataList.stream().filter(item -> StringUtils.isNotEmpty(item.getValue())).toList();
    }

    @Slave
    @Override
    public List<String> getAllGroup() {
        List<AcrcFormRuleBasis> list = list(
                new QueryWrapper<AcrcFormRuleBasis>()
                        .select("distinct grp_desc")
        );
        List<String> dataList = new ArrayList<>();
        Optional.ofNullable(list).ifPresent(
                listItem -> listItem.forEach(item -> {
                    if (null != item) {
                        dataList.add(item.getGrpDesc());
                    }
                })
        );
        return dataList.stream().filter(StringUtils::isNotEmpty).toList();
    }

    @Override
    public List<VkorgDTO> querySalesOrg(String contactsEmpId) {
        List<AcrcFormRuleBasis> list = ruleBasisMapper.querySalesOrg(contactsEmpId);
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream().map(item -> {
            if (null != item) {
                return new VkorgDTO(item.getBukrs(), item.getBukrsTxt(), item.getSalesOrg(), item.getSalesOrgTxt());
            }
            return new VkorgDTO();
        }).toList();
    }

    @Override
    public List<OrgBuCustomerVO> getDirectOrgBuCustomerVO() {
        return ruleBasisMapper.queryDirectOrgBuCustomerVO();
    }
}

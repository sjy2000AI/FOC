package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.domain.AcrcFormRuleModifyLog;
import cn.wilmar.acrc.domain.CfgBillDiscountMrtlShareHead;
import cn.wilmar.acrc.domain.CfgCreditInvoiceMrtlAllocation;
import cn.wilmar.acrc.domain.MdmRuleCamInfo;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.rfc.ItQzfs;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.rfc.RuleSynSap;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.enums.MuleServiceNameAcrcEnum;
import cn.wilmar.acrc.mapper.AcrcFormRuleBasisMapper;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.invoice.dto.*;
import cn.wilmar.invoice.dto.base.WhereCondition;
import cn.wilmar.invoice.service.IInvoicePlateFormService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.*;
import com.ruoyi.common.core.utils.bean.BeanUtils;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.domain.*;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Project: fssc
 * @Package: cn.wilmar.acrc.service.impl
 * @InterfaceName: AcrcRuleFormServiceImpl
 * @Description: 能对账系统配置操作实现类
 * @Author: guofeng5
 * @CreateAt: 2023-12-29 11:00
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2023-12-29 11:00
 * @Comments: 智能对账系统配置的所有操作都实现类中实现
 * @version: V1.0
 */
@Slf4j
@Service
public class AcrcFormRuleServiceImpl implements IAcrcFormRuleService {
    private static final Set<String> BILL_BOL_RULE_FIELDS = new HashSet<>(Arrays.asList(
            AcrcConstant.RULE_PO_NO,
            AcrcConstant.RULE_MR_NO,
            AcrcConstant.RULE_SALES_ORDER,
            AcrcConstant.RULE_BOL_NO,
            AcrcConstant.RECIPIENT_PO
    ));
    private static final Set<String> MATERIAL_RULE_FIELDS = new HashSet<>(Arrays.asList(
            AcrcConstant.RULE_BAR_CODE,
            AcrcConstant.RULE_GOODS,
            AcrcConstant.RULE_MRTL
    ));

    private final IAcrcFormRuleBasisService ruleBasisService;
    //清账规则
    private final IAcrcFormRuleCaService ruleCaService;
    //联系人信息
    private final IAcrcFormRuleContactsService ruleContactsService;
    //对账规则信息
    private final IAcrcFormRuleItemService ruleItemService;
    //账单时间，推送时间信息
    private final IAcrcFormRuleTimeService ruleTimeService;
    private final IAcrcFormRuleModifyLogService modifyLogService;
    private final IAcrcMdmService acrcMdmService;
    private final ICommCcpHeadService headService;
    private final IMdmRuleCamInfoService ruleCamInfoService;
    private final IProcessService processService;
    private final IAcrcFormBatchHeadService batchHeadService;
    private final HttpMuleService muleService;
    private final ICfgBillDiscountMrtlShareHeadService cfgBillDiscountMrtlShareHeadService;
    private final ICfgCreditInvoiceMrtlAllocationService cfgCreditInvoiceMrtlAllocationService;
    private final IInvoicePlateFormService invoicePlateFormService;

    @Value("${acrc.unified-rule.embed.host:}")
    private String unifiedRuleEmbedHost;

    @Value("${acrc.unified-rule.embed.parent-origin:}")
    private String unifiedRuleParentOrigin;

    @Value("${acrc.unified-rule.token.app-id:}")
    private String invoiceTokenAppId;

    @Value("${acrc.unified-rule.token.app-secret:}")
    private String invoiceTokenAppSecret;

    @Value("${acrc.unified-rule.token.tenant-code:}")
    private String invoiceTokenTenantCode;

    @Autowired
    public AcrcFormRuleServiceImpl(IAcrcFormRuleBasisService ruleBasisService,
                                   IAcrcFormRuleCaService ruleCaService,
                                   IAcrcFormRuleContactsService ruleContactsService,
                                   IAcrcFormRuleItemService ruleItemService,
                                   IAcrcFormRuleTimeService ruleTimeService,
                                   IAcrcFormRuleModifyLogService modifyLogService,
                                   IAcrcMdmService acrcMdmService,
                                   ICommCcpHeadService headService,
                                   IMdmRuleCamInfoService ruleCamInfoService,
                                   IProcessService processService,
                                   IAcrcFormBatchHeadService batchHeadService,
                                   HttpMuleService muleService,
                                   ICfgBillDiscountMrtlShareHeadService cfgBillDiscountMrtlShareHeadService,
                                   ICfgCreditInvoiceMrtlAllocationService cfgCreditInvoiceMrtlAllocationService,
                                   IInvoicePlateFormService invoicePlateFormService) {
        this.ruleBasisService = ruleBasisService;
        this.ruleCaService = ruleCaService;
        this.ruleContactsService = ruleContactsService;
        this.ruleItemService = ruleItemService;
        this.ruleTimeService = ruleTimeService;
        this.modifyLogService = modifyLogService;
        this.acrcMdmService = acrcMdmService;
        this.headService = headService;
        this.ruleCamInfoService = ruleCamInfoService;
        this.processService = processService;
        this.batchHeadService = batchHeadService;
        this.muleService = muleService;
        this.cfgBillDiscountMrtlShareHeadService = cfgBillDiscountMrtlShareHeadService;
        this.cfgCreditInvoiceMrtlAllocationService = cfgCreditInvoiceMrtlAllocationService;
        this.invoicePlateFormService = invoicePlateFormService;
    }

    /**
     * @param avCreditlist   账期控制类型主数据
     * @param ruleCaList     规则账期控制数据
     * @param errorMsgList   错误消息清单
     * @param camCfgInfoList 账期控制配置数据
     * @param deleteItems    删除数据清单
     * @return boolean
     * @Description 检查规则账期控制数据
     * @Author xinpu
     * @Date 2024-10-31 14:13
     */
    private static boolean checkRuleCaData(List<CustomerKkberDTO> avCreditlist, List<AcrcFormRuleCa> ruleCaList, List<String> errorMsgList, List<MdmRuleCamInfo> camCfgInfoList, List<DeleteItemDto> deleteItems) {
        boolean isReGetData = false;
        Map<String, String> avCreditMap = avCreditlist.stream()
                .collect(Collectors.toMap(CustomerKkberDTO::getKkber, CustomerKkberDTO::getAvCredit, (v1, v2) -> v1));
        for (int i = ruleCaList.size() - 1; i >= 0; i--) {
            AcrcFormRuleCa camItem = ruleCaList.get(i);
            // 主数据的账期控制类型
            String tempAvCredit = avCreditMap.get(camItem.getKkber());
            if (StringUtils.isEmpty(tempAvCredit)) {
                if (camItem.getId() != null) {
                    errorMsgList.add(MessageFormat.format("信贷范围：{0}没有账期控制类型主数据，清账规则已删除！", camItem.getKkber()));
                    // 添加到待删除清单
                    DeleteItemDto tempDeleteDto = new DeleteItemDto();
                    tempDeleteDto.setItemType(AcrcRuleConstant.RULE_CA_DATA);
                    tempDeleteDto.setId(camItem.getId());
                    deleteItems.add(tempDeleteDto);
                } else {
                    errorMsgList.add(MessageFormat.format("信贷范围：{0}在主数据中没有账期控制类型", camItem.getKkber()));
                }
                isReGetData = true;

                // 从数据中移除
                ruleCaList.remove(camItem);
            } else {
                // 判断：账期控制类型是否和主数据一致
                isReGetData = checkRuleCaAvCreadit(errorMsgList, camCfgInfoList, tempAvCredit, camItem, isReGetData);
            }
        }
        return isReGetData;
    }

    /**
     * @param errorMsgList   错误消息
     * @param camCfgInfoList cam配置表
     * @param tempAvCredit   主数据的账期控制类型
     * @param camItem        cam数据
     * @param isReGetData    是否重置数据
     * @return boolean
     * @Description 校验账期控制类型是否和主数据一致
     * @Author xinpu
     * @Date 2024-10-31 14:08
     */
    private static boolean checkRuleCaAvCreadit(List<String> errorMsgList, List<MdmRuleCamInfo> camCfgInfoList, String tempAvCredit, AcrcFormRuleCa camItem, boolean isReGetData) {
        String avCredit = camItem.getAvCredit();
        if (tempAvCredit.equals(avCredit)) {
            // 一致时，校验是否符合配置表要求
            boolean validCamCfgInfo = camCfgInfoList.stream()
                    .anyMatch(camInfo -> camItem.getInforSources().equals(camInfo.getInforSources())
                            && camItem.getCam().equals(camInfo.getCam())
                            && camItem.getAvCredit().equals(camInfo.getAvCredit()));
            // 若不符合要求，清空原有的清账规则并界面上增加提示：账期控制类型发生变更，请重新确认清账规则；
            if (!validCamCfgInfo) {
                isReGetData = true;
                camItem.setCam(null);
                camItem.setInforSources(null);
                errorMsgList.add(MessageFormat.format("信贷范围：{0}的账期控制类型与清账规则不匹配，请重新确认清账规则！", camItem.getKkber()));
            }
        } else {
            // 若不一致需更新账期控制类型
            camItem.setAvCredit(tempAvCredit);
            // 校验已维护的回款明细来源和清账方式是否符合配置表要求
            boolean validCamCfgInfo = camCfgInfoList.stream()
                    .anyMatch(camInfo -> camItem.getInforSources().equals(camInfo.getInforSources())
                            && camItem.getCam().equals(camInfo.getCam())
                            && camItem.getAvCredit().equals(camInfo.getAvCredit()));
            // 若不符合要求，清空原有的清账规则并界面上增加提示：账期控制类型发生变更，请重新确认清账规则；
            if (!validCamCfgInfo) {
                isReGetData = true;
                // 框架原因，null不会更新数据，所以赋值空字符串
                camItem.setCam(AcrcConstant.EMPTY_STRING);
                camItem.setInforSources(AcrcConstant.EMPTY_STRING);
                errorMsgList.add(MessageFormat.format("信贷范围：{0}的账期控制类型发生变更，请重新确认清账规则！", camItem.getKkber()));
            }
            // 账期控制类型=05，回款明细信息来源=08时强控上传附件
            if (AcrcRuleConstant.AV_CREDIT_05.equals(camItem.getAvCredit()) && AcrcRuleConstant.ACRC_INFO_SOURCE_NO_DETAIL.equals(camItem.getInforSources())) {
                isReGetData = true;
                errorMsgList.add(MessageFormat.format("信贷范围：{0}的账期控制类型发生变更，需要上传附件！", camItem.getKkber()));
            }
        }
        return isReGetData;
    }

    /**
     * 对账规则同时包含“订提单类”和“物料类”字段时，标记需要审批。
     */
    private Integer calculateRuleNeedApprove(List<AcrcFormRuleItem> ruleItemList) {
        if (CollUtil.isEmpty(ruleItemList)) {
            return 0;
        }
        for (AcrcFormRuleItem item : ruleItemList) {
            String balanceAccountRule = item.getBalanceAccountRule();
            if (StringUtils.isBlank(balanceAccountRule)) {
                continue;
            }
            Set<String> ruleFieldSet = Arrays.stream(balanceAccountRule.split(AcrcConstant.BALANCE_RULE_DELIMITER))
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toSet());
            if (ruleFieldSet.isEmpty()) {
                continue;
            }
            boolean hasBillBolRuleField = ruleFieldSet.stream().anyMatch(BILL_BOL_RULE_FIELDS::contains);
            boolean hasMaterialRuleField = ruleFieldSet.stream().anyMatch(MATERIAL_RULE_FIELDS::contains);
            if (hasBillBolRuleField && hasMaterialRuleField) {
                return 1;
            }
        }
        return 0;
    }

    /**
     * 仅业务类型=修改时使用：比较当前对账规则与数据库已生效规则是否发生变化（忽略字段顺序）。
     */
    private Integer calculateModifyAcctRule(AcrcFormRuleBasis ruleBasis, List<AcrcFormRuleItem> currentRuleItemList) {
        List<AcrcFormRuleItem> dbRuleItemList = Collections.emptyList();
        if (StringUtils.isNotEmpty(ruleBasis.getUsedBusId())) {
            dbRuleItemList = ruleItemService.queryRuleItemByBusId(ruleBasis.getUsedBusId());
        } else {
            AcrcFormRuleBasis activeRuleBasis = ruleBasisService.getOne(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                    .select(AcrcFormRuleBasis::getBusinessId)
                    .eq(AcrcFormRuleBasis::getSalesOrg, ruleBasis.getSalesOrg())
                    .eq(StringUtils.isNotEmpty(ruleBasis.getBu()), AcrcFormRuleBasis::getBu, ruleBasis.getBu())
                    .eq(AcrcFormRuleBasis::getCustomer, ruleBasis.getCustomer())
                    .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                    .last("limit 1"));
            if (activeRuleBasis != null && StringUtils.isNotEmpty(activeRuleBasis.getBusinessId())) {
                dbRuleItemList = ruleItemService.queryRuleItemByBusId(activeRuleBasis.getBusinessId());
            }
        }
        List<String> currentNormalizedRuleList = normalizeBalanceAccountRuleList(currentRuleItemList);
        List<String> dbNormalizedRuleList = normalizeBalanceAccountRuleList(dbRuleItemList);
        return currentNormalizedRuleList.equals(dbNormalizedRuleList) ? 0 : 1;
    }

    /**
     * 规则标准化：每个 balanceAccountRule 内部按字段排序后再比较，同时列表整体排序，消除顺序影响。
     */
    private List<String> normalizeBalanceAccountRuleList(List<AcrcFormRuleItem> ruleItemList) {
        if (CollUtil.isEmpty(ruleItemList)) {
            return Collections.emptyList();
        }
        return ruleItemList.stream()
                .map(AcrcFormRuleItem::getBalanceAccountRule)
                .filter(StringUtils::isNotBlank)
                .map(balanceAccountRule -> Arrays.stream(balanceAccountRule.split(AcrcConstant.BALANCE_RULE_DELIMITER))
                        .map(String::trim)
                        .filter(StringUtils::isNotBlank)
                        .distinct()
                        .sorted()
                        .collect(Collectors.joining(AcrcConstant.BALANCE_RULE_DELIMITER)))
                .filter(StringUtils::isNotBlank)
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * @param code 编码
     * @param text 描述
     * @return java.lang.String
     * @Description 拼接编码和描述
     * @Author xinpu
     * @Date 2024-09-20 8:43
     */
    private static String joinCodeAndText(String code, String text) {
        return String.join(AcrcRuleConstant.SPLIT_DELIMITER, code, text);
    }

    private static void checkImportSingleInvoiceMergeData(Map<String, String> singleInvoiceMergeMap, String msgTxt, String value, List<String> notInFieldList) {
        if (StringUtils.isNotEmpty(value)) {
            // 单张发票合并规则：允许多选：规则之间用,隔开
            String[] singleInvoiceMerges = value.split(AcrcRuleConstant.DELIMITER);
            for (String singleInvoiceMerge : singleInvoiceMerges) {
                if (!singleInvoiceMergeMap.containsKey(singleInvoiceMerge)) {
                    notInFieldList.add(msgTxt);
                    break;
                }
            }
        }
    }

    private static void checkImportBasisExtRequired(RuleBasisExcelDTO item, List<String> nullFieldList, List<String> errorFieldList) {
        // 对账信息来源=3非直连-网站，网址&账号必填
        if (AcrcRuleConstant.IMPORT_BALANCE_ACCOUNT_SOURCE_3.equals(item.getBalanceAccountSource())
                && StringUtils.isEmpty(item.getSiteAccount())) {
            nullFieldList.add("网址&账号");
        }
        // 对账信息来源=4非直连-邮件，邮箱必填
        if (AcrcRuleConstant.IMPORT_BALANCE_ACCOUNT_SOURCE_4.equals(item.getBalanceAccountSource())) {
            if (StringUtils.isEmpty(item.getEmail())) {
                nullFieldList.add("邮箱");
            }
//            else if (!Validator.isEmail(item.getEmail())) {
//                // 校验邮箱格式
//                errorFieldList.add("邮箱");
//            }
            else {
                String emailStr = item.getEmail();
                String[] array1 = emailStr.split(AcrcRuleConstant.SEMICOLON);
                for (int i = 0; i < array1.length; i++) {
                    String itemEmail = array1[i];
                    if (!Validator.isEmail(itemEmail)) {
                        errorFieldList.add("邮箱");
                        break;
                    }
                }
            }
        }
        // 对账信息来源=5非直连-其他，通讯工具必填
        if (AcrcRuleConstant.IMPORT_BALANCE_ACCOUNT_SOURCE_5.equals(item.getBalanceAccountSource())
                && StringUtils.isEmpty(item.getCommunicateTools())) {
            nullFieldList.add("通讯工具");
        }
        // 票折费用分摊要求
        if (AcrcRuleConstant.COMMON_YES.equals(item.getHaveBillDiscount()) && StringUtils.isEmpty(item.getBillDiscountShareTxt())) {
            nullFieldList.add("票折费用分摊要求");
        }

        //是否显示发票折扣
        if (AcrcRuleConstant.COMMON_YES.equals(item.getHaveBillDiscount()) && StringUtils.isEmpty(item.getDisplayDiscount())) {
            nullFieldList.add("是否显示发票折扣");
        }

        //是否存在账扣费用开红票
        if (AcrcRuleConstant.COMMON_YES.equals(item.getExistAccountDeduction()) && StringUtils.isEmpty(item.getExistCreditInvoice())) {
            nullFieldList.add("是否存在账扣费用开红票");
        }

        if(AcrcRuleConstant.COMMON_YES.equals(item.getExistCreditInvoice()) && StringUtils.isEmpty(item.getSellerApplyCreditInvoice())){
            nullFieldList.add("红票物料选择要求");
        }

        //校验时间格式
        String pushTime = item.getPustTime();
        if (StringUtils.isNotEmpty(pushTime) && !checkRuleTimeFormat(pushTime)) {
            errorFieldList.add("推送时间");
        }
        String billTime = item.getBillTime();
        if (StringUtils.isNotEmpty(billTime) && !checkRuleTimeFormat(billTime)) {
            errorFieldList.add("账单时间");
        }
        String invoiceTime = item.getSubmitInvoiceTimes();
        if (StringUtils.isNotEmpty(invoiceTime) && !checkRuleSubmitInvoiceTimes(invoiceTime)) {
            errorFieldList.add("交票时间");
        }
        // #6597 #7174 校验交票时间：只有对账类型=直挂直对，才可以选择按需
        // 导入时，对账类型格式要求：序号或者序号+文本
        String balanceAccountType = item.getBalanceAccountType();
        if (StringUtils.isNotEmpty(balanceAccountType)
                && StringUtils.isNotEmpty(invoiceTime)
                && StringUtils.equals(AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_STR_ONDEMAND, invoiceTime)
                && !balanceAccountType.startsWith(AcrcRuleConstant.ACRC_ACCOUNT_TYPE_ZGZD)) {
            errorFieldList.add("只有对账类型=直挂直对，才可以选择按需");
        }
    }

    /**
     * @MethodName: checkRuleTimeFormat
     * @Description: 校验时间格式
     * @Author: yangmingrui
     * @Date: 2025/7/1 21:04
     * @param: timeStr
     * @return: boolean
     */
    private static boolean checkRuleTimeFormat(String timeStr) {
        if (StringUtils.isEmpty(timeStr)) {
            return true;
        }
        if (AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_STR.equals(timeStr)) {
            return true;
        }

        String[] timeArray = timeStr.split(AcrcRuleConstant.SEMICOLON);
        for (String itemTimeStr : timeArray) {
            if (!itemTimeStr.contains(AcrcRuleConstant.SPECIAL_DELIMITER)) {
                return false;
            }

            String[] array1 = itemTimeStr.split(AcrcRuleConstant.SPECIAL_DELIMITER, 2);
            if (array1.length != 2) {
                return false;
            }

            String firstStr = array1[0];
            if (!isValidPrefix(firstStr)) {
                return false;
            }

            String secondStr = array1[1];
            if (!secondStr.startsWith(AcrcRuleConstant.PREFIX_CONNECTOR_HOUR)) {
                return false;
            }
        }
        return true;
    }

    /**
     * @MethodName: checkRuleSubmitInvoiceTimes
     * @Description: 校验时间格式
     * @Author: yangmingrui
     * @Date: 2025/7/1 21:04
     * @param: timeStr
     * @return: boolean
     */
    private static boolean checkRuleSubmitInvoiceTimes(String timeStr) {
        if (StringUtils.isEmpty(timeStr)) {
            return true;
        }
        if (StringUtils.equalsAny(timeStr,
                AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_STR,
                AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_STR_ONDEMAND)) {
            // 实时和按需时，不再继续校验
            return true;
        }

        String[] timeArray = timeStr.split(AcrcRuleConstant.SEMICOLON);

        for (String itemTimeStr : timeArray) {
            if (!isValidPrefix(itemTimeStr)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isValidPrefix(String str) {
        return str.startsWith(AcrcRuleConstant.PREFIX_CONNECTOR_DAY)
                || str.startsWith(AcrcRuleConstant.PREFIX_CONNECTOR_WEEK)
                || str.startsWith(AcrcRuleConstant.PREFIX_CONNECTOR_EVEN_WEEK);
    }

    /**
     * 校验导入对账基础数据的数量容差起止字段完整性。
     * <p>
     * 此方法仅进行内存对象属性校验，不涉及任何数据库操作。
     * 调用方 handleImportRuleData 已经标注 @Transactional，且采用“全量校验通过后再统一写入”的模式，
     * 本方法无需单独添加事务控制。
     * </p>
     *
     * @param item          对账规则 Excel 导入行数据
     * @param nullFieldList 空字段错误收集列表，校验失败时向其中添加错误描述
     */
    private static void checkImportBasisQuantityTolerance(RuleBasisExcelDTO item, List<String> nullFieldList, List<String> errorFieldList) {
        // 数量容差起止，必须同时有值或同时为空
        boolean hasL = item.getQuantityToleranceL() != null;
        boolean hasH = item.getQuantityToleranceH() != null;
        if (hasL != hasH) {
            nullFieldList.add(MessageFormat.format("{0}(数量容差起止必须同时维护)", hasL ? "数量容差止" : "数量容差起"));
        } else if (hasL) {
            // 绝对值不能超过1
            if (item.getQuantityToleranceL().abs().compareTo(BigDecimal.ONE) > 0) {
                errorFieldList.add("数量容差起的绝对值不能超过1");
            }
            if (item.getQuantityToleranceH().abs().compareTo(BigDecimal.ONE) > 0) {
                errorFieldList.add("数量容差止的绝对值不能超过1");
            }
            if (errorFieldList.stream().noneMatch(m -> m.contains("数量容差"))) {
                if (item.getQuantityToleranceL().compareTo(item.getQuantityToleranceH()) > 0) {
                    errorFieldList.add("数量容差起不能大于数量容差止");
                }
            }
        }
    }

    private static void checkImportBasisTicketData(RuleBasisExcelDTO item,
                                                   Map<String, String> ticketToleranceTypeMap,
                                                   Map<String, String> ticketToleranceConditionMap,
                                                   List<String> nullFieldList,
                                                   List<String> notInFieldList) {
        // 收票容差4个字段，要么都有值，要么都无值
        if (item.getTicketToleranceL() != null
                || item.getTicketToleranceH() != null
                || StringUtils.isNotEmpty(item.getTicketToleranceType())
                || StringUtils.isNotEmpty(item.getTicketToleranceCondition())) {
            // 任一不为空，其他3个都必须有值
            if (item.getTicketToleranceL() == null) {
                nullFieldList.add("收票容差金额起");
            }
            if (item.getTicketToleranceH() == null) {
                nullFieldList.add("收票容差金额止");
            }
            if (StringUtils.isEmpty(item.getTicketToleranceType())) {
                nullFieldList.add("收票容差类型");
            } else if (!ticketToleranceTypeMap.containsKey(item.getTicketToleranceType())) {
                notInFieldList.add("收票容差类型");
            }
            if (StringUtils.isEmpty(item.getTicketToleranceCondition())) {
                nullFieldList.add("收票容差维度");
            } else if (!ticketToleranceConditionMap.containsKey(item.getTicketToleranceCondition())) {
                notInFieldList.add("收票容差维度");
            }
        }
    }

    private static void handleImportBasisRuleItem(RuleBasisExcelDTO item, Map<String, String> ruleImportMap, List<String> notInFieldList) {
        // 对账规则允许多选，以英文,分割
        if (StringUtils.isNotEmpty(item.getRuleItem())) {
            String[] ruleItems = item.getRuleItem().split(AcrcRuleConstant.DELIMITER);
            boolean allRulesExist = true;
            List<String> convertedRules = new ArrayList<>();
            for (String rule : ruleItems) {
                if (ruleImportMap.containsKey(rule)) {
                    convertedRules.add(ruleImportMap.get(rule));
                } else {
                    allRulesExist = false;
                    // 如果找到一个不存在的规则，则直接跳出循环
                    break;
                }
            }

            if (allRulesExist) {
                // 所有规则都存在，进行转换
                item.setRuleItem(String.join(AcrcRuleConstant.DELIMITER, convertedRules));
            } else {
                // 存在至少一个规则不在ruleImportMap中
                notInFieldList.add("对账规则");
            }
        }
    }

    private static void checkImportValid(Map<String, ?> checkMap, String fieldDesc, String fieldValue, List<String> notInFieldList) {
        if (StringUtils.isNotEmpty(fieldValue) && !checkMap.containsKey(fieldValue)) {
            notInFieldList.add(fieldDesc);
        }
    }

    private static void checkSingleImportRequestStrField(boolean isCheck, String fieldDesc, String fieldValue, List<String> nullFieldList) {
        if (isCheck && StringUtils.isEmpty(fieldValue)) {
            nullFieldList.add(fieldDesc);
        }
    }

    private static void checkImportRequestStrField(Map<String, String> checkRequestFieldMap, List<String> nullFieldList) {
        checkRequestFieldMap.forEach((key, value) -> {
            if (StringUtils.isEmpty(value)) {
                nullFieldList.add(key);
            }
        });
    }

    /**
     * @MethodName: checkBillTimeNumMatch
     * @Description: 判断账单时间和结算区间数量是否一致
     * @Author: yangmingrui
     * @Date: 2025/4/22 14:43
     * @param: item
     * @param: numUnmtchList
     */
    private static void checkBillTimeNumMatch(RuleBasisExcelDTO item, List<String> numUnMtchFormat) {
        String billTime = item.getBillTime();
        String settlementPeriod = item.getSettlementPeriod();
        int billTimeSize = 0;
        int periodSize = 0;
        if (StringUtils.isNotEmpty(billTime)) {
            if (billTime.contains(AcrcRuleConstant.SEMICOLON)) {
                if (billTime.contains(AcrcRuleConstant.PREFIX_CONNECTOR_EVEN_WEEK)) {
                    String[] billArray = billTime.split(AcrcRuleConstant.PREFIX_CONNECTOR_EVEN_WEEK);
                    billTimeSize = billArray.length - 1;
                } else if (billTime.contains(AcrcRuleConstant.PREFIX_CONNECTOR_DAY)) {
                    String[] billArray = billTime.split(AcrcRuleConstant.PREFIX_CONNECTOR_DAY);
                    billTimeSize = billArray.length - 1;
                } else if (billTime.contains(AcrcRuleConstant.PREFIX_CONNECTOR_WEEK)) {
                    String[] billArray = billTime.split(AcrcRuleConstant.PREFIX_CONNECTOR_WEEK);
                    billTimeSize = billArray.length - 1;
                }
            } else {
                String[] split2 = billTime.split(AcrcRuleConstant.SPECIAL_DELIMITER);
                if (split2.length < 2) {
                    log.error(billTime + MessageUtil.getMessage(AcrcRuleConstant.INCORRECT_FORMAT));
                }
                String dayStr = split2[0];
                if (dayStr.contains(AcrcRuleConstant.SPECIAL_COLON)) {
                    String itemData = dayStr.substring(dayStr.indexOf(AcrcRuleConstant.SPECIAL_COLON) + 1,
                            StringUtils.length(dayStr));
                    if (StringUtils.isNotEmpty(itemData)) {
                        if (itemData.contains(AcrcRuleConstant.DELIMITER)) {
                            billTimeSize = itemData.split(AcrcRuleConstant.DELIMITER).length;
                        } else {
                            billTimeSize = 1;
                        }
                    }
                }
            }
        }
        if (StringUtils.isNotEmpty(settlementPeriod)) {
            if (settlementPeriod.contains(AcrcRuleConstant.SEMICOLON)) {
                periodSize = settlementPeriod.split(AcrcRuleConstant.SEMICOLON).length;
            } else {
                periodSize = 1;
            }
        }

        if (billTimeSize != periodSize) {
            numUnMtchFormat.add("账单时间和结算数据区间");
        }
    }

    /**
     * @param basisList      对账数据
     * @param checkData      校验数据
     * @param basisStartRow  对账数据开始行
     * @param startRow       开始行数
     * @param checkDataDesc  校验数据描述
     * @param basisErrorList 对账数据错误清单
     * @param errorList      错误清单
     * @Description 检查缺失规则key
     * @Author xinpu
     * @Date 2024-07-29 11:09
     */
    private static void checkMissRuleKey(List<RuleBasisExcelDTO> basisList,
                                         List<?> checkData,
                                         int basisStartRow,
                                         int startRow,
                                         String checkDataDesc,
                                         List<String> basisErrorList,
                                         List<String> errorList) {
        List<String> errorRowList = new ArrayList<>();
        List<String> baseKeyList = basisList.stream()
                .map(item -> String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getSalesOrg(), item.getBu(), item.getCustomer()))
                .distinct()
                .toList();
        List<String> checkKeyList = checkData.stream()
                .map(item -> String.join(AcrcConstant.BALANCE_RULE_DELIMITER,
                        BeanUtil.getProperty(item, AcrcRuleConstant.RULE_KEY_FIELD_SALES_ORG),
                        BeanUtil.getProperty(item, AcrcRuleConstant.RULE_KEY_FIELD_BU),
                        BeanUtil.getProperty(item, AcrcRuleConstant.RULE_KEY_FIELD_CUSTOMER)))
                .distinct()
                .toList();
        // 校验对账数据有，其他页签无
        for (int i = 0; i < basisList.size(); i++) {
            RuleBasisExcelDTO item = basisList.get(i);
            String tempKey = String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getSalesOrg(), item.getBu(), item.getCustomer());
            if (!checkKeyList.contains(tempKey)) {
                errorRowList.add(String.valueOf(basisStartRow + i + 1));
            }
        }
        if (CollUtil.isNotEmpty(errorRowList)) {
            basisErrorList.add(MessageFormat.format("第{0}行{1}缺失", String.join(AcrcRuleConstant.CAESURA_CN, errorRowList), checkDataDesc));
        }

        // 校验其他页签有，对账数据无
        errorRowList.clear();
        for (int i = 0; i < checkData.size(); i++) {
            Object item = checkData.get(i);
            String tempKey = String.join(AcrcConstant.BALANCE_RULE_DELIMITER,
                    BeanUtil.getProperty(item, AcrcRuleConstant.RULE_KEY_FIELD_SALES_ORG),
                    BeanUtil.getProperty(item, AcrcRuleConstant.RULE_KEY_FIELD_BU),
                    BeanUtil.getProperty(item, AcrcRuleConstant.RULE_KEY_FIELD_CUSTOMER));
            if (!baseKeyList.contains(tempKey)) {
                errorRowList.add(String.valueOf(startRow + i + 1));
            }
        }
        if (CollUtil.isNotEmpty(errorRowList)) {
            errorList.add(MessageFormat.format("第{0}行对账信息缺失", String.join(AcrcRuleConstant.CAESURA_CN, errorRowList)));
        }
    }

    /**
     * @param checkData 校验数据
     * @param dataType  数据类型
     * @param startRow  开始行数
     * @param errorList 错误清单
     * @Description 检查规则key是否重复，规则默认：销售组织+事业部+客户编码
     * @Author xinpu
     * @Date 2024-07-29 11:10
     */
    private static void checkRepeat(List<?> checkData, String dataType, int startRow, List<String> errorList) {
        Map<String, List<String>> checkKeyMap = new HashMap<>();
        for (int i = 0; i < checkData.size(); i++) {
            Object item = checkData.get(i);

            String tempKey = String.join(AcrcConstant.BALANCE_RULE_DELIMITER,
                    BeanUtil.getProperty(item, AcrcRuleConstant.RULE_KEY_FIELD_SALES_ORG),
                    BeanUtil.getProperty(item, AcrcRuleConstant.RULE_KEY_FIELD_BU),
                    BeanUtil.getProperty(item, AcrcRuleConstant.RULE_KEY_FIELD_CUSTOMER));
            if (AcrcRuleConstant.RPT_DATA_TYPE_CA.equals(dataType)) {
                // 清账规则去重的校验key由销售组织+事业部+客户编码，修改为：销售组织+事业部+客户+信贷范围。#138-20241226
                tempKey = String.join(AcrcConstant.BALANCE_RULE_DELIMITER,
                        BeanUtil.getProperty(item, AcrcRuleConstant.RULE_KEY_FIELD_SALES_ORG),
                        BeanUtil.getProperty(item, AcrcRuleConstant.RULE_KEY_FIELD_BU),
                        BeanUtil.getProperty(item, AcrcRuleConstant.RULE_KEY_FIELD_CUSTOMER),
                        BeanUtil.getProperty(item, AcrcRuleConstant.RULE_KEY_FIELD_KKBER));
            }
            List<String> rows = checkKeyMap.get(tempKey);
            if (CollUtil.isEmpty(rows)) {
                rows = new ArrayList<>();
                checkKeyMap.put(tempKey, rows);
            }
            rows.add(String.valueOf(startRow + i));
        }
        checkKeyMap.forEach((key, rows) -> {
            if (rows.size() > 1) {
                String baseRow = rows.getFirst();
                rows.removeFirst();
                errorList.add(MessageFormat.format("第{0}行和第{1}行存在重复值", String.join(AcrcRuleConstant.CAESURA_CN, rows), baseRow));
            }
        });
    }

    /**
     * @param ruleCaList    参考的清账数据
     * @param upCaData      待更新清账数据
     * @param newBusinessId 新业务单号
     * @param userId        当前用户ID
     * @Description 处理参考创建的清账数据
     * @Author xinpu
     * @Date 2024-07-09 16:59
     */
    private static void handleReferenceCaList
    (List<AcrcFormRuleCa> ruleCaList, List<RuleAvCreditDto> upCaData, String newBusinessId, String userId) {
        Map<Long, RuleAvCreditDto> idMap = new HashMap<>();
        boolean updateCa = CollUtil.isNotEmpty(upCaData);
        if (updateCa) {
            idMap = upCaData.stream()
                    .collect(Collectors.toMap(RuleAvCreditDto::getId, obj -> obj));
        }
        for (AcrcFormRuleCa item : ruleCaList) {
            item.setBusinessId(newBusinessId);
            item.setCreateBy(userId);
            item.setUpdateBy(userId);
            item.setCreateTime(null);
            item.setUpdateTime(null);
            if (updateCa) {
                RuleAvCreditDto tempItem = idMap.get(item.getId());
                if (tempItem != null) {
                    item.setAvCredit(tempItem.getAvCredit());
                    item.setCam(tempItem.getCam());
                    item.setInforSources(tempItem.getInforSources());
                }
            }
            // 清空ID
            item.setId(null);
        }
    }

    @Slave
    @Override
    public List<AcrcRuleForm> queryAcrcRule(int searchType) {
        //按日期，小时返回当前需要对账客户的业务单号
        List<String> ruleTimeByDayBusIdList = ruleTimeService.queryAcrcRuleByDay(searchType);

        //按周，小时返回当前需要对账客户的业务单号
        List<String> ruleTimeByWeekBusIdList = ruleTimeService.queryAcrcRuleByWeek(searchType);

        //排除重复的业务单号
        List<String> tempBusIdList = new ArrayList<>();
        tempBusIdList.addAll(ruleTimeByDayBusIdList);
        tempBusIdList.addAll(ruleTimeByWeekBusIdList);
        //如果未查询到符合条件的业务单号，则返回空集合
        List<String> busIdList = tempBusIdList.stream().distinct().toList();
        if (CollUtil.isEmpty(busIdList)) {
            return ListUtil.empty();
        }
        //查询对账基础数据信息
        return getAcrcRuleForms(busIdList);
    }

    @Slave
    @Override
    public List<AcrcRuleForm> queryAcrcRuleBySearcheType(int searchType) {
        //按日期，小时返回当前需要对账客户的业务单号
        List<String> ruleTimeByDayBusIdList = ruleTimeService.queryAcrcRuleOfDayBySearchType(searchType);

        //按周，小时返回当前需要对账客户的业务单号
        List<String> ruleTimeByWeekBusIdList = ruleTimeService.queryAcrcRuleOfWeekBySearchType(searchType);

        //按双周，小时返回当前需要对账客户的业务单号
        List<String> ruleTimeByEvenWeekBusIdList = ruleTimeService.queryAcrcRuleOfEvenWeek(searchType);

        //排除重复的业务单号
        List<String> tempBusIdList = new ArrayList<>();
        CollUtil.addAll(tempBusIdList, ruleTimeByDayBusIdList);
        CollUtil.addAll(tempBusIdList, ruleTimeByWeekBusIdList);
        CollUtil.addAll(tempBusIdList, ruleTimeByEvenWeekBusIdList);
        //如果未查询到符合条件的业务单号，则返回空集合
        List<String> busIdList = tempBusIdList.stream().distinct().toList();
        if (CollUtil.isEmpty(busIdList)) {
            return ListUtil.empty();
        }
        return getAcrcRuleForms(busIdList);
    }

    @Slave
    @Override
    public List<AcrcRuleForm> queryAcrcRuleByTimeCategory(int timeCategory, boolean byHour) {
        //按日期，小时返回当前需要对账客户的业务单号
        List<String> ruleTimeByDayBusIdList = ruleTimeService.queryAcrcRuleOfDayBySearchType(timeCategory, byHour);

        //按周，小时返回当前需要对账客户的业务单号
        List<String> ruleTimeByWeekBusIdList = ruleTimeService.queryAcrcRuleOfWeekBySearchType(timeCategory, byHour);

        //按双周，小时返回当前需要对账客户的业务单号
        List<String> ruleTimeByEvenWeekBusIdList = ruleTimeService.queryAcrcRuleOfEvenWeek(timeCategory, byHour);

        //排除重复的业务单号
        List<String> tempBusIdList = new ArrayList<>();
        CollUtil.addAll(tempBusIdList, ruleTimeByDayBusIdList);
        CollUtil.addAll(tempBusIdList, ruleTimeByWeekBusIdList);
        CollUtil.addAll(tempBusIdList, ruleTimeByEvenWeekBusIdList);
        //如果未查询到符合条件的业务单号，则返回空集合
        List<String> busIdList = tempBusIdList.stream().distinct().toList();
        if (CollUtil.isEmpty(busIdList)) {
            return ListUtil.empty();
        }
        return getAcrcRuleForms(busIdList);
    }

    @Override
    public List<AcrcRuleForm> queryAcrcRuleByGrpDesc(String grpDesc) {
        List<AcrcFormRuleBasis> list = ruleBasisService.list(
                new LambdaQueryWrapper<AcrcFormRuleBasis>()
                        .eq(AcrcFormRuleBasis::getGrpDesc, grpDesc)
                        .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A));
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        return getAcrcRuleForms(list.stream().map(AcrcFormRuleBasis::getBusinessId).toList());
    }

    @Override
    public List<AcrcRuleForm> queryAcrcRuleByForNofifyAcct(int searchType) {
        //按日期，小时返回当前需要对账客户的业务单号
        List<AcrcFormRuleTime> ruleTimeByDayList = ruleTimeService.queryAcrcRuleOfFirstDayDetail(searchType);
        List<String> ruleTimeByDayBusIdList = new ArrayList<>();
        if (CollUtil.isNotEmpty(ruleTimeByDayList)) {
            ruleTimeByDayBusIdList = ruleTimeByDayList.stream().map(AcrcFormRuleTime::getBusinessId).distinct().toList();
        }

        //按周，小时返回当前需要对账客户的业务单号
        List<AcrcFormRuleTime> ruleTimeByWeekList = ruleTimeService.queryAcrcRuleOfWeekDetail(searchType);
        List<String> ruleTimeByWeekBusIdList = new ArrayList<>();
        if (CollUtil.isNotEmpty(ruleTimeByWeekList)) {
            ruleTimeByWeekBusIdList = ruleTimeByWeekList.stream().map(AcrcFormRuleTime::getBusinessId).distinct().toList();
        }

        //按双周，小时返回当前需要对账客户的业务单号
        List<AcrcFormRuleTime> ruleTimeByEvenWeekList = ruleTimeService.queryAcrcRuleOfEvenWeekDetail(searchType);
        List<String> ruleTimeByEvenWeekBusIdList = new ArrayList<>();
        if (CollUtil.isNotEmpty(ruleTimeByEvenWeekList)) {
            ruleTimeByEvenWeekBusIdList = ruleTimeByEvenWeekList.stream().map(AcrcFormRuleTime::getBusinessId).distinct().toList();
        }

        List<AcrcFormRuleTime> tempRuleTimeList = new ArrayList<>();
        CollUtil.addAll(tempRuleTimeList, ruleTimeByDayList);
        CollUtil.addAll(tempRuleTimeList, ruleTimeByWeekList);
        CollUtil.addAll(tempRuleTimeList, ruleTimeByEvenWeekList);
        //将tempRuleTimeList按businessId进行分组
        Map<String, List<AcrcFormRuleTime>> ruleTimeMap = tempRuleTimeList.stream()
                .collect(Collectors.groupingBy(AcrcFormRuleTime::getBusinessId));

        //排除重复的业务单号
        List<String> tempBusIdList = new ArrayList<>();
        CollUtil.addAll(tempBusIdList, ruleTimeByDayBusIdList);
        CollUtil.addAll(tempBusIdList, ruleTimeByWeekBusIdList);
        CollUtil.addAll(tempBusIdList, ruleTimeByEvenWeekBusIdList);
        //如果未查询到符合条件的业务单号，则返回空集合
        List<String> busIdList = tempBusIdList.stream().distinct().toList();
        if (CollUtil.isEmpty(busIdList)) {
            return ListUtil.empty();
        }
        //重新赋值账单时间
        List<AcrcRuleForm> ruleFormList = getAcrcRuleForms(busIdList);
        if (CollUtil.isNotEmpty(ruleFormList)) {
            ruleFormList.forEach(item -> {
                item.setBillTimes(ruleTimeMap.get(item.getBusinessId()));
            });
        }
        return ruleFormList;
    }

    @NotNull
    private List<AcrcRuleForm> getAcrcRuleForms(List<String> busIdList) {

        //查询对账基础数据信息
        List<AcrcFormRuleBasis> ruleBasisList = ruleBasisService.list(
                new LambdaQueryWrapper<AcrcFormRuleBasis>()
                        .in(AcrcFormRuleBasis::getBusinessId, busIdList)
                        .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A));
        if (CollUtil.isEmpty(ruleBasisList)) {
            return ListUtil.empty();
        }
        List<AcrcRuleForm> ruleFormList = new ArrayList<>();
        //查询对账规则信息&&对账规则数据按业务单号分组
        Map<String, List<AcrcFormRuleItem>> ruleItemMap = ruleItemService.list(
                        new LambdaQueryWrapper<AcrcFormRuleItem>()
                                .in(AcrcFormRuleItem::getBusinessId, busIdList))
                .stream().collect(Collectors.groupingBy(AcrcFormRuleItem::getBusinessId));

        Map<String, List<AcrcFormRuleTime>> ruleTimeMap = ruleTimeService.list(
                        new LambdaQueryWrapper<AcrcFormRuleTime>()
                                .in(AcrcFormRuleTime::getBusinessId, busIdList)
                                .eq(AcrcFormRuleTime::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A))
                .stream().collect(Collectors.groupingBy(AcrcFormRuleTime::getBusinessId));

        boolean ruleItemMapEmptyFlag = CollUtil.isNotEmpty(ruleItemMap);
        boolean ruleTimeEmptyFlag = CollUtil.isNotEmpty(ruleTimeMap);

        Map<String, String> invoiceTypeMap = acrcMdmService.loadDictDataMap(DictConstant.ACRC_YES_NO);
        List<Long> billDiscountShareList = new ArrayList<>();
        ruleBasisList.forEach(baseItem -> {
            List<AcrcFormRuleTime> billTimeList = new ArrayList<>();
            List<AcrcFormRuleTime> pushTimeList = new ArrayList<>();
            String businessId = baseItem.getBusinessId();
            if (ruleTimeEmptyFlag && ruleTimeMap.containsKey(businessId)) {
                List<AcrcFormRuleTime> acrcFormRuleTimes = ruleTimeMap.get(businessId);
                acrcFormRuleTimes.forEach(item -> {
                    Integer category = item.getCategory();
                    if (AcrcRuleConstant.ACRC_RULE_BILL_TIME == category) {
                        billTimeList.add(item);
                    } else {
                        pushTimeList.add(item);
                    }
                });
            }
            AcrcRuleForm ruleForm = new AcrcRuleForm();
            BeanUtils.copyBeanProp(ruleForm, baseItem);
            // 票折费用 TASK 143074 20241216
            // 票折费用分摊要求名称
            Long billDiscountShare = ruleForm.getBillDiscountShare();
            if (billDiscountShare != null) {
                billDiscountShareList.add(billDiscountShare);
            }
            // 是否有票折费用描述，1为是，0为否
            Integer haveBillDiscount = ruleForm.getHaveBillDiscount();
            if (haveBillDiscount != null) {
                ruleForm.setHaveBillDiscountTxt(invoiceTypeMap.get(haveBillDiscount.toString()));
            }
            //账单
            ruleForm.setBillTimes(billTimeList);

            ruleForm.setPushTimes(pushTimeList);

            if (ruleItemMapEmptyFlag && ruleItemMap.containsKey(businessId)) {
                ruleForm.setRuleItemList(ruleItemMap.get(businessId));
            }

            //邮箱处理
            String email = ruleForm.getEmail();
            if (StringUtils.isNotEmpty(email)) {
                List<String> emailList = Arrays.asList(email.split(AcrcRuleConstant.SEMICOLON));
                ruleForm.setEmailList(emailList);
            }

            ruleFormList.add(ruleForm);
        });
        if (CollUtil.isNotEmpty(billDiscountShareList)) {
            List<CfgBillDiscountMrtlShareHead> cfgBillDiscountMrtlShareHeads = cfgBillDiscountMrtlShareHeadService.listByIds(billDiscountShareList);
            if (CollUtil.isNotEmpty(cfgBillDiscountMrtlShareHeads)) {
                Map<Long, String> tempMap = cfgBillDiscountMrtlShareHeads.stream()
                        .collect(Collectors.toMap(CfgBillDiscountMrtlShareHead::getId, CfgBillDiscountMrtlShareHead::getCfgName, (key1, key2) -> key1));
                ruleFormList.forEach(ruleForm -> {
                    Long billDiscountShare = ruleForm.getBillDiscountShare();
                    if (billDiscountShare != null) {
                        ruleForm.setBillDiscountShareTxt(tempMap.get(ruleForm.getBillDiscountShare()));
                    }
                });
            }
        }
        return ruleFormList;
    }

    @Slave
    @Override
    public AcrcRuleForm queryRuleFormById(String businessId) {
        AcrcRuleForm ruleForm = new AcrcRuleForm();
        ruleForm.setBusinessId(businessId);
        //获取智能对账系统配置基础数据信息
        List<AcrcFormRuleBasis> list = ruleBasisService.list(new LambdaQueryWrapper<AcrcFormRuleBasis>().eq(AcrcFormRuleBasis::getBusinessId, businessId));

        if (CollUtil.isEmpty(list)) {
            return ruleForm;
        }
        Map<String, String> yesOrNoMap = acrcMdmService.loadDictDataMap(DictConstant.ACRC_YES_NO);
        AcrcFormRuleBasis ruleBasis = list.getFirst();
        BeanUtils.copyBeanProp(ruleForm, ruleBasis);
//        ruleForm.setInvoiceRemarkTxt(ruleBasis.getInvoiceRemark());
        // 票折费用 TASK 143074 20241216
        // 票折费用分摊要求名称
        Long billDiscountShare = ruleForm.getBillDiscountShare();
        if (billDiscountShare != null) {
            List<CfgBillDiscountMrtlShareHead> cfgBillDiscountMrtlShareHeads = cfgBillDiscountMrtlShareHeadService.listByIds(List.of(billDiscountShare));
            if (CollUtil.isNotEmpty(cfgBillDiscountMrtlShareHeads)) {
                ruleForm.setBillDiscountShareTxt(cfgBillDiscountMrtlShareHeads.getFirst().getCfgName());
            }
        }
        // 是否有票折费用描述，1为是，0为否
        Integer haveBillDiscount = ruleForm.getHaveBillDiscount();
        if (haveBillDiscount != null) {
            ruleForm.setHaveBillDiscountTxt(yesOrNoMap.get(haveBillDiscount.toString()));
        }

        Integer displayDiscount = ruleForm.getDisplayDiscount();
        if (null != displayDiscount) {
            ruleForm.setDisplayDiscountTxt(yesOrNoMap.get(displayDiscount.toString()));
        }

        //对账信息是否至共享
        Integer acctInfoToShare = ruleForm.getAcctInfoShare();
        if (null != acctInfoToShare) {
            ruleForm.setAcctInfoShareTxt(yesOrNoMap.get(acctInfoToShare.toString()));
        }

        //红字发票物料选择方案
        Long creditInvoiceMrtlRequest = ruleForm.getCreditInvoiceMrtlRequest();
        if(creditInvoiceMrtlRequest != null){
            CfgCreditInvoiceMrtlAllocation creditInvoiceMrtlAllocation = cfgCreditInvoiceMrtlAllocationService
                    .getById(creditInvoiceMrtlRequest);
            if(ObjectUtil.isNotEmpty(creditInvoiceMrtlAllocation)){
                ruleForm.setCreditInvoiceMrtlRequestTxt(creditInvoiceMrtlAllocation.getCfgName());
            }
        }

        Integer existAccountDeduction = ruleForm.getExistAccountDeduction();
        if (null != existAccountDeduction) {
            ruleForm.setExistAccountDeductionTxt(yesOrNoMap.get(existAccountDeduction.toString()));
        }

        //按id查询时，默认置空
        ruleForm.setUsedBusId("");
        String createBy = ruleBasis.getCreateBy();
        SysUser sysUser = acrcMdmService.querySysUser(createBy);
        if (ObjectUtil.isNotEmpty(sysUser)) {
            ruleForm.setCreateByTxt(sysUser.getUserFullName());
        }
        String updateBy = ruleBasis.getUpdateBy();
        sysUser = acrcMdmService.querySysUser(updateBy);
        if (ObjectUtil.isNotEmpty(sysUser)) {
            ruleForm.setUpdateByTxt(sysUser.getUserFullName());
        }
        //查询字段码描述
        Map<String, String> invoiceTypeMap = acrcMdmService.loadDictDataMap(DictConstant.INVOICE_TYPE);
        if (invoiceTypeMap.containsKey(ruleBasis.getInvoiceType())) {
            ruleForm.setInvoiceTypeDesc(invoiceTypeMap.get(ruleBasis.getInvoiceType()));
        }
        //获取联系人信息
        List<AcrcFormRuleContacts> ruleContacts = ruleContactsService.queryRuleContactsByBusId(businessId);
        List<AcrcFormRuleContacts> salesMan = new ArrayList<>();
        List<AcrcFormRuleContacts> customContactors = new ArrayList<>();
        ruleContacts.forEach(item -> {
            if (AcrcRuleConstant.RULE_CONTACTS_TYPE_SALESMAN == item.getContactsType()) {
                salesMan.add(item);
            } else {
                customContactors.add(item);
            }
        });
        //业务员
        ruleForm.setSalesMan(salesMan);
        //企业联系人
        ruleForm.setCustomContactors(customContactors);
        //获取对账规则信息
        List<AcrcFormRuleItem> ruleItemList = ruleItemService.queryRuleItemByBusId(businessId);
        ruleForm.setRuleItemList(ruleItemList);
        //获取账单时间，推送时间，增加交票时间信息
        searchRuleTimeData(businessId, ruleForm, false);
        //获取清账信息
        List<AcrcFormRuleCa> ruleCaList = ruleCaService.queryRuleCaByBusId(businessId);
        ruleForm.setRuleCaList(ruleCaList);
        // 业务类型=修改，取公共表头的备注
        if (AcrcRuleConstant.BUS_TYPE_MODIFY.equals(ruleBasis.getBusinessType())) {
            CommCcpHead head = headService.searchHeadByBusinessId(businessId);
            if (head != null) {
                ruleForm.setCanRemark(head.getRemarks());
            }
        }

        //新加订单渠道字段 2025-2-20 17:15:48-ymr
        String orderChannel = ruleBasis.getOrderChannel();
        ruleForm.setOrderChannel(orderChannel);
        ruleForm.setOrderChannelTxt(AcrcRuleUtil.queryOrderChannelDesc(orderChannel));

        //邮箱处理
        String email = ruleBasis.getEmail();
        if (StringUtils.isNotEmpty(email)) {
            List<String> emailList = Arrays.asList(email.split(AcrcRuleConstant.SEMICOLON));
            ruleForm.setEmailList(emailList);
        }
        return ruleForm;
    }

    @Override
    public String getUnifiedRuleEmbeddedUrl(String procType, String mode, AcrcRuleForm ruleForm) {
        if (StringUtils.isEmpty(unifiedRuleEmbedHost)) {
            throw new ServiceException("统一配置嵌入页host未配置，请先配置acrc.unified-rule.embed.host");
        }
        if (!"create".equals(mode) && !"edit".equals(mode) && !"detail".equals(mode)) {
            throw new ServiceException("mode仅支持create/edit/detail");
        }

        if (ObjectUtil.isEmpty(ruleForm)){
            throw new ServiceException("请求数据不能为空");
        }

//        CommCcpHead head = null;
//        String businessId = ruleForm.getBusinessId();
//        if (StringUtils.isNotEmpty(businessId)) {
//            head = headService.searchHeadByBusinessId(businessId);
//            if (ObjectUtil.isEmpty(head) || ObjectUtil.isEmpty(ruleForm.getPytRuleId())) {
//                throw new ServiceException("未查询到业务单据，无法生成统一配置嵌入页URL");
//            }
//        } else if (!"create".equals(mode)) {
//            throw new ServiceException("未传入业务单号时仅支持create模式");
//        }

        InvoiceTokenReq tokenReq = new InvoiceTokenReq();
        tokenReq.setAppId(invoiceTokenAppId);
        tokenReq.setAppSecret(invoiceTokenAppSecret);
        tokenReq.setTenantCode(invoiceTokenTenantCode);
        SysUser sysUser = acrcMdmService.queryCurrentUser();
        if (ObjectUtil.isNotEmpty(sysUser)) {
            tokenReq.setUserLoginName(sysUser.getEmail());
        }
//        tokenReq.setUserLoginName("zhangyinbo@wilmartest.com");
        InvoiceTokenRes tokenRes = invoicePlateFormService.getInvoiceToken(tokenReq);

        StringBuilder urlBuilder = new StringBuilder(unifiedRuleEmbedHost);
        appendQueryParam(urlBuilder, "m_code", "unified-rule");
        appendQueryParam(urlBuilder, "sso", "1");
        appendQueryParam(urlBuilder, "scene", "embedded");
        appendQueryParam(urlBuilder, "mode", mode);
        appendQueryParam(urlBuilder, "token", ObjectUtil.isNotEmpty(tokenRes) ? tokenRes.getAccessToken() : null);
        appendQueryParam(urlBuilder, "parentOrigin", unifiedRuleParentOrigin);

        // edit/detail模式必须传ruleId；优先使用规则主键ID，若不存在则降级使用businessId
        if ("edit".equals(mode) || "detail".equals(mode)) {
            appendQueryParam(urlBuilder, "ruleId",
                    ObjectUtil.isNotEmpty(ruleForm.getPytRuleId()) ? ruleForm.getPytRuleId() : "");
        }

        String vkorg = ruleForm.getSalesOrg();
        String bu = ruleForm.getBu();
        String bukrs = ruleForm.getBukrs();
        MdmSapBukrs bukrsInfo = acrcMdmService.queryBukrsInfo(bukrs);
        String cust = ruleForm.getCustomer();
        String custTxt = ruleForm.getCustomerTxt();
        MdmCustomerBasic custInfo = acrcMdmService.queryCustomerBasicInfo(cust);


        appendQueryParam(urlBuilder, "businessBillType", "AR");
        //销售组织代码&事业部代码&客户名称
        appendQueryParam(urlBuilder, "configName", String.join(AcrcConstant.STR_CONNECTOR,vkorg, bu, custTxt));

        //业务类型，开票方式
        Map<String, String> invoiceMethodMap = acrcMdmService.loadDictDataMap(DictConstant.INVOICE_METHOD);
        String invoiceMethod = ruleForm.getInvoiceMethod();
        String invoiceMethodTxt = invoiceMethodMap.get(invoiceMethod);
        appendQueryParam(urlBuilder, "salesbillType", invoiceMethodTxt);

        // TODO 依据“销项统一规则单点登录参数”确认sellerType/sellerValue/sellerTaxNo映射关系
        appendQueryParam(urlBuilder, "sellerType", "company");
        appendQueryParam(urlBuilder, "sellerValue", null != bukrsInfo ? bukrsInfo.getStceg() : null);
//        appendQueryParam(urlBuilder, "sellerTaxNo", null != bukrsInfo ? bukrsInfo.getStceg() : null);

        // 先使用业务单中可直接获取的字段，其余参数待业务确认后补齐
        appendQueryParam(urlBuilder, "orgCode", ruleForm.getSalesOrg());
        // TODO purchaserType取值需业务确认（company/group）
        appendQueryParam(urlBuilder, "purchaserType", "company");
        appendQueryParam(urlBuilder, "purchaserValue", null != custInfo ? custInfo.getStceg() : null);
//        appendQueryParam(urlBuilder, "purchaserName", ruleForm.getCustomerTxt());
        // TODO purchaserTaxNo字段来源需业务确认
//        appendQueryParam(urlBuilder, "purchaserTaxNo", null != custInfo ? custInfo.getStceg() : null);

        //ext3---销售组织代码
        appendQueryParam(urlBuilder, "ext3", vkorg);
        //ext10---事业部代码
        appendQueryParam(urlBuilder, "ext10", bu);

        // TODO ext1~ext25扩展字段待业务确认映射关系
        String url = urlBuilder.toString();
        log.info("生成的统一配置嵌入页URL：{}", url);
        return url;
    }

    /**
     * @param businessId 业务单号
     * @param ruleForm   返回前端的封装数据类
     * @param clearId    是否清除id
     * @Description 根据业务单号查询规则时间数据
     * @Author xinpu
     * @Date 2024-10-31 13:11
     */
    private void searchRuleTimeData(String businessId, AcrcRuleForm ruleForm, boolean clearId) {
        // 账单时间
        List<AcrcFormRuleTime> billTimeList = new ArrayList<>();
        // 推送时间
        List<AcrcFormRuleTime> pushTimeList = new ArrayList<>();
        // 增加交票时间 USER STORY 137645 TASK 138420
        List<AcrcFormRuleTime> submitInvoiceTimeList = new ArrayList<>();
        List<AcrcFormRuleTime> ruleTimeList = ruleTimeService.list(new LambdaQueryWrapper<AcrcFormRuleTime>()
                .eq(AcrcFormRuleTime::getBusinessId, businessId));
        if (CollUtil.isNotEmpty(ruleTimeList)) {
            if (clearId) {
                ruleTimeList.forEach(item -> item.setId(null));
            }
            ruleTimeList.forEach(item -> {
                switch (item.getCategory()) {
                    case AcrcRuleConstant.ACRC_RULE_BILL_TIME:
                        // 新增逻辑：处理 settlementPeriod 字段
                        if (item.getSettlementPeriod() != null && !item.getSettlementPeriod().isEmpty()) {
                            // 按逗号分隔字符串，并转换为 List<String>
                            List<String> settlementPeriods = Arrays.asList(item.getSettlementPeriod().split(AcrcRuleConstant.DELIMITER));
                            item.setSettlementPeriodList(settlementPeriods);
                        }
                        billTimeList.add(item);
                        break;
                    case AcrcRuleConstant.ACRC_RULE_PUSH_TIME:
                        pushTimeList.add(item);
                        break;
                    case AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME:
                        submitInvoiceTimeList.add(item);
                        break;
                    default:
                        break;
                }
            });
        }
        ruleForm.setBillTimes(billTimeList);
        ruleForm.setPushTimes(pushTimeList);
        ruleForm.setSubmitInvoiceTimes(submitInvoiceTimeList);
    }

    @Slave
    @Override
    public AcrcRuleForm queryRuleFormByBusKey(String salesOrg, String bu, String customer) {
        //获取智能对账系统配置基础数据信息，只查询生效数据
        List<AcrcFormRuleBasis> list = ruleBasisService.list(
                new LambdaQueryWrapper<AcrcFormRuleBasis>()
                        .eq(AcrcFormRuleBasis::getSalesOrg, salesOrg)
                        .eq(StringUtils.isNotEmpty(bu), AcrcFormRuleBasis::getBu, bu)
                        .eq(AcrcFormRuleBasis::getCustomer, customer)
                        .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A));
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        AcrcRuleForm ruleForm = new AcrcRuleForm();
        AcrcFormRuleBasis ruleBasis = list.getFirst();
        String businessId = ruleBasis.getBusinessId();
        ruleBasis.setBusinessId("");
        ruleBasis.setId(null);
        BeanUtils.copyBeanProp(ruleForm, ruleBasis);
        ruleForm.setInvoiceRemarkTxt(ruleBasis.getInvoiceRemark());
        ruleForm.setUsedBusId(businessId);
        // 票折费用 TASK 143074 20241216
        // 票折费用分摊要求名称
        Long billDiscountShare = ruleForm.getBillDiscountShare();
        if (billDiscountShare != null) {
            List<CfgBillDiscountMrtlShareHead> cfgBillDiscountMrtlShareHeads = cfgBillDiscountMrtlShareHeadService.listByIds(List.of(billDiscountShare));
            if (CollUtil.isNotEmpty(cfgBillDiscountMrtlShareHeads)) {
                ruleForm.setBillDiscountShareTxt(cfgBillDiscountMrtlShareHeads.getFirst().getCfgName());
            }
        }
        // 是否有票折费用描述，1为是，0为否
        Integer haveBillDiscount = ruleForm.getHaveBillDiscount();
        if (haveBillDiscount != null) {
            Map<String, String> invoiceTypeMap = acrcMdmService.loadDictDataMap(DictConstant.ACRC_YES_NO);
            ruleForm.setHaveBillDiscountTxt(invoiceTypeMap.get(haveBillDiscount.toString()));
        }
        //查询字段码描述
        Map<String, String> invoiceTypeMap = acrcMdmService.loadDictDataMap(DictConstant.INVOICE_TYPE);
        if (invoiceTypeMap.containsKey(ruleBasis.getInvoiceType())) {
            ruleForm.setInvoiceTypeDesc(invoiceTypeMap.get(ruleBasis.getInvoiceType()));
        }

        //邮箱处理
        String email = ruleBasis.getEmail();
        if (StringUtils.isNotEmpty(email)) {
            List<String> emailList = Arrays.asList(email.split(AcrcRuleConstant.SEMICOLON));
            ruleForm.setEmailList(emailList);
        }

        //获取联系人信息
        List<AcrcFormRuleContacts> ruleContacts = ruleContactsService.queryRuleContactsByBusId(businessId);
        List<AcrcFormRuleContacts> salesMan = new ArrayList<>();
        List<AcrcFormRuleContacts> customContactors = new ArrayList<>();
        ruleContacts.forEach(item -> {
            item.setBusinessId("");
            item.setId(null);
            if (AcrcRuleConstant.RULE_CONTACTS_TYPE_SALESMAN == item.getContactsType()) {
                salesMan.add(item);
            } else {
                customContactors.add(item);
            }
        });
        //业务员
        ruleForm.setSalesMan(salesMan);
        //企业联系人
        ruleForm.setCustomContactors(customContactors);
        //获取对账规则信息
        List<AcrcFormRuleItem> ruleItemList = ruleItemService.queryRuleItemByBusId(businessId);
        ruleItemList.forEach(item -> {
            item.setId(null);
            item.setBusinessId("");
        });
        ruleForm.setRuleItemList(ruleItemList);
        //获取账单时间，推送时间信息，增加交票时间信息
        searchRuleTimeData(businessId, ruleForm, true);
        //获取清账信息
        List<AcrcFormRuleCa> ruleCaList = ruleCaService.queryRuleCaByBusId(businessId);
        if (CollUtil.isNotEmpty(ruleCaList)) {
            ruleCaList.forEach(item -> item.setId(null));
        }
        //对账信息来源
        if (StringUtils.isNotEmpty(ruleForm.getBalanceAccountSource())) {
            List<MasterData> balanceAccountSourceList = acrcMdmService.loadDictData(DictConstant.BALANCE_ACCOUNT_SOURCE);
            //获取对账信息来源描述
            ruleForm.setBalanceAccountSourceTxt(
                    balanceAccountSourceList.stream().filter(item -> ObjectUtil.equals(ruleForm.getBalanceAccountSource(), item.getValue())).findFirst().orElse(new MasterData()).getLabel()
            );
        }
        ruleForm.setRuleCaList(ruleCaList);
        return ruleForm;
    }

    @Slave
    @Override
    public List<AcrcFormRuleCa> queryRuleCaList(String salesOrg, String customer, String bu) {
        //获取智能对账系统配置基础数据信息，只查询生效数据
        List<AcrcFormRuleBasis> list = ruleBasisService.list(
                new LambdaQueryWrapper<AcrcFormRuleBasis>()
                        .eq(StringUtils.isNotEmpty(salesOrg), AcrcFormRuleBasis::getSalesOrg, salesOrg)
                        .eq(StringUtils.isNotEmpty(customer), AcrcFormRuleBasis::getCustomer, customer)
                        .eq(StringUtils.isNotEmpty(bu), AcrcFormRuleBasis::getBu, bu)
                        .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A));
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        AcrcRuleForm ruleForm = new AcrcRuleForm();
        String businessId = list.getFirst().getBusinessId();
        if(StringUtils.isEmpty(businessId)){
            return Collections.emptyList();
        }
        return ruleCaService.queryRuleCaByBusId(businessId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RuleResultMsg saveRuleForm(AcrcRuleForm ruleForm, String businessId, String operateType, String oaNodeType) {
        RuleResultMsg returnMsg = new RuleResultMsg();
        returnMsg.setEmMsg(MessageUtil.getMessage(StacConstant.SAVE_FAILED));
        returnMsg.setEmType(StacConstant.COMM_RESULT_E);
        try {
            //保存公共表字段信息
            //设置提单人信息
            AcrcFormRuleBasis ruleBasis = new AcrcFormRuleBasis();
            BeanUtils.copyBeanProp(ruleBasis, ruleForm);
            //流程类型描述
            ruleBasis.setProcTypeTxt(processService.getProcTypeDesc(ruleForm.getProcType()));
            //业务类型描述
            ruleBasis.setBusinessTypeTxt(processService.getBussTypeDesc(ruleForm.getBusinessType()));
            //补充事业部描述
            ruleBasis.setBuTxt(acrcMdmService.queryBuTxt(ruleBasis.getBu()));
            //补充系统描述
            ruleBasis.setSysTxt(acrcMdmService.queryKdgrpTxt(ruleBasis.getSysCode()));
            setApplicantInfo(SecurityUtils.getUsername(), ruleBasis);
            //设置销售组织描述
            if (StringUtils.isEmpty(ruleBasis.getSalesOrgTxt())) {
                ruleBasis.setSalesOrgTxt(acrcMdmService.queryVkorgTxt(ruleBasis.getSalesOrg()));
            }
            // #5042 客户对账规则参照后客户名称错误，且保存成功后再次保存，会生成一条新记录
            // 设置客户编码名称
            ruleBasis.setCustomerTxt(acrcMdmService.queryCustomerName(ruleBasis.getCustomer()));
            // 判断单据是否存在，存在时更新id
            AcrcFormRuleBasis existRuleBasis = ruleBasisService.getOne(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                    .select(AcrcFormRuleBasis::getId)
                    .eq(AcrcFormRuleBasis::getBusinessId, businessId)
                    .last("limit 1"));
            if (existRuleBasis != null) {
                ruleBasis.setId(existRuleBasis.getId());
            } else {
                // BUG-6794 正式环境：客户结算规则保存草稿后，我的草稿打开数据为空
                // 连续新增时，前端会传id，为了避免覆盖之前单据的数据，此处设置id为null
                ruleBasis.setId(null);
            }
            //设置业务单号
            ruleBasis.setBusinessId(businessId);
            //设置保存状态，默认生效
            ruleBasis.setRuleStatus(AcrcRuleConstant.RULE_STATUS_C);
            boolean importDataFlag = AcrcRuleConstant.RULE_IMPORT_DATA.equals(operateType);
            if (importDataFlag) {
                //批量上传时，默认生效
                ruleBasis.setRuleStatus(AcrcRuleConstant.RULE_STATUS_A);
            }
            //审批完成需要更新创建时间，报表使用 2025-1-3 13:26:44-ymr
            ruleBasis.setRptCreateTime(DateUtils.getNowDate());
            if (AcrcRuleConstant.BUS_TYPE_MODIFY.equals(ruleForm.getBusinessType())) {
                ruleBasis.setRptCreateTime(AcrcRuleUtil.getEarliestCompleteTime(businessId,
                        ruleBasis.getSalesOrg(), ruleBasis.getCustomer(), ruleBasis.getBu()));
            }

            //592 添加订单渠道
            MdmCustomerSales custSalesData = BatchFormUtils.queryMdmCustSales(
                    ruleBasis.getSalesOrg(), ruleBasis.getBukrs(), ruleBasis.getCustomer(), ruleBasis.getBu());
            if (ObjectUtil.isNotNull(custSalesData)) {
                String orderChannel = custSalesData.getKonda();
                ruleBasis.setOrderChannel(orderChannel);
                ruleBasis.setOrderChannelTxt(AcrcRuleUtil.queryOrderChannelDesc(orderChannel));
            }

            //邮箱处理
            List<String> emailList = ruleForm.getEmailList();
            if (CollUtil.isNotEmpty(emailList)) {
                ruleBasis.setEmail(String.join(AcrcRuleConstant.SEMICOLON, emailList));
            }
            if (AcrcRuleConstant.BUS_TYPE_MODIFY.equals(ruleBasis.getBusinessType())) {
                ruleBasis.setModifyAcctRule(calculateModifyAcctRule(ruleBasis, ruleForm.getRuleItemList()));
            } else {
                ruleBasis.setModifyAcctRule(0);
            }
            ruleBasis.setRuleNeedApprove(calculateRuleNeedApprove(ruleForm.getRuleItemList()));

            CommCcpHead head = convertCommCcpHead(ruleBasis);
            //删除行项目数据
            List<DeleteItemDto> deleteItems = ruleForm.getDeleteItems();
            if (ObjectUtil.isNotEmpty(deleteItems)) {
                deleteItem(deleteItems);
            }

//            if(AcrcRuleConstant.BUS_TYPE_MODIFY.equals(ruleBasis.getBusinessType())){
//                //业务类型为变更时，记录变更日志
//                String usedBusId = ruleBasis.getUsedBusId();
//                if(StringUtils.isNotEmpty(usedBusId)){
//                    //业务类型为变更时，获取变更字段及字段名，并保存日志
//                    AcrcRuleForm oldForm = queryRuleFormById(usedBusId);
//                    AcrcFormRuleBasis oldRuleBase = new AcrcFormRuleBasis();
//                    BeanUtils.copyBeanProp(oldRuleBase, oldForm);//原始单据的基础数据
//                    List<String> noCompareFiles = CompareUtils.initCoCompareField();
//                    String applicant = ruleBasis.getApplicant();
//                    //基础数据变更日志
//                    //历史数据对比，如客户开票限制，客户开票限量为-1，设置成空
//                    BigDecimal temp = new BigDecimal("-1");
//                    if(ObjectUtil.isNotEmpty(oldRuleBase.getLimitNum()) && temp.compareTo(oldRuleBase.getLimitNum()) == 0){
//                        oldRuleBase.setLimitNum(null);
//                    }
//                    if(ObjectUtil.isNotEmpty(oldRuleBase.getInvoiceLimit()) && temp.compareTo(oldRuleBase.getInvoiceLimit()) == 0){
//                        oldRuleBase.setInvoiceLimit(null);
//                    }
//                    List<AcrcFormRuleModifyLog> ruleBasisModifyLogs = CompareUtils.compareFields(oldRuleBase, ruleBasis, businessId, applicant, noCompareFiles);
//                    //补充描述
//                    ruleBasisModifyLogs.forEach(item->{
//                        String underScoreCase = StringUtils.toUnderScoreCase(item.getFieldName());
//                        //ar_ar01_balance_account_source
//                        String dictKey = "ar_ar01_"+underScoreCase;
//                        Map<String, String> dictMap = acrcMdmService.loadDictDataMap(dictKey);
//                        if(CollUtil.isNotEmpty(dictMap)){
//                            if(dictMap.containsKey(item.getOldValue())){
//                                item.setOldValue(dictMap.get(item.getOldValue()));
//                            }
//                            if(dictMap.containsKey(item.getModifyValue())){
//                                item.setModifyValue(dictMap.get(item.getModifyValue()));
//                            }
//                        }
//                        if("ticketToleranceH".equals(item.getFieldName()) || "ticketToleranceL".equals(item.getFieldName())){
//                            if(BigDecimal.ZERO.compareTo(AcrcRuleUtil.toDecimal(item.getOldValue(),2)) == 0){
//                                item.setOldValue(null);
//                            }
//                            if(BigDecimal.ZERO.compareTo(AcrcRuleUtil.toDecimal(item.getModifyValue(),2)) == 0){
//                                item.setModifyValue(null);
//                            }
//                        }
//                    });
//                    //对比规则
//                    List<AcrcFormRuleItem> ruleItemList = ruleForm.getRuleItemList();
//                    List<AcrcFormRuleItem> oldRuleItemList = oldForm.getRuleItemList();
//                    AcrcFormRuleModifyLog ruleItemLog = ruleItemService.compareRuleItem(businessId, applicant, ruleItemList, oldRuleItemList);
//                    CollUtil.addAll(ruleBasisModifyLogs, ruleItemLog);
//                    //清账方式
//                    List<AcrcFormRuleModifyLog> acrcFormRuleModifyLogs = ruleCaService.comparisonRuleCa(businessId, applicant, oldForm.getRuleCaList(), ruleForm.getRuleCaList());
//                    CollUtil.addAll(ruleBasisModifyLogs, acrcFormRuleModifyLogs);
//                    if(CollUtil.isNotEmpty(ruleBasisModifyLogs)){
//                        modifyLogService.saveBatch(ruleBasisModifyLogs);
//                    }
//                }
//            }
            //保存基础数据信息
            ruleBasisService.saveOrUpdate(ruleBasis);
            //保存联系人信息
            List<AcrcFormRuleContacts> ruleContactsList = new ArrayList<>();
            String salesEmployee = CollUtil.isNotEmpty(ruleForm.getSalesMan()) ? ruleForm.getSalesMan().getFirst().getContactsEmpId(): null;
            ruleContactsList.addAll(ruleForm.getSalesMan());
            ruleContactsList.addAll(ruleForm.getCustomContactors());
            if (CollUtil.isNotEmpty(ruleContactsList)) {
                //给所有行项目的businessId赋值
                ruleContactsList.forEach(item -> item.setBusinessId(businessId));
                //保存或更新数据
                ruleContactsService.saveOrUpdateBatch(ruleContactsList);
            }

            //保存对账规则信息
            List<AcrcFormRuleItem> ruleItemList = ruleForm.getRuleItemList();
            if (CollUtil.isNotEmpty(ruleItemList)) {
                ruleItemList.forEach(item -> item.setBusinessId(businessId));
                ruleItemService.saveOrUpdateBatch(ruleItemList);
            }
            //保存账单时间，推送时间信息
            // 增加交票时间 USER STORY 137645 TASK 138420
            List<AcrcFormRuleTime> ruleTimeList = new ArrayList<>();
            CollUtil.addAll(ruleTimeList, ruleForm.getBillTimes());
            CollUtil.addAll(ruleTimeList, ruleForm.getPushTimes());
            CollUtil.addAll(ruleTimeList, ruleForm.getSubmitInvoiceTimes());
            if (CollUtil.isNotEmpty(ruleTimeList)) {
                ruleTimeList.forEach(item -> {
                    item.setBusinessId(businessId);
                    item.setRuleStatus(AcrcRuleConstant.RULE_STATUS_C);
                    if (importDataFlag) {
                        //批量上传时，默认生效
                        item.setRuleStatus(AcrcRuleConstant.RULE_STATUS_A);
                    }
                    //结算数据区间赋值
                    List<String> settlementPeriodList = item.getSettlementPeriodList();
                    if (CollUtil.isNotEmpty(settlementPeriodList)) {
                        item.setSettlementPeriod(String.join(AcrcRuleConstant.DELIMITER, settlementPeriodList));
                    }
                });
                ruleTimeService.saveOrUpdateBatch(ruleTimeList);
            }
            List<MdmRuleCamInfo> camInfoList = ruleCamInfoService.list();
            //保存清账规则信息
            List<AcrcFormRuleCa> ruleCaList = ruleForm.getRuleCaList();
            if (CollUtil.isNotEmpty(ruleCaList)) {
                ruleCaList.forEach(item -> {
                    item.setBusinessId(businessId);
                    MdmRuleCamInfo camInfo = ruleCaService.queryCamInfo(camInfoList, item.getInforSources(), item.getAvCredit(), item.getCam());
                    if (ObjectUtil.isNotEmpty(camInfo)) {
                        item.setTriggerProcess(camInfo.getTriggerProcess());
                        item.setKunnrAttr(camInfo.getKunnrAttr());
                    }
                });
                ruleCaService.saveOrUpdateBatch(ruleCaList);
            }

            if (AcrcRuleConstant.RULE_START_PROC.equalsIgnoreCase(operateType)) {
                String procStatus = acrcMdmService.queryProcStatus(businessId);
                if (ProcessConstants.Status.APPL.getState().equals(procStatus)) {
                    //发起流程时，会自动保存公共表字段及流程草稿表
                    List<String> approvers = new ArrayList<>();
                    if (StringUtils.isNotEmpty(salesEmployee)) {
                        approvers.add(salesEmployee);
                    }
                    head.setSaleEmployees(salesEmployee);
                    processService.startProc(head, approvers);
                    //数据保存成功，发起流程成功
                    returnMsg.setEmMsg(MessageUtil.getMessageParam(StacConstant.START_PROC_SUCCESS, businessId));
                    returnMsg.setEmType(StacConstant.COMM_RESULT_S);
                    returnMsg.setBusinessId(businessId);
                    return returnMsg;
                } else if (OaNodeType.CREATE.getCode().equals(oaNodeType)) {
                    // 驳回状态改为：OA节点类型校验-#325 20250114
                    processService.resubmit(businessId);
                    //数据保存成功，发起流程成功
                    returnMsg.setEmMsg(MessageUtil.getMessageParam(StacConstant.START_PROC_SUCCESS, businessId));
                    returnMsg.setEmType(StacConstant.COMM_RESULT_S);
                    returnMsg.setBusinessId(businessId);
                    return returnMsg;
                }
            }
            if (AcrcRuleConstant.RULE_SAVE_PROC.equalsIgnoreCase(operateType)) {
                //保存草稿，CCP公共表字段
                processService.saveDraft(head, ProcessConstants.Status.APPL.getState());
            }
            // 导入数据时处理变更单据
            String usedBusId = ruleForm.getUsedBusId();
            if (importDataFlag && StringUtils.isNotEmpty(usedBusId)) {
                ruleBasisService.update(new LambdaUpdateWrapper<AcrcFormRuleBasis>()
                        .eq(AcrcFormRuleBasis::getBusinessId, usedBusId)
                        .set(AcrcFormRuleBasis::getUpdateTime, new Date())
                        .set(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_D));
                ruleTimeService.update(new LambdaUpdateWrapper<AcrcFormRuleTime>()
                        .eq(AcrcFormRuleTime::getBusinessId, usedBusId)
                        .set(AcrcFormRuleTime::getRuleStatus, AcrcRuleConstant.RULE_STATUS_D));
            }
            //保存数据成功
            returnMsg.setEmMsg(MessageUtil.getMessageParam(StacConstant.SAVE_SUCCESS_BUS_ID, businessId));
            returnMsg.setEmType(StacConstant.COMM_RESULT_S);
            returnMsg.setBusinessId(businessId);
            return returnMsg;
        } catch (Exception e) {
            log.error("保存智能对账系统配置异常：" + e.getMessage());
            // 标记事务为回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            returnMsg.setEmMsg(MessageUtil.getMessage(StacConstant.SAVE_FAILED));
            returnMsg.setEmType(StacConstant.COMM_RESULT_E);
            return returnMsg;
        }
    }

    /**
     * 按Token获取到的用户名称获取当前登录人的HR组织信息
     *
     * @param: username
     */
    @Override
    public AcrcFormRuleBasis setApplicantInfo(String username, AcrcFormRuleBasis ruleBasis) {
        if (ObjectUtil.isEmpty(ruleBasis)) {
            ruleBasis = new AcrcFormRuleBasis();
        }
        ruleBasis.setProcType(AcrcRuleConstant.PROC_TYPE);
        ruleBasis.setProcTypeTxt(AcrcRuleConstant.PROC_TYPE_TXT);
        SysUser sysUser;
        //通过用户名称获取当前人
        if (StringUtils.isEmpty(username)) {
            sysUser = acrcMdmService.queryCurrentUser();
        } else {
            sysUser = acrcMdmService.querySysUser(username);
        }

        //如果当前人的HrUserId不为空，获取HR表中员工信息
        if (ObjectUtil.isNotEmpty(sysUser)) {
            //按员工号获取员工主数据
            Date nowDate = DateUtils.getNowDate();
            String applicant = sysUser.getUserName();
            //创建时间为空时，维护申请人信息及创建时间
            if (StringUtils.isEmpty(ruleBasis.getBusinessId())) {
                ruleBasis.setApplicant(applicant);
                ruleBasis.setApplicantTxt(sysUser.getUserFullName());
                ruleBasis.setCreateBy(applicant);
                ruleBasis.setCreateTime(nowDate);
                ruleBasis.setApplicantBukrs(sysUser.getBukrs());
                ruleBasis.setApplicantBukrsTxt(acrcMdmService.queryBukrsTxt(sysUser.getBukrs()));
                ruleBasis.setApplicantDepartment(sysUser.getDeptId() + "");
                ruleBasis.setApplicantDepartmentTxt(sysUser.getDeptName() + "");
                ruleBasis.setApplicantTelNum(sysUser.getPhonenumber());
            }
            //维护修改人及修改时间
            ruleBasis.setUpdateBy(applicant);
            ruleBasis.setUpdateTime(nowDate);
        }
        return ruleBasis;
    }

    @Override
    public void updateCustomerInfo(List<AcrcFormRuleBasis> ruleBasisList) {
        //按业务单号，更新客户名称，集团，系统，客户，开票类型，审批状态
        ruleBasisService.updateBatchCustBaseById(ruleBasisList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAcrcRuleStatus(List<AcrcFormRuleBasis> ruleBasisList, String ruleStatus) {
        //更新智能对账系统配置生效标记
        boolean update = ruleBasisService.update(new LambdaUpdateWrapper<AcrcFormRuleBasis>()
                .set(AcrcFormRuleBasis::getRuleStatus, ruleStatus)
                .in(AcrcFormRuleBasis::getId, ruleBasisList.stream().map(AcrcFormRuleBasis::getId).toList()));
        if (update) {
            //更新账单时间推送时间生效标记
            ruleTimeService.update(new LambdaUpdateWrapper<AcrcFormRuleTime>()
                    .set(AcrcFormRuleTime::getRuleStatus, ruleStatus)
                    .in(AcrcFormRuleTime::getBusinessId, ruleBasisList.stream().map(AcrcFormRuleBasis::getBusinessId).toList()));
        }
    }

    /**
     * @MethodName: deleteItem
     * @Description: 按id删除行项目数据
     * @Author: guofeng5
     * @Date: 2024/1/5 9:59
     * @param: delItemIdMap
     */
    public void deleteItem(List<DeleteItemDto> deleteItems) {
        if (ObjectUtil.isEmpty(deleteItems)) {
            return;
        }

        Map<String, List<Long>> handleMap = deleteItems.stream()
                .collect(Collectors.groupingBy(DeleteItemDto::getItemType, Collectors.mapping(DeleteItemDto::getId, Collectors.toList())));
        handleMap.forEach((k, v) -> {
            switch (k) {
                case AcrcRuleConstant.RULE_CONSTANT_DATA:
                    ruleContactsService.removeBatchByIds(v);
                    break;
                case AcrcRuleConstant.RULE_ITEM_DATA:
                    ruleItemService.removeBatchByIds(v);
                    break;
                case AcrcRuleConstant.RULE_TIME_DATA:
                    ruleTimeService.removeBatchByIds(v);
                    break;
                case AcrcRuleConstant.RULE_CA_DATA:
                    ruleCaService.removeBatchByIds(v);
                    break;
                default:
                    break;
            }
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRuleFormById(List<String> busIdList) {
        //删除基础数据信息
        ruleBasisService.remove(new LambdaUpdateWrapper<AcrcFormRuleBasis>()
                .in(AcrcFormRuleBasis::getBusinessId, busIdList));

        //删除联系人信息
        ruleContactsService.remove(
                new LambdaUpdateWrapper<AcrcFormRuleContacts>()
                        .in(AcrcFormRuleContacts::getBusinessId, busIdList)
        );
        //删除账单时间，推送时间
        ruleTimeService.remove(
                new LambdaUpdateWrapper<AcrcFormRuleTime>()
                        .in(AcrcFormRuleTime::getBusinessId, busIdList)
        );
        //删除对账规则信息
        ruleItemService.remove(
                new LambdaUpdateWrapper<AcrcFormRuleItem>()
                        .in(AcrcFormRuleItem::getBusinessId, busIdList)
        );

        //删除清账规则信息
        ruleCaService.remove(
                new LambdaUpdateWrapper<AcrcFormRuleCa>()
                        .in(AcrcFormRuleCa::getBusinessId, busIdList)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RuleResultMsg approveFinish(String businessId) {
        log.info("开始处理对账规则单据：{}审批完成逻辑", businessId);
        RuleResultMsg msg = new RuleResultMsg();
        if (StringUtils.isEmpty(businessId)) {
            msg.setEmType(StacConstant.COMM_RESULT_E);
            msg.setEmMsg("审批完成失败，业务单号不能为空");
            return msg;
        }
        List<AcrcFormRuleBasis> list = ruleBasisService.list(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                .eq(AcrcFormRuleBasis::getBusinessId, businessId)
                .select(AcrcFormRuleBasis::getSalesOrg, AcrcFormRuleBasis::getBu, AcrcFormRuleBasis::getCustomer, AcrcFormRuleBasis::getBusinessType));
        if (CollUtil.isNotEmpty(list) && ObjectUtil.isEmpty(list.getFirst())) {
            msg.setEmType(StacConstant.COMM_RESULT_E);
            msg.setEmMsg("审批完成失败，业务单号未查询到单据");
            return msg;
        }
        AcrcFormRuleBasis ruleBasis = list.getFirst();
        // 仅新增规则时，默认同步2个月内CCP2中已开金税对账数据状态
        log.info("判断是否同步CCP2已开金税对账数据状态：单据：{}业务类型：{}", businessId, ruleBasis.getBusinessType());
        if (AcrcRuleConstant.BUS_TYPE_NEW.equals(ruleBasis.getBusinessType())) {
            ICcp2Service ccp2Service = SpringUtils.getBean(ICcp2Service.class);
            ccp2Service.synchCcp2InvoicedMarketData(ruleBasis.getSalesOrg(), ruleBasis.getBu(), ruleBasis.getCustomer(), null, null);
            ccp2Service.synchCcp2InvoicedSapData(ruleBasis.getSalesOrg(), ruleBasis.getBu(), ruleBasis.getCustomer(), null, null);
        }
        //按当前单号获取修改的历史单据
        String modifyBusinessId = ruleBasisService.queryModifyBusinessId(ruleBasis.getSalesOrg(), ruleBasis.getBu(), ruleBasis.getCustomer());
        if (StringUtils.isNotEmpty(modifyBusinessId)) {
            //更新相同销售组织，事业部，客户历史数据不可用
            ruleBasisService.update(new LambdaUpdateWrapper<AcrcFormRuleBasis>()
                    .eq(AcrcFormRuleBasis::getBusinessId, modifyBusinessId)
                    .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                    .set(AcrcFormRuleBasis::getUpdateTime, new Date())
                    .set(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_D));
            ruleTimeService.update(new LambdaUpdateWrapper<AcrcFormRuleTime>()
                    .eq(AcrcFormRuleTime::getBusinessId, modifyBusinessId)
                    .set(AcrcFormRuleTime::getRuleStatus, AcrcRuleConstant.RULE_STATUS_D));
        }
        //更新客户结算配置状态为审批完成
        ruleBasisService.update(new LambdaUpdateWrapper<AcrcFormRuleBasis>()
                .set(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                .eq(AcrcFormRuleBasis::getBusinessId, businessId));
        //更新客户结算配置推送时间，账单时间状态为审批完成
        ruleTimeService.update(new LambdaUpdateWrapper<AcrcFormRuleTime>()
                .set(AcrcFormRuleTime::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                .eq(AcrcFormRuleTime::getBusinessId, businessId));
        List<String> busIdList = new ArrayList<>();
        busIdList.add(businessId);
        //数据推送至SAP
        List<ReturnMsg> returnMsgs = this.synRuleToSap(busIdList);
        boolean b = returnMsgs.stream().anyMatch(returnMsg -> returnMsg.getEmType().equals(StacConstant.COMM_RESULT_E));

        // #9375-同步至票易通
        List<ReturnMsg> pytReturnMsg = this.syncRuleToPyt(businessId);
        boolean pytRs = pytReturnMsg.stream().anyMatch(returnMsg -> returnMsg.getEmType().equals(StacConstant.COMM_RESULT_E));

        //推送生效状态至票易通
        List<ReturnMsg> pytStatusMsg = this.syncRuleStatusToPyt(businessId, 1);
        boolean pytStatusRs = pytStatusMsg.stream().anyMatch(returnMsg -> returnMsg.getEmType().equals(StacConstant.COMM_RESULT_E));

        if (b || pytRs || pytStatusRs) {
            msg.setEmType(StacConstant.COMM_RESULT_E);
            msg.setEmMsg("审批成功，推送SAP失败:" + AcrcRuleUtil.getErrMsg(returnMsgs)+AcrcRuleUtil.getErrMsg(pytReturnMsg)+AcrcRuleUtil.getErrMsg(pytStatusMsg));
            return msg;
        }

//        if (b) {
//            msg.setEmType(StacConstant.COMM_RESULT_E);
//            msg.setEmMsg("审批成功，推送SAP失败:" + AcrcRuleUtil.getErrMsg(returnMsgs));
//            return msg;
//        }
        msg.setEmType(StacConstant.COMM_RESULT_S);
        msg.setEmMsg("审批成功");
        return msg;
    }

    @Override
    public RuleMsgDTO checkRuleForm(AcrcRuleForm ruleForm, String oaNodeType) {
        RuleMsgDTO output = new RuleMsgDTO();
        List<String> errorMsgList = new ArrayList<>();
        // 默认不重新获取数据
        boolean isReGetData = false;
        //验证下拉选项数据是否有效
        //验证基础信息&开票信息&对账规则信息
        List<String> optionValidList = ruleBasisService.checkOptionValid(ruleForm);
        if (CollUtil.isNotEmpty(optionValidList)) {
            errorMsgList.addAll(optionValidList);
        }

        //9579 客户结算规则新增/修改时，取消81事业部“订单渠道”必填性控制
//        //592 如果是81事业部，则订单渠道不能为空
//        if (AcrcConstant.SAP_BUSINESS_UNIT_81.equals(ruleForm.getBu()) && !StringUtils.isNotEmpty(ruleForm.getOrderChannel())) {
//            errorMsgList.add(MessageUtil.getMessage(MessageConstant.RULE_ORDER_CHANNEL_EMPTY));
//        }

        AcrcFormRuleBasis ruleBasis = new AcrcFormRuleBasis();
        BeanUtils.copyBeanProp(ruleBasis, ruleForm);

        //邮箱处理
        List<String> emailList = ruleForm.getEmailList();
        if (CollUtil.isNotEmpty(emailList)) {
            ruleForm.setEmail(String.join(AcrcRuleConstant.SEMICOLON, emailList));
        }

        //提交操作验证数据是否完整，验证基础数据信息是否正确
        List<AcrcFormRuleTime> ruleTimeList = new ArrayList<>();
        CollUtil.addAll(ruleTimeList, ruleForm.getBillTimes());
        CollUtil.addAll(ruleTimeList, ruleForm.getPushTimes());
        // 增加交票时间 USER STORY 137645 TASK 138420
        CollUtil.addAll(ruleTimeList, ruleForm.getSubmitInvoiceTimes());
        errorMsgList.addAll(ruleBasisService.checkRuleBasisData(ruleBasis, ruleTimeList, false));

        //验证联系人信息
        errorMsgList.addAll(ruleContactsService.checkRuleSalesManData(ruleForm.getSalesMan(), ruleBasis.getBukrs()));
        errorMsgList.addAll(ruleContactsService.checkRuleContactsData(ruleForm.getCustomContactors()));
        // 处理清账数据
        List<AcrcFormRuleCa> ruleCaList = ruleForm.getRuleCaList();
        // 实时验证账期控制类型校验
        List<CustomerKkberDTO> avCreditlist = acrcMdmService.queryCustomerKkber(ruleForm.getSalesOrg(), ruleForm.getCustomer(), ruleForm.getBu());
        List<MdmRuleCamInfo> camCfgInfoList = ruleCamInfoService.list();
        List<DeleteItemDto> deleteItems = new ArrayList<>();
        if (CollUtil.isEmpty(avCreditlist)) {
            errorMsgList.add("当前单据没有：账期控制类型主数据！");
        } else {
            isReGetData = checkRuleCaData(avCreditlist, ruleCaList, errorMsgList, camCfgInfoList, deleteItems);
        }
        if (isReGetData) {
            // 赋值删除数据
            ruleForm.setDeleteItems(deleteItems);
            String businessId = ruleForm.getBusinessId();
            if (StringUtils.isEmpty(businessId)) {
                businessId = acrcMdmService.genBusinessId(ruleForm.getBukrs(), AcrcRuleConstant.PROC_TYPE);
            }
            // 保存规则数据
            IAcrcFormRuleService currentProxy = (IAcrcFormRuleService) AopContext.currentProxy();
            RuleResultMsg returnMsg = currentProxy.saveRuleForm(ruleForm, businessId, AcrcRuleConstant.RULE_SAVE_PROC, oaNodeType);
            if (!StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
                errorMsgList.add(returnMsg.getEmType());
            }
            // 需求前端重新加载数据和业务单号
            output.setRuleCode(AcrcRuleConstant.RULE_CODE_RE_GET_DATA);
            output.setRuleMsg(errorMsgList.toString());
            // 赋值业务单号
            output.setBusinessId(businessId);
        } else if (CollUtil.isNotEmpty(errorMsgList)) {
            // 有错误消息
            output.setRuleCode(Constants.FAIL.toString());
            output.setRuleMsg(errorMsgList.toString());
        } else {
            output.setRuleCode(Constants.SUCCESS.toString());
        }
        return output;
    }

    private void checkImportRuleForm(AcrcRuleForm ruleForm,
                                     List<String> basisErrorList,
                                     List<String> contactsErrorList) {
        AcrcFormRuleBasis ruleBasis = new AcrcFormRuleBasis();
        BeanUtils.copyBeanProp(ruleBasis, ruleForm);

        //提交操作验证数据是否完整，验证基础数据信息是否正确
        List<AcrcFormRuleTime> ruleTimeList = new ArrayList<>();
        CollUtil.addAll(ruleTimeList, ruleForm.getBillTimes());
        CollUtil.addAll(ruleTimeList, ruleForm.getPushTimes());
        // 增加交票时间 USER STORY 137645 TASK 138420
        CollUtil.addAll(ruleTimeList, ruleForm.getSubmitInvoiceTimes());
        basisErrorList.addAll(ruleBasisService.checkRuleBasisData(ruleBasis, ruleTimeList, true));

        //验证联系人信息
        contactsErrorList.addAll(ruleContactsService.checkRuleSalesManData(ruleForm.getSalesMan(), ruleBasis.getBukrs()));
    }

    @Override
    public List<String> checkModifyStartProcess(AcrcFormRuleBasis ruleBasis) {
        return ruleBasisService.checkModifyStartProcess(ruleBasis);
    }

    @Override
    public List<String> checkModifyStartProcess(AcrcRuleForm ruleForm) {
        return ruleBasisService.checkModifyStartProcess(ruleForm);
    }

    @Override
    public RuleMsgDTO checkAddStartProcess(AcrcRuleForm ruleForm) {
        RuleMsgDTO output = new RuleMsgDTO();
        List<String> errorMsgList = new ArrayList<>();

        //校验非空字段：联系人信息：业务员姓名、客户联系信息姓名、接收税票/询证、邮箱必填。开票、清账文本框必填，对账文本框非必填。
        List<AcrcFormRuleContacts> salesMan = ruleForm.getSalesMan();
        if (CollUtil.isEmpty(salesMan)) {
            errorMsgList.add("业务员信息不能为空！");
        }else if(salesMan.stream().anyMatch(item -> StringUtils.isEmpty(item.getContactsName()))){
            errorMsgList.add("业务员姓名不能为空！");
        }

        List<AcrcFormRuleContacts> customContactors = ruleForm.getCustomContactors();
        if (CollUtil.isEmpty(customContactors)) {
            errorMsgList.add("客户联系信息不能为空！");
        }else if(customContactors.stream().anyMatch(item -> StringUtils.isEmpty(item.getContactsName()))){
            errorMsgList.add("客户联系信息姓名不能为空！");
        }else if(customContactors.stream().anyMatch(item -> null == item.getContactsType())){
            errorMsgList.add("客户联系人类型不能为空！");
        }

        if(StringUtils.isEmpty(ruleForm.getBillRemarks())){
            errorMsgList.add("开票信息不能为空！");
        }
        if(StringUtils.isEmpty(ruleForm.getStacRemarks())){
            errorMsgList.add("清账信息不能为空！");
        }
        if (CollUtil.isNotEmpty(errorMsgList)) {
            // 有错误消息
            output.setRuleCode(Constants.FAIL.toString());
            output.setRuleMsg(errorMsgList.toString());
        } else {
            output.setRuleCode(Constants.SUCCESS.toString());
        }
        return output;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RuleMsgDTO checkModifyFoc(AcrcRuleForm ruleForm) {
        RuleMsgDTO output = new RuleMsgDTO();
        List<String> errorMsgList = new ArrayList<>();
        String businessId = ruleForm.getBusinessId();
        //验证下拉选项数据是否有效
        //验证基础信息&开票信息&对账规则信息
        List<String> optionValidList = ruleBasisService.checkOptionValid(ruleForm);
        if (CollUtil.isNotEmpty(optionValidList)) {
            errorMsgList.addAll(optionValidList);
        }

        AcrcFormRuleBasis ruleBasis = new AcrcFormRuleBasis();
        BeanUtils.copyBeanProp(ruleBasis, ruleForm);
        //提交操作验证数据是否完整，验证基础数据信息是否正确
        List<AcrcFormRuleTime> ruleTimeList = new ArrayList<>();
        CollUtil.addAll(ruleTimeList, ruleForm.getBillTimes());
        CollUtil.addAll(ruleTimeList, ruleForm.getPushTimes());
        // 增加交票时间 USER STORY 137645 TASK 138420
        CollUtil.addAll(ruleTimeList, ruleForm.getSubmitInvoiceTimes());
        errorMsgList.addAll(ruleBasisService.checkRuleBasisData(ruleBasis, ruleTimeList, false));

        //验证联系人信息
        errorMsgList.addAll(ruleContactsService.checkRuleSalesManData(ruleForm.getSalesMan(), ruleBasis.getBukrs()));
        errorMsgList.addAll(ruleContactsService.checkRuleContactsData(ruleForm.getCustomContactors()));
//        // 保存规则数据
//        IAcrcFormRuleService u = (IAcrcFormRuleService) AopContext.currentProxy();
//        // 流程审批中，OA节点状态可传null
//        RuleResultMsg returnMsg = u.saveRuleForm(ruleForm, businessId, AcrcRuleConstant.RULE_UPDATE_DATA, null);
//        if (StacConstant.COMM_RESULT_E.equals(returnMsg.getEmType())) {
//            output.setRuleCode(Constants.FAIL.toString());
//            errorMsgList.add(returnMsg.getEmMsg());
//            output.setRuleMsg(errorMsgList.toString());
//            return output;
//        }
        // 校验账期控制类型数据
        checkRuleCaDataFoc(ruleForm, errorMsgList);
        if (CollUtil.isNotEmpty(errorMsgList)) {
            output.setRuleCode(AcrcRuleConstant.RULE_CODE_RE_GET_DATA);
            output.setRuleMsg(errorMsgList.toString());
            return output;
        } else {
            //校验通过再执行保存
            // 保存规则数据
            IAcrcFormRuleService u = (IAcrcFormRuleService) AopContext.currentProxy();
            // 流程审批中，OA节点状态可传null
            RuleResultMsg returnMsg = u.saveRuleForm(ruleForm, businessId, AcrcRuleConstant.RULE_UPDATE_DATA, null);
            if (StacConstant.COMM_RESULT_E.equals(returnMsg.getEmType())) {
                output.setRuleCode(Constants.FAIL.toString());
                errorMsgList.add(returnMsg.getEmMsg());
                output.setRuleMsg(errorMsgList.toString());
                return output;
            }
        }

        output.setRuleCode(Constants.SUCCESS.toString());
        return output;
    }

    /**
     * @param ruleForm     规则数据
     * @param errorMsgList 错误消息清单
     * @Description FOC检查规则账期控制类型数据
     * @Author xinpu
     * @Date 2024-10-31 14:39
     */
    private void checkRuleCaDataFoc(AcrcRuleForm ruleForm, List<String> errorMsgList) {
        List<AcrcFormRuleCa> ruleCaList = ruleForm.getRuleCaList();
        if (CollUtil.isEmpty(ruleCaList)) {
            errorMsgList.add("请选择账期控制类型");
            return;
        }
        // 校验：账期控制类型是否和主数据一致
        List<CustomerKkberDTO> avCreditlist = acrcMdmService.queryCustomerKkber(ruleForm.getSalesOrg(), ruleForm.getCustomer(), ruleForm.getBu());
        if (CollUtil.isEmpty(avCreditlist)) {
            errorMsgList.add("当前单据没有：账期控制类型主数据！");
            return;
        }
        List<MdmRuleCamInfo> camCfgInfoList = ruleCamInfoService.list();
        List<DeleteItemDto> deleteItems = new ArrayList<>();
        // 判断：账期控制类型是否和主数据一致
        checkRuleCaData(avCreditlist, ruleCaList, errorMsgList, camCfgInfoList, deleteItems);
        // 保存清账数据
        ruleCaService.saveOrUpdateBatch(ruleCaList);
        // 删除清空数据
        List<Long> delCaIdList = deleteItems.stream().map(DeleteItemDto::getId).toList();
        if (CollUtil.isNotEmpty(delCaIdList)) {
            ruleCaService.removeBatchByIds(delCaIdList);
        }
    }

    @Override
    public RuleMsgDTO checkBatchForm(AcrcRuleForm ruleForm) {
        RuleMsgDTO ruleMsg = new RuleMsgDTO();
        if (AcrcRuleConstant.BUS_TYPE_MODIFY.equals(ruleForm.getBusinessType()) && ruleForm.isCheckBatchForm()) {
            BaseBatchVO filter = new BaseBatchVO();
            filter.setSalesOrg(ruleForm.getSalesOrg());
            filter.setBu(ruleForm.getBu());
            filter.setCust(ruleForm.getCustomer());
            filter.setIsInvoice(CommonConstants.NORMAL);
            List<AcrcFormBatchHead> batchList = batchHeadService.queryAcrcBatchHead(filter);
            if (CollUtil.isNotEmpty(batchList) &&
                    batchList.stream().anyMatch(item -> StringUtils.isNotEmpty(item.getBatchNo()))) {
                String batchNo = batchList.stream().map(AcrcFormBatchHead::getBatchNo)
                        .filter(StringUtils::isNotEmpty)
                        .distinct()
                        .collect(Collectors.joining(StacConstant.DELIMITER));
                ruleMsg.setRuleCode(AcrcRuleConstant.EXIST_BATCH);
                ruleMsg.setRuleMsg(MessageUtil.getMessageParam(AcrcRuleConstant.EXIST_BATCH, batchNo));
            }
        }
        return ruleMsg;
    }

    @Slave
    @Override
    public List<CustomerDTO> queryCustomerInfo(String bukrs, String salesOrg, String bu) {
        //按公司代码，销售组织，事业部，加载客户主数据信息
        List<CustomerDTO> output = acrcMdmService.queryCustomer(bukrs, salesOrg, bu);
        if (CollUtil.isNotEmpty(output)) {
            // 取关联方数据
            List<MdmVendorBukrs> vendorBukrsData = acrcMdmService.vendorBukrsList();
            List<String> vendorList = vendorBukrsData.stream()
                    .filter(item -> item.getJsdzsxrq() != null)
                    .map(MdmVendorBukrs::getKunnr)
                    .toList();
            return output.stream()
                    .filter(item -> !vendorList.contains(item.getCustomer()))
                    .toList();
        }
        return output;
    }

    @Slave
    @Override
    public List<CustomerDTO> getCustomerInfo(String bukrs, String salesOrg, String bu) {
        //按公司代码，销售组织，事业部，加载客户主数据信息
        return acrcMdmService.queryCustomer(bukrs, salesOrg, bu);
    }

    /**
     * 排序逻辑：
     * 优先集团+系统+客户相同，
     * 其次集团+系统相同，
     * 最后集团相同
     *
     * @param: filter
     */
    @Slave
    @Override
    public List<AcrcFormRuleBasisDTO> queryReferRuleData(Map<String, MultiVauleFilterVo> filters) {
        List<AcrcFormRuleBasisDTO> result = new ArrayList<>();
        final String salesOrg = filters.get(AcrcRuleConstant.RULE_KEY_FIELD_SALES_ORG).getFilterValues().getFirst().toString();
        final String bu = filters.get(AcrcRuleConstant.RULE_KEY_FIELD_BU).getFilterValues().getFirst().toString();
        final String customer = filters.get(AcrcRuleConstant.RULE_KEY_FIELD_CUSTOMER).getFilterValues().getFirst().toString();
        String currSysCode = null;

        // 查询符合条件的规则
        List<AcrcFormRuleBasis> currData = ruleBasisService.list(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                .eq(AcrcFormRuleBasis::getSalesOrg, salesOrg)
                .eq(AcrcFormRuleBasis::getBu, bu)
                .eq(AcrcFormRuleBasis::getCustomer, customer)
                .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A));
        if (CollUtil.isNotEmpty(currData)) {
            currSysCode = currData.getFirst().getSysCode();
        }
        final String sysCode = currSysCode;
        LambdaQueryWrapper<AcrcFormRuleBasis> queryWrapper = MultiVauleFilterUtil.buildFilterConditions(filters, AcrcFormRuleBasis.class);
        queryWrapper.eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A);
        List<AcrcFormRuleBasis> list = ruleBasisService.list(queryWrapper);
        if (CollUtil.isNotEmpty(list)) {
            List<FlowInstance> flowInstances = acrcMdmService.queryProcStatusMap(list.stream().map(AcrcFormRuleBasis::getBusinessId).toList());
            Map<String, Date> flowInsMap = new HashMap<>();
            if (CollUtil.isNotEmpty(flowInstances)) {
                flowInstances.forEach(item -> {
                    if (StringUtils.isNotEmpty(item.getBusinessId()) && ObjectUtil.isNotEmpty(item.getCompletedTime())) {
                        flowInsMap.put(item.getBusinessId(), item.getCompletedTime());
                    }
                });
            }
            result = new ArrayList<>(list.stream()
                    .map(e -> new AcrcFormRuleBasisDTO(
                            e.getBusinessId(),
                            e.getSalesOrg(),
                            e.getBu(),
                            e.getBuTxt(),
                            e.getCustomer(),
                            e.getCustomerTxt(),
                            e.getGrpDesc(),
                            e.getSysCode(),
                            e.getSysTxt(),
                            flowInsMap.get(e.getBusinessId()),
                            handleReferRuleDataSortValue(e, bu, sysCode, customer)))
                    .toList());

            // 按排序字段正序排序
            result.sort(Comparator.comparingInt(AcrcFormRuleBasisDTO::getTempSortValue));
        }
        return result;
    }

    /**
     * @param item     参考数据
     * @param bu       参考事业部
     * @param sysCode  参考系统编码
     * @param customer 参考客户编码
     * @return int 排序值
     * @Description 处理参考数据排序值
     * @Author xinpu
     * @Date 2024-07-16 17:08
     */
    private int handleReferRuleDataSortValue(AcrcFormRuleBasis item, String bu, String sysCode, String customer) {
        /*
            排序逻辑:
            销售组织，事业部，集团，客户肯定有值，且集团肯定相同，所以排序值取消集团维度的判断
            1，事业部+集团+系统+客户均与当前单据相同
            2，集团+系统+客户与当前单据相同
            3，集团+系统与当前单据相同
            4，集团与当前单据相同
         */
        if (StringUtils.equals(bu, item.getBu()) && StringUtils.equals(sysCode, item.getSysCode()) && StringUtils.equals(customer, item.getCustomer())) {
            return 1;
        }
        if (StringUtils.equals(sysCode, item.getSysCode()) && StringUtils.equals(customer, item.getCustomer())) {
            return 2;
        }
        if (StringUtils.equals(sysCode, item.getSysCode())) {
            return 3;
        }
        return 4;
    }

    @Slave
    @Override
    public AcrcRuleFormDTO queryReferRuleDetailData(String businessId) {
        AcrcRuleFormDTO ruleForm = new AcrcRuleFormDTO();
        ruleForm.setBusinessId(businessId);
        //获取智能对账系统配置基础数据信息
        List<AcrcFormRuleBasis> list = ruleBasisService.list(
                new LambdaQueryWrapper<AcrcFormRuleBasis>().eq(AcrcFormRuleBasis::getBusinessId, businessId));
        if (CollUtil.isEmpty(list) && ObjectUtil.isEmpty(list.getFirst())) {
            return ruleForm;
        }
        AcrcFormRuleBasis first = list.getFirst();
        // 票折费用 TASK 143074 20241216
        // 票折费用分摊要求名称
        Long billDiscountShare = first.getBillDiscountShare();
        if (billDiscountShare != null) {
            List<CfgBillDiscountMrtlShareHead> cfgBillDiscountMrtlShareHeads = cfgBillDiscountMrtlShareHeadService.listByIds(List.of(billDiscountShare));
            if (CollUtil.isNotEmpty(cfgBillDiscountMrtlShareHeads)) {
                first.setBillDiscountShareTxt(cfgBillDiscountMrtlShareHeads.getFirst().getCfgName());
            }
        }
        // 是否有票折费用描述，1为是，0为否
        Integer haveBillDiscount = first.getHaveBillDiscount();
        if (haveBillDiscount != null) {
            Map<String, String> invoiceTypeMap = acrcMdmService.loadDictDataMap(DictConstant.ACRC_YES_NO);
            first.setHaveBillDiscountTxt(invoiceTypeMap.get(haveBillDiscount.toString()));
        }
        first.setInvoiceRemarkTxt(first.getInvoiceRemark());
        ruleForm.setRuleBasis(first);
        //获取对账规则信息
        List<AcrcFormRuleItem> ruleItemList = ruleItemService.queryRuleItemByBusId(businessId);
        if (CollUtil.isNotEmpty(ruleItemList)) {
            ruleItemList.forEach(item -> item.setId(null));
            ruleForm.setRuleItemList(ruleItemList);
        }
        //获取账单时间，推送时间信息
        List<AcrcFormRuleTime> pushTimes = ruleTimeService.queryPushTimeByBusId(businessId);
        if (CollUtil.isNotEmpty(pushTimes)) {
            pushTimes.forEach(item -> item.setId(null));
        }
        ruleForm.setPushTimes(pushTimes);
        List<AcrcFormRuleTime> billTimes = ruleTimeService.queryBillTimeByBusId(businessId);
        if (CollUtil.isNotEmpty(billTimes)) {
            billTimes.forEach(item -> item.setId(null));
        }
        ruleForm.setBillTimes(billTimes);
        return ruleForm;
    }

    @Slave
    @Override
    public List<AcrcFormRuleContactsDTO> querySalesMan(String salesOrg, String bu, String customer) {
        List<AcrcFormRuleContactsDTO> list = new ArrayList<>();
        //按销售组织，事业部，客户，查询生效的对账规则的业务单号
        List<AcrcFormRuleBasis> ruleBasisList = ruleBasisService.list(
                new LambdaQueryWrapper<AcrcFormRuleBasis>()
                        .eq(StringUtils.isNotEmpty(salesOrg), AcrcFormRuleBasis::getSalesOrg, salesOrg)
                        .eq(StringUtils.isNotEmpty(bu), AcrcFormRuleBasis::getBu, bu)
                        .eq(StringUtils.isNotEmpty(customer), AcrcFormRuleBasis::getCustomer, customer)
                        .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                        .select(AcrcFormRuleBasis::getBusinessId));
        if (CollUtil.isNotEmpty(ruleBasisList)) {
            //从集团中提取业务编号
            List<String> idList = ruleBasisList.stream().map(AcrcFormRuleBasis::getBusinessId).toList();
            //查询业务员
            QueryWrapper<AcrcFormRuleContacts> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("distinct contacts_emp_id, contacts_name, contacts_phone ")
                    .lambda().in(AcrcFormRuleContacts::getBusinessId, idList)
                    .eq(AcrcFormRuleContacts::getContactsType, AcrcRuleConstant.RULE_CONTACTS_TYPE_SALESMAN);
            List<AcrcFormRuleContacts> ruleContactList = ruleContactsService.list(queryWrapper);
            if (CollUtil.isNotEmpty(ruleContactList)) {
                ruleContactList.forEach(item ->
                        list.add(
                                new AcrcFormRuleContactsDTO(
                                        item.getContactsEmpId(),
                                        item.getContactsName(),
                                        item.getContactsPhone())));
            }
        }
        return list;
    }

    @Slave
    @Override
    public List<EmplInfoDTO> queryEmplInfo(String bukrs, String emplInfo) {
        List<EmplInfoDTO> dtoList = new ArrayList<>();
        SysUser sysUser = new SysUser();
        sysUser.setBukrs(bukrs);
        if (Validator.hasChinese(emplInfo)) {
            sysUser.setUserFullName(emplInfo);
        } else if (StringUtils.isNumeric(emplInfo)) {
            sysUser.setUserHrId(emplInfo);
        } else {
            sysUser.setUserName(emplInfo);
        }
        List<SysUser> list = acrcMdmService.querySysUserByBukrs(sysUser);
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(item ->
                    dtoList.add(new EmplInfoDTO(item.getUserName(), item.getUserFullName(), item.getPhonenumber()))
            );
        }
        return dtoList;
    }

    /**
     * 转换上传过来的excel文件
     *
     * @param: basisList
     * @param: contactsList
     * @param: invoiceList
     * @param: caList
     * @return:
     * @Author: guof
     * @CreateAt: 2024年1月9日14:12:07
     */
    @Override
    public List<AcrcRuleForm> integrationRuleForm(List<RuleBasisExcelDTO> basisList,
                                                  List<RuleContactsExcelDTO> contactsList,
                                                  List<RuleInvoiceExcelDTO> invoiceList,
                                                  List<RuleCaExcelDTO> caList) {
        List<AcrcRuleForm> ruleFormList = new ArrayList<>();
        // 以：销售组织，事业部，客户编码为key，对数据进行分组
        Map<String, List<RuleContactsExcelDTO>> contactMap = contactsList.stream().collect(
                Collectors.groupingBy(item -> genRuleKey(item.getSalesOrg(), item.getBu(), item.getCustomer())));

        Map<String, List<RuleInvoiceExcelDTO>> invoiceMap = invoiceList.stream().collect(
                Collectors.groupingBy(item -> genRuleKey(item.getSalesOrg(), item.getBu(), item.getCustomer())));

        Map<String, List<RuleCaExcelDTO>> caMap = caList.stream().collect(
                Collectors.groupingBy(item -> genRuleKey(item.getSalesOrg(), item.getBu(), item.getCustomer())));
        // 由于规则数据比较少，查询已生效的所有规则数据，并根据销售组织，事业部，客户编码为key分组业务单号
        Map<String, String> existentRuleMap = ruleBasisService.list(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                        .select(AcrcFormRuleBasis::getBusinessId, AcrcFormRuleBasis::getSalesOrg, AcrcFormRuleBasis::getBu, AcrcFormRuleBasis::getCustomer)
                        .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A))
                .stream()
                .collect(Collectors.
                        toMap(item -> genRuleKey(item.getSalesOrg(), item.getBu(), item.getCustomer()),
                                AcrcFormRuleBasis::getBusinessId,
                                (key1, key2) -> key1));
        //从客户销售试图查询销售办事处
        List<CustomerSaleDeptDTO> saleDeptFilterList = basisList.stream()
                .map(m -> {
                    CustomerSaleDeptDTO saleDeptDTO = new CustomerSaleDeptDTO();
                    saleDeptDTO.setSalesOrg(m.getSalesOrg());
                    saleDeptDTO.setCustomer(m.getCustomer());
                    saleDeptDTO.setBu(m.getBu());
                    return saleDeptDTO;
                }).distinct().toList();
        List<CustomerSaleDeptDTO> saleDeptList = this.querySaleDepartment(saleDeptFilterList);
        // 转换数据
        //红字发票物料分摊要求
        Map<String, Long> cfgCreditInvoiceMap = new HashMap<>();
        List<String> cfgCreditInvoiceNameList = basisList.stream().map(RuleBasisExcelDTO::getCreditInvoiceMrtlRequestTxt).filter(StringUtils::isNotEmpty).distinct().toList();
        if(CollUtil.isNotEmpty(cfgCreditInvoiceNameList)){
            List<CfgCreditInvoiceMrtlAllocation> tempList = cfgCreditInvoiceMrtlAllocationService.list(new LambdaQueryWrapper<CfgCreditInvoiceMrtlAllocation>()
                    .and(wapper -> ListUtil.partition(cfgCreditInvoiceNameList, 1000)
                            .forEach(subList -> wapper.or().in(CfgCreditInvoiceMrtlAllocation::getCfgName, subList))));
            cfgCreditInvoiceMap.putAll(tempList.stream()
                    .collect(Collectors.toMap(CfgCreditInvoiceMrtlAllocation::getCfgName, CfgCreditInvoiceMrtlAllocation::getId)));
        }
        basisList.forEach(item -> {
            if (StringUtils.isEmpty(item.getSalesOrg())
                    || StringUtils.isEmpty(item.getBu())
                    || StringUtils.isEmpty(item.getCustomer())) {
                return;
            }
            //基础信息
            AcrcRuleForm ruleForm = ruleBasisService.convertRuleForm(item, cfgCreditInvoiceMap);
            //根据销售组织和事业部将saleDeptList中的销售办事处赋值给basisList的元素中
            if (CollUtil.isNotEmpty(saleDeptList)) {
                saleDeptList.stream()
                        .filter(f -> StringUtils.equals(f.getSalesOrg(), item.getSalesOrg())
                                && StringUtils.equals(f.getCustomer(), item.getCustomer()))
                        .findFirst()
                        .ifPresent(dto -> {
                            ruleForm.setSaleDepartment(dto.getSaleDepartment());
                            //有按照销售办事处的code缓存，所以放在循环中处理了
                            ruleForm.setSaleDepartmentTxt(acrcMdmService.getCustomerSaleOfficeName(dto.getSaleDepartment()));
                        });
            }
            //对账规则-已经在转换时处理
            //推送时间
            List<AcrcFormRuleTime> pushTimesList = ruleTimeService.generateRuleTime(item.getPustTime(), null, AcrcRuleConstant.ACRC_RULE_PUSH_TIME);
            ruleForm.setPushTimes(pushTimesList);
            //账单时间
            List<AcrcFormRuleTime> billTimesList = ruleTimeService.generateRuleTime(item.getBillTime(), item.getSettlementPeriod(), AcrcRuleConstant.ACRC_RULE_BILL_TIME);
            ruleForm.setBillTimes(billTimesList);
            // 增加交票时间 USER STORY 137645 TASK 138420
            ruleForm.setSubmitInvoiceTimes(ruleTimeService.generateRuleTime(item.getSubmitInvoiceTimes(), null, AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME));
            String ruleKey = genRuleKey(item.getSalesOrg(), item.getBu(), item.getCustomer());
            //开票信息
            if (invoiceMap.containsKey(ruleKey)) {
                List<RuleInvoiceExcelDTO> invoiceExcelDtos = invoiceMap.get(ruleKey);
                if (CollUtil.isNotEmpty(invoiceExcelDtos)) {
                    RuleInvoiceExcelDTO first = invoiceExcelDtos.getFirst();
                    ruleBasisService.convertRuleFormInvoice(ruleForm, first);
                }
            }
            if (contactMap.containsKey(ruleKey)) {
                List<RuleContactsExcelDTO> dtoList = contactMap.get(ruleKey);
                ruleForm.setSalesMan(ruleContactsService.generateSalesManContacts(dtoList));
                ruleForm.setCustomContactors(ruleContactsService.generateCustomContacts(dtoList));
            }
            if (caMap.containsKey(ruleKey)) {
                ruleForm.setRuleCaList(ruleCaService.generateRuleCa(caMap.get(ruleKey)));
            }
            // 校验是否已存在生效数据
            // 根据销售组织，事业部和客户编码查询生效单据号
            if (existentRuleMap.containsKey(ruleKey)) {
                log.info("已存在生效数据，ruleKey{}.业务单号：{}", ruleKey, existentRuleMap.get(ruleKey));
                ruleForm.setUsedBusId(existentRuleMap.get(ruleKey));
                ruleForm.setBusinessType(AcrcRuleConstant.BUS_TYPE_MODIFY);
            }
            ruleFormList.add(ruleForm);
        });
        return ruleFormList;
    }

    @Override
    public List<CustomerKkberDTO> queryCustomerKkber(String salesOrg, String customer, String bu) {
        List<CustomerKkberDTO> list = acrcMdmService.queryCustomerKkber(salesOrg, customer, bu);
        if (CollUtil.isNotEmpty(list)) {
            //592 添加订单渠道
            MdmCustomerSales custSalesData = BatchFormUtils.queryMdmCustSales(
                    salesOrg, BatchFormUtils.getBukrsByVkorg(salesOrg), customer, bu);
            if (ObjectUtil.isNotNull(custSalesData)) {
                String orderChannel = custSalesData.getKonda();
                String orderChannelTxt = AcrcRuleUtil.queryOrderChannelDesc(orderChannel);
                list.forEach(item -> {
                    item.setOrderChannel(orderChannel);
                    item.setOrderChannelTxt(orderChannelTxt);
                });
            }
        }
        return list;
    }

    /**
     * @MethodName: initDictData
     * @Description: 加载字典码数据
     * @Author: guofeng5
     * @Date: 2023/12/28 13:26
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     */
    @Override
    public AcrcDictData initDictData() {
        AcrcDictData dictData = new AcrcDictData();
        //加载是否 acrc_yes_no
        dictData.setSysYesNoList(acrcMdmService.loadDictNumData(DictConstant.ACRC_YES_NO));
        //加载对账信息来源
        dictData.setBalanceAccountSourceList(acrcMdmService.loadDictData(DictConstant.BALANCE_ACCOUNT_SOURCE));
        //对账类型
        dictData.setBalanceAccountTypeList(acrcMdmService.loadDictData(DictConstant.BALANCE_ACCOUNT_TYPE));
        //对账数量比较
        dictData.setBalanceCompareNumberTypeList(acrcMdmService.loadDictData(DictConstant.BALANCE_COMPARE_NUMBER_TYPE));
        //对账金额比较
        dictData.setBalanceCompareAmountTypeList(acrcMdmService.loadDictData(DictConstant.BALANCE_COMPARE_AMOUNT_TYPE));
        //pgi日期
        dictData.setPgiDayList(acrcMdmService.loadDictData(DictConstant.PGI_DAY));
        //收票容差类型
        dictData.setTicketToleranceTypeList(acrcMdmService.loadDictData(DictConstant.TICKET_TOLERANCE_TYPE));
        //收票容差维度
        dictData.setTicketToleranceConditionList(acrcMdmService.loadDictData(DictConstant.TICKET_TOLERANCE_CONDITION));
        //开票方式
        dictData.setInvoiceMethodList(acrcMdmService.loadDictData(DictConstant.INVOICE_METHOD));
        //限量单位
        dictData.setLimitUnitList(acrcMdmService.loadDictData(DictConstant.LIMIT_UNIT));
        //是否需录票
        dictData.setIsNeedTicketRecordingList(acrcMdmService.loadDictNumData(DictConstant.IS_NEED_TICKET_RECORDING));
        //回款明细信息来源
        dictData.setInforSourcesList(acrcMdmService.loadDictData(DictConstant.INFOR_SOURCES));
        //清账方式
        dictData.setCaList(acrcMdmService.loadDictData(DictConstant.CAM));
        //开票类型
        dictData.setInvoiceTypeList(acrcMdmService.loadDictData(DictConstant.INVOICE_TYPE));
        //对账规则
        dictData.setRuleItemList(acrcMdmService.loadDictData(DictConstant.BALANCE_ACCOUNT_RULE));
        //单张发票合并规则
        dictData.setSingleInvoiceMerge(acrcMdmService.loadDictData(DictConstant.SINGLE_INVOICE_MERGE));
        //发票行项目合并规则
        dictData.setItemsInvoiceMerge(acrcMdmService.loadDictData(DictConstant.ITEMS_INVOICE_MERGE));
        //单张发票拆分规则
        dictData.setSingleInvoiceSplit(acrcMdmService.loadDictData(DictConstant.SINGLE_INVOICE_SPLIT));
        //所有事业部
        dictData.setBuList(acrcMdmService.queryAllBu());
        //加载销售组织
        dictData.setVkorgList(initVkorgInfo());
        //发票备注
        dictData.setInvoiceNotes(acrcMdmService.loadDictData(DictConstant.INVOICE_NOTES));
        //交票附件类型
        dictData.setTicketAttachmentType(acrcMdmService.loadDictData(DictConstant.TICKET_ATTACHMENT_TYPE));
        return dictData;
    }

    /**
     * 按人员权限加载公司代码，销售组织
     *
     * @return:
     */
    private List<VkorgDTO> initVkorgInfo() {
        return acrcMdmService.queryVkorgBukrsInfo().values().stream().toList();
    }

    @Slave
    @Override
    public Map<String, AcrcFormRuleCa> queryInfoSource(String vkorg, String kunnr, List<String> kkberList) {
        Map<String, AcrcFormRuleCa> kkberMap = new HashMap<>();
        //按销售组织，客户号，查询智能对账系统配置生效的业务单号
        List<AcrcFormRuleBasis> list = ruleBasisService.list(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                .eq(AcrcFormRuleBasis::getSalesOrg, vkorg)
                .eq(AcrcFormRuleBasis::getCustomer, kunnr)
                .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                .select(AcrcFormRuleBasis::getBusinessId));
        if (CollUtil.isEmpty(list)) {
            return kkberMap;
        }
        //按业务单号查询信贷范围与回款明细信息来源
        List<String> busIdList = list.stream().map(AcrcFormRuleBasis::getBusinessId).toList();
        List<AcrcFormRuleCa> caList = ruleCaService.list(new LambdaQueryWrapper<AcrcFormRuleCa>()
                .in(AcrcFormRuleCa::getBusinessId, busIdList)
                .in(AcrcFormRuleCa::getKkber, kkberList));
        if (CollUtil.isEmpty(caList)) {
            return kkberMap;
        }
        // 补充描述：账期控制类型描述
        Map<String, String> avCreditMap = acrcMdmService.loadDictDataMap(DictConstant.AR01_KUNNR_ATTR);
        caList.forEach(item -> item.setAvCreditTxt(avCreditMap.get(item.getAvCredit())));
        //返回信贷范围与回款明细信息来源
        caList.forEach(item -> kkberMap.put(item.getKkber(), item));
        return kkberMap;
    }

    @Override
    public Map convertExportData(AcrcRuleForm ruleForm) {
        Map exportMap = new LinkedHashMap<>();
        //整合基础数据信息
        List<RuleBasisExcelDTO> list = new ArrayList<>();
        list.add(ruleBasisService.exportConvertRuleBasis(ruleForm));
        exportMap.put("对账", list);
        //整合联系人信息
        exportMap.put("联系人信息", ruleContactsService.exportConvertRuleInvoice(ruleForm));
        //整合开票数据信息
        List<RuleInvoiceExcelDTO> invoiceList = new ArrayList<>();
        invoiceList.add(ruleBasisService.exportConvertRuleInvoice(ruleForm));
        exportMap.put("开票", invoiceList);
        List<RuleCaExcelDTO> caList = ruleCaService.exportConvertRuleCa(ruleForm);
        exportMap.put("清账", caList);
        return exportMap;
    }

    @Override
    public Map<String, Map<String, AcrcFormRuleBasis>> convertCustomerBukrsInfo(String kunnr, String name, String konzs, List<MdmCustomerCompany> companies) {
        Map<String, Map<String, AcrcFormRuleBasis>> bukrsMap = new HashMap<>();
        //获取客户账户备注与开票类型的转换关系
        Map<String, String> invoiceTypeMap = acrcMdmService.loadDictDataMap(DictConstant.CONVERT_INVOICE_TYPE);
        //赋值客户号，客户名称，公司代码，集团，开票类型
        companies.forEach(item -> {
            String bukrs = item.getBukrs();
            AcrcFormRuleBasis ruleForm = new AcrcFormRuleBasis();
            ruleForm.setCustomer(kunnr);//客户号
            ruleForm.setCustomerTxt(name);//客户名称
            ruleForm.setGrpDesc(konzs);//集团
            ruleForm.setBukrs(bukrs);//公司代码
            //sperr 对公司代码过帐冻结 (0:正常;1:删除)
            if (1 == item.getSperr()) {
                ruleForm.setRuleStatus(AcrcRuleConstant.RULE_STATUS_D);
            }
            //开票类型
            if (invoiceTypeMap.containsKey(item.getKverm())) {
                ruleForm.setInvoiceType(invoiceTypeMap.get(item.getKverm()));
            }
            //保存客户号与智能对账配置关系
            Map<String, AcrcFormRuleBasis> kunnrMap = new HashMap<>();
            if (bukrsMap.containsKey(bukrs)) {
                kunnrMap = bukrsMap.get(item.getBukrs());
            }
            kunnrMap.put(kunnr, ruleForm);
            bukrsMap.put(bukrs, kunnrMap);
        });
        return bukrsMap;
    }

    @Override
    public Map<String, Map<String, String>> convertBukrSpartBuMap(List<MdmCustomerArea> customerAreasList) {
        //通过信贷范围，获取公司代码下产品组与事业部的映射关系
        //获取所有信贷范围
        List<String> kkberList = customerAreasList.stream().map(MdmCustomerArea::getKkber).distinct().toList();
        Map<String, List<MdmSapSalesLine>> kkberByBuMap = acrcMdmService.queryYlineByKkber(kkberList);
        //Map结构Map<公司代码, Map<产品线, 事业部>>
        Map<String, Map<String, String>> bukrsByBuMap = new HashMap<>();
        customerAreasList.forEach(item -> {
            String kkber = item.getKkber();
            if (kkberByBuMap.containsKey(kkber)) {
                List<MdmSapSalesLine> salesLine = kkberByBuMap.get(kkber);
                Map<String, String> spartBuMap = new HashMap<>();
                salesLine.forEach(salesLineItem -> spartBuMap.put(salesLineItem.getSpart(), salesLineItem.getYline()));
                bukrsByBuMap.put(item.getBukrs(), spartBuMap);
            }
        });
        return bukrsByBuMap;
    }

    @Override
    public List<AcrcFormRuleBasis> convertCustomerSalesInfo(List<MdmCustomerSales> customerSalesList,
                                                            Map<String, Map<String, AcrcFormRuleBasis>> bukrsMap, Map<String, Map<String, String>> bukrsByBuMap, String kunnr) {
        List<AcrcFormRuleBasis> acrcRuleFormList = new ArrayList<>();
        //封装销售组织与客户
        //获取销售组织与公司代码的映射关系
        Map<String, VkorgDTO> vkorgDTOMap = acrcMdmService.queryVkorgBukrsInfo();
        //加载所有事业部
        Map<String, String> buMap = acrcMdmService.queryBuMap();
        //公司维度赋值客户号，客户名称，公司代码，集团，开票类型
        //销售组织维度赋值销售组织代码，销售组织名称，公司名称，所属系统，事业部，事业部描述
        customerSalesList.forEach(item -> {
            String vkorg = item.getVkorg();
            VkorgDTO dto = vkorgDTOMap.get(vkorg);
            if (ObjectUtil.isNotNull(dto) && CollUtil.isNotEmpty(bukrsMap) && bukrsMap.containsKey(dto.getBukrs())) {
                Map<String, AcrcFormRuleBasis> kunnrMap = bukrsMap.get(dto.getBukrs());
                if (CollUtil.isNotEmpty(kunnrMap) && kunnrMap.containsKey(kunnr)) {
                    AcrcFormRuleBasis temp = kunnrMap.get(kunnr);
                    AcrcFormRuleBasis acrcRuleForm = new AcrcFormRuleBasis();
                    BeanUtil.copyProperties(temp, acrcRuleForm);
                    acrcRuleForm.setSalesOrg(vkorg);
                    acrcRuleForm.setBukrsTxt(dto.getBukrsTxt());
                    acrcRuleForm.setSalesOrgTxt(dto.getVkorgTxt());
                    acrcRuleForm.setSysCode(item.getKdgrp());
                    if (CollUtil.isNotEmpty(bukrsByBuMap) && bukrsByBuMap.containsKey(acrcRuleForm.getBukrs())) {
                        Map<String, String> spartBuMap = bukrsByBuMap.get(acrcRuleForm.getBukrs());
                        if (CollUtil.isNotEmpty(spartBuMap) && spartBuMap.containsKey(item.getSpart())) {
                            String bu = spartBuMap.get(item.getSpart());
                            if (CollUtil.isNotEmpty(buMap) && buMap.containsKey(bu)) {
                                acrcRuleForm.setBu(bu);
                                acrcRuleForm.setBuTxt(buMap.get(bu));
                                acrcRuleFormList.add(acrcRuleForm);
                            }
                        }
                    }
                }
            }
        });
        return acrcRuleFormList;
    }

    @Slave
    @Override
    public List<AcrcFormRuleBasis> queryExistAcrcRule(List<String> customerList) {
        return ruleBasisService.list(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                .in(AcrcFormRuleBasis::getCustomer, customerList)
                .select(AcrcFormRuleBasis::getId,
                        AcrcFormRuleBasis::getSalesOrg,
                        AcrcFormRuleBasis::getBu,
                        AcrcFormRuleBasis::getCustomer,
                        AcrcFormRuleBasis::getGrpDesc,
                        AcrcFormRuleBasis::getSysCode,
                        AcrcFormRuleBasis::getInvoiceType,
                        AcrcFormRuleBasis::getRuleStatus));

    }

    @Slave
    @Override
    public List<AcrcFormRuleModifyLog> queryModifyLog(String businessId) {
        return modifyLogService.list(new LambdaQueryWrapper<AcrcFormRuleModifyLog>().eq(AcrcFormRuleModifyLog::getBusinessId, businessId));
    }

    /**
     * 生成智能对账系统配置key
     *
     * @param: salesOrg
     * @param: bu
     * @param: customer
     * @return:
     */
    @Override
    public String genRuleKey(String salesOrg, String bu, String customer) {
        return String.format("%s-%s-%s",
                StringUtils.trimToEmpty(salesOrg),
                StringUtils.trimToEmpty(bu),
                StringUtils.trimToEmpty(customer));
    }

    @Override
    public List<ReturnMsg> synRuleToSap(List<String> busIdList) {
        List<ReturnMsg> list = new ArrayList<>();
        if (CollUtil.isEmpty(busIdList)) {
            log.error("同步智能对账系统配置信息时，业务单号不能为空");
            ReturnMsg msg = new ReturnMsg();
            msg.setEmType(StacConstant.COMM_RESULT_E);
            msg.setEmMsg(MessageUtil.getMessage(StacConstant.DELIMITER, AcrcRuleConstant.BUSINESS_ID, AcrcRuleConstant.CAN_NOT_EMPTY));
            list.add(msg);
            return list;
        }

        //按业务单号，获取需要同步至SAP的智能对账系统配置数据
        List<AcrcFormRuleBasis> ruleBasisList = ruleBasisService.querySynRuleBasis(busIdList);
        if (CollUtil.isEmpty(ruleBasisList)) {
            log.error("按业务单号" + busIdList + "未查询到智能对账系统配置数据信息");
            ReturnMsg msg = new ReturnMsg();
            msg.setEmType(StacConstant.COMM_RESULT_E);
            //按业务单号busIdList未查询到智能对账系统配置数据信息
            msg.setEmMsg(MessageUtil.getMessage(StacConstant.DELIMITER, AcrcRuleConstant.BUSINESS_ID, AcrcRuleConstant.NOT_FOUND));
            list.add(msg);
            return list;
        }
        //获取请求地址
        String uri = acrcMdmService.getEsbAddress(AcrcMuleRequestUriConstant.MULE_ACRC_SYN_RULE);
        List<ItQzfs> itQzfs = ruleCaService.querySynRuleCam(ruleBasisList);
        //转换成接口结构
        RuleSynSap synSap = new RuleSynSap();
        //同步智能对账系统配置规则，联系人信息
        synSap.setItKpgz(ruleBasisService.convertSynRuleBasis(ruleBasisList, busIdList, itQzfs));
        synSap.setItQzfs(null);
        synSap.setItKppl(null);
        synSap.setItKhlxfs(ruleContactsService.querySynRuleContacts(ruleBasisList));
        list.add(sendAcrcRuleInfo(uri, synSap));
        //同步清账方式
        if (CollUtil.isNotEmpty(itQzfs)) {
            itQzfs.forEach(item -> item.setTriggerProcess(""));
            synSap.setItKpgz(null);
            synSap.setItQzfs(itQzfs);
            synSap.setItKppl(null);
            synSap.setItKhlxfs(null);
            list.add(sendAcrcRuleInfo(uri, synSap));
        }
        //同步开票频率目前没有开票频率，暂时不推送
        return list;
    }

    @Override
    public List<ReturnMsg> syncRuleToPyt(String businessId) {
        List<ReturnMsg> list = new ArrayList<>();
        if (StringUtils.isEmpty(businessId)) {
            log.error("同步智能对账系统配置信息至票易通时，业务单号不能为空");
            ReturnMsg msg = new ReturnMsg();
            msg.setEmType(StacConstant.COMM_RESULT_E);
            msg.setEmMsg(MessageUtil.getMessage(StacConstant.DELIMITER, AcrcRuleConstant.BUSINESS_ID, AcrcRuleConstant.CAN_NOT_EMPTY));
            list.add(msg);
            return list;
        }

        AcrcRuleForm ruleForm = SpringUtils.getAopProxy(this).queryRuleFormById(businessId);
        if (ObjectUtil.isEmpty(ruleForm)) {
            log.error("按业务单号" + businessId + "未查询到智能对账系统配置数据信息");
            ReturnMsg msg = new ReturnMsg();
            msg.setEmType(StacConstant.COMM_RESULT_E);
            //按业务单号busIdList未查询到智能对账系统配置数据信息
            msg.setEmMsg(MessageUtil.getMessage(StacConstant.DELIMITER, AcrcRuleConstant.BUSINESS_ID, AcrcRuleConstant.NOT_FOUND));
            list.add(msg);
            return list;
        }

        //调用票易通JC00010-开票规则新增接口
        InvoiceRuleReq request = convertInvoiceRuleReq(ruleForm);
        invoicePlateFormService.createInvoiceRule(request);
        ReturnMsg msg = new ReturnMsg();
        msg.setEmType(StacConstant.COMM_RESULT_S);
        //按业务单号busIdList未查询到智能对账系统配置数据信息
        msg.setEmMsg("同步智能对账系统配置信息至票易通完成！");
        list.add(msg);
        return list;
    }

    @Override
    public List<ReturnMsg> syncRuleStatusToPyt(String businessId, Integer status) {
        List<ReturnMsg> list = new ArrayList<>();
        if (StringUtils.isEmpty(businessId)) {
            log.error("同步智能对账系统配置状态至票易通时，业务单号不能为空");
            ReturnMsg msg = new ReturnMsg();
            msg.setEmType(StacConstant.COMM_RESULT_E);
            msg.setEmMsg(MessageUtil.getMessage(StacConstant.DELIMITER, AcrcRuleConstant.BUSINESS_ID, AcrcRuleConstant.CAN_NOT_EMPTY));
            list.add(msg);
            return list;
        }
        if (!Objects.equals(status, 0) && !Objects.equals(status, 1)) {
            log.error("同步智能对账系统配置状态至票易通时，目标状态不合法，businessId:{}, status:{}", businessId, status);
            ReturnMsg msg = new ReturnMsg();
            msg.setEmType(StacConstant.COMM_RESULT_E);
            msg.setEmMsg("状态参数不合法，仅支持1-启用，0-停用");
            list.add(msg);
            return list;
        }

        AcrcRuleForm ruleForm = SpringUtils.getAopProxy(this).queryRuleFormById(businessId);
        if (ObjectUtil.isEmpty(ruleForm)) {
            log.error("按业务单号{}未查询到智能对账系统配置数据信息", businessId);
            ReturnMsg msg = new ReturnMsg();
            msg.setEmType(StacConstant.COMM_RESULT_E);
            msg.setEmMsg(MessageUtil.getMessage(StacConstant.DELIMITER, AcrcRuleConstant.BUSINESS_ID, AcrcRuleConstant.NOT_FOUND));
            list.add(msg);
            return list;
        }

        try {
            // 1) 先调用5.43查询票易通规则ID
            InvoiceRuleQueryReq queryReq = convertInvoiceRuleQueryReq(ruleForm);
            InvoiceRuleQueryRes queryRes = invoicePlateFormService.querySellerUnifiedRule(queryReq);
            List<InvoiceRuleItemRes> ruleItems = ObjectUtil.isNull(queryRes) ? Collections.emptyList() : queryRes.getData();
            if (CollUtil.isEmpty(ruleItems)) {
                log.error("票易通5.43查询未返回可用规则，businessId:{}", businessId);
                ReturnMsg msg = new ReturnMsg();
                msg.setEmType(StacConstant.COMM_RESULT_E);
                msg.setEmMsg("票易通5.43未查询到可变更的规则数据");
                list.add(msg);
                return list;
            }

            // 2) 再按5.44入参调用启用/停用
            List<String> ids = ruleItems.stream()
                    .map(InvoiceRuleItemRes::getId)
                    .filter(Objects::nonNull)
                    .map(String::valueOf)
                    .distinct()
                    .toList();
            if (CollUtil.isEmpty(ids)) {
                log.error("票易通5.43返回数据不包含规则ID，businessId:{}", businessId);
                ReturnMsg msg = new ReturnMsg();
                msg.setEmType(StacConstant.COMM_RESULT_E);
                msg.setEmMsg("票易通5.43返回规则ID为空，无法调用5.44");
                list.add(msg);
                return list;
            }

            InvoiceRuleStatusChangeReq statusReq = new InvoiceRuleStatusChangeReq();
            statusReq.setIds(ids);
            statusReq.setStatus(status);
            boolean success = invoicePlateFormService.changeSellerUnifiedRuleStatus(statusReq);
            if (!success) {
                ReturnMsg msg = new ReturnMsg();
                msg.setEmType(StacConstant.COMM_RESULT_E);
                msg.setEmMsg("票易通5.44状态变更失败");
                list.add(msg);
                return list;
            }

            ReturnMsg msg = new ReturnMsg();
            msg.setEmType(StacConstant.COMM_RESULT_S);
            msg.setEmMsg("同步智能对账系统配置状态至票易通完成！");
            list.add(msg);
            return list;
        } catch (Exception e) {
            log.error("同步智能对账系统配置状态至票易通异常，businessId:{}, status:{}", businessId, status, e);
            ReturnMsg msg = new ReturnMsg();
            msg.setEmType(StacConstant.COMM_RESULT_E);
            msg.setEmMsg("同步智能对账系统配置状态至票易通异常:" + e.getMessage());
            list.add(msg);
            return list;
        }
    }

    @Override
    public List<ReturnMsg> syncRuleStatusToPytByBatch(List<String> pytRuleIdList, Integer status) {
        List<ReturnMsg> list = new ArrayList<>();
        if (CollUtil.isEmpty(pytRuleIdList)) {
            log.error("批量同步智能对账系统配置状态至票易通时，规则ID列表不能为空");
            ReturnMsg msg = new ReturnMsg();
            msg.setEmType(StacConstant.COMM_RESULT_E);
            msg.setEmMsg(MessageUtil.getMessage(StacConstant.DELIMITER, AcrcRuleConstant.BUSINESS_ID, AcrcRuleConstant.CAN_NOT_EMPTY));
            list.add(msg);
            return list;
        }
        if (!Objects.equals(status, 0) && !Objects.equals(status, 1)) {
            log.error("批量同步智能对账系统配置状态至票易通时，目标状态不合法，status:{}", status);
            ReturnMsg msg = new ReturnMsg();
            msg.setEmType(StacConstant.COMM_RESULT_E);
            msg.setEmMsg("状态参数不合法，仅支持1-启用，0-停用");
            list.add(msg);
            return list;
        }

        try {
            // 按5.44入参调用启用/停用
            InvoiceRuleStatusChangeReq statusReq = new InvoiceRuleStatusChangeReq();
            statusReq.setIds(pytRuleIdList);
            statusReq.setStatus(status);
            boolean success = invoicePlateFormService.changeSellerUnifiedRuleStatus(statusReq);
            if (!success) {
                ReturnMsg msg = new ReturnMsg();
                msg.setEmType(StacConstant.COMM_RESULT_E);
                msg.setEmMsg("票易通5.44状态变更失败");
                list.add(msg);
                return list;
            }

            ReturnMsg msg = new ReturnMsg();
            msg.setEmType(StacConstant.COMM_RESULT_S);
            msg.setEmMsg("批量同步智能对账系统配置状态至票易通完成！");
            list.add(msg);
            return list;
        } catch (Exception e) {
            log.error("批量同步智能对账系统配置状态至票易通异常，pytRuleIdList:{}, status:{}", pytRuleIdList, status, e);
            ReturnMsg msg = new ReturnMsg();
            msg.setEmType(StacConstant.COMM_RESULT_E);
            msg.setEmMsg("批量同步智能对账系统配置状态至票易通异常:" + e.getMessage());
            list.add(msg);
            return list;
        }
    }

    private InvoiceRuleReq convertInvoiceRuleReq(AcrcRuleForm ruleForm){
        String bukrs = ruleForm.getBukrs();
        MdmSapBukrs bukrsInfo = acrcMdmService.queryBukrsInfo(bukrs);
        String cust = ruleForm.getCustomer();
        MdmCustomerBasic custInfo = acrcMdmService.queryCustomerBasicInfo(cust);
        Map<String, String> invoiceMethodMap = acrcMdmService.loadDictDataMap(DictConstant.INVOICE_METHOD);
        String invoiceMethod = ruleForm.getInvoiceMethod();
        String invoiceMethodTxt = invoiceMethodMap.get(invoiceMethod);

        InvoiceRuleReq req = new InvoiceRuleReq();
        req.setPurchaserTaxNo(null != custInfo ? custInfo.getStceg() : null);
        req.setSellerTaxNo(null != bukrsInfo ? bukrsInfo.getStceg() : null);
        req.setSellerOrgCode(ruleForm.getSalesOrg());
        req.setBusinessCode(ruleForm.getBu());
        req.setPurchaserNo(cust);
        req.setSellerNo(bukrs);
        //开票方式描述
        req.setOrderType(invoiceMethodTxt);

        //税票接收人邮箱拼接
        List<AcrcFormRuleContacts> custContactors = ruleForm.getCustomContactors();
        if(CollUtil.isNotEmpty(custContactors)){
            List<String> emailList = custContactors.stream().filter(item ->
                    StringUtils.isNotEmpty(item.getContactsEmail())
                    && AcrcRuleConstant.RULE_CONTACTS_TYPE_TAX_INQUIRER == NumberUtil.nullToZero(item.getContactsType())
                    && 0 == NumberUtil.nullToZero(item.getIsInquirer())
            ).map(AcrcFormRuleContacts::getContactsEmail).distinct().toList();
            if(CollUtil.isNotEmpty(emailList)){
                req.setEmails(String.join(AcrcRuleConstant.DELIMITER, emailList));
            }
        }

        req.setSms(null);
        req.setIsManualModifyInvoice(String.valueOf(NumberUtil.nullToZero(ruleForm.getManualModifyInvoice())));
        req.setIsMonthEndDebitSeparateInvoice(String.valueOf(NumberUtil.nullToZero(ruleForm.getSeparInvoice())));
        req.setInvoiceType(ruleForm.getInvoiceTypeDesc());
        return req;
    }

    /**
     * 将客户结算规则表单转换为票易通5.43查询入参。
     * @param ruleForm 客户结算规则表单
     * @return 票易通5.43查询入参
     */
    private InvoiceRuleQueryReq convertInvoiceRuleQueryReq(AcrcRuleForm ruleForm) {
        InvoiceRuleQueryReq req = new InvoiceRuleQueryReq();
        List<WhereCondition> conditions = new ArrayList<>();
        //入参：购方税号+销方税号+业务单分类：就是我们的开票方式
        String bukrs = ruleForm.getBukrs();
        MdmSapBukrs bukrsInfo = acrcMdmService.queryBukrsInfo(bukrs);
        WhereCondition cond1 = new WhereCondition();
        cond1.setConditionOP(InvoicePlateFormConstant.EQUALS);
        cond1.setField(InvoicePlateFormConstant.FIELD_SELLER_TAX_NO);
        cond1.setValue(null != bukrsInfo ? bukrsInfo.getStceg() : null);
        conditions.add(cond1);

        String cust = ruleForm.getCustomer();
        MdmCustomerBasic custInfo = acrcMdmService.queryCustomerBasicInfo(cust);
        WhereCondition cond2 = new WhereCondition();
        cond2.setConditionOP(InvoicePlateFormConstant.EQUALS);
        cond2.setField(InvoicePlateFormConstant.FIELD_BUYER_TAX_NO);
        cond2.setValue(null != custInfo ? custInfo.getStceg() : null);
        conditions.add(cond2);

        Map<String, String> invoiceMethodMap = acrcMdmService.loadDictDataMap(DictConstant.INVOICE_METHOD);
        String invoiceMethod = ruleForm.getInvoiceMethod();
        String invoiceMethodTxt = invoiceMethodMap.get(invoiceMethod);
        WhereCondition cond3 = new WhereCondition();
        cond3.setConditionOP(InvoicePlateFormConstant.EQUALS);
        cond3.setField(InvoicePlateFormConstant.FIELD_CUSTOMER_BIZ_ORDER_CATEGORY);
        cond3.setValue(invoiceMethodTxt);
        conditions.add(cond3);

        req.setConditions(conditions);
        req.setPage(null);
        req.setSorts(null);
        return req;
    }

    @Slave
    @Override
    public List<MasterData> queryRuleCustomer(String salesOrg, String bu) {
        List<MasterData> list = new ArrayList<>();
        QueryWrapper<AcrcFormRuleBasis> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("distinct customer,customer_txt");
        queryWrapper.lambda().eq(AcrcFormRuleBasis::getSalesOrg, salesOrg)
                .eq(AcrcFormRuleBasis::getBu, bu)
                .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A);
        List<AcrcFormRuleBasis> ruleBasisList = ruleBasisService.list(queryWrapper);
        if (CollUtil.isEmpty(ruleBasisList)) {
            return list;
        }
        ruleBasisList.forEach(item -> list.add(new MasterData(item.getCustomer(), item.getCustomerTxt())));
        return list;
    }

    @Slave
    @Override
    public List<AcrcFormRuleBasis> queryRuleBasis(List<String> salesOrgList) {
        List<List<String>> condition = ListUtil.partition(salesOrgList, 1000);
        LambdaQueryWrapper<AcrcFormRuleBasis> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(o -> {
            for (List<String> sales : condition) {
                o.or().in(AcrcFormRuleBasis::getSalesOrg, sales);
            }
        });
        queryWrapper.eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A);
        return ruleBasisService.list(queryWrapper);
    }

    @Override
    public CommCcpHead convertCommCcpHead(AcrcFormRuleBasis ruleForm) {
        CommCcpHead head = new CommCcpHead();
        //业务单号
        head.setBusinessId(ruleForm.getBusinessId());
        List<CommCcpHead> list = headService.list(new LambdaQueryWrapper<CommCcpHead>().eq(CommCcpHead::getBusinessId, ruleForm.getBusinessId()).select(CommCcpHead::getId));
        if (CollUtil.isNotEmpty(list) && ObjectUtil.isNotEmpty(list.getFirst())) {
            head.setId(list.getFirst().getId());
        }
        //流程类型
        head.setProcType(AcrcRuleConstant.PROC_TYPE);

        //业务类型
        head.setBusinessType(ruleForm.getBusinessType());
        if (StringUtils.isEmpty(ruleForm.getBusinessType())) {
            head.setBusinessType(AcrcRuleConstant.BUS_TYPE_NEW);
        }
        //申请人id
        head.setApplicant(ruleForm.getApplicant());
        //申请人姓名
        head.setApplicantTxt(ruleForm.getApplicantTxt());
        //申请人级别
        head.setApplicantLevel(ruleForm.getApplicantLevel());
        //申请人级别描述
        //申请人公司代码
        head.setCompany(ruleForm.getApplicantBukrs());
        //申请人公司名称
        head.setCustomerTxt(ruleForm.getApplicantBukrsTxt());
        //申请人部门id
        head.setDepartment(ruleForm.getApplicantDepartment());
        //申请人部门名称
        head.setDepartmentTxt(ruleForm.getApplicantDepartmentTxt());
        //申请人联系电话
        head.setTelNum(ruleForm.getApplicantTelNum());
        //销售组织代码
        head.setSalesOrg(ruleForm.getSalesOrg());
        //销售组织名称
        head.setSalesOrgTxt(ruleForm.getSalesOrgTxt());
        //销售组织对应公司代码
        head.setBukrs(ruleForm.getBukrs());
        //销售组织对应公司名称
        head.setBukrsTxt(ruleForm.getBukrsTxt());
        //集团
        head.setGrpDesc(ruleForm.getGrpDesc());
        //系统代码
        head.setSysCode(ruleForm.getSysCode());
        //系统描述
        head.setSysTxt(ruleForm.getSysTxt());
        //事业部代码
        head.setBu(ruleForm.getBu());
        //事业部描述
        head.setBuTxt(ruleForm.getBuTxt());
        //客户
        head.setCustomer(ruleForm.getCustomer());
        //客户描述
        head.setCustomerTxt(ruleForm.getCustomerTxt());
        head.setCreateBy(ruleForm.getApplicant());
        head.setCreateTime(DateUtils.getNowDate());
        head.setUpdateBy(ruleForm.getApplicant());
        head.setUpdateTime(DateUtils.getNowDate());
        // 开票方式编码和名称
        //开票方式
        Map<String, String> invoiceMethodMap = acrcMdmService.loadDictDataMap(DictConstant.INVOICE_METHOD);
        head.setInvoiceMethod(ruleForm.getInvoiceMethod());
        head.setInvoiceMethodTxt(invoiceMethodMap.get(ruleForm.getInvoiceMethod()));
        return head;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchFreeze(List<RuleBasisExcelDTO> ruleBasisList) {
        List<RuleBasisExcelDTO> list = ruleBasisList.stream()
                .filter(item -> StringUtils.isNotEmpty(item.getSalesOrg()) &&
                        StringUtils.isNotEmpty(item.getBu()) &&
                        StringUtils.isNotEmpty(item.getCustomer()) &&
                        AcrcRuleConstant.RULE_STATUS_D.equalsIgnoreCase(item.getRuleStatus()))
                .toList();
        if (CollUtil.isEmpty(list)) {
            log.error("需要冻结的数据，销售组织，事业产，客户，冻结状态不能为空");
            return false;
        }
        List<String> busIdList = ruleBasisService.queryBusIdByRuleKey(list);
        if (CollUtil.isNotEmpty(busIdList)) {
            markDeletionAcrcRule(busIdList);
            //分批次将数据同步至SAP
            String systemParam = acrcMdmService.getSystemParam(AcrcRuleConstant.SYN_CUST_RULE_TO_SAP_MAX_SIZE);
            int maxSize = 30;
            if (StringUtils.isNumeric(systemParam)) {
                maxSize = Integer.parseInt(systemParam);
            }
            List<List<String>> busIdLists = ListUtil.partition(busIdList, maxSize);
            busIdLists.forEach(this::synRuleToSap);
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R referenceStartProcess(String businessId, List<RuleAvCreditDto> upCaData) {
        boolean updateCa = CollUtil.isNotEmpty(upCaData);
        // 表头数据根据数据AcrcFormRuleBasis做转换
        // 获取后台账号
        MasterData backendAccount = BatchFormUtils.getBackendAccount();
        String userId = backendAccount.getValue();
        String userName = backendAccount.getLabel();
        // 查询对账规则数据
        AcrcRuleForm acrcRuleForm = queryRuleFormById(businessId);
        // 生成新的业务单号
        String newBusinessId = acrcMdmService.genBusinessId(acrcRuleForm.getBukrs(), AcrcRuleConstant.PROC_TYPE);
        // 智能对账系统配置封装Bean信息
        // 变更的单据号
        acrcRuleForm.setUsedBusId(businessId);
        // 公共表字段信息
        AcrcFormRuleBasis ruleBasis = new AcrcFormRuleBasis();
        BeanUtils.copyBeanProp(ruleBasis, acrcRuleForm);
        // 清空id
        ruleBasis.setId(null);
        // 附件数量ID和附件数量
        ruleBasis.setTicketAttachmentId(null);
        ruleBasis.setTicketAttachmentNum(0);
        //设置业务单号
        ruleBasis.setBusinessId(newBusinessId);
        //补充事业部描述
        ruleBasis.setBuTxt(acrcMdmService.queryBuTxt(ruleBasis.getBu()));
        //补充系统描述
        ruleBasis.setSysTxt(acrcMdmService.queryKdgrpTxt(ruleBasis.getSysCode()));
        ruleBasis.setApplicant(userId);
        ruleBasis.setApplicantTxt(userName);
        ruleBasis.setCreateBy(userId);
        ruleBasis.setUpdateBy(userId);
        //设置规则状态，默认生效
        ruleBasis.setRuleStatus(AcrcRuleConstant.RULE_STATUS_C);
        // 赋值：系统发起的相关字段
        ruleBasis.setBusinessType(AcrcRuleConstant.BUS_TYPE_MODIFY);
        //业务类型描述
        ruleBasis.setBusinessTypeTxt(processService.getBussTypeDesc(ruleBasis.getBusinessType()));
        if (updateCa) {
            // 默认赋值：remarks-备注：账期控制类型变更
            ruleBasis.setRemarks("账期控制类型变更");
        }
        ruleBasis.setApplicant(userId);
        ruleBasis.setApplicantTxt(userName);
        ruleBasis.setCreateBy(userId);
        ruleBasis.setUpdateBy(userId);
        ruleBasis.setCreateTime(null);
        ruleBasis.setUpdateTime(null);

        CommCcpHead head = convertCommCcpHead(ruleBasis);
        // 赋值表头新业务单号
        head.setBusinessId(newBusinessId);
        // 清空id，流程编码，更新单据申请人，创建人，更新人-后台账号
        head.setId(null);
        head.setFlowInstanceId(null);
        head.setApplicant(userId);
        head.setApplicantTxt(userName);
        head.setCreateBy(userId);
        head.setCreateByTxt(userName);
        head.setUpdateBy(userId);
        head.setCreateTime(null);
        head.setUpdateTime(null);
        //保存基础数据信息
        ruleBasisService.saveOrUpdate(ruleBasis);

        //保存联系人信息
        List<AcrcFormRuleContacts> ruleContactsList = new ArrayList<>();
        // 业务员数据
        CollUtil.addAll(ruleContactsList, acrcRuleForm.getSalesMan());
        // 业务联系人
        CollUtil.addAll(ruleContactsList, acrcRuleForm.getCustomContactors());
        if (CollUtil.isNotEmpty(ruleContactsList)) {
            ruleContactsList.forEach(item -> {
                item.setId(null);
                item.setBusinessId(newBusinessId);
                item.setCreateBy(userId);
                item.setUpdateBy(userId);
                item.setCreateTime(null);
                item.setUpdateTime(null);
            });
            //保存或更新数据
            ruleContactsService.saveOrUpdateBatch(ruleContactsList);
        }

        //保存对账规则信息
        List<AcrcFormRuleItem> ruleItemList = acrcRuleForm.getRuleItemList();
        if (CollUtil.isNotEmpty(ruleItemList)) {
            ruleItemList.forEach(item -> {
                item.setId(null);
                item.setBusinessId(newBusinessId);
                item.setCreateBy(userId);
                item.setUpdateBy(userId);
                item.setCreateTime(null);
                item.setUpdateTime(null);
            });
            ruleItemService.saveOrUpdateBatch(ruleItemList);
        }

        //保存账单时间，推送时间信息
        List<AcrcFormRuleTime> ruleTimeList = new ArrayList<>();
        // 推送时间
        CollUtil.addAll(ruleTimeList, acrcRuleForm.getPushTimes());
        // 账单时间
        CollUtil.addAll(ruleTimeList, acrcRuleForm.getBillTimes());
        if (CollUtil.isNotEmpty(ruleTimeList)) {
            ruleTimeList.forEach(item -> {
                item.setId(null);
                item.setBusinessId(newBusinessId);
                item.setRuleStatus(AcrcRuleConstant.RULE_STATUS_C);
                item.setCreateBy(userId);
                item.setUpdateBy(userId);
                item.setCreateTime(null);
                item.setUpdateTime(null);
            });
            ruleTimeService.saveOrUpdateBatch(ruleTimeList);
        }

        //保存清账规则信息
        List<AcrcFormRuleCa> ruleCaList = acrcRuleForm.getRuleCaList();
        if (CollUtil.isNotEmpty(ruleCaList)) {
            handleReferenceCaList(ruleCaList, upCaData, newBusinessId, userId);
            ruleCaService.saveOrUpdateBatch(ruleCaList);
        }

        // 发起流程：发起流程时，会自动保存公共表字段及流程草稿表
        processService.startProc(head);
        //数据保存成功，发起流程成功
        return R.ok(newBusinessId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleImportRuleData(List<RuleBasisExcelDTO> basisList,
                                     List<RuleContactsExcelDTO> contactsList,
                                     List<RuleInvoiceExcelDTO> invoiceList,
                                     List<RuleCaExcelDTO> caList,
                                     List<String> errorMsgList) {
        // 1，导入数据重复值校验
        log.info("导入对账规则：导入数据重复值校验");
        // 对账：按客户规则维度：销售组织+事业部+客户编码，判断是否有重复值，有报错：销售组织XX 事业部XX 客户XX  对账数据存在多行重复值
        List<String> basisErrorList = new ArrayList<>();
        List<String> contactsErrorList = new ArrayList<>();
        List<String> invoiceErrorList = new ArrayList<>();
        List<String> camErrorList = new ArrayList<>();
        int basisStartRow = 5;
        int contactsStartRow = 4;
        int invoiceStartRow = 5;
        int camStartRow = 5;
        // 校验重复值，不存在报错：第X行存在重复值
        checkRepeat(basisList, AcrcRuleConstant.RPT_DATA_TYPE_ACCOUNT, basisStartRow, basisErrorList);
        checkRepeat(invoiceList, AcrcRuleConstant.RPT_DATA_TYPE_INVOICE, invoiceStartRow, invoiceErrorList);
        checkRepeat(caList, AcrcRuleConstant.RPT_DATA_TYPE_CA, camStartRow, camErrorList);
        log.info("导入对账规则：导入数据重复值校验完成");
        // 校验规则维度是否在对账sheet页存在，不存在报错：第X行对账信息缺失
        checkMissRuleKey(basisList, contactsList, basisStartRow, contactsStartRow, "联系人信息", basisErrorList, contactsErrorList);
        checkMissRuleKey(basisList, invoiceList, basisStartRow, invoiceStartRow, "开票信息", basisErrorList, invoiceErrorList);
        checkMissRuleKey(basisList, caList, basisStartRow, camStartRow, "清账信息", basisErrorList, camErrorList);
        log.info("导入对账规则：导入数据维度校验完成");
        // 2，校验必填项和下拉选项
        // 验证是否
        Map<String, String> yesOrNoMap = acrcMdmService.loadDictDataMap(DictConstant.ACRC_YES_NO);
        // 验证对账sheet页必填项和下拉选项
        // 验证对账数据
        Map<String, String> invoiceMethodMap = getInvoiceMethodMap(invoiceList);
        try {
            checkImportBasisData(basisList, basisStartRow, basisErrorList, yesOrNoMap, invoiceMethodMap);
            // 验证联系人信息sheet页必填项和下拉选项
            checkImportContactsData(contactsList, contactsStartRow, contactsErrorList, yesOrNoMap);
            // 验证开票sheet页必填项和下拉选项
            checkImportInvoiceData(invoiceList, invoiceStartRow, invoiceErrorList, yesOrNoMap, invoiceMethodMap);
            // 验证清账sheet页必填项和下拉选项
            checkImportCamData(caList, camStartRow, camErrorList);
        } catch (Exception e) {
            log.error("导入对账规则：导入数据必填项和下拉选项校验异常：", e);
            throw new ServiceException(e.getMessage());
        }

        log.info("导入对账规则：导入数据必填项和下拉选项校验完成");

        // 分类处理错误消息
        if (CollUtil.isNotEmpty(basisErrorList)) {
            errorMsgList.add(MessageFormat.format("对账：{0}", basisErrorList));
        }
        if (CollUtil.isNotEmpty(contactsErrorList)) {
            errorMsgList.add(MessageFormat.format("联系人信息：{0}", contactsErrorList));
        }
        if (CollUtil.isNotEmpty(invoiceErrorList)) {
            errorMsgList.add(MessageFormat.format("开票：{0}", invoiceErrorList));
        }
        if (CollUtil.isNotEmpty(camErrorList)) {
            errorMsgList.add(MessageFormat.format("清账：{0}", camErrorList));
        }
        if (CollUtil.isNotEmpty(errorMsgList)) {
            return;
        }
        //整合数据：含处理生效单据
        log.info("导入对账规则：整合数据：含处理生效单据");
        List<AcrcRuleForm> acrcRuleForms = integrationRuleForm(basisList, contactsList, invoiceList, caList);
        // 补充basis数据中的开票类型
        // 销售组织-公司代码关系
        Map<String, VkorgDTO> bukrsCompanyMap = acrcMdmService.queryVkorgBukrsInfo();
        // 根据公司编码和客户编码查询客户公司数据
        ValidateList<MdmCustomerCompany> ccinput = new ValidateList<>();
        basisList.forEach(item -> {
            MdmCustomerCompany tempBean = new MdmCustomerCompany();
            VkorgDTO vkorgDTO = bukrsCompanyMap.get(item.getSalesOrg());
            if (vkorgDTO == null) {
                throw new ServiceException(MessageFormat.format("未找到销售组织{0}的公司数据", item.getSalesOrg()));
            }
            item.setBukrs(vkorgDTO.getBukrs());
            tempBean.setBukrs(vkorgDTO.getBukrs());
            tempBean.setKunnr(item.getCustomer());
            ccinput.add(tempBean);
        });
        List<MdmCustomerCompany> mdmCustomerCompanies = acrcMdmService.batchQueryCustBukrs(ccinput);
        if (CollUtil.isEmpty(mdmCustomerCompanies)) {
            throw new ServiceException("根据公司编码和客户编码查询客户公司数据失败！");
        }

        Map<String, String> mdmKvermMap = mdmCustomerCompanies.stream()
                .collect(Collectors.toMap(item -> String.join(AcrcConstant.STR_CONNECTOR, item.getBukrs(), item.getKunnr()), MdmCustomerCompany::getKverm, (v1, v2) -> v1));
        // 获取开票类型字典数据
        Map<String, String> dicKvermMap = acrcMdmService.loadDictDataMap(DictConstant.KVERM_TO_INVOICE_TYPE);
        // 赋值开票类型，并检查数据
        acrcRuleForms.forEach(ruleForm -> {
            String tempInvoiceType = dicKvermMap.get(mdmKvermMap.get(String.join(AcrcConstant.STR_CONNECTOR, ruleForm.getBukrs(), ruleForm.getCustomer())));
            if (StringUtils.isEmpty(tempInvoiceType)) {
                throw new ServiceException(MessageFormat.format("销售组织{0}，客户{1}的开票类型未定义", ruleForm.getSalesOrg(), ruleForm.getCustomer()));
            }
            ruleForm.setInvoiceType(tempInvoiceType.toUpperCase());
            checkImportRuleForm(ruleForm, basisErrorList, contactsErrorList);
        });
        if (CollUtil.isNotEmpty(basisErrorList)) {
            errorMsgList.add(MessageFormat.format("对账：{0}", basisErrorList));
        }
        if (CollUtil.isNotEmpty(contactsErrorList)) {
            errorMsgList.add(MessageFormat.format("联系人信息：{0}", contactsErrorList));
        }
        if (CollUtil.isNotEmpty(errorMsgList)) {
            return;
        }
        // 没有报错的情况下，保存规则数据
        log.info("导入对账规则：保存规则数据");
        ICcp2Service ccp2Service = SpringUtils.getBean(ICcp2Service.class);
        List<String> busIdList = new ArrayList<>();
        acrcRuleForms.forEach(ruleForm -> {
            String businessId = acrcMdmService.genBusinessId(ruleForm.getBukrs(), AcrcRuleConstant.PROC_TYPE);
            // 保存时，需要处理导入数据的变更单据
            IAcrcFormRuleService currentProxy = (IAcrcFormRuleService) AopContext.currentProxy();
            RuleResultMsg returnMsg = currentProxy.saveRuleForm(ruleForm, businessId, AcrcRuleConstant.RULE_IMPORT_DATA, null);
            if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
                busIdList.add(businessId);
            }
            // 仅新增规则时，默认同步2个月内CCP2中已开金税对账数据状态
            log.info("判断是否同步CCP2已开金税对账数据状态：单据：{}业务类型：{}", businessId, ruleForm.getBusinessType());
            if (AcrcRuleConstant.BUS_TYPE_NEW.equals(ruleForm.getBusinessType())) {
                ccp2Service.synchCcp2InvoicedMarketData(ruleForm.getSalesOrg(), ruleForm.getBu(), ruleForm.getCustomer(), null, null);
                ccp2Service.synchCcp2InvoicedSapData(ruleForm.getSalesOrg(), ruleForm.getBu(), ruleForm.getCustomer(), null, null);
            }
        });
        // 推送SAP（4个结构）时，整批判断是否成功，并把错误消息返回前端
        if (CollUtil.isNotEmpty(busIdList)) {
            List<ReturnMsg> returnMsgs = synRuleToSap(busIdList);
            // 已确认SAP接收时按推送批次处理批次中存在错误都不接收
            for (ReturnMsg item : returnMsgs) {
                if (StacConstant.COMM_RESULT_E.equals(item.getEmType())) {
                    errorMsgList.add(MessageFormat.format("导入数据推送SAP失败：{0}！", item.getEmMsg()));
                }
            }
        }
    }

    private Map<String, String> getInvoiceMethodMap(List<RuleInvoiceExcelDTO> invoiceList){
        if(CollUtil.isEmpty(invoiceList)){
            return Collections.emptyMap();
        }
        Map<String, String> map = new HashMap<>();
        //invoiceList中，salesOrg+customer+bu最为key，invoiceMethod作为value，如果相同key有多个，value要取invoiceMethod不为空的第一个
        for (RuleInvoiceExcelDTO dto : invoiceList) {
            // 拼接key：salesOrg + customer + bu
            String key = String.join(AcrcConstant.STR_CONNECTOR, dto.getSalesOrg(), dto.getCustomer(), dto.getBu());
            // 1. key不存在  2. key存在但value为空，才进行赋值（保证取第一个非空的invoiceMethod）
            if (!map.containsKey(key) || map.get(key) == null) {
                map.put(key, dto.getInvoiceMethod());
            }
        }
        return map;
    }

    @Override
    @Slave
    public List<AcrcFormRuleBasis> searchReportBasisData(Map<String, MultiVauleFilterVo> filter) {
        // 先根据查询条件查询：智能对账系统配置基础表，取规则状态=A和MD的的业务单号清单，然后再查询其他明细数据
        LambdaQueryWrapper<AcrcFormRuleBasis> qw = MultiVauleFilterUtil.buildFilterConditions(filter, AcrcFormRuleBasis.class)
                .in(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A, AcrcRuleConstant.RULE_STATUS_MD)
                .orderByAsc(AcrcFormRuleBasis::getSalesOrg)
                .orderByAsc(AcrcFormRuleBasis::getBu)
                .orderByAsc(AcrcFormRuleBasis::getCustomer);
        List<AcrcFormRuleBasis> output = ruleBasisService.list(qw);

        if (CollUtil.isNotEmpty(output)) {
            //获取订单渠道Map
            Map<String, String> orderChannelMap = AcrcRuleUtil.getOrderChannelMap();
            Map<String, String> yesOrNoMap = acrcMdmService.loadDictDataMap(DictConstant.ACRC_YES_NO);
            Map<Long, String> tempMap = new HashMap<>();
            List<Long> billDiscountShareList = output.stream()
                    .map(AcrcFormRuleBasis::getBillDiscountShare)
                    .filter(Objects::nonNull)
                    .distinct().toList();
            if (CollUtil.isNotEmpty(billDiscountShareList)) {
                List<CfgBillDiscountMrtlShareHead> cfgBillDiscountMrtlShareHeads = cfgBillDiscountMrtlShareHeadService.listByIds(billDiscountShareList);
                if (CollUtil.isNotEmpty(cfgBillDiscountMrtlShareHeads)) {
                    tempMap.putAll(cfgBillDiscountMrtlShareHeads.stream()
                            .collect(Collectors.toMap(CfgBillDiscountMrtlShareHead::getId, CfgBillDiscountMrtlShareHead::getCfgName, (key1, key2) -> key1)));
                }
            }

            //
            List<Long> creditInvoiceList = output.stream()
                    .map(AcrcFormRuleBasis::getCreditInvoiceMrtlRequest)
                    .filter(Objects::nonNull)
                    .distinct().toList();
            Map<Long, String> cfgCreditMap = new HashMap<>();
            if(CollUtil.isNotEmpty(creditInvoiceList)){
                List<CfgCreditInvoiceMrtlAllocation> cfgCreditList = cfgCreditInvoiceMrtlAllocationService.listByIds(creditInvoiceList);
                if(CollUtil.isNotEmpty(cfgCreditList)){
                    cfgCreditMap.putAll(cfgCreditList.stream().collect(Collectors.toMap(
                            CfgCreditInvoiceMrtlAllocation::getId,
                            CfgCreditInvoiceMrtlAllocation::getCfgName,
                            (key1, key2) -> key1)));
                }
            }

            output.forEach(item -> {
                if (item.getHaveBillDiscount() != null) {
                    item.setHaveBillDiscountTxt(yesOrNoMap.get(item.getHaveBillDiscount().toString()));
                }
                if (item.getAcctInfoShare() != null) {
                    item.setAcctInfoShareTxt(yesOrNoMap.get(item.getAcctInfoShare().toString()));
                }
                Long billDiscountShare = item.getBillDiscountShare();
                if (billDiscountShare != null) {
                    item.setBillDiscountShareTxt(tempMap.get(billDiscountShare));
                }
                //设置订单渠道描述
                item.setOrderChannelTxt(orderChannelMap.get(item.getOrderChannel()));

                if (item.getDisplayDiscount() != null) {
                    item.setDisplayDiscountTxt(yesOrNoMap.get(item.getDisplayDiscount().toString()));
                }

                if(item.getExistCreditInvoice() != null){
                    item.setExistCreditInvoiceTxt(yesOrNoMap.get(item.getExistCreditInvoice().toString()));
                }

                if(item.getSellerApplyCreditInvoice() != null){
                    item.setSellerApplyCreditInvoiceTxt(yesOrNoMap.get(item.getSellerApplyCreditInvoice().toString()));
                }

                Long creditInvoiceMrtlRequest = item.getCreditInvoiceMrtlRequest();
                if(creditInvoiceMrtlRequest != null){
                    item.setCreditInvoiceMrtlRequestTxt(cfgCreditMap.get(creditInvoiceMrtlRequest));
                }

                Integer manualModifyInvoice= item.getManualModifyInvoice();
                if(manualModifyInvoice != null){
                    item.setManualModifyInvoiceTxt(yesOrNoMap.get(item.getManualModifyInvoice().toString()));
                }

                if(item.getExistAccountDeduction() != null){
                    item.setExistAccountDeductionTxt(yesOrNoMap.get(item.getExistAccountDeduction().toString()));
                }
            });
        }
        return output;
    }

    @Override
    @Slave
    public TableDataInfo<RuleReportFormDto> handleReportAllData(TableDataInfo<AcrcFormRuleBasis> tableBasisData, Map<String, MultiVauleFilterVo> filter) {
        TableDataInfo<RuleReportFormDto> output = new TableDataInfo<>();
        output.setCode(tableBasisData.getCode());
        output.setMsg(tableBasisData.getMsg());
        output.setTotal(tableBasisData.getTotal());
        List<AcrcFormRuleBasis> basisList = tableBasisData.getRows();
        if (CollUtil.isNotEmpty(basisList)) {
            List<RuleReportFormDto> reportData = new ArrayList<>();
            // 根据业务单号查询：联系人信息，对账规则，清账，账单时间和推送时间
            Map<String, List<RuleReportContactDto>> contactMap = getRuleReportContactData(filter, basisList).stream()
                    .collect(Collectors.groupingBy(RuleReportContactDto::getBusinessId));
            Map<String, List<RuleReportAccountDto>> accountMap = getRuleReportAccountData(filter, basisList).stream()
                    .collect(Collectors.groupingBy(RuleReportAccountDto::getBusinessId));
            Map<String, List<RuleReportCaDto>> caDataMap = getRuleReportCaData(filter, basisList).stream()
                    .collect(Collectors.groupingBy(RuleReportCaDto::getBusinessId));
            // 清账一个单据只有一条数据
            Map<String, List<RuleReportInvoiceDto>> invoiceMap = getRuleReportInvoiceData(filter, basisList).stream()
                    .collect(Collectors.groupingBy(RuleReportInvoiceDto::getBusinessId));
            // 合并分类转换为：报表数据
            // 以basisList为基准
            basisList.forEach(basisItem -> {
                String tempBusinessId = basisItem.getBusinessId();
                String tempBukrs = joinCodeAndText(basisItem.getBukrs(), basisItem.getBukrsTxt());
                String tempSalesOrg = joinCodeAndText(basisItem.getSalesOrg(), basisItem.getSalesOrgTxt());
                String tempBu = joinCodeAndText(basisItem.getBu(), basisItem.getBuTxt());
                String tempCustomer = joinCodeAndText(basisItem.getCustomer(), basisItem.getCustomerTxt());
                String tempGroup = basisItem.getGrpDesc();
                String tempSys = basisItem.getSysCode();
                String tempCostCenter = basisItem.getCostCenter();
                if (StringUtils.isNotEmpty(basisItem.getCostCenter())) {
                    tempCostCenter = joinCodeAndText(basisItem.getCostCenter(), basisItem.getCostCenterTxt());
                }
                String tempSaleDepartment = basisItem.getSaleDepartment();
                if (StringUtils.isNotEmpty(tempSaleDepartment)) {
                    tempSaleDepartment = joinCodeAndText(basisItem.getSaleDepartment(), basisItem.getSaleDepartmentTxt());
                }
                if (StringUtils.isNotEmpty(tempSys)) {
                    tempSys = joinCodeAndText(tempSys, basisItem.getSysTxt());
                }
                List<RuleReportInvoiceDto> tempInvoiceList = invoiceMap.get(tempBusinessId);
                RuleReportInvoiceDto tempInvoiceItem = null;
                if (CollUtil.isNotEmpty(tempInvoiceList)) {
                    tempInvoiceItem = tempInvoiceList.getFirst();
                }
                // 取各个tab页数据大小
                List<RuleReportContactDto> tempContactList = contactMap.get(tempBusinessId);
                List<RuleReportAccountDto> tempAccountList = accountMap.get(tempBusinessId);
                List<RuleReportCaDto> tempCaList = caDataMap.get(tempBusinessId);
                // 循环获取笛卡尔积
                if (CollUtil.isNotEmpty(tempContactList) && CollUtil.isNotEmpty(tempAccountList) && CollUtil.isNotEmpty(tempCaList)) {
                    for (RuleReportContactDto tempContactItem : tempContactList) {
                        for (RuleReportAccountDto tempAccountItem : tempAccountList) {
                            for (RuleReportCaDto tempCaItem : tempCaList) {
                                // 声明类
                                RuleReportFormDto tempFormEntry = new RuleReportFormDto();
                                //配置维度
                                tempFormEntry.setSalesOrg(tempSalesOrg);
                                tempFormEntry.setBu(tempBu);
                                tempFormEntry.setCustomer(tempCustomer);

                                //基本信息
                                tempFormEntry.setBusinessId(tempBusinessId);
                                tempFormEntry.setBukrs(tempBukrs);
                                tempFormEntry.setGrpDesc(tempGroup);
                                tempFormEntry.setSysCode(tempSys);
                                tempFormEntry.setPreInvoice(tempAccountItem.getPreInvoice());
                                tempFormEntry.setCostCenter(tempCostCenter);
                                tempFormEntry.setSaleDepartment(tempSaleDepartment);

                                // 联系人信息
                                // 业务员姓名，业务员电话
                                tempFormEntry.setSalesManName(tempContactItem.getSalesManName());
                                tempFormEntry.setSalesManPhone(tempContactItem.getSalesManPhone());
                                // 联系人信息：客户联系人姓名，客户联系人电话，客户联系人邮箱，接受税票/接受询证
                                tempFormEntry.setContactsName(tempContactItem.getContactsName());
                                tempFormEntry.setContactsPhone(tempContactItem.getContactsPhone());
                                tempFormEntry.setContactsEmail(tempContactItem.getContactsEmail());
                                // 接受税票/接受询证，仅联系人有值，且二选一
                                tempFormEntry.setTaxOrInquirer(tempContactItem.getTaxOrInquirer());

                                // 对账数据
                                //数据获取（客户）：对账信息来源，推送时间，网址&账号，邮箱，通讯工具
                                tempFormEntry.setBalanceAccountSource(tempAccountItem.getBalanceAccountSource());
                                tempFormEntry.setPustTime(tempAccountItem.getPustTime());
                                tempFormEntry.setSiteAccount(tempAccountItem.getSiteAccount());
                                tempFormEntry.setEmail(tempAccountItem.getEmail());
                                tempFormEntry.setCommunicateTools(tempAccountItem.getCommunicateTools());
                                //生成对账批次：账单时间，对账类型，业务勾选原因，对账规则，对账数量比较，对账金额比较
                                tempFormEntry.setBillTime(tempAccountItem.getBillTime());
                                tempFormEntry.setSettlementPeriod(tempAccountItem.getSettlementPeriod());
                                tempFormEntry.setBalanceAccountType(tempAccountItem.getBalanceAccountType());
                                tempFormEntry.setBusinessReasons(tempAccountItem.getBusinessReasons());
                                tempFormEntry.setRuleItem(tempAccountItem.getRuleItem());
                                tempFormEntry.setBalanceCompareNumberType(tempAccountItem.getBalanceCompareNumberType());
                                tempFormEntry.setBalanceCompareAmountType(tempAccountItem.getBalanceCompareAmountType());
                                //量差：PGI日期
                                tempFormEntry.setPgiDay(tempAccountItem.getPgiDay());
                                // 数量容差
                                tempFormEntry.setQuantityTolerance(tempAccountItem.getQuantityTolerance());
                                tempFormEntry.setQuantityToleranceL(tempAccountItem.getQuantityToleranceL());
                                tempFormEntry.setQuantityToleranceH(tempAccountItem.getQuantityToleranceH());
                                //价差：收票容差金额起，收票容差金额止，收票容差类型，收票容差维度
                                tempFormEntry.setTicketToleranceL(tempAccountItem.getTicketToleranceL());
                                tempFormEntry.setTicketToleranceH(tempAccountItem.getTicketToleranceH());
                                tempFormEntry.setTicketToleranceType(tempAccountItem.getTicketToleranceType());
                                tempFormEntry.setTicketToleranceCondition(tempAccountItem.getTicketToleranceCondition());
                                // 票折
                                tempFormEntry.setBillDiscountShare(basisItem.getBillDiscountShare());
                                tempFormEntry.setBillDiscountShareTxt(basisItem.getBillDiscountShareTxt());
                                tempFormEntry.setHaveBillDiscount(basisItem.getHaveBillDiscount());
                                tempFormEntry.setHaveBillDiscountTxt(basisItem.getHaveBillDiscountTxt());
                                tempFormEntry.setDisplayDiscount(basisItem.getDisplayDiscount());
                                tempFormEntry.setDisplayDiscountTxt(basisItem.getDisplayDiscountTxt());
                                tempFormEntry.setExistAccountDeduction(basisItem.getExistAccountDeduction());
                                tempFormEntry.setExistAccountDeductionTxt(basisItem.getExistAccountDeductionTxt());
                                // 交票时间 USER STORY 137645 TASK 138420
                                tempFormEntry.setSubmitInvoiceTime(tempAccountItem.getSubmitInvoiceTime());

                                if (tempInvoiceItem != null) {
                                    //开票前置条件：开票方式，开票类型
                                    tempFormEntry.setInvoiceMethod(tempInvoiceItem.getInvoiceMethod());
                                    tempFormEntry.setInvoiceType(tempInvoiceItem.getInvoiceType());
                                    //票面要求：单张发票合并规则，借项单独开票，原因，发票行项目合并规则，单张发票拆分规则，客户开票限额，客户开票限量，限量单位
                                    tempFormEntry.setSingleInvoiceMerge(tempInvoiceItem.getSingleInvoiceMerge());
                                    tempFormEntry.setSeparInvoice(tempInvoiceItem.getSeparInvoice());
                                    tempFormEntry.setSeparInvoiceRemark(tempInvoiceItem.getSeparInvoiceRemark());
                                    tempFormEntry.setItemsInvoiceMerge(tempInvoiceItem.getItemsInvoiceMerge());
                                    tempFormEntry.setSingleInvoiceSplit(tempInvoiceItem.getSingleInvoiceSplit());
                                    tempFormEntry.setInvoiceLimit(tempInvoiceItem.getInvoiceLimit());
                                    tempFormEntry.setLimitNum(tempInvoiceItem.getLimitNum());
                                    tempFormEntry.setLimitUnit(tempInvoiceItem.getLimitUnit());
                                    //发票备注
                                    tempFormEntry.setInvoiceRemark(tempInvoiceItem.getInvoiceRemark());
                                    //交票要求：是否需要交票附件，交票附件数量，交票附件盖章类型，具体要求，客户是否反馈收票证明，是否需录票，企业录票原因
                                    tempFormEntry.setIsTicketSubmitAttachment(tempInvoiceItem.getIsTicketSubmitAttachment());
                                    tempFormEntry.setTicketAttachmentNum(basisItem.getTicketAttachmentNum());
                                    tempFormEntry.setTicketAttachmentType(tempInvoiceItem.getTicketAttachmentType());
                                    tempFormEntry.setTicketAttachmentRequirement(tempInvoiceItem.getTicketAttachmentRequirement());
                                    tempFormEntry.setTicketAttachmentFeedback(tempInvoiceItem.getTicketAttachmentFeedback());
                                    tempFormEntry.setIsNeedTicketRecording(tempInvoiceItem.getIsNeedTicketRecording());
                                    tempFormEntry.setTicketRecordingRemark(tempInvoiceItem.getTicketRecordingRemark());
                                }

                                // 清账数据
                                //清账规则：信贷范围，账期控制类型，回款明细信息来源，清账方式
                                tempFormEntry.setKkber(tempCaItem.getKkber());
                                tempFormEntry.setAvCredit(tempCaItem.getAvCredit());
                                tempFormEntry.setInforSources(tempCaItem.getInforSources());
                                tempFormEntry.setCam(tempCaItem.getCam());
                                tempFormEntry.setCamAttachmentNum(tempCaItem.getCamAttachmentNum());
                                // 唯一key：合并各分类数据的唯一key：联系人，对账，开票，清账
                                tempFormEntry.setRuleFormId(String.join(AcrcConstant.BALANCE_RULE_DELIMITER,
                                        tempContactItem.getRuleFormId(),
                                        tempAccountItem.getRuleFormId(),
                                        tempInvoiceItem != null ? tempInvoiceItem.getRuleFormId() : null,
                                        tempCaItem.getRuleFormId()));
                                //#592 添加订单渠道
                                tempFormEntry.setOrderChannel(basisItem.getOrderChannel());
                                tempFormEntry.setOrderChannelTxt(basisItem.getOrderChannelTxt());
                                tempFormEntry.setAcctInfoShare(basisItem.getAcctInfoShare());
                                tempFormEntry.setAcctInfoShareTxt(basisItem.getAcctInfoShareTxt());
                                //录单后等待匹配时长
                                tempFormEntry.setStacWaitTime(tempCaItem.getStacWaitTime());
                                tempFormEntry.setInvoiceRemark(basisItem.getInvoiceRemarkTxt());
                                tempFormEntry.setExistCreditInvoice(basisItem.getExistCreditInvoice());
                                tempFormEntry.setExistCreditInvoiceTxt(basisItem.getExistCreditInvoiceTxt());
                                tempFormEntry.setSellerApplyCreditInvoice(basisItem.getSellerApplyCreditInvoice());
                                tempFormEntry.setSellerApplyCreditInvoiceTxt(basisItem.getSellerApplyCreditInvoiceTxt());
                                tempFormEntry.setCreditInvoiceMrtlRequest(basisItem.getCreditInvoiceMrtlRequest());
                                tempFormEntry.setCreditInvoiceMrtlRequestTxt(basisItem.getCreditInvoiceMrtlRequestTxt());
                                tempFormEntry.setManualModifyInvoice(basisItem.getManualModifyInvoice());
                                tempFormEntry.setManualModifyInvoiceTxt(basisItem.getManualModifyInvoiceTxt());
                                tempFormEntry.setManualInvoiceRequirement(basisItem.getManualInvoiceRequirement());
                                tempFormEntry.setAcctRemarks(basisItem.getAcctRemarks());
                                tempFormEntry.setBillRemarks(basisItem.getBillRemarks());
                                tempFormEntry.setStacRemarks(basisItem.getStacRemarks());
                                reportData.add(tempFormEntry);
                            }
                        }
                    }
                }
            });
            output.setRows(reportData);
            output.setMsg(MessageFormat.format("查询到{0}条对账规则，{1}行数据", output.getTotal(), reportData.size()));
        }
        return output;
    }

    @Override
    @Slave
    public TableDataInfo<RuleReportFormDto> handleReportContactsData(TableDataInfo<AcrcFormRuleBasis> tableBasisData, Map<String, MultiVauleFilterVo> filter) {
        TableDataInfo<RuleReportFormDto> output = new TableDataInfo<>();
        output.setCode(tableBasisData.getCode());
        output.setMsg(tableBasisData.getMsg());
        output.setTotal(tableBasisData.getTotal());
        List<AcrcFormRuleBasis> basisList = tableBasisData.getRows();
        if (CollUtil.isNotEmpty(basisList)) {
            List<RuleReportFormDto> reportData = new ArrayList<>();
            List<RuleReportContactDto> ruleContactData = getRuleReportContactData(filter, basisList);
            if (CollUtil.isNotEmpty(ruleContactData)) {
                ruleContactData.forEach(item -> {
                    RuleReportFormDto tempFormEntry = new RuleReportFormDto();
                    BeanUtils.copyBeanProp(tempFormEntry, item);
                    reportData.add(tempFormEntry);
                });
            }
            output.setRows(reportData);
        }

        return output;
    }

    /**
     * @param filter    过滤条件
     * @param basisList 基本数据，可为空
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RuleReportContactVo>
     * @Description 根据查询条件查询联系人清单
     * @Author xinpu
     * @Date 2024-08-22 10:54
     */
    private List<RuleReportContactDto> getRuleReportContactData(Map<String, MultiVauleFilterVo> filter, List<AcrcFormRuleBasis> basisList) {
        List<RuleReportContactDto> output = new ArrayList<>();
        if (CollUtil.isEmpty(basisList)) {
            basisList = searchReportBasisData(filter);
        }
        if (CollUtil.isNotEmpty(basisList)) {
            // 根据业务单号查询联系人信息
            List<String> businessIdList = basisList.stream()
                    .map(AcrcFormRuleBasis::getBusinessId)
                    .toList();
            Map<String, List<AcrcFormRuleContacts>> handleMap = ruleContactsService.list(new LambdaQueryWrapper<AcrcFormRuleContacts>()
                            .and(o -> ListUtil.partition(businessIdList, 1000)
                                    .forEach(subList -> o.or().in(AcrcFormRuleContacts::getBusinessId, subList))))
                    .stream()
                    .collect(Collectors.groupingBy(AcrcFormRuleContacts::getBusinessId));
            for (AcrcFormRuleBasis basisItem : basisList) {
                String tempBusinessId = basisItem.getBusinessId();
                String tempSalesOrg = joinCodeAndText(basisItem.getSalesOrg(), basisItem.getSalesOrgTxt());
                String tempBu = joinCodeAndText(basisItem.getBu(), basisItem.getBuTxt());
                String tempCustomer = joinCodeAndText(basisItem.getCustomer(), basisItem.getCustomerTxt());
                String tempGroup = basisItem.getGrpDesc();
                String tempSys = basisItem.getSysCode();
                if (StringUtils.isNotEmpty(tempSys)) {
                    tempSys = joinCodeAndText(tempSys, basisItem.getSysTxt());
                }
                List<AcrcFormRuleContacts> contactsData = handleMap.get(basisItem.getBusinessId());
                if (CollUtil.isNotEmpty(contactsData)) {
                    // 过滤业务员
                    List<AcrcFormRuleContacts> tempSalesManData = contactsData.stream()
                            .filter(item -> item.getContactsType() != null && AcrcRuleConstant.RULE_CONTACTS_TYPE_SALESMAN == item.getContactsType())
                            .toList();
                    // 过滤联系人
                    List<AcrcFormRuleContacts> tempTaxInquirerData = contactsData.stream()
                            .filter(item -> item.getContactsType() != null && AcrcRuleConstant.RULE_CONTACTS_TYPE_TAX_INQUIRER == item.getContactsType())
                            .toList();
                    for (AcrcFormRuleContacts salesManItem : tempSalesManData) {
                        for (AcrcFormRuleContacts taxInquirerItem : tempTaxInquirerData) {
                            RuleReportContactDto contactEntry = new RuleReportContactDto();
                            contactEntry.setBusinessId(tempBusinessId);
                            //配置维度：销售组织，事业部，客户
                            contactEntry.setSalesOrg(tempSalesOrg);
                            contactEntry.setBu(tempBu);
                            contactEntry.setCustomer(tempCustomer);
                            //基本信息：所属集团，标准系统
                            contactEntry.setGrpDesc(tempGroup);
                            contactEntry.setSysCode(tempSys);
                            // 联系人信息：业务员名称，业务员电话
                            contactEntry.setSalesManName(salesManItem.getContactsName());
                            contactEntry.setSalesManPhone(salesManItem.getContactsPhone());
                            // 联系人信息：客户联系人姓名，客户联系人电话，客户联系人邮箱，接受税票/接受询证
                            contactEntry.setContactsName(taxInquirerItem.getContactsName());
                            contactEntry.setContactsPhone(taxInquirerItem.getContactsPhone());
                            contactEntry.setContactsEmail(taxInquirerItem.getContactsEmail());
                            // 接收税票/接收询证，仅联系人有值，且二选一
                            Integer isTax = taxInquirerItem.getIsTax();
                            Integer isInquirer = taxInquirerItem.getIsInquirer();
                            if (isTax != null && isTax == 1) {
                                contactEntry.setTaxOrInquirer("接收税票");
                            } else if (isInquirer != null && isInquirer == 1) {
                                contactEntry.setTaxOrInquirer("接收询证");
                            }

                            // 唯一key：业务单号+数据库id
                            contactEntry.setRuleFormId(String.join(AcrcConstant.STR_CONNECTOR, basisItem.getBusinessId(), String.valueOf(taxInquirerItem.getId())));
                            //#592 添加订单渠道
//                            contactEntry.setOrderChannel(basisItem.getOrderChannel());
                            contactEntry.setOrderChannelTxt(basisItem.getOrderChannelTxt());
                            output.add(contactEntry);
                        }
                    }
                }
            }
        }
        return output;
    }

    @Override
    @Slave
    public TableDataInfo<RuleReportFormDto> handleReportAccountData(TableDataInfo<AcrcFormRuleBasis> tableBasisData, Map<String, MultiVauleFilterVo> filter) {
        TableDataInfo<RuleReportFormDto> output = new TableDataInfo<>();
        output.setCode(tableBasisData.getCode());
        output.setMsg(tableBasisData.getMsg());
        output.setTotal(tableBasisData.getTotal());
        List<AcrcFormRuleBasis> basisList = tableBasisData.getRows();
        if (CollUtil.isNotEmpty(basisList)) {
            List<RuleReportFormDto> reportData = new ArrayList<>();
            List<RuleReportAccountDto> ruleAccountData = getRuleReportAccountData(filter, basisList);
            if (CollUtil.isNotEmpty(ruleAccountData)) {
                ruleAccountData.forEach(item -> {
                    RuleReportFormDto tempFormEntry = new RuleReportFormDto();
                    BeanUtils.copyBeanProp(tempFormEntry, item);
                    reportData.add(tempFormEntry);
                });
            }
            output.setRows(reportData);
        }
        return output;
    }

    /**
     * @param filter    过滤条件
     * @param basisList 基本数据，可为空
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RuleReportAccountVo>
     * @Description 根据查询条件查询对账数据
     * @Author xinpu
     * @Date 2024-08-22 11:08
     */
    private List<RuleReportAccountDto> getRuleReportAccountData(Map<String, MultiVauleFilterVo> filter, List<AcrcFormRuleBasis> basisList) {
        List<RuleReportAccountDto> output = new ArrayList<>();
        if (CollUtil.isEmpty(basisList)) {
            basisList = searchReportBasisData(filter);
        }
        if (CollUtil.isNotEmpty(basisList)) {
            // 查询相关字典码
            //验证是否
            Map<String, String> yesOrNoMap = acrcMdmService.loadDictDataMap(DictConstant.ACRC_YES_NO);
            //对账类型
            Map<String, String> accountTypeMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_TYPE);
            //对账信息来源
            Map<String, String> accountSourceMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_SOURCE);
            //对账规则
            Map<String, String> ruleItemMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_RULE);
            //对账数量比较
            Map<String, String> balanceCompareNumberTypeMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_COMPARE_NUMBER_TYPE);
            //对账金额比较
            Map<String, String> balanceCompareAmontTypeMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_COMPARE_AMOUNT_TYPE);
            //PGI日期
            Map<String, String> pgiDayMap = acrcMdmService.loadDictDataMap(DictConstant.PGI_DAY);
            //收票容差类型
            Map<String, String> ticketToleranceTypeMap = acrcMdmService.loadDictDataMap(DictConstant.TICKET_TOLERANCE_TYPE);
            //收票容差维度
            Map<String, String> ticketToleranceConditionMap = acrcMdmService.loadDictDataMap(DictConstant.TICKET_TOLERANCE_CONDITION);
            // 根据业务单号查询对账数据
            List<String> businessIdList = basisList.stream()
                    .map(AcrcFormRuleBasis::getBusinessId)
                    .toList();

            Map<String, List<AcrcFormRuleItem>> itemMap = ruleItemService.list(new LambdaQueryWrapper<AcrcFormRuleItem>()
                            .and(o -> ListUtil.partition(businessIdList, 1000)
                                    .forEach(subList -> o.or().in(AcrcFormRuleItem::getBusinessId, subList))))
                    .stream()
                    .collect(Collectors.groupingBy(AcrcFormRuleItem::getBusinessId));
            Map<String, List<AcrcFormRuleTime>> timeMap = ruleTimeService.list(new LambdaQueryWrapper<AcrcFormRuleTime>()
                            .and(o -> ListUtil.partition(businessIdList, 1000)
                                    .forEach(subList -> o.or().in(AcrcFormRuleTime::getBusinessId, subList))))
                    .stream()
                    .collect(Collectors.groupingBy(AcrcFormRuleTime::getBusinessId));
            for (AcrcFormRuleBasis basisItem : basisList) {
                String tempSalesOrg = joinCodeAndText(basisItem.getSalesOrg(), basisItem.getSalesOrgTxt());
                String tempBu = joinCodeAndText(basisItem.getBu(), basisItem.getBuTxt());
                String tempCustomer = joinCodeAndText(basisItem.getCustomer(), basisItem.getCustomerTxt());
                String tempBukrs = joinCodeAndText(basisItem.getBukrs(), basisItem.getBukrsTxt());
                String tempGroup = basisItem.getGrpDesc();
                String tempSys = basisItem.getSysCode();
                if (StringUtils.isNotEmpty(tempSys)) {
                    tempSys = joinCodeAndText(tempSys, basisItem.getSysTxt());
                }
                String tempCostCenter = basisItem.getCostCenter();
                if (StringUtils.isNotEmpty(basisItem.getCostCenter())) {
                    tempCostCenter = joinCodeAndText(basisItem.getCostCenter(), basisItem.getCostCenterTxt());
                }
                String tempSaleDepartment = basisItem.getSaleDepartment();
                if (StringUtils.isNotEmpty(tempSaleDepartment)) {
                    tempSaleDepartment = joinCodeAndText(basisItem.getSaleDepartment(), basisItem.getSaleDepartmentTxt());
                }
                final String sysCode = tempSys;
                List<AcrcFormRuleItem> itemData = itemMap.get(basisItem.getBusinessId());
                List<AcrcFormRuleTime> timeData = timeMap.get(basisItem.getBusinessId());
                if (CollUtil.isNotEmpty(itemData)) {
                    for (AcrcFormRuleItem ruleItem : itemData) {
                        Integer preInvoice = basisItem.getPreInvoice();
                        String strPreInvoice = AcrcConstant.COMM_NO_NUMBER;
                        if (preInvoice != null) {
                            strPreInvoice = String.valueOf(preInvoice);
                        }
                        RuleReportAccountDto accountEntry = new RuleReportAccountDto();
                        accountEntry.setBusinessId(ruleItem.getBusinessId());
                        //配置维度：销售组织，事业部，客户
                        accountEntry.setSalesOrg(tempSalesOrg);
                        accountEntry.setBu(tempBu);
                        accountEntry.setCustomer(tempCustomer);
                        //基本信息：公司代码，所属集团，标准系统，开票前置，成本中心，销售办事处
                        accountEntry.setBukrs(tempBukrs);
                        accountEntry.setGrpDesc(tempGroup);
                        accountEntry.setSysCode(sysCode);
                        accountEntry.setPreInvoice(yesOrNoMap.get(strPreInvoice));
                        accountEntry.setCostCenter(tempCostCenter);
                        accountEntry.setSaleDepartment(tempSaleDepartment);
                        //数据获取（客户）：对账信息来源，网址&账号，邮箱，通讯工具
                        accountEntry.setBalanceAccountSource(accountSourceMap.get(basisItem.getBalanceAccountSource()));
                        accountEntry.setSiteAccount(basisItem.getSiteAccount());
                        accountEntry.setEmail(basisItem.getEmail());
                        accountEntry.setCommunicateTools(basisItem.getCommunicateTools());
                        //生成对账批次：对账类型，业务勾选原因，对账规则，对账数量比较，对账金额比较
                        accountEntry.setBalanceAccountType(accountTypeMap.get(basisItem.getBalanceAccountType()));
                        accountEntry.setBusinessReasons(basisItem.getBusinessReasons());
                        //对账规则编码转名称
                        accountEntry.setRuleItem(AcrcRuleUtil.convertRuleItemToDesc(ruleItem.getBalanceAccountRule(), ruleItemMap));
                        accountEntry.setBalanceCompareNumberType(balanceCompareNumberTypeMap.get(basisItem.getBalanceCompareNumberType()));
                        accountEntry.setBalanceCompareAmountType(balanceCompareAmontTypeMap.get(basisItem.getBalanceCompareAmountType()));
                        //量差：PGI日期
                        accountEntry.setPgiDay(pgiDayMap.get(basisItem.getPgiDay()));
                        // 数量容差
                        accountEntry.setQuantityTolerance(basisItem.getQuantityTolerance());
                        accountEntry.setQuantityToleranceL(basisItem.getQuantityToleranceL());
                        accountEntry.setQuantityToleranceH(basisItem.getQuantityToleranceH());
                        //价差：收票容差金额起，收票容差金额止，收票容差类型，收票容差维度
                        accountEntry.setTicketToleranceL(basisItem.getTicketToleranceL());
                        accountEntry.setTicketToleranceH(basisItem.getTicketToleranceH());
                        accountEntry.setTicketToleranceType(ticketToleranceTypeMap.get(basisItem.getTicketToleranceType()));
                        accountEntry.setTicketToleranceCondition(ticketToleranceConditionMap.get(basisItem.getTicketToleranceCondition()));

                        // 票折
                        accountEntry.setBillDiscountShare(basisItem.getBillDiscountShare());
                        accountEntry.setBillDiscountShareTxt(basisItem.getBillDiscountShareTxt());
                        accountEntry.setHaveBillDiscount(basisItem.getHaveBillDiscount());
                        accountEntry.setHaveBillDiscountTxt(basisItem.getHaveBillDiscountTxt());
                        accountEntry.setDisplayDiscount(basisItem.getDisplayDiscount());
                        accountEntry.setDisplayDiscountTxt(basisItem.getDisplayDiscountTxt());
                        accountEntry.setExistAccountDeduction(basisItem.getExistAccountDeduction());
                        accountEntry.setExistAccountDeductionTxt(basisItem.getExistAccountDeductionTxt());
                        Integer acctInfoShare = basisItem.getAcctInfoShare();
                        if (null != acctInfoShare) {
                            accountEntry.setAcctInfoShareTxt(yesOrNoMap.get(acctInfoShare.toString()));
                        }

                        if (CollUtil.isNotEmpty(timeData)) {
                            // 推送时间，账单时间，交票时间
                            accountEntry.setPustTime(AcrcRuleUtil.queryExportRuleTimeDesc(timeData.stream()
                                    .filter(item -> item.getCategory() == AcrcRuleConstant.ACRC_RULE_PUSH_TIME)
                                    .toList()));
                            accountEntry.setBillTime(AcrcRuleUtil.queryExportRuleTimeDesc(timeData.stream()
                                    .filter(item -> item.getCategory() == AcrcRuleConstant.ACRC_RULE_BILL_TIME)
                                    .toList()));
                            // 交票时间 USER STORY 137645 TASK 138420
                            accountEntry.setSubmitInvoiceTime(AcrcRuleUtil.queryExportRuleTimeDescForInvoice(timeData.stream()
                                    .filter(item -> item.getCategory() == AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME)
                                    .toList()));
                            //结算数据区间
                            List<String> settlementPeriodList = timeData.stream()
                                    .filter(item -> item.getCategory() == AcrcRuleConstant.ACRC_RULE_BILL_TIME)
                                    .map(item -> {
                                        String period = item.getSettlementPeriod();
                                        return period == null ? StringUtils.EMPTY : period;
                                    })
                                    .toList();

                            if (CollUtil.isNotEmpty(settlementPeriodList)) {
                                accountEntry.setSettlementPeriod(String.join(AcrcRuleConstant.SEMICOLON, settlementPeriodList));
                            }
                        }
                        // 唯一key：业务单号+规则行项目数据库id
                        accountEntry.setRuleFormId(String.join(AcrcConstant.STR_CONNECTOR, basisItem.getBusinessId(), String.valueOf(ruleItem.getId())));
                        //592 添加订单渠道
                        accountEntry.setOrderChannel(basisItem.getOrderChannel());
                        accountEntry.setOrderChannelTxt(basisItem.getOrderChannelTxt());
                        accountEntry.setAcctInfoShare(basisItem.getAcctInfoShare());
                        accountEntry.setAcctInfoShareTxt(basisItem.getAcctInfoShareTxt());
                        accountEntry.setExistCreditInvoice(basisItem.getExistCreditInvoice());
                        accountEntry.setExistCreditInvoiceTxt(basisItem.getExistCreditInvoiceTxt());
                        accountEntry.setSellerApplyCreditInvoice(basisItem.getSellerApplyCreditInvoice());
                        accountEntry.setSellerApplyCreditInvoiceTxt(basisItem.getSellerApplyCreditInvoiceTxt());
                        accountEntry.setCreditInvoiceMrtlRequest(basisItem.getCreditInvoiceMrtlRequest());
                        accountEntry.setCreditInvoiceMrtlRequestTxt(basisItem.getCreditInvoiceMrtlRequestTxt());
                        accountEntry.setAcctRemarks(basisItem.getAcctRemarks());
                        accountEntry.setBillRemarks(basisItem.getBillRemarks());
                        accountEntry.setStacRemarks(basisItem.getStacRemarks());
                        output.add(accountEntry);
                    }
                }
            }
        }
        return output;
    }

    @Override
    @Slave
    public TableDataInfo<RuleReportFormDto> handleReportInvoiceData(TableDataInfo<AcrcFormRuleBasis> tableBasisData, Map<String, MultiVauleFilterVo> filter) {
        TableDataInfo<RuleReportFormDto> output = new TableDataInfo<>();
        output.setCode(tableBasisData.getCode());
        output.setMsg(tableBasisData.getMsg());
        output.setTotal(tableBasisData.getTotal());
        List<AcrcFormRuleBasis> basisList = tableBasisData.getRows();
        if (CollUtil.isNotEmpty(basisList)) {
            List<RuleReportFormDto> reportData = new ArrayList<>();
            List<RuleReportInvoiceDto> ruleInvoiceData = getRuleReportInvoiceData(filter, basisList);
            if (CollUtil.isNotEmpty(ruleInvoiceData)) {
                ruleInvoiceData.forEach(item -> {
                    RuleReportFormDto tempFormEntry = new RuleReportFormDto();
                    BeanUtils.copyBeanProp(tempFormEntry, item);
                    reportData.add(tempFormEntry);
                });
            }
            output.setRows(reportData);
        }
        return output;
    }

    /**
     * @param filter    过滤条件
     * @param basisList 基础数据，可为空
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RuleReportInvoiceVo>
     * @Description 根据查询条件查询开票信息
     * @Author xinpu
     * @Date 2024-08-22 11:11
     */
    private List<RuleReportInvoiceDto> getRuleReportInvoiceData(Map<String, MultiVauleFilterVo> filter, List<AcrcFormRuleBasis> basisList) {
        List<RuleReportInvoiceDto> output = new ArrayList<>();
        if (CollUtil.isEmpty(basisList)) {
            basisList = searchReportBasisData(filter);
        }
        if (CollUtil.isNotEmpty(basisList)) {
            // 查询相关字典码
            //验证是否
            Map<String, String> yesOrNoMap = acrcMdmService.loadDictDataMap(DictConstant.ACRC_YES_NO);
            //开票方式
            Map<String, String> invoiceMethodMap = acrcMdmService.loadDictDataMap(DictConstant.INVOICE_METHOD);
            //开票类型
            Map<String, String> invoiceTypeMap = acrcMdmService.loadDictDataMap(DictConstant.INVOICE_TYPE);
            //单张发票合并规则-允许多选，隔开
            Map<String, String> singleInvoiceMergeMap = acrcMdmService.loadDictDataMap(DictConstant.SINGLE_INVOICE_MERGE);
            //发票行项目合并规则
            Map<String, String> itemsInvoiceMergeMap = acrcMdmService.loadDictDataMap(DictConstant.ITEMS_INVOICE_MERGE);
            //单张发票拆分规则
            Map<String, String> singleInvoiceSplitMap = acrcMdmService.loadDictDataMap(DictConstant.SINGLE_INVOICE_SPLIT);
            //限量单位
            Map<String, String> limitUnitMap = acrcMdmService.loadDictDataMap(DictConstant.LIMIT_UNIT);
            //收票附件类型
            Map<String, String> ticketAttachmentTypeMap = acrcMdmService.loadDictDataMap(DictConstant.TICKET_ATTACHMENT_TYPE);
            //是否需录票
            Map<String, String> isNeedTicketRecordingMap = acrcMdmService.loadDictDataMap(DictConstant.IS_NEED_TICKET_RECORDING);
            // 查询交票时间
            List<String> businessIdList = basisList.stream()
                    .map(AcrcFormRuleBasis::getBusinessId)
                    .toList();
            Map<String, List<AcrcFormRuleTime>> submitInvoiceTimeMap = ruleTimeService.list(new LambdaQueryWrapper<AcrcFormRuleTime>()
                            .eq(AcrcFormRuleTime::getCategory, AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME)
                            .and(o -> ListUtil.partition(businessIdList, 1000)
                                    .forEach(subList -> o.or().in(AcrcFormRuleTime::getBusinessId, subList))))
                    .stream()
                    .collect(Collectors.groupingBy(AcrcFormRuleTime::getBusinessId));
            basisList.forEach(basisItem -> {
                // 1，开票信息：一个单据只会有一行
                RuleReportInvoiceDto invoiceEntry = new RuleReportInvoiceDto();
                invoiceEntry.setBusinessId(basisItem.getBusinessId());
                //配置维度：销售组织，事业部，客户
                invoiceEntry.setSalesOrg(joinCodeAndText(basisItem.getSalesOrg(), basisItem.getSalesOrgTxt()));
                invoiceEntry.setBu(joinCodeAndText(basisItem.getBu(), basisItem.getBuTxt()));
                invoiceEntry.setCustomer(joinCodeAndText(basisItem.getCustomer(), basisItem.getCustomerTxt()));
                //基本信息：所属集团，标准系统
                invoiceEntry.setGrpDesc(basisItem.getGrpDesc());
                String sysCode = basisItem.getSysCode();
                if (StringUtils.isNotEmpty(sysCode)) {
                    invoiceEntry.setSysCode(joinCodeAndText(sysCode, basisItem.getSysTxt()));
                }
                //开票前置条件：开票方式，开票类型
                invoiceEntry.setInvoiceMethod(invoiceMethodMap.get(basisItem.getInvoiceMethod()));
                invoiceEntry.setInvoiceType(invoiceTypeMap.get(basisItem.getInvoiceType()));
                //票面要求：单张发票合并规则，借项单独开票，原因，发票行项目合并规则，单张发票拆分规则，客户开票限额，客户开票限量，限量单位
                // 单张发票合并规则-允许多选，隔开
                String tempSingleInvoiceMerge = basisItem.getSingleInvoiceMerge();
                if (StringUtils.isNotEmpty(tempSingleInvoiceMerge)) {
                    List<String> tempSingleInvoiceMergeList = Arrays.asList(tempSingleInvoiceMerge.split(AcrcRuleConstant.DELIMITER));
                    String convertSingleInvoiceMerge = tempSingleInvoiceMergeList.stream()
                            .map(singleInvoiceMergeMap::get)
                            .collect(Collectors.joining(AcrcRuleConstant.DELIMITER_CN));
                    invoiceEntry.setSingleInvoiceMerge(convertSingleInvoiceMerge);
                }

                if (basisItem.getSeparInvoice() != null) {
                    invoiceEntry.setSeparInvoice(yesOrNoMap.get(String.valueOf(basisItem.getSeparInvoice())));
                }
                invoiceEntry.setSeparInvoiceRemark(basisItem.getSeparInvoiceRemark());
                invoiceEntry.setItemsInvoiceMerge(itemsInvoiceMergeMap.get(basisItem.getItemsInvoiceMerge()));
                invoiceEntry.setSingleInvoiceSplit(singleInvoiceSplitMap.get(basisItem.getSingleInvoiceSplit()));
                invoiceEntry.setInvoiceLimit(basisItem.getInvoiceLimit());
                invoiceEntry.setLimitNum(basisItem.getLimitNum());
                invoiceEntry.setLimitUnit(limitUnitMap.get(basisItem.getLimitUnit()));
                //发票备注
                invoiceEntry.setInvoiceRemark(basisItem.getInvoiceRemarkTxt());
                // 交票时间
                invoiceEntry.setSubmitInvoiceTime(AcrcRuleUtil.queryExportRuleTimeDesc(submitInvoiceTimeMap.get(basisItem.getBusinessId())));
                //交票要求：是否需要交票附件，交票附件数量，交票附件盖章类型，具体要求，客户是否反馈收票证明，是否需录票，企业录票原因
                invoiceEntry.setIsTicketSubmitAttachment(yesOrNoMap.get(String.valueOf(basisItem.getIsTicketSubmitAttachment())));
                invoiceEntry.setTicketAttachmentNum(basisItem.getTicketAttachmentNum());
                invoiceEntry.setTicketAttachmentType(ticketAttachmentTypeMap.get(basisItem.getTicketAttachmentType()));
                invoiceEntry.setTicketAttachmentRequirement(basisItem.getTicketAttachmentRequirement());
                invoiceEntry.setTicketAttachmentFeedback(yesOrNoMap.get(String.valueOf(basisItem.getTicketAttachmentFeedback())));
                invoiceEntry.setIsNeedTicketRecording(isNeedTicketRecordingMap.get(String.valueOf(basisItem.getIsNeedTicketRecording())));
                invoiceEntry.setTicketRecordingRemark(basisItem.getTicketRecordingRemark());
                // 唯一key：业务单号+基础数据数据库id
                invoiceEntry.setRuleFormId(String.join(AcrcConstant.STR_CONNECTOR, basisItem.getBusinessId(), String.valueOf(basisItem.getId())));
                //592 添加订单渠道
                invoiceEntry.setOrderChannel(basisItem.getOrderChannel());
                invoiceEntry.setOrderChannelTxt(basisItem.getOrderChannelTxt());
                invoiceEntry.setManualInvoiceRequirement(basisItem.getManualInvoiceRequirement());
                invoiceEntry.setManualModifyInvoice(yesOrNoMap.get(String.valueOf(basisItem.getManualModifyInvoice())));
                output.add(invoiceEntry);
            });
        }
        return output;
    }

    @Override
    @Slave
    public TableDataInfo<RuleReportFormDto> handleReportCaData(TableDataInfo<AcrcFormRuleBasis> tableBasisData, Map<String, MultiVauleFilterVo> filter) {
        TableDataInfo<RuleReportFormDto> output = new TableDataInfo<>();
        output.setCode(tableBasisData.getCode());
        output.setMsg(tableBasisData.getMsg());
        output.setTotal(tableBasisData.getTotal());
        List<AcrcFormRuleBasis> basisList = tableBasisData.getRows();
        if (CollUtil.isNotEmpty(basisList)) {
            List<RuleReportFormDto> reportData = new ArrayList<>();
            List<RuleReportCaDto> ruleCaData = getRuleReportCaData(filter, basisList);
            if (CollUtil.isNotEmpty(ruleCaData)) {
                ruleCaData.forEach(item -> {
                    RuleReportFormDto tempFormEntry = new RuleReportFormDto();
                    BeanUtils.copyBeanProp(tempFormEntry, item);
                    reportData.add(tempFormEntry);
                });
            }
            output.setRows(reportData);
        }
        return output;
    }

    /**
     * @param filter    过滤条件
     * @param basisList 基础数据，可为空
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RuleReportFormVo>
     * @Description 根据查询条件查询清账数据
     * @Author xinpu
     * @Date 2024-08-22 11:14
     */
    private List<RuleReportCaDto> getRuleReportCaData(Map<String, MultiVauleFilterVo> filter, List<AcrcFormRuleBasis> basisList) {
        List<RuleReportCaDto> output = new ArrayList<>();
        if (CollUtil.isEmpty(basisList)) {
            basisList = searchReportBasisData(filter);
        }
        if (CollUtil.isNotEmpty(basisList)) {
            // 账期控制类型
            Map<String, String> avCreditMap = acrcMdmService.loadDictDataMap(DictConstant.AR01_KUNNR_ATTR);
            //ACRC回款明细信息来源
            Map<String, String> inforSourcesMap = acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES);
            //ACRC清账方式
            Map<String, String> camMap = acrcMdmService.loadDictDataMap(DictConstant.CAM);
            List<String> businessIdList = basisList.stream()
                    .map(AcrcFormRuleBasis::getBusinessId)
                    .toList();
            Map<String, List<AcrcFormRuleCa>> caMap = ruleCaService.list(new LambdaQueryWrapper<AcrcFormRuleCa>()
                            .and(o -> ListUtil.partition(businessIdList, 1000)
                                    .forEach(subList -> o.or().in(AcrcFormRuleCa::getBusinessId, subList))))
                    .stream()
                    .collect(Collectors.groupingBy(AcrcFormRuleCa::getBusinessId));
            basisList.forEach(basisItem -> {
                List<AcrcFormRuleCa> caList = caMap.get(basisItem.getBusinessId());
                if (CollUtil.isNotEmpty(caList)) {
                    caList.forEach(caItem -> {
                        RuleReportCaDto caEntry = new RuleReportCaDto();
                        caEntry.setBusinessId(caItem.getBusinessId());
                        //配置维度：销售组织，事业部，客户，信贷范围
                        caEntry.setSalesOrg(joinCodeAndText(basisItem.getSalesOrg(), basisItem.getSalesOrgTxt()));
                        caEntry.setBu(joinCodeAndText(basisItem.getBu(), basisItem.getBuTxt()));
                        caEntry.setCustomer(joinCodeAndText(basisItem.getCustomer(), basisItem.getCustomerTxt()));
                        caEntry.setKkber(caItem.getKkber());
                        //基本信息：所属集团，标准系统
                        caEntry.setGrpDesc(basisItem.getGrpDesc());
                        String sysCode = basisItem.getSysCode();
                        if (StringUtils.isNotEmpty(sysCode)) {
                            caEntry.setSysCode(joinCodeAndText(sysCode, basisItem.getSysTxt()));
                        }

                        //清账规则：账期控制类型，回款明细信息来源，清账方式，清账附件数量
                        caEntry.setAvCredit(avCreditMap.get(caItem.getAvCredit()));
                        caEntry.setInforSources(inforSourcesMap.get(caItem.getInforSources()));
                        caEntry.setCam(camMap.get(caItem.getCam()));
                        caEntry.setCamAttachmentNum(caItem.getCamAttachmentNum());
                        // 唯一key：业务单号+清账数据数据库id
                        caEntry.setRuleFormId(String.join(AcrcConstant.STR_CONNECTOR, basisItem.getBusinessId(), String.valueOf(caItem.getId())));
                        //592 添加订单渠道
                        caEntry.setOrderChannel(basisItem.getOrderChannel());
                        caEntry.setOrderChannelTxt(basisItem.getOrderChannelTxt());
                        //录单后匹配等待时长
                        caEntry.setStacWaitTime(caItem.getStacWaitTime());
                        output.add(caEntry);
                    });
                }
            });
        }
        return output;
    }

    @Override
    public Map exportRuleReportData(Map<String, MultiVauleFilterVo> filter) {
        Map output = new LinkedHashMap<>();
        List<RuleReportAccountDto> accountList = new ArrayList<>();
        List<RuleReportContactDto> contactList = new ArrayList<>();
        List<RuleReportInvoiceDto> invoiceList = new ArrayList<>();
        List<RuleReportCaDto> caList = new ArrayList<>();
        output.put(AcrcRuleConstant.RPT_DATA_TYPE_ACCOUNT_TXT, accountList);
        output.put(AcrcRuleConstant.RPT_DATA_TYPE_CONTACTS_TXT, contactList);
        output.put(AcrcRuleConstant.RPT_DATA_TYPE_INVOICE_TXT, invoiceList);
        output.put(AcrcRuleConstant.RPT_DATA_TYPE_CA_TXT, caList);
        List<AcrcFormRuleBasis> basisList = searchReportBasisData(filter);
        if (CollUtil.isNotEmpty(basisList)) {
            accountList.addAll(getRuleReportAccountData(filter, basisList));
            contactList.addAll(getRuleReportContactData(filter, basisList));
            invoiceList.addAll(getRuleReportInvoiceData(filter, basisList));
            caList.addAll(getRuleReportCaData(filter, basisList));
        }
        return output;
    }

    @Override
    public Map exportRuleReportDataByCode(Map<String, MultiVauleFilterVo> filter) {
        Map output = new LinkedHashMap<>();
        List<RuleReportAccountDto> accountList = new ArrayList<>();
        List<RuleReportContactDto> contactList = new ArrayList<>();
        List<RuleReportInvoiceDto> invoiceList = new ArrayList<>();
        List<RuleReportCaDto> caList = new ArrayList<>();
        output.put(AcrcRuleConstant.RPT_DATA_TYPE_ACCOUNT_TXT, accountList);
        output.put(AcrcRuleConstant.RPT_DATA_TYPE_CONTACTS_TXT, contactList);
        output.put(AcrcRuleConstant.RPT_DATA_TYPE_INVOICE_TXT, invoiceList);
        output.put(AcrcRuleConstant.RPT_DATA_TYPE_CA_TXT, caList);
        List<AcrcFormRuleBasis> basisList = searchReportBasisData(filter);
        if (CollUtil.isNotEmpty(basisList)) {
            accountList.addAll(getRuleReportAccountDataByCode(filter, basisList));
            contactList.addAll(getRuleReportContactDataByCode(filter, basisList));
            invoiceList.addAll(getRuleReportInvoiceDataByCode(filter, basisList));
            caList.addAll(getRuleReportCaDataByCode(filter, basisList));
        }
        return output;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ReturnMsg> markDeletionAndSendToSap(List<String> businessIdList) {
        markDeletionAcrcRule(businessIdList);
        List<ReturnMsg> result = new ArrayList<>();
        CollUtil.addAll(result, synRuleToSap(businessIdList));
        //同步票易通
        List<String> pytRuleIdList = getPytRuleIdList(businessIdList);
        if(CollUtil.isNotEmpty(pytRuleIdList)){
            CollUtil.addAll(result, syncRuleStatusToPytByBatch(pytRuleIdList, 0));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ReturnMsg> cancelMarkDeletionAndSendToSap(List<String> businessIdList) {
        cancelMarkDeletionAcrcRule(businessIdList);
        List<ReturnMsg> result = new ArrayList<>();
        CollUtil.addAll(result, synRuleToSap(businessIdList));
        //同步票易通
        List<String> pytRuleIdList = getPytRuleIdList(businessIdList);
        if(CollUtil.isNotEmpty(pytRuleIdList)){
            CollUtil.addAll(result, syncRuleStatusToPytByBatch(pytRuleIdList, 1));
        }
        return result;
    }

    private List<String> getPytRuleIdList(List<String> businessIdList){
        if(CollUtil.isEmpty(businessIdList)){
            return Collections.emptyList();
        }
        List<AcrcFormRuleBasis> basisRuleList = ruleBasisService.list(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                .in(AcrcFormRuleBasis::getBusinessId, businessIdList));
        if(CollUtil.isNotEmpty(basisRuleList)){
            return basisRuleList.stream().map(AcrcFormRuleBasis::getPytRuleId)
                    .filter(StringUtils::isNotEmpty).distinct()
                    .toList();
        }
        return Collections.emptyList();
    }

    @Slave
    @Override
    public List<EmplInfoDTO> querySaleEmployeeInfo(String emplInfo) {
        List<EmplInfoDTO> dtoList = new ArrayList<>();
        List<SysUser> list = acrcMdmService.getUserBySuggest(emplInfo);
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(item ->
                    dtoList.add(new EmplInfoDTO(item.getUserName(), item.getUserFullName(), item.getPhonenumber()))
            );
        }
        return dtoList;
    }

    @Override
    public List<CustomerSaleDeptDTO> querySaleDepartment(List<CustomerSaleDeptDTO> customerSaleDeptDTO) {
        List<MdmCustomerSales> params = customerSaleDeptDTO.stream()
                .map(m -> {
                    MdmCustomerSales sales = new MdmCustomerSales();
                    sales.setKunnr(m.getCustomer());
                    sales.setVkorg(m.getSalesOrg());
                    sales.setSpart(m.getBu());
                    return sales;
                })
                .toList();
        List<MdmCustomerSales> list = acrcMdmService.getCustomerSalesBatch(params);
        if (CollUtil.isNotEmpty(list)) {
            return list.stream()
                    .map(m -> {
                        CustomerSaleDeptDTO saleDeptDTO = new CustomerSaleDeptDTO();
                        saleDeptDTO.setSalesOrg(m.getVkorg());
                        saleDeptDTO.setCustomer(m.getKunnr());
                        saleDeptDTO.setSaleDepartment(m.getVkbur());
                        if (StringUtils.isNotEmpty(m.getVkbur())) {
                            //有根据销售办事处的code进行缓存，所以就放在循环中处理了
                            saleDeptDTO.setSaleDepartmentTxt(acrcMdmService.getCustomerSaleOfficeName(m.getVkbur()));
                        }
                        return saleDeptDTO;
                    })
                    .distinct()
                    .toList();
        }
        return List.of();
    }

    private void checkImportCamData(List<RuleCaExcelDTO> caList, int camStartRow, List<String> camErrorList) throws Exception{
        List<String> tempErrorList = new ArrayList<>();
        String nullFormat = "{0}字段为空";
        String notInFormat = "{0}字段值在选项中不存在";
        String txtFormat = "{0}";
        String msgFormat = "第{0}行{1}";
        List<String> nullFieldList = new ArrayList<>();
        List<String> notInFieldList = new ArrayList<>();
        List<String> txtFieldList = new ArrayList<>();
        List<String> rowMsgList = new ArrayList<>();
        // 配置数据
        List<MdmRuleCamInfo> camCfgInfoList = ruleCamInfoService.list();
        //ACRC回款明细信息来源
        Map<String, String> inforSourcesMap = acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES);
        //ACRC清账方式
        Map<String, String> camMap = acrcMdmService.loadDictDataMap(DictConstant.CAM);
        Map<String, String> checkRequestFieldMap = new HashMap<>();
        for (int i = 0; i < caList.size(); i++) {
            RuleCaExcelDTO item = caList.get(i);
            int currRowNum = camStartRow + i + 1;
            nullFieldList.clear();
            notInFieldList.clear();
            txtFieldList.clear();
            rowMsgList.clear();
            // 销售组织，事业部，客户，信贷范围，回款明细信息来源，清账方式
            checkRequestFieldMap.put("销售组织", item.getSalesOrg());
            checkRequestFieldMap.put("事业部", item.getBu());
            checkRequestFieldMap.put("客户", item.getCustomer());
            checkRequestFieldMap.put("信贷范围", item.getKkber());
            checkRequestFieldMap.put("回款明细信息来源", item.getInforSources());
            checkRequestFieldMap.put("清账方式", item.getCam());
            checkImportRequestStrField(checkRequestFieldMap, nullFieldList);
            // 有效性检查
            if (StringUtils.isNotEmpty(item.getInforSources())) {
                // 转换有前导零的字段值-清账方式，回款明细信息来源
                item.setInforSources(handleLeadZero(item.getInforSources(), 2));
                checkImportValid(inforSourcesMap, "回款明细信息来源", item.getInforSources(), notInFieldList);
            }
            if (StringUtils.isNotEmpty(item.getCam())) {
                // 转换有前导零的字段值-清账方式，回款明细信息来源
                item.setCam(handleLeadZero(item.getCam(), 2));
                checkImportValid(camMap, "清账方式", item.getCam(), notInFieldList);
            }
            // 实时验证账期控制类型校验
            checkImportCamAvCredit(item, txtFieldList, camCfgInfoList);

            if (CollUtil.isNotEmpty(nullFieldList)) {
                rowMsgList.add(MessageFormat.format(nullFormat, String.join(AcrcRuleConstant.CAESURA_CN, nullFieldList)));
            }
            if (CollUtil.isNotEmpty(notInFieldList)) {
                rowMsgList.add(MessageFormat.format(notInFormat, String.join(AcrcRuleConstant.CAESURA_CN, notInFieldList)));
            }
            if (CollUtil.isNotEmpty(txtFieldList)) {
                rowMsgList.add(MessageFormat.format(txtFormat, String.join(AcrcRuleConstant.CAESURA_CN, txtFieldList)));
            }
            if (CollUtil.isNotEmpty(rowMsgList)) {
                tempErrorList.add(MessageFormat.format(msgFormat, currRowNum, String.join(AcrcRuleConstant.DELIMITER_CN, rowMsgList)));
            }
        }

        if (CollUtil.isNotEmpty(tempErrorList)) {
            camErrorList.add(String.join(AcrcRuleConstant.SEMICOLON_CN, tempErrorList));
        }
    }

    private void checkImportCamAvCredit(RuleCaExcelDTO item, List<String> msgFieldList, List<MdmRuleCamInfo> camCfgInfoList) {
        List<CustomerKkberDTO> avCreditlist = acrcMdmService.queryCustomerKkber(item.getSalesOrg(), item.getCustomer(), item.getBu());
        if (CollUtil.isEmpty(avCreditlist)) {
            msgFieldList.add("根据销售组织事业部和客户编码没有查到账期控制类型主数据");
        } else {
            Map<String, String> avCreditMap = avCreditlist.stream()
                    .collect(Collectors.toMap(CustomerKkberDTO::getKkber, CustomerKkberDTO::getAvCredit, (v1, v2) -> v1));
            // 主数据的账期控制类型
            String tempAvCredit = avCreditMap.get(item.getKkber());
            if (StringUtils.isEmpty(tempAvCredit)) {
                msgFieldList.add("根据信贷范围没有账期控制类型主数据");
            } else {
                // 赋值账期控制类型
                item.setAvCredit(tempAvCredit);
                // 校验是否符合配置表要求
                boolean validCamCfgInfo = camCfgInfoList.stream()
                        .anyMatch(camInfo -> item.getInforSources().equals(camInfo.getInforSources())
                                && item.getCam().equals(camInfo.getCam())
                                && item.getAvCredit().equals(camInfo.getAvCredit()));
                // 若不符合要求，提示：账期控制类型发生变更，请重新确认清账规则
                if (!validCamCfgInfo) {
                    msgFieldList.add("账期控制类型与清账规则不匹配");
                }
            }
        }
    }

    private void checkImportInvoiceData(List<RuleInvoiceExcelDTO> invoiceList, int invoiceStartRow, List<String> invoiceErrorList, Map<String, String> yesOrNoMap, Map<String, String> ruleInvoiceMethodMap) throws Exception{
        List<String> tempErrorList = new ArrayList<>();
        String nullFormat = "{0}字段为空";
        String notInFormat = "{0}字段值在选项中不存在";
        String msgFormat = "第{0}行{1}";
        List<String> nullFieldList = new ArrayList<>();
        List<String> notInFieldList = new ArrayList<>();
        List<String> rowMsgList = new ArrayList<>();
        //开票方式
        Map<String, String> invoiceMethodMap = acrcMdmService.loadDictDataMap(DictConstant.INVOICE_METHOD);
        //DictConstant.INVOICE_TYPE-开票类型：增票，普票，电子票等，后端用
        //单张发票合并规则
        Map<String, String> singleInvoiceMergeMap = acrcMdmService.loadDictDataMap(DictConstant.SINGLE_INVOICE_MERGE);
        //发票行项目合并规则
        Map<String, String> itemsInvoiceMergeMap = acrcMdmService.loadDictDataMap(DictConstant.ITEMS_INVOICE_MERGE);
        //单张发票拆分规则
        Map<String, String> singleInvoiceSplitMap = acrcMdmService.loadDictDataMap(DictConstant.SINGLE_INVOICE_SPLIT);
        //限量单位
        Map<String, String> limitUnitMap = acrcMdmService.loadDictDataMap(DictConstant.LIMIT_UNIT);
        //收票附件类型
        Map<String, String> ticketAttachmentTypeMap = acrcMdmService.loadDictDataMap(DictConstant.TICKET_ATTACHMENT_TYPE);
        //是否需录票
        Map<String, String> isNeedTicketRecordingMap = acrcMdmService.loadDictDataMap(DictConstant.IS_NEED_TICKET_RECORDING);
        Map<String, String> checkRequestFieldMap = new HashMap<>();
        for (int i = 0; i < invoiceList.size(); i++) {
            RuleInvoiceExcelDTO item = invoiceList.get(i);
            String keyStr = String.join(AcrcConstant.STR_CONNECTOR, item.getSalesOrg(), item.getCustomer(), item.getBu());
            int currRowNum = invoiceStartRow + i + 1;
            nullFieldList.clear();
            notInFieldList.clear();
            rowMsgList.clear();
            // 销售组织，事业部，客户，开票方式，单张发票合并规则，借项单独开票，是否需要交票附件，客户是否反馈收票证明，是否需录票
            checkRequestFieldMap.put("销售组织", item.getSalesOrg());
            checkRequestFieldMap.put("事业部", item.getBu());
            checkRequestFieldMap.put("客户", item.getCustomer());
            checkRequestFieldMap.put("开票方式", item.getInvoiceMethod());
//            checkRequestFieldMap.put("单张发票合并规则", item.getSingleInvoiceMerge());
            checkRequestFieldMap.put("借项单独开票", item.getSeparInvoice());
            //开票方式是对账开票的，才要求必填
            if (AcrcRuleConstant.INVOICE_METHOD_02.equals(invoiceMethodMap.get(keyStr))) {
                checkRequestFieldMap.put("是否需要交票附件", item.getIsTicketSubmitAttachment());
                checkRequestFieldMap.put("客户是否反馈收票证明", item.getTicketAttachmentFeedback());
                checkRequestFieldMap.put("是否需录票", item.getIsNeedTicketRecording());
            }
            checkRequestFieldMap.put("是否人工修改开票", item.getManualModifyInvoice());
            checkImportRequestStrField(checkRequestFieldMap, nullFieldList);
            // 有效性检查
            if (StringUtils.isNotEmpty(item.getInvoiceMethod())) {
                // 开票方式：转换有前导零的字段值
                item.setInvoiceMethod(handleLeadZero(item.getInvoiceMethod(), 2));
                // 有效性校验
                checkImportValid(invoiceMethodMap, "开票方式", item.getInvoiceMethod(), notInFieldList);
            }
            // 单张发票合并规则校验
//            checkImportSingleInvoiceMergeData(singleInvoiceMergeMap, "单张发票合并规则", item.getSingleInvoiceMerge(), notInFieldList);
            checkImportValid(yesOrNoMap, "借项单独开票", item.getSeparInvoice(), notInFieldList);
//            checkImportValid(itemsInvoiceMergeMap, "发票行项目合并规则", item.getItemsInvoiceMerge(), notInFieldList);
//            checkImportValid(singleInvoiceSplitMap, "单张发票拆分规则", item.getSingleInvoiceSplit(), notInFieldList);
            checkImportValid(yesOrNoMap, "是否需要交票附件", item.getIsTicketSubmitAttachment(), notInFieldList);
            checkImportValid(yesOrNoMap, "客户是否反馈收票证明", item.getTicketAttachmentFeedback(), notInFieldList);
            checkImportValid(isNeedTicketRecordingMap, "是否需录票明", item.getIsNeedTicketRecording(), notInFieldList);
            checkImportValid(yesOrNoMap, "是否人工修改开票", item.getManualModifyInvoice(), notInFieldList);
            // 有前置条件的必填项校验
            // 借项单独开票=1是，原因必填
            checkSingleImportRequestStrField(AcrcConstant.COMM_YES_NUMBER.equals(item.getSeparInvoice()),
                    "原因", item.getSeparInvoiceRemark(), nullFieldList);
            if (!AcrcConstant.COMM_YES_NUMBER.equals(item.getSeparInvoice())) {
                // 清空原因
                item.setSeparInvoiceRemark(null);
            }
            if (AcrcRuleConstant.ACRC_SINGLE_INVOICE_SPLIT_AMOUNT.equals(item.getSingleInvoiceSplit())) {
                if (item.getInvoiceLimit() == null) {
                    // 单张发票拆分规则=1金额，客户开票限额必填
                    nullFieldList.add("客户开票限额");
                }
                // 清空：客户开票限量，限量单位
                item.setLimitNum(null);
                item.setLimitUnit(null);
            } else if (AcrcRuleConstant.ACRC_SINGLE_INVOICE_SPLIT_NUM.equals(item.getSingleInvoiceSplit())) {
                // 单张发票拆分规则=2数量，客户开票限量，限量单位必填
                if (item.getLimitNum() == null) {
                    nullFieldList.add("客户开票限量");
                }
                checkSingleImportRequestStrField(true, "限量单位", item.getLimitUnit(), nullFieldList);
                checkImportValid(limitUnitMap, "限量单位", item.getLimitUnit(), notInFieldList);
                // 清空：客户开票限额
                item.setInvoiceLimit(null);
            }
            if (AcrcConstant.COMM_YES_NUMBER.equals(item.getIsTicketSubmitAttachment())) {
                // 是否需要交票附件=1是，交票附件盖章类型必填
                checkSingleImportRequestStrField(true, "交票附件盖章类型", item.getTicketAttachmentType(), nullFieldList);
                checkImportValid(ticketAttachmentTypeMap, "交票附件盖章类型", item.getTicketAttachmentType(), notInFieldList);
            } else {
                // 清空：交票附件盖章类型
                item.setTicketAttachmentType(null);
            }
            // 是否需录票=2是-企业，企业录票原因必填
            checkSingleImportRequestStrField(AcrcRuleConstant.IMPORT_NEED_TICKET_RECORDING_2.equals(item.getIsNeedTicketRecording()),
                    "企业录票原因", item.getTicketRecordingRemark(), nullFieldList);

            if (CollUtil.isNotEmpty(nullFieldList)) {
                rowMsgList.add(MessageFormat.format(nullFormat, String.join(AcrcRuleConstant.CAESURA_CN, nullFieldList)));
            }
            if (CollUtil.isNotEmpty(notInFieldList)) {
                rowMsgList.add(MessageFormat.format(notInFormat, String.join(AcrcRuleConstant.CAESURA_CN, notInFieldList)));
            }
            if (CollUtil.isNotEmpty(rowMsgList)) {
                tempErrorList.add(MessageFormat.format(msgFormat, currRowNum, String.join(AcrcRuleConstant.DELIMITER_CN, rowMsgList)));
            }
        }
        if (CollUtil.isNotEmpty(tempErrorList)) {
            invoiceErrorList.add(String.join(AcrcRuleConstant.SEMICOLON_CN, tempErrorList));
        }
    }

    private void checkImportContactsData(List<RuleContactsExcelDTO> contactsList, int contactsStartRow, List<String> contactsErrorList, Map<String, String> yesOrNoMap) throws Exception{
        List<String> tempErrorList = new ArrayList<>();
        String nullFormat = "{0}字段为空";
        String notInFormat = "{0}字段值在选项中不存在";
        String errorFormat = "{0}字段值格式错误";
        String txtFormat = "{0}";
        String msgFormat = "第{0}行{1}";
        List<String> nullFieldList = new ArrayList<>();
        List<String> notInFieldList = new ArrayList<>();
        List<String> errorFieldList = new ArrayList<>();
        List<String> txtFieldList = new ArrayList<>();
        List<String> rowMsgList = new ArrayList<>();
        Map<String, String> checkRequestFieldMap = new HashMap<>();
        // 按销售组织，事业部，客户编码维度分组校验数据
        for (int i = 0; i < contactsList.size(); i++) {
            contactsList.get(i).setRowNum(contactsStartRow + i);
        }
        contactsList.stream()
                .collect(Collectors.groupingBy(item -> genRuleKey(item.getSalesOrg(), item.getBu(), item.getCustomer())))
                .forEach((key, value) -> {
                    // 是否有业务员
                    boolean hasSalesMan = false;
                    for (RuleContactsExcelDTO item : value) {
                        int currRowNum = item.getRowNum() + 1;
                        nullFieldList.clear();
                        notInFieldList.clear();
                        errorFieldList.clear();
                        txtFieldList.clear();
                        rowMsgList.clear();
                        // 必填项：销售组织，事业部，客户，业务员域账号，业务员电话，客户联系人姓名
                        // 取消客户联系人电话必填项校验 Bug 130211-20240813
                        checkRequestFieldMap.put("销售组织", item.getSalesOrg());
                        checkRequestFieldMap.put("事业部", item.getBu());
                        checkRequestFieldMap.put("客户", item.getCustomer());
                        if (!hasSalesMan) {
                            checkRequestFieldMap.put("业务员域账号", item.getSalesMan());
                            checkRequestFieldMap.put("业务员电话", item.getSalesManPhone());
                            hasSalesMan = StringUtils.isNotEmpty(item.getSalesMan()) && StringUtils.isNotEmpty(item.getSalesManPhone());
                        }

                        checkRequestFieldMap.put("客户联系人姓名", item.getContactsName());
                        checkImportRequestStrField(checkRequestFieldMap, nullFieldList);
                        // 接收税票和接收询证二选一
                        if ((StringUtils.isEmpty(item.getIsTax()) && StringUtils.isEmpty(item.getIsInquirer()))
                                || (StringUtils.isNotEmpty(item.getIsTax()) && StringUtils.isNotEmpty(item.getIsInquirer()))) {
                            txtFieldList.add("接收税票和接收询证二选一");
                        } else {
                            if (StringUtils.isNotEmpty(item.getIsTax()) && !yesOrNoMap.containsKey(item.getIsTax())) {
                                notInFieldList.add("接收税票");
                            }
                            if (StringUtils.isNotEmpty(item.getIsInquirer()) && !yesOrNoMap.containsKey(item.getIsInquirer())) {
                                notInFieldList.add("接收询证");
                            }
                        }
//                        if (AcrcConstant.COMM_YES_NUMBER.equals(item.getIsInquirer()) && StringUtils.isEmpty(item.getContactsEmail())) {
//                            // 接收询证=1是，客户联系人邮箱必填
//                            nullFieldList.add("客户联系人邮箱");
//                        }
                        // 校验格式，取消格式校验 Bug 130211-20240813
                        // 恢复收集格式校验 TASK 143100 20241211
                        if (StringUtils.isNotEmpty(item.getSalesManPhone()) && !Validator.isMobile(item.getSalesManPhone())) {
                            errorFieldList.add("业务员电话");
                        }
                        if (StringUtils.isNotEmpty(item.getContactsPhone()) && !Validator.isMobile(item.getContactsPhone())) {
                            errorFieldList.add("客户联系人电话");
                        }

                        // 客户联系人邮箱格式校验
                        if (StringUtils.isNotEmpty(item.getContactsEmail()) && !Validator.isEmail(item.getContactsEmail())) {
                            errorFieldList.add("客户联系人邮箱");
                        }

                        if (CollUtil.isNotEmpty(nullFieldList)) {
                            rowMsgList.add(MessageFormat.format(nullFormat, String.join(AcrcRuleConstant.CAESURA_CN, nullFieldList)));
                        }
                        if (CollUtil.isNotEmpty(notInFieldList)) {
                            rowMsgList.add(MessageFormat.format(notInFormat, String.join(AcrcRuleConstant.CAESURA_CN, notInFieldList)));
                        }
                        if (CollUtil.isNotEmpty(errorFieldList)) {
                            rowMsgList.add(MessageFormat.format(errorFormat, String.join(AcrcRuleConstant.CAESURA_CN, errorFieldList)));
                        }
                        if (CollUtil.isNotEmpty(txtFieldList)) {
                            rowMsgList.add(MessageFormat.format(txtFormat, String.join(AcrcRuleConstant.CAESURA_CN, txtFieldList)));
                        }
                        if (CollUtil.isNotEmpty(rowMsgList)) {
                            tempErrorList.add(MessageFormat.format(msgFormat, currRowNum, String.join(AcrcRuleConstant.DELIMITER_CN, rowMsgList)));
                        }
                    }
                });

        if (CollUtil.isNotEmpty(tempErrorList)) {
            contactsErrorList.add(String.join(AcrcRuleConstant.SEMICOLON_CN, tempErrorList));
        }
    }

    private void checkImportBasisData(List<RuleBasisExcelDTO> basisList, int basisStartRow, List<String> basisErrorList, Map<String, String> yesOrNoMap, Map<String, String> invoiceMethodMap) throws Exception{
        List<String> tempErrorList = new ArrayList<>();
        String nullFormat = "{0}字段为空";
        String notInFormat = "{0}字段值在选项中不存在";
        String errorFormat = "{0}字段值格式错误";
        String numUnMtchFormat = "{0}数量不一致";
        String msgFormat = "第{0}行{1}";
        List<String> nullFieldList = new ArrayList<>();
        List<String> notInFieldList = new ArrayList<>();
        List<String> errorFieldList = new ArrayList<>();
        List<String> numUnMtchList = new ArrayList<>();
        List<String> rowMsgList = new ArrayList<>();
        //对账类型
        Map<String, String> accountTypeMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_TYPE);
        //对账信息来源
        Map<String, String> accountSourceMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_SOURCE);
        //对账规则导入
        Map<String, String> ruleImportMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_RULE_IMPORT);
        //对账数量比较
        Map<String, String> balanceCompareNumberTypeMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_COMPARE_NUMBER_TYPE);
        //对账金额比较
        Map<String, String> balanceCompareAmontTypeMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_COMPARE_AMOUNT_TYPE);
        //PGI日期
        Map<String, String> pgiDayMap = acrcMdmService.loadDictDataMap(DictConstant.PGI_DAY);
        //收票容差类型
        Map<String, String> ticketToleranceTypeMap = acrcMdmService.loadDictDataMap(DictConstant.TICKET_TOLERANCE_TYPE);
        //收票容差维度
        Map<String, String> ticketToleranceConditionMap = acrcMdmService.loadDictDataMap(DictConstant.TICKET_TOLERANCE_CONDITION);
        Map<String, String> checkRequestFieldMap = new HashMap<>();
        //所有销售组织和公司代码
        Map<String, String> vkorgBukrsMap = acrcMdmService.queryAllBukrsVkorgMap();

        Map<String, Long> cfgBillDiscountMrtlShareHeadIdMap = new HashMap<>();
        List<String> billDiscountShareTxtList = basisList.stream().map(RuleBasisExcelDTO::getBillDiscountShareTxt).filter(StringUtils::isNotEmpty).distinct().toList();
        if (CollUtil.isNotEmpty(billDiscountShareTxtList)) {
            List<CfgBillDiscountMrtlShareHead> tempList = cfgBillDiscountMrtlShareHeadService.list(new LambdaQueryWrapper<CfgBillDiscountMrtlShareHead>()
                    .and(wapper -> ListUtil.partition(billDiscountShareTxtList, 1000)
                            .forEach(subList -> wapper.or().in(CfgBillDiscountMrtlShareHead::getCfgName, subList))));
            cfgBillDiscountMrtlShareHeadIdMap.putAll(tempList.stream()
                    .collect(Collectors.toMap(CfgBillDiscountMrtlShareHead::getCfgName, CfgBillDiscountMrtlShareHead::getId)));
        }

        //红字发票物料分摊要求
        Map<String, Long> cfgCreditInvoiceMap = new HashMap<>();
        List<String> cfgCreditInvoiceNameList = basisList.stream().map(RuleBasisExcelDTO::getCreditInvoiceMrtlRequestTxt).filter(StringUtils::isNotEmpty).distinct().toList();
        if(CollUtil.isNotEmpty(cfgCreditInvoiceNameList)){
            List<CfgCreditInvoiceMrtlAllocation> tempList = cfgCreditInvoiceMrtlAllocationService.list(new LambdaQueryWrapper<CfgCreditInvoiceMrtlAllocation>()
                    .and(wapper -> ListUtil.partition(cfgCreditInvoiceNameList, 1000)
                            .forEach(subList -> wapper.or().in(CfgCreditInvoiceMrtlAllocation::getCfgName, subList))));
            cfgCreditInvoiceMap.putAll(tempList.stream()
                    .collect(Collectors.toMap(CfgCreditInvoiceMrtlAllocation::getCfgName, CfgCreditInvoiceMrtlAllocation::getId)));
        }


        for (int i = 0; i < basisList.size(); i++) {
            RuleBasisExcelDTO item = basisList.get(i);
            String keyStr = String.join(AcrcConstant.STR_CONNECTOR, item.getSalesOrg(), item.getCustomer(), item.getBu());
            // 赋值：票折费用分摊要求
            if (AcrcRuleConstant.COMMON_YES.equals(item.getHaveBillDiscount())) {
                item.setBillDiscountShare(cfgBillDiscountMrtlShareHeadIdMap.get(item.getBillDiscountShareTxt()));
            }
            int currRowNum = basisStartRow + i + 1;
            nullFieldList.clear();
            notInFieldList.clear();
            errorFieldList.clear();
            numUnMtchList.clear();
            rowMsgList.clear();
            // 必填项：销售组织，事业部，客户，所属集团，成本中心，对账信息来源，账单时间，对账类型，对账规则，对账数量比较，对账金额比较，PGI日期
            //开票方式是对账开票的，才要求必填
            if (AcrcRuleConstant.INVOICE_METHOD_02.equals(invoiceMethodMap.get(keyStr))) {
                checkRequestFieldMap.put("销售组织", item.getSalesOrg());
                checkRequestFieldMap.put("事业部", item.getBu());
                checkRequestFieldMap.put("客户", item.getCustomer());
                checkRequestFieldMap.put("所属集团", item.getGrpDesc());
                //有票折费用才校验成本中心必填
                if (StringUtils.equals(CommonConstants.COMM_ENABLED_Y, item.getHaveBillDiscount())) {
                    checkRequestFieldMap.put("成本中心", item.getCostCenter());
                }
                checkRequestFieldMap.put("对账信息来源", item.getBalanceAccountSource());
                checkRequestFieldMap.put("对账信息是否至共享", item.getAcctInfoShare());
                checkRequestFieldMap.put("账单时间", item.getBillTime());
                checkRequestFieldMap.put("对账类型", item.getBalanceAccountType());
                checkRequestFieldMap.put("对账规则", item.getRuleItem());
                checkRequestFieldMap.put("对账数量比较", item.getBalanceCompareNumberType());
                checkRequestFieldMap.put("对账金额比较", item.getBalanceCompareAmountType());
                checkRequestFieldMap.put("PGI日期", item.getPgiDay());
                checkRequestFieldMap.put("是否有票折费用", item.getHaveBillDiscount());
                checkRequestFieldMap.put("交票时间", item.getSubmitInvoiceTimes());
                checkRequestFieldMap.put("是否存在账扣", item.getExistAccountDeduction());
                checkImportRequestStrField(checkRequestFieldMap, nullFieldList);
            }
            // 有效性检查
            checkImportValid(yesOrNoMap, "开票前置", item.getPreInvoice(), notInFieldList);
            checkImportValid(yesOrNoMap, "对账信息是否至共享", item.getAcctInfoShare(), notInFieldList);
            checkImportValid(yesOrNoMap, "是否有票折费用", item.getHaveBillDiscount(), notInFieldList);
            checkImportValid(cfgBillDiscountMrtlShareHeadIdMap, "票折费用分摊要求", item.getBillDiscountShareTxt(), notInFieldList);
            checkImportValid(accountSourceMap, "对账信息来源", item.getBalanceAccountSource(), notInFieldList);
            checkImportValid(accountTypeMap, "对账类型", item.getBalanceAccountType(), notInFieldList);
            checkImportValid(yesOrNoMap, "是否存在账扣", item.getExistAccountDeduction(), notInFieldList);
            checkImportValid(yesOrNoMap, "是否存在账扣费用开红票", item.getExistCreditInvoice(), notInFieldList);
            checkImportValid(yesOrNoMap, "是否销方申请红字确认单", item.getSellerApplyCreditInvoice(), notInFieldList);
            checkImportValid(cfgCreditInvoiceMap, "红票物料选择要求", item.getCreditInvoiceMrtlRequestTxt(), notInFieldList);
            //校验成本中心
            if (StringUtils.isNotEmpty(item.getCostCenter())) {
                Map<String, String> costCenterMap = acrcMdmService.getCostCenterByCompanyCode(vkorgBukrsMap.get(item.getSalesOrg()));
                //给成本中心描述赋值
                if (!costCenterMap.isEmpty()) {
                    item.setCostCenterTxt(costCenterMap.get(item.getCostCenter()));
                }
                checkImportValid(costCenterMap, "成本中心", item.getCostCenter(), notInFieldList);
            }
            // 校验对账规则
            handleImportBasisRuleItem(item, ruleImportMap, notInFieldList);
            checkImportValid(balanceCompareNumberTypeMap, "对账数量比较", item.getBalanceCompareNumberType(), notInFieldList);
            checkImportValid(balanceCompareAmontTypeMap, "对账金额比较", item.getBalanceCompareAmountType(), notInFieldList);
            checkImportValid(pgiDayMap, "PGI日期", item.getPgiDay(), notInFieldList);

            if (AcrcRuleConstant.INVOICE_METHOD_02.equals(invoiceMethodMap.get(keyStr))) {
                // 有前置条件的必填项校验
                checkImportBasisExtRequired(item, nullFieldList, errorFieldList);
                // 收票容差4个字段校验，要么都有值，要么都无值
                checkImportBasisTicketData(item, ticketToleranceTypeMap, ticketToleranceConditionMap, nullFieldList, notInFieldList);
                // 数量容差起止校验，必须同时有值或同时为空
                checkImportBasisQuantityTolerance(item, nullFieldList, errorFieldList);
            }
            // 校验账单时间数量和结算数据区间数量是否一致
            checkBillTimeNumMatch(item, numUnMtchList);

            if (CollUtil.isNotEmpty(nullFieldList)) {
                rowMsgList.add(MessageFormat.format(nullFormat, String.join(AcrcRuleConstant.CAESURA_CN, nullFieldList)));
            }
            if (CollUtil.isNotEmpty(notInFieldList)) {
                rowMsgList.add(MessageFormat.format(notInFormat, String.join(AcrcRuleConstant.CAESURA_CN, notInFieldList)));
            }
            if (CollUtil.isNotEmpty(errorFieldList)) {
                rowMsgList.add(MessageFormat.format(errorFormat, String.join(AcrcRuleConstant.CAESURA_CN, errorFieldList)));
            }
            if (CollUtil.isNotEmpty(numUnMtchList)) {
                rowMsgList.add(MessageFormat.format(numUnMtchFormat, String.join(AcrcRuleConstant.CAESURA_CN, numUnMtchList)));
            }
            if (CollUtil.isNotEmpty(rowMsgList)) {
                tempErrorList.add(MessageFormat.format(msgFormat, currRowNum, String.join(AcrcRuleConstant.DELIMITER_CN, rowMsgList)));
            }
        }
        if (CollUtil.isNotEmpty(tempErrorList)) {
            basisErrorList.add(String.join(AcrcRuleConstant.SEMICOLON_CN, tempErrorList));
        }
    }

    /**
     * @param uri    接口地址
     * @param synSap 同步数据
     * @return cn.wilmar.acrc.domain.rfc.ReturnMsg
     * @Description 推送客户结算规则维护数据至SAP
     * @Author xinpu
     * @Date 2024-08-23 11:02
     */
    public ReturnMsg sendAcrcRuleInfo(String uri, RuleSynSap synSap) {
        Map<String, String> headers = new HashMap<>();
        headers.put(MuleHeaderContants.SOURCE_SYS_ID, AcrcMuleRequestUriConstant.SOURCE_SYS_ID_CCP);
        headers.put(MuleHeaderContants.TARGET_SYS_ID, AcrcMuleRequestUriConstant.TARGET_SYS_ID_SAP);
        headers.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.AR_CONFIGURATION.getServiceName());
        String result = muleService.doPost(uri, JSONUtil.toJsonStr(synSap), headers, "同步ACRC规则至SAP", InterfaceType.SYN_ACRC_RULE);
        return JSONUtil.toBean(result, ReturnMsg.class);
    }

    /**
     * @param str    字符串
     * @param length 长度
     * @return java.lang.String
     * @Description 处理前导零，为空时不做处理
     * @Author xinpu
     * @Date 2024-07-23 16:04
     */
    private String handleLeadZero(String str, int length) {
        if (StringUtils.isNotEmpty(str)) {
            return StringUtils.padl(str, length, '0');
        }
        return str;
    }

    /**
     * @param busIdList 业务单号清单
     * @Description 标记删除客户结算规则
     * @Author xinpu
     * @Date 2024-09-19 14:42
     */
    public void markDeletionAcrcRule(List<String> busIdList) {
        String username = SecurityUtils.getUsername();
        List<List<String>> partition = ListUtil.partition(busIdList, 1000);
        ruleBasisService.update(new LambdaUpdateWrapper<AcrcFormRuleBasis>()
                .and(wrapper -> partition.forEach(sublist -> wrapper.or().in(AcrcFormRuleBasis::getBusinessId, sublist)))
                .set(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_MD)
                .set(AcrcFormRuleBasis::getUpdateBy, username));
        ruleTimeService.update(new LambdaUpdateWrapper<AcrcFormRuleTime>()
                .and(wrapper -> partition.forEach(sublist -> wrapper.or().in(AcrcFormRuleTime::getBusinessId, sublist)))
                .in(AcrcFormRuleTime::getBusinessId, busIdList)
                .set(AcrcFormRuleTime::getRuleStatus, AcrcRuleConstant.RULE_STATUS_MD)
                .set(AcrcFormRuleTime::getUpdateBy, username));
    }

    /**
     * 取消标记删除修改本地状态
     *
     * @param busIdList 业务号清单
     */
    public void cancelMarkDeletionAcrcRule(List<String> busIdList) {
        String username = SecurityUtils.getUsername();
        List<List<String>> partition = ListUtil.partition(busIdList, 1000);
        ruleBasisService.update(new LambdaUpdateWrapper<AcrcFormRuleBasis>()
                .and(wrapper -> partition.forEach(sublist -> wrapper.or().in(AcrcFormRuleBasis::getBusinessId, sublist)))
                .set(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                .set(AcrcFormRuleBasis::getUpdateBy, username));
        ruleTimeService.update(new LambdaUpdateWrapper<AcrcFormRuleTime>()
                .and(wrapper -> partition.forEach(sublist -> wrapper.or().in(AcrcFormRuleTime::getBusinessId, sublist)))
                .in(AcrcFormRuleTime::getBusinessId, busIdList)
                .set(AcrcFormRuleTime::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                .set(AcrcFormRuleTime::getUpdateBy, username));
    }

    /**
     * @MethodName: getRuleReportAccountDataByCode
     * @Description: 按照代码格式获取客户结算规则报表-对账信息
     * @Author: yangmingrui
     * @Date: 2025/3/16 17:27
     * @param: filter
     * @param: basisList
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.RuleReportAccountDto>
     */
    private List<RuleReportAccountDto> getRuleReportAccountDataByCode(
            Map<String, MultiVauleFilterVo> filter, List<AcrcFormRuleBasis> basisList) {
        List<RuleReportAccountDto> output = new ArrayList<>();
        if (CollUtil.isEmpty(basisList)) {
            basisList = searchReportBasisData(filter);
        }
        if (CollUtil.isNotEmpty(basisList)) {
            // 根据业务单号查询对账数据
            List<String> businessIdList = basisList.stream()
                    .map(AcrcFormRuleBasis::getBusinessId)
                    .toList();

            Map<String, List<AcrcFormRuleItem>> itemMap = ruleItemService.list(new LambdaQueryWrapper<AcrcFormRuleItem>()
                            .and(o -> ListUtil.partition(businessIdList, 1000)
                                    .forEach(subList -> o.or().in(AcrcFormRuleItem::getBusinessId, subList))))
                    .stream()
                    .collect(Collectors.groupingBy(AcrcFormRuleItem::getBusinessId));
            Map<String, List<AcrcFormRuleTime>> timeMap = ruleTimeService.list(new LambdaQueryWrapper<AcrcFormRuleTime>()
                            .and(o -> ListUtil.partition(businessIdList, 1000)
                                    .forEach(subList -> o.or().in(AcrcFormRuleTime::getBusinessId, subList))))
                    .stream()
                    .collect(Collectors.groupingBy(AcrcFormRuleTime::getBusinessId));
            for (AcrcFormRuleBasis basisItem : basisList) {
                String tempSalesOrg = basisItem.getSalesOrg();
                String tempBu = basisItem.getBu();
                String tempCustomer = basisItem.getCustomer();
                String tempBukrs = basisItem.getBukrs();
                String tempGroup = basisItem.getGrpDesc();
                String sysCode = basisItem.getSysCode();
                List<AcrcFormRuleItem> itemData = itemMap.get(basisItem.getBusinessId());
                List<AcrcFormRuleTime> timeData = timeMap.get(basisItem.getBusinessId());
                if (CollUtil.isNotEmpty(itemData)) {
                    for (AcrcFormRuleItem ruleItem : itemData) {
                        Integer preInvoice = basisItem.getPreInvoice();
                        String strPreInvoice = AcrcConstant.COMM_NO_NUMBER;
                        if (preInvoice != null) {
                            strPreInvoice = String.valueOf(preInvoice);
                        }
                        RuleReportAccountDto accountEntry = new RuleReportAccountDto();
                        accountEntry.setBusinessId(ruleItem.getBusinessId());
                        //配置维度：销售组织，事业部，客户
                        accountEntry.setSalesOrg(tempSalesOrg);
                        accountEntry.setBu(tempBu);
                        accountEntry.setCustomer(tempCustomer);
                        //基本信息：公司代码，所属集团，标准系统，开票前置
                        accountEntry.setBukrs(tempBukrs);
                        accountEntry.setGrpDesc(tempGroup);
                        accountEntry.setSysCode(sysCode);
                        accountEntry.setPreInvoice(strPreInvoice);
                        //数据获取（客户）：对账信息来源，网址&账号，邮箱，通讯工具
                        accountEntry.setBalanceAccountSource(basisItem.getBalanceAccountSource());
                        accountEntry.setSiteAccount(basisItem.getSiteAccount());
                        accountEntry.setEmail(basisItem.getEmail());
                        accountEntry.setCommunicateTools(basisItem.getCommunicateTools());
                        //生成对账批次：对账类型，业务勾选原因，对账规则，对账数量比较，对账金额比较
                        accountEntry.setBalanceAccountType(basisItem.getBalanceAccountType());
                        accountEntry.setBusinessReasons(basisItem.getBusinessReasons());
                        //对账规则编码转名称
                        accountEntry.setRuleItem(ruleItem.getBalanceAccountRule());
                        accountEntry.setBalanceCompareNumberType(basisItem.getBalanceCompareNumberType());
                        accountEntry.setBalanceCompareAmountType(basisItem.getBalanceCompareAmountType());
                        //量差：PGI日期
                        accountEntry.setPgiDay(basisItem.getPgiDay());
                        //价差：收票容差金额起，收票容差金额止，收票容差类型，收票容差维度
                        accountEntry.setTicketToleranceL(basisItem.getTicketToleranceL());
                        accountEntry.setTicketToleranceH(basisItem.getTicketToleranceH());
                        accountEntry.setTicketToleranceType(basisItem.getTicketToleranceType());
                        accountEntry.setTicketToleranceCondition(basisItem.getTicketToleranceCondition());

                        // 票折
                        accountEntry.setBillDiscountShare(basisItem.getBillDiscountShare());
                        accountEntry.setBillDiscountShareTxt(
                                ObjectUtil.isNotNull(basisItem.getBillDiscountShare())
                                        ? basisItem.getBillDiscountShare().toString() : AcrcConstant.EMPTY_STRING);
                        accountEntry.setHaveBillDiscount(basisItem.getHaveBillDiscount());
                        accountEntry.setHaveBillDiscountTxt(
                                ObjectUtil.isNotNull(basisItem.getHaveBillDiscount())
                                        ? basisItem.getHaveBillDiscount().toString() : AcrcConstant.EMPTY_STRING);

                        if (CollUtil.isNotEmpty(timeData)) {
                            //TODO 转代码
                            // 推送时间，账单时间，交票时间
                            accountEntry.setPustTime(AcrcRuleUtil.queryExportRuleTimeDesc(timeData.stream()
                                    .filter(item -> item.getCategory() == AcrcRuleConstant.ACRC_RULE_PUSH_TIME)
                                    .toList()));
                            accountEntry.setBillTime(AcrcRuleUtil.queryExportRuleTimeDesc(timeData.stream()
                                    .filter(item -> item.getCategory() == AcrcRuleConstant.ACRC_RULE_BILL_TIME)
                                    .toList()));
                            // 交票时间 USER STORY 137645 TASK 138420
                            accountEntry.setSubmitInvoiceTime(AcrcRuleUtil.queryExportRuleTimeDesc(timeData.stream()
                                    .filter(item -> item.getCategory() == AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME)
                                    .toList()));
                        }
                        // 唯一key：业务单号+规则行项目数据库id
                        accountEntry.setRuleFormId(String.join(AcrcConstant.STR_CONNECTOR, basisItem.getBusinessId(), String.valueOf(ruleItem.getId())));
                        //592 添加订单渠道
                        accountEntry.setOrderChannel(basisItem.getOrderChannel());
                        accountEntry.setOrderChannelTxt(basisItem.getOrderChannel());
                        output.add(accountEntry);
                    }
                }
            }
        }
        return output;
    }

    /**
     * @MethodName: getRuleReportContactDataByCode
     * @Description: 按照代码格式获取客户结算规则报表-联系人信息
     * @Author: yangmingrui
     * @Date: 2025/3/16 17:58
     * @param: filter
     * @param: basisList
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.RuleReportContactDto>
     */
    private List<RuleReportContactDto> getRuleReportContactDataByCode(Map<String, MultiVauleFilterVo> filter, List<AcrcFormRuleBasis> basisList) {
        List<RuleReportContactDto> output = new ArrayList<>();
        if (CollUtil.isEmpty(basisList)) {
            basisList = searchReportBasisData(filter);
        }
        if (CollUtil.isNotEmpty(basisList)) {
            // 根据业务单号查询联系人信息
            List<String> businessIdList = basisList.stream()
                    .map(AcrcFormRuleBasis::getBusinessId)
                    .toList();
            Map<String, List<AcrcFormRuleContacts>> handleMap = ruleContactsService.list(new LambdaQueryWrapper<AcrcFormRuleContacts>()
                            .and(o -> ListUtil.partition(businessIdList, 1000)
                                    .forEach(subList -> o.or().in(AcrcFormRuleContacts::getBusinessId, subList))))
                    .stream()
                    .collect(Collectors.groupingBy(AcrcFormRuleContacts::getBusinessId));
            for (AcrcFormRuleBasis basisItem : basisList) {
                String tempBusinessId = basisItem.getBusinessId();
                String tempSalesOrg = basisItem.getSalesOrg();
                String tempBu = basisItem.getBu();
                String tempCustomer = basisItem.getCustomer();
                String tempGroup = basisItem.getGrpDesc();
                String tempSys = basisItem.getSysCode();
                List<AcrcFormRuleContacts> contactsData = handleMap.get(basisItem.getBusinessId());
                if (CollUtil.isNotEmpty(contactsData)) {
                    // 过滤业务员
                    List<AcrcFormRuleContacts> tempSalesManData = contactsData.stream()
                            .filter(item -> item.getContactsType() != null && AcrcRuleConstant.RULE_CONTACTS_TYPE_SALESMAN == item.getContactsType())
                            .toList();
                    // 过滤联系人
                    List<AcrcFormRuleContacts> tempTaxInquirerData = contactsData.stream()
                            .filter(item -> item.getContactsType() != null && AcrcRuleConstant.RULE_CONTACTS_TYPE_TAX_INQUIRER == item.getContactsType())
                            .toList();
                    for (AcrcFormRuleContacts salesManItem : tempSalesManData) {
                        for (AcrcFormRuleContacts taxInquirerItem : tempTaxInquirerData) {
                            RuleReportContactDto contactEntry = new RuleReportContactDto();
                            contactEntry.setBusinessId(tempBusinessId);
                            //配置维度：销售组织，事业部，客户
                            contactEntry.setSalesOrg(tempSalesOrg);
                            contactEntry.setBu(tempBu);
                            contactEntry.setCustomer(tempCustomer);
                            //基本信息：所属集团，标准系统
                            contactEntry.setGrpDesc(tempGroup);
                            contactEntry.setSysCode(tempSys);
                            // 联系人信息：业务员名称，业务员电话
                            contactEntry.setSalesManName(salesManItem.getContactsName());
                            contactEntry.setSalesManPhone(salesManItem.getContactsPhone());
                            // 联系人信息：客户联系人姓名，客户联系人电话，客户联系人邮箱，接受税票/接受询证
                            contactEntry.setContactsName(taxInquirerItem.getContactsName());
                            contactEntry.setContactsPhone(taxInquirerItem.getContactsPhone());
                            contactEntry.setContactsEmail(taxInquirerItem.getContactsEmail());
                            // 接收税票/接收询证，仅联系人有值，且二选一
                            Integer isTax = taxInquirerItem.getIsTax();
                            Integer isInquirer = taxInquirerItem.getIsInquirer();
                            //TODO
                            if (isTax != null && isTax == 1) {
                                contactEntry.setTaxOrInquirer("接收税票");
                            } else if (isInquirer != null && isInquirer == 1) {
                                contactEntry.setTaxOrInquirer("接收询证");
                            }

                            // 唯一key：业务单号+数据库id
                            contactEntry.setRuleFormId(String.join(AcrcConstant.STR_CONNECTOR, basisItem.getBusinessId(), String.valueOf(taxInquirerItem.getId())));
                            //#592 添加订单渠道
                            contactEntry.setOrderChannel(basisItem.getOrderChannel());
                            contactEntry.setOrderChannelTxt(basisItem.getOrderChannel());
                            output.add(contactEntry);
                        }
                    }
                }
            }
        }
        return output;
    }

    /**
     * @MethodName: getRuleReportInvoiceDataByCode
     * @Description: 按照代码格式获取客户结算规则报表-开票信息
     * @Author: yangmingrui
     * @Date: 2025/3/16 18:05
     * @param: filter
     * @param: basisList
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.RuleReportInvoiceDto>
     */
    private List<RuleReportInvoiceDto> getRuleReportInvoiceDataByCode(Map<String, MultiVauleFilterVo> filter, List<AcrcFormRuleBasis> basisList) {
        List<RuleReportInvoiceDto> output = new ArrayList<>();
        if (CollUtil.isEmpty(basisList)) {
            basisList = searchReportBasisData(filter);
        }
        if (CollUtil.isNotEmpty(basisList)) {
            // 查询交票时间
            List<String> businessIdList = basisList.stream()
                    .map(AcrcFormRuleBasis::getBusinessId)
                    .toList();
            Map<String, List<AcrcFormRuleTime>> submitInvoiceTimeMap = ruleTimeService.list(new LambdaQueryWrapper<AcrcFormRuleTime>()
                            .eq(AcrcFormRuleTime::getCategory, AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME)
                            .and(o -> ListUtil.partition(businessIdList, 1000)
                                    .forEach(subList -> o.or().in(AcrcFormRuleTime::getBusinessId, subList))))
                    .stream()
                    .collect(Collectors.groupingBy(AcrcFormRuleTime::getBusinessId));
            basisList.forEach(basisItem -> {
                // 1，开票信息：一个单据只会有一行
                RuleReportInvoiceDto invoiceEntry = new RuleReportInvoiceDto();
                invoiceEntry.setBusinessId(basisItem.getBusinessId());
                //配置维度：销售组织，事业部，客户
                invoiceEntry.setSalesOrg(basisItem.getSalesOrg());
                invoiceEntry.setBu(basisItem.getBu());
                invoiceEntry.setCustomer(basisItem.getCustomer());
                //基本信息：所属集团，标准系统
                invoiceEntry.setGrpDesc(basisItem.getGrpDesc());
                String sysCode = basisItem.getSysCode();
                if (StringUtils.isNotEmpty(sysCode)) {
                    invoiceEntry.setSysCode(sysCode);
                }
                //开票前置条件：开票方式，开票类型
                invoiceEntry.setInvoiceMethod(basisItem.getInvoiceMethod());
                invoiceEntry.setInvoiceType(basisItem.getInvoiceType());
                //票面要求：单张发票合并规则，借项单独开票，原因，发票行项目合并规则，单张发票拆分规则，客户开票限额，客户开票限量，限量单位
                // 单张发票合并规则-允许多选，隔开
                invoiceEntry.setSingleInvoiceMerge(basisItem.getSingleInvoiceMerge());

                if (basisItem.getSeparInvoice() != null) {
                    invoiceEntry.setSeparInvoice(ObjectUtil.isNotNull(basisItem.getSeparInvoice())
                            ? basisItem.getSeparInvoice().toString() : AcrcConstant.EMPTY_STRING);
                }
                invoiceEntry.setSeparInvoiceRemark(basisItem.getSeparInvoiceRemark());
                invoiceEntry.setItemsInvoiceMerge(basisItem.getItemsInvoiceMerge());
                invoiceEntry.setSingleInvoiceSplit(basisItem.getSingleInvoiceSplit());
                invoiceEntry.setInvoiceLimit(basisItem.getInvoiceLimit());
                invoiceEntry.setLimitNum(basisItem.getLimitNum());
                invoiceEntry.setLimitUnit(basisItem.getLimitUnit());
                //发票备注
                invoiceEntry.setInvoiceRemark(basisItem.getInvoiceRemark());
                // 交票时间
                //TODO 时间转代码
                invoiceEntry.setSubmitInvoiceTime(AcrcRuleUtil.queryExportRuleTimeDesc(submitInvoiceTimeMap.get(basisItem.getBusinessId())));
                //交票要求：是否需要交票附件，交票附件数量，交票附件盖章类型，具体要求，客户是否反馈收票证明，是否需录票，企业录票原因
                invoiceEntry.setIsTicketSubmitAttachment(ObjectUtil.isNotNull(basisItem.getIsTicketSubmitAttachment())
                        ? basisItem.getIsTicketSubmitAttachment().toString() : AcrcConstant.EMPTY_STRING);
                invoiceEntry.setTicketAttachmentNum(basisItem.getTicketAttachmentNum());
                invoiceEntry.setTicketAttachmentType(basisItem.getTicketAttachmentType());
                invoiceEntry.setTicketAttachmentRequirement(basisItem.getTicketAttachmentRequirement());
                invoiceEntry.setTicketAttachmentFeedback(ObjectUtil.isNotNull(basisItem.getTicketAttachmentFeedback())
                        ? basisItem.getTicketAttachmentFeedback().toString() : AcrcConstant.EMPTY_STRING);
                invoiceEntry.setIsNeedTicketRecording(ObjectUtil.isNotNull(basisItem.getIsNeedTicketRecording())
                        ? basisItem.getIsNeedTicketRecording().toString() : AcrcConstant.EMPTY_STRING);
                invoiceEntry.setTicketRecordingRemark(basisItem.getTicketRecordingRemark());
                // 唯一key：业务单号+基础数据数据库id
                invoiceEntry.setRuleFormId(String.join(AcrcConstant.STR_CONNECTOR, basisItem.getBusinessId(), String.valueOf(basisItem.getId())));
                //592 添加订单渠道
                invoiceEntry.setOrderChannel(basisItem.getOrderChannel());
                invoiceEntry.setOrderChannelTxt(basisItem.getOrderChannel());
                output.add(invoiceEntry);
            });
        }
        return output;
    }

    /**
     * @MethodName: getRuleReportCaDataByCode
     * @Description: 按照代码格式获取客户结算规则报表-清账信息
     * @Author: yangmingrui
     * @Date: 2025/3/16 18:16
     * @param: filter
     * @param: basisList
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.RuleReportCaDto>
     */
    private List<RuleReportCaDto> getRuleReportCaDataByCode(Map<String, MultiVauleFilterVo> filter, List<AcrcFormRuleBasis> basisList) {
        List<RuleReportCaDto> output = new ArrayList<>();
        if (CollUtil.isEmpty(basisList)) {
            basisList = searchReportBasisData(filter);
        }
        if (CollUtil.isNotEmpty(basisList)) {
//            // 账期控制类型
//            Map<String, String> avCreditMap = acrcMdmService.loadDictDataMap(DictConstant.AR01_KUNNR_ATTR);
//            //ACRC回款明细信息来源
//            Map<String, String> inforSourcesMap = acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES);
//            //ACRC清账方式
//            Map<String, String> camMap = acrcMdmService.loadDictDataMap(DictConstant.CAM);
            List<String> businessIdList = basisList.stream()
                    .map(AcrcFormRuleBasis::getBusinessId)
                    .toList();
            Map<String, List<AcrcFormRuleCa>> caMap = ruleCaService.list(new LambdaQueryWrapper<AcrcFormRuleCa>()
                            .and(o -> ListUtil.partition(businessIdList, 1000)
                                    .forEach(subList -> o.or().in(AcrcFormRuleCa::getBusinessId, subList))))
                    .stream()
                    .collect(Collectors.groupingBy(AcrcFormRuleCa::getBusinessId));
            basisList.forEach(basisItem -> {
                List<AcrcFormRuleCa> caList = caMap.get(basisItem.getBusinessId());
                if (CollUtil.isNotEmpty(caList)) {
                    caList.forEach(caItem -> {
                        RuleReportCaDto caEntry = new RuleReportCaDto();
                        caEntry.setBusinessId(caItem.getBusinessId());
                        //配置维度：销售组织，事业部，客户，信贷范围
                        caEntry.setSalesOrg(basisItem.getSalesOrg());
                        caEntry.setBu(basisItem.getBu());
                        caEntry.setCustomer(basisItem.getCustomer());
                        caEntry.setKkber(caItem.getKkber());
                        //基本信息：所属集团，标准系统
                        caEntry.setGrpDesc(basisItem.getGrpDesc());
                        caEntry.setSysCode(basisItem.getSysCode());

                        //清账规则：账期控制类型，回款明细信息来源，清账方式，清账附件数量
                        caEntry.setAvCredit(caItem.getAvCredit());
                        caEntry.setInforSources(caItem.getInforSources());
                        caEntry.setCam(caItem.getCam());
                        caEntry.setCamAttachmentNum(caItem.getCamAttachmentNum());
                        // 唯一key：业务单号+清账数据数据库id
                        caEntry.setRuleFormId(String.join(AcrcConstant.STR_CONNECTOR, basisItem.getBusinessId(), String.valueOf(caItem.getId())));
                        //592 添加订单渠道
                        caEntry.setOrderChannel(basisItem.getOrderChannel());
                        caEntry.setOrderChannelTxt(basisItem.getOrderChannel());
                        output.add(caEntry);
                    });
                }
            });
        }
        return output;
    }

    /**
     * 同步CCP2已开金税卖场数据
     *
     * @param salesOrg 销售组织代码
     * @param bu 事业代码
     * @param customer 客户代码
     */
    @Override
    public void autoCcp2InvoicedMarketData(String salesOrg, String bu, String customer) {

        // 获取当前时间的Date对象
        Date dateTo = DateUtil.date();
        Date newDateTo = DateUtil.offsetDay(dateTo, 1);

        // 获取一个月前的时间的Date对象
        Date dateFrom = DateUtil.offsetMonth(dateTo, -1);

        //job自动触发客户询证流程
        if (StringUtils.isNotEmpty(salesOrg)
                && StringUtils.isNotEmpty(bu)
                && StringUtils.isNotEmpty(customer)) {
            //如果公司代码和客户代码不为空，则自动触发客户询证流程
            operateCcp2InvoicedMarketData(salesOrg, bu, customer, dateFrom, newDateTo);

        } else {
            //如果销售组织事业部客户为空，则针对结算规则中的所有销售组织事业部客户进行同步
            QueryWrapper<AcrcFormRuleBasis> queryWrapper = new QueryWrapper<>();
            LambdaQueryWrapper<AcrcFormRuleBasis> eq = queryWrapper.select(" distinct sales_org, customer, bu")
                    .lambda().eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A);
            List<AcrcFormRuleBasis> ruleList = ruleBasisService.list(eq);

            if(CollUtil.isEmpty(ruleList)){
                return;
            }
            ruleList.forEach(item -> operateCcp2InvoicedMarketData(item.getSalesOrg(), item.getBu(), item.getCustomer(),
                    dateFrom, newDateTo));
        }
    }

    @Override
    public void checkCustomerFreeze(AcrcRuleForm ruleForm) {
        String salesOrg = ruleForm.getSalesOrg();
        String customer = ruleForm.getCustomer();
//        // 信贷范围从清账数据里取
//        List<AcrcFormRuleCa> ruleCaList = ruleForm.getRuleCaList();
//        if (CollUtil.isEmpty(ruleCaList) || ruleCaList.getFirst() == null) {
//            throw new ServiceException("清账数据不能为空");
//        }
//        String kkber = ruleCaList.getFirst().getKkber();
//        if (org.apache.commons.lang3.StringUtils.isAnyEmpty(salesOrg, customer, kkber)) {
//            throw new ServiceException("销售组织，客户编码，信贷范围不能为空");
//        }
        // 获取客户冻结数据
        List<CustomerDTO> customerFreezeStatusList = acrcMdmService.getCustomerFreezeStatusInfo(ruleForm.getBukrs(), salesOrg, ruleForm.getBu(), customer);
        if (CollUtil.isEmpty(customerFreezeStatusList)) {
            throw new ServiceException("客户数据不存在");
        }
        // #6308 校验客户是否：冻结，该客户已被标记冻结，请在MDG客户主数据中解冻后再维护规则 冻结标识从CASSD改为AUFSD，值：01或02
        if (customerFreezeStatusList.stream().allMatch(item -> org.apache.commons.lang3.StringUtils.equalsAny(item.getAufsd(), "01", "02"))) {
            throw new ServiceException("该客户已被标记冻结，请在MDG客户主数据中解冻后再维护规则");
        }

        if (customerFreezeStatusList.stream().allMatch(item -> item.getCompanySperr() != null && item.getCompanySperr() == 1)) {
            throw new ServiceException("该客户已被公司层记账冻结，请在MDG客户主数据中解冻后再维护规则");
        }
        if (customerFreezeStatusList.stream().allMatch(item -> item.getBasicSperr() != null && item.getBasicSperr() == 1)) {
            throw new ServiceException("该客户已被集团层冻结，请在MDG客户主数据中解冻后再维护规则");
        }
    }

    @Override
    public Map<String, List<String>> getSaleOrgSysMap() {
        AcrcFormRuleBasisMapper ruleBasisMapper = (AcrcFormRuleBasisMapper)ruleBasisService.getBaseMapper();
        List<AcrcFormRuleBasis> saleOrgSysData = ruleBasisMapper.getSaleOrgSysData();
        if (CollUtil.isEmpty(saleOrgSysData)) {
            return new HashMap<>();
        }
        return saleOrgSysData.stream()
                .filter(item -> StringUtils.isNotEmpty(item.getSalesOrg()) && StringUtils.isNotEmpty(item.getSysCode()))
                .collect(Collectors.groupingBy(AcrcFormRuleBasis::getSalesOrg,
                        Collectors.mapping(AcrcFormRuleBasis::getSysCode, Collectors.toList())));
    }

    @Override
    public RuleMsgDTO checkRuleFormBasicInfo() {
        return null;
    }

    @Override
    public void checkFsscApproveData(String businessId) {
        AcrcRuleForm ruleForm = queryRuleFormById(businessId);
        if(ObjectUtil.isEmpty(ruleForm)){
            throw new ServiceException("规则数据不存在!");
        }

        List<String> errorMsgList = new ArrayList<>();
        //验证下拉选项数据是否有效
        //验证基础信息&开票信息&对账规则信息
        List<String> optionValidList = ruleBasisService.checkOptionValid(ruleForm);
        if (CollUtil.isNotEmpty(optionValidList)) {
            errorMsgList.addAll(optionValidList);
        }


        AcrcFormRuleBasis ruleBasis = new AcrcFormRuleBasis();
        BeanUtils.copyBeanProp(ruleBasis, ruleForm);

        //邮箱处理
        List<String> emailList = ruleForm.getEmailList();
        if (CollUtil.isNotEmpty(emailList)) {
            ruleForm.setEmail(String.join(AcrcRuleConstant.SEMICOLON, emailList));
        }

        //提交操作验证数据是否完整，验证基础数据信息是否正确
        List<AcrcFormRuleTime> ruleTimeList = new ArrayList<>();
        CollUtil.addAll(ruleTimeList, ruleForm.getBillTimes());
        CollUtil.addAll(ruleTimeList, ruleForm.getPushTimes());
        // 增加交票时间 USER STORY 137645 TASK 138420
        CollUtil.addAll(ruleTimeList, ruleForm.getSubmitInvoiceTimes());
        errorMsgList.addAll(ruleBasisService.checkRuleBasisData(ruleBasis, ruleTimeList, false));

        //验证联系人信息
        errorMsgList.addAll(ruleContactsService.checkRuleSalesManData(ruleForm.getSalesMan(), ruleBasis.getBukrs()));
        errorMsgList.addAll(ruleContactsService.checkRuleContactsData(ruleForm.getCustomContactors()));

        // 实时验证账期控制类型校验
        List<CustomerKkberDTO> avCreditlist = acrcMdmService.queryCustomerKkber(ruleForm.getSalesOrg(), ruleForm.getCustomer(), ruleForm.getBu());
        if (CollUtil.isEmpty(avCreditlist)) {
            errorMsgList.add("当前单据没有：账期控制类型主数据！");
        }

        if (CollUtil.isNotEmpty(errorMsgList)) {
            // 有错误消息
            throw new ServiceException(errorMsgList.toString());
        }
    }

    /**
     * 执行同步CCP2已开金税卖场数据
     *
     * @param salesOrg 销售组织代码
     * @param bu 事业部代码
     * @param customer 客户代码
     * @param dateFrom 开始时间
     * @param dateTo 结束时间
     */
    private void operateCcp2InvoicedMarketData(String salesOrg, String bu, String customer,
                           Date dateFrom, Date dateTo) {

        ICcp2Service ccp2Service = SpringUtils.getBean(ICcp2Service.class);

        int rowNum = ccp2Service.synchCcp2InvoicedMarketData(salesOrg,
                bu,
                customer,
                dateFrom,
                dateTo);
        int sapRowNum = ccp2Service.synchCcp2InvoicedSapData(salesOrg,
                bu,
                customer,
                dateFrom,
                dateTo);
        log.info("同步CCP2已开金税卖场数据参数..销售组织代码[{}]，事业部代码[{}],客户代码[{}]", salesOrg, bu, customer);
        log.info("同步：{}条CCP2已开金税卖场数据！{}条CCP2已开金税SAP数据！", rowNum, sapRowNum);
    }

    private static void appendQueryParam(StringBuilder urlBuilder, String key, String value) {
        if (StringUtils.isEmpty(value)) {
            return;
        }
        urlBuilder.append(urlBuilder.indexOf("?") > -1 ? "&" : "?")
                .append(key)
                .append("=")
                .append(URLEncoder.encode(value, StandardCharsets.UTF_8));
    }
}

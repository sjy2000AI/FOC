package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.domain.CfgBillDiscountMrtlShareHead;
import cn.wilmar.acrc.domain.dto.RuleBasisTemplateDTO;
import cn.wilmar.acrc.domain.dto.RuleCaTemplateDTO;
import cn.wilmar.acrc.domain.dto.RuleContactsTemplateDTO;
import cn.wilmar.acrc.domain.dto.RuleInvoiceTemplateDTO;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.SysDictData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: AcrcRuleReportServiceImpl
 * @Description: 对账规则报表服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2025-03-22 14:49
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-03-22 14:49
 * @Comments: 对账规则报表服务实现类
 * @version: V1.0
 */
@Slf4j
@Service
public class AcrcRuleReportServiceImpl implements IAcrcRuleReportService {

    private final RedisService redisService;
    private final IAcrcFormRuleService ruleService;
    //清账规则
    private final IAcrcFormRuleCaService ruleCaService;
    //联系人信息
    private final IAcrcFormRuleContactsService ruleContactsService;
    //对账规则信息
    private final IAcrcFormRuleItemService ruleItemService;
    //账单时间，推送时间信息
    private final IAcrcFormRuleTimeService ruleTimeService;
    private final IAcrcMdmService acrcMdmService;

    private final ICfgBillDiscountMrtlShareHeadService cfgBillDiscountMrtlShareHeadService;

    @Autowired
    public AcrcRuleReportServiceImpl(RedisService redisService,
                                     IAcrcFormRuleService ruleService,
                                     IAcrcFormRuleCaService ruleCaService,
                                     IAcrcFormRuleContactsService ruleContactsService,
                                     IAcrcFormRuleItemService ruleItemService,
                                     IAcrcFormRuleTimeService ruleTimeService,
                                     IAcrcMdmService acrcMdmService,
                                     ICfgBillDiscountMrtlShareHeadService cfgBillDiscountMrtlShareHeadService) {
        this.redisService = redisService;
        this.ruleService = ruleService;
        this.ruleCaService = ruleCaService;
        this.ruleContactsService = ruleContactsService;
        this.ruleItemService = ruleItemService;
        this.ruleTimeService = ruleTimeService;
        this.acrcMdmService = acrcMdmService;
        this.cfgBillDiscountMrtlShareHeadService = cfgBillDiscountMrtlShareHeadService;
    }

    @Override
    public void exportExcelUploadTemplate(HttpServletResponse response, Map<String, MultiVauleFilterVo> filter) throws Exception {
        try {
            // 获取保存至缓存服务器redis中的导入模板地址
            String redisKey = String.join(":", CacheConstants.FILE_URL, AcrcRuleConstant.REDIS_TEMPLATE_URL_KEY);
            boolean hasTemplate = redisService.hasKey(redisKey);
            if (hasTemplate) {
                // 从Redis获取模板URL并下载
                String templateUrl = redisService.getCacheObject(redisKey).toString();
                ResponseEntity<byte[]> templateResponse = new RestTemplate().getForEntity(templateUrl, byte[].class);
                byte[] templateBytes = templateResponse.getBody();
                if (ObjectUtil.isNotEmpty(templateBytes)) {
                    InputStream templateStream = new ByteArrayInputStream(templateBytes);
                    ExcelUtil<RuleBasisTemplateDTO> util = new ExcelUtil<>(RuleBasisTemplateDTO.class);
                    //获取数据，填充到Excel中
                    Map map = exportRuleTemplateData(filter);
                    Map<String, Class> classMap = new LinkedHashMap<>();
                    classMap.put(AcrcRuleConstant.RPT_DATA_TYPE_ACCOUNT_TXT, RuleBasisTemplateDTO.class);
                    classMap.put(AcrcRuleConstant.RPT_DATA_TYPE_CONTACTS_TXT, RuleContactsTemplateDTO.class);
                    classMap.put(AcrcRuleConstant.RPT_DATA_TYPE_INVOICE_TXT, RuleInvoiceTemplateDTO.class);
                    classMap.put(AcrcRuleConstant.RPT_DATA_TYPE_CA_TXT, RuleCaTemplateDTO.class);
                    util.fillExcelMultiSheet(
                            response, map, classMap, AcrcRuleConstant.EXPORT_EXCEL_SHEET_NAME, templateStream);
                }
            }
        } catch (RestClientException e) {
            log.error("导出数据(上传模板格式)失败", e);
        }
    }

    /**
     * @MethodName: exportRuleTemplateData
     * @Description: 获取上传模板数据-纯代码格式
     * @Author: yangmingrui
     * @Date: 2025/3/24 13:13
     * @param: filter
     * @return: java.util.Map
     */
    private Map exportRuleTemplateData(Map<String, MultiVauleFilterVo> filter) {
        Map output = new LinkedHashMap<>();
        List<RuleBasisTemplateDTO> accountList = new ArrayList<>();
        List<RuleContactsTemplateDTO> contactList = new ArrayList<>();
        List<RuleInvoiceTemplateDTO> invoiceList = new ArrayList<>();
        List<RuleCaTemplateDTO> caList = new ArrayList<>();
        output.put(AcrcRuleConstant.RPT_DATA_TYPE_ACCOUNT_TXT, accountList);
        output.put(AcrcRuleConstant.RPT_DATA_TYPE_CONTACTS_TXT, contactList);
        output.put(AcrcRuleConstant.RPT_DATA_TYPE_INVOICE_TXT, invoiceList);
        output.put(AcrcRuleConstant.RPT_DATA_TYPE_CA_TXT, caList);
        List<AcrcFormRuleBasis> basisList = ruleService.searchReportBasisData(filter);
        if (CollUtil.isNotEmpty(basisList)) {
            accountList.addAll(getRuleBasisTemplateData(filter, basisList));
            contactList.addAll(getRuleContactsTemplateData(filter, basisList));
            invoiceList.addAll(getRuleInvoiceTemplateData(filter, basisList));
            caList.addAll(getRuleCaTemplateData(filter, basisList));
        }
        return output;
    }

    /**
     * @MethodName: getRuleBasisTemplateData
     * @Description: 按照代码格式获取客户结算规则报表-对账信息
     * @Author: yangmingrui
     * @Date: 2025/3/16 17:27
     * @param: filter
     * @param: basisList
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.RuleBasisTemplateDTO>
     */
    private List<RuleBasisTemplateDTO> getRuleBasisTemplateData(
            Map<String, MultiVauleFilterVo> filter, List<AcrcFormRuleBasis> basisList) {
        List<RuleBasisTemplateDTO> output = new ArrayList<>();
        if (CollUtil.isEmpty(basisList)) {
            basisList = ruleService.searchReportBasisData(filter);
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
                String costCenter = basisItem.getCostCenter();
                List<AcrcFormRuleItem> itemData = itemMap.get(basisItem.getBusinessId());
                List<AcrcFormRuleTime> timeData = timeMap.get(basisItem.getBusinessId());
                if (CollUtil.isNotEmpty(itemData)) {
                    Map<String, String> acctRuleMap = getAcctRuleImportMap(DictConstant.BALANCE_ACCOUNT_RULE_IMPORT);
                    Map<Long, String> billShareMap = getBillDiscountShareImportMap();
                    for (AcrcFormRuleItem ruleItem : itemData) {
                        Integer preInvoice = basisItem.getPreInvoice();
                        String strPreInvoice = AcrcConstant.COMM_NO_NUMBER;
                        if (preInvoice != null) {
                            strPreInvoice = String.valueOf(preInvoice);
                        }
                        RuleBasisTemplateDTO accountEntry = new RuleBasisTemplateDTO();
                        //配置维度：销售组织，事业部，客户
                        accountEntry.setSalesOrg(tempSalesOrg);
                        accountEntry.setBu(tempBu);
                        accountEntry.setCustomer(tempCustomer);
                        //基本信息：公司代码，所属集团，标准系统，开票前置，成本中心
                        accountEntry.setGrpDesc(tempGroup);
                        accountEntry.setSysCode(sysCode);
                        accountEntry.setPreInvoice(strPreInvoice);
                        accountEntry.setCostCenter(costCenter);
//                        accountEntry.setBukrs(tempBukrs);
                        //数据获取（客户）：对账信息来源，网址&账号，邮箱，通讯工具
                        accountEntry.setBalanceAccountSource(basisItem.getBalanceAccountSource());
                        accountEntry.setSiteAccount(basisItem.getSiteAccount());
                        accountEntry.setEmail(basisItem.getEmail());
                        accountEntry.setCommunicateTools(basisItem.getCommunicateTools());
                        //生成对账批次：对账类型，业务勾选原因，对账规则，对账数量比较，对账金额比较
                        accountEntry.setBalanceAccountType(basisItem.getBalanceAccountType());
                        accountEntry.setBusinessReasons(basisItem.getBusinessReasons());
                        //对账规则编码转名称
                        accountEntry.setRuleItem(transAcctRuleField(ruleItem.getBalanceAccountRule(), acctRuleMap));
                        accountEntry.setBalanceCompareNumberType(basisItem.getBalanceCompareNumberType());
                        accountEntry.setBalanceCompareAmountType(basisItem.getBalanceCompareAmountType());
                        //量差：PGI日期，是否包含数量容差，数量容差金额起，数量容差金额止
                        accountEntry.setPgiDay(basisItem.getPgiDay());
                        accountEntry.setQuantityTolerance(basisItem.getQuantityTolerance());
                        accountEntry.setQuantityToleranceL(basisItem.getQuantityToleranceL());
                        accountEntry.setQuantityToleranceH(basisItem.getQuantityToleranceH());

                        //价差：收票容差金额起，收票容差金额止，收票容差类型，收票容差维度
                        accountEntry.setTicketToleranceL(basisItem.getTicketToleranceL());
                        accountEntry.setTicketToleranceH(basisItem.getTicketToleranceH());
                        accountEntry.setTicketToleranceType(basisItem.getTicketToleranceType());
                        accountEntry.setTicketToleranceCondition(basisItem.getTicketToleranceCondition());
                        accountEntry.setAcctInfoShare(basisItem.getAcctInfoShare());

                        // 票折
                        accountEntry.setHaveBillDiscount(ObjectUtil.isNotNull(basisItem.getHaveBillDiscount())
                                ? basisItem.getHaveBillDiscount().toString() : AcrcConstant.EMPTY_STRING);
                        accountEntry.setDisplayDiscount(ObjectUtil.isNotNull(basisItem.getDisplayDiscount())
                                ? basisItem.getDisplayDiscount().toString() : AcrcConstant.EMPTY_STRING);
                        accountEntry.setBillDiscountShareTxt(
                                ObjectUtil.isNotNull(basisItem.getBillDiscountShare())
                                        ? billShareMap.get(basisItem.getBillDiscountShare()) : AcrcConstant.EMPTY_STRING);

                        if (CollUtil.isNotEmpty(timeData)) {
                            // 推送时间
                            accountEntry.setPustTime(AcrcRuleUtil.transTemplateTimeFormate(timeData.stream()
                                    .filter(item -> item.getCategory() == AcrcRuleConstant.ACRC_RULE_PUSH_TIME)
                                    .toList()));
                            // 账单时间
                            accountEntry.setBillTime(AcrcRuleUtil.transTemplateTimeFormate(timeData.stream()
                                    .filter(item -> item.getCategory() == AcrcRuleConstant.ACRC_RULE_BILL_TIME)
                                    .toList()));
                            // 交票时间
                            String strSubmitInvoiceTime = AcrcRuleUtil.transTemplateTimeFormate(timeData.stream()
                                    .filter(item -> item.getCategory() == AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME)
                                    .toList());
                            strSubmitInvoiceTime = StringUtils.isNotEmpty(strSubmitInvoiceTime)
                                    ? StringUtils.replace(strSubmitInvoiceTime, AcrcRuleConstant.SPECIAL_DELIMITER, StringUtils.EMPTY)
                                    : strSubmitInvoiceTime;
                            accountEntry.setSubmitInvoiceTimes(strSubmitInvoiceTime);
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
                        accountEntry.setExistCreditInvoice(basisItem.getExistCreditInvoice());
                        accountEntry.setExistCreditInvoiceTxt(basisItem.getExistCreditInvoiceTxt());
                        accountEntry.setSellerApplyCreditInvoice(basisItem.getSellerApplyCreditInvoice());
                        accountEntry.setSellerApplyCreditInvoiceTxt(basisItem.getSellerApplyCreditInvoiceTxt());
                        accountEntry.setCreditInvoiceMrtlRequest(basisItem.getCreditInvoiceMrtlRequest());
                        accountEntry.setCreditInvoiceMrtlRequestTxt(basisItem.getCreditInvoiceMrtlRequestTxt());
                        accountEntry.setExistAccountDeduction(basisItem.getExistAccountDeduction());
                        accountEntry.setExistAccountDeductionTxt(basisItem.getExistAccountDeductionTxt());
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

    /**
     * @MethodName: getAcctRuleImportMap
     * @Description: 获取上传规则的map
     * @Author: yangmingrui
     * @Date: 2025/3/25 8:47
     * @param: dictKey
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public Map<String, String> getAcctRuleImportMap(String dictKey) {
        Map<String, String> dictMap = new HashMap<>();
        // 边界条件检查
        if (StringUtils.isEmpty(dictKey)) {
            return dictMap;
        }
        List<SysDictData> tempList = redisService.getCacheObject(DictUtils.getCacheKey(dictKey));
        if (CollUtil.isNotEmpty(tempList)) {
            tempList.forEach(item ->
                    dictMap.put(item.getDictLabel(), item.getDictValue())
            );
        }
        return dictMap;
    }

    /**
     * @MethodName: getBillDiscountShareImportMap
     * @Description: 获取票折分摊规则配置
     * @Author: yangmingrui
     * @Date: 2025/3/26 16:21
     * @return: java.util.Map<java.lang.Long, java.lang.String>
     */
    private Map<Long, String> getBillDiscountShareImportMap() {
        List<CfgBillDiscountMrtlShareHead> tempList = cfgBillDiscountMrtlShareHeadService.list();
        if (CollUtil.isNotEmpty(tempList)) {
            return tempList.stream()
                    .collect(Collectors.toMap(CfgBillDiscountMrtlShareHead::getId, CfgBillDiscountMrtlShareHead::getCfgName));
        }
        return Collections.emptyMap();
    }

    /**
     * @MethodName: transAcctRuleField
     * @Description: 对账规则字段转换
     * @Author: yangmingrui
     * @Date: 2025/3/25 8:46
     * @param: acctRule
     * @param: ruleImportMap
     * @return: java.lang.String
     */
    private String transAcctRuleField(String acctRule, Map<String, String> ruleImportMap) {
        if (StringUtils.isEmpty(acctRule)) {
            return null;
        }
        //将对账规则poNo,mrtl转换成上传的数字格式
        List<String> convertedRules = new ArrayList<>();
        String[] ruleItems = acctRule.split(AcrcRuleConstant.DELIMITER);
        for (String rule : ruleItems) {
            if (ruleImportMap.containsKey(rule)) {
                convertedRules.add(ruleImportMap.get(rule));
            }
        }
        return String.join(AcrcRuleConstant.DELIMITER, convertedRules);
    }

    /**
     * @MethodName: getRuleContactsTemplateData
     * @Description: 按照代码格式获取客户结算规则报表-联系人信息
     * @Author: yangmingrui
     * @Date: 2025/3/16 17:58
     * @param: filter
     * @param: basisList
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.RuleContactsTemplateDTO>
     */
    private List<RuleContactsTemplateDTO> getRuleContactsTemplateData(Map<String, MultiVauleFilterVo> filter, List<AcrcFormRuleBasis> basisList) {
        List<RuleContactsTemplateDTO> output = new ArrayList<>();
        if (CollUtil.isEmpty(basisList)) {
            basisList = ruleService.searchReportBasisData(filter);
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
                            RuleContactsTemplateDTO contactEntry = new RuleContactsTemplateDTO();
                            //配置维度：销售组织，事业部，客户
                            contactEntry.setSalesOrg(tempSalesOrg);
                            contactEntry.setBu(tempBu);
                            contactEntry.setCustomer(tempCustomer);

                            // 联系人信息：业务员名称，业务员电话
                            contactEntry.setSalesMan(salesManItem.getContactsEmpId());
                            contactEntry.setSalesManPhone(salesManItem.getContactsPhone());
                            // 联系人信息：客户联系人姓名，客户联系人电话，客户联系人邮箱，接受税票/接受询证
                            contactEntry.setContactsName(taxInquirerItem.getContactsName());
                            contactEntry.setContactsPhone(taxInquirerItem.getContactsPhone());
                            contactEntry.setContactsEmail(taxInquirerItem.getContactsEmail());
                            // 接收税票/接收询证，仅联系人有值，且二选一
                            contactEntry.setIsTax(transTaxInquirer(taxInquirerItem.getIsTax()));
                            contactEntry.setIsInquirer(transTaxInquirer(taxInquirerItem.getIsInquirer()));
                            output.add(contactEntry);
                        }
                    }
                }
            }
        }
        return output;
    }

    /**
     * @MethodName: transTaxInquirer
     * @Description: 接收税票/接收询证转化
     * @Author: yangmingrui
     * @Date: 2025/3/26 11:04
     * @param: num
     * @return: java.lang.String
     */
    private String transTaxInquirer(Integer num) {
        //只有num=1 时，返回1，否则都返回null
        if (num == null || num == 0) {
            return null;
        }
        return num.toString();
    }


    /**
     * @MethodName: getRuleInvoiceTemplateData
     * @Description: 按照代码格式获取客户结算规则报表-开票信息
     * @Author: yangmingrui
     * @Date: 2025/3/16 18:05
     * @param: filter
     * @param: basisList
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.RuleInvoiceTemplateDTO>
     */
    private List<RuleInvoiceTemplateDTO> getRuleInvoiceTemplateData(Map<String, MultiVauleFilterVo> filter, List<AcrcFormRuleBasis> basisList) {
        List<RuleInvoiceTemplateDTO> output = new ArrayList<>();
        if (CollUtil.isEmpty(basisList)) {
            basisList = ruleService.searchReportBasisData(filter);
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
                RuleInvoiceTemplateDTO invoiceEntry = new RuleInvoiceTemplateDTO();
                //配置维度：销售组织，事业部，客户
                invoiceEntry.setSalesOrg(basisItem.getSalesOrg());
                invoiceEntry.setBu(basisItem.getBu());
                invoiceEntry.setCustomer(basisItem.getCustomer());

                //开票前置条件：开票方式，开票类型
                invoiceEntry.setInvoiceMethod(basisItem.getInvoiceMethod());
                // 单张发票合并规则-允许多选，隔开
                invoiceEntry.setSingleInvoiceMerge(basisItem.getSingleInvoiceMerge());
                //票面要求：单张发票合并规则，借项单独开票，原因，发票行项目合并规则，单张发票拆分规则，客户开票限额，客户开票限量，限量单位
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
                invoiceEntry.setInvoiceRemark(basisItem.getInvoiceRemarkTxt());
                //交票要求：是否需要交票附件，交票附件数量，交票附件盖章类型，具体要求，客户是否反馈收票证明，是否需录票，企业录票原因
                invoiceEntry.setIsTicketSubmitAttachment(ObjectUtil.isNotNull(basisItem.getIsTicketSubmitAttachment())
                        ? basisItem.getIsTicketSubmitAttachment().toString() : AcrcConstant.EMPTY_STRING);
                invoiceEntry.setTicketAttachmentType(basisItem.getTicketAttachmentType());
                invoiceEntry.setTicketAttachmentRequirement(basisItem.getTicketAttachmentRequirement());
                invoiceEntry.setTicketAttachmentFeedback(ObjectUtil.isNotNull(basisItem.getTicketAttachmentFeedback())
                        ? basisItem.getTicketAttachmentFeedback().toString() : AcrcConstant.EMPTY_STRING);
                invoiceEntry.setIsNeedTicketRecording(ObjectUtil.isNotNull(basisItem.getIsNeedTicketRecording())
                        ? basisItem.getIsNeedTicketRecording().toString() : AcrcConstant.EMPTY_STRING);
                invoiceEntry.setTicketRecordingRemark(basisItem.getTicketRecordingRemark());
                invoiceEntry.setManualInvoiceRequirement(basisItem.getManualInvoiceRequirement());
                invoiceEntry.setManualModifyInvoice(ObjectUtil.isNotNull(basisItem.getManualModifyInvoice())
                        ? basisItem.getManualModifyInvoice().toString() : AcrcConstant.EMPTY_STRING);
                output.add(invoiceEntry);
            });
        }
        return output;
    }

    /**
     * @MethodName: getRuleCaTemplateData
     * @Description: 按照代码格式获取客户结算规则报表-清账信息
     * @Author: yangmingrui
     * @Date: 2025/3/16 18:16
     * @param: filter
     * @param: basisList
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.RuleCaTemplateDTO>
     */
    private List<RuleCaTemplateDTO> getRuleCaTemplateData(Map<String, MultiVauleFilterVo> filter, List<AcrcFormRuleBasis> basisList) {
        List<RuleCaTemplateDTO> output = new ArrayList<>();
        if (CollUtil.isEmpty(basisList)) {
            basisList = ruleService.searchReportBasisData(filter);
        }
        if (CollUtil.isNotEmpty(basisList)) {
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
                        RuleCaTemplateDTO caEntry = new RuleCaTemplateDTO();
                        //配置维度：销售组织，事业部，客户，信贷范围
                        caEntry.setSalesOrg(basisItem.getSalesOrg());
                        caEntry.setBu(basisItem.getBu());
                        caEntry.setCustomer(basisItem.getCustomer());
                        caEntry.setKkber(caItem.getKkber());
                        //清账规则：账期控制类型，回款明细信息来源，清账方式，清账附件数量
                        caEntry.setAvCredit(caItem.getAvCredit());
                        caEntry.setInforSources(caItem.getInforSources());
                        caEntry.setCam(caItem.getCam());
                        //录单后匹配等待时长（h）
                        caEntry.setStacWaitTime(caItem.getStacWaitTime());
                        output.add(caEntry);
                    });
                }
            });
        }
        return output;
    }
}

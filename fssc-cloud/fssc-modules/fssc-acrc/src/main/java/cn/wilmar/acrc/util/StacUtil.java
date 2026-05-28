package cn.wilmar.acrc.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.utils.SpringUtils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.ReUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.AcrcFormRuleCa;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionInvoice;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionZk;
import cn.wilmar.acrc.domain.MdmRuleCamInfo;
import cn.wilmar.acrc.domain.StacFormHkInvoice;
import cn.wilmar.acrc.domain.StacFormPayDetail;
import cn.wilmar.acrc.domain.StacFormProc;
import cn.wilmar.acrc.domain.StacFormRvDetail;
import cn.wilmar.acrc.domain.StacSettlementVatBody;
import cn.wilmar.acrc.domain.StacSettlementVatDetail;
import cn.wilmar.acrc.domain.dto.AcrcFormRuleContactsDTO;
import cn.wilmar.acrc.domain.dto.AcrcStacForm;
import cn.wilmar.acrc.domain.dto.AcrcStacFormNotDetail;
import cn.wilmar.acrc.domain.dto.AcrcStacFormNotDetailShowDTO;
import cn.wilmar.acrc.domain.dto.AcrcStacNoDetailForm;
import cn.wilmar.acrc.domain.dto.StacResultDTO;
import cn.wilmar.acrc.domain.vo.PaymentCollectionFormVO;
import cn.wilmar.acrc.service.IAcrcFormPaymentCollectionInvoiceService;
import cn.wilmar.acrc.service.IAcrcFormPaymentCollectionZkService;
import cn.wilmar.acrc.service.IAcrcFormRuleBasisService;
import cn.wilmar.acrc.service.IAcrcFormRuleCaService;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.IAcrcFormStacService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IMdmRuleCamInfoService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.acrc.service.IStacCfgTailDifferenceService;
import cn.wilmar.acrc.service.IStacFormProcService;
import cn.wilmar.acrc.service.IStacFormRvDetailService;
import lombok.extern.slf4j.Slf4j;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.util
 * @className: StacUtil
 * @description: 赊销客户应收清账申请工具类
 * @author: guofeng5
 * @createAt: 2024-04-18 17:03
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-18 17:03
 * @comments: 赊销客户应收清账申请工具类
 * @version: V1.0
 */
@Slf4j
public class StacUtil {

    /**
     * 获取是否包含尾差标识描述
     * 
     * @param: hasLimitAmount
     * @return:
     */
    public static String getHasLimitAmountTxt(int hasLimitAmount) {
        String hasLimitAmountTxt = CommonConstants.NO_FLAG;
        if (ObjectUtil.isNotEmpty(hasLimitAmount) && hasLimitAmount == 1) {
            hasLimitAmountTxt = CommonConstants.YES_FLAG;
        }
        return hasLimitAmountTxt;
    }

    /**
     * 验证凭证号格式是否正常
     * 
     * @param: str
     * @return:
     */
    public static boolean isBelnr(String str) {
        return StringUtils.isEmpty(str) || ReUtil.isMatch("^\\d{10}-20\\d{2}$", str);
    }

    /**
     * 返回公司代码+RV单的key
     * 
     * @param: bukrs
     * @param: xblnr
     * @return:
     */
    public static String genKkberRvKey(String bukrs, String xblnr) {
        return StringUtils.trimToEmpty(bukrs) + StringUtils.trimToEmpty(xblnr);
    }

    /**
     * 转换报错消息
     * 
     * @param: errorCode
     * @param: errorMsg
     * @param: groupNoList
     * @return:
     */
    public static StacResultDTO convertStacResult(int errorCode, String errorMsg, List<String> groupNoList) {
        StacResultDTO stacResultDTO = new StacResultDTO();
        stacResultDTO.setErrorMsg(errorMsg);
        stacResultDTO.setErrorCode(errorCode);
        stacResultDTO.setGroupNoList(groupNoList);
        return stacResultDTO;
    }

    /**
     * @MethodName: updateRvDetailByDB
     * @Description: 用数据库数据更新RV单明细
     * @Author: yangmingrui
     * @Date: 2024/7/5 17:09
     * @param: businessId            单据号
     * @param: AcrcStacFormNotDetail 无明细信息
     */
    public static void updateRvDetailByDB(String businessId, AcrcStacFormNotDetail stacForm) {
        if (StringUtils.isNotEmpty(businessId) && ObjectUtil.isNotEmpty(stacForm)) {
            IStacFormRvDetailService rvDetailService = SpringUtil.getBean(IStacFormRvDetailService.class);
            List<StacFormRvDetail> rvList = rvDetailService.queryStacRvDataById(businessId);
            if (CollUtil.isNotEmpty(rvList)) {
                List<AcrcStacForm> stacFormList = stacForm.getStacFormList();
                if (CollUtil.isNotEmpty(stacFormList)) {
                    Map<String, String> rvMap = rvList.stream().collect(Collectors.toMap(
                            StacFormRvDetail::getXblnr, StacFormRvDetail::getBuzei, (k1, k2) -> k1));
                    for (AcrcStacForm acrcStacForm : stacFormList) {
                        List<StacFormRvDetail> rvDetailList = acrcStacForm.getRvDetailList();
                        if (CollUtil.isNotEmpty(rvDetailList)) {
                            for (StacFormRvDetail rvDetail : rvDetailList) {
                                String rvNo = rvDetail.getXblnr();
                                rvDetail.setBuzei(rvMap.get(rvNo));
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * @MethodName: getBusinessId
     * @Description: 获取单据号
     * @Author: yangmingrui
     * @Date: 2024/7/11 17:21
     * @param: stacFormList
     * @return: java.lang.String
     */
    public static String getBusinessId(List<AcrcStacForm> stacFormList) {
        String businessId = AcrcConstant.EMPTY_STRING;
        if (CollUtil.isNotEmpty(stacFormList)) {
            for (AcrcStacForm stacFormItem : stacFormList) {
                List<StacFormRvDetail> rvList = stacFormItem.getRvDetailList();
                if (CollUtil.isNotEmpty(rvList)) {
                    businessId = rvList.getFirst().getBusinessId();
                }
            }
        }
        return businessId;
    }

    /**
     * @MethodName: genStacForm
     * @Description: 生成赊销客户应收清账申请主流程信息包含RV单
     * @Author: yangmingrui
     * @Date: 2024/7/18 13:14
     * @param: businessId
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.AcrcStacForm>
     */
    public static List<AcrcStacForm> genStacForm(String businessId) {
        List<AcrcStacForm> list = new ArrayList<>();
        if (StringUtils.isNotEmpty(businessId)) {
            IAcrcFormStacService stacService = SpringUtil.getBean(IAcrcFormStacService.class);
            AcrcStacFormNotDetailShowDTO noDetailForm = stacService.queryStacNoDetailFormById(businessId);
            if (ObjectUtil.isNotEmpty(noDetailForm)) {
                List<AcrcStacNoDetailForm> noDetailList = noDetailForm.getStacFormList();
                if (CollUtil.isNotEmpty(noDetailList)) {
                    for (AcrcStacNoDetailForm noDetailItem : noDetailList) {
                        AcrcStacForm stacForm = new AcrcStacForm();
                        List<StacFormRvDetail> rvDetailList = noDetailItem.getRvDetailList();
                        String subProcBusid = rvDetailList.getFirst().getSubProcBusid();
                        // 此处传的是子流程单据号即关联单号
                        stacForm.setBusinessId(subProcBusid);
                        stacForm.setBusinessType(noDetailItem.getBusinessType());
                        stacForm.setBudat(noDetailItem.getBudat());
                        stacForm.setProcInfo(noDetailItem.getProcInfo());
                        stacForm.setRvDetailList(rvDetailList);
                        List<StacFormPayDetail> payDetailList = CollUtil
                                .isNotEmpty(noDetailItem.getFailStacPayDetailList())
                                        ? noDetailItem.getFailStacPayDetailList()
                                        : noDetailItem.getPayDetailList();
                        stacForm.setPayDetailList(payDetailList);

                        //添加回款明细信息
                        List<AcrcFormPaymentCollectionZk> zkList = CollUtil
                                .isNotEmpty(noDetailItem.getFailZkList())
                                ? noDetailItem.getFailZkList()
                                    : noDetailItem.getZkList();
                        stacForm.setZkList(zkList);

                        // 凭证类型，P记账，C清账，R冲销
                        String voucherType = stacForm.getVoucherType();
                        if (StringUtils.isEmpty(voucherType)) {
                            // 标记为空时，默认为清账
                            stacForm.setVoucherType(StacConstant.VOUCHER_OPERATE_C);
                        }
                        // 清账操作，验证是否包含尾差，如包含尾差，需要先记账，再清账，记账操作不验证
                        if (StacConstant.VOUCHER_OPERATE_C.equals(stacForm.getVoucherType())
                                && CollUtil.isNotEmpty(payDetailList)
                                && payDetailList.stream()
                                        .anyMatch(item -> (ObjectUtil.isNotEmpty(item.getHasLimitAmount())
                                                && StacConstant.HAS_LIMIT_AMOUNT_1 == item.getHasLimitAmount()) &&
                                                com.ruoyi.common.core.utils.StringUtils.isEmpty(item.getBelnrZq()))) {
                            // "包含尾差，需要先记账，再清账"
                            stacForm.setVoucherType(StacConstant.VOUCHER_OPERATE_P);
                        }
                        list.add(stacForm);
                    }
                }
            }
        }
        return list;
    }

    /**
     * @MethodName: setSalesEmployee
     * @Description: 设置业务员信息
     * @Author: yangmingrui
     * @Date: 2024/7/22 20:54
     * @param: formProc
     */
    public static void setSalesEmployee(StacFormProc formProc) {
        if (ObjectUtil.isNotEmpty(formProc)) {
            IAcrcFormRuleService ruleService = SpringUtil.getBean(IAcrcFormRuleService.class);
            List<AcrcFormRuleContactsDTO> contactsList = ruleService.querySalesMan(
                    formProc.getVkorg(), formProc.getBu(), formProc.getKunnr());
            if (CollUtil.isNotEmpty(contactsList)) {
                String contactsEmpId = contactsList.getFirst().getContactsEmpId();
                formProc.setSaleEmployees(contactsEmpId);
            }
        }
    }

    /**
     * @MethodName: getBusinessId
     * @Description: 根据关联单号获取业务单号
     * @Author: yangmingrui
     * @Date: 2024/7/23 12:51
     * @param: relateId
     * @return: java.lang.String
     */
    public static String getBusinessId(String relateId) {
        if (StringUtils.isNotEmpty(relateId)) {
            IStacFormRvDetailService rvDetailService = SpringUtil.getBean(IStacFormRvDetailService.class);
            List<StacFormRvDetail> rvList = rvDetailService.list(
                    new LambdaQueryWrapper<StacFormRvDetail>().eq(StacFormRvDetail::getSubProcBusid, relateId));
            if (CollUtil.isNotEmpty(rvList)) {
                return rvList.getFirst().getBusinessId();
            }
        }
        return AcrcConstant.EMPTY_STRING;
    }

    private StacUtil() {
    }

    /**
     * @MethodName: backKickOA
     * @Description: 标记字段回传OA
     * @Author: yangmingrui
     * @Date: 2024/7/25 16:41
     * @param: businessId 单据号
     * @param: status     流程状态
     */
    public static void backKickOA(String businessId, String status) {
        if (StringUtils.isNotEmpty(businessId)) {
            ICommCcpHeadService commCcpHeadService = SpringUtil.getBean(ICommCcpHeadService.class);
            CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(businessId);
            if (ObjectUtil.isNotEmpty(head)) {
                IProcessService processService = SpringUtil.getBean(IProcessService.class);
                processService.saveDraft(head, status);
            }
        }
    }

    /**
     * @MethodName: convertToSettlementVatBody
     * @Description: 转换结算单查询金税信息接口请求body
     * @Author: yangmingrui
     * @Date: 2024/12/2 10:58
     * @param: list
     * @return: cn.wilmar.acrc.domain.StacSettlementVatBody
     */
    public static StacSettlementVatBody convertToSettlementVatBody(List<StacFormHkInvoice> list) {
        StacSettlementVatBody body = new StacSettlementVatBody();
        List<StacSettlementVatDetail> detailList = new ArrayList<>();
        for (StacFormHkInvoice hkInvoice : list) {
            StacSettlementVatDetail detail = new StacSettlementVatDetail();
            detail.setVkorg(hkInvoice.getGsdm());
            detail.setKunag(hkInvoice.getSudf());
            detail.setDocNo(hkInvoice.getDjbh());
            detailList.add(detail);
        }
        body.setList(detailList);
        return body;
    }

    /**
     * @MethodName: satisfiedWaitTime
     * @Description: 判断是否满足等待时间
     * @Author: yangmingrui
     * @Date: 2025/5/16 18:02
     * @param: businessId
     * @return: boolean
     */
    public static boolean satisfiedWaitTime(String businessId) {
        log.info("开始判断是否满足等待时间，业务单号：{}", businessId);
        if (StringUtils.isEmpty(businessId)) {
            return false;
        }

        // 获取明细列表
        IStacFormRvDetailService rvDetailService = SpringUtil.getBean(IStacFormRvDetailService.class);
        List<StacFormRvDetail> rvList = rvDetailService.list(new LambdaQueryWrapper<StacFormRvDetail>()
                .eq(StacFormRvDetail::getBusinessId, businessId)
                .orderByAsc(StacFormRvDetail::getCreateTime));

        if (CollUtil.isEmpty(rvList)) {
            return false;
        }

        // 提取首个元素信息
        StacFormRvDetail firstDetail = rvList.getFirst();
        String salesOrg = firstDetail.getVkorg();
        String cust = firstDetail.getKunnr();
        String bu = firstDetail.getBu();

        // 获取规则配置
        IAcrcFormRuleService ruleService = SpringUtil.getBean(IAcrcFormRuleService.class);
        AcrcRuleForm rule = ruleService.queryRuleFormByBusKey(salesOrg, bu, cust);

        if (ObjectUtil.isEmpty(rule) || CollUtil.isEmpty(rule.getRuleCaList())) {
            return false;
        }

        // 计算最大等待时间
        BigDecimal maxWaitTime = rule.getRuleCaList().stream()
                .map(AcrcFormRuleCa::getStacWaitTime)
                .filter(Objects::nonNull)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        // 计算时间差
        Date createTime = firstDetail.getCreateTime();
        Date currentTime = DateUtil.date();
        BigDecimal hoursDiff = calculateHourDifference(createTime, currentTime);
        log.info("业务单号{},时间差：{},等待时间{}", businessId, hoursDiff, maxWaitTime);
        return hoursDiff != null && hoursDiff.compareTo(maxWaitTime) >= 0;
    }

    /**
     * @MethodName: hasAccountDeduction
     * @Description: 判断RV明细对应的结算规则是否存在账扣
     * @Author: yangmingrui
     * @Date: 2026/4/9 17:33
     * @param: rvDetailList
     * @return: boolean
     */
    public static boolean hasAccountDeduction(List<StacFormRvDetail> rvDetailList) {
        if (CollUtil.isEmpty(rvDetailList)) {
            return true;
        }
        IAcrcFormRuleBasisService ruleBasisService = SpringUtil.getBean(IAcrcFormRuleBasisService.class);
        List<String[]> keyList = new ArrayList<>();
        Set<String> keySet = CollUtil.newHashSet();
        for (StacFormRvDetail rvDetail : rvDetailList) {
            if (ObjectUtil.isEmpty(rvDetail)) {
                continue;
            }
            String salesOrg = rvDetail.getVkorg();
            String bu = rvDetail.getBu();
            String customer = rvDetail.getKunnr();
            if (StringUtils.isAnyEmpty(salesOrg, customer)) {
                continue;
            }
            String ruleKey = StringUtils.joinWith("_", salesOrg, StringUtils.defaultString(bu), customer);
            if (keySet.add(ruleKey)) {
                keyList.add(new String[] { salesOrg, bu, customer });
            }
        }
        if (CollUtil.isEmpty(keyList)) {
            return false;
        }
        LambdaQueryWrapper<AcrcFormRuleBasis> queryWrapper = new LambdaQueryWrapper<AcrcFormRuleBasis>()
                .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                .eq(AcrcFormRuleBasis::getExistAccountDeduction, 1)
                .and(wrapper -> {
                    for (int i = 0; i < keyList.size(); i++) {
                        String[] keyArr = keyList.get(i);
                        if (i > 0) {
                            wrapper.or();
                        }
                        wrapper.and(item -> item
                                .eq(AcrcFormRuleBasis::getSalesOrg, keyArr[0])
                                .eq(StringUtils.isNotEmpty(keyArr[1]), AcrcFormRuleBasis::getBu, keyArr[1])
                                .eq(AcrcFormRuleBasis::getCustomer, keyArr[2]));
                    }
                })
                .last("limit 1");
        return ruleBasisService.count(queryWrapper) > 0;
    }

    /**
     * @MethodName: calculateHourDifference
     * @Description: 计算时间差
     * @Author: yangmingrui
     * @Date: 2025/5/16 17:33
     * @param: date1
     * @param: date2
     * @return: java.math.BigDecimal
     */
    public static BigDecimal calculateHourDifference(Date date1, Date date2) {
        // 处理null情况：任一参数为null则返回null（可根据需求调整）
        if (date1 == null || date2 == null) {
            return BigDecimal.ZERO;
        }

        // 计算毫秒差
        long diffInMillis = date2.getTime() - date1.getTime();

        // 转换为小时（精确到两位小数）
        return new BigDecimal(diffInMillis)
                // 先保留4位小数
                .divide(new BigDecimal(3600000), 4, RoundingMode.HALF_UP)
                // 再四舍五入到两位
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * @MethodName: isWaitNode
     * @Description: 判断是否等待节点
     * @Author: yangmingrui
     * @Date: 2025/7/7 13:32
     * @param: businessId
     * @return: boolean
     */
    public static boolean isWaitNode(String businessId) {
        if (StringUtils.isEmpty(businessId)) {
            return false;
        }

        IStacFormProcService procService = SpringUtil.getBean(IStacFormProcService.class);
        StacFormProc proc = procService.queryStacProcFromMaster(businessId);
        return proc != null && 1 == proc.getWaitNodeFlag();
    }

    /**
     * @MethodName: queryRvItemKey
     * @Description: 按凭证号+记账日期的年份生成行项目的key
     * @Author: yangmingrui
     * @Date: 2025/7/14 13:42
     * @param: bukrs
     * @param: belnr
     * @param: jzdatYear
     * @return: java.lang.String
     */
    public static String queryRvItemKey(String bukrs, String belnr, String jzdatYear) {
        String rvDetailKey = "%s_%s_%s";
        return String.format(rvDetailKey,
                StringUtils.trimToEmpty(bukrs),
                StringUtils.trimToEmpty(belnr),
                StringUtils.trimToEmpty(jzdatYear));
    }

    /**
     * @MethodName: getTriggerProcAutoCam
     * @Description: 获取需要触发流程的自动清账方式
     * @Author: yangmingrui
     * @Date: 2025/10/11 13:28
     * @return: java.util.Set<java.lang.String>
     */
    public static Set<String> getTriggerProcAutoCam() {
        // 获取自动清账的清账试
        IAcrcFormRuleCaService ruleCaService = SpringUtil.getBean(IAcrcFormRuleCaService.class);
        Map<String, String> autoCamMap = ruleCaService.queryAutoCamMap();
        if (CollUtil.isNotEmpty(autoCamMap)) {
            Set<String> autoCamSet = autoCamMap.keySet();
            if (CollUtil.isNotEmpty(autoCamSet)) {
                // 获取需要触发流程的清账方式
                IMdmRuleCamInfoService ruleCamInfoService = SpringUtil.getBean(IMdmRuleCamInfoService.class);
                List<MdmRuleCamInfo> list = ruleCamInfoService.list(new LambdaQueryWrapper<MdmRuleCamInfo>()
                        .in(MdmRuleCamInfo::getCam, autoCamSet)
                        .eq(MdmRuleCamInfo::getTriggerProcess, AcrcRuleConstant.TRIGGER_PROCESS_TASK));
                if (CollUtil.isNotEmpty(list)) {
                    return list.stream().map(MdmRuleCamInfo::getCam).collect(Collectors.toSet());
                }
            }
        }
        return CollUtil.newHashSet();
    }

    /**
     * @MethodName: getPaymentDataByRv
     * @Description: 根据rv单获取相同信贷回款明细
     * @Author: yangmingrui
     * @Date: 2026/3/5 17:12
     * @param: rvItem
     * @return: java.util.List<cn.wilmar.acrc.domain.vo.PaymentCollectionFormVO>
     *
     */
    public static List<PaymentCollectionFormVO> getPaymentDataByRv(StacFormRvDetail rvItem) {
        if (ObjectUtil.isEmpty(rvItem)) {
            return Collections.emptyList();
        }
        String vkorg = rvItem.getVkorg();
        String cust = rvItem.getKunnr();
        String kkber = rvItem.getKkber();

        IAcrcFormPaymentCollectionInvoiceService invoiceService = SpringUtil
                .getBean(IAcrcFormPaymentCollectionInvoiceService.class);
        List<AcrcFormPaymentCollectionInvoice> invoiceList = invoiceService
                .list(new LambdaQueryWrapper<AcrcFormPaymentCollectionInvoice>()
                        .eq(AcrcFormPaymentCollectionInvoice::getSalesOrg, vkorg)
                        .eq(AcrcFormPaymentCollectionInvoice::getCust, cust)
                        .eq(AcrcFormPaymentCollectionInvoice::getKkber, kkber));
        if (CollUtil.isEmpty(invoiceList)) {
            return Collections.emptyList();
        }

        // 获取审批完成的回款明细发票信息
        List<AcrcFormPaymentCollectionInvoice> validInvoiceList = StacUtil.getValidInvoiceList(invoiceList);
        if (CollUtil.isEmpty(validInvoiceList)) {
            return Collections.emptyList();
        }
        Map<String, List<AcrcFormPaymentCollectionInvoice>> invoiceMap = validInvoiceList.stream()
                .collect(Collectors.groupingBy(AcrcFormPaymentCollectionInvoice::getBusinessId));

        List<String> validBizIdList = validInvoiceList.stream().map(AcrcFormPaymentCollectionInvoice::getBusinessId)
                .distinct().toList();
        IAcrcFormPaymentCollectionZkService zkService = SpringUtil.getBean(IAcrcFormPaymentCollectionZkService.class);
        List<AcrcFormPaymentCollectionZk> zkList = zkService.list(new LambdaQueryWrapper<AcrcFormPaymentCollectionZk>()
                .in(AcrcFormPaymentCollectionZk::getBusinessId, validBizIdList));
        Map<String, List<AcrcFormPaymentCollectionZk>> zkMap = new HashMap<>();
        Map<String, String> zkProcStatusMap = new HashMap<>();
        if (CollUtil.isNotEmpty(zkList)) {
            zkMap = zkList.stream().collect(Collectors.groupingBy(AcrcFormPaymentCollectionZk::getBusinessId));
            List<String> zkBizList = zkList.stream().filter(zk -> StringUtils.isNotEmpty(zk.getZkBusinessId()))
                    .map(AcrcFormPaymentCollectionZk::getZkBusinessId).distinct().toList();
            if (CollUtil.isNotEmpty(zkBizList)) {
                zkProcStatusMap = BatchFormUtils.getProcStatus(zkBizList);
            }
        }

        List<PaymentCollectionFormVO> result = new ArrayList<>();
        // 循环invoiceMap
        for (String businessId : invoiceMap.keySet()) {
            // 汇总发票总金额
            BigDecimal invoiceTotalAmount = invoiceMap.get(businessId).stream().map(
                    obj -> 0 == NumberUtil.nullToZero(obj.getClearAmount()).compareTo(BigDecimal.ZERO)
                            ? NumberUtil.nullToZero(obj.getVatAmount())
                            : NumberUtil.nullToZero(obj.getClearAmount()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            // 汇总账扣总金额
            BigDecimal zkTotalAmount = BigDecimal.ZERO;
            if (zkMap.containsKey(businessId)) {
                Map<String, String> finalZkProcStatusMap = zkProcStatusMap;
                if (zkMap.get(businessId).stream()
                        .anyMatch(zk -> StringUtils.isNotEmpty(zk.getZkBusinessId()) && ProcessConstants.Status.CANCELED
                                .getState().equals(finalZkProcStatusMap.get(zk.getZkBusinessId())))) {
                    continue;
                }
                zkTotalAmount = zkMap.get(businessId).stream().map(
                        obj -> NumberUtil.nullToZero(obj.getDeductionAmount()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            }
            BigDecimal totalAmount = invoiceTotalAmount.add(zkTotalAmount);
            PaymentCollectionFormVO formVo = new PaymentCollectionFormVO();
            formVo.setBusinessId(businessId);
            formVo.setInvoiceList(invoiceMap.get(businessId));
            formVo.setZkList(zkMap.get(businessId));
            formVo.setTotalAmount(totalAmount);
            result.add(formVo);
        }
        return result;
    }

    public static List<AcrcFormPaymentCollectionInvoice> getValidInvoiceList(
            List<AcrcFormPaymentCollectionInvoice> invoiceList) {
        List<String> bizId = invoiceList.stream().map(AcrcFormPaymentCollectionInvoice::getBusinessId).distinct()
                .toList();
        Map<String, String> procStatusMap = BatchFormUtils.getProcStatus(bizId);
        Map<String, String> zkProcStatusMap = getZkProcStatusMap(bizId);
        // rv单要匹配的回款明细数据，必须是审批完成，并且对应的账扣费用处理流程不是作废状态的
        return invoiceList.stream().filter(invoice -> {
            String status = procStatusMap.get(invoice.getBusinessId());
            return ProcessConstants.Status.COMPLETED.getState().equals(status)
                    && StringUtils.isEmpty(invoice.getStacBusinessId())
                    && zkProcStatusMap.containsKey(invoice.getBusinessId()) && !ProcessConstants.Status.CANCELED
                            .getState().equals(zkProcStatusMap.get(invoice.getBusinessId()));
        }).toList();
    }

    /**
     * @MethodName: getZkProcStatusMap
     * @Description: 获取账扣流程状态
     * @Author: yangmingrui
     * @Date: 2026/3/23 16:50
     * @param: ar10BizIdList
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getZkProcStatusMap(List<String> ar10BizIdList) {
        if (CollUtil.isEmpty(ar10BizIdList)) {
            return Collections.emptyMap();
        }
        ICommCcpHeadService headService = SpringUtil.getBean(ICommCcpHeadService.class);
        List<CommCcpHead> headList = headService.list(new LambdaQueryWrapper<CommCcpHead>()
                .in(CommCcpHead::getParentBusinessId, ar10BizIdList));
        if (CollUtil.isEmpty(headList)) {
            return Collections.emptyMap();
        }
        List<String> zkBizIds = headList.stream().map(CommCcpHead::getBusinessId).distinct().toList();
        if (CollUtil.isEmpty(zkBizIds)) {
            return Collections.emptyMap();
        }
        Map<String, String> zkProcStatusMap = BatchFormUtils.getProcStatus(zkBizIds);
        Map<String, String> result = new HashMap<>();
        for (String ar10BizId : ar10BizIdList) {
            String zkBizId = headList.stream().filter(head -> ar10BizId.equals(head.getParentBusinessId()))
                    .map(CommCcpHead::getBusinessId).findFirst().orElse(null);
            if (StringUtils.isNotEmpty(zkBizId)) {
                result.put(ar10BizId, zkProcStatusMap.get(zkBizId));
            }
        }
        return result;
    }

    /**
     * @MethodName: getPaymentDataByStacRefId
     * @Description: 根据分组号获取回款明细信息
     * @Author: yangmingrui
     * @Date: 2026/3/10 14:39
     * @param: stacRefIdList
     * @return: java.util.List<cn.wilmar.acrc.domain.vo.PaymentCollectionFormVO>
     *
     */
    public static List<PaymentCollectionFormVO> getPaymentDataByStacRefId(List<String> stacRefIdList) {
        IAcrcFormPaymentCollectionInvoiceService invoiceService = SpringUtil
                .getBean(IAcrcFormPaymentCollectionInvoiceService.class);
        List<AcrcFormPaymentCollectionInvoice> invoiceList = invoiceService
                .list(new LambdaQueryWrapper<AcrcFormPaymentCollectionInvoice>()
                        .in(AcrcFormPaymentCollectionInvoice::getSubProcBusid, stacRefIdList));
        if (CollUtil.isEmpty(invoiceList)) {
            return Collections.emptyList();
        }
        Map<String, List<AcrcFormPaymentCollectionInvoice>> invoiceMap = invoiceList.stream()
                .collect(Collectors.groupingBy(AcrcFormPaymentCollectionInvoice::getSubProcBusid));
        List<PaymentCollectionFormVO> result = new ArrayList<>();
        for (String subProcBusid : invoiceMap.keySet()) {
            PaymentCollectionFormVO formVo = new PaymentCollectionFormVO();
            formVo.setSubProcBusid(subProcBusid);
            formVo.setInvoiceList(invoiceMap.get(subProcBusid));
            IAcrcFormPaymentCollectionZkService zkService = SpringUtil
                    .getBean(IAcrcFormPaymentCollectionZkService.class);
            formVo.setZkList(zkService.list(new LambdaQueryWrapper<AcrcFormPaymentCollectionZk>()
                    .eq(AcrcFormPaymentCollectionZk::getSubProcBusid, subProcBusid)));
            result.add(formVo);
        }
        return result;
    }

    /**
     * @MethodName: convertZkInvoiceToPayDetail
     * @Description: 将回款发票信息转为未清明细
     * @Author: yangmingrui
     * @Date: 2026/3/10 15:28
     * @param: invoiceList
     * @return: java.util.List<cn.wilmar.acrc.domain.StacFormPayDetail>
     *
     */
    public static List<StacFormPayDetail> convertZkInvoiceToPayDetail(
            List<AcrcFormPaymentCollectionInvoice> invoiceList) {
        if (CollUtil.isEmpty(invoiceList)) {
            return Collections.emptyList();
        }
        String businessId = invoiceList.getFirst().getBusinessId();
        String stacBusinessId = invoiceList.getFirst().getStacBusinessId();
        ICommCcpHeadService commCcpHeadService = SpringUtil.getBean(ICommCcpHeadService.class);
        CommCcpHead commCcpHead = commCcpHeadService
                .searchHeadByBusinessId(StringUtils.isNotEmpty(businessId) ? businessId : stacBusinessId);
        // 自增id，传入copyZkInvoiceToPayDetail第一个参数
        AtomicReference<Integer> payId = new AtomicReference<>(1);
        return invoiceList.stream().map(
                invoice -> copyZkInvoiceToPayDetail(payId.getAndSet(payId.get() + 1), commCcpHead, invoice))
                .collect(Collectors.toList());
    }

    public static StacFormPayDetail copyZkInvoiceToPayDetail(Integer payId, CommCcpHead commCcpHead,
            AcrcFormPaymentCollectionInvoice invoice) {
        StacFormPayDetail payDetail = new StacFormPayDetail();
        // 单据号
        payDetail.setBusinessId(invoice.getSubProcBusid());
        // 行项目号,自增序号，报错会提示序号XXX行
        payDetail.setPayId(payId);
        // 公司代码
        payDetail.setBukrs(commCcpHead.getBukrs());
        // 销售组织
        payDetail.setVkorg(commCcpHead.getSalesOrg());
        // 客户
        payDetail.setKunnr(commCcpHead.getCustomer());
        // 事业部
        payDetail.setBu(commCcpHead.getBu());
        // 信贷范围
        payDetail.setKkber(invoice.getKkber());
        // 集团
        payDetail.setKonzs(commCcpHead.getGrpDesc());
        // 系统
        payDetail.setKdgrp(commCcpHead.getSysCode());
        // 单据类型
        payDetail.setDoctyp(StacConstant.DOC_TYPE_1);
        // SAP金税票号
        payDetail.setInvoicenum(invoice.getVatNum());
        // SAP发票未清金额
        payDetail.setWrbtrVat(invoice.getClearAmount());
        // 共享修正金额
        payDetail.setShareAmount(invoice.getShareAmount());
        // 单据金额
        payDetail.setDocAmount(invoice.getVatAmount());
        // 开具增值税发票日期
        payDetail.setZivdate(invoice.getVatDate());
        // 结算单号
        payDetail.setDjbh(invoice.getDocNo());
        // 记账凭证编号
        payDetail.setBelnrZq(invoice.getBelnrZq());
        // 记账凭证财年
        payDetail.setGjahrZq(invoice.getGjahrZq());
        // SAP入账日期
        payDetail.setVbelnDate(invoice.getVbelnDate());
        // 清账凭证编号
        payDetail.setBelnrQz(invoice.getBelnrQz());
        // 清账凭证财年
        payDetail.setGjahrQz(invoice.getGjahrQz());
        // 商联推送，客户直连回款发票，回款账扣ID
        payDetail.setSlId(null);
        // 商联数据来源D是账扣表，I是发票表
        payDetail.setDataSource(null);
        // 是否包含尾差，1包含，0不包含
        payDetail.setHasLimitAmount(invoice.getHasLimitAmount());
        // 通过记账凭证返回凭证号、预提号生产SID,用于冲销操作
        payDetail.setSid(invoice.getSid());
        // 调用SAP服务时传送的行号
        payDetail.setToeccLinenum(invoice.getToeccLinenum());
        // sap记账清账接口返回type
        payDetail.setToeccType(invoice.getToeccType());
        // sap接口返回消息
        payDetail.setToeccMsg(invoice.getToeccMsg());
        // sap记账返回type
        payDetail.setToeccTypeJz(invoice.getToeccTypeJz());
        // sap记账返回消息
        payDetail.setToeccMsgJz(invoice.getToeccMsgJz());
        payDetail.setPcBusinessId(invoice.getBusinessId());
        payDetail.setPcInvoiceId(invoice.getId());
        payDetail.setPcPartStac(invoice.getPartStac());
        payDetail.setSapVatAmount(invoice.getSapVatAmount());
        if (ObjectUtil.isNotEmpty(invoice.getPayId())) {
            payDetail.setPayId(invoice.getPayId());
        }
        return payDetail;
    }

    /**
     * @MethodName: convertPayDetailToZkInvoice
     * @Description: 将未清付款明细转成回款发票信息
     * @Author: yangmingrui
     * @Date: 2026/3/11 10:15
     * @param: payDetailList
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormPaymentCollectionInvoice>
     *
     */
    public static List<AcrcFormPaymentCollectionInvoice> convertPayDetailToZkInvoice(
            List<StacFormPayDetail> payDetailList) {
        if (CollUtil.isEmpty(payDetailList)) {
            return Collections.emptyList();
        }
        String subBusinessId = payDetailList.getFirst().getBusinessId();
        String stacBusinessId = StacUtil.getBusinessId(subBusinessId);
        return payDetailList.stream().map(payDetail -> StacUtil.copyPayDetailToZkInvoice(stacBusinessId, payDetail))
                .collect(Collectors.toList());
    }

    public static AcrcFormPaymentCollectionInvoice copyPayDetailToZkInvoice(String stacBusinessId,
            StacFormPayDetail payDetail) {
        AcrcFormPaymentCollectionInvoice invoice = new AcrcFormPaymentCollectionInvoice();
        invoice.setId(payDetail.getPcInvoiceId());
        invoice.setBusinessId(payDetail.getPcBusinessId());
        invoice.setVatNum(payDetail.getInvoicenum());
        invoice.setDocNo(payDetail.getDjbh());
        invoice.setVatAmount(payDetail.getDocAmount());
        invoice.setPartStac(payDetail.getPcPartStac());
        invoice.setClearAmount(payDetail.getWrbtrVat());
        invoice.setVatDate(payDetail.getZivdate());
        invoice.setSalesOrg(payDetail.getVkorg());
        invoice.setKkber(payDetail.getKkber());
        invoice.setCust(payDetail.getKunnr());
        invoice.setBu(payDetail.getBu());
        invoice.setStacBusinessId(stacBusinessId);
        invoice.setHasLimitAmount(payDetail.getHasLimitAmount());
        invoice.setSubProcBusid(payDetail.getBusinessId());
        invoice.setToeccLinenum(payDetail.getToeccLinenum());
        invoice.setShareAmount(payDetail.getShareAmount());
        invoice.setToeccType(payDetail.getToeccType());
        invoice.setToeccMsg(payDetail.getToeccMsg());
        invoice.setToeccTypeJz(payDetail.getToeccTypeJz());
        invoice.setToeccMsgJz(payDetail.getToeccMsgJz());
        invoice.setBelnrQz(payDetail.getBelnrQz());
        invoice.setGjahrQz(payDetail.getGjahrQz());
        invoice.setBelnrZq(payDetail.getBelnrZq());
        invoice.setGjahrZq(payDetail.getGjahrZq());
        invoice.setSid(payDetail.getSid());
        invoice.setVbelnDate(payDetail.getVbelnDate());
        invoice.setSapVatAmount(payDetail.getSapVatAmount());
        invoice.setPayId(payDetail.getPayId());
        invoice.setDoctyp(payDetail.getDoctyp());
        return invoice;
    }

    /**
     * @MethodName: getCfgTailAmount
     * @Description: 获取尾差金额
     * @Author: yangmingrui
     * @Date: 2026/3/16 11:12
     * @param: kvgr3
     * @param: zkhxldm
     * @param: bu
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getCfgTailAmount(String kvgr3, String zkhxldm, String bu) {
        IStacCfgTailDifferenceService tailDifferenceService = SpringUtils.getBean(IStacCfgTailDifferenceService.class);
        // 尾差配置表是否只到事业部维度
        boolean onlyBuDimension = tailDifferenceService.isOnlyBuDimension(bu);
        // 事业部+客户中类+客户小类的key
        String tailDiffKey = onlyBuDimension ? bu : tailDifferenceService.genTailDiffKey(bu, kvgr3, zkhxldm);
        // 按事业部获取尾差配置
        Map<String, BigDecimal> tailDiffAmountMap = tailDifferenceService.queryTailDiffAmount(bu);
        return tailDiffAmountMap.containsKey(tailDiffKey)
                ? NumberUtil.nullToZero(tailDiffAmountMap.get(tailDiffKey)).abs()
                : BigDecimal.ZERO;
    }

    public static String genStacRefBusId(StacFormRvDetail rvDetail, boolean searchHisFlag, int index) {
        String businessId = rvDetail.getBusinessId();
        String subProcBusid = rvDetail.getSubProcBusid();
        if (StringUtils.isNotEmpty(subProcBusid)) {
            return subProcBusid;
        }
        IStacFormRvDetailService rvDetailService = SpringUtil.getBean(IStacFormRvDetailService.class);
        List<StacFormRvDetail> rvDetailList = rvDetailService.queryStacRvDataById(businessId);
        if (searchHisFlag) {
            if (CollUtil.isEmpty(rvDetailList) || rvDetailList.stream()
                    .allMatch(item -> com.ruoyi.common.core.utils.StringUtils.isEmpty(item.getSubProcBusid()))) {
                // 所有RV单都没有关联单号时，序号默认1
                index = 1;
            } else {
                // 排除空的关联单号，统计非空单号有几个，编号再加1
                List<String> list = rvDetailList.stream().map(StacFormRvDetail::getSubProcBusid)
                        .filter(com.ruoyi.common.core.utils.StringUtils::isNotEmpty)
                        .distinct().toList();
                // 统计关联单号个数，加1，生成新的关联单号编号
                index = CollUtil.size(list) + 1;
            }
        }
        String busIdIndex;
        // 公司代码，如4位取后两位
        String bukrs = rvDetail.getBukrs();
        // 年月取4位，如：2405
        String yearMonth = com.ruoyi.common.core.utils.StringUtils.substring(businessId, 4, 8);
        busIdIndex = com.ruoyi.common.core.utils.StringUtils.substring(businessId, 12, 19);
        if (bukrs.length() == 4) {
            bukrs = com.ruoyi.common.core.utils.StringUtils.substring(bukrs, 2, 4);
            yearMonth = com.ruoyi.common.core.utils.StringUtils.substring(businessId, 6, 10);
            busIdIndex = com.ruoyi.common.core.utils.StringUtils.substring(businessId, 14, 21);
        }
        return String.format("%s%s%s%s", bukrs, yearMonth, busIdIndex, AcrcRuleUtil.addPreZero(index + "", 3));
    }

}
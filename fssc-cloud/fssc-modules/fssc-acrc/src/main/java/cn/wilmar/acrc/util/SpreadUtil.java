package cn.wilmar.acrc.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.enums.DiffSpreadProcBatchUpdateFieldEnum;
import cn.wilmar.acrc.service.IAcrcFormSapDataService;
import cn.wilmar.acrc.service.IDiffFormBatchHeadService;
import cn.wilmar.acrc.service.IDiffFormSpreadProcService;
import cn.wilmar.diff.api.domain.MdmKmisPs;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteMdmSapSoService;
import com.ruoyi.system.api.RemoteSysCommonService;
import com.ruoyi.system.api.domain.MdmCustomerSales;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import com.ruoyi.system.api.domain.MdmSapMaterialUnit;
import com.ruoyi.system.api.domain.MdmSapSoItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description: 价差工具类
 * @Author: xinpu
 * @Date: 2024-01-23 9:56
 * @Version: v1.0
 **/
@Component
@Slf4j
public class SpreadUtil {
    static final List<String> NO_RPPI_BUSI_REASON_CODES = Arrays.asList("YW0040", "YW0076", "YW0059");

    private SpreadUtil() {

    }

    /**
     * @Description 价差基本数据转差异数据
     * @param acrcFormBatchHead 对账批次表头
     * @param batchData 对账价差基本数据
     * @param mrtlMaps 根据销售组织+事业部+客户编码查询物料映射表
     * @param beMustRppi 是否必须RPPI
     * @param cfgSpreadTails 尾差配置表
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormSpreadProc>
     * @Author xinpu
     * @Date 2024-01-23 14:55
     */
    public static List<DiffFormSpreadProc> convertProcData(@NotNull AcrcFormBatchHead acrcFormBatchHead,
                                                           @NotNull List<DiffFormSpreadBatch> batchData,
                                                           List<DiffCfgMrtlMap> mrtlMaps,
                                                           boolean beMustRppi,
                                                           List<CfgSpreadTail> cfgSpreadTails) {
        List<DiffFormSpreadProc> output = new ArrayList<>();
        // 物料映射的物料清单-判断是否计算单价用
        List<String> mrtlMapList = CollUtil.isEmpty(mrtlMaps) ? new ArrayList<>() : mrtlMaps.stream().map(DiffCfgMrtlMap::getMrtl).toList();
        // 处理尾差配置表
        // 赋值尾差配置权重
        cfgSpreadTails.forEach(cfgSpreadTail -> cfgSpreadTail.setWeight(countTailWeight(cfgSpreadTail)));
        // 尾差配置按权重从大到小排序，金额由小到大排序
        cfgSpreadTails.sort(Comparator.comparingInt(CfgSpreadTail::getWeight).reversed()
                .thenComparing(CfgSpreadTail::getAmount));
        // 过滤调整单对账数据
        List<DiffFormSpreadBatch> tzDataList = batchData.stream().filter(item ->
                AcrcConstant.DATA_TYPE_FLAG_TZ.equals(item.getDataTypeFlag())
                        || AcrcConstant.DATA_TYPE_FLAG_OD.equals(item.getDataTypeFlag())).toList();
        boolean hasTzData = CollUtil.isNotEmpty(tzDataList);
        // 调整单系统发票对应的原始对账数据，key=提单号&提单行项目编码
        Map<String, AcrcFormSapData> referDataMap = new HashMap<>();
        if (hasTzData) {
            // 查询原始的对账数据
            List<String> bolList = tzDataList.stream().map(DiffFormSpreadBatch::getBolNo).distinct().toList();
            IAcrcFormSapDataService sapDataService = SpringUtils.getBean(IAcrcFormSapDataService.class);
            List<AcrcFormSapData> queryList = sapDataService.querySapBasisDataByDelvoInfo(acrcFormBatchHead.getBatchNo(), acrcFormBatchHead.getSalesOrg(), acrcFormBatchHead.getCust(), acrcFormBatchHead.getBu(), bolList);
            if (CollUtil.isNotEmpty(queryList)) {
                referDataMap.putAll(queryList.stream()
                        .collect(Collectors.toMap(item -> String.join(AcrcConstant.STR_CONNECTOR, item.getBolNo(), item.getBolItemNo()), item -> item, (k1, k2) -> k1)));
            }
        }
        // 按分组号分类数据
        Map<Integer, List<DiffFormSpreadBatch>> groupNoMap = batchData.stream().collect(Collectors.groupingBy(DiffFormSpreadBatch::getGroupNo));
        // #7083  #7180 价差流程优化-价策 增加销售订单创建日期 20251230
        List<String> salesOrderList = batchData.stream()
                .filter(item -> item.getDataType() == BatchConstant.DATA_TYPE_SAP && StringUtils.isNotEmpty(item.getSalesOrder()))
                .map(DiffFormSpreadBatch::getSalesOrder)
                .toList();
        // 根据销售订单号查询销售订单数据
        Map<String, MdmSapSoItem> salesOrderItemMap = getSalesOrderDateMap(salesOrderList);
        groupNoMap.forEach((groupNo, items) -> {
            // 根据数据来源分类汇总
            Map<Integer, List<DiffFormSpreadBatch>> processData = items.stream().collect(Collectors.groupingBy(DiffFormSpreadBatch::getDataType));
            // 如果没有我司数据，不处理
            List<DiffFormSpreadBatch> sapData = processData.get(BatchConstant.DATA_TYPE_SAP);
            if (CollUtil.isEmpty(sapData)) {
                return;
            }
            // 处理同一分组号处理卖场和SAP数据
//            handleMarketAndSapData(output, acrcFormBatchHead, processData, mrtlMapList, beMustRppi, cfgSpreadTails, referDataMap);
            handleMarketAndSapDataV2(output, acrcFormBatchHead, processData, mrtlMapList, beMustRppi, cfgSpreadTails, referDataMap, salesOrderItemMap);
        });
        return output;
    }

    /**
     * @Description 计算尾差权重
     * @param cfgSpreadTail 尾差配置数据
     * @return int
     * @Author xinpu
     * @Date 2024-06-13 17:14
     */
    public static int countTailWeight(CfgSpreadTail cfgSpreadTail) {
        // 根据：事业部，客户组3，客户小类，物料中类，贸易类型的配置值获取权重
        return getWeight(cfgSpreadTail.getBu())
                + getWeight(cfgSpreadTail.getKvgr3())
                + getWeight(cfgSpreadTail.getZkhxldm())
                + getWeight(cfgSpreadTail.getMrtlClassCode())
                + getWeight(cfgSpreadTail.getMydd());
    }

    /**
     * @Description 根据配置值获取权重值
     * @param checkValue 配置值
     * @return int
     * @Author xinpu
     * @Date 2024-06-13 17:19
     */
    private static int getWeight(String checkValue) {
        return StringUtils.equals(SpreadConstant.CFG_WILMAR, checkValue) ? 0 : 1;
    }

    /**
     * @Description 价差差异数据转换借贷项数据
     * @param formBatchHead 业务对账表头
     * @param procData 对账价差基本数据
     * @param mdmLoanInvoiceTypeMap 销售组织的开票类型
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormLoan>
     * @Author xinpu
     * @Date 2024-03-13 9:37
     */
    public static List<DiffFormLoan> convertSoData(@NotNull IDiffFormSpreadProcService spreadProcService,
                                                   @NotNull DiffFormBatchHead formBatchHead,
                                                   @NotNull List<DiffFormSpreadProc> procData,
                                                   @NotEmpty Map<String, List<String>> mdmLoanInvoiceTypeMap) {
        /*
         处理价差差异数据
             1、按分组号+物料编码维度处理差异数据并生成借贷项
             2、同一分组下，按照“对账金额”进行降序排序
         */
        List<DiffFormLoan> output = new ArrayList<>();
        // 赋值当前处理人
        String currUsername = SecurityUtils.getUsername();
        // 查询价差业务表头数据：销售组织，对账批次号
        final String balanceAmountTypeCode = formBatchHead.getBalanceAmountType();
        final String salesOrg = formBatchHead.getSalesOrg();
        final String subVkorg = salesOrg.substring(0, 2);
        // 60开票类型：差异金额负数，贷项
        final String loan60 = subVkorg + SpreadConstant.LOAN_60;
        // 61开票类型：差异金额正数，借项
        final String loan61 = subVkorg + SpreadConstant.LOAN_61;
        // 1、按分组号+物料编码维度处理差异数据并生成借贷项
        Map<Integer, Map<String, List<DiffFormSpreadProc>>> handleMap = procData.stream()
                .collect(Collectors.groupingBy(DiffFormSpreadProc::getGroupNo, Collectors.groupingBy(DiffFormSpreadProc::getMrtl)));
        Set<Integer> groupNoSet = handleMap.keySet();
        boolean handleResult = true;
        for (Integer groupNo : groupNoSet) {
            Map<String, List<DiffFormSpreadProc>> mrtlMap = handleMap.get(groupNo);
            Set<String> mrtlSet = mrtlMap.keySet();
            // 转差异数据时，同意分组已经按物料做了差异金额拆分，所以同一分组需要按物料维度做借贷项
            for (String mrtl : mrtlSet) {
                List<DiffFormSpreadProc> procList = mrtlMap.get(mrtl);
                // 2、同一分组下，按照“对账金额”进行降序排序
                procList.sort(Comparator.comparing(DiffFormSpreadProc::getBatchAmount).reversed());
                // 转换借贷项数据
                handleResult = handleResult && handleProcDataToLoanData(mdmLoanInvoiceTypeMap, procList, loan60, loan61, balanceAmountTypeCode, output);
            }
        }
        // 更新差异数据
        spreadProcService.updateBatchById(procData);

        if (!handleResult) {
            return new ArrayList<>();
        }
        // 赋值行项目数据
        int itemNum = 1;
        for (DiffFormLoan item : output) {
            // 对账批次号
            item.setBatchNo(formBatchHead.getBatchNo());
            // 销售组织
            item.setSalesOrg(salesOrg);
            // 事业部
            item.setBu(formBatchHead.getBu());
            // 客户编码
            item.setCust(formBatchHead.getCust());
            item.setCreateBy(currUsername);
            item.setUpdateBy(currUsername);
            item.setItemNum(itemNum++);
        }

        // 根据发送SAP的规则生成uuid和行项目编码
        // 对借贷项数据按：合并借贷项数据时，按维度：分组号+发票号+产品组+订单原因
        List<List<DiffFormLoan>> handleData = output.stream()
                .collect(Collectors.groupingBy(YhsoUtil::generateHandleKey))
                .values().stream().toList();
        for (int i = 0; i < handleData.size(); i++) {
            // INTID 唯一标识，多个借贷项订单时按intid区分，规则：CCP3.0_业务单号_6位序号
            String intId = String.join("_", SapSoInvoiceConstant.INTID_SERVICE_NAME, formBatchHead.getBusinessId(), YhsoUtil.generateSoIntId(i + 1));
            // 循环赋值行项目编码
            List<DiffFormLoan> diffFormLoans = handleData.get(i);
            int soItemNum = 1;
            for (DiffFormLoan diffFormLoan : diffFormLoans) {
                diffFormLoan.setYhsoIntId(intId);
                // 销售凭证项目 	自己赋值，000010，00000020，00000030
                diffFormLoan.setYhsoItmNumber(YhsoUtil.generateSapItmNumber(SapSoInvoiceConstant.SAP_ITEM_NUMBER_MULTIPLIER * soItemNum++));
            }
        }
        return output;
    }

    /**
     * @Description 处理分组后的差异数据转借贷项数据
     * @param mdmLoanInvoiceTypeMap 销售组织的开票类型
     * @param procList 分组后的差异数据
     * @param loan60 借项订单类型
     * @param loan61 贷项订单类型
     * @param balanceAmountType 对账金额类型
     * @param output 借贷项数据
     * @Author xinpu
     * @Date 2024-03-20 17:43
     */
    private static boolean handleProcDataToLoanData(Map<String, List<String>> mdmLoanInvoiceTypeMap,
                                                    List<DiffFormSpreadProc> procList,
                                                    String loan60,
                                                    String loan61,
                                                    String balanceAmountType,
                                                    List<DiffFormLoan> output) {
        /*
          3、61开票类型：差异金额正数，借项
             3.1、单行数量＞0：完全调整在第一行系统发票行项目
             3.2、单行数量≤0：
                3.2.1、第一行系统发票行项目总金额绝对值＞贷项总金额绝对值，完全调整在第一行系统发票行项目
                3.2.2、第一行系统发票行项目总金额绝对值≤贷项总金额绝对值，参照第一行调整的金额为“第一行系统发票总金额绝对值-0.01”，计算新的待调整借贷项金额为“借项金额-已调整金额”
                3.2.3、继续校验第二行系统发票行项目总金额绝对值与新贷项总金额绝对值，直至金额全部调整完毕
                3.2.4、若使用到最后一行，则无需校验，直接将剩余金额都调整至此
          4、60开票类型：差异金额负数，贷项
             4.1、单行数量＞0
                4.1.1、第一行系统发票行项目总金额＞贷项总金额绝对值，完全调整在第一行系统发票行项目
                4.1.2、第一行系统发票行项目总金额≤贷项总金额绝对值，参照第一行调整的金额为“0.01-第一行系统发票总金额”，计算新的待调整借贷项金额为“贷项金额-已调整金额”
                4.1.3、继续校验第二行系统发票行项目总金额与新贷项总金额，直至金额全部调整完毕
                4.1.4、若使用到最后一行，则无需校验，直接将剩余金额都调整至此
             4.2、单行数量≤0：完全调整在第一行系统发票行项目

          5、补充逻辑：后端：价差流程转换借贷项逻辑变更-TASK 137228，20241022
            5.1、先处理可开票类型的数据
            5.2、再处理维护了修正系统发票和修正发票行项目数据的数据
            5.3、还有未分摊金额
            5.3.1、有非开票类型数据且未维护修正系统发票和修正发票行项目的数据，则在此行报错：系统发票不可用于参照创建借贷项，请填写修正系统发票号、修正系统发票行项目
            5.3.2、参考可开票类型的数据最后一行，则无需校验，直接将剩余金额都调整至此

         */
        //  差异金额，取首行的差异金额
        BigDecimal diffAmount = procList.getFirst().getDiffAmount();
        int diffAmountSignum = diffAmount.signum();
        if (diffAmountSignum == 0) {
            return true;
        }
        boolean handleResult = true;
        // 分类：可开票类型清单，维护了修正系统发票和修正发票行项目的数据清单，无效数据
        List<DiffFormSpreadProc> invoiceTypeList = new ArrayList<>();
        List<DiffFormSpreadProc> adjustList = new ArrayList<>();
        List<DiffFormSpreadProc> invalidList = new ArrayList<>();
        for (DiffFormSpreadProc procItem : procList) {
            if (isInvoiceTypeValid(diffAmount, procItem.getInvoiceType(), mdmLoanInvoiceTypeMap, loan60, loan61)) {
                invoiceTypeList.add(procItem);
            } else if (StringUtils.isNotEmpty(procItem.getUpdateSysInvoice()) && StringUtils.isNotEmpty(procItem.getUpdateInvoiceItem())) {
                // 清空错误消息
                procItem.setErrorMsg(null);
                adjustList.add(procItem);
            } else {
                invalidList.add(procItem);
            }
        }
        // 先处理可开票类型的数据
        for (DiffFormSpreadProc item : invoiceTypeList) {
            // 首个符合条件的数量是否大于0
            int numSignum = NumberUtil.nullToZero(item.getNum()).signum();
            if ((diffAmountSignum == 1 && numSignum == 1)
                    || (diffAmountSignum == -1 && numSignum == -1)) {
                // 3、61开票类型：差异金额正数，借项，数量大于0的，都调整到该行
                DiffFormLoan loanEntry = new DiffFormLoan();
                // 可分摊金额转借贷项金额，处理折扣金额
                loanEntry.setPriceBefDisc(convertProcBefAmount(balanceAmountType, diffAmount, item));
                // 订单类型：60开票类型：差异金额负数，贷项；61开票类型：差异金额正数，借项
                loanEntry.setOrderType(getOrderType(loan60, loan61, diffAmount.signum()));
                setLoanEntryByProcItemId(loanEntry, item, false);
                output.add(loanEntry);
                // 剩余金额置0
                diffAmount = BigDecimal.ZERO;
                break;
            }
            if (diffAmount.signum() != 0) {
                // 处理分摊，返回待处理金额
                diffAmount = handleShareOutProc(item, balanceAmountType, diffAmount, loan60, loan61, output, false);
            }
        }
        // 如果未分摊完，再处理维护了修正系统发票和修正发票行项目数据的数据
        if (diffAmount.signum() != 0) {
            for (DiffFormSpreadProc item : adjustList) {
                // 首个符合条件的数量是否大于0
                int numSignum = NumberUtil.nullToZero(item.getNum()).signum();
                if ((diffAmountSignum == 1 && numSignum == 1)
                        || (diffAmountSignum == -1 && numSignum == -1)) {
                    // 3、61开票类型：差异金额正数，借项，数量大于0的，都调整到该行
                    DiffFormLoan loanEntry = new DiffFormLoan();
                    // 可分摊金额转借贷项金额，处理折扣金额
                    loanEntry.setPriceBefDisc(convertProcBefAmount(balanceAmountType, diffAmount, item));
                    // 订单类型：60开票类型：差异金额负数，贷项；61开票类型：差异金额正数，借项
                    loanEntry.setOrderType(getOrderType(loan60, loan61, diffAmount.signum()));
                    setLoanEntryByProcItemId(loanEntry, item, true);
                    output.add(loanEntry);
                    // 剩余金额置0
                    diffAmount = BigDecimal.ZERO;
                    break;
                }
                if (diffAmount.signum() != 0) {
                    // 处理分摊，返回待处理金额
                    diffAmount = handleShareOutProc(item, balanceAmountType, diffAmount, loan60, loan61, output, true);
                }
            }
        }
        if (diffAmount.signum() != 0) {
            if (CollUtil.isEmpty(invalidList)) {
                // 最后还是未调整完，统一调整到可开票类型清单最后一行
                DiffFormSpreadProc lastItem;
                boolean isupdate = false;
                if (CollUtil.isNotEmpty(invoiceTypeList)) {
                    lastItem = invoiceTypeList.getLast();
                } else {
                    isupdate = true;
                    lastItem = adjustList.getLast();
                }
                // 最后一行时，还有未分摊金额，都分摊到最后一行
                DiffFormLoan loanEntry = new DiffFormLoan();
                // 可分摊金额转借贷项金额，处理折扣金额
                loanEntry.setPriceBefDisc(convertProcBefAmount(balanceAmountType, diffAmount, lastItem));
                // 订单类型：60开票类型：差异金额负数，贷项；61开票类型：差异金额正数，借项
                loanEntry.setOrderType(getOrderType(loan60, loan61, diffAmount.signum()));
                setLoanEntryByProcItemId(loanEntry, lastItem, isupdate);
                output.add(loanEntry);
            } else {
                // 有非开票类型数据且未维护修正系统发票和修正发票行项目的数据，则在此行报错：系统发票不可用于参照创建借贷项，请填写修正系统发票号、修正系统发票行项目
                for (DiffFormSpreadProc item : invalidList) {
                    item.setErrorMsg("系统发票不可用于参照创建借贷项，请填写修正系统发票号、修正系统发票行项目");
                    // 模拟处理分摊，返回待处理金额
                    diffAmount = simulateShareOutProc(item, diffAmount, loan60, loan61);
                    if (diffAmount.signum() == 0) {
                        // 模拟分摊后差异金额=0时，跳出循环
                        break;
                    }
                }
                handleResult = false;
            }
        }
        return handleResult;
    }

    /**
     * @Description 获取借贷项数据订单类型
     * @param loan60 待订单类型
     * @param loan61 借项订单类型
     * @param amountSignum 金额的正负数
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-05-20 14:19
     */
    private static String getOrderType(String loan60, String loan61, int amountSignum) {
        // 订单类型：60开票类型：差异金额负数，贷项；61开票类型：差异金额正数，借项
        return amountSignum == 1 ? loan61 : loan60;
    }

    /**
     * @Description 校验开票类型是否可参考开票
     * @param diffAmount 差异金额
     * @param invoiceType 发票类型
     * @param mdmLoanInvoiceTypeMap 可开票类型map
     * @param loan60 借项类型
     * @param loan61 贷项类型
     * @return boolean
     * @Author xinpu
     * @Date 2024-03-12 19:39
     */
    private static boolean isInvoiceTypeValid(BigDecimal diffAmount,
                                              String invoiceType,
                                              Map<String, List<String>> mdmLoanInvoiceTypeMap,
                                              String loan60, String loan61) {
        int sign = diffAmount.signum();
        // 借项：60，差异金额为正数
        List<String> invoiceTypeList60 = Optional.ofNullable(mdmLoanInvoiceTypeMap.get(loan60)).orElse(new ArrayList<>());
        // 贷项：61，差异金额为负数
        List<String> invoiceTypeList61 = Optional.ofNullable(mdmLoanInvoiceTypeMap.get(loan61)).orElse(new ArrayList<>());
        return (sign > 0 && invoiceTypeList60.contains(invoiceType))
                || (sign < 0 && invoiceTypeList61.contains(invoiceType));
    }

    /**
     * @Description 处理差异数据分摊
     * @param item 行项目
     * @param balanceAmountType 对账规则
     * @param diffAmount 差异金额
     * @param loan60 借项类型
     * @param loan61 贷项类型
     * @param output 借贷项数据清单
     * @param isUpdate 是否更新系统发票场景
     * @return BigDecimal 处理后的待分摊金额
     * @Author xinpu
     * @Date 2024-03-13 9:46
     */
    public static BigDecimal handleShareOutProc(DiffFormSpreadProc item,
                                                String balanceAmountType,
                                                BigDecimal diffAmount,
                                                String loan60,
                                                String loan61,
                                                List<DiffFormLoan> output,
                                                boolean isUpdate) {
        int diffAmountSignum = diffAmount.signum();
        if (diffAmountSignum == 0) {
            return BigDecimal.ZERO;
        }
        DiffFormLoan loanEntry = new DiffFormLoan();
        // 订单类型：60开票类型：差异金额负数，贷项；61开票类型：差异金额正数，借项
        loanEntry.setOrderType(getOrderType(loan60, loan61, diffAmount.signum()));
        // 场景1：借项且单行数量＞0 或 贷项且单行数量≤0完全调整在第一行系统发票行项目
        if ((diffAmountSignum == 1 && item.getNum().signum() == 1)
                || (diffAmountSignum == -1 && item.getNum().signum() < 1)) {
            // 借项， 单行数量＞0：完全调整在第一行系统发票行项目
            // 贷项，单行数量≤0：完全调整在第一行系统发票行项目
            loanEntry.setPriceBefDisc(convertProcBefAmount(balanceAmountType, diffAmount, item));// 差异金额转：折前含税金额，处理折扣金额
            setLoanEntryByProcItemId(loanEntry, item, isUpdate);
            output.add(loanEntry);
            return BigDecimal.ZERO;
        }
        // 场景2：借项，数量＜0，可分摊金额为：行对账金额绝对值-0.01；贷项，数量>0，可分摊金额为：行对账金额-0.01
        // 借项：60，差异金额为正数；贷项：61，差异金额为负数
        BigDecimal batchAmount = item.getBatchAmount();// 行的对账金额
        if (diffAmountSignum == 1 && item.getNum().signum() == -1) {
            batchAmount = batchAmount.abs();// 借项，数量＜0，可分摊金额为：行对账金额绝对值
        }
        // 减去0.01
        batchAmount = batchAmount.subtract(SpreadConstant.LOAD_RETENTION_AMOUNT);
        // 如果对账金额-0.01后为零，直接返回
        if (batchAmount.signum() == 0) {
            return diffAmount;
        }
        // 场景2.1：够分摊
        if (batchAmount.compareTo(diffAmount.abs()) > -1) {
            // 当前行够完全分摊
            loanEntry.setPriceBefDisc(convertProcBefAmount(balanceAmountType, diffAmount, item));// 差异金额转：折前含税金额，处理折扣金额
            setLoanEntryByProcItemId(loanEntry, item, isUpdate);
            output.add(loanEntry);
            return BigDecimal.ZERO;
        }
        // 场景2.2，不够完全分摊，可分摊金额为：我司总金额-0.01，需考虑对账金额正负数
        // 根据差异金额正负转换可分摊金额：
        batchAmount = diffAmountSignum == 1 ? batchAmount : batchAmount.negate();
        // 可分摊金额转借贷项金额，处理折扣金额
        loanEntry.setPriceBefDisc(convertProcBefAmount(balanceAmountType, batchAmount, item));
        setLoanEntryByProcItemId(loanEntry, item, isUpdate);
        output.add(loanEntry);
        // 剩余待分摊金额 = 待分摊金额-（可分摊金额）
        diffAmount = diffAmount.subtract(batchAmount);
        return diffAmount;
    }

    /**
     * @Description 模拟差异数据分摊
     * @param item 行项目
     * @param diffAmount 差异金额
     * @param loan60 借项类型
     * @param loan61 贷项类型
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2024-10-22 16:11
     */
    public static BigDecimal simulateShareOutProc(DiffFormSpreadProc item,
                                                  BigDecimal diffAmount,
                                                  String loan60,
                                                  String loan61) {
        int diffAmountSignum = diffAmount.signum();
        if (diffAmountSignum == 0) {
            return BigDecimal.ZERO;
        }
        DiffFormLoan loanEntry = new DiffFormLoan();
        // 订单类型：60开票类型：差异金额负数，贷项；61开票类型：差异金额正数，借项
        loanEntry.setOrderType(getOrderType(loan60, loan61, diffAmount.signum()));
        // 场景1：借项且单行数量＞0 或 贷项且单行数量≤0完全调整在第一行系统发票行项目
        if ((diffAmountSignum == 1 && item.getNum().signum() == 1)
                || (diffAmountSignum == -1 && item.getNum().signum() < 1)) {
            // 借项， 单行数量＞0：完全调整在第一行系统发票行项目
            // 贷项，单行数量≤0：完全调整在第一行系统发票行项目
            return BigDecimal.ZERO;
        }
        // 场景2：借项，数量＜0，可分摊金额为：行对账金额绝对值-0.01；贷项，数量>0，可分摊金额为：行对账金额-0.01
        // 借项：60，差异金额为正数；贷项：61，差异金额为负数
        BigDecimal batchAmount = item.getBatchAmount();// 行的对账金额
        if (diffAmountSignum == 1 && item.getNum().signum() == -1) {
            batchAmount = batchAmount.abs();// 借项，数量＜0，可分摊金额为：行对账金额绝对值
        }
        // 减去0.01
        batchAmount = batchAmount.subtract(SpreadConstant.LOAD_RETENTION_AMOUNT);
        // 如果对账金额-0.01后为零，直接返回
        if (batchAmount.signum() == 0) {
            return diffAmount;
        }
        // 场景2.1：够分摊
        if (batchAmount.compareTo(diffAmount.abs()) > -1) {
            // 当前行够完全分摊
            return BigDecimal.ZERO;
        }
        // 场景2.2，不够完全分摊，可分摊金额为：我司总金额-0.01，需考虑对账金额正负数
        // 根据差异金额正负转换可分摊金额：
        batchAmount = diffAmountSignum == 1 ? batchAmount : batchAmount.negate();
        // 剩余待分摊金额 = 待分摊金额-（可分摊金额）
        diffAmount = diffAmount.subtract(batchAmount);
        return diffAmount;
    }

    /**
     * @Description 根据差异数据赋值借贷项数据
     * @param loanEntry 借贷项数据
     * @param item 行项目数据
     * @param isUpdate 是否更新发票场景
     * @Author xinpu
     * @Date 2024-03-13 8:40
     */
    public static void setLoanEntryByProcItemId(DiffFormLoan loanEntry, DiffFormSpreadProc item, boolean isUpdate) {
        // 对账批次号，销售组织，事业部，客户编码在转换后统一赋值
        // 业务单号
        loanEntry.setBusinessId(item.getBusinessId());
        // 差异数据行项目ID
        loanEntry.setProcId(item.getId());
        // 分组号
        loanEntry.setGroupNo(item.getGroupNo());
        // 分销渠道
        loanEntry.setVtweg(item.getVtweg());
        // 分销渠道名称
        loanEntry.setVtwegTxt(item.getVtwegTxt());
        // 信贷控制范围-事业部（产线）
        loanEntry.setKkber(item.getKkber());
        // 信贷控制范围名称
        loanEntry.setKkberTxt(item.getKkberTxt());
        // 生产线-产品组
        loanEntry.setProdLine(item.getProdLine());
        // 生产线名称
        loanEntry.setProdLineTxt(item.getProdLineTxt());
        // 销售订单
        loanEntry.setSalesOrder(item.getSalesOrder());
        // 销售订单行项目号
        loanEntry.setSalesOrderItem(item.getSalesOrderItem());
        // 系统发票号
        loanEntry.setSysInvoice(item.getSysInvoice());
        // 系统行项目号
        loanEntry.setInvoiceItem(item.getInvoiceItem());
        // 发票金额=折前含税金额
        loanEntry.setInvoiceAmount(item.getPriceBefDisc());
        // SAP扣点
        loanEntry.setDeductPoint(item.getDeductPoint());
        // 折扣金额
        loanEntry.setDiscountAmount(item.getDiscountAmount());
        // 订单原因
        loanEntry.setOrderReason(item.getOrderReason());
        // 订单原因描述
        loanEntry.setOrderReasonTxt(item.getOrderReasonTxt());
        // 对账差异金额
        loanEntry.setDiffAmount(item.getDiffAmount());
        // 销售单位
        loanEntry.setSalesUnit(item.getSalesUnit());
        // 物料
        loanEntry.setMrtl(item.getMrtl());
        // 物料描述
        loanEntry.setMrtlTxt(item.getMrtlTxt());
        // 币种
        loanEntry.setCurrency(item.getCurrency());
        // 送达方
        loanEntry.setSendTo(item.getSendTo());
        // 厂商编码
        loanEntry.setCsCode(item.getCscode());
        // 厂商编码描述
        loanEntry.setCsText(item.getCstext());
        // 装运类型
        loanEntry.setShipType(item.getShipType());
        // 装运条件
        loanEntry.setShipCond(item.getShipCond());
        // 价格组(客户)
        loanEntry.setPriceGrp(item.getPriceGrp());
        // 工厂
        loanEntry.setPlant(item.getPlant());
        // 装运点/接收点
        loanEntry.setShipPoint(item.getShipPoint());
        // 国际贸易条款 (部分1)
        loanEntry.setIncoterms1(item.getIncoterms1());
        // 折后含税金额-取SAP返回的系统发票折后含税金额
        // 厂编类型
        if (SpreadConstant.SAP_STR_TRUE.equals(item.getMydd())) {
            loanEntry.setCsType(SpreadConstant.CS_TYPE_02);
        } else {
            loanEntry.setCsType(SpreadConstant.CS_TYPE_01);
        }
        if (isUpdate) {
            // 更新发票场景，赋值发票号、行项目号
            loanEntry.setSysInvoice(item.getUpdateSysInvoice());
            loanEntry.setInvoiceItem(item.getUpdateInvoiceItem());
        }
    }

    /**
     * @Description 差异金额转折前含税
     * @param balanceAmountType 对账金额类型
     * @param diffAmount 差异金额
     * @param item 行项目数据
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2024-03-13 8:40
     */
    public static BigDecimal convertBatchBefAmount(String balanceAmountType, BigDecimal diffAmount, DiffFormSpreadBatch item) {
        // 注意：折扣金额（含税），税率和扣点都取绝对值
        if (AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD.equals(balanceAmountType)) {
            // 对账金额类型：折前含税时，直接返回
            return diffAmount;
        }
        // 税率：除以100
        BigDecimal tax = convertTaxAndDiscount(NumberUtil.nullToZero(item.getTax()).abs());
        if (AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET.equals(balanceAmountType)) {
            // 对账金额类型：折前未税，直接转折前含税，不需考虑折扣金额，公式：折前未税*（1+税率）。
            return diffAmount.multiply(tax.add(BigDecimal.ONE)).setScale(2, RoundingMode.HALF_UP);
        }
        // 折扣率：除以100
        BigDecimal deductPoint = convertTaxAndDiscount(NumberUtil.nullToZero(item.getDeductPoint()).abs());
        // 折后转折前时，先处理折扣金额：贷项（负数）时，折后含税-abs(折扣金额);借项（正数）时，折后含税+abs(折扣金额)
        BigDecimal discountAmount = NumberUtil.nullToZero(item.getDiscountAmount()).abs();
        if (AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD.equals(balanceAmountType)) {
            // 对账金额类型：折后含税
            // 先处理折扣金额：折后转折前时，先处理折扣金额：贷项（负数）时，折后含税-abs(折扣金额);借项（正数）时，折后含税+abs(折扣金额)
            if (diffAmount.signum() > 0) {
                diffAmount = diffAmount.add(discountAmount);
            } else if (diffAmount.signum() < 0) {
                diffAmount = diffAmount.subtract(discountAmount);
            }
            // 再用公式：处理后的折后含税/(1-扣点）。
            return calculateAmountDivision(diffAmount, BigDecimal.ONE.subtract(deductPoint));
        }
        if (AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET.equals(balanceAmountType)) {
            // 对账金额类型：折后未税，
            // 由于折扣金额为：含税金额，所以需要先转：折后含税：折后未税*（1+税率）
            diffAmount = diffAmount.multiply(tax.add(BigDecimal.ONE));
            // 再处理折扣金额：贷项（负数）时，折后含税-abs(折扣金额);借项（正数）时，折后含税+abs(折扣金额)，
            if (diffAmount.signum() > 0) {
                diffAmount = diffAmount.add(discountAmount);
            } else if (diffAmount.signum() < 0) {
                diffAmount = diffAmount.subtract(discountAmount);
            }
            // 再用公式：处理后的折后含税金额/(1-扣点）。
            return calculateAmountDivision(diffAmount, BigDecimal.ONE.subtract(deductPoint));
        }
        return diffAmount;
    }

    /**
     * @Description 差异金额转折前含税
     * @param balanceAmountType 对账金额类型
     * @param diffAmount 差异金额
     * @param item 行项目数据
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2024-03-13 8:40
     */
    public static BigDecimal convertProcBefAmount(String balanceAmountType, BigDecimal diffAmount, DiffFormSpreadProc item) {
        // 注意：折扣金额（含税），税率和扣点都取绝对值
        if (AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD.equals(balanceAmountType)) {
            // 对账金额类型：折前含税时，直接返回
            return diffAmount;
        }
        // 税率：除以100
        BigDecimal tax = convertTaxAndDiscount(NumberUtil.nullToZero(item.getTax()).abs());
        if (AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET.equals(balanceAmountType)) {
            // 对账金额类型：折前未税，直接转折前含税，不需考虑折扣金额，公式：折前未税*（1+税率）。
            return diffAmount.multiply(tax.add(BigDecimal.ONE)).setScale(2, RoundingMode.HALF_UP);
        }
        // 折扣率：除以100
        BigDecimal deductPoint = convertTaxAndDiscount(NumberUtil.nullToZero(item.getDeductPoint()).abs());
        // 折后转折前时，先处理折扣金额：贷项（负数）时，折后含税-abs(折扣金额);借项（正数）时，折后含税+abs(折扣金额)
        BigDecimal discountAmount = NumberUtil.mul(item.getDiscountAmount(), item.getConvertFactor()).abs();
        if (AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD.equals(balanceAmountType)) {
            // 对账金额类型：折后含税
            // 先处理折扣金额：折后转折前时，先处理折扣金额：贷项（负数）时，折后含税-abs(折扣金额);借项（正数）时，折后含税+abs(折扣金额)
            if (diffAmount.signum() > 0) {
                diffAmount = diffAmount.add(discountAmount);
            } else if (diffAmount.signum() < 0) {
                diffAmount = diffAmount.subtract(discountAmount);
            }
            // 再用公式：处理后的折后含税/(1-扣点）。
            return calculateAmountDivision(diffAmount, BigDecimal.ONE.subtract(deductPoint));
        }
        if (AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET.equals(balanceAmountType)) {
            // 对账金额类型：折后未税，
            // 由于折扣金额为：含税金额，所以需要先转：折后含税：折后未税*（1+税率）
            diffAmount = diffAmount.multiply(tax.add(BigDecimal.ONE));
            // 再处理折扣金额：贷项（负数）时，折后含税-abs(折扣金额);借项（正数）时，折后含税+abs(折扣金额)，
            if (diffAmount.signum() > 0) {
                diffAmount = diffAmount.add(discountAmount);
            } else if (diffAmount.signum() < 0) {
                diffAmount = diffAmount.subtract(discountAmount);
            }
            // 再用公式：处理后的折后含税金额/(1-扣点）。
            return calculateAmountDivision(diffAmount, BigDecimal.ONE.subtract(deductPoint));
        }
        return diffAmount;
    }

    /**
     * @Description 差异数据折前含税转折后含税
     * @param item 行项目数据
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2024-03-13 8:40
     */
    public static BigDecimal convertBatchAftAmount(BigDecimal priceBefDisc, DiffFormSpreadBatch item) {
        // 根据行的税率和折扣率转换差异金额为折前含税金额，转换前需要先处理折扣金额
        // 折扣率：除以100，取绝对值
        BigDecimal deductPoint = convertTaxAndDiscount(NumberUtil.nullToZero(item.getDeductPoint()).abs());
        // 折扣金额（含税），取绝对值
        BigDecimal discountAmount = NumberUtil.nullToZero(item.getDiscountAmount()).abs();
        // 先处理折扣率：折前含税*（1-折扣率）
        priceBefDisc = priceBefDisc.multiply(BigDecimal.ONE.subtract(deductPoint));
        // 再处理折扣金额：折前转折后时，先处理折扣金额：贷项（负数）时，折后含税+abs(折扣金额);借项（正数）时，折后含税-abs(折扣金额)
        int signum = priceBefDisc.signum();
        if (signum > 0) {
            priceBefDisc = priceBefDisc.subtract(discountAmount);
        } else if (signum < 0) {
            priceBefDisc = priceBefDisc.add(discountAmount);
        }
        return priceBefDisc.setScale(BatchConstant.AMOUNT_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * @Description 折后含税金额转折前含税金额
     * @param sapData 对账数据
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2024-03-13 8:40
     */
    public static BigDecimal convertBefAmount(AcrcFormSapData sapData) {
        // 折扣率：除以100，取绝对值
        BigDecimal deductPoint = convertTaxAndDiscount(NumberUtil.nullToZero(sapData.getSapDeductPoint()).abs());
        // 折扣金额（含税），取绝对值
        BigDecimal discountAmount = NumberUtil.nullToZero(sapData.getKbetr()).abs();
        // 先处理折扣金额：折后转折前时，先处理折扣金额：贷项（负数）时，折后含税-abs(折扣金额);借项（正数）时，折后含税+abs(折扣金额)
        BigDecimal priceAftDisc = NumberUtil.nullToZero(sapData.getPriceAftDisc());
        if (priceAftDisc.signum() > 0) {
            priceAftDisc = priceAftDisc.add(discountAmount);
        } else if (priceAftDisc.signum() < 0) {
            priceAftDisc = priceAftDisc.subtract(discountAmount);
        }
        // 再用公式：折后含税/(1-扣点）。
        return calculateAmountDivision(priceAftDisc, BigDecimal.ONE.subtract(deductPoint));
    }

    /**
     * @Description 处理同一分组号的卖场和SAP数据
     * @param output 输出数据
     * @param acrcFormBatchHead 对账批次表头
     * @param processData 待处理分组内数据
     * @param mrtlMapList 物料映射表中的物料清单
     * @param beMustRppi 是否必须关联价策
     * @param cfgSpreadTails 价策配置表数据
     * @param referDataMap 调整单系统发票对应的原始对账数据，key=提单号&提单行项目编码
     */
    private static void handleMarketAndSapData(List<DiffFormSpreadProc> output,
                                               AcrcFormBatchHead acrcFormBatchHead,
                                               Map<Integer, List<DiffFormSpreadBatch>> processData,
                                               List<String> mrtlMapList,
                                               boolean beMustRppi,
                                               List<CfgSpreadTail> cfgSpreadTails,
                                               Map<String, AcrcFormSapData> referDataMap) {
        List<DiffFormSpreadBatch> sapData = processData.get(BatchConstant.DATA_TYPE_SAP);
        BigDecimal decimal100 = new BigDecimal("100");
        // 按分组号判断是否尾差
        boolean isTail;
        // 对账金额类型编码
        final String balanceAmountTypeCode = acrcFormBatchHead.getBalanceCompareAmountType();
        // 销售组织是否为家乐氏
        final boolean isYjso = SpreadConstant.VKORG_YJSO.equals(acrcFormBatchHead.getSalesOrg());
        // 是否前置流程
        final boolean beAdvance = BatchConstant.ADVANCE_PROCESS == acrcFormBatchHead.getPreInvoice();
        // 是否显示发票折扣
        // 价差流程默认只带出“xxx-发票折扣不显示”（前置+非前置）
        String defaultOrderType = SpreadConstant.ORDER_TYPE_013;
        String defaultOrderTypeTxt = SpreadConstant.ORDER_TYPE_013_TXT;

        // 按物料编码分类汇总我司数据
        Map<String, List<DiffFormSpreadBatch>> batchDataGroupByMrtl = sapData.stream().collect(Collectors.groupingBy(DiffFormSpreadBatch::getMrtl));
        // 合计卖场数据金额
        BigDecimal sumMarketAmount = calculateSumAmount(processData.get(BatchConstant.DATA_TYPE_MARKET), balanceAmountTypeCode);
        // 合计我方销售数量，改为合计我方对账数量
        BigDecimal sumSapBatchAmt = sapData.stream().map(item -> NumberUtil.nullToZero(item.getBatchAmt())).reduce(BigDecimal.ZERO, BigDecimal::add);

        // 客户单价：按分组号维度汇总后，客户总价/我司数量
        BigDecimal storePrice = calculateAmountDivision(sumMarketAmount, sumSapBatchAmt);
        // 是否计算单价
        boolean beCountUnitPrice = isCountUnitPrice(acrcFormBatchHead.getBalanceAccountRule(), sapData, mrtlMapList);
        BigDecimal tempSumStoreAmount = BigDecimal.ZERO;
        // 取分组下的物料下的物料清单
        Set<String> mrtlSet = batchDataGroupByMrtl.keySet();
        int mrtlSize = mrtlSet.size();
        int handleSize = 1;
        for (String mrtl : mrtlSet) {
            List<DiffFormSpreadBatch> items = batchDataGroupByMrtl.get(mrtl);
            // 取首行
            DiffFormSpreadBatch firstItem = items.getFirst();
            // 是否计算我司单价
            BigDecimal storeAmount;// 同分组同物料客户结算金额
            BigDecimal unitPrice = null;// 我司单价-对账
            BigDecimal unitBprice = null;// 我司单价-箱
            BigDecimal packUnitPrice = null;//我司单价-外包装单位
            BigDecimal diffPrice = null;// 单价差-对账
            BigDecimal diffBprice = null;// 单价差-箱
            BigDecimal diffPackUnitPrice = null;//单价差-外包装单位
            BigDecimal persentDp = null;// 单价差占比（%）
            // 合计物料维度我方对账金额
            BigDecimal mrtlTotalAmount = calculateSumAmount(items, balanceAmountTypeCode);
            // 同一分组，同一物料的销售数量合计
            BigDecimal sumSapBatchMrtlSalesAmt = items.stream().map(item -> NumberUtil.nullToZero(item.getSalesAmt())).reduce(BigDecimal.ZERO, BigDecimal::add);
            // 同一分组，同一物料的对账数量合计
            BigDecimal sumSapBatchMrtlAmt = items.stream().map(item -> NumberUtil.nullToZero(item.getBatchAmt())).reduce(BigDecimal.ZERO, BigDecimal::add);
            // 同一分组，同一物料的箱数量合计
            BigDecimal sumSapBatchMrtlBoxAmt = items.stream().map(item -> NumberUtil.nullToZero(item.getBoxNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
            // 同一分组，同一物料的外包装单位数量合计
            BigDecimal sumSapBatchMrtlPackAmt = items.stream().map(item -> NumberUtil.nullToZero(item.getPackUnitNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
            // 客户结算金额 = 客户单价*分组下同物料的：我司数量汇总
            if (mrtlSize == 1 || (handleSize != 1 && handleSize == mrtlSize)) {
                // 只有一个物料时或最后一行，用减法
                storeAmount = sumMarketAmount.subtract(tempSumStoreAmount);
            } else {
                storeAmount = storePrice.multiply(sumSapBatchMrtlAmt).setScale(2, RoundingMode.HALF_UP);
                tempSumStoreAmount = tempSumStoreAmount.add(storeAmount);
                handleSize++;
            }
            // 客户单价-箱 = 客户结算金额/同物料合计箱数
            BigDecimal storeBprice = calculateAmountDivision(storeAmount, sumSapBatchMrtlBoxAmt);
            // 客户单价-外包装单位 = 客户结算金额/同物料合计外包装单位数量
            BigDecimal storePackUnitPrice = calculateAmountDivision(storeAmount, sumSapBatchMrtlPackAmt);

            if (beCountUnitPrice) {
                // 我司单价：按分组号+物料维度汇总后，我司总价（折前含税）/我司数量（按物料行显示）
                unitPrice = calculateAmountDivision(mrtlTotalAmount, sumSapBatchMrtlAmt);
                // 我司单价-箱
                unitBprice = calculateAmountDivision(mrtlTotalAmount, sumSapBatchMrtlBoxAmt);
                //我司单价-外包装单位
                packUnitPrice = calculateAmountDivision(mrtlTotalAmount, sumSapBatchMrtlPackAmt);

                // 单价差都转折前含税
                // 单价差-对账
                diffPrice = storePrice.subtract(unitPrice);
                diffPrice = convertBatchBefAmount(balanceAmountTypeCode, diffPrice, firstItem);
                // 单价差-箱
                diffBprice = storeBprice.subtract(unitBprice);
                diffBprice = convertBatchBefAmount(balanceAmountTypeCode, diffBprice, firstItem);

                //单价差-外包装单位
                diffPackUnitPrice = storePackUnitPrice.subtract(packUnitPrice);
                diffPackUnitPrice = convertBatchBefAmount(balanceAmountTypeCode, diffPackUnitPrice, firstItem);

                // 单价差占比（%）计算时，我司单价需要转折前
                BigDecimal unitBefPrice = convertBatchBefAmount(balanceAmountTypeCode, unitPrice, firstItem);
                persentDp = calculateAmountDivision(diffPrice, unitBefPrice).multiply(decimal100);
            }

            // 计算差异金额 = 物料维度客户结算金额-合计物料维度我方对账金额
            BigDecimal diffAmount = NumberUtil.nullToZero(storeAmount).subtract(mrtlTotalAmount);
            // 按分组号判断是否尾差
            // 判断尾差的金额，按折前含税金额差
            isTail = handleTail(cfgSpreadTails, sapData, convertBatchBefAmount(balanceAmountTypeCode, diffAmount, firstItem));
            // 处理我司数据
            // 对list进行排序，按行项目的折前含税金额排序：因为参考创建借贷项时，也是折前含税金额
            items.sort(Comparator.comparing(DiffFormSpreadBatch::getPriceBefDisc));
            for (DiffFormSpreadBatch sapDate : items) {
                // 转差异数据时，不校验发票类型必须在可开票类型中，在转借贷项数据时再校验：isInvoiceTypeValid(diffAmount, sapDate.getInvoiceType(), salesOrg)
                DiffFormSpreadProc procEntry = createProcEntry(sapDate, balanceAmountTypeCode, isTail);
                // 赋值相关数量和金额
                // 销售数量
                procEntry.setSalesAmt(sumSapBatchMrtlSalesAmt);
                // 对账数量
                procEntry.setNum(sumSapBatchMrtlAmt);
                // 客户结算金额
                procEntry.setStoreAmount(storeAmount);
                // 金额差
                procEntry.setDiffAmount(diffAmount);
                // 金额差-折前含税，金额差-折后含税，取首行的：税率，折扣率和折扣金额
                procEntry.setDiffBefAmount(convertBatchBefAmount(balanceAmountTypeCode, diffAmount, firstItem));
                procEntry.setDiffAftAmount(convertBatchAftAmount(procEntry.getDiffBefAmount(), firstItem));
                // 我司总价=对账金额的我司对账金额
                procEntry.setTotalPrice(mrtlTotalAmount);
                // 客户单价
                procEntry.setStoreUnitPrice(storePrice);
                procEntry.setStoreUnitBprice(storeBprice);
                // 单价差-对账
                procEntry.setDiffUnitPrice(diffPrice);
                procEntry.setDiffUnitBprice(diffBprice);
                // 单价差占比（%）
                procEntry.setPersentDup(persentDp);
                // 处理我司单价
                handleProcUnitPrice(sapDate, beCountUnitPrice, procEntry, unitPrice);
                procEntry.setUnitBprice(unitBprice);

                //我司单价(外包装单位)
                procEntry.setPackUnitPrice(packUnitPrice);
                //卖场单价(外包装单位)
                procEntry.setMktPackUnitPrice(storePackUnitPrice);
                //单价差(外包装单位)
                procEntry.setDiffPackUnitPrice(diffPackUnitPrice);

                // 前置流程，默认赋值差异承担方和订单原因
                if (beAdvance) {
                    handleAdvanceDefaultValue(procEntry, defaultOrderType, defaultOrderTypeTxt);
                    // 是否必须关联价策标识：0-不关联，1-必须关联
                    // 非家乐氏，并且此行所在分组的“我司对账数量”合计为小于等于0，此行的金额差为负数
                    if (beMustRppi && (!isYjso && sumSapBatchAmt.signum() > 0 && diffAmount.signum() < 0)) {
                        handleRppiFlag(procEntry);
                    }
                }
                // 根据是否调整单，赋值：修正系统发票号和修正发票行项目号
                procEntry.setDataTypeFlag(sapDate.getDataTypeFlag());
                if (AcrcConstant.DATA_TYPE_FLAG_TZ.equals(sapDate.getDataTypeFlag())
                        || AcrcConstant.DATA_TYPE_FLAG_OD.equals(sapDate.getDataTypeFlag())) {
                    AcrcFormSapData referSapData = referDataMap.get(String.join(AcrcConstant.STR_CONNECTOR, sapDate.getBolNo(), sapDate.getBolNoItem()));
                    if (referSapData == null) {
                        procEntry.setErrorMsg("未查询到调整单的原始对账数据");
                    } else {
                        procEntry.setUpdateSysInvoice(referSapData.getSysInvoice());
                        procEntry.setUpdateInvoiceItem(referSapData.getInvoiceItem());
                    }
                }
                output.add(procEntry);
            }
        }
    }

    /**
     * @Description 处理同一分组号的卖场和SAP数据
     * @param output 输出数据
     * @param acrcFormBatchHead 对账批次表头
     * @param processData 待处理分组内数据
     * @param mrtlMapList 物料映射表中的物料清单
     * @param beMustRppi 是否必须关联价策
     * @param cfgSpreadTails 价策配置表数据
     * @param referDataMap 调整单系统发票对应的原始对账数据，key=提单号&提单行项目编码
     * @param salesOrderItemMap 订单行项目数据
     */
    private static void handleMarketAndSapDataV2(List<DiffFormSpreadProc> output,
                                               AcrcFormBatchHead acrcFormBatchHead,
                                               Map<Integer, List<DiffFormSpreadBatch>> processData,
                                               List<String> mrtlMapList, 
                                               boolean beMustRppi,
                                               List<CfgSpreadTail> cfgSpreadTails,
                                               Map<String, AcrcFormSapData> referDataMap, 
                                               Map<String, MdmSapSoItem> salesOrderItemMap) {
        if (salesOrderItemMap == null) {
            salesOrderItemMap = new HashMap<>();
        }
        List<DiffFormSpreadBatch> sapData = processData.get(BatchConstant.DATA_TYPE_SAP);
        BigDecimal decimal100 = new BigDecimal("100");
        // 按分组号判断是否尾差
        boolean isTail;
        // 对账金额类型编码
        final String balanceAmountTypeCode = acrcFormBatchHead.getBalanceCompareAmountType();
        // 销售组织是否为家乐氏
        final boolean isYjso = SpreadConstant.VKORG_YJSO.equals(acrcFormBatchHead.getSalesOrg());
        // 是否前置流程
        final boolean beAdvance = BatchConstant.ADVANCE_PROCESS == acrcFormBatchHead.getPreInvoice();
        // 是否显示发票折扣
        // 价差流程默认只带出“xxx-发票折扣不显示”（前置+非前置）
        String defaultOrderType = SpreadConstant.ORDER_TYPE_013;
        String defaultOrderTypeTxt = SpreadConstant.ORDER_TYPE_013_TXT;

        // 按物料编码分类汇总我司数据
        Map<String, List<DiffFormSpreadBatch>> batchDataGroupByMrtl = sapData.stream().collect(Collectors.groupingBy(DiffFormSpreadBatch::getMrtl));
        // 合计卖场数据金额
        BigDecimal sumMarketAmount = calculateSumAmount(processData.get(BatchConstant.DATA_TYPE_MARKET), balanceAmountTypeCode);
        // 合计我方销售数量，改为合计我方对账数量
        BigDecimal sumSapBatchAmt = sapData.stream().map(item -> NumberUtil.nullToZero(item.getBatchAmt())).reduce(BigDecimal.ZERO, BigDecimal::add);

        // 客户单价-对账单位：按分组号维度汇总后，客户总价/我司数量
        BigDecimal storePrice = calculateAmountDivision(sumMarketAmount, sumSapBatchAmt);
        // 是否计算单价
        boolean beCountUnitPrice = isCountUnitPrice(acrcFormBatchHead.getBalanceAccountRule(), sapData, mrtlMapList);
        BigDecimal tempSumStoreAmount = BigDecimal.ZERO;
        // 取分组下的物料下的物料清单
        Set<String> mrtlSet = batchDataGroupByMrtl.keySet();
        int mrtlSize = mrtlSet.size();
        int handleSize = 1;
        for (String mrtl : mrtlSet) {
            List<DiffFormSpreadBatch> items = batchDataGroupByMrtl.get(mrtl);
            // 取首行
            DiffFormSpreadBatch firstItem = items.getFirst();
            String businessId = firstItem.getBusinessId();
            BigDecimal deductPoint = convertTaxAndDiscount(NumberUtil.nullToZero(firstItem.getDeductPoint()).abs());
            BigDecimal discountAmt = NumberUtil.nullToZero(firstItem.getDiscountAmount());
            BigDecimal convertFactor = NumberUtil.nullToZero(firstItem.getConvertFactor());
            // 是否计算我司单价
            BigDecimal storeAmount;// 同分组同物料客户结算金额
            BigDecimal sapUnitPrice = null;// 我司单价-对账
            BigDecimal sapUnitPricePbd = null;// 我司单价-折前含税
            BigDecimal packUnitPrice = null;//我司单价-外包装单位
            BigDecimal packUnitPricePbd = null;//我司单价-外包装单位-折前含税
            BigDecimal diffPrice = null;// 单价差-对账
            BigDecimal diffPricePbd = null;
            BigDecimal diffPackUnitPrice = null;//单价差-外包装单位
            BigDecimal diffPackUnitPricePbd = null;//单价差-外包装单位-折前含税
            BigDecimal persentDp = null;// 单价差占比（%）
            // 合计物料维度我方对账金额
            BigDecimal mrtlSapTotalAmount = BigDecimal.ZERO;
            mrtlSapTotalAmount = switch (balanceAmountTypeCode) {
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD,
                     AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET ->
                        calculateSumAmount(items, balanceAmountTypeCode);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD ->
                        items.stream()
                                .map(SpreadUtil::getSpreadBatchSapPbdAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET ->
                        items.stream()
                                .map(SpreadUtil::getSpreadBatchSapPbdetAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                default -> BigDecimal.ZERO;
            };

            // 同一分组，同一物料的销售数量合计
            BigDecimal sumSapBatchMrtlSalesAmt = items.stream().map(item -> NumberUtil.nullToZero(item.getSalesAmt())).reduce(BigDecimal.ZERO, BigDecimal::add);
            // 同一分组，同一物料的对账数量合计
            BigDecimal sumSapBatchMrtlAmt = items.stream().map(item -> NumberUtil.nullToZero(item.getBatchAmt())).reduce(BigDecimal.ZERO, BigDecimal::add);
            // 合计物料维度我方对账金额-折前含税
            BigDecimal mrtlSapTotalAmountPbd = items.stream().map(SpreadUtil::getSpreadBatchSapPbdAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            // 合计物料维度我方对账金额-折后含税
            BigDecimal mrtlSapTotalAmountPad = calculateSumAmount(items, AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD);
            // 同一分组，同一物料的外包装单位数量合计
            BigDecimal sumSapBatchMrtlPackAmt = items.stream().map(item -> NumberUtil.nullToZero(item.getPackUnitNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
            // 客户结算金额 = 客户单价*分组下同物料的：我司数量汇总
            if (mrtlSize == 1 || (handleSize != 1 && handleSize == mrtlSize)) {
                // 只有一个物料时或最后一行，用减法
                storeAmount = sumMarketAmount.subtract(tempSumStoreAmount);
            } else {
                storeAmount = storePrice.multiply(sumSapBatchMrtlAmt).setScale(2, RoundingMode.HALF_UP);
                tempSumStoreAmount = tempSumStoreAmount.add(storeAmount);
                handleSize++;
            }

            // 同分组同物料客户结算金额-折前含税
            BigDecimal storeAmountPbd = getStoreAmountPbd(storeAmount, sumSapBatchMrtlAmt, firstItem, balanceAmountTypeCode);
            BigDecimal storeAmountPad = getStoreAmountPad(storeAmount, sumSapBatchMrtlAmt, firstItem, balanceAmountTypeCode);
            // 客户单价-折前含税：按分组号维度汇总后，客户总价/我司数量
            BigDecimal storePricePbd = calculateAmountDivision(storeAmountPbd, sumSapBatchMrtlAmt);

            // 客户单价-外包装单位 = 客户结算金额/同物料合计外包装单位数量
            BigDecimal storePackUnitPrice = calculateAmountDivision(storeAmount, sumSapBatchMrtlPackAmt);
            // 客户单价折前含税-外包装单位
            BigDecimal storePackUnitPricePbd = calculateAmountDivision(storeAmountPbd, sumSapBatchMrtlPackAmt);

            if (beCountUnitPrice) {
                // 我司单价：按分组号+物料维度汇总后，我司总价（折前含税）/我司数量（按物料行显示）
                sapUnitPrice = calculateAmountDivision(mrtlSapTotalAmount, sumSapBatchMrtlAmt);
                // 我司单价-折前含税
                sapUnitPricePbd = calculateAmountDivision(mrtlSapTotalAmountPbd, sumSapBatchMrtlAmt);
                //我司单价-外包装单位
                packUnitPrice = calculateAmountDivision(mrtlSapTotalAmount, sumSapBatchMrtlPackAmt);
                //我司单价-外包装单位-折前含税
                packUnitPricePbd = calculateAmountDivision(mrtlSapTotalAmountPbd, sumSapBatchMrtlPackAmt);

                // 单价差都转折前含税
                // 单价差-对账
                diffPrice = storePrice.subtract(sapUnitPrice);

                //单价差-折前含税
                diffPricePbd = storePricePbd.subtract(sapUnitPricePbd);

                //单价差-外包装单位
                diffPackUnitPrice = storePackUnitPrice.subtract(packUnitPrice);
                diffPackUnitPricePbd = storePackUnitPricePbd.subtract(packUnitPricePbd);

                // 单价差占比（%）计算时，我司单价需要转折前
                persentDp = calculateAmountDivision(diffPricePbd, sapUnitPricePbd).multiply(decimal100);
            }

            // 计算差异金额 = 物料维度客户结算金额-合计物料维度我方对账金额
            BigDecimal diffAmount = NumberUtil.nullToZero(storeAmount).subtract(mrtlSapTotalAmount);
            log.info("价差单据号 {} 物料 {} 差异金额-对账：{},客户{}，我司{}", businessId, mrtl, diffAmount, storeAmount, mrtlSapTotalAmount);
            BigDecimal diffAmountPbd = NumberUtil.nullToZero(storeAmountPbd).subtract(mrtlSapTotalAmountPbd);
            log.info("价差单据号 {} 物料 {} 差异金额-折前含税：{},客户{}，我司{}", businessId, mrtl, diffAmountPbd, storeAmountPbd, mrtlSapTotalAmountPbd);
            BigDecimal diffAmountPad = NumberUtil.nullToZero(storeAmountPad).subtract(mrtlSapTotalAmountPad);
            log.info("价差单据号 {} 物料 {} 差异金额-折后含税：{},客户{}，我司{}", businessId, mrtl, diffAmountPad, storeAmountPad, mrtlSapTotalAmountPad);

            //借贷项金额（折前含税）=（金额差（折后含税）-折扣金额）/（1-折扣率）,若折扣金额的单位与销售单位不一致，需将折扣金额转换成与销售单位一致的金额
            BigDecimal loanAmtPbd = BigDecimal.ZERO;
            loanAmtPbd = calculateAmountDivision(diffAmountPad.subtract(NumberUtil.mul(discountAmt, convertFactor)), BigDecimal.ONE.subtract(deductPoint));

            // 按分组号判断是否尾差
            // 判断尾差的金额，按折前含税金额差
            isTail = handleTailV2(mrtl, firstItem.getBatchUnit(), cfgSpreadTails, sapData, diffPricePbd);
            // 处理我司数据
            // 对list进行排序，按行项目的折前含税金额排序：因为参考创建借贷项时，也是折前含税金额
            items.sort(Comparator.comparing(DiffFormSpreadBatch::getPriceBefDisc));
            // #7083  #7180 价差流程优化-价策 增加单价差(对账)， 计算公式：金额差(对账)/对账数量 20251230
            diffPrice = calculateAmountDivision(diffAmount, sumSapBatchMrtlAmt);
            for (DiffFormSpreadBatch sapDate : items) {
                // 转差异数据时，不校验发票类型必须在可开票类型中，在转借贷项数据时再校验：isInvoiceTypeValid(diffAmount, sapDate.getInvoiceType(), salesOrg)
                DiffFormSpreadProc procEntry = createProcEntry(sapDate, balanceAmountTypeCode, isTail);
                // 赋值相关数量和金额
                // 销售数量
                procEntry.setSalesAmt(sumSapBatchMrtlSalesAmt);
                // 对账数量
                procEntry.setNum(sumSapBatchMrtlAmt);
                // 客户结算金额
                procEntry.setStoreAmount(storeAmount);
                // 金额差
                procEntry.setDiffAmount(diffAmount);
                // 金额差-折前含税，金额差-折后含税，取首行的：税率，折扣率和折扣金额
                procEntry.setDiffBefAmount(diffAmountPbd);
                procEntry.setDiffAftAmount(diffAmountPad);
                // 我司总价=对账金额的我司对账金额
                procEntry.setTotalPrice(mrtlSapTotalAmount);
                // 客户单价
                procEntry.setStoreUnitPrice(storePrice);
                procEntry.setStoreUnitBprice(null);
                // 单价差-对账
                procEntry.setDiffUnitPrice(diffPricePbd);
                procEntry.setDiffUnitBprice(null);
                // 单价差占比（%）
                procEntry.setPersentDup(persentDp);
                // 处理我司单价
                handleProcUnitPrice(sapDate, beCountUnitPrice, procEntry, sapUnitPrice);
                procEntry.setUnitBprice(null);

                //我司单价(外包装单位)
                procEntry.setPackUnitPrice(packUnitPrice);
                //卖场单价(外包装单位)
                procEntry.setMktPackUnitPrice(storePackUnitPrice);
                // 客户单价折前含税-外包装单位
                procEntry.setMktPackUnitPricePbd(storePackUnitPricePbd);
                //单价差(外包装单位)
                procEntry.setDiffPackUnitPrice(diffPackUnitPricePbd);

                // 借贷项金额（折前含税）
                procEntry.setLoanAmountPbd(loanAmtPbd);

                // 前置流程，默认赋值差异承担方和订单原因
                if (beAdvance) {
                    handleAdvanceDefaultValue(procEntry, defaultOrderType, defaultOrderTypeTxt);
                    // 是否必须关联价策标识：0-不关联，1-必须关联
                    // 非家乐氏，并且此行所在分组的“我司对账数量”合计为小于等于0，此行的金额差为负数
                    if (beMustRppi && (!isYjso && sumSapBatchAmt.signum() > 0 && diffAmount.signum() < 0)) {
                        handleRppiFlag(procEntry);
                    }
                }
                // 根据是否调整单，赋值：修正系统发票号和修正发票行项目号
                procEntry.setDataTypeFlag(sapDate.getDataTypeFlag());
                if (AcrcConstant.DATA_TYPE_FLAG_TZ.equals(sapDate.getDataTypeFlag())
                        || AcrcConstant.DATA_TYPE_FLAG_OD.equals(sapDate.getDataTypeFlag())) {
                    AcrcFormSapData referSapData = referDataMap.get(String.join(AcrcConstant.STR_CONNECTOR, sapDate.getBolNo(), sapDate.getBolNoItem()));
                    if (referSapData == null) {
                        procEntry.setErrorMsg("未查询到调整单的原始对账数据");
                    } else {
                        procEntry.setUpdateSysInvoice(referSapData.getSysInvoice());
                        procEntry.setUpdateInvoiceItem(referSapData.getInvoiceItem());
                    }
                }
                // #7083  #7180 价差流程优化-价策 增加销售订单创建日期 20251230
                // 订单创建日期，单价差(对账)
                MdmSapSoItem mdmSapSoItem = salesOrderItemMap.get(String.join(AcrcConstant.STR_CONNECTOR, sapDate.getSalesOrder(), sapDate.getSalesOrderItem()));
                if (mdmSapSoItem != null) {
                    procEntry.setSalesOrderDate(mdmSapSoItem.getErdat());
                    procEntry.setPmatnr(mdmSapSoItem.getMatnr());
                }
                // 单价差(对账)， 计算公式：金额差(对账)/对账数量
                procEntry.setDiffPrice(diffPrice);
                // 数量-外包装单位
                procEntry.setSumNumPackUnit(sumSapBatchMrtlPackAmt);
                output.add(procEntry);
            }
        }
    }

    public static BigDecimal getStoreAmountPbd(BigDecimal storeAmount, BigDecimal batchAmt, DiffFormSpreadBatch batchItem, String balanceAmountTypeCode) {
        BigDecimal result = BigDecimal.ZERO;
        BigDecimal acctConvertFactor = NumberUtil.nullToZero(batchItem.getAcctConvertFactor());
        BigDecimal discountAmount = NumberUtil.nullToZero(batchItem.getDiscountAmount());
        // 税率：除以100
        BigDecimal tax = convertTaxAndDiscount(NumberUtil.nullToZero(batchItem.getTax()).abs());
        // 折扣率：除以100
        BigDecimal deductPoint = convertTaxAndDiscount(NumberUtil.nullToZero(batchItem.getDeductPoint()).abs());

        //全部转折前含税
        if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET.equals(balanceAmountTypeCode)){
            // 折前未税金额
            // 先算客户结算金额（折前含税）=客户结算金额*（1+税率）
            result = NumberUtil.mul(storeAmount, BigDecimal.ONE.add(tax));
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD.equals(balanceAmountTypeCode)){
            // 折前含税金额
            result = storeAmount;
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET.equals(balanceAmountTypeCode)){
            // 折后未税金额
            // 先算客户结算金额（折后含税）=客户结算金额*（1+税率）
            BigDecimal pad = NumberUtil.mul(storeAmount, BigDecimal.ONE.add(tax));
            result = calculateAmountDivision(pad.subtract(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor)),
                    BigDecimal.ONE.subtract(deductPoint));
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD.equals(balanceAmountTypeCode)){
            // 折后含税金额:客户结算金额（折前含税）=【卖场结算金额-（折扣金额*销售数量）】÷（1-折扣率）
            result = calculateAmountDivision(storeAmount.subtract(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor)),
                    BigDecimal.ONE.subtract(deductPoint));

        }
        return result;
    }

    public static BigDecimal getStoreAmountPad(BigDecimal storeAmount, BigDecimal batchAmt, DiffFormSpreadBatch batchItem, String balanceAmountTypeCode) {
        BigDecimal result = BigDecimal.ZERO;
        String mrtl = batchItem.getMrtl();
        BigDecimal acctConvertFactor = NumberUtil.nullToZero(batchItem.getAcctConvertFactor());
        BigDecimal discountAmount = NumberUtil.nullToZero(batchItem.getDiscountAmount());
        // 税率：除以100
        BigDecimal tax = convertTaxAndDiscount(NumberUtil.nullToZero(batchItem.getTax()).abs());
        // 折扣率：除以100
        BigDecimal deductPoint = convertTaxAndDiscount(NumberUtil.nullToZero(batchItem.getDeductPoint()).abs());
        //全部转折前含税
        if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET.equals(balanceAmountTypeCode)){
            // 折前未税金额
            //客户结算金额（折前含税）=客户结算金额*（1+税率）
            BigDecimal pbd = NumberUtil.mul(storeAmount, BigDecimal.ONE.add(tax));
            result = NumberUtil.mul(pbd, BigDecimal.ONE.subtract(deductPoint)).add(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor));
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD.equals(balanceAmountTypeCode)){
            // 折前含税金额
            //客户结算金额（折后含税）=客户结算金额*（1-折扣率）+（折扣金额*销售数量）
            result = NumberUtil.mul(storeAmount, BigDecimal.ONE.subtract(deductPoint)).add(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor));
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET.equals(balanceAmountTypeCode)){
            // 折后未税金额
            //客户结算金额（折后含税）=客户结算金额*（1+税率）
            result = NumberUtil.mul(storeAmount, BigDecimal.ONE.add(tax));
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD.equals(balanceAmountTypeCode)){
            // 折后含税金额
            result = storeAmount;
        }
        return result;
    }

    public static BigDecimal getSapTotalAmountPbd(BigDecimal sapTotalAmount, BigDecimal batchAmt, DiffFormSpreadBatch batchItem, String balanceAmountTypeCode) {
        BigDecimal result = BigDecimal.ZERO;
        BigDecimal acctConvertFactor = NumberUtil.nullToZero(batchItem.getAcctConvertFactor());
        BigDecimal discountAmount = NumberUtil.nullToZero(batchItem.getDiscountAmount());
        // 税率：除以100
        BigDecimal tax = convertTaxAndDiscount(NumberUtil.nullToZero(batchItem.getTax()).abs());
        // 折扣率：除以100
        BigDecimal deductPoint = convertTaxAndDiscount(NumberUtil.nullToZero(batchItem.getDeductPoint()).abs());

        //全部转折前含税
        if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET.equals(balanceAmountTypeCode)){
            // 折前未税金额
            // 先算客户结算金额（折前含税）=客户结算金额*（1+税率）
            result = NumberUtil.mul(sapTotalAmount, BigDecimal.ONE.add(tax));
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD.equals(balanceAmountTypeCode)){
            // 折前含税金额
            result = sapTotalAmount;
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET.equals(balanceAmountTypeCode)){
            // 折后未税金额
            // 先算客户结算金额（折后含税）=客户结算金额*（1+税率）
            BigDecimal pad = NumberUtil.mul(sapTotalAmount, BigDecimal.ONE.add(tax));
            result = calculateAmountDivision(pad.subtract(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor)),
                    BigDecimal.ONE.subtract(deductPoint));
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD.equals(balanceAmountTypeCode)){
            // 折后含税金额:客户结算金额（折前含税）=【卖场结算金额-（折扣金额*销售数量）】÷（1-折扣率）
            result = calculateAmountDivision(sapTotalAmount.subtract(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor)),
                    BigDecimal.ONE.subtract(deductPoint));

        }
        return result;
    }

    public static BigDecimal getSapTotalAmountPad(BigDecimal sapTotalAmount, BigDecimal batchAmt, DiffFormSpreadBatch batchItem, String balanceAmountTypeCode) {
        BigDecimal result = BigDecimal.ZERO;
        BigDecimal acctConvertFactor = NumberUtil.nullToZero(batchItem.getAcctConvertFactor());
        BigDecimal discountAmount = NumberUtil.nullToZero(batchItem.getDiscountAmount());
        // 税率：除以100
        BigDecimal tax = convertTaxAndDiscount(NumberUtil.nullToZero(batchItem.getTax()).abs());
        // 折扣率：除以100
        BigDecimal deductPoint = convertTaxAndDiscount(NumberUtil.nullToZero(batchItem.getDeductPoint()).abs());
        //全部转折前含税
        if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET.equals(balanceAmountTypeCode)){
            // 折前未税金额
            //客户结算金额（折前含税）=客户结算金额*（1+税率）
            BigDecimal pbd = NumberUtil.mul(sapTotalAmount, BigDecimal.ONE.add(tax));
            result = NumberUtil.mul(pbd, BigDecimal.ONE.subtract(deductPoint)).add(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor));
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD.equals(balanceAmountTypeCode)){
            // 折前含税金额
            //客户结算金额（折后含税）=客户结算金额*（1-折扣率）+（折扣金额*销售数量）
            result = NumberUtil.mul(sapTotalAmount, BigDecimal.ONE.subtract(deductPoint)).add(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor));
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET.equals(balanceAmountTypeCode)){
            // 折后未税金额
            //客户结算金额（折后含税）=客户结算金额*（1+税率）
            result = NumberUtil.mul(sapTotalAmount, BigDecimal.ONE.add(tax));
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD.equals(balanceAmountTypeCode)){
            // 折后含税金额
            result = sapTotalAmount;
        }
        return result;
    }

    /**
     * @Description 前置流程，默认赋值差异承担方和订单原因
     * @param procEntry 差异数据
     * @param defaultOrderType 默认订单类型编码
     * @param defaultOrderTypeTxt 默认订单类型名称
     * @Author xinpu
     * @Date 2024-05-20 15:07
     */
    private static void handleAdvanceDefaultValue(DiffFormSpreadProc procEntry, String defaultOrderType, String defaultOrderTypeTxt) {
        procEntry.setBearer(SpreadConstant.BEARER_OUR);
        procEntry.setOrderReason(defaultOrderType);
        procEntry.setOrderReasonTxt(defaultOrderTypeTxt);
    }

    /**
     * @Description 处理我司单价
     * @param sapDate 我司对账数据
     * @param beCountUnitPrice 是否计算单价
     * @param procEntry 差异数据
     * @param unitPrice 计算的单价
     * @Author xinpu
     * @Date 2024-05-20 15:05
     */
    private static void handleProcUnitPrice(DiffFormSpreadBatch sapDate, boolean beCountUnitPrice, DiffFormSpreadProc procEntry, BigDecimal unitPrice) {
        // 我司单价
        if (beCountUnitPrice) {
            procEntry.setUnitPrice(unitPrice);
        } else {
            procEntry.setUnitPrice(sapDate.getUnitPrice());
        }
    }

    /**
     * @Description 处理尾差，尾差配置数据必须先按权重从大到小排序
     * @param cfgSpreadTails 尾差配置数据
     * @param sapData 我司数据
     * @param diffAmount 差异金额
     * @return boolean
     * @Author xinpu
     * @Date 2024-05-20 14:57
     */
    private static boolean handleTail(List<CfgSpreadTail> cfgSpreadTails, List<DiffFormSpreadBatch> sapData, BigDecimal diffAmount) {
    /*
    尾差逻辑
        1、精确到每一个group判断是否为尾差
        2、每个group应存合计数量，包括对账数量（默认显示），箱数（BOX数量）、最小包装数（MIN数量）、吨数（MT数量）（默认隐藏）
        3.1、根据事业部+客户组3+客户小类+物料中类+贸易类型，找到尾差配置规则单位，根据此单位找到对账平台对应的数量（简称“尾差数量”），
        并计算尾差单价差（金额差/尾差数量），比较尾差单价差与尾差配置规则中的金额，若尾差单价差小于等于配置金额，则为尾差，否则为非尾差。
     */
        boolean isTail = false;
        if (CollUtil.isNotEmpty(cfgSpreadTails)) {
            // 贸易类型：取我司数据首行的贸易类型
            String checkMydd = convertMydd(sapData);
            // 物料中类编码：取我司数据首行的物料中类编码
            String mrtlClassCode = sapData.getFirst().getMrtlClassCode();
            // 有配置时，获取配置的单位，和配置的金额
            String tailUnit = null;
            BigDecimal tailAmount = null;
            // 获取尾差配置，先精准匹配，再通用匹配
            // 精准匹配：先校验贸易订单，再校验物料中类，优先取精确值
            // 1、贸易订单和物料中类完全匹配
            for (CfgSpreadTail cfgSpreadTail : cfgSpreadTails) {
                // 判断：物料中类编码和贸易类型编码一致
                if (checkMydd.equals(cfgSpreadTail.getMydd()) && mrtlClassCode.equals(cfgSpreadTail.getMrtlClassCode())) {
                    tailUnit = cfgSpreadTail.getUnit();
                    tailAmount = NumberUtil.nullToZero(cfgSpreadTail.getAmount()).abs();
                    break;
                }
            }
            // 2、贸易订单完全匹配，物料中类通配
            if (StringUtils.isEmpty(tailUnit)) {
                for (CfgSpreadTail cfgSpreadTail : cfgSpreadTails) {
                    // 判断：物料中类编码和贸易类型编码一致
                    if (checkMydd.equals(cfgSpreadTail.getMydd()) && SpreadConstant.CFG_WILMAR.equals(cfgSpreadTail.getMrtlClassCode())) {
                        tailUnit = cfgSpreadTail.getUnit();
                        tailAmount = NumberUtil.nullToZero(cfgSpreadTail.getAmount()).abs();
                        break;
                    }
                }
            }

            // 3、贸易订单通配，物料中类完全匹配
            if (StringUtils.isEmpty(tailUnit)) {
                for (CfgSpreadTail cfgSpreadTail : cfgSpreadTails) {
                    // 判断：物料中类编码和贸易类型编码一致
                    if (SpreadConstant.CFG_WILMAR.equals(cfgSpreadTail.getMydd()) && mrtlClassCode.equals(cfgSpreadTail.getMrtlClassCode())) {
                        tailUnit = cfgSpreadTail.getUnit();
                        tailAmount = NumberUtil.nullToZero(cfgSpreadTail.getAmount()).abs();
                        break;
                    }
                }
            }

            // 4、通用匹配
            if (StringUtils.isEmpty(tailUnit)) {
                for (CfgSpreadTail cfgSpreadTail : cfgSpreadTails) {
                    // 判断：物料中类编码和贸易类型编码一致
                    if ((mrtlClassCode.equals(cfgSpreadTail.getMrtlClassCode()) || SpreadConstant.CFG_WILMAR.equals(cfgSpreadTail.getMrtlClassCode()))
                            && (checkMydd.equals(cfgSpreadTail.getMydd()) || SpreadConstant.CFG_WILMAR.equals(cfgSpreadTail.getMydd()))) {
                        tailUnit = cfgSpreadTail.getUnit();
                        tailAmount = NumberUtil.nullToZero(cfgSpreadTail.getAmount()).abs();
                        break;
                    }
                }
            }
            // 尾差单位转比较数据类型
            if (StringUtils.isNotEmpty(tailUnit) && ObjectUtil.isNotNull(tailAmount)) {
                String finalTailUnit = tailUnit;
                BigDecimal sumTailAmt = sapData.stream().map(item -> getSapTailAmt(item, finalTailUnit)).reduce(BigDecimal.ZERO, BigDecimal::add);
                if (sumTailAmt.compareTo(BigDecimal.ZERO) != 0) {
                    // 取尾差数量
                    BigDecimal checkTailAmount = diffAmount.divide(sumTailAmt, BatchConstant.AMOUNT_SCALE, RoundingMode.HALF_UP).abs();
                    isTail = checkTailAmount.compareTo(tailAmount) <= 0;
                }
            }
        }
        return isTail;
    }

    private static boolean handleTailV2(String mrtl, String batchUnit, List<CfgSpreadTail> cfgSpreadTails, List<DiffFormSpreadBatch> sapData, BigDecimal diffUnitPricePbd) {
    /*
    尾差逻辑
        1、精确到每一个group判断是否为尾差
        2、每个group应存合计数量，包括对账数量（默认显示），箱数（BOX数量）、最小包装数（MIN数量）、吨数（MT数量）（默认隐藏）
        3.1、根据事业部+客户组3+客户小类+物料中类+贸易类型，找到尾差配置规则单位，根据此单位找到对账平台对应的数量（简称“尾差数量”），
        并计算尾差单价差（金额差/尾差数量），比较尾差单价差与尾差配置规则中的金额，若尾差单价差小于等于配置金额，则为尾差，否则为非尾差。
     */
        boolean isTail = false;
        if (CollUtil.isNotEmpty(cfgSpreadTails)) {
            // 贸易类型：取我司数据首行的贸易类型
            String checkMydd = convertMydd(sapData);
            // 物料中类编码：取我司数据首行的物料中类编码
            String mrtlClassCode = sapData.getFirst().getMrtlClassCode();
            // 有配置时，获取配置的单位，和配置的金额
            String tailUnit = null;
            BigDecimal tailAmount = null;
            // 获取尾差配置，先精准匹配，再通用匹配
            // 精准匹配：先校验贸易订单，再校验物料中类，优先取精确值
            // 1、贸易订单和物料中类完全匹配
            for (CfgSpreadTail cfgSpreadTail : cfgSpreadTails) {
                // 判断：物料中类编码和贸易类型编码一致
                if (checkMydd.equals(cfgSpreadTail.getMydd()) && mrtlClassCode.equals(cfgSpreadTail.getMrtlClassCode())) {
                    tailUnit = cfgSpreadTail.getUnit();
                    tailAmount = NumberUtil.nullToZero(cfgSpreadTail.getAmount()).abs();
                    break;
                }
            }
            // 2、贸易订单完全匹配，物料中类通配
            if (StringUtils.isEmpty(tailUnit)) {
                for (CfgSpreadTail cfgSpreadTail : cfgSpreadTails) {
                    // 判断：物料中类编码和贸易类型编码一致
                    if (checkMydd.equals(cfgSpreadTail.getMydd()) && SpreadConstant.CFG_WILMAR.equals(cfgSpreadTail.getMrtlClassCode())) {
                        tailUnit = cfgSpreadTail.getUnit();
                        tailAmount = NumberUtil.nullToZero(cfgSpreadTail.getAmount()).abs();
                        break;
                    }
                }
            }

            // 3、贸易订单通配，物料中类完全匹配
            if (StringUtils.isEmpty(tailUnit)) {
                for (CfgSpreadTail cfgSpreadTail : cfgSpreadTails) {
                    // 判断：物料中类编码和贸易类型编码一致
                    if (SpreadConstant.CFG_WILMAR.equals(cfgSpreadTail.getMydd()) && mrtlClassCode.equals(cfgSpreadTail.getMrtlClassCode())) {
                        tailUnit = cfgSpreadTail.getUnit();
                        tailAmount = NumberUtil.nullToZero(cfgSpreadTail.getAmount()).abs();
                        break;
                    }
                }
            }

            // 4、通用匹配
            if (StringUtils.isEmpty(tailUnit)) {
                for (CfgSpreadTail cfgSpreadTail : cfgSpreadTails) {
                    // 判断：物料中类编码和贸易类型编码一致
                    if ((mrtlClassCode.equals(cfgSpreadTail.getMrtlClassCode()) || SpreadConstant.CFG_WILMAR.equals(cfgSpreadTail.getMrtlClassCode()))
                            && (checkMydd.equals(cfgSpreadTail.getMydd()) || SpreadConstant.CFG_WILMAR.equals(cfgSpreadTail.getMydd()))) {
                        tailUnit = cfgSpreadTail.getUnit();
                        tailAmount = NumberUtil.nullToZero(cfgSpreadTail.getAmount()).abs();
                        break;
                    }
                }
            }
            // 尾差单位转比较数据类型
            if (StringUtils.isNotEmpty(tailUnit) && ObjectUtil.isNotNull(tailAmount)) {
                BigDecimal convertFactor = NumberUtil.nullToZero(getTailConvertFactor(mrtl, batchUnit, tailUnit));
                log.info("尾差转换系数 {}-{}-{}", diffUnitPricePbd,convertFactor, tailAmount);
                isTail = NumberUtil.mul(diffUnitPricePbd, convertFactor).abs().compareTo(tailAmount)<=0;
            }
        }
        return isTail;
    }

    /**
     * @MethodName: getTailConvertFactor
     * @Description: 获取尾差转换系数
     * @Author: yangmingrui
     * @Date: 2025/7/30 12:54
     * @param: mrtl
     * @param: sourceUnit
     * @param: tailUnit
     * @return: java.math.BigDecimal
     */
    private static BigDecimal getTailConvertFactor(String mrtl, String sourceUnit, String tailUnit){
        RemoteSysCommonService sysCommonService = SpringUtils.getBean(RemoteSysCommonService.class);
        R<List<MdmSapMaterialHead>> result = sysCommonService.getMdmSapMaterialHeadByList(Arrays.asList(mrtl), SecurityConstants.INNER);
        if (HttpStatus.SUCCESS != result.getCode()) {
            return null;
        }
        List<MdmSapMaterialHead> mrtlList = result.getData();
        if(CollUtil.isEmpty(mrtlList)){
            return null;
        }
        MdmSapMaterialHead mrtlHead = mrtlList.getFirst();
        String packUnit = mrtlHead.getZwunit();
        String minUnit = mrtlHead.getZbunit();
        String targetUnit = "";
        if(AcrcConstant.COMPARE_UNIT_PACK.equals(tailUnit)){
            targetUnit = packUnit;
        }else if(AcrcConstant.COMPARE_UNIT_MIN.equals(tailUnit)){
            targetUnit = minUnit;
        }else if(AcrcConstant.COMPARE_UNIT_MT.equals(tailUnit)){
            targetUnit = AcrcConstant.COMPARE_UNIT_MT;
        }
        Map<String, List<MdmSapMaterialUnit>> matUnitMap = BatchFormUtils.getMatUnitMap(Arrays.asList(mrtl));
        List<MdmSapMaterialUnit> matUnitList = matUnitMap.get(mrtl);
        return BatchFormUtils.getPriceDiffConvertFactor(sourceUnit, targetUnit, matUnitList);
    }

    /**
     * @Description 转换贸易类型为厂编类型
     * @param sapData 对账数据
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-05-20 14:23
     */
    private static String convertMydd(List<DiffFormSpreadBatch> sapData) {
        String mydd = sapData.getFirst().getMydd();
        // 正常：01， 贸易02
        return SpreadConstant.CSTYPE_02.equalsIgnoreCase(mydd) ? SpreadConstant.CFG_TAIL_MYDD_02 : SpreadConstant.CFG_TAIL_MYDD_01;
    }

    /**
     * @Description 获取我司数据尾差配置单位的数量
     * @param sapData 我司对账数据
     * @param tailUnit 尾差单位
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2024-05-20 14:24
     */
    private static BigDecimal getSapTailAmt(DiffFormSpreadBatch sapData, String tailUnit) {
        return switch (tailUnit) {
            case AcrcConstant.COMPARE_UNIT_BOX ->
                // 箱数
                    NumberUtil.nullToZero(sapData.getBoxNum());
            case AcrcConstant.COMPARE_UNIT_MT ->
                // 吨数
                    NumberUtil.nullToZero(sapData.getTonAmt());
            case "MIN" ->
                // 最小单位
                    NumberUtil.nullToZero(sapData.getMinUnitNum());
            case AcrcConstant.COMPARE_UNIT_PACK ->
                // 外包装单位
                    NumberUtil.nullToZero(sapData.getPackUnitNum());
            default -> BigDecimal.ZERO;
        };
    }

    /**
     * @Description 处理关联价策标记：强制关联价策配置，我司承担, 且非尾差贷项
     * @param procBean 差异数据
     * @Author xinpu
     * @Date 2024-03-05 14:34
     */
    public static void handleRppiFlag(DiffFormSpreadProc procBean) {
        // 我司承担，业务原因选择YW0040、YW0076、YW0059，无需补价策
        if (SpreadConstant.BEARER_OUR.equals(procBean.getBearer())
                && procBean.getTailFlag() == SpreadConstant.NOT_TAIL
                && NumberUtil.nullToZero(procBean.getDiffAmount().signum()) == -1
                && !NO_RPPI_BUSI_REASON_CODES.contains(procBean.getBusiReason())
        ) {
            // 非尾差时，判断是否符合价策配置逻辑
            procBean.setRppiFlag(SpreadConstant.YES_RPPI);
        } else {
            procBean.setRppiFlag(SpreadConstant.NOT_RPPI);
        }
    }

    /**
     * @Description 是否计算我司单价
     * @param balanceAccountRule 对账规则
     * @param sapData 我司数据
     * @param mrtlMapList 物料映射中的物料清单
     * @return boolean
     * @Author xinpu
     * @Date 2024-03-05 10:15
     */
    private static boolean isCountUnitPrice(String balanceAccountRule, List<DiffFormSpreadBatch> sapData, List<String> mrtlMapList) {
        /*1、若对账规则包含物料、商品编码、条码号，则
            1.1 均价模式
            我司单价：按匹配单号+物料维度汇总后，我司总价/我司数量（按物料行显示）
            客户单价：按匹配单号维度汇总后，客户总价/我司数量（匹配单显示一个，合并单元格）
            1.2 原价模式（三个试点客户不包含，暂不开发，后期客户会遇到）
            我司单价：按匹配单号+物料+单价维度汇总，
            客户单价：若匹配单号下仅有1种客户单价，则合并单元格均显示客户单价，若有多种客户单价，则为空，手工填写（后续增加拆分功能）
            单价差：客户单价-我司单价（按物料行显示）
            单价差占比：单价差/我司单价（按物料行显示）
        2、若对账规则不包含物料、商品编码、条码号，则我司单价：不变
            客户单价、金额差、单价差、单价差占比：
            2.1、一个匹配单下仅有一个物料，或，有多个物料但在扩展物料映射表已经建立关系视同同一个物料，逻辑同1
            2.2、一个匹配单下有多个物料，空
         */
        List<String> mrtlList = sapData.stream().map(DiffFormSpreadBatch::getMrtl).distinct().toList();
        return isBalanceMrtl(balanceAccountRule) || mrtlList.size() == 1 || mrtlMapList.contains(mrtlList.getFirst());
    }

    /**
     * @Description 对账规则是否含物料
     * @param balanceAccountRule 对账规则
     * @return boolean
     * @Author xinpu
     * @Date 2024-03-05 10:43
     */
    private static boolean isBalanceMrtl(String balanceAccountRule) {
        return balanceAccountRule.contains(BatchConstant.RULE_MRTL)
                || balanceAccountRule.contains(BatchConstant.RULE_GOODS)
                || balanceAccountRule.contains(BatchConstant.RULE_BAR_CODE);
    }

    /**
     * @Description 生成差异数据并赋值基本信息
     * @param sapDate 我方对账原始数据
     * @param balanceAmountTypeCode 对账金额类型
     * @return cn.wilmar.diff.domain.DiffFormSpreadProc
     * @Author xinpu
     * @Date 2024-03-05 9:17
     */
    private static DiffFormSpreadProc createProcEntry(DiffFormSpreadBatch sapDate, String balanceAmountTypeCode, boolean isTail) {
        DiffFormSpreadProc procEntry = new DiffFormSpreadProc();
        // 业务单号
        procEntry.setBusinessId(sapDate.getBusinessId());
        // 对账批次号
        procEntry.setBatchNo(sapDate.getBatchNo());
        // 分组编码
        procEntry.setGroupNo(sapDate.getGroupNo());
        // 分组编码转分组号
        procEntry.setGroupId(convertGroupNo(sapDate.getGroupNo()));
        // 分销渠道
        procEntry.setVtweg(sapDate.getVtweg());
        // 分销渠道名称
        procEntry.setVtwegTxt(sapDate.getVtwegTxt());
        // 信贷控制范围-事业部（产线）
        procEntry.setKkber(sapDate.getKkber());
        // 信贷控制范围名称
        procEntry.setKkberTxt(sapDate.getKkberTxt());
        // 生产线
        procEntry.setProdLine(sapDate.getProdLine());
        // 生产线描述
        procEntry.setProdLineTxt(sapDate.getProdLineTxt());
        // 物料编码
        procEntry.setMrtl(sapDate.getMrtl());
        // 物料名称
        procEntry.setMrtlTxt(sapDate.getMrtlTxt());
        // 销售单位
        procEntry.setSalesUnit(sapDate.getSalesUnit());
        // 销售数量
        procEntry.setSalesAmt(sapDate.getSalesAmt());
        // 对账单位
        procEntry.setBatchUnit(sapDate.getBatchUnit());
        // 对账数量
        procEntry.setNum(sapDate.getBatchAmt());
        // 尾差标识默认0
        procEntry.setTailFlag(isTail ? SpreadConstant.YES_TAIL : SpreadConstant.NOT_TAIL);
        // 关联价策标识默认0
        procEntry.setRppiFlag(SpreadConstant.NOT_RPPI);
        // 销售订单
        procEntry.setSalesOrder(sapDate.getSalesOrder());
        // 销售订单行项目
        procEntry.setSalesOrderItem(sapDate.getSalesOrderItem());
        // 提单号
        procEntry.setBolNo(sapDate.getBolNo());
        // 系统发票号
        procEntry.setSysInvoice(sapDate.getSysInvoice());
        // 系统发票行项目号
        procEntry.setInvoiceItem(sapDate.getInvoiceItem());
        // 开票类型
        procEntry.setInvoiceType(sapDate.getInvoiceType());
        // 对账金额
        procEntry.setBatchAmount(getSpreadBatchBalanceAmount(sapDate, balanceAmountTypeCode));
        // 折前含税金额
        procEntry.setPriceBefDisc(sapDate.getPriceBefDisc());
        // 币种
        procEntry.setCurrency(sapDate.getCurrency());
        // SAP税率
        procEntry.setTax(sapDate.getTax());
        // SAP扣点比例
        procEntry.setDeductPoint(sapDate.getDeductPoint());
        // 折扣金额
        procEntry.setDiscountAmount(sapDate.getDiscountAmount());
        // 物料中类
        procEntry.setMrtlClassCode(sapDate.getMrtlClassCode());
        // 物料中类名称
        procEntry.setMrtlClass(sapDate.getMrtlClass());
        // 送达方
        procEntry.setSendTo(sapDate.getSendTo());
        // 厂编编码
        procEntry.setCscode(sapDate.getCscode());
        // 厂编描述
        procEntry.setCstext(sapDate.getCstext());
        // 是否贸易厂编
        procEntry.setMydd(sapDate.getMydd());
        // 装运类型
        procEntry.setShipType(sapDate.getShipType());
        // 装运条件
        procEntry.setShipCond(sapDate.getShipCond());
        // 价格组(客户)
        procEntry.setPriceGrp(sapDate.getPriceGrp());
        // 工厂
        procEntry.setPlant(sapDate.getPlant());
        // 装运点/接收点
        procEntry.setShipPoint(sapDate.getShipPoint());
        // 国际贸易条款 (部分1)
        procEntry.setIncoterms1(sapDate.getIncoterms1());
        procEntry.setConvertFactor(sapDate.getConvertFactor());
        procEntry.setAcctConvertFactor(sapDate.getAcctConvertFactor());

        return procEntry;
    }

    /**
     * @Description 汇总金额
     * @param data 数据
     * @param balanceAmountTypeCode 对账金额类型编码
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2024-03-05 8:57
     */
    private static BigDecimal calculateSumAmount(List<DiffFormSpreadBatch> data, String balanceAmountTypeCode) {
        // 转换对账金额字段
        if (CollUtil.isNotEmpty(data)) {
            return data.stream().map(o -> getSpreadBatchBalanceAmount(o, balanceAmountTypeCode)).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        return BigDecimal.ZERO;
    }

    /**
     * @Description 根据对账规则编码，获取对账金额
     * @param batchItem 对账数据
     * @param balanceAmountTypeCode 对账规则编码
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2024-04-18 10:54
     */
    public static BigDecimal getSpreadBatchBalanceAmount(DiffFormSpreadBatch batchItem, String balanceAmountTypeCode) {
        return switch (balanceAmountTypeCode) {
            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET ->
                // 折前未税金额
                    batchItem.getPriceBefDiscExtax();
            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD ->
                // 折前含税金额
                    batchItem.getPriceBefDisc();
            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET ->
                // 折后未税金额
                    batchItem.getPriceAftDiscExtax();
            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD ->
                // 折后含税金额
                    batchItem.getPriceAftDisc();
            default ->
                // 折后含税金额
                    BigDecimal.ZERO;
        };
    }

    /**
     * @MethodName: getSpreadBatchPbdAmount
     * @Description: 获取折前含税金额
     * @Author: yangmingrui
     * @Date: 2025/7/29 22:36
     * @param: batchItem
     * @param: balanceAmountTypeCode
     * @param: batchDataGroupByMrtl
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getSpreadBatchPbdAmount(DiffFormSpreadBatch batchItem, String balanceAmountTypeCode, Map<String, List<DiffFormSpreadBatch>> batchDataGroupByMrtl) {
        BigDecimal result = BigDecimal.ZERO;
        String mrtl = batchItem.getMrtl();
        BigDecimal pbdet = NumberUtil.nullToZero(batchItem.getPriceBefDiscExtax());
        BigDecimal pbd = NumberUtil.nullToZero(batchItem.getPriceBefDisc());
        BigDecimal padet = NumberUtil.nullToZero(batchItem.getPriceAftDiscExtax());
        BigDecimal pad = NumberUtil.nullToZero(batchItem.getPriceAftDisc());
        BigDecimal acctConvertFactor = BigDecimal.ZERO;
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal deductPoint = BigDecimal.ZERO;
        BigDecimal batchAmt = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;
        if(CollUtil.isNotEmpty(batchDataGroupByMrtl) && batchDataGroupByMrtl.containsKey(mrtl)){
            List<DiffFormSpreadBatch> batchData = batchDataGroupByMrtl.get(mrtl);
            if(CollUtil.isNotEmpty(batchData)){
                acctConvertFactor = NumberUtil.nullToZero(batchData.getFirst().getAcctConvertFactor());
                discountAmount = NumberUtil.nullToZero(batchData.getFirst().getDiscountAmount());
                // 税率：除以100
                tax = convertTaxAndDiscount(NumberUtil.nullToZero(batchData.getFirst().getTax()).abs());
                // 折扣率：除以100
                deductPoint = convertTaxAndDiscount(NumberUtil.nullToZero(batchData.getFirst().getDeductPoint()).abs());
                batchAmt = batchData.stream().map(o -> NumberUtil.nullToZero(o.getBatchAmt())).reduce(BigDecimal.ZERO, BigDecimal::add);
            }
        }
        //全部转折前含税
        if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET.equals(balanceAmountTypeCode)){
            // 折前未税金额
            // 先算客户结算金额（折前含税）=客户结算金额*（1+税率）
            pbd = NumberUtil.mul(pbdet, BigDecimal.ONE.add(tax));
            result = pbd;
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD.equals(balanceAmountTypeCode)){
            // 折前含税金额
            result = pbd;
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET.equals(balanceAmountTypeCode)){
            // 折后未税金额
            // 先算客户结算金额（折后含税）=客户结算金额*（1+税率）
            pad = NumberUtil.mul(padet, BigDecimal.ONE.add(tax));
            result = calculateAmountDivision(pad.subtract(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor)),
                    BigDecimal.ONE.subtract(deductPoint));
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD.equals(balanceAmountTypeCode)){
            // 折后含税金额:客户结算金额（折前含税）=【卖场结算金额-（折扣金额*销售数量）】÷（1-折扣率）
            result = calculateAmountDivision(pad.subtract(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor)),
                    BigDecimal.ONE.subtract(deductPoint));

        }
        return result;
    }

    public static BigDecimal getSpreadBatchPadAmount(DiffFormSpreadBatch batchItem, String balanceAmountTypeCode, Map<String, List<DiffFormSpreadBatch>> batchDataGroupByMrtl) {
        BigDecimal result = BigDecimal.ZERO;
        String mrtl = batchItem.getMrtl();
        BigDecimal pbdet = NumberUtil.nullToZero(batchItem.getPriceBefDiscExtax());
        BigDecimal pbd = NumberUtil.nullToZero(batchItem.getPriceBefDisc());
        BigDecimal padet = NumberUtil.nullToZero(batchItem.getPriceAftDiscExtax());
        BigDecimal pad = NumberUtil.nullToZero(batchItem.getPriceAftDisc());
        BigDecimal acctConvertFactor = BigDecimal.ZERO;
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal deductPoint = BigDecimal.ZERO;
        BigDecimal batchAmt = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;
        if(CollUtil.isNotEmpty(batchDataGroupByMrtl) && batchDataGroupByMrtl.containsKey(mrtl)){
            List<DiffFormSpreadBatch> batchData = batchDataGroupByMrtl.get(mrtl);
            if(CollUtil.isNotEmpty(batchData)){
                acctConvertFactor = NumberUtil.nullToZero(batchData.getFirst().getAcctConvertFactor());
                discountAmount = NumberUtil.nullToZero(batchData.getFirst().getDiscountAmount());
                // 税率：除以100
                tax = convertTaxAndDiscount(NumberUtil.nullToZero(batchData.getFirst().getTax()).abs());
                // 折扣率：除以100
                deductPoint = convertTaxAndDiscount(NumberUtil.nullToZero(batchData.getFirst().getDeductPoint()).abs());
                batchAmt = batchData.stream().map(o -> NumberUtil.nullToZero(o.getBatchAmt())).reduce(BigDecimal.ZERO, BigDecimal::add);
            }
        }
        //全部转折前含税
        if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET.equals(balanceAmountTypeCode)){
            // 折前未税金额
            //客户结算金额（折前含税）=客户结算金额*（1+税率）
            pbd = NumberUtil.mul(pbdet, BigDecimal.ONE.add(tax));
            pad = NumberUtil.mul(pbd, BigDecimal.ONE.subtract(deductPoint)).add(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor));
            result = pad;
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD.equals(balanceAmountTypeCode)){
            // 折前含税金额
            //客户结算金额（折后含税）=客户结算金额*（1-折扣率）+（折扣金额*销售数量）
            pad = NumberUtil.mul(pbd, BigDecimal.ONE.subtract(deductPoint)).add(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor));
            result = pad;
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET.equals(balanceAmountTypeCode)){
            // 折后未税金额
            //客户结算金额（折后含税）=客户结算金额*（1+税率）
            pad = NumberUtil.mul(padet, BigDecimal.ONE.add(tax));
            result = pad;
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD.equals(balanceAmountTypeCode)){
            // 折后含税金额
            result = pad;
        }
        return result;
    }

    public static BigDecimal getSpreadBatchSapPadAmount(DiffFormSpreadBatch batchItem, String balanceAmountTypeCode) {
        BigDecimal result = BigDecimal.ZERO;
        String mrtl = batchItem.getMrtl();
        BigDecimal pbdet = NumberUtil.nullToZero(batchItem.getPriceBefDiscExtax());
        BigDecimal pbd = NumberUtil.nullToZero(batchItem.getPriceBefDisc());
        BigDecimal padet = NumberUtil.nullToZero(batchItem.getPriceAftDiscExtax());
        BigDecimal pad = NumberUtil.nullToZero(batchItem.getPriceAftDisc());
        BigDecimal acctConvertFactor = NumberUtil.nullToZero(batchItem.getAcctConvertFactor());
        BigDecimal discountAmount = NumberUtil.nullToZero(batchItem.getDiscountAmount());
        // 税率：除以100
        BigDecimal tax = convertTaxAndDiscount(NumberUtil.nullToZero(batchItem.getTax()).abs());
        // 折扣率：除以100
        BigDecimal deductPoint = convertTaxAndDiscount(NumberUtil.nullToZero(batchItem.getDeductPoint()).abs());
        BigDecimal batchAmt = NumberUtil.nullToZero(batchItem.getBatchAmt());
        //全部转折前含税
        if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET.equals(balanceAmountTypeCode)){
            // 折前未税金额
            //客户结算金额（折前含税）=客户结算金额*（1+税率）
            pbd = NumberUtil.mul(pbdet, BigDecimal.ONE.add(tax));
            pad = NumberUtil.mul(pbd, BigDecimal.ONE.subtract(deductPoint)).add(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor));
            result = pad;
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD.equals(balanceAmountTypeCode)){
            // 折前含税金额
            //客户结算金额（折后含税）=客户结算金额*（1-折扣率）+（折扣金额*销售数量）
            pad = NumberUtil.mul(pbd, BigDecimal.ONE.subtract(deductPoint)).add(NumberUtil.mul(discountAmount, batchAmt, acctConvertFactor));
            result = pad;
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET.equals(balanceAmountTypeCode)){
            // 折后未税金额
            //客户结算金额（折后含税）=客户结算金额*（1+税率）
            pad = NumberUtil.mul(padet, BigDecimal.ONE.add(tax));
            result = pad;
        }else if(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD.equals(balanceAmountTypeCode)){
            // 折后含税金额
            result = pad;
        }
        return result;
    }

    /**
     * @MethodName: getSpreadBatchSapPbdAmount
     * @Description: 获取我司数据折前含税金额
     * @Author: yangmingrui
     * @Date: 2025/8/6 15:06
     * @param: batchItem
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getSpreadBatchSapPbdAmount(DiffFormSpreadBatch batchItem) {
        BigDecimal priceBefDisc = BigDecimal.ZERO;
        //折前金额（含税）公式：【折后金额（含税）+ABS（扣点金额】/（1-ABS(扣点比例/100)）
        BigDecimal priceAftDisc = NumberUtil.nullToZero(batchItem.getPriceAftDisc());
        BigDecimal convertFactor = NumberUtil.nullToZero(batchItem.getConvertFactor());
        BigDecimal saleAmt = NumberUtil.nullToZero(batchItem.getSalesAmt());
        boolean isNegtive = saleAmt.compareTo(BigDecimal.ZERO) < 0;
        BigDecimal discountAmt = NumberUtil.nullToZero(batchItem.getDiscountAmount());
        BigDecimal totalDiscountAmt = NumberUtil.round(NumberUtil.mul(discountAmt, saleAmt, convertFactor), 4).abs();
        //如果是负数，则取【折后金额（含税）-ABS（扣点金额】】，正数则取【折后金额（含税）+ABS（扣点金额】】，然后再除（1-ABS(扣点比例/100)）
        BigDecimal dividend = isNegtive ? priceAftDisc.subtract(totalDiscountAmt) : priceAftDisc.add(totalDiscountAmt);

        BigDecimal sapDeductPoint = NumberUtil.nullToZero(batchItem.getDeductPoint());
        BigDecimal divisor = BigDecimal.ONE.subtract(
                sapDeductPoint.divide(new BigDecimal(100), 10, RoundingMode.HALF_UP).abs());
        if (divisor.compareTo(BigDecimal.ZERO) != 0) {
            priceBefDisc = NumberUtil.div(dividend, divisor, 4, RoundingMode.HALF_UP);
        }
        return priceBefDisc;
    }

    /**
     * @MethodName: getSpreadBatchSapPbdetAmount
     * @Description: 获取我司数据折前未税金额
     * @Author: yangmingrui
     * @Date: 2025/8/6 15:06
     * @param: batchItem
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getSpreadBatchSapPbdetAmount(DiffFormSpreadBatch batchItem) {
        BigDecimal priceBefDiscExtax = BigDecimal.ZERO;
        //折前金额（未税）公式：折前含税/(1+税率)
        BigDecimal priceBefDisc = NumberUtil.nullToZero(getSpreadBatchSapPbdAmount(batchItem));
        BigDecimal tax = convertTaxAndDiscount(NumberUtil.nullToZero(batchItem.getTax()).abs());
        priceBefDiscExtax = NumberUtil.div(priceBefDisc, BigDecimal.ONE.add(tax), 4, RoundingMode.HALF_UP);
        return priceBefDiscExtax;
    }

    /**
     * @Description 获取卖场对账金额
     * @param item 卖场数据
     * @param balanceAmountTypeCode 对账金额类型编码
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2024-05-29 9:31
     */
    public static BigDecimal getMatchBalanceAmount(AcrcFormMarketData item, String balanceAmountTypeCode) {
        return switch (balanceAmountTypeCode) {
            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET ->
                // 折前未税金额
                    item.getPriceBefDiscExtax();
            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD ->
                // 折前含税金额
                    item.getPriceBefDisc();
            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET ->
                // 折后未税金额
                    item.getPriceAftDiscExtax();
            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD ->
                // 折后含税金额
                    item.getPriceAftDisc();
            default ->
                // 折后含税金额
                    BigDecimal.ZERO;
        };
    }

    /**
     * @Description 计算金额除法
     * @param amount1 除数
     * @param amount2 被除数
     * @return java.math.BigDecimal 四舍五入，2位小数
     * @Author xinpu
     * @Date 2024-01-23 18:53
     */
    public static BigDecimal calculateAmountDivision(BigDecimal amount1, BigDecimal amount2) {
        if (amount1 == null || amount2 == null || amount2.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return amount1.divide(amount2, BatchConstant.AMOUNT_SCALE, BatchConstant.AMOUNT_ROUNDING_MODE);
    }

    /**
     * @Description 转换税率和扣点率
     * @param taxOrDiscount 税率或扣点率
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2024-04-07 14:24
     */
    public static BigDecimal convertTaxAndDiscount(BigDecimal taxOrDiscount) {
        if (taxOrDiscount == null) {
            return BigDecimal.ONE;
        }
        return taxOrDiscount.divide(new BigDecimal("100"), 10, BatchConstant.AMOUNT_ROUNDING_MODE);
    }

    /**
     * @Description 转换分组编码位分组号
     * @param groupNo 分组编码
     * @return java.lang.String 字母F+6位数字，不足补零
     * @Author xinpu
     * @Date 2024-01-23 19:09
     */
    public static String convertGroupNo(int groupNo) {
        return String.format(BatchConstant.REGEX_GROUP_ID, groupNo);
    }


    /**
     * @Description 自动分摊价策本次占用金额
     * @param rppiMap 价策俺物料分组列表
     * @param mrtlAmountMap 物料待分摊金额
     * @Author xinpu
     * @Date 2024-05-20 11:11
     */
    public static void autoHandleRiipAmount(Map<String, List<DiffFormSpreadRppi>> rppiMap, Map<String, BigDecimal> mrtlAmountMap) {
        if (CollUtil.isEmpty(rppiMap) || CollUtil.isEmpty(mrtlAmountMap)) {
            return;
        }
        rppiMap.forEach((k, v) -> {
            // 待分摊金额
            BigDecimal amount = mrtlAmountMap.get(k);
            if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
                for (DiffFormSpreadRppi diffFormSpreadRppi : v) {
                    // 本次占用金额 = 可分摊金额-待分摊金额
                    BigDecimal availableAmount = diffFormSpreadRppi.getAmountSum().subtract(diffFormSpreadRppi.getSumUsedAmount());
                    if (amount.compareTo(BigDecimal.ZERO) == 0) {
                        diffFormSpreadRppi.setCurrAmount(BigDecimal.ZERO);
                    } else if (availableAmount.compareTo(amount) >= 0) {
                        // 本次占用金额 = 可分摊金额-待分摊金额
                        diffFormSpreadRppi.setCurrAmount(amount);
                        amount = BigDecimal.ZERO;
                    } else {
                        // 本次占用金额 = 可用金额
                        diffFormSpreadRppi.setCurrAmount(availableAmount);
                        amount = amount.subtract(availableAmount);
                    }
                    mrtlAmountMap.put(k, amount);
                }
            }
        });
    }

    /**
     * @Description 格式化金额:2位小数
     * @param amount 金额
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2024-05-23 15:23
     */
    public static BigDecimal formartAmount(BigDecimal amount) {
        return NumberUtil.nullToZero(amount).setScale(BatchConstant.AMOUNT_SCALE, BatchConstant.AMOUNT_ROUNDING_MODE);
    }

    /**
     * @Description 格式化数量:3位小数
     * @param amount 数量
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2024-05-23 15:23
     */
    public static BigDecimal formartNum(BigDecimal amount) {
        return NumberUtil.nullToZero(amount).setScale(3, BatchConstant.AMOUNT_ROUNDING_MODE);
    }

    /**
     * @Description 获取是否文本
     * @param flagCode 标志编码
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-05-23 15:23
     */
    public static String getFlagTxt(int flagCode) {
        return switch (flagCode) {
            case 0 -> "否";
            case 1 -> "是";
            default -> "未知";
        };
    }

    /**
     * @Description 获取判断价策的差异数据
     * @param procData 差异数据
     * @return java.util.List<cn.wilmar.acrc.domain.DiffFormSpreadProc>
     * @Author xinpu
     * @Date 2024-09-25 14:27
     */
    public static List<DiffFormSpreadProc> getHandleRppiProcData(List<DiffFormSpreadProc> procData) {
        Set<String> handleRppiSet = new HashSet<>();
        return procData.stream()
                .filter(item -> {
                    if (SpreadConstant.YES_RPPI == item.getRppiFlag()) {
                        String checkKey = String.join(AcrcConstant.STR_CONNECTOR, item.getGroup(), item.getMrtl(), item.getPmatnr());
                        if (handleRppiSet.contains(checkKey)) {
                            return false;
                        }
                        handleRppiSet.add(checkKey);
                        return true;
                    }
                    return false;
                }).toList();
    }

    /**
     * @Description 计算差异数据关联价策的金额
     * @param checkRppiList 差异数据
     * @param mrtlAmountMap 价策需关联的金额
     * @return void
     * @Author xinpu
     * @Date 2024-09-25 14:33
     */
    public static void handleProcRppiAmount(List<DiffFormSpreadProc> checkRppiList, Map<String, BigDecimal> mrtlAmountMap) {
        checkRppiList.forEach(o -> {
            // 物料，有参考物料优先取参考物料
            String mrtl = StringUtils.isNotEmpty(o.getPmatnr()) ? o.getPmatnr() : o.getMrtl();
            // 金额差-折前含税取绝对值
            if (mrtlAmountMap.containsKey(mrtl)) {
                mrtlAmountMap.put(mrtl, mrtlAmountMap.get(mrtl).add(NumberUtil.nullToZero(o.getDiffBefAmount().abs())));
            } else {
                mrtlAmountMap.put(mrtl, NumberUtil.nullToZero(o.getDiffBefAmount().abs()));
            }
        });
    }

    /**
     * @MethodName: isResettlement
     * @Description: 判断价差单据是否是重出结算
     * @Author: yangmingrui
     * @Date: 2025/3/12 14:23
     * @param: businessId 业务单据号
     * @return: boolean
     */
    public static boolean isResettlement(String businessId){
        if (StringUtils.isNotEmpty(businessId)) {
            boolean headResettlement = false;
            IDiffFormBatchHeadService diffFormBatchHeadService = SpringUtils.getBean(IDiffFormBatchHeadService.class);
            DiffFormBatchHead head = diffFormBatchHeadService.searchBatchHead(businessId);
            if(null != head){
                headResettlement = head.isResettlementFlag();
            }

            boolean itemResettlement = false;
            IDiffFormSpreadProcService spreadProcService = SpringUtils.getBean(IDiffFormSpreadProcService.class);
            List<DiffFormSpreadProc> itemList = spreadProcService.searchByBusinessId(businessId);
            if(CollUtil.isNotEmpty(itemList)){
                itemResettlement = itemList.stream().anyMatch(item -> SpreadConstant.BEARER_CUSTOM_RESETTLEMENT.equals(item.getBearer()));
            }
            return headResettlement || itemResettlement;
        }
        return false;
    }

    /**
     * @MethodName: containsResettlement
     * @Description: 判断批量赋值是否是差异承担方选择重出结算
     * @Author: yangmingrui
     * @Date: 2025/3/12 14:39
     * @param: list
     * @return: boolean
     */
    public static boolean containsResettlement(List<Map<String, String>> list){
        if (CollUtil.isNotEmpty(list)) {
            for (Map<String, String> map : list) {
                if (SpreadConstant.BEARER_CUSTOM_RESETTLEMENT.equals(
                        map.get(DiffSpreadProcBatchUpdateFieldEnum.BEARER.getFieldName()))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * @MethodName: getPricGrp
     * @Description: 获取价格组（订单渠道）
     * @Author: yangmingrui
     * @Date: 2025/8/7 17:05
     * @param: diffBatchHead
     * @return: java.lang.String
     */
    public static String getPricGrp(DiffFormBatchHead diffBatchHead){
        String orderChannel = StringUtils.EMPTY;
        String vkorg = diffBatchHead.getSalesOrg();
        String kunnr = diffBatchHead.getCust();
        String bu = diffBatchHead.getBu();

        MdmCustomerSales custSalesData = BatchFormUtils.queryMdmCustSales(
                vkorg, BatchFormUtils.getBukrsByVkorg(vkorg), kunnr, bu);
        if (ObjectUtil.isNotNull(custSalesData)) {
            orderChannel = custSalesData.getKonda();
        }
        return orderChannel;
    }
    
    public static Map<String, MdmSapSoItem> getSalesOrderDateMap(List<String> salesOrderList) {
        Map<String, MdmSapSoItem> output = new HashMap<>();
        if (CollUtil.isEmpty(salesOrderList)) {
            return output;
        }
        // 根据销售订单号查询销售订单创建时间
        RemoteMdmSapSoService remoteMdmSapSoService = SpringUtils.getBean(RemoteMdmSapSoService.class);
        R<List<MdmSapSoItem>> sapSoItemByListR = remoteMdmSapSoService.getSapSoItemByList(salesOrderList, SecurityConstants.INNER);
        if (sapSoItemByListR != null && CollUtil.isNotEmpty(sapSoItemByListR.getData())) {
            output.putAll(sapSoItemByListR.getData().stream()
                            .filter(item -> item != null && StringUtils.isNotEmpty(item.getVbeln()))
                                    .collect(Collectors.toMap(
                                            item -> String.join(AcrcConstant.STR_CONNECTOR, item.getVbeln(), item.getPosnr()), 
                                            Function.identity(), 
                                            (item1, item2) -> item1)));
        }
        return output;
    }
    
    /**
     * @Description 赋值价策数据
     * @param psItem Kmis价策数据
     * @param rppiItem  价差价策数据
     */
    public static void assignmentRppiFromKmisPs(MdmKmisPs psItem, DiffFormSpreadRppi rppiItem) {
        if (psItem != null && rppiItem != null) {
            // 赋值
            //价策单号
            rppiItem.setPriceNo(psItem.getAppNo());
            //价策单金额
            rppiItem.setAmountSum(psItem.getBargainAmount());
            //申请时间
            rppiItem.setCreateAt(psItem.getStartDate());
            //审批结束时间
            rppiItem.setCloseAt(psItem.getEndDate());
            //本次占用金额-不再赋值
            //流程占用金额-不再赋值
            //价策单已使用总金额--不再赋值
            //产品sap代码：物料编码
            rppiItem.setMatnr(psItem.getMatnr());
            //产品名称：物料名称
            rppiItem.setMaktx(psItem.getMaktx());
            //客户代码
            rppiItem.setCust(psItem.getCust());
            //客户名称
            rppiItem.setCustTxt(psItem.getCustTxt());
            //限量
            rppiItem.setPsLimit(psItem.getPsLimit());
            //基准ka价（箱）
            rppiItem.setKaBasicBox(psItem.getKaBasicBox());
            //基准ka价（瓶）
            rppiItem.setKaBasicBottle(psItem.getKaBasicBottle());
            //特供ka价（箱）
            rppiItem.setKaSpecialBox(psItem.getKaSpecialBox());
            //特供ka价（瓶）
            rppiItem.setKaSpecialBottle(psItem.getKaSpecialBottle());
            //分公司承担
            rppiItem.setY601(psItem.getY601());
        }
    }

    public static String getProcRppiKey(DiffFormSpreadProc item) {
        if (item == null) {
            return StringUtils.EMPTY;
        }
        return String.join(AcrcConstant.STR_CONNECTOR,
                "" + item.getGroupNo(),
                StringUtils.isNotEmpty(item.getPmatnr()) ? item.getPmatnr() : item.getMrtl());
    }

    public static String getRppiProcKey(DiffFormSpreadRppi item) {
        if (item == null) {
            return StringUtils.EMPTY;
        }
        return String.join(AcrcConstant.STR_CONNECTOR,
                "" + item.getGroupNo(),
                item.getProcMrtl());
    }

    public static String getRppiPsKey (DiffFormSpreadRppi item) {
        if (item == null) {
            return StringUtils.EMPTY;
        }
        return String.join(AcrcConstant.STR_CONNECTOR,
                item.getPriceNo(),
                item.getCust(),
                item.getMatnr());
    }

    public static String getPsKey (MdmKmisPs item) {
        if (item == null) {
            return StringUtils.EMPTY;
        }
        return String.join(AcrcConstant.STR_CONNECTOR,
                item.getAppNo(),
                item.getCust(),
                item.getMatnr());
    }
}
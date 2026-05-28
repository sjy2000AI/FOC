package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.DiffFormSapdataSplit;
import cn.wilmar.acrc.mapper.DiffFormSapdataSplitMapper;
import cn.wilmar.acrc.service.IDiffFormSapdataSplitService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author xinpu
 * @description 针对表【diff_form_sapdata_split(未匹配数据跟进流程-sap对账数据拆分表)】的数据库操作Service实现
 * @createDate 2024-04-25 02:18:04
 */
@Service
public class DiffFormSapdataSplitServiceImpl extends ServiceImpl<DiffFormSapdataSplitMapper, DiffFormSapdataSplit>
        implements IDiffFormSapdataSplitService {

    @Override
    public List<DiffFormSapdataSplit> searchSplitData(String vkorg, String bu, String kunnr) {
        List<DiffFormSapdataSplit> handleList = list(new LambdaQueryWrapper<DiffFormSapdataSplit>()
                .eq(DiffFormSapdataSplit::getSalesOrg, vkorg)
                .eq(DiffFormSapdataSplit::getBu, bu)
                .eq(DiffFormSapdataSplit::getSaleTo, kunnr));
        if (CollUtil.isNotEmpty(handleList)) {
            // 按系统发票+发票行项目号分类汇总计算
            Map<String, List<DiffFormSapdataSplit>> handleMap = handleList.stream()
                    .collect(Collectors.groupingBy(item -> String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getSysInvoice(), item.getInvoiceItem())));
            List<DiffFormSapdataSplit> output = new ArrayList<>();
            handleMap.forEach((key, value) -> {
                // 以首行数据为准，计算拆分数量和拆分金额
                DiffFormSapdataSplit firstItem = value.getFirst();
                handleSplitData(value, firstItem);
                output.add(firstItem);
            });
            return output;
        }
        return handleList;
    }

    @Override
    public List<AcrcFormSapData> searchSplitSapData(String vkorg, String bu, String kunnr) {
        List<AcrcFormSapData> output = new ArrayList<>();
        List<DiffFormSapdataSplit> handleList = list(new LambdaQueryWrapper<DiffFormSapdataSplit>()
                .eq(DiffFormSapdataSplit::getSalesOrg, vkorg)
                .eq(DiffFormSapdataSplit::getBu, bu)
                .eq(DiffFormSapdataSplit::getSaleTo, kunnr));
        if (CollUtil.isNotEmpty(handleList)) {
            // 按系统发票+发票行项目号分类汇总计算
            Map<String, List<DiffFormSapdataSplit>> handleMap = handleList.stream()
                    .collect(Collectors.groupingBy(item -> String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getSysInvoice(), item.getInvoiceItem())));
            handleMap.forEach((key, value) -> {
                // 以首行数据为准，计算拆分数量和拆分金额
                DiffFormSapdataSplit firstItem = value.getFirst();
                handleSplitData(value, firstItem);
                // 转换SAP数据
                // 只有有差异数量的才会加入output
                if (NumberUtil.isGreater(firstItem.getSplitSalesAmt(), BigDecimal.ZERO)
                        || NumberUtil.isGreater(firstItem.getSplitBoxNum(), BigDecimal.ZERO)
                        || NumberUtil.isGreater(firstItem.getSplitTonNum(), BigDecimal.ZERO)
                        || NumberUtil.isGreater(firstItem.getSplitMinUnitNum(), BigDecimal.ZERO)
                        || NumberUtil.isGreater(firstItem.getSplitBolUnitNum(), BigDecimal.ZERO)) {
                    convertToSapData(firstItem, output);
                }
            });
        }
        return output;
    }

    private static void convertToSapData(DiffFormSapdataSplit firstItem, List<AcrcFormSapData> output) {
        // 4个可用数量不为0时，说明可用
        if (NumberUtil.isGreater(firstItem.getAvailableSalesAmt(), BigDecimal.ZERO)
                || NumberUtil.isGreater(firstItem.getAvailableBoxNum(), BigDecimal.ZERO)
                || NumberUtil.isGreater(firstItem.getAvailableTonNum(), BigDecimal.ZERO)
                || NumberUtil.isGreater(firstItem.getAvailableMinUnitNum(), BigDecimal.ZERO)
                || NumberUtil.isGreater(firstItem.getAvailableBolUnitNum(), BigDecimal.ZERO)) {
            AcrcFormSapData sapData = new AcrcFormSapData();
            BeanUtils.copyProperties(firstItem, sapData);
            // 5个数量：salesAmt-销售数量，boxNum-箱数，tonNum-吨数，minUnitNum-最小包装单位数量，bolUnitNum提单单位数量
            sapData.setSalesAmt(firstItem.getAvailableSalesAmt());
            sapData.setBoxNum(firstItem.getAvailableBoxNum());
            sapData.setTonNum(firstItem.getAvailableTonNum());
            sapData.setMinUnitNum(firstItem.getAvailableMinUnitNum());
            sapData.setBolUnitNum(firstItem.getAvailableBolUnitNum());
            // 4个金额：折前含税，折后含税，折前未税，折后未税
            sapData.setPriceAftDisc(firstItem.getAvailablePriceAftDisc());
            sapData.setPriceAftDiscExtax(firstItem.getAvailablePriceAftDiscExtax());
            sapData.setPriceBefDisc(firstItem.getAvailablePriceBefDisc());
            sapData.setPriceBefDiscExtax(firstItem.getAvailablePriceBefDiscExtax());
            sapData.setDiscountAmount(firstItem.getAvailableDiscountAmount());
            sapData.setIsSplit(1);
            // 清空ID
            sapData.setId(null);
            sapData.setBatchNo(null);
            sapData.setGroupNo(null);
            sapData.setSourceType(null);
            sapData.setMtchKey(null);
            sapData.setMtchMode(null);
            sapData.setMtchReason(null);
            sapData.setDiffMinAmt(null);
            sapData.setDiffAmt(null);
            // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
            sapData.setMatchedQuantityFlag(0);
            sapData.setDiffMoney(null);
            sapData.setVirtualNo(null);
            output.add(sapData);
        }
    }

    private static void handleSplitData(List<DiffFormSapdataSplit> value, DiffFormSapdataSplit firstItem) {
        // 原始的5个数量：salesAmt-销售数量，boxNum-箱数，tonNum-吨数，minUnitNum-最小包装单位数量，bolUnitNum提单单位数量
        BigDecimal sapSalesAmt = NumberUtil.nullToZero(firstItem.getSalesAmt());
        BigDecimal sapBoxNum = NumberUtil.nullToZero(firstItem.getBoxNum());
        BigDecimal sapTonNum = NumberUtil.nullToZero(firstItem.getTonNum());
        BigDecimal sapMinUnitNum = NumberUtil.nullToZero(firstItem.getMinUnitNum());
        BigDecimal sapBolUnitNum = NumberUtil.nullToZero(firstItem.getBolUnitNum());
        // 原始的4个金额：折前含税，折后含税，折前未税，折后未税
        BigDecimal sapPriceAftDisc = NumberUtil.nullToZero(firstItem.getPriceAftDisc());
        BigDecimal sapPriceBefDisc = NumberUtil.nullToZero(firstItem.getPriceBefDisc());
        BigDecimal sapPriceAftDiscExtax = NumberUtil.nullToZero(firstItem.getPriceAftDiscExtax());
        BigDecimal sapPriceBefDiscExtax = NumberUtil.nullToZero(firstItem.getPriceBefDiscExtax());
        BigDecimal discountAmount = NumberUtil.nullToZero(firstItem.getDiscountAmount());

        // 本次拆分的5个数量：salesAmt-销售数量，boxNum-箱数，tonNum-吨数，minUnitNum-最小包装单位数量，bolUnitNum提单单位数量
        BigDecimal convertSapSalesAmt = BigDecimal.ZERO;
        BigDecimal convertSapBoxNum = BigDecimal.ZERO;
        BigDecimal convertSapTonNum = BigDecimal.ZERO;
        BigDecimal convertSapMinUnitNum = BigDecimal.ZERO;
        BigDecimal convertSapBolUnitNum = BigDecimal.ZERO;
        // 本次拆分的4个金额：折前含税，折后含税，折前未税，折后未税
        BigDecimal convertSapPriceAftDisc = BigDecimal.ZERO;
        BigDecimal convertSapPriceBefDisc = BigDecimal.ZERO;
        BigDecimal convertSapPriceAftDiscExtax = BigDecimal.ZERO;
        BigDecimal convertSapPriceBefDiscExtax = BigDecimal.ZERO;
        BigDecimal convertDiscountAmount = BigDecimal.ZERO;
        for (DiffFormSapdataSplit item : value) {
            convertSapSalesAmt = convertSapSalesAmt.add(NumberUtil.nullToZero(item.getSplitSalesAmt()));
            convertSapBoxNum = convertSapBoxNum.add(NumberUtil.nullToZero(item.getSplitBoxNum()));
            convertSapTonNum = convertSapTonNum.add(NumberUtil.nullToZero(item.getSplitTonNum()));
            convertSapMinUnitNum = convertSapMinUnitNum.add(NumberUtil.nullToZero(item.getSplitMinUnitNum()));
            convertSapBolUnitNum = convertSapBolUnitNum.add(NumberUtil.nullToZero(item.getSplitBolUnitNum()));
            convertSapPriceAftDisc = convertSapPriceAftDisc.add(NumberUtil.nullToZero(item.getSplitPriceAftDisc()));
            convertSapPriceBefDisc = convertSapPriceBefDisc.add(NumberUtil.nullToZero(item.getSplitPriceBefDisc()));
            convertSapPriceAftDiscExtax = convertSapPriceAftDiscExtax.add(NumberUtil.nullToZero(item.getSplitPriceAftDiscExtax()));
            convertSapPriceBefDiscExtax = convertSapPriceBefDiscExtax.add(NumberUtil.nullToZero(item.getSplitPriceBefDiscExtax()));
            convertDiscountAmount = convertDiscountAmount.add(NumberUtil.nullToZero(item.getSplitDiscountAmount()));
        }

        // 赋值可用的5个数量：salesAmt-销售数量，boxNum-箱数，tonNum-吨数，minUnitNum-最小包装单位数量，bolUnitNum提单单位数量
        firstItem.setAvailableSalesAmt(sapSalesAmt.subtract(convertSapSalesAmt));
        firstItem.setAvailableBoxNum(sapBoxNum.subtract(convertSapBoxNum));
        firstItem.setAvailableTonNum(sapTonNum.subtract(convertSapTonNum));
        firstItem.setAvailableMinUnitNum(sapMinUnitNum.subtract(convertSapMinUnitNum));
        firstItem.setAvailableBolUnitNum(sapBolUnitNum.subtract(convertSapBolUnitNum));
        // 赋值可用的4个金额：折前含税，折后含税，折前未税，折后未税
        firstItem.setAvailablePriceAftDisc(sapPriceAftDisc.subtract(convertSapPriceAftDisc));
        firstItem.setAvailablePriceBefDisc(sapPriceBefDisc.subtract(convertSapPriceBefDisc));
        firstItem.setAvailablePriceAftDiscExtax(sapPriceAftDiscExtax.subtract(convertSapPriceAftDiscExtax));
        firstItem.setAvailablePriceBefDiscExtax(sapPriceBefDiscExtax.subtract(convertSapPriceBefDiscExtax));
        firstItem.setAvailableDiscountAmount(discountAmount.subtract(convertDiscountAmount));
    }

    @Override
    public List<DiffFormSapdataSplit> searchSplitDataBySysInvoice(String sysInvoice, String invoiceItem) {
        List<DiffFormSapdataSplit> handleList = list(new LambdaQueryWrapper<DiffFormSapdataSplit>()
                .eq(DiffFormSapdataSplit::getSysInvoice, sysInvoice)
                .eq(DiffFormSapdataSplit::getInvoiceItem, invoiceItem));
        if (CollUtil.isNotEmpty(handleList)) {
            // 按系统发票+发票行项目号分类汇总计算
            Map<String, List<DiffFormSapdataSplit>> handleMap = handleList.stream()
                    .collect(Collectors.groupingBy(item -> String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getSysInvoice(), item.getInvoiceItem())));
            List<DiffFormSapdataSplit> output = new ArrayList<>();
            handleMap.forEach((key, value) -> {
                // 以首行数据为准，计算拆分数量和拆分金额
                DiffFormSapdataSplit firstItem = value.getFirst();
                handleSplitData(value, firstItem);
                output.add(firstItem);
            });
            return output;
        }
        return handleList;
    }

    @Override
    public List<AcrcFormSapData> searchSplitSapDataBySysInvoice(String sysInvoice, String invoiceItem) {
        List<AcrcFormSapData> output = new ArrayList<>();
        List<DiffFormSapdataSplit> handleList = list(new LambdaQueryWrapper<DiffFormSapdataSplit>()
                .eq(DiffFormSapdataSplit::getSysInvoice, sysInvoice)
                .eq(DiffFormSapdataSplit::getInvoiceItem, invoiceItem));
        if (CollUtil.isNotEmpty(handleList)) {
            // 按系统发票+发票行项目号分类汇总计算
            Map<String, List<DiffFormSapdataSplit>> handleMap = handleList.stream()
                    .collect(Collectors.groupingBy(item -> String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getSysInvoice(), item.getInvoiceItem())));
            handleMap.forEach((key, value) -> {
                // 以首行数据为准，计算拆分数量和拆分金额
                DiffFormSapdataSplit firstItem = value.getFirst();
                handleSplitData(value, firstItem);
                // 转换SAP数据
                // 只有有差异数量的才会加入output
                if (NumberUtil.isGreater(firstItem.getSplitSalesAmt(), BigDecimal.ZERO)
                        || NumberUtil.isGreater(firstItem.getSplitBoxNum(), BigDecimal.ZERO)
                        || NumberUtil.isGreater(firstItem.getSplitTonNum(), BigDecimal.ZERO)
                        || NumberUtil.isGreater(firstItem.getSplitMinUnitNum(), BigDecimal.ZERO)
                        || NumberUtil.isGreater(firstItem.getSplitBolUnitNum(), BigDecimal.ZERO)) {
                    convertToSapData(firstItem, output);
                }
            });
            return output;
        }
        return output;
    }

    @Override
    public boolean deleteSplitData(String batchNo, String sysInvoice, String invoiceItem, List<Long> refIds) {
        if (StringUtils.isEmpty(batchNo)) {
            return false;
        }
        LambdaQueryWrapper<DiffFormSapdataSplit> qw = new LambdaQueryWrapper<DiffFormSapdataSplit>()
                .eq(DiffFormSapdataSplit::getBatchNo, batchNo)
                .eq(StringUtils.isNotEmpty(sysInvoice), DiffFormSapdataSplit::getSysInvoice, sysInvoice)
                .eq(StringUtils.isNotEmpty(invoiceItem), DiffFormSapdataSplit::getInvoiceItem, invoiceItem);

        if (CollUtil.isNotEmpty(refIds)) {
            qw.in(DiffFormSapdataSplit::getRefId, refIds);
        }
        return remove(qw);
    }

    @Override
    public List<DiffFormSapdataSplit> searchSplitDataNoMerge(String vkorg, String bu, String kunnr) {
        List<DiffFormSapdataSplit> handleList = list(new LambdaQueryWrapper<DiffFormSapdataSplit>()
                .eq(StringUtils.isNotEmpty(vkorg), DiffFormSapdataSplit::getSalesOrg, vkorg)
                .eq(StringUtils.isNotEmpty(bu), DiffFormSapdataSplit::getBu, bu)
                .eq(StringUtils.isNotEmpty(kunnr), DiffFormSapdataSplit::getSaleTo, kunnr));
        return handleList;
    }
}
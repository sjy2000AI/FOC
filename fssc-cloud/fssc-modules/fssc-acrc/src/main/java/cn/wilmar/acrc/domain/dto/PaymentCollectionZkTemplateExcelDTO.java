package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 回款账扣明细上传模板DTO
 *
 * @author yangmingrui
 * @date 2026/04/28
 */
@Data
public class PaymentCollectionZkTemplateExcelDTO {

    /**
     * 账单扣费名称
     */
    @ExcelProperty(value = {"*账单扣费名称", "必填"}, index = 0)
    private String deductionName;

    /**
     * 扣费金额（含税）
     */
    @ExcelProperty(value = {"*扣费金额（含税）", "必填"}, index = 1)
    private BigDecimal deductionAmount;

    /**
     * 结算单号
     */
    @ExcelProperty(value = {"结算单号", "非必填"}, index = 2)
    private String docNo;

    /**
     * 账扣单号
     */
    @ExcelProperty(value = {"账扣单号", "非必填"}, index = 3)
    private String deductionNo;

    /**
     * 账扣备注
     */
    @ExcelProperty(value = {"账扣备注", "非必填"}, index = 4)
    private String deductionRemark;

    /**
     * 门店
     */
    @ExcelProperty(value = {"门店", "非必填"}, index = 5)
    private String storeName;

    /**
     * 扣费区间
     */
    @ExcelProperty(value = {"扣费区间", "非必填，YYYYMMDD-YYYYMMDD"}, index = 6)
    private String deductionInterval;

    /**
     * 销售组织
     */
    @ExcelProperty(value = {"*销售组织", "必填，销售组织代码"}, index = 7)
    private String salesOrg;

    /**
     * 客户
     */
    @ExcelProperty(value = {"*客户", "必填，客户号"}, index = 8)
    private String cust;

    /**
     * 信贷范围
     */
    @ExcelProperty(value = {"*信贷范围", "必填，信贷范围代码"}, index = 9)
    private String kkber;
}
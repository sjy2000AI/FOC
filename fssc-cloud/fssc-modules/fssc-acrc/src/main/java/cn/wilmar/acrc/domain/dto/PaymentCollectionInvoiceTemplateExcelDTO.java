package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 回款发票明细上传模板DTO
 *
 * @author yangmingrui
 * @date 2026/04/28
 */
@Data
public class PaymentCollectionInvoiceTemplateExcelDTO {

    /**
     * 金税发票号
     */
    @ExcelProperty(value = {"*金税发票号", "必填"}, index = 0)
    private String vatNum;

    /**
     * 结算单号
     */
    @ExcelProperty(value = {"结算单号", "非必填"}, index = 1)
    private String docNo;

    /**
     * 是否部分清账
     */
    @ExcelProperty(value = {"是否部分清账", "非必填"}, index = 2)
    private Integer partStac;

    /**
     * 部分清账金额
     */
    @ExcelProperty(value = {"部分清账金额", "非必填"}, index = 3)
    private BigDecimal clearAmount;

    /**
     * 销售组织
     */
    @ExcelProperty(value = {"销售组织", "非必填，销售组织代码"}, index = 4)
    private String salesOrg;

    /**
     * 客户
     */
    @ExcelProperty(value = {"客户", "非必填，客户号"}, index = 5)
    private String cust;

    /**
     * 信贷范围
     */
    @ExcelProperty(value = {"信贷范围", "非必填，信贷范围代码"}, index = 6)
    private String kkber;
}
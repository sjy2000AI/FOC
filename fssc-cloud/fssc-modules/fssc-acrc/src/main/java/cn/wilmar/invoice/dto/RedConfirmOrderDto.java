package cn.wilmar.invoice.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: 红字确认单返回数据Dto
 * @Author: xinpu
 * @Date: 2025-12-09 15:05
 * @Version: v1.0
 **/
@Data
public class RedConfirmOrderDto {
    private String accountType;

    private BigDecimal amountWithTax;

    private BigDecimal amountWithoutTax;

    private Long applyDate;

    private String applyReason;

    private String applyStatus;

    private String applyUser;

    private String buyerGroupId;

    private String buyerName;

    private String buyerNo;

    private String buyerTaxNo;

    private Long createTime;

    private String createUserId;

    private String customerNo;

    private String customerSerialNo;

    private BigDecimal deduction;

    private String excisePurpose;

    private String inAccountStatus;

    private String invoiceNo;

    private Integer issueStatus;

    private BigDecimal originalAmountWithTax;

    private BigDecimal originalAmountWithoutTax;

    private String originalInvoiceNo;

    private String originalInvoiceType;

    private String originalPaperInvoiceCode;

    private String originalPaperInvoiceNo;

    private BigDecimal originalTaxAmount;

    private BigDecimal priceMethod;

    private String processRemark;

    private Integer processStatus;

    private Integer redLetterFrom;

    private String redLetterNumber;

    private Integer redLetterOrigin;

    private Integer saleListFileFlag;

    private Long sellerGroupId;

    private String sellerName;

    private String sellerNo;

    private String sellerTaxNo;

    private String source;

    private List<String> specialAdditions;

    private Integer specialInvoiceFlag;

    private Integer specialInvoiceReason;

    private BigDecimal taxAmount;

    private BigDecimal taxRate;

    private Long updateTime;
    
    private String updateUserId;

    private String vatPurpose;

    private List<RedConfirmOrderDetailDto> details;
}
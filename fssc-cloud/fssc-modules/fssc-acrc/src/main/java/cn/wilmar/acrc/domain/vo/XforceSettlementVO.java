package cn.wilmar.acrc.domain.vo;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: XforceSettlementVO
 * @Description: 财务基础数据-结算单
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 13:53
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 13:53
 * @Comments: 云砺推送结算单信息
 * @version: V1.0
 */
@ApiModel(value = "财务基础数据-结算单", description = "结算单信息")
@Data
public class XforceSettlementVO extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("销方销售组织编码")
    @Alias("sSalesOrganizationCode")
    @JsonProperty("sSalesOrganizationCode")
    private String sSalesOrganizationCode;

    @ApiModelProperty("销方销售组织名称")
    @Alias("sSalesOrganizationName")
    @JsonProperty("sSalesOrganizationName")
    private String sSalesOrganizationName;

    @ApiModelProperty("销售公司编码")
    @Alias("sCompanyCode")
    @JsonProperty("sCompanyCode")
    private String sCompanyCode;

    @ApiModelProperty("销售公司名称")
    @Alias("sCompanyName")
    @JsonProperty("sCompanyName")
    private String sCompanyName;

    @ApiModelProperty("关联商超账号")
    @Alias("collectionAccount")
    @JsonProperty("collectionAccount")
    private String collectionAccount;

    @ApiModelProperty("零售商编码")
    @Alias("purchaseRetailerId")
    @JsonProperty("purchaseRetailerId")
    private String purchaseRetailerId;

    @ApiModelProperty("零售商描述")
    @Alias("purchaseRetailerName")
    @JsonProperty("purchaseRetailerName")
    private String purchaseRetailerName;

    @ApiModelProperty("业务Id")
    @Alias("pBusinessId")
    @JsonProperty("pBusinessId")
    private String pBusinessId;

    @ApiModelProperty("数据MD5")
    @Alias("pDataMD5")
    @JsonProperty("pDataMD5")
    private String pDataMD5;

    @ApiModelProperty("版本号")
    @Alias("versionNo")
    @JsonProperty("versionNo")
    private String versionNo;

    @ApiModelProperty("单据转换状态")
    @Alias("transState")
    @JsonProperty("transState")
    private String transState;

    @ApiModelProperty("删除标记")
    @Alias("pDeleteFlag")
    @JsonProperty("pDeleteFlag")
    private boolean pDeleteFlag;

    @ApiModelProperty("采集时间")
    @Alias("collectionDate")
    @JsonProperty("collectionDate")
    private Date collectionDate;

    @ApiModelProperty("结算单编号")
    @Alias("settlementNo")
    @JsonProperty("settlementNo")
    private String settlementNo;

    @ApiModelProperty("关联付款单号")
    @Alias("refPaymentNo")
    @JsonProperty("refPaymentNo")
    private String refPaymentNo;

    @ApiModelProperty("业态编码")
    @Alias("purchaseBusinessTypeNo")
    @JsonProperty("purchaseBusinessTypeNo")
    private String purchaseBusinessTypeNo;

    @ApiModelProperty("业态名称")
    @Alias("purchaseBusinessTypeName")
    @JsonProperty("purchaseBusinessTypeName")
    private String purchaseBusinessTypeName;

    @ApiModelProperty("区域编码")
    @Alias("regionCode")
    @JsonProperty("regionCode")
    private String regionCode;

    @ApiModelProperty("区域名称")
    @Alias("regionName")
    @JsonProperty("regionName")
    private String regionName;

    @ApiModelProperty("购方门店编码")
    @Alias("purchaseStoreCode")
    @JsonProperty("purchaseStoreCode")
    private String purchaseStoreCode;

    @ApiModelProperty("购方门店GLN")
    @Alias("purchaseStoreGLN")
    @JsonProperty("purchaseStoreGLN")
    private String purchaseStoreGLN;

    @ApiModelProperty("购方门店名称")
    @Alias("purchaseStoreName")
    @JsonProperty("purchaseStoreName")
    private String purchaseStoreName;

    @ApiModelProperty("单据类型")
    @Alias("documentType")
    @JsonProperty("documentType")
    private String documentType;

    @ApiModelProperty("单据状态")
    @Alias("documentStatus")
    @JsonProperty("documentStatus")
    private String documentStatus;

    @ApiModelProperty("开票状态")
    @Alias("invoiceStatus")
    @JsonProperty("invoiceStatus")
    private String invoiceStatus;

    @ApiModelProperty("审核状态")
    @Alias("approveStatus")
    @JsonProperty("approveStatus")
    private String approveStatus;

    @ApiModelProperty("付款状态")
    @Alias("paymentStatus")
    @JsonProperty("paymentStatus")
    private String paymentStatus;

    @ApiModelProperty("核销状态")
    @Alias("verifyStatus")
    @JsonProperty("verifyStatus")
    private String verifyStatus;

    @ApiModelProperty("销方公司编码")
    @Alias("sellerCompanyCode")
    @JsonProperty("sellerCompanyCode")
    private String sellerCompanyCode;

    @ApiModelProperty("销方公司名称")
    @Alias("sellerCompanyName")
    @JsonProperty("sellerCompanyName")
    private String sellerCompanyName;

    @ApiModelProperty("销方编码")
    @Alias("sellerCode")
    @JsonProperty("sellerCode")
    private String sellerCode;

    @ApiModelProperty("销方名称")
    @Alias("sellerName")
    @JsonProperty("sellerName")
    private String sellerName;

    @ApiModelProperty("账扣金额(含税)")
    @Alias("debitAmt")
    @JsonProperty("debitAmt")
    private BigDecimal debitAmt;

    @ApiModelProperty("票扣金额(含税)")
    @Alias("invoicedDeductionAmt")
    @JsonProperty("invoicedDeductionAmt")
    private BigDecimal invoicedDeductionAmt;

    @ApiModelProperty("应付金额(含税)")
    @Alias("payableAmtWithTax")
    @JsonProperty("payableAmtWithTax")
    private BigDecimal payableAmtWithTax;

    @ApiModelProperty("价内折扣总金额（含税）")
    @Alias("innerDiscountWithTax")
    @JsonProperty("innerDiscountWithTax")
    private BigDecimal innerDiscountWithTax;

    @ApiModelProperty("价内折扣总金额（不含税）")
    @Alias("innerDiscountWithoutTax")
    @JsonProperty("innerDiscountWithoutTax")
    private BigDecimal innerDiscountWithoutTax;

    @ApiModelProperty("价外折扣总金额（含税）")
    @Alias("outterDiscountWithTax")
    @JsonProperty("outterDiscountWithTax")
    private BigDecimal outterDiscountWithTax;

    @ApiModelProperty("价外折扣不含税总金额（不含税）")
    @Alias("outterDiscountWithoutTax")
    @JsonProperty("outterDiscountWithoutTax")
    private BigDecimal outterDiscountWithoutTax;

    @ApiModelProperty("总金额（含税）")
    @Alias("totalAmtWithTax")
    @JsonProperty("totalAmtWithTax")
    private BigDecimal totalAmtWithTax;

    @ApiModelProperty("总金额（不含税）")
    @Alias("totalAmtWithoutTax")
    @JsonProperty("totalAmtWithoutTax")
    private BigDecimal totalAmtWithoutTax;

    @ApiModelProperty("总税额")
    @Alias("totalAmtTax")
    @JsonProperty("totalAmtTax")
    private BigDecimal totalAmtTax;

    @ApiModelProperty("建议开票金额（含税）")
    @Alias("sujestInvoicedAmtWithTax")
    @JsonProperty("sujestInvoicedAmtWithTax")
    private BigDecimal sujestInvoicedAmtWithTax;

    @ApiModelProperty("建议开票金额（不含税）")
    @Alias("sujestInvoicedAmtWithoutTax")
    @JsonProperty("sujestInvoicedAmtWithoutTax")
    private BigDecimal sujestInvoicedAmtWithoutTax;

    @ApiModelProperty("建议开票税额")
    @Alias("sujestInvoicedTax")
    @JsonProperty("sujestInvoicedTax")
    private BigDecimal sujestInvoicedTax;

    @ApiModelProperty("实收发票金额（含税）")
    @Alias("invoicedAmtWithTax")
    @JsonProperty("invoicedAmtWithTax")
    private BigDecimal invoicedAmtWithTax;

    @ApiModelProperty("费用总金额（含税）")
    @Alias("expAmtWithTax")
    @JsonProperty("expAmtWithTax")
    private BigDecimal expAmtWithTax;

    @ApiModelProperty("费用总金额（不含税）")
    @Alias("expAmtWithoutTax")
    @JsonProperty("expAmtWithoutTax")
    private BigDecimal expAmtWithoutTax;

    @ApiModelProperty("货款（含税）")
    @Alias("goodsAmtWithTax")
    @JsonProperty("goodsAmtWithTax")
    private BigDecimal goodsAmtWithTax;

    @ApiModelProperty("货款（不含税）")
    @Alias("goodsAmtWithoutTax")
    @JsonProperty("goodsAmtWithoutTax")
    private BigDecimal goodsAmtWithoutTax;

    @ApiModelProperty("货款税额")
    @Alias("goodsAmtTax")
    @JsonProperty("goodsAmtTax")
    private BigDecimal goodsAmtTax;

    @ApiModelProperty("结算日期")
    @Alias("settlementDate")
    @JsonProperty("settlementDate")
    private Date settlementDate;

    @ApiModelProperty("结算日期从")
    @Alias("settlementDateFrom")
    @JsonProperty("settlementDateFrom")
    private Date settlementDateFrom;

    @ApiModelProperty("结算日期至")
    @Alias("settlementDateTo")
    @JsonProperty("settlementDateTo")
    private Date settlementDateTo;

    @ApiModelProperty("制单日期")
    @Alias("creationDate")
    @JsonProperty("creationDate")
    private Date creationDate;

    @ApiModelProperty("审核日期")
    @Alias("approveDate")
    @JsonProperty("approveDate")
    private Date approveDate;

    @ApiModelProperty("制单人")
    @Alias("createdBy")
    @JsonProperty("createdBy")
    private String createdBy;

    @ApiModelProperty("审核人")
    @Alias("approvedBy")
    @JsonProperty("approvedBy")
    private String approvedBy;

    @ApiModelProperty("开票数据确认人")
    @Alias("invoiceConfirmBy")
    @JsonProperty("invoiceConfirmBy")
    private String invoiceConfirmBy;

    @ApiModelProperty("开票数据确认时间")
    @Alias("invoiceConfirmTime")
    @JsonProperty("invoiceConfirmTime")
    private Date invoiceConfirmTime;

    @ApiModelProperty("发票录入人")
    @Alias("invoiceCreatedBy")
    @JsonProperty("invoiceCreatedBy")
    private String invoiceCreatedBy;

    @ApiModelProperty("发票录入时间")
    @Alias("invoiceCreatedTime")
    @JsonProperty("invoiceCreatedTime")
    private Date invoiceCreatedTime;

    @ApiModelProperty("币种编码")
    @Alias("currencyCode")
    @JsonProperty("currencyCode")
    private String currencyCode;

    @ApiModelProperty("币种")
    @Alias("currency")
    @JsonProperty("currency")
    private String currency;

    @ApiModelProperty("结算方式编码")
    @Alias("settlementCode")
    @JsonProperty("settlementCode")
    private String settlementCode;

    @ApiModelProperty("结算方式名称")
    @Alias("settlementName")
    @JsonProperty("settlementName")
    private String settlementName;

    @ApiModelProperty("付款条件编码")
    @Alias("payCondtCode")
    @JsonProperty("payCondtCode")
    private String payCondtCode;

    @ApiModelProperty("付款条件名称")
    @Alias("payCondtName")
    @JsonProperty("payCondtName")
    private String payCondtName;

    @ApiModelProperty("计划付款日期")
    @Alias("schedulePayDate")
    @JsonProperty("schedulePayDate")
    private Date schedulePayDate;

    @ApiModelProperty("合同号")
    @Alias("contractNo")
    @JsonProperty("contractNo")
    private String contractNo;

    @ApiModelProperty("实际付款日期")
    @Alias("payDate")
    @JsonProperty("payDate")
    private Date payDate;

    @ApiModelProperty("实际付款金额（含税）")
    @Alias("payAmtWithTax")
    @JsonProperty("payAmtWithTax")
    private BigDecimal payAmtWithTax;

    @ApiModelProperty("备注")
    @Alias("remark")
    @JsonProperty("remark")
    private String remark;

    @ApiModelProperty("往期结算单列表")
    @Alias("previousSettlementList")
    @JsonProperty("previousSettlementList")
    private String previousSettlementList;

    @ApiModelProperty("虚拟结算单标识")
    @Alias("pInventedFlag")
    @JsonProperty("pInventedFlag")
    private BigDecimal pInventedFlag;

    @ApiModelProperty("包含结算单开票明细标识")
    @Alias("pIncloudInvoiceDetailFlag")
    @JsonProperty("pIncloudInvoiceDetailFlag")
    private BigDecimal pIncloudInvoiceDetailFlag;

    @ApiModelProperty("自定义字段1")
    @Alias("attribute1")
    @JsonProperty("attribute1")
    private String attribute1;

    @ApiModelProperty("自定义字段2")
    @Alias("attribute2")
    @JsonProperty("attribute2")
    private String attribute2;

    @ApiModelProperty("自定义字段3")
    @Alias("attribute3")
    @JsonProperty("attribute3")
    private String attribute3;

    @ApiModelProperty("签章状态")
    @Alias("signatureStatus")
    @JsonProperty("signatureStatus")
    private String signatureStatus;

    @ApiModelProperty("签章时间")
    @Alias("signatureTime")
    @JsonProperty("signatureTime")
    private Date signatureTime;

    @ApiModelProperty("签章类型")
    @Alias("signatureType")
    @JsonProperty("signatureType")
    private String signatureType;

    @ApiModelProperty("退货总金额（含税）")
    @Alias("rtvAmtWithTax")
    @JsonProperty("rtvAmtWithTax")
    private BigDecimal rtvAmtWithTax;

    @ApiModelProperty("退货总金额（不含税）")
    @Alias("rtvAmtWithoutTax")
    @JsonProperty("rtvAmtWithoutTax")
    private BigDecimal rtvAmtWithoutTax;

    @ApiModelProperty("调整金额（含税）")
    @Alias("adjAmtWithTax")
    @JsonProperty("adjAmtWithTax")
    private BigDecimal adjAmtWithTax;

    @ApiModelProperty("调整金额（不含税）")
    @Alias("adjAmtWithoutTax")
    @JsonProperty("adjAmtWithoutTax")
    private BigDecimal adjAmtWithoutTax;

    @Alias("rrItem")
    @JsonProperty("rrItem")
    @ApiModelProperty(value = "结算单-收退货单据")
    private List<XforceSettlementReceiptReturnVO> rrList;

    @Alias("expenseItem")
    @JsonProperty("expenseItem")
    @ApiModelProperty(value = "结算单-费用明细")
    private List<XforceSettlementExpenseVO> expenseList;

    @Alias("billingItem")
    @JsonProperty("billingItem")
    @ApiModelProperty(value = "结算单-开票明细")
    private List<XforceSettlementBillingVO> billingList;

    @Alias("invoiceItem")
    @JsonProperty("invoiceItem")
    @ApiModelProperty(value = "结算单-发票清单")
    private List<XforceSettlementInvoiceVO> invoiceList;

}

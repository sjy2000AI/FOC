package cn.wilmar.acrc.domain.vo;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: XforceExpenseVO
 * @Description: 财务基础数据-费用单
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 10:45
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 10:45
 * @Comments: 云砺推送费用单信息
 * @version: V1.0
 */
@ApiModel(value = "财务基础数据-费用单", description = "费用单信息")
@Data
public class XforceExpenseVO extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "售达方编码")
    @Alias("sSoldToCode")
    @JsonProperty("sSoldToCode")
    private String sSoldToCode;

    @ApiModelProperty(value = "售达方名称")
    @Alias("sSoldToName")
    @JsonProperty("sSoldToName")
    private String sSoldToName;

    @ApiModelProperty(value = "送达方编码")
    @Alias("sShipToCode")
    @JsonProperty("sShipToCode")
    private String sShipToCode;

    @ApiModelProperty(value = "送达方名称")
    @Alias("sShipToName")
    @JsonProperty("sShipToName")
    private String sShipToName;

    @ApiModelProperty(value = "销售公司编码")
    @Alias("sCompanyCode")
    @JsonProperty("sCompanyCode")
    private String sCompanyCode;

    @ApiModelProperty(value = "销售公司名称")
    @Alias("sCompanyName")
    @JsonProperty("sCompanyName")
    private String sCompanyName;

    @ApiModelProperty(value = "销售组织编码")
    @Alias("sSalesOrganizationCode")
    @JsonProperty("sSalesOrganizationCode")
    private String sSalesOrganizationCode;

    @ApiModelProperty(value = "销售组织名称")
    @Alias("sSalesOrganizationName")
    @JsonProperty("sSalesOrganizationName")
    private String sSalesOrganizationName;

    @ApiModelProperty(value = "销方商品名称")
    @Alias("sItemDesc")
    @JsonProperty("sItemDesc")
    private String sItemDesc;

    @ApiModelProperty(value = "销方商品编码")
    @Alias("sItemCode")
    @JsonProperty("sItemCode")
    private String sItemCode;

    @ApiModelProperty(value = "销方商品条码")
    @Alias("sBarcode")
    @JsonProperty("sBarcode")
    private String sBarcode;

    @ApiModelProperty(value = "销方批量包装规格")
    @Alias("sPackageSize")
    @JsonProperty("sPackageSize")
    private String sPackageSize;

    @ApiModelProperty(value = "销方批量包装数量")
    @Alias("sPackageQty")
    @JsonProperty("sPackageQty")
    private BigDecimal sPackageQty;

    @ApiModelProperty(value = "销方批量包装单价（不含税）")
    @Alias("sPackageUnitPriceWithoutTax")
    @JsonProperty("sPackageUnitPriceWithoutTax")
    private BigDecimal sPackageUnitPriceWithoutTax;

    @ApiModelProperty(value = "销方批量包装单价（含税）")
    @Alias("sPackageUnitPriceWithTax")
    @JsonProperty("sPackageUnitPriceWithTax")
    private BigDecimal sPackageUnitPriceWithTax;

    @ApiModelProperty(value = "销方单据单位")
    @Alias("sUnit")
    @JsonProperty("sUnit")
    private String sUnit;

    @ApiModelProperty(value = "销方单据单位数量")
    @Alias("sQty")
    @JsonProperty("sQty")
    private BigDecimal sQty;

    @ApiModelProperty(value = "销方单价（不含税）")
    @Alias("sUnitPriceWithoutTax")
    @JsonProperty("sUnitPriceWithoutTax")
    private BigDecimal sUnitPriceWithoutTax;

    @ApiModelProperty(value = "销方单价（含税）")
    @Alias("sUnitPriceWithTax")
    @JsonProperty("sUnitPriceWithTax")
    private BigDecimal sUnitPriceWithTax;

    @ApiModelProperty(value = "销方金额（含税）")
    @Alias("sAmountWithTax")
    @JsonProperty("sAmountWithTax")
    private BigDecimal sAmountWithTax;

    @ApiModelProperty(value = "销方金额（不含税）")
    @Alias("sAmountWithoutTax")
    @JsonProperty("sAmountWithoutTax")
    private BigDecimal sAmountWithoutTax;

    @ApiModelProperty(value = "销方税率")
    @Alias("sTaxRate")
    @JsonProperty("sTaxRate")
    private BigDecimal sTaxRate;

    @ApiModelProperty(value = "关联商超账号")
    @Alias("collectionAccount")
    @JsonProperty("collectionAccount")
    private String collectionAccount;

    @ApiModelProperty(value = "零售商编码")
    @Alias("purchaseRetailerId")
    @JsonProperty("purchaseRetailerId")
    private String purchaseRetailerId;

    @ApiModelProperty(value = "零售商描述")
    @Alias("purchaseRetailerName")
    @JsonProperty("purchaseRetailerName")
    private String purchaseRetailerName;

    @ApiModelProperty(value = "行业务ID")
    @Alias("pBusinessLineId")
    @JsonProperty("pBusinessLineId")
    private String pBusinessLineId;

    @ApiModelProperty(value = "行数据MD5")
    @Alias("pDataLineMD5")
    @JsonProperty("pDataLineMD5")
    private String pDataLineMD5;

    @ApiModelProperty(value = "单据转换状态")
    @Alias("transState")
    @JsonProperty("transState")
    private Integer transState;

    @ApiModelProperty(value = "删除标记")
    @Alias("pDeleteFlag")
    @JsonProperty("pDeleteFlag")
    private Boolean pDeleteFlag;

    @ApiModelProperty(value = "业务Id")
    @Alias("pBusinessId")
    @JsonProperty("pBusinessId")
    private String pBusinessId;

    @ApiModelProperty(value = "版本号")
    @Alias("versionNo")
    @JsonProperty("versionNo")
    private String versionNo;

    @ApiModelProperty(value = "采集时间")
    @Alias("collectionDate")
    @JsonProperty("collectionDate")
    private Date collectionDate;

    @ApiModelProperty(value = "结算单编号")
    @Alias("settlementNo")
    @JsonProperty("settlementNo")
    private String settlementNo;

    @ApiModelProperty(value = "结算单子单号")
    @Alias("settlementSubNo")
    @JsonProperty("settlementSubNo")
    private String settlementSubNo;

    @ApiModelProperty(value = "付款单号")
    @Alias("paymentNo")
    @JsonProperty("paymentNo")
    private String paymentNo;

    @ApiModelProperty(value = "费用单号")
    @Alias("expenseDocumentNo")
    @JsonProperty("expenseDocumentNo")
    private String expenseDocumentNo;

    @ApiModelProperty(value = "手工单号")
    @Alias("manualDocumentNo")
    @JsonProperty("manualDocumentNo")
    private String manualDocumentNo;

    @ApiModelProperty(value = "来源往期结算单号")
    @Alias("previousSettlementNo")
    @JsonProperty("previousSettlementNo")
    private String previousSettlementNo;

    @ApiModelProperty(value = "序号")
    @Alias("lineNo")
    @JsonProperty("lineNo")
    private String lineNo;

    @ApiModelProperty(value = "费用单类型")
    @Alias("documentType")
    @JsonProperty("documentType")
    private String documentType;

    @ApiModelProperty(value = "费用单类型名称")
    @Alias("documentTypeName")
    @JsonProperty("documentTypeName")
    private String documentTypeName;

    @ApiModelProperty(value = "业态编码")
    @Alias("purchaseBusinessTypeNo")
    @JsonProperty("purchaseBusinessTypeNo")
    private String purchaseBusinessTypeNo;

    @ApiModelProperty(value = "业态名称")
    @Alias("purchaseBusinessTypeName")
    @JsonProperty("purchaseBusinessTypeName")
    private String purchaseBusinessTypeName;

    @ApiModelProperty(value = "区域编码")
    @Alias("regionCode")
    @JsonProperty("regionCode")
    private String regionCode;

    @ApiModelProperty(value = "区域名称")
    @Alias("regionName")
    @JsonProperty("regionName")
    private String regionName;

    @ApiModelProperty(value = "门店编码")
    @Alias("purchaseStoreCode")
    @JsonProperty("purchaseStoreCode")
    private String purchaseStoreCode;

    @ApiModelProperty(value = "门店GLN")
    @Alias("purchaseStoreGLN")
    @JsonProperty("purchaseStoreGLN")
    private String purchaseStoreGLN;

    @ApiModelProperty(value = "门店名称")
    @Alias("purchaseStoreName")
    @JsonProperty("purchaseStoreName")
    private String purchaseStoreName;

    @ApiModelProperty(value = "销方编码")
    @Alias("sellerCode")
    @JsonProperty("sellerCode")
    private String sellerCode;

    @ApiModelProperty(value = "销方名称")
    @Alias("sellerName")
    @JsonProperty("sellerName")
    private String sellerName;

    @ApiModelProperty(value = "税率")
    @Alias("taxRate")
    @JsonProperty("taxRate")
    private BigDecimal taxRate;

    @ApiModelProperty(value = "费用代码")
    @Alias("expenseType")
    @JsonProperty("expenseType")
    private String expenseType;

    @ApiModelProperty(value = "费用名称")
    @Alias("expenseName")
    @JsonProperty("expenseName")
    private String expenseName;


    @ApiModelProperty(value = "费用单汇总金额（含税）")
    @Alias("expSumAmtWithTax")
    @JsonProperty("expSumAmtWithTax")
    private BigDecimal expSumAmtWithTax;

    @ApiModelProperty(value = "费用单汇总金额（不含税）")
    @Alias("expSumAmtWithoutTax")
    @JsonProperty("expSumAmtWithoutTax")
    private BigDecimal expSumAmtWithoutTax;

    @ApiModelProperty(value = "费用单汇总税额")
    @Alias("expSumTaxAmt")
    @JsonProperty("expSumTaxAmt")
    private BigDecimal expSumTaxAmt;

    @ApiModelProperty(value = "结算单汇总金额（含税）")
    @Alias("settlementSumAmtWithTax")
    @JsonProperty("settlementSumAmtWithTax")
    private BigDecimal settlementSumAmtWithTax;

    @ApiModelProperty(value = "结算单汇总金额（不含税）")
    @Alias("settlementSumAmtWithoutTax")
    @JsonProperty("settlementSumAmtWithoutTax")
    private BigDecimal settlementSumAmtWithoutTax;

    @ApiModelProperty(value = "结算单汇总税额")
    @Alias("settlementSumTaxAmt")
    @JsonProperty("settlementSumTaxAmt")
    private BigDecimal settlementSumTaxAmt;

    @ApiModelProperty(value = "付款单汇总金额（含税）")
    @Alias("paySumAmtWithTax")
    @JsonProperty("paySumAmtWithTax")
    private BigDecimal paySumAmtWithTax;

    @ApiModelProperty(value = "付款单汇总金额（不含税）")
    @Alias("paySumAmtWithoutTax")
    @JsonProperty("paySumAmtWithoutTax")
    private BigDecimal paySumAmtWithoutTax;

    @ApiModelProperty(value = "付款单汇总税额")
    @Alias("paySumTaxAmt")
    @JsonProperty("paySumTaxAmt")
    private BigDecimal paySumTaxAmt;

    @ApiModelProperty(value = "费用金额（含税）")
    @Alias("expenseAmtWithTax")
    @JsonProperty("expenseAmtWithTax")
    private BigDecimal expenseAmtWithTax;

    @ApiModelProperty(value = "费用金额（不含税）")
    @Alias("expenseAmtWithoutTax")
    @JsonProperty("expenseAmtWithoutTax")
    private BigDecimal expenseAmtWithoutTax;

    @ApiModelProperty(value = "费用税额")
    @Alias("expenseTaxAmt")
    @JsonProperty("expenseTaxAmt")
    private BigDecimal expenseTaxAmt;

    @ApiModelProperty(value = "销售金额（含税）")
    @Alias("salesAmtWithTax")
    @JsonProperty("salesAmtWithTax")
    private BigDecimal salesAmtWithTax;

    @ApiModelProperty(value = "销售金额（不含税）")
    @Alias("salesAmtWithoutTax")
    @JsonProperty("salesAmtWithoutTax")
    private BigDecimal salesAmtWithoutTax;

    @ApiModelProperty(value = "费用说明")
    @Alias("expenseDesc")
    @JsonProperty("expenseDesc")
    private String expenseDesc;

    @ApiModelProperty(value = "采购日期")
    @Alias("poDate")
    @JsonProperty("poDate")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date poDate;

    @ApiModelProperty(value = "业务发生日期")
    @Alias("businessOccurrenceDate")
    @JsonProperty("businessOccurrenceDate")
    private Date businessOccurrenceDate;

    @ApiModelProperty(value = "结算日期")
    @Alias("settlementDate")
    @JsonProperty("settlementDate")
    private Date settlementDate;

    @ApiModelProperty(value = "付款方式")
    @Alias("paymentMethod")
    @JsonProperty("paymentMethod")
    private String paymentMethod;

    @ApiModelProperty(value = "合同号")
    @Alias("contractNo")
    @JsonProperty("contractNo")
    private String contractNo;

    @ApiModelProperty(value = "协议单号")
    @Alias("protocolNo")
    @JsonProperty("protocolNo")
    private String protocolNo;

    @ApiModelProperty(value = "品类编码")
    @Alias("categoryCode")
    @JsonProperty("categoryCode")
    private String categoryCode;

    @ApiModelProperty(value = "品类名称")
    @Alias("categoryDesc")
    @JsonProperty("categoryDesc")
    private String categoryDesc;

    @ApiModelProperty(value = "商品编码")
    @Alias("itemCode")
    @JsonProperty("itemCode")
    private String itemCode;

    @ApiModelProperty(value = "商品条码")
    @Alias("barcode")
    @JsonProperty("barcode")
    private String barcode;

    @ApiModelProperty(value = "商品名称")
    @Alias("itemDesc")
    @JsonProperty("itemDesc")
    private String itemDesc;

    @ApiModelProperty(value = "规格")
    @Alias("standards")
    @JsonProperty("standards")
    private String standards;

    @ApiModelProperty(value = "税收分类编码")
    @Alias("goodsTaxNo")
    @JsonProperty("goodsTaxNo")
    private String goodsTaxNo;

    @ApiModelProperty(value = "单据单位")
    @Alias("unit")
    @JsonProperty("unit")
    private String unit;

    @ApiModelProperty(value = "单据数量")
    @Alias("qty")
    @JsonProperty("qty")
    private BigDecimal qty;

    @ApiModelProperty(value = "备注")
    @Alias("remark")
    @JsonProperty
    private String remark;

    @ApiModelProperty(value = "自定义字段1")
    @Alias("attribute1")
    @JsonProperty("attribute1")
    private String attribute1;

    @ApiModelProperty(value = "自定义字段2")
    @Alias("attribute2")
    @JsonProperty("attribute2")
    private String attribute2;

    @ApiModelProperty(value = "自定义字段3")
    @Alias("attribute3")
    @JsonProperty("attribute3")
    private String attribute3;

    @ApiModelProperty(value = "采购单价（含税）")
    @Alias("purchasePriceWithTax")
    @JsonProperty("purchasePriceWithTax")
    private BigDecimal purchasePriceWithTax;

    @ApiModelProperty(value = "采购单价（不含税）")
    @Alias("purchasePriceWithoutTax")
    @JsonProperty("purchasePriceWithoutTax")
    private BigDecimal purchasePriceWithoutTax;

    @ApiModelProperty(value = "补差价（含税）")
    @Alias("adjustmentPriceWithTax")
    @JsonProperty("adjustmentPriceWithTax")
    private BigDecimal adjustmentPriceWithTax;

    @ApiModelProperty(value = "补差价（不含税）")
    @Alias("adjustmentPriceWithoutTax")
    @JsonProperty("adjustmentPriceWithoutTax")
    private BigDecimal adjustmentPriceWithoutTax;
}

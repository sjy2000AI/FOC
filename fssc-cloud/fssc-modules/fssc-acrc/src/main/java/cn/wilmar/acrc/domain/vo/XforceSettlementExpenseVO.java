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
 * @ClassName: XforceSettlementExpenseVO
 * @Description: 财务基础数据-结算单费用明细
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 13:53
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 13:53
 * @Comments: 云砺推送结算单费用明细信息
 * @version: V1.0
 */
@ApiModel(value = "财务基础数据-结算单费用明细", description = "结算单费用明细信息")
@Data
public class XforceSettlementExpenseVO extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("售达方编码")
    @Alias("sSoldToCode")
    @JsonProperty("sSoldToCode")
    private String sSoldToCode;

    @ApiModelProperty("售达方名称")
    @Alias("sSoldToName")
    @JsonProperty("sSoldToName")
    private String sSoldToName;

    @ApiModelProperty("送达方编码")
    @Alias("sShipToCode")
    @JsonProperty("sShipToCode")
    private String sShipToCode;

    @ApiModelProperty("送达方名称")
    @Alias("sShipToName")
    @JsonProperty("sShipToName")
    private String sShipToName;

    @ApiModelProperty("销售公司编码")
    @Alias("sCompanyCode")
    @JsonProperty("sCompanyCode")
    private String sCompanyCode;

    @ApiModelProperty("销售公司名称")
    @Alias("sCompanyName")
    @JsonProperty("sCompanyName")
    private String sCompanyName;

    @ApiModelProperty("销售组织编码")
    @Alias("sSalesOrganizationCode")
    @JsonProperty("sSalesOrganizationCode")
    private String sSalesOrganizationCode;

    @ApiModelProperty("销售组织名称")
    @Alias("sSalesOrganizationName")
    @JsonProperty("sSalesOrganizationName")
    private String sSalesOrganizationName;

    @ApiModelProperty("销方商品名称")
    @Alias("sItemDesc")
    @JsonProperty("sItemDesc")
    private String sItemDesc;

    @ApiModelProperty("销方商品编码")
    @Alias("sItemCode")
    @JsonProperty("sItemCode")
    private String sItemCode;

    @ApiModelProperty("销方商品条码")
    @Alias("sBarcode")
    @JsonProperty("sBarcode")
    private String sBarcode;

    @ApiModelProperty("销方批量包装规格")
    @Alias("sPackageSize")
    @JsonProperty("sPackageSize")
    private String sPackageSize;

    @ApiModelProperty("销方批量包装数量")
    @Alias("sPackageQty")
    @JsonProperty("sPackageQty")
    private BigDecimal sPackageQty;

    @ApiModelProperty("销方批量包装单价（不含税）")
    @Alias("sPackageUnitPriceWithoutTax")
    @JsonProperty("sPackageUnitPriceWithoutTax")
    private BigDecimal sPackageUnitPriceWithoutTax;

    @ApiModelProperty("销方批量包装单价（含税）")
    @Alias("sPackageUnitPriceWithTax")
    @JsonProperty("sPackageUnitPriceWithTax")
    private BigDecimal sPackageUnitPriceWithTax;

    @ApiModelProperty("销方单据单位")
    @Alias("sUnit")
    @JsonProperty("sUnit")
    private String sUnit;

    @ApiModelProperty("销方单据单位数量")
    @Alias("sQty")
    @JsonProperty("sQty")
    private BigDecimal sQty;

    @ApiModelProperty("销方单价（不含税）")
    @Alias("sUnitPriceWithoutTax")
    @JsonProperty("sUnitPriceWithoutTax")
    private BigDecimal sUnitPriceWithoutTax;

    @ApiModelProperty("销方单价（含税）")
    @Alias("sUnitPriceWithTax")
    @JsonProperty("sUnitPriceWithTax")
    private BigDecimal sUnitPriceWithTax;

    @ApiModelProperty("销方金额（含税）")
    @Alias("sAmountWithTax")
    @JsonProperty("sAmountWithTax")
    private BigDecimal sAmountWithTax;

    @ApiModelProperty("销方金额（不含税）")
    @Alias("sAmountWithoutTax")
    @JsonProperty("sAmountWithoutTax")
    private BigDecimal sAmountWithoutTax;

    @ApiModelProperty("销方税率")
    @Alias("sTaxRate")
    @JsonProperty("sTaxRate")
    private BigDecimal sTaxRate;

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

    @ApiModelProperty("行业务ID")
    @Alias("pBusinessLineId")
    @JsonProperty("pBusinessLineId")
    private String pBusinessLineId;

    @ApiModelProperty("行数据MD5")
    @Alias("pDataLineMD5")
    @JsonProperty("pDataLineMD5")
    private String pDataLineMD5;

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

    @ApiModelProperty("结算单编号")
    @Alias("settlementNo")
    @JsonProperty("settlementNo")
    private String settlementNo;

    @ApiModelProperty("结算单子单号")
    @Alias("settlementSubNo")
    @JsonProperty("settlementSubNo")
    private String settlementSubNo;

    @ApiModelProperty("付款单号")
    @Alias("paymentNo")
    @JsonProperty("paymentNo")
    private String paymentNo;

    @ApiModelProperty("费用单号")
    @Alias("expenseDocumentNo")
    @JsonProperty("expenseDocumentNo")
    private String expenseDocumentNo;

    @ApiModelProperty("手工单号")
    @Alias("manualDocumentNo")
    @JsonProperty("manualDocumentNo")
    private String manualDocumentNo;

    @ApiModelProperty("来源往期结算单号")
    @Alias("previousSettlementNo")
    @JsonProperty("previousSettlementNo")
    private String previousSettlementNo;

    @ApiModelProperty("序号")
    @Alias("lineNo")
    @JsonProperty("lineNo")
    private String lineNo;

    @ApiModelProperty("费用单类型")
    @Alias("documentType")
    @JsonProperty("documentType")
    private String documentType;

    @ApiModelProperty("费用单类型名称")
    @Alias("documentTypeName")
    @JsonProperty("documentTypeName")
    private String documentTypeName;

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

    @ApiModelProperty("门店编码")
    @Alias("purchaseStoreCode")
    @JsonProperty("purchaseStoreCode")
    private String purchaseStoreCode;

    @ApiModelProperty("门店GLN")
    @Alias("purchaseStoreGLN")
    @JsonProperty("purchaseStoreGLN")
    private String purchaseStoreGLN;

    @ApiModelProperty("门店名称")
    @Alias("purchaseStoreName")
    @JsonProperty("purchaseStoreName")
    private String purchaseStoreName;

    @ApiModelProperty("销方编码")
    @Alias("sellerCode")
    @JsonProperty("sellerCode")
    private String sellerCode;

    @ApiModelProperty("销方名称")
    @Alias("sellerName")
    @JsonProperty("sellerName")
    private String sellerName;

    @ApiModelProperty("税率")
    @Alias("taxRate")
    @JsonProperty("taxRate")
    private BigDecimal taxRate;

    @ApiModelProperty("费用代码")
    @Alias("expenseType")
    @JsonProperty("expenseType")
    private String expenseType;

    @ApiModelProperty("费用名称")
    @Alias("expenseName")
    @JsonProperty("expenseName")
    private String expenseName;

    @ApiModelProperty("费用单汇总金额（含税）")
    @Alias("expSumAmtWithTax")
    @JsonProperty("expSumAmtWithTax")
    private BigDecimal expSumAmtWithTax;

    @ApiModelProperty("费用单汇总金额（不含税）")
    @Alias("expSumAmtWithoutTax")
    @JsonProperty("expSumAmtWithoutTax")
    private BigDecimal expSumAmtWithoutTax;

    @ApiModelProperty("费用单汇总税额")
    @Alias("expSumTaxAmt")
    @JsonProperty("expSumTaxAmt")
    private BigDecimal expSumTaxAmt;

    @ApiModelProperty("结算单汇总金额（含税）")
    @Alias("settlementSumAmtWithTax")
    @JsonProperty("settlementSumAmtWithTax")
    private BigDecimal settlementSumAmtWithTax;

    @ApiModelProperty("结算单汇总金额（不含税）")
    @Alias("settlementSumAmtWithoutTax")
    @JsonProperty("settlementSumAmtWithoutTax")
    private BigDecimal settlementSumAmtWithoutTax;

    @ApiModelProperty("结算单汇总税额")
    @Alias("settlementSumTaxAmt")
    @JsonProperty("settlementSumTaxAmt")
    private BigDecimal settlementSumTaxAmt;

    @ApiModelProperty("付款单汇总金额（含税）")
    @Alias("paySumAmtWithTax")
    @JsonProperty("paySumAmtWithTax")
    private BigDecimal paySumAmtWithTax;

    @ApiModelProperty("付款单汇总金额（不含税）")
    @Alias("paySumAmtWithoutTax")
    @JsonProperty("paySumAmtWithoutTax")
    private BigDecimal paySumAmtWithoutTax;

    @ApiModelProperty("付款单汇总税额")
    @Alias("paySumTaxAmt")
    @JsonProperty("paySumTaxAmt")
    private BigDecimal paySumTaxAmt;

    @ApiModelProperty("费用金额（含税）")
    @Alias("expenseAmtWithTax")
    @JsonProperty("expenseAmtWithTax")
    private BigDecimal expenseAmtWithTax;

    @ApiModelProperty("费用金额（不含税）")
    @Alias("expenseAmtWithoutTax")
    @JsonProperty("expenseAmtWithoutTax")
    private BigDecimal expenseAmtWithoutTax;

    @ApiModelProperty("费用税额")
    @Alias("expenseTaxAmt")
    @JsonProperty("expenseTaxAmt")
    private BigDecimal expenseTaxAmt;

    @ApiModelProperty("销售金额（含税）")
    @Alias("salesAmtWithTax")
    @JsonProperty("salesAmtWithTax")
    private BigDecimal salesAmtWithTax;

    @ApiModelProperty("销售金额（不含税）")
    @Alias("salesAmtWithoutTax")
    @JsonProperty("salesAmtWithoutTax")
    private BigDecimal salesAmtWithoutTax;

    @ApiModelProperty("费用说明")
    @Alias("expenseDesc")
    @JsonProperty("expenseDesc")
    private String expenseDesc;

    @ApiModelProperty("采购日期")
    @Alias("poDate")
    @JsonProperty("poDate")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date poDate;

    @ApiModelProperty("业务发生日期")
    @Alias("businessOccurrenceDate")
    @JsonProperty("businessOccurrenceDate")
    private Date businessOccurrenceDate;

    @ApiModelProperty("结算日期")
    @Alias("settlementDate")
    @JsonProperty("settlementDate")
    private Date settlementDate;

    @ApiModelProperty("付款方式")
    @Alias("paymentMethod")
    @JsonProperty("paymentMethod")
    private String paymentMethod;

    @ApiModelProperty("合同号")
    @Alias("contractNo")
    @JsonProperty("contractNo")
    private String contractNo;

    @ApiModelProperty("协议单号")
    @Alias("protocolNo")
    @JsonProperty("protocolNo")
    private String protocolNo;

    @ApiModelProperty("品类编码")
    @Alias("categoryCode")
    @JsonProperty("categoryCode")
    private String categoryCode;

    @ApiModelProperty("品类名称")
    @Alias("categoryDesc")
    @JsonProperty("categoryDesc")
    private String categoryDesc;

    @ApiModelProperty("商品编码")
    @Alias("itemCode")
    @JsonProperty("itemCode")
    private String itemCode;

    @ApiModelProperty("商品条码")
    @Alias("barcode")
    @JsonProperty("barcode")
    private String barcode;

    @ApiModelProperty("商品名称")
    @Alias("itemDesc")
    @JsonProperty("itemDesc")
    private String itemDesc;

    @ApiModelProperty("规格")
    @Alias("standards")
    @JsonProperty("standards")
    private String standards;

    @ApiModelProperty("税收分类编码")
    @Alias("goodsTaxNo")
    @JsonProperty("goodsTaxNo")
    private String goodsTaxNo;

    @ApiModelProperty("单据单位")
    @Alias("unit")
    @JsonProperty("unit")
    private String unit;

    @ApiModelProperty("单据数量")
    @Alias("qty")
    @JsonProperty("qty")
    private BigDecimal qty;

    @ApiModelProperty("备注")
    @Alias("remark")
    @JsonProperty("remark")
    private String remark;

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

    @ApiModelProperty("采购单价（含税）")
    @Alias("purchasePriceWithTax")
    @JsonProperty("purchasePriceWithTax")
    private BigDecimal purchasePriceWithTax;

    @ApiModelProperty("采购单价（不含税）")
    @Alias("purchasePriceWithoutTax")
    @JsonProperty("purchasePriceWithoutTax")
    private BigDecimal purchasePriceWithoutTax;

    @ApiModelProperty("补差价（含税）")
    @Alias("adjustmentPriceWithTax")
    @JsonProperty("adjustmentPriceWithTax")
    private BigDecimal adjustmentPriceWithTax;

    @ApiModelProperty("补差价（不含税）")
    @Alias("adjustmentPriceWithoutTax")
    @JsonProperty("adjustmentPriceWithoutTax")
    private BigDecimal adjustmentPriceWithoutTax;
}

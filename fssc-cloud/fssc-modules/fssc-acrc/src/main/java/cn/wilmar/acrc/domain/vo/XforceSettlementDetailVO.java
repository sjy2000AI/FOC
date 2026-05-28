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

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: XforceSettlementDetailVO
 * @Description: 财务基础数据-结算单-收退货子明细
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 13:53
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 13:53
 * @Comments: 云砺推送结算单-收退货子明细信息
 * @version: V1.0
 */
@ApiModel(value = "财务基础数据-结算单-收退货子明细", description = "结算单-收退货子明细信息")
@Data
public class XforceSettlementDetailVO extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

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

    @ApiModelProperty("销方税率")
    @Alias("sTaxRate")
    @JsonProperty("sTaxRate")
    private BigDecimal sTaxRate;

    @ApiModelProperty("销方折扣率")
    @Alias("sDiscountRate")
    @JsonProperty("sDiscountRate")
    private BigDecimal sDiscountRate;

    @ApiModelProperty("销方金额（含税）")
    @Alias("sAmountWithTax")
    @JsonProperty("sAmountWithTax")
    private BigDecimal sAmountWithTax;

    @ApiModelProperty("销方金额（不含税）")
    @Alias("sAmountWithoutTax")
    @JsonProperty("sAmountWithoutTax")
    private BigDecimal sAmountWithoutTax;

    @ApiModelProperty("销方净金额（含税）")
    @Alias("sNetAmountWithTax")
    @JsonProperty("sNetAmountWithTax")
    private BigDecimal sNetAmountWithTax;

    @ApiModelProperty("销方净金额（不含税）")
    @Alias("sNetAmountWithoutTax")
    @JsonProperty("sNetAmountWithoutTax")
    private BigDecimal sNetAmountWithoutTax;

    @ApiModelProperty("序号")
    @Alias("lineNo")
    @JsonProperty("lineNo")
    private String lineNo;

    @ApiModelProperty("单据类型编码")
    @Alias("documentType")
    @JsonProperty("documentType")
    private String documentType;

    @ApiModelProperty("单据类型名称")
    @Alias("documentTypeName")
    @JsonProperty("documentTypeName")
    private String documentTypeName;

    @ApiModelProperty("单据编号")
    @Alias("documentNo")
    @JsonProperty("documentNo")
    private String documentNo;

    @ApiModelProperty("单据行号")
    @Alias("documentLineNo")
    @JsonProperty("documentLineNo")
    private String documentLineNo;

    @ApiModelProperty("行业务ID")
    @Alias("pBusinessLineId")
    @JsonProperty("pBusinessLineId")
    private String pBusinessLineId;

    @ApiModelProperty("行数据MD5")
    @Alias("pDataLineMD5")
    @JsonProperty("pDataLineMD5")
    private String pDataLineMD5;

    @ApiModelProperty("删除标记")
    @Alias("pDeleteFlag")
    @JsonProperty("pDeleteFlag")
    private boolean pDeleteFlag;

    @ApiModelProperty("关联采购订单号")
    @Alias("refPONo")
    @JsonProperty("refPONo")
    private String refPONo;

    @ApiModelProperty("来源往期结算单号")
    @Alias("previousSettlementNo")
    @JsonProperty("previousSettlementNo")
    private String previousSettlementNo;

    @ApiModelProperty("单据日期")
    @Alias("documentDate")
    @JsonProperty("documentDate")
    private Date documentDate;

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

    @ApiModelProperty("税收分类编码")
    @Alias("goodsTaxNo")
    @JsonProperty("goodsTaxNo")
    private String goodsTaxNo;

    @ApiModelProperty("批量包装规格")
    @Alias("packageSize")
    @JsonProperty("packageSize")
    private String packageSize;

    @ApiModelProperty("批量包装数量")
    @Alias("packageQty")
    @JsonProperty("packageQty")
    private BigDecimal packageQty;

    @ApiModelProperty("批量包装单位")
    @Alias("packageUnit")
    @JsonProperty("packageUnit")
    private String packageUnit;

    @ApiModelProperty("批量包装单价")
    @Alias("packageUnitPrice")
    @JsonProperty("packageUnitPrice")
    private BigDecimal packageUnitPrice;

    @ApiModelProperty("单据单位")
    @Alias("unit")
    @JsonProperty("unit")
    private String unit;

    @ApiModelProperty("单据单位描述")
    @Alias("unitDesc")
    @JsonProperty("unitDesc")
    private String unitDesc;

    @ApiModelProperty("单据数量")
    @Alias("qty")
    @JsonProperty("qty")
    private BigDecimal qty;

    @ApiModelProperty("单价（不含税）")
    @Alias("unitPriceWithoutTax")
    @JsonProperty("unitPriceWithoutTax")
    private BigDecimal unitPriceWithoutTax;

    @ApiModelProperty("单价（含税）")
    @Alias("unitPriceWithTax")
    @JsonProperty("unitPriceWithTax")
    private BigDecimal unitPriceWithTax;

    @ApiModelProperty("开票单价（不含税）")
    @Alias("invoicePriceWithoutTax")
    @JsonProperty("invoicePriceWithoutTax")
    private BigDecimal invoicePriceWithoutTax;

    @ApiModelProperty("开票单价（含税）")
    @Alias("invoicePriceWithTax")
    @JsonProperty("invoicePriceWithTax")
    private BigDecimal invoicePriceWithTax;

    @ApiModelProperty("价内折扣金额（含税）")
    @Alias("innerDiscountWithTax")
    @JsonProperty("innerDiscountWithTax")
    private BigDecimal innerDiscountWithTax;

    @ApiModelProperty("价内折扣金额（不含税）")
    @Alias("innerDiscountWithoutTax")
    @JsonProperty("innerDiscountWithoutTax")
    private BigDecimal innerDiscountWithoutTax;

    @ApiModelProperty("价内折扣税额")
    @Alias("innerDiscountTax")
    @JsonProperty("innerDiscountTax")
    private BigDecimal innerDiscountTax;

    @ApiModelProperty("价外折扣金额（含税）")
    @Alias("outterDiscountWithTax")
    @JsonProperty("outterDiscountWithTax")
    private BigDecimal outterDiscountWithTax;

    @ApiModelProperty("价外折扣金额（不含税）")
    @Alias("outterDiscountWithoutTax")
    @JsonProperty("outterDiscountWithoutTax")
    private BigDecimal outterDiscountWithoutTax;

    @ApiModelProperty("价外折扣税额")
    @Alias("outterDiscountTax")
    @JsonProperty("outterDiscountTax")
    private BigDecimal outterDiscountTax;

    @ApiModelProperty("总额（含税）")
    @Alias("amountWithTax")
    @JsonProperty("amountWithTax")
    private BigDecimal amountWithTax;

    @ApiModelProperty("总额（不含税）")
    @Alias("amountWithoutTax")
    @JsonProperty("amountWithoutTax")
    private BigDecimal amountWithoutTax;

    @ApiModelProperty("税额")
    @Alias("taxAmount")
    @JsonProperty("taxAmount")
    private BigDecimal taxAmount;

    @ApiModelProperty("税率")
    @Alias("taxRate")
    @JsonProperty("taxRate")
    private BigDecimal taxRate;

    @ApiModelProperty("备注")
    @Alias("remark")
    @JsonProperty("remark")
    private String remark;

    @ApiModelProperty("赠品数量")
    @Alias("freeQty")
    @JsonProperty("freeQty")
    private BigDecimal freeQty;

    @ApiModelProperty("折扣率")
    @Alias("discountRate")
    @JsonProperty("discountRate")
    private BigDecimal discountRate;
}

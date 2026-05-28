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
 * @ClassName: XforceReturnOrderItemVO
 * @Description: 财务基础数据-退货单子表
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 10:23
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 10:23
 * @Comments: 云砺推送退货单子表信息
 * @version: V1.0
 */
@ApiModel(value = "财务基础数据-退货单子表", description = "退货单子表信息")
@Data
public class XforceReturnOrderItemVO extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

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

    @ApiModelProperty(value = "销方税率")
    @Alias("sTaxRate")
    @JsonProperty("sTaxRate")
    private BigDecimal sTaxRate;

    @ApiModelProperty(value = "销方折扣率")
    @Alias("sDiscountRate")
    @JsonProperty("sDiscountRate")
    private BigDecimal sDiscountRate;

    @ApiModelProperty(value = "销方金额（含税）")
    @Alias("sAmountWithTax")
    @JsonProperty("sAmountWithTax")
    private BigDecimal sAmountWithTax;

    @ApiModelProperty(value = "销方金额（不含税）")
    @Alias("sAmountWithoutTax")
    @JsonProperty("sAmountWithoutTax")
    private BigDecimal sAmountWithoutTax;

    @ApiModelProperty(value = "销方净金额（含税）")
    @Alias("sNetAmountWithTax")
    @JsonProperty("sNetAmountWithTax")
    private BigDecimal sNetAmountWithTax;

    @ApiModelProperty(value = "销方净金额（不含税）")
    @Alias("sNetAmountWithoutTax")
    @JsonProperty("sNetAmountWithoutTax")
    private BigDecimal sNetAmountWithoutTax;
    @ApiModelProperty(value = "行编号")
    @Alias("lineNo")
    @JsonProperty("lineNo")
    private String lineNo;

    @ApiModelProperty(value = "行业务ID")
    @Alias("pBusinessLineId")
    @JsonProperty("pBusinessLineId")
    private String pBusinessLineId;

    @ApiModelProperty(value = "行数据MD5")
    @Alias("pDataLineMD5")
    @JsonProperty("pDataLineMD5")
    private String pDataLineMD5;

    @ApiModelProperty(value = "删除标记")
    @Alias("pDeleteFlag")
    @JsonProperty("pDeleteFlag")
    private boolean pDeleteFlag;

    @ApiModelProperty(value = "行创建日期")
    @Alias("lineCreateDate")
    @JsonProperty("lineCreateDate")
    private Date lineCreateDate;

    @ApiModelProperty(value = "行更新日期")
    @Alias("lineUpdateDate")
    @JsonProperty("lineUpdateDate")
    private Date lineUpdateDate;

    @ApiModelProperty(value = "品类编码")
    @Alias("categoryCode")
    @JsonProperty("categoryCode")
    private String categoryCode;

    @ApiModelProperty(value = "品类名称")
    @Alias("categoryDesc")
    @JsonProperty("categoryDesc")
    private String categoryDesc;

    @ApiModelProperty(value = "商品名称")
    @Alias("itemDesc")
    @JsonProperty("itemDesc")
    private String itemDesc;

    @ApiModelProperty(value = "商品编码")
    @Alias("itemCode")
    @JsonProperty("itemCode")
    private String itemCode;

    @ApiModelProperty(value = "商品条码")
    @Alias("barcode")
    @JsonProperty("barcode")
    private String barcode;

    @ApiModelProperty(value = "商品子编码")
    @Alias("itemSubCode")
    @JsonProperty("itemSubCode")
    private String itemSubCode;

    @ApiModelProperty(value = "税收分类编码")
    @Alias("goodsTaxNo")
    @JsonProperty("goodsTaxNo")
    private String goodsTaxNo;

    @ApiModelProperty(value = "品牌")
    @Alias("brand")
    @JsonProperty("brand")
    private String brand;

    @ApiModelProperty(value = "规格型号")
    @Alias("standards")
    @JsonProperty("standards")
    private String standards;

    @ApiModelProperty(value = "保质期")
    @Alias("guaranteePeriod")
    @JsonProperty("guaranteePeriod")
    private String guaranteePeriod;

    @ApiModelProperty(value = "净重量")
    @Alias("netWeight")
    @JsonProperty("netWeight")
    private String netWeight;

    @ApiModelProperty(value = "总重量")
    @Alias("totalWeight")
    @JsonProperty("totalWeight")
    private String totalWeight;

    @ApiModelProperty(value = "单据单位")
    @Alias("unit")
    @JsonProperty("unit")
    private String unit;

    @ApiModelProperty(value = "单价（不含税）")
    @Alias("unitPriceWithoutTax")
    @JsonProperty("unitPriceWithoutTax")
    private BigDecimal unitPriceWithoutTax;

    @ApiModelProperty(value = "单价（含税）")
    @Alias("unitPriceWithTax")
    @JsonProperty("unitPriceWithTax")
    private BigDecimal unitPriceWithTax;

    @ApiModelProperty(value = "金额（不含税）")
    @Alias("amountWithoutTax")
    @JsonProperty("amountWithoutTax")
    private BigDecimal amountWithoutTax;

    @ApiModelProperty(value = "金额（含税）")
    @Alias("amountWithTax")
    @JsonProperty("amountWithTax")
    private BigDecimal amountWithTax;

    @ApiModelProperty(value = "供应商商品编码")
    @Alias("cusItemCode")
    @JsonProperty("cusItemCode")
    private String cusItemCode;

    @ApiModelProperty(value = "批量包装规格")
    @Alias("packageSize")
    @JsonProperty("packageSize")
    private String packageSize;

    @ApiModelProperty(value = "批量包装数量")
    @Alias("packageQty")
    @JsonProperty("packageQty")
    private BigDecimal packageQty;

    @ApiModelProperty(value = "批量包装单位")
    @Alias("packageUnit")
    @JsonProperty("packageUnit")
    private String packageUnit;

    @ApiModelProperty(value = "批量包装单价（不含税）")
    @Alias("packageUnitPriceWithoutTax")
    @JsonProperty("packageUnitPriceWithoutTax")
    private BigDecimal packageUnitPriceWithoutTax;

    @ApiModelProperty(value = "批量包装单价（含税）")
    @Alias("packageUnitPriceWithTax")
    @JsonProperty("packageUnitPriceWithTax")
    private BigDecimal packageUnitPriceWithTax;

    @ApiModelProperty(value = "税收分类")
    @Alias("taxType")
    @JsonProperty("taxType")
    private String taxType;

    @ApiModelProperty(value = "税率")
    @Alias("taxRate")
    @JsonProperty("taxRate")
    private BigDecimal taxRate;

    @ApiModelProperty(value = "折扣率")
    @Alias("discountRate")
    @JsonProperty("discountRate")
    private BigDecimal discountRate;

    @ApiModelProperty(value = "折扣金额（含税）")
    @Alias("discountAmt")
    @JsonProperty("discountAmt")
    private BigDecimal discountAmt;

    @ApiModelProperty(value = "折扣金额（不含税）")
    @Alias("discountAmtWithoutTax")
    @JsonProperty("discountAmtWithoutTax")
    private BigDecimal discountAmtWithoutTax;

    @ApiModelProperty(value = "退货商品数量")
    @Alias("rtvUnitQty")
    @JsonProperty("rtvUnitQty")
    private BigDecimal rtvUnitQty;

    @ApiModelProperty(value = "退货原因类型")
    @Alias("rtvReasonType")
    @JsonProperty("rtvReasonType")
    private String rtvReasonType;

    @ApiModelProperty(value = "退货原因")
    @Alias("rtvReason")
    @JsonProperty("rtvReason")
    private String rtvReason;

    @ApiModelProperty(value = "备注")
    @Alias("remark")
    @JsonProperty("remark")
    private String remark;

    @ApiModelProperty(value = "批次号")
    @Alias("batchNumber")
    @JsonProperty("batchNumber")
    private String batchNumber;

    @ApiModelProperty(value = "收货单号")
    @Alias("receiveNo")
    @JsonProperty("receiveNo")
    private String receiveNo;

    @ApiModelProperty(value = "零售价（含税）")
    @Alias("salesPriceWithTax")
    @JsonProperty("salesPriceWithTax")
    private BigDecimal salesPriceWithTax;

    @ApiModelProperty(value = "零售金额（含税）")
    @Alias("salesAmtWithTax")
    @JsonProperty("salesAmtWithTax")
    private BigDecimal salesAmtWithTax;
}

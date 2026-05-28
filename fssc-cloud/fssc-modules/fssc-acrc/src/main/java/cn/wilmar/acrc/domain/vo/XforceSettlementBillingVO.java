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
 * @ClassName: XforceSettlementBillingVO
 * @Description: 财务基础数据-结算单开票明细
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 13:53
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 13:53
 * @Comments: 云砺推送结算单开票明细信息
 * @version: V1.0
 */
@ApiModel(value = "财务基础数据-结算单开票明细", description = "结算单开票明细信息")
@Data
public class XforceSettlementBillingVO extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("序号")
    @Alias("lineNo")
    @JsonProperty("lineNo")
    private String lineNo;

    @ApiModelProperty("来源往期结算单号")
    @Alias("previousSettlementNo")
    @JsonProperty("previousSettlementNo")
    private String previousSettlementNo;

    @ApiModelProperty("行业务ID")
    @Alias("pBusinessLineId")
    @JsonProperty("pBusinessLineId")
    private String pBusinessLineId;

    @ApiModelProperty("单据日期")
    @Alias("documentDate")
    @JsonProperty("documentDate")
    private Date documentDate;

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

    @ApiModelProperty("建议开票金额（含税）")
    @Alias("invoiceAmtWithTax")
    @JsonProperty("invoiceAmtWithTax")
    private BigDecimal invoiceAmtWithTax;

    @ApiModelProperty("建议开票金额（不含税）")
    @Alias("invoiceAmtWithoutTax")
    @JsonProperty("invoiceAmtWithoutTax")
    private BigDecimal invoiceAmtWithoutTax;

    @ApiModelProperty("建议开票税额")
    @Alias("invoiceTaxAmt")
    @JsonProperty("invoiceTaxAmt")
    private BigDecimal invoiceTaxAmt;
}

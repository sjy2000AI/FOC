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
 * @ClassName: XforceGoodsReceiptItemVO
 * @Description: 财务基础数据-收货单子表
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 9:43
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 9:43
 * @Comments: 云砺推送收货单子表信息
 * @version: V1.0
 */
@ApiModel(value = "财务基础数据-收货单子表", description = "收货单子表信息")
@Data
public class XforceGoodsReceiptItemVO extends BaseEntity implements Serializable {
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

    @ApiModelProperty(value = "税率")
    @Alias("sTaxRate")
    @JsonProperty("sTaxRate")
    private BigDecimal sTaxRate;

    @ApiModelProperty(value = "折扣率")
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

    @ApiModelProperty(value = "云砺id")
    @Alias("id")
    @JsonProperty("id")
    private String ylId;

    @ApiModelProperty(value = "备注")
    @Alias("sRemark")
    @JsonProperty("sRemark")
    private String sRemark;

    @ApiModelProperty(value = "行编号")
    @Alias("lineNo")
    @JsonProperty("lineNo")
    private String lineNo;

    @ApiModelProperty(value = "采购订单编号")
    @Alias("poNo")
    @JsonProperty("poNo")
    private String poNo;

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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lineCreateDate;

    @ApiModelProperty(value = "行更新日期")
    @Alias("lineUpdateDate")
    @JsonProperty("lineUpdateDate")
    private Date lineUpdateDate;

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

    @ApiModelProperty(value = "颜色")
    @Alias("color")
    @JsonProperty("color")
    private String color;

    @ApiModelProperty(value = "尺寸")
    @Alias("size")
    @JsonProperty("size")
    private String size;

    @ApiModelProperty(value = "产地")
    @Alias("produceArea")
    @JsonProperty("produceArea")
    private String produceArea;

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

    @ApiModelProperty(value = "批量包装规格")
    @Alias("packageSize")
    @JsonProperty("packageSize")
    private String packageSize;

    @ApiModelProperty(value = "应收批量包装数量")
    @Alias("receivablePackageQty")
    @JsonProperty("receivablePackageQty")
    private BigDecimal receivablePackageQty;

    @ApiModelProperty(value = "实收批量包装数量")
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

    @ApiModelProperty(value = "供应商商品编码")
    @Alias("cusItemCode")
    @JsonProperty("cusItemCode")
    private String cusItemCode;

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

    @ApiModelProperty(value = "价格方式")
    @Alias("priceStatus")
    @JsonProperty("priceStatus")
    private BigDecimal priceStatus;

    @ApiModelProperty(value = "单据单位")
    @Alias("unit")
    @JsonProperty("unit")
    private String unit;

    @ApiModelProperty(value = "应收数量")
    @Alias("receivableUnitQty")
    @JsonProperty("receivableUnitQty")
    private BigDecimal receivableUnitQty;

    @ApiModelProperty(value = "实收数量")
    @Alias("actualRecUnitQty")
    @JsonProperty("actualRecUnitQty")
    private BigDecimal actualRecUnitQty;

    @ApiModelProperty(value = "接收方式")
    @Alias("receiveMethod")
    @JsonProperty("receiveMethod")
    private String receiveMethod;

    @ApiModelProperty(value = "库房")
    @Alias("inventory")
    @JsonProperty("inventory")
    private String inventory;

    @ApiModelProperty(value = "库位")
    @Alias("location")
    @JsonProperty("location")
    private String location;

    @ApiModelProperty(value = "存放组")
    @Alias("storageGroup")
    @JsonProperty("storageGroup")
    private String storageGroup;

    @ApiModelProperty(value = "税率")
    @Alias("taxRate")
    @JsonProperty("taxRate")
    private BigDecimal taxRate;

    @ApiModelProperty(value = "税率")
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

    @ApiModelProperty(value = "是否促销")
    @Alias("promtFlag")
    @JsonProperty("promtFlag")
    private String promtFlag;

    @ApiModelProperty(value = "是否赠品")
    @Alias("freeFlag")
    @JsonProperty("freeFlag")
    private String freeFlag;

    @ApiModelProperty(value = "赠品数量")
    @Alias("freeQty")
    @JsonProperty("freeQty")
    private BigDecimal freeQty;

    @ApiModelProperty(value = "最低起订含税金额")
    @Alias("minOrdAmt")
    @JsonProperty("minOrdAmt")
    private BigDecimal minOrdAmt;

    @ApiModelProperty(value = "最低起订量")
    @Alias("minOrdQty")
    @JsonProperty("minOrdQty")
    private BigDecimal minOrdQty;

    @ApiModelProperty(value = "备注")
    @Alias("remark")
    @JsonProperty("remark")
    private String remark;

    @ApiModelProperty(value = "品类编码")
    @Alias("categoryCode")
    @JsonProperty("categoryCode")
    private String categoryCode;

    @ApiModelProperty(value = "品类名称")
    @Alias("categoryDesc")
    @JsonProperty("categoryDesc")
    private String categoryDesc;

    @ApiModelProperty(value = "零售价")
    @Alias("retailPrice")
    @JsonProperty("retailPrice")
    private BigDecimal retailPrice;

    @ApiModelProperty(value = "促销期数")
    @Alias("promtPeriod")
    @JsonProperty("promtPeriod")
    private String promtPeriod;

    @ApiModelProperty(value = "发货数量")
    @Alias("deliveryQty")
    @JsonProperty("deliveryQty")
    private BigDecimal deliveryQty;

    @ApiModelProperty(value = "税额")
    @Alias("taxAmount")
    @JsonProperty("taxAmount")
    private BigDecimal taxAmount;

    @ApiModelProperty(value = "行门店编码")
    @Alias("lineStoreCode")
    @JsonProperty("lineStoreCode")
    private String lineStoreCode;

    @ApiModelProperty(value = "行门店名称")
    @Alias("lineStoreName")
    @JsonProperty("lineStoreName")
    private String lineStoreName;

    @ApiModelProperty(value = "采购金额（不含税）")
    @Alias("poAmountWithoutTax")
    @JsonProperty("poAmountWithoutTax")
    private BigDecimal poAmountWithoutTax;

    @ApiModelProperty(value = "采购金额（含税）")
    @Alias("poAmountWithTax")
    @JsonProperty("poAmountWithTax")
    private BigDecimal poAmountWithTax;

    @ApiModelProperty(value = "行状态")
    @Alias("lineStatus")
    @JsonProperty("lineStatus")
    private String lineStatus;

    @ApiModelProperty(value = "实际收货日期")
    @Alias("receiveDate")
    @JsonProperty("receiveDate")
    private Date receiveDate;
}

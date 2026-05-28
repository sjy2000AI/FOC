package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * 云砺财务基础数据-收货单子表
 * @TableName acrc_form_goods_receipt_item
 */
@TableName(value ="acrc_form_goods_receipt_item")
@Data
public class AcrcFormGoodsReceiptItem implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 收货单业务Id
     */
    private String pBusinessId;

    /**
     * 行业务ID
     */
    private String pBusinessLineId;

    /**
     * 销方商品名称
     */
    private String sItemDesc;

    /**
     * 销方商品编码
     */
    private String sItemCode;

    /**
     * 销方商品条码
     */
    private String sBarcode;

    /**
     * 销方批量包装规格-箱规
     */
    private String sPackageSize;

    /**
     * 销方批量包装数量-箱数
     */
    private BigDecimal sPackageQty;

    /**
     * 销方批量包装单价（不含税）
     */
    private BigDecimal sPackageUnitPriceWithoutTax;

    /**
     * 销方批量包装单价（含税）
     */
    private BigDecimal sPackageUnitPriceWithTax;

    /**
     * 销方单据单位
     */
    private String sUnit;

    /**
     * 销方单据单位数量
     */
    private BigDecimal sQty;

    /**
     * 销方单价（不含税）
     */
    private BigDecimal sUnitPriceWithoutTax;

    /**
     * 销方单价（含税）
     */
    private BigDecimal sUnitPriceWithTax;

    /**
     * 税率
     */
    private BigDecimal sTaxRate;

    /**
     * 折扣率
     */
    private BigDecimal sDiscountRate;

    /**
     * 销方金额（含税）
     */
    private BigDecimal sAmountWithTax;

    /**
     * 销方金额（不含税）
     */
    private BigDecimal sAmountWithoutTax;

    /**
     * 销方净金额（含税）折后金额
     */
    private BigDecimal sNetAmountWithTax;

    /**
     * 云砺ID
     */
    private String ylId;

    /**
     * 备注
     */
    private String sRemark;

    /**
     * 行编号
     */
    private String lineNo;

    /**
     * 采购订单编号
     */
    private String poNo;

    /**
     * 行数据MD5
     */
    private String pDataLineMd5;

    /**
     * 删除标记
     */
    private Integer pDeleteFlag;

    /**
     * 行创建日期
     */
    private Date lineCreateDate;

    /**
     * 行更新日期
     */
    private Date lineUpdateDate;

    /**
     * 商品名称
     */
    private String itemDesc;

    /**
     * 商品编码
     */
    private String itemCode;

    /**
     * 商品条码
     */
    private String barcode;

    /**
     * 商品子编码
     */
    private String itemSubCode;

    /**
     * 税收分类编码
     */
    private String goodsTaxNo;

    /**
     * 品牌
     */
    private String brand;

    /**
     * 规格型号
     */
    private String standards;

    /**
     * 颜色
     */
    private String color;

    /**
     * 尺寸
     */
    private String size;

    /**
     * 产地
     */
    private String produceArea;

    /**
     * 保质期
     */
    private String guaranteePeriod;

    /**
     * 净重量
     */
    private String netWeight;

    /**
     * 总重量
     */
    private String totalWeight;

    /**
     * 批量包装规格
     */
    private String packageSize;

    /**
     * 应收批量包装数量
     */
    private BigDecimal receivablePackageQty;

    /**
     * 实收批量包装数量
     */
    private BigDecimal packageQty;

    /**
     * 批量包装单位
     */
    private String packageUnit;

    /**
     * 批量包装单价（不含税）
     */
    private BigDecimal packageUnitPriceWithoutTax;

    /**
     * 批量包装单价（含税）
     */
    private BigDecimal packageUnitPriceWithTax;

    /**
     * 供应商商品编码
     */
    private String cusItemCode;

    /**
     * 单价（不含税）
     */
    private BigDecimal unitPriceWithoutTax;

    /**
     * 单价（含税）
     */
    private BigDecimal unitPriceWithTax;

    /**
     * 金额（不含税）
     */
    private BigDecimal amountWithoutTax;

    /**
     * 金额（含税）
     */
    private BigDecimal amountWithTax;

    /**
     * 价格方式
     */
    private BigDecimal priceStatus;

    /**
     * 单据单位
     */
    private String unit;

    /**
     * 应收数量
     */
    private BigDecimal receivableUnitQty;

    /**
     * 实收数量
     */
    private BigDecimal actualRecUnitQty;

    /**
     * 接收方式
     */
    private String receiveMethod;

    /**
     * 库房
     */
    private String inventory;

    /**
     * 库位
     */
    private String location;

    /**
     * 存放组
     */
    private String storageGroup;

    /**
     * 税率
     */
    private BigDecimal taxRate;

    /**
     * 折扣率
     */
    private BigDecimal discountRate;

    /**
     * 折扣金额（含税）
     */
    private BigDecimal discountAmt;

    /**
     * 折扣金额（不含税）
     */
    private BigDecimal discountAmtWithoutTax;

    /**
     * 是否促销
     */
    private String promtFlag;

    /**
     * 是否赠品
     */
    private String freeFlag;

    /**
     * 赠品数量
     */
    private BigDecimal freeQty;

    /**
     * 最低起订含税金额
     */
    private BigDecimal minOrdAmt;

    /**
     * 最低起订量
     */
    private BigDecimal minOrdQty;

    /**
     * 备注
     */
    private String remark;

    /**
     * 品类编码
     */
    private String categoryCode;

    /**
     * 品类名称
     */
    private String categoryDesc;

    /**
     * 零售价
     */
    private BigDecimal retailPrice;

    /**
     * 促销期数
     */
    private String promtPeriod;

    /**
     * 发货数量
     */
    private BigDecimal deliveryQty;

    /**
     * 税额
     */
    private BigDecimal taxAmount;

    /**
     * 行门店编码-大仓订单的门店行
     */
    private String lineStoreCode;

    /**
     * 行门店名称-大仓订单的门店行
     */
    private String lineStoreName;

    /**
     * 采购金额（不含税）
     */
    private BigDecimal poAmountWithoutTax;

    /**
     * 采购金额（含税）
     */
    private BigDecimal poAmountWithTax;

    /**
     * 行状态
     */
    private String lineStatus;

    /**
     * 实际收货日期
     */
    private Date receiveDate;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
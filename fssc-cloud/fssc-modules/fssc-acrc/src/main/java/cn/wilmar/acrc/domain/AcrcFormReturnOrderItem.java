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
 * 云砺财务基础数据-退货单子表
 * @TableName acrc_form_return_order_item
 */
@TableName(value ="acrc_form_return_order_item")
@Data
public class AcrcFormReturnOrderItem implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 退货单业务Id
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
     * 销方税率
     */
    private BigDecimal sTaxRate;

    /**
     * 销方折扣率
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
     * 销方净金额（不含税）折后金额
     */
    private BigDecimal sNetAmountWithoutTax;

    /**
     * 行编号
     */
    private String lineNo;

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
     * 品类编码
     */
    private String categoryCode;

    /**
     * 品类名称
     */
    private String categoryDesc;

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
     * 单据单位
     */
    private String unit;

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
     * 供应商商品编码
     */
    private String cusItemCode;

    /**
     * 批量包装规格
     */
    private String packageSize;

    /**
     * 批量包装数量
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
     * 税收分类
     */
    private String taxType;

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
     * 退货商品数量
     */
    private BigDecimal rtvUnitQty;

    /**
     * 退货原因类型
     */
    private String rtvReasonType;

    /**
     * 退货原因
     */
    private String rtvReason;

    /**
     * 备注
     */
    private String remark;

    /**
     * 批次号
     */
    private String batchNumber;

    /**
     * 收货单号
     */
    private String receiveNo;

    /**
     * 零售价（含税）
     */
    private BigDecimal salesPriceWithTax;

    /**
     * 零售金额（含税）
     */
    private BigDecimal salesAmtWithTax;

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
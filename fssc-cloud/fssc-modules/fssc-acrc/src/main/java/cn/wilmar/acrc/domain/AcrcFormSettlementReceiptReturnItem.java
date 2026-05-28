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
 * 云砺财务基础数据-结算单--收退货单据明细
 * @TableName acrc_form_settlement_receipt_return_item
 */
@TableName(value ="acrc_form_settlement_receipt_return_item")
@Data
public class AcrcFormSettlementReceiptReturnItem implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 结算单业务Id
     */
    private String pBusinessId;

    /**
     * 收退货单据业务ID
     */
    private String rrBusinessLineId;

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
     * 销方净金额（含税）
     */
    private BigDecimal sNetAmountWithTax;

    /**
     * 销方净金额（不含税）
     */
    private BigDecimal sNetAmountWithoutTax;

    /**
     * 序号
     */
    private String lineNo;

    /**
     * 单据类型编码
     */
    private String documentType;

    /**
     * 单据类型名称
     */
    private String documentTypeName;

    /**
     * 单据编号
     */
    private String documentNo;

    /**
     * 单据行号
     */
    private String documentLineNo;

    /**
     * 行数据MD5
     */
    private String pDataLineMd5;

    /**
     * 删除标记
     */
    private Integer pDeleteFlag;

    /**
     * 关联采购订单号
     */
    private String refPoNo;

    /**
     * 来源往期结算单号
     */
    private String previousSettlementNo;

    /**
     * 单据日期
     */
    private Date documentDate;

    /**
     * 品类编码
     */
    private String categoryCode;

    /**
     * 品类名称
     */
    private String categoryDesc;

    /**
     * 商品编码
     */
    private String itemCode;

    /**
     * 商品条码
     */
    private String barcode;

    /**
     * 商品名称
     */
    private String itemDesc;

    /**
     * 税收分类编码
     */
    private String goodsTaxNo;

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
     * 批量包装单价
     */
    private BigDecimal packageUnitPrice;

    /**
     * 单据单位
     */
    private String unit;

    /**
     * 单据单位描述
     */
    private String unitDesc;

    /**
     * 单据数量
     */
    private BigDecimal qty;

    /**
     * 单价（不含税）
     */
    private BigDecimal unitPriceWithoutTax;

    /**
     * 单价（含税）
     */
    private BigDecimal unitPriceWithTax;

    /**
     * 开票单价（不含税）
     */
    private BigDecimal invoicePriceWithoutTax;

    /**
     * 开票单价（含税）
     */
    private BigDecimal invoicePriceWithTax;

    /**
     * 价内折扣金额（含税）
     */
    private BigDecimal innerDiscountWithTax;

    /**
     * 价内折扣金额（不含税）
     */
    private BigDecimal innerDiscountWithoutTax;

    /**
     * 价内折扣税额
     */
    private BigDecimal innerDiscountTax;

    /**
     * 价外折扣金额（含税）
     */
    private BigDecimal outterDiscountWithTax;

    /**
     * 价外折扣金额（不含税）
     */
    private BigDecimal outterDiscountWithoutTax;

    /**
     * 价外折扣税额
     */
    private BigDecimal outterDiscountTax;

    /**
     * 总额（含税）
     */
    private BigDecimal amountWithTax;

    /**
     * 总额（不含税）
     */
    private BigDecimal amountWithoutTax;

    /**
     * 税额
     */
    private BigDecimal taxAmount;

    /**
     * 税率
     */
    private BigDecimal taxRate;

    /**
     * 备注
     */
    private String remark;

    /**
     * 赠品数量
     */
    private BigDecimal freeQty;

    /**
     * 折扣率
     */
    private BigDecimal discountRate;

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
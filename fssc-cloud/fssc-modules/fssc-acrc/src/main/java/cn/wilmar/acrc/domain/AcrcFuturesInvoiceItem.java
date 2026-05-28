package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 期货开票行项目
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "期货开票行项目数据")
@TableName("acrc_futures_invoice_item")
public class AcrcFuturesInvoiceItem extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 抬头 id
     */
    @ApiModelProperty(value = "抬头 id")
    @TableField("head_id")
    private Long headId;

    /**
     * 物料编码
     */
    @ApiModelProperty(value = "物料编码")
    @TableField("material_code")
    private String materialCode;

    /**
     * 物料描述
     */
    @ApiModelProperty(value = "物料描述")
    @TableField("material_desc")
    private String materialDesc;

    /**
     * 规格型号
     */
    @ApiModelProperty(value = "规格")
    @TableField("specification")
    private String specification;

    /**
     * 单位
     */
    @ApiModelProperty(value = "单位")
    @TableField("unit")
    private String unit;

    /**
     * 数量
     */
    @ApiModelProperty(value = "数量")
    @TableField("quantity")
    private String quantity;

    /**
     * 单价（含税）
     */
    @ApiModelProperty(value = "单价（含税）")
    @TableField("tax_included_unit_price")
    private String taxIncludedUnitPrice;

    /**
     * 金额（含税）
     */
    @ApiModelProperty(value = "金额（含税）")
    @TableField("tax_included_amount")
    private String taxIncludedAmount;

    /**
     * 税率
     */
    @ApiModelProperty(value = "税率")
    @TableField("tax_rate")
    private String taxRate;

    /**
     * 税额
     */
    @ApiModelProperty(value = "税额")
    @TableField("tax_amount")
    private String taxAmount;

    /**
     * 金额（不含税）
     */
    @ApiModelProperty(value = "金额（不含税）")
    @TableField("tax_excluded_amount")
    private String taxExcludedAmount;

    /**
     * 返回消息
     */
    @ApiModelProperty(value = "返回消息")
    @TableField("return_message")
    private String returnMessage;

    /**
     * 金税发票号
     */
    @ApiModelProperty(value = "金税发票号")
    @TableField("vat_num")
    private String vatNum;

    @TableField(exist = false)
    private Integer seqId;
}
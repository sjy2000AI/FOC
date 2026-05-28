package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 红字发票确认特殊流程物料分摊配置表
 * @TableName cfg_credit_invoice_mrtl_allocation
 */
@TableName(value ="cfg_credit_invoice_mrtl_allocation")
@Data
@ApiModel("红字发票确认特殊流程物料分摊配置表")
public class CfgCreditInvoiceMrtlAllocation extends BaseEntity implements Serializable {
    /**
     * 序号
     */
    @ApiModelProperty("序号")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 方案名称
     */
    @ApiModelProperty("方案名称")
    private String cfgName;

    /**
     * 分摊预留类型
     */
    @ApiModelProperty("分摊预留类型")
    private String allocationReverseType;

    /**
     * 分摊预留类型描述
     */
    @ApiModelProperty("分摊预留类型描述")
    @TableField(exist = false)
    private String allocationReverseTypeTxt;

    /**
     * 分摊预留类型值
     */
    @ApiModelProperty("分摊预留类型值")
    private BigDecimal allocationReverseValue;

    /**
     * 发票可选时间范围类型
     */
    @ApiModelProperty("发票可选时间范围类型")
    private String invoiceRangeType;

    /**
     * 发票可选时间范围类型描述
     */
    @ApiModelProperty("发票可选时间范围类型描述")
    @TableField(exist = false)
    private String invoiceRangeTypeTxt;

    /**
     * 发票可选时间范围值
     */
    @ApiModelProperty("发票可选时间范围值")
    private Integer invoiceRangeValue;

    /**
     * 可选物料范围类型
     */
    @ApiModelProperty("可选物料范围类型")
    private String mrtlRangeType;

    /**
     * 可选物料范围类型描述
     */
    @ApiModelProperty("可选物料范围类型描述")
    @TableField(exist = false)
    private String mrtlRangeTypeTxt;

    /**
     * 产线
     */
    @ApiModelProperty("产线")
    private String productLine;

    /**
     * 产线描述
     */
    @ApiModelProperty("产线描述")
    @TableField(exist = false)
    private String productLineTxt;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    public String getCheckValue(){
        return String.format("分摊预留类型：%s，分摊预留类型值：%s，发票可选时间范围类型：%s，发票可选时间范围类型值：%s，可选物料范围类型值：%s，产线值：%s",
                allocationReverseType,
                allocationReverseValue != null ? allocationReverseValue.setScale(2, RoundingMode.HALF_UP).toPlainString() : "",
                invoiceRangeType,
                invoiceRangeValue != null ? invoiceRangeValue.toString() : "",
                mrtlRangeType,
                productLine);
    }
}
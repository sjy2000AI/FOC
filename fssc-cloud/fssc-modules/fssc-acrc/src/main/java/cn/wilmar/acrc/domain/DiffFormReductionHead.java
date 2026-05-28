package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 扣费差异抬头表
 *
 * @TableName diff_form_reduction_head
 */
@ApiModel(value = "扣费差异抬头表")
@TableName(value = "diff_form_reduction_head")
@Data
public class DiffFormReductionHead extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 业务单号
     */
    @ApiModelProperty(value = "业务单号")
    private String businessId;
    /**
     * 票折流程业务单号
     */
    @ApiModelProperty(value = "票折流程业务单号")
    private String diffBillBusinessId;
    /**
     * 扣费差异金额合计
     */
    @ApiModelProperty(value = "扣费差异金额合计")
    private BigDecimal totalBuckleDiffAmount;
    /**
     * 扣费差异金额占比
     */
    @ApiModelProperty(value = "扣费差异金额占比")
    private BigDecimal totalBuckleDiffAmountPercentage;
    /**
     * 对账比较金额
     */
    @ApiModelProperty(value = "对账比较金额")
    private BigDecimal batchAmount;
    /**
     * 扣费金额合计
     */
    @ApiModelProperty(value = "扣费金额合计")
    private BigDecimal totalBuckleAmount;
    /**
     * 错扣金额合计
     */
    @ApiModelProperty(value = "错扣金额合计")
    private BigDecimal totalBuckleIncorrectAmount;
    /**
     * 错扣差异金额占比
     */
    @ApiModelProperty(value = "错扣差异金额占比")
    private BigDecimal totalBuckleIncorrectAmountPercentage;
    /**
     * 暂扣金额合计
     */
    @ApiModelProperty(value = "暂扣金额合计")
    private BigDecimal totalBuckleTempAmount;
    /**
     * 暂扣差异金额占比
     */
    @ApiModelProperty(value = "暂扣差异金额占比")
    private BigDecimal totalBuckleTempAmountPercentage;

    @ApiModelProperty(value = "对账比较金额描述")
    @TableField(exist = false)
    private String compareAmountTypeTxt;
}

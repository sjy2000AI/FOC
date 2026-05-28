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
 * 扣费明细表(错扣和暂扣)
 *
 * @TableName diff_form_reduction_detail
 */
@ApiModel(value = "扣费明细表")
@TableName(value = "diff_form_reduction_detail")
@Data
public class DiffFormReductionDetail extends BaseEntity implements Serializable {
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
    
    @ApiModelProperty("行项目序号")
    private Integer itemIndex;
    
    /**
     * 账单扣费名称
     */
    @ApiModelProperty(value = "账单扣费名称")
    private String expenseName;
    /**
     * 扣费金额(含税)
     */
    @ApiModelProperty(value = "扣费金额(含税)")
    private BigDecimal buckleAmount;
    /**
     * 处理方式
     */
    @ApiModelProperty(value = "处理方式")
    private String refundType;

    @ApiModelProperty(value = "处理方式描述")
    @TableField(exist = false)
    private String refundTypeTxt;

    /**
     * 原因分类
     */
    @ApiModelProperty(value = "原因分类")
    private String reasonType;

    @ApiModelProperty(value = "原因分类描述")
    @TableField(exist = false)
    private String reasonTypeTxt;

    /**
     * 扣款类型
     */
    @ApiModelProperty(value = "扣款类型")
    private String deductionType;

    @ApiModelProperty(value = "扣款类型描述")
    @TableField(exist = false)
    private String deductionTypeTxt;
    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remarks;

    @ApiModelProperty(value = "父流程行项目ID")
    private Long parentItemId;
}

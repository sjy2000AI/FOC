package cn.wilmar.voucher.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 凭证维度分组表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证维度分组")
@TableName(value = "voucher_dimension_group")
@Data
public class VoucherDimensionGroup extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 分组名称
     */
    @ApiModelProperty(value = "分组名称")
    private String groupName;

    /**
     * 核算系统
     */
    @ApiModelProperty(value = "核算系统")
    private String accountingSys;


    /**
     * 凭证维度
     */
    @ApiModelProperty(value = "凭证维度")
    @TableField(exist = false)
    private List<VoucherDimension> voucherDimensionList;
}

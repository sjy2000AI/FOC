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
import org.hibernate.validator.constraints.Length;

import java.io.Serializable;
import java.util.List;

/**
 * 凭证维度表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证维度")
@TableName(value = "voucher_dimension")
@Data
public class VoucherDimension extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 分组ID
     */
    @ApiModelProperty(value = "分组ID")
    private Long groupId;

    /**
     * 维度编码
     */
    @ApiModelProperty(value = "维度编码")
    @Length(max = 20, message = "维度编码最大长度为20")
    private String dimensionCode;

    /**
     * 维度名称
     */
    @ApiModelProperty(value = "维度名称")
    @Length(max = 50, message = "维度编码最大长度为50")
    private String dimensionName;

    /**
     * 是否启用(0:否，1:是)
     */
    @ApiModelProperty(value = "是否启用(0:否，1:是)")
    private Integer enabled;

    /**
     * 凭证维度属性
     */
    @ApiModelProperty(value = "凭证维度属性")
    @TableField(exist = false)
    private List<VoucherDimensionAttr> voucherDimensionAttrList;
}

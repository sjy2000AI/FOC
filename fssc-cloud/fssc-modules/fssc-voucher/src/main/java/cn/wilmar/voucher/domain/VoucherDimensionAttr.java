package cn.wilmar.voucher.domain;

import cn.wilmar.voucher.dto.DynamicClassField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 凭证维度属性表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证维度属性")
@TableName(value = "voucher_dimension_attr")
@Data
public class VoucherDimensionAttr extends BaseEntity implements Serializable, DynamicClassField {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 维度ID
     */
    @ApiModelProperty(value = "维度ID")
    private Long dimensionId;

    /**
     * 属性名称
     */
    @ApiModelProperty(value = "属性名称")
    private String attrName;

    /**
     * 属性类型
     */
    @ApiModelProperty(value = "属性类型")
    private String attrType;

    /**
     * 属性数据源
     */
    @ApiModelProperty(value = "属性数据源")
    private String attrSource;

    /**
     * 是否必填
     */
    @ApiModelProperty(value = "是否必填(1是0否)")
    private String required;

    @Override
    public String getDynamicField() {
        return attrName;
    }

    @Override
    public String getCacheKey() {
        return attrName + ":" + (attrType != null ? attrType : "") + ":" + dimensionId;
    }
}

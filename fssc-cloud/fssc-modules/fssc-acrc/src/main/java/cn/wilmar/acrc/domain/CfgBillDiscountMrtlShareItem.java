package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 票折物料分摊配置行项目
 * @author xinpu
 * @TableName cfg_bill_discount_mrtl_share_item
 */
@TableName(value = "cfg_bill_discount_mrtl_share_item")
@Data
public class CfgBillDiscountMrtlShareItem extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "配置表头id")
    private Long headId;

    @ApiModelProperty(value = "配置逻辑")
    private String cfgLogic;

    @ApiModelProperty(value = "配置类型")
    private String cfgType;

    @ApiModelProperty(value = "配置维度")
    private String cfgDimension;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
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
import java.math.BigDecimal;
import java.util.List;

/**
 * 票折物料分摊配置表头
 * @author xinpu
 * @TableName cfg_bill_discount_mrtl_share_head
 */
@TableName(value = "cfg_bill_discount_mrtl_share_head")
@Data
public class CfgBillDiscountMrtlShareHead extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "配置名称")
    private String cfgName;

    @ApiModelProperty(value = "配置描述")
    private String cfgDesc;

    @ApiModelProperty(value = "分摊限制类型")
    private String limitType;

    @ApiModelProperty(value = "分摊限制值类型")
    private String limitValueType;

    @ApiModelProperty(value = "分摊限制值")
    private BigDecimal limitValue;

    @ApiModelProperty(value = "配置行项目")
    @TableField(exist = false)
    private List<CfgBillDiscountMrtlShareItem> itemList;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

}
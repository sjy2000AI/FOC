package com.ruoyi.system.api.domain;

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

/**
 * 销售组织主数据
 *
 * @TableName mdm_sap_vkorg
 */

@ApiModel(value = "MdmSapVkorg", description = "销售组织主数据")
@TableName(value = "mdm_sap_vkorg")
@Data
public class MdmSapVkorg extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "自增ID")
    private Long id;
    @ApiModelProperty(value = "销售组织")
    private String vkorg;
    @ApiModelProperty(value = "销售组织描述")
    private String vtext;
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}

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
 * 销售组织与公司代码关系
 *
 * @TableName mdm_sap_vkorg_bukrs
 */
@ApiModel(value = "MdmSapVkorgBukrs", description = "销售组织与公司代码关系")
@TableName(value = "mdm_sap_vkorg_bukrs")
@Data
public class MdmSapVkorgBukrs extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "自增ID")
    private Long id;
    @ApiModelProperty(value = "销售组织")
    private String vkorg;
    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}

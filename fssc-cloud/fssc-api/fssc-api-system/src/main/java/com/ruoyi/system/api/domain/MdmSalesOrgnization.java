package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * SAP销售组织主数据
 */
@ApiModel(value = "SAP销售组织主数据")
@Data
public class MdmSalesOrgnization implements Serializable {

    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "销售组织描述")
    private String vtext;

    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
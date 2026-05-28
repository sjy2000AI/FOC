package com.ruoyi.system.api.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 客户信贷范围视图
 *
 * @TableName mdm_customer_area
 */
@ApiModel(value = "客户信贷范围视图")
@Data
public class MdmCustomerAreaVO implements Serializable {

    /**
     * 客户编码
     */
    @ApiModelProperty(value = "客户编码")
    private String kunnr;

    /**
     * 公司代码
     */
    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    /**
     * 信贷控制范围
     */
    @ApiModelProperty(value = "信贷控制范围")
    private String kkber;

    /**
     * 信贷控制区的说明
     */
    @ApiModelProperty(value = "信贷控制范围的说明")
    private String kkbtx;


    @Serial
    private static final long serialVersionUID = 1L;
}

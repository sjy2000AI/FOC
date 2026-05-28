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
 * 客户信贷范围视图
 * @TableName mdm_customer_area
 */
@ApiModel(value = "客户信贷范围视图")
@TableName(value ="mdm_customer_area")
@Data
public class MdmCustomerArea extends BaseEntity implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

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
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}

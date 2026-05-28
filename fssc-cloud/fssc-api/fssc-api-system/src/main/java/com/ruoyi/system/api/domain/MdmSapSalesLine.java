package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 销售业务线-信贷范围-产品组主数据
 * @author : guof
 * @date : 2024-3-9
 */
@ApiModel(value = "MdmSapSalesLine",description = "销售业务线-信贷范围-产品组主数据")
@TableName(value ="mdm_sap_sales_line")
@Data
public class MdmSapSalesLine extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "自增ID")
    private Long id;

    @ApiModelProperty(value = "业务线编码")
    private String yline;

    @ApiModelProperty(value = "业务线描述")
    private String ytext;

    @ApiModelProperty(value = "信贷范围")
    private String kkber;

    @ApiModelProperty(value = "信贷范围描述")
    private String kkbtx;

    @ApiModelProperty(value = "产品组")
    private String spart;

    @ApiModelProperty(value = "产品组名称")
    private String vtext;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
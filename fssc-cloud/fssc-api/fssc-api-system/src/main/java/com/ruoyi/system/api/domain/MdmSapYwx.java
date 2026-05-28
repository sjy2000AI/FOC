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
 * 记账用业务线
 * @TableName mdm_sap_ywx
 */
@ApiModel(value = "记账用业务线",description = "")
@TableName(value ="mdm_sap_ywx")
@Data
public class MdmSapYwx extends BaseEntity implements Serializable {
    /**
     * 自增id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "自增ID")
    private Long id ;
    /** 集团 */
    @ApiModelProperty(value = "集团")
    private String mandt ;
    /** 业务线 */
    @ApiModelProperty(value = "业务线")
    private String ywx ;
    /** 业务线描述 */
    @ApiModelProperty(value = "业务线描述")
    private String ywxms ;
    /** 事业部 */
    @ApiModelProperty(value = "事业部")
    private String zzsyb ;
    /** 事业部描述 */
    @ApiModelProperty(value = "事业部描述")
    private String zzsybDes ;
    /** 销售业务线编码 */
    @ApiModelProperty(value = "销售业务线编码")
    private String yline ;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
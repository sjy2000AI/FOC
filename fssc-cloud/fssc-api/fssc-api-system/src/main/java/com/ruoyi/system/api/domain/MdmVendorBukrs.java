package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.JsonDateDeserializer;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 关联方的公司 公司代码与其对应的客户和供应商编码;
 * @author : guof
 * @date : 2024-3-9
 */
@ApiModel(value = "MdmVendorBukrs",description = "关联方的公司 公司代码与其对应的客户和供应商编码")
@TableName(value="mdm_vendor_bukrs")
@Data
public class MdmVendorBukrs extends BaseEntity implements Serializable {
    /** 自增ID */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "自增ID")
    private Long id ;
    /** 客户号 */
    @ApiModelProperty(value = "客户号")
    @JsonProperty("KUNNR")
    private String kunnr ;
    /** 公司代码 */
    @ApiModelProperty(value = "公司代码")
    @JsonProperty("BUKRS")
    private String bukrs ;
    /** 供应商号 */
    @ApiModelProperty(value = "供应商号")
    @JsonProperty("LIFNR")
    private String lifnr ;
    /** 结算与对账上线日期 */
    @ApiModelProperty(value = "结算与对账上线日期")
    @JsonDeserialize(using = JsonDateDeserializer.class)
    @JsonProperty("JSDZSXRQ")
    private Date jsdzsxrq ;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
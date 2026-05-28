package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapInvalidXFlagDeserializer;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * SAP公司代码主数据
 * @TableName mdm_sap_bukrs
 */
@ApiModel(value = "公司主数据基本信息")
@TableName(value ="mdm_sap_bukrs")
@Data
public class MdmSapBukrs  extends BaseEntity implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    @ApiModelProperty(value = "公司名称")
    private String name1;

    @ApiModelProperty(value = "增值税登记号")
    private String stceg;

    @ApiModelProperty(value = "地址")
    private String street;

    @ApiModelProperty(value = "电话")
    private String tel;

    @ApiModelProperty(value = "银行名称")
    private String banka;

    @ApiModelProperty(value = "银行账户号码")
    private String bankn;

    @ApiModelProperty(value = "百分率容差限制")
    private BigDecimal proz2;

    @ApiModelProperty(value = "公司性质（1营销公司）")
    private Integer gstype;

    @ApiModelProperty(value = "未上SAP标识")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer znonsap;

    @ApiModelProperty(value = "货币码")
    private String waers;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}

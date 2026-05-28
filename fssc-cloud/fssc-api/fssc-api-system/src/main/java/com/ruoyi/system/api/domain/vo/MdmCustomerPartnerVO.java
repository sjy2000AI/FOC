package com.ruoyi.system.api.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 客户合作伙伴视图
 *
 * @TableName mdm_customer_partner
 */
@ApiModel(value = "客户合作伙伴视图")
@Data
public class MdmCustomerPartnerVO implements Serializable {

    /**
     * 客户编码
     */
    @ApiModelProperty(value = "客户编码")
    private String kunnr;
    /**
     * 销售组织
     */
    @ApiModelProperty(value = "销售组织")
    private String vkorg;
    /**
     * 分销渠道
     */
    @ApiModelProperty(value = "分销渠道")
    private String vtweg;
    /**
     * 产品组
     */
    @ApiModelProperty(value = "产品组")
    private String spart;
    /**
     * 银行名称
     */
    @ApiModelProperty(value = "银行名称")
    private String parvw;
    /**
     * 业务伙伴的客户号
     */
    @ApiModelProperty(value = "业务伙伴的客户号")
    private String kunn2;
    /**
     * 联系人电话
     */
    @ApiModelProperty(value = "联系人电话")
    private String knref;

    @Serial
    private static final long serialVersionUID = 1L;
}

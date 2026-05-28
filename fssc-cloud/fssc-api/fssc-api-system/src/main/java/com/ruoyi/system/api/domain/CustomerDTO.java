package com.ruoyi.system.api.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: CustomerDTO
 * @description: 封装客户信息
 * @author: guofeng5
 * @createAt: 2024-01-12 17:38
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-12 17:38
 * @comments: 封装客户信息
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "CustomerDTO", description = "封装客户信息")
public class CustomerDTO {

    @ApiModelProperty(value = "客户代码")
    private String customer;

    @ApiModelProperty(value = "客户名称")
    private String customerTxt;

    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "集团")
    private String grpDesc;

    @ApiModelProperty(value = "标准系统")
    private String sysCode;

    @ApiModelProperty(value = "标准系统描述")
    private String sysTxt;

    @ApiModelProperty(value = "开票类型")
    private String invoiceType;

    @ApiModelProperty(value = "开票类型描述")
    private String invoiceTypeDesc;

    @ApiModelProperty(value = "客户备注")
    private String kverm;

    @ApiModelProperty(value = "客户的销售冻结(销售范围)", notes = "0:正常1:冻结")
    private Integer cassd;

    @ApiModelProperty(value = "客户订单冻结(销售范围)")
    private String aufsd;
    
    @ApiModelProperty(value = "公司层记账冻结：公司代码层主数据-sperr")
    private Integer companySperr;
    
    @ApiModelProperty(value = "客户层记账冻结：客户代码层主数据-sperr")
    private Integer basicSperr;

    /**
     * 增值税登记号
     */
    @ApiModelProperty(value = "增值税登记号")
    private String stceg;
}

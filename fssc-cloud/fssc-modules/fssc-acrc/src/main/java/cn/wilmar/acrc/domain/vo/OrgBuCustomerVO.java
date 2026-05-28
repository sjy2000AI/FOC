package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OrgBuCustomerVO {
    /**
     * 销售组织代码
     */
    @ApiModelProperty(value = "销售组织代码")
    private String salesOrg;
    /**
     * 销售组织名称
     */
    @ApiModelProperty(value = "销售组织名称")
    private String salesOrgTxt;
    /**
     * 事业部代码
     */
    @ApiModelProperty(value = "事业部代码")
    private String bu;
    /**
     * 事业部名称
     */
    @ApiModelProperty(value = "事业部名称")
    private String buTxt;
    /**
     * 客户代码
     */
    @ApiModelProperty(value = "客户代码")
    private String customer;
    /**
     * 客户名称
     */
    @ApiModelProperty(value = "客户名称")
    private String customerTxt;
}

package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: AcrcVoucherHeadDTO
 * @Description: 对账模块记账凭证抬头DTO
 * @Author: yangmingrui
 * @CreateAt: 2025-11-04 16:43
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-04 16:43
 * @Comments: 对账模块记账凭证抬头DTO
 * @version: V1.0
 */
@Data
@ApiModel(value = "AcrcVoucherHeadDTO", description = "对账模块记账凭证抬头DTO")
public class AcrcVoucherHeadDTO {

    @ApiModelProperty("公司代码")
    private String companyCode;  

    @ApiModelProperty("审核日期")
    private String auditDate;

    @ApiModelProperty("申请人姓名")
    private String applicantTxt;  

    @ApiModelProperty("申请人域账号")
    private String applicantAd;  

    @ApiModelProperty("成本中心")
    private String costCenter;  

    @ApiModelProperty("业务范围")
    private String businessScope;

    @ApiModelProperty("币种描述")
    private String currencyTxt;  

    @ApiModelProperty("报销事由")
    private String description;  

    @ApiModelProperty("公司名称")
    private String companyTxt;  

    @ApiModelProperty("审核人")
    private String auditName;

    @ApiModelProperty("销售组织")
    private String salesOrg;  

    @ApiModelProperty("本次付款金额")
    private String paymentAmount;  

    @ApiModelProperty("申请人HR工号")
    private String applicant;  

    @ApiModelProperty("HR部门名称")
    private String departmentTxt;

    @ApiModelProperty("成本中心描述")
    private String costCenterTxt;  

    @ApiModelProperty("付款方式")
    private String paymentMethod;  

    @ApiModelProperty(value = "币种", notes = "币种-不传值默认CNY")
    private String currency;  

    @ApiModelProperty("EPM业务类型")
    private String businessType;  

    @ApiModelProperty("HR部门ID")
    private String department;  

    @ApiModelProperty("原系统唯一的单据号")
    private String billNo;  

    @ApiModelProperty("期望付款日")
    private String expectPayDate;  

    @ApiModelProperty("EPM流程类型")
    private String procType;  

    @ApiModelProperty("客户")
    private String customer;  

}

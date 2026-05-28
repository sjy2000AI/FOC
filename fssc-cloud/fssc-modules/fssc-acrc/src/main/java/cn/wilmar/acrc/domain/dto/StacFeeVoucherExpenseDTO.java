package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 账扣费用记账行项目数据类
 * @Author: xinpu
 * @Date: 2026-03-10 10:49
 * @Version: v1.0
 **/
@Data
@ApiModel(value = "StacFeeVoucherExpenseDTO", description = "账扣费用记账行项目数据类")
public class StacFeeVoucherExpenseDTO {
    @ApiModelProperty("产线")
    private String productLine;

    @ApiModelProperty("金额")
    private String amount;

    @ApiModelProperty("费用类型")
    private String expenseType;

    @ApiModelProperty("合同条款附加编号")
    private String contractTermsSubId;

    @ApiModelProperty("成本中心")
    private String costCenter;

    @ApiModelProperty("合同条款编号")
    private String contractTermsId;

    @ApiModelProperty("合同费用名称")
    private String contractTermsType;

    @ApiModelProperty("物料大类")
    private String materiaBigClass;

    @ApiModelProperty("物料中类")
    private String materialMidClass;

    @ApiModelProperty("合同费用期间")
    private String periodCost;

    @ApiModelProperty("信贷控制范围")
    private String kkber;

    @ApiModelProperty("账单扣费名称")
    private String deductionName;

    @ApiModelProperty("扣款类型")
    private String deductionType;

    @ApiModelProperty("业务序号")
    private String sourceItemId;

    @ApiModelProperty("月份")
    private String bizMonth;

    @ApiModelProperty("ACT单号")
    private String actNo;

    @ApiModelProperty("费用投入小类")
    private String costSubtype;
    
    @ApiModelProperty("是否预提/过度凭证（0-否，1-是）")
    private int isYtgd;

    @ApiModelProperty("项目组-归属项目组")
    private String projGroupTxt;

    @ApiModelProperty("原扣款类型（调整凭证时传入）")
    private String oldDeductionType;
}
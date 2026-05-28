package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: AcrcVoucherExpenseDTO
 * @Description: 对账模块记账凭证费用明细DTO
 * @Author: yangmingrui
 * @CreateAt: 2025-11-04 16:53
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-04 16:53
 * @Comments: 对账模块记账凭证费用明细DTO
 * @version: V1.0
 */
@Data
@ApiModel(value = "AcrcVoucherExpenseDTO", description = "对账模块记账凭证费用明细DTO")
public class AcrcVoucherExpenseDTO {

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
}

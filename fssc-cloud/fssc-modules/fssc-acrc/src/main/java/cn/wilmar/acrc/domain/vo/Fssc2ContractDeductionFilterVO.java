package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: Fssc2ContractDeductionFilterVO
 * @Description: 2.0合同扣费信息查询条件VO
 * @Author: yangmingrui
 * @CreateAt: 2025-11-24 22:16
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-24 22:16
 * @Comments: 2.0合同扣费信息查询条件VO
 * @version: V1.0
 */
@Data
@ApiModel("2.0合同扣费信息查询条件VO")
public class Fssc2ContractDeductionFilterVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "合同条款编号")
    private String contractTermsId;

    @ApiModelProperty(value = "合同条款附加编号")
    private String contractTermsSubId;

    @ApiModelProperty(value = "内部审批编号")
    private String orderId;

    @ApiModelProperty(value = "合同条款扣款方式", notes = "合同条款扣款方式：01-账扣;02-票扣")
    private String deductType;

    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "客户")
    private String cust;

    @ApiModelProperty(value = "系统")
    private String sys;
}

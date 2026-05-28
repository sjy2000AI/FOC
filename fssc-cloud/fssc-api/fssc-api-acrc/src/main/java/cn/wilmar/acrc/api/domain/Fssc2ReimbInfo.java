package cn.wilmar.acrc.api.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.api.domain
 * @ClassName: Fssc2ReimbInfo
 * @Description: 2.0流程信息
 * @Author: yangmingrui
 * @CreateAt: 2025-10-24 10:10
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-10-24 10:10
 * @Comments: 2.0流程信息
 * @version: V1.0
 */
@Data
@ApiModel("2.0流程信息")
public class Fssc2ReimbInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("单据号")
    private String businessId;

    @ApiModelProperty("流程实例号")
    private String procInstanceId;

    @ApiModelProperty("流程类型代码")
    private String procType;

    @ApiModelProperty(value = "流程状态代码", notes = "0:审批中,1:审批完成,2:退回,3:作废,4:暂停,5:填单状态,6:历史状态")
    private String status;

    @ApiModelProperty(value = "操作类型代码", notes = "1:启动,2:提交,3:驳回申请人,4:指定步骤驳回,5:撤销,6:提交不保存数据," +
            "7:提交数据至SAP,8:驳回至申请人不需要重走审批,9:申请人加签,10:审批人加签,11:退回至审核岗,12:退回至SAP,13:SAP重新提交")
    private String action;

    @ApiModelProperty("3.0单据号")
    private String ccp3BusinessId;

    @ApiModelProperty("3.0流程类型代码")
    private String ccp3ProcType;

    @ApiModelProperty("报销金额")
    private BigDecimal reimbAmount;

    @ApiModelProperty("付款方式编码")
    private String paymentMethod;

    @ApiModelProperty("付款方式描述")
    private String paymentMethodTxt;

    @ApiModelProperty("借贷项信息")
    private List<Fssc2OnLoanDetail> loanDetailList;

    @ApiModelProperty("账扣凭证信息")
    private List<Fssc2StacDeductionVoucher> stacDeductionVoucherList;
}

package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: BrcrCostDetailDTO
 * @Description: 借贷项-费用明细清单明细
 * @Author: yangmingrui
 * @CreateAt: 2025-12-27 14:19
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-12-27 14:19
 * @Comments: 借贷项-费用明细清单明细
 * @version: V1.0
 */
@Data
@ApiModel(value = "借贷项-费用明细清单", description = "报销单查询的AR借贷项信息")
public class BrcrCostDetailDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "系统", notes = "对应T_BPM_CCP_PROCE_HEAD中的SYS字段")
    private String sys;

    @ApiModelProperty(value = "对账批次号", notes = "对应T_BPM_CCP_PROCE_HEAD中的BATCH_NO字段")
    private String batchNo;

    @ApiModelProperty(value = "借贷项申请单号", notes = "对应T_BPM_CCP_BRCR_COSTDATA中的BUSINESS_ID字段")
    private String brcrId;

    @ApiModelProperty(value = "借贷项行项目流水号", notes = "对应T_BPM_CCP_BRCR_COSTDATA中的ITEM_NUM_BAK字段")
    private int brcrItemNum;

    @ApiModelProperty(value = "借贷项行项目序号", notes = "对应T_BPM_CCP_BRCR_COSTDATA中的ITEM_NUM_INDEX字段")
    private BigDecimal brcrItemIndex;

    @ApiModelProperty(value = "费用名称", notes = "按照修正费用名称(T_BPM_CCP_BRCR_COSTDATA)、转换后费用名称(T_BPM_CCP_BRCR_COSTDATA)和费用名称(T_BPM_CCP_BUSIDIFF_PROC)优先级显示")
    private String expenseName;

    @ApiModelProperty(value = "合同条款编号", notes = "对应T_BPM_CCP_BRCR_COSTDATA中的CONTRACT_TERMS字段")
    private String contractTermsId;

    @ApiModelProperty(value = "合同内部审批单号", notes = ":对应T_BPM_CCP_BRCR_COSTDATA中的ORDERID字段")
    private String orderid;

    @ApiModelProperty(value = "合同约定条款", notes = "对应T_BPM_CCP_BRCR_COSTDATA中的AGREED_TERMS字段")
    private String contractTermsTxt;

    @ApiModelProperty(value = "活动单号", notes = "对应T_BPM_CCP_BRCR_COSTDATA中的ACT_ID字段")
    private String actId;

    @ApiModelProperty(value = "应扣金额", notes = "对应T_BPM_CCP_BRCR_COSTDATA中的CHARGES_AMOUNT字段")
    private BigDecimal amount;

    @ApiModelProperty(value = "实扣金额", notes = "对应T_BPM_CCP_BRCR_COSTDATA中的BUCKLE_AMOUNT字段")
    private BigDecimal buckleAmount;

    @ApiModelProperty(value = "条款已占用金额", notes = "对应T_BPM_CONTRACT_TERM_QC中的sum(DEDUCTION)汇总值")
    private BigDecimal usedAmount;

    @ApiModelProperty(value = "客户编号")
    private String payee;

    @ApiModelProperty(value = "合同编号")
    private String contractId;

    @ApiModelProperty(value = "事业部")
    private String bu;

    @ApiModelProperty(value = "是否前置流程标识")
    private String advance;

    @ApiModelProperty(value = "是否优先处理")
    private String priority;

}

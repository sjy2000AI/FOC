package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: ContractTermQcDTO
 * @Description: 合同扣费记录DTO
 * @Author: yangmingrui
 * @CreateAt: 2025-11-25 9:37
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-25 9:37
 * @Comments: 合同扣费记录DTO
 * @version: V1.0
 */
@Data
@ApiModel("合同扣费记录")
public class ContractTermQcDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "业务编号")
    private String businessId;
    @ApiModelProperty("流程编号")
    private String processId;
    @ApiModelProperty(value = "行项目编号")
    private String itemId;
    @ApiModelProperty(value = "销售组织")
    private String vkorg;
    @ApiModelProperty(value = "客户编码(售达方)")
    private String kunnr;
    @ApiModelProperty(value = "合同编号")
    private String contractId;
    @ApiModelProperty(value = "内部审批单号")
    private String orderid;
    @ApiModelProperty(value = "合同条款编号")
    private String contractTermsId;
    @ApiModelProperty(value = "应扣金额")
    private java.math.BigDecimal amount;
    @ApiModelProperty(value = "扣款金额")
    private java.math.BigDecimal deduction;
    @ApiModelProperty(value = "申请单状态:已提交0，审批完成1，作废3，已冲销状态CX")
    private String status;
    @ApiModelProperty(value = "计提/扣款日期")
    private java.sql.Timestamp createAt;
    @ApiModelProperty(value = "所属系统代码")
    private String kdgrp;
    @ApiModelProperty(value = "所属系统名称")
    private String ktext;
    @ApiModelProperty(value = "所属期间")
    private String deductionRange;
    @ApiModelProperty(value = "扣费起始日期")
    private Date chargesDateFrom;
    @ApiModelProperty(value = "扣费截止日期")
    private Date chargesDateTo;
    @ApiModelProperty(value = "会计凭证号码")
    private String belnr;
    @ApiModelProperty(value = "会计凭证行项目")
    private String buzei;
    @ApiModelProperty(value = "财年")
    private String gjahr;
    @ApiModelProperty(value = "报销单号")
    private String eaNo;
    @ApiModelProperty(value = "报销单行项目号")
    private String eaItemNo;
    @ApiModelProperty(value = "报销时间")
    private java.sql.Timestamp eaDate;
    @ApiModelProperty(value = "EPM业务单据类型（描述）")
    private String eaType;
    @ApiModelProperty(value = "EPM业务单据报销金额")
    private java.math.BigDecimal eaAmount;
    @ApiModelProperty(value = "CCP流程类型")
    private String ccpProcType;
    @ApiModelProperty(value = "费用名称")
    private String costName;
    @ApiModelProperty(value = "EPM活动单号")
    private String eaOrderNo;
    @ApiModelProperty(value = "EPM支付方式")
    private String eaPayType;
    @ApiModelProperty(value = "EPM报销单提交日期")
    private java.sql.Timestamp eaCreateAt;
    @ApiModelProperty(value = "EPM报销单提交日期")
    private java.sql.Timestamp eaLastModifyAt;
    @ApiModelProperty(value = "计提/占用月份")
    private String occupyMonth;
    @ApiModelProperty(value = "计算区间")
    private String calcuSection;
    @ApiModelProperty("合同条款附加编号")
    private String contractTermsSubId;
}

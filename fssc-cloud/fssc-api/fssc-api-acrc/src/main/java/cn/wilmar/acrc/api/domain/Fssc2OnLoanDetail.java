package cn.wilmar.acrc.api.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 借贷项信息
 * @date 2025/8/18 14:08
 */
@Data
public class Fssc2OnLoanDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 系统
     */
    private String sys;
    /**
     * 对账批次号
     */
    private String batchno;
    /**
     * 借贷项申请单号
     */
    private String brcrid;
    /**
     * 借贷项行项目流水号
     */
    private String brcritemnum;
    /**
     * 借贷项行项目序号
     */
    private String brcritemindex;
    /**
     * 费用名称
     */
    private String expensename;
    /**
     * 合同条款编号
     */
    private String contracttermsid;
    /**
     * 合同内部审批单号
     */
    private String orderid;
    /**
     * 合同约定条款
     */
    private String contracttermstxt;
    /**
     * 活动单号
     */
    private String actid;
    /**
     * 应扣金额
     */
    private BigDecimal amount;
    /**
     * 实扣金额
     */
    private BigDecimal buckleamount;
    /**
     * 条款已占用金额
     */
    private BigDecimal usedamount;
    /**
     * 是否活动状态
     */
    private String active;
    /**
     * 报销金额
     */
    private BigDecimal reamount;
    /**
     * EPM申请单状态
     */
    private String status;
    /**
     * 收款人
     */
    private String payee;
    /**
     * EPM申请单号
     */
    private String businessId;
    /**
     * EPM申请单流程编号
     */
    private String processId;
    /**
     * 合同费用标识
     */
    private String htfyType;
    /**
     * 行号
     */
    private String rowno;
    /**
     * 合同编号
     */
    private String contractid;
    /**
     * CCP账扣申请单号
     */
    private String qz01BusiId;
    /**
     * CCP账扣申请单行项目编号
     */
    private String qz01ItemNum;
    /**
     * 是否优先处理字段：Y是，N否
     */
    private String priority;

    private String seqNo;
}

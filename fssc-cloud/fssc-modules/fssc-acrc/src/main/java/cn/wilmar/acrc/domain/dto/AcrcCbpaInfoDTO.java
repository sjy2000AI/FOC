package cn.wilmar.acrc.domain.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zhouming
 */
@Data
public class AcrcCbpaInfoDTO {
    // 1.长陈计划单费用申请单主表 BPMDB.T_FORM_ME_APPLY_CCFOR_COSTMAIN
    // 申请人：APPLICANT_TXT
    private String applicantTxt;
    // 申请部门：DEPARTMENT_TXT
    private String departmentTxt;
    // 费用申请单编号：APPLY_NO
    private String applyNo;
    // 计划金额：PLAN_AMOUNT
    private BigDecimal planAmount;
    // 年YEAR月MONTH
    private String years;
    // 2.长陈计划单费用申请明细表 BPMDB.T_FORM_ME_PLAN_ORDER_DETAIL
    // 费用明细编号：ITEM_FEE_NO
    private String itemFeeNo;
    // 产品线ID：PRODUCT_LINE_ID
    private String productLineId;
    // 产品线编码
    private String productLineCode;
    // 产品线名称：PRODUCT_LINE_TXT
    private String productLineTxt;
    // 费用投入小类-费用预算类型：BUDGET_COST_TXT
    private String budgetCostTxt;
    // 项目组-归属项目组：PROJ_GROUP_TXT
    private String projGroupTxt;
    // 核准后可支付金额 =明细表中费用可支付A CHECK_AMOUNT_A+费用可支付B CHECK_AMOUNT_B
    // 核准金额：CHECK_AMOUNT
    private BigDecimal checkAmount;
    // 可支付金额=明细表中费用可支付金额A PAY_AMOUNT_A + 费用可支付B PAY_AMOUNT_B
    // 可支付金额：CANPAY_AMOUNT
    private BigDecimal canpayAmount;
    // 自增常量
    // 明细类型：D_TYPE
    private String dType;
    // 增加门店信息字段CNEPM-38401-xinpu20210226
    // 门店信息，长度最大1000个字符，多个门店信息以“/”分割合并
    // 数据库信息：BPMDB.T_FORM_ME_APPLY_CCFOR_COSTMAIN的STORES_TXT字段
    private String storeTxt;
    // 费用投入小类-费用预算类型：BUDGET_COST
    private String budgetCostId;
    //活动单单据类型
    private String cbpaTypeCode;
    // 标准系统
    private String standardSystemId;
    private String standardSystemTxt;

}

package cn.wilmar.acrc.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Author: liuliwen
 * @Date: 2025-05-15 10:14
 * @Description: 我司未开票明细(智能对账批次汇总)
 * @Version: 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AcrcInvcngOurcmpnySumReq implements Serializable {

    //当前页码
    private Integer pageNo;

    //每页数量
    private Integer pageSize;

    //当前用户
    private String ad;

    //是否显示总数
    private boolean showTotal;

    //序号
    private Long id;

    //是否超期
    private String isOverdue;

    //距固定交票日天数
    private Integer arrivalRegularInvoicingDateNumDays;

    //是否系统异常
    private String isSystemException;

    //系统异常提示
    private String systemExceptionPrompt;

    //状态
    private String status;

    //公司代码
    private String orderInvoiceIssuanceToCompanyCode;

    //公司名称
    private String orderInvoiceIssuanceToCompanyDescription;

    //销售组织代码
    private String orderSalesOrganizationCode;

    //销售组织描述
    private String orderSalesOrganizationDescription;

    //事业部代码
    private String managementBusinessUnitCode;

    //事业部描述
    private String managementBusinessUnitDescription;

    //所属集团
    private String mainCustomerBillingGroupDescription;

    //系统代码
    private String orderBillingSystemCode;

    //系统描述
    private String orderBillingSystemDescription;

    //客户编码
    private String deliverySoldToCode;

    //客户名称
    private String deliverySoldToName;

    //客户中类代码
    private String customerMiddleCategoryCode;

    //客户中类
    private String customerMiddleCategoryDescription;

    //客户小类代码
    private String customerSubCategoryCode;

    //客户小类
    private String customerSubCategoryDescription;

    //对账信息来源
    private String accountReconciliationSource;

    //赊销期限
    private String paymentConditionCode;

    //是否开票前置
    private String invoicingPreset;

    //结算单号
    private String settlementOrderNumber;

    //对账类型
    private String reconciliationType;

    //送达方代码
    private String deliveryShipToCode;

    //送达方名称
    private String deliveryShipToName;

    //是否贸易订单
    private String orderOverallStatus;

    //厂编编码
    private String materialManufacturerCode;

    //厂编描述
    private String materialManufacturerDescription;

    //生产线编码
    private String orderProductionLineCode;

    //生产线描述
    private String orderProductionLineDescription;

    //欠款总额汇总
    private BigDecimal chargebackAmountSummary;

    //应对账日期
    private String responseAccountReconciliationDate;

    //对账批次号
    private String accountReconciliationBatchNumber;

    //对账批次生成日期
    private String accountReconciliationBatchGenerationDate;

    //流程号
    private String processTypeCode;

    //流程描述
    private String processTypeDescription;

    //流程发起日期
    private String procStartDate;

    //流程耗时
    private BigDecimal approvalTimeEffectiveness;

    //流程目前所在节点
    private String processNodeDescription;

    //对账完成日期
    private String accountReconciliationCompletionDate;

    //超期未生成对账批次天数
    private Integer overdueUnGeneratedAccountReconciliationBatchDate;

    //超期未完成对账批次天数
    private Integer overdueUnExecutedAccountReconciliationBatchDate;

    //业务员
    private String salesman;

    //交票日
    private String invoicingDate;

    //增量时间戳
    private String deltaTime;

    //删除标识
    private Integer isPhysicalDelivery;

}

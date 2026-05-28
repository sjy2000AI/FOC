package cn.wilmar.acrc.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Author: liuliwen
 * @Date: 2025-05-15 10:14
 * @Description: 我司未开票明细
 * @Version: 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AcrcInvcngOurcmpnyReq implements Serializable {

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
    private Integer daysToFixedInvoiceDate;

    //是否系统异常
    private String isSystemException;

    //系统异常提示
    private String systemExceptionPrompt;

    //状态
    private String status;

    //公司代码
    private String companyCode;

    //公司名称
    private String companyName;

    //销售组织代码
    private String salesOrgCode;

    //销售组织描述
    private String salesOrgDescription;

    //事业部代码
    private String businessUnitCode;

    //事业部描述
    private String businessUnitDescription;

    //所属集团
    private String groupName;

    //系统代码
    private String systemCode;

    //系统描述
    private String systemDescription;

    //客户编码
    private String customerCode;

    //客户名称
    private String customerName;

    //客户中类代码
    private String customerMidCategoryCode;

    //客户中类
    private String customerMidCategory;

    //客户小类代码
    private String customerSubCategoryCode;

    //客户小类
    private String customerSubCategory;

    //对账信息来源
    private String accountReconciliationSource;

    //赊销期限
    private String paymentTermCode;

    //是否开票前置
    private String isInvoicePreIssued;

    //对账类型
    private String reconciliationType;

    //送达方代码
    private String shipToCode;

    //送达方名称
    private String shipToName;

    //是否贸易订单
    private String overallOrderStatus;

    //厂编编码
    private String plantCode;

    //厂编描述
    private String plantDescription;

    //生产线编码
    private String productionLineCode;

    //生产线描述
    private String productionLineDescription;

    //销售订单
    private String salesOrderNo;

    //销售提单
    private String deliveryNoteNo;

    //提单行项目号
    private String deliveryLineItemNo;

    //提单行项目金额
    private BigDecimal deliveryAmount;

    //PGI日期
    private String pgiDate;

    //系统发票
    private String systemInvoiceNo;

    //系统发票日期
    private String systemInvoiceDate;

    //系统发票金额
    private BigDecimal systemInvoiceAmount;

    //原提单号
    private String originalDeliveryNoteNo;

    //原提单行项目
    private String originalDeliveryLineItemNo;

    //欠款金额汇总
    private BigDecimal chargebackAmountSummary;

    //是否拆分
    private String isSplit;

    //应对账日期
    private String responseReconciliationDate;

    //对账批次号
    private String reconciliationBatchNo;

    //对账批次生成日期
    private String reconciliationBatchGenerateDate;

    //对账完成日期
    private String reconciliationCompleteDate;

    //超期未生成对账批次天数
    private Integer overdueUncreatedBatchDays;

    //超期未完成对账天数
    private Integer overdueUnexecutedBatchDays;

    //业务员
    private String salesman;

    //交票日
    private String invoiceDate;

    //增量时间戳
    private String deltaTime;

    //删除标识
    private Integer isPhysicallyDeleted;

    //物料号
    private String materialCode;

    //物料描述
    private String materialName;

    //数量
    private BigDecimal deliveryQty;

    //客户采购订单号
    private String customerPurchaseOrderNo;

    //开票状态
    private String invoiceStatus;

}

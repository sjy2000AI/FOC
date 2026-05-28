package cn.wilmar.acrc.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 活动弄的直销费用
 * @date 2025/8/18 14:42
 */
@Data
public class Fssc2DirectSaleDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 单据号
     */
    private String businessId;
    /**
     * 流程类型
     */
    private String procType;
    /**
     * 业务线
     */
    private String businessLineCode;
    /**
     * 业务线
     */
    private String businessLineTxt;
    /**
     * kmis活动申请单ID
     */
    private String actvApplyId;
    /**
     * kmis活动申请单号
     */
    private String actvApplyNo;
    /**
     * kmis直销费明细ID
     */
    private String actvDsDetailId;
    /**
     * kmis直销费明细编号
     */
    private String actvDsDetailNo;
    /**
     * 产线
     */
    private String prdLine;
    /**
     * 产线描述
     */
    private String prdLineTxt;
    /**
     * 标准系统
     */
    private String system;
    /**
     * 标准系统描述
     */
    private String systemTxt;
    /**
     * 预算金额
     */
    private BigDecimal budgetAmount;
    /**
     * 收款人类型
     */
    private String vendorType;
    /**
     * 收款人
     */
    private String vendor;
    /**
     * 收款人描述
     */
    private String vendorTxt;
    /**
     * 费用投入大类
     */
    private String bigClass;
    /**
     * 费用投入大类描述
     */
    private String bigClassTxt;
    /**
     * 费用投入中类
     */
    private String middleClass;
    /**
     * 费用投入中类描述
     */
    private String middleClassTxt;
    /**
     * 费用投入小类
     */
    private String littleClass;
    /**
     * 费用投入小类描述
     */
    private String littleClassTxt;
    /**
     * 活动开始日期
     */
    private Date actvStartDate;
    /**
     * 活动结束日期
     */
    private Date actvEndDate;
    /**
     * 门店
     */
    private String store;
    /**
     * 门店描述
     */
    private String storeTxt;
    /**
     * 实际开始日期
     */
    private Date actualStartDate;
    /**
     * 实际结束日期
     */
    private Date actualEndDate;
    /**
     * 报销金额
     */
    private BigDecimal reimbAmount;
    /**
     * 税率
     */
    private String taxRate;
    /**
     * 税率描述
     */
    private String taxRateTxt;
    /**
     * 税码
     */
    private String taxCode;
    /**
     * 税额
     */
    private BigDecimal taxAmount;
    /**
     * 报销金额（不含税）
     */
    private BigDecimal reimbAmountNoTax;
    /**
     * 收款人SAP CODE（费用投入小类为677直销佣金时，需存客户号）
     */
    private String vendorSapCode;
    /**
     * 票税金额
     */
    private BigDecimal virtualInvoiceTaxAmount;
    /**
     * 促销品领用方式
     */
    private String receiveMethod;
    /**
     * 促销品领用方式描述
     */
    private String receiveMethodTxt;

    /**
     * 赠品物料ID
     */
    private String giftMaterialID;
    /**
     * 赠品物料Code
     */
    private String giftMaterialCode;
    /**
     * 赠品物料描述
     */
    private String giftMaterialDesc;
    /**
     * 数量
     */
    private BigDecimal giftNumber;
    /**
     * 标准单价
     */
    private BigDecimal standardPrice;

    /**
     * 摘要
     */
    private String description;
    /**
     * 成本中心
     */
    private String costCenter;
    /**
     * 成本中心描述
     */
    private String costCenterTxt;

    /**
     * 纠偏金额
     */
    private BigDecimal correctionAmount;

    /**
     * 信贷范围编码
     */
    private String kkber;
    /**
     * 信贷范围描述
     */
    private String kkbtx;
    /**
     * 序号
     */
    private String seqNo;

}

package cn.wilmar.acrc.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 活动单广告费明细
 * @date 2025/8/18 15:43
 */
@Data
public class Fssc2AdvtDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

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
     * kmis广告费明细ID
     */
    private String actvAdvtDetailId;
    /**
     * kmis广告费明细编号
     */
    private String actvAdvtDetailNo;
    /**
     * 费用分摊类型
     */
    private String appoType;
    /**
     * 费用分摊类型描述
     */
    private String appoTypeTxt;
    /**
     * 分摊比例？
     */
    private String appoInfo;
    /**
     * 归属项目组
     */
    private String projGroup;
    /**
     * 归属项目组描述
     */
    private String projGroupTxt;
    /**
     * 产线
     */
    private String prdLine;
    /**
     * 产线描述
     */
    private String prdLineTxt;
    /**
     * 品牌
     */
    private String brand;
    /**
     * 品牌描述
     */
    private String brandTxt;
    /**
     * 品种
     */
    private String variety;
    /**
     * 品种描述
     */
    private String varietyTxt;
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
     * 实际开始日期
     */
    private Date actualStartDate;
    /**
     * 实际结束日期
     */
    private Date actualEndDate;
    /**
     * 报销说明
     */
    private String reimbDesc;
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
    private BigDecimal amountNoTax;
    /**
     * 电商系统
     */
    private String onlineRetailersSys;
    /**
     * 电商系统描述
     */
    private String onlineRetailersSysTxt;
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
     * 渠道ID
     */
    private String channel;
    /**
     * 渠道
     */
    private String channelTxt;
    /**
     * 标准系统ID
     */
    private String system;
    /**
     * 标准系统
     */
    private String systemTxt;
}

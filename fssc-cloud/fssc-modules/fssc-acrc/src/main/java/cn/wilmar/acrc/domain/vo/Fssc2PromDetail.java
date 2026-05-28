package cn.wilmar.acrc.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 活动单促销费明细
 * @date 2025/8/18 14:33
 */
@Data
public class Fssc2PromDetail implements Serializable {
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
     * 业务线描述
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
     * kmis促销费明细ID
     */
    private String actvPromDetailId;
    /**
     * kmis促销费明细编号
     */
    private String actvPromDetailNo;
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
     * 规格
     */
    private String spec;
    /**
     * 规格描述
     */
    private String specTxt;
    /**
     * 终端促销价
     */
    private BigDecimal promPrice;
    /**
     * A（我司承担金额）
     */
    private BigDecimal appoAmount;
    /**
     * 维度
     */
    private String dimension;
    /**
     * 维度描述
     */
    private String dimensionTxt;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 渠道描述
     */
    private String channelTxt;
    /**
     * 归属项目组
     */
    private String projGroup;
    /**
     * 归属项目组描述
     */
    private String projGroupTxt;
    /**
     * 标准系统
     */
    private String system;
    /**
     * 标准系统描述
     */
    private String systemTxt;
    /**
     * 费用分摊类型
     */
    private String appoType;
    /**
     * 费用分摊类型描述
     */
    private String appoTypeTxt;
    /**
     * 分摊比例
     */
    private String appoInfo;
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
     * 数量
     */
    private BigDecimal quantity;
    /**
     * 单价
     */
    private BigDecimal unitPrice;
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
     * 促销品领用方式
     */
    private String receiveMethod;
    /**
     * 促销品领用方式描述
     */
    private String receiveMethodTxt;
    /**
     * 保存的活动变更单ID
     */
    private String refActvApplyId;
    /**
     * 保存的活动变更单号
     */
    private String refActvApplyNo;
    /**
     * 票税金额
     */
    private BigDecimal virtualInvoiceTaxAmount;

    /**
     * 表单类型
     */
    private String actPromReimbType;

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
     * 纠偏金额
     */
    private BigDecimal correctionAmount;

    /**
     * 打包营销费用投入类型标识
     */
    private String refIDLastYear;

    /**
     * 产线编码
     */
    private String prdLineCode;
    /**
     * 品牌Code
     */
    private String brandCode;
    /**
     * 品种Code
     */
    private String varietyCode;
    /**
     * 归属项目组Code
     */
    private String projGroupCode;

    /**
     * 促销项目类型ID
     */
    private String spItemTypeID;
    /**
     * 促销项目类型名称
     */
    private String spItemTypeName;

    /**
     * 子单单号
     */
    private String subBusinessId;
    /**
     * 业务线ID
     */
    private String businessLineId;
    /**
     * 原始报销金额
     */
    private BigDecimal orgReimbAmount;
}

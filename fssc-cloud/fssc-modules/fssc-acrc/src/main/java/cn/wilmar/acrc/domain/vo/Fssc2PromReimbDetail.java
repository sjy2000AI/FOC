package cn.wilmar.acrc.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 基本促销费报销明细
 * @date 2025/8/18 14:17
 */
@Data
public class Fssc2PromReimbDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 单据编号
     */
    private String businessId;
    /**
     * 流程类型
     */
    private String procType;
    /**
     * 费用申请单ID
     */
    private String applyId;
    /**
     * 费用单编号
     */
    private String applyNo;
    /**
     * 费用单明细编号
     */
    private String itemFeeNo;
    /**
     * 费用预算类型
     */
    private String budgetCostId;
    /**
     * 费用预算类型描述
     */
    private String budgetCostTxt;
    /**
     * 分公司
     */
    private String branchCompanyId;
    /**
     * 分公司描述
     */
    private String branchCompanyTxt;
    /**
     * 渠道类型
     */
    private String channelTypeId;
    /**
     * 渠道类型描述
     */
    private String channelTypeTxt;
    /**
     * 年
     */
    private String year;
    /**
     * 月
     */
    private String month;
    /**
     * 直销部
     */
    private String directMarkDepId;
    /**
     * 直销部描述
     */
    private String directMarkDepTxt;
    /**
     * 产品线
     */
    private String productLineId;
    /**
     * 产品线描述
     */
    private String productLineTxt;
    /**
     * 归属项目组
     */
    private String projGroupId;
    /**
     * 归属项目组描述
     */
    private String projGroupTxt;
    /**
     * 标准系统
     */
    private String systemId;
    /**
     * 标准系统描述
     */
    private String systemTxt;
    /**
     * 门店
     */
    private String store;
    /**
     * 门店描述
     */
    private String storeTxt;
    /**
     * 收款人
     */
    private String vendor;
    /**
     * 收款人描述
     */
    private String vendorTxt;
    /**
     * 收款人类型
     */
    private String vendorType;
    /**
     * 核准A（营销公司承担）金额
     */
    private BigDecimal checkAmountA;
    /**
     * 核准B（经销商/直销部承担）金额
     */
    private BigDecimal checkAmountB;
    /**
     * 费用可支付A（营销公司承担）金额
     */
    private BigDecimal payAmountA;
    /**
     * 费用可支付B（经销商/直销部承担）金额
     */
    private BigDecimal payAmountB;
    /**
     * 本次报销营销公司承担金额
     */
    private BigDecimal undtkAmountA;
    /**
     * 本次报销直销部承担金额
     */
    private BigDecimal undtkAmountB;
    /**
     * 本次报销金额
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
     * 税额
     */
    private BigDecimal taxAmount;
    /**
     * 本次报销金额（不含税）
     */
    private BigDecimal reimbAmountNotax;
    /**
     * 城市级别
     */
    private String cityLevel;
    /**
     * 城市级别描述
     */
    private String cityLevelTxt;
    /**
     * 业务员类型
     */
    private String salesmanType;
    /**
     * 成本中心
     */
    private String costCenter;
    /**
     * 成本中心描述
     */
    private String costCenterTxt;
    /**
     * 关联费用申请单ID
     */
    private String refApplyId;
    /**
     * 关联费用申请单号
     */
    private String refApplyNo;
    /**
     * 费用明细单ID
     */
    private String itemFeeId;
    /**
     * 票税金额
     */
    private BigDecimal invTaxAmount;
    /**
     * 营销公司承担票税金额
     */
    private BigDecimal undtkTaxAmountA;
    /**
     * 直销部承担票税金额
     */
    private BigDecimal undtkTaxAmountB;
    /**
     * 品牌ID
     */
    private String brandId;
    /**
     * 品牌
     */
    private String brandTxt;
    /**
     * 品种ID
     */
    private String varietyId;
    /**
     * 品种
     */
    private String varietyTxt;
    /**
     * 促销目录类别
     */
    private String salesCategoryId;
    /**
     * 经销/直销标识ID
     */
    private String saleTypeId;
    /**
     * 经销/直销标识NAME
     */
    private String saleTypeName;
    /**
     * 产品线Code
     */
    private String productLineCode;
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
     * 序号
     */
    private String seqNo;
}

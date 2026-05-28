package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 数据平台营销毛利表
 *
 * @TableName acrc_market_gross_profit
 */
@ApiModel(value = "数据平台营销毛利表")
@TableName(value = "acrc_market_gross_profit")
@Data
public class AcrcMarketGrossProfit implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 年月
     */
    @ApiModelProperty("年月")
    @TableField("`year_month`")
    private String yearMonth;
    /**
     * 公司代码
     */
    @ApiModelProperty("公司代码")
    private String companyCode;
    /**
     * 公司描述
     */
    @ApiModelProperty("公司描述")
    private String companyName;
    /**
     * 分公司代码
     */
    @ApiModelProperty("分公司代码")
    private String branchCode;
    /**
     * 分公司描述
     */
    @ApiModelProperty("分公司描述")
    private String branchName;
    /**
     * 工厂代码
     */
    @ApiModelProperty("工厂代码")
    private String factoryCode;
    /**
     * 工厂描述
     */
    @ApiModelProperty("工厂描述")
    private String factoryName;
    /**
     * 工厂五位码
     */
    @ApiModelProperty("工厂五位码")
    @TableField("factory_code_5digit")
    private String factoryCode5Digit;
    /**
     * 事业部代码
     */
    @ApiModelProperty("事业部代码")
    private String businessCode;
    /**
     * 事业部描述
     */
    @ApiModelProperty("事业部描述")
    private String businessName;
    /**
     * 客户代码
     */
    @ApiModelProperty("客户代码")
    private String customerCode;
    /**
     * 客户描述
     */
    @ApiModelProperty("客户描述")
    private String customerName;
    /**
     * 物料代码
     */
    @ApiModelProperty("物料代码")
    private String materialCode;
    /**
     * 物料描述
     */
    @ApiModelProperty("物料描述")
    private String materialName;
    /**
     * 物料产线代码
     */
    @ApiModelProperty("物料产线代码")
    private String productLineCode;
    /**
     * 物料产线描述
     */
    @ApiModelProperty("物料产线描述")
    private String productLineName;
    /**
     * 产线/产品类别代码
     */
    @ApiModelProperty("产线/产品类别代码")
    private String productCategoryCode;
    /**
     * 产线/产品类别描述
     */
    @ApiModelProperty("产线/产品类别描述")
    private String productCategoryName;
    /**
     * 产线-标准代码
     */
    @ApiModelProperty("产线-标准代码")
    private String standardLineCode;
    /**
     * 产线-标准描述
     */
    @ApiModelProperty("产线-标准描述")
    private String standardLineName;
    /**
     * 产线-项目组代码
     */
    @ApiModelProperty("产线-项目组代码")
    private String projectTeamCode;
    /**
     * 产线-项目组描述
     */
    @ApiModelProperty("产线-项目组描述")
    private String projectTeamName;
    /**
     * 物料大类代码
     */
    @ApiModelProperty("物料大类代码")
    private String materialMajorClassCode;
    /**
     * 物料大类描述
     */
    @ApiModelProperty("物料大类描述")
    private String materialMajorClassName;
    /**
     * 物料中类代码
     */
    @ApiModelProperty("物料中类代码")
    private String materialMidClassCode;
    /**
     * 物料中类描述
     */
    @ApiModelProperty("物料中类描述")
    private String materialMidClassName;
    /**
     * 物料小类代码
     */
    @ApiModelProperty("物料小类代码")
    private String materialSubClassCode;
    /**
     * 物料小类描述
     */
    @ApiModelProperty("物料小类描述")
    private String materialSubClassName;
    /**
     * 物料小小类代码
     */
    @ApiModelProperty("物料小小类代码")
    private String materialSubSubClassCode;
    /**
     * 物料小小类描述
     */
    @ApiModelProperty("物料小小类描述")
    private String materialSubSubClassName;
    /**
     * 品牌代码
     */
    @ApiModelProperty("品牌代码")
    private String brandCode;
    /**
     * 品牌描述
     */
    @ApiModelProperty("品牌描述")
    private String brandName;
    /**
     * 业务线代码
     */
    @ApiModelProperty("业务线代码")
    private String businessLineCode;
    /**
     * 业务线描述
     */
    @ApiModelProperty("业务线描述")
    private String businessLineName;
    /**
     * 销售办公室代码
     */
    @ApiModelProperty("销售办公室代码")
    private String salesOfficeCode;
    /**
     * 销售办公室描述
     */
    @ApiModelProperty("销售办公室描述")
    private String salesOfficeName;
    /**
     * 客户组代码
     */
    @ApiModelProperty("客户组代码")
    private String customerGroupCode;
    /**
     * 客户组描述
     */
    @ApiModelProperty("客户组描述")
    private String customerGroupName;
    /**
     * 客户中类代码
     */
    @ApiModelProperty("客户中类代码")
    private String customerMidClassCode;
    /**
     * 客户中类描述
     */
    @ApiModelProperty("客户中类描述")
    private String customerMidClassName;
    /**
     * 客户统驭科目代码
     */
    @ApiModelProperty("客户统驭科目")
    private String customerMainAccountCode;
    /**
     * 客户统驭科目描述
     */
    @ApiModelProperty("客户统驭科目描述")
    private String customerMainAccountName;
    /**
     * 订单原因代码
     */
    @ApiModelProperty("订单原因代码")
    private String orderReasonCode;
    /**
     * 订单原因描述
     */
    @ApiModelProperty("订单原因描述")
    private String orderReasonName;
    /**
     * 系统发票类型代码
     */
    @ApiModelProperty("系统发票类型代码")
    private String invoiceTypeCode;
    /**
     * 系统发票类型描述
     */
    @ApiModelProperty("系统发票类型描述")
    private String invoiceTypeName;
    /**
     * Y601价格来源
     */
    @ApiModelProperty("Y601价格来源")
    private String y601PriceSource;
    /**
     * Y601价格来源单号
     */
    @ApiModelProperty("Y601价格来源单号")
    private String y601PriceSourceOrderNum;
    /**
     * 集团福利团购
     */
    @ApiModelProperty("集团福利团购")
    private String groupBenefitsGroupBuying;
    /**
     * 订单渠道
     */
    @ApiModelProperty("订单渠道")
    private String orderChannel;
    /**
     * 销售数量(基本单位)
     */
    @ApiModelProperty("销售数量(基本单位)")
    private BigDecimal salesQuantityBasicUnit;
    /**
     * 销售数量(MT)
     */
    @ApiModelProperty("销售数量(MT)")
    private BigDecimal salesQuantity;
    /**
     * 销售收入(CNY)
     */
    @ApiModelProperty("销售收入(CNY)")
    private BigDecimal salesIncome;
    /**
     * 税额(CNY)
     */
    @ApiModelProperty("税额(CNY)")
    private BigDecimal taxAmount;
    /**
     * 总价(CNY)
     */
    @ApiModelProperty("总价(CNY)")
    private BigDecimal totalPrice;
    /**
     * 销售成本(CNY)
     */
    @ApiModelProperty("销售成本(CNY)")
    private BigDecimal salesCost;
    /**
     * 工厂成本(CNY)
     */
    @ApiModelProperty("工厂成本(CNY)")
    private BigDecimal factoryCost;
    /**
     * 压榨结价后工厂成本
     */
    @ApiModelProperty("压榨结价后工厂成本")
    private BigDecimal extractionFinalPricedFactoryCost;
    /**
     * 包装油结价后工厂成本
     */
    @ApiModelProperty("包装油结价后工厂成本")
    private BigDecimal packagedOilFinalPricedFactoryCost;
    /**
     * 客户定价PR60
     */
    @ApiModelProperty("客户定价PR60")
    private BigDecimal customerFixedPricePr60;
    /**
     * 客户折价K601
     */
    @ApiModelProperty("客户折价K601")
    private BigDecimal customerDiscountK601;
    /**
     * 客户折价Y601
     */
    @ApiModelProperty("客户折价Y601")
    private BigDecimal customerDiscountY601;
    /**
     * 客户折价X601
     */
    @ApiModelProperty("客户折价X601")
    private BigDecimal customerDiscountX601;
    /**
     * 客户折价X604
     */
    @ApiModelProperty("客户折价X604")
    private BigDecimal customerDiscountX604;
    /**
     * 客户物料折扣率K602
     */
    @ApiModelProperty("客户物料折扣率K602")
    private BigDecimal customerMaterialDiscountRateK602;
    /**
     * 客户物料折扣率Y602
     */
    @ApiModelProperty("客户物料折扣率Y602")
    private BigDecimal customerMaterialDiscountRateY602;
    /**
     * 客户折价Y604
     */
    @ApiModelProperty("客户折价Y604")
    private BigDecimal customerDiscountY604;
    /**
     * 客户折价K604
     */
    @ApiModelProperty("客户折价K604")
    private BigDecimal customerDiscountK604;
    /**
     * 客户促销减价K701
     */
    @ApiModelProperty("客户促销减价K701")
    private BigDecimal customerPromotionReductionK701;
    /**
     * 客户促销减价Y701B
     */
    @ApiModelProperty("客户促销减价Y701B")
    private BigDecimal customerPromotionReductionY701b;
    /**
     * 客户加价K801
     */
    @ApiModelProperty("客户加价K801")
    private BigDecimal customerPriceIncreaseK801;
    /**
     * 客户加价Y801
     */
    @ApiModelProperty("客户加价Y801")
    private BigDecimal customerPriceIncreaseY801;
    /**
     * 客户加价K802
     */
    @ApiModelProperty("客户加价K802")
    private BigDecimal customerPriceIncreaseK802;
    /**
     * 客户加价Y802
     */
    private BigDecimal customerPriceIncreaseY802;
    /**
     * 代收发运点运费加价YD01
     */
    @ApiModelProperty("代收发运点运费加价YD01")
    private BigDecimal collectShippingPointFreightIncreaseYd01;
    /**
     * 发运点运费加价KD01
     */
    @ApiModelProperty("发运点运费加价KD01")
    private BigDecimal shippingPointFreightIncreaseKd01;
    /**
     * 客户折扣率K603
     */
    @ApiModelProperty("客户折扣率K603")
    private BigDecimal customerDiscountRateK603;
    /**
     * 客户折扣率Y603
     */
    @ApiModelProperty("客户折扣率Y603")
    private BigDecimal customerDiscountRateY603;
    /**
     * 结算基础价与扣利ZYXK
     */
    @ApiModelProperty("结算基础价与扣利ZYXK")
    private BigDecimal settlementCostPriceAfterProfitDeductZyxk;
    /**
     * 结算基价PI60
     */
    @ApiModelProperty("结算基价PI60")
    private BigDecimal settlementBasePricePi60;
    /**
     * 工厂直发运费KD00
     */
    @ApiModelProperty("工厂直发运费KD00")
    private BigDecimal factoryDirectShippingFreightKd00;
    /**
     * 工厂承担赠品百分比K100
     */
    @ApiModelProperty("工厂直发运费KD00")
    private BigDecimal factoryUndertakeGiftPercentK100;
    /**
     * 营销公司承担赠品百分比Y100
     */
    @ApiModelProperty("营销公司承担赠品百分比Y100")
    private BigDecimal marketingCompanyUndertakeGiftPercentY100;
    /**
     * 经销价加价KD11
     */
    @ApiModelProperty("经销商加价KD11")
    private BigDecimal distributorPriceIncreaseKd11;
    /**
     * 客户自提扣除运费K501
     */
    @ApiModelProperty("客户自提扣除运费K501")
    private BigDecimal customerSelfPickupDeductFreightK501;
    /**
     * 物料加价Y201
     */
    @ApiModelProperty("物料加价Y201")
    private BigDecimal materialPriceIncreaseY201;
    /**
     * 经销商管理减价Y101
     */
    @ApiModelProperty("经销商管理减价Y101")
    private BigDecimal dealerManagementDiscountY101;
    /**
     * 基本促销费金额Y901
     */
    @ApiModelProperty("基本促销费金额Y901")
    private BigDecimal basicPromotionExpenseAmountY901;
    /**
     * 工厂折价KD18
     */
    @ApiModelProperty("工厂折价KD18")
    private BigDecimal factoryDiscountKd18;
    /**
     * 现代渠道奖励折扣X902
     */
    @ApiModelProperty("现代渠道奖励折扣X902")
    private BigDecimal modernChannelRewardDiscountX902;
    /**
     * 传统渠道奖励金额Y903
     */
    @ApiModelProperty("传统渠道奖励金额Y903")
    private BigDecimal traditionalChannelRewardAmountY903;
    /**
     * 数据准确性奖励金额Y904
     */
    @ApiModelProperty("数据准确性奖励金额Y904")
    private BigDecimal dataAccuracyRewardAmountY904;
    /**
     * 综合油组奖励金额Y905
     */
    @ApiModelProperty("综合油组奖励金额Y905")
    private BigDecimal integratedOilGroupRewardAmountY905;
    /**
     * 专业油组奖励金额Y906
     */
    @ApiModelProperty("专业油组奖励金额Y906")
    private BigDecimal professionalOilGroupRewardAmountY906;
    /**
     * 油支持米面挂面日化奖励金额Y907
     */
    @ApiModelProperty("油支持米面挂面日化奖励金额Y907")
    private BigDecimal oilSupportRiceNoodleDailyChemRewardAmountY907;
    /**
     * 经销商奖励金额Y908
     */
    @ApiModelProperty("经销商奖励金额Y908")
    private BigDecimal dealerRewardAmountY908;
    /**
     * 标准/中转仓运费 KD05
     */
    @ApiModelProperty("标准/中转仓运费 KD05")
    private BigDecimal standardTransferWarehouseFreightKd05;
    /**
     * 还原前经销商促销特价Y909金额
     */
    @ApiModelProperty("还原前经销商促销特价Y909金额")
    private BigDecimal preRestoreDealerPromotionDiscountPriceY909;
    /**
     * 还原后经销商促销特价Y909金额
     */
    @ApiModelProperty("还原后经销商促销特价Y909金额")
    private BigDecimal postAdjustmentDealerPromotionDiscountPriceY909;
    /**
     * 增量时间戳
     */
    @ApiModelProperty("增量时间戳")
    private Date deltaTimestamp;
    /**
     * 销售组织
     */
    @ApiModelProperty("销售组织")
    private String salesOrganization;
}

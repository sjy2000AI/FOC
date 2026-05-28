package cn.wilmar.system.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 卖场信息对象 rpa_market_info
 * 
 * @author shijunyi
 * @date 2024-08-12
 */
@Data
public class RpaMarketInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 数据权限 */
    private String deptName;

    /** KEY值 */
    @Excel(name = "KEY值",type = Excel.Type.EXPORT)
    private String keyValue;

    /** 集团 */
    @Excel(name = "集团")
    private String clique;

    /** 系统名称 */
    @Excel(name = "系统名称")
    private String systemName;

    /** 系统代码 */
    @Excel(name = "系统代码")
    private String systemCode;

    /** 公司名称 */
    @Excel(name = "公司名称")
    private String companyName;

    /** 公司代码 */
    @Excel(name = "公司代码")
    private String companyCode;

    /** 厂编 */
    @Excel(name = "厂编")
    private String factoryCode;

    /** 供货分公司 */
    @Excel(name = "供货分公司")
    private String supplyCompany;

    /** 销售组织 */
    @Excel(name = "销售组织")
    private String salesOrganization;

    /** 客户代码 */
    @Excel(name = "客户代码")
    private String customerCode;

    /** 事业部代码 */
    @Excel(name = "事业部代码")
    private String undertakingCode;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String customerName;

    /** 是否可开红票 1表示是 0表示否 */
    @Excel(name = "是否可开红票",readConverterExp = "0=否,1=是")
    private String isRed;

    /** 网站登录账号 */
    @Excel(name = "网站登录账号")
    private String webAccount;

    /** 网站登录密码 */
    @Excel(name = "网站登录密码")
    private String webPassword;

    /** 查询/勾选时间 */
    @Excel(name = "查询/勾选时间")
    private String searchTime;

    /** 厂编描述 */
    @Excel(name = "厂编描述")
    private String factoryDesc;

    /** 账套 */
    @Excel(name = "账套")
    private String accountSet;

    /** 信控金额 */
    @Excel(name = "信控金额")
    private Long creditAmount;

    /** 企业自行勾选 */
    @Excel(name = "企业自行勾选",readConverterExp = "0=否,1=是")
    private String isTick;

    /** 是否公共邮箱 1表示是 0表示否 */
    @Excel(name = "是否公共邮箱",readConverterExp = "0=否,1=是")
    private String isPublicEmail;

    /** 邮箱 */
    @Excel(name = "邮箱")
    private String email;

    /** 业务范围 */
    @Excel(name = "业务范围")
    private String businessScope;

    /** 成本中心 */
    @Excel(name = "成本中心")
    private String costCenter;

    /** 业务邮箱 */
    @Excel(name = "业务邮箱")
    private String businessEmail;

    /** 对账岗邮箱 */
    @Excel(name = "对账岗邮箱")
    private String reconciliationEmail;

    /** 是否全电1表示是 0表示否 */
    @Excel(name = "是否全电",readConverterExp = "0=否,1=是")
    private String isCharged;

    /** 对账批次生成容差 */
    @Excel(name = "对账批次生成容差")
    private String accountAllowance;

    /** 对账批次号生成方式 */
    @Excel(name = "对账批次号生成方式")
    private String accountWay;

    /** 单号匹配容差 */
    @Excel(name = "单号匹配容差")
    private String singleOrderMatchingTolerance;

    /** 强制匹配容差 */
    @Excel(name = "强制匹配容差")
    private String forcedMatchingTolerance;

    /** 提交金税容差 */
    @Excel(name = "提交金税容差")
    private String submitGoldenTaxTolerance;

    /** 分配流水号类型 */
    @Excel(name = "分配流水号类型")
    private String allocationFlowNumberType;

    /** 开票备注类型 */
    @Excel(name = "开票备注类型")
    private String invoiceRemarkType;

    /** 开票备注固定文本 */
    @Excel(name = "开票备注固定文本")
    private String invoiceRemarkText;

    /** 开票限额 */
    @Excel(name = "开票限额")
    private String invoiceLimit;

    /** EPM类型 */
    @Excel(name = "EPM类型")
    private String epmType;

    /** 是否预对账 */
    @Excel(name = "是否预对账",readConverterExp = "0=否,1=是")
    private String isPreReconciliation;

    /** 对账进入方式 */
    @Excel(name = "对账进入方式")
    private String reconciliationEntryMethod;

    /** 是否收退货 */
    @Excel(name = "是否收退货",readConverterExp = "0=否,1=是")
    private String isReceiptReturn;

    /** 收退货类型描述 */
    @Excel(name = "收退货类型描述")
    private String receiptReturnTypeDes;

    /** 是否实销实补 */
    @Excel(name = "是否实销实补",readConverterExp = "0=否,1=是")
    private String isActualSales;

    /** 实销实补类型描述 */
    @Excel(name = "实销实补类型描述")
    private String actualSupplementTypeDesc;

    /** 是否票折 */
    @Excel(name = "是否票折",readConverterExp = "0=否,1=是")
    private String isTicketDiscount;

    /** 是否自动分配物料 */
    @Excel(name = "是否自动分配物料",readConverterExp = "0=否,1=是")
    private String isAutomaticAllocationMaterial;

    /** 企业ID */
    @Excel(name = "企业ID")
    private String enterpriseId;

    /** SAP扣点比例 */
    @Excel(name = "SAP扣点比例")
    private String sapDeductionRatio;

    /** 事业部描述 */
    @Excel(name = "事业部描述")
    private String businessDivisionDescription;

    /** 实销实补单价何处取值 */
    @Excel(name = "实销实补单价何处取值")
    private String actualSupplementUnitPrice;

    /** 票易通账号 */
    @Excel(name = "票易通账号")
    private String ticketEasyAccount;

    /** 票易通密码 */
    @Excel(name = "票易通密码")
    private String ticketEasyPassword;

    /** 是否需要业务确认费用 */
    @Excel(name = "是否需要业务确认费用",readConverterExp = "0=否,1=是")
    private String isCostRequired;

    /** 存档地址 */
    @Excel(name = "存档地址")
    private String archiveAddress;

    /** BU */
    @Excel(name = "BU")
    private String bu;

    /** 对账时间 */
    @Excel(name = "对账时间")
    private String reconciliationTime;

    /** 分摊规则 */
    @Excel(name = "分摊规则")
    private String allocationRule;

    /** 地区 */
    @Excel(name = "地区")
    private String region;

    /** 大仓/门店 */
    @Excel(name = "大仓/门店")
    private String warehouseStore;

    /** 是否贸易 */
    @Excel(name = "是否贸易",readConverterExp = "0=否,1=是")
    private String isTrade;

    /** 1.0/2.0 */
    @Excel(name = "1.0/2.0")
    private String versionSelect;

    /** 固定回款日 */
    @Excel(name = "固定回款日")
    private String fixedReturnDate;

    /** 个人邮箱 */
    @Excel(name = "个人邮箱")
    private String personalEmail;

    /** 企业业务邮箱 */
    @Excel(name = "企业业务邮箱")
    private String enterpriseBusinessEmail;

    /** 营运邮箱 */
    @Excel(name = "营运邮箱")
    private String operationEmail;

    /** 开票备注要求 */
    @Excel(name = "开票备注要求")
    private String invoiceRemarkRequirement;

    /** 勾单提交金税容差 */
    @Excel(name = "勾单提交金税容差")
    private String checkOrderSubmitGoldenTaxTolerance;

    /** 开票容差（未税） */
    @Excel(name = "开票容差")
    private String invoiceToleranceExcludingTax;

    /** 发票类型 */
    @Excel(name = "发票类型")
    private String invoiceType;

    /** 勾单容差 */
    @Excel(name = "勾单容差")
    private String checkOrderTolerance;

    /** 是否勾单 */
    @Excel(name = "是否勾单",readConverterExp = "0=否,1=是")
    private String isCheckOrder;

    /** 对账方式 */
    @Excel(name = "对账方式")
    private String reconciliationMethod;

    /** 折扣率 */
    @Excel(name = "折扣率")
    private String discountRate;

    /** 门店/地区 */
    @Excel(name = "门店/地区")
    private String storeRegion;

    /** 结算单出具时间 */
    @Excel(name = "结算单出具时间")
    private String settlementStatementIssueTime;

    /** 是否使用SDIS */
    @Excel(name = "是否使用SDIS",readConverterExp = "0=否,1=是")
    private String isUseSdis;

    /** 信贷范围 */
    @Excel(name = "信贷范围")
    private String creditScope;

    /** 财务邮箱 */
    @Excel(name = "财务邮箱")
    private String financialEmail;

    /** 发票合并类型 */
    @Excel(name = "发票合并类型")
    private String invoiceMergingType;

    /** 企业财务邮箱 */
    @Excel(name = "企业财务邮箱")
    private String enterpriseFinancialEmail;

    /** 维护人 */
    @Excel(name = "维护人")
    private String userName;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private Integer isDeleted;

}

package cn.wilmar.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 卖场信息对象 rpa_market_info
 * 
 * @author lujunda
 * @date 2025-02-07
 */
@Data
@TableName(value="rpa_market_info")
public class RpaMarketInfos extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 卖场名称 */
    @Excel(name = "卖场名称")
    private String marketName;

    /** KEY值 */
    @Excel(name = "KEY值")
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

    /** 厂编 */
    @Excel(name = "厂编")
    private String factoryCode;

    /** 供货分公司 */
    @Excel(name = "供货分公司")
    private String supplyCompany;

    /** 客户代码 */
    @Excel(name = "客户代码")
    private String customerCode;

    /** 事业部代码 */
    @Excel(name = "事业部代码")
    private String undertakingCode;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String customerName;

    /** 对账岗邮箱 */
    @Excel(name = "对账岗邮箱")
    private String reconciliationEmail;

    /** 发票类型 */
    @Excel(name = "发票类型")
    private String invoiceType;

    /** 销售组织 */
    @Excel(name = "销售组织")
    private String salesOrganization;

    /** 公司代码 */
    @Excel(name = "公司代码")
    private String companyCode;

    /** 对账批次生成容差 */
    @Excel(name = "对账批次生成容差")
    private String accountAllowance;

    /** 对账批次号生成方式 */
    @Excel(name = "对账批次号生成方式")
    private String accountWay;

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

    /** 对账方式 */
    @Excel(name = "对账方式")
    private String reconciliationMethod;

    /** 对账进入方式 */
    @Excel(name = "对账进入方式")
    private String reconciliationEntryMethod;

    /** 是否实销实补 */
    @Excel(name = "是否实销实补")
    private String isActualSales;

    /** 实销实补类型描述 */
    @Excel(name = "实销实补类型描述")
    private String actualSupplementTypeDesc;

    /** 是否票折 */
    @Excel(name = "是否票折")
    private String isTicketDiscount;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;



}

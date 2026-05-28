package cn.wilmar.work.domain;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 审核结果2-交易明细行对象 work_document_audit_result_expenseline
 * 
 * @author kongjie
 * @date 2023-12-29
 */
@Data
public class DocumentAuditResultExpenseline extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentId;

    // 推送次数
    private Integer pushTimes;

    /** 费用行号 */
    @Excel(name = "费用行号")
    private String itemNo;

    /** 费用类型 */
    @Excel(name = "费用类型")
    private String expenseType;

    /** 费用大类 */
    @Excel(name = "费用大类")
    private String costTypeTxt;

    /** 费用小类 */
    @Excel(name = "费用小类")
    private String costSubTypeTxt;

    /** 项目 */
    @Excel(name = "项目")
    private String project;

    /** 账单日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "账单日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date chargeDate;

    /** 摘要 */
    @Excel(name = "摘要")
    private String description;

    /** 含税金额 */
    @Excel(name = "含税金额")
    private BigDecimal domesticAmount;

    /** 税率 */
    @Excel(name = "税率")
    private String taxRate;

    /** 税额 */
    @Excel(name = "税额")
    private BigDecimal tax;

    /** 不含税金额 */
    @Excel(name = "不含税金额")
    private BigDecimal amountNoTax;

    /** 费用额度 */
    @Excel(name = "费用额度")
    private String carAndTeleStand;

    /** 费用承担人 */
    @Excel(name = "费用承担人")
    private String chargeToTxt;

    /** 成本中心 */
    @Excel(name = "成本中心")
    private String costCenter;

    /** 成本中心描述 */
    @Excel(name = "成本中心描述")
    private String costCenterTxt;

    /** 预算项目 */
    @Excel(name = "预算项目")
    private String budgetItem;

    /** 内部订单号 */
    @Excel(name = "内部订单号")
    private String internalOrderId;

    /** 项目编号 */
    @Excel(name = "项目编号")
    private String internalOrder;

    /** 事前申请单号 */
    @Excel(name = "事前申请单号")
    private String advApplicationId;

    /** 事前申请业务类型 */
    @Excel(name = "事前申请业务类型")
    private String advBusinessType;

    /** 申请日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "申请日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date applyDate;

    /** 申请金额 */
    @Excel(name = "申请金额")
    private BigDecimal applyAmount;

    /** 车牌号 */
    @Excel(name = "车牌号")
    private String carNumber;

    /** 是否有资产号 */
    @Excel(name = "是否有资产号")
    private String hasAssetNo;

    /** 维修对象资产号 */
    @Excel(name = "维修对象资产号")
    private String assetNo;

    /** 资产名称 */
    @Excel(name = "资产名称")
    private String assetTxt;

    /** 报修部门 */
    @Excel(name = "报修部门")
    private String reportDeptTxt;

    /** 合同号 */
    @Excel(name = "合同号")
    private String contractNo;

    /** 供应商 */
    @Excel(name = "供应商")
    private String vendor;

    /** 客户 */
    @Excel(name = "客户")
    private String customer;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 发票金额 */
    @Excel(name = "发票金额")
    private BigDecimal invoiceAmount;

    /** 费用大类编号 */
    @Excel(name = "费用大类编号")
    private String costType;

    /** 费用小类编号 */
    @Excel(name = "费用小类编号")
    private String costSubType;

    /** 流程id */
    @Excel(name = "流程id")
    private String processId;

    /** 流程类别 */
    @Excel(name = "流程类别")
    private String procType;

    // 交易行原始json字符串
    private String expenselineJson;

    /**
     * 排序键
     */
    private Long sortKey;

    @Version
    private String version;

}

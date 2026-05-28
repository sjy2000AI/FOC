package cn.wilmar.work.domain;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 审核结果3.1-ocr主数据对象 work_document_audit_result_ocr
 * 
 * @author kongjie
 * @date 2023-12-28
 */
@Data
public class DocumentAuditResultOcr extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    // 单据号
    private String businessId;

    // 推送次数
    private Integer pushTimes;

    // 附件类型
    private String type;

    /** 发票名称 */
    @Excel(name = "发票名称")
    private String invoiceName;

    /** 发票类型 */
    @Excel(name = "发票类型")
    private String invoiceType;

    /** 发票来源 */
    @Excel(name = "发票来源")
    private String invoiceSource;

    /** 发票号码 */
    @Excel(name = "发票号码")
    private String invoiceCode;

    /** 发票代码 */
    @Excel(name = "发票代码")
    private String invoiceNo;

    /** $column.columnComment */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private String invoiceSheet;

    /** 发票密码区 */
    @Excel(name = "发票密码区")
    private String invoiceUrl;

    /** 开票日期 */
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "开票日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private String invoiceDate;

    /** 发票账期 */
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "发票账期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private String invoiceAccDate;

    /** 销方名称 */
    @Excel(name = "销方名称")
    private String sellerName;

    /** 销方税号 */
    @Excel(name = "销方税号")
    private String sellerTaxNumber;

    /** 销方联系方式[地址电话] */
    @Excel(name = "销方联系方式[地址电话]")
    private String sellerContactInfo;

    /** 销方开户信息 */
    @Excel(name = "销方开户信息")
    private String sellerBankAccountInfo;

    /** 购方名称 */
    @Excel(name = "购方名称")
    private String purchaserName;

    /** 购方税号 */
    @Excel(name = "购方税号")
    private String purchaserTaxNumber;

    /** 购方联系方式[地址电话] */
    @Excel(name = "购方联系方式[地址电话]")
    private String purchaserContactInfo;

    /** 购方开户信息 */
    @Excel(name = "购方开户信息")
    private String purchaserBankAccountInfo;

    /** 发票含税金额 */
    @Excel(name = "发票含税金额")
    private BigDecimal amountWithTax;

    /** 发票不含税金额 */
    @Excel(name = "发票不含税金额")
    private BigDecimal amountWithoutTax;

    /** 税率 */
    @Excel(name = "税率")
    private String taxRate;

    /** 税额 */
    @Excel(name = "税额")
    private BigDecimal taxAmount;

    /** 可抵税额 */
    @Excel(name = "可抵税额")
    private BigDecimal kdsAmount;

    /** 报销单金额 */
    @Excel(name = "报销单金额")
    private BigDecimal paymentAmount;

    /** 报销单税额 */
    @Excel(name = "报销单税额")
    private BigDecimal taxAllAmount;

    /** 验真结果 */
    @Excel(name = "验真结果")
    private String checkStatus;

    /** 描述 */
    @Excel(name = "描述")
    private String description;

    /** 地区代码 */
    @Excel(name = "地区代码")
    private String dqCode;

    /** 地区名称 */
    @Excel(name = "地区名称")
    private String dqName;

    /** 关联文件地址 */
    @Excel(name = "关联文件地址")
    private String cropFileUrl;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    //校验点id
    @TableField(exist = false)
    private String checkpointId;

    //附件文件路径
    private String fileUrl;

    // ocr结构化数据的原始报文
    private String ocrDataJson;

    //是否关联
    @TableField(exist = false)
    private Boolean isRelated;

    @TableField(exist = false)
    private String fileType;

    @Version
    private String version;

    /** url类别（0:s3地址，1:原始地址） */
    @Excel(name = "url类别", readConverterExp = "0=:s3地址，1:原始地址")
    private Long urlType;

    /** 保单_险种 */
    @Excel(name = "保单_险种")
    private String insureInsuretype;

    /** 保单_车牌号码 */
    @Excel(name = "保单_车牌号码")
    private String insureCarno;

    /** 保单_代收车船税合计金额 */
    @Excel(name = "保单_代收车船税合计金额")
    private String insureVehicletaxamount;

    /** 保单_是否为英文保单 */
    @Excel(name = "保单_是否为英文保单")
    private String insureIsenglish;

    /** 保单_被保险人 */
    @Excel(name = "保单_被保险人")
    private String insureInsured;

    /** 保单_保险公司 */
    @Excel(name = "保单_保险公司")
    private String insureInsurer;

    /** 保单_保险费 */
    @Excel(name = "保单_保险费")
    private String insureInsurancepremium;

    /** 保单_是否有盖章 */
    @Excel(name = "保单_是否有盖章")
    private String insureIsseal;

    /** 保单_盖章的单位名称 */
    @Excel(name = "保单_盖章的单位名称")
    private String insureSealname;

    /** 保单_保单内容 */
    @Excel(name = "保单_保单内容")
    private String insureContent;

    /** 收费通知_合计金额 */
    @Excel(name = "收费通知_合计金额")
    private String chargeTotalfeenoteprice;

    /** 收费通知_付款单位 */
    @Excel(name = "收费通知_付款单位")
    private String chargePayer;

    /** 收费通知_是否有盖章 */
    @Excel(name = "收费通知_是否有盖章")
    private String chargeIsseal;

    /** 收费通知_盖章的单位名称 */
    @Excel(name = "收费通知_盖章的单位名称")
    private String chargeSealname;

    /** 收费通知_内容 */
    @Excel(name = "收费通知_内容")
    private String chargeContent;

    /** 检测报告_委托单位名称（甲方） */
    @Excel(name = "检测报告_委托单位名称", readConverterExp = "甲=方")
    private String detectionPrincipal;

    /** 检测报告_项目名称 */
    @Excel(name = "检测报告_项目名称")
    private String detectionItem;

    /** 检测报告_是否有盖章 */
    @Excel(name = "检测报告_是否有盖章")
    private String detectionIsseal;

    /** 检测报告_盖章的单位名称 */
    @Excel(name = "检测报告_盖章的单位名称")
    private String detectionSealname;

    /** 检测报告_内容 */
    @Excel(name = "检测报告_内容")
    private String detectionContent;

    /** 行程单_补录辅助合计金额 */
    @Excel(name = "行程单_补录辅助合计金额")
    private String travelAddTotalcarfee;

    /** 行程单_补录辅助行程明细 */
    @Excel(name = "行程单_补录辅助行程明细")
    private String travelAddDetail;

    /** 行程单_补录辅助最早日期 */
    @Excel(name = "行程单_补录辅助最早日期")
    private String travelAddStartdate;

    /** 行程单_补录辅助最晚日期 */
    @Excel(name = "行程单_补录辅助最晚日期")
    private String travelAddEnddate;

    /** 行程单_补录辅助经济型快车 */
    @Excel(name = "行程单_补录辅助经济型快车")
    private String travelAddCartype;

    /** 行程单_内容 */
    @Excel(name = "行程单_内容")
    private String travelContent;

    /** 行程单_合计金额 */
    @Excel(name = "行程单_合计金额")
    private String travelTotalcarfee;

    /** 行程单_行程起止日期（起） */
    @Excel(name = "行程单_行程起止日期", readConverterExp = "起=")
    private String travelStartdate;

    /** 行程单_行程起止日期（止） */
    @Excel(name = "行程单_行程起止日期", readConverterExp = "止=")
    private String travelEnddate;

    /** 行程单_车型是否全部为经济型或快车 */
    @Excel(name = "行程单_车型是否全部为经济型或快车")
    private String travelCartype;

    /** 车辆维修清单_车牌号码 */
    @Excel(name = "车辆维修清单_车牌号码")
    private String repairCarnoservice;

    /** 车辆维修清单_总金额 */
    @Excel(name = "车辆维修清单_总金额")
    private String repairTotacarservicefee;

    /** 车辆维修清单_内容 */
    @Excel(name = "车辆维修清单_内容")
    private String repairContent;

    /** 车辆行驶记录单_补录辅助标题是否含补 */
    @Excel(name = "车辆行驶记录单_补录辅助标题是否含补")
    private String driveAddIstypeallowance;

    /** 车辆行驶记录单_补录辅助只有一个相同的车牌号 */
    @Excel(name = "车辆行驶记录单_补录辅助只有一个相同的车牌号")
    private String driveAddIssamecarno;

    /** 车辆行驶记录单_补录辅助车牌号码 */
    @Excel(name = "车辆行驶记录单_补录辅助车牌号码")
    private String driveAddCarno;

    /** 车辆行驶记录单_补录辅助不同的月份 */
    @Excel(name = "车辆行驶记录单_补录辅助不同的月份")
    private String driveAddNoofcartripmonth;

    /** 车辆行驶记录单_补录辅助司机名称 */
    @Excel(name = "车辆行驶记录单_补录辅助司机名称")
    private String driveAddUser;

    /** 车辆行驶记录单_补录辅助内容是否含补 */
    @Excel(name = "车辆行驶记录单_补录辅助内容是否含补")
    private String driveAddIscontentallowance;

    /** 车辆行驶记录单_内容 */
    @Excel(name = "车辆行驶记录单_内容")
    private String driveContent;

    /** 车辆行驶记录单_使用人 */
    @Excel(name = "车辆行驶记录单_使用人")
    private String driveUser;

    /** 车辆行驶记录单_行车日期中包含几个不同的月份 */
    @Excel(name = "车辆行驶记录单_行车日期中包含几个不同的月份")
    private String driveNoofcartripmonth;

    /** 车辆行驶记录单_行车记录月份/行车日期所在月份 */
    @Excel(name = "车辆行驶记录单_行车记录月份/行车日期所在月份")
    private String driveCartripmonth;

    /** 车辆行驶记录单_是否只有一个相同的车牌号 */
    @Excel(name = "车辆行驶记录单_是否只有一个相同的车牌号")
    private String driveIssamecarno;

    /** 车辆行驶记录单_车牌号码 */
    @Excel(name = "车辆行驶记录单_车牌号码")
    private String driveCarno;

    /** 车辆行驶记录单_停车费合计 */
    @Excel(name = "车辆行驶记录单_停车费合计")
    private String driveTotalparkfee;

    /** 车辆行驶记录单_过路费/路桥费合计 */
    @Excel(name = "车辆行驶记录单_过路费/路桥费合计")
    private String driveTotaltollfee;

    private String driveTotalfuelfee;

    /** 车辆行驶记录单_租车费合计 */
    @Excel(name = "车辆行驶记录单_租车费合计")
    private String driveTotalrentfee;

    /** 车辆行驶记录单_是否有经理/部门经理审核人签字 */
    @Excel(name = "车辆行驶记录单_是否有经理/部门经理审核人签字")
    private String driveIsmanagersignature;

    /** 车辆行驶记录单_是否有行政/人事审核人签字 */
    @Excel(name = "车辆行驶记录单_是否有行政/人事审核人签字")
    private String driveIshrsignature;

    /** 车辆行驶记录单_是否有总经理签字 */
    @Excel(name = "车辆行驶记录单_是否有总经理签字")
    private String driveIsheadsignature;

    /** 车辆行驶记录单_附件标题是否含“补”关键字 */
    @Excel(name = "车辆行驶记录单_附件标题是否含“补”关键字")
    private String driveIstypeallowance;

    /** 车辆行驶记录单_附件内容是否含“补”关键字 */
    @Excel(name = "车辆行驶记录单_附件内容是否含“补”关键字")
    private String driveIscontentallowance;

    /** 通行费电子票据汇总单_通行日期做在年月 */
    @Excel(name = "通行费电子票据汇总单_通行日期做在年月")
    private String tollCartripmonth;

    /** 通行费电子票据汇总单_购买方名称 */
    @Excel(name = "通行费电子票据汇总单_购买方名称")
    private String tollUser;

    /** 通行费电子票据汇总单_车牌号码 */
    @Excel(name = "通行费电子票据汇总单_车牌号码")
    private String tollCarno;

    /** 通行费电子票据汇总单_总金额 */
    @Excel(name = "通行费电子票据汇总单_总金额")
    private String tollTotalfee;

    /** 通行费电子票据汇总单_补录辅助通行明细 */
    @Excel(name = "通行费电子票据汇总单_补录辅助通行明细")
    private String tollAddDetail;

    /** 通行费电子票据汇总单_内容 */
    @Excel(name = "通行费电子票据汇总单_内容")
    private String tollContent;

    /** 酒店住宿水单_内容 */
    @Excel(name = "酒店住宿水单_内容")
    private String hotelContent;

    /** 酒店住宿水单_抵店日期 */
    @Excel(name = "酒店住宿水单_抵店日期")
    private String hotelCheckindate;

    /** 酒店住宿水单_离店日期 */
    @Excel(name = "酒店住宿水单_离店日期")
    private String hotelCheckoutdate;

    /** 酒店住宿水单_入住人1 */
    @Excel(name = "酒店住宿水单_入住人1")
    private String hotelCustomernameone;

    /** 酒店住宿水单_入住人2 */
    @Excel(name = "酒店住宿水单_入住人2")
    private String hotelCustomernametwo;

    /** 酒店住宿水单_房费合计金额 （仅针对住宿费） */
    @Excel(name = "酒店住宿水单_房费合计金额 ", readConverterExp = "仅=针对住宿费")
    private String hotelRoomamount;

    /** 酒店住宿水单_消费合计金额 */
    @Excel(name = "酒店住宿水单_消费合计金额")
    private String hotelAmount;

    /** 酒店住宿水单_是否含早餐 */
    @Excel(name = "酒店住宿水单_是否含早餐")
    private String hotelIsbreakfast;

    /** 酒店住宿水单_是否为手机截图 */
    @Excel(name = "酒店住宿水单_是否为手机截图")
    private String hotelIsscreenprint;

    /** 酒店住宿水单_是否有盖章 */
    @Excel(name = "酒店住宿水单_是否有盖章")
    private String hotelIsseal;

    /** 验收单_合计金额 */
    @Excel(name = "验收单_合计金额")
    private String receiptTotalprice;

    /** 验收单_是否有验收签字或审批流程 */
    @Excel(name = "验收单_是否有验收签字或审批流程")
    private String receiptIssignature;

    /** 验收单_是否有盖章 */
    @Excel(name = "验收单_是否有盖章")
    private String receiptIsseal;

    /** 验收单_盖章的单位名称 */
    @Excel(name = "验收单_盖章的单位名称")
    private String receiptSealname;

    /** 验收单_内容 */
    @Excel(name = "验收单_内容")
    private String receiptContent;

    /** 其他_附件类型 */
    @Excel(name = "其他_附件类型")
    private String otherAppendixtype;

    /** 税单_税种 */
    @Excel(name = "税费单详细信息_税种")
    private String taxType;

    /** 税单_监管方式 */
    @Excel(name = "税费单详细信息_监管方式")
    private String taxSupervision;

    /** 税单_税款金额 */
    @Excel(name = "税费单详细信息_税款金额")
    private String taxTotalAmount;

    /** 税单_消费使用单位 */
    @Excel(name = "税费单详细信息_消费使用单位")
    private String taxUnit;

    /** 税单_收款国库 */
    @Excel(name = "税费单详细信息_收款国库")
    private String taxTreasury;

    /** 退款申请书_我司企业名称 */
    @Excel(name = "退款申请书_我司企业名称")
    private String reFundMyCompany;

    /** 退款申请书_付款公司名称 */
    @Excel(name = "退款申请书_付款公司名称")
    private String reFundPayCompany;

    /** 退款申请书_人民币(小写金额) */
    @Excel(name = "退款申请书_人民币(小写金额)")
    private String reFundRmbS;

    /** 退款申请书_人民币(大写金额) */
    @Excel(name = "退款申请书_人民币(大写金额)")
    private String reFundRmbB;

    /** 退款申请书_收款人名称 */
    @Excel(name = "退款申请书_收款人名称")
    private String reFundPayee;

    /** 退款申请书_银行账号 */
    @Excel(name = "退款申请书_银行账号")
    private String reFundBankAccount;

    /** 退款申请书_开户银行 */
    @Excel(name = "退款申请书_开户银行")
    private String reFundBankDeposit;

    /** 退款申请书_联行号 */
    @Excel(name = "退款申请书_联行号")
    private String reFundJoint;

}

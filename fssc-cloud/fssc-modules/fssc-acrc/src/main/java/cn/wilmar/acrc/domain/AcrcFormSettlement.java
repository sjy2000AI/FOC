package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * 云砺财务基础数据-结算单
 * @TableName acrc_form_settlement
 */
@TableName(value ="acrc_form_settlement")
@Data
public class AcrcFormSettlement implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 业务Id
     */
    private String pBusinessId;

    /**
     * 销方销售组织编码
     */
    private String sSalesOrganizationCode;

    /**
     * 销方销售组织名称
     */
    private String sSalesOrganizationName;

    /**
     * 销售公司编码
     */
    private String sCompanyCode;

    /**
     * 销售公司名称
     */
    private String sCompanyName;

    /**
     * 关联商超账号
     */
    private String collectionAccount;

    /**
     * 零售商编码
     */
    private String purchaseRetailerId;

    /**
     * 零售商描述
     */
    private String purchaseRetailerName;

    /**
     * 数据MD5
     */
    private String pDataMd5;

    /**
     * 版本号
     */
    private String versionNo;

    /**
     * 单据转换状态 0-未转换 1-转换失败 2-转换成功
     */
    private String transState;

    /**
     * 删除标记
     */
    private Integer pDeleteFlag;

    /**
     * 采集时间
     */
    private Date collectionDate;

    /**
     * 结算单编号
     */
    private String settlementNo;

    /**
     * 关联付款单号
     */
    private String refPaymentNo;

    /**
     * 业态编码
     */
    private String purchaseBusinessTypeNo;

    /**
     * 业态名称
     */
    private String purchaseBusinessTypeName;

    /**
     * 区域编码
     */
    private String regionCode;

    /**
     * 区域名称
     */
    private String regionName;

    /**
     * 购方门店编码
     */
    private String purchaseStoreCode;

    /**
     * 购方门店GLN
     */
    private String purchaseStoreGln;

    /**
     * 购方门店名称
     */
    private String purchaseStoreName;

    /**
     * 单据类型
     */
    private String documentType;

    /**
     * 单据状态
     */
    private String documentStatus;

    /**
     * 开票状态
     */
    private String invoiceStatus;

    /**
     * 审核状态
     */
    private String approveStatus;

    /**
     * 付款状态
     */
    private String paymentStatus;

    /**
     * 核销状态
     */
    private String verifyStatus;

    /**
     * 销方公司编码
     */
    private String sellerCompanyCode;

    /**
     * 销方公司名称
     */
    private String sellerCompanyName;

    /**
     * 销方编码-供应商编码
     */
    private String sellerCode;

    /**
     * 销方名称-供应商名称
     */
    private String sellerName;

    /**
     * 账扣金额(含税)-费用中账扣金额汇总
     */
    private BigDecimal debitAmt;

    /**
     * 票扣金额(含税)-费用中票扣金额汇总
     */
    private BigDecimal invoicedDeductionAmt;

    /**
     * 应付金额(含税)
     */
    private BigDecimal payableAmtWithTax;

    /**
     * 价内折扣总金额（含税）-开票时的价内折扣金额
     */
    private BigDecimal innerDiscountWithTax;

    /**
     * 价内折扣总金额（不含税）-开票时的价内折扣金额
     */
    private BigDecimal innerDiscountWithoutTax;

    /**
     * 价外折扣总金额（含税）-开票时的价外折扣金额
     */
    private BigDecimal outterDiscountWithTax;

    /**
     * 价外折扣不含税总金额（不含税）-开票时的价外折扣金额
     */
    private BigDecimal outterDiscountWithoutTax;

    /**
     * 总金额（含税）-结算单总金额，结算金额
     */
    private BigDecimal totalAmtWithTax;

    /**
     * 总金额（不含税）-结算单总金额，结算金额
     */
    private BigDecimal totalAmtWithoutTax;

    /**
     * 总税额-结算单总金额，结算金额
     */
    private BigDecimal totalAmtTax;

    /**
     * 建议开票金额（含税）-商超建议发票开出来的金额
     */
    private BigDecimal sujestInvoicedAmtWithTax;

    /**
     * 建议开票金额（不含税）-商超建议发票开出来的金额
     */
    private BigDecimal sujestInvoicedAmtWithoutTax;

    /**
     * 建议开票税额-商超建议发票开出来的金额
     */
    private BigDecimal sujestInvoicedTax;

    /**
     * 实收发票金额（含税）
     */
    private BigDecimal invoicedAmtWithTax;

    /**
     * 费用总金额（含税）
     */
    private BigDecimal expAmtWithTax;

    /**
     * 费用总金额（不含税）
     */
    private BigDecimal expAmtWithoutTax;

    /**
     * 货款（含税）-收货总金额
     */
    private BigDecimal goodsAmtWithTax;

    /**
     * 货款（不含税）-收货总金额
     */
    private BigDecimal goodsAmtWithoutTax;

    /**
     * 货款税额-收货总金额
     */
    private BigDecimal goodsAmtTax;

    /**
     * 结算日期
     */
    private Date settlementDate;

    /**
     * 结算日期从
     */
    private Date settlementDateFrom;

    /**
     * 结算日期至
     */
    private Date settlementDateTo;

    /**
     * 制单日期
     */
    private Date creationDate;

    /**
     * 审核日期
     */
    private Date approveDate;

    /**
     * 制单人
     */
    private String createdBy;

    /**
     * 审核人
     */
    private String approvedBy;

    /**
     * 开票数据确认人
     */
    private String invoiceConfirmBy;

    /**
     * 开票数据确认时间
     */
    private Date invoiceConfirmTime;

    /**
     * 发票录入人
     */
    private String invoiceCreatedBy;

    /**
     * 发票录入时间
     */
    private Date invoiceCreatedTime;

    /**
     * 币种编码
     */
    private String currencyCode;

    /**
     * 币种
     */
    private String currency;

    /**
     * 结算方式编码
     */
    private String settlementCode;

    /**
     * 结算方式名称
     */
    private String settlementName;

    /**
     * 付款条件编码
     */
    private String payCondtCode;

    /**
     * 付款条件名称
     */
    private String payCondtName;

    /**
     * 计划付款日期
     */
    private Date schedulePayDate;

    /**
     * 合同号
     */
    private String contractNo;

    /**
     * 实际付款日期
     */
    private Date payDate;

    /**
     * 实际付款金额（含税）
     */
    private BigDecimal payAmtWithTax;

    /**
     * 备注
     */
    private String remark;

    /**
     * 往期结算单列表
     */
    private String previousSettlementList;

    /**
     * 虚拟结算单标识 0-非虚拟 1-虚拟
     */
    private BigDecimal pInventedFlag;

    /**
     * 包含结算单开票明细标识 0-不包含 1-包含
     */
    private Long pIncloudInvoiceDetailFlag;

    /**
     * 自定义字段1
     */
    private String attribute1;

    /**
     * 自定义字段2
     */
    private String attribute2;

    /**
     * 自定义字段3
     */
    private String attribute3;

    /**
     * 签章状态
     */
    private String signatureStatus;

    /**
     * 签章时间
     */
    private Date signatureTime;

    /**
     * 签章类型
     */
    private String signatureType;

    /**
     * 退货总金额（含税）
     */
    private BigDecimal rtvAmtWithTax;

    /**
     * 退货总金额（不含税）
     */
    private BigDecimal rtvAmtWithoutTax;

    /**
     * 调整金额（含税）
     */
    private BigDecimal adjAmtWithTax;

    /**
     * 调整金额（不含税）
     */
    private BigDecimal adjAmtWithoutTax;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
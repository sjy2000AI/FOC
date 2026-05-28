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
 * 云砺财务基础数据-付款单
 * @TableName acrc_form_payment
 */
@TableName(value ="acrc_form_payment")
@Data
public class AcrcFormPayment implements Serializable {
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
     * 销方售达方编码
     */
    private String sSoldToCode;

    /**
     * 销方售达方名称
     */
    private String sSoldToName;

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
     * 版本号
     */
    private String versionNo;

    /**
     * 数据MD5
     */
    private String pDataMd5;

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
     * 付款单号
     */
    private String paymentNo;

    /**
     * 付款单类型
     */
    private String paymentType;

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
     * 购方门店名称
     */
    private String purchaseStoreName;

    /**
     * 单据状态
     */
    private String docStatus;

    /**
     * 支付日期
     */
    private Date paymentDate;

    /**
     * 结算顺序
     */
    private String settlementSequence;

    /**
     * 单据日期
     */
    private Date creationDate;

    /**
     * 付款方式
     */
    private String paymentMethod;

    /**
     * 付款银行
     */
    private String paymentBank;

    /**
     * 付款账号
     */
    private String paymentAccount;

    /**
     * 是否退票
     */
    private String refund;

    /**
     * 到期日
     */
    private Date deadline;

    /**
     * 票据号码
     */
    private String billNo;

    /**
     * 出票日
     */
    private Date billIssueDate;

    /**
     * 随机密码
     */
    private String randomPassword;

    /**
     * 付款结果
     */
    private String paymentResults;

    /**
     * 收款方统一社会信用代码
     */
    private String receiverCompanyTaxNo;

    /**
     * 收款方公司编码
     */
    private String receiverCompanyCode;

    /**
     * 收款方公司名称
     */
    private String receiverCompanyName;

    /**
     * 付款方公司编码
     */
    private String payCompanyCode;

    /**
     * 付款方公司名称
     */
    private String payCompanyName;

    /**
     * 付款方统一社会信用代码
     */
    private String payCompanyTaxNo;

    /**
     * 支付金额
     */
    private BigDecimal payAmount;

    /**
     * 单据来源 1-商超网站 2-线下上传 3-销方创建
     */
    private String pSourceFrom;

    /**
     * 备注
     */
    private String remark;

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
     * 购方结算单号
     */
    private String refPurchaseSettlementNo;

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
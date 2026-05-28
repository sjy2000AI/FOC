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
 * 云砺财务基础数据-收货单
 * @TableName acrc_form_goods_receipt
 */
@TableName(value ="acrc_form_goods_receipt")
@Data
public class AcrcFormGoodsReceipt implements Serializable {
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
     * 售达方编码
     */
    private String sSoldToCode;

    /**
     * 售达方名称
     */
    private String sSoldToName;

    /**
     * 送达方编码
     */
    private String sShipToCode;

    /**
     * 送达方名称
     */
    private String sShipToName;

    /**
     * 销售公司编码
     */
    private String sCompanyCode;

    /**
     * 销售公司名称
     */
    private String sCompanyName;

    /**
     * 销售组织编码
     */
    private String sSalesOrganizationCode;

    /**
     * 销售组织名称
     */
    private String sSalesOrganizationName;

    /**
     * 备注
     */
    private String sRemark;

    /**
     * 商超账号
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
     * 是否最新版本
     */
    private Integer latest;

    /**
     * 单据转换状态 0-未转换 1-转换失败 2-转换成功
     */
    private String transState;

    /**
     * 删除标记
     */
    private Integer pDeleteFlag;

    /**
     * 系统单据编号
     */
    private String pSysNo;

    /**
     * 采集时间
     */
    private Date collectionDate;

    /**
     * 采集渠道
     */
    private String collectionChannel;

    /**
     * 收货单号
     */
    private String receiveNo;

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
     * 购方门店GLN
     */
    private String purchaseStoreGln;

    /**
     * 购方公司名称
     */
    private String purchaseCompanyName;

    /**
     * 购方公司编码
     */
    private String purchaseCompanyCode;

    /**
     * 购方统一社会信用代码
     */
    private String purchaseCompanyTaxNo;

    /**
     * 购方接收部门编码
     */
    private String purchaseReceiveOrgCode;

    /**
     * 购方接收部门名称
     */
    private String purchaseReceiveOrgName;

    /**
     * 购方门店地址
     */
    private String purchaseStoreAddress;

    /**
     * 购方门店电话
     */
    private String purchaseStoreTel;

    /**
     * 物流模式
     */
    private String logisticsMode;

    /**
     * 发货日期
     */
    private Date deliveryDate;

    /**
     * 预计到货日期
     */
    private Date expectReceiveDate;

    /**
     * 实际收货日期
     */
    private Date receiveDate;

    /**
     * 收货状态
     */
    private String receiveStatus;

    /**
     * 发货单号
     */
    private String deliverNo;

    /**
     * 单据类型
     */
    private String receiptType;

    /**
     * 创建人id
     */
    private String createId;

    /**
     * 创建人名称
     */
    private String createName;

    /**
     * 创建日期
     */
    private Date createDate;

    /**
     * 投单日期
     */
    private Date sendDate;

    /**
     * 收货单取消日期
     */
    private Date grnCancelDate;

    /**
     * 订单类型
     */
    private String poType;

    /**
     * 采购订单编号
     */
    private String poNo;

    /**
     * 手工采购订单号
     */
    private String manualPoNo;

    /**
     * 订单商品总数
     */
    private BigDecimal poItemQty;

    /**
     * 总金额(含税)
     */
    private BigDecimal totalAmt;

    /**
     * 总金额(不含税)
     */
    private BigDecimal totalAmtWithoutTax;

    /**
     * 收货单税额
     */
    private BigDecimal poTaxAmt;

    /**
     * 折扣总金额（含税）
     */
    private BigDecimal discountTotalAmt;

    /**
     * 折扣总金额
     */
    private BigDecimal discountTotalAmtWithoutTax;

    /**
     * 价格方式是否含税（0-未知 1-未税 2-含税）
     */
    private Integer priceStatus;

    /**
     * 结算单号
     */
    private String statementNo;

    /**
     * 结算状态
     */
    private String statementStatus;

    /**
     * 销方名称
     */
    private String sellerName;

    /**
     * 销方统一社会信用代码
     */
    private String sellerCompanyTaxNo;

    /**
     * 销方公司编码
     */
    private String sellerCompanyCode;

    /**
     * 销方公司名称
     */
    private String sellerCompanyName;

    /**
     * 销方编码
     */
    private String sellerCode;

    /**
     * 销方地址
     */
    private String sellerAddress;

    /**
     * 销方电话
     */
    private String sellerTel;

    /**
     * 备注
     */
    private String remark;

    /**
     * 单据来源 1-商超网站 2-线下上传 3-销方创建
     */
    private String pSourceFrom;

    /**
     * 折扣率
     */
    private BigDecimal discountRate;

    /**
     * 开票金额（含税）
     */
    private BigDecimal invoiceAmtWithTax;

    /**
     * 开票金额（不含税）
     */
    private BigDecimal invoiceAmtWithoutTax;

    /**
     * 订货日期
     */
    private Date poDate;

    /**
     * 采购合同号
     */
    private String purContractNo;

    /**
     * 结算日期
     */
    private Date settlementDate;

    /**
     * 促销期数
     */
    private String promtPeriod;

    /**
     * 商超原单文件地址
     */
    private String pSourceFileUrl;

    /**
     * PDF文件地址
     */
    private String pdfUrl;

    /**
     * PDF文件类型
     */
    private String pdfFileType;

    /**
     * 订单类别
     */
    private String poCategory;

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
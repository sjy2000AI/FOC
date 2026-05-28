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
 * 云砺财务基础数据-结算单-收退货单据
 * @TableName acrc_form_settlement_receipt_return
 */
@TableName(value ="acrc_form_settlement_receipt_return")
@Data
public class AcrcFormSettlementReceiptReturn implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 结算单业务Id
     */
    private String pBusinessId;

    /**
     * 行业务ID
     */
    private String pBusinessLineId;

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
     * 序号
     */
    private String lineNo;

    /**
     * 区域编码
     */
    private String regionCode;

    /**
     * 区域名称
     */
    private String regionName;

    /**
     * 上次结算日期
     */
    private Date lastSettlementDate;

    /**
     * 本次结算日期
     */
    private Date settlementDate;

    /**
     * 结算单子单号
     */
    private String settlementSubNo;

    /**
     * 行数据MD5
     */
    private String pDataLineMd5;

    /**
     * 删除标记
     */
    private Integer pDeleteFlag;

    /**
     * 单据类型编码
     */
    private String documentType;

    /**
     * 单据类型名称
     */
    private String documentTypeName;

    /**
     * 单据编号
     */
    private String documentNo;

    /**
     * 手工单号
     */
    private String manualDocumentNo;

    /**
     * 关联采购订单编号
     */
    private String refPoNo;

    /**
     * 送货单号
     */
    private String deliveryDocNo;

    /**
     * 门店编码
     */
    private String purchaseStoreCode;

    /**
     * 门店GLN
     */
    private String purchaseStoreGln;

    /**
     * 门店名称
     */
    private String purchaseStoreName;

    /**
     * 物流模式
     */
    private String logisticsMode;

    /**
     * 单据总数量
     */
    private BigDecimal totalQty;

    /**
     * 采购日期
     */
    private Date poDate;

    /**
     * 单据发生日期
     */
    private Date documentDate;

    /**
     * 扣除金额（含税）
     */
    private BigDecimal deductAmt;

    /**
     * 扣除金额（不含税）
     */
    private BigDecimal deductAmtWithoutTax;

    /**
     * 不含税金额
     */
    private BigDecimal totalAmtWithoutTax;

    /**
     * 税额
     */
    private BigDecimal taxAmt;

    /**
     * 含税金额
     */
    private BigDecimal totalAmtWithTax;

    /**
     * 销售金额（含税）
     */
    private BigDecimal salesAmtWithTax;

    /**
     * 销售金额（不含税）
     */
    private BigDecimal salesAmtWithoutTax;

    /**
     * 折扣率
     */
    private BigDecimal disRate;

    /**
     * 税率
     */
    private BigDecimal taxRate;

    /**
     * 备注
     */
    private String remark;

    /**
     * 应结日期
     */
    private Date settlementDueDate;

    /**
     * 结算金额(含税)
     */
    private BigDecimal settlementAmtWithTax;

    /**
     * 结算金额（不含税）
     */
    private BigDecimal settlementAmtWithoutTax;

    /**
     * 销方编码
     */
    private String sellerCode;

    /**
     * 销方名称
     */
    private String sellerName;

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
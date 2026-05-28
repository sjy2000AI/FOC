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
 * 云砺财务基础数据-费用单
 * @TableName acrc_form_expense
 */
@TableName(value ="acrc_form_expense")
@Data
public class AcrcFormExpense implements Serializable {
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
     * 销方商品名称
     */
    private String sItemDesc;

    /**
     * 销方商品编码
     */
    private String sItemCode;

    /**
     * 销方商品条码
     */
    private String sBarcode;

    /**
     * 销方批量包装规格-箱规
     */
    private String sPackageSize;

    /**
     * 销方批量包装数量-箱数
     */
    private BigDecimal sPackageQty;

    /**
     * 销方批量包装单价（不含税）
     */
    private BigDecimal sPackageUnitPriceWithoutTax;

    /**
     * 销方批量包装单价（含税）
     */
    private BigDecimal sPackageUnitPriceWithTax;

    /**
     * 销方单据单位
     */
    private String sUnit;

    /**
     * 销方单据单位数量
     */
    private BigDecimal sQty;

    /**
     * 销方单价（不含税）
     */
    private BigDecimal sUnitPriceWithoutTax;

    /**
     * 销方单价（含税）
     */
    private BigDecimal sUnitPriceWithTax;

    /**
     * 销方金额（含税）
     */
    private BigDecimal sAmountWithTax;

    /**
     * 销方金额（不含税）
     */
    private BigDecimal sAmountWithoutTax;

    /**
     * 销方税率
     */
    private BigDecimal sTaxRate;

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
     * 行业务ID
     */
    private String pBusinessLineId;

    /**
     * 行数据MD5
     */
    private String pDataLineMd5;

    /**
     * 单据转换状态 0-未转换 1-转换失败 2-转换成功
     */
    private Integer transState;

    /**
     * 删除标记
     */
    private Integer pDeleteFlag;

    /**
     * 版本号
     */
    private String versionNo;

    /**
     * 采集时间
     */
    private Date collectionDate;

    /**
     * 结算单编号
     */
    private String settlementNo;

    /**
     * 结算单子单号
     */
    private String settlementSubNo;

    /**
     * 付款单号
     */
    private String paymentNo;

    /**
     * 费用单号
     */
    private String expenseDocumentNo;

    /**
     * 手工单号
     */
    private String manualDocumentNo;

    /**
     * 来源往期结算单号
     */
    private String previousSettlementNo;

    /**
     * 序号
     */
    private String lineNo;

    /**
     * 费用单类型
     */
    private String documentType;

    /**
     * 费用单类型名称
     */
    private String documentTypeName;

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
     * 销方编码
     */
    private String sellerCode;

    /**
     * 销方名称
     */
    private String sellerName;

    /**
     * 税率
     */
    private BigDecimal taxRate;

    /**
     * 费用代码
     */
    private String expenseType;

    /**
     * 费用名称
     */
    private String expenseName;

    /**
     * 费用单汇总金额（含税）
     */
    private BigDecimal expSumAmtWithTax;

    /**
     * 费用单汇总金额（不含税）
     */
    private BigDecimal expSumAmtWithoutTax;

    /**
     * 费用单汇总税额
     */
    private BigDecimal expSumTaxAmt;

    /**
     * 结算单汇总金额（含税）
     */
    private BigDecimal settlementSumAmtWithTax;

    /**
     * 结算单汇总金额（不含税）
     */
    private BigDecimal settlementSumAmtWithoutTax;

    /**
     * 结算单汇总税额
     */
    private BigDecimal settlementSumTaxAmt;

    /**
     * 付款单汇总金额（含税）
     */
    private BigDecimal paySumAmtWithTax;

    /**
     * 付款单汇总金额（不含税）
     */
    private BigDecimal paySumAmtWithoutTax;

    /**
     * 付款单汇总税额
     */
    private BigDecimal paySumTaxAmt;

    /**
     * 费用金额（含税）
     */
    private BigDecimal expenseAmtWithTax;

    /**
     * 费用金额（不含税）
     */
    private BigDecimal expenseAmtWithoutTax;

    /**
     * 费用税额
     */
    private BigDecimal expenseTaxAmt;

    /**
     * 销售金额（含税）
     */
    private BigDecimal salesAmtWithTax;

    /**
     * 销售金额（不含税）
     */
    private BigDecimal salesAmtWithoutTax;

    /**
     * 费用说明
     */
    private String expenseDesc;

    /**
     * 采购日期
     */
    private Date poDate;

    /**
     * 业务发生日期
     */
    private Date businessOccurrenceDate;

    /**
     * 结算日期
     */
    private Date settlementDate;

    /**
     * 付款方式
     */
    private String paymentMethod;

    /**
     * 合同号
     */
    private String contractNo;

    /**
     * 协议单号
     */
    private String protocolNo;

    /**
     * 品类编码
     */
    private String categoryCode;

    /**
     * 品类名称
     */
    private String categoryDesc;

    /**
     * 商品编码
     */
    private String itemCode;

    /**
     * 商品条码
     */
    private String barcode;

    /**
     * 商品名称
     */
    private String itemDesc;

    /**
     * 规格
     */
    private String standards;

    /**
     * 税收分类编码
     */
    private String goodsTaxNo;

    /**
     * 单据单位
     */
    private String unit;

    /**
     * 单据数量
     */
    private BigDecimal qty;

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
     * 采购单价（含税）
     */
    private BigDecimal purchasePriceWithTax;

    /**
     * 采购单价（不含税）
     */
    private BigDecimal purchasePriceWithoutTax;

    /**
     * 补差价（含税）
     */
    private BigDecimal adjustmentPriceWithTax;

    /**
     * 补差价（不含税）
     */
    private BigDecimal adjustmentPriceWithoutTax;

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
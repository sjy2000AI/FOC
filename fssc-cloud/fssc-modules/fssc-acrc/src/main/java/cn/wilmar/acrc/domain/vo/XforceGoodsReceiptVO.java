package cn.wilmar.acrc.domain.vo;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: XforceGoodsReceiptVO
 * @Description: 财务基础数据-收货单
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 9:57
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 9:57
 * @Comments: 云砺推送收货单信息
 * @version: V1.0
 */
@ApiModel(value = "财务基础数据-收货单", description = "收货单信息")
@Data
public class XforceGoodsReceiptVO extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "售达方编码")
    @Alias("sSoldToCode")
    @JsonProperty("sSoldToCode")
    private String sSoldToCode;

    @ApiModelProperty(value = "售达方名称")
    @Alias("sSoldToName")
    @JsonProperty("sSoldToName")
    private String sSoldToName;

    @ApiModelProperty(value = "送达方编码")
    @Alias("sShipToCode")
    @JsonProperty("sShipToCode")
    private String sShipToCode;

    @ApiModelProperty(value = "送达方名称")
    @Alias("sShipToName")
    @JsonProperty("sShipToName")
    private String sShipToName;

    @ApiModelProperty(value = "销售公司编码")
    @Alias("sCompanyCode")
    @JsonProperty("sCompanyCode")
    private String sCompanyCode;

    @ApiModelProperty(value = "销售公司名称")
    @Alias("sCompanyName")
    @JsonProperty("sCompanyName")
    private String sCompanyName;

    @ApiModelProperty(value = "销售组织编码")
    @Alias("sSalesOrganizationCode")
    @JsonProperty("sSalesOrganizationCode")
    private String sSalesOrganizationCode;

    @ApiModelProperty(value = "销售组织名称")
    @Alias("sSalesOrganizationName")
    @JsonProperty("sSalesOrganizationName")
    private String sSalesOrganizationName;

    @ApiModelProperty(value = "备注")
    @Alias("sRemark")
    @JsonProperty("sRemark")
    private String sRemark;

    @ApiModelProperty(value = "商超账号")
    @Alias("collectionAccount")
    @JsonProperty("collectionAccount")
    private String collectionAccount;

    @ApiModelProperty(value = "业务Id")
    @Alias("pBusinessId")
    @JsonProperty("pBusinessId")
    private String pBusinessId;

    @ApiModelProperty(value = "零售商编码")
    @Alias("purchaseRetailerId")
    @JsonProperty("purchaseRetailerId")
    private String purchaseRetailerId;

    @ApiModelProperty(value = "零售商描述")
    @Alias("purchaseRetailerName")
    @JsonProperty("purchaseRetailerName")
    private String purchaseRetailerName;

    @ApiModelProperty(value = "版本号")
    @Alias("versionNo")
    @JsonProperty("versionNo")
    private String versionNo;

    @ApiModelProperty(value = "数据MD5")
    @Alias("pDataMD5")
    @JsonProperty("pDataMD5")
    private String pDataMD5;

    @ApiModelProperty(value = "是否最新版本")
    @Alias("latest")
    @JsonProperty("latest")
    private boolean latest;

    @ApiModelProperty(value = "单据转换状态")
    @Alias("transState")
    @JsonProperty("transState")
    private String transState;

    @ApiModelProperty(value = "删除标记")
    @Alias("pDeleteFlag")
    @JsonProperty("pDeleteFlag")
    private boolean pDeleteFlag;

    @ApiModelProperty(value = "系统单据编号")
    @Alias("pSysNo")
    @JsonProperty("pSysNo")
    private String pSysNo;

    @ApiModelProperty(value = "采集时间")
    @Alias("collectionDate")
    @JsonProperty("collectionDate")
    private Date collectionDate;

    @ApiModelProperty(value = "采集渠道")
    @Alias("collectionChannel")
    @JsonProperty("collectionChannel")
    private String collectionChannel;

    @ApiModelProperty(value = "收货单号")
    @Alias("receiveNo")
    @JsonProperty("receiveNo")
    private String receiveNo;

    @ApiModelProperty(value = "业态编码")
    @Alias("purchaseBusinessTypeNo")
    @JsonProperty("purchaseBusinessTypeNo")
    private String purchaseBusinessTypeNo;

    @ApiModelProperty(value = "业态名称")
    @Alias("purchaseBusinessTypeName")
    @JsonProperty("purchaseBusinessTypeName")
    private String purchaseBusinessTypeName;

    @ApiModelProperty(value = "区域编码")
    @Alias("regionCode")
    @JsonProperty("regionCode")
    private String regionCode;

    @ApiModelProperty(value = "区域名称")
    @Alias("regionName")
    @JsonProperty("regionName")
    private String regionName;

    @ApiModelProperty(value = "购方门店编码")
    @Alias("purchaseStoreCode")
    @JsonProperty("purchaseStoreCode")
    private String purchaseStoreCode;

    @ApiModelProperty(value = "购方门店名称")
    @Alias("purchaseStoreName")
    @JsonProperty("purchaseStoreName")
    private String purchaseStoreName;

    @ApiModelProperty(value = "购方门店GLN")
    @Alias("purchaseStoreGLN")
    @JsonProperty("purchaseStoreGLN")
    private String purchaseStoreGLN;

    @ApiModelProperty(value = "购方公司名称")
    @Alias("purchaseCompanyName")
    @JsonProperty("purchaseCompanyName")
    private String purchaseCompanyName;

    @ApiModelProperty(value = "购方公司编码")
    @Alias("purchaseCompanyCode")
    @JsonProperty("purchaseCompanyCode")
    private String purchaseCompanyCode;

    @ApiModelProperty(value = "购方统一社会信用代码")
    @Alias("purchaseCompanyTaxNo")
    @JsonProperty("purchaseCompanyTaxNo")
    private String purchaseCompanyTaxNo;

    @ApiModelProperty(value = "购方接收部门编码")
    @Alias("purchaseReceiveOrgCode")
    @JsonProperty("purchaseReceiveOrgCode")
    private String purchaseReceiveOrgCode;

    @ApiModelProperty(value = "购方接收部门名称")
    @Alias("purchaseReceiveOrgName")
    @JsonProperty("purchaseReceiveOrgName")
    private String purchaseReceiveOrgName;

    @ApiModelProperty(value = "购方门店地址")
    @Alias("purchaseStoreAddress")
    @JsonProperty("purchaseStoreAddress")
    private String purchaseStoreAddress;

    @ApiModelProperty(value = "购方门店电话")
    @Alias("purchaseStoreTel")
    @JsonProperty("purchaseStoreTel")
    private String purchaseStoreTel;

    @ApiModelProperty(value = "物流模式")
    @Alias("logisticsMode")
    @JsonProperty("logisticsMode")
    private String logisticsMode;

    @ApiModelProperty(value = "发货日期")
    @Alias("deliveryDate")
    @JsonProperty("deliveryDate")
    private Date deliveryDate;

    @ApiModelProperty(value = "预计到货日期")
    @Alias("expectReceiveDate")
    @JsonProperty("expectReceiveDate")
    private Date expectReceiveDate;

    @ApiModelProperty(value = "实际收货日期")
    @Alias("receiveDate")
    @JsonProperty("receiveDate")
    private Date receiveDate;

    @ApiModelProperty(value = "收货状态")
    @Alias("receiveStatus")
    @JsonProperty("receiveStatus")
    private String receiveStatus;

    @ApiModelProperty(value = "发货单号")
    @Alias("deliverNo")
    @JsonProperty("deliverNo")
    private String deliverNo;

    @ApiModelProperty(value = "单据类型")
    @Alias("receiptType")
    @JsonProperty("receiptType")
    private String receiptType;

    @ApiModelProperty(value = "创建人id")
    @Alias("createId")
    @JsonProperty("createId")
    private String createId;

    @ApiModelProperty(value = "创建人名称")
    @Alias("createName")
    @JsonProperty("createName")
    private String createName;

    @ApiModelProperty(value = "创建日期")
    @Alias("createDate")
    @JsonProperty("createDate")
    private Date createDate;

    @ApiModelProperty(value = "投单日期")
    @Alias("sendDate")
    @JsonProperty("sendDate")
    private Date sendDate;

    @ApiModelProperty(value = "收货单取消日期")
    @Alias("grnCancelDate")
    @JsonProperty("grnCancelDate")
    private Date grnCancelDate;

    @ApiModelProperty(value = "订单类型")
    @Alias("poType")
    @JsonProperty("poType")
    private String poType;

    @ApiModelProperty(value = "采购订单编号")
    @Alias("poNo")
    @JsonProperty("poNo")
    private String poNo;

    @ApiModelProperty(value = "手工采购订单号")
    @Alias("manualPONo")
    @JsonProperty("manualPONo")
    private String manualPONo;

    @ApiModelProperty(value = "订单商品总数")
    @Alias("poItemQty")
    @JsonProperty("poItemQty")
    private BigDecimal poItemQty;

    @ApiModelProperty(value = "总金额(含税)")
    @Alias("totalAmt")
    @JsonProperty("totalAmt")
    private BigDecimal totalAmt;

    @ApiModelProperty(value = "总金额(不含税)")
    @Alias("totalAmtWithoutTax")
    @JsonProperty("totalAmtWithoutTax")
    private BigDecimal totalAmtWithoutTax;

    @ApiModelProperty(value = "收货单税额")
    @Alias("poTaxAmt")
    @JsonProperty("poTaxAmt")
    private BigDecimal poTaxAmt;

    @ApiModelProperty(value = "折扣总金额（含税）")
    @Alias("discountTotalAmt")
    @JsonProperty("discountTotalAmt")
    private BigDecimal discountTotalAmt;

    @ApiModelProperty(value = "折扣总金额")
    @Alias("discountTotalAmtWithoutTax")
    @JsonProperty("discountTotalAmtWithoutTax")
    private BigDecimal discountTotalAmtWithoutTax;

    @ApiModelProperty(value = "价格方式")
    @Alias("priceStatus")
    @JsonProperty("priceStatus")
    private Integer priceStatus;

    @ApiModelProperty(value = "结算单号")
    @Alias("statementNo")
    @JsonProperty("statementNo")
    private String statementNo;

    @ApiModelProperty(value = "结算状态")
    @Alias("statementStatus")
    @JsonProperty("statementStatus")
    private String statementStatus;

    @ApiModelProperty(value = "销方名称")
    @Alias("sellerName")
    @JsonProperty("sellerName")
    private String sellerName;

    @ApiModelProperty(value = "销方统一社会信用代码")
    @Alias("sellerCompanyTaxNo")
    @JsonProperty("sellerCompanyTaxNo")
    private String sellerCompanyTaxNo;

    @ApiModelProperty(value = "销方公司编码")
    @Alias("sellerCompanyCode")
    @JsonProperty("sellerCompanyCode")
    private String sellerCompanyCode;

    @ApiModelProperty(value = "销方公司名称")
    @Alias("sellerCompanyName")
    @JsonProperty("sellerCompanyName")
    private String sellerCompanyName;

    @ApiModelProperty(value = "销方编码")
    @Alias("sellerCode")
    @JsonProperty("sellerCode")
    private String sellerCode;

    @ApiModelProperty(value = "销方地址")
    @Alias("sellerAddress")
    @JsonProperty("sellerAddress")
    private String sellerAddress;

    @ApiModelProperty(value = "销方电话")
    @Alias("sellerTel")
    @JsonProperty("sellerTel")
    private String sellerTel;

    @ApiModelProperty(value = "备注")
    @Alias("remark")
    @JsonProperty("remark")
    private String remark;

    @ApiModelProperty(value = "单据来源")
    @Alias("pSourceFrom")
    @JsonProperty("pSourceFrom")
    private String pSourceFrom;

    @ApiModelProperty(value = "折扣率")
    @Alias("discountRate")
    @JsonProperty("discountRate")
    private BigDecimal discountRate;

    @ApiModelProperty(value = "开票金额（含税）")
    @Alias("invoiceAmtWithTax")
    @JsonProperty("invoiceAmtWithTax")
    private BigDecimal invoiceAmtWithTax;

    @ApiModelProperty(value = "开票金额（不含税）")
    @Alias("invoiceAmtWithoutTax")
    @JsonProperty("invoiceAmtWithoutTax")
    private BigDecimal invoiceAmtWithoutTax;

    @ApiModelProperty(value = "订货日期")
    @Alias("poDate")
    @JsonProperty("poDate")
    private Date poDate;

    @ApiModelProperty(value = "采购合同号")
    @Alias("purContractNo")
    @JsonProperty("purContractNo")
    private String purContractNo;

    @ApiModelProperty(value = "结算日期")
    @Alias("settlementDate")
    @JsonProperty("settlementDate")
    private Date settlementDate;

    @ApiModelProperty(value = "促销期数")
    @Alias("promtPeriod")
    @JsonProperty("promtPeriod")
    private String promtPeriod;

    @ApiModelProperty(value = "商超原单文件地址")
    @Alias("pSourceFileURL")
    @JsonProperty("pSourceFileURL")
    private String pSourceFileURL;

    @ApiModelProperty(value = "PDF文件地址")
    @Alias("pdfURL")
    @JsonProperty("pdfURL")
    private String pdfURL;

    @ApiModelProperty(value = "PDF文件类型")
    @Alias("pdfFileType")
    @JsonProperty("pdfFileType")
    private String pdfFileType;

    @ApiModelProperty(value = "订单类别")
    @Alias("poCategory")
    @JsonProperty("poCategory")
    private String poCategory;

    @ApiModelProperty(value = "收货单子表")
    @Alias("item")
    @JsonProperty("item")
    private List<XforceGoodsReceiptItemVO> itemList;
}

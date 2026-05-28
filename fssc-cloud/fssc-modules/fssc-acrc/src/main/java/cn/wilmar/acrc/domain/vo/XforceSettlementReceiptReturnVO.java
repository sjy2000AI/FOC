package cn.wilmar.acrc.domain.vo;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonFormat;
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
 * @ClassName: XforceSettlementReceiptReturnVO
 * @Description: 财务基础数据-收退货单据
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 13:53
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 13:53
 * @Comments: 云砺推送结算单收退货单据信息
 * @version: V1.0
 */
@ApiModel(value = "财务基础数据-收退货单据", description = "收退货单据信息")
@Data
public class XforceSettlementReceiptReturnVO extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("售达方编码")
    @Alias("sSoldToCode")
    @JsonProperty("sSoldToCode")
    private String sSoldToCode;

    @ApiModelProperty("售达方名称")
    @Alias("sSoldToName")
    @JsonProperty("sSoldToName")
    private String sSoldToName;

    @ApiModelProperty("送达方编码")
    @Alias("sShipToCode")
    @JsonProperty("sShipToCode")
    private String sShipToCode;

    @ApiModelProperty("送达方名称")
    @Alias("sShipToName")
    @JsonProperty("sShipToName")
    private String sShipToName;

    @ApiModelProperty("销售公司编码")
    @Alias("sCompanyCode")
    @JsonProperty("sCompanyCode")
    private String sCompanyCode;

    @ApiModelProperty("销售公司名称")
    @Alias("sCompanyName")
    @JsonProperty("sCompanyName")
    private String sCompanyName;

    @ApiModelProperty("销售组织编码")
    @Alias("sSalesOrganizationCode")
    @JsonProperty("sSalesOrganizationCode")
    private String sSalesOrganizationCode;

    @ApiModelProperty("销售组织名称")
    @Alias("sSalesOrganizationName")
    @JsonProperty("sSalesOrganizationName")
    private String sSalesOrganizationName;

    @ApiModelProperty("序号")
    @Alias("lineNo")
    @JsonProperty("lineNo")
    private String lineNo;

    @ApiModelProperty("区域编码")
    @Alias("regionCode")
    @JsonProperty("regionCode")
    private String regionCode;

    @ApiModelProperty("区域名称")
    @Alias("regionName")
    @JsonProperty("regionName")
    private String regionName;

    @ApiModelProperty("上次结算日期")
    @Alias("lastSettlementDate")
    @JsonProperty("lastSettlementDate")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastSettlementDate;

    @ApiModelProperty("本次结算日期")
    @Alias("settlementDate")
    @JsonProperty("settlementDate")
    private Date settlementDate;

    @ApiModelProperty("结算单子单号")
    @Alias("settlementSubNo")
    @JsonProperty("settlementSubNo")
    private String settlementSubNo;

    @ApiModelProperty("行业务ID")
    @Alias("pBusinessLineId")
    @JsonProperty("pBusinessLineId")
    private String pBusinessLineId;

    @ApiModelProperty("行数据MD5")
    @Alias("pDataLineMD5")
    @JsonProperty("pDataLineMD5")
    private String pDataLineMD5;

    @ApiModelProperty("删除标记")
    @Alias("pDeleteFlag")
    @JsonProperty("pDeleteFlag")
    private boolean pDeleteFlag;

    @ApiModelProperty("单据类型编码")
    @Alias("documentType")
    @JsonProperty("documentType")
    private String documentType;

    @ApiModelProperty("单据类型名称")
    @Alias("documentTypeName")
    @JsonProperty("documentTypeName")
    private String documentTypeName;

    @ApiModelProperty("单据编号")
    @Alias("documentNo")
    @JsonProperty("documentNo")
    private String documentNo;

    @ApiModelProperty("手工单号")
    @Alias("manualDocumentNo")
    @JsonProperty("manualDocumentNo")
    private String manualDocumentNo;

    @ApiModelProperty("关联采购订单编号")
    @Alias("refPONo")
    @JsonProperty("refPONo")
    private String refPONo;

    @ApiModelProperty("送货单号")
    @Alias("deliveryDocNo")
    @JsonProperty("deliveryDocNo")
    private String deliveryDocNo;

    @ApiModelProperty("门店编码")
    @Alias("purchaseStoreCode")
    @JsonProperty("purchaseStoreCode")
    private String purchaseStoreCode;

    @ApiModelProperty("门店GLN")
    @Alias("purchaseStoreGLN")
    @JsonProperty("purchaseStoreGLN")
    private String purchaseStoreGLN;

    @ApiModelProperty("门店名称")
    @Alias("purchaseStoreName")
    @JsonProperty("purchaseStoreName")
    private String purchaseStoreName;

    @ApiModelProperty("物流模式")
    @Alias("logisticsMode")
    @JsonProperty("logisticsMode")
    private String logisticsMode;

    @ApiModelProperty("单据总数量")
    @Alias("totalQty")
    @JsonProperty("totalQty")
    private BigDecimal totalQty;

    @ApiModelProperty("采购日期")
    @Alias("poDate")
    @JsonProperty("poDate")
    private Date poDate;

    @ApiModelProperty("单据发生日期")
    @Alias("documentDate")
    @JsonProperty("documentDate")
    private Date documentDate;

    @ApiModelProperty("扣除金额（含税）")
    @Alias("deductAmt")
    @JsonProperty("deductAmt")
    private BigDecimal deductAmt;

    @ApiModelProperty("扣除金额（不含税）")
    @Alias("deductAmtWithoutTax")
    @JsonProperty("deductAmtWithoutTax")
    private BigDecimal deductAmtWithoutTax;

    @ApiModelProperty("不含税金额")
    @Alias("totalAmtWithoutTax")
    @JsonProperty("totalAmtWithoutTax")
    private BigDecimal totalAmtWithoutTax;

    @ApiModelProperty("税额")
    @Alias("taxAmt")
    @JsonProperty("taxAmt")
    private BigDecimal taxAmt;

    @ApiModelProperty("含税金额")
    @Alias("totalAmtWithTax")
    @JsonProperty("totalAmtWithTax")
    private BigDecimal totalAmtWithTax;

    @ApiModelProperty("销售金额（含税）")
    @Alias("salesAmtWithTax")
    @JsonProperty("salesAmtWithTax")
    private BigDecimal salesAmtWithTax;

    @ApiModelProperty("销售金额（不含税）")
    @Alias("salesAmtWithoutTax")
    @JsonProperty("salesAmtWithoutTax")
    private BigDecimal salesAmtWithoutTax;

    @ApiModelProperty("折扣率")
    @Alias("disRate")
    @JsonProperty("disRate")
    private BigDecimal disRate;

    @ApiModelProperty("税率")
    @Alias("taxRate")
    @JsonProperty("taxRate")
    private BigDecimal taxRate;

    @ApiModelProperty("备注")
    @Alias("remark")
    @JsonProperty("remark")
    private String remark;

    @ApiModelProperty("应结日期")
    @Alias("settlementDueDate")
    @JsonProperty("settlementDueDate")
    private Date settlementDueDate;

    @ApiModelProperty("结算金额(含税)")
    @Alias("settlementAmtWithTax")
    @JsonProperty("settlementAmtWithTax")
    private BigDecimal settlementAmtWithTax;

    @ApiModelProperty("结算金额（不含税）")
    @Alias("settlementAmtWithoutTax")
    @JsonProperty("settlementAmtWithoutTax")
    private BigDecimal settlementAmtWithoutTax;

    @ApiModelProperty("销方编码")
    @Alias("sellerCode")
    @JsonProperty("sellerCode")
    private String sellerCode;

    @ApiModelProperty("销方名称")
    @Alias("sellerName")
    @JsonProperty("sellerName")
    private String sellerName;

    @Alias("detailItem")
    @JsonProperty("detailItem")
    @ApiModelProperty(value = "结算单-收退货子明细")
    private List<XforceSettlementDetailVO> detailList;
}

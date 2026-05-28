package cn.wilmar.acrc.domain.vo;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.FlexibleDateDeserializer;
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
 * @ClassName: XforceReturnOrderVO
 * @Description: 财务基础数据-退货单
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 10:34
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 10:34
 * @Comments: 云砺推送退货单信息
 * @version: V1.0
 */
@ApiModel(value = "财务基础数据-退货单", description = "退货单信息")
@Data
public class XforceReturnOrderVO extends BaseEntity implements Serializable {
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

    @ApiModelProperty(value = "商超账号")
    @Alias("collectionAccount")
    @JsonProperty("collectionAccount")
    private String collectionAccount;

    @ApiModelProperty(value = "业务Id")
    @Alias("pBusinessId")
    @JsonProperty("pBusinessId")
    private String pBusinessId;

    @ApiModelProperty(value = "数据MD5")
    @Alias("pDataMD5")
    @JsonProperty("pDataMD5")
    private String pDataMD5;

    @ApiModelProperty(value = "零售商编码")
    @Alias("purchaseRetailerId")
    @JsonProperty("purchaseRetailerId")
    private String purchaseRetailerId;

    @ApiModelProperty(value = "零售商描述")
    @Alias("purchaseRetailerName")
    @JsonProperty("purchaseRetailerName")
    private String purchaseRetailerName;

    @ApiModelProperty(value = "单据转换状态")
    @Alias("transState")
    @JsonProperty("transState")
    private String transState;

    @ApiModelProperty(value = "删除标记")
    @Alias("pDeleteFlag")
    @JsonProperty("pDeleteFlag")
    private boolean pDeleteFlag;

    @ApiModelProperty(value = "版本号")
    @Alias("versionNo")
    @JsonProperty("versionNo")
    private String versionNo;

    @ApiModelProperty(value = "系统单据编号")
    @Alias("pSysNo")
    @JsonProperty("pSysNo")
    private String pSysNo;

    @ApiModelProperty(value = "采集时间")
    @Alias("collectionDate")
    @JsonProperty("collectionDate")
    @JsonDeserialize(using = FlexibleDateDeserializer.class)
    private Date collectionDate;

    @ApiModelProperty(value = "退货单据编号")
    @Alias("rtvOrderNo")
    @JsonProperty("rtvOrderNo")
    private String rtvOrderNo;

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

    @ApiModelProperty(value = "物流模式")
    @Alias("logisticsMode")
    @JsonProperty("logisticsMode")
    private String logisticsMode;

    @ApiModelProperty(value = "销方编码")
    @Alias("sellerCode")
    @JsonProperty("sellerCode")
    private String sellerCode;

    @ApiModelProperty(value = "销方名称")
    @Alias("sellerName")
    @JsonProperty("sellerName")
    private String sellerName;

    @ApiModelProperty(value = "退货通知单号")
    @Alias("returnNoticeNo")
    @JsonProperty("returnNoticeNo")
    private String returnNoticeNo;

    @ApiModelProperty(value = "退货日期")
    @Alias("rtvDate")
    @JsonProperty("rtvDate")
    private Date rtvDate;

    @ApiModelProperty(value = "退货数量")
    @Alias("rtvQty")
    @JsonProperty("rtvQty")
    private BigDecimal rtvQty;

    @ApiModelProperty(value = "退货金额（含税）")
    @Alias("rtvAmt")
    @JsonProperty("rtvAmt")
    private BigDecimal rtvAmt;

    @ApiModelProperty(value = "退货金额（不含税）")
    @Alias("rtvAmtWithOutTax")
    @JsonProperty("rtvAmtWithOutTax")
    private BigDecimal rtvAmtWithOutTax;

    @ApiModelProperty(value = "退货单状态")
    @Alias("rtvStatus")
    @JsonProperty("rtvStatus")
    private String rtvStatus;

    @ApiModelProperty(value = "发货日期")
    @Alias("deliveryDate")
    @JsonProperty("deliveryDate")
    private Date deliveryDate;

    @ApiModelProperty(value = "退货单取消日期")
    @Alias("rtvCancelDate")
    @JsonProperty("rtvCancelDate")
    private Date rtvCancelDate;

    @ApiModelProperty(value = "收货单号")
    @Alias("receiveNo")
    @JsonProperty("receiveNo")
    private String receiveNo;

    @ApiModelProperty(value = "采购订单编号")
    @Alias("poNo")
    @JsonProperty("poNo")
    private String poNo;

    @ApiModelProperty(value = "备注")
    @Alias("remark")
    @JsonProperty("remark")
    private String remark;

    @ApiModelProperty(value = "结算单号")
    @Alias("statementNo")
    @JsonProperty("statementNo")
    private String statementNo;

    @ApiModelProperty(value = "结算状态")
    @Alias("statementStatus")
    @JsonProperty("statementStatus")
    private String statementStatus;

    @ApiModelProperty(value = "结算方式")
    @Alias("settlementCode")
    @JsonProperty("settlementCode")
    private String settlementCode;

    @ApiModelProperty(value = "退货方式")
    @Alias("rtvMode")
    @JsonProperty("rtvMode")
    private String rtvMode;

    @ApiModelProperty(value = "退货原因类型")
    @Alias("rtvReasonType")
    @JsonProperty("rtvReasonType")
    private String rtvReasonType;

    @ApiModelProperty(value = "退货原因")
    @Alias("rtvReason")
    @JsonProperty("rtvReason")
    private String rtvReason;

    @ApiModelProperty(value = "采购合同号")
    @Alias("purContractNo")
    @JsonProperty("purContractNo")
    private String purContractNo;

    @ApiModelProperty(value = "审批日期")
    @Alias("approveDate")
    @JsonProperty("approveDate")
    private Date approveDate;

    @ApiModelProperty(value = "退货人")
    @Alias("returner")
    @JsonProperty("returner")
    private String returner;

    @ApiModelProperty(value = "退货单类型")
    @Alias("rtvType")
    @JsonProperty("rtvType")
    private String rtvType;

    @ApiModelProperty(value = "采购订单类别")
    @Alias("poCategory")
    @JsonProperty("poCategory")
    private String poCategory;

    @Alias("item")
    @JsonProperty("item")
    @ApiModelProperty(value = "退货单子表")
    private List<XforceReturnOrderItemVO> itemList;

}

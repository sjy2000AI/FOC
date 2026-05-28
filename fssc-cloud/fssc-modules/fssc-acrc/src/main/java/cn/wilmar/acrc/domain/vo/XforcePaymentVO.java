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
 * @ClassName: XforcePaymentVO
 * @Description: 财务基础数据-付款单
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 13:15
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 13:15
 * @Comments: 云砺推送付款单信息
 * @version: V1.0
 */
@ApiModel(value = "财务基础数据-付款单", description = "付款单信息")
@Data
public class XforcePaymentVO extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "销方销售组织编码")
    @Alias("sSalesOrganizationCode")
    @JsonProperty("sSalesOrganizationCode")
    private String sSalesOrganizationCode;

    @ApiModelProperty(value = "销方销售组织名称")
    @Alias("sSalesOrganizationName")
    @JsonProperty("sSalesOrganizationName")
    private String sSalesOrganizationName;

    @ApiModelProperty(value = "销方售达方编码")
    @Alias("sSoldToCode")
    @JsonProperty("sSoldToCode")
    private String sSoldToCode;

    @ApiModelProperty(value = "销方售达方名称")
    @Alias("sSoldToName")
    @JsonProperty("sSoldToName")
    private String sSoldToName;

    @ApiModelProperty(value = "销售公司编码")
    @Alias("sCompanyCode")
    @JsonProperty("sCompanyCode")
    private String sCompanyCode;

    @ApiModelProperty(value = "销售公司名称")
    @Alias("sCompanyName")
    @JsonProperty("sCompanyName")
    private String sCompanyName;

    @ApiModelProperty(value = "关联商超账号")
    @Alias("collectionAccount")
    @JsonProperty("collectionAccount")
    private String collectionAccount;

    @ApiModelProperty(value = "零售商编码")
    @Alias("purchaseRetailerId")
    @JsonProperty("purchaseRetailerId")
    private String purchaseRetailerId;

    @ApiModelProperty(value = "零售商描述")
    @Alias("purchaseRetailerName")
    @JsonProperty("purchaseRetailerName")
    private String purchaseRetailerName;

    @ApiModelProperty(value = "业务Id")
    @Alias("pBusinessId")
    @JsonProperty("pBusinessId")
    private String pBusinessId;

    @ApiModelProperty(value = "版本号")
    @Alias("versionNo")
    @JsonProperty("versionNo")
    private String versionNo;

    @ApiModelProperty(value = "数据MD5")
    @Alias("pDataMD5")
    @JsonProperty("pDataMD5")
    private String pDataMD5;

    @ApiModelProperty(value = "单据转换状态")
    @Alias("transState")
    @JsonProperty("transState")
    private String transState;

    @ApiModelProperty(value = "删除标记")
    @Alias("pDeleteFlag")
    @JsonProperty("pDeleteFlag")
    private boolean pDeleteFlag;

    @ApiModelProperty(value = "采集时间")
    @Alias("collectionDate")
    @JsonProperty("collectionDate")
    private Date collectionDate;

    @ApiModelProperty(value = "付款单号")
    @Alias("paymentNo")
    @JsonProperty("paymentNo")
    private String paymentNo;

    @ApiModelProperty(value = "付款单类型")
    @Alias("paymentType")
    @JsonProperty("paymentType")
    private String paymentType;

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

    @ApiModelProperty(value = "单据状态")
    @Alias("docStatus")
    @JsonProperty("docStatus")
    private String docStatus;

    @ApiModelProperty(value = "支付日期")
    @Alias("paymentDate")
    @JsonProperty("paymentDate")
    private Date paymentDate;

    @ApiModelProperty(value = "结算顺序")
    @Alias("settlementSequence")
    @JsonProperty("settlementSequence")
    private String settlementSequence;

    @ApiModelProperty(value = "单据日期")
    @Alias("creationdate")
    @JsonProperty("creationdate")
    private Date creationdate;

    @ApiModelProperty(value = "付款方式")
    @Alias("paymentMethod")
    @JsonProperty("paymentMethod")
    private String paymentMethod;

    @ApiModelProperty(value = "付款银行")
    @Alias("paymentBank")
    @JsonProperty("paymentBank")
    private String paymentBank;

    @ApiModelProperty(value = "付款账号")
    @Alias("paymentAccount")
    @JsonProperty("paymentAccount")
    private String paymentAccount;

    @ApiModelProperty(value = "是否退票")
    @Alias("refund")
    @JsonProperty("refund")
    private String refund;

    @ApiModelProperty(value = "到期日")
    @Alias("deadline")
    @JsonProperty("deadline")
    private Date deadline;

    @ApiModelProperty(value = "票据号码")
    @Alias("billNo")
    @JsonProperty("billNo")
    private String billNo;

    @ApiModelProperty(value = "出票日")
    @Alias("billIssueDate")
    @JsonProperty("billIssueDate")
    private Date billIssueDate;

    @ApiModelProperty(value = "随机密码")
    @Alias("randomPassword")
    @JsonProperty("randomPassword")
    private String randomPassword;

    @ApiModelProperty(value = "付款结果")
    @Alias("paymentResults")
    @JsonProperty("paymentResults")
    private String paymentResults;

    @ApiModelProperty(value = "收款方统一社会信用代码")
    @Alias("receiverCompanyTaxNo")
    @JsonProperty("receiverCompanyTaxNo")
    private String receiverCompanyTaxNo;

    @ApiModelProperty(value = "收款方公司编码")
    @Alias("receiverCompanyCode")
    @JsonProperty("receiverCompanyCode")
    private String receiverCompanyCode;

    @ApiModelProperty(value = "收款方公司名称")
    @Alias("receiverCompanyName")
    @JsonProperty("receiverCompanyName")
    private String receiverCompanyName;

    @ApiModelProperty(value = "付款方公司编码")
    @Alias("payCompanyCode")
    @JsonProperty("payCompanyCode")
    private String payCompanyCode;

    @ApiModelProperty(value = "付款方公司名称")
    @Alias("payCompanyName")
    @JsonProperty("payCompanyName")
    private String payCompanyName;

    @ApiModelProperty(value = "付款方统一社会信用代码")
    @Alias("payCompanyTaxNo")
    @JsonProperty("payCompanyTaxNo")
    private String payCompanyTaxNo;

    @ApiModelProperty(value = "支付金额")
    @Alias("payAmount")
    @JsonProperty("payAmount")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "单据来源")
    @Alias("pSourceFrom")
    @JsonProperty("pSourceFrom")
    private String pSourceFrom;

    @ApiModelProperty(value = "备注")
    @Alias("remark")
    @JsonProperty("remark")
    private String remark;

    @ApiModelProperty(value = "自定义字段1")
    @Alias("attribute1")
    @JsonProperty("attribute1")
    private String attribute1;

    @ApiModelProperty(value = "自定义字段2")
    @Alias("attribute2")
    @JsonProperty("attribute2")
    private String attribute2;

    @ApiModelProperty(value = "自定义字段3")
    @Alias("attribute3")
    @JsonProperty("attribute3")
    private String attribute3;

    @ApiModelProperty(value = "购方结算单号")
    @Alias("refPurchaseSettlementNo")
    @JsonProperty("refPurchaseSettlementNo")
    private String refPurchaseSettlementNo;

    @Alias("item")
    @JsonProperty("item")
    @ApiModelProperty(value = "付款单-行项目")
    private List<XforcePaymentItemVO> itemList;

    @Alias("expenseItem")
    @JsonProperty("expenseItem")
    @ApiModelProperty(value = "付款单-费用行项目")
    private List<XforcePaymentExpenseItemVO> expenseItemList;
}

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

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: XforcePaymentItemVO
 * @Description: 财务基础数据-付款单行项目
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 13:15
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 13:15
 * @Comments: 云砺推送付款单行项目信息
 * @version: V1.0
 */
@ApiModel(value = "财务基础数据-付款单行项目", description = "付款单行项目信息")
@Data
public class XforcePaymentItemVO extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("单据类别")
    @Alias("documentCategory")
    @JsonProperty("documentCategory")
    private String documentCategory;

    @ApiModelProperty("系统单据编号")
    @Alias("pSysNo")
    @JsonProperty("pSysNo")
    private String pSysNo;

    @ApiModelProperty("发票申请单号")
    @Alias("invoiceRequisitionNo")
    @JsonProperty("invoiceRequisitionNo")
    private String invoiceRequisitionNo;

    @ApiModelProperty("发票号码")
    @Alias("invoiceNo")
    @JsonProperty("invoiceNo")
    private String invoiceNo;

    @ApiModelProperty("发票代码")
    @Alias("invoiceCode")
    @JsonProperty("invoiceCode")
    private String invoiceCode;

    @ApiModelProperty("发票类型")
    @Alias("invoiceType")
    @JsonProperty("invoiceType")
    private String invoiceType;

    @ApiModelProperty("开票日期")
    @Alias("paperDrewDate")
    @JsonProperty("paperDrewDate")
    private Date paperDrewDate;

    @ApiModelProperty("税额")
    @Alias("taxAmt")
    @JsonProperty("taxAmt")
    private BigDecimal taxAmt;

    @ApiModelProperty("价额")
    @Alias("amtWithoutTax")
    @JsonProperty("amtWithoutTax")
    private BigDecimal amtWithoutTax;

    @ApiModelProperty("价税合计")
    @Alias("amtWithTax")
    @JsonProperty("amtWithTax")
    private String amtWithTax;

    @ApiModelProperty("行业务ID")
    @Alias("pBusinessLineId")
    @JsonProperty("pBusinessLineId")
    private String pBusinessLineId;

    @ApiModelProperty("自定义字段1")
    @Alias("attribute1")
    @JsonProperty("attribute1")
    private String attribute1;

    @ApiModelProperty("自定义字段2")
    @Alias("attribute2")
    @JsonProperty("attribute2")
    private String attribute2;

    @ApiModelProperty("自定义字段3")
    @Alias("attribute3")
    @JsonProperty("attribute3")
    private String attribute3;
}

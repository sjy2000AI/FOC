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
 * @ClassName: XforceSettlementInvoiceVO
 * @Description: 财务基础数据-结算单发票清单
 * @Author: yangmingrui
 * @CreateAt: 2024-08-14 13:53
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-14 13:53
 * @Comments: 云砺推送结算单发票清单信息
 * @version: V1.0
 */
@ApiModel(value = "财务基础数据-结算单发票清单", description = "结算单发票清单信息")
@Data
public class XforceSettlementInvoiceVO extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("序号")
    @Alias("lineNo")
    @JsonProperty("lineNo")
    private String lineNo;

    @ApiModelProperty("发票申请单号")
    @Alias("invoiceRequisitionNo")
    @JsonProperty("invoiceRequisitionNo")
    private String invoiceRequisitionNo;

    @ApiModelProperty("行业务ID")
    @Alias("pBusinessLineId")
    @JsonProperty("pBusinessLineId")
    private String pBusinessLineId;

    @ApiModelProperty("发票状态")
    @Alias("invoiceStatus")
    @JsonProperty("invoiceStatus")
    private String invoiceStatus;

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

    @ApiModelProperty("发票种类")
    @Alias("invoiceCategory")
    @JsonProperty("invoiceCategory")
    private String invoiceCategory;

    @ApiModelProperty("开票日期")
    @Alias("paperDrewDate")
    @JsonProperty("paperDrewDate")
    private Date paperDrewDate;

    @ApiModelProperty("税率")
    @Alias("taxRate")
    @JsonProperty("taxRate")
    private BigDecimal taxRate;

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

    @ApiModelProperty("来源往期结算单号")
    @Alias("previousSettlementNo")
    @JsonProperty("previousSettlementNo")
    private String previousSettlementNo;

    @ApiModelProperty("备注")
    @Alias("remark")
    @JsonProperty("remark")
    private String remark;
}

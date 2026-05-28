package cn.wilmar.acrc.domain.rfc;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.JsonDateDeserializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.rfc
 * @className: UnpaidResult
 * @description: SAP未清项返回结果
 * @author: guofeng5
 * @createAt: 2024-02-20 16:15
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-20 16:15
 * @comments: SAP未清项返回结果
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "UnpaidResult", description = "SAP未清项返回结果")
public class UnpaidResult implements Serializable {
    @ApiParam(value = "公司代码")
    @JsonProperty("BUKRS")
    private String bukrs;
    @ApiParam(value = "客户编码")
    @JsonProperty("KUNNR")
    private String kunnr;
    @ApiParam(value = "客户名称")
    @JsonProperty("NAME")
    private String name;
    @ApiParam(value = "所属系统")
    @JsonProperty("KDGRP")
    private String kdgrp;
    @ApiParam(value = "所属系统描述")
    @JsonProperty("KTEXT")
    private String ktext;
    @ApiParam(value = "RV单号码")
    @JsonProperty("XBLNR")
    private String xblnr;
    @ApiParam(value = "信贷范围")
    @JsonProperty("KKBER")
    private String kkber;
    @ApiParam(value = "信贷范围的说明")
    @JsonProperty("KKBTX")
    private String kkbtx;
    @JsonDeserialize(using = JsonDateDeserializer.class)
    @ApiParam(value = "RV单记账日期")
    @JsonProperty("JZDAT")
    private Date jzdat;
    @JsonDeserialize(using = JsonDateDeserializer.class)
    @ApiParam(value = "未清凭证记账日期")
    @JsonProperty("BUDAT")
    private Date budat;
    @ApiParam(value = "RV单剩余金额")
    @JsonProperty("WRBTR_RV")
    private BigDecimal wrbtrRv;
    @ApiParam(value = "银行流水金额")
    @JsonProperty("AMOUNT")
    private BigDecimal amount;
    @ApiParam(value = "银行流水号")
    @JsonProperty("BANKREFID")
    private String bankrefid;
    @ApiParam(value = "SAP金税票号")
    @JsonProperty("VATNUM")
    private String vatnum;
    @ApiParam(value = "SAP发票未清金额")
    @JsonProperty("WRBTR_VAT")
    private BigDecimal wrbtrVat;
    @ApiParam(value = "会计年度")
    @JsonProperty("GJAHR")
    private String gjahr;
    @ApiParam(value = "会计凭证编号")
    @JsonProperty("BELNR")
    private String belnr;
    @ApiParam(value = "会计凭证中的行项目数")
    @JsonProperty("BUZEI")
    private String buzei;
    @ApiParam(value = "特殊总帐标识")
    @JsonProperty("UMSKZ")
    private String umskz;
    @ApiParam(value = "项目文本")
    @JsonProperty("SGTXT")
    private String sgtxt;
    @ApiParam(value = "货币码")
    @JsonProperty("WAERS")
    private String waers;
    @JsonDeserialize(using = JsonDateDeserializer.class)
    @ApiParam(value = "开具增值税发票日期")
    @JsonProperty("ZIVDATE")
    private Date zivdate;
    @ApiParam(value = "结算单号-金税相关")
    @JsonProperty("DOC_NO")
    private String docNo;
}
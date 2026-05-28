package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.rfc
 * @className: StacItemOperateC
 * @description: 赊销客户应收清账申请-清账操作bean
 * @author: guofeng5
 * @createAt: 2024-03-13 16:43
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-13 16:43
 * @comments: 赊销客户应收清账申请-清账操作bean
 * @version: V1.0
 */
@Data
public class StacItemOperateC implements Serializable {

    @ApiParam(value = "销售组织")
    @Alias("VKORG")
    private String vkorg;
    @ApiParam(value = "公司代码")
    @Alias("BUKRS")
    private String bukrs;
    @ApiParam(value = "申请单号")
    @Alias("NUM")
    private String num;
    @ApiParam(value = "行号")
    @Alias("SID")
    private String sid;
    @ApiParam(value = "凭证中的过帐日期")
    @Alias("BUDAT")
    private Date budat;
    @ApiParam(value = "客户编号")
    @Alias("KUNNR")
    private String kunnr;
    @ApiParam(value = "RV单号码")
    @Alias("RVCOD")
    private String rvcod;
    @ApiParam(value = "RV单剩余金额")
    @Alias("WRBTR_RV")
    private BigDecimal wrbtrRv;
    @ApiParam(value = "单据类型")
    @Alias("ZTYPE")
    private String ztype;
    @ApiParam(value = "单据类型描述")
    @Alias("ZTTXT")
    private String zttxt;
    @ApiParam(value = "发票号/SAP金税票号/单据号（SAP发票号）")
    @Alias("VATNUM")
    private String vatnum;
    @ApiParam(value = "SAP发票未清金额/单据金额（SAP发票未清金额）")
    @Alias("WRBTR_VAT")
    private BigDecimal wrbtrVat;
    @ApiParam(value = "共享修正金额/客户提供金税票金额")
    @Alias("WRBTR_UPT")
    private BigDecimal wrbtrUpt;
    @ApiParam(value = "财年")
    @Alias("GJAHR")
    private String gjahr;
    @ApiParam(value = "会计凭证号码")
    @Alias("BELNR")
    private String belnr;
    @ApiParam(value = "会计凭证中的行项目数")
    @Alias("BUZEI")
    private String buzei;
    @ApiParam(value = "特别总账标识")
    @Alias("UMSKZ")
    private String umskz;
    @ApiParam(value = "尾差标识(X)")
    @Alias("WCBS")
    private String wcbs;
}
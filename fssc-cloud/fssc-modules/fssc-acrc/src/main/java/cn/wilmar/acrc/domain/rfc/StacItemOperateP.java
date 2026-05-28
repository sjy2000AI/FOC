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
 * @className: StacItemOperateP
 * @description: 赊销客户应收清账申请-记账操作bean
 * @author: guofeng5
 * @createAt: 2024-03-13 16:41
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-13 16:41
 * @comments: 赊销客户应收清账申请-记账操作bean
 * @version: V1.0
 */
@Data
public class StacItemOperateP implements Serializable {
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
    @ApiParam(value = "提交日期")
    @Alias("DATUM")
    private String datum;
    @ApiParam(value = "凭证中的过帐日期")
    @Alias("BUDAT")
    private Date budat;
    @ApiParam(value = "客户编号")
    @Alias("KUNNR")
    private String kunnr;
    @ApiParam(value = "信用控制范围")
    @Alias("KKBER")
    private String kkber;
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
    @ApiParam(value = "单据金额")
    @Alias("WRBTR")
    private BigDecimal wrbtr;
    @ApiParam(value = "SAP发票未清金额/单据金额（SAP发票未清金额）")
    @Alias("WRBTR_VAT")
    private BigDecimal wrbtrVat;
    @ApiParam(value = "共享修正金额/客户提供金税票金额")
    @Alias("WRBTR_UPT")
    private BigDecimal wrbtrUpt;
    @ApiParam(value = "成本中心")
    @Alias("KOSTL")
    private String kostl;
    @ApiParam(value = "大类编号")
    @Alias("DALEI")
    private String dalei;
    @ApiParam(value = "中类编号")
    @Alias("XILEI")
    private String xilei;
    @ApiParam(value = "费用名称")
    @Alias("CNAME")
    private String cname;
    @ApiParam(value = "业务确认事项")
    @Alias("BNAME")
    private String bname;
    @ApiParam(value = "合同费用明细内容")
    @Alias("SNAME")
    private String sname;
    @ApiParam(value = "备注")
    @Alias("REMARK")
    private String remark;
    @ApiParam(value = "尾差标识(X)")
    @Alias("WCBS")
    private String wcbs;
    @ApiParam(value = "货币码")
    @Alias("WAERS")
    private String waers;
}
package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 无法匹配流程行项目显示类
 * @Author: xinpu
 * @Date: 2024-01-18 16:37
 * @Version: v1.0
 **/
@ApiModel(value = "DiffFormMatchDisDto", description = "无法匹配流程行项目显示类")
@ExcelIgnoreUnannotated
@Data
public class DiffFormMatchMatchedDto extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "业务单号")
    private String businessId;

    @ApiModelProperty(value = "行项目编码-一个单据的唯一key")
    private String itemId;

    @ApiModelProperty(value = "对账批次号")
    private String batchNo;

    @ExcelProperty("序号")
    private String itemNumIndex;

    @ApiModelProperty(value = "分组号", notes = "命名规则：F+7分组编码，不够补0")
    @ExcelProperty("分组号")
    private String group;

    @ApiModelProperty(value = "数据来源")
    @ExcelProperty(value = "数据来源")
    private String dataSourceTxt;

    @ApiModelProperty(value = "差异描述")
    @ExcelProperty(value = "差异描述")
    private String diffTxt;

    @ApiModelProperty(value = "客户采购订单号")
    @ExcelProperty("客户采购订单号")
    private String poNo;

    @ApiModelProperty(value = "客户新采购订单号")
    @ExcelProperty("客户新采购订单号")
    private String newPoNo;

    @ApiModelProperty(value = "客户验收单号", notes = "收货号")
    @ExcelProperty("验收单号")
    private String mrNo;

    @ApiModelProperty(value = "销售订单")
    @ExcelProperty("销售订单")
    private String salesOrder;

    @ApiModelProperty(value = "送达方")
    @ExcelProperty("送达方代码")
    private String sendTo;

    @ApiModelProperty(value = "送达方名称")
    @ExcelProperty("送达方名称")
    private String sendToTxt;

    @ApiModelProperty(value = "条码号")
    @ExcelProperty("条码号")
    private String barCode;

    @ApiModelProperty(value = "商品编码")
    @ExcelProperty("商品编码")
    private String goods;

    @ApiModelProperty(value = "物料描述")
    @ExcelProperty("物料描述")
    private String mrtlTxt;

    @ApiModelProperty(value = "物料")
    @ExcelProperty("物料号")
    private String mrtl;

    @ApiModelProperty(value = "对账数量")
    @ExcelProperty(value = "对账数量")
    BigDecimal recosQty;

    @ApiModelProperty(value = "客户对账数量", notes = "对应卖场旧字段amount")
    @ExcelProperty(value = "客户对账数量")
    private BigDecimal docAmt;

    @ApiModelProperty(value = "我司对账数量")
    @ExcelProperty(value = "我司对账数量")
    BigDecimal acctNum;

    @ApiModelProperty(value = "对账单位")
    @ExcelProperty("对账单位")
    private String acctUnit;

    @ApiModelProperty(value = "备注")
    @ExcelProperty("备注")
    private String comments;

    @ApiModelProperty(value = "理货工厂")
    @ExcelProperty("理货工厂")
    private String tallyPlant;

    @ApiModelProperty(value = "理货工厂描述")
    @ExcelProperty("理货工厂描述")
    private String tallyPlantTxt;

    @ApiModelProperty(value = "客户结算数量")
    @ExcelProperty("客户结算数量")
    private BigDecimal sumAmtInbox;

    @ApiModelProperty(value = "销售数量")
    @ExcelProperty("销售数量")
    private BigDecimal salesAmt;

    @ApiModelProperty(value = "销售单位")
    @ExcelProperty("销售单位")
    private String salesUnit;

    @ApiModelProperty(value = "pgi日期")
    @ExcelProperty("PGI日期")
    @DateTimeFormat("yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date pgiDate;

    @ApiModelProperty(value = "提单号")
    @ExcelProperty("提单号")
    private String bolNo;

    @ApiModelProperty(value = "提单行项目")
    @ExcelProperty("提单行项目")
    private String bolItemNo;

    @ApiModelProperty(value = "系统发票")
    @ExcelProperty("系统发票")
    private String sysInvoice;

    @ApiModelProperty(value = "系统发票日期")
    @ExcelProperty("系统发票日期")
    @DateTimeFormat("yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date invoiceDate;

    @ApiModelProperty(value = "规格")
    @ExcelProperty("规格")
    private String spec;

    @ApiModelProperty(value = "厂商编码")
    @ExcelProperty("厂商编码")
    private String cscode;

    @ApiModelProperty(value = "厂商编码描述")
    @ExcelProperty("厂商编码描述")
    private String cstext;

    @ApiModelProperty(value = "匹配原因描述")
    @ExcelProperty("差异原因")
    private String mtchReasonTxt;

    @ApiModelProperty(value = "单据编号/结算单号")
    @ExcelProperty("结算单号")
    private String docNo;
}

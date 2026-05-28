package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 票折自动分摊物料类
 * @Author: xinpu
 * @Date: 2025-01-06 19:03
 * @Version: v1.0
 **/
@ApiModel("票折自动分摊物料类")
@Data
public class BillAutoMrtlDto {
    @ApiModelProperty("物料编码")
    private String mrtl;

    @ApiModelProperty("物料名称")
    private String mrtlTxt;

    @ApiModelProperty("物料税率")
    private BigDecimal tax;

    @ApiModelProperty(value = "折前未税金额")
    private BigDecimal priceBefDiscExtax;

    @ApiModelProperty(value = "折后未税金额")
    private BigDecimal priceAftDiscExtax;

    @ApiModelProperty(value = "折前含税金额")
    private BigDecimal priceBefDisc;

    @ApiModelProperty(value = "折后含税金额")
    private BigDecimal priceAftDisc;

    @ApiModelProperty("分销渠道")
    private String vtweg;

    @ApiModelProperty("分销渠道名称")
    private String vtwegTxt;

    @ApiModelProperty("信贷控制范围-事业部（产线）")
    private String kkber;

    @ApiModelProperty("信贷控制范围名称")
    private String kkberTxt;

    @ApiModelProperty("生产线-产品组")
    private String prodLine;

    @ApiModelProperty("生产线名称")
    private String prodLineTxt;

    @ApiModelProperty("价格组")
    private String priceGrp;

    @ApiModelProperty(value = "是否贸易订单：X对应：02-贸易厂编；空时：01-正常厂编")
    private String mydd;

    @ApiModelProperty("币种")
    private String currency;

    @ApiModelProperty("厂编编码")
    private String csCode;

    @ApiModelProperty("厂编描述")
    private String csText;

    @ApiModelProperty("对账批次的对账金额-分摊过程中不可变，所有我司物料汇总金额")
    private BigDecimal batchAmount;

    @ApiModelProperty("对账批次的待分摊金额，根据分摊配置计算逻辑 = 收退货物料金额 - 下限金额")
    private BigDecimal batchHandleAmount;

    @ApiModelProperty("毛利待分摊金额-分摊过程中不可变")
    private BigDecimal grossHandleAmount;

    @ApiModelProperty("可分摊金额")
    private BigDecimal handleAmount;

    @ApiModelProperty("已分摊金额：sum（费用金额 * -1)")
    private BigDecimal usedAmount;

    @ApiModelProperty("归属项目组")
    private String projectGroup;

    @ApiModelProperty("归属项目组描述")
    private String projectGroupTxt;

//    @ApiModelProperty("产线")
//    private String productLine;
//
//    @ApiModelProperty("产线描述")
//    private String productLineTxt;

    @ApiModelProperty("税率排序号")
    private int taxSortNum;

    // 前端独有自动
    @ApiModelProperty("对账批次号")
    private String batchNo;

    @ApiModelProperty(value = "行项目编码-批次号&物料编码")
    private String itemId;

    //物料对账收退金额 sum(acct_amt)
    @ApiModelProperty(value = "金额")
    private BigDecimal acctAmt;

    @ApiModelProperty(value = "借贷项金额")
    private BigDecimal loanAmt;

    @ApiModelProperty("对账批次可分摊总额")
    private BigDecimal origUsableAmt;

    @ApiModelProperty("占用上限金额")
    private BigDecimal upperLimitAmount;

    @ApiModelProperty("预留下限金额")
    private BigDecimal lowerLimitAmount;

    @ApiModelProperty("提单号")
    private String vbeln;

    @ApiModelProperty("提单号行项目")
    private String posnr;

    @ApiModelProperty("系统发票号")
    private String invoiceNo;

    @ApiModelProperty(value = "开票类型")
    private String invoiceType;

    @ApiModelProperty("扣点率")
    private BigDecimal deductPoint;

    @ApiModelProperty("物料中类编码")
    private String xilei;

    @ApiModelProperty("物料中类描述")
    private String xileiTxt;

    @ApiModelProperty("物料产线编码")
    private String mrtlLine;

    @ApiModelProperty("物料产线描述")
    private String mrtlLineTxt;
}
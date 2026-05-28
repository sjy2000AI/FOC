package cn.wilmar.acrc.domain.dto;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 物料分摊查询结果数据类
 * @Author: zhoum
 * @Date: 2024年12月13日 14:25
 * @Version: v1.0
 **/
@ApiModel(value = "MrtlAllocDTO",description = "物料分摊查询结果数据类")
@Data
public class MrtlAllocDTO implements Serializable{
    @ApiModelProperty("对账批次号")
    @NotBlank(message = "对账批次号不能为空")
    private String batchNo;
    @ApiModelProperty(value = "行项目编码-批次号&物料编码")
    private String itemId;
    @ApiModelProperty("物料号")
    private String mrtl;
    @ApiModelProperty("物料描述")
    private String mrtlTxt;
    @ApiModelProperty("税率")
    private BigDecimal tax;
    //物料对账收退金额 sum(acct_amt)
    @ApiModelProperty(value = "金额")
    private BigDecimal acctAmt;
    @ApiModelProperty(value = "借贷项金额")
    private BigDecimal loanAmt;
    @ApiModelProperty("对账金额")
    private BigDecimal batchAmount;
    @ApiModelProperty("归属项目组")
    private String projectGroup;
    @ApiModelProperty("归属项目组描述")
    private String projectGroupTxt;
    @ApiModelProperty("产线")
    private String productLine;
    @ApiModelProperty("产线描述")
    private String productLineTxt;
    @ApiModelProperty("剩余可分摊金额")
    private BigDecimal handleAmount;
    @ApiModelProperty("对账批次可分摊总额")
    private BigDecimal origUsableAmt;
    @ApiModelProperty("剩余可用毛利")
    private BigDecimal grossHandleAmount;
    @ApiModelProperty("占用上限金额")
    private BigDecimal upperLimitAmount;
    @ApiModelProperty("预留下限金额")
    private BigDecimal lowerLimitAmount;
    @ApiModelProperty("票折已分摊金额")
    private BigDecimal usedAmount;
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
    @ApiModelProperty("厂编")
    private String cscode;
    @ApiModelProperty("物料中类编码")
    private String xilei;
    @ApiModelProperty("物料中类描述")
    private String xileiTxt;
    // 增加借贷项需要的字段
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
    @ApiModelProperty("币种")
    private String currency;
    @ApiModelProperty("厂编描述")
    private String csText;
    @ApiModelProperty("价格组")
    private String priceGrp;
    @ApiModelProperty(value = "是否贸易订单：X对应：02-贸易厂编；空时：01-正常厂编")
    private String mydd;
    @ApiModelProperty("开票日期")
    private Date invoiceDate;
    @ApiModelProperty("开票数量")
    private BigDecimal invoiceNum;
    @ApiModelProperty("单位")
    private String unit;
    @ApiModelProperty("发票行项目")
    private String invoiceItem;
    @ApiModelProperty("送达方")
    private String sendTo;
    @ApiModelProperty("全电VAT号码")
    private String vatNum;
    @ApiModelProperty("发票批号")
    private String zno2;
    @ApiModelProperty("开具增值税发票日期")
    private Date zivDate;
    @ApiModelProperty("K605，Y605折扣单价")
    private BigDecimal discount605;
    @ApiModelProperty("税率排序号")
    private int taxSortNum;

    @Serial
    private static final long serialVersionUID = 1L;
}

package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 红字发票冲销明细表
 * @author xinpu
 * @TableName stac_form_credit_invoice_reversal
 */
@ApiModel(value = "StacFormCreditInvoiceReversal", description = "红字发票冲销明细表")
@TableName(value = "stac_form_credit_invoice_reversal")
@Data
@EqualsAndHashCode(callSuper = false)
public class StacFormCreditInvoiceReversal extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("id-主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("单据号")
    @Excel(name = "单据号")
    private String businessId;

    @ApiModelProperty("行项目编码")
    @Excel(name = "行项目编码")
    private Integer itemNum;

    @ApiModelProperty("物料号")
    @Excel(name = "物料号")
    private String mrtl;

    @ApiModelProperty("物料描述")
    @Excel(name = "物料描述")
    private String mrtlTxt;

    @ApiModelProperty("本次红冲金额")
    @Excel(name = "本次红冲金额")
    private BigDecimal currAmount;

    @ApiModelProperty("蓝字发票号")
    @Excel(name = "蓝字发票号")
    private String originalInvoice;

    @ApiModelProperty("红字确认单编号")
    @Excel(name = "红字确认单编号")
    private String confirmationCode;

    @ApiModelProperty("红字确认单返回消息")
    @Excel(name = "红字确认单返回消息")
    private String confirmationMsg;

    @ApiModelProperty("红字确认单状态")
    @Excel(name = "红字确认单状态")
    private String confirmationStatus;

    @ApiModelProperty("返回消息")
    @Excel(name = "返回消息")
    private String invoiceMsg;

    @ApiModelProperty("红字发票号")
    @Excel(name = "红字发票号")
    private String creditInvoice;

    @ApiModelProperty("税率")
    @Excel(name = "税率")
    private BigDecimal tax;

    @ApiModelProperty("送达方")
    @Excel(name = "送达方")
    private String sendTo;

    @ApiModelProperty("事业部")
    @Excel(name = "事业部")
    private String bu;

    @ApiModelProperty("分销渠道")
    @Excel(name = "分销渠道")
    private String vtweg;

    @ApiModelProperty("分销渠道名称")
    @Excel(name = "分销渠道名称")
    private String vtwegTxt;

    @ApiModelProperty("信贷控制范围-事业部（产线）")
    @Excel(name = "信贷控制范围-事业部（产线）")
    private String kkber;

    @ApiModelProperty("信贷控制范围名称")
    @Excel(name = "信贷控制范围名称")
    private String kkberTxt;

    @ApiModelProperty("生产线-产品组")
    @Excel(name = "生产线-产品组")
    private String prodLine;

    @ApiModelProperty("生产线名称")
    @Excel(name = "生产线名称")
    private String prodLineTxt;

    @ApiModelProperty("厂编编码")
    @Excel(name = "厂编编码")
    private String csCode;

    @ApiModelProperty("厂编描述")
    @Excel(name = "厂编描述")
    private String csText;

    @ApiModelProperty("厂编财年")
    @Excel(name = "厂编财年")
    private String csYear;

    @ApiModelProperty("厂编类型：01-正常厂编；02-贸易厂编")
    @Excel(name = "厂编类型")
    private String csType;

    @ApiModelProperty("订单渠道-价格组(客户)")
    @Excel(name = "订单渠道-价格组(客户)")
    private String orderChannel;
    
    @ApiModelProperty("系统发票")
    @Excel(name = "系统发票")
    private String sysInvoice;
    
    @ApiModelProperty("系统发票行项目")
    @Excel(name = "系统发票行项目")
    private String invoiceItem;
}
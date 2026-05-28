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
import java.util.Date;

/**
 * 红字发票订单明细表（借项信息）
 * @author xinpu
 * @TableName stac_form_credit_invoice_loan
 */
@ApiModel(value = "StacFormCreditInvoiceLoan", description = "红字发票订单明细表（借项信息）")
@TableName(value ="stac_form_credit_invoice_loan")
@Data
@EqualsAndHashCode(callSuper = false)
public class StacFormCreditInvoiceLoan extends BaseEntity implements Serializable {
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
    
    @ApiModelProperty("业务原因")
    @Excel(name = "业务原因")
    private String busiReason;
    
    @ApiModelProperty("业务原因描述")
    @Excel(name = "业务原因描述")
    private String busiReasonTxt;
    
    @ApiModelProperty("sap订单原因")
    @Excel(name = "sap订单原因")
    private String orderReason;
    
    @ApiModelProperty("sap订单原因描述")
    @Excel(name = "sap订单原因描述")
    private String orderReasonTxt;
    
    @ApiModelProperty("折后含税金额")
    @Excel(name = "折后含税金额")
    private BigDecimal priceAftDisc;
    
    @ApiModelProperty("送达方编码")
    @Excel(name = "送达方编码")
    private String sendTo;
    
    @ApiModelProperty("扣点")
    @Excel(name = "扣点")
    private BigDecimal deductPoint;
    
    @ApiModelProperty("订单类型")
    @Excel(name = "订单类型")
    private String orderType;
    
    @ApiModelProperty("合同条款编号")
    @Excel(name = "合同条款编号")
    private String contractTermsId;
    
    @ApiModelProperty("合同条款附加编号")
    @Excel(name = "合同条款附加编号")
    private String contractTermsSubId;
    
    @ApiModelProperty("内部审批单号")
    @Excel(name = "内部审批单号")
    private String contractOrderId;
    
    @ApiModelProperty("币种")
    @Excel(name = "币种")
    private String currency;
    
    @ApiModelProperty("数量")
    @Excel(name = "数量")
    private BigDecimal num;
    
    @ApiModelProperty("折前含税金额")
    @Excel(name = "折前含税金额")
    private BigDecimal priceBefDisc;
    
    @ApiModelProperty("折后含税单价")
    @Excel(name = "折后含税单价")
    private BigDecimal unitPriceAftDisc;
    
    @ApiModelProperty("折前含税单价")
    @Excel(name = "折前含税单价")
    private BigDecimal unitPriceBefDisc;
    
    @ApiModelProperty("厂编编码")
    @Excel(name = "厂编编码")
    private String csCode;
    
    @ApiModelProperty("厂编财年")
    @Excel(name = "厂编财年")
    private String csYear;
    
    @ApiModelProperty("厂编类型")
    @Excel(name = "厂编类型")
    private String csType;
    
    @ApiModelProperty("厂编描述")
    @Excel(name = "厂编描述")
    private String csText;
    
    @ApiModelProperty("税率")
    @Excel(name = "税率")
    private BigDecimal tax;
    
    @ApiModelProperty("税金")
    @Excel(name = "税金")
    private BigDecimal taxAmount;
    
    @ApiModelProperty("收入回调（未税金额）")
    @Excel(name = "收入回调（未税金额）")
    private BigDecimal pretaxrevenue;
    
    @ApiModelProperty("物料中类")
    @Excel(name = "物料中类")
    private String mrtlMidClss;
    
    @ApiModelProperty("品牌")
    @Excel(name = "品牌")
    private String brand;
    
    @ApiModelProperty("品种")
    @Excel(name = "品种")
    private String category;
    
    @ApiModelProperty("产线")
    @Excel(name = "产线")
    private String prodLine;
    
    @ApiModelProperty("费用类型")
    @Excel(name = "费用类型")
    private String costType;
    
    @ApiModelProperty("发票清账凭证")
    @Excel(name = "发票清账凭证")
    private String qzBelnr;
    
    @ApiModelProperty("发票清账凭证处理消息")
    @Excel(name = "发票清账凭证处理消息")
    private String qzMsg;

    // 借贷项数据，取自：diff_form_loan
    @ApiModelProperty("价格组(客户)")
    @TableField(exist = false)
    @Excel(name = "价格组(客户)")
    private String priceGrp;
    
    @ApiModelProperty("借贷项凭证号")
    @TableField(exist = false)
    @Excel(name = "借贷项凭证号")
    private String yhsoVbeln;
    
    @ApiModelProperty("借贷项凭证日期")
    @TableField(exist = false)
    @Excel(name = "借贷项凭证日期", dateFormat = "yyyy-MM-dd")
    private Date vbelnDate;
    
    @ApiModelProperty("借贷项凭证处理消息")
    @TableField(exist = false)
    @Excel(name = "借贷项凭证处理消息")
    private String yhsoMessage;
    
    @ApiModelProperty("开票凭证号")
    @TableField(exist = false)
    @Excel(name = "开票凭证号")
    private String vf01Invoice;

    @ApiModelProperty("开票凭证日期")
    @TableField(exist = false)
    @Excel(name = "开票凭证日期", dateFormat = "yyyy-MM-dd")
    private Date budat;
    
    @ApiModelProperty("开票凭证处理消息")
    @TableField(exist = false)
    @Excel(name = "开票凭证处理消息")
    private String vf01InvoiceMsg;
}
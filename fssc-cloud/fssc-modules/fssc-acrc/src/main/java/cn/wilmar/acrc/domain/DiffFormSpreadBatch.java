package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * @Description: 价差流程原始数据表
 * @Author: xinpu
 * @Date: 2024-01-22 17:26
 * @Version: v1.0
 **/
@ApiModel(value = "DiffFormSpreadBatch", description = "价差流程原始数据表")
@TableName(value ="diff_form_spread_batch")
@EqualsAndHashCode(callSuper = true)
@Data
public class DiffFormSpreadBatch extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value= "序号")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value= "业务单号")
    private String businessId;

    @ApiModelProperty(value= "对账批次号")
    @NotBlank(message = "{batchNo}{canNotEmpty}")
    private String batchNo;

    @ApiModelProperty(name = "对账批次ID", notes = "业务主键")
    @Excel(name = "对账批次ID")
    @TableField(fill = FieldFill.INSERT)
    private Long batchId;

    @ApiModelProperty(name = "数据类型", notes = "0-我方数据，1-卖场数据")
    @TableField(fill = FieldFill.INSERT)
    private int dataType;

    @ApiModelProperty(value= "分组编码")
    private Integer groupNo;

    @ApiModelProperty(value= "分组号")
    private String groupId;

    @ApiModelProperty(value= "分销渠道")
    private String vtweg;

    @ApiModelProperty(value= "分销渠道名称")
    private String vtwegTxt;

    @ApiModelProperty(value= "信贷控制范围-事业部（产线）")
    private String kkber;

    @ApiModelProperty(value= "信贷控制范围名称")
    private String kkberTxt;

    @ApiModelProperty(value= "生产线-产品组")
    private String prodLine;

    @ApiModelProperty(value= "生产线名称")
    private String prodLineTxt;

    @ApiModelProperty(value= "系统发票")
    private String sysInvoice;

    @ApiModelProperty(value= "发票行项目")
    private String invoiceItem;

    @ApiModelProperty(value= "开票类型")
    private String invoiceType;

    @ApiModelProperty(value= "商联流水号")
    private String slNo;

    @ApiModelProperty(value= "匹配key")
    private String mtchKey;

    @ApiModelProperty(value= "匹配状态：w-未匹配;s-已匹配，e-已取消")
    private String matchState;

    @ApiModelProperty(value= "差异数量")
    private BigDecimal diffAmt;

    @ApiModelProperty(value= "客户代码（售达方）")
    private String cust;

    @ApiModelProperty(value= "客户名称")
    private String custTxt;

    @ApiModelProperty(value= "送达方")
    private String sendTo;

    @ApiModelProperty(value= "送达方名称")
    private String sendToTxt;

    @ApiModelProperty(value= "门店")
    private String store;

    @ApiModelProperty(value= "客户采购订单号")
    private String poNo;

    @ApiModelProperty(value= "客户新采购订单号")
    private String newPoNo;

    @ApiModelProperty(value= "销售订单")
    private String salesOrder;

    @ApiModelProperty(value = "销售订单行项目")
    private String salesOrderItem;

    @ApiModelProperty(value= "提单号")
    private String bolNo;

    @ApiModelProperty(value= "提单行项目号")
    private String bolNoItem;

    @ApiModelProperty(value= "收货号")
    private String mrNo;

    @ApiModelProperty(value= "单据编号，结算单号")
    private String docNo;

    @ApiModelProperty(value= "物料")
    private String mrtl;

    @ApiModelProperty(value= "物料描述")
    private String mrtlTxt;

    @ApiModelProperty(value= "物料中类代码")
    private String mrtlClassCode;

    @ApiModelProperty(value= "物料中类")
    private String mrtlClass;

    @ApiModelProperty(value= "商品编码")
    private String goods;

    @ApiModelProperty(value= "条码号")
    private String barCode;

    @ApiModelProperty(value= "销售单位")
    private String salesUnit;

    @ApiModelProperty(value= "销售数量")
    private BigDecimal salesAmt;

    @ApiModelProperty(value= "对账单位")
    private String batchUnit;

    @ApiModelProperty(value= "对账数量")
    private BigDecimal batchAmt;

    @ApiModelProperty(value= "规格")
    private String spec;

    @ApiModelProperty(value = "箱数")
    private BigDecimal boxNum;

    @ApiModelProperty(value = "吨数")
    private BigDecimal tonNum;

    @ApiModelProperty(value = "最小包装单位数量")
    private BigDecimal minUnitNum;

    @ApiModelProperty(value = "提单单位数量")
    private BigDecimal bolUnitNum;

    @ApiModelProperty(value= "吨数")
    private BigDecimal tonAmt;

    @ApiModelProperty(value= "重量单位")
    private String unit;

    @ApiModelProperty(value= "税率")
    private BigDecimal tax;

    @ApiModelProperty(value= "sap扣点比例")
    private BigDecimal deductPoint;

    @ApiModelProperty(value= "折扣金额")
    private BigDecimal discountAmount;

    @ApiModelProperty(value= "含税单价")
    private BigDecimal unitPrice;

    @ApiModelProperty(value= "币种")
    private String currency;

    @ApiModelProperty(value= "装运类型")
    private String shipType;

    @ApiModelProperty(value= "装运条件")
    private String shipCond;

    @ApiModelProperty(value= "价格组(客户)")
    private String priceGrp;

    @ApiModelProperty(value= "工厂-发货工厂编码")
    private String plant;

    @ApiModelProperty(value= "装运点/接收点")
    private String shipPoint;

    @ApiModelProperty(value= "国际贸易条款 (部分1)")
    private String incoterms1;

    @ApiModelProperty(value= "pgi日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date pgiDate;

    @ApiModelProperty(value= "zdf日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date zdfDate;

    @ApiModelProperty(value= "收退货日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date rrDate;

    @ApiModelProperty(value= "开票日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date invoiceDate;

    @ApiModelProperty(value= "折前未税金额")
    private BigDecimal priceBefDiscExtax;

    @ApiModelProperty(value= "折后未税金额")
    private BigDecimal priceAftDiscExtax;

    @ApiModelProperty(value= "折前含税金额")
    private BigDecimal priceBefDisc;

    @ApiModelProperty(value= "折后含税金额")
    private BigDecimal priceAftDisc;

    @ApiModelProperty(value= "厂商编码")
    private String cscode;

    @ApiModelProperty(value= "厂商编码描述")
    private String cstext;

    @ApiModelProperty(value= "是否贸易订单：X对应：02-贸易厂编；空时：01-正常厂编")
    private String mydd;

    @ApiModelProperty(value= "数量")
    private BigDecimal docAmt;

    @ApiModelProperty(value= "匹配原因")
    private String mtchReason;

    @ApiModelProperty(value= "备注")
    private String comments;

    @ApiModelProperty(value = "数据类型标识 TZ-调整单 TH-退货")
    private String dataTypeFlag;

    @ApiModelProperty(value = "外包装单位数量")
    private BigDecimal packUnitNum;

    @ApiModelProperty(value = "在凭证中的条件单位")
    private String kmein;

    @ApiModelProperty(value = "折扣金额转换系数")
    private BigDecimal convertFactor;

    @ApiModelProperty(value = "折扣金额转换系数")
    private BigDecimal acctConvertFactor;
}
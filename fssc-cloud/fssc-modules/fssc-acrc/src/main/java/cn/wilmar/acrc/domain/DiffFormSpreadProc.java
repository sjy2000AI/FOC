package cn.wilmar.acrc.domain;

import cn.wilmar.diff.api.domain.MdmKmisPs;
import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Description: 价差流程业务数据表
 * @Author: xinpu
 * @Date: 2024-01-22 17:42
 * @Version: v1.0
 **/
@ApiModel(value = "DiffFormSpreadProc", description = "价差流程业务数据表")
@TableName(value = "diff_form_spread_proc")
@Data
public class DiffFormSpreadProc extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @Excel(name = "序号")
    @TableField(exist = false)
    private int itemNum;

    @ApiModelProperty(value = "分组号", notes = "命名规则：F+7分组编码，不够补0")
    @Excel(name = "分组号")
    @TableField(exist = false)
    private String group;

    @ApiModelProperty(value = "自定义合并单元格字段=物料")
    @TableField(exist = false)
    private String customQuantityId;

    @ApiModelProperty(value = "序号")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "业务单号")
    private String businessId;

    @ApiModelProperty(value = "对账批次号")
    private String batchNo;

    @ApiModelProperty(value = "分组编码")
    private Integer groupNo;

    @ApiModelProperty(value = "分组号，命名规则：F+6分组编码，不够补0")
    private String groupId;

    @ApiModelProperty(value = "物料号")
    @Excel(name = "物料号")
    private String mrtl;

    @ApiModelProperty(value = "物料描述")
    @Excel(name = "物料描述")
    private String mrtlTxt;

    @ApiModelProperty(value = "定价参考物料编码")
    @Excel(name = "定价参考物料编码")
    private String pmatnr;

    @ApiModelProperty(value = "提单单位")
    @Excel(name = "提单单位")
    private String salesUnit;

    @ApiModelProperty(value = "提单数量")
    @Excel(name = "提单数量", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal salesAmt;

    @ApiModelProperty(value = "对账单位")
    @Excel(name = "对账单位")
    private String batchUnit;

    @ApiModelProperty(value = "对账数量")
    @Excel(name = "对账数量", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal num;

    @ApiModelProperty(value = "分销渠道")
    private String vtweg;

    @ApiModelProperty(value = "分销渠道名称")
    private String vtwegTxt;

    @ApiModelProperty(value = "信贷控制范围-事业部（产线）")
    private String kkber;

    @ApiModelProperty(value = "信贷控制范围名称")
    private String kkberTxt;

    @ApiModelProperty(value = "客户单价(对账)")
    @Excel(name = "客户单价(对账)", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal storeUnitPrice;

    @ApiModelProperty(value = "客户单价(箱)")
    @Excel(name = "客户单价(箱)", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal storeUnitBprice;

    @ApiModelProperty(value = "客户结算金额")
    @Excel(name = "客户结算金额", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal storeAmount;

    @ApiModelProperty(value = "我司单价-对账")
    @Excel(name = "我司单价(对账)", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal unitPrice;

    @ApiModelProperty(value = "我司单价-箱")
    @Excel(name = "我司单价(箱)", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal unitBprice;

    @ApiModelProperty(value = "我司总价")
    @Excel(name = "我司总价", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal totalPrice;

    @ApiModelProperty(value = "金额差-对账金额")
    @Excel(name = "金额差(对账)", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal diffAmount;

    @ApiModelProperty(value = "金额差-折前含税")
    @Excel(name = "金额差(折前含税)", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal diffBefAmount;

    @ApiModelProperty(value = "金额差-折后含税")
    @Excel(name = "金额差(折后含税)", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal diffAftAmount;

    @ApiModelProperty(value = "单价差折前含税（对账）")
    @Excel(name = "单价差-折前含税（对账）", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal diffUnitPrice;

    @ApiModelProperty(value = "单价差折前含税（箱）")
    @Excel(name = "单价差-折前含税（箱）", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal diffUnitBprice;

    @ApiModelProperty(value = "单价差占比（%）")
    @Excel(name = "单价差占比（%）", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal persentDup;

    @ApiModelProperty(value = "差异承担方编码")
    @Excel(name = "差异承担方", innerTargetAttr = "bearerTxt")
    private String bearer;

    @ApiModelProperty(value = "差异承担方")
    @TableField(exist = false)
    private String bearerTxt;

    @ApiModelProperty(value = "业务原因编码")
    @Excel(name = "业务原因")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String busiReason;

    @ApiModelProperty(value = "业务原因描述")
    @Excel(name = "业务原因描述")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String busiReasonTxt;

    @ApiModelProperty(value = "SAP订单原因")
    @Excel(name = "订单原因")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String orderReason;

    @ApiModelProperty(value = "SAP订单原因描述")
    @Excel(name = "订单原因描述")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String orderReasonTxt;

    @ApiModelProperty(value = "差异原因编码")
    @Excel(name = "差异原因", innerTargetAttr = "diffReasonTxt")
    private String diffReason;

    @ApiModelProperty(value = "差异原因")
    @TableField(exist = false)
    private String diffReasonTxt;

    @ApiModelProperty(value = "是否必须关联价策标识：0-不关联，1-必须关联")
    private Integer rppiFlag;

    @ApiModelProperty(value = "是否必须关联价策")
    @Excel(name = "是否必须关联价策")
    @TableField(exist = false)
    private String rppiFlagTxt;

    @ApiModelProperty(value = "是否尾差标识：0-非尾差，1-尾差")
    private Integer tailFlag;

    @ApiModelProperty(value = "是否尾差")
    @Excel(name = "是否尾差")
    @TableField(exist = false)
    private String tailFlagTxt;

    // 借贷项数据-借贷项数据表
    @ApiModelProperty(value = "借贷项sap凭证号")
    @Excel(name = "借贷项凭证号")
    @TableField(exist = false)
    private String yhsoVbeln;

    @ApiModelProperty(value = "借贷项凭证日期")
    @Excel(name = "借贷项凭证日期", width = 30, dateFormat = "yyyy-MM-dd")
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date vbelnDate;

    @ApiModelProperty(value = "开票凭证号")
    @Excel(name = "开票凭证号")
    @TableField(exist = false)
    private String vf01Invoice;

    @ApiModelProperty(value = "开票凭证日期")
    @Excel(name = "开票凭证日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(exist = false)
    private Date vf01InvoiceDate;

    @ApiModelProperty(value = "借贷项凭证处理消息")
    @Excel(name = "借贷项凭证处理消息")
    @TableField(exist = false)
    private String yhsoMessage;

    @ApiModelProperty(value = "开票凭证处理消息")
    @Excel(name = "开票凭证处理消息")
    @TableField(exist = false)
    private String vf01InvoiceMsg;

    @ApiModelProperty(value = "销售订单")
    @Excel(name = "销售订单")
    private String salesOrder;

    @ApiModelProperty(value = "销售订单行项目")
    private String salesOrderItem;

    @ApiModelProperty(value = "提单号")
    @Excel(name = "提单号")
    private String bolNo;

    @ApiModelProperty(value = "系统发票")
    @Excel(name = "系统发票")
    private String sysInvoice;

    @ApiModelProperty(value = "发票行项目")
    @Excel(name = "系统发票行项目")
    private String invoiceItem;

    @ApiModelProperty(value = "开票类型")
    private String invoiceType;

    @ApiModelProperty(value = "厂商编码")
    @Excel(name = "厂商编码")
    private String cscode;

    @ApiModelProperty(value = "厂商编码描述")
    @Excel(name = "厂商编码描述")
    private String cstext;

    @ApiModelProperty(value = "是否贸易订单：X对应：02-贸易厂编；空时：01-正常厂编")
    @Excel(name = "是否贸易订单")
    private String mydd;

    @ApiModelProperty(value = "对账金额，借贷项分摊差异金额用")
    private BigDecimal batchAmount;

    @ApiModelProperty(value = "折前含税金额，借贷项用")
    private BigDecimal priceBefDisc;

    @ApiModelProperty(value = "币种")
    private String currency;

    @ApiModelProperty(value = "sap扣点比例")
    @Excel(name = "SAP扣点比例（%）", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal deductPoint;

    @ApiModelProperty(value = "折扣金额")
    @Excel(name = "SAP扣点金额", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal discountAmount;

    @ApiModelProperty(value = "税率")
    @Excel(name = "SAP税率（%）", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal tax;

    @ApiModelProperty(value = "生产线-产品组")
    @Excel(name = "生产线")
    private String prodLine;

    @ApiModelProperty(value = "生产线名称")
    @Excel(name = "生产线描述")
    private String prodLineTxt;

    @ApiModelProperty(value = "物料中类代码")
    @Excel(name = "物料中类代码")
    private String mrtlClassCode;

    @ApiModelProperty(value = "物料中类名称")
    @Excel(name = "物料中类名称")
    private String mrtlClass;

    @ApiModelProperty(value = "送达方")
    private String sendTo;

    @ApiModelProperty(value = "装运类型")
    private String shipType;

    @ApiModelProperty(value = "装运条件")
    private String shipCond;

    @ApiModelProperty(value = "价格组(客户)")
    private String priceGrp;

    @ApiModelProperty(value = "工厂")
    private String plant;

    @ApiModelProperty(value = "装运点/接收点")
    private String shipPoint;

    @ApiModelProperty(value = "国际贸易条款 (部分1)")
    private String incoterms1;

    @ApiModelProperty(value = "修正系统发票")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    @Excel(name = "修正系统发票")
    private String updateSysInvoice;

    @ApiModelProperty(value = "修正发票行项目")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    @Excel(name = "修正发票行项目")
    private String updateInvoiceItem;

    @ApiModelProperty(value = "错误消息")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String errorMsg;

    @ApiModelProperty(value = "数据类型标识 TZ-调整单 TH-退货")
    private String dataTypeFlag;

    @ApiModelProperty(value = "条码号")
    @Excel(name = "条码号")
    private String barCode;

    @ApiModelProperty(value = "商品编码")
    @Excel(name = "商品编码")
    private String goods;

    @ApiModelProperty(value = "我司单价(外包装)")
    @Excel(name = "我司单价(外包装)")
    private BigDecimal packUnitPrice;

    @ApiModelProperty(value = "客户单价(外包装)")
    @Excel(name = "客户单价(外包装)")
    private BigDecimal mktPackUnitPrice;

    @ApiModelProperty(value = "单价差-折前含税(外包装)")
    @Excel(name = "单价差-折前含税(外包装)")
    private BigDecimal diffPackUnitPrice;

    @ApiModelProperty(value = "我司总价-折前含税")
    private BigDecimal totalPricePbd;

    @ApiModelProperty(value = "借贷项金额-折前含税")
    private BigDecimal loanAmountPbd;

    @ApiModelProperty(value = "折扣金额转换系数")
    private BigDecimal convertFactor;

    @ApiModelProperty(value = "折扣金额转换系数")
    private BigDecimal acctConvertFactor;

    @ApiModelProperty(value= "价策单号")
    @Excel(name = "价策单号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String priceNo;
    
    @ApiModelProperty(value= "订单创建日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date salesOrderDate;

    @ApiModelProperty(value= "合并后的：订单创建日期，按：分组编码+物料号维度合并，多个用用“;”隔开，前端显示用")
    @Excel(name = "销售订单日期")
    @TableField(exist = false)
    private String mergeSalesOrderDate;
    
    @ApiModelProperty(value= "单价差(对账)， 计算公式：金额差(对账)/对账数量")
    @Excel(name = "单价差(对账)", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal diffPrice;

    @ApiModelProperty(value= "总数量(外包装单位)")
    @Excel(name = "总数量(外包装单位)", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal sumNumPackUnit;

    @ApiModelProperty(value = "客户单价折前含税-外包装单位")
    @Excel(name = "客户单价折前含税-外包装单位")
    private BigDecimal mktPackUnitPricePbd;
    
    @ApiModelProperty(value= "合并后订单创建日期清单，按：分组编码+物料号维度合并")
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private List<Date> salesOrderDateList;
    
    @ApiModelProperty(value= "已关联的价策数据，一行只能关联一行价策数据，可为空")
    @TableField(exist = false)
    private DiffFormSpreadRppi rppi;

    @ApiModelProperty(value= "待关联的价策数据，一行只能关联一行价策数据，为空时不处理，不为空时转换关联价策数据")
    @TableField(exist = false)
    private MdmKmisPs mdmkmisPs;
}

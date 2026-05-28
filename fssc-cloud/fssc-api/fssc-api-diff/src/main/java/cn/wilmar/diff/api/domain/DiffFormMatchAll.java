package cn.wilmar.diff.api.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 无法匹配流程-对账平台推送数据
 * @Author: xinpu
 * @Date: 2024-01-03 16:21
 * @Version: v1.0
 **/
@ApiModel(value = "DiffFormMatchAll", description = "无法匹配流程-对账平台推送数据")
@TableName(value = "diff_form_match_all")
@Data
public class DiffFormMatchAll extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "序号", notes = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "业务单号")
    @Excel(name = "业务单号")
    @TableField(fill = FieldFill.INSERT)
    private String businessId;

    @ApiModelProperty(value = "对账批次号", required = true)
    @Excel(name = "对账批次号")
    @NotBlank(message = "{batchNo}{canNotEmpty}")
    @TableField(fill = FieldFill.INSERT)
    private String batchNo;

    @ApiModelProperty(value = "对账批次ID", required = true)
    @Excel(name = "对账批次ID")
    @Positive(message = "{batchId}{mustPositive}")
    @TableField(fill = FieldFill.INSERT)
    private Long batchId;

    @ApiModelProperty(value = "数据类型", notes = "0-我方数据，1-卖场数据", required = true)
    @Excel(name = "数据类型")
    @Positive(message = "{dataType}{mustPositive}")
    @TableField(fill = FieldFill.INSERT)
    private int dataType;

    @ApiModelProperty(value = "系统发票")
    @Excel(name = "系统发票")
    private String sysInvoice;

    @ApiModelProperty(value = "发票行项目")
    @Excel(name = "发票行项目")
    private String invoiceItem;

    @ApiModelProperty(value = "商联流水号")
    @Excel(name = "商联流水号")
    private String slNo;

    @ApiModelProperty(value = "匹配key")
    @Excel(name = "匹配key")
    private String mtchKey;

    @ApiModelProperty(value = "匹配状态", notes = "w-未匹配;s-已匹配，e-已取消，d-标记删除")
    @Excel(name = "匹配状态")
    private String matchState;

    @ApiModelProperty(value = "理货状态")
    @Excel(name = "理货状态")
    private String tallyStatus;

    @ApiModelProperty(value = "差异数量")
    @Excel(name = "差异数量")
    private BigDecimal diffAmt;

    @ApiModelProperty(value = "客户代码", notes = "售达方", required = true)
    @Excel(name = "客户代码")
    @NotBlank(message = "{kunnr}{error.isNull}")
    private String cust;

    @ApiModelProperty(value = "客户名称")
    @Excel(name = "客户名称")
    private String custTxt;

    @ApiModelProperty(value = "送达方")
    @Excel(name = "送达方")
    private String sendTo;

    @ApiModelProperty(value = "送达方名称")
    @Excel(name = "送达方名称")
    private String sendToTxt;

    @ApiModelProperty(value = "门店")
    @Excel(name = "门店")
    private String store;

    @ApiModelProperty(value = "客户采购订单号")
    @Excel(name = "客户采购订单号")
    private String poNo;

    @ApiModelProperty(value = "客户新采购订单号")
    @Excel(name = "客户新采购订单号")
    private String newPoNo;

    @ApiModelProperty(value = "销售订单")
    @Excel(name = "销售订单")
    private String salesOrder;

    @ApiModelProperty(value = "提单号")
    @Excel(name = "提单号")
    private String bolNo;

    @ApiModelProperty(value = "提单行项目号")
    @Excel(name = "提单行项目号")
    private String bolNoItem;

    @ApiModelProperty(value = "收货号")
    @Excel(name = "收货号")
    private String mrNo;

    @ApiModelProperty(value = "结算单号")
    @Excel(name = "结算单号")
    private String docNo;

    @ApiModelProperty(value = "物料")
    @Excel(name = "物料")
    private String mrtl;

    @ApiModelProperty(value = "物料描述")
    @Excel(name = "物料描述")
    private String mrtlTxt;

    @ApiModelProperty(value = "商品编码")
    @Excel(name = "商品编码")
    private String goods;

    @ApiModelProperty(value = "条码号")
    @Excel(name = "条码号")
    private String barCode;

    @ApiModelProperty(value = "销售单位")
    @Excel(name = "销售单位")
    private String salesUnit;

    @ApiModelProperty(value = "销售数量")
    @Excel(name = "销售数量")
    private BigDecimal salesAmt;

    @ApiModelProperty(value = "规格")
    @Excel(name = "规格")
    private String spec;

    @ApiModelProperty(value = "吨数")
    @Excel(name = "吨数")
    private BigDecimal tonAmt;

    @ApiModelProperty(value = "重量单位")
    @Excel(name = "重量单位")
    private String unit;

    @ApiModelProperty(value = "税率")
    @Excel(name = "税率")
    private BigDecimal tax;

    @ApiModelProperty(value = "sap扣点比例")
    @Excel(name = "sap扣点比例")
    private BigDecimal deductPoint;

    @ApiModelProperty(value = "折扣金额")
    @Excel(name = "折扣金额")
    private BigDecimal discountAmount;

    @ApiModelProperty(value = "含税单价")
    @Excel(name = "含税单价")
    private BigDecimal unitPrice;

    @ApiModelProperty(value = "pgi日期")
    @Excel(name = "pgi日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date pgiDate;

    @ApiModelProperty(value = "zdf日期")
    @Excel(name = "zdf日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date zdfDate;

    @ApiModelProperty(value = "收退货日期")
    @Excel(name = "收退货日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date rrDate;

    @ApiModelProperty(value = "开票日期")
    @Excel(name = "开票日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date invoiceDate;

    @ApiModelProperty(value = "折前未税金额")
    @Excel(name = "折前未税金额")
    private BigDecimal priceBefDiscExtax;

    @ApiModelProperty(value = "折后未税金额")
    @Excel(name = "折后未税金额")
    private BigDecimal priceAftDiscExtax;

    @ApiModelProperty(value = "折前含税金额")
    @Excel(name = "折前含税金额")
    private BigDecimal priceBefDisc;

    @ApiModelProperty(value = "折后含税金额")
    @Excel(name = "折后含税金额")
    private BigDecimal priceAftDisc;

    @ApiModelProperty(value = "厂商编码")
    @Excel(name = "厂商编码")
    private String cscode;

    @ApiModelProperty(value = "厂商编码描述")
    @Excel(name = "厂商编码描述")
    private String cstext;

    @ApiModelProperty(value = "数量", notes = "对应卖场旧字段amount")
    @Excel(name = "数量")
    private BigDecimal docAmt;

    @ApiModelProperty(value = "匹配类型", notes = "0-自动匹配，1-手工匹配")
    @Excel(name = "匹配类型")
    private int matchType;

    @ApiModelProperty(value = "匹配原因")
    @Excel(name = "匹配原因")
    private String mtchReason;

    @ApiModelProperty(value = "匹配原因描述")
    @Excel(name = "匹配原因描述")
    private String mtchReasonTxt;

    @ApiModelProperty(value = "备注")
    @Excel(name = "备注")
    private String comments;

    @ApiModelProperty(value = "分组编码", notes = "整数")
    private int groupNo;

    @ApiModelProperty(value = "分组号", notes = "命名规则：F+6分组编码，不够补0")
    @Excel(name = "分组号")
    private String groupId;

    @ApiModelProperty(value = "是否在途盘盈亏", notes = "0-正常数据，1-触发盘盈亏（草稿或流程中）")
    @Excel(name = "是否在途盘盈亏")
    private int profitStatus;

    @ApiModelProperty(value = "合并标识", notes = "根据对账规则动态生成，例如对账规则采购订单号+物料时：分组号#采购订单号#物料号")
    @TableField(fill = FieldFill.INSERT)
    private String customQuantityId;
}
package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class AcrcFormMarketDataExportDTO {
    /**
     * 序号
     */
    @Excel(name = "序号")
    @ApiModelProperty(value = "序号")
    private Long seqId;
    /**
     * 采购订单号
     */
    @Excel(name = "采购订单号")
    @ApiModelProperty(value = "采购订单号")
    private String poNo;
    /**
     * 物料
     */
    @Excel(name = "物料")
    @ApiModelProperty(value = "物料")
    private String mrtl;
    /**
     * 物料描述
     */
    @Excel(name = "物料描述")
    @ApiModelProperty(value = "物料描述")
    private String mrtlTxt;
    /**
     * 对账数量
     */
    @Excel(name = "对账数量")
    @ApiModelProperty(value = "对账数量", notes = "")
    private BigDecimal acctNum;
    /**
     * 单价（卖场）
     */
    @Excel(name = "单价（卖场）")
    @ApiModelProperty(value = "单价（卖场）")
    private BigDecimal price;
    /**
     * 数量（计算箱数）
     */
    @ApiModelProperty(value = "数量（计算箱数）")
    @TableField("amt_inbox")
    private BigDecimal amtInbox;
    /**
     * 折后金额（含税）
     */
    @Excel(name = "折后金额（含税）")
    @ApiModelProperty(value = "折后金额（含税）")
    private BigDecimal priceAftDisc;
    /**
     * 收退货日期
     */
    @Excel(name = "收退货日期", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "收退货日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date rrDate;
    /**
     * 对账批次号
     */
    @Excel(name = "对账批次号")
    @ApiModelProperty(value = "对账批次号")
    private String batchNo;
    /**
     * 分组号
     */
    @Excel(name = "分组号")
    @ApiModelProperty(value = "分组号(F开头的)")
    private String group;
    /**
     * 单据类型（收退类型）
     */
    @Excel(name = "单据类型（收退类型）")
    @ApiModelProperty(value = "单据类型（收退类型）")
    private String voucherType;
    /**
     * 单据编号/结算单号
     */
    @Excel(name = "单据编号/结算单号")
    @ApiModelProperty(value = "单据编号/结算单号")
    private String docNo;
    /**
     * 结算单含税金额
     */
    @Excel(name = "结算单含税金额")
    @ApiModelProperty(value = "结算单含税金额")
    private BigDecimal stmtAmt;
    /**
     * sap销售订单
     */
    @Excel(name = "sap销售订单")
    @ApiModelProperty(value = "sap销售订单")
    private String salesOrder;
    /**
     * sap提单
     */
    @Excel(name = "sap提单")
    @ApiModelProperty(value = "sap提单")
    private String bolNo;
    /**
     * 送达方
     */
    @Excel(name = "送达方")
    @ApiModelProperty(value = "送达方")
    private String sendTo;

    /**
     * 送达方名称
     */
    @Excel(name = "送达方名称")
    @ApiModelProperty(value = "送达方名称")
    private String sendToTxt;
    /**
     * 条码号
     */
    @Excel(name = "条码号")
    @ApiModelProperty(value = "条码号")
    private String barCode;
    /**
     * 商品编码
     */
    @Excel(name = "商品编码")
    @ApiModelProperty(value = "商品编码")
    private String goods;

    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    @ApiModelProperty(value = "商品名称")
    private String goodsTxt;
    /**
     * 税率
     */
    @Excel(name = "税率")
    @ApiModelProperty(value = "税率")
    private String tax;
    /**
     * 折后金额（未税）
     */
    @Excel(name = "折后金额（未税）")
    @ApiModelProperty(value = "折后金额（未税）")
    private BigDecimal priceAftDiscExtax;
    /**
     * 折前金额（含税）
     */
    @Excel(name = "折前金额（含税）")
    @ApiModelProperty(value = "折前金额（含税）")
    private BigDecimal priceBefDisc;
    /**
     * 折前金额（未税）
     */
    @Excel(name = "折前金额（未税）")
    @ApiModelProperty(value = "折前金额（未税）")
    private BigDecimal priceBefDiscExtax;
    /**
     * 备注
     */
    @Excel(name = "备注")
    @ApiModelProperty(value = "备注")
    private String comments;

    @Excel(name = "对账批次号生成日期", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "对账批次号生成日期")
    private Date batchDate;
}

package cn.wilmar.acrc.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class AcrcFormSapDataExportDTO {
    /**
     * 序号
     */
    @Excel(name = "序号")
    @ApiModelProperty(value = "序号")
    private Long seqId;

    /**
     * 客户采购订单号
     */
    @Excel(name = "客户采购订单号")
    @ApiModelProperty(value = "客户采购订单号")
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
     * 提单单位数量
     */
    @Excel(name = "提单单位数量")
    @ApiModelProperty(value = "提单单位数量")
    private BigDecimal bolUnitNum;
    /**
     * 单价(按提单单位)
     */
    @Excel(name = "单价(按提单单位)")
    @ApiModelProperty(value = "单价(按提单单位)")
    private BigDecimal bolUnitPrice;
    /**
     * 折后金额（含税）
     */
    @Excel(name = "折后金额（含税）")
    @ApiModelProperty(value = "折后金额（含税）")
    private BigDecimal priceAftDisc;
    /**
     * 提单
     */
    @Excel(name = "提单")
    @ApiModelProperty(value = "提单")
    private String bolNo;
    /**
     * 提单行项目
     */
    @Excel(name = "提单行项目")
    @ApiModelProperty(value = "提单行项目")
    private String bolItemNo;
    /**
     * pgi日期
     */
    @Excel(name = "pgi日期")
    @ApiModelProperty(value = "pgi日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date pgiDate;
    /**
     * 销售订单
     */
    @Excel(name = "销售订单")
    @ApiModelProperty(value = "销售订单")
    private String salesOrder;
    /**
     * 系统发票
     */
    @Excel(name = "系统发票")
    @ApiModelProperty(value = "系统发票")
    private String sysInvoice;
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
     * 客户新采购订单号
     */
    @Excel(name = "客户新采购订单号")
    @ApiModelProperty(value = "客户新采购订单号")
    private String newPoNo;
    /**
     * 销售单位
     */
    @Excel(name = "销售单位")
    @ApiModelProperty(value = "销售单位(提单单位)")
    private String salesUnit;
    /**
     * 对账数量
     */
    @Excel(name = "对账数量")
    @ApiModelProperty(value = "对账数量")
    private BigDecimal acctNum;
    /**
     * 对账单位
     */
    @Excel(name = "对账单位")
    @ApiModelProperty(value = "对账单位")
    private String acctUnit;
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
     * 理货工厂
     */
    @Excel(name = "理货工厂")
    @ApiModelProperty(value = "理货工厂")
    private String tallyPlant;

    /**
     * 理货工厂描述
     */
    @Excel(name = "理货工厂描述")
    @ApiModelProperty(value = "理货工厂描述")
    private String tallyPlantTxt;
    /**
     * 开票日期
     */
    @Excel(name = "开票日期", dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "开票日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date invoiceDate;
    /**
     * 厂商编码
     */
    @Excel(name = "厂商编码")
    @ApiModelProperty(value = "厂商编码")
    private String cscode;

    /**
     * 厂商编码描述
     */
    @Excel(name = "厂商编码描述")
    @ApiModelProperty(value = "厂商编码描述")
    private String cstext;
    /**
     * 规格
     */
    @Excel(name = "规格")
    @ApiModelProperty(value = "规格")
    private String spec;
    /**
     * sap扣点比例
     */
    @Excel(name = "sap扣点比例")
    @ApiModelProperty(value = "sap扣点比例")
    private BigDecimal sapDeductPoint;
    /**
     * sap扣点金额
     */
    @Excel(name = "sap扣点金额")
    @ApiModelProperty(value = "sap扣点金额")
    private BigDecimal discountAmount;
    /**
     * 税率
     */
    @Excel(name = "税率")
    @ApiModelProperty(value = "税率")
    private BigDecimal tax;
    /**
     * 生产线
     */
    @Excel(name = "生产线")
    @ApiModelProperty(value = "生产线")
    private String prodLine;
    /**
     * 物料中类
     */
    @Excel(name = "物料中类")
    @ApiModelProperty(value = "物料中类")
    private String mrtlClass;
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

    @Excel(name = "对账批次号生成日期", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "对账批次号生成日期")
    private Date batchDate;
}

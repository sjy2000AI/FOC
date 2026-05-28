package com.ruoyi.system.api.domain;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapDateTypeDeserializer;
import com.ruoyi.common.core.config.jackson.SapNumberTypeDeserializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain
 * @ClassName: MdmVatInvoiceItem
 * @Description: SAP金税发票VAT行项目(vatItem) - ZSGFI002
 * @TableName mdm_vat_invoice_item
 */
@ApiModel(value = "SAP金税发票VAT行项目", description = "金税发票VAT行项目信息 ZSGFI002")
@TableName(value = "mdm_vat_invoice_item")
@Data
public class MdmVatInvoiceItem implements Serializable {

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 益海金税发票号 VATNUM
     */
    @ApiModelProperty(value = "益海金税发票号")
    private String vatnum;

    /**
     * 益海金税发票行项目/流水号行项目 ZPOSNR
     */
    @ApiModelProperty(value = "益海金税发票行项目")
    private String zposnr;

    /**
     * 通威采购订单号 BSTKD
     */
    @ApiModelProperty(value = "通威采购订单号")
    private String bstkd;

    /**
     * 通威委托函号 LIFEX
     */
    @ApiModelProperty(value = "通威委托函号")
    private String lifex;

    /**
     * 益海销售订单 VBELN_V1
     */
    @ApiModelProperty(value = "益海销售订单")
    @JsonProperty("vbeln_V1")
    @Alias("vbeln_V1")
    private String vbelnV1;

    /**
     * 益海销售订单行项目号 POSNR_SO
     */
    @ApiModelProperty(value = "益海销售订单行项目号")
    @JsonProperty("posnr_SO")
    @Alias("posnr_SO")
    private String posnrSo;

    /**
     * 益海提单号 VBELN_V2
     */
    @ApiModelProperty(value = "益海提单号")
    @JsonProperty("vbeln_V2")
    @Alias("vbeln_V2")
    private String vbelnV2;

    /**
     * 益海提单行项目 POSNR_DN
     */
    @ApiModelProperty(value = "益海提单行项目")
    @JsonProperty("posnr_DN")
    @Alias("posnr_DN")
    private String posnrDn;

    /**
     * 益海销售发票号 VBELN
     */
    @ApiModelProperty(value = "益海销售发票号")
    private String vbeln;

    /**
     * 益海销售发票行项目 NUM
     */
    @ApiModelProperty(value = "益海销售发票行项目")
    private String num;

    /**
     * 益海金税发票代码 IVTYPE
     */
    @ApiModelProperty(value = "益海金税发票代码")
    private String ivtype;

    /**
     * 益海红字金税发票对应的正向金税发票号 VATCO
     */
    @ApiModelProperty(value = "益海红字金税发票对应的正向金税发票号")
    private String vatco;

    /**
     * 益海金税开票不含税金额 NETWR
     */
    @ApiModelProperty(value = "益海金税开票不含税金额（净值）")
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal netwr;

    /**
     * 益海金税开票含税金额 NETWRX
     */
    @ApiModelProperty(value = "益海金税开票含税金额（总金额）")
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal netwrx;

    /**
     * 益海金税发票类型 BTYPE
     * V VAT发票, N 普通发票, A 增普发票, EG 电子普票
     */
    @ApiModelProperty(value = "益海金税发票类型 V:VAT N:普通 A:增普 EG:电子普票")
    private String btype;

    /**
     * 益海金税开票税号 TAXNO
     */
    @ApiModelProperty(value = "益海金税开票税号")
    private String taxno;

    /**
     * 益海金税发票种类 SAPBTYPE
     * I 正数发票, A 负数发票, C 取消发票, R 红冲正数发票
     */
    @ApiModelProperty(value = "益海金税发票种类 I:正数 A:负数 C:取消 R:红冲正数")
    private String sapbtype;

    /**
     * 益海金税发票合并状态 BSTATUS
     * U 合并, S 拆分, N 普通
     */
    @ApiModelProperty(value = "益海金税发票合并状态 U:合并 S:拆分 N:普通")
    private String bstatus;

    /**
     * 益海出具销售发票日期 FKDAT
     */
    @ApiModelProperty(value = "益海出具销售发票日期")
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    private Date fkdat;

    /**
     * 益海物料描述 MAKTX
     */
    @ApiModelProperty(value = "益海物料描述")
    private String maktx;

    /**
     * 益海物料规格 GUIGE
     */
    @ApiModelProperty(value = "益海物料规格")
    private String guige;

    /**
     * 益海金税税率 TAX
     */
    @ApiModelProperty(value = "益海金税税率")
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal tax;

    /**
     * 益海金税单价 PRIZE
     */
    @ApiModelProperty(value = "益海金税单价")
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal prize;

    /**
     * 益海金税开票数量 FKIMG
     */
    @ApiModelProperty(value = "益海金税开票数量")
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal fkimg;

    /**
     * 益海销售单位描述（中文）VRKME_ZH
     */
    @ApiModelProperty(value = "益海销售单位描述（中文）")
    @JsonProperty("vrkme_ZH")
    @Alias("vrkme_ZH")
    private String vrkmeZh;

    /**
     * 益海销售单位 VRKME
     */
    @ApiModelProperty(value = "益海销售单位")
    private String vrkme;

    /**
     * 益海销售订单含税总金额 NETWR_V3
     */
    @ApiModelProperty(value = "益海销售订单含税总金额")
    @JsonProperty("netwr_V3")
    @Alias("netwr_V3")
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal netwrV3;

    /**
     * 益海销售订单总税额 MWSBP
     */
    @ApiModelProperty(value = "益海销售订单总税额")
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal mwsbp;

    /**
     * 益海金税发票含税总金额 VATNETWR
     */
    @ApiModelProperty(value = "益海金税发票含税总金额")
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal vatnetwr;

    /**
     * 益海金税发票总税额 YMWSBP
     */
    @ApiModelProperty(value = "益海金税发票总税额")
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal ymwsbp;

    /**
     * 金税发票状态 VATSTA
     * I:正数开票, C:作废, A:负数发票, R:红冲正数发票, D:流水号被删除, G:共享中心分配, S:共享中心删除, T:工厂已下载未打印退回
     */
    @ApiModelProperty(value = "金税发票状态")
    private String vatsta;

    /**
     * 益海售达方 KUNAG
     */
    @ApiModelProperty(value = "益海售达方")
    private String kunag;

    /**
     * 益海客户名称 NAME1
     */
    @ApiModelProperty(value = "益海客户名称")
    private String name1;

    /**
     * 益海金税开票类型 FKART
     */
    @ApiModelProperty(value = "益海金税开票类型")
    private String fkart;

    /**
     * 益海开具金税发票日期 ZIVDATE
     */
    @ApiModelProperty(value = "益海开具金税发票日期")
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    private Date zivdate;

    /**
     * 益海物料编号 MATNR
     */
    @ApiModelProperty(value = "益海物料编号")
    private String matnr;

    /**
     * 益海公司代码名称 BUTXT
     */
    @ApiModelProperty(value = "益海公司代码名称")
    private String butxt;

    /**
     * IP地址路径 ZEVAT_IP
     */
    @ApiModelProperty(value = "IP地址路径")
    @JsonProperty("zevat_IP")
    @Alias("zevat_IP")
    private String zevatIp;

    /**
     * PDF路径 ZEVAT_PDF
     */
    @ApiModelProperty(value = "PDF路径")
    @JsonProperty("zevat_PDF")
    @Alias("zevat_PDF")
    private String zevatPdf;

    /**
     * 产品线 SPART
     */
    @ApiModelProperty(value = "产品线")
    private String spart;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * vatSubItem 子项目列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<MdmVatInvoiceSubItem> vatSubItem;

    /**
     * vatSummary 汇总列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<MdmVatInvoiceSummary> vatSummary;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}

package com.ruoyi.system.api.domain;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapNumberTypeDeserializer;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单(系统)发票明细ZSGSD021
 * @TableName mdm_sap_invoice_item
 */
@TableName(value ="mdm_sap_invoice_item")
@Data
public class MdmSapInvoiceItem implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 系统发票号
     */
    private String invoice;

    /**
     * 出具发票项目
     */
    private String posnr;

    /**
     * 实际已开票数量
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal fkimg;

    /**
     * 销售单位
     */
    private String vrkme;

    /**
     * 基本计量单位
     */
    private String meins;

    /**
     * 销售数量转换成sku的分子(因子)
     */
    private String umvkz;

    /**
     * 销售数量转换为 sku 的值（除数）
     */
    private String umvkn;

    /**
     * 净重量
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal ntgew;

    /**
     * 毛重
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal brgew;

    /**
     * 重量单位
     */
    private String gewei;

    /**
     * 从条件定价过程小计1
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal kzwi1;

    /**
     * 从条件定价过程小计2
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal kzwi2;

    /**
     * 参考单据的单据编号
     */
    private String vgbel;

    /**
     * 参考项目的项目号
     */
    private String vgpos;

    /**
     * 销售凭证
     */
    private String aubel;

    /**
     * 销售凭证项目
     */
    private String aupos;

    /**
     * 物料编号
     */
    private String matnr;

    /**
     * 销售订单项目短文本
     */
    private String arktx;

    /**
     * 工厂
     */
    private String werks;

    /**
     * 名称
     */
    @JsonProperty("werks_txt")
    @Alias("werks_txt")
    private String werksTxt;

    /**
     * 销售凭证,销售凭证号!!!不是系统发票号!!
     */
    private String vbeln;

    /**
     * 客户采购订单编号
     */
    private String bstkd;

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
    
    @TableField(exist = false)
    private List<MdmSapInvoiceCond> invoiceConditions;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
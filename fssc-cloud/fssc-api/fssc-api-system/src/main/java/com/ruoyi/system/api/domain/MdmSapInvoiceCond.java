package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapNumberTypeDeserializer;
import lombok.Data;

/**
 * 销售发票定价
 * @author xinpu
 * @TableName mdm_sap_invoice_cond
 */
@TableName(value ="mdm_sap_invoice_cond")
@Data
public class MdmSapInvoiceCond implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 销售凭证
     */
    private String vbeln;

    /**
     * 条件项目号
     */
    private String kposn;

    /**
     * 条件类型
     */
    private String kschl;

    /**
     * 条件基价
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal kawrt;

    /**
     * 价格( 条件金额或百分数 )
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal kbetr;

    /**
     * 货币码
     */
    private String waers;

    /**
     * 条件定价单位
     */
    private String kpein;

    /**
     * 在凭证中的条件单位
     */
    private String kmein;

    /**
     * 从条件单位到基准单位转换的分子
     */
    private String kumza;

    /**
     * 从定价单位到基本单位转换的分母
     */
    private String kumne;

    /**
     * 条件记录号
     */
    private String knumh;

    /**
     * 定价值
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal kwert;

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

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
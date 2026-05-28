package com.ruoyi.system.api.domain;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapDateTypeDeserializer;
import com.ruoyi.common.core.config.jackson.SapInvalidXFlagDeserializer;
import com.ruoyi.common.core.config.jackson.SapNumberTypeDeserializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 销售订单抬头ZSGSD010
 * @TableName mdm_sap_so_head
 */
@TableName(value ="mdm_sap_so_head")
@Data
public class MdmSapSoHead implements Serializable {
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
     * 记录创建日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date erdat;

    /**
     * 输入时间
     */
    private String erzet;

    /**
     * 对象创建者的姓名
     */
    private String ernam;

    /**
     * 凭证日期 (接收/发送日期)
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date audat;

    /**
     * sd 凭证类别
     */
    private String vbtyp;

    /**
     * 销售凭证类型
     */
    private String auart;

    /**
     * 销售组织
     */
    private String vkorg;

    /**
     * 销售组织描述
     */
    @JsonProperty("vkorg_txt")
    @Alias("vkorg_txt")
    private String vkorgTxt;

    /**
     * 分销渠道
     */
    private String vtweg;

    /**
     * 分销渠道描述
     */
    @JsonProperty("vtweg_txt")
    @Alias("vtweg_txt")
    private String vtwegTxt;

    /**
     * 产品组
     */
    private String spart;

    /**
     * 产品组描述
     */
    @JsonProperty("spart_txt")
    @Alias("spart_txt")
    private String spartTxt;

    /**
     * 销售组
     */
    private String vkgrp;

    /**
     * 单据条件数
     */
    private String knumv;

    /**
     * 请求交货日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date vdatu;

    /**
     * 装运条件
     */
    private String vsbed;

    /**
     * 售达方
     */
    private String kunnr;

    /**
     * 成本中心
     */
    private String kostl;

    /**
     * 订单有效期从
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date zvalif;

    /**
     * 订单有效期到
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date zvalit;

    /**
     * 赊销期限
     */
    private String numb6;

    /**
     * 订单抬头审核状态
     */
    private String zzshzt;

    /**
     * 系统标识/来源
     */
    private String zzsys;

    /**
     * 凭证的全部处理状态
     */
    private String gbstk;

    /**
     * 交货状态
     */
    private String lfstk;

    /**
     * 国际贸易条款 (部分1)
     */
    private String inco1;

    /**
     * 客户采购订单编号
     */
    private String bstkd;

    /**
     * 装运类型
     */
    private String vsart;

    /**
     * 未定价订单是否定价
     */
    private String zmark;

    /**
     * 定金条款
     */
    private String zdingj;

    /**
     * 未定价订单定价日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date zdate;

    /**
     * 汇票到期日
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date hpdate;

    /**
     * 汇票利率
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal hprate;

    /**
     * 是否计件
     */
    private String zpiece;

    /**
     * 损耗承担方
     */
    private String zlossf;

    /**
     * 承担损耗率
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal zloss;

    /**
     * 标识：删除输入 1 是；0 否
     */
    @ApiModelProperty(value = "删除标识", notes = "(0:正常1:删除)")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer delflg;

    /**
     * 状态参数文件
     */
    private String stsma;

    /**
     * 信用控制范围
     */
    private String kkber;

    /**
     * 客户编号
     */
    @JsonProperty("hcustcode_sap")
    @Alias("hcustcode_sap")
    private String hcustcodeSap;

    /**
     * 价格组(客户)
     */
    private String konda;

    /**
     * 传输号
     */
    @JsonProperty("transportcode_sap")
    @Alias("transportcode_sap")
    private String transportcodeSap;

    /**
     * 运达方的采购订单编号
     */
    @JsonProperty("purch_no_s")
    @Alias("purch_no_s")
    private String purchNoS;

    /**
     * 业务线
     */
    private String zywx;

    /**
     * 地磅业务类型
     */
    private String wtype;

    /**
     * 地磅业务类型描述
     */
    @JsonProperty("wtype_txt")
    @Alias("wtype_txt")
    private String wtypeTxt;

    /**
     * 销售和分销凭证号
     */
    @JsonProperty("vbeln_S")
    @Alias("vbeln_S")
    private String vbelnS;

    /**
     * 字符 20
     */
    private String billtype;

    /**
     * 定金固定金额
     */
    private String zdjgdje;

    /**
     * 交货冻结（抬头）
     */
    private String lifsk;

    /**
     * 厂商编码
     */
    private String cscode;

    /**
     * 厂商编码描述
     */
    private String cstext;

    /**
     * 是否贸易订单
     */
    private String mydd;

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

    @TableField(exist = false)
    private List<MdmSapSoItem> soItemLst;
}
package com.ruoyi.system.api.domain;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapDateTypeDeserializer;
import com.ruoyi.common.core.config.jackson.SapInvalidXFlagDeserializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 提单抬头ZSGSD001
 * @TableName mdm_sap_delvo_head
 */
@TableName(value ="mdm_sap_delvo_head")
@Data
public class MdmSapDelvoHead implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 销售和分销凭证号
     */
    private String vbeln;

    /**
     * 记录创建日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    private Date erdat;

    /**
     * 装运点/接收点
     */
    private String vstel;

    /**
     * 装运点描述
     */
    @JsonProperty("vstel_txt")
    @Alias("vstel_txt")
    private String vstelTxt;

    /**
     * 运输方式标识
     */
    private String traid;

    /**
     * 交货类型
     */
    private String lfart;

    /**
     * 交货类型描述
     */
    @JsonProperty("lfart_txt")
    @Alias("lfart_txt")
    private String lfartTxt;

    /**
     * 对象创建者的姓名
     */
    private String ernam;

    /**
     * 输入时间
     */
    private String erzet;

    /**
     * 销售组织
     */
    private String vkorg;

    /**
     * 三字节字段
     */
    private String print;

    /**
     * 国际贸易条款;(部分1)
     */
    private String inco1;

    /**
     * 国际贸易条款;(部分1)
     */
    private String inco2;

    /**
     * 发货日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    private Date wadat;

    /**
     * 实际货物移动日期
     */
    @JsonProperty("wadat_ist")
    @Alias("wadat_ist")
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    private Date wadatIst;

    /**
     * 装运条件
     */
    private String vsbed;

    /**
     * 发运条件的描述
     */
    @JsonProperty("vsbed_txt")
    @Alias("vsbed_txt")
    private String vsbedTxt;

    /**
     * 运输方式类型
     */
    private String traty;

    /**
     * 运输物料类型描述
     */
    @JsonProperty("traty_txt")
    @Alias("traty_txt")
    private String tratyTxt;

    /**
     * 保险类型
     */
    private String vsart;

    /**
     * 装运类型的描述
     */
    @JsonProperty("vsart_txt")
    @Alias("vsart_txt")
    private String vsartTxt;

    /**
     * 交货中总的包数
     */
    private String anzpk;

    /**
     * 交货单的外部标识
     */
    private String lifex;

    /**
     * sd凭证中的出具发票块
     */
    private String faksk;

    /**
     * 信贷支票的总状态
     */
    private String cmgst;

    /**
     * 货物移动状态总计
     */
    private String wbstk;

    /**
     * 单字符标记
     */
    @JsonProperty("vkorg_m")
    @Alias("vkorg_m")
    private String vkorgM;

    /**
     * 地磅业务类型
     */
    private String wtype;

    /**
     * 业务类型描述
     */
    @JsonProperty("wtype_txt")
    @Alias("wtype_txt")
    private String wtypeTxt;

    /**
     * 有效日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    private Date zdate2;

    /**
     * 输入时间
     */
    private String ztime2;

    /**
     * 凭证的全部处理状态
     */
    private String gbstk;

    /**
     * 拆分关联提单号
     */
    @JsonProperty("zvbeln_vy")
    @Alias("zvbeln_vy")
    private String zvbelnVy;

    /**
     * 单字符标记
     */
    @JsonProperty("print_flag")
    @Alias("print_flag")
    private String printFlag;

    /**
     * tms拆单号
     */
    private String zzcdid;

    /**
     * 系统标识/来源
     */
    private String zzsys;

    /**
     * 标识：删除输入 1:是 0:否
     */
    @ApiModelProperty(value = "删除标识", notes = "(0:正常1:删除)")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer delflg;

    /**
     * tpl审核状态
     */
    private String ztplp;

    /**
     * 单字符标记
     */
    private String flag;

    /**
     * 交货日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    private Date lfdat;

    /**
     * 交货时间
     */
    private String lfuhr;

    /**
     * 磅提合并标识
     */
    private String zbthb;

    /**
     * 一卡通虚拟卡标识
     */
    private String ztype;

    /**
     * 公司代码
     */
    private String cfbukrs;

    /**
     * 关联方标识
     */
    private String zglfbs;

    /**
     * 打印日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    private Date zpdate;

    /**
     * 信用控制范围
     */
    private String kkber;

    /**
     * 信贷控制区的说明
     */
    @JsonProperty("kkber_txt")
    @Alias("kkber_txt")
    private String kkberTxt;

    /**
     * 客户组
     */
    private String kdgrp;

    /**
     * 名称
     */
    @JsonProperty("kdgrp_txt")
    @Alias("kdgrp_txt")
    private String kdgrpTxt;

    /**
     * 单字符标记
     */
    private String znmod;

    /**
     * 系统标识/来源
     */
    @JsonProperty("zzsys_so")
    @Alias("zzsys_so")
    private String zzsysSo;

    /**
     * 单字符标记
     */
    private String zzlbs;

    /**
     * 更改对象用户的名称
     */
    private String aenam;

    /**
     * 出具发票状态
     */
    private String fkstk;

    /**
     * 价格组(客户)
     */
    private String konda;

    /**
     * 虚拟销售组织
     */
    private String xkorg;

    /**
     * 描述
     */
    @JsonProperty("vkorg_txt")
    @Alias("vkorg_txt")
    private String vkorgTxt;

    /**
     * 外围系统id
     */
    @JsonProperty("target_sys_id")
    @Alias("target_sys_id")
    private String targetSysId;

    /**
     * 特殊处理标记
     */
    private String sdabw;

    /**
     * 是否参与对账标记：0-不参与，1-参与
     */
    private int accountFlag;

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
     * idoc号
     */
    private String docnum;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableField(exist = false)
    private List<MdmSapDelvoHeadTxt> delvoHeadTextLst;
    @TableField(exist = false)
    private List<MdmSapDelvoItem>	delvoItemLst;
    @TableField(exist = false)
    private List<MdmSapDelvoPart>	delvoPartLst;
}
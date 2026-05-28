package com.ruoyi.system.api.domain;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapDateTypeDeserializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 提单项目ZSGSD005
 * @TableName mdm_sap_delvo_item
 */
@TableName(value ="mdm_sap_delvo_item")
@Data
public class MdmSapDelvoItem implements Serializable {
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
     * 销售和分销凭证的项目号
     */
    private String posnr;

    /**
     * 物料编号
     */
    private String matnr;

    /**
     * 实际已交货量（按销售单位）
     */
    private BigDecimal lfimg;

    /**
     * 销售单位
     */
    private String vrkme;

    /**
     * 存储位置
     */
    private String lgort;

    /**
     * 批号
     */
    private String charg;

    /**
     * 工厂
     */
    private String werks;

    /**
     * 更新标识
     */
    private String updkz;

    /**
     * 仓储地点的描述
     */
    @JsonProperty("lgort_txt")
    @Alias("lgort_txt")
    private String lgortTxt;

    /**
     * 工厂描述
     */
    @JsonProperty("werks_txt")
    @Alias("werks_txt")
    private String werksTxt;

    /**
     * 大类编号
     */
    private String dalei;

    /**
     * 中类编号
     */
    private String xilei;

    /**
     * 小类编号
     */
    private String xxlei;

    /**
     * 物料组
     */
    private String matkl;

    /**
     * 销售凭证项目类别
     */
    private String pstyv;

    /**
     * sd凭证类别
     */
    private String vgtyp;

    /**
     * 客户物料
     */
    private String kdmat;

    /**
     * 销售订单项目短文本
     */
    private String arktx;

    /**
     * 净重量
     */
    private BigDecimal ntgew;

    /**
     * 毛重
     */
    private BigDecimal brgew;

    /**
     * 重量单位
     */
    private String gewei;

    /**
     * 销售数量转换成sku的分子(因子)
     */
    private String umvkz;

    /**
     * 销售数量转换为sku的值（除数）
     */
    private String umvkn;

    /**
     * 过量交货限度
     */
    private String uebto;

    /**
     * 交货不足限度
     */
    private String untto;

    /**
     * 批次拆分项目的上层项目
     */
    private String uecha;

    /**
     * 装载组
     */
    private String ladgr;

    /**
     * 运输组
     */
    private String tragr;

    /**
     * 物料类型
     */
    private String mtart;

    /**
     * 批次管理需求的标识
     */
    private String xchpf;

    /**
     * 销售办事处
     */
    private String vkbur;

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
     * 客户组3
     */
    private String kvgr3;

    /**
     * 参考凭证的凭证编号
     */
    private String vgbel;

    /**
     * 参考项目的项目编号
     */
    private String vgpos;

    /**
     * 移动类型(库存管理)
     */
    private String bwart;

    /**
     * 特殊库存标识
     */
    private String sobkz;

    /**
     * 是否计件
     */
    private String zpiece;

    /**
     * 皮重承担方
     */
    private String ztaref;

    /**
     * 每件皮重
     */
    private BigDecimal ztare;

    /**
     * 客户采购订单编号
     */
    private String bstkd;

    /**
     * 销售凭证类型
     */
    private String auart;

    /**
     * 存储位置
     */
    @JsonProperty("lgort_sto")
    @Alias("lgort_sto")
    private String lgortSto;

    /**
     * 凭证的全部处理状态
     */
    private String gbstk;

    /**
     * 交货状态
     */
    private String lfstk;

    /**
     * 大小/量纲
     */
    private String groes;

    /**
     * 搜索词2
     */
    @JsonProperty("lgort_sort2")
    @Alias("lgort_sort2")
    private String lgortSort2;

    /**
     * 生产日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date hsdat;

    /**
     * 基本计量单位
     */
    private String meins;

    /**
     * 80字符
     */
    @JsonProperty("lgort_sto_adr")
    @Alias("lgort_sto_adr")
    private String lgortStoAdr;

    /**
     * 一级编号
     */
    private String yiji;

    /**
     * 二级编号
     */
    private String erji;

    /**
     * 物料可用日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date mbdat;

    /**
     * 产品组
     */
    private String spart2;

    /**
     * 产品组描述
     */
    @JsonProperty("spart2_txt")
    @Alias("spart2_txt")
    private String spart2Txt;

    /**
     * 物料编号
     */
    private String cfmatnr;

    /**
     * 工厂
     */
    private String cfwerks;

    /**
     * 存储位置
     */
    private String cflgort;

    /**
     * 物料类型
     */
    private String cfmtart;

    /**
     * sd凭证项目的总处理状态
     */
    private String gbsta;

    /**
     * 销售和分销凭证的项目号
     */
    private String cfposnr;

    /**
     * 复选框
     */
    private String zkunb;

    /**
     * 物料单结构中的上层项目
     */
    private String uepos;

    /**
     * 物料准备时间（本地与工厂相关）
     */
    private String mbuhr;

    /**
     * 实际已交货量（按销售单位）
     */
    @JsonProperty("lfimg_S")
    @Alias("lfimg_S")
    private String lfimgS;

    /**
     * 交货优先级
     */
    private String lprio;

    /**
     * 检验类型
     */
    private String art;

    /**
     * 单字符标记
     */
    private String qmflag;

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
     * 交货类型（提单类型）
     */
    private String lfart;

    /**
     * 标识：删除输入 1:是 0:否
     */
    @ApiModelProperty(value = "删除标识", notes = "(0:正常1:删除)")
    private Integer delflg=0;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableField(exist = false)
    private List<MdmSapDelvoItemTxt> delvoItemTextLst;

    @ApiModelProperty(value = "开具金税标识", notes = "空表示未开具，X表示已有开具金税，1位长度")
    @TableField(exist = false)
    private String zvatflag;

    @ApiModelProperty(value = "是否允许直接开票Y是N否")
    private String isAllowDirectInvoice;
}
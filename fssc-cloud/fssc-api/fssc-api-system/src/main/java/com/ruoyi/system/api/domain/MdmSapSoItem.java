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
import com.ruoyi.common.core.config.jackson.SapNumberTypeDeserializer;
import lombok.Data;

/**
 * 销售订单行项目ZSGSD011
 * @TableName mdm_sap_so_item
 */
@TableName(value ="mdm_sap_so_item")
@Data
public class MdmSapSoItem implements Serializable {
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
     * 销售凭证项目
     */
    private String posnr;

    /**
     * 记录创建日期
     */

    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date erdat;

    /**
     * 装运点/接收点
     */
    private String vstel;

    /**
     * 对象创建者的姓名
     */
    private String ernam;

    /**
     * 输入时间
     */
    private String erzet;

    /**
     * 国际贸易条款(部分1)
     */
    private String inco1;

    /**
     * 国际贸易条件(部分2)
     */
    private String inco2;

    /**
     * 运输方式类型
     */
    private String traty;

    /**
     * 装运类型
     */
    private String vsart;

    /**
     * 价格组(客户)
     */
    private String konda;

    /**
     * 交货优先级
     */
    private String lprio;

    /**
     * 二级编号
     */
    private String erji;

    /**
     * 一级编号
     */
    private String yiji;

    /**
     * 物料编号
     */
    private String matnr;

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
     * 工厂(自有或外部)
     */
    private String werks;

    /**
     * 仓储地点的描述
     */
    @JsonProperty("lgort_TXT")
    @Alias("lgort_TXT")
    private String lgortTxt;

    /**
     * 名称
     */
    @JsonProperty("werks_TXT")
    @Alias("werks_TXT")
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
     * 客户所用的物料编号
     */
    private String kdmat;

    /**
     * 销售订单项目短文本
     */
    private String arktx;

    /**
     * 项目净重
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal ntgew;

    /**
     * 项目的毛重
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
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
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal uebto;

    /**
     * 交货不足限度
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal untto;

    /**
     * 产品组
     */
    private String spart;

    /**
     * 参考凭证的凭证编号
     */
    private String vgbel;

    /**
     * 参考项目的项目编号
     */
    private String vgpos;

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
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal ztare;

    /**
     * 客户采购订单编号
     */
    private String bstkd;

    /**
     * 大小/量纲
     */
    private String groes;

    /**
     * sd凭证项目的总处理状态
     */
    private String gbsta;

    /**
     * 优先采购订单的项目数
     */
    @JsonProperty("posex_E")
    @Alias("posex_E")
    private String posexE;

    /**
     * 工厂
     */
    @JsonProperty("werks_OLD")
    @Alias("werks_OLD")
    private String werksOld;

    /**
     * 装运点/接收点
     */
    @JsonProperty("vstel_OLD")
    @Alias("vstel_OLD")
    private String vstelOld;

    /**
     * 定价参考物料
     */
    private String pmatn;

    /**
     * 报价和销售订单的拒绝原因
     */
    private String abgru;

    /**
     * 订单项目的凭证货币净值
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal netwr;

    /**
     * 销售和分销凭证货币
     */
    private String waerk;

    /**
     * 以销售单位表示的累计订单数量
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal kwmeng;

    /**
     * 未定价订单是否定价
     */
    private String zmark;

    /**
     * 未定价订单定价日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date zdate;

    /**
     * 项目体积
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal volum;

    /**
     * 体积单位
     */
    private String voleh;

    /**
     * 条件定价单位
     */
    private String kpein;

    /**
     * 净价
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal netpr;

    /**
     * 物料的税分类
     */
    private String taxm1;

    /**
     * 该物料的科目设置组
     */
    private String ktgrm;

    /**
     * 贸易方式
     */
    private String zzcmy;

    /**
     * 拒绝日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date zjjdate;

    /**
     * 拒绝时间
     */
    private String zjjtime;

    /**
     * 业务员
     */
    private String salesman;

    /**
     * 工厂销售区域
     */
    @JsonProperty("plt_VKORG")
    @Alias("plt_VKORG")
    private String pltVkorg;

    /**
     * 物料组合号_pr60
     */
    @JsonProperty("wlzhh_1")
    @Alias("wlzhh_1")
    private String wlzhh;

    /**
     * 同期号_pr60
     */
    private String tqcode;

    /**
     * 销售岗位
     */
    private String zxsgw;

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
     * 凭证货币税额
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal mwsbp;

    /**
     * 销售地区
     */
    private String bzirk;

    /**
     * 区名
     */
    private String bztxt;

    /**
     * 付款条件代码
     */
    private String zterm;

    /**
     * 决定价格的汇率
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal kursk;

    /**
     * 定价和汇率的日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date prsdt;

    /**
     * 开票索引和打印输出的开票日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fkdat;

    /**
     * 客户采购订单日期
     */
    @JsonDeserialize(using = SapDateTypeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date bstdk;

    /**
     * 运费类型
     */
    private String ztrtp;

    /**
     * 公司代码或公司的名称
     */
    private String butxt;

    /**
     * 销售单位目标数量
     */
    @JsonDeserialize(using = SapNumberTypeDeserializer.class)
    private BigDecimal zmeng;

    /**
     * 目标数量计量单位
     */
    private String zieme;

    /**
     * 渠道（烘焙用）
     */
    private String zsdqd;

    /**
     * 申请单
     */
    @JsonProperty("req_NO")
    @Alias("req_NO")
    private String reqNo;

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
     * 商品编码
     */
    private String empst;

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
    private List<MdmSapSoItemCond> soItemConditionLst;
}
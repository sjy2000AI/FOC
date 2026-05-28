package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 销售订单入参类
 * @Author: xinpu
 * @Date: 2024-02-21 9:21
 * @Version: v1.0
 **/

@Data
public class SoItVbeln implements Serializable {
    /**
     * 凭证编号：业务单号
     */
    @Alias("BUSINESSID")
    private String businessId;
    /**
     * 凭证序号：
     */
    @Alias("ZINDEX")
    private String zindex;
    /**
     * 顺序号：item_num
     */
    @Alias("SID")
    private String sid;
    /**
     * 流程类型编码
     */
    @Alias("PROCTYP")
    private String proctyp;
    /**
     * 流程类型描述
     */
    @Alias("PROCTYPTXT")
    private String proctypTxt;
    /**
     * 审批人账号
     */
    @Alias("UNAME")
    private String uname;
    /**
     * 审批日期
     */
    @Alias("DATUM")
    private String datum;
    /**
     * 审批时间
     */
    @Alias("UZEIT")
    private String uzeit;
    /**
     * 销售组织
     */
    @Alias("VKORG")
    private String vkorg;
    /**
     * 分销渠道
     */
    @Alias("VTWEG")
    private String vtweg;
    /**
     * 客户编号
     */
    @Alias("KUNNR")
    private String kunnr;
    /**
     * 售达方
     */
    @Alias("KUNAG")
    private String kunag;
    /**
     * 销售凭证类型：order_type-订单类型
     */
    @Alias("AUART")
    private String auart;
    /**
     * 订购原因( 业务原因 )：order_reason-订单原因
     */
    @Alias("AUGRU")
    private String augru;
    /**
     * 信用控制范围
     */
    @Alias("KKBER")
    private String kkber;
    /**
     * 产品组
     */
    @Alias("SPART")
    private String spart;
    /**
     * 抬头文本
     */
    @Alias("TEXT")
    private String text;
    /**
     * 定价日期和汇率：当前日期
     */
    @Alias("PRSDT")
    private String prsdt;
    /**
     * 销售和分销凭证号：参考系统发票号
     */
    @Alias("VBELN")
    private String vbeln;
    /**
     * 出具发票项目：参考发票行项目
     */
    @Alias("POSNR")
    private String posnr;
    /**
     * 物料编号
     */
    @Alias("MATNR")
    private String matnr;
    /**
     * 销售订单项目短文本：物料描述
     */
    @Alias("ARKTX")
    private String arktx;
    /**
     * 销售单位目标数量：固定值：1
     */
    @Alias("ZMENG")
    private String zmeng;
    /**
     * 价格( 条件金额或百分数 )：折前含税金额
     */
    @Alias("KBETR")
    private String kbetr;
    /**
     * 定金条款：固定值：P000
     */
    @Alias("ZDINGJ")
    private String zdingj;
    /**
     * 销售和分销凭证货币
     */
    @Alias("WAERK")
    private String waerk;
    /**
     * 国际贸易条款 (部分1)
     */
    @Alias("INCO1")
    private String inco1;
    /**
     * 厂商编码
     */
    @Alias("CSCODE")
    private String cscode;
    /**
     * 厂编类型：01-正常厂编；02-贸易厂编
     */
    @Alias("CSTYPE")
    private String cstype;
    /**
     * 扣点
     */
    @Alias("DISCOUNT")
    private String discount;
    /**
     * 销售单位：仅企业借贷项传输
     */
    @Alias("VRKME")
    private String vrkme;
    /**
     * 价格组(客户)
     */
    @Alias("KONDA")
    private String konda;
}
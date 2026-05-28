package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 销售订单行项目数据
 * @Author: xinpu
 * @Date: 2024-02-21 10:12
 * @Version: v1.0
 **/
@Data
public class SoItemDto implements Serializable {
    /**
     * 每笔凭证的唯一ID
     */
    @Alias("INTID")
    private String intid;
    /**
     * 优先采购订单的项目号
     */
    @Alias("POSEX")
    private String posex;
    /**
     * 销售凭证项目，行项目编号：自己赋值，000010，00000020，00000030
     */
    @Alias("ITM_NUMBER")
    private String itmNumber;
    /**
     * 物料编码
     */
    @Alias("MATERIAL")
    private String material;
    /**
     * 销售凭证项目类别：不需要传值
     */
    @Alias("ITEM_CATEG")
    private String itemCateg;
    /**
     * 过量交货限度：不需要传值
     */
    @Alias("OVERDLVTOL")
    private Double overdlvtol;
    /**
     * 销售单位目标数量：默认1，企业借贷项不同
     */
    @Alias("TARGET_QTY")
    private Double targetQty;
    /**
     * 目标数量计量单位：销售单位
     */
    @Alias("TARGET_QU")
    private String targetQu;
    /**
     * 客户物料：借贷项空
     */
    @Alias("CUST_MAT35")
    private String custMat35;
    /**
     * 工厂，发货工厂编码，参考原销售订单：ZSGSD011-WERKS
     */
    @Alias("PLANT")
    private String plant;
    /**
     *库位：借贷项空
     */
    @Alias("STORE_LOC")
    private String storeLoc;
    /**
     * 装运点/接收点，装运点编码，参考原销售订单：ZSGSD011-VSTEL
     */
    @Alias("SHIP_POINT")
    private String shipPoint;
    /**
     * 国际贸易条款 (部分1)，参考原销售订单：ZSGSD011-INCO1
     */
    @Alias("INCOTERMS1")
    private String incoterms1;
    /**
     * 价格清单类型，价格清单：参考原订单，可空
     */
    @Alias("PRICE_LIST")
    private String priceList;
    /**
     * 运输方式类型：借贷项暂不传
     */
    @Alias("TRATY")
    private String traty;
    /**
     * 装运类型：借贷项暂不传
     */
    @Alias("SHIP_TYPE")
    private String shipType;
    /**
     * 国际贸易条件(部分2)：借贷项暂不传
     */
    @Alias("INCOTERMS2")
    private String incoterms2;
    /**
     * 价格组(客户)，参考原销售订单：ZSGSD011-KONDA
     */
    @Alias("PRICE_GRP")
    private String priceGrp;
    /**
     * 物料的税分类：借贷项暂不传，参考原销售订单：ZSGSD011-TAXM1
     */
    @Alias("TAX_CLASS1")
    private String taxClass1;
    /**
     * 定价参考物料：借贷项暂不传
     */
    @Alias("PR_REF_MAT")
    private String prRefMat;
    /**
     * 标准交付日期：借贷项暂不传
     */
    @Alias("DLDAT")
    private String dldat;
    /**
     * 计划行日期：借贷项暂不传
     */
    @Alias("EDATU")
    private String edatu;
    /**
     * 参考单据的单据编号：参考发票号
     */
    @Alias("REF_DOC")
    private String refDoc;
    /**
     * 参考项目的项目号：参考发票行项目
     */
    @Alias("REF_DOC_IT")
    private String refDocIt;
    /**
     * 业务员：借贷项暂不传
     */
    @Alias("SALESMAN")
    private String salesman;
    /**
     * 工厂销售区域：借贷项暂不传
     */
    @Alias("PLT_VKORG")
    private String pltVkorg;
    /**
     * 贸易方式：借贷项暂不传
     */
    @Alias("ZZCMY")
    private String zzcmy;
    /**
     * 销售岗位：借贷项暂不传
     */
    @Alias("ZXSGW")
    private String zxsgw;
    /**
     * 上层项目号：借贷项暂不传
     */
    @Alias("HG_LV_ITEM")
    private String hgLvItem;
    /**
     * 客户组合号：借贷项暂不传
     */
    @Alias("KHZHH4")
    private String khzhh4;
    /**
     * 物料组合号：借贷项暂不传
     */
    @Alias("WLZHH_1")
    private String wlzhh1;
    /**
     * 同期号：借贷项暂不传
     */
    @Alias("TQCODE")
    private String tqcode;
    /**
     * 可用该项目来替换的项目：借贷项暂不传
     */
    @Alias("POITM_NO_S")
    private String poitmNoS;
    /**
     * 优惠指标：借贷项暂不传
     */
    @Alias("PREFE")
    private String prefe;
    /**
     * 是否计件：借贷项暂不传
     */
    @Alias("ZPIECE")
    private String zpiece;
    /**
     * 皮重承担方：借贷项暂不传
     */
    @Alias("ZTAREF")
    private String ztaref;
    /**
     * 每件皮重(KG)：借贷项暂不传
     */
    @Alias("ZTARE")
    private Double ztare;
    /**
     * 损耗承担方：借贷项暂不传
     */
    @Alias("ZLOSSF")
    private String zlossf;
    /**
     * 损耗承担率(%)：借贷项暂不传
     */
    @Alias("ZLOSS")
    private Double zloss;
    /**
     * 运费类型：借贷项暂不传
     */
    @Alias("ZTRTP")
    private String ztrtp;
    /**
     * 过量交货限度：借贷项暂不传
     */
    @Alias("UEBTO")
    private Double uebto;
    /**
     * 交货不足限度：借贷项暂不传
     */
    @Alias("UNTTO")
    private Double untto;
    /**
     * 删除标记：借贷项暂不传
     */
    @Alias("LOEKZ")
    private String loekz;
}
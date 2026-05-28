package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 销售订单表头数据
 * @Author: xinpu
 * @Date: 2024-02-21 10:12
 * @Version: v1.0
 **/
@Data
public class SoHeadDto implements Serializable {
    /**
     * 每笔凭证的唯一ID
     */
    @Alias("INTID")
    private String intid;
    /**
     * 销售凭证类型：贷项还是借项，销售组织前2位+60/61
     */
    @Alias("DOC_TYPE")
    private String docType;
    /**
     * 销售组织
     */
    @Alias("SALES_ORG")
    private String salesOrg;
    /**
     * 分销渠道
     */
    @Alias("DISTR_CHAN")
    private String distrChan;
    /**
     * 产品组
     */
    @Alias("DIVISION")
    private String division;
    /**
     * 客户采购订单编号：参考的采购订单号，优先级：新客户采购订单>客户采购订单
     */
    @Alias("PURCH_NO_C")
    private String purchNoC;
    /**
     * 客户采购订单日期：默认空
     */
    @Alias("PURCH_DATE")
    private String purchDate;
    /**
     * 请求交货日期：空
     */
    @Alias("REQ_DATE_H")
    private String reqDateH;
    /**
     * 有效起始日期(框架协议，产品建议)：空
     */
    @Alias("CT_VALID_F")
    private String ctValidF;
    /**
     * 有效至日期(框架协议，产品建议)：空
     */
    @Alias("CT_VALID_T")
    private String ctValidT;
    /**
     * 装运类型，装运类型编码：01-汽车，02-邮件，03-火车，04-船，05-管道，06-空运；价差参考原订单：ZSGSD010-VSART
     */
    @Alias("SHIP_TYPE")
    private String shipType;
    /**
     * 装运条件，价差参考原订单：ZSGSD010-VSBED
     */
    @Alias("SHIP_COND")
    private String shipCond;
    /**
     * 国际贸易条款 (部分1)，价差参考原订单：ZSGSD010-INCO1
     */
    @Alias("INCOTERMS1")
    private String incoterms1;
    /**
     * 运费类型：空
     */
    @Alias("ZTRTP")
    private String ztrtp;
    /**
     * 订单有效期从：当前日期，格式：YYYYMMdd
     */
    @Alias("ZVALIF")
    private String zvalif;
    /**
     * 有效期到：空
     */
    @Alias("ZVALIT")
    private String zvalit;
    /**
     * 信贷控制范围：空
     */
    @Alias("KKBER")
    private String kkber;
    /**
     * 是否计件：空
     */
    @Alias("ZPIECE")
    private String zpiece;
    /**
     * 系统标识/来源：源系统，CCP待定
     */
    @Alias("ZZSYS")
    private String zzsys;
    /**
     * 定金条款，借贷项固定：P000
     */
    @Alias("ZDINGJ")
    private String zdingj;
    /**
     * 汇票到期日：空
     */
    @Alias("HPDATE")
    private String hpdate;
    /**
     * 汇票利率：空
     */
    @Alias("HPRATE")
    private Double hprate;
    /**
     * 客户采购订单编号：空
     */
    @Alias("ZCPN")
    private String zcpn;
    /**
     * 客户采购合同号：空
     */
    @Alias("Z003")
    private String z003;
    /**
     * 收货人：空
     */
    @Alias("Y001")
    private String y001;
    /**
     * 收货人电话：空
     */
    @Alias("Y002")
    private String y002;
    /**
     * 销售雇员：空
     */
    @Alias("ZXSY")
    private String zxsy;
    /**
     * 抬头备注：空
     */
    @Alias("YBZH")
    private String ybzh;
    /**
     * 损耗承担方：空
     */
    @Alias("ZLOSSF")
    private String zlossf;
    /**
     * 损耗承担率(%)：空
     */
    @Alias("ZLOSS")
    private Double zloss;
    /**
     * 运输方式类型，借贷项暂不传
     */
    @Alias("TRATY")
    private String traty;
    /**
     * 原销售订单：空
     */
    @Alias("ZVBELN")
    private String zvbeln;
    /**
     * incoterms2：空
     */
    @Alias("INCOTERMS2")
    private String incoterms2;
    /**
     * 未定价订单是否定价：空
     */
    @Alias("ZMARK")
    private String zmark;
    /**
     * 未定价订单定价日期：空
     */
    @Alias("ZDATE")
    private String zdate;
    /**
     * 装运点/接收点，销售办公室编码	IDOC无此字段	参考原订单，可空	跟思维确认，空
     */
    @Alias("SALES_OFF")
    private String salesOff;
    /**
     * 价格组(客户)，价差参考原订单，ZSGSD010-KONDA
     */
    @Alias("PRICE_GRP")
    private String priceGrp;
    /**
     * 订购原因( 业务原因 )：订单原因
     */
    @Alias("ORD_REASON")
    private String ordReason;
    /**
     * 价格清单类型，价格清单    05	IDOC无此字段	参考原订单，可空
     */
    @Alias("PRICE_LIST")
    private String priceList;
    /**
     * 赊销标记，现销/赊销（0-现销,1-赊销）	IDOC无此字段	参考原订单，可空
     */
    @Alias("ZSXFLAG")
    private String zsxflag;
    /**
     * 货币码，币种
     */
    @Alias("H_CURR")
    private String hCurr;
    /**
     * 参考单据的单据编号：参考的发票号
     */
    @Alias("REF_DOC")
    private String refDoc;
    /**
     * 使用：空
     */
    @Alias("ABRVW")
    private String abrvw;
    /**
     * 员工工号：空
     */
    @Alias("ZZEPMID")
    private String zzepmid;
    /**
     * 操作人：空
     */
    @Alias("BNAME")
    private String bname;
    /**
     * 中台单号：空
     */
    @Alias("PURCH_NO_S")
    private String purchNoS;
    /**
     * 发货日期：空
     */
    @Alias("MAHDT")
    private String mahdt;
    /**
     * 整车自动单标记：空
     */
    @Alias("VSNMR_V")
    private String vsnmrV;
    /**
     * 定金/保证金固定金额：空
     */
    @Alias("ZDJGDJE")
    private String zdjgdje;
    /**
     * 皮重承担方：空
     */
    @Alias("ZTAREF")
    private String ztaref;
    /**
     * 每件皮重(KG)：空
     */
    @Alias("ZTARE")
    private Double ztare;
}
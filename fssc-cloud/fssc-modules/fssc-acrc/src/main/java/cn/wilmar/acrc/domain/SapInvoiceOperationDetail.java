package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: SapInvoiceOperationDetail
 * @Description: SAP发票操作明细
 * @Author: yangmingrui
 * @CreateAt: 2024-03-02 15:33
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-02 15:33
 * @Comments: SAP发票操作明细
 * @version: V1.0
 */
@Data
public class SapInvoiceOperationDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 系统发票
     */
    @Alias("VBELNFP")
    private String vbelnfp;
    /**
     * 系统发票行项目
     */
    @Alias("POSNR")
    private String posnr;
    /**
     * 提单
     */
    @Alias("VBELNTD")
    private String vbelntd;
    /**
     * 销售订单
     */
    @Alias("VBELNDD")
    private String vbelndd;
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
     * 产品组
     */
    @Alias("SPART")
    private String spart;
    /**
     * 对账匹配单号
     */
    @Alias("ZPPID")
    private String zppid;
    /**
     * 客户名称
     */
    @Alias("KHNAME")
    private String khname;
    /**
     * 客户采购订单号
     */
    @Alias("BSTKD")
    private String bstkd;
    /**
     * 客户收货号
     */
    @Alias("BOLNR")
    private String bolnr;
    /**
     * 客户新采购订单号
     */
    @Alias("ZCNEWPO")
    private String zcnewpo;
    /**
     * 物料
     */
    @Alias("MATNR")
    private String matnr;
    /**
     * 物料描述
     */
    @Alias("MAKTX")
    private String maktx;
    /**
     * 规格
     */
    @Alias("GROES")
    private String groes;
    /**
     * 销售数量
     */
    @Alias("FKIMG")
    private BigDecimal fkimg;
    /**
     * 销售单位
     */
    @Alias("VRKME")
    private String vrkme;
    /**
     * 折后金额（未税）
     */
    @Alias("ZHWSJE")
    private String zhwsje;
    /**
     * 折后金额（含税）
     */
    @Alias("ZHHSJE")
    private String zhhsje;
    /**
     * ZDF反馈金额
     */
    @Alias("ZDFFKJE")
    private String zdffkje;
    /**
     * 创建人
     */
    @Alias("UNAME")
    private String uname;
    /**
     * 创建日期
     */
    @Alias("DATUM")
    private String datum;
    /**
     * 创建时间
     */
    @Alias("TIMES")
    private String times;
    /**
     * 对账方式
     */
    @Alias("DZFS")
    private String dzfs;
    /**
     * 对账批次号
     */
    @Alias("DZPCID")
    private String dzpcid;
    /**
     * 信贷控制范围
     */
    @Alias("KKBER")
    private String kkber;
    /**
     * 结算单号
     */
    @Alias("JSD")
    private String jsd;
    /**
     * 折前含税金额
     */
    @Alias("ZQHSJE")
    private String zqhsje;
    /**
     * 店别号
     */
    @Alias("DBH")
    private String dbh;
    /**
     * CCP门店
     */
    @Alias("CCPMD")
    private String ccpmd;
    /**
     * 拆分标识
     */
    @Alias("ZCF")
    private String zcf;
    /**
     * 共享维护新采购订单号
     */
    @Alias("ZARPO")
    private String zarpo;
}

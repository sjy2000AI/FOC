package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: ItKpgz
 * @description: 同步智能对账系统配置数据至SAP
 * @author: guofeng5
 * @createAt: 2024-02-18 16:03
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-18 16:03
 * @comments: 开票规则信息
 * @version: V1.0
 */
@Data
public class ItKpgz implements Serializable {
    @Alias("BUKRS")
    private String bukrs;
    @Alias("VKORG")
    private String vkorg;
    @Alias("KUNNR")
    private String kunnr;
    @Alias("KNAME")
    private String kname;
    @Alias("KONZS")
    private String konzs;
    @Alias("KDGRP")
    private String kdgrp;
    @Alias("KTEXT")
    private String ktext;
    @Alias("SYB")
    private String syb;
    @Alias("YNAME")
    private String yname;
    @Alias("YTEL")
    private String ytel;
    @Alias("YMAIL")
    private String ymail;
    @Alias("SNAME")
    private String sname;
    @Alias("STEL")
    private String stel;
    @Alias("SMAIL")
    private String smail;
    @Alias("XNAME")
    private String xname;
    @Alias("XTEL")
    private String xtel;
    @Alias("XMAIL")
    private String xmail;
    @Alias("KPDZ")
    private String kpdz;
    @Alias("ZDXX")
    private String zdxx;
    @Alias("LYXX")
    private String lyxx;
    @Alias("DZRULE")
    private String dzrule;
    @Alias("DISCOUNT")
    private String discount;
    @Alias("DZTIME")
    private String dztime;
    @Alias("BSOURCE")
    private String bsource;
    @Alias("FKART")
    private String fkart;
    @Alias("KPSJ")
    private String kpsj;
    @Alias("FPHB")
    private String fphb;
    @Alias("JTYQ_2")
    private String jtyq2;
    @Alias("FPCF")
    private String fpcf;
    @Alias("JTYQ_3")
    private String jtyq3;
    @Alias("FPBZ")
    private String fpbz;
    @Alias("JTYQ_4")
    private String jtyq4;
    @Alias("QDDY")
    private String qddy;
    @Alias("JTYQ_6")
    private String jtyq6;
    @Alias("SPSJ")
    private String spsj;
    @Alias("JPRULE")
    private String jprule;
    @Alias("PSMATCH")
    private String psmatch;
    @Alias("RECEIPT")
    private String receipt;
    @Alias("DELFLAG")
    private String delflag;
    @Alias("BJAMOUNT")
    private String bjamount;
    @Alias("BJQUANTITY")
    private String bjquantity;
    @Alias("DZJSD")
    private String dzjsd;
    @Alias("MDTXT")
    private String mdtxt;
    @Alias("SXSBBJ")
    private String sxsbbj;
    @Alias("KOSTL")
    private String kostl;
    @Alias("TIMES")
    private String times;
    @Alias("UNAME")
    private String uname;
    @Alias("DATUM")
    private String datum;
    @Alias("TIMES1")
    private String times1;
    @Alias("DATUM1")
    private String datum1;
    @Alias("UNAME1")
    private String uname1;
    @Alias("QZFS")
    private String qzfs;
    @Alias("SNAME1")
    private String sname1;
    @Alias("STEL1")
    private String stel1;
    @Alias("SMAIL1")
    private String smail1;
    @Alias("SNAME2")
    private String sname2;
    @Alias("STEL2")
    private String stel2;
    @Alias("SMAIL2")
    private String smail2;
    @Alias("KHKPXE")
    private String khkpxe;
    @Alias("KPXGGZ")
    private String kpxggz;
    @Alias("KHKPXL")
    private String khkpxl;
    @Alias("KHKPXLDW")
    private String khkpxldw;
    @Alias("KPPL")
    private String kppl;
    @Alias("UNAMEZH")
    private String unamezh;
    @Alias("UNAME1ZH")
    private String uname1zh;
    @Alias("ZSFXGGF")
    private String zsfxggf;
    @Alias("TRIGGER_PROCESS")
    private String triggerProcess;
    @Alias("DATA_SOURCE")
    private String dataSource;
    @Alias("ZXHQD")
    private String zxhqd;
    @Alias("ZTHHB")
    private String zthhb;
    @Alias("ZTHDXDK")
    private String zthdxdk;
}
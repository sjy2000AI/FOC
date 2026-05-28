package com.ruoyi.system.domain.vo.mdm;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.core.domain.idoc.IdocBase;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain.vo
 * @ClassName: MdmSapSoItemVO
 * @Description: SAP销售订单行项目idoc VO
 * @Author: yangmingrui
 * @CreateAt: 2024-02-02 14:11
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-02 14:11
 * @Comments: SAP销售订单行项目idoc结构-ZSGSD011
 * @version: V1.0
 */
@Data
public class MdmSapSoItemVO extends IdocBase implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String vbeln;
    private String posnr;
    private String erdat;
    private String vstel;
    private String ernam;
    private String erzet;
    private String inco1;
    private String inco2;
    private String traty;
    private String vsart;
    private String konda;
    private String lprio;
    private String erji;
    private String yiji;
    private String matnr;
    private String vrkme;
    private String lgort;
    private String charg;
    private String werks;
    private String lgortTxt;
    private String werksTxt;
    private String dalei;
    private String xilei;
    private String xxlei;
    private String matkl;
    private String pstyv;
    private String kdmat;
    private String arktx;
    private BigDecimal ntgew;
    private BigDecimal brgew;
    private String gewei;
    private String umvkz;
    private String umvkn;
    private BigDecimal uebto;
    private BigDecimal untto;
    private String spart;
    private String vgbel;
    private String vgpos;
    private String zpiece;
    private String ztaref;
    private BigDecimal ztare;
    private String bstkd;
    private BigDecimal groes;
    private String gbsta;
    private String posexE;
    private String werksOld;
    private String vstelOld;
    private String pmatn;
    private String abgru;
    private BigDecimal netwr;
    private String waerk;
    private BigDecimal kwmeng;
    private String zmark;
    private String zdate;
    private BigDecimal volum;
    private String voleh;
    private String kpein;
    private BigDecimal netpr;
    private String taxm1;
    private String ktgrm;
    private String zzcmy;
    private String zjjdate;
    private String zjjtime;
    private String salesman;

    private String pltVkorg;
    @JsonProperty(value = "wlzhh_1")
    @Alias("wlzhh_1")
    private String wlzhh;
    private String tqcode;
    private String zxsgw;
    private BigDecimal kzwi1;
    private BigDecimal kzwi2;
    private BigDecimal mwsbp;
    private String bzirk;
    private String bztxt;
    private String zterm;
    private BigDecimal kursk;
    private String prsdt;
    private String fkdat;
    private String bstdk;
    private String ztrtp;
    private String butxt;
    private BigDecimal zmeng;
    private String zieme;
    private String zsdqd;
    private String reqNo;
    private String zlossf;
    private BigDecimal zloss;

    private List<MdmSapSoItemCondVO> soItemConditionLst;
}

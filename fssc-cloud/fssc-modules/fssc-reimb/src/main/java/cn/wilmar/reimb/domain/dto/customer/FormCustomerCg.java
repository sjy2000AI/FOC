package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户常规数据
 * @date 2025/4/27 14:45
 */
@Data
@ApiModel(value = "客户常规数据")
public class FormCustomerCg {
    private Long id;
    private String businessId;
    private String processId;
    private String assgnmId;
    private String bpHeader;
    private String aufsd;
    private String bahne;
    private String begru;
    private String bran1;
    private String bran2;
    private String bran3;
    private String bran4;
    private String bran5;
    private String brobj;
    private String cassd;
    private String ccc01;
    private String ccc02;
    private String ccc03;
    private String ccc04;
    private String cfopc;
    private String cityc;
    private String civve;
    private String counc;
    private String country;
    private String cusBahns;
    private String cusDtams;
    private String cusFiskn;
    private String cusKonzs;
    private String cusLangu;
    private String sptxt;
    private String cusLifnr;
    private String name1Lifnr;
    private String cusLoevm;
    private String cusNodel;
    private String cusSperr;
    private String cusStkza;
    private String cusStkzu;
    private String cusVbund;
    private String name1Vbund;
    private String cusXzemp;
    private String dtaws;
    private String faksd;
    private String fityp;
    private String jmjah;
    private String jmzah;
    private String j1kfrepr;
    private String j1kftbus;
    private String j1kftind;
    private String katr1;
    private String vtextKatr1;
    private String katr10;
    private String katr2;
    private String katr3;
    private String katr4;
    private String katr5;
    private String katr6;
    private String katr7;
    private String katr8;
    private String katr9;
    private String kdkg1;
    private String kdkg2;
    private String kdkg3;
    private String kdkg4;
    private String kdkg5;
    private String knrza;
    private String ktokd;
    private String txt30;
    private String kukla;
    private String kunnr;
    @ApiModelProperty(value = "客户名称")
    private String name1Kunnr;
    private String land1;
    private String lifsd;
    private String locco;
    private String milve;
    private String niels;
    private String periv;
    private String pymtMeth;
    private String region;
    private String umjah;
    private String umsa1;
    private String uwaer;
    private String xicms;
    private String xsubt;
    private String xxipi;
    private String katr1f;
}

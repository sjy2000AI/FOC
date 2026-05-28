package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户公司层数据
 * @date 2025/4/27 15:10
 */
@ApiModel(value = "客户公司层数据")
@Data
public class FormCustomerCompany implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String businessId;
    private String processId;
    private String assgnmId;
    private String bpHeader;
    private String company;
    private String butxt;
    private String cusAkont;
    private String txt50Skat;
    private String cusAltkn;
    private String cusBegru;
    private String cusBlnkz;
    private String cusBrobj;
    private String cusBusab;
    private String cusBwber;
    private String cusCessn;
    private Date cusDatlz;
    private String cusEikto;
    private String cusFdgrv;
    private String cusFrgrp;
    private String cusFutur;
    private String cusGuzte;
    private String cusHbkid;
    private String cusHwaer;
    private String cusIntad;
    private String cusKtopl;
    private String cusKultg;
    private String cusKverm;
    private String cusLand1;
    private String cusLoevb;
    private String cusMgrup;
    private String cusNdelc;
    private String cusOvdue;
    private String cusPernr;
    private String cusSperb;
    private String cusTlfns;
    private String cusTlfxs;
    private String cusTogru;
    private String cusUzawe;
    private String cusVzskz;
    private String cusWebtr;
    private String cusXausz;
    private String cusXdezv;
    private String cusXedip;
    private String cusXpore;
    private String cusXverr;
    private String cusZahls;
    private String cusZgrup;
    private Date cusZindt;
    private String cusZinrt;
    private String cusZsabe;
    private String cusZterm;
    private String text1;
    private String cusZuawa;
    private String cusZwels;
    private String ekvbd;
    private String knrzb;
    private String knrze;
    private String lockb;
    private String perkz;
    private String remit;
    private String sregl;
    private String urlid;
    private Date verdt;
    private String vlibb;
    private String vrbkz;
    private String vrsdg;
    private String vrsnr;
    private String vrspr;
    private String vrszl;
    private String wakon;
    private String wbrsl;
    private String xzver;
    private String zamib;
    private String zamim;
    private String zamio;
    private String zamir;
    private String zamiv;
}

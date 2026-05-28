package cn.wilmar.reimb.domain.dto.customer;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户主数据抬头表
 * @date 2025/4/27 14:33
 */
@ApiModel(value = "客户主数据抬头表")
@Data
public class FormMdgHead {
    private String businessId;
    private String processId;
    private String applicant;
    private String applicantTxt;
    private String companyCode;
    private String companyTxt;
    private String department;
    private String departmentTxt;
    private String applicantLevel;
    private String applicantLevelTxt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createAt;

    private String createBy;
    private String businessType;
    private String businessTypeTxt;
    private String createByTxt;
    private String createByContact;
    private String usmdCrequest;
    private String usmdCreqType;
    private String orderType;
    private String opType;
    private String opTypeDesc;
    @ApiModelProperty(value = "申请原因")
    private String usmdCreqText;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date modifyAt;

    private String modifyBy;
    private String modifyByTxt;
    private String account;
    private String accblcrea;
    private String accblplan;
    private String accblpost;
    private String accdel;
    private String txtlg;
    private String txtsh;
    private String accgrpacc;
    private String fsiacc;
    private String celemcat;
    private String katypText;
    private String acctyp;
    private String zzaccstat;
    private String procType;
    private String usmdCreateBy;
    private String usmdCreateByTxt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date usmdCreateAt;

    private String etxtsh;
    private String etxtlg;
    private String taxnuml;
    private String name1;
    private String name2;
    private String name3;
    private String name4;
    private String lifnr;
    private String zsupcat;
    private String zsupcatDes;
    private String zloc;
    private String zlocDes;
    private String zsubsys;
    private String zsubsysDes;
    private String refPosta;
    private String rfePost;
    private String zcity;
    private String zcityDes;
    private String zcounty;
    private String zcountyDes;
    private String street;
    private String postCod2;
    private String poBox;
    private String tExtens;
    private String fExtens;
    private String eAddress;
    private String zsubgrp;
    private String zsubgrpnm;
    private String zregdcap;
    private String zcurr;
    private String ltext;
    private String zlglrep;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date zregdt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date zbtdtfrm;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date zbtdtto;

    private String ktokk;
    private String vbund;
    private String venKunnr;
    private String sort1Ad;
    private String name1f;
    private String name2f;
    private String zregdcapf;
    private String zcurrf;
    private String zregdtf;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date zbtdtfrmf;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date zbtdttof;

    private String zlglrepf;
    private String streetf;
    private String bezei;
    private String werks;
    private String werksTxt;
    private String producer;
    private String producerTxt;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date datab;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date datbi;

    private String zxq;
    private String ztp;
    private String product;
    private String zpdname;
    private String zstras;
    private String zname;
    private String ztel1;
    private String zdj;
    private String zdjName;
    private String zqg;
    private String zqgName;
    private String ztecly;
    private String ztcname;
    private String ztrsg;
    private String ztrsgname;
    private String zblock;
    private String zdele;
    private String zreason;
    private String status;
    private String zzmfrFlg;
    private String zzbblck;
    private String partnerType;
    private String partnerTypeTxt;
    private String hrCompanyCode;
    private String hrCompanyText;
    private String nameText;
    private String adid;
    private String kunner;
    private String vkorgType;
    private String zywx;
    private String vkorg;
    private String zzepmid;
    private String zglfbs;
    private String zzbqxbs;
    private String sourceSystem;
    private String zzsubgrpX;
    private String zxgtxt;
    //中台新增字段  2024年3月20日 llw
    private String evaFlag;
    private String evaUrl;
    private String zywxms;

    private BigDecimal estimateSales;

    private String vtextVkorg;
    private String cityTxt;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date devSt;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date devEn;
    //客户类型编码
    @ApiModelProperty(value = "客户类型编码")
    private String kvgr3;
    @ApiModelProperty(value = "客户类型描述")
    private String bezeiKvgr3;

    private String zepmidMas;
    private String subBillFlag;
    private String mulChanCatCode; // 多渠道分类编码
    private String mulChanCatName; // 多渠道分类描述
}

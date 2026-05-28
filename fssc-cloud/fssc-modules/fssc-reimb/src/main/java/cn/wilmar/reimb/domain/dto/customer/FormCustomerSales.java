package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户销售数据
 * @date 2025/4/27 15:15
 */
@Data
@ApiModel(value = "销售组织")
public class FormCustomerSales implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String businessId;
    private String processId;
    private String assgnmId;
    private String bpHeader;
    private String spart;
    private String vtextSpart;
    private String vkorg;
    @ApiModelProperty(value = "销售组织名称")
    private String vtextVkorg;
    private String vtweg;
    private String vtextVtweg;
    private String antlf;
    private String autlf;
    private String awahr;
    private String bokre;
    private String bzirk;
    private String bztxt;
    private String chspl;
    private String csdAgrel;
    private String csdAufsd;
    private String csdBegru;
    private String csdBlind;
    private String csdBrobj;
    private String csdCassd;
    private String csdEikto;
    private String csdFaksd;
    private String csdInco1;
    private String bezei;
    private String csdInco2;
    private String csdLangu;
    private String csdLifsd;
    private String csdLoevm;
    private String csdMegru;
    private String csdMeins;
    private String csdPrfre;
    private String csdVsbed;
    private String vsbedBez;
    private String csdWaers;
    private String ktextCurt;
    private String csdZterm;
    private String text1;
    private String kabss;
    private String kalks;
    private String bezei20;
    private String kdgrp;
    @ApiModelProperty(value = "客户组(所属系统)")
    private String vtxtk;
    private String kkber;
    private String klabc;
    private String konda;
    private String ktgrd;
    private String vtextKtgrd;
    private String kurst;
    private String kvgr1;
    private String kvgr2;
    //客户类型编码
    @ApiModelProperty(value = "客户类型编码")
    private String kvgr3;
    //客户类型描述
    @ApiModelProperty(value = "客户类型描述")
    private String bezeiKvgr3;
    private String kvgr4;
    private String kvgr5;
    private String kzazu;
    private String kztlf;
    private String lprio;
    private String mrnkz;
    private String perfk;
    private String perrl;
    private String pltyp;
    private String podkz;
    private String podtg;
    private String pvksm;
    private String rdoff;
    private String uebtk;
    private String uebto;
    private String untto;
    private String versg;
    private String vkbur;
    private String bezeiVkbur;
    private String vkgrp;
    private String bezeiVkgrp;
    private String vsort;
    private String vwerk;
    private String name1;
    private String zzfpyjdz;
    private String zzhflag;
    private String zywxSale;
    @ApiModelProperty(value = "业务线描述")
    private String zywxms;
    private String zzepmid;

    private String kunnr;
    private String kunnrTxt;
    private String bukrs;
    private String butxt;
    private String zzhbz;
    private String zzhbzms;
    private String ptext;
    private String vtextKonda;
    private String zxlqsxt;
    private Date zqhrq;
    private String zxdqy;
    private String zxdqyms;
    private Date zzksrq;
    private Date zzjsrq;
    private String zzhzgs;
    private String zzzjycp;
    private String zzndpjed;
    private String zzjcxx;
    private String zzywzj;
    private String zzywrs;
    private String zznqrs;
    private String zzshcs;
    private String zzckmj;
    private String zyklx;
    private String zyklxms;
    private String zkxtdm;
    private String zkxtdmms;
    private String zyysdm;
    private String zyysdmms;
    private String zzcyqud;
    private String zcyqudms;
    private String zqdx;
    private String zqdxms;
    private String zsfysbz;
    private String zxbflag;
    private Date zxbkssj;
    private String zjxsdw;
    private String zjxsfjfl;
    private String zjxsdwms;
    private String zjxsfjflms;
    //价格清单
    @ApiModelProperty(value = "价格清单")
    private String plqd;
    //现代渠道所属区域
    @ApiModelProperty(value = "现代渠道所属区域")
    private String xdqdsqy;
    //客户小类编码
    @ApiModelProperty(value = "客户小类编码")
    private String smallTypeCode;
    //客户小类描述
    @ApiModelProperty(value = "客户小类描述")
    private String smallTypeTxt;
    //客户大类编码
    @ApiModelProperty(value = "客户大类编码")
    private String bigTypeCode;
    //客户大类描述
    @ApiModelProperty(value = "客户大类描述")
    private String bigTypeTxt;
    //发票邮寄联系电话
    @ApiModelProperty(value = "发票邮寄联系电话")
    private String invoiceContactNumber;
    //发票邮寄联系人
    @ApiModelProperty(value = "发票邮寄联系人")
    private String invoiceContact;
    //MINI分
    @ApiModelProperty(value = "MINI分")
    private String zzmins;

    private String wholesaleCirculationCode;
    private String wholesaleCirculationDesc;
    private String miniCode;
    private String miniDesc;
    //关户原因
    @ApiModelProperty(value = "关户原因")
    private String accountCloseReason;
    //关户原因备注
    @ApiModelProperty(value = "关户原因备注")
    private String accountCloseRemarks;
    //是否减免保证金
    @ApiModelProperty(value = "是否减免保证金", notes = "Y:是,N:否")
    private String exemptionBond;
}

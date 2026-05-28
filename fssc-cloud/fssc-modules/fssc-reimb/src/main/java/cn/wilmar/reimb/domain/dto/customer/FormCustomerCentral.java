package cn.wilmar.reimb.domain.dto.customer;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapInvalidXFlagDeserializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 集团层数据
 * @date 2025/4/27 14:39
 */
@Data
@ApiModel(value = "基本信息")
public class FormCustomerCentral {
    private Long id;
    private String businessId;
    private String processId;
    private String bpHeader;
    private Date birthdt;
    private String birthpl;
    private String bpext;
    private String bpkind;
    private String text40Bpkind;
    private String buLangu;
    private String buSort1;
    private String buSort2;
    private String cndsc;
    private String contact;
    private Date deathdt;
    private String emplo;
    private String gender;
    private String initialsb;
    private String jobgr;
    private String legalOrg;
    private String lgalEnty;
    private String lnguCorr;
    private String location1;
    private String location2;
    private String location3;
    private Date lquidDat;
    private String marst;
    private String mcname1;
    private String mcname2;
    private String nameGrp1;
    private String nameGrp2;
    private String nameLast;
    private String nameLst2;
    private String nameOrg1;
    private String nameOrg2;
    @ApiModelProperty(value = "客户名称")
    private String customerFullName;
    private String nameOrg3;
    private String nameOrg4;
    private String namFirst;
    private String namLast2;
    private String nanmiddle;
    private String natio;
    private String natpers;
    private String nickName;
    private String nme1Text;
    private String ntrleased;
    private String objhasbp;
    private String prefix1B;
    private String prefix2B;
    private String printMod;
    private String prtgrptyp;
    private String refcentrl;
    private String refCen;
    private String refCentr;
    private String landx;
    private String source;
    private String titleBp;
    private String titleLet;
    private String ttleAca1;
    private String ttleAca2;
    private String ttleRoyl;
    private String xblck;
    private String xdele;
    private String zzbpuid;
    private java.sql.Date zzbtdtfrm;
    private java.sql.Date zzbtdtto;
    private String zzch;
    private String zzhy;
    private String brtxt;
    private String zzhzsj;
    private String zzinvAdr;
    private String zzjgdm;
    private String zznsrzz;
    private String ktext;
    private String zzsubgrp;
    private String zzyygm;
    private String tNumber;
    private String zzqylx;
    //added by yangcheng 2023年6月19日13:35:16客户流程优化
    private String nameOrg1f;
    private String nameOrg2f;
    private String zzregdcapf;
    private String zzregcurrf;
    private String foundDatf;
    private String zzbtdtfrmf;
    private String zzbtdttof;
    private String zzlglrepf;
    private String zzszzczbf;
    private String zzqyztf;
    private String zzchf;
    private String zzjgdmf;
    private String zzhzsjf;
    private String zzyygmf;
    private String zzqylxf;
    private String publicEmailFLag;

    // 所属集团
    @ApiModelProperty(value = "所属集团")
    private String zzsubgrpnm;

    // 注册资本
    @ApiModelProperty(value = "注册资本")
    private String zzregdcap;

    // 实收注册资本
    @ApiModelProperty(value = "实收注册资本")
    private String zzszzczb;

    // 注册币种
    @ApiModelProperty(value = "注册币种")
    private String zzregcurr;

    // 法定代表人
    @ApiModelProperty(value = "法定代表人")
    private String zzlglrep;

    // 成立日期
    @ApiModelProperty(value = "成立日期")
    private Date foundDat;

    // 企业状态
    @ApiModelProperty(value = "企业状态")
    private String zzqyzt;

    // 对公邮箱
    @ApiModelProperty(value = "对公邮箱")
    private String publicEmail;

    // 是否窜货未处理
    @ApiModelProperty(value = "是否窜货未处理", notes = "1:是，0:否")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer chwclX;

    // 是否黑名单
    @ApiModelProperty(value = "是否黑名单", notes = "1:是，0:否")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer zzbblck;
}

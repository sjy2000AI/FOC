package com.ruoyi.system.domain.vo.mdm;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapInvalidXFlagDeserializer;
import com.ruoyi.common.core.domain.idoc.IdocBase;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain.vo
 * @ClassName: MdmSapSoHeadVO
 * @Description: SAP销售订单抬头idoc VO
 * @Author: yangmingrui
 * @CreateAt: 2024-02-02 14:11
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-02 14:11
 * @Comments: SAP销售订单抬头idoc结构-ZSGSD010
 * @version: V1.0
 */
@Data
public class MdmSapSoHeadVO extends IdocBase implements Serializable {

    private static final long serialVersionUID = 1L;

    private String	spart;
    private String	spart_txt;
    private String	vtweg;
    private String	vtweg_txt;
    private String	zpiece;
    private String	bstkd;
    private String	auart;
    private String	lfstk;
    private String	lifsk;
    private String	zdjgdje;
    private String	vbeln_S;
    private String	billtype;
    private String	purch_no_s;
    private String	transportcode_sap;
    private Date	audat;
    private String	vbtyp;
    private String	vkgrp;
    private String	knumv;
    private String	vdatu;
    private String	zvalif;
    private String	zvalit;
    private String	numb6;
    private String	zzshzt;
    private String	zmark;
    private String	zdingj;
    private String	zdate;
    private String	hpdate;
    private String	hprate;
    private String	zlossf;
    private String	zloss;
    private String	stsma;
    private String	hcustcode_sap;
    private List<MdmSapSoItemVO> soItemLst;
    private String	zywx;
    private String	kunnr;
    private String	kostl;
    private String	wtype;
    private String	wtype_txt;
    private String	gbstk;
    private String	zzsys;

    @ApiModelProperty(value = "删除标识", notes = "(0:正常1:删除)")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer	delflg;
    private String	konda;
    private String	target_sys_id;
    private String	vkorg_txt;
    private String	kkber;
    private String	vbeln;
    private Date erdat;
    private String	ernam;
    private String	erzet;
    private String	vkorg;
    private String	inco1;
    private String	vsbed;
    private String	vsart;
    private String cscode;
    private String cstext;
    private String mydd;
}

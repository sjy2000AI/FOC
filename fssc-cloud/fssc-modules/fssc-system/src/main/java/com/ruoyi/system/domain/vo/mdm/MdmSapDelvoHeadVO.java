package com.ruoyi.system.domain.vo.mdm;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.ruoyi.common.core.config.jackson.SapInvalidXFlagDeserializer;
import com.ruoyi.common.core.domain.idoc.IdocBase;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.domain.vo
 * @ClassName: MdmSapDelvoHeadVO
 * @Description: SAP提单抬头idoc VO
 * @Author: yangmingrui
 * @CreateAt: 2024-02-04 13:55
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-04 13:55
 * @Comments: SAP提单抬头idoc结构-ZSGSD001
 * @version: V1.0
 */
@Data
public class MdmSapDelvoHeadVO extends IdocBase implements Serializable {

    private static final long serialVersionUID = 1L;

    private String	target_sys_id;
    private String	vkorg_txt;
    private String	xkorg;
    private String	aenam;
    private String	zzsys_so;
    private String	znmod;
    private String	kkber;
    private String	kkber_txt;
    private String	kdgrp;
    private String	kdgrp_txt;
    private String	zpdate;
    private String	ztype;
    private String	zbthb;
    private String	cfbukrs;
    private String	zglfbs;
    private String	lfdat;
    private String	lfuhr;
    private String	vbeln;
    private String	erdat;
    private String	vstel;
    private String	vstel_txt;
    private String	traid;
    private String	lfart;
    private String	lfart_txt;
    private String	ernam;
    private String	erzet;
    private String	vkorg;
    private String	print;
    private String	inco1;
    private String	inco2;
    private String	wadat;
    private String	wadat_ist;
    private String	vsbed;
    private String	vsbed_txt;
    private String	traty;
    private String	traty_txt;
    private String	vsart;
    private String	vsart_txt;
    private String	anzpk;
    private String	lifex;
    private String	faksk;
    private String	cmgst;
    private String	wbstk;
    private String	vkorg_m;
    private String	wtype;
    private String	wtype_txt;
    private String	zdate2;
    private String	ztime2;
    private String	gbstk;
    private String	zvbeln_vy;
    private String	print_flag;
    private String	zzcdid;
    private String	zzsys;

    @ApiModelProperty(value = "删除标识", notes = "(0:正常1:删除)")
    @JsonDeserialize(using = SapInvalidXFlagDeserializer.class)
    private Integer	delflg;

    private String	ztplp;
    private String	flag;
    private String	zzlbs;
    private String	fkstk;
    private String	konda;
    private String	sdabw;
    private List<MdmSapDelvoHeadTxtVO> delvoHeadTextLst;
    private List<MdmSapDelvoItemVO>	delvoItemLst;
    private List<MdmSapDelvoPartVO>	delvoPartLst;
}

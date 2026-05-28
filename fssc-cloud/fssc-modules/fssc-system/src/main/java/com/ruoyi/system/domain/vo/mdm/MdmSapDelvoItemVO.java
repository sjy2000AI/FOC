package com.ruoyi.system.domain.vo.mdm;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.domain.vo
 * @ClassName: MdmSapDelvoItemVO
 * @Description: SAP提单行项目idoc VO
 * @Author: yangmingrui
 * @CreateAt: 2024-02-04 14:15
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-04 14:15
 * @Comments: SAP提单行项目idoc结构-ZSGSD005
 * @version: V1.0
 */
@Data
public class MdmSapDelvoItemVO extends IdocBase implements Serializable {

    private static final long serialVersionUID = 1L;

    private String	lprio;
    private String	mbuhr;
    private String	lfimg_S;
    private String	art;
    private String	qmflag;
    private String	uepos;
    private String	zkunb;
    private String	cfposnr;
    private String	spart2;
    private String	spart2_txt;
    private String	cfmatnr;
    private String	cfwerks;
    private String	cflgort;
    private String	cfmtart;
    private String	mbdat;
    private String	erji;
    private String	yiji;
    private List<MdmSapDelvoItemTxtVO> delvoItemTextLst;
    private String	posnr;
    private String	matnr;
    private String	lfimg;
    private String	vrkme;
    private String	lgort;
    private String	charg;
    private String	werks;
    private String	lgort_txt;
    private String	werks_txt;
    private String	dalei;
    private String	xilei;
    private String	xxlei;
    private String	matkl;
    private String	pstyv;
    private String	vgtyp;
    private String	kdmat;
    private String	arktx;
    private String	ntgew;
    private String	brgew;
    private String	gewei;
    private String	umvkz;
    private String	umvkn;
    private String	uebto;
    private String	untto;
    private String	uecha;
    private String	ladgr;
    private String	tragr;
    private String	mtart;
    private String	xchpf;
    private String	vkbur;
    private String	spart;
    private String	spart_txt;
    private String	vtweg;
    private String	vtweg_txt;
    private String	kvgr3;
    private String	vgbel;
    private String	vgpos;
    private String	bwart;
    private String	sobkz;
    private String	zpiece;
    private String	ztaref;
    private String	ztare;
    private String	bstkd;
    private String	lgort_sto;
    private String	auart;
    private String	lfstk;
    private String	groes;
    private String	lgort_sort2;
    private String	lgort_sto_adr;
    private String	meins;
    private String	hsdat;
    private String	gbsta;
    private String	gbstk;

}

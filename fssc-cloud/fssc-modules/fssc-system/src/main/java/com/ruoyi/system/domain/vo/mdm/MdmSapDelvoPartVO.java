package com.ruoyi.system.domain.vo.mdm;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import lombok.Data;

import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.domain.vo
 * @ClassName: MdmSapDelvoPartVO
 * @Description: SAP提单合作伙伴idoc VO
 * @Author: yangmingrui
 * @CreateAt: 2024-02-04 14:13
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-04 14:13
 * @Comments: SAP提单合作伙伴idoc结构-ZSGSD004
 * @version: V1.0
 */
@Data
public class MdmSapDelvoPartVO extends IdocBase implements Serializable {

    private static final long serialVersionUID = 1L;

    private String	street;
    private String	city1;
    private String	country;
    private String	region;
    private String	post_code1;
    private String	region_txt;
    private String	city2;
    private String	fax_number;
    private String	tel_number;
    private String	str_suppl1;
    private String	str_suppl2;
    private String	name4;
    private String	home_city;
    private String	knref;
    private String	parvw;
    private String	parid;
    private String	name1;
    private String	name2;
}

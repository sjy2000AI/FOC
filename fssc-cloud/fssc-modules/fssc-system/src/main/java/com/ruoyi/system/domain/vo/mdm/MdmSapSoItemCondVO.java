package com.ruoyi.system.domain.vo.mdm;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import lombok.Data;

import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain.vo
 * @ClassName: MdmSapSoItemCondVO
 * @Description: SAP销售订单定价idoc VO
 * @Author: yangmingrui
 * @CreateAt: 2024-02-02 14:12
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-02 14:12
 * @Comments: SAP销售订单定价idoc结构-ZSGSD013
 * @version: V1.0
 */
@Data
public class MdmSapSoItemCondVO extends IdocBase implements Serializable {

    private static final long serialVersionUID = 1L;

    private String	kposn;
    private String	kschl;
    private String	kawrt;
    private String	kmein;
    private String	kumza;
    private String	kumne;
    private String	knumh;
    private String	kwert;
    private String	kpein;
    private String	waers;
    private String	kbetr;
}

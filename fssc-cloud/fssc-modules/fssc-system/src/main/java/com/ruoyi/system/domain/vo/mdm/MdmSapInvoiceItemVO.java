package com.ruoyi.system.domain.vo.mdm;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain.vo
 * @ClassName: MdmSapInvoiceItemVO
 * @Description: SAP系统发票行项目idocVO
 * @Author: yangmingrui
 * @CreateAt: 2024-02-01 15:38
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-01 15:38
 * @Comments: SAP系统发票行项目idoc结构-ZSGSD021
 * @version: V1.0
 */
@Data
public class MdmSapInvoiceItemVO extends IdocBase implements Serializable {

    private static final long serialVersionUID = 1L;

    private String werks;

    private String vbeln;

    private String bstkd;

    private String meins;

    private String werks_txt;

    private String vrkme;

    private BigDecimal brgew;

    private String gewei;

    private BigDecimal ntgew;

    private BigDecimal kzwi2;

    private BigDecimal kzwi1;

    private String umvkz;

    private String umvkn;

    private String matnr;

    private String posnr;

    private String arktx;

    private String vgbel;

    private String vgpos;

    private String aubel;

    private BigDecimal fkimg;

    private String aupos;

}

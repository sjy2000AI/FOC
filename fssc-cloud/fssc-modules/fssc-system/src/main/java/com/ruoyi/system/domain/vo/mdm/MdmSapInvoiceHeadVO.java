package com.ruoyi.system.domain.vo.mdm;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain.vo
 * @ClassName: MdmSapInvoiceHeadVO
 * @Description: SAP系统发票idocVO
 * @Author: yangmingrui
 * @CreateAt: 2024-02-01 15:30
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-01 15:30
 * @Comments: SAP系统发票idoc结构-ZSGSD020
 * @version: V1.0
 */
@Data
public class MdmSapInvoiceHeadVO extends IdocBase implements Serializable {

    private static final long serialVersionUID = 1L;

    private Date erdat;

    private String ernam;

    private String vbtyp;

    private String spart_txt;

    private String vkorg_txt;

    private String vtweg_txt;

    private String vbeln;

    private String erzet;

    private String vkorg;

    private String vtweg;

    private String spart;

    private String waerk;

    private Date fkdat;

    private String xblnr;

    private String fkart;

    private String kunag_txt;

    private String zuonr;

    private String kunag;

    private String sfakn;

    private List<MdmSapInvoiceItemVO> invoiceItems;

}

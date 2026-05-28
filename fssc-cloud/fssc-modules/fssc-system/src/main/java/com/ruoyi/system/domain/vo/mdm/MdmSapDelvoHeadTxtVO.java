package com.ruoyi.system.domain.vo.mdm;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.domain.vo
 * @ClassName: MdmSapDelvoHeadTxtVO
 * @Description: SAP提单抬头文本idoc VO
 * @Author: yangmingrui
 * @CreateAt: 2024-02-04 14:00
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-04 14:00
 * @Comments: SAP提单抬头文本idoc-ZSGSD002
 * @version: V1.0
 */
@Data
public class MdmSapDelvoHeadTxtVO extends IdocBase implements Serializable {

    private static final long serialVersionUID = 1L;

    private String	tdobject;
    private String	tdobname;
    private String	tdid;
    private String	tdspras;
    private String	langua_iso;
    private String	text_head;
    private List<MdmSapDelvoHeadTxtDetailVO> delvoHeadTextDetailLst;

}

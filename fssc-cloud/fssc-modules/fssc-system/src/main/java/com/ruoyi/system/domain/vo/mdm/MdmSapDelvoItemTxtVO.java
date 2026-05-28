package com.ruoyi.system.domain.vo.mdm;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import lombok.Data;

import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.domain.vo
 * @ClassName: MdmSapDelvoItemTxtVO
 * @Description: SAP提单行项目文本idoc VO
 * @Author: yangmingrui
 * @CreateAt: 2024-02-04 14:19
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-04 14:19
 * @Comments: SAP提单行项目文本idoc结构-ZSGSD006
 * @version: V1.0
 */
@Data
public class MdmSapDelvoItemTxtVO extends IdocBase implements Serializable {

    private static final long serialVersionUID = 1L;

    private String	tdobject;
    private String	tdobname;
    private String	tdid;
    private String	tdspras;
    private String	langua_iso;
    private String	text_item;
}

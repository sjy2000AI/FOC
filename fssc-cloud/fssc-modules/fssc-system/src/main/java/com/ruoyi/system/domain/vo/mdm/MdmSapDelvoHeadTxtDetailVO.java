package com.ruoyi.system.domain.vo.mdm;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import lombok.Data;

import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.domain.vo
 * @ClassName: MdmSapDelvoHeadTxtDetailVO
 * @Description: 提单抬头文本明细idoc VO
 * @Author: yangmingrui
 * @CreateAt: 2024-02-04 14:07
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-04 14:07
 * @Comments: 提单抬头文本明细idoc结构-ZSGSD003
 * @version: V1.0
 */
@Data
public class MdmSapDelvoHeadTxtDetailVO extends IdocBase implements Serializable {

    private static final long serialVersionUID = 1L;

    private String	tdformat;
    private String	tdline;
}

package com.ruoyi.system.domain.vo.mdm;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import com.ruoyi.common.core.domain.idoc.IdocInfo;
import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain
 * @ClassName: SapDelvoIdoc
 * @Description: SAP提单idoc
 * @Author: yangmingrui
 * @CreateAt: 2024-02-04 10:20
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-04 10:20
 * @Comments: SAP提单idoc结构-ZITSD001
 * @version: V1.0
 */
@ApiModel(value = "SAP提单Idoc信息", description = "包含完整的提单信息")
@Data
public class SapDelvoIdoc extends IdocBase implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "IDOC信息")
    private IdocInfo idocInfo;

    @ApiModelProperty(value = "提单抬头信息")
    @NotEmpty(message = "SAP提单数据报文不能为空")
    private List<MdmSapDelvoHead> delvoHead;

}

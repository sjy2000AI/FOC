package com.ruoyi.system.domain.vo.mdm;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import com.ruoyi.common.core.domain.idoc.IdocInfo;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.domain.vo.mdm
 * @ClassName: SapMaterialIdoc
 * @Description: SAP物料主数据idoc
 * @Author: yangmingrui
 * @CreateAt: 2024-03-19 22:05
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-19 22:05
 * @Comments: SAP物料主数据idoc结构
 * @version: V1.0
 */
@ApiModel(value = "SAP物料主数据Idoc信息", description = "包含完整的物料主数据信息")
@Data
public class SapMaterialIdoc extends IdocBase implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "IDOC信息")
    private IdocInfo idocInfo;

    @ApiModelProperty(value = "物料主数据信息")
    @NotEmpty(message = "SAP物料主数据报文不能为空")
    private List<MdmSapMaterialHead> matHead;

}

package com.ruoyi.system.domain.vo.mdm;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import com.ruoyi.common.core.domain.idoc.IdocInfo;
import com.ruoyi.system.api.domain.MdmSapSoHead;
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
 * @ClassName: SapSoIdoc
 * @Description: SAP销售订单idoc
 * @Author: yangmingrui
 * @CreateAt: 2024-02-02 13:56
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-02 13:56
 * @Comments: SAP销售订单idoc结构-ZITSD002
 * @version: V1.0
 */
@ApiModel(value = "SAP销售订单Idoc信息", description = "包含完整的销售订单信息")
@Data
public class SapSoIdoc extends IdocBase implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "IDOC信息")
    private IdocInfo idocInfo;

    @ApiModelProperty(value = "销售订单抬头信息")
    @NotEmpty(message = "SAP销售订单数据报文不能为空")
    private List<MdmSapSoHead> soHead;

}

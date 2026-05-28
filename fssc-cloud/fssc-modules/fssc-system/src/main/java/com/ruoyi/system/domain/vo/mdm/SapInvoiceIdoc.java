package com.ruoyi.system.domain.vo.mdm;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import com.ruoyi.common.core.domain.idoc.IdocInfo;
import com.ruoyi.system.api.domain.MdmSapInvoiceHead;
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
 * @ClassName: SapInvoiceIdoc
 * @Description: SAP系统发票idoc
 * @Author: yangmingrui
 * @CreateAt: 2024-02-01 15:24
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-01 15:24
 * @Comments: SAP系统发票idoc结构
 * @version: V1.0
 */
@ApiModel(value = "SAP系统发票Idoc信息", description = "包含完整的系统发票信息")
@Data
public class SapInvoiceIdoc extends IdocBase implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "IDOC信息")
    private IdocInfo idocInfo;

    @ApiModelProperty(value = "系统发票抬头信息")
    @NotEmpty(message = "SAP系统发票数据报文不能为空")
    private List<MdmSapInvoiceHead> idocItems;

}

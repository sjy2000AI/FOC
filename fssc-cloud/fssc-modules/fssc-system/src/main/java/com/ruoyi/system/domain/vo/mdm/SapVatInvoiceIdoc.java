package com.ruoyi.system.domain.vo.mdm;

import com.ruoyi.common.core.domain.idoc.IdocBase;
import com.ruoyi.common.core.domain.idoc.IdocInfo;
import com.ruoyi.system.api.domain.MdmVatInvoiceItem;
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
 * @ClassName: SapVatInvoiceIdoc
 * @Description: SAP金税发票VAT Idoc 包装类（system侧）
 * @version: V1.0
 */
@ApiModel(value = "SAP金税发票VAT Idoc信息", description = "包含完整的金税发票VAT信息")
@Data
public class SapVatInvoiceIdoc extends IdocBase implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "IDOC信息")
    private IdocInfo idocInfo;

    @ApiModelProperty(value = "金税发票VAT行项目列表")
    @NotEmpty(message = "SAP金税发票VAT数据报文不能为空")
    private List<MdmVatInvoiceItem> vatItem;
}

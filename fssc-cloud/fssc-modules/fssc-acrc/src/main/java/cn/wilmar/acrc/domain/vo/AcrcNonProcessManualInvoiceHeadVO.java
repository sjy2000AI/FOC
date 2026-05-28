package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.AcrcNonProcessManualInvoiceHead;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@ApiModel(value = "一次性开票表单")
public class AcrcNonProcessManualInvoiceHeadVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "CCP流程抬头表")
    private CommCcpHead head;

    @ApiModelProperty(value = "无流程人工开票")
    private AcrcNonProcessManualInvoiceHead acrcNonProcessManualInvoiceHead;
}

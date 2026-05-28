package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.AcrcCheckInvoiceHead;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@ApiModel(value = "勾选开票表单")
public class AcrcCheckInvoiceHeadVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "CCP流程抬头表")
    private CommCcpHead head;

    @ApiModelProperty(value = "勾选开票抬头表")
    private AcrcCheckInvoiceHead acrcCheckInvoiceHead;
}

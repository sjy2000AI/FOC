package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.AcrcFuturesInvoiceHead;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@ApiModel(value = "期货开票表单")
public class AcrcFuturesInvoiceHeadVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "CCP 流程抬头表")
    private CommCcpHead head;

    @ApiModelProperty(value = "期货开票抬头表")
    private AcrcFuturesInvoiceHead acrcFuturesInvoiceHead;
}
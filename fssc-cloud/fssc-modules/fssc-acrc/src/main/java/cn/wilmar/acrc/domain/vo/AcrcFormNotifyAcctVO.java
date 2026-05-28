package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.AcrcFormNotifyAcct;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 通知对账表单
 * @date 2025/3/18 17:35
 */
@Data
@ApiModel(value = "通知对账表单")
public class AcrcFormNotifyAcctVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "表头数据")
    private CommCcpHead head;

    @ApiModelProperty(value = "结算数据")
    private AcrcFormNotifyAcct notifyAcct;
}

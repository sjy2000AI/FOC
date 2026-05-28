
package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 红字确认单操作请求类 (YL10034)
 */
@ApiModel(description = "红字确认单操作请求")
@Data
public class RedConfirmOrderReq extends BaseReq {

    @ApiModelProperty(value = "开票人", notes = "开票人。不要求和原蓝票开票人一致。为空时，接口会基于红字确认单编号的购销方税号进行查找补全（销方申请必填、购方申请非必填）",
            example = "张三")
    private String issuer;

    @ApiModelProperty(value = "账户类型", required = true, notes = "AR 或 AP", example = "AR")
    private String accountType;

    @ApiModelProperty(value = "红字确认单编号", required = true, example = "HL2024000001")
    private String redLetterNumber;

    @ApiModelProperty(value = "操作类型", required = true, notes = "agree - 同意, reject - 不同意, revoke - 撤销",
            example = "agree")
    private String operationType;
}
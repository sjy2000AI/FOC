package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: RuleMsgDTO
 * @description: 客户结算配置规则流程提交返回消息提示
 * @author: guofeng5
 * @createAt: 2024-04-23 16:32
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-23 16:32
 * @comments: 客户结算配置规则流程提交返回消息提示
 * @version: V1.0
 */
@ApiModel(value = "RvDetailAttachInfo",description = "客户结算配置规则流程提交返回消息提示")
@Data
public class RuleMsgDTO  implements Serializable {
    @ApiModelProperty(value = "值为existBatch时，包含对账中的数据")
    private String ruleCode;
    @ApiModelProperty(value = "对账中的对账批次号数据信息")
    private String ruleMsg;
    @ApiModelProperty(value = "业务单号")
    private String businessId;
}
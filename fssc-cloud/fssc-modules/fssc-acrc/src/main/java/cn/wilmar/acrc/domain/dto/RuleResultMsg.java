package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: RuleResultMsg
 * @description: 客户结算规则配置返回消息类
 * @author: guofeng5
 * @createAt: 2024-05-16 15:02
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-05-16 15:02
 * @comments: 客户结算规则配置返回消息类
 * @version: V1.0
 */
@Data
public class RuleResultMsg implements Serializable {
    @ApiParam(value = "返回类型")
    private String emType;
    @ApiParam(value = "返回消息")
    private String emMsg;
    @ApiParam(value = "业务单号")
    private String businessId;
}
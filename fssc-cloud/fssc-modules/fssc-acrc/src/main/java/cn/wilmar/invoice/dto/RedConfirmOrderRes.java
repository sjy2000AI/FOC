
package cn.wilmar.invoice.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 红字确认单操作响应类
 */
@ApiModel(description = "红字确认单操作响应")
@Data
public class RedConfirmOrderRes {

    @ApiModelProperty(value = "任务ID", notes = "发起成功返回任务ID，否则该值为空", example = "TASK202401010001")
    private String taskId;

    @ApiModelProperty(value = "错误结果", notes = "发起失败时有值。key 业务单号，value 错误码列表或者错误码信息")
    private Map<String, List<String>> failResult;
}
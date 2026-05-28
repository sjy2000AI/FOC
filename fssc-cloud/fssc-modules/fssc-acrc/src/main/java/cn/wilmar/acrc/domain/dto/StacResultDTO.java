package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: StacResultDTO
 * @description: 赊销清账返回消息实体类
 * @author: guofeng5
 * @createAt: 2024-05-10 21:41
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-05-10 21:41
 * @comments: 赊销清账返回消息实体类
 * @version: V1.0
 */
@Data
public class StacResultDTO implements Serializable {
    @ApiModelProperty(value = "处理结果码：0-成功，1-报错带确定，2-报错带是否，")
    private int errorCode;
    @ApiModelProperty(value = "处理结果消息")
    private String errorMsg;
    @ApiModelProperty(value = "业务单号")
    private String businessId;
    @ApiModelProperty(value = "分组号")
    private String groupNo;
    @ApiModelProperty(value = "分组号集合")
    private List<String> groupNoList;
}
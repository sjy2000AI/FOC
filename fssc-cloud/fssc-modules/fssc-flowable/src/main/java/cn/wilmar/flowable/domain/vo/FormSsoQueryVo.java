package cn.wilmar.flowable.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * <p>流程任务<p>
 *
 * @author zhanliangliang
 * @date 2026-3-19 14:13:28
 */
@Data
@ApiModel("待办单点登录查询参数")
public class FormSsoQueryVo {

    @ApiModelProperty("工作流ID(创建流程后的ID)")
    private String processId;

    @ApiModelProperty("任务ID")
    private String taskId;

    @ApiModelProperty("业务单据号")
    private String businessId;

    @ApiModelProperty("任务创建人")
    private String taskCreateBy;

    @ApiModelProperty("任务创建时间")
    private Date taskCreatAt;

    @ApiModelProperty("任务节点ID")
    private String taskNodeId;

    @ApiModelProperty("任务节点名称")
    private String taskNodeName;


}

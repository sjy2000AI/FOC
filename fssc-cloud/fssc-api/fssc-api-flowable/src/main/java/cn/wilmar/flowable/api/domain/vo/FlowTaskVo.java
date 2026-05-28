package cn.wilmar.flowable.api.domain.vo;

import cn.wilmar.flowable.api.domain.FlowFormData;
import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Date;
import java.util.Map;

/**
 * <p>流程任务<p>
 *
 * @author Tony
 * @date 2021-04-03
 */
@Data
@ApiModel("工作流任务相关--请求参数")
public class FlowTaskVo {

    @NotBlank(message = "{flowInstanceId}{E_PARA_NULL}")
    @ApiModelProperty("流程实例Id")
    private String flowInstanceId;

    @NotBlank(message = "{taskId}{E_PARA_NULL}")
    @ApiModelProperty("任务Id(用于前端校验)")
    private String taskId;

    @ApiModelProperty("节点")
    private String taskNodeId;

    @ApiModelProperty("节点名称")
    private String taskNodeName;

    @JsonAlias({"createdBy", "createBy"})
    @ApiModelProperty("创建人")
    private String createdBy;

    @JsonAlias({"createdByTxt", "createByTxt"})
    @ApiModelProperty("创建人名称")
    private String createdByTxt;

    @JsonAlias({"createdAt", "createTime"})
    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("完成人")
    private String completedBy;

    @ApiModelProperty("完成人名称")
    private String completedByTxt;

    @ApiModelProperty("代理人")
    private String agentBy;

    @ApiModelProperty("代理人名称")
    private String agentByTxt;

    @NotBlank(message = "{action}{E_PARA_NULL}")
    @ApiModelProperty("操作类型")
    private String action;

    @ApiModelProperty("审批结果(Y: 同意；N: 驳回)")
    private String approveResult;

    @ApiModelProperty("审批意见")
    private String approveComments;

    @ApiModelProperty("提交轮次")
    private Integer submitRound;

    @ApiModelProperty("电脑端还是移动端审批, 默认PC")
    private String approveFrom;

    @ApiModelProperty("是否进入FOC任务池, Y-是, N-否")
    private String isFocPool;

    @ApiModelProperty("是否清账成功, 0-false, 1-true")
    private String stacStatus;

    @ApiModelProperty(value = "借贷项是否创建完成，0-false, 1-true")
    private Integer loanStatus;

    @ApiModelProperty("流程变量信息")
    private Map<String, Object> variables;

    @ApiModelProperty("流程表单的公共数据和流程参数")
    private FlowFormData flowFormData;
}

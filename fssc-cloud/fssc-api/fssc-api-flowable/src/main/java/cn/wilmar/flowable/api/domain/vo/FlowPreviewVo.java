package cn.wilmar.flowable.api.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 审批链预览
 * @author zhouming
 */
@ApiModel("审批链预览相关--结果参数")
@Data
public class FlowPreviewVo implements Serializable {

    @ApiModelProperty("流程实例ID")
    private String flowInstanceId;

    @ApiModelProperty("节点ID")
    private String taskNodeId;

    @ApiModelProperty("节点名称")
    private String taskNodeName;

    @ApiModelProperty("节点类型")
    private Integer taskNodeType;

    @ApiModelProperty("处理结果")
    private String approveResult;

    @ApiModelProperty("处理结果描述")
    private String approveResultTxt;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("操作人|完成人")
    private String completedBy;

    @ApiModelProperty("操作人名称|完成人名称")
    private String completedByTxt;

    @ApiModelProperty("操作时间|完成时间")
    private Date completedAt;

    @ApiModelProperty("代理人")
    private String agentBy;

    @ApiModelProperty("代理人名称")
    private String agentByTxt;

    @ApiModelProperty("审批时效")
    private String approvedTime;

    @ApiModelProperty("审批意见")
    private String approveComments;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

}

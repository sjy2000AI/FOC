package cn.wilmar.flowable.domain.fssc2;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.flowable.domain.fssc2
 * @ClassName: Fssc2ApproveConditionVO
 * @Description: fssc2审批条件VO
 * @Author: yangmingrui
 * @CreateAt: 2025-04-28 14:27
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-28 14:27
 * @Comments: fssc2审批条件VO
 * @version: V1.0
 */
@Data
@ApiModel(value = "2.0审批条件", description = "2.0审批条件")
public class Fssc2ApproveConditionVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "表单ID")
    private String formId;

    @ApiModelProperty(value = "流程对象ID")
    private String processObjectid;

    @ApiModelProperty(value = "SSO票据")
    private String ssoTicket;

    @ApiModelProperty(value = "流程实例ID")
    private String processInstanceid;

    @ApiModelProperty(value = "任务实例ID")
    private String taskInstanceid;

    @ApiModelProperty(value = "审批结果")
    private String approveResult;

    @ApiModelProperty(value = "审批意见")
    private String approveComments;

    @ApiModelProperty(value = "加签人")
    private String extraApprovers;

    @ApiModelProperty(value = "下一节点ID")
    private String nextTaskId;

    @ApiModelProperty(value = "是否驳回指定节点")
    private String isRejectSpec;

    @ApiModelProperty(value = "系统ID")
    private String systemId;

}

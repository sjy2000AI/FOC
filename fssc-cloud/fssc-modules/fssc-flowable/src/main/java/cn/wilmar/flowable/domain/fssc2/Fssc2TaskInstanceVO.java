package cn.wilmar.flowable.domain.fssc2;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.flowable.domain.fssc2
 * @ClassName: Fssc2TaskInstanceVO
 * @Description: 2.0流程审批记录VO
 * @Author: yangmingrui
 * @CreateAt: 2025-04-27 15:28
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-27 15:28
 * @Comments: 2.0流程审批记录VO
 * @version: V1.0
 */
@Data
@ApiModel(value = "2.0流程审批记录", description = "2.0流程审批记录")
public class Fssc2TaskInstanceVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "流程实例ID")
    private String procInstanceId;

    @ApiModelProperty(value = "任务实例ID")
    private String taskInstanceId;

    @ApiModelProperty(value = "任务显示名称")
    private String taskDisplayName;

    @ApiModelProperty(value = "任务节点ID")
    private String taskNodeId;

    @ApiModelProperty(value = "任务创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "创建人员工号")
    private String createdBy;

    @ApiModelProperty(value = "创建人员姓名")
    private String createdByTxt;

    @ApiModelProperty(value = "任务授权时间")
    private Date delegatedAt;

    @ApiModelProperty(value = "授权人")
    private String delegatedBy;

    @ApiModelProperty(value = "授权人姓名")
    private String delegatedTxt;

    @ApiModelProperty(value = "任务完成时间")
    private Date completedAt;

    @ApiModelProperty(value = "任务完成人")
    private String completedBy;

    @ApiModelProperty(value = "任务完成人姓名")
    private String completedTxt;

    @ApiModelProperty(value = "操作类型")
    private String action;

    @ApiModelProperty(value = "操作类型描述")
    private String actionTxt;

    @ApiModelProperty(value = "审批结果", notes = "审批结果(Y:同意；N:驳回)")
    private String approveResult;

    @ApiModelProperty(value = "审批结果描述")
    private String approveResultTxt;

    @ApiModelProperty(value = "审批时间")
    private String approveTime;

    @ApiModelProperty(value = "审批意见")
    private String approveComments;

    @ApiModelProperty(value = "提交轮次")
    private Integer submitRound;

    @ApiModelProperty(value = "任务类型")
    private String taskType;

    @ApiModelProperty(value = "任务类型描述")
    private String taskTypeTxt;

    @ApiModelProperty(value = "任务数据源表", notes = "DELIVER-投递任务，IMAGE-影像扫描")
    private String taskTable;

    @ApiModelProperty(value = "节点类型")
    private String nodeType;

    @ApiModelProperty(value = "审批来源")
    private String approveFrom;

    @ApiModelProperty(value = "业务单号")
    private String businessId;

}

package cn.wilmar.flowable.domain.fssc2;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.flowable.domain.vo
 * @ClassName: Fssc2ProcHistoryFilterVO
 * @Description: 2.0流程审批详情查询条件
 * @Author: yangmingrui
 * @CreateAt: 2025-04-27 15:09
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-27 15:09
 * @Comments: 2.0流程审批详情查询条件
 * @version: V1.0
 */
@Data
@ApiModel(value = "2.0流程审批详情查询条件", description = "2.0流程审批详情流程审批详情报表查询条件")
public class Fssc2ProcHistoryFilterVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "任务创建时间开始")
    private Date taskCreatedOnFrom;

    @ApiModelProperty(value = "任务创建时间结束")
    private Date taskCreatedOnTo;

    @ApiModelProperty(value = "审批人工号")
    private String approver;

    @ApiModelProperty(value = "'','',''格式的流程类型字符串")
    private String procTypeInSQL;

    @ApiModelProperty(value = "系统流程号")
    private String piid;

    @ApiModelProperty(value = "流程类型")
    private String pdid;

    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    @ApiModelProperty(value = "参与人")
    private String participant;

    @ApiModelProperty(value = "申请日期从")
    private Date startDateFrom;

    @ApiModelProperty(value = "申请日期至")
    private Date startDateTo;

    @ApiModelProperty(value = "endDateFrom")
    private Date endDateFrom;

    @ApiModelProperty(value = "endDateTo")
    private Date endDateTo;

    @ApiModelProperty(value = "申请人")
    private String applicant;

    @ApiModelProperty(value = "总审批时长超过(天)")
    private Integer approveDay;

    @ApiModelProperty(value = "任务等候时长超过(天)")
    private Integer waitingDay;

    @ApiModelProperty(value = "业务单据号")
    private String businessId;

    @ApiModelProperty(value = "业务类型")
    private String businessType;

    @ApiModelProperty(value = "businessSubType")
    private String businessSubType;

    @ApiModelProperty(value = "成本中心")
    private String costCenter;

    @ApiModelProperty(value = "流程状态")
    private String status;

    @ApiModelProperty(value = "任务到达时间开始")
    private Date taskCreatedFrom;

    @ApiModelProperty(value = "任务创建时间到")
    private Date taskCreatedTo;

    @ApiModelProperty(value = "任务完成时间开始")
    private Date taskCompletedFrom;

    @ApiModelProperty(value = "任务完成时间到")
    private Date taskCompletedTo;

    @ApiModelProperty(value = "任务名称")
    private String taskDisplayName;

    @ApiModelProperty(value = "任务类型")
    private String taskType;

    @ApiModelProperty(value = "原单号")
    private String originalNo;

    @ApiModelProperty(value = "支付状态")
    private String paymentStatus;

    @ApiModelProperty(value = "支付完成时间从")
    private Date payCompleteFrom;

    @ApiModelProperty(value = "支付完成时间到")
    private Date payCompleteTo;

    @ApiModelProperty(value = "员工号")
    private String userId;

    @ApiModelProperty(value = "来源")
    private String source;

    @ApiModelProperty(value = "提单人")
    private String createBy;

    @ApiModelProperty(value = "前置单据号")
    private String preFormNo;

    @ApiModelProperty(value = "银行账号")
    private String bankAccount;

    @ApiModelProperty(value = "账户名")
    private String bankAccountName;
}

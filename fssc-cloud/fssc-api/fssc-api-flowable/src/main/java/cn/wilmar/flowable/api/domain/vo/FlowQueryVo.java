package cn.wilmar.flowable.api.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * <p>流程任务<p>
 *
 * @author Tony
 * @date 2021-04-03
 */
@Data
@ApiModel("工作流查询相关--请求参数")
public class FlowQueryVo {
    @ApiModelProperty("流程的ID")
    private String workflowId;

    @ApiModelProperty("工作流ID(创建流程后的ID)")
    private String flowInstanceId;

    @ApiModelProperty("业务单据号")
    private String businessId;

    @ApiModelProperty("流程标题")
    private String flowDisplayName;

    @ApiModelProperty("单据编码")
    private String formCode;

    @ApiModelProperty("单据名称")
    private String formName;

    @ApiModelProperty("单据分组")
    private String formCategory;

    @ApiModelProperty("公司代码")
    private String bukrs;

    @ApiModelProperty("申请人(域账号)")
    private String applicant;

    @ApiModelProperty("提单人(域账号)")
    private String createBy;

    @ApiModelProperty("提单人(域账号)")
    private String submitor;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("流程状态")
    private String status;

    @ApiModelProperty("任务创建人")
    private String taskCreateBy;

    @ApiModelProperty("任务完成人")
    private String taskCompleteBy;

    @ApiModelProperty("开始时间")
    private String startTime;

    @ApiModelProperty("流程提交时间从")
    private Date workflowCreateTimeFrom;

    @ApiModelProperty("流程提交时间至")
    private Date workflowCreateTimeTo;

    @ApiModelProperty("结束时间")
    private String endTime;

    @ApiModelProperty("任务创建时间从")
    private Date taskCreatTimeFrom;

    @ApiModelProperty("任务创建时间至")
    private Date taskCreatTimeTo;

    @ApiModelProperty("任务完成时间从")
    private Date taskCompleteTimeFrom;

    @ApiModelProperty("任务完成时间至")
    private Date taskCompleteTimeTo;

    @ApiModelProperty("当前页码")
    private Integer pageNum;

    @ApiModelProperty("每页条数")
    private Integer pageSize;

    @ApiModelProperty("通知状态")
    private String noticeStatus;

}

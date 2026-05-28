package cn.wilmar.flowable.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.Date;

/**
 * @author zhouming
 * @version 1.0
 * @description: 我的通知返回的Dto
 * @date 2024年10月31日 16:15
 */
@ApiModel(value = "流程审批详情查询报表返回的DTO")
@Data
public class FlowNoticeDto {

    @ApiModelProperty(value = "通知节点ID")
    private Long id;

    @ApiModelProperty(value = "流程实例ID")
    private String flowInstanceId;

    @ApiModelProperty(value = "单据号")
    @Excel(name = "单据号")
    private String businessId;

    @ApiModelProperty(value = "通知状态")
    private String noticeStatus;

    @ApiModelProperty(value = "通知状态描述")
    @Excel(name = "流程状态")
    private String noticeStatusTxt;

    @ApiModelProperty(value = "表单id")
    @Excel(name = "表单id")
    private Integer formId;

    @ApiModelProperty(value = "流程类型编码")
    @Excel(name = "流程类型编码")
    private String formCode;

    @ApiModelProperty(value = "流程类型描述")
    @Excel(name = "流程类型描述")
    private String formCodeTxt;

    @ApiModelProperty(value = "表单名称")
    private String formName;

    @ApiModelProperty(value = "业务类型编码")
    @Excel(name = "业务类型编码")
    private String businessType;

    @ApiModelProperty(value = "业务类型名称")
    @Excel(name = "业务类型名称")
    private String businessTypeTxt;

    @ApiModelProperty(value = "流程描述")
    @Excel(name = "流程描述")
    private String flowDisplayName;

    @ApiModelProperty(value = "公司编码")
    @Excel(name = "公司编码")
    private String bukrs;

    @ApiModelProperty(value = "公司名称")
    @Excel(name = "公司名称")
    private String bukrsTxt;

    @ApiModelProperty(value = "申请人", notes = "使用的是域账号")
    private String applicant;

    @ApiModelProperty(value = "申请人姓名")
    @Excel(name = "申请人")
    private String applicantTxt;

    @ApiModelProperty(value = "申请时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "申请时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "提单人", notes = "使用的是域账号")
    private String createBy;

    @ApiModelProperty(value = "提单人姓名")
    @Excel(name = "提单人")
    private String createByTxt;

    @ApiModelProperty(value = "流程状态编码")
    private String status;

    @ApiModelProperty(value = "流程状态描述")
    @Excel(name = "流程状态")
    private String statusTxt;

    @ApiModelProperty(value = "审批链名称")
    private String flowDefName;

    @ApiModelProperty(value = "提交轮次")
    private Integer submitRound;

    @ApiModelProperty("任务创建日期")
    @Excel(name = "任务创建日期")
    private String taskCreatedAt;

}

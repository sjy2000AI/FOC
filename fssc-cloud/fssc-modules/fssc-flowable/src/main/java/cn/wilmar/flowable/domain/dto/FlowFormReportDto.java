package cn.wilmar.flowable.domain.dto;

import cn.wilmar.flowable.api.domain.FormCommonData;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excels;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程审批详情查询报表返回的DTO
 * @date 2024/6/27 11:10
 */
@ApiModel(value = "流程审批详情查询报表返回的DTO")
@Data
public class FlowFormReportDto {

    /**
     * 单据编号
     */
    @ApiModelProperty(value = "单据号")
    @Excel(name = "单据号")
    private String businessId;

    /**
     * 单据id
     */
    @ApiModelProperty(value = "表单id")
    private Integer formId;

    /**
     * 流程类型编码
     */
    @ApiModelProperty(value = "流程类型编码")
    @Excel(name = "流程类型编码")
    private String formCode;

    /**
     * 流程类型描述
     */
    @ApiModelProperty(value = "流程类型描述")
    @Excel(name = "流程类型描述")
    private String formCodeTxt;
    /**
     * 单据名称
     */
    @ApiModelProperty(value = "表单名称")
    private String formName;

    /**
     * 业务类型
     */
    @ApiModelProperty(value = "业务类型编码")
    @Excel(name = "业务类型编码")
    private String businessType;

    /**
     * 业务类型描述
     */
    @ApiModelProperty(value = "业务类型名称")
    @Excel(name = "业务类型名称")
    private String businessTypeTxt;

    /**
     * 流程标题
     */
    @ApiModelProperty(value = "流程描述")
    @Excel(name = "流程描述")
    private String flowDisplayName;
    /**
     * 公司编码
     */
    @ApiModelProperty(value = "公司编码")
    @Excel(name = "公司编码")
    private String bukrs;

    /**
     * 公司名称
     */
    @ApiModelProperty(value = "公司名称")
    @Excel(name = "公司名称")
    private String bukrsTxt;

    /**
     * 申请人
     */
    @ApiModelProperty(value = "申请人", notes = "使用的是域账号")
    private String applicant;

    /**
     * 申请人名称
     */
    @ApiModelProperty(value = "申请人姓名")
    @Excel(name = "申请人")
    private String applicantTxt;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "申请时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "申请时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "提单人", notes = "使用的是域账号")
    private String createBy;

    /**
     * 创建人名称
     */
    @ApiModelProperty(value = "提单人姓名")
    @Excel(name = "提单人")
    private String createByTxt;

    /**
     * 完成时间
     */
    @ApiModelProperty(value = "审批完成时间")
    @Excel(name = "审批完成时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date completedTime;

    /**
     * 审批时效（分钟）
     */
    @ApiModelProperty(value = "审批时效", notes = "单位是分钟，保留2位小数")
    @Excel(name = "审批时效(分钟)")
    private BigDecimal approveDuration;

    /**
     * 取消时间
     */
    @ApiModelProperty(value = "流程作废时间")
    @Excel(name = "作废时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date canceledTime;

    /**
     * 流程作废人
     */
    @ApiModelProperty(value = "流程作废人", notes = "使用的是域账号")
    private String canceledBy;

    /**
     * 流程作废人姓名
     */
    @ApiModelProperty(value = "流程作废人姓名")
    @Excel(name = "作废人")
    private String canceledByTxt;
    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态编码")
    private String status;

    /**
     * 流程状态描述
     */
    @ApiModelProperty(value = "流程状态描述")
    @Excel(name = "流程状态")
    private String statusTxt;

    /**
     * 流程定义ID
     */
    @ApiModelProperty(value = "审批链ID")
    @Excel(name = "审批链ID")
    private String flowDefId;
    /**
     * 流程实例ID
     */
    @ApiModelProperty(value = "流程实例ID")
    private String flowInstanceId;


    /**
     * 流程名称
     */
    @ApiModelProperty(value = "审批链名称")
    private String flowDefName;


    /**
     * 提交轮次
     */
    @ApiModelProperty(value = "提交轮次")
    private Integer submitRound;

    /**
     * 单据的公共字段
     */
    @JsonIgnore
    private String commData;

    @ApiModelProperty(value = "表单公共字段")
    @Excels({
            @Excel(name = "销售组织ID", targetAttr = "salesOrgId"),
            @Excel(name = "销售组织", targetAttr = "salesOrgTxt")
    })
    private FormCommonData formCommonData;

    /**
     * 签收流程
     */
    @ApiModelProperty(value = "签收流程ID")
    private String signId;

    /**
     * 签收流程名称
     */
    @ApiModelProperty(value = "签收流程名称")
    private String signName;


}

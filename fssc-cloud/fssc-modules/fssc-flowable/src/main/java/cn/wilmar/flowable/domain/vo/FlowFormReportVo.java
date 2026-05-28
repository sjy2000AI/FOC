package cn.wilmar.flowable.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程审批详情查询报表VO
 * @date 2024/6/26 14:13
 */
@Data
@ApiModel(value = "流程审批详情查询报表查询条件")
public class FlowFormReportVo extends BaseEntity {

    @ApiModelProperty(value = "业务单据号")
    private String businessId;

    @ApiModelProperty(value = "流程类型/单据类型")
    private List<String> formCode;

    @ApiModelProperty(value = "业务类型")
    private List<String> businessType;

    @ApiModelProperty(value = "流程状态")
    private List<String> status;

    @ApiModelProperty(value = "公司代码")
    private List<String> bukrs;

    @ApiModelProperty(value = "销售组织代码")
    private List<String> salesOrg;

    @ApiModelProperty(value = "申请人(域账号)")
    private String applicant;

    @ApiModelProperty(value = "申请时间从(yyyy-MM-dd HH:mm:ss)")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date applyDateFrom;

    @ApiModelProperty(value = "申请时间至(yyyy-MM-dd HH:mm:ss)")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date applyDateTo;

    @ApiModelProperty(value = "审批完成时间从(yyyy-MM-dd HH:mm:ss)")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date completeDateFrom;

    @ApiModelProperty(value = "审批完成时间至(yyyy-MM-dd HH:mm:ss)")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date completeDateTo;

    @ApiModelProperty(value = "流程描述")
    private String flowDisplayName;

}

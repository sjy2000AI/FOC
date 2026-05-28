package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 费用确认流程跟进表查询参数 DTO
 *
 * @author xinpu
 * @date 2026/03/31
 */
@Data
@ApiModel(value = "CostConfirmTrackingQueryDTO", description = "费用确认流程跟进表查询参数")
public class CostConfirmTrackingQueryDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 销售组织代码（多选） */
    @ApiModelProperty(value = "销售组织代码列表")
    private List<String> salesOrgCode;

    /** 事业部代码（多选） */
    @ApiModelProperty(value = "事业部代码列表")
    private List<String> buCode;

    /** 客户编码（多选） */
    @ApiModelProperty(value = "客户编码列表")
    private List<String> customerCode;

    /** 集团（多选） */
    @ApiModelProperty(value = "集团列表")
    private List<String> groupName;

    /** 系统代码（多选） */
    @ApiModelProperty(value = "系统代码列表")
    private List<String> systemCode;

    /** 流程类型（多选） */
    @ApiModelProperty(value = "流程类型列表")
    private List<String> processType;

    /** 业务类型（多选） */
    @ApiModelProperty(value = "业务类型列表")
    private List<String> businessType;

    /** 入账日期-开始（必填，格式 yyyy-MM-dd） */
    @NotBlank(message = "入账日期开始不能为空")
    @ApiModelProperty(value = "入账日期开始，格式 yyyy-MM-dd", required = true)
    private String accountingDateStart;

    /** 入账日期-结束（必填，格式 yyyy-MM-dd） */
    @NotBlank(message = "入账日期结束不能为空")
    @ApiModelProperty(value = "入账日期结束，格式 yyyy-MM-dd", required = true)
    private String accountingDateEnd;

    /** 单据号（精确匹配） */
    @ApiModelProperty(value = "单据号")
    private String documentNo;

    /** 流程状态（多选） */
    @ApiModelProperty(value = "流程状态列表")
    private List<String> processStatus;

    /** 解决状态（多选） */
    @ApiModelProperty(value = "解决状态列表")
    private List<String> resolveStatus;

    /** 错扣标记（单选：是/否） */
    @ApiModelProperty(value = "错扣标记：是/否")
    private String wrongDeductionFlag;

    /** 页码（从 1 开始） */
    @ApiModelProperty(value = "页码，从1开始", example = "1")
    private Integer pageNum;

    /** 每页大小 */
    @ApiModelProperty(value = "每页大小", example = "20")
    private Integer pageSize;
}

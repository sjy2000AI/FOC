package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: ConfirmationReportDTO
 * @Description: 询证跟进报表查询结果DTO
 * @Author: yangmingrui
 * @CreateAt: 2025-04-22 20:41
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-22 20:41
 * @Comments: 询证跟进报表查询结果DTO
 * @version: V1.0
 */
@ApiModel(value = "询证跟进报表查询结果DTO")
@ExcelIgnoreUnannotated
@Data
public class ConfirmationReportDTO {

    /**
     * 公司
     */
    @ApiModelProperty(value = "公司")
    @Excel(name = "公司")
    private String bukrs;

    /**
     * 公司名称
     */
    @ApiModelProperty(value = "公司名称")
    @ExcelIgnore
    private String bukrsTxt;

    /**
     * 客户代码
     */
    @ApiModelProperty(value = "客户代码")
    @ExcelIgnore
    private String kunnr;

    /**
     * 客户名称
     */
    @ApiModelProperty(value = "客户名称")
    @Excel(name = "客户")
    private String kunnrTxt;

    /**
     * 集团
     */
    @ApiModelProperty(value = "集团")
    @Excel(name = "集团")
    private String konzs;

    /**
     * 系统代码
     */
    @ApiModelProperty(value = "系统代码")
    @ExcelIgnore
    private String kdgrp;

    /**
     * 系统描述
     */
    @ApiModelProperty(value = "系统描述")
    @Excel(name = "系统")
    private String kdgrpTxt;

    /**
     * 截止日期
     */
    @ApiModelProperty(value = "截止日期")
    @Excel(name = "截止日期")
    private String deadLine;

    /**
     * 欠款总额
     */
    @ApiModelProperty(value = "欠款总额")
    @Excel(name = "欠款总额")
    private BigDecimal totalAmount;

    /**
     * 询证结果代码
     */
    @ApiModelProperty(value = "询证结果代码")
    @ExcelIgnore
    private String confirmationResult;

    /**
     * 询证结果描述
     */
    @ApiModelProperty(value = "询证结果描述")
    @Excel(name = "询证结果")
    private String confirmationResultTxt;

    /**
     * 单据号
     */
    @ApiModelProperty(value = "单据号")
    @Excel(name = "询证流程")
    private String businessId;

    /**
     * 业务类型
     */
    @ApiModelProperty(value = "业务类型")
    @ExcelIgnore
    private String businessType;

    /**
     * 业务类型描述
     */
    @ApiModelProperty(value = "业务类型描述")
    @Excel(name = "询证类型")
    private String businessTypeTxt;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "申请时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "发起时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 流程状态编码
     */
    @ApiModelProperty(value = "流程状态编码")
    @ExcelIgnore
    private String status;

    /**
     * 流程状态描述
     */
    @ApiModelProperty(value = "流程状态描述")
    @Excel(name = "流程状态")
    private String statusTxt;

    /**
     * 完成时间
     */
    @ApiModelProperty(value = "审批完成时间")
    @ExcelIgnore
    private Date completedTime;

    /**
     * 审批时效（分钟）
     */
    @ApiModelProperty(value = "审批时效", notes = "单位是分钟，保留2位小数")
    @Excel(name = "流程耗时（天数）")
    private BigDecimal approveDuration;

    /**
     * 当前节点
     */
    @ApiModelProperty(value = "当前节点")
    @ExcelIgnore
    private String currentNodeId;

    /**
     * 当前节点名称
     */
    @ApiModelProperty(value = "当前节点名称")
    @Excel(name = "当前节点")
    private String currentNodeName;

}

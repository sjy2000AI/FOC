package cn.wilmar.acrc.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 查询活动单or基本促销费申请单信息
 * @date 2025/8/21 10:18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillDiscountApplyFormInfoDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 申请人：APPLICANT_TXT
     */
    private String applicantTxt;
    /**
     * 申请部门：DEPARTMENT_TXT
     */
    private String departmentTxt;
    /**
     * 流程类型
     */
    private String procType;
    /**
     * 费用类型
     */
    private String expenseType;
    /**
     * 费用类型（促销费、广告费、直销费、长陈计划单）
     */
    private String formDetailName;
    /**
     * 申请单ID
     */
    private String applyId;
    /**
     * 申请单号
     */
    private String applyNo;
    /**
     * 明细单ID
     */
    private String applyDetailId;
    /**
     * 明细单号
     */
    private String applyDetailNo;
    /**
     * 费用投入小类：LITTLE_CLASS
     */
    private String littleClassId;
    /**
     * 费用投入小类文本：LITTLE_CLASS_TXT
     */
    private String littleClassTxt;
    /**
     * 预算金额
     */
    private BigDecimal budgetAmount;
    /**
     * 剩余可用金额
     */
    private BigDecimal canpayAmount;
    /**
     * 标准系统
     */
    private String standardSystem;
    /**
     * 标准系统文本
     */
    private String standardSystemTxt;
    /**
     * 活动单主题
     */
    private String applyTopic;
    /**
     * 活动开始日期：ACTV_START_DATE
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date applyStartDate;
    /**
     * 活动结束日期：ACTV_END_DATE
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date applyEndDate;
    /**
     * CBPA年月
     */
    private String yearMonth;
    /**
     * 门店
     */
    private String storeTxt;

    @ApiModelProperty("项目组-归属项目组")
    private String projGroupTxt;
    
    @ApiModelProperty("产品线")
    private String prdLineId;
    
    @ApiModelProperty("明细类型")
    private String detailType;
}


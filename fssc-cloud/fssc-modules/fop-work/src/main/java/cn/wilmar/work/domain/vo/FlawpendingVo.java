package cn.wilmar.work.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.annotation.Excel;
import lombok.Data;

import java.math.BigDecimal;

//部门改善措施的导出字段
@Data
public class FlawpendingVo {

    /** 单据风险 */
    @Excel(name = "风险等级")
    private String documentRisk;

    /** 循环名称 */
    @Excel(name = "循环名称")
    private String loopName;

    /** 循环详情 */
    @Excel(name = "循环明细")
    private String loopDetail;

    /** 审批时间 */
    @Excel(name = "发生时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private String approveTime;

    /** 流程编号 */
    @Excel(name = "瑕疵单据号")
    private String processNumber;

    /** 是否为质量事故 */
    @Excel(name = "质量事故")
    private String isQualityAccident;

    /** 质量事故报告号 */
    @Excel(name = "质量事故报告编号")
    private String qualityAccidentReportNo;

    /** 审核岗员工号 */
    @Excel(name = "审核岗员工号")
    private String ownerId;

    /** 审核岗 */
    @Excel(name = "审核岗姓名")
    private String ownerName;

    /** 问题描述 */
    @Excel(name = "退单原因/问题描述")
    private String issueDesc;

    @TableField(exist = false)
    @Excel(name = "校验点")
    private String cheakPoint;

    /** 单据类型 */
    @Excel(name = "单据类型")
    private String documentType;

    /** 涉及金额 */
    @Excel(name = "单据金额")
    private BigDecimal involvedAmount;

    /** 流程类型 */
    @Excel(name = "流程类型")
    private String processType;

    /** 费用(投入)小类 */
    @Excel(name = "费用(投入)小类")
    private String costClass;

    /** 业务类型 */
    @Excel(name = "业务类型")
    private String businessType;

    /** 单据标志 */
    @Excel(name = "瑕疵单据状态")
    private String billFlag;

    /** 循环问题大类 */
    @Excel(name = "瑕疵大类")
    private String loopIssueMajorType;

    /** 循环问题中类 */
    private String loopIssueMidType;

    /** 循环问题小类 */
    @Excel(name = "瑕疵小类")
    private String loopIssueMinorType;

    /** 瑕疵原因 */
    @Excel(name = "瑕疵原因")
    private String loopReason;

    /** 领导改进措施 */
    @Excel(name = "主任改善措施")
    private String leaderImproveMeasures;

    /** 改进措施 */
    @Excel(name = "部门改善措施")
    private String improveMeasures;

    /** 预计完成日期 */
    @Excel(name = "计划完成时间", width = 30, dateFormat = "yyyy-MM-dd")
    private String estFinishDate;

    /** 是否申诉 */
    @Excel(name = "是否申诉")
    @TableField(exist = false)
    private String isAppeal;

    /** 申诉结果 */
    @Excel(name = "申诉结果")
    @TableField(exist = false)
    private String appealResult;

    /** 退单原因 */
    private String backComm;

    /**  作业岗是否申诉 */
    private String isOperationPostAppeal;

    /** 是否二次申诉 */
    private String isSecondAppeal;

    private String isXcFlag;
}

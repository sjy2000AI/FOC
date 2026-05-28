package cn.wilmar.work.domain;

import java.util.Date;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 瑕疵导入对象 work_flawpending_input
 * 
 * @author lujunda
 * @date 2025-05-28
 */
@Data
public class FlawpendingInput extends BaseEntity
{
    /** id */
    private String id;

    /** 部门改善措施 */
    @Excel(name = "部门改善措施")
    private String improveMeasures;

    /** 计划完成时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "计划完成时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date estFinishDate;

    /** 循环名称 */
    @Excel(name = "*循环名称")
    private String loopName;

    /** 循环明细 */
    @Excel(name = "*循环明细")
    private String loopDetail;

    /** 发生日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "*发生时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /** 业务单据号 */
    @Excel(name = "*业务单据号")
    private String documentNumber;

    /** 质量事故 */
    @Excel(name = "质量事故",readConverterExp = "0=否,1=是")
    private Integer isQualityAccident;

    /** 损失金额 */
    @Excel(name = "损失金额")
    private String lossAmount;

    /** 质量事故报告编号 */
    @Excel(name = "质量事故报告编号")
    private String qualityAccidentReportNo;

    /** 问题描述 */
    @Excel(name = "*问题描述")
    private String issueDesc;

    /** 瑕疵责任节点 */
    @Excel(name = "瑕疵责任节点")
    private String currentNodeId;

    /** 公司 */
    @Excel(name = "公司",type=Excel.Type.EXPORT)
    private String company;

    /** 单据类型 */
    @Excel(name = "单据类型",type=Excel.Type.EXPORT)
    private String documentType;

    /** 流程类型 */
    @Excel(name = "流程类型",type=Excel.Type.EXPORT)
    private String processTypeDesc;

    /** 业务类型 */
    @Excel(name = "业务类型",type=Excel.Type.EXPORT)
    private String businessType;

    /** 涉及金额 */
    @Excel(name = "涉及金额",type=Excel.Type.EXPORT)
    private String involvedAmount;

    /** 费用(投入)小类 */
    @Excel(name = "费用(投入)小类",type=Excel.Type.EXPORT)
    private String costClass;

    /** 风险等级 */
    @Excel(name = "风险等级",type=Excel.Type.EXPORT)
    private String documentRisk;

    /** 一审审批结果意见 */
    @Excel(name = "一审审批结果/意见",type=Excel.Type.EXPORT)
    private String instanceFirstCom;

    /** 二审审批意见 */
    @Excel(name = "二审审批结果/意见",type=Excel.Type.EXPORT)
    private String instanceSecondCom;

    /** 退单审批结果/意见 */
    @Excel(name = "退单审批结果/意见",type=Excel.Type.EXPORT)
    private String instanceRejectCom;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic(value = "0", delval = "1")
    private String isDeleted;

    /**瑕疵插入轮次 */
    @Excel(name = "*进入共享轮次")
    private String flawPushTimes;
}

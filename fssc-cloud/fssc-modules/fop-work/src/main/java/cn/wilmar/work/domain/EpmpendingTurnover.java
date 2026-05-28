package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * EPM作业代办审批记录对象 work_epmpending_turnover
 *
 * @author kongjie
 * @date 2024-01-10
 */
@Data
public class EpmpendingTurnover extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** epm单据号 */
    @Excel(name = "单据号")
    private String documentNumber;

    @Excel(name = "推送轮次")
    private Integer pushTimes;

    // foc任务池单据ID (用于区分相同documentNumber的单据)
    private String epmpendingId;

    @Excel(name = "节点ID")
    private String bussNodeId;

    /** 节点名称 */
    @Excel(name = "节点名称")
    private String bussNodeName;

    /** 岗位code */
    private String bussNodeDesc;

    @TableField(exist = false)
    private String bussNodeNameDesc;

    /** 操作人 */
    @Excel(name = "原审批人")
    private String operator;

    @Excel(name = "新审批人")
    private String userCode;

    /** 审批人code */
    @Excel(name = "审批人")
    private String approver;

    /** 审批人名字 */
    private String approverDesc;

    @Excel(name = "操作人")
    private String createBy;

    /** 授权人 */
    private String authorizer;

    /** 审批结果 */
    @Excel(name = "审批结果")
    private String approveRes;

    /** 审批意见 */
    @Excel(name = "审批意见")
    private String approveComment;

    /** 到达任务池时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "任务创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date taskDate;



    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "打开时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /** 审批时间 */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "任务完成时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;


    private Boolean isFoc;



    // 单据处理类型 C 领单，A 派单, T转单, R 驳回重新提交，I 自动过单
    @Excel(name = "任务创建方式")
    private String fsscType;

    /** 来源系统 */
    @Excel(name = "来源系统")
    private String sourceSystem;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    @Version
    private String version;

    //到达任务池时间范围列表
    @TableField(exist = false)
    private List<Date> taskDateDaterange;

    //审批时间范围列表
    @TableField(exist = false)
    private List<Date> approveTimeDaterange;

    // 是否查询本人
    @TableField(exist = false)
    private Boolean isCurrentUser;

    @TableField(exist = false)
    private List<String> bussNodeList;

    @TableField(exist = false)
    private List<Date> approveTimeRange;

    @TableField(exist = false)
    private Date approveTimeEnd;

    @TableField(exist = false)
    private Date approveTimeStart;

}

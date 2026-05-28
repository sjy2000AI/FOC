package cn.wilmar.work.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * taskPoolView对象 work_taskpool
 * 
 * @author lujunda
 * @date 2025-02-08
 */
@TableName("work_taskpool")
@Data
public class Taskpool extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 优先级 */
    @Excel(name = "优先级")
    private Long documentLevel;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentNumber;

    /** 推送次数 */
    @Excel(name = "推送次数")
    private Long pushTimes;

    /** 单据类型 */
    @Excel(name = "单据类型")
    private String documentTypeDesc;

    /** 流程类型描述 */
    @Excel(name = "流程类型描述")
    private String peocessTypeDesc;

    /** 业务类型描述 */
    @Excel(name = "业务类型描述")
    private String businessTypeDesc;

    /** 费用（投入）小类描述 */
    @Excel(name = "费用", readConverterExp = "投=入")
    private String costTypeDesc;

    /** 事由 */
    @Excel(name = "事由")
    private String reason;

    /** 提单人描述 */
    @Excel(name = "提单人描述")
    private String submitterDesc;

    /** 申请日期【提单】 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "申请日期【提单】", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date applyDate;

    /** 到达任务池时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "到达任务池时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date taskDate;

    /** 到达Foc时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "到达Foc时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 认领者id */
    @Excel(name = "认领者id")
    private String ownerId;

    /** 认领者 */
    @Excel(name = "认领者")
    private String ownerName;

    /** 当前节点数字 */
    @Excel(name = "当前节点数字")
    private String currentNodeId;

    /** 当前节点数字 */
    @Excel(name = "当前节点数字描述")
    private String currentNodeIdDesc;

    /** 一审处理人 */
    @Excel(name = "一审处理人")
    private String firstOwner;

    /** 二审处理人 */
    @Excel(name = "二审处理人")
    private String secondOwner;

    /** 退单处理人 */
    @Excel(name = "退单处理人")
    private String refuseOwner;

    /** 节点状态描述 */
    @Excel(name = "节点状态描述")
    private String billFlagDesc;

    /** 任务池 bill_flag 单据状态 0是接口10进入任务池，1是已通知智能审核，2是智能审核结果回传成功。3是已经匹配规则,躺在任务池。4是认领取至待办，当前不在任务池中; 8是审核结束 */
    @Excel(name = "任务池 bill_flag 单据状态 0是接口10进入任务池，1是已通知智能审核，2是智能审核结果回传成功。3是已经匹配规则,躺在任务池。4是认领取至待办，当前不在任务池中; 8是审核结束")
    private String billFlag;

    /** 分单匹配ID */
    @Excel(name = "分单匹配ID")
    private String documentSpilitId;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 是否走CVM1 */
    @Excel(name = "是否走CVM1")
    private Long isCvm1;

    /** 是否走cvm2 */
    @Excel(name = "是否走cvm2")
    private Long isCvm2;

    /** 单据匹配规则 */
    @Excel(name = "单据匹配规则")
    private String documentRuleEngine;

}

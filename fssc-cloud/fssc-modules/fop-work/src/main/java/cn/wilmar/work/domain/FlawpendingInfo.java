package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

import java.util.Date;
import java.util.List;

/**
 * 瑕疵分析信息对象 work_flawpending_info
 * 
 * @author lujunda
 * @date 2025-05-21
 */
@Data
public class FlawpendingInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 流程编号 */
    @Excel(name = "流程编号")
    private String processNumber;

    /** 单据类型 */
    @Excel(name = "单据类型")
    private String documentType;

    /** 业务类型 */
    @Excel(name = "业务类型")
    private String businessType;

    /** 瑕疵人工号 */
    @Excel(name = "瑕疵人工号")
    private String ownerId;

    /** 作业日期/发生时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "发生时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /** 瑕疵大类 */
    @Excel(name = "瑕疵大类")
    private String loopIssueMajorType;

    /** 瑕疵中类 */
    @Excel(name = "瑕疵中类")
    private String loopIssueMidType;

    /** 瑕疵小类 */
    @Excel(name = "瑕疵小类")
    private String loopIssueMinorType;

    /** 瑕疵原因 */
    @Excel(name = "瑕疵原因")
    private String loopReason;

    /** 校验点 */
    @Excel(name = "校验点")
    private String cheakPoint;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;

    /** 用于接收查询参数 - 业务类型列表 */
    @TableField(exist = false)
    private List<String> chart2BusinessTypes;
}

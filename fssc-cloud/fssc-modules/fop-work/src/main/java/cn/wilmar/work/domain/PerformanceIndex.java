package cn.wilmar.work.domain;

import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 绩效指标配置对象 work_performance_index
 * 
 * @author shijunyi
 * @date 2025-08-11
 */
@Data
public class PerformanceIndex extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 考核指标流水号码 */
    private String evaluationIndexSn;

    /** 考核指标描述 */
    @Excel(name = "绩效指标",needMerge = true)
    private String evaluationIndexDesc;

    /** 考核部门id */
    private Long evaluationDeptId;

    /** 考核部门 */
    @Excel(name = "考核部门",needMerge = true)
    private String evaluationDept;

    /** 小组 */
    @Excel(name = "小组",needMerge = true)
    private String evaluationTeam;

    /** 用工性质 */
    @Excel(name = "用工性质",needMerge = true)
    private String employmentNature;

    /** 参与考评岗位 */
    @Excel(name = "参与考评岗位",needMerge = true)
    private String employmentPosition;

    /** 考核周期 */
    @Excel(name = "考核周期",needMerge = true)
    private String evaluationCycle;

    /** 启用日期 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "启用日期", width = 30, dateFormat = "yyyy-MM-dd",needMerge = true)
    private Date evaluationStartDate;

    /** 失效日期 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "失效日期", width = 30, dateFormat = "yyyy-MM-dd",needMerge = true)
    private Date evaluationEndDate;

    /** 版本号 */
    @Excel(name = "版本号",needMerge = true)
    private String evaluationVersion;

    /** 单据流转状态(0:已发布 1:已删除 2:未发布） */
    @Excel(name = "状态",readConverterExp = "0=已发布,1=已失效,2=未发布",needMerge = true)
    private String billFlag;

    /** 员工编号 */
    private Long userId;

    /** 员工部门编号 */
    private Long deptId;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    private Long version;

    /** 绩效指标配置子信息 */
    @TableField(exist = false)
    @Excel(name = "考核项")
    private List<PerformanceIndexInfo> performanceIndexInfoList;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}

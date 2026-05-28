package cn.wilmar.work.domain;

import java.math.BigDecimal;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 绩效数据对象 work_performance_data
 * 
 * @author lujunda
 * @date 2025-07-30
 */
@Data
public class PerformanceData extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private String id;

    /** 导入批次单号 */
    private String batchId;

    /** 考核周期 */
    @Excel(name = "*考核周期")
    private String evaluationCycle;

    /** 考核周期预处理 */
    private String evaluationCyclePre;

    /** 考核周期类型 */
    private String evaluationCycleType;

    /** 部门 */
    @Excel(name = "*部门")
    private String dept;

    /** 小组 */
    @Excel(name = "*小组")
    private String evaluationTeam;

    /** 用工性质 */
    @Excel(name = "*用工性质")
    private String employmentNature;

    /** 员工号 */
    @Excel(name = "*员工号")
    private String ownerId;

    /** 姓名 */
    @Excel(name = "*姓名")
    private String userName;

    /** 参与考评岗位 */
    @Excel(name = "*参与考评岗位")
    private String evaluationPosition;

    /** 月度绩效考评等级 */
    @Excel(name = "*绩效考评等级")
    private String evaluationLevelMonth;

    /** 小组排名 */
    @Excel(name = "参与考评岗位排名")
    private String evaluationTeamRanking;

    /** 综合得分 */
    @Excel(name = "综合得分")
    private BigDecimal compreScore;

    /** 任务池处理标准单量 */
    @Excel(name = "任务池处理标准单量")
    private BigDecimal taskpoolDocumentNormalCount;

    /** 线下处理量 */
    @Excel(name = "线下处理量")
    private BigDecimal outlineNormalCount;

    /** 非审单天数 */
    @Excel(name = "非审单天数")
    private BigDecimal documentExamNoDays;

    /** 月标准工作日 */
    @Excel(name = "月标准工作日")
    private BigDecimal monthWorkDays;

    /** 非审单时长 */
    private BigDecimal documentExamNoTimes;

    /** 非审单时长占比 */
    @Excel(name = "非审单时长占比")
    private BigDecimal documentExamNoPercent;

    /** 折合考核标准单量 */
    @Excel(name = "折合考核标准单量")
    private BigDecimal evaluationNormalCount;

    /** 处理量得分 */
    @Excel(name = "处理量得分")
    private BigDecimal processingCountScore;

    /** 任务池错误标准单 */
    @Excel(name = "任务池错误标准单")
    private BigDecimal taskpoolDocumentErrorCount;

    /** 任务池错误率 */
    @Excel(name = "任务池错误率")
    private BigDecimal taskpoolErrorPercent;

    /** 线下错误单量 */
    @Excel(name = "线下错误单量")
    private BigDecimal outlineErrorCount;

    /** 折合考核标准单错误率 */
    @Excel(name = "折合考核标准单错误率")
    private BigDecimal evaluationNormalPercent;

    /** 质量得分 */
    @Excel(name = "质量得分")
    private BigDecimal qualityScore;

    /** 质量抽检完成率 */
    @Excel(name = "质量抽检完成率")
    private BigDecimal qualityCheckPercent;

    /** 质量抽检得分 */
    @Excel(name = "质量抽检得分")
    private BigDecimal qualityCheckScore;

    /** 岗位资质数量 */
    @Excel(name = "岗位资质数量")
    private BigDecimal positionCertificateCount;

    /** 岗位资质得分 */
    @Excel(name = "岗位资质得分")
    private BigDecimal positionCertificateScore;

    /** 带教时长 */
    @Excel(name = "带教时长")
    private BigDecimal teachingTimes;

    /** 带教时长得分 */
    @Excel(name = "带教时长得分")
    private BigDecimal teachingTimesScore;

    /** 授课时长 */
    @Excel(name = "授课时长")
    private BigDecimal courseTimes;

    /** 授课时长得分 */
    @Excel(name = "授课时长得分")
    private BigDecimal courseTimesScore;

    /** 课程开发数量 */
    @Excel(name = "课程开发数量")
    private BigDecimal courseDevelopCount;

    /** 课程开发得分 */
    @Excel(name = "课程开发得分")
    private BigDecimal courseDevelopScore;

    /** 学习计划表达成得分 */
    @Excel(name = "学习计划表达成得分")
    private BigDecimal learningPlanAchievementScore;

    /** 日周月复盘达成得分 */
    @Excel(name = "日周月复盘达成得分")
    private BigDecimal dailyWeeklyMonthlyReviewAchievementScore;

    /** 协同得分 */
    @Excel(name = "协同得分")
    private BigDecimal cooperateWithScore;

    /** 标准优化数量 */
    @Excel(name = "标准优化数量")
    private BigDecimal normalOptimizeCount;

    /** 标准优化得分 */
    @Excel(name = "标准优化得分")
    private BigDecimal normalOptimizeScore;

    /** 系统优化数量 */
    @Excel(name = "系统优化数量")
    private BigDecimal systemOptimizeCount;

    /** 系统优化得分 */
    @Excel(name = "系统优化得分")
    private BigDecimal systemOptimizeScore;

    /** 管理建议等其他优化数量 */
    @Excel(name = "管理建议等其他优化数量")
    private BigDecimal managementOptimizeCount;

    /** 管理建议等其他优化得分 */
    @Excel(name = "管理建议等其他优化得分")
    private BigDecimal managementOptimizeScore;

    /** 虚假发现数量 */
    @Excel(name = "虚假发现数量")
    private BigDecimal falseDiscoveryCount;

    /** 虚假发现得分 */
    @Excel(name = "虚假发现得分")
    private BigDecimal falseDiscoveryScore;

    /** 重大项目参与得分 */
    @Excel(name = "重大项目参与得分")
    private BigDecimal projectPartScore;

    /** 标杆员工次数 */
    @Excel(name = "标杆员工次数")
    private BigDecimal benchmarkEmployeeTimes;

    /** 标杆员工得分 */
    @Excel(name = "标杆员工得分")
    private BigDecimal benchmarkEmployeeScore;

    /** 优秀指导人次数 */
    @Excel(name = "优秀指导人次数")
    private BigDecimal excellentMentorTimes;

    /** 优秀指导人得分 */
    @Excel(name = "优秀指导人得分")
    private BigDecimal excellentMentorScore;

    /** 质量事故次数 */
    @Excel(name = "质量事故次数")
    private BigDecimal qualityAccidentTimes;

    /** 质量事故扣分 */
    @Excel(name = "质量事故扣分")
    private BigDecimal qualityAccidentScore;

    /** 考勤迟到次数 */
    @Excel(name = "考勤迟到次数")
    private BigDecimal lateAttendanceTimes;

    /** 考勤迟到扣分 */
    @Excel(name = "考勤迟到扣分")
    private BigDecimal lateAttendanceScore;

    /** 5S扣分次数 */
    @Excel(name = "5S扣分次数")
    private BigDecimal fiveSTimes;

    /** 5S扣分 */
    @Excel(name = "5S扣分")
    private BigDecimal fiveSScore;

    /** 其他事项扣分 */
    @Excel(name = "其他事项扣分")
    private BigDecimal otherScore;

    /** 单据流转状态 */
    private String billFlag;

    /** 是否删除【1是 0否】 */
    private String isDeleted;

    /** 乐观锁版本号 */
    private Long version;



}

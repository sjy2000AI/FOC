package cn.wilmar.work.domain;

import java.math.BigDecimal;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 绩效奖金对象 work_performance_bonus
 * 
 * @author lujunda
 * @date 2025-07-31
 */
@Data
public class PerformanceBonus extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 导入批次单号 */
    private String batchId;

    /** 绩效奖金期间 */
    @Excel(name = "*绩效奖金期间")
    private String bonusCycle;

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

    /** 月绩效奖金合计-审单 */
    @Excel(name = "*月绩效奖金合计-审单")
    private BigDecimal monthBonusTotal;

    /** 月基本绩效奖金-审单 */
    @Excel(name = "*月基本绩效奖金-审单")
    private BigDecimal monthBonus;

    /** 月标准工作日 */
    @Excel(name = "*月标准工作日")
    private BigDecimal monthWorkDays;

    /** 非审单天数 */
    @Excel(name = "*非审单天数")
    private BigDecimal documentExamNoDays;

    /** 非审单时长 */
//    @Excel(name = "*非审单时长")
    private BigDecimal documentExamNoTimes;

    /** 月处理标准单量（扣非审单） */
    @Excel(name = "*月处理标准单量（扣非审单）")
    private BigDecimal monthDocumentStandCount;

    /** 月审单错误标准单量(扣非审单) */
    @Excel(name = "*月审单错误标准单量（扣非审单）")
    private BigDecimal monthDocumentErrorCount;

    /** 月处理有效标准单量 */
    @Excel(name = "*月处理有效标准单量")
    private BigDecimal monthDocumentAvaibleCount;

    /** 错误率 */
    @Excel(name = "*错误率")
    private BigDecimal errorPercent;

    /** 标准单单价 */
    @Excel(name = "*标准单单价")
    private BigDecimal taskpoolDocumentPrice;

    /** 错误率系数 */
    @Excel(name = "*错误率系数")
    private BigDecimal errorPercentParam;

    /** 质量事故发生次数 */
    @Excel(name = "*质量事故发生次数")
    private BigDecimal qualityAccidentTimes;

    /** 质量事故发生期间 */
    @Excel(name = "*质量事故发生期间")
    private BigDecimal qualityAccidentDate;

    /** 质量事故扣款系数 */
    @Excel(name = "*质量事故扣款系数")
    private BigDecimal qualityAccidentParam;

    /** 质量事故发生期间的月基本绩效奖金 */
    @Excel(name = "*质量事故发生期间的月基本绩效奖金")
    private BigDecimal qualityAccidentDateBonus;

    /** 质量事故绩效扣款 */
    @Excel(name = "*质量事故绩效扣款")
    private BigDecimal qualityAccidentBonus;

    /** 月绩效奖金合计-审邮件 */
    @Excel(name = "*月绩效奖金合计-审邮件")
    private BigDecimal monthBonusTotalMail;

    /** 月基本绩效奖金-审邮件 */
    @Excel(name = "*月基本绩效奖金-审邮件")
    private BigDecimal monthBonusStandMail;

    /** 邮件处理的标准工作日 */
    @Excel(name = "*邮件处理的标准工作日")
    private BigDecimal workDaysMail;

    /** 邮件处理量 */
    @Excel(name = "*邮件处理量")
    private BigDecimal workCountMail;

    /** 月度审核核减金额 */
    @Excel(name = "*月度审核核减金额")
    private BigDecimal monthAuditDeductionAmount;

    /** 质量瑕疵对应的核减金额 */
    @Excel(name = "*质量瑕疵对应的核减金额")
    private BigDecimal monthAccidentDeductionAmount;

    /** 月度核减绩效奖金 */
    @Excel(name = "*月度核减绩效奖金")
    private BigDecimal monthDeductionAmount;

    /** 参与考评岗位 */
    @Excel(name = "*参与考评岗位")
    private String evaluationPosition;

    /** 绩效考评等级 */
    @Excel(name = "*绩效考评等级")
    private String evaluationLevelMonth;

    /** 月度考评绩效系数 */
    @Excel(name = "*月度考评绩效系数")
    private BigDecimal monthEvaluationParam;

    /** 月度绩效考评奖金 */
    @Excel(name = "*月度绩效考评奖金")
    private BigDecimal monthEvaluationBonus;

    /** 实习月度补贴总额 */
    @Excel(name = "*实习月度补贴总额")
    private BigDecimal monthInternshipSubsidyAmount;

    /** 实习审单金额 */
    @Excel(name = "*实习审单金额")
    private BigDecimal monthInternshipWorkAmount;

    /** 实习日补贴标准 */
    @Excel(name = "*实习日补贴标准")
    private BigDecimal dayInternshipSubsidyAmount;

    /** 实习非审单补贴 */
    @Excel(name = "*实习非审单补贴")
    private BigDecimal dayInternshipSubsidyNonAmount;

    /** 单据流转状态 */
    private String billFlag;

    /** 是否删除【1是 0否】 */
    private String isDeleted;

    /** 乐观锁版本号 */
    private Long version;



}

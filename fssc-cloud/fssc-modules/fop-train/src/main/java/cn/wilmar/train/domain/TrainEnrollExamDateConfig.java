package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 报名管理-考试日期配置
 */
@TableName("train_enroll_exam_date_config")
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class TrainEnrollExamDateConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** id（数据库为 bigint unsigned） */
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /** 配置模式：MONTHLY / CUSTOM */
    private String mode;

    /** 固定每月：每月第几天（1-31） */
    private Integer monthlyDay;

    /** 自定义日期：JSON数组字符串，如 ["2026-03-15","2026-04-20"] */
    private String customDatesJson;

    /** 报名截止：考前N天 */
    private Integer signupDeadlineDays;

    /** 遇节假日顺延（当前实现：周末顺延到下一个工作日） */
    private Integer holidayDelay;

    /** 最近考试日期（计算结果缓存，可为空） */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date lastExamDate;
}


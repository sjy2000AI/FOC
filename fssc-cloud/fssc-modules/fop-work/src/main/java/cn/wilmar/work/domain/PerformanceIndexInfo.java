package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 绩效指标配置对象 work_performance_index
 * 
 * @author shijunyi
 * @date 2025-08-11
 */
@Data
public class PerformanceIndexInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 关联主表id */
    private String evaluationIndexSn;


    /** 考核类型描述 */
    @Excel(name = "考核模块描述",sort=12)
    private String evaluationTypeDesc;

    /** 考核类型权重 */
    @Excel(name = "考核模块权重",suffix = "%",sort=13)
    private Integer evaluationTypeScore;


    /** 考核指标描述 */
    @Excel(name = "考核指标描述",sort=14)
    private String evaluationIndexDesc;

    /** 考核指标描述分值 */
    @Excel(name = "考核指标分值",sort=15)
    private Integer evaluationIndexScore;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    private Long version;

}

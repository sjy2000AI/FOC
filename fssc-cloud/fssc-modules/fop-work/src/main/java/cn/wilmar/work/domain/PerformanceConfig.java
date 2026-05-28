package cn.wilmar.work.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 绩效指模块主数据配置对象 work_performance_config
 * 
 * @author shijunyi
 * @date 2025-08-20
 */
@Data
public class PerformanceConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private String id;

    /** 绩效配置主数据代码 */
    @Excel(name = "绩效配置主数据代码")
    private String evaluationConfigCode;

    /** 绩效配置主数据描述 */
    @Excel(name = "绩效配置主数据描述")
    private String evaluationConfigDesc;

    /** 绩效配置主数据主题描述 */
    @Excel(name = "绩效配置主数据主题描述")
    private String evaluationIndexName;

    /** 考核岗位 */
    @Excel(name = "考核岗位")
    private String evaluationPosition;

    /** 考核指标代码 */
    @Excel(name = "考核指标代码")
    private String evaluationIndexCode;

    /** 考核指标描述 */
    @Excel(name = "考核指标描述")
    private String evaluationIndexDesc;

    /** 是否删除【1是 0否】 */
    private String isDeleted;

    /** 乐观锁版本号 */
    private Long version;



}

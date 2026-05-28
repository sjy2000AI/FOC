package cn.wilmar.work.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 绩效规则校验对象 work_performance_cheakpoint
 * 
 * @author lujunda
 * @date 2025-08-13
 */
@Data
public class PerformanceCheckpoint extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 对应页面编码 */
    @Excel(name = "对应页面编码")
    private String pageCode;

    /** 是否失效 */
    @Excel(name = "是否失效")
    private String isDisabled;

    /** 字段 */
    @Excel(name = "字段")
    private String columnName;

    /** 规则 */
    @Excel(name = "规则")
    private String rule;

    /** 规则校验结果 */
    @Excel(name = "规则校验结果")
    private String checkOutcome;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    private String isDeleted;



}

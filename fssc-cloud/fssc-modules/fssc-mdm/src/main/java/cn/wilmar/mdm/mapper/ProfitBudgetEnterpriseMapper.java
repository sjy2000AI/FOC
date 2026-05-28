package cn.wilmar.mdm.mapper;

import cn.wilmar.mdm.domain.ProfitBudgetEnterprise;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 利润预算达成-企业上传 Mapper
 */
@Mapper
public interface ProfitBudgetEnterpriseMapper extends BaseMapper<ProfitBudgetEnterprise> {

    /**
     * 按年度期间删除（全量覆盖前清理旧数据）
     */
    int deleteByYearPeriod(@Param("yearPeriod") String yearPeriod);

    /**
     * 批量插入
     */
    int batchInsert(@Param("list") List<ProfitBudgetEnterprise> list);

    /**
     * 按 (year_period, company_code, line_category) 三维组合键批量删除。
     * 只覆盖本次上传行对应的精确维度，其余行数据保留。
     */
    int deleteByCompositeKeys(@Param("yearPeriod") String yearPeriod,
                              @Param("rows") List<ProfitBudgetEnterprise> rows);

    /**
     * 按 (year_period, company_code, line_category) 三维组合键批量查询。
     * 用于目标列开关关闭时取旧目标值回填。
     */
    List<ProfitBudgetEnterprise> selectByCompositeKeys(@Param("yearPeriod") String yearPeriod,
                                                       @Param("rows") List<ProfitBudgetEnterprise> rows);

    /**
     * 按 (company_code, line_category) 查询各组合下 profit_target 不为空的本年度最新期间记录（每组取一条）。
     * 用于：上传目标列为空 且 当前期间库中目标也为空时，在本年度内追溯最新目标值自动填入。
     *
     * @param yearPrefix 年度前缀，如 "2025"；SQL 使用 LIKE CONCAT(#{yearPrefix}, '%') 过滤同年数据
     */
    List<ProfitBudgetEnterprise> selectLatestTargetByCompanyAndLineCategory(
            @Param("rows") List<ProfitBudgetEnterprise> rows,
            @Param("yearPrefix") String yearPrefix);
}

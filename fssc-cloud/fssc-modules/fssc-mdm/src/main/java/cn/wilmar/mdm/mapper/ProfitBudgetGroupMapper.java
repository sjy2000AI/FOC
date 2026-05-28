package cn.wilmar.mdm.mapper;

import cn.wilmar.mdm.domain.ProfitBudgetGroup;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 利润预算达成-集团财务上传 Mapper
 */
@Mapper
public interface ProfitBudgetGroupMapper extends BaseMapper<ProfitBudgetGroup> {

    /**
     * 按年度期间删除（全量覆盖前清理旧数据）
     */
    int deleteByYearPeriod(@Param("yearPeriod") String yearPeriod);

    /**
     * 批量插入
     */
    int batchInsert(@Param("list") List<ProfitBudgetGroup> list);
}

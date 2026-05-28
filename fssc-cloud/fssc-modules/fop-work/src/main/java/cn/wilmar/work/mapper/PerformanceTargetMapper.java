package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.PerformanceTarget;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 绩效目标管理Mapper接口
 * 
 * @author lujunda
 * @date 2026-04-16
 */
public interface PerformanceTargetMapper extends BaseMapper<PerformanceTarget>
{
    /**
     * 查询绩效目标管理
     * 
     * @param id 绩效目标管理主键
     * @return 绩效目标管理
     */
    public PerformanceTarget selectPerformanceTargetById(String id);

    /**
     * 查询绩效目标管理列表
     * 
     * @param performanceTarget 绩效目标管理
     * @return 绩效目标管理集合
     */
    public List<PerformanceTarget> selectPerformanceTargetList(PerformanceTarget performanceTarget);

    /**
     * 新增绩效目标管理
     * 
     * @param performanceTarget 绩效目标管理
     * @return 结果
     */
    public int insertPerformanceTarget(PerformanceTarget performanceTarget);

    /**
     * 修改绩效目标管理
     * 
     * @param performanceTarget 绩效目标管理
     * @return 结果
     */
    public int updatePerformanceTarget(PerformanceTarget performanceTarget);

    /**
     * 删除绩效目标管理
     * 
     * @param id 绩效目标管理主键
     * @return 结果
     */
    public int deletePerformanceTargetById(String id);

    /**
     * 批量删除绩效目标管理
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePerformanceTargetByIds(String[] ids);
}

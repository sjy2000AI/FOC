package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.PerformanceImprove;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 绩效改进Mapper接口
 * 
 * @author lujunda
 * @date 2025-10-29
 */
public interface PerformanceImproveMapper extends BaseMapper<PerformanceImprove>
{
    /**
     * 查询绩效改进
     * 
     * @param id 绩效改进主键
     * @return 绩效改进
     */
    public PerformanceImprove selectPerformanceImproveById(String id);

    /**
     * 查询绩效改进列表
     * 
     * @param performanceImprove 绩效改进
     * @return 绩效改进集合
     */
    public List<PerformanceImprove> selectPerformanceImproveList(PerformanceImprove performanceImprove);

    /**
     * 新增绩效改进
     * 
     * @param performanceImprove 绩效改进
     * @return 结果
     */
    public int insertPerformanceImprove(PerformanceImprove performanceImprove);

    /**
     * 修改绩效改进
     * 
     * @param performanceImprove 绩效改进
     * @return 结果
     */
    public int updatePerformanceImprove(PerformanceImprove performanceImprove);

    /**
     * 删除绩效改进
     * 
     * @param id 绩效改进主键
     * @return 结果
     */
    public int deletePerformanceImproveById(String id);

    /**
     * 批量删除绩效改进
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePerformanceImproveByIds(String[] ids);

    int selectDeptPerformanceImproveCount(PerformanceImprove performanceImprove);

    List<PerformanceImprove> selectDeptPerformanceImproveList(PerformanceImprove performanceImprove);
}

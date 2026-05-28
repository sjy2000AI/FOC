package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.PerformanceCheckpoint;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 绩效规则校验Mapper接口
 * 
 * @author lujunda
 * @date 2025-08-13
 */
public interface PerformanceCheckpointMapper extends BaseMapper<PerformanceCheckpoint>
{
    /**
     * 查询绩效规则校验
     * 
     * @param id 绩效规则校验主键
     * @return 绩效规则校验
     */
    public PerformanceCheckpoint selectPerformancecheckpointById(String id);

    /**
     * 查询绩效规则校验列表
     * 
     * @param performanceCheckpoint 绩效规则校验
     * @return 绩效规则校验集合
     */
    public List<PerformanceCheckpoint> selectPerformancecheckpointList(PerformanceCheckpoint performanceCheckpoint);

    /**
     * 新增绩效规则校验
     * 
     * @param performanceCheckpoint 绩效规则校验
     * @return 结果
     */
    public int insertPerformancecheckpoint(PerformanceCheckpoint performanceCheckpoint);

    /**
     * 修改绩效规则校验
     * 
     * @param performanceCheckpoint 绩效规则校验
     * @return 结果
     */
    public int updatePerformancecheckpoint(PerformanceCheckpoint performanceCheckpoint);

    /**
     * 删除绩效规则校验
     * 
     * @param id 绩效规则校验主键
     * @return 结果
     */
    public int deletePerformancecheckpointById(String id);

    /**
     * 批量删除绩效规则校验
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePerformancecheckpointByIds(String[] ids);
}

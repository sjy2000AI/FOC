package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.PerformanceCheckpoint;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 绩效规则校验Service接口
 * 
 * @author lujunda
 * @date 2025-08-13
 */
public interface IPerformanceCheckpointService extends IService<PerformanceCheckpoint>
{
    /**
     * 查询
     * 
     * @param id 绩效规则校验主键
     * @return 绩效规则校验
     */
    public PerformanceCheckpoint selectPerformancecheckpointById(String id);

    /**
     * 查询列表
     * 
     * @param performanceCheckpoint 绩效规则校验
     * @return 绩效规则校验集合
     */
    public List<PerformanceCheckpoint> selectPerformancecheckpointList(PerformanceCheckpoint performanceCheckpoint);

    /**
     * 新增
     * 
     * @param performanceCheckpoint 绩效规则校验
     * @return 结果
     */
    public boolean insertPerformancecheckpoint(PerformanceCheckpoint performanceCheckpoint);

    /**
     * 修改
     * 
     * @param performanceCheckpoint 绩效规则校验
     * @return 结果
     */
    public boolean updatePerformancecheckpoint(PerformanceCheckpoint performanceCheckpoint);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效规则校验主键集合
     * @return 结果
     */
    public boolean deletePerformancecheckpointByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 绩效规则校验主键
     * @return 结果
     */
    public boolean deletePerformancecheckpointById(String id);

    /**
     * 导入
     *
     */
    public String importPerformancecheckpoint(List<PerformanceCheckpoint> dataList, boolean updateSupport, String operName);
}

package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.PerformanceTarget;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 绩效目标管理Service接口
 * 
 * @author lujunda
 * @date 2026-04-16
 */
public interface IPerformanceTargetService extends IService<PerformanceTarget>
{
    /**
     * 查询
     * 
     * @param id 绩效目标管理主键
     * @return 绩效目标管理
     */
    public PerformanceTarget selectPerformanceTargetById(String id);

    /**
     * 查询列表
     * 
     * @param performanceTarget 绩效目标管理
     * @return 绩效目标管理集合
     */
    public List<PerformanceTarget> selectPerformanceTargetList(PerformanceTarget performanceTarget);

    /**
     * 新增
     * 
     * @param performanceTarget 绩效目标管理
     * @return 结果
     */
    public boolean insertPerformanceTarget(PerformanceTarget performanceTarget);

    /**
     * 修改
     * 
     * @param performanceTarget 绩效目标管理
     * @return 结果
     */
    public boolean updatePerformanceTarget(PerformanceTarget performanceTarget);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效目标管理主键集合
     * @return 结果
     */
    public boolean deletePerformanceTargetByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 绩效目标管理主键
     * @return 结果
     */
    public boolean deletePerformanceTargetById(String id);

    /**
     * 导入
     *
     */
    public String importPerformanceTarget(List<PerformanceTarget> dataList, boolean updateSupport, String operName);
}

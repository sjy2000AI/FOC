package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.PerformanceBonus;
import cn.wilmar.work.domain.PerformanceCheckpoint;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 绩效奖金Service接口
 * 
 * @author lujunda
 * @date 2025-07-31
 */
public interface IPerformanceBonusService extends IService<PerformanceBonus>
{
    /**
     * 查询
     * 
     * @param id 绩效奖金主键
     * @return 绩效奖金
     */
    public PerformanceBonus selectPerformanceBonusById(String id);

    /**
     * 查询列表
     * 
     * @param performanceBonus 绩效奖金
     * @return 绩效奖金集合
     */
    public List<PerformanceBonus> selectPerformanceBonusList(PerformanceBonus performanceBonus);

    /**
     * 新增
     * 
     * @param performanceBonus 绩效奖金
     * @return 结果
     */
    public boolean insertPerformanceBonus(PerformanceBonus performanceBonus);

    /**
     * 修改
     * 
     * @param performanceBonus 绩效奖金
     * @return 结果
     */
    public boolean updatePerformanceBonus(PerformanceBonus performanceBonus);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效奖金主键集合
     * @return 结果
     */
    public boolean deletePerformanceBonusByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 绩效奖金主键
     * @return 结果
     */
    public boolean deletePerformanceBonusById(String id);

    /**
     * 导入
     *
     */
    public String importPerformanceBonus(List<PerformanceBonus> dataList, boolean updateSupport, String operName);

    /**
     * 提交绩效奖金数据
     * @param dataList 绩效奖金数据列表
     * @return 处理结果
     */
    String submitPerformanceBonus(List<PerformanceBonus> dataList);

    void updateCheckpointTable(List<PerformanceCheckpoint> activeCheckpoints, List<PerformanceCheckpoint> disabledCheckpoints);
}

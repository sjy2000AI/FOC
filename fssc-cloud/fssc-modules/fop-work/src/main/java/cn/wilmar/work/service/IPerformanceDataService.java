package cn.wilmar.work.service;

import java.util.List;

import cn.wilmar.work.domain.PerformanceCheckpoint;
import cn.wilmar.work.domain.PerformanceData;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 绩效数据Service接口
 * 
 * @author lujunda
 * @date 2025-07-30
 */
public interface IPerformanceDataService extends IService<PerformanceData>
{
    /**
     * 查询
     * 
     * @param id 绩效数据主键
     * @return 绩效数据
     */
    public PerformanceData selectPerformanceDataById(String id);

    /**
     * 查询列表
     * 
     * @param performanceData 绩效数据
     * @return 绩效数据集合
     */
    public List<PerformanceData> selectPerformanceDataList(PerformanceData performanceData);

    /**
     * 新增
     * 
     * @param performanceData 绩效数据
     * @return 结果
     */
    public boolean insertPerformanceData(PerformanceData performanceData);

    /**
     * 修改
     * 
     * @param performanceData 绩效数据
     * @return 结果
     */
    public boolean updatePerformanceData(PerformanceData performanceData);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效数据主键集合
     * @return 结果
     */
    public boolean deletePerformanceDataByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 绩效数据主键
     * @return 结果
     */
    public boolean deletePerformanceDataById(String id);

    /**
     * 导入
     *
     */
    public String importPerformanceData(List<PerformanceData> dataList, boolean updateSupport, String operName);

    /**
     * 提交绩效数据
     *
     * @param dataList 绩效数据列表
     * @return 处理结果
     */
    public String submitPerformanceData(List<PerformanceData> dataList);

    void updateCheckpointTable(List<PerformanceCheckpoint> activeCheckpoints, List<PerformanceCheckpoint> disabledCheckpoints);
}

package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.PerformanceConfig;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 绩效指模块主数据配置Service接口
 * 
 * @author shijunyi
 * @date 2025-08-20
 */
public interface IPerformanceConfigService extends IService<PerformanceConfig>
{
    /**
     * 查询
     * 
     * @param id 绩效指模块主数据配置主键
     * @return 绩效指模块主数据配置
     */
    public PerformanceConfig selectPerformanceConfigById(String id);

    /**
     * 查询列表
     * 
     * @param performanceConfig 绩效指模块主数据配置
     * @return 绩效指模块主数据配置集合
     */
    public List<PerformanceConfig> selectPerformanceConfigList(PerformanceConfig performanceConfig);

    /**
     * 新增
     * 
     * @param performanceConfig 绩效指模块主数据配置
     * @return 结果
     */
    public boolean insertPerformanceConfig(PerformanceConfig performanceConfig);

    /**
     * 修改
     * 
     * @param performanceConfig 绩效指模块主数据配置
     * @return 结果
     */
    public boolean updatePerformanceConfig(PerformanceConfig performanceConfig);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效指模块主数据配置主键集合
     * @return 结果
     */
    public boolean deletePerformanceConfigByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 绩效指模块主数据配置主键
     * @return 结果
     */
    public boolean deletePerformanceConfigById(String id);

    /**
     * 导入
     *
     */
    public String importPerformanceConfig(List<PerformanceConfig> dataList, boolean updateSupport, String operName);

    /**
     * 根据字典类型查询字典数据
     *
     * @param myPost 字典类型
     * @return 字典数据集合信息
     */
    List<PerformanceConfig> selectDictDataByPost(String myPost);

    List<PerformanceConfig> selectTitle();
}

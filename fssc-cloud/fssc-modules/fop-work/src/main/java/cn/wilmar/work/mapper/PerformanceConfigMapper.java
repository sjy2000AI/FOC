package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.PerformanceConfig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 绩效指模块主数据配置Mapper接口
 * 
 * @author shijunyi
 * @date 2025-08-20
 */
public interface PerformanceConfigMapper extends BaseMapper<PerformanceConfig>
{
    /**
     * 查询绩效指模块主数据配置
     * 
     * @param id 绩效指模块主数据配置主键
     * @return 绩效指模块主数据配置
     */
    public PerformanceConfig selectPerformanceConfigById(String id);

    /**
     * 查询绩效指模块主数据配置列表
     * 
     * @param performanceConfig 绩效指模块主数据配置
     * @return 绩效指模块主数据配置集合
     */
    public List<PerformanceConfig> selectPerformanceConfigList(PerformanceConfig performanceConfig);

    /**
     * 新增绩效指模块主数据配置
     * 
     * @param performanceConfig 绩效指模块主数据配置
     * @return 结果
     */
    public int insertPerformanceConfig(PerformanceConfig performanceConfig);

    /**
     * 修改绩效指模块主数据配置
     * 
     * @param performanceConfig 绩效指模块主数据配置
     * @return 结果
     */
    public int updatePerformanceConfig(PerformanceConfig performanceConfig);

    /**
     * 删除绩效指模块主数据配置
     * 
     * @param id 绩效指模块主数据配置主键
     * @return 结果
     */
    public int deletePerformanceConfigById(String id);

    /**
     * 批量删除绩效指模块主数据配置
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePerformanceConfigByIds(String[] ids);

    List<PerformanceConfig> selectDictDataByPost(@Param("myPost")String myPost);

    List<PerformanceConfig> selectTitle();
}

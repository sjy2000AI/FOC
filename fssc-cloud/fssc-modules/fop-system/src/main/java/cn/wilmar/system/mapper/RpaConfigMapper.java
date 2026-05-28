package cn.wilmar.system.mapper;

import cn.wilmar.system.domain.RpaConfig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * RPA配置Mapper接口
 * 
 * @author shijunyi
 * @date 2024-07-26
 */
public interface RpaConfigMapper extends BaseMapper<RpaConfig> {
    /**
     * 查询RPA配置
     *
     * @param configId RPA配置主键
     * @return RPA配置
     */
    public RpaConfig selectRpaConfigByConfigId(String configId);

    /**
     * 查询RPA配置列表
     *
     * @param rpaConfig RPA配置
     * @return RPA配置集合
     */
    public List<RpaConfig> selectRpaConfigList(RpaConfig rpaConfig);

    /**
     * 新增RPA配置
     *
     * @param rpaConfig RPA配置
     * @return 结果
     */
    public int insertRpaConfig(RpaConfig rpaConfig);

    /**
     * 修改RPA配置
     *
     * @param rpaConfig RPA配置
     * @return 结果
     */
    public int updateRpaConfig(RpaConfig rpaConfig);

    /**
     * 删除RPA配置
     *
     * @param configId RPA配置主键
     * @return 结果
     */
    public int deleteRpaConfigByConfigId(String configId);

    /**
     * 批量删除RPA配置
     *
     * @param configIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRpaConfigByConfigIds( String[] configIds);

    List<RpaConfig> selectRpaConfigBydept(RpaConfig rpaConfig);

    List<RpaConfig> selectRpaConfigByname(RpaConfig rpaConfig);

}

   

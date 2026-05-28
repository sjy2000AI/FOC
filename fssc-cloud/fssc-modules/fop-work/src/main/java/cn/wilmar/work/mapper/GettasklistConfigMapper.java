package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.GettasklistConfig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 多部门用户配置Mapper接口
 * 
 * @author lujunda
 * @date 2026-04-01
 */
public interface GettasklistConfigMapper extends BaseMapper<GettasklistConfig>
{
    /**
     * 查询多部门用户配置
     * 
     * @param id 多部门用户配置主键
     * @return 多部门用户配置
     */
    public GettasklistConfig selectGettasklistConfigById(String id);

    /**
     * 查询多部门用户配置列表
     * 
     * @param gettasklistConfig 多部门用户配置
     * @return 多部门用户配置集合
     */
    public List<GettasklistConfig> selectGettasklistConfigList(GettasklistConfig gettasklistConfig);

    /**
     * 新增多部门用户配置
     * 
     * @param gettasklistConfig 多部门用户配置
     * @return 结果
     */
    public int insertGettasklistConfig(GettasklistConfig gettasklistConfig);

    /**
     * 修改多部门用户配置
     * 
     * @param gettasklistConfig 多部门用户配置
     * @return 结果
     */
    public int updateGettasklistConfig(GettasklistConfig gettasklistConfig);

    /**
     * 删除多部门用户配置
     * 
     * @param id 多部门用户配置主键
     * @return 结果
     */
    public int deleteGettasklistConfigById(String id);

    /**
     * 批量删除多部门用户配置
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteGettasklistConfigByIds(String[] ids);
}

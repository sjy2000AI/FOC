package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.ModuleConfig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 模块上线时间配置Mapper接口
 * 
 * @author lujunda
 * @date 2025-05-16
 */
public interface ModuleConfigMapper extends BaseMapper<ModuleConfig>
{
    /**
     * 查询模块上线时间配置
     * 
     * @param id 模块上线时间配置主键
     * @return 模块上线时间配置
     */
    public ModuleConfig selectModuleConfigById(String id);

    /**
     * 查询模块上线时间配置列表
     * 
     * @param moduleConfig 模块上线时间配置
     * @return 模块上线时间配置集合
     */
    public List<ModuleConfig> selectModuleConfigList(ModuleConfig moduleConfig);

    /**
     * 新增模块上线时间配置
     * 
     * @param moduleConfig 模块上线时间配置
     * @return 结果
     */
    public int insertModuleConfig(ModuleConfig moduleConfig);

    /**
     * 修改模块上线时间配置
     * 
     * @param moduleConfig 模块上线时间配置
     * @return 结果
     */
    public int updateModuleConfig(ModuleConfig moduleConfig);

    /**
     * 删除模块上线时间配置
     * 
     * @param id 模块上线时间配置主键
     * @return 结果
     */
    public int deleteModuleConfigById(String id);

    /**
     * 批量删除模块上线时间配置
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteModuleConfigByIds(String[] ids);
}

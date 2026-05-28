package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.ModuleConfig;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 模块上线时间配置Service接口
 * 
 * @author lujunda
 * @date 2025-05-16
 */
public interface IModuleConfigService extends IService<ModuleConfig>
{
    /**
     * 查询
     * 
     * @param id 模块上线时间配置主键
     * @return 模块上线时间配置
     */
    public ModuleConfig selectModuleConfigById(String id);

    /**
     * 查询列表
     * 
     * @param moduleConfig 模块上线时间配置
     * @return 模块上线时间配置集合
     */
    public List<ModuleConfig> selectModuleConfigList(ModuleConfig moduleConfig);

    /**
     * 新增
     * 
     * @param moduleConfig 模块上线时间配置
     * @return 结果
     */
    public boolean insertModuleConfig(ModuleConfig moduleConfig);

    /**
     * 修改
     * 
     * @param moduleConfig 模块上线时间配置
     * @return 结果
     */
    public boolean updateModuleConfig(ModuleConfig moduleConfig);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的模块上线时间配置主键集合
     * @return 结果
     */
    public boolean deleteModuleConfigByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 模块上线时间配置主键
     * @return 结果
     */
    public boolean deleteModuleConfigById(String id);

    /**
     * 导入
     *
     */
    public String importModuleConfig(List<ModuleConfig> dataList, boolean updateSupport, String operName);

    /**
     * 根据 module_detail 查询唯一记录
     *
     * @param moduleDetail 模块详情值
     * @return 匹配的 ModuleConfig 对象，若不存在则返回 null
     */
    public ModuleConfig getModuleByModuleDetail(String moduleDetail);
}

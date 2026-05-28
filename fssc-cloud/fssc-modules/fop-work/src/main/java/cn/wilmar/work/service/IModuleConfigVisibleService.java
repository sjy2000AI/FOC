package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.ModuleConfigVisible;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 瑕疵模块显隐配置
Service接口
 * 
 * @author lujunda
 * @date 2025-06-25
 */
public interface IModuleConfigVisibleService extends IService<ModuleConfigVisible>
{
    /**
     * 查询
     * 
     * @param id 瑕疵模块显隐配置
主键
     * @return 瑕疵模块显隐配置

     */
    public ModuleConfigVisible selectModuleConfigVisibleById(String id);

    /**
     * 查询列表
     * 
     * @param moduleConfigVisible 瑕疵模块显隐配置

     * @return 瑕疵模块显隐配置
集合
     */
    public List<ModuleConfigVisible> selectModuleConfigVisibleList(ModuleConfigVisible moduleConfigVisible);

    /**
     * 新增
     * 
     * @param moduleConfigVisible 瑕疵模块显隐配置

     * @return 结果
     */
    public boolean insertModuleConfigVisible(ModuleConfigVisible moduleConfigVisible);

    /**
     * 修改
     * 
     * @param moduleConfigVisible 瑕疵模块显隐配置

     * @return 结果
     */
    public boolean updateModuleConfigVisible(ModuleConfigVisible moduleConfigVisible);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的瑕疵模块显隐配置
主键集合
     * @return 结果
     */
    public boolean deleteModuleConfigVisibleByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 瑕疵模块显隐配置
主键
     * @return 结果
     */
    public boolean deleteModuleConfigVisibleById(String id);

    /**
     * 导入
     *
     */
    public String importModuleConfigVisible(List<ModuleConfigVisible> dataList, boolean updateSupport, String operName);

    /**
     * 根据参数获取唯一匹配的瑕疵模块显隐配置
     *
     * @param moduleConfigVisible 参数对象
     * @return 唯一匹配的瑕疵模块显隐配置
     */
    ModuleConfigVisible getFlawModuleVisibleByParams(ModuleConfigVisible moduleConfigVisible);
}

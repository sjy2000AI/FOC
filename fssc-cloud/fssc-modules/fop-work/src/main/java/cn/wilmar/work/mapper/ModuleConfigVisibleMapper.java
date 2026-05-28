package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.ModuleConfigVisible;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 瑕疵模块显隐配置
Mapper接口
 * 
 * @author lujunda
 * @date 2025-06-25
 */
public interface ModuleConfigVisibleMapper extends BaseMapper<ModuleConfigVisible>
{
    /**
     * 查询瑕疵模块显隐配置

     * 
     * @param id 瑕疵模块显隐配置
主键
     * @return 瑕疵模块显隐配置

     */
    public ModuleConfigVisible selectModuleConfigVisibleById(String id);

    /**
     * 查询瑕疵模块显隐配置
列表
     * 
     * @param moduleConfigVisible 瑕疵模块显隐配置

     * @return 瑕疵模块显隐配置
集合
     */
    public List<ModuleConfigVisible> selectModuleConfigVisibleList(ModuleConfigVisible moduleConfigVisible);

    /**
     * 新增瑕疵模块显隐配置

     * 
     * @param moduleConfigVisible 瑕疵模块显隐配置

     * @return 结果
     */
    public int insertModuleConfigVisible(ModuleConfigVisible moduleConfigVisible);

    /**
     * 修改瑕疵模块显隐配置

     * 
     * @param moduleConfigVisible 瑕疵模块显隐配置

     * @return 结果
     */
    public int updateModuleConfigVisible(ModuleConfigVisible moduleConfigVisible);

    /**
     * 删除瑕疵模块显隐配置

     * 
     * @param id 瑕疵模块显隐配置
主键
     * @return 结果
     */
    public int deleteModuleConfigVisibleById(String id);

    /**
     * 批量删除瑕疵模块显隐配置

     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteModuleConfigVisibleByIds(String[] ids);

    /**
     * 根据参数获取唯一匹配的瑕疵模块显隐配置
     *
     * @param moduleConfigVisible 参数对象
     * @return 唯一匹配的瑕疵模块显隐配置
     */
    ModuleConfigVisible getFlawModuleVisibleByParams(@Param("moduleConfigVisible") ModuleConfigVisible moduleConfigVisible);
}

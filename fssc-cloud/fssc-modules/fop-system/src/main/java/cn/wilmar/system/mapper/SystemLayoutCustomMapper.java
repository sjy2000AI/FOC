package cn.wilmar.system.mapper;

import java.util.List;
import cn.wilmar.system.domain.SystemLayoutCustom;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 自定义布局Mapper接口
 * 
 * @author kongjie
 * @date 2024-04-12
 */
public interface SystemLayoutCustomMapper extends BaseMapper<SystemLayoutCustom>
{
    /**
     * 查询自定义布局
     * 
     * @param id 自定义布局主键
     * @return 自定义布局
     */
    public SystemLayoutCustom selectSystemLayoutCustomById(String id);

    /**
     * 查询自定义布局列表
     * 
     * @param systemLayoutCustom 自定义布局
     * @return 自定义布局集合
     */
    public List<SystemLayoutCustom> selectSystemLayoutCustomList(SystemLayoutCustom systemLayoutCustom);

    /**
     * 新增自定义布局
     * 
     * @param systemLayoutCustom 自定义布局
     * @return 结果
     */
    public int insertSystemLayoutCustom(SystemLayoutCustom systemLayoutCustom);

    /**
     * 修改自定义布局
     * 
     * @param systemLayoutCustom 自定义布局
     * @return 结果
     */
    public int updateSystemLayoutCustom(SystemLayoutCustom systemLayoutCustom);

    /**
     * 删除自定义布局
     * 
     * @param id 自定义布局主键
     * @return 结果
     */
    public int deleteSystemLayoutCustomById(String id);

    /**
     * 批量删除自定义布局
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSystemLayoutCustomByIds(String[] ids);
}

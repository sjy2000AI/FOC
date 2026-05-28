package cn.wilmar.system.service;

import java.util.List;
import cn.wilmar.system.domain.SystemLayoutCustom;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 自定义布局Service接口
 * 
 * @author kongjie
 * @date 2024-04-12
 */
public interface ISystemLayoutCustomService extends IService<SystemLayoutCustom>
{
    /**
     * 查询
     * 
     * @param id 自定义布局主键
     * @return 自定义布局
     */
    public SystemLayoutCustom selectSystemLayoutCustomById(String id);

    /**
     * 查询列表
     * 
     * @param systemLayoutCustom 自定义布局
     * @return 自定义布局集合
     */
    public List<SystemLayoutCustom> selectSystemLayoutCustomList(SystemLayoutCustom systemLayoutCustom);

    /**
     * 新增
     * 
     * @param systemLayoutCustom 自定义布局
     * @return 结果
     */
    public boolean insertSystemLayoutCustom(SystemLayoutCustom systemLayoutCustom);

    /**
     * 修改
     * 
     * @param systemLayoutCustom 自定义布局
     * @return 结果
     */
    public boolean updateSystemLayoutCustom(SystemLayoutCustom systemLayoutCustom);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的自定义布局主键集合
     * @return 结果
     */
    public boolean deleteSystemLayoutCustomByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 自定义布局主键
     * @return 结果
     */
    public boolean deleteSystemLayoutCustomById(String id);

    /**
     * 导入
     *
     */
    public String importSystemLayoutCustom(List<SystemLayoutCustom> dataList, boolean updateSupport, String operName);
}

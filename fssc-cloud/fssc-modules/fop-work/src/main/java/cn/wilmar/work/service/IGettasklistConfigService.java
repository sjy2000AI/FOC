package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.GettasklistConfig;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 多部门用户配置Service接口
 * 
 * @author lujunda
 * @date 2026-04-01
 */
public interface IGettasklistConfigService extends IService<GettasklistConfig>
{
    /**
     * 查询
     * 
     * @param id 多部门用户配置主键
     * @return 多部门用户配置
     */
    public GettasklistConfig selectGettasklistConfigById(String id);

    /**
     * 查询列表
     * 
     * @param gettasklistConfig 多部门用户配置
     * @return 多部门用户配置集合
     */
    public List<GettasklistConfig> selectGettasklistConfigList(GettasklistConfig gettasklistConfig);

    /**
     * 新增
     * 
     * @param gettasklistConfig 多部门用户配置
     * @return 结果
     */
    public boolean insertGettasklistConfig(GettasklistConfig gettasklistConfig);

    /**
     * 修改
     * 
     * @param gettasklistConfig 多部门用户配置
     * @return 结果
     */
    public boolean updateGettasklistConfig(GettasklistConfig gettasklistConfig);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的多部门用户配置主键集合
     * @return 结果
     */
    public boolean deleteGettasklistConfigByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 多部门用户配置主键
     * @return 结果
     */
    public boolean deleteGettasklistConfigById(String id);

    /**
     * 导入
     *
     */
    public String importGettasklistConfig(List<GettasklistConfig> dataList, boolean updateSupport, String operName);
}

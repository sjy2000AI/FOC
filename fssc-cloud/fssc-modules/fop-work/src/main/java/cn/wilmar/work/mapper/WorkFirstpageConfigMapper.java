package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.WorkFirstpageConfig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 首页展示卡片配置Mapper接口
 * 
 * @author lujunda
 * @date 2026-04-15
 */
public interface WorkFirstpageConfigMapper extends BaseMapper<WorkFirstpageConfig>
{
    /**
     * 查询首页展示卡片配置
     * 
     * @param id 首页展示卡片配置主键
     * @return 首页展示卡片配置
     */
    public WorkFirstpageConfig selectWorkFirstpageConfigById(String id);

    /**
     * 查询首页展示卡片配置列表
     * 
     * @param workFirstpageConfig 首页展示卡片配置
     * @return 首页展示卡片配置集合
     */
    public List<WorkFirstpageConfig> selectWorkFirstpageConfigList(WorkFirstpageConfig workFirstpageConfig);

    /**
     * 新增首页展示卡片配置
     * 
     * @param workFirstpageConfig 首页展示卡片配置
     * @return 结果
     */
    public int insertWorkFirstpageConfig(WorkFirstpageConfig workFirstpageConfig);

    /**
     * 修改首页展示卡片配置
     * 
     * @param workFirstpageConfig 首页展示卡片配置
     * @return 结果
     */
    public int updateWorkFirstpageConfig(WorkFirstpageConfig workFirstpageConfig);

    /**
     * 删除首页展示卡片配置
     * 
     * @param id 首页展示卡片配置主键
     * @return 结果
     */
    public int deleteWorkFirstpageConfigById(String id);

    /**
     * 批量删除首页展示卡片配置
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWorkFirstpageConfigByIds(String[] ids);
}

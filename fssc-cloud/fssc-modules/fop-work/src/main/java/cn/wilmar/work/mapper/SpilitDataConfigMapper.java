package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.SpilitDataConfig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 拆分配置Mapper接口
 * 
 * @author shijunyi
 * @date 2025-01-13
 */
public interface SpilitDataConfigMapper extends BaseMapper<SpilitDataConfig>
{
    /**
     * 查询拆分配置
     * 
     * @param id 拆分配置主键
     * @return 拆分配置
     */
    public SpilitDataConfig selectSpilitDataConfigById(String id);

    /**
     * 查询拆分配置列表
     * 
     * @param spilitDataConfig 拆分配置
     * @return 拆分配置集合
     */
    public List<SpilitDataConfig> selectSpilitDataConfigList(SpilitDataConfig spilitDataConfig);

    /**
     * 新增拆分配置
     * 
     * @param spilitDataConfig 拆分配置
     * @return 结果
     */
    public int insertSpilitDataConfig(SpilitDataConfig spilitDataConfig);

    /**
     * 修改拆分配置
     * 
     * @param spilitDataConfig 拆分配置
     * @return 结果
     */
    public int updateSpilitDataConfig(SpilitDataConfig spilitDataConfig);

    /**
     * 删除拆分配置
     * 
     * @param id 拆分配置主键
     * @return 结果
     */
    public int deleteSpilitDataConfigById(String id);

    /**
     * 批量删除拆分配置
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSpilitDataConfigByIds(String[] ids);
}

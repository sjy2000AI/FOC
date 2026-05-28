package cn.wilmar.work.service;

import java.util.Date;
import java.util.List;
import cn.wilmar.work.domain.SpilitDataConfig;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 拆分配置Service接口
 * 
 * @author shijunyi
 * @date 2025-01-13
 */
public interface ISpilitDataConfigService extends IService<SpilitDataConfig>
{
    /**
     * 查询
     * 
     * @param id 拆分配置主键
     * @return 拆分配置
     */
    public SpilitDataConfig selectSpilitDataConfigById(String id);

    SpilitDataConfig findConfigsByTime(String targetTime, String name);

    /**
     * 查询列表
     * 
     * @param spilitDataConfig 拆分配置
     * @return 拆分配置集合
     */
    public List<SpilitDataConfig> selectSpilitDataConfigList(SpilitDataConfig spilitDataConfig);

    /**
     * 新增
     * 
     * @param spilitDataConfig 拆分配置
     * @return 结果
     */
    public boolean insertSpilitDataConfig(SpilitDataConfig spilitDataConfig);

    /**
     * 修改
     * 
     * @param spilitDataConfig 拆分配置
     * @return 结果
     */
    public boolean updateSpilitDataConfig(SpilitDataConfig spilitDataConfig);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的拆分配置主键集合
     * @return 结果
     */
    public boolean deleteSpilitDataConfigByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 拆分配置主键
     * @return 结果
     */
    public boolean deleteSpilitDataConfigById(String id);

    /**
     * 导入
     *
     */
    public String importSpilitDataConfig(List<SpilitDataConfig> dataList, boolean updateSupport, String operName);
}

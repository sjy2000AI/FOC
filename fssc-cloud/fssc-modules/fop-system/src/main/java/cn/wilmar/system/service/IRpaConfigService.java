package cn.wilmar.system.service;

import cn.wilmar.system.domain.RpaConfig;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * RPA配置Service接口
 * 
 * @author shijunyi
 * @date 2024-07-26
 */
public interface IRpaConfigService extends IService<RpaConfig>
{
    /**
     * 查询
     * 
     * @param configId RPA配置主键
     * @return RPA配置
     */
    public RpaConfig selectRpaConfigByConfigId(String configId);

    /**
     * 查询列表
     * 
     * @param rpaConfig RPA配置
     * @return RPA配置集合
     */
    public List<RpaConfig> selectRpaConfigList(RpaConfig rpaConfig);

    /**
     * 新增
     * 
     * @param rpaConfig RPA配置
     * @return 结果
     */
    public int insertRpaConfig(RpaConfig rpaConfig);

    /**
     * 修改
     * 
     * @param rpaConfig RPA配置
     * @return 结果
     */
    public int updateRpaConfig(RpaConfig rpaConfig);

    /**
     * 批量删除
     * 
     * @param configIds 需要删除的RPA配置主键集合
     * @return 结果
     */
    public int deleteRpaConfigByConfigIds(String[] configIds);

    /**
     * 删除信息
     * 
     * @param configId RPA配置主键
     * @return 结果
     */
    public boolean deleteRpaConfigByConfigId(String configId);

    /**
     * 导入
     *
     */
    public String importRpaConfig(List<RpaConfig> dataList, boolean updateSupport, String operName);
}

package cn.wilmar.system.service;

import java.util.List;
import cn.wilmar.system.domain.RpaMarketInfos;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.datasource.annotation.RPA;

@RPA
/**
 * 卖场信息Service接口
 * 
 * @author lujunda
 * @date 2025-02-07
 */
public interface IRpaMarketInfosService extends IService<RpaMarketInfos>
{
    /**
     * 查询
     * 
     * @param id 卖场信息主键
     * @return 卖场信息
     */
    public RpaMarketInfos selectRpaMarketInfosById(String id);

    /**
     * 查询列表
     * 
     * @param rpaMarketInfos 卖场信息
     * @return 卖场信息集合
     */
    public List<RpaMarketInfos> selectRpaMarketInfosList(RpaMarketInfos rpaMarketInfos);

    /**
     * 新增
     * 
     * @param rpaMarketInfos 卖场信息
     * @return 结果
     */
    public boolean insertRpaMarketInfos(RpaMarketInfos rpaMarketInfos);

    /**
     * 修改
     * 
     * @param rpaMarketInfos 卖场信息
     * @return 结果
     */
    public boolean updateRpaMarketInfos(RpaMarketInfos rpaMarketInfos);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的卖场信息主键集合
     * @return 结果
     */
    public boolean deleteRpaMarketInfosByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 卖场信息主键
     * @return 结果
     */
    public boolean deleteRpaMarketInfosById(String id);

    /**
     * 导入
     *
     */
    public String importRpaMarketInfos(List<RpaMarketInfos> dataList, boolean updateSupport, String operName);
}

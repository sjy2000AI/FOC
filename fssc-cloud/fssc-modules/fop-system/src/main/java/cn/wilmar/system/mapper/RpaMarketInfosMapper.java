package cn.wilmar.system.mapper;

import java.util.List;
import cn.wilmar.system.domain.RpaMarketInfos;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 卖场信息Mapper接口
 * 
 * @author lujunda
 * @date 2025-02-07
 */
public interface RpaMarketInfosMapper extends BaseMapper<RpaMarketInfos>
{
    /**
     * 查询卖场信息
     * 
     * @param id 卖场信息主键
     * @return 卖场信息
     */
    public RpaMarketInfos selectRpaMarketInfosById(String id);

    /**
     * 查询卖场信息列表
     * 
     * @param rpaMarketInfos 卖场信息
     * @return 卖场信息集合
     */
    public List<RpaMarketInfos> selectRpaMarketInfosList(RpaMarketInfos rpaMarketInfos);

    /**
     * 新增卖场信息
     * 
     * @param rpaMarketInfos 卖场信息
     * @return 结果
     */
    public int insertRpaMarketInfos(RpaMarketInfos rpaMarketInfos);

    /**
     * 修改卖场信息
     * 
     * @param rpaMarketInfos 卖场信息
     * @return 结果
     */
    public int updateRpaMarketInfos(RpaMarketInfos rpaMarketInfos);

    /**
     * 删除卖场信息
     * 
     * @param id 卖场信息主键
     * @return 结果
     */
    public int deleteRpaMarketInfosById(String id);

    /**
     * 批量删除卖场信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRpaMarketInfosByIds(String[] ids);
}

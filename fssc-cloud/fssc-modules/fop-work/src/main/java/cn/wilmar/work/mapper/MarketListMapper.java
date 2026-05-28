package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.MarketList;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 1.0卖场清单Mapper接口
 * 
 * @author shijunyi
 * @date 2024-10-15
 */
public interface MarketListMapper extends BaseMapper<MarketList>
{
    /**
     * 查询1.0卖场清单
     * 
     * @param id 1.0卖场清单主键
     * @return 1.0卖场清单
     */
    public MarketList selectMarketListById(String id);

    /**
     * 查询1.0卖场清单列表
     * 
     * @param marketList 1.0卖场清单
     * @return 1.0卖场清单集合
     */
    public List<MarketList> selectMarketListList(MarketList marketList);

    /**
     * 新增1.0卖场清单
     * 
     * @param marketList 1.0卖场清单
     * @return 结果
     */
    public int insertMarketList(MarketList marketList);

    /**
     * 修改1.0卖场清单
     * 
     * @param marketList 1.0卖场清单
     * @return 结果
     */
    public int updateMarketList(MarketList marketList);

    /**
     * 删除1.0卖场清单
     * 
     * @param id 1.0卖场清单主键
     * @return 结果
     */
    public int deleteMarketListById(String id);

    /**
     * 批量删除1.0卖场清单
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMarketListByIds(String[] ids);
}

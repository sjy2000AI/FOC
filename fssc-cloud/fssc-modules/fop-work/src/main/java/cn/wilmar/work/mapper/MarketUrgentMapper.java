package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.MarketUrgent;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 按卖场加急流程清单Mapper接口
 * 
 * @author shijunyi
 * @date 2024-10-15
 */
public interface MarketUrgentMapper extends BaseMapper<MarketUrgent>
{
    /**
     * 查询按卖场加急流程清单
     * 
     * @param id 按卖场加急流程清单主键
     * @return 按卖场加急流程清单
     */
    public MarketUrgent selectMarketUrgentById(String id);

    /**
     * 查询按卖场加急流程清单列表
     * 
     * @param marketUrgent 按卖场加急流程清单
     * @return 按卖场加急流程清单集合
     */
    public List<MarketUrgent> selectMarketUrgentList(MarketUrgent marketUrgent);

    /**
     * 新增按卖场加急流程清单
     * 
     * @param marketUrgent 按卖场加急流程清单
     * @return 结果
     */
    public int insertMarketUrgent(MarketUrgent marketUrgent);

    /**
     * 修改按卖场加急流程清单
     * 
     * @param marketUrgent 按卖场加急流程清单
     * @return 结果
     */
    public int updateMarketUrgent(MarketUrgent marketUrgent);

    /**
     * 删除按卖场加急流程清单
     * 
     * @param id 按卖场加急流程清单主键
     * @return 结果
     */
    public int deleteMarketUrgentById(String id);

    /**
     * 批量删除按卖场加急流程清单
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMarketUrgentByIds(String[] ids);
}

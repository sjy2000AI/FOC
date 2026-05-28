package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.MarketList;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 1.0卖场清单Service接口
 * 
 * @author shijunyi
 * @date 2024-10-15
 */
public interface IMarketListService extends IService<MarketList>
{
    /**
     * 查询
     * 
     * @param id 1.0卖场清单主键
     * @return 1.0卖场清单
     */
    public MarketList selectMarketListById(String id);

    /**
     * 查询列表
     * 
     * @param marketList 1.0卖场清单
     * @return 1.0卖场清单集合
     */
    public List<MarketList> selectMarketListList(MarketList marketList);

    /**
     * 新增
     * 
     * @param marketList 1.0卖场清单
     * @return 结果
     */
    public boolean insertMarketList(MarketList marketList);

    /**
     * 修改
     * 
     * @param marketList 1.0卖场清单
     * @return 结果
     */
    public boolean updateMarketList(MarketList marketList);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的1.0卖场清单主键集合
     * @return 结果
     */
    public boolean deleteMarketListByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 1.0卖场清单主键
     * @return 结果
     */
    public boolean deleteMarketListById(String id);

    /**
     * 导入
     *
     */
    public String importMarketList(List<MarketList> dataList, boolean updateSupport, String operName);
}

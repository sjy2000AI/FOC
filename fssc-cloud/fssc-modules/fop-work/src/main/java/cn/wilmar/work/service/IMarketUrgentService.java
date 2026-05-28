package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.MarketUrgent;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 按卖场加急流程清单Service接口
 * 
 * @author shijunyi
 * @date 2024-10-15
 */
public interface IMarketUrgentService extends IService<MarketUrgent>
{
    /**
     * 查询
     * 
     * @param id 按卖场加急流程清单主键
     * @return 按卖场加急流程清单
     */
    public MarketUrgent selectMarketUrgentById(String id);

    /**
     * 查询列表
     * 
     * @param marketUrgent 按卖场加急流程清单
     * @return 按卖场加急流程清单集合
     */
    public List<MarketUrgent> selectMarketUrgentList(MarketUrgent marketUrgent);

    /**
     * 新增
     * 
     * @param marketUrgent 按卖场加急流程清单
     * @return 结果
     */
    public boolean insertMarketUrgent(MarketUrgent marketUrgent);

    /**
     * 修改
     * 
     * @param marketUrgent 按卖场加急流程清单
     * @return 结果
     */
    public boolean updateMarketUrgent(MarketUrgent marketUrgent);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的按卖场加急流程清单主键集合
     * @return 结果
     */
    public boolean deleteMarketUrgentByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 按卖场加急流程清单主键
     * @return 结果
     */
    public boolean deleteMarketUrgentById(String id);

    /**
     * 导入
     *
     */
    public String importMarketUrgent(List<MarketUrgent> dataList, boolean updateSupport, String operName);
}

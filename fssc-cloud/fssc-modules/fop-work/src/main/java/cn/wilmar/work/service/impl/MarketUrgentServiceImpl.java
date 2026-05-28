package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.MarketUrgentMapper;
import cn.wilmar.work.domain.MarketUrgent;
import cn.wilmar.work.service.IMarketUrgentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 按卖场加急流程清单Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-10-15
 */
@Service
public class MarketUrgentServiceImpl extends ServiceImpl<MarketUrgentMapper, MarketUrgent> implements IMarketUrgentService
{
    @Autowired
    private MarketUrgentMapper marketUrgentMapper;

    private static final Logger log = LoggerFactory.getLogger(MarketUrgentServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 按卖场加急流程清单主键
     * @return 按卖场加急流程清单
     */
    @Slave
    @Override
    public MarketUrgent selectMarketUrgentById(String id) {
        LambdaQueryWrapper<MarketUrgent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MarketUrgent::getId, id)
            .orderByDesc(MarketUrgent::getCreateTime)
            .last("limit 1");
        return marketUrgentMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param marketUrgent 按卖场加急流程清单
     * @return 按卖场加急流程清单
     */
    @Slave
    @Override
    public List<MarketUrgent> selectMarketUrgentList(MarketUrgent marketUrgent) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<MarketUrgent> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(marketUrgent.getXxx()), MarketUrgent::getXxx, marketUrgent.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return marketUrgentMapper.selectMarketUrgentList(marketUrgent);
    }

    /**
     * 新增
     * 
     * @param marketUrgent 按卖场加急流程清单
     * @return 结果
     */
    @Override
    public boolean insertMarketUrgent(MarketUrgent marketUrgent) {
        marketUrgent.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(marketUrgent);
    }

    /**
     * 修改
     * 
     * @param marketUrgent 按卖场加急流程清单
     * @return 结果
     */
    @Override
    public boolean updateMarketUrgent(MarketUrgent marketUrgent)
    {
        marketUrgent.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(marketUrgent);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的按卖场加急流程清单主键
     * @return 结果
     */
    @Override
    public boolean deleteMarketUrgentByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 按卖场加急流程清单主键
     * @return 结果
     */
    @Override
    public boolean deleteMarketUrgentById(String id)
    {
        return super.removeById(id);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importMarketUrgent(List<MarketUrgent> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }


}

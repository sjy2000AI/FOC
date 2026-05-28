package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.MarketListMapper;
import cn.wilmar.work.domain.MarketList;
import cn.wilmar.work.service.IMarketListService;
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
 * 1.0卖场清单Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-10-15
 */
@Service
public class MarketListServiceImpl extends ServiceImpl<MarketListMapper, MarketList> implements IMarketListService
{
    @Autowired
    private MarketListMapper marketListMapper;

    private static final Logger log = LoggerFactory.getLogger(MarketListServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 1.0卖场清单主键
     * @return 1.0卖场清单
     */
    @Slave
    @Override
    public MarketList selectMarketListById(String id) {
        LambdaQueryWrapper<MarketList> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MarketList::getId, id)
            .orderByDesc(MarketList::getCreateTime)
            .last("limit 1");
        return marketListMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param marketList 1.0卖场清单
     * @return 1.0卖场清单
     */
    @Slave
    @Override
    public List<MarketList> selectMarketListList(MarketList marketList) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<MarketList> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(marketList.getXxx()), MarketList::getXxx, marketList.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return marketListMapper.selectMarketListList(marketList);
    }

    /**
     * 新增
     * 
     * @param marketList 1.0卖场清单
     * @return 结果
     */
    @Override
    public boolean insertMarketList(MarketList marketList) {
        marketList.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(marketList);
    }

    /**
     * 修改
     * 
     * @param marketList 1.0卖场清单
     * @return 结果
     */
    @Override
    public boolean updateMarketList(MarketList marketList)
    {
        marketList.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(marketList);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的1.0卖场清单主键
     * @return 结果
     */
    @Override
    public boolean deleteMarketListByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 1.0卖场清单主键
     * @return 结果
     */
    @Override
    public boolean deleteMarketListById(String id)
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
    public String importMarketList(List<MarketList> dataList, boolean updateSupport, String operName)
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

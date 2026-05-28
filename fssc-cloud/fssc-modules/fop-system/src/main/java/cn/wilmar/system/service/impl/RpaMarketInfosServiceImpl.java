package cn.wilmar.system.service.impl;

import java.util.List;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.system.mapper.RpaMarketInfosMapper;
import cn.wilmar.system.domain.RpaMarketInfos;
import cn.wilmar.system.service.IRpaMarketInfosService;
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
 * 卖场信息Service业务层处理
 * 
 * @author lujunda
 * @date 2025-02-07
 */
@Service
public class RpaMarketInfosServiceImpl extends ServiceImpl<RpaMarketInfosMapper, RpaMarketInfos> implements IRpaMarketInfosService
{
    @Autowired
    private RpaMarketInfosMapper rpaMarketInfosMapper;

    private static final Logger log = LoggerFactory.getLogger(RpaMarketInfosServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 卖场信息主键
     * @return 卖场信息
     */
    @Override
    public RpaMarketInfos selectRpaMarketInfosById(String id) {
        LambdaQueryWrapper<RpaMarketInfos> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RpaMarketInfos::getId, id)
            .orderByDesc(RpaMarketInfos::getCreateTime)
            .last("limit 1");
        return rpaMarketInfosMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param rpaMarketInfos 卖场信息
     * @return 卖场信息
     */
    @Override
    public List<RpaMarketInfos> selectRpaMarketInfosList(RpaMarketInfos rpaMarketInfos) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<RpaMarketInfos> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(rpaMarketInfos.getXxx()), RpaMarketInfos::getXxx, rpaMarketInfos.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return rpaMarketInfosMapper.selectRpaMarketInfosList(rpaMarketInfos);
    }

    /**
     * 新增
     * 
     * @param rpaMarketInfos 卖场信息
     * @return 结果
     */
    @Override
    public boolean insertRpaMarketInfos(RpaMarketInfos rpaMarketInfos) {
        rpaMarketInfos.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(rpaMarketInfos);
    }

    /**
     * 修改
     * 
     * @param rpaMarketInfos 卖场信息
     * @return 结果
     */
    @Override
    public boolean updateRpaMarketInfos(RpaMarketInfos rpaMarketInfos)
    {
        rpaMarketInfos.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(rpaMarketInfos);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的卖场信息主键
     * @return 结果
     */
    @Override
    public boolean deleteRpaMarketInfosByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 卖场信息主键
     * @return 结果
     */
    @Override
    public boolean deleteRpaMarketInfosById(String id)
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
    public String importRpaMarketInfos(List<RpaMarketInfos> dataList, boolean updateSupport, String operName)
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

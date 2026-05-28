package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.FlawpendingImproveMapper;
import cn.wilmar.work.domain.FlawpendingImprove;
import cn.wilmar.work.service.IFlawpendingImproveService;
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
 * 改善措施Service业务层处理
 * 
 * @author lujunda
 * @date 2025-06-03
 */
@Service
public class FlawpendingImproveServiceImpl extends ServiceImpl<FlawpendingImproveMapper, FlawpendingImprove> implements IFlawpendingImproveService
{
    @Autowired
    private FlawpendingImproveMapper flawpendingImproveMapper;

    private static final Logger log = LoggerFactory.getLogger(FlawpendingImproveServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 改善措施主键
     * @return 改善措施
     */
    @Slave
    @Override
    public FlawpendingImprove selectFlawpendingImproveById(String id) {
        LambdaQueryWrapper<FlawpendingImprove> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlawpendingImprove::getId, id)
            .orderByDesc(FlawpendingImprove::getCreateTime)
            .last("limit 1");
        return flawpendingImproveMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param flawpendingImprove 改善措施
     * @return 改善措施
     */
    @Slave
    @Override
    public List<FlawpendingImprove> selectFlawpendingImproveList(FlawpendingImprove flawpendingImprove) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<FlawpendingImprove> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(flawpendingImprove.getXxx()), FlawpendingImprove::getXxx, flawpendingImprove.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return flawpendingImproveMapper.selectFlawpendingImproveList(flawpendingImprove);
    }

    /**
     * 新增
     * 
     * @param flawpendingImprove 改善措施
     * @return 结果
     */
    @Override
    public boolean insertFlawpendingImprove(FlawpendingImprove flawpendingImprove) {
        flawpendingImprove.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingImprove);
    }

    /**
     * 修改
     * 
     * @param flawpendingImprove 改善措施
     * @return 结果
     */
    @Override
    public boolean updateFlawpendingImprove(FlawpendingImprove flawpendingImprove)
    {
        flawpendingImprove.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingImprove);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的改善措施主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingImproveByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 改善措施主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingImproveById(String id)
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
    public String importFlawpendingImprove(List<FlawpendingImprove> dataList, boolean updateSupport, String operName)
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

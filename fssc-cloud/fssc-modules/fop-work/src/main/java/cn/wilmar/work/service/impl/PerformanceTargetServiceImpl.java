package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.PerformanceTargetMapper;
import cn.wilmar.work.domain.PerformanceTarget;
import cn.wilmar.work.service.IPerformanceTargetService;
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
 * 绩效目标管理Service业务层处理
 * 
 * @author lujunda
 * @date 2026-04-16
 */
@Service
public class PerformanceTargetServiceImpl extends ServiceImpl<PerformanceTargetMapper, PerformanceTarget> implements IPerformanceTargetService
{
    @Autowired
    private PerformanceTargetMapper performanceTargetMapper;

    private static final Logger log = LoggerFactory.getLogger(PerformanceTargetServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 绩效目标管理主键
     * @return 绩效目标管理
     */
    @Slave
    @Override
    public PerformanceTarget selectPerformanceTargetById(String id) {
        LambdaQueryWrapper<PerformanceTarget> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceTarget::getId, id)
            .orderByDesc(PerformanceTarget::getCreateTime)
            .last("limit 1");
        return performanceTargetMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param performanceTarget 绩效目标管理
     * @return 绩效目标管理
     */
    @Slave
    @Override
    public List<PerformanceTarget> selectPerformanceTargetList(PerformanceTarget performanceTarget) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<PerformanceTarget> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(performanceTarget.getXxx()), PerformanceTarget::getXxx, performanceTarget.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return performanceTargetMapper.selectPerformanceTargetList(performanceTarget);
    }

    /**
     * 新增
     * 
     * @param performanceTarget 绩效目标管理
     * @return 结果
     */
    @Override
    public boolean insertPerformanceTarget(PerformanceTarget performanceTarget) {
        performanceTarget.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceTarget);
    }

    /**
     * 修改
     * 
     * @param performanceTarget 绩效目标管理
     * @return 结果
     */
    @Override
    public boolean updatePerformanceTarget(PerformanceTarget performanceTarget)
    {
        performanceTarget.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceTarget);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效目标管理主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceTargetByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 绩效目标管理主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceTargetById(String id)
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
    public String importPerformanceTarget(List<PerformanceTarget> dataList, boolean updateSupport, String operName)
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

package cn.wilmar.work.service.impl;

import java.util.List;

import cn.wilmar.work.service.IPerformanceCheckpointService;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.PerformanceCheckpointMapper;
import cn.wilmar.work.domain.PerformanceCheckpoint;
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
 * 绩效规则校验Service业务层处理
 * 
 * @author lujunda
 * @date 2025-08-13
 */
@Service
public class PerformanceCheckpointServiceImpl extends ServiceImpl<PerformanceCheckpointMapper, PerformanceCheckpoint> implements IPerformanceCheckpointService
{
    @Autowired
    private PerformanceCheckpointMapper performanceCheckpointMapper;

    private static final Logger log = LoggerFactory.getLogger(PerformanceCheckpointServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 绩效规则校验主键
     * @return 绩效规则校验
     */
    @Slave
    @Override
    public PerformanceCheckpoint selectPerformancecheckpointById(String id) {
        LambdaQueryWrapper<PerformanceCheckpoint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceCheckpoint::getId, id)
            .orderByDesc(PerformanceCheckpoint::getCreateTime)
            .last("limit 1");
        return performanceCheckpointMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param performanceCheckpoint 绩效规则校验
     * @return 绩效规则校验
     */
    @Slave
    @Override
    public List<PerformanceCheckpoint> selectPerformancecheckpointList(PerformanceCheckpoint performanceCheckpoint) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<Performancecheckpoint> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(performancecheckpoint.getXxx()), Performancecheckpoint::getXxx, performancecheckpoint.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return performanceCheckpointMapper.selectPerformancecheckpointList(performanceCheckpoint);
    }

    /**
     * 新增
     * 
     * @param performanceCheckpoint 绩效规则校验
     * @return 结果
     */
    @Override
    public boolean insertPerformancecheckpoint(PerformanceCheckpoint performanceCheckpoint) {
        performanceCheckpoint.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceCheckpoint);
    }

    /**
     * 修改
     * 
     * @param performanceCheckpoint 绩效规则校验
     * @return 结果
     */
    @Override
    public boolean updatePerformancecheckpoint(PerformanceCheckpoint performanceCheckpoint)
    {
        performanceCheckpoint.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceCheckpoint);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效规则校验主键
     * @return 结果
     */
    @Override
    public boolean deletePerformancecheckpointByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 绩效规则校验主键
     * @return 结果
     */
    @Override
    public boolean deletePerformancecheckpointById(String id)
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
    public String importPerformancecheckpoint(List<PerformanceCheckpoint> dataList, boolean updateSupport, String operName)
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

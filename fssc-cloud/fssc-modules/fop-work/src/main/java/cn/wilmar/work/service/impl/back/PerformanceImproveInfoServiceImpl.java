package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.PerformanceImproveInfoMapper;
import cn.wilmar.work.domain.PerformanceImproveInfo;
import cn.wilmar.work.service.IPerformanceImproveInfoService;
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
 * 绩效改进子表-阶段考核指标Service业务层处理
 * 
 * @author lujunda
 * @date 2025-11-05
 */
@Service
public class PerformanceImproveInfoServiceImpl extends ServiceImpl<PerformanceImproveInfoMapper, PerformanceImproveInfo> implements IPerformanceImproveInfoService
{
    @Autowired
    private PerformanceImproveInfoMapper performanceImproveInfoMapper;

    private static final Logger log = LoggerFactory.getLogger(PerformanceImproveInfoServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 绩效改进子表-阶段考核指标主键
     * @return 绩效改进子表-阶段考核指标
     */
    @Slave
    @Override
    public PerformanceImproveInfo selectPerformanceImproveInfoById(String id) {
        LambdaQueryWrapper<PerformanceImproveInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceImproveInfo::getId, id)
            .orderByDesc(PerformanceImproveInfo::getCreateTime)
            .last("limit 1");
        return performanceImproveInfoMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param performanceImproveInfo 绩效改进子表-阶段考核指标
     * @return 绩效改进子表-阶段考核指标
     */
    @Slave
    @Override
    public List<PerformanceImproveInfo> selectPerformanceImproveInfoList(PerformanceImproveInfo performanceImproveInfo) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<PerformanceImproveInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(performanceImproveInfo.getXxx()), PerformanceImproveInfo::getXxx, performanceImproveInfo.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return performanceImproveInfoMapper.selectPerformanceImproveInfoList(performanceImproveInfo);
    }

    /**
     * 新增
     * 
     * @param performanceImproveInfo 绩效改进子表-阶段考核指标
     * @return 结果
     */
    @Override
    public boolean insertPerformanceImproveInfo(PerformanceImproveInfo performanceImproveInfo) {
        performanceImproveInfo.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceImproveInfo);
    }

    /**
     * 修改
     * 
     * @param performanceImproveInfo 绩效改进子表-阶段考核指标
     * @return 结果
     */
    @Override
    public boolean updatePerformanceImproveInfo(PerformanceImproveInfo performanceImproveInfo)
    {
        performanceImproveInfo.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceImproveInfo);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效改进子表-阶段考核指标主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceImproveInfoByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 绩效改进子表-阶段考核指标主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceImproveInfoById(String id)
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
    public String importPerformanceImproveInfo(List<PerformanceImproveInfo> dataList, boolean updateSupport, String operName)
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

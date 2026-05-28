package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.PerformanceImproveAttachmentMapper;
import cn.wilmar.work.domain.PerformanceImproveAttachment;
import cn.wilmar.work.service.IPerformanceImproveAttachmentService;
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
 * 绩效改进附件Service业务层处理
 * 
 * @author lujunda
 * @date 2025-12-30
 */
@Service
public class PerformanceImproveAttachmentServiceImpl extends ServiceImpl<PerformanceImproveAttachmentMapper, PerformanceImproveAttachment> implements IPerformanceImproveAttachmentService
{
    @Autowired
    private PerformanceImproveAttachmentMapper performanceImproveAttachmentMapper;

    private static final Logger log = LoggerFactory.getLogger(PerformanceImproveAttachmentServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 绩效改进附件主键
     * @return 绩效改进附件
     */
    @Slave
    @Override
    public PerformanceImproveAttachment selectPerformanceImproveAttachmentById(String id) {
        LambdaQueryWrapper<PerformanceImproveAttachment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceImproveAttachment::getId, id)
            .orderByDesc(PerformanceImproveAttachment::getCreateTime)
            .last("limit 1");
        return performanceImproveAttachmentMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param performanceImproveAttachment 绩效改进附件
     * @return 绩效改进附件
     */
    @Slave
    @Override
    public List<PerformanceImproveAttachment> selectPerformanceImproveAttachmentList(PerformanceImproveAttachment performanceImproveAttachment) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<PerformanceImproveAttachment> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(performanceImproveAttachment.getXxx()), PerformanceImproveAttachment::getXxx, performanceImproveAttachment.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return performanceImproveAttachmentMapper.selectPerformanceImproveAttachmentList(performanceImproveAttachment);
    }

    /**
     * 新增
     * 
     * @param performanceImproveAttachment 绩效改进附件
     * @return 结果
     */
    @Override
    public boolean insertPerformanceImproveAttachment(PerformanceImproveAttachment performanceImproveAttachment) {
        performanceImproveAttachment.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceImproveAttachment);
    }

    /**
     * 修改
     * 
     * @param performanceImproveAttachment 绩效改进附件
     * @return 结果
     */
    @Override
    public boolean updatePerformanceImproveAttachment(PerformanceImproveAttachment performanceImproveAttachment)
    {
        performanceImproveAttachment.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceImproveAttachment);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效改进附件主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceImproveAttachmentByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 绩效改进附件主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceImproveAttachmentById(String id)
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
    public String importPerformanceImproveAttachment(List<PerformanceImproveAttachment> dataList, boolean updateSupport, String operName)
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

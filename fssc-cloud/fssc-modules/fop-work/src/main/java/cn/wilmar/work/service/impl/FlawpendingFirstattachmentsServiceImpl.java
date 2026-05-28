package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.FlawpendingFirstattachmentsMapper;
import cn.wilmar.work.domain.FlawpendingFirstattachments;
import cn.wilmar.work.service.IFlawpendingFirstattachmentsService;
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
 * 审核岗第一次申诉附件Service业务层处理
 * 
 * @author lujunda
 * @date 2025-06-04
 */
@Service
public class FlawpendingFirstattachmentsServiceImpl extends ServiceImpl<FlawpendingFirstattachmentsMapper, FlawpendingFirstattachments> implements IFlawpendingFirstattachmentsService
{
    @Autowired
    private FlawpendingFirstattachmentsMapper flawpendingFirstattachmentsMapper;

    private static final Logger log = LoggerFactory.getLogger(FlawpendingFirstattachmentsServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 审核岗第一次申诉附件主键
     * @return 审核岗第一次申诉附件
     */
    @Slave
    @Override
    public FlawpendingFirstattachments selectFlawpendingFirstattachmentsById(String id) {
        LambdaQueryWrapper<FlawpendingFirstattachments> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlawpendingFirstattachments::getId, id)
            .orderByDesc(FlawpendingFirstattachments::getCreateTime)
            .last("limit 1");
        return flawpendingFirstattachmentsMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param flawpendingFirstattachments 审核岗第一次申诉附件
     * @return 审核岗第一次申诉附件
     */
    @Slave
    @Override
    public List<FlawpendingFirstattachments> selectFlawpendingFirstattachmentsList(FlawpendingFirstattachments flawpendingFirstattachments) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<FlawpendingFirstattachments> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(flawpendingFirstattachments.getXxx()), FlawpendingFirstattachments::getXxx, flawpendingFirstattachments.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return flawpendingFirstattachmentsMapper.selectFlawpendingFirstattachmentsList(flawpendingFirstattachments);
    }

    /**
     * 新增
     * 
     * @param flawpendingFirstattachments 审核岗第一次申诉附件
     * @return 结果
     */
    @Override
    public boolean insertFlawpendingFirstattachments(FlawpendingFirstattachments flawpendingFirstattachments) {
        flawpendingFirstattachments.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingFirstattachments);
    }

    /**
     * 修改
     * 
     * @param flawpendingFirstattachments 审核岗第一次申诉附件
     * @return 结果
     */
    @Override
    public boolean updateFlawpendingFirstattachments(FlawpendingFirstattachments flawpendingFirstattachments)
    {
        flawpendingFirstattachments.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingFirstattachments);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的审核岗第一次申诉附件主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingFirstattachmentsByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 审核岗第一次申诉附件主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingFirstattachmentsById(String id)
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
    public String importFlawpendingFirstattachments(List<FlawpendingFirstattachments> dataList, boolean updateSupport, String operName)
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

    @Override
    public void batchSaveAttachments(List<FlawpendingFirstattachments> attachmentsList) {
        this.saveBatch(attachmentsList);
    }

}

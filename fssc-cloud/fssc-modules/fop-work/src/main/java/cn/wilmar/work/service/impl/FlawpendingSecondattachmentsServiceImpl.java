package cn.wilmar.work.service.impl;

import java.util.List;

import cn.wilmar.work.domain.FlawpendingFirstattachments;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.FlawpendingSecondattachmentsMapper;
import cn.wilmar.work.domain.FlawpendingSecondattachments;
import cn.wilmar.work.service.IFlawpendingSecondattachmentsService;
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
 * 审核岗二次申诉附件Service业务层处理
 * 
 * @author lujunda
 * @date 2025-06-04
 */
@Service
public class FlawpendingSecondattachmentsServiceImpl extends ServiceImpl<FlawpendingSecondattachmentsMapper, FlawpendingSecondattachments> implements IFlawpendingSecondattachmentsService
{
    @Autowired
    private FlawpendingSecondattachmentsMapper flawpendingSecondattachmentsMapper;

    private static final Logger log = LoggerFactory.getLogger(FlawpendingSecondattachmentsServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 审核岗二次申诉附件主键
     * @return 审核岗二次申诉附件
     */
    @Slave
    @Override
    public FlawpendingSecondattachments selectFlawpendingSecondattachmentsById(String id) {
        LambdaQueryWrapper<FlawpendingSecondattachments> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlawpendingSecondattachments::getId, id)
            .orderByDesc(FlawpendingSecondattachments::getCreateTime)
            .last("limit 1");
        return flawpendingSecondattachmentsMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param flawpendingSecondattachments 审核岗二次申诉附件
     * @return 审核岗二次申诉附件
     */
    @Slave
    @Override
    public List<FlawpendingSecondattachments> selectFlawpendingSecondattachmentsList(FlawpendingSecondattachments flawpendingSecondattachments) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<FlawpendingSecondattachments> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(flawpendingSecondattachments.getXxx()), FlawpendingSecondattachments::getXxx, flawpendingSecondattachments.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return flawpendingSecondattachmentsMapper.selectFlawpendingSecondattachmentsList(flawpendingSecondattachments);
    }

    /**
     * 新增
     * 
     * @param flawpendingSecondattachments 审核岗二次申诉附件
     * @return 结果
     */
    @Override
    public boolean insertFlawpendingSecondattachments(FlawpendingSecondattachments flawpendingSecondattachments) {
        flawpendingSecondattachments.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingSecondattachments);
    }

    /**
     * 修改
     * 
     * @param flawpendingSecondattachments 审核岗二次申诉附件
     * @return 结果
     */
    @Override
    public boolean updateFlawpendingSecondattachments(FlawpendingSecondattachments flawpendingSecondattachments)
    {
        flawpendingSecondattachments.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingSecondattachments);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的审核岗二次申诉附件主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingSecondattachmentsByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 审核岗二次申诉附件主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingSecondattachmentsById(String id)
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
    public String importFlawpendingSecondattachments(List<FlawpendingSecondattachments> dataList, boolean updateSupport, String operName)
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
    public void batchSaveAttachments(List<FlawpendingSecondattachments> attachmentsList) {
        this.saveBatch(attachmentsList);
    }
}

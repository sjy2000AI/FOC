package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.FlawpendingFirstattachmentsCopyMapper;
import cn.wilmar.work.domain.FlawpendingFirstattachmentsCopy;
import cn.wilmar.work.service.IFlawpendingFirstattachmentsCopyService;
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
 * 审核岗第一次实体Service业务层处理
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
@Service
public class FlawpendingFirstattachmentsCopyServiceImpl extends ServiceImpl<FlawpendingFirstattachmentsCopyMapper, FlawpendingFirstattachmentsCopy> implements IFlawpendingFirstattachmentsCopyService
{
    @Autowired
    private FlawpendingFirstattachmentsCopyMapper flawpendingFirstattachmentsCopyMapper;

    private static final Logger log = LoggerFactory.getLogger(FlawpendingFirstattachmentsCopyServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 审核岗第一次实体主键
     * @return 审核岗第一次实体
     */
    @Slave
    @Override
    public FlawpendingFirstattachmentsCopy selectFlawpendingFirstattachmentsCopyById(String id) {
        LambdaQueryWrapper<FlawpendingFirstattachmentsCopy> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlawpendingFirstattachmentsCopy::getId, id)
            .orderByDesc(FlawpendingFirstattachmentsCopy::getCreateTime)
            .last("limit 1");
        return flawpendingFirstattachmentsCopyMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param flawpendingFirstattachmentsCopy 审核岗第一次实体
     * @return 审核岗第一次实体
     */
    @Slave
    @Override
    public List<FlawpendingFirstattachmentsCopy> selectFlawpendingFirstattachmentsCopyList(FlawpendingFirstattachmentsCopy flawpendingFirstattachmentsCopy) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<FlawpendingFirstattachmentsCopy> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(flawpendingFirstattachmentsCopy.getXxx()), FlawpendingFirstattachmentsCopy::getXxx, flawpendingFirstattachmentsCopy.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return flawpendingFirstattachmentsCopyMapper.selectFlawpendingFirstattachmentsCopyList(flawpendingFirstattachmentsCopy);
    }

    /**
     * 新增
     * 
     * @param flawpendingFirstattachmentsCopy 审核岗第一次实体
     * @return 结果
     */
    @Override
    public boolean insertFlawpendingFirstattachmentsCopy(FlawpendingFirstattachmentsCopy flawpendingFirstattachmentsCopy) {
        flawpendingFirstattachmentsCopy.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingFirstattachmentsCopy);
    }

    /**
     * 修改
     * 
     * @param flawpendingFirstattachmentsCopy 审核岗第一次实体
     * @return 结果
     */
    @Override
    public boolean updateFlawpendingFirstattachmentsCopy(FlawpendingFirstattachmentsCopy flawpendingFirstattachmentsCopy)
    {
        flawpendingFirstattachmentsCopy.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingFirstattachmentsCopy);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的审核岗第一次实体主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingFirstattachmentsCopyByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 审核岗第一次实体主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingFirstattachmentsCopyById(String id)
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
    public String importFlawpendingFirstattachmentsCopy(List<FlawpendingFirstattachmentsCopy> dataList, boolean updateSupport, String operName)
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

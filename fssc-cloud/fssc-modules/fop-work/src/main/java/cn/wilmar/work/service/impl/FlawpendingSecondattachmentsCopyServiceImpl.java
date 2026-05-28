package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.FlawpendingSecondattachmentsCopyMapper;
import cn.wilmar.work.domain.FlawpendingSecondattachmentsCopy;
import cn.wilmar.work.service.IFlawpendingSecondattachmentsCopyService;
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
 * 审核岗二次实体Service业务层处理
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
@Service
public class FlawpendingSecondattachmentsCopyServiceImpl extends ServiceImpl<FlawpendingSecondattachmentsCopyMapper, FlawpendingSecondattachmentsCopy> implements IFlawpendingSecondattachmentsCopyService
{
    @Autowired
    private FlawpendingSecondattachmentsCopyMapper flawpendingSecondattachmentsCopyMapper;

    private static final Logger log = LoggerFactory.getLogger(FlawpendingSecondattachmentsCopyServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 审核岗二次实体主键
     * @return 审核岗二次实体
     */
    @Slave
    @Override
    public FlawpendingSecondattachmentsCopy selectFlawpendingSecondattachmentsCopyById(String id) {
        LambdaQueryWrapper<FlawpendingSecondattachmentsCopy> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlawpendingSecondattachmentsCopy::getId, id)
            .orderByDesc(FlawpendingSecondattachmentsCopy::getCreateTime)
            .last("limit 1");
        return flawpendingSecondattachmentsCopyMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param flawpendingSecondattachmentsCopy 审核岗二次实体
     * @return 审核岗二次实体
     */
    @Slave
    @Override
    public List<FlawpendingSecondattachmentsCopy> selectFlawpendingSecondattachmentsCopyList(FlawpendingSecondattachmentsCopy flawpendingSecondattachmentsCopy) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<FlawpendingSecondattachmentsCopy> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(flawpendingSecondattachmentsCopy.getXxx()), FlawpendingSecondattachmentsCopy::getXxx, flawpendingSecondattachmentsCopy.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return flawpendingSecondattachmentsCopyMapper.selectFlawpendingSecondattachmentsCopyList(flawpendingSecondattachmentsCopy);
    }

    /**
     * 新增
     * 
     * @param flawpendingSecondattachmentsCopy 审核岗二次实体
     * @return 结果
     */
    @Override
    public boolean insertFlawpendingSecondattachmentsCopy(FlawpendingSecondattachmentsCopy flawpendingSecondattachmentsCopy) {
        flawpendingSecondattachmentsCopy.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingSecondattachmentsCopy);
    }

    /**
     * 修改
     * 
     * @param flawpendingSecondattachmentsCopy 审核岗二次实体
     * @return 结果
     */
    @Override
    public boolean updateFlawpendingSecondattachmentsCopy(FlawpendingSecondattachmentsCopy flawpendingSecondattachmentsCopy)
    {
        flawpendingSecondattachmentsCopy.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingSecondattachmentsCopy);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的审核岗二次实体主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingSecondattachmentsCopyByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 审核岗二次实体主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingSecondattachmentsCopyById(String id)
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
    public String importFlawpendingSecondattachmentsCopy(List<FlawpendingSecondattachmentsCopy> dataList, boolean updateSupport, String operName)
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

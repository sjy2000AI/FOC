package cn.wilmar.work.service.impl;

import java.util.List;

import cn.wilmar.work.domain.Flawpending;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.FlawpendingCopyMapper;
import cn.wilmar.work.domain.FlawpendingCopy;
import cn.wilmar.work.service.IFlawpendingCopyService;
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
 * 瑕疵备份Service业务层处理
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
@Service
public class FlawpendingCopyServiceImpl extends ServiceImpl<FlawpendingCopyMapper, FlawpendingCopy> implements IFlawpendingCopyService
{
    @Autowired
    private FlawpendingCopyMapper flawpendingCopyMapper;

    private static final Logger log = LoggerFactory.getLogger(FlawpendingCopyServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 瑕疵备份主键
     * @return 瑕疵备份
     */
    @Slave
    @Override
    public FlawpendingCopy selectFlawpendingCopyById(String id) {
        LambdaQueryWrapper<FlawpendingCopy> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlawpendingCopy::getId, id)
            .orderByDesc(FlawpendingCopy::getCreateTime)
            .last("limit 1");
        return flawpendingCopyMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param flawpendingCopy 瑕疵备份
     * @return 瑕疵备份
     */
    @Slave
    @Override
    public List<FlawpendingCopy> selectFlawpendingCopyList(FlawpendingCopy flawpendingCopy) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<FlawpendingCopy> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(flawpendingCopy.getXxx()), FlawpendingCopy::getXxx, flawpendingCopy.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return flawpendingCopyMapper.selectFlawpendingCopyList(flawpendingCopy);
    }

    /**
     * 新增
     * 
     * @param flawpendingCopy 瑕疵备份
     * @return 结果
     */
    @Override
    public boolean insertFlawpendingCopy(FlawpendingCopy flawpendingCopy) {
        flawpendingCopy.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingCopy);
    }

    /**
     * 修改
     * 
     * @param flawpendingCopy 瑕疵备份
     * @return 结果
     */
    @Override
    public boolean updateFlawpendingCopy(FlawpendingCopy flawpendingCopy)
    {
        flawpendingCopy.setUpdateTime(DateUtils.getNowDate());
        if (flawpendingCopy.getId() != null && !flawpendingCopy.getId().isEmpty()){
            // 获取乐观版本号
            FlawpendingCopy existing = super.getById(flawpendingCopy.getId());
            if (existing != null) {
                flawpendingCopy.setVersion(existing.getVersion());
            }
        }
        return super.saveOrUpdate(flawpendingCopy);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的瑕疵备份主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingCopyByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 瑕疵备份主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingCopyById(String id)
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
    public String importFlawpendingCopy(List<FlawpendingCopy> dataList, boolean updateSupport, String operName)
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

    /**
     * 根据processNumber查询
     *
     * @param processNumber 瑕疵代办主键
     * @return 瑕疵代办
     */
    @Slave
    @Override
    public FlawpendingCopy selectFlawpendingByPro(String processNumber) {
        LambdaQueryWrapper<FlawpendingCopy> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlawpendingCopy::getProcessNumber, processNumber)
                .eq(FlawpendingCopy::getIsDeleted,0)
                .orderByDesc(FlawpendingCopy::getCreateTime)
                .last("limit 1");
        return flawpendingCopyMapper.selectOne(wrapper);
    }


}

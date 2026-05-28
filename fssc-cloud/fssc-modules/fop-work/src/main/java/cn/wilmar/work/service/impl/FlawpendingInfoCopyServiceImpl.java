package cn.wilmar.work.service.impl;

import java.util.List;

import cn.wilmar.work.domain.FlawpendingInfo;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.FlawpendingInfoCopyMapper;
import cn.wilmar.work.domain.FlawpendingInfoCopy;
import cn.wilmar.work.service.IFlawpendingInfoCopyService;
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
 * 瑕疵分析实际Service业务层处理
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
@Service
public class FlawpendingInfoCopyServiceImpl extends ServiceImpl<FlawpendingInfoCopyMapper, FlawpendingInfoCopy> implements IFlawpendingInfoCopyService
{
    @Autowired
    private FlawpendingInfoCopyMapper flawpendingInfoCopyMapper;

    private static final Logger log = LoggerFactory.getLogger(FlawpendingInfoCopyServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 瑕疵分析实际主键
     * @return 瑕疵分析实际
     */
    @Slave
    @Override
    public FlawpendingInfoCopy selectFlawpendingInfoCopyById(String id) {
        LambdaQueryWrapper<FlawpendingInfoCopy> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlawpendingInfoCopy::getId, id)
            .orderByDesc(FlawpendingInfoCopy::getCreateTime)
            .last("limit 1");
        return flawpendingInfoCopyMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param flawpendingInfoCopy 瑕疵分析实际
     * @return 瑕疵分析实际
     */
    @Slave
    @Override
    public List<FlawpendingInfoCopy> selectFlawpendingInfoCopyList(FlawpendingInfoCopy flawpendingInfoCopy) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<FlawpendingInfoCopy> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(flawpendingInfoCopy.getXxx()), FlawpendingInfoCopy::getXxx, flawpendingInfoCopy.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return flawpendingInfoCopyMapper.selectFlawpendingInfoCopyList(flawpendingInfoCopy);
    }

    /**
     * 新增
     * 
     * @param flawpendingInfoCopy 瑕疵分析实际
     * @return 结果
     */
    @Override
    public boolean insertFlawpendingInfoCopy(FlawpendingInfoCopy flawpendingInfoCopy) {
        flawpendingInfoCopy.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingInfoCopy);
    }

    /**
     * 修改
     * 
     * @param flawpendingInfoCopy 瑕疵分析实际
     * @return 结果
     */
    @Override
    public boolean updateFlawpendingInfoCopy(FlawpendingInfoCopy flawpendingInfoCopy)
    {
        flawpendingInfoCopy.setUpdateTime(DateUtils.getNowDate());
        if (flawpendingInfoCopy.getId() != null && !flawpendingInfoCopy.getId().isEmpty()){
            // 获取乐观版本号
            FlawpendingInfoCopy existing = super.getById(flawpendingInfoCopy.getId());
            if (existing != null) {
                flawpendingInfoCopy.setVersion(existing.getVersion());
            }
        }
        return super.saveOrUpdate(flawpendingInfoCopy);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的瑕疵分析实际主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingInfoCopyByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 瑕疵分析实际主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingInfoCopyById(String id)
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
    public String importFlawpendingInfoCopy(List<FlawpendingInfoCopy> dataList, boolean updateSupport, String operName)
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
    public List<FlawpendingInfoCopy> getFlawpendingInfoByProcessNumber(String processNumber) {
        return flawpendingInfoCopyMapper.selectList(
                new LambdaQueryWrapper<FlawpendingInfoCopy>()
                        .eq(FlawpendingInfoCopy::getProcessNumber, processNumber)
        );
    }

}

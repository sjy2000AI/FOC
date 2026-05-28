package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.FlawpendingImproveCopyMapper;
import cn.wilmar.work.domain.FlawpendingImproveCopy;
import cn.wilmar.work.service.IFlawpendingImproveCopyService;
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
 * 改善措施实体Service业务层处理
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
@Service
public class FlawpendingImproveCopyServiceImpl extends ServiceImpl<FlawpendingImproveCopyMapper, FlawpendingImproveCopy> implements IFlawpendingImproveCopyService
{
    @Autowired
    private FlawpendingImproveCopyMapper flawpendingImproveCopyMapper;

    private static final Logger log = LoggerFactory.getLogger(FlawpendingImproveCopyServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 改善措施实体主键
     * @return 改善措施实体
     */
    @Slave
    @Override
    public FlawpendingImproveCopy selectFlawpendingImproveCopyById(String id) {
        LambdaQueryWrapper<FlawpendingImproveCopy> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlawpendingImproveCopy::getId, id)
            .orderByDesc(FlawpendingImproveCopy::getCreateTime)
            .last("limit 1");
        return flawpendingImproveCopyMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param flawpendingImproveCopy 改善措施实体
     * @return 改善措施实体
     */
    @Slave
    @Override
    public List<FlawpendingImproveCopy> selectFlawpendingImproveCopyList(FlawpendingImproveCopy flawpendingImproveCopy) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<FlawpendingImproveCopy> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(flawpendingImproveCopy.getXxx()), FlawpendingImproveCopy::getXxx, flawpendingImproveCopy.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return flawpendingImproveCopyMapper.selectFlawpendingImproveCopyList(flawpendingImproveCopy);
    }

    /**
     * 新增
     * 
     * @param flawpendingImproveCopy 改善措施实体
     * @return 结果
     */
    @Override
    public boolean insertFlawpendingImproveCopy(FlawpendingImproveCopy flawpendingImproveCopy) {
        flawpendingImproveCopy.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingImproveCopy);
    }

    /**
     * 修改
     * 
     * @param flawpendingImproveCopy 改善措施实体
     * @return 结果
     */
    @Override
    public boolean updateFlawpendingImproveCopy(FlawpendingImproveCopy flawpendingImproveCopy)
    {
        flawpendingImproveCopy.setUpdateTime(DateUtils.getNowDate());
        if (flawpendingImproveCopy.getId() != null && !flawpendingImproveCopy.getId().isEmpty()){
            // 获取乐观版本号
            FlawpendingImproveCopy existing = super.getById(flawpendingImproveCopy.getId());
            if (existing != null) {
                flawpendingImproveCopy.setVersion(existing.getVersion());
            }
        }
        return super.saveOrUpdate(flawpendingImproveCopy);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的改善措施实体主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingImproveCopyByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 改善措施实体主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingImproveCopyById(String id)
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
    public String importFlawpendingImproveCopy(List<FlawpendingImproveCopy> dataList, boolean updateSupport, String operName)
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

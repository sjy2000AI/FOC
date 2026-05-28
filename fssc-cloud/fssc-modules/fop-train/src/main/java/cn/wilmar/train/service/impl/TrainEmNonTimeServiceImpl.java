package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.TrainEmNonTime;
import cn.wilmar.train.mapper.TrainEmNonTimeMapper;
import cn.wilmar.train.service.ITrainEmNonTimeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.Arrays;
import java.util.List;

/**
 * 员工非作业信息接口Service业务层处理
 * 
 * @author kongjie
 * @date 2024-04-26
 */
@Service
public class TrainEmNonTimeServiceImpl extends ServiceImpl<TrainEmNonTimeMapper, TrainEmNonTime> implements ITrainEmNonTimeService
{
    @Autowired
    private TrainEmNonTimeMapper trainEmNonTimeMapper;

    private static final Logger log = LoggerFactory.getLogger(TrainEmNonTimeServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param ids 员工非作业信息接口主键
     * @return 员工非作业信息接口
     */
    @Slave
    @Override
    public TrainEmNonTime selectTrainEmNonTimeByIds(Long ids) {
        LambdaQueryWrapper<TrainEmNonTime> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainEmNonTime::getId, ids)
            .orderByDesc(TrainEmNonTime::getCreateTime)
            .last("limit 1");
        return trainEmNonTimeMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param trainEmNonTime 员工非作业信息接口
     * @return 员工非作业信息接口
     */
    @Slave
    @Override
    public List<TrainEmNonTime> selectTrainEmNonTimeList(TrainEmNonTime trainEmNonTime) {
        return trainEmNonTimeMapper.selectTrainEmNonTimeList(trainEmNonTime);
    }

    /**
     * 新增
     * 
     * @param trainEmNonTime 员工非作业信息接口
     * @return 结果
     */
    @Override
    public boolean insertTrainEmNonTime(TrainEmNonTime trainEmNonTime) {
        trainEmNonTime.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainEmNonTime);
    }

    /**
     * 修改
     * 
     * @param trainEmNonTime 员工非作业信息接口
     * @return 结果
     */
    @Override
    public boolean updateTrainEmNonTime(TrainEmNonTime trainEmNonTime)
    {
        trainEmNonTime.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainEmNonTime);
    }

    /**
     * 批量删除
     * 
     * @param idss 需要删除的员工非作业信息接口主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainEmNonTimeByIdss(Long[] idss)
    {
        return super.removeBatchByIds(Arrays.asList(idss));
    }

    /**
     * 删除单个
     * 
     * @param ids 员工非作业信息接口主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainEmNonTimeByIds(Long ids)
    {
        return super.removeById(ids);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importTrainEmNonTime(List<TrainEmNonTime> dataList, boolean updateSupport, String operName)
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

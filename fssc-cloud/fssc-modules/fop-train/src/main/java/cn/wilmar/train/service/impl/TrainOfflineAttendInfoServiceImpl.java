package cn.wilmar.train.service.impl;

import java.util.List;

import cn.wilmar.train.domain.TrainOfflineAttendUser;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.train.mapper.TrainOfflineAttendInfoMapper;
import cn.wilmar.train.domain.TrainOfflineAttendInfo;
import cn.wilmar.train.service.ITrainOfflineAttendInfoService;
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
 * 培训评估统计信息Service业务层处理
 * 
 * @author shijunyi
 * @date 2026-03-30
 */
@Service
public class TrainOfflineAttendInfoServiceImpl extends ServiceImpl<TrainOfflineAttendInfoMapper, TrainOfflineAttendInfo> implements ITrainOfflineAttendInfoService
{
    @Autowired
    private TrainOfflineAttendInfoMapper trainOfflineAttendInfoMapper;

    private static final Logger log = LoggerFactory.getLogger(TrainOfflineAttendInfoServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 培训评估统计信息主键
     * @return 培训评估统计信息
     */
    @Slave
    @Override
    public TrainOfflineAttendInfo selectTrainOfflineAttendInfoById(Long id) {
        LambdaQueryWrapper<TrainOfflineAttendInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainOfflineAttendInfo::getId, id)
            .orderByDesc(TrainOfflineAttendInfo::getCreateTime)
            .last("limit 1");
        return trainOfflineAttendInfoMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param trainOfflineAttendInfo 培训评估统计信息
     * @return 培训评估统计信息
     */
    @Slave
    @Override
    public List<TrainOfflineAttendInfo> selectTrainOfflineAttendInfoList(TrainOfflineAttendInfo trainOfflineAttendInfo) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<TrainOfflineAttendInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(trainOfflineAttendInfo.getXxx()), TrainOfflineAttendInfo::getXxx, trainOfflineAttendInfo.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return trainOfflineAttendInfoMapper.selectTrainOfflineAttendInfoList(trainOfflineAttendInfo);
    }

    /**
     * 新增
     * 
     * @param trainOfflineAttendInfo 培训评估统计信息
     * @return 结果
     */
    @Override
    public boolean insertTrainOfflineAttendInfo(TrainOfflineAttendInfo trainOfflineAttendInfo) {
        trainOfflineAttendInfo.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainOfflineAttendInfo);
    }

    /**
     * 修改
     * 
     * @param trainOfflineAttendInfo 培训评估统计信息
     * @return 结果
     */
    @Override
    public boolean updateTrainOfflineAttendInfo(TrainOfflineAttendInfo trainOfflineAttendInfo)
    {
        trainOfflineAttendInfo.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainOfflineAttendInfo);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的培训评估统计信息主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOfflineAttendInfoByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 培训评估统计信息主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOfflineAttendInfoById(Long id)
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
    public String importTrainOfflineAttendInfo(List<TrainOfflineAttendInfo> dataList, boolean updateSupport, String operName,String relatedId)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //去除两行示例行
        dataList.removeFirst();
        dataList.removeFirst();
        for (TrainOfflineAttendInfo user : dataList) {
            user.setRelatedId(relatedId);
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

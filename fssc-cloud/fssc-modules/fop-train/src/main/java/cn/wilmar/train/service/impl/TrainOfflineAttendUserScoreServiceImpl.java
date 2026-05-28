package cn.wilmar.train.service.impl;

import java.util.List;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.train.domain.TrainOfflineAttendUser;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.train.mapper.TrainOfflineAttendUserScoreMapper;
import cn.wilmar.train.domain.TrainOfflineAttendUserScore;
import cn.wilmar.train.service.ITrainOfflineAttendUserScoreService;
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
 * 培训测试成绩Service业务层处理
 * 
 * @author shijunyi
 * @date 2026-03-30
 */
@Service
public class TrainOfflineAttendUserScoreServiceImpl extends ServiceImpl<TrainOfflineAttendUserScoreMapper, TrainOfflineAttendUserScore> implements ITrainOfflineAttendUserScoreService
{
    @Autowired
    private TrainOfflineAttendUserScoreMapper trainOfflineAttendUserScoreMapper;

    private static final Logger log = LoggerFactory.getLogger(TrainOfflineAttendUserScoreServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 培训测试成绩主键
     * @return 培训测试成绩
     */
    @Slave
    @Override
    public TrainOfflineAttendUserScore selectTrainOfflineAttendUserScoreById(Long id) {
        LambdaQueryWrapper<TrainOfflineAttendUserScore> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainOfflineAttendUserScore::getId, id)
            .orderByDesc(TrainOfflineAttendUserScore::getCreateTime)
            .last("limit 1");
        return trainOfflineAttendUserScoreMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param trainOfflineAttendUserScore 培训测试成绩
     * @return 培训测试成绩
     */
    @Slave
    @Override
    public List<TrainOfflineAttendUserScore> selectTrainOfflineAttendUserScoreList(TrainOfflineAttendUserScore trainOfflineAttendUserScore) {
        return trainOfflineAttendUserScoreMapper.selectTrainOfflineAttendUserScoreList(trainOfflineAttendUserScore);
    }

    /**
     * 新增
     * 
     * @param trainOfflineAttendUserScore 培训测试成绩
     * @return 结果
     */
    @Override
    public boolean insertTrainOfflineAttendUserScore(TrainOfflineAttendUserScore trainOfflineAttendUserScore) {
        trainOfflineAttendUserScore.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainOfflineAttendUserScore);
    }

    /**
     * 修改
     * 
     * @param trainOfflineAttendUserScore 培训测试成绩
     * @return 结果
     */
    @Override
    public boolean updateTrainOfflineAttendUserScore(TrainOfflineAttendUserScore trainOfflineAttendUserScore)
    {
        trainOfflineAttendUserScore.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainOfflineAttendUserScore);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的培训测试成绩主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOfflineAttendUserScoreByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 培训测试成绩主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOfflineAttendUserScoreById(Long id)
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
    public String importTrainOfflineAttendUserScore(List<TrainOfflineAttendUserScore> dataList, boolean updateSupport, String operName, String relatedId)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty()|| CollUtil.size(dataList) <= 2)
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //去除两行示例行
        dataList.removeFirst();
        dataList.removeFirst();
        //mp批量插入，使用事务
        for (TrainOfflineAttendUserScore user : dataList) {
            user.setRelatedId(relatedId);
        }
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }


}

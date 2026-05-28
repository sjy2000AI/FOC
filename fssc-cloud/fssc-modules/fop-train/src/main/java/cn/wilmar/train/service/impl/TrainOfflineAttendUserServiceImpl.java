package cn.wilmar.train.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.train.mapper.TrainOfflineAttendUserMapper;
import cn.wilmar.train.domain.TrainOfflineAttendUser;
import cn.wilmar.train.service.ITrainOfflineAttendUserService;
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
 * 培训签到信息Service业务层处理
 * 
 * @author shijunyi
 * @date 2026-03-30
 */
@Service
public class TrainOfflineAttendUserServiceImpl extends ServiceImpl<TrainOfflineAttendUserMapper, TrainOfflineAttendUser> implements ITrainOfflineAttendUserService
{
    @Autowired
    private TrainOfflineAttendUserMapper trainOfflineAttendUserMapper;

    private static final Logger log = LoggerFactory.getLogger(TrainOfflineAttendUserServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 培训签到信息主键
     * @return 培训签到信息
     */
    @Slave
    @Override
    public TrainOfflineAttendUser selectTrainOfflineAttendUserById(Long id) {
        LambdaQueryWrapper<TrainOfflineAttendUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainOfflineAttendUser::getId, id)
            .orderByDesc(TrainOfflineAttendUser::getCreateTime)
            .last("limit 1");
        return trainOfflineAttendUserMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param trainOfflineAttendUser 培训签到信息
     * @return 培训签到信息
     */
    @Slave
    @Override
    public List<TrainOfflineAttendUser> selectTrainOfflineAttendUserList(TrainOfflineAttendUser trainOfflineAttendUser) {
        return trainOfflineAttendUserMapper.selectTrainOfflineAttendUserList(trainOfflineAttendUser);
    }

    /**
     * 新增
     * 
     * @param trainOfflineAttendUser 培训签到信息
     * @return 结果
     */
    @Override
    public boolean insertTrainOfflineAttendUser(TrainOfflineAttendUser trainOfflineAttendUser) {
        trainOfflineAttendUser.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainOfflineAttendUser);
    }

    /**
     * 修改
     * 
     * @param trainOfflineAttendUser 培训签到信息
     * @return 结果
     */
    @Override
    public boolean updateTrainOfflineAttendUser(TrainOfflineAttendUser trainOfflineAttendUser)
    {
        trainOfflineAttendUser.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainOfflineAttendUser);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的培训签到信息主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOfflineAttendUserByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 培训签到信息主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOfflineAttendUserById(Long id)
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
    public String importTrainOfflineAttendUser(List<TrainOfflineAttendUser> dataList, boolean updateSupport,
                                               String operName,String relatedId)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //去除两行示例行
        dataList.removeFirst();
        dataList.removeFirst();
        for (TrainOfflineAttendUser user : dataList) {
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

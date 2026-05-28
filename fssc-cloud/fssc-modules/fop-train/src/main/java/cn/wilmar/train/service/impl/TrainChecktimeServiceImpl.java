package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.TrainChecktime;
import cn.wilmar.train.mapper.TrainChecktimeMapper;
import cn.wilmar.train.service.ITrainChecktimeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.mybatis.logging.Logger;
import org.mybatis.logging.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
public class TrainChecktimeServiceImpl extends ServiceImpl<TrainChecktimeMapper, TrainChecktime> implements ITrainChecktimeService {
    @Autowired
    private TrainChecktimeMapper trainChecktimeMapper;

    private static final Logger log = LoggerFactory.getLogger(TrainChecktimeServiceImpl.class);

    /**
     * 根据id查询
     *
     * @param id checktime主键
     * @return checktime
     */
    @Slave
    @Override
    public TrainChecktime selectTrainChecktimeById(Long id) {
        LambdaQueryWrapper<TrainChecktime> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainChecktime::getId, id)
                .orderByDesc(TrainChecktime::getCreateTime)
                .last("limit 1");
        return trainChecktimeMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     *
     * @param trainChecktime checktime
     * @return checktime
     */
    @Slave
    @Override
    public List<TrainChecktime> selectTrainChecktimeList(TrainChecktime trainChecktime) {
        return trainChecktimeMapper.selectTrainChecktimeList(trainChecktime);
    }

    /**
     * 新增
     *
     * @param trainChecktime checktime
     * @return 结果
     */
    @Override
    public boolean insertTrainChecktime(TrainChecktime trainChecktime) {
        trainChecktime.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainChecktime);
    }

    /**
     * 修改
     *
     * @param trainChecktime checktime
     * @return 结果
     */
    @Override
    public boolean updateTrainChecktime(TrainChecktime trainChecktime)
    {
        trainChecktime.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainChecktime);
    }

    /**
     * 批量删除
     *
     * @param ids 需要删除的checktime主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainChecktimeByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     *
     * @param id checktime主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainChecktimeById(Long id)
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
    public String importTrainChecktime(List<TrainChecktime> dataList, boolean updateSupport, String operName)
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
    public TrainChecktime getUserTime(String name, Date date) {
        return trainChecktimeMapper.getUserTime(name,date);
    }

    @Override
    public List<TrainChecktime> selectMyTrainChecktimeList(TrainChecktime trainChecktime, String nickName) {
        LambdaQueryWrapper<TrainChecktime> queryWrapper = new LambdaQueryWrapper<>();

        // 添加 trainChecktime 的筛选条件
        if (trainChecktime != null) {
            if (StringUtils.isNotBlank(trainChecktime.getName())) {
                queryWrapper.like(TrainChecktime::getName, trainChecktime.getName());
            }
            if (trainChecktime.getBeginDatetime() != null && trainChecktime.getEndDatetime() != null) {
                queryWrapper.between(TrainChecktime::getDate, trainChecktime.getBeginDatetime(), trainChecktime.getEndDatetime());
            }
            if (StringUtils.isNotBlank(trainChecktime.getDateTimeSort())) {
                queryWrapper.orderBy(true, trainChecktime.getDateTimeSort().equalsIgnoreCase("asc"), TrainChecktime::getDateTime);
            }
        }
        // 添加当前登录用户的筛选条件
        queryWrapper.eq(TrainChecktime::getName, nickName);
        return baseMapper.selectList(queryWrapper);
    }
}

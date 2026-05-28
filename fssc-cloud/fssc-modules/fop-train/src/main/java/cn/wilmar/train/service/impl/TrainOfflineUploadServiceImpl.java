package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.SendDate;
import cn.wilmar.train.domain.TrainOfflineIssue;
import cn.wilmar.train.domain.TrainOfflineUpload;
import cn.wilmar.train.mapper.TrainOfflineIssueMapper;
import cn.wilmar.train.mapper.TrainOfflineUploadMapper;
import cn.wilmar.train.service.ITrainOfflineUploadService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.sql.Time;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 培训记录Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-07-25
 */
@Service
public class TrainOfflineUploadServiceImpl extends ServiceImpl<TrainOfflineUploadMapper, TrainOfflineUpload> implements ITrainOfflineUploadService
{
    @Autowired
    private TrainOfflineUploadMapper trainOfflineUploadMapper;

    @Autowired
    private TrainOfflineIssueMapper trainOfflineIssueMapper;
    private static final Logger log = LoggerFactory.getLogger(TrainOfflineUploadServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 培训记录主键
     * @return 培训记录
     */
    @Slave
    @Override
    public TrainOfflineUpload selectTrainOfflineUploadById(String id) {
        LambdaQueryWrapper<TrainOfflineUpload> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainOfflineUpload::getId, id)
            .orderByDesc(TrainOfflineUpload::getCreateTime)
            .last("limit 1");
        return trainOfflineUploadMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param trainOfflineUpload 培训记录
     * @return 培训记录
     */
    @Slave
    @Override
    public List<TrainOfflineUpload> selectTrainOfflineUploadList(TrainOfflineUpload trainOfflineUpload) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<TrainOfflineUpload> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(trainOfflineUpload.getXxx()), TrainOfflineUpload::getXxx, trainOfflineUpload.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return trainOfflineUploadMapper.selectTrainOfflineUploadList(trainOfflineUpload);
    }

    /**
     * 新增
     * 
     * @param trainOfflineUpload 培训记录
     * @return 结果
     */
    @Override
    public boolean insertTrainOfflineUpload(TrainOfflineUpload trainOfflineUpload) {
        trainOfflineUpload.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainOfflineUpload);
    }

    /**
     * 修改
     * 
     * @param trainOfflineUpload 培训记录
     * @return 结果
     */
    @Override
    public boolean updateTrainOfflineUpload(TrainOfflineUpload trainOfflineUpload)
    {
        trainOfflineUpload.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainOfflineUpload);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的培训记录主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOfflineUploadByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 培训记录主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOfflineUploadById(Long id)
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
    public String importTrainOfflineUpload(List<TrainOfflineUpload> dataList, boolean updateSupport, String operName)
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
     * 发布培训至个人
     *
     */
    @Override
    public void sendDatas(String trainId) {
        TrainOfflineUpload trainOfflineUpload =new TrainOfflineUpload();
        trainOfflineUpload.setTrainId(trainId);
        TrainOfflineIssue trainOfflineIssue =trainOfflineIssueMapper.selectTrainOfflineIssueByTrainId(trainId);
        String subject =trainOfflineIssue.getSubject();
        trainOfflineUpload.setSubject(subject);
        Date  date =trainOfflineIssue.getTrainDate();
        trainOfflineUpload.setTrainDate(date);
        String trainplace =trainOfflineIssue.getTrainPlace();
        trainOfflineUpload.setTrainPlace(trainplace);
        Date happenTime =trainOfflineIssue.getHappenTime();
        trainOfflineUpload.setHappenTime(happenTime);
        Date endTime =trainOfflineIssue.getEndTime();
        trainOfflineUpload.setEndTime(endTime);
        Long time =trainOfflineIssue.getTrainTime();
        trainOfflineUpload.setTrainTime(time);
        String object =trainOfflineIssue.getObject();
        trainOfflineUpload.setObject(object);
        String company =trainOfflineIssue.getTrainCompany();
        trainOfflineUpload.setTrainCompany(company);
        String dept =trainOfflineIssue.getTrainDept();
        trainOfflineUpload.setTrainDept(dept);
        String group =trainOfflineIssue.getTrainGroup();
        trainOfflineUpload.setTrainGroup(group);
        String level =trainOfflineIssue.getTrainLevel();
        trainOfflineUpload.setTrainLevel(level);
        String lecture =trainOfflineIssue.getLecturer();
        trainOfflineUpload.setLecturer(lecture);
        String nature = trainOfflineIssue.getNature();
        trainOfflineUpload.setNature(nature);
        String testform =trainOfflineIssue.getTestForm();
        trainOfflineUpload.setTestForm(testform);
        trainOfflineUpload.setState("1");
        trainOfflineUpload.setCreateBy(FopSecurityUtils.getLoginUser().getUsername());
        insertTrainOfflineUpload(trainOfflineUpload);
    }

    /**
     * 数据归档
     *
     */
    @Override
    public void sendDate(SendDate sendDate) {
        List<String> ids = sendDate.getIds();
        for (String id : ids) {
            TrainOfflineUpload trainOfflineUpload =trainOfflineUploadMapper.selectTrainOfflineUploadById(id);
            trainOfflineUpload.setState("2");
            updateById(trainOfflineUpload);
        }
    }
}

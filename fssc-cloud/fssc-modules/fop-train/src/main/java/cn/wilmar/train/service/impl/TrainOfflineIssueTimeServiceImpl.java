package cn.wilmar.train.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.train.domain.*;
import cn.wilmar.train.mapper.TrainOfflineAttendInfoMapper;
import cn.wilmar.train.mapper.TrainOfflineAttendUserMapper;
import cn.wilmar.train.mapper.TrainOfflineAttendUserScoreMapper;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.train.mapper.TrainOfflineIssueTimeMapper;
import cn.wilmar.train.service.ITrainOfflineIssueTimeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 培训场次信息Service业务层处理
 * 
 * @author shijunyi
 * @date 2026-03-25
 */
@Service
public class TrainOfflineIssueTimeServiceImpl extends ServiceImpl<TrainOfflineIssueTimeMapper, TrainOfflineIssueTime> implements ITrainOfflineIssueTimeService
{
    @Autowired
    private TrainOfflineIssueTimeMapper trainOfflineIssueTimeMapper;

    @Autowired
    private TrainOfflineAttendUserMapper trainOfflineAttendUserMapper;

    @Autowired
    private TrainOfflineAttendUserScoreMapper trainOfflineAttendUserScoreMapper;

    @Autowired
    private TrainOfflineAttendInfoMapper trainOfflineAttendInfoMapper;

    private static final Logger log = LoggerFactory.getLogger(TrainOfflineIssueTimeServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 培训场次信息主键
     * @return 培训场次信息
     */
    @Slave
    @Override
    public TrainOfflineIssueTime selectTrainOfflineIssueTimeById(String id) {
        LambdaQueryWrapper<TrainOfflineIssueTime> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainOfflineIssueTime::getId, id)
            .orderByDesc(TrainOfflineIssueTime::getCreateTime)
            .last("limit 1");
        TrainOfflineIssueTime trainOfflineIssueTime= trainOfflineIssueTimeMapper.selectOne(wrapper);
        if(trainOfflineIssueTime !=null){
            List<FileInfo> fileInfos = trainOfflineIssueTimeMapper.getInfos(id);
            trainOfflineIssueTime.setLessons(fileInfos);
            List<PhotoInfo> photoInfos = trainOfflineIssueTimeMapper.getInfosPh(id);
            trainOfflineIssueTime.setPhotos(photoInfos);
        }
        return trainOfflineIssueTime;
    }

    /**
     * 查询列表
     * 
     * @param trainOfflineIssueTime 培训场次信息
     * @return 培训场次信息
     */
    @Slave
    @Override
    public List<TrainOfflineIssueTime> selectTrainOfflineIssueTimeList(TrainOfflineIssueTime trainOfflineIssueTime) {
        // 1. 查询原列表
        List<TrainOfflineIssueTime> list = trainOfflineIssueTimeMapper.selectTrainOfflineIssueTimeList(trainOfflineIssueTime);

        if (CollUtil.isEmpty(list)) {
            return list;
        }
        // 2. 提取所有 id（String 类型）
        List<String> ids = list.stream()
                .map(TrainOfflineIssueTime::getId)
                .collect(Collectors.toList());

        // 3. 根据 related_id 查询 【去重后的 my_dept】
        List<Map<String, Object>> deptMapList = trainOfflineIssueTimeMapper.selectDeptByRelatedIds(ids);

        // 4. 转成 Map<String related_id, String 拼接部门>
        Map<String, String> deptMap = deptMapList.stream()
                .collect(Collectors.toMap(
                        map -> map.get("related_id").toString(),
                        map -> map.get("my_dept").toString()
                ));

        // 5. 塞回原对象
        list.forEach(item -> {
            item.setAttendDept(deptMap.getOrDefault(item.getId(), ""));
        });

        return list;
    }

    /**
     * 新增
     * 
     * @param trainOfflineIssueTime 培训场次信息
     * @return 结果
     */
    @Override
    public boolean insertTrainOfflineIssueTime(TrainOfflineIssueTime trainOfflineIssueTime) {
        trainOfflineIssueTime.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainOfflineIssueTime);
    }

    /**
     * 修改
     * 
     * @param trainOfflineIssueTime 培训场次信息
     * @return 结果
     */
    @Override
    public boolean updateTrainOfflineIssueTime(TrainOfflineIssueTime trainOfflineIssueTime)
    {
        String relatedId = trainOfflineIssueTime.getId();
        TrainOfflineAttendUser query = new TrainOfflineAttendUser();
        query.setRelatedId(relatedId);
        List<TrainOfflineAttendUser> userList = trainOfflineAttendUserMapper.selectTrainOfflineAttendUserList(query);

        if (CollUtil.isNotEmpty(userList)) {
            // ===================== 原有统计逻辑 =====================
            // 1. 部门去重 + 拼接
            Set<String> deptSet = new LinkedHashSet<>();
            BigDecimal totalTime = BigDecimal.ZERO;

            for (TrainOfflineAttendUser user : userList) {
                if (StringUtils.isNotBlank(user.getMyDept())) {
                    deptSet.add(user.getMyDept().trim());
                }
                if (user.getAttendTotalTime() != null) {
                    totalTime = totalTime.add(new BigDecimal(user.getAttendTotalTime()));
                }
            }

            String allDepts = String.join("、", deptSet);
            int attendanceCount = userList.size();
            int planCount = trainOfflineIssueTime.getAttendNumber() == null ? 1 : trainOfflineIssueTime.getAttendNumber();

            BigDecimal attendanceRate = BigDecimal.ZERO;
            if (planCount > 0) {
                attendanceRate = new BigDecimal(attendanceCount)
                        .divide(new BigDecimal(planCount), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
            }

            // ===================== 新增：评分合格统计逻辑（已做空处理） =====================
            int totalScoreCount = 0;
            int okCount = 0;
            BigDecimal passRate = BigDecimal.ZERO;

            TrainOfflineAttendUserScore scoreQuery = new TrainOfflineAttendUserScore();
            scoreQuery.setRelatedId(relatedId);
            List<TrainOfflineAttendUserScore> scoreList = trainOfflineAttendUserScoreMapper.selectTrainOfflineAttendUserScoreList(scoreQuery);

            // 只有 scoreList 不为空才统计
            if (CollUtil.isNotEmpty(scoreList)) {
                totalScoreCount = scoreList.size();
                okCount = Math.toIntExact(scoreList.stream().filter(score -> "是".equals(score.getIsOk())).count());

                if (totalScoreCount > 0) {
                    passRate = new BigDecimal(okCount)
                            .divide(new BigDecimal(totalScoreCount), 4, RoundingMode.HALF_UP)
                            .multiply(new BigDecimal("100"));
                }
            }

            BigDecimal finalAveScore = BigDecimal.ZERO;
            TrainOfflineAttendInfo attendInfo =new TrainOfflineAttendInfo();
            attendInfo.setRelatedId(relatedId);
            List<TrainOfflineAttendInfo> attendInfoList =
                    trainOfflineAttendInfoMapper.selectTrainOfflineAttendInfoList(attendInfo);
            if (CollUtil.isNotEmpty(attendInfoList)) {
                // 1. 累加所有 aveScore
                BigDecimal sumScore = BigDecimal.ZERO;
                for (TrainOfflineAttendInfo info : attendInfoList) {
                    if (info.getAveScore() != null) {
                        sumScore = sumScore.add(info.getAveScore());
                    }
                }
                // 2. 总和 / 总条数 = 最终平均分（保留4位小数）
                int totalCount = attendInfoList.size();
                if (totalCount > 0) {
                    finalAveScore = sumScore
                            .divide(new BigDecimal(totalCount), 4, RoundingMode.HALF_UP);
                }
            }


            // ===================== 新增：取任意一条 attendTime 赋值给 trueTime（Date类型） =====================
            TrainOfflineAttendUser firstUser = userList.get(0);
            Date attendTime = firstUser.getAttendTime();
            String dateStr = DateUtils.parseDateToStr("yyyy-MM-dd", attendTime);
            Date trueDate = DateUtils.parseDate(dateStr);
            if (trueDate != null) {
                trainOfflineIssueTime.setTrueTime(trueDate);
            }

            // ===================== 全部结果 set 进主表 =====================
            trainOfflineIssueTime.setAttendDept(allDepts);
            trainOfflineIssueTime.setTotalHours(totalTime);
            trainOfflineIssueTime.setTrueNumber(attendanceCount);
            trainOfflineIssueTime.setAttendPercent(attendanceRate);
            trainOfflineIssueTime.setAverScore(finalAveScore);
            // 新增字段（即便没有评分数据，也会 set 0，不会报错）
            trainOfflineIssueTime.setTestNumber(totalScoreCount);
            trainOfflineIssueTime.setTestRightNumber(okCount);
            trainOfflineIssueTime.setTestRightPercent(passRate);
        }
        trainOfflineIssueTime.setUpdateTime(DateUtils.getNowDate());
        // 1. 处理附件（依赖建议编号，需在编号设置后执行）
        addFile(trainOfflineIssueTime.getLessons(), trainOfflineIssueTime.getId());
        addPhoto(trainOfflineIssueTime.getPhotos(), trainOfflineIssueTime.getId());
        return super.saveOrUpdate(trainOfflineIssueTime);
    }
    public void addFile(List<FileInfo> lessons, String id){
        for(FileInfo fileInfo:lessons){
            String username = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
            fileInfo.setUploadId(id);
            fileInfo.setCreateBy(username);
            trainOfflineAttendUserMapper.addFile(fileInfo);
        }
    }

    public void addPhoto(List<PhotoInfo> photoInfos, String id){
        for(PhotoInfo photoInfo:photoInfos){
            String username = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
            photoInfo.setPhotoId(id);
            photoInfo.setCreateBy(username);
            trainOfflineAttendUserMapper.addFilePhoto(photoInfo);
        }
    }
    /**
     * 批量删除
     *
     * @param ids 需要删除的培训场次信息主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOfflineIssueTimeByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     *
     * @param id 培训场次信息主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOfflineIssueTimeById(String id)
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
    public String importTrainOfflineIssueTime(List<TrainOfflineIssueTime> dataList, boolean updateSupport, String operName)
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
    public void delFileLes(String id) {
        trainOfflineIssueTimeMapper.delFileLes(id);
    }

    @Override
    public void delFilePhoto(String id) {
        trainOfflineIssueTimeMapper.delFilePhoto(id);
    }

    @Override
    public void updateDataList() {
        List<TrainOfflineIssueTime> list = list();
        for (TrainOfflineIssueTime trainOfflineIssueTime : list) {
            // 1. 获取开始时间、当前时间
            Date happenTime = trainOfflineIssueTime.getHappenTime();
            Date now = new Date();

            // 2. 防空值 + 新增：如果状态是2，不修改，直接跳过
            if (happenTime == null || "2".equals(trainOfflineIssueTime.getState())) {
                continue;
            }

            // 3. 核心判断（只有不是3的才会走到这里）
            if (now.before(happenTime)) {
                // 当前时间 小于 开始时间 → 0
                trainOfflineIssueTime.setState("0");
            } else {
                // 当前时间 大于等于 开始时间 → 1
                trainOfflineIssueTime.setState("1");
            }

            // 4. 更新到数据库
            updateById(trainOfflineIssueTime);
        }
    }

    @Override
    public TrainOfflineIssueTime getTimeByRelatedId(String relatedId) {
        LambdaQueryWrapper<TrainOfflineIssueTime> wrapper = new LambdaQueryWrapper<>();
        // 条件：relatedId 相等
        wrapper.eq(TrainOfflineIssueTime::getRelatedId, relatedId);
        // 按 happen_time 升序 → 取最早的一条
        wrapper.orderByAsc(TrainOfflineIssueTime::getHappenTime);
        // 只取 1 条
        wrapper.last("LIMIT 1");

        // 返回查询结果
        return trainOfflineIssueTimeMapper.selectOne(wrapper);
    }
}

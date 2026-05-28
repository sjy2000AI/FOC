package cn.wilmar.train.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.wilmar.train.domain.*;
import cn.wilmar.train.mapper.TrainOfflineIssueMapper;
import cn.wilmar.train.service.*;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.system.api.domain.fop.OfflineTrainNoticeReq;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
/**
 * 线下培训发布查询Service业务层处理
 *
 * @author ruoyi
 * @date 2023-12-26
 */
@Service
@Slf4j
public class TrainOfflineIssueServiceImpl extends ServiceImpl<TrainOfflineIssueMapper, TrainOfflineIssue> implements ITrainOfflineIssueService
{
    @Autowired
    private TrainOfflineIssueMapper trainOfflineIssueMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private ITrainOfflineIssueSubService trainOfflineIssueSubService;

    @Autowired
    private ITrainOfflineUploadService trainOfflineUploadService;

    @Autowired
    private ITrainOfflineIssueTimeService trainOfflineIssueTimeService;

    @Autowired
    private ITrainUserService trainUserService;
    /**
     * 查询线下培训发布查询
     *
     * @param id 线下培训发布查询主键
     * @return 线下培训发布查询
     */
    @Override
    public TrainOfflineIssue selectTrainOfflineIssueById(String id)
    {
        TrainOfflineIssue trainOfflineIssue = trainOfflineIssueMapper.selectTrainOfflineIssueById(id);
        if(trainOfflineIssue!=null){
            String Id1= trainOfflineIssue.getId();
            if(Id1 !=null){
                trainOfflineIssue.setTrainOfflineIssueInfos(trainOfflineIssueMapper.getFileDatas(Id1));
            }
            // 3. 查询该主表下的所有场次数据
            List<TrainOfflineIssueTime> sessionList = trainOfflineIssueMapper.selectIssueTimeByRealtedId(Id1);
            if (sessionList != null && !sessionList.isEmpty()) {
                // 4. 为每个场次查询必修/选修用户
                for (TrainOfflineIssueTime session : sessionList) {
                    String sessionId = session.getId();
                    if (sessionId != null) {
                        // 4.1 查询必修用户（course_label=1）
                        List<TrainParticipant> requiredUsers = trainOfflineIssueMapper.selectParticipantBySessionIdAndType(sessionId, "1");
                        session.setRequiredUsers(requiredUsers);

                        // 4.2 查询选修用户（course_label=2）
                        List<TrainParticipant> optionalUsers = trainOfflineIssueMapper.selectParticipantBySessionIdAndType(sessionId, "2");
                        session.setOptionalUsers(optionalUsers);
                    }
                }
                // 5. 将场次列表赋值给主对象
                trainOfflineIssue.setTrainSessionList(sessionList);
            }
        }
        return trainOfflineIssue;
    }

    @Override
    public TrainOfflineIssue selectTrainOfflineIssueByTrainId(String id)
    {
        TrainOfflineIssue trainOfflineIssue = trainOfflineIssueMapper.selectTrainOfflineIssueByTrainId(id);
        return trainOfflineIssue;
    }
    /**
     * 查询线下培训发布查询列表
     *
     * @param trainOfflineIssue 线下培训发布查询
     * @return 线下培训发布查询
     */
    @Slave
    @Override
    public List<TrainOfflineIssue> selectTrainOfflineIssueList(TrainOfflineIssue trainOfflineIssue)
    {
        return trainOfflineIssueMapper.selectTrainOfflineIssueList(trainOfflineIssue);
    }

    /**
     * 新增线下培训发布查询
     *
     * @param trainOfflineIssue 线下培训发布查询
     * @return 结果
     */
    @Override
    public int insertTrainOfflineIssue(TrainOfflineIssue trainOfflineIssue)
    {
        trainOfflineIssue.setCreateTime(DateUtils.getNowDate());
        trainOfflineIssue.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        String code;
        try {
            code = remoteFopSystemService.getCodeFromNotice("offline",SecurityConstants.INNER).getData();
        } catch (Exception e) {
            log.error("cuowu",e);
            throw new ServiceException("错误");
        }
        trainOfflineIssue.setTrainId(code);
        int i =trainOfflineIssueMapper.insertTrainOfflineIssue(trainOfflineIssue);
        List<TrainOfflineIssueInfo> trainOfflineIssueInfos = trainOfflineIssue.getTrainOfflineIssueInfos();
        for(TrainOfflineIssueInfo trainOfflineIssueInfo : trainOfflineIssueInfos){
            trainOfflineIssueInfo.setOfflineId(trainOfflineIssue.getTrainId());
            String nickName = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
            trainOfflineIssueInfo.setCreateBy(nickName);
            trainOfflineIssueMapper.addFile(trainOfflineIssueInfo);
        }
        return i;
    }

    /**
     * 修改线下培训发布查询
     *
     * @param trainOfflineIssue 线下培训发布查询
     * @return 结果
     */
    @Override
    public int updateTrainOfflineIssue(TrainOfflineIssue trainOfflineIssue)
    {
        trainOfflineIssue.setUpdateTime(DateUtils.getNowDate());
        // 终止接口 / 只改状态时，不传附件，所以直接更新主表
        int i = trainOfflineIssueMapper.updateTrainOfflineIssue(trainOfflineIssue);
        List<TrainOfflineIssueInfo> trainOfflineIssueInfos = trainOfflineIssue.getTrainOfflineIssueInfos();
        if (trainOfflineIssueInfos != null && !trainOfflineIssueInfos.isEmpty()) {
            String nickName = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
            for(TrainOfflineIssueInfo trainOfflineIssueInfo : trainOfflineIssueInfos){
                trainOfflineIssueInfo.setOfflineId(trainOfflineIssue.getTrainId());
                trainOfflineIssueInfo.setCreateBy(nickName);
                trainOfflineIssueMapper.addFile(trainOfflineIssueInfo);
            }
        }

        return i;
    }

    /**
     * 批量删除线下培训发布查询
     *
     * @param ids 需要删除的线下培训发布查询主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOfflineIssueByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除线下培训发布查询信息
     *
     * @param id 线下培训发布查询主键
     * @return 结果
     */
    @Override
    public int deleteTrainOfflineIssueById(Long id)
    {
        return trainOfflineIssueMapper.deleteTrainOfflineIssueById(id);
    }

    /**
     * 导入线下培训发布查询数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importTrainOfflineIssue(List<TrainOfflineIssue> dataList, boolean updateSupport, String operName)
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
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }


    @Override
    public void sendAddr(SendData sendData) {
        List<String> ids = sendData.getIds();
        List<String> names = sendData.getNames();
        List<TrainUser> list = trainUserService.lambdaQuery().in(TrainUser::getCourseLabel, names).list();
        List<String> collect = list.stream().map(TrainUser::getUserCode).collect(Collectors.toList());
        for (String id : ids) {
            TrainOfflineIssue issue = trainOfflineIssueMapper.selectTrainOfflineIssueById(id);
            remoteFopSystemService.sendAddrDatas(issue.getTrainPlace(),
                    JSONObject.toJSONString(collect),
                    SecurityConstants.INNER);
            trainOfflineIssueSubService.sendDatas(issue.getTrainId(),issue.getLecturer(),
                    JSONObject.toJSONString(collect));
            trainOfflineUploadService.sendDatas(issue.getTrainId());
            issue.setState("2");
            updateById(issue);
        }
    }

    @Override
    public void addFile(List<TrainOfflineIssueInfo> issueInfos) {
        for(TrainOfflineIssueInfo trainOfflineIssue : issueInfos){
            String username =SecurityUtils.getUsername();
            trainOfflineIssue.setCreateBy(username);
            trainOfflineIssueMapper.addFile(trainOfflineIssue);
        }
    }

    @Override
    public void delFile(String id) {
        trainOfflineIssueMapper.delFile(id);
    }

    /**
     * 公共保存逻辑：抽取两个方法的重复代码
     */
    private String saveTrainOfflineCommon(TrainOfflineIssue trainOfflineIssue) {
        trainOfflineIssue.setCreateTime(DateUtils.getNowDate());
        trainOfflineIssue.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        String code;
        if (trainOfflineIssue.getTrainId() == null || trainOfflineIssue.getTrainId().isEmpty()) {
            try {
                code = remoteFopSystemService.getCodeFromNotice("offline", SecurityConstants.INNER).getData();
            } catch (Exception e) {
                log.error("cuowu", e);
                throw new ServiceException("错误");
            }
            trainOfflineIssue.setTrainId(code);
        } else {
            code = trainOfflineIssue.getTrainId();
        }

        boolean mainSaved = super.saveOrUpdate(trainOfflineIssue);
        if (!mainSaved) {
            throw new ServiceException("主表保存失败，无法继续插入子表");
        }

        //插入附件
        List<TrainOfflineIssueInfo> trainOfflineIssueInfos = trainOfflineIssue.getTrainOfflineIssueInfos();
        if (trainOfflineIssueInfos != null && !trainOfflineIssueInfos.isEmpty()) {
            for (TrainOfflineIssueInfo trainOfflineIssueInfo : trainOfflineIssueInfos) {
                if (trainOfflineIssueInfo == null) {
                    continue;
                }
                trainOfflineIssueInfo.setOfflineId(trainOfflineIssue.getTrainId());
                String nickName = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
                trainOfflineIssueInfo.setCreateBy(nickName);
                trainOfflineIssueMapper.addFile(trainOfflineIssueInfo);
            }
        }

        List<String> oldIssueTimeIds = trainOfflineIssueMapper.selectIssueTimeIdsByRealtedId(trainOfflineIssue.getId());
        if (!oldIssueTimeIds.isEmpty()) {
            trainOfflineIssueMapper.deleteIssueUserByIssueTimeIds(oldIssueTimeIds);
            log.info("删除旧用户关联数据，共删除{}条（关联场次ID：{}）", oldIssueTimeIds.size(), oldIssueTimeIds);
        }
        trainOfflineIssueMapper.deleteIssueTimeByRealtedId(trainOfflineIssue.getId());
        log.info("删除旧场次数据，主表ID：{}", trainOfflineIssue.getId());

        // 处理场次 + 用户
        List<TrainOfflineIssueTime> trainSessionList = trainOfflineIssue.getTrainSessionList();
        if (trainSessionList != null && !trainSessionList.isEmpty()) {
            for (TrainOfflineIssueTime session : trainSessionList) {
                Snowflake snowflake = new Snowflake();
                session.setId(snowflake.nextIdStr());
                session.setTrainId(code);
                session.setSubject(trainOfflineIssue.getSubject());
                session.setRelatedId(trainOfflineIssue.getId());
                session.setCreateBy(SecurityUtils.getUsername());
                session.setCreateTime(DateUtils.getNowDate());
            }

            List<TrainOfflineIssueUser> userRelList = new ArrayList<>();
            for (TrainOfflineIssueTime session : trainSessionList) {
                collectParticipantRel(session, session.getRequiredUsers(), "1", userRelList);
                collectParticipantRel(session, session.getOptionalUsers(), "2", userRelList);

                int requiredCount = session.getRequiredUsers() == null ? 0 : session.getRequiredUsers().size();
                int optionalCount = session.getOptionalUsers() == null ? 0 : session.getOptionalUsers().size();
                int totalCount = requiredCount + optionalCount;
                session.setAttendNumber(totalCount);
            }

            trainOfflineIssueMapper.batchInsertIssueTime(trainSessionList);
            log.info("场次子表批量插入完成，共插入{}场培训", trainSessionList.size());

            if (!userRelList.isEmpty()) {
                trainOfflineIssueMapper.batchInsertIssueUser(userRelList);
                log.info("用户关联表批量插入完成，共插入{}条用户关联数据", userRelList.size());
            }
        }

        // 返回 trainId，给外面使用
        return code;
    }

    @Override
    public boolean insertTrainOfflineIssueNow(TrainOfflineIssue trainOfflineIssue) {
        // 只调用公共方法
        saveTrainOfflineCommon(trainOfflineIssue);
        return true;
    }

    @Override
    public boolean insertTrainOfflineIssueAndNotice(TrainOfflineIssue trainOfflineIssue) {
        // 调用公共方法，拿到 trainId
        trainOfflineIssue.setState("4");
        String code = saveTrainOfflineCommon(trainOfflineIssue);

        // 下面只处理通知逻辑：以场次(trainSessionList)为准生成通知数据（不再依赖notifyList）
        List<TrainOfflineIssueTime> sessions = trainOfflineIssue.getTrainSessionList();
        if (sessions == null || sessions.isEmpty()) {
            return true;
        }

        List<TrainNoticeTask> taskList = new ArrayList<>();
        String createBy = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
        Date now = new Date();

        for (TrainOfflineIssueTime session : sessions) {
            if (session == null) {
                continue;
            }
            // 目标用户 = 必修 + 选修（去重）
            List<String> userCodes = collectSessionUserCodes(session);
            if (userCodes.isEmpty()) {
                continue;
            }

            String title = buildNoticeTitle(trainOfflineIssue, session);
            String content = buildNoticeContent(trainOfflineIssue, session);
            String remindType = StringUtils.trimToEmpty(session.getRemindTime());
            String channels = StringUtils.trimToEmpty(session.getChannels());
            boolean needEmail = containsChannel(channels, "EMAIL");
            boolean needSystemMsg = StringUtils.isBlank(channels) || containsChannel(channels, "SYSTEM_MSG");

            // EMAIL：不区分时间，发布时立即发送，且要求先于系统通知
            if (needEmail) {
                OfflineTrainNoticeReq emailReq = new OfflineTrainNoticeReq();
                emailReq.setTitle(title);
                emailReq.setContent(content);
                emailReq.setUserCodes(userCodes);
                emailReq.setCreateBy(createBy);
                remoteFopSystemService.offlineTrainEmailBatch(emailReq, SecurityConstants.INNER);
            }

            // SEND：立即发送写SysNotice（notice_type=4）
            if ("SEND".equalsIgnoreCase(remindType)) {
                if (!needSystemMsg) {
                    // 仅邮件，不做系统通知/任务记录
                    continue;
                }
                // 先落任务表做记录（标记已发送，且remind_type=SEND，定时任务会自然剔除）
                TrainNoticeTask sentTask = new TrainNoticeTask();
                sentTask.setTrainId(code);
                sentTask.setTitle(title);
                sentTask.setContent(content);
                sentTask.setRemindType("SEND");
                sentTask.setPlanSendTime(now);
                sentTask.setNoticeType(channels);
                sentTask.setTargetUserIds(String.join(",", userCodes));
                sentTask.setSendStatus("1");
                sentTask.setSubmitTime(now);
                sentTask.setCreateBy(createBy);
                taskList.add(sentTask);

                OfflineTrainNoticeReq req = new OfflineTrainNoticeReq();
                req.setTitle(title);
                req.setContent(content);
                req.setUserCodes(userCodes);
                req.setCreateBy(createBy);
                req.setRemindType(remindType);
                remoteFopSystemService.offlineTrainNotifyBatch(req, SecurityConstants.INNER);
                continue;
            }

            // BEFORE_10_MIN：落任务表，到点由XXL-JOB写SysNotice
            if ("BEFORE_10_MIN".equalsIgnoreCase(remindType)) {
                if (!needSystemMsg) {
                    // 仅邮件，不做系统通知任务
                    continue;
                }
                Date plan = session.getPlanSendTime();
                if (plan == null) {
                    // 兜底：如果没传计划发送时间，则用场次开始时间
                    plan = session.getHappenTime();
                }
                if (plan == null) {
                    continue;
                }

                TrainNoticeTask task = new TrainNoticeTask();
                task.setTrainId(code);
                task.setTitle(title);
                task.setContent(content);
                task.setRemindType("BEFORE_10_MIN");
                task.setPlanSendTime(DateUtils.addMinutes(plan, -10));
                task.setNoticeType(channels);
                // job里按csv解析，这里统一存csv
                task.setTargetUserIds(String.join(",", userCodes));
                task.setSendStatus("0");
                task.setSubmitTime(now);
                task.setCreateBy(createBy);
                taskList.add(task);
                continue;
            }

            // 未知提醒类型：不处理（避免产生错误通知）
            log.warn("offline train notice ignore unknown remindTime={}, trainId={}, sessionId={}",
                    remindType, code, session.getId());
        }

        if (!taskList.isEmpty()) {
            trainOfflineIssueMapper.batchInsertNoticeTask(taskList);
        }

        return true;
    }

    private boolean containsChannel(String channels, String key) {
        if (StringUtils.isBlank(channels) || StringUtils.isBlank(key)) {
            return false;
        }
        // 支持 "SYSTEM_MSG,EMAIL" / "SYSTEM_MSG|EMAIL" / "SYSTEM_MSG" 等形式
        String upper = channels.toUpperCase();
        String k = key.toUpperCase();
        return Arrays.stream(upper.split("[,|;\\s]+"))
                .map(String::trim)
                .anyMatch(v -> v.equals(k));
    }

    private List<String> collectSessionUserCodes(TrainOfflineIssueTime session) {
        List<String> result = new ArrayList<>();
        if (session.getRequiredUsers() != null) {
            for (TrainParticipant p : session.getRequiredUsers()) {
                if (p != null && StringUtils.isNotBlank(p.getUserCode())) {
                    result.add(p.getUserCode().trim());
                }
            }
        }
        if (session.getOptionalUsers() != null) {
            for (TrainParticipant p : session.getOptionalUsers()) {
                if (p != null && StringUtils.isNotBlank(p.getUserCode())) {
                    result.add(p.getUserCode().trim());
                }
            }
        }
        return result.stream().filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
    }

    private String buildNoticeTitle(TrainOfflineIssue issue, TrainOfflineIssueTime session) {
        String subject = session.getSubject();
        if (StringUtils.isBlank(subject)) {
            subject = issue.getSubject();
        }
        if (StringUtils.isBlank(subject)) {
            subject = "线下培训";
        }
        return "【培训通知】" + subject;
    }

    private String buildNoticeContent(TrainOfflineIssue issue, TrainOfflineIssueTime session) {
        if (StringUtils.isNotBlank(session.getContent())) {
            return session.getContent();
        }
        String subject = session.getSubject();
        if (StringUtils.isBlank(subject)) {
            subject = issue.getSubject();
        }
        String place = session.getTrainPlace();
        if (StringUtils.isBlank(place)) {
            place = issue.getTrainPlace();
        }
        String happen = session.getHappenTime() == null ? "" : DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, session.getHappenTime());
        String end = session.getEndTime() == null ? "" : DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, session.getEndTime());
        return "【培训通知】您参与的培训即将开始\n" +
                "培训主题：" + StringUtils.trimToEmpty(subject) + "\n" +
                "培训时间：" + happen + " ~ " + end + "\n" +
                "培训地点：" + StringUtils.trimToEmpty(place) + "\n" +
                "请您准时参加！";
    }

    /**
     * 工具方法：收集场次-培训参与者关联数据（替换原collectUserRel）
     * @param session 场次信息（已生成雪花ID）
     * @param participantList 该场次的参与者列表（实参：必修/选修参与者列表）
     * @param courseLabel 课程类型（1-必修 2-选修）
     * @param userRelList 收集参与者关联数据的容器（最终批量插入）
     */
    private void collectParticipantRel(TrainOfflineIssueTime session,
                                       List<TrainParticipant> participantList,
                                       String courseLabel,
                                       List<TrainOfflineIssueUser> userRelList) {
        // 1. 空值校验：如果参与者列表为空，直接返回
        if (participantList == null || participantList.isEmpty()) {
            log.debug("场次ID={} 的{}参与者列表为空，无需处理"
            );
            return;
        }

        // 2. 遍历参与者列表，封装成关联表实体
        for (TrainParticipant participant : participantList) {
            if (participant == null || StringUtils.isBlank(participant.getNickName())) {
                log.warn("场次ID={} 存在无效参与者数据（姓名为空），跳过");
                continue;
            }
            FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(participant.getUserCode(), SecurityConstants.INNER).getData();
            TrainOfflineIssueUser userRel = new TrainOfflineIssueUser();
            userRel.setRelatedId(session.getId());
            userRel.setUserCode(participant.getUserCode());
            userRel.setNickName(participant.getNickName());
            userRel.setUserName(participant.getUserName());
            userRel.setCourseLabel(Integer.valueOf(courseLabel));
            userRel.setCreateBy(SecurityUtils.getUsername());
            userRel.setCreateTime(DateUtils.getNowDate());
            userRel.setMyCompany(sysUser.getMyCompany());
            userRel.setMyDept(sysUser.getMyDept());
            userRel.setMyTeam(sysUser.getMyTeam());
            userRel.setIsDeleted("0");

            userRelList.add(userRel);
        }
    }

    public void updateDataList() {
        List<TrainOfflineIssue> list = list();
        for (TrainOfflineIssue trainOfflineIssue : list) {
            String relatedId = trainOfflineIssue.getId();
            String state = trainOfflineIssue.getState();

            // ===================== 【状态4、5直接跳过】 =====================
            if ("4".equals(state) || "5".equals(state)) {
                continue;
            }

            // 1. 根据relatedId查询TrainOfflineIssueTime
            TrainOfflineIssueTime timeRecord = trainOfflineIssueTimeService.getTimeByRelatedId(relatedId);

            Date now = new Date();
            String trainStatus = null;

            // ===================== 2. 逻辑判断 =====================
            if (timeRecord == null) {
                // 无时间记录 → 使用 trainDate
                Date trainDate = trainOfflineIssue.getTrainDate();
                if (trainDate != null) {
                    if (now.before(trainDate)) {
                        trainStatus = "2";   // 待排期
                    } else {
                        trainStatus = "1";   // 已超期
                    }
                }
            } else {
                // 有时间记录 → 使用 happen_time
                Date happenTime = timeRecord.getHappenTime();
                if (happenTime != null) {
                    if (now.before(happenTime)) {
                        trainStatus = "0";   // 未开始
                    } else {
                        trainStatus = "3";   // 进行中
                    }
                }
            }

            // ===================== 3. 更新数据库 =====================
            if (StringUtils.isNotBlank(trainStatus)) {
                trainOfflineIssue.setState(trainStatus);
                updateById(trainOfflineIssue);
            }
        }
    }
}

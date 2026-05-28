package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.TrainOaRecord;
import cn.wilmar.train.domain.TrainUserinfo;
import cn.wilmar.train.mapper.TrainOaRecordMapper;
import cn.wilmar.train.service.ITrainOaRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datascope.annotation.FopDataScope;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 考勤结算Service业务层处理
 *
 * @author shijunyi
 * @date 2024-06-28
 */
@Service
public class TrainOaRecordServiceImpl extends ServiceImpl<TrainOaRecordMapper, TrainOaRecord> implements ITrainOaRecordService
{
    @Autowired
    private TrainOaRecordMapper trainOaRecordMapper;
    @Autowired
    private TrainUserinfoServiceImpl userinfoService;
    @Resource
    private RemoteFopSystemService remoteFopSystemService;

    @Value("${schema.fop.system}")
    private String fopSystemSchema;

    private static final Logger log = LoggerFactory.getLogger(TrainOaRecordServiceImpl.class);

    /**
     * 根据id查询
     *
     * @param id 考勤结算主键
     * @return 考勤结算
     */
    @Slave
    @Override
    public TrainOaRecord selectTrainOaRecordById(String id) {
        return trainOaRecordMapper.selectTrainOaRecordById(id);
    }

    /**
     * 查询列表
     *
     * @param trainOaRecord 考勤结算
     * @return 考勤结算
     */
    @Slave
    @Override
    @FopDataScope(deptAlias = "d", userAlias = "u",model="train")
    public List<TrainOaRecord> selectTrainOaRecordList(TrainOaRecord trainOaRecord) {
        return trainOaRecordMapper.selectTrainOaRecordList(trainOaRecord,fopSystemSchema);
    }

    /**
     * 新增
     *
     * @param trainOaRecord 考勤结算
     * @return 结果
     */
    @Override
    public boolean insertTrainOaRecord(TrainOaRecord trainOaRecord) {
        trainOaRecord.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainOaRecord);
    }

    /**
     * 修改
     *
     * @param trainOaRecord 考勤结算
     * @return 结果
     */
    @Override
    public boolean updateTrainOaRecord(TrainOaRecord trainOaRecord)
    {
        trainOaRecord.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainOaRecord);
    }

    /**
     * 批量删除
     *
     * @param ids 需要删除的考勤结算主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOaRecordByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     *
     * @param id 考勤结算主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainOaRecordById(Long id)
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
    public String importTrainOaRecord(List<TrainOaRecord> dataList, boolean updateSupport, String operName)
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
    public void getMonthData(String year,String month,String dateString) {
        Integer day = trainOaRecordMapper.getMonthWorkDay(year,month);
        List<TrainUserinfo> userinfos = trainOaRecordMapper.getUserList(fopSystemSchema);
        ArrayList<TrainOaRecord> trainOaRecords = new ArrayList<>();
        for (TrainUserinfo userinfo : userinfos) {
            TrainOaRecord trainOaRecord = new TrainOaRecord();
            trainOaRecord.setUserName(userinfo.getName());
            try {
                R<FopSysUser> wuxSysUser = remoteFopSystemService.findByNickName(userinfo.getName(), SecurityConstants.INNER);
                trainOaRecord.setUserId(wuxSysUser.getData().getUserId());
                trainOaRecord.setDeptId(wuxSysUser.getData().getDeptId());
                trainOaRecord.setDeptName(wuxSysUser.getData().getMyDept());
                trainOaRecord.setTeamName(wuxSysUser.getData().getMyTeam());
                trainOaRecord.setSystemName(wuxSysUser.getData().getUserName());
                trainOaRecord.setUserPost(wuxSysUser.getData().getMyPost());
            } catch (Exception e) {
                continue;
            }
            trainOaRecord.setAttendanceMonth(dateString);
            trainOaRecord.setWorkDays(day.toString());
            Map<String,String> leaveDay = trainOaRecordMapper.getMonthLeaveDay(userinfo.getSystemName(),year,month);
            DecimalFormat decimalFormat = new DecimalFormat("#.##");
            decimalFormat.setRoundingMode(RoundingMode.UP);
            if (!CollectionUtils.isEmpty(leaveDay)) {
                trainOaRecord.setRestDays(decimalFormat.format(leaveDay.get("leave_days_tuneoff")));
                trainOaRecord.setYearDays(decimalFormat.format(leaveDay.get("leave_days_annual_leave")));
                trainOaRecord.setOtherDays(decimalFormat.format(leaveDay.get("leave_days_welfare")));
                trainOaRecord.setSickDays(decimalFormat.format(leaveDay.get("leave_days_sick_leave")));
                trainOaRecord.setBusinessDays(decimalFormat.format(leaveDay.get("leave_days_personal_leave")));
                trainOaRecord.setExsitDays(decimalFormat.format(leaveDay.get("leave_days_absent")));
                Double attendanceDay = day - (
                        Double.parseDouble(decimalFormat.format(leaveDay.get("leave_days_tuneoff"))) +
                                Double.parseDouble(decimalFormat.format(leaveDay.get("leave_days_annual_leave"))) +
                                Double.parseDouble(decimalFormat.format(leaveDay.get("leave_days_welfare"))) +
                                Double.parseDouble(decimalFormat.format(leaveDay.get("leave_days_sick_leave"))) +
                                Double.parseDouble(decimalFormat.format(leaveDay.get("leave_days_personal_leave"))) +
                                Double.parseDouble(decimalFormat.format(leaveDay.get("leave_days_absent")))
                ) ;
                trainOaRecord.setAttendanceDay(attendanceDay.toString());
                Double setteleDays = day - Double.parseDouble(decimalFormat.format(leaveDay.get("leave_days_absent")))
                        - Double.parseDouble(decimalFormat.format(leaveDay.get("leave_days_personal_leave")));
                trainOaRecord.setSetteleDays(setteleDays.toString());
            }else {
                //赋值0
                trainOaRecord.setRestDays("0");
                trainOaRecord.setYearDays("0");
                trainOaRecord.setOtherDays("0");
                trainOaRecord.setSickDays("0");
                trainOaRecord.setBusinessDays("0");
                trainOaRecord.setExsitDays("0");
                trainOaRecord.setAttendanceDay("0");
                trainOaRecord.setSetteleDays("0");
            }
            List<Map<String,String>> overTimes = trainOaRecordMapper.getOvberTime(userinfo.getSystemName(),year,month);
            if (!CollectionUtils.isEmpty(overTimes)) {
                for (Map<String, String> overTime : overTimes) {
                    String type = overTime.get("overtime_type");
                    String format = decimalFormat.format(overTime.get("total_overtime_hours"));
                    if ("平时".equals(type)) {
                        trainOaRecord.setAverageTime(format);
                    }else {
                        trainOaRecord.setAverageTime("0");
                    }
                    if ("周末".equals(type)) {
                        trainOaRecord.setWeekendTime(format);
                    }else {
                        trainOaRecord.setWeekendTime("0");
                    }
                    if ("法定".equals(type)) {
                        trainOaRecord.setLawTime(format);
                    }else {
                        trainOaRecord.setLawTime("0");
                    }
                }
                Double totalTime =
                        Double.parseDouble(trainOaRecord.getAverageTime()) +
                                Double.parseDouble(trainOaRecord.getWeekendTime()) +
                                Double.parseDouble(trainOaRecord.getLawTime())
                        ;
                trainOaRecord.setTotalTime(totalTime.toString());
            }else {
                trainOaRecord.setAverageTime("0");
                trainOaRecord.setWeekendTime("0");
                trainOaRecord.setLawTime("0");
                trainOaRecord.setTotalTime("0");
            }

            Map<String,String> appData = trainOaRecordMapper.getappData(userinfo.getSystemName(),year,month,fopSystemSchema);
            if (!CollectionUtils.isEmpty(appData)) {
                Object rawValue = appData.get("total_application_hours_all");
                if (rawValue instanceof Number) {
                    Number numberValue = (Number) rawValue;
                    // 使用BigDecimal进行截断操作
                    BigDecimal bd = new BigDecimal(numberValue.doubleValue());
                    bd = bd.setScale(2, BigDecimal.ROUND_DOWN);
                    // 将处理后的BigDecimal值转换为字符串
                    String formattedValue = bd.toString();
                    trainOaRecord.setUnnormalTime(formattedValue);
                } else {
                    trainOaRecord.setUnnormalTime("0");
                }
            } else {
                trainOaRecord.setUnnormalTime("0");
            }

            trainOaRecords.add(trainOaRecord);
        }
        for (TrainOaRecord trainOaRecord : trainOaRecords) {
            String systemName = trainOaRecord.getSystemName();
            String attendanceMonth = trainOaRecord.getAttendanceMonth();
            List<TrainOaRecord> list = lambdaQuery().eq(TrainOaRecord::getSystemName, systemName).eq(TrainOaRecord::getAttendanceMonth, attendanceMonth).list();
            if (list.size()>0) {
                TrainOaRecord trainOaRecord1 = list.get(0);
                trainOaRecord.setId(trainOaRecord1.getId());
                trainOaRecordMapper.updateTrainOaRecordbyId(trainOaRecord);
            }else {
                trainOaRecordMapper.insert(trainOaRecord);
            }
        }
    }

    @Override
    public R getinterfile(String dateString) {
        List<TrainOaRecord> trainOaRecords = trainOaRecordMapper.getRecord(dateString);
        for (TrainOaRecord trainOaRecord : trainOaRecords) {
            String rights = trainOaRecord.getIsRight();
            if ("0".equals(rights)) {
                return R.fail("存在没确认的人员");
            }
        }
        for (TrainOaRecord trainOaRecord : trainOaRecords) {
            trainOaRecord.setIsReportState(1);
            updateById(trainOaRecord);
        }
        return R.ok("归档成功，5s后刷新");
    }


    @Override
    public R getunfile(String dateString) {
        List<TrainOaRecord> trainOaRecords = trainOaRecordMapper.getRecord(dateString);
        boolean foundOne = false;
        for (TrainOaRecord trainOaRecord : trainOaRecords) {
            Integer rights = trainOaRecord.getIsReportState();
            if (rights != null && rights == 1) {
                foundOne = true;
            }
        }
        if (!foundOne) {
            return R.fail("没有需要解档的数据");
        }
        for (TrainOaRecord trainOaRecord : trainOaRecords) {
            trainOaRecord.setIsReportState(0);
            updateById(trainOaRecord);
        }
        return R.ok("解档成功，5s后刷新");
    }

    @Override
    public String getColum(String data) {
        return trainOaRecordMapper.getColum(data);
    }
}

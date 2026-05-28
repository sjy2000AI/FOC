package cn.wilmar.work.service.impl;

import cn.hutool.core.util.NumberUtil;
import cn.wilmar.work.domain.EpmpendingDispatch;
import cn.wilmar.work.domain.WorkCalendar;
import cn.wilmar.work.mapper.EpmpendingDispatchMapper;
import cn.wilmar.work.mapper.WorkCalendarMapper;
import cn.wilmar.work.service.IEpmpendingDispatchService;
import cn.wilmar.work.service.IWorkCalendarService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class IWorkCalendarServiceImpl extends ServiceImpl<WorkCalendarMapper, WorkCalendar> implements IWorkCalendarService {

    @Slave
    @Override
    public int getHolidayRange(Date startDate, Date endDate) {
        LambdaQueryWrapper<WorkCalendar> workCalendarLambdaQueryWrapper = new LambdaQueryWrapper<>();
        workCalendarLambdaQueryWrapper.ge(startDate!=null, WorkCalendar::getDate, startDate)
                .le(endDate!=null, WorkCalendar::getDate, endDate)
                .eq(WorkCalendar::getIsWeekday, 0);
        return super.list(workCalendarLambdaQueryWrapper).size();
    }

    @Override
    public BigDecimal getDateSubHoliday(Date startDate, Date endDate, int precision) {
        // 节假日天数
        int holidayNum = this.getHolidayRange(startDate, endDate);
        // 相隔天数
        long betweenDay = 0l;
        if (endDate.compareTo(startDate) > 0){
            betweenDay = endDate.getTime() - startDate.getTime();
        }
        // 未扣除节假日后的待办天数
        double roundNum = NumberUtil.div((double) betweenDay, 86400000.0);
        // 扣除节假日后的待办天数
        return NumberUtil.round(NumberUtil.sub(new BigDecimal(roundNum), holidayNum), precision);
    }
}

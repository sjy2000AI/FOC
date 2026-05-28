package cn.wilmar.work.service;

import cn.wilmar.work.domain.WorkCalendar;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public interface IWorkCalendarService extends IService<WorkCalendar> {

    /**
     * 根据时间范围查询节假日
     */
    public int getHolidayRange(Date startDate, Date endDate);

    /**
     * 计算扣除节假日后的时间差
     * @return
     */
    public BigDecimal getDateSubHoliday(Date startDate, Date endDate, int precision);
}

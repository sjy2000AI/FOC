package com.ruoyi.common.core.utils.date;

import com.ruoyi.common.core.exception.UtilException;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class DateUtil {
    /**
     * 计算两个日期相距的天数
     * 用时间戳来计算相隔的时间(毫秒)
     * @author KongJie
     */
    public static long getDateSpanDay(Date endDate, Date startDate) {
        Long startTime=startDate.getTime();
        Long endTime=endDate.getTime();
        Long num = endTime-startTime;//时间戳相差的毫秒数
        long span = num / 24 / 60 / 60 / 1000;
        return span;
    }

    /**
     * 计算目标天气距今相隔的天数
     * 用时间戳来计算相隔的时间(毫秒)
     * @author KongJie
     */
    public static long getDateSpanDayNow(Date endDate) {
        Date startDate = new Date();
//        Long startTime=startDate.getTime();
//        Long endTime=endDate.getTime();
//        Long num = endTime-startTime;//时间戳相差的毫秒数
//        long span = num / 24 / 60 / 60 / 1000;
        LocalDate startDateNum = getDateNum(startDate);
        LocalDate endDateNnm = getDateNum(endDate);
        return endDateNnm.toEpochDay() - startDateNum.toEpochDay() + 1L;
    }

    public static LocalDate getDateNum(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

    }

    public static void main(String[] args) {
        Date now = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        Date date;
        try {
            date = sdf.parse("2023-11-10 12:00:00");
        } catch (ParseException e) {
            throw new UtilException(e);
        }
    }
}

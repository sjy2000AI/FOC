package cn.wilmar.acrc.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleTime;
import org.apache.commons.lang3.StringUtils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 通知对账流程的util类
 * @date 2025/3/23 15:35
 */
public class NotifyAcctUtil {

    public static Date getBillDate(List<AcrcFormRuleTime> billDateList) {

        List<String> dayList = new ArrayList<>();
        List<String> weekList = new ArrayList<>();
        billDateList.forEach(bean -> {
            String weeks = bean.getWeeks();
            String evenWeeks = bean.getEvenWeeks();
            String days = bean.getDays();
            //周几处理
            if (StringUtils.isNotEmpty(weeks)) {
                CollUtil.addAll(weekList, Arrays.asList(weeks.split(",")));
            }
            //双周处理
            if (StringUtils.isNotEmpty(evenWeeks) && AcrcRuleUtil.isEvenWeek()) {
                CollUtil.addAll(weekList, Arrays.asList(evenWeeks.split(",")));
            }
            //天处理
            if (StringUtils.isNotEmpty(days)) {
                CollUtil.addAll(dayList, Arrays.asList(days.split(",")));
            }
        });
        // 格式化日期输出
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        //将周几转换为具体日期
        if (CollUtil.isNotEmpty(weekList)) {
            String minWeek = weekList.stream().distinct().min(Comparator.comparingInt(Integer::parseInt)).get();
            //将minWeek转换成DayOfWeek对象
            LocalDate dateOfWeek = getDateOfWeekByThisWeek(minWeek);
            if (dateOfWeek != null) {
                String formattedDate = dateOfWeek.format(formatter);
                return DateUtil.parseDate(formattedDate);
            }
        }
        //获取dayList中最小的天数作为账单日期
        if (!dayList.isEmpty()) {
            String minDay = dayList.stream().distinct().min(Comparator.comparingInt(Integer::parseInt)).get();
            // 获取当前日期
            LocalDate currentDate = LocalDate.now();
            // 将当前日期的天数设置为最小天数;
            // 如果最小天数大于当前月份的最大天数（例如2月在非闰年只有28天），withDayOfMonth 方法会自动调整到该月的最后一天。
            LocalDate resultDate = currentDate.withDayOfMonth(Integer.parseInt(minDay));
            String formattedDate = resultDate.format(formatter);
            return DateUtil.parseDate(formattedDate);
        }
        return null;

    }

    private static LocalDate getDateOfWeekByThisWeek(String minWeek) {
        LocalDate dateOfWeek;
        switch (minWeek) {
            case "1" -> dateOfWeek = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case "2" -> dateOfWeek = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.TUESDAY));
            case "3" -> dateOfWeek = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.WEDNESDAY));
            case "4" -> dateOfWeek = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.THURSDAY));
            case "5" -> dateOfWeek = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.FRIDAY));
            case "6" -> dateOfWeek = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY));
            case "7" -> dateOfWeek = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
            default -> dateOfWeek = null;
        }
        return dateOfWeek;
    }

}

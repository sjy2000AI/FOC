package cn.wilmar.train.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class TimeUtil {
    public static String getStartTimeForPreviousDay() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -1); // 设置为前一天
        calendar.set(Calendar.HOUR_OF_DAY, 0); // 设置为0点
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(calendar.getTime());
    }

    /**
     * 结束时间
     * @return
     */
    public static String getEndTimeForPreviousDay() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -1); // 设置为前一天
        calendar.set(Calendar.HOUR_OF_DAY, 23); // 设置为23点
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(calendar.getTime());
    }
}

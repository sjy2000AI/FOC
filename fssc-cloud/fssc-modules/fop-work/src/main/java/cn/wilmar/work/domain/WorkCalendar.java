package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 节假日记录表
 */
@Data
@TableName("calendar")
public class WorkCalendar {
    // 日期
    private Date date;

    // 是否工作日 1是 0否
    private Integer isWeekday;
}

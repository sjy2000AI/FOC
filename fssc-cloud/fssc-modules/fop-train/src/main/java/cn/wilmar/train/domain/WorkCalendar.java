package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("calendar")
public class WorkCalendar {
    // 日期
    private Date date;

    // 是否工作日 1是 0否
    private Integer isWeekday;
}

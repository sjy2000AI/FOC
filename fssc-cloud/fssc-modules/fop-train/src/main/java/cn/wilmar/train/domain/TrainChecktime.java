package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.sql.Time;
import java.util.Date;

/**
 * checktime对象 train_checktime
 *
 * @author shijunyi
 * @date 2024-05-12
 */
@Data
@TableName("train_checktime")
public class TrainChecktime extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    private Long id;

    private String no;

    private String name;

    private String deviceName;

    private String deviceSN;

    private String card;

    private String direction;

    private Date dateTime;

    @TableField(exist = false)
    private String beginDatetime;

    @TableField(exist = false)
    private String endDatetime;

    @TableField(exist = false)
    private String dateTimeSort;


    private Date date;

    private Time time;

    @TableField(exist = false)
    private String startDateTime;
    @TableField(exist = false)
    private String endDateTime;
    @TableField(exist = false)
    private String startTime;
    @TableField(exist = false)
    private String endTime;

}

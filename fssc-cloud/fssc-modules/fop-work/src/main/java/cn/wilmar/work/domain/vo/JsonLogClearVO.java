package cn.wilmar.work.domain.vo;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author kongjie
 * @version 1.0
 * @description:
 * @date 2024/6/25 10:23
 */
@Data
public class JsonLogClearVO {
    // 清理模式 0:id范围；1:时间范围；
    private Integer clearMode;

    private String startId;

    private String endId;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;
}

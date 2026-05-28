package cn.wilmar.train.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 培训场次 导出专用VO
 * 不影响原有业务，仅用于导出Excel
 */
@Data
public class TrainOfflineExportVO {

    @Excel(name = "通知培训开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date happenTime;

    @Excel(name = "通知培训结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    @Excel(name = "实际培训时间", width = 20, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date trueTime;

    @Excel(name = "培训通知单号")
    private String trainId;

    @Excel(name = "培训主题")
    private String subject;

    @Excel(name = "子标题")
    private String trainRemark;

    @Excel(name = "培训讲师")
    private String lecturer;

    @Excel(name = "受训部门")
    private String attendDept;

    @Excel(name = "计划人数")
    private Integer attendNumber;

    @Excel(name = "签到率")
    private BigDecimal attendPercent;

    @Excel(name = "平均分")
    private BigDecimal averScore;

    @Excel(name = "状态", readConverterExp = "0=未开始,1=进行中,2=已完成")
    private String state;
}

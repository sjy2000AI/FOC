package cn.wilmar.flowable.domain.itportal;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 待办中获取流程实例接口入参
 * @date 2026/1/30 13:17
 */
@Data
public class FlowInstanceVo {
    /**
     * 平台类别 KMIS/KWF/EPM2/CCP3
     */
    private String platform;
    /**
     * 每页大小
     */
    private int pageSize;
    /**
     * 当前页码 0为第一页
     */
    private int pageNo;
    /**
     * 审批人
     */
    private String approver;
    /**
     * 开始更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginUpdateTime;
    /**
     * 流程定义ID列表
     */
    private List<String> flowDefIdList;

}

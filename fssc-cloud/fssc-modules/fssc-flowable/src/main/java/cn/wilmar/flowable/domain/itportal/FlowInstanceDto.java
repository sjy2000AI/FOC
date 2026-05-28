package cn.wilmar.flowable.domain.itportal;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 查询的流程实例返回结果
 * @date 2026/1/30 13:57
 */
@Data
@Builder
public class FlowInstanceDto {
    private String flowInstanceId;
    private String flowDefId;
    private String title;
    private String applyUser;
    private String pcUrl;
    private String mobileUrl;
    private String billId;
    private String billNo;
    private String flowStatus;
    private int priority;
    private String summary;
    private Date createTime;
    private Date updateTime;

}

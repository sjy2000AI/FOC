package com.ruoyi.system.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 分组后的报表权限DTO
 */
@Data
public class GroupedRptAuthDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private Long id;                // 保留组内第一条记录的ID
    private String userName;        // 域账号
    private String userFullName;    // 用户完整姓名
    private String reportId;        // 报表ID
    private List<String> bukrsList; // 合并后的公司代码列表
    private String createBy;        // 创建人
    private Date createTime;        // 创建时间
    private String updateBy;        // 更新人
    private Date updateTime;        // 更新时间
}
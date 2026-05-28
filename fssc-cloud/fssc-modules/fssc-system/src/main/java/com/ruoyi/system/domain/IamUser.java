package com.ruoyi.system.domain;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhoum
 * @version 1.0
 * @description: IAM用户信息
 * @date 2024年8月2日 15:31
 */
@Data
@NoArgsConstructor
@ToString
public class IamUser {
    //同步数据类型，4为全量，其他为增量
    private Integer syncType;
    //变更数据对应的变更事件时间戳
    private Long eventTimestamp;
    //变更数据的创建时间
    private Long createTime;
    //应用id
    private String appId;
    //账号唯一标识（ad账号）
    private String principalId;
    //用户状态码，0为正常，1为禁用
    private String status;
    //用户字段信息
    private IamUserAttribute attributes;
    //所属主职部门id
    private List<String> deptNums;
    private List<String> appRoles;

}

package com.ruoyi.system.domain;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: LDAP用户信息
 * @date 2023/9/20 10:08
 */
@Data
@NoArgsConstructor
@ToString
public class LdapUser {
    /**
     * 常规属性
     */
    /** 显示名 */
    private String displayName;
    /** 电话号码 */
    private String telephoneNumber;
    /** 电子邮件 */
    private String mail;
    /** LdAP账号 */
    private String sAMAccountName;
    /** HR员工号 */
    private String employeeID;
    /** 账号控制 */
    private String userAccountControl;
    /** 是否可用 */
    private boolean enabled;
    /** 变更日期 */
    private String whenChanged;
    /** 创建日期 */
    private String whenCreated;


    /**
     * 电话属性
     */
    /** 移动电话 */
    private String mobile;

    /** 新增or修改 */
    private String operation;


}

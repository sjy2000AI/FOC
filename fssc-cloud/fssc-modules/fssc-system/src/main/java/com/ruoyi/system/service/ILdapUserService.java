package com.ruoyi.system.service;

import com.ruoyi.system.domain.LdapUser;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: LDAP serice
 * @date 2023/9/20 12:50
 */
public interface ILdapUserService {
    /**
     * 获取LDAP用户

     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return: java.util.List<com.ruoyi.system.domain.LdapUser>
     * @author: zhanliangliang
     * @time: 2023/9/22 16:22
     */
    List<LdapUser> getLdapUser(String startDate, String endDate);
}

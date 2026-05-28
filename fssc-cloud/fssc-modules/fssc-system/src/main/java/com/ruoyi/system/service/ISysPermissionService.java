package com.ruoyi.system.service;

import java.util.Set;

import com.ruoyi.system.api.domain.SysUser;

/**
 * 权限信息 服务层
 * 
 * @author ruoyi
 */
public interface ISysPermissionService
{
    /**
     * 获取角色数据权限
     * 
     * @param userId 用户Id
     * @return 角色权限信息
     */
    public Set<String> getRolePermission(SysUser user);

    /**
     * 获取菜单数据权限
     * 
     * @param userId 用户Id
     * @return 菜单权限信息
     */
    public Set<String> getMenuPermission(SysUser user);

    /**
     * @MethodName: getMobileMenuPermission
     * @Description: 获取用户移动端菜单数据权限
     * @Author: yangmingrui
     * @Date: 2025/1/20 21:40
     * @param: user
     * @return: java.util.Set<java.lang.String>
     */
    Set<String> getMobileMenuPermission(SysUser user);
}

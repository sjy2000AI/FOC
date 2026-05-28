package cn.wilmar.system.service;

import com.ruoyi.system.api.domain.fop.FopSysUser;

import java.util.Set;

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
     * @return 角色权限信息
     */
    public Set<String> getRolePermission(FopSysUser user);

    /**
     * 获取菜单数据权限
     * 
     * @return 菜单权限信息
     */
    public Set<String> getMenuPermission(FopSysUser user);
}

package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.SysRole;
import com.ruoyi.system.domain.SysRoleMenuMobile;
import com.ruoyi.system.domain.dto.SysRoleMenuExcelDto;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【sys_role_menu_mobile(角色和移动端菜单关联表)】的数据库操作Mapper
 * @createDate 2025-01-12 20:58:36
 * @Entity com.ruoyi.system.domain.SysRoleMenuMobile
 */
public interface SysRoleMenuMobileMapper extends BaseMapper<SysRoleMenuMobile> {

    /**
     * 查询菜单使用数量
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    int checkMenuMobileExistRole(Long menuId);

    /**
     * 通过角色ID删除角色和菜单关联
     *
     * @param roleId 角色ID
     * @return 结果
     */
    int deleteRoleMenuMobileByRoleId(Long roleId);

    /**
     * 批量删除角色菜单关联信息
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteRoleMenuMobile(Long[] ids);

    /**
     * 批量新增角色菜单信息
     *
     * @param roleMenuMobileList 角色菜单列表
     * @return 结果
     */
    int batchRoleMenuMobile(List<SysRoleMenuMobile> roleMenuMobileList);

    /**
     * 查询角色移动端菜单列表
     *
     * @param role 角色信息
     * @return 角色移动端菜单列表
     */
    List<SysRoleMenuExcelDto> selectMobileRoleMenu(SysRole role);
}





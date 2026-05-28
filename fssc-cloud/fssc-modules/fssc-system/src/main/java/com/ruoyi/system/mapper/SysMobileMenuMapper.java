package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.SysMobileMenu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【sys_mobile_menu(移动端菜单权限表)】的数据库操作Mapper
* @createDate 2025-01-12 20:35:11
* @Entity com.ruoyi.system.domain.SysMobileMenu
*/
public interface SysMobileMenuMapper extends BaseMapper<SysMobileMenu> {

    /**
     * 查询系统菜单列表
     * @param menu 菜单信息
     * @return 菜单列表
     */
    List<SysMobileMenu> selectMobileMenuList(SysMobileMenu menu);

    /**
     * 根据用户所有权限
     * @return 权限列表
     */
    List<String> selectMobileMenuPerms();

    /**
     * 根据用户查询系统菜单列表
     * @param menu 菜单信息
     * @return 菜单列表
     */
    List<SysMobileMenu> selectMobileMenuListByUserId(SysMobileMenu menu);

    /**
     * 根据角色ID查询权限
     * @param roleId 角色ID
     * @return 权限列表
     */
    List<String> selectMobileMenuPermsByRoleId(Long roleId);

    /**
     * 根据用户ID查询权限
     * @param userId 用户ID
     * @return 权限列表
     */
    List<String> selectMobileMenuPermsByUserId(Long userId);

    /**
     * 根据用户ID查询菜单
     * @return 菜单列表
     */
    List<SysMobileMenu> selectMobileMenuTreeAll();

    /**
     * 根据用户ID查询菜单
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<SysMobileMenu> selectMobileMenuTreeByUserId(Long userId);

    /**
     * 根据角色ID查询菜单树信息
     * @param roleId 角色ID
     * @param menuCheckStrictly 菜单树选择项是否关联显示
     * @return 选中菜单列表
     */
    List<Long> selectMobileMenuListByRoleId(@Param("roleId") Long roleId, @Param("menuCheckStrictly") boolean menuCheckStrictly);

    /**
     * 根据菜单ID查询信息
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    SysMobileMenu selectMobileMenuById(Long menuId);

    /**
     * 是否存在菜单子节点
     * @param menuId 菜单ID
     * @return 结果
     */
    int hasChildByMobileMenuId(Long menuId);

    /**
     * 新增菜单信息
     * @param menu 菜单信息
     * @return 结果
     */
    int insertMobileMenu(SysMobileMenu menu);

    /**
     * 修改菜单信息
     * @param menu 菜单信息
     * @return 结果
     */
    int updateMobileMenu(SysMobileMenu menu);

    /**
     * 删除菜单管理信息
     * @param menuId 菜单ID
     * @return 结果
     */
    int deleteMobileMenuById(Long menuId);

    /**
     * 校验菜单名称是否唯一
     * @param menuName 菜单名称
     * @param parentId 父菜单ID
     * @return 结果
     */
    SysMobileMenu checkMobileMenuNameUnique(@Param("menuName") String menuName, @Param("parentId") Long parentId);

}





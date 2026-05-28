package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datascope.annotation.DataScope;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.domain.SysRole;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.domain.SysRoleDept;
import com.ruoyi.system.domain.SysRoleMenu;
import com.ruoyi.system.domain.SysRoleMenuMobile;
import com.ruoyi.system.domain.SysUserRole;
import com.ruoyi.system.domain.dto.SysRoleMenuExcelDto;
import com.ruoyi.system.domain.dto.SysRoleUserExcelDto;
import com.ruoyi.system.mapper.*;
import com.ruoyi.system.service.ISysRoleService;
import com.ruoyi.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 角色 业务层处理
 *
 * @author ruoyi
 */
@Service
public class SysRoleServiceImpl implements ISysRoleService {
    private final SysRoleMapper roleMapper;

    private final SysRoleMenuMapper roleMenuMapper;

    private final SysUserRoleMapper userRoleMapper;

    private final SysRoleDeptMapper roleDeptMapper;

    private final SysRoleMenuMobileMapper roleMenuMobileMapper;

    private final ISysUserService userService;

    @Autowired
    public SysRoleServiceImpl(SysRoleDeptMapper roleDeptMapper,
                              SysRoleMapper roleMapper,
                              SysRoleMenuMapper roleMenuMapper,
                              SysUserRoleMapper userRoleMapper,
                              SysRoleMenuMobileMapper roleMenuMobileMapper, ISysUserService userService) {
        this.roleDeptMapper = roleDeptMapper;
        this.roleMapper = roleMapper;
        this.roleMenuMapper = roleMenuMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleMenuMobileMapper = roleMenuMobileMapper;
        this.userService = userService;
    }

    /**
     * 根据条件分页查询角色数据
     *
     * @param role 角色信息
     * @return 角色数据集合信息
     */
    @Slave
    @Override
    @DataScope(deptAlias = "d")
    public List<SysRole> selectRoleList(SysRole role) {
        return roleMapper.selectRoleList(role);
    }

    /**
     * 根据用户ID查询角色
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    @Override
    public List<SysRole> selectRolesByUserId(Long userId) {
        List<SysRole> userRoles = roleMapper.selectRolePermissionByUserId(userId);
        List<SysRole> roles = selectRoleAll();
        for (SysRole role : roles) {
            for (SysRole userRole : userRoles) {
                if (role.getRoleId().longValue() == userRole.getRoleId().longValue()) {
                    role.setFlag(true);
                    break;
                }
            }
        }
        return roles;
    }

    /**
     * 根据用户ID查询权限
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    @Override
    public Set<String> selectRolePermissionByUserId(Long userId) {
        List<SysRole> perms = roleMapper.selectRolePermissionByUserId(userId);
        Set<String> permsSet = new HashSet<>();
        for (SysRole perm : perms) {
            if (StringUtils.isNotNull(perm)) {
                permsSet.addAll(Arrays.asList(perm.getRoleKey().trim().split(",")));
            }
        }
        return permsSet;
    }

    /**
     * 查询所有角色
     *
     * @return 角色列表
     */
    @Override
    public List<SysRole> selectRoleAll() {
        return SpringUtils.getAopProxy(this).selectRoleList(new SysRole());
    }

    /**
     * 根据用户ID获取角色选择框列表
     *
     * @param userId 用户ID
     * @return 选中角色ID列表
     */
    @Override
    public List<Long> selectRoleListByUserId(Long userId) {
        return roleMapper.selectRoleListByUserId(userId);
    }

    /**
     * 通过角色ID查询角色
     *
     * @param roleId 角色ID
     * @return 角色对象信息
     */
    @Override
    public SysRole selectRoleById(Long roleId) {
        return roleMapper.selectRoleById(roleId);
    }

    /**
     * 校验角色名称是否唯一
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    public boolean checkRoleNameUnique(SysRole role) {
        Long roleId = StringUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        SysRole info = roleMapper.checkRoleNameUnique(role.getRoleName());
        if (StringUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验角色权限是否唯一
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    public boolean checkRoleKeyUnique(SysRole role) {
        Long roleId = StringUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        SysRole info = roleMapper.checkRoleKeyUnique(role.getRoleKey());
        if (StringUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验角色是否允许操作
     *
     * @param role 角色信息
     */
    @Override
    public void checkRoleAllowed(SysRole role) {
        if (StringUtils.isNotNull(role.getRoleId()) && role.isAdmin()) {
            throw new ServiceException("不允许操作超级管理员角色");
        }
    }

    /**
     * 校验角色是否有数据权限
     *
     * @param roleId 角色id
     */
    @Override
    public void checkRoleDataScope(Long roleId) {
        //是否有超级管理员角色
        int count = userRoleMapper.countAdminRoleByUserId(SecurityUtils.getUserId());
        if (count == 0) {
            SysRole role = new SysRole();
            role.setRoleId(roleId);
            List<SysRole> roles = SpringUtils.getAopProxy(this).selectRoleList(role);
            if (StringUtils.isEmpty(roles)) {
                throw new ServiceException("没有权限访问角色数据！");
            }
        }
    }

    /**
     * 通过角色ID查询角色使用数量
     *
     * @param roleId 角色ID
     * @return 结果
     */
    @Slave
    @Override
    public int countUserRoleByRoleId(Long roleId) {
        return userRoleMapper.countUserRoleByRoleId(roleId);
    }

    @Slave
    @Override
    public int countAdminRoleByUserId(Long userId) {
        return userRoleMapper.countAdminRoleByUserId(userId);
    }

    /**
     * 新增保存角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertRole(SysRole role) {
        // 新增角色信息
        roleMapper.insertRole(role);
        return insertRoleMenu(role);
    }

    /**
     * 修改保存角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateRole(SysRole role) {
        // 修改角色信息
        roleMapper.updateRole(role);
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenuByRoleId(role.getRoleId());
        return insertRoleMenu(role);
    }

    /**
     * 修改角色状态
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    public int updateRoleStatus(SysRole role) {
        return roleMapper.updateRole(role);
    }

    /**
     * 修改数据权限信息
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int authDataScope(SysRole role) {
        // 修改角色信息
        roleMapper.updateRole(role);
        // 删除角色与部门关联
        roleDeptMapper.deleteRoleDeptByRoleId(role.getRoleId());
        // 新增角色和部门信息（数据权限）
        return insertRoleDept(role);
    }

    /**
     * 新增角色菜单信息
     *
     * @param role 角色对象
     */
    public int insertRoleMenu(SysRole role) {
        int rows = 1;
        // 新增用户与角色管理
        List<SysRoleMenu> list = new ArrayList<>();
        for (Long menuId : role.getMenuIds()) {
            SysRoleMenu rm = new SysRoleMenu();
            rm.setRoleId(role.getRoleId());
            rm.setMenuId(menuId);
            list.add(rm);
        }
        if (list.size() > 0) {
            rows = roleMenuMapper.batchRoleMenu(list);
        }
        return rows;
    }

    /**
     * 新增角色部门信息(数据权限)
     *
     * @param role 角色对象
     */
    public int insertRoleDept(SysRole role) {
        int rows = 1;
        // 新增角色与部门（数据权限）管理
        List<SysRoleDept> list = new ArrayList<>();
        for (String deptId : role.getDeptIds()) {
            SysRoleDept rd = new SysRoleDept();
            rd.setRoleId(role.getRoleId());
            rd.setDeptId(deptId);
            list.add(rd);
        }
        if (CollUtil.isNotEmpty(list)) {
            rows = roleDeptMapper.batchRoleDept(list);
        }
        return rows;
    }

    /**
     * 通过角色ID删除角色
     *
     * @param roleId 角色ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteRoleById(Long roleId) {
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenuByRoleId(roleId);
        // 删除角色与部门关联
        roleDeptMapper.deleteRoleDeptByRoleId(roleId);
        return roleMapper.deleteRoleById(roleId);
    }

    /**
     * 批量删除角色信息
     *
     * @param roleIds 需要删除的角色ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteRoleByIds(Long[] roleIds) {
        for (Long roleId : roleIds) {
            checkRoleAllowed(new SysRole(roleId));
            checkRoleDataScope(roleId);
            SysRole role = selectRoleById(roleId);
            if (countUserRoleByRoleId(roleId) > 0) {
                throw new ServiceException(String.format("%1$s已分配,不能删除", role.getRoleName()));
            }
        }
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenu(roleIds);
        // 删除角色与菜单关联（移动端）
        roleMenuMobileMapper.deleteRoleMenuMobile(roleIds);
        // 删除角色与部门关联
        roleDeptMapper.deleteRoleDept(roleIds);
        return roleMapper.deleteRoleByIds(roleIds);
    }

    /**
     * 取消授权用户角色
     *
     * @param userRole 用户和角色关联信息
     * @return 结果
     */
    @Override
    public int deleteAuthUser(SysUserRole userRole) {
        return userRoleMapper.deleteUserRoleInfo(userRole);
    }

    /**
     * 批量取消授权用户角色
     *
     * @param roleId  角色ID
     * @param userIds 需要取消授权的用户数据ID
     * @return 结果
     */
    @Override
    public int deleteAuthUsers(Long roleId, Long[] userIds) {
        return userRoleMapper.deleteUserRoleInfos(roleId, userIds);
    }

    /**
     * 批量选择授权用户角色
     *
     * @param roleId  角色ID
     * @param userIds 需要授权的用户数据ID
     * @return 结果
     */
    @Override
    public int insertAuthUsers(Long roleId, Long[] userIds) {
        // 新增用户与角色管理
        List<SysUserRole> list = new ArrayList<>();
        for (Long userId : userIds) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            list.add(ur);
        }
        return userRoleMapper.batchUserRole(list);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean importAuthUsers(List<SysUserRole> userRoles) {
        //根据roleId删除除关联用户
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).distinct().toList();
        userRoleMapper.deleteRoleUserByRoleIds(roleIds);
        // 批量插入用户与角色（分批处理）
        int batchSize = 500;
        int totalSize = userRoles.size();

        for (int i = 0; i < totalSize; i += batchSize) {
            List<SysUserRole> subList = userRoles.subList(i, Math.min(i + batchSize, totalSize));
            userRoleMapper.batchUserRole(subList);
        }
        return true;
    }

    @Override
    public int updateRoleForMobile(SysRole role) {
        // 修改角色信息
        roleMapper.updateRole(role);
        // 删除角色与菜单关联
        roleMenuMobileMapper.deleteRoleMenuMobileByRoleId(role.getRoleId());
        return insertRoleMenuMobile(role);
    }

    /**
     * 新增角色菜单信息
     *
     * @param role 角色对象
     */
    public int insertRoleMenuMobile(SysRole role) {
        int rows = 1;
        // 新增用户与角色管理
        List<SysRoleMenuMobile> list = new ArrayList<>();
        for (Long menuId : role.getMenuIds()) {
            SysRoleMenuMobile rm = new SysRoleMenuMobile();
            rm.setRoleId(role.getRoleId());
            rm.setMenuId(menuId);
            list.add(rm);
        }
        if (CollUtil.isNotEmpty(list)) {
            rows = roleMenuMobileMapper.batchRoleMenuMobile(list);
        }
        return rows;
    }

    @Slave
    @Override
    public List<SysRoleMenuExcelDto> selectPcRoleMenu(SysRole role) {
        return roleMenuMapper.selectPcRoleMenu(role);
    }

    @Slave
    @Override
    public List<SysRoleMenuExcelDto> selectMobileRoleMenu(SysRole role) {
        return roleMenuMobileMapper.selectMobileRoleMenu(role);
    }

    @Slave
    @Override
    public List<SysRoleUserExcelDto> selectRoleUser(SysRole role) {
        return userRoleMapper.selectRoleUser(role);
    }

    @Slave
    @Override
    public List<SysRole> selectRoleByIds(List<Long> roleIds) {
        return userRoleMapper.selectRoleByIds(roleIds);
    }

    @Override
    public String checkRoleUserImportData(List<SysRoleUserExcelDto> list) {
        //判断list中roleId和UserId是否为空，如果为空则分别提示所在行的错误信息
        List<String> errorMessages = new ArrayList<>();
        // 校验 roleId 和 userId 是否为空，并记录错误信息
        for (int i = 0; i < list.size(); i++) {
            SysRoleUserExcelDto dto = list.get(i);
            int rowNum = i + 1;
            if (ObjectUtil.isEmpty(dto.getRoleId()) || dto.getRoleId() == 0L) {
                errorMessages.add("第 " + rowNum + " 行的 角色编码 不能为空和0");
            }
            if (ObjectUtil.isEmpty(dto.getUserId()) || dto.getUserId() == 0L) {
                errorMessages.add("第 " + rowNum + " 行的 用户编码 不能为空和0");
            }
        }
        //校验roleId是否存在
        List<Long> roleIds = list.stream().map(SysRoleUserExcelDto::getRoleId).distinct().toList();
        //去角色表查询角色是否存在
        List<SysRole> roleList = userRoleMapper.selectRoleByIds(roleIds);
        List<Long> notExistRoleIds;
        if (CollUtil.isNotEmpty(roleList)) {
            //找出不存在的roleId
            notExistRoleIds = roleIds.stream().filter(roleId -> roleList.stream().noneMatch(role -> role.getRoleId().equals(roleId))).toList();
        } else {
            notExistRoleIds = roleIds;
        }
        if (CollUtil.isNotEmpty(notExistRoleIds)) {
            errorMessages.add("以下角色编码不存在：" + String.join(",", notExistRoleIds.stream().map(String::valueOf).toList()));
        }
        //校验roleId是否存在
        List<Long> userIds = list.stream().map(SysRoleUserExcelDto::getUserId).distinct().toList();
        List<SysUser> userList = userService.selectUserByIds(userIds);
        List<Long> notExistUserIds;
        if (CollUtil.isNotEmpty(userList)) {
            //找出不存在的userId
            notExistUserIds = userIds.stream().filter(userId -> userList.stream().noneMatch(user -> user.getUserId().equals(userId))).toList();
        } else {
            notExistUserIds = userIds;
        }
        if (CollUtil.isNotEmpty(notExistUserIds)) {
            errorMessages.add("以下用户编码不存在：" + String.join(",", notExistUserIds.stream().map(String::valueOf).toList()));
        }
        return CollUtil.isEmpty(errorMessages) ? "" : String.join("；", errorMessages);
    }
}

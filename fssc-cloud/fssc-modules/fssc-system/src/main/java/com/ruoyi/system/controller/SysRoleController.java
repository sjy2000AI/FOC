package com.ruoyi.system.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.core.constant.DeptConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.Logical;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.domain.SysDept;
import com.ruoyi.system.api.domain.SysRole;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.domain.SysUserRole;
import com.ruoyi.system.domain.dto.SysRoleExcelDto;
import com.ruoyi.system.domain.dto.SysRoleMenuExcelDto;
import com.ruoyi.system.domain.dto.SysRoleUserExcelDto;
import com.ruoyi.system.service.ISysDeptService;
import com.ruoyi.system.service.ISysRoleService;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.system.util.RoleMenuTreeUtil;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 角色信息
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/role")
public class SysRoleController extends BaseController {
    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysDeptService deptService;


    @RequiresPermissions(value = {"system:role:list", "system:deployment:add", "system:deployment:edit"}, logical = Logical.OR)
    @GetMapping("/list")
    public TableDataInfo list(SysRole role) {
        startPage();
        List<SysRole> list = roleService.selectRoleList(role);
        return getDataTable(list);
    }

    @Log(title = "角色管理", businessType = BusinessType.EXPORT)
    @RequiresPermissions("system:role:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysRole role) {
        List<SysRole> list = roleService.selectRoleList(role);
        List<SysRoleExcelDto> sysRoleList = BeanUtil.copyToList(list, SysRoleExcelDto.class);
        ExcelUtil<SysRoleExcelDto> util = new ExcelUtil<>(SysRoleExcelDto.class);
        //角色与菜单对应关系
        List<SysRoleMenuExcelDto> roleMenuExcelDtoList = new ArrayList<>();
        List<SysRoleMenuExcelDto> pcRoleMenuExcelDtoList = roleService.selectPcRoleMenu(role);
        if (CollUtil.isNotEmpty(pcRoleMenuExcelDtoList)) {
            //将menuType赋值为“电脑端权限”
            pcRoleMenuExcelDtoList.forEach(roleMenuExcelDto -> roleMenuExcelDto.setMenuType("电脑端权限"));
            roleMenuExcelDtoList.addAll(RoleMenuTreeUtil.flattenMenuTree(pcRoleMenuExcelDtoList));
        }
        List<SysRoleMenuExcelDto> mobileRoleMenuExcelDtoList = roleService.selectMobileRoleMenu(role);
        if (CollUtil.isNotEmpty(mobileRoleMenuExcelDtoList)) {
            //将menuType赋值为“手机端权限”
            mobileRoleMenuExcelDtoList.forEach(roleMenuExcelDto -> roleMenuExcelDto.setMenuType("手机端权限"));
            roleMenuExcelDtoList.addAll(RoleMenuTreeUtil.flattenMenuTree(mobileRoleMenuExcelDtoList));
        }
        //角色与用户对应关系
        List<SysRoleUserExcelDto> roleUserExcelDtoList = roleService.selectRoleUser(role);
        LinkedHashMap dataMap = new LinkedHashMap<>();
        dataMap.put("角色数据", sysRoleList);
        dataMap.put("角色菜单关系", roleMenuExcelDtoList);
        dataMap.put("角色分配用户", roleUserExcelDtoList);
        Map<String, Class> classMap = Map.of("角色数据", SysRoleExcelDto.class, "角色菜单关系", SysRoleMenuExcelDto.class, "角色分配用户", SysRoleUserExcelDto.class);
        util.exportEasyExcelMultiSheet(response, dataMap, classMap, "角色管理");
    }

    @Log(title = "用户角色导入", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:roleUser:import")
    @PostMapping("/importRoleUser")
    public R<Void> importRoleUser(MultipartFile file) throws IOException {
        ExcelUtil<SysRoleUserExcelDto> util = new ExcelUtil<>(SysRoleUserExcelDto.class);
        List<SysRoleUserExcelDto> list = util.importEasyExcel(file.getInputStream());
        if (CollUtil.isEmpty(list)) {
            return R.fail("数据为空，终止导入！");
        }
        String checkResult = roleService.checkRoleUserImportData(list);
        // 如果有错误，抛出异常或返回错误信息
        if (StringUtils.isNotEmpty(checkResult)) {
            return R.fail(checkResult);
        }
        //将List<SysRoleUserExcelDto>转换为List<SysUserRole>
        List<SysUserRole> roleUserList = list.stream().map(roleUserExcelDto -> {
            SysUserRole sysRoleUser = new SysUserRole();
            sysRoleUser.setRoleId(roleUserExcelDto.getRoleId());
            sysRoleUser.setUserId(roleUserExcelDto.getUserId());
            return sysRoleUser;
        }).toList();
        roleService.importAuthUsers(roleUserList);
        return R.ok(null, "导入成功");
    }

    @PostMapping("/importRoleUserTemplate")
    public void importRoleUserTemplate(HttpServletResponse response) {
        ExcelUtil<SysRoleUserExcelDto> util = new ExcelUtil<>(SysRoleUserExcelDto.class);
        util.importTemplateEasyExcel(response, "角色用户对应关系");
    }

    /**
     * 根据角色编号获取详细信息
     */
    @RequiresPermissions("system:role:query")
    @GetMapping(value = "/{roleId}")
    public AjaxResult getInfo(@PathVariable Long roleId) {
        roleService.checkRoleDataScope(roleId);
        return success(roleService.selectRoleById(roleId));
    }

    @ApiOperation(value = "流程引擎调用根据ID查询角色")
    @GetMapping("/single/{roleId}")
    public R<SysRole> roleById(@ApiParam(value = "角色ID") @PathVariable("roleId") Long roleId) {
        SysRole sysRole = roleService.selectRoleById(roleId);
        if (ObjectUtil.isNull(sysRole)) {
            return R.fail("角色ID不正确");
        }
        return R.ok(sysRole);
    }

    /**
     * 新增角色
     */
    @RequiresPermissions("system:role:add")
    @Log(title = "角色管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysRole role) {
        if (!roleService.checkRoleNameUnique(role)) {
            return error("新增角色'" + role.getRoleName() + "'失败，角色名称已存在");
        } else if (!roleService.checkRoleKeyUnique(role)) {
            return error("新增角色'" + role.getRoleName() + "'失败，角色权限已存在");
        }
        role.setCreateBy(SecurityUtils.getUsername());
        return toAjax(roleService.insertRole(role));
    }

    /**
     * 修改保存角色
     */
    @RequiresPermissions("system:role:edit")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysRole role) {
        roleService.checkRoleAllowed(role);
        roleService.checkRoleDataScope(role.getRoleId());
        if (!roleService.checkRoleNameUnique(role)) {
            return error("修改角色'" + role.getRoleName() + "'失败，角色名称已存在");
        } else if (!roleService.checkRoleKeyUnique(role)) {
            return error("修改角色'" + role.getRoleName() + "'失败，角色权限已存在");
        }
        role.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(roleService.updateRole(role));
    }

    /**
     * 修改保存数据权限
     */
    @RequiresPermissions("system:role:edit")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PutMapping("/dataScope")
    public AjaxResult dataScope(@RequestBody SysRole role) {
        roleService.checkRoleAllowed(role);
        roleService.checkRoleDataScope(role.getRoleId());
        return toAjax(roleService.authDataScope(role));
    }

    /**
     * 状态修改
     */
    @RequiresPermissions("system:role:edit")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody SysRole role) {
        roleService.checkRoleAllowed(role);
        roleService.checkRoleDataScope(role.getRoleId());
        role.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(roleService.updateRoleStatus(role));
    }

    /**
     * 删除角色
     */
    @RequiresPermissions("system:role:remove")
    @Log(title = "角色管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{roleIds}")
    public AjaxResult remove(@PathVariable Long[] roleIds) {
        return toAjax(roleService.deleteRoleByIds(roleIds));
    }

    /**
     * 获取角色选择框列表
     */
    @RequiresPermissions("system:role:query")
    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        return success(roleService.selectRoleAll());
    }

    /**
     * 查询已分配用户角色列表
     */
    @RequiresPermissions("system:role:list")
    @GetMapping("/authUser/allocatedList")
    public TableDataInfo allocatedList(SysUser user) {
        startPage();
        List<SysUser> list = userService.selectAllocatedList(user);
        return getDataTable(list);
    }

    /**
     * 查询未分配用户角色列表
     */
    @RequiresPermissions("system:role:list")
    @GetMapping("/authUser/unallocatedList")
    public TableDataInfo unallocatedList(SysUser user) {
        startPage();
        List<SysUser> list = userService.selectUnallocatedList(user);
        return getDataTable(list);
    }

    /**
     * 取消授权用户
     */
    @RequiresPermissions("system:role:edit")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PutMapping("/authUser/cancel")
    public AjaxResult cancelAuthUser(@RequestBody SysUserRole userRole) {
        return toAjax(roleService.deleteAuthUser(userRole));
    }

    /**
     * 批量取消授权用户
     */
    @RequiresPermissions("system:role:edit")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PutMapping("/authUser/cancelAll")
    public AjaxResult cancelAuthUserAll(Long roleId, Long[] userIds) {
        return toAjax(roleService.deleteAuthUsers(roleId, userIds));
    }

    /**
     * 批量选择用户授权
     */
    @RequiresPermissions("system:role:edit")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PutMapping("/authUser/selectAll")
    public AjaxResult selectAuthUserAll(Long roleId, Long[] userIds) {
        roleService.checkRoleDataScope(roleId);
        return toAjax(roleService.insertAuthUsers(roleId, userIds));
    }

    /**
     * 获取对应角色部门树列表
     */
    @RequiresPermissions("system:role:query")
    @GetMapping(value = "/deptTree/{roleId}")
    public AjaxResult deptTree(@PathVariable("roleId") Long roleId) {
        AjaxResult ajax = AjaxResult.success();
        ajax.put("checkedKeys", deptService.selectDeptListByRoleId(roleId));
        //分层查询部门树
        SysDept sysDept = new SysDept();
        sysDept.setParentId(DeptConstants.DEPT_ROOT_PARENT_ID);
        ajax.put("depts", deptService.selectDeptTreeList(sysDept));

        //如果checkedList不为空，则需要将checkList每个选中部门完成的树形结构返回 2025-2-17 13:09:11-ymr
        ajax.put("selectedKeys", deptService.getSelectDeptByRoleId(roleId));

        return ajax;
    }

    /**
     * 根据部门ID查询某部门的下级子部门，只查询一级
     *
     * @param deptId 部门ID
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     * @author: zhanliangliang
     * @time: 2025/1/26 14:01
     */
    @RequiresPermissions("system:role:query")
    @GetMapping(value = "/subDept/{deptId}")
    public AjaxResult deptSubInfo(@PathVariable("deptId") String deptId) {
        AjaxResult ajax = AjaxResult.success();
        SysDept sysDept = new SysDept();
        sysDept.setParentId(deptId);
        ajax.put("depts", deptService.selectDeptTreeList(sysDept));
        return ajax;
    }

    /**
     * 修改保存角色(移动菜单权限)
     */
//    @RequiresPermissions("system:role:mobile:edit")
    @Log(title = "角色管理(移动端)", businessType = BusinessType.UPDATE)
    @PutMapping("/mobile")
    public AjaxResult editMobile(@Validated @RequestBody SysRole role) {
        roleService.checkRoleAllowed(role);
        roleService.checkRoleDataScope(role.getRoleId());
        if (!roleService.checkRoleNameUnique(role)) {
            return error("修改角色'" + role.getRoleName() + "'失败，角色名称已存在");
        } else if (!roleService.checkRoleKeyUnique(role)) {
            return error("修改角色'" + role.getRoleName() + "'失败，角色权限已存在");
        }
        role.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(roleService.updateRoleForMobile(role));
    }

}

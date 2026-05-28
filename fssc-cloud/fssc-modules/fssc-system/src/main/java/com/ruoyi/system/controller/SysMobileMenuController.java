package com.ruoyi.system.controller;

import cn.hutool.core.util.NumberUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.domain.SysMobileMenu;
import com.ruoyi.system.domain.dto.MobileMenuExcelDTO;
import com.ruoyi.system.service.ISysMobileMenuService;
import com.ruoyi.system.util.MenuUtils;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.controller
 * @ClassName: SysMobileMenuController
 * @Description: 移动端菜单配置
 * @Author: yangmingrui
 * @CreateAt: 2025-01-13 8:57
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-01-13 8:57
 * @Comments: 提供移动端菜单配置服务
 * @version: V1.0
 */
@RestController
@RequestMapping("/menu-mobile")
@Api(tags = "移动端菜单配置")
public class SysMobileMenuController extends BaseController {

    private final ISysMobileMenuService sysMobileMenuService;

    @Autowired
    public SysMobileMenuController(ISysMobileMenuService sysMobileMenuService) {
        this.sysMobileMenuService = sysMobileMenuService;
    }

    /**
     * @MethodName: list
     * @Description: 获取菜单列表
     * @Author: yangmingrui
     * @Date: 2025/1/13 13:18
     * @param: menu
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     */
//    @RequiresPermissions("system:menu:mobile:list")
    @GetMapping("/list")
    public AjaxResult list(SysMobileMenu menu) {
        return success(sysMobileMenuService.selectMobileMenuList(menu));
    }

    /**
     * @MethodName: getInfo
     * @Description: 根据菜单编号获取详细信息
     * @Author: yangmingrui
     * @Date: 2025/1/13 13:19
     * @param: menuId
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     */
//    @RequiresPermissions("system:menu:mobile:query")
    @GetMapping(value = "/{menuId}")
    public AjaxResult getInfo(@PathVariable Long menuId) {
        return success(sysMobileMenuService.selectMobileMenuById(menuId));
    }

    /**
     * @MethodName: treeselect
     * @Description: 获取菜单下拉树列表
     * @Author: yangmingrui
     * @Date: 2025/1/13 13:19
     * @param: menu
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     */
    @GetMapping("/treeselect")
    public AjaxResult treeselect(SysMobileMenu menu) {
        List<SysMobileMenu> menus = sysMobileMenuService.selectMobileMenuList(menu);
        return success(sysMobileMenuService.buildMobileMenuTreeSelect(menus));
    }

    /**
     * @MethodName: roleMenuTreeselect
     * @Description: 加载对应角色菜单列表树
     * @Author: yangmingrui
     * @Date: 2025/1/13 13:20
     * @param: roleId
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     */
    @GetMapping(value = "/roleMenuTreeselect/{roleId}")
    public AjaxResult roleMenuTreeselect(@PathVariable("roleId") Long roleId) {
        //从角色管理界面选择菜单时选择所有菜单
        List<SysMobileMenu> menus = sysMobileMenuService.selectMobileMenuList(new SysMobileMenu());
        AjaxResult ajax = AjaxResult.success();
        ajax.put("checkedKeys", sysMobileMenuService.selectMobileMenuListByRoleId(roleId));
        ajax.put("menus", sysMobileMenuService.buildMobileMenuTreeSelect(menus));
        return ajax;
    }

    /**
     * @MethodName: add
     * @Description: 新增菜单
     * @Author: yangmingrui
     * @Date: 2025/1/13 13:20
     * @param: menu
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     */
//    @RequiresPermissions("system:menu:mobile:add")
    @Log(title = "菜单管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysMobileMenu menu) {
        if (!sysMobileMenuService.checkMobileMenuNameUnique(menu)) {
            return error("新增菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        } else if (NumberUtil.equals(0, NumberUtil.nullToZero(menu.getIsFrame())) && !StringUtils.ishttp(menu.getPath())) {
            return error("新增菜单'" + menu.getMenuName() + "'失败，地址必须以http(s)://开头");
        }
        menu.setCreateBy(SecurityUtils.getUsername());
        return toAjax(sysMobileMenuService.insertMobileMenu(menu));
    }

    /**
     * @MethodName: edit
     * @Description: 修改菜单
     * @Author: yangmingrui
     * @Date: 2025/1/13 13:20
     * @param: menu
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     */
//    @RequiresPermissions("system:menu:mobile:edit")
    @Log(title = "菜单管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysMobileMenu menu) {
        if (!sysMobileMenuService.checkMobileMenuNameUnique(menu)) {
            return error("修改菜单'" + menu.getMenuName() + "'失败，菜单名称已存在");
        } else if (NumberUtil.equals(0, NumberUtil.nullToZero(menu.getIsFrame())) && !StringUtils.ishttp(menu.getPath())) {
            return error("修改菜单'" + menu.getMenuName() + "'失败，地址必须以http(s)://开头");
        } else if (menu.getMenuId().equals(menu.getParentId())) {
            return error("修改菜单'" + menu.getMenuName() + "'失败，上级菜单不能选择自己");
        }
        menu.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(sysMobileMenuService.updateMobileMenu(menu));
    }

    /**
     * @MethodName: remove
     * @Description: 删除菜单
     * @Author: yangmingrui
     * @Date: 2025/1/13 13:20
     * @param: menuId
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     */
//    @RequiresPermissions("system:menu:mobile:remove")
    @Log(title = "菜单管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{menuId}")
    public AjaxResult remove(@PathVariable("menuId") Long menuId) {
        if (sysMobileMenuService.hasChildByMobileMenuId(menuId)) {
            return warn("存在子菜单,不允许删除");
        }
        if (sysMobileMenuService.checkMobileMenuExistRole(menuId)) {
            return warn("菜单已分配,不允许删除");
        }
        return toAjax(sysMobileMenuService.deleteMobileMenuById(menuId));
    }

    /**
     * @MethodName: getRouters
     * @Description: 获取路由信息
     * @Author: yangmingrui
     * @Date: 2025/1/13 13:20
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     */
    @GetMapping("getRouters")
    public AjaxResult getRouters() {
        Long userId = SecurityUtils.getUserId();
        List<SysMobileMenu> menus = sysMobileMenuService.selectMobileMenuTreeByUserId(userId);
        return success(sysMobileMenuService.buildMobileMenus(menus));
    }

    /**
     * @MethodName: export
     * @Description: 导出菜单列表
     * @Author: yangmingrui
     * @Date: 2025/5/30 15:38
     * @param: response
     */
    @Log(title = "菜单管理", businessType = BusinessType.EXPORT)
    @RequiresPermissions("system:menu:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysMobileMenu menu) {
        ExcelUtil<MobileMenuExcelDTO> excelUtil = new ExcelUtil<>(MobileMenuExcelDTO.class);
        List<SysMobileMenu> menuList = sysMobileMenuService.selectMobileMenuList(menu);
        List<MobileMenuExcelDTO> list = MenuUtils.flattenMobileMenuList(menuList);
        excelUtil.exportEasyExcel(response, list, "菜单数据");
    }

}

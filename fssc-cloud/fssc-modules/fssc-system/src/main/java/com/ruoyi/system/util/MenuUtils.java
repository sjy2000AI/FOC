package com.ruoyi.system.util;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.ruoyi.system.domain.SysMenu;
import com.ruoyi.system.domain.SysMobileMenu;
import com.ruoyi.system.domain.dto.MenuExcelDTO;
import com.ruoyi.system.domain.dto.MobileMenuExcelDTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.util
 * @ClassName: MenuUtils
 * @Description: 菜单管理工具类
 * @Author: yangmingrui
 * @CreateAt: 2025-05-30 15:59
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-05-30 15:59
 * @Comments: 菜单管理工具类
 * @version: V1.0
 */
public class MenuUtils {

    /**
     * @MethodName: flattenMenuList
     * @Description: 菜单导出扁平化处理
     * @Author: yangmingrui
     * @Date: 2025/5/30 16:06
     * @param: menuList
     * @return: java.util.List<com.ruoyi.system.domain.dto.MenuExcelDTO>
     */
    public static List<MenuExcelDTO> flattenMenuList(List<SysMenu> menuList) {
        if (CollUtil.isEmpty(menuList)) {
            return Collections.emptyList();
        }

        List<MenuExcelDTO> result = new ArrayList<>();
        // 创建菜单ID到菜单对象的映射（注意：这里不修改原始对象的 menuName）
        Map<Long, SysMenu> menuMap = menuList.stream()
                .collect(Collectors.toMap(SysMenu::getMenuId, menu -> menu));

        for (SysMenu menu : menuList) {
            List<String> pathNames = new ArrayList<>();
            SysMenu current = menu;

            // 向上遍历父菜单直到根节点（使用原始 menuName）
            while (current != null) {
                // 使用原始名称
                pathNames.add(current.getMenuName());
                current = menuMap.get(current.getParentId());
            }

            Collections.reverse(pathNames);
            String fullPath = String.join("->", pathNames);

            // 不修改原始 SysMenu 对象！直接设置到 DTO
            MenuExcelDTO menuExcelDTO = new MenuExcelDTO();
            // 复制其他属性
            BeanUtil.copyProperties(menu, menuExcelDTO, true);
            // 手动设置完整路径到 DTO
            menuExcelDTO.setMenuName(fullPath);
            result.add(menuExcelDTO);
        }

        // 排序逻辑保持不变
        if (CollUtil.isNotEmpty(result)) {
            result.sort(Comparator
                    .comparingLong(MenuExcelDTO::getParentId)
                    .thenComparingInt(MenuExcelDTO::getOrderNum));
        }

        MenuUtils.insertMenuDemoRow(result);
        return result;
    }

    /**
     * @MethodName: insertMenuDemoRow
     * @Description: 插入说明行
     * @Author: yangmingrui
     * @Date: 2025/6/4 15:25
     * @param: list
     */
    public static void insertMenuDemoRow(List<MenuExcelDTO> list){
        MenuExcelDTO menuExcelDTO = new MenuExcelDTO();
        menuExcelDTO.setIsFrame("0是 1否");
        menuExcelDTO.setIsCache("0缓存 1不缓存");
        menuExcelDTO.setMenuType("M目录 C菜单 F按钮");
        menuExcelDTO.setVisible("0显示 1隐藏");
        menuExcelDTO.setStatus("0正常 1停用");
        list.addFirst(menuExcelDTO);
    }

    /**
     * @MethodName: flattenMobileMenuList
     * @Description: 移动菜单导出扁平化处理
     * @Author: yangmingrui
     * @Date: 22025-5-30 17:29:54
     * @param: menuList
     * @return: java.util.List<com.ruoyi.system.domain.dto.MobileMenuExcelDTO>
     */
    public static List<MobileMenuExcelDTO> flattenMobileMenuList(List<SysMobileMenu> menuList) {
        if (CollUtil.isEmpty(menuList)) {
            return Collections.emptyList();
        }

        List<MobileMenuExcelDTO> result = new ArrayList<>();
        // 创建菜单ID到菜单对象的映射（注意：这里不修改原始对象的 menuName）
        Map<Long, SysMobileMenu> menuMap = menuList.stream()
                .collect(Collectors.toMap(SysMobileMenu::getMenuId, menu -> menu));

        for (SysMobileMenu menu : menuList) {
            List<String> pathNames = new ArrayList<>();
            SysMobileMenu current = menu;

            // 向上遍历父菜单直到根节点（使用原始 menuName）
            while (current != null) {
                // 使用原始名称
                pathNames.add(current.getMenuName());
                current = menuMap.get(current.getParentId());
            }

            Collections.reverse(pathNames);
            String fullPath = String.join("->", pathNames);

            // 不修改原始 SysMenu 对象！直接设置到 DTO
            MobileMenuExcelDTO mobileMenuExcelDTO = new MobileMenuExcelDTO();
            // 复制其他属性
            BeanUtil.copyProperties(menu, mobileMenuExcelDTO, true);
            // 手动设置完整路径到 DTO
            mobileMenuExcelDTO.setMenuName(fullPath);
            result.add(mobileMenuExcelDTO);
        }

        // 排序逻辑保持不变
        if (CollUtil.isNotEmpty(result)) {
            result.sort(Comparator
                    .comparingLong(MobileMenuExcelDTO::getParentId)
                    .thenComparingInt(MobileMenuExcelDTO::getOrderNum));
        }

        MenuUtils.insertMobileMenuDemoRow(result);
        return result;
    }

    /**
     * @MethodName: insertMobileMenuDemoRow
     * @Description: 插入说明行
     * @Author: yangmingrui
     * @Date: 2025/6/4 15:31
     * @param: list
     */
    public static void insertMobileMenuDemoRow(List<MobileMenuExcelDTO> list){
        MobileMenuExcelDTO mobileMenuExcelDTO = new MobileMenuExcelDTO();
        mobileMenuExcelDTO.setIsFrame("0是 1否");
        mobileMenuExcelDTO.setIsCache("0缓存 1不缓存");
        mobileMenuExcelDTO.setMenuType("M目录 C菜单 F按钮");
        mobileMenuExcelDTO.setVisible("0显示 1隐藏");
        mobileMenuExcelDTO.setStatus("0正常 1停用");
        list.addFirst(mobileMenuExcelDTO);
    }

}

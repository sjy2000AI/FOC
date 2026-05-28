package com.ruoyi.system.util;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.system.domain.dto.SysRoleMenuExcelDto;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 角色菜单树工具类
 * @date 2025/5/27 11:21
 */
public class RoleMenuTreeUtil {

    /**
     * 将菜单树结构转换为平铺结构
     *
     * @param menus 角色菜单列表
     * @return: java.util.List<com.ruoyi.system.domain.dto.SysRoleMenuExcelDto>
     * @author: zhanliangliang
     * @time: 2025/5/27 13:04
     */
    public static List<SysRoleMenuExcelDto> flattenMenuTree(List<SysRoleMenuExcelDto> menus) {
        // 1. 按roleId分组
        Map<Long, List<SysRoleMenuExcelDto>> menusByRole = menus.stream()
                .collect(Collectors.groupingBy(SysRoleMenuExcelDto::getRoleId));

        List<SysRoleMenuExcelDto> result = new ArrayList<>();

        // 2. 处理每个角色的菜单
        for (Map.Entry<Long, List<SysRoleMenuExcelDto>> entry : menusByRole.entrySet()) {
            List<SysRoleMenuExcelDto> roleMenus = entry.getValue();

            // 3. 构建当前角色的菜单结构
            Map<Long, SysRoleMenuExcelDto> menuMap = roleMenus.stream()
                    .collect(Collectors.toMap(SysRoleMenuExcelDto::getMenuId, m -> m));

            // 4. 找出当前角色的非叶子节点
            Set<Long> nonLeafMenuIds = roleMenus.stream()
                    .map(SysRoleMenuExcelDto::getParentId)
                    .filter(parentId -> parentId != 0)
                    .collect(Collectors.toSet());

            // 5. 预构建父菜单缓存
            Map<Long, SysRoleMenuExcelDto> parentCache = new HashMap<>();
            for (SysRoleMenuExcelDto menu : roleMenus) {
                if (menu.getParentId() != 0) {
                    parentCache.putIfAbsent(menu.getMenuId(),
                            menuMap.get(menu.getParentId()));
                }
            }

            // 6. 处理当前角色的叶子节点
            for (SysRoleMenuExcelDto menu : roleMenus) {
                if (!nonLeafMenuIds.contains(menu.getMenuId())) {
                    SysRoleMenuExcelDto dto = new SysRoleMenuExcelDto();
                    BeanUtil.copyProperties(menu, dto);
                    dto.setMenuPath(buildMenuPath(menu, parentCache));
                    result.add(dto);
                }
            }
        }

        // 7. 按roleId排序
        result.sort(Comparator.comparing(SysRoleMenuExcelDto::getRoleId));

        return result;
    }


    private static String buildMenuPath(SysRoleMenuExcelDto menu, Map<Long, SysRoleMenuExcelDto> parentCache) {
        LinkedList<String> pathParts = new LinkedList<>();
        pathParts.addFirst(menu.getMenuName());

        SysRoleMenuExcelDto current = menu;
        while (current.getParentId() != 0) {
            current = parentCache.get(current.getMenuId());
            if (current == null) break;
            pathParts.addFirst(current.getMenuName());
        }

        return String.join(" > ", pathParts);
    }
}

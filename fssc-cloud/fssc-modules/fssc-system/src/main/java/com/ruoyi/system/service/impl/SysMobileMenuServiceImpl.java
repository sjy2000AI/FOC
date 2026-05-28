package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.domain.SysRole;
import com.ruoyi.system.domain.SysMobileMenu;
import com.ruoyi.system.domain.vo.MetaVo;
import com.ruoyi.system.domain.vo.RouterVo;
import com.ruoyi.system.domain.vo.TreeSelect;
import com.ruoyi.system.mapper.SysMobileMenuMapper;
import com.ruoyi.system.mapper.SysRoleMapper;
import com.ruoyi.system.mapper.SysRoleMenuMobileMapper;
import com.ruoyi.system.mapper.SysUserRoleMapper;
import com.ruoyi.system.service.ISysMobileMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
* @author yangmingrui
* @description 针对表【sys_mobile_menu(移动端菜单权限表)】的数据库操作Service实现
* @createDate 2025-01-12 20:35:11
*/
@Service
public class SysMobileMenuServiceImpl extends ServiceImpl<SysMobileMenuMapper, SysMobileMenu>
    implements ISysMobileMenuService {

    public static final String PREMISSION_STRING = "perms[\"{0}\"]";

    private final SysMobileMenuMapper mobileMenuMapper;
    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMobileMapper roleMenuMobileMapper;
    private final SysUserRoleMapper userRoleMapper;

    @Autowired
    public SysMobileMenuServiceImpl(SysMobileMenuMapper mobileMenuMapper,
                                    SysRoleMapper roleMapper,
                                    SysRoleMenuMobileMapper roleMenuMobileMapper,
                                    SysUserRoleMapper userRoleMapper) {
        this.mobileMenuMapper = mobileMenuMapper;
        this.roleMapper = roleMapper;
        this.roleMenuMobileMapper = roleMenuMobileMapper;
        this.userRoleMapper = userRoleMapper;
    }

    @Override
    public List<SysMobileMenu> selectMobileMenuList(Long userId) {
        return selectMobileMenuList(new SysMobileMenu(), userId);
    }

    @Override
    public List<SysMobileMenu> selectMobileMenuList(SysMobileMenu menu, Long userId) {
        List<SysMobileMenu> menuList = null;
        // 管理员显示所有菜单信息
        int count = userRoleMapper.countAdminRoleByUserId(userId);
        if (count > 0) {
            menuList = mobileMenuMapper.selectMobileMenuList(menu);
        } else {
            menu.getParams().put("userId", userId);
            menuList = mobileMenuMapper.selectMobileMenuListByUserId(menu);
        }
        return menuList;
    }

    @Override
    public List<SysMobileMenu> selectMobileMenuList(SysMobileMenu menu) {
        return mobileMenuMapper.selectMobileMenuList(menu);
    }

    @Override
    public Set<String> selectMobileMenuPermsByUserId(Long userId) {
        List<String> perms = mobileMenuMapper.selectMobileMenuPermsByUserId(userId);
        Set<String> permsSet = new HashSet<>();
        for (String perm : perms) {
            if (StringUtils.isNotEmpty(perm)) {
                permsSet.addAll(Arrays.asList(perm.trim().split(",")));
            }
        }
        return permsSet;
    }

    @Override
    public Set<String> selectMobileMenuPermsByRoleId(Long roleId) {
        List<String> perms = mobileMenuMapper.selectMobileMenuPermsByRoleId(roleId);
        Set<String> permsSet = new HashSet<>();
        for (String perm : perms) {
            if (StringUtils.isNotEmpty(perm)) {
                permsSet.addAll(Arrays.asList(perm.trim().split(",")));
            }
        }
        return permsSet;
    }

    @Override
    public List<SysMobileMenu> selectMobileMenuTreeByUserId(Long userId) {
        List<SysMobileMenu> menus = null;
        if (SecurityUtils.isAdmin(userId)) {
            menus = mobileMenuMapper.selectMobileMenuTreeAll();
        } else {
            menus = mobileMenuMapper.selectMobileMenuTreeByUserId(userId);
        }
        return getChildPerms(menus, 0);
    }




    @Override
    public List<Long> selectMobileMenuListByRoleId(Long roleId) {
        SysRole role = roleMapper.selectRoleById(roleId);
        return mobileMenuMapper.selectMobileMenuListByRoleId(roleId, role.isMenuCheckStrictly());
    }

    @Override
    public List<RouterVo> buildMobileMenus(List<SysMobileMenu> menus) {
        List<RouterVo> routers = new LinkedList<>();
        for (SysMobileMenu menu : menus) {
            RouterVo router = new RouterVo();
            router.setHidden("1".equals(menu.getVisible()));
            router.setName(getRouteName(menu));
            router.setPath(getRouterPath(menu));
            router.setComponent(getComponent(menu));
            router.setQuery(menu.getQuery());
            router.setMeta(new MetaVo(menu.getMenuName(), menu.getIconUrl(), NumberUtil.equals(1, NumberUtil.nullToZero(menu.getIsCache())), menu.getPath()));
            List<SysMobileMenu> cMenus = menu.getChildren();
            if (CollUtil.isNotEmpty(cMenus) && UserConstants.TYPE_DIR.equals(menu.getMenuType())) {
                router.setAlwaysShow(true);
                router.setRedirect("noRedirect");
                router.setChildren(buildMobileMenus(cMenus));
            } else if (isMenuFrame(menu)) {
                router.setMeta(null);
                List<RouterVo> childrenList = new ArrayList<>();
                RouterVo children = new RouterVo();
                children.setPath(menu.getPath());
                children.setComponent(menu.getComponent());
                children.setName(StringUtils.capitalize(menu.getPath()));
                children.setMeta(new MetaVo(menu.getMenuName(), menu.getIconUrl(), NumberUtil.equals(1, NumberUtil.nullToZero(menu.getIsCache())), menu.getPath()));
                children.setQuery(menu.getQuery());
                childrenList.add(children);
                router.setChildren(childrenList);
            } else if (menu.getParentId().intValue() == 0 && isInnerLink(menu)) {
                router.setMeta(new MetaVo(menu.getMenuName(), menu.getIconUrl()));
                router.setPath("/");
                List<RouterVo> childrenList = new ArrayList<>();
                RouterVo children = new RouterVo();
                String routerPath = innerLinkReplaceEach(menu.getPath());
                children.setPath(routerPath);
                children.setComponent(UserConstants.INNER_LINK);
                children.setName(StringUtils.capitalize(routerPath));
                children.setMeta(new MetaVo(menu.getMenuName(), menu.getIconUrl(), menu.getPath()));
                childrenList.add(children);
                router.setChildren(childrenList);
            }
            routers.add(router);
        }
        return routers;
    }

    @Override
    public List<SysMobileMenu> buildMobileMenuTree(List<SysMobileMenu> menus) {
        List<SysMobileMenu> returnList = new ArrayList<>();
        List<Long> tempList = menus.stream().map(SysMobileMenu::getMenuId).toList();
        for (SysMobileMenu menu : menus) {
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (!tempList.contains(menu.getParentId())) {
                recursionFn(menus, menu);
                returnList.add(menu);
            }
        }
        if (returnList.isEmpty()) {
            returnList = menus;
        }
        return returnList;
    }

    @Override
    public List<TreeSelect> buildMobileMenuTreeSelect(List<SysMobileMenu> menus) {
        List<SysMobileMenu> menuTrees = buildMobileMenuTree(menus);
        return menuTrees.stream().map(TreeSelect::new).collect(Collectors.toList());
    }

    @Override
    public SysMobileMenu selectMobileMenuById(Long menuId) {
        return mobileMenuMapper.selectMobileMenuById(menuId);
    }

    @Override
    public boolean hasChildByMobileMenuId(Long menuId) {
        int result = mobileMenuMapper.hasChildByMobileMenuId(menuId);
        return result > 0;
    }

    @Override
    public boolean checkMobileMenuExistRole(Long menuId) {
        int result = roleMenuMobileMapper.checkMenuMobileExistRole(menuId);
        return result > 0;
    }

    @Override
    public int insertMobileMenu(SysMobileMenu menu) {
        return mobileMenuMapper.insertMobileMenu(menu);
    }

    @Override
    public int updateMobileMenu(SysMobileMenu menu) {
        return mobileMenuMapper.updateMobileMenu(menu);
    }

    @Override
    public int deleteMobileMenuById(Long menuId) {
        return mobileMenuMapper.deleteMobileMenuById(menuId);
    }

    @Override
    public boolean checkMobileMenuNameUnique(SysMobileMenu menu) {
        Long menuId = StringUtils.isNull(menu.getMenuId()) ? -1L : menu.getMenuId();
        SysMobileMenu info = mobileMenuMapper.checkMobileMenuNameUnique(menu.getMenuName(), menu.getParentId());
        if (StringUtils.isNotNull(info) && info.getMenuId().longValue() != menuId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 根据父节点的ID获取所有子节点
     *
     * @param list     分类表
     * @param parentId 传入的父节点ID
     * @return String
     */
    public List<SysMobileMenu> getChildPerms(List<SysMobileMenu> list, int parentId) {
        List<SysMobileMenu> returnList = new ArrayList<>();
        for (SysMobileMenu t : list) {
            // 一、根据传入的某个父节点ID,遍历该父节点的所有子节点
            if (t.getParentId() == parentId) {
                recursionFn(list, t);
                returnList.add(t);
            }
        }
        return returnList;
    }

    /**
     * 递归列表
     *
     * @param list
     * @param t
     */
    private void recursionFn(List<SysMobileMenu> list, SysMobileMenu t) {
        // 得到子节点列表
        List<SysMobileMenu> childList = getChildList(list, t);
        t.setChildren(childList);
        for (SysMobileMenu tChild : childList) {
            if (hasChild(list, tChild)) {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<SysMobileMenu> getChildList(List<SysMobileMenu> list, SysMobileMenu t) {
        List<SysMobileMenu> tlist = new ArrayList<>();
        for (SysMobileMenu n : list) {
            if (n.getParentId().longValue() == t.getMenuId().longValue()) {
                tlist.add(n);
            }
        }
        return tlist;
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<SysMobileMenu> list, SysMobileMenu t) {

        return getChildList(list, t).size() > 0;
    }

    /**
     * 获取路由名称
     *
     * @param menu 菜单信息
     * @return 路由名称
     */
    public String getRouteName(SysMobileMenu menu) {
        String routerName = StringUtils.capitalize(menu.getPath());
        // 非外链并且是一级目录（类型为目录）
        if (isMenuFrame(menu)) {
            routerName = StringUtils.EMPTY;
        }
        return routerName;
    }

    /**
     * 获取路由地址
     *
     * @param menu 菜单信息
     * @return 路由地址
     */
    public String getRouterPath(SysMobileMenu menu) {
        String routerPath = menu.getPath();
        // 内链打开外网方式
        if (menu.getParentId().intValue() != 0 && isInnerLink(menu)) {
            routerPath = innerLinkReplaceEach(routerPath);
        }
        // 非外链并且是一级目录（类型为目录）
        if (0 == menu.getParentId().intValue() && UserConstants.TYPE_DIR.equals(menu.getMenuType())
                && NumberUtil.equals(1, NumberUtil.nullToZero(menu.getIsFrame()))) {
            routerPath = "/" + menu.getPath();
        }
        // 非外链并且是一级目录（类型为菜单）
        else if (isMenuFrame(menu)) {
            routerPath = "/";
        }
        return routerPath;
    }

    /**
     * 获取组件信息
     *
     * @param menu 菜单信息
     * @return 组件信息
     */
    public String getComponent(SysMobileMenu menu) {
        String component = UserConstants.LAYOUT;
        if (StringUtils.isNotEmpty(menu.getComponent()) && !isMenuFrame(menu)) {
            component = menu.getComponent();
        } else if (StringUtils.isEmpty(menu.getComponent()) && menu.getParentId().intValue() != 0 && isInnerLink(menu)) {
            component = UserConstants.INNER_LINK;
        } else if (StringUtils.isEmpty(menu.getComponent()) && isParentView(menu)) {
            component = UserConstants.PARENT_VIEW;
        }
        return component;
    }

    /**
     * 是否为内链组件
     *
     * @param menu 菜单信息
     * @return 结果
     */
    public boolean isInnerLink(SysMobileMenu menu) {
        return NumberUtil.equals(1, NumberUtil.nullToZero(menu.getIsFrame())) && StringUtils.ishttp(menu.getPath());
    }

    /**
     * 是否为parent_view组件
     *
     * @param menu 菜单信息
     * @return 结果
     */
    public boolean isParentView(SysMobileMenu menu) {
        return menu.getParentId().intValue() != 0 && UserConstants.TYPE_DIR.equals(menu.getMenuType());
    }

    /**
     * 是否为菜单内部跳转
     *
     * @param menu 菜单信息
     * @return 结果
     */
    public boolean isMenuFrame(SysMobileMenu menu) {
        return menu.getParentId().intValue() == 0 && UserConstants.TYPE_MENU.equals(menu.getMenuType())
                && NumberUtil.equals(1, NumberUtil.nullToZero(menu.getIsFrame()));
    }

    /**
     * 内链域名特殊字符替换
     *
     * @return
     */
    public String innerLinkReplaceEach(String path) {
        return StringUtils.replaceEach(path, new String[]{Constants.HTTP, Constants.HTTPS, Constants.WWW, "."},
                new String[]{"", "", "", "/"});
    }

}





package cn.wilmar.system.util;

import cn.wilmar.system.service.ISysUserService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysDept;
import com.ruoyi.system.api.domain.SysRole;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.domain.fop.FopSysDept;
import com.ruoyi.system.api.domain.fop.FopSysRole;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import com.ruoyi.system.api.model.LoginUser;
import com.ruoyi.system.api.model.fop.FopLoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

/**
 * TODO 封装了wux-system中需要的一些工具
 *
 * @author KongJie
 */
@Component
public class WuxSystemUtils {
    private static ISysUserService userService;
    private static RemoteUserService remoteUserService;

    @Autowired
    ApplicationContext applicationContext;

    @PostConstruct
    public void init() {
        WuxSystemUtils.userService = applicationContext.getBean(ISysUserService.class);
        WuxSystemUtils.remoteUserService = applicationContext.getBean(RemoteUserService.class);
    }


    /**
     * TODO 将LoginUser转换为WuxLoginUser
     *
     * @author KongJie
     */
    public static FopSysUser parseToWuxSysUser(LoginUser loginUser) {
        FopSysUser currentUser = userService.selectUserByUserName(loginUser.getUsername());
        return currentUser;
    }

    /**
     * TODO 将WuxLoginUser转换为LoginUser
     *
     * @author KongJie
     */
    public static LoginUser parseFromWuxLoginUser(FopLoginUser fopLoginUser) {
        LoginUser loginUser = remoteUserService.getUserInfo(fopLoginUser.getUsername(), SecurityConstants.INNER).getData();
        return loginUser;
    }

    public static SysUser parseWuxUser2SysUser(FopSysUser wuxSysUser) {
        SysUser sysUser = new SysUser();
        sysUser.setUserId(wuxSysUser.getUserId());
        sysUser.setDeptId(String.valueOf(wuxSysUser.getDeptId()));
        sysUser.setUserName(wuxSysUser.getUserName());
        sysUser.setUserHrId(null);
        sysUser.setNickName(wuxSysUser.getNickName());
        sysUser.setUserType(null);
        //将wuxRoles转换为SysRoles
        List<FopSysRole> wuxRoles = wuxSysUser.getRoles();
        List<SysRole> sysRoles = new ArrayList<>(wuxRoles.size());
        for (FopSysRole role : wuxRoles) {
            SysRole sysRole = new SysRole();
            sysRole.setRoleId(role.getRoleId());
            sysRole.setRoleName(role.getRoleName());
            sysRole.setRoleKey(role.getRoleKey());
            sysRole.setRoleSort(role.getRoleSort());
            sysRole.setDataScope(role.getDataScope());
            sysRole.setStatus(role.getStatus());
            sysRole.setMenuIds(role.getMenuIds());
            sysRole.setDeptIds(role.getDeptIds());
            sysRole.setPermissions(role.getPermissions());
            //缺少menuCheckStrictly deptCheckStrictly
            sysRoles.add(sysRole);
        }
        sysUser.setRoles(sysRoles);

        //将WuxSysDept转化为SysDept
        FopSysDept dept = wuxSysUser.getDept();
        SysDept sysDept = new SysDept();
        sysDept.setDeptId((dept.getDeptId() == null) ? "" : dept.getDeptId().toString());
        sysDept.setParentId((dept.getParentId() == null) ? "" : dept.getParentId().toString());
        sysDept.setAncestors(dept.getAncestors());
        sysDept.setDeptName(dept.getDeptName());
        sysDept.setOrderNum(dept.getOrderNum());
        sysDept.setLeader(dept.getLeader());
        sysDept.setPhone(dept.getPhone());
        sysDept.setEmail(dept.getEmail());
        sysDept.setStatus(dept.getStatus());
        sysDept.setDelFlag(dept.getDelFlag());
        sysUser.setDept(sysDept);

        sysUser.setLoginIp(wuxSysUser.getLoginIp());
        sysUser.setLoginDate(wuxSysUser.getLoginDate());
        return sysUser;
    }
}

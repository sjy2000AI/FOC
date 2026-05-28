package cn.wilmar.reimb.util.user;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;

/**
 * 获取员工信息相关工具类
 * @author zhouming
 * @date 2025年3月3日 13:35
 */
public class UserUtils {

    /**
     * 获取登录用户信息
     *
     * @return SysUser
     */
    public static SysUser getLoggedSysUser(RemoteUserService remoteUserService) {
        //获取当前登录人
        String adAccount = SecurityUtils.getUsername();
        SysUser defaultSysUser = new SysUser();
        defaultSysUser.setUserName(adAccount);
        //查询
        if (remoteUserService == null) {
            return defaultSysUser;
        }

        final R<SysUser> userServiceRes = remoteUserService.getUserByAd(adAccount,
                SecurityConstants.INNER);
        if (R.SUCCESS == userServiceRes.getCode()) {
            defaultSysUser = userServiceRes.getData();
        }

        return defaultSysUser;
    }

}

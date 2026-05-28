package com.ruoyi.system.util.iam;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.util.iam
 * @ClassName: SystemUtils
 * @Description: 系统管理工具类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-25 10:10
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-25 10:10
 * @Comments: 系统管理工具类
 * @version: V1.0
 */
public class SystemUtils {

    private SystemUtils(){
        
    }

    /**
     * @MethodName: queryCurrentUser
     * @Description: 获取当前用户信息
     * @Author: yangmingrui
     * @Date: 2025/4/25 10:12
     * @return: com.ruoyi.system.api.domain.SysUser
     */
    public static SysUser queryCurrentUser() {
        RemoteUserService userService = SpringUtil.getBean(RemoteUserService.class);
        R<SysUser> userByAd = userService.getUserByAd(SecurityUtils.getUsername(), SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == userByAd.getCode() && ObjectUtil.isNotEmpty(userByAd.getData())) {
            return userByAd.getData();
        }
        return null;
    }
}

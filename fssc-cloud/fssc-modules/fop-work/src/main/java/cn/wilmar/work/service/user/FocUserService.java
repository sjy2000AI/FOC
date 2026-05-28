package cn.wilmar.work.service.user;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author kongjie
 * @version 1.0
 * @description: FOC用户通用工具服务
 * @date 2024/6/19 11:10
 */
@Service
public class FocUserService {

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    /**
     * 获取当前用户的userCode
     */
    public String getCurrentUsrCode(){
        String userName = SecurityContextHolder.getUserName();
        if (StringUtils.isEmpty(userName)){
            return "";
        }
        FopSysUser sysUser = remoteFopSystemService.getUserByUsername(userName, SecurityConstants.INNER).getData();
        return sysUser == null ? "" : sysUser.getUserCode();
    }
}

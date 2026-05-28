package cn.wilmar.reimb.service.impl;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.http.HttpUtil;
import cn.wilmar.reimb.config.SsoProperties;
import cn.wilmar.reimb.service.IMaycurService;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 益报销相关的接口实现类
 * @date 2024/8/29 16:18
 */
@Slf4j
@Service
public class MaycurServiceImpl implements IMaycurService {

    private final RemoteUserService userService;
    private final SsoProperties ssoProperties;

    @Autowired
    public MaycurServiceImpl(RemoteUserService userService, SsoProperties ssoProperties) {
        this.userService = userService;
        this.ssoProperties = ssoProperties;
    }

    @Override
    public String getMaycurUrl(String adAccount) {

        R<SysUser> userResult = userService.getUserByAd(adAccount, SecurityConstants.INNER);
        SysUser user;
        if (userResult.getCode() == Constants.SUCCESS) {
            user = userResult.getData();
        } else {
            throw new ServiceException(StringUtils.format("益报销单点登录时，获取用户信息失败！{}", userResult.getMsg()));
        }
        //HR员工工号
        String hrUserId = user.getUserHrId();
        String current = System.currentTimeMillis() + "";
        String ssoToken = SecureUtil.sha256(ssoProperties.getMaycurSecret() + ":" + hrUserId + ":" + current);
        Map<String, Object> params = HashMap.newHashMap(5);
        params.put("entCode", ssoProperties.getMaycurentCode());
        params.put("userId", hrUserId);//员工号
        params.put("timestamp", current);
        params.put("token", ssoToken);
        params.put("language", "zh");

        //构建完整的URL
        String ssoUrl = HttpUtil.urlWithForm(ssoProperties.getMaycurUrl(), params, StandardCharsets.UTF_8, false);
        if (log.isDebugEnabled()) {
            log.debug("单点登录到益报销url地址：{}", ssoUrl);
        }
        return ssoUrl;
    }
}

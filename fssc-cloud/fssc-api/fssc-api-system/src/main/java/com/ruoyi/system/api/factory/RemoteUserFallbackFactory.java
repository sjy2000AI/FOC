package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysRole;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * 用户服务降级处理
 *
 * @author ruoyi
 */
@Component
public class RemoteUserFallbackFactory implements FallbackFactory<RemoteUserService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteUserFallbackFactory.class);

    @Override
    public RemoteUserService create(Throwable throwable) {
        log.error("用户服务调用失败:{}", throwable.getMessage());
        return new RemoteUserService() {
            @Override
            public R<LoginUser> getUserInfo(String username, String source) {
                return R.fail(StringUtils.format("根据用户AD账号{}获取用户失败:{}", username, throwable.getMessage()));
            }

            @Override
            public R<LoginUser> getUserInfoByWxUserId(String wxUserId, String source) {
                return R.fail(StringUtils.format("根据企业微信账号{}获取用户失败:{}", wxUserId, throwable.getMessage()));
            }

            @Override
            public R<SysUser> getUserByAd(String username, String source) {
                return R.fail(StringUtils.format("根据用户AD账号{}获取用户失败:{}", username, throwable.getMessage()));
            }

            @Override
            public R<List<SysUser>> userInfo(SysUser sysUser, String source) {
                return R.fail("获取用户失败:" + throwable.getMessage());
            }

            /**
             * 通过用户ID查询用户信息
             *
             * @param userId 用户ID
             * @param source 请求来源
             * @return: com.ruoyi.common.core.domain.R<com.ruoyi.system.api.domain.SysUser>
             * @author: zhanliangliang
             * @time: 2023/10/10 16:26
             */
            @GetMapping("/user/single/{userid}")
            @Override
            public R<SysUser> getUserById(Long userId, String source) {
                return R.fail(StringUtils.format("根据用户ID {}获取用户失败:{}", userId, throwable.getMessage()));
            }

            @Override
            public R<List<SysUser>> byhrUserId(String hrUserId, String source) {
                return R.fail(StringUtils.format("根据用户HR工号 {}获取用户失败:{}", hrUserId, throwable.getMessage()));
            }

            @Override
            public R<Boolean> registerUserInfo(SysUser sysUser, String source) {
                return R.fail("注册用户失败:" + throwable.getMessage());
            }

            /**
             * 根据ROLE ID查询角色信息（流程引擎用）
             *
             * @param roleId 角色ID
             * @param source 请求来源
             * @return: com.ruoyi.common.core.domain.R<com.ruoyi.system.api.domain.SysRole>
             * @author: zhanliangliang
             * @time: 2023/10/11 10:30
             */
            @Override
            public R<SysRole> getRoleById(Long roleId, String source) {
                return R.fail(StringUtils.format("根据角色ID {}获取角色失败:{}", roleId, throwable.getMessage()));
            }

            @Override
            public R<Integer> updateWxIdByUserName(SysUser sysUser, String source) {
                return R.fail(StringUtils.format("根据域账号{}更新企业微信账号{}失败:{}", sysUser.getUserName(), sysUser.getWxUserId(), throwable.getMessage()));
            }

            @Override
            public R<List<SysUser>> getUserBySuggest(String term, String source) {
                return R.fail(StringUtils.format("根据suggestValue{}获取用户失败:{}", term, throwable.getMessage()));
            }

        };
    }
}

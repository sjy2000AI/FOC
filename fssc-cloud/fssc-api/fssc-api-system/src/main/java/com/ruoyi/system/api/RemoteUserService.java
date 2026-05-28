package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.SysRole;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.factory.RemoteUserFallbackFactory;
import com.ruoyi.system.api.model.LoginUser;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户服务
 *
 * @author zhanll
 */
@FeignClient(contextId = "remoteUserService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteUserFallbackFactory.class)
public interface RemoteUserService {
    /**
     * 通过用户名查询用户信息
     *
     * @param username 用户名
     * @param source   请求来源
     * @return 结果
     */
    @GetMapping("/user/info/{username}")
    public R<LoginUser> getUserInfo(@PathVariable("username") String username, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 根据企业微信账号查询用户信息
     *
     * @param wxUserId 企业微信账号
     * @param source   请求来源
     * @return: com.ruoyi.common.core.domain.R<com.ruoyi.system.api.model.LoginUser>
     * @author: zhanliangliang
     * @time: 2024/7/25 10:46
     */
    @GetMapping("/user/info/wechat/{userId}")
    public R<LoginUser> getUserInfoByWxUserId(@PathVariable("userId") String wxUserId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 通过用户名查询用户信息,不包含角色和权限
     *
     * @param username 用户名
     * @param source   请求来源
     * @return 结果
     */
    @GetMapping("/user/single-ad/{username}")
    public R<SysUser> getUserByAd(@PathVariable("username") String username, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @PostMapping("/user/userInfo")
    public R<List<SysUser>> userInfo(@RequestBody SysUser sysUser, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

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
    public R<SysUser> getUserById(@PathVariable("userid") Long userId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 根据员工HR编号查询用户信息
     *
     * @param: hrUserId
     * @param: source
     * @return:
     * @author: guof
     * @time: 2024年4月14日15:41:29
     */
    @GetMapping("/user/byhrUserId/{hrUserId}")
    public R<List<SysUser>> byhrUserId(@ApiParam(value = "员工HR编号") @PathVariable("hrUserId") String hrUserId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 注册用户信息
     *
     * @param sysUser 用户信息
     * @param source  请求来源
     * @return 结果
     */
    @PostMapping("/user/register")
    public R<Boolean> registerUserInfo(@RequestBody SysUser sysUser, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 根据ROLE ID查询角色信息（流程引擎用）
     *
     * @param roleId 角色ID
     * @param source 请求来源
     * @return: com.ruoyi.common.core.domain.R<com.ruoyi.system.api.domain.SysRole>
     * @author: zhanliangliang
     * @time: 2023/10/11 10:30
     */
    @GetMapping("/role/single/{roleId}")
    public R<SysRole> getRoleById(@PathVariable("roleId") Long roleId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 根据域账号更新企业微信账号
     *
     * @param sysUser 用户对象
     * @param source  来源
     * @return: com.ruoyi.common.core.domain.R<java.lang.Integer>
     * @author: zhanliangliang
     * @time: 2025/4/2 17:50
     */
    @PutMapping("/user/updateWxIdByUserName")
    public R<Integer> updateWxIdByUserName(@RequestBody SysUser sysUser, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getUserBySuggest
     * @Description: 根据建议值查询用户信息
     * @Author: yangmingrui
     * @Date: 2025/5/15 16:06
     * @param: term
     * @param: source
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.SysUser>>
     */
    @GetMapping("/user/info/suggest/{term}")
    R<List<SysUser>> getUserBySuggest(@PathVariable("term") String term, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

}

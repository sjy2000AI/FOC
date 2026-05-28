package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.SysUser;

import java.util.List;

/**
 * 用户 业务层
 *
 * @author ruoyi
 */
public interface ISysUserService {
    /**
     * 根据条件分页查询用户列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public List<SysUser> selectUserList(SysUser user);

    /**
     * 根据条件分页查询已分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    List<SysUser> selectAllocatedList(SysUser user);

    /**
     * 根据HR工号查询用户信息
     *
     * @param hrIds HR工号
     * @return: java.util.List<com.ruoyi.system.api.domain.SysUser>
     * @author: zhanliangliang
     * @time: 2024/3/27 16:09
     */
    List<SysUser> selectUserByHrId(List<String> hrIds);

    /**
     * 根据域账号查询用户信息
     *
     * @param adAccounts 域账号
     * @return: java.util.List<com.ruoyi.system.api.domain.SysUser>
     * @author: zhouming
     * @time: 2025年1月7日 13:42
     */
    List<SysUser> selectUserByAd(List<String> adAccounts);

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    List<SysUser> selectUnallocatedList(SysUser user);

    /**
     * 通过用户名查询用户
     *
     * @param userName 域账号
     * @return 用户对象信息
     */
    SysUser selectUserByUserName(String userName);

    /**
     * 根据username（域账号）查询用户信息，不包括权限和角色信息
     *
     * @param userName 域账号
     * @return: com.ruoyi.system.api.domain.SysUser
     * @author: zhanliangliang
     * @time: 2024/3/27 9:42
     */
    SysUser selectUserInfoByUserName(String userName);

    /**
     * 按公司,员工号,域账号,员工名称获取公司下的员工主数据
     *
     * @param: user
     * @return:
     * @author: guof
     * @time: 2024年4月21日18:49:20
     */
    List<SysUser> selectUserInfo(SysUser user);

    /**
     * 按员工号,域账号,员工名称获取员工主数据
     *
     * @param suggestValue
     * @return List<SysUser> 员工主数据
     * @author zhoum
     * @dat: 2024年4月21日18:49:20
     */
    List<SysUser> selectUserInfo(String suggestValue);

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    public SysUser selectUserById(Long userId);

    /**
     * 根据用户ID查询用户所属角色组
     *
     * @param userName 用户名
     * @return 结果
     */
    public String selectUserRoleGroup(String userName);

    /**
     * 根据用户ID查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    public String selectUserPostGroup(String userName);

    /**
     * 校验用户名称是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    public boolean checkUserNameUnique(SysUser user);

    /**
     * 校验手机号码是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    public boolean checkPhoneUnique(SysUser user);

    /**
     * 校验email是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    public boolean checkEmailUnique(SysUser user);

    /**
     * 校验用户是否允许操作
     *
     * @param user 用户信息
     */
    public void checkUserAllowed(SysUser user);

    /**
     * 校验用户是否有数据权限
     *
     * @param userId 用户id
     */
    public void checkUserDataScope(Long userId);

    /**
     * 新增用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int insertUser(SysUser user);

    /**
     * 批量插入用户
     *
     * @param sysUsers
     * @return int
     * @author zhanliangliang
     * @date 2023/9/22 15:45
     */
    public int insertUserBatch(List<SysUser> sysUsers);

    /**
     * 注册用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public boolean registerUser(SysUser user);

    /**
     * 修改用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUser(SysUser user);

    /**
     * 批量更新域账号
     *
     * @param users
     * @return int
     * @author zhanliangliang
     * @date 2023/9/22 15:46
     */
    public int updateUserLdapBatch(List<SysUser> users);

    /**
     * 用户授权角色
     *
     * @param userId  用户ID
     * @param roleIds 角色组
     */
    public void insertUserAuth(Long userId, Long[] roleIds);

    /**
     * 修改用户状态
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUserStatus(SysUser user);

    /**
     * 修改用户基本信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUserProfile(SysUser user);

    /**
     * 修改用户头像
     *
     * @param userName 用户名
     * @param avatar   头像地址
     * @return 结果
     */
    public boolean updateUserAvatar(String userName, String avatar);

    /**
     * 重置用户密码
     *
     * @param user 用户信息
     * @return 结果
     */
    public int resetPwd(SysUser user);

    /**
     * 重置用户密码
     *
     * @param userName 用户名
     * @param password 密码
     * @return 结果
     */
    public int resetUserPwd(String userName, String password);

    /**
     * 通过用户ID删除用户
     *
     * @param userId 用户ID
     * @return 结果
     */
    public int deleteUserById(Long userId);

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    public int deleteUserByIds(Long[] userIds);

    /**
     * 导入用户数据
     *
     * @param userList        用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    public String importUser(List<SysUser> userList, Boolean isUpdateSupport, String operName);

    /**
     * 同步AD账号的批量新增或者更新
     *
     * @param sysUsers
     * @return: void
     * @author: zhanliangliang
     * @time: 2023/12/12 10:56
     */
    int saveOrUpdateLdapBatch(List<SysUser> sysUsers);

    /**
     * 根据企业微信账号查询用户信息
     *
     * @param wxUserId 企业微信账号
     * @return: com.ruoyi.system.api.domain.SysUser
     * @author: zhanliangliang
     * @time: 2024/7/25 10:37
     */
    SysUser selectUserByWxUserId(String wxUserId);


    /**
     * 批量新增或者更新IAM推送的用户
     *
     * @param sysUsers 用户信息
     * @return: int
     * @author: zhoum
     * @time: 2024年10月15日 15:17
     */
    int saveOrUpdateBatchIamUser(List<SysUser> sysUsers);

    /**
     * 修改用户企业微信号
     *
     * @param user 用户信息
     * @return 结果
     */
    int updateUserWxId(SysUser user);

    /**
     * 根据域账号更新企业微信账号
     *
     * @param sysUser user对象
     * @return: int
     * @author: zhanliangliang
     * @time: 2025/4/2 17:13
     */
    int updateWxIdByUserName(SysUser sysUser);

    /**
     * 根据用户ID查询用户信息
     *
     * @param userIds 用户id
     * @return: com.ruoyi.system.api.domain.SysUser
     * @author: zhanliangliang
     * @time: 2025/4/2 17:13
     */
    List<SysUser> selectUserByIds(List<Long> userIds);

    /**
     * 根据用户域账号或姓名模糊查询用户
     *
     * @param userNameOrNickName 用户名或昵称
     * @return: java.util.List<com.ruoyi.system.api.domain.SysUser>
     * @author: zhanliangliang
     * @time: 2026-2-11 17:10:18
     */
    List<SysUser> selectUser(String userNameOrNickName);
}

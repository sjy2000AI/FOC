package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.SysUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户表 数据层
 *
 * @author ruoyi
 */
public interface SysUserMapper extends BaseMapper<SysUser> {
    /**
     * 根据条件分页查询用户列表
     *
     * @param sysUser 用户信息
     * @return 用户信息集合信息
     */
    public List<SysUser> selectUserList(SysUser sysUser);

    /**
     * 根据条件分页查询已配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public List<SysUser> selectAllocatedList(SysUser user);

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public List<SysUser> selectUnallocatedList(SysUser user);

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    public SysUser selectUserByUserName(String userName);

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    public SysUser selectUserById(Long userId);

    /**
     * 新增用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int insertUser(SysUser user);

    /**
     * 批量新增或者更新方法
     *
     * @param users 用户信息
     * @return: int
     * @author: zhanliangliang
     * @time: 2023/12/12 10:50
     */
    public int saveOrUpdateBatch(List<SysUser> users);

    /**
     * 批量新增用户信息
     *
     * @param users 用户信息集合
     * @return int
     * @author zhanliangliang
     * @date 2023/9/22 15:02
     */
    public int insertUserBatch(List<SysUser> users);

    /**
     * 修改用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUser(SysUser user);

    /**
     * @param users 用户信息
     * @return int
     * @description 批量更新域账号和用户状态
     * @author zhanliangliang
     * @date 2023/9/22 15:08
     */
    public int updateUserLdapBatch(List<SysUser> users);

    /**
     * 修改用户头像
     *
     * @param userName 用户名
     * @param avatar   头像地址
     * @return 结果
     */
    public int updateUserAvatar(@Param("userName") String userName, @Param("avatar") String avatar);

    /**
     * 重置用户密码
     *
     * @param userName 用户名
     * @param password 密码
     * @return 结果
     */
    public int resetUserPwd(@Param("userName") String userName, @Param("password") String password);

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
     * 校验用户名称是否唯一
     *
     * @param userName 用户名称
     * @return 结果
     */
    public SysUser checkUserNameUnique(String userName);

    /**
     * 校验手机号码是否唯一
     *
     * @param phonenumber 手机号码
     * @return 结果
     */
    public SysUser checkPhoneUnique(String phonenumber);

    /**
     * 校验email是否唯一
     *
     * @param email 用户邮箱
     * @return 结果
     */
    public SysUser checkEmailUnique(String email);

    SysUser selectUserInfoByUserName(String userName);

    List<SysUser> selectUserByHrId(List<String> hrIds);

    List<SysUser> selectUserByAd(List<String> adAccounts);

    /**
     * 按公司,员工号,域账号,员工名称获取公司下的员工主数据
     *
     * @param user 用户信息
     * @return:
     */
    List<SysUser> selectUserInfo(SysUser user);

    /**
     * 根据企业微信账号查询员工信息
     *
     * @param wxUserId 企业微信账号
     * @return: com.ruoyi.system.api.domain.SysUser
     * @author: zhanliangliang
     * @time: 2024/7/25 10:39
     */
    SysUser selectUserByWxUserId(String wxUserId);

    /**
     * 批量新增或者更新IAM推送的用户
     *
     * @param users 用户信息
     * @return: int
     * @author: zhoum
     * @time: 2024年10月15日 15:17
     */
    int saveOrUpdateBatchIamUser(List<SysUser> users);

    /**
     * 更新用户企业微信号
     *
     * @param user 用户信息
     * @return 结果
     */
    int updateUserWxId(SysUser user);

    int updateWxIdByUserName(SysUser sysUser);

    /**
     * 按员工ID获取员工信息
     *
     * @param userIds 员工ID
     * @return: java.util.List<com.ruoyi.system.api.domain.SysUser>
     * @author: zhanliangliang
     * @time: 2024/7/25 10:39
     */
    List<SysUser> selectUserByIds(List<Long> userIds);
}

package cn.wilmar.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import com.ruoyi.system.api.domain.fop.FopSysUserInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户表 数据层
 *
 * @author ruoyi
 */
public interface SysUserMapper extends BaseMapper<FopSysUser>
{
    /**
     * 根据条件分页查询用户列表
     *
     * @param sysUser 用户信息
     * @return 用户信息集合信息
     */
    public List<FopSysUser> selectUserList(FopSysUser sysUser);

    /**
     * 根据条件分页查询已配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public List<FopSysUser> selectAllocatedList(FopSysUser user);

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    public List<FopSysUser> selectUnallocatedList(FopSysUser user);

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    public FopSysUser selectUserByUserName(String userName);

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    public FopSysUser selectUserByNoPasswordUserName(String userName);

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    public FopSysUser selectUserById(Long userId);

    /**
     * 新增用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int insertUser(FopSysUser user);

    /**
     * 修改用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    public int updateUser(FopSysUser user);

    /**
     * 修改用户头像
     *
     * @param userName 用户名
     * @param avatar 头像地址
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
    public FopSysUser checkUserNameUnique(String userName);

    /**
     * 校验手机号码是否唯一
     *
     * @param phonenumber 手机号码
     * @return 结果
     */
    public FopSysUser checkPhoneUnique(String phonenumber);

    /**
     * 校验email是否唯一
     *
     * @param email 用户邮箱
     * @return 结果
     */
    public FopSysUser checkEmailUnique(String email);

    /**
     * 校验usercode是否唯一
     *
     * @param usercode 用户
     * @return 结果
     */
    public FopSysUser checkUserCodeUnique(String userCode);

    public int updateBatchServiceTime();

    public FopSysUser selectNicknameByName(String userName);

    FopSysUser selectUserByUserCode(String usercode);

    FopSysUser selectUserByNickName(String nickName);

    FopSysUser findByNickNameDe(String nickName);

    FopSysUser selectUserByNickNameFlag(String nickName);

    List<FopSysUser> queUserList();

    List<FopSysUser> queUserListCom();

    void addFile(FopSysUserInfo userInfo);

    List<FopSysUserInfo> getFiles(Long userId);

    void delFile(String id);

    FopSysUser selectMydeptByUserId(Long userId);

    List<FopSysUser> selectUserByAd(List<String> subAds);

    int saveOrUpdateBatchIamUser(List<FopSysUser> sysUsers);
}

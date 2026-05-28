package cn.wilmar.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.system.domain.*;
import cn.wilmar.system.mapper.*;
import cn.wilmar.system.service.ISysConfigService;
import cn.wilmar.system.service.ISysPostService;
import cn.wilmar.system.service.ISysUserService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.bean.BeanValidators;
import com.ruoyi.common.core.utils.http.HttpMuleUtil;
import com.ruoyi.common.datascope.annotation.DataScope;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.domain.fop.FopSysDept;
import com.ruoyi.system.api.domain.fop.FopSysRole;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import com.ruoyi.system.api.domain.fop.FopSysUserInfo;
import org.apache.commons.codec.digest.DigestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.Validator;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户 业务层处理
 *
 * @author ruoyi
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, FopSysUser>
        implements ISysUserService
{
    @Value("${cca.url}")
    private  String ccaUrl;

    @Value("${cca.clientId}")
    private  String clientId;

    @Value("${cca.clientSecret}")
    private  String clientSecret;

    private static final Logger log = LoggerFactory.getLogger(SysUserServiceImpl.class);

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysPostMapper postMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysUserPostMapper userPostMapper;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    protected Validator validator;

    @Autowired
    private SysDeptMapper deptMapper;

    @Autowired
    private ISysPostService postService;


    /**
     * 根据条件分页查询用户列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Slave
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<FopSysUser> selectUserList(FopSysUser user)
    {
        List<FopSysUser> fopSysUsers = userMapper.selectUserList(user);
        for (FopSysUser fopSysUser : fopSysUsers) {
            List<String> ids = userPostMapper.selectUserId(fopSysUser.getUserId());
            if (ids.size()!=0) {
                List<SysPost> vo = postMapper.selectPostListByUserIds(ids);
                fopSysUser.setMyLevel(CollectionUtils.isEmpty(vo) ? "" : vo.get(0).getPostName());
            }
        }
        return fopSysUsers;
    }

    /**
     * 根据条件分页查询已分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Slave
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<FopSysUser> selectAllocatedList(FopSysUser user)
    {
        return userMapper.selectAllocatedList(user);
    }

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    @Slave
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<FopSysUser> selectUnallocatedList(FopSysUser user)    {
        return userMapper.selectUnallocatedList(user);
    }

    /**
     * 装配roleStr 和 postStr
     * @author kongjie
     */
    @Slave
    public FopSysUser setRolePostStrs(FopSysUser user){
        List<Long> postIds = postService.selectPostListByUserId(user.getUserId());
        String postStr = "";
        for (Long postId : postIds){
            postStr += postService.selectPostById(postId).getPostName()+" ";
        }
        user.setPostStr(postStr);
        return user;
    }

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    @Slave
    @Override
    public FopSysUser selectUserByUserName(String userName)
    {
        return setRolePostStrs(userMapper.selectUserByUserName(userName));
    }

    /**
     * 通过用户名查询用户（无密码）
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    @Slave
    @Override
    public FopSysUser selectUserByNoPasswordUserName(String userName)
    {
        return setRolePostStrs(userMapper.selectUserByNoPasswordUserName(userName));
    }

    /**
     * 通过用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    @Slave
    @Override
    public FopSysUser selectUserById(Long userId)
    {
        return setRolePostStrs(userMapper.selectUserById(userId));
    }

    /**
     * 查询用户所属角色组
     *
     * @param userName 用户名
     * @return 结果
     */
    @Slave
    @Override
    public String selectUserRoleGroup(String userName)
    {
        List<FopSysRole> list = roleMapper.selectRolesByUserName(userName);
        if (CollectionUtils.isEmpty(list))
        {
            return StringUtils.EMPTY;
        }
        return list.stream().map(FopSysRole::getRoleName).collect(Collectors.joining(","));
    }

    /**
     * 查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    @Slave
    @Override
    public String selectUserPostGroup(String userName)
    {
        List<SysPost> list = postMapper.selectPostsByUserName(userName);
        if (CollectionUtils.isEmpty(list))
        {
            return StringUtils.EMPTY;
        }
        return list.stream().map(SysPost::getPostName).collect(Collectors.joining(","));
    }

    /**
     * 校验用户名称是否唯一
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean checkUserNameUnique(FopSysUser user)
    {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        FopSysUser info = userMapper.checkUserNameUnique(user.getUserName());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验手机号码是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public boolean checkPhoneUnique(FopSysUser user)
    {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        FopSysUser info = userMapper.checkPhoneUnique(user.getPhonenumber());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验员工号是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public boolean checkCodeUnique(FopSysUser user)
    {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        FopSysUser info = userMapper.checkUserCodeUnique(user.getUserCode());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验email是否唯一
     *
     * @param user 用户信息
     * @return
     */
    @Override
    public boolean checkEmailUnique(FopSysUser user)
    {
        Long userId = StringUtils.isNull(user.getUserId()) ? -1L : user.getUserId();
        FopSysUser info = userMapper.checkEmailUnique(user.getEmail());
        if (StringUtils.isNotNull(info) && info.getUserId().longValue() != userId.longValue())
        {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验用户是否允许操作
     *
     * @param user 用户信息
     */
    @Override
    public void checkUserAllowed(FopSysUser user)
    {
        if (StringUtils.isNotNull(user.getUserId()) && user.isAdmin())
        {
            throw new ServiceException("不允许操作超级管理员用户");
        }
    }

    /**
     * 校验用户是否有数据权限
     *
     * @param userId 用户id
     */
    @Override
    public void checkUserDataScope(Long userId)
    {
        if (!FopSysUser.isAdmin(FopSecurityUtils.getUserId()))
        {
            FopSysUser user = new FopSysUser();
            user.setUserId(userId);
            List<FopSysUser> users = SpringUtils.getAopProxy(this).selectUserList(user);
            if (StringUtils.isEmpty(users))
            {
                throw new ServiceException("没有权限访问用户数据！");
            }
        }
    }

    /**
     * 新增保存用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertUser(FopSysUser user)
    {
        /**
         * 插入用户之前进行的业务逻辑处理
         */
        //1.处理部门信息
        FopSysDept dept = deptMapper.selectDeptById(user.getDeptId());
        if ("z".equals(dept.getTag())){ //组级别
            user.setMyTeam(dept.getDeptName()); //设置我的组
            FopSysDept parent = deptMapper.selectDeptById(dept.getParentId());
            user.setMyDept(parent.getDeptName());  //设置我的部门
            FopSysDept company = deptMapper.selectDeptById(parent.getParentId());
            user.setMyCompany(company.getDeptName());  //设置我的公司
        }
        else if("b".equals(dept.getTag())) {    //“部门”级别
            user.setMyDept(dept.getDeptName()); //设置我的部门
            FopSysDept company = deptMapper.selectDeptById(dept.getParentId());
            user.setMyCompany(company.getDeptName());   //设置我的公司
        }
        else if("g".equals(dept.getTag())){ //"公司"级别
            user.setMyCompany(dept.getDeptName());  //设置我的公司
        }
        else{
            //do nothing
        }

        // 新增用户信息
        int rows = userMapper.insertUser(user);
        // 新增用户岗位关联
        insertUserPost(user);
        // 新增用户与角色管理
        insertUserRole(user);
        // 判断是否有审核岗，有的话把名字推过去，且标签为1

        return rows;
    }

    /**
     * 注册用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean registerUser(FopSysUser user)
    {
        return userMapper.insertUser(user) > 0;
    }

    /**
     * 修改保存用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateUser(FopSysUser user)
    {
        /**
         * 插入用户之前进行的业务逻辑处理
         */
        //1.处理部门信息
        FopSysDept dept = deptMapper.selectDeptById(user.getDeptId());
        if ("z".equals(dept.getTag())){ //组级别
            user.setMyTeam(dept.getDeptName()); //设置我的组
            FopSysDept parent = deptMapper.selectDeptById(dept.getParentId());
            user.setMyDept(parent.getDeptName());  //设置我的部门
            FopSysDept company = deptMapper.selectDeptById(parent.getParentId());
            user.setMyCompany(company.getDeptName());  //设置我的公司
        }
        else if("b".equals(dept.getTag())) {    //“部门”级别
            user.setMyDept(dept.getDeptName()); //设置我的部门
            FopSysDept company = deptMapper.selectDeptById(dept.getParentId());
            user.setMyCompany(company.getDeptName());   //设置我的公司
        }
        else if("g".equals(dept.getTag())){ //"公司"级别
            user.setMyCompany(dept.getDeptName());  //设置我的公司
        }
        else{
            //do nothing
        }

        Long userId = user.getUserId();
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 新增用户与角色管理
        insertUserRole(user);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPostByUserId(userId);
        // 新增用户与岗位管理
        insertUserPost(user);
        return userMapper.updateUser(user);
    }

    /**
     * 用户授权角色
     *
     * @param userId 用户ID
     * @param roleIds 角色组
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertUserAuth(Long userId, Long[] roleIds)
    {
        userRoleMapper.deleteUserRoleByUserId(userId);
        insertUserRole(userId, roleIds);
    }

    /**
     * 修改用户状态
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserStatus(FopSysUser user)
    {
        return userMapper.updateUser(user);
    }

    /**
     * 修改用户基本信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int updateUserProfile(FopSysUser user)
    {
        /**
         * 插入用户之前进行的业务逻辑处理
         */
        //1.处理部门信息
        FopSysDept dept = deptMapper.selectDeptById(user.getDeptId());
        if ("z".equals(dept.getTag())){ //组级别
            user.setMyTeam(dept.getDeptName()); //设置我的组
            FopSysDept parent = deptMapper.selectDeptById(dept.getParentId());
            user.setMyDept(parent.getDeptName());  //设置我的部门
            FopSysDept company = deptMapper.selectDeptById(parent.getParentId());
            user.setMyCompany(company.getDeptName());  //设置我的公司
        }
        else if("b".equals(dept.getTag())) {    //“部门”级别
            user.setMyDept(dept.getDeptName()); //设置我的部门
            FopSysDept company = deptMapper.selectDeptById(dept.getParentId());
            user.setMyCompany(company.getDeptName());   //设置我的公司
        }
        else if("g".equals(dept.getTag())){ //"公司"级别
            user.setMyCompany(dept.getDeptName());  //设置我的公司
        }
        else{
            //do nothing
        }

        return userMapper.updateUser(user);
    }

    /**
     * 修改用户头像
     *
     * @param userName 用户名
     * @param avatar 头像地址
     * @return 结果
     */
    @Override
    public boolean updateUserAvatar(String userName, String avatar)
    {
        return userMapper.updateUserAvatar(userName, avatar) > 0;
    }

    /**
     * 重置用户密码
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public int resetPwd(FopSysUser user)
    {
        return userMapper.updateUser(user);
    }

    /**
     * 重置用户密码
     *
     * @param userName 用户名
     * @param password 密码
     * @return 结果
     */
    @Override
    public int resetUserPwd(String userName, String password)
    {
        return userMapper.resetUserPwd(userName, password);
    }

    /**
     * 新增用户角色信息
     *
     * @param user 用户对象
     */
    public void insertUserRole(FopSysUser user)
    {
        this.insertUserRole(user.getUserId(), user.getRoleIds());
    }

    /**
     * 新增用户岗位信息
     *
     * @param user 用户对象
     */
    public void insertUserPost(FopSysUser user)
    {
        Long[] posts = user.getPostIds();
        if (StringUtils.isNotEmpty(posts))
        {
            // 新增用户与岗位管理
            List<SysUserPost> list = new ArrayList<SysUserPost>();
            for (Long postId : posts)
            {
                SysUserPost up = new SysUserPost();
                up.setUserId(user.getUserId());
                up.setPostId(postId);
                list.add(up);
            }
            userPostMapper.batchUserPost(list);
        }
    }

    /**
     * 新增用户角色信息
     *
     * @param userId 用户ID
     * @param roleIds 角色组
     */
    public void insertUserRole(Long userId, Long[] roleIds)
    {
        if (StringUtils.isNotEmpty(roleIds))
        {
            // 新增用户与角色管理
            List<SysUserRole> list = new ArrayList<SysUserRole>();
            for (Long roleId : roleIds)
            {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(userId);
                ur.setRoleId(roleId);
                list.add(ur);
            }
            userRoleMapper.batchUserRole(list);
        }
    }

    /**
     * 通过用户ID删除用户
     *
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUserById(Long userId)
    {
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 删除用户与岗位表
        userPostMapper.deleteUserPostByUserId(userId);
        return userMapper.deleteUserById(userId);
    }

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUserByIds(Long[] userIds)
    {
        for (Long userId : userIds)
        {
            checkUserAllowed(new FopSysUser(userId));
            checkUserDataScope(userId);
        }
        // 删除用户与角色关联
        userRoleMapper.deleteUserRole(userIds);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPost(userIds);
        return userMapper.deleteUserByIds(userIds);
    }

    /**
     * 导入用户数据
     *
     * @param userList 用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importUser(List<FopSysUser> userList, Boolean isUpdateSupport, String operName)
    {
        if (StringUtils.isNull(userList) || userList.size() == 0)
        {
            throw new ServiceException("导入用户数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        String password = configService.selectConfigByKey("sys.user.initPassword");
        for (FopSysUser user : userList)
        {
            try
            {
                // 验证是否存在这个用户
                FopSysUser u = userMapper.selectUserByUserName(user.getUserName());
                if (StringUtils.isNull(u))
                {
                    BeanValidators.validateWithException(validator, user);
                    user.setPassword(FopSecurityUtils.encryptPassword(password));
                    user.setCreateBy(operName);
                    userMapper.insertUser(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 导入成功");
                }
                else if (isUpdateSupport)
                {
                    BeanValidators.validateWithException(validator, user);
                    checkUserAllowed(u);
                    checkUserDataScope(u.getUserId());
                    user.setUserId(u.getUserId());
                    user.setUpdateBy(operName);
                    userMapper.updateUser(user);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "、账号 " + user.getUserName() + " 更新成功");
                }
                else
                {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、账号 " + user.getUserName() + " 已存在");
                }
            }
            catch (Exception e)
            {
                failureNum++;
                String msg = "<br/>" + failureNum + "、账号 " + user.getUserName() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0)
        {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        }
        else
        {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }

    @Override
    public int updateUserServiceTime() {
        //批量更新所有用户的服务时间
        return userMapper.updateBatchServiceTime();
    }

    @Slave
    @Override
    public FopSysUser selectNicknameByName(String userName) {
        return userMapper.selectNicknameByName(userName);
    }

    @Slave
    @Override
    public FopSysUser selectUserByUserCode(String usercode) {
        return userMapper.selectUserByUserCode(usercode);
    }


    @Slave
    @Override
    public FopSysUser selectUserByNickName(String nickName) {
        return userMapper.selectUserByNickName(nickName);
    }

    @Slave
    @Override
    public FopSysUser findByNickNameDe(String nickName) {
        return userMapper.findByNickNameDe(nickName);
    }

    @Slave
    @Override
    public FopSysUser selectUserByNickNameFlag(String nickName) {
        return userMapper.selectUserByNickNameFlag(nickName);
    }


    @Slave
    @Override
    public FopSysUser selectMydeptByUserId(Long userId) {
        return userMapper.selectMydeptByUserId(userId);
    }
    /**
     * 查询用户下拉选项
     * @return
     */
    @Slave
    @Override
    public List<FopSysUser> queUserList() {
        return userMapper.queUserList();
    }

    /**
     * 查询用户下拉选项
     * @return
     */
    @Slave
    @Override
    public List<FopSysUser> queUserListCom() {
        return userMapper.queUserListCom();
    }

    @Slave
    @Override
    public List<FopSysUser> listBatchByUsercode(List<String> usercodes) {
        LambdaQueryWrapper<FopSysUser> userLambdaQueryWrapper = new LambdaQueryWrapper<>();
        userLambdaQueryWrapper.in(FopSysUser::getUserCode, usercodes);
        userLambdaQueryWrapper.eq(FopSysUser::getDelFlag, 0);
        userLambdaQueryWrapper.eq(FopSysUser::getStatus, 0);
        return super.list(userLambdaQueryWrapper);
    }

    @Slave
    @Override
    public List<String> listBatchByMydept(String mydept){
        LambdaQueryWrapper<FopSysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FopSysUser::getMyDept, mydept)
                .eq(FopSysUser::getDelFlag, 0)
                .eq(FopSysUser::getStatus, 0);
        List<FopSysUser> userList = super.list(queryWrapper);
        if (CollectionUtils.isEmpty(userList)) {
            return Collections.emptyList();
        }
        return userList.stream()
                .map(FopSysUser::getUserCode)
                .collect(Collectors.toList());
    }

    @Override
    public void addFile(List<FopSysUserInfo> userInfos) {
        for (FopSysUserInfo userInfo : userInfos) {
            Long userId = SecurityUtils.getUserId();
            userInfo.setUserId(userId);
            userInfo.setUserName(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
            userInfo.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
            userMapper.addFile(userInfo);
        }
    }

    @Override
    public List<FopSysUserInfo> getFiles() {
        Long userId = SecurityUtils.getUserId();
        return userMapper.getFiles(userId);
    }

    @Override
    public void delFile(String id) {
        userMapper.delFile(id);
    }

    /**
     * 根据域账号查询用户信息
     *
     */
    @Override
    public List<FopSysUser> selectUserByAd(List<String> adAccounts) {
        List<FopSysUser> allSysUsers = new ArrayList<>();
        if(CollUtil.isEmpty(adAccounts)){
            return allSysUsers;
        }
        List<List<String>> partition = ListUtil.partition(adAccounts, 1000);
        for(List<String> subAds : partition){
            List<FopSysUser> subSysUsers = userMapper.selectUserByAd(subAds);
            if(CollUtil.isEmpty(subSysUsers)){
                continue;
            }
            allSysUsers.addAll(subSysUsers);
        }
        return allSysUsers;
    }

    @Override
    public int saveOrUpdateBatchIamUser(List<FopSysUser> sysUsers) {
        return userMapper.saveOrUpdateBatchIamUser(sysUsers);
    }

    @Override
    public void sendDates(SendDate sendDate) {
        List<String> userCodes = sendDate.getUsercodes();
        List<syncQRUsers> userList = new ArrayList<>();
        Date time =new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String formattedTime = sdf.format(time);
        for (String userCode : userCodes) {
            FopSysUser sysUser = selectUserByUserCode(userCode);
            syncQRUsers users = new syncQRUsers(
                    sysUser.getUserName(),       // 用户名（若 user 非循环内变量，此处需修正）
                    sysUser.getNickName(),       // 昵称
                    userCode,                 // 从列表中取出的用户编码
                    1,                        // 固定值（根据业务需求调整）
                    FopSecurityUtils.getLoginUser().getSysUser().getUserName(), // 创建人账号
                    FopSecurityUtils.getLoginUser().getSysUser().getNickName(), // 创建人昵称
                    formattedTime             // 格式化时间
            );
            userList.add(users);
        }
        sendUser2CCA(userList);
    }

    @Override
    public void sendDatesDe(SendDate sendDate) {
        List<String> userCodes = sendDate.getUsercodes();
        List<syncQRUsers> userList = new ArrayList<>();
        Date time =new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String formattedTime = sdf.format(time);
        for (String userCode : userCodes) {
            FopSysUser sysUser = selectUserByUserCode(userCode);
            syncQRUsers users = new syncQRUsers(
                    sysUser.getUserName(),       // 用户名（若 user 非循环内变量，此处需修正）
                    sysUser.getNickName(),       // 昵称
                    userCode,                 // 从列表中取出的用户编码
                    0,                        // 固定值（根据业务需求调整）
                    FopSecurityUtils.getLoginUser().getSysUser().getUserName(), // 创建人账号
                    FopSecurityUtils.getLoginUser().getSysUser().getNickName(), // 创建人昵称
                    formattedTime             // 格式化时间
            );
            userList.add(users);
        }
        sendUser2CCA(userList);
    }

    @Override
    public boolean sendUser2CCA(List<syncQRUsers> syncQRUsers) {
        if(syncQRUsers == null || syncQRUsers.size() <= 0) {
            return false;
        }
        String transId = IdUtil.fastUUID();
        try {
            Map<String, Object> rootMap = new HashMap<String, Object>();
            //接口地址
            String timestamp = create_timestamp();
            String nonce = generateRandomNumber();
            Map<String, String> signMap = new HashMap<String, String>();
            signMap.put("clientId", clientId);
            signMap.put("timestamp", timestamp);
            signMap.put("nonce", nonce);
            signMap.put("sign", createSign(timestamp, nonce));
            rootMap.put("sign", signMap);
            rootMap.put("users", syncQRUsers);
            String jsonStr = JSON.toJSONString(rootMap);
            log.info("推送用户",syncQRUsers);
            log.info("同步扫码用户到云证通,transId: " + transId + ",In: " + jsonStr);
            //配置Header（header信息、自定义header）
            Map<String, String> header = new HashMap<>();
            header.put(MuleHeaderContants.SOURCE_SYS_ID, "FOC");
            header.put(MuleHeaderContants.TARGET_SYS_ID, "CCA");
            header.put(MuleHeaderContants.TRANS_ID, transId);
            header.put(MuleHeaderContants.SERVICE_NAME, "user");
            //配置请求参数
            String respData = HttpMuleUtil.doPost(ccaUrl,jsonStr,header);
            log.info("同步扫码用户结果,transId: " + transId + ",Out: " + respData);
            //解析结果
            BaseResp<?> baseResp = JSONObject.toJavaObject(JSONObject.parseObject(respData), BaseResp.class);
            if(baseResp != null && baseResp.getCode() == 200) {
                return true;
            }
        } catch (Exception e) {
            String message = "同步扫码用户到云证通异常,transId: " + transId;
            log.error(message + ", " + e.getMessage());
        }
        return false;
    }

    public  String generateRandomNumber() {
        Random random = new Random();
        // 生成 1000 到 9999 之间的随机数
        int randomNumber = random.nextInt(9000) + 1000;
        return String.valueOf(randomNumber);
    }

    public  String create_timestamp() {
        return Long.toString(System.currentTimeMillis()/1000);
    }

    public String createSign(String timestamp, String nonce) {
        StringJoiner signJoiner = new StringJoiner("");
        signJoiner.add(clientId);
        signJoiner.add(clientSecret);
        signJoiner.add(timestamp);
        signJoiner.add(nonce);
        return DigestUtils.md5Hex(signJoiner.toString());
    }
}

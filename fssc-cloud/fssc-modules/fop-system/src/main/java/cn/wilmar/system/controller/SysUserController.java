package cn.wilmar.system.controller;

import cn.wilmar.system.domain.SendDate;
import cn.wilmar.system.domain.SysUserPost;
import cn.wilmar.system.service.*;
import cn.wilmar.system.util.WuxSystemUtils;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.InnerAuth;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import cn.wilmar.api.fop.work.RemoteFopWorkService;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.domain.fop.FopSysDept;
import com.ruoyi.system.api.domain.fop.FopSysRole;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import com.ruoyi.system.api.model.LoginUser;
import com.ruoyi.system.api.model.fop.FopLoginUser;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户信息
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/user")
public class SysUserController extends BaseController
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private ISysDeptService deptService;

    @Autowired
    private ISysPostService postService;

    @Autowired
    private ISysPermissionService permissionService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private ISysNoticeService noticeService;

    @Autowired
    @Resource
    private RemoteFopWorkService remoteFopWorkService;




    /**
     *  通过用户id获取 roleGroup 和 postGroup
     */
    @GetMapping("/group/{username}")
    public AjaxResult getGroups(@PathVariable("username") String username) {
        AjaxResult ajax = AjaxResult.success();
        ajax.put("roleGroup", userService.selectUserRoleGroup(username));
        ajax.put("postGroup", userService.selectUserPostGroup(username));
        return ajax;
    }

    @ApiOperation("获取所有用户")
    @GetMapping("/allUsers")
    public AjaxResult getAllUsers(){

        return AjaxResult.success(userService.queUserList());
    }

    /**
     * 获取用户列表
     */
    @RequiresPermissions("system:user:list")
    @GetMapping("/list")
    public TableDataInfo list(FopSysUser user)
    {
        startPage();
        List<FopSysUser> list = userService.selectUserList(user);
        return getDataTable(list);
    }

    /**
     * 用户列表选择
     * @return
     */
    @GetMapping("/seletUserli")
    public R<List<FopSysUser>> seletUserli() {
        List<FopSysUser> li = userService.queUserList();
        for (FopSysUser fopSysUser : li) {
            if (StringUtils.isEmpty(fopSysUser.getUserCode())){
                fopSysUser.setUserCode("-");
            }
        }
        return R.ok(li);
    }

    @GetMapping("/seletUserCompany")
    public R<List<FopSysUser>> seletUserCompany() {
        List<FopSysUser> li = userService.queUserListCom();
        for (FopSysUser fopSysUser : li) {
            if (StringUtils.isEmpty(fopSysUser.getUserCode())){
                fopSysUser.setUserCode("-");
            }
        }
        return R.ok(li);
    }

    /**
     * 根据userCodeList批量查询User（in查询）
     */
    @PostMapping("/list/batch/usercode")
    public R<List<FopSysUser>> listBatchByUsercode(@RequestBody List<String> usercodes){
        return R.ok(userService.listBatchByUsercode(usercodes));
    }

    @PostMapping("/list/batch/mydept")
    public R<List<String>> getUserByMydept(@RequestBody String mydept){
        return R.ok(userService.listBatchByMydept(mydept));
    }


    /**
     * 根据username查询用户信息
     * @author KongJie
     */
    @GetMapping("/get/{username}")
    public AjaxResult getByUsername(@PathVariable("username") String username){
        FopSysUser user = userService.selectUserByUserName(username);
        String role = userService.selectUserRoleGroup(username);
        String post = userService.selectUserPostGroup(username);
        user.setRoleStr(role);
        user.setPostStr(post);
        return AjaxResult.success(user);
    }

    /**
     * 根据usercode查询用户信息
     * @author KongJie
     */
    @GetMapping("/usercode/{usercode}")
    public R<FopSysUser> getUserByUserCode(@PathVariable("usercode") String usercode){
        FopSysUser user = userService.selectUserByUserCode(usercode);
        return R.ok(user);
    }

    @Log(title = "用户管理", businessType = BusinessType.EXPORT)
    @RequiresPermissions("system:user:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, FopSysUser user)
    {
        List<FopSysUser> list = userService.selectUserList(user);
        ExcelUtil<FopSysUser> util = new ExcelUtil<FopSysUser>(FopSysUser.class);
        util.exportExcel(response, list, "用户数据");
    }

    @Log(title = "用户管理", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:user:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FopSysUser> util = new ExcelUtil<FopSysUser>(FopSysUser.class);
        List<FopSysUser> userList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = userService.importUser(userList, updateSupport, operName);
        return success(message);
    }

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FopSysUser> util = new ExcelUtil<FopSysUser>(FopSysUser.class);
        util.importTemplateExcel(response, "用户数据");
    }

    /**
     * 获取当前用户信息
     */
    @InnerAuth
    @GetMapping("/info/{username}")
    public R<FopLoginUser> info(@PathVariable("username") String username)
    {
        FopSysUser sysUser = userService.selectUserByUserName(username);
        if (StringUtils.isNull(sysUser))
        {
            return R.fail("用户名或密码错误");
        }
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(sysUser);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(sysUser);
        FopLoginUser sysUserVo = new FopLoginUser();
        sysUserVo.setSysUser(sysUser);
        sysUserVo.setRoles(roles);
        sysUserVo.setPermissions(permissions);
        return R.ok(sysUserVo);
    }

    /**
     * 获取当前用户信息(remote)
     */
    @InnerAuth
    @GetMapping("/info/remote/{username}")
    public R<LoginUser> remoteInfo(@PathVariable("username") String username)
    {
        //获得fopUser信息
        FopSysUser wuxSysUser = userService.selectUserByUserName(username);
        if (StringUtils.isNull(wuxSysUser))
        {
            return R.fail("用户名或密码错误");
        }
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(wuxSysUser);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(wuxSysUser);
        //封装LoginUser对象
        LoginUser loginUser = new LoginUser();

        //将WuxUser转换给fsscUser
        SysUser sysUser = WuxSystemUtils.parseWuxUser2SysUser(wuxSysUser);

        loginUser.setSysUser(sysUser);
        loginUser.setRoles(roles);
        loginUser.setPermissions(permissions);
        return R.ok(loginUser);
    }

    /**
     * 注册用户信息
     */
    @InnerAuth
    @PostMapping("/register")
    public R<Boolean> register(@RequestBody FopSysUser sysUser)
    {
        String username = sysUser.getUserName();
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser"))))
        {
            return R.fail("当前系统没有开启注册功能！");
        }
        if (!userService.checkUserNameUnique(sysUser))
        {
            return R.fail("保存用户'" + username + "'失败，注册账号已存在");
        }
        return R.ok(userService.registerUser(sysUser));
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping("getInfo")
    public AjaxResult getInfo()
    {
        //用username来从fop-cloud库中取数据
        String username = FopSecurityUtils.getUsername();
        FopSysUser user = userService.selectUserByUserName(username);
        if (user != null) {
            // 角色集合
            Set<String> roles = permissionService.getRolePermission(user);
            // 权限集合
            Set<String> permissions = permissionService.getMenuPermission(user);
            AjaxResult ajax = AjaxResult.success();
            ajax.put("user", user);
            ajax.put("roles", roles);
            ajax.put("permissions", permissions);
            Integer num = noticeService.getNumRead();
            ajax.put("num", num);
            return ajax;
        }
        else{   //CAS中存在，fop中不存在
            return AjaxResult.error("当前用户不在财务运营中心");
        }
    }

    /**
     * 根据用户编号获取详细信息
     */
    @GetMapping(value = { "/", "/{userId}" })
    public AjaxResult getInfo(@PathVariable(value = "userId", required = false) Long userId)
    {
        userService.checkUserDataScope(userId);
        AjaxResult ajax = AjaxResult.success();
        List<FopSysRole> roles = roleService.selectRoleAll();
        ajax.put("roles", FopSysUser.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        ajax.put("posts", postService.selectPostAll());
        if (StringUtils.isNotNull(userId))
        {
            FopSysUser sysUser = userService.selectUserById(userId);
            ajax.put(AjaxResult.DATA_TAG, sysUser);
            ajax.put("postIds", postService.selectPostListByUserId(userId));
            ajax.put("roleIds", sysUser.getRoles().stream().map(FopSysRole::getRoleId).collect(Collectors.toList()));
        }
        return ajax;
    }

    /**
     * 新增用户
     */
    @RequiresPermissions("system:user:add")
    @Log(title = "用户管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody FopSysUser user)
    {
        if (!userService.checkUserNameUnique(user))
        {
            return error("新增用户'" + user.getUserName() + "'失败，登录账号已存在");
        }
        else if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(user))
        {
            return error("新增用户'" + user.getUserName() + "'失败，手机号码已存在");
        }
        else if(StringUtils.isNotEmpty(user.getUserCode()) && !userService.checkCodeUnique(user))
        {
            return error("新增用户'" + user.getUserCode() + "'失败，员工号已存在");
        }
        user.setCreateBy(FopSecurityUtils.getUsername());
        user.setPassword(FopSecurityUtils.encryptPassword(user.getPassword()));
        return toAjax(userService.insertUser(user));
    }

    /**
     * 修改用户
     */
    @RequiresPermissions("system:user:edit")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody FopSysUser user)
    {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        if (!userService.checkUserNameUnique(user))
        {
            return error("修改用户'" + user.getUserName() + "'失败，登录账号已存在");
        }
        else if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(user))
        {
            return error("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
        }
        else if(StringUtils.isNotEmpty(user.getUserCode()) && !userService.checkCodeUnique(user))
        {
            return error("修改用户'" + user.getUserCode() + "'失败，员工号已存在");
        }
        user.setUpdateBy(FopSecurityUtils.getUsername());
        return toAjax(userService.updateUser(user));
    }

    /**
     * 删除用户
     */
    @RequiresPermissions("system:user:remove")
    @Log(title = "用户管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{userIds}")
    public AjaxResult remove(@PathVariable Long[] userIds)
    {
        if (ArrayUtils.contains(userIds, FopSecurityUtils.getUserId()))
        {
            return error("当前用户不能删除");
        }
        return toAjax(userService.deleteUserByIds(userIds));
    }

    /**
     * 重置密码
     */
    @RequiresPermissions("system:user:edit")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/resetPwd")
    public AjaxResult resetPwd(@RequestBody FopSysUser user)
    {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        user.setPassword(FopSecurityUtils.encryptPassword(user.getPassword()));
        user.setUpdateBy(FopSecurityUtils.getUsername());
        return toAjax(userService.resetPwd(user));
    }

    /**
     * 状态修改
     */
    @RequiresPermissions("system:user:edit")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody FopSysUser user)
    {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        user.setUpdateBy(FopSecurityUtils.getUsername());
        return toAjax(userService.updateUserStatus(user));
    }

    /**
     * 根据用户编号获取授权角色
     */
    @RequiresPermissions("system:user:query")
    @GetMapping("/authRole/{userId}")
    public AjaxResult authRole(@PathVariable("userId") Long userId)
    {
        AjaxResult ajax = AjaxResult.success();
        FopSysUser user = userService.selectUserById(userId);
        List<FopSysRole> roles = roleService.selectRolesByUserId(userId);
        ajax.put("user", user);
        ajax.put("roles", FopSysUser.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        return ajax;
    }

    /**
     * 用户授权角色
     */
    @RequiresPermissions("system:user:edit")
    @Log(title = "用户管理", businessType = BusinessType.GRANT)
    @PutMapping("/authRole")
    public AjaxResult insertAuthRole(Long userId, Long[] roleIds)
    {
        userService.checkUserDataScope(userId);
        userService.insertUserAuth(userId, roleIds);
        return success();
    }

    /**
     * 获取部门树列表
     */
    @GetMapping("/deptTree")
    public AjaxResult deptTree(FopSysDept dept)
    {
        return success(deptService.selectDeptTreeList(dept));
    }

    /**
     * 获取会议待办部门树列表
     */
    @GetMapping("/deptTreeMeeting")
    public AjaxResult deptTreeMeeting(FopSysDept dept)
    {
        return success(deptService.selectDeptTreeListMeeting(dept));
    }

    @GetMapping("/user/{userId}")
    public R<FopSysUser> getUserById(@PathVariable("userId") Long userId){
        return R.ok(userService.selectUserById(userId));
    }

    @GetMapping("/nickName/{username}")
    public R<FopSysUser> getNickName(@PathVariable("username") String username){
        return R.ok(userService.selectNicknameByName(username));
    }

    @GetMapping("/findByNickName")
    public R<FopSysUser> findByNickName(@RequestParam("nickName") String nickName){
        return R.ok(userService.selectUserByNickName(nickName));
    }

    @GetMapping("/findByNickNameDe")
    public R<FopSysUser> findByNickNameDe(@RequestParam("nickName") String nickName){
        return R.ok(userService.findByNickNameDe(nickName));
    }

    @GetMapping("/posts/{userId}")
    public R<List<SysUserPost>> getPostId(@PathVariable("userId") Long userId){
        return R.ok(postService.selectPostId(userId));
    }

    /**
     * 联表删除work_position_permit表权限
     */
    @PutMapping("/disablePermissions/{userCode}")
    public AjaxResult disablePermissions(@PathVariable("userCode") String userCode)
    {
        // 调用远程服务更新权限
        return remoteFopWorkService.deleteStatus(userCode);
    }

    /**
     * 联表恢复work_position_permit表权限
     */
    @PutMapping("/ablePermissions/{userCode}")
    public AjaxResult ablePermissions(@PathVariable("userCode") String userCode)
    {
        // 调用远程服务更新权限
        return remoteFopWorkService.revertStatus(userCode);
    }

    @PostMapping("sendCfca")
    public void sendCfca(@RequestBody SendDate sendDate) {
        userService.sendDates(sendDate);
    }

    @PostMapping("sendCfcaDelete")
    public void sendCfcaDelete(@RequestBody SendDate sendDate) {
        userService.sendDatesDe(sendDate);
    }

}

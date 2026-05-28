package com.ruoyi.system.api.domain.fop;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.Type;
import com.ruoyi.common.core.annotation.Excels;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.ruoyi.common.core.xss.Xss;
import lombok.Data;
import lombok.Getter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * 用户对象 sys_user
 *
 * @author ruoyi
 */
@Data
@TableName("sys_user")
public class FopSysUser extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 用户ID */
//    @Excel(name = "用户序号", cellType = ColumnType.NUMERIC, prompt = "用户编号",type = Type.EXPORT)
    private Long userId;

    /** 用户账号 */
    @Excel(name = "域账号")
    private String userName;

    /** 部门ID */
    private Long deptId;

    /** 用户昵称 */
    @Excel(name = "姓名")
    private String nickName;

    /** 用户邮箱 */
    @Excel(name = "邮箱")
    private String email;

    /** 手机号码 */
    @Excel(name = "手机号码")
    private String phonenumber;

    /** 用户性别 */
    @Excel(name = "用户性别", readConverterExp = "0=男,1=女,2=未知")
    private String sex;

    /** 用户头像 */
    private String avatar;

    /** 密码 */
    private String password;

    /** 帐号状态（0正常 1停用） */
    @Excel(name = "帐号状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    /** 最后登录IP */
    @Excel(name = "最后登录IP", type = Type.EXPORT)
    private String loginIp;

    /** 最后登录时间 */
    @Excel(name = "最后登录时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss", type = Type.EXPORT)
    private Date loginDate;

//    private List<SysPostVO> sysPostVOS;
    /** 部门对象 */
    @Excels({
            @Excel(name = "部门名称", targetAttr = "deptName", type = Type.EXPORT),
            @Excel(name = "部门负责人", targetAttr = "leader", type = Type.EXPORT)
    })
    @TableField(exist = false)
    private FopSysDept dept;

    /** 角色对象 */
    @TableField(exist = false)
    private List<FopSysRole> roles;

    /** 角色组 */
    @TableField(exist = false)
    private Long[] roleIds;

    /** 岗位组 */
    @TableField(exist = false)
    private Long[] postIds;

    /** 角色ID */
    @TableField(exist = false)
    private Long roleId;

    /**
     * 以下是新加的字段
     */
    @Excel(name = "SAP编号")
    private String userCode;

    private Long managerId;

    private String birthdayFlag;

    private String entryFlag;

    @Excel(name = "经理", type = Type.EXPORT)
    @TableField(exist = false)
    private String managerName;

    private Long directBossId;

    @Excel(name = "直接领导", type = Type.EXPORT)
    @TableField(exist = false)
    private String directBossName;

    private Long mentorId;

    @Excel(name = "指导人", type = Type.EXPORT)
    @TableField(exist = false)
    private String mentorName;

    @Getter
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "生日", width = 30, dateFormat = "yyyy-MM-dd", type = Type.EXPORT)
    private Date birthday;

    @Getter
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "入职日期", width = 30, dateFormat = "yyyy-MM-dd", type = Type.EXPORT)
    private Date entryDay;

    @Getter
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "入职集团日期", width = 30, dateFormat = "yyyy-MM-dd", type = Type.EXPORT)
    private Date entryDayGroup;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "合同生效日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss", type = Type.EXPORT)
    private Date contractDay;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "转正日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss", type = Type.EXPORT)
    private Date convertionDay;

    @Excel(name = "服务时间", type = Type.EXPORT)
    private Double serviceTime;

    @Excel(name = "公司", type = Type.EXPORT)
    private String myCompany;

    @Excel(name = "部门", type = Type.EXPORT)
    private String myDept;

    @Excel(name = "小组", type = Type.EXPORT)
    private String myTeam;

    @Excel(name = "岗位", type = Type.EXPORT)
    private String myPost;

    @TableField(exist = false)
    private String myLevel;

    @TableField(exist = false)
    private List<String> roleGroup;

    @TableField(exist = false)
    private List<String> postGroup;


    @TableField(exist = false)
    private String roleStr;


    @TableField(exist = false)
    private String postStr;


    /** 是否抄送 */
    private String isSend;


    /** 抄送领导 */
    private String isSendPeople;

    /**
     * AD账号的修改时间
     */
    private Date whenChanged;

    /**
     * AD账号的创建时间
     */
    private Date whenCreated;

    /**
     *用工性质
     */
    private String hrType;


    /** 年假剩余 */
    @Getter
    private Double dayAnnualLeave;

    /** 调休剩余 */
    @Getter
    private Double dayCompensatoryLeave;

    @TableField(exist = false)
    private List<FopSysUserInfo> fopSysUserInfoList;

    public FopSysUser() {

    }

    public FopSysUser(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public boolean isAdmin() {
        return isAdmin(this.userId);
    }

    public static boolean isAdmin(Long userId) {
        return (userId != null && 0L == userId);
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    @Xss(message = "用户昵称不能包含脚本字符")
    @Size(min = 0, max = 30, message = "用户昵称长度不能超过30个字符")
    public String getNickName()
    {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    @Xss(message = "用户账号不能包含脚本字符")
    @NotBlank(message = "用户账号不能为空")
    @Size(min = 0, max = 30, message = "用户账号长度不能超过30个字符")
    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    @Email(message = "邮箱格式不正确")
    @Size(min = 0, max = 50, message = "邮箱长度不能超过50个字符")
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Size(min = 0, max = 11, message = "手机号码长度不能超过11个字符")
    public String getPhonenumber() {
        return phonenumber;
    }

    public void setPhonenumber(String phonenumber) {
        this.phonenumber = phonenumber;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(String delFlag) {
        this.delFlag = delFlag;
    }

    public String getLoginIp() {
        return loginIp;
    }

    public void setLoginIp(String loginIp)
    {
        this.loginIp = loginIp;
    }

    public Date getLoginDate()
    {
        return loginDate;
    }

    public void setLoginDate(Date loginDate)
    {
        this.loginDate = loginDate;
    }

    public FopSysDept getDept()
    {
        return dept;
    }

    public void setDept(FopSysDept dept)
    {
        this.dept = dept;
    }

    public List<FopSysRole> getRoles()
    {
        return roles;
    }

    public void setRoles(List<FopSysRole> roles)
    {
        this.roles = roles;
    }

    public Long[] getRoleIds()
    {
        return roleIds;
    }

    public void setRoleIds(Long[] roleIds)
    {
        this.roleIds = roleIds;
    }

    public Long[] getPostIds()
    {
        return postIds;
    }

    public void setPostIds(Long[] postIds)
    {
        this.postIds = postIds;
    }

    public Long getRoleId()
    {
        return roleId;
    }

    public void setRoleId(Long roleId)
    {
        this.roleId = roleId;
    }

    public String getUserCode() {
        return userCode;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    public String getIsSend() {
        return isSend;
    }

    public void setIsSend(String isSend) {
        this.isSend = isSend;
    }

    public void setDayAnnualLeave(Double dayAnnualLeave) {
        this.dayAnnualLeave = dayAnnualLeave;
    }

    public void setDayCompensatoryLeave(Double dayCompensatoryLeave) {
        this.dayCompensatoryLeave = dayCompensatoryLeave;
    }

    public String getIsSendPeople() {
        return isSendPeople;
    }

    public void setIsSendPeople(String isSendPeople) {
        this.isSendPeople = isSendPeople;
    }

    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

    public void setEntryDay(Date entryDay) {
        this.entryDay = entryDay;
    }

    public void setEntryDayGroup(Date entryDayGroup) {
        this.entryDayGroup = entryDayGroup;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
                .append("userId", getUserId())
                .append("deptId", getDeptId())
                .append("userName", getUserName())
                .append("nickName", getNickName())
                .append("email", getEmail())
                .append("phonenumber", getPhonenumber())
                .append("sex", getSex())
                .append("avatar", getAvatar())
                .append("password", getPassword())
                .append("status", getStatus())
                .append("delFlag", getDelFlag())
                .append("loginIp", getLoginIp())
                .append("loginDate", getLoginDate())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .append("dept", getDept())
                .append("isSend", getIsSend())
                .toString();
    }
}

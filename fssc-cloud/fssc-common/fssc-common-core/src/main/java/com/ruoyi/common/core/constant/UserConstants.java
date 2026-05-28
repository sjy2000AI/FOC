package com.ruoyi.common.core.constant;

/**
 * 用户常量信息
 *
 * @author ruoyi
 */
public class UserConstants {
    /**
     * 平台内系统用户的唯一标志
     */
    public static final String SYS_USER = "SYS_USER";

    /**
     * 正常状态
     */
    public static final String NORMAL = "0";

    /**
     * 异常状态
     */
    public static final String EXCEPTION = "1";

    /**
     * 删除状态
     */
    public static final String DELETED = "2";

    /**
     * 用户封禁状态
     */
    public static final String USER_DISABLE = "1";

    /**
     * 角色封禁状态
     */
    public static final String ROLE_DISABLE = "1";

    /**
     * 部门正常状态
     */
    public static final String DEPT_NORMAL = "0";

    /**
     * 部门停用状态
     */
    public static final String DEPT_DISABLE = "1";

    /**
     * 字典正常状态
     */
    public static final String DICT_NORMAL = "0";

    /**
     * 是否为系统默认（是）
     */
    public static final String YES = "Y";

    /**
     * 是否菜单外链（是）
     */
    public static final String YES_FRAME = "0";

    /**
     * 是否菜单外链（否）
     */
    public static final String NO_FRAME = "1";

    /**
     * 菜单类型（目录）
     */
    public static final String TYPE_DIR = "M";

    /**
     * 菜单类型（菜单）
     */
    public static final String TYPE_MENU = "C";

    /**
     * 菜单类型（按钮）
     */
    public static final String TYPE_BUTTON = "F";

    /**
     * Layout组件标识
     */
    public static final String LAYOUT = "Layout";

    /**
     * ParentView组件标识
     */
    public static final String PARENT_VIEW = "ParentView";

    /**
     * InnerLink组件标识
     */
    public static final String INNER_LINK = "InnerLink";

    /**
     * 校验是否唯一的返回标识
     */
    public static final boolean UNIQUE = true;
    public static final boolean NOT_UNIQUE = false;

    /**
     * 用户名长度限制
     */
    public static final int USERNAME_MIN_LENGTH = 2;

    public static final int USERNAME_MAX_LENGTH = 20;

    /**
     * 密码长度限制
     */
    public static final int PASSWORD_MIN_LENGTH = 5;

    public static final int PASSWORD_MAX_LENGTH = 20;

    /**
     * 用户类型
     */
    public static final String USER_TYPE_NOT_AD = "00";
    public static final String USER_TYPE_AD = "01";

    /**
     * 标识LDAP用户是新增还是修改
     */
    public static final String LDAP_USER_ADD = "A";
    public static final String LDAP_USER_UPDATE = "U";
    public static final String LDAP_USER_DELETE = "D";

    /**
     * 来源于SAP HR
     */
    public static final String USER_SOURCE_HR = "HR";
    /**
     * 共享3.0自建用户
     */
    public static final String USER_SOURCE_FSSC = "FSSC";
    /**
     * SAP HR推送的IDOC数据 3表示在职
     */
    public static final String SAP_USER_ENABLE_FLAG = "3";
    /**
     * 身份证标识
     */
    public static final String SAP_USER_IDENTITY_CODE = "01";
    /**
     * 护照
     */
    public static final String SAP_USER_PASSPORT = "02";
    /**
     * 台湾通行证
     */
    public static final String SAP_USER_IDENTITY_TAIWAN = "03";
    /**
     * 通讯类型：手机号
     */
    public static final String SAP_USER_COMM_PHONE = "9001";
    /**
     * 通讯类型：邮箱
     */
    public static final String SAP_USER_COMM_EMAIL = "0010";

    /**
     * 字典码:系统账号
     */
    public static final String DICT_TYPE_SYS_USER = "sys_backend_account";

    /**
     * CCP系统账号：触发流程提单账号
     */
    public static final String CCP_SYS_USER_START_PROC = "epmtooa";
    /**
     * CCP系统账号：共享审批账号
     */
    public static final String CCP_SYS_USER_GX_APPROVE = "FSSCGXSP";



}

package com.ruoyi.common.core.constant;

/**
 * 缓存常量信息
 *
 * @author ruoyi
 */
public class CacheConstants {
    /**
     * 缓存有效期，默认180（分钟）
     */
    public static final long EXPIRATION = 180;

    /**
     * 缓存刷新时间，默认150（分钟）
     */
    public static final long REFRESH_TIME = 150;

    /**
     * 密码最大错误次数
     */
    public static final int PASSWORD_MAX_RETRY_COUNT = 5;

    /**
     * 密码锁定时间，默认10（分钟）
     */
    public static final long PASSWORD_LOCK_TIME = 10;

    /**
     * 权限缓存前缀
     */
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";

    /**
     * 验证码 redis key
     */
    public static final String CAPTCHA_CODE_KEY = "captcha_codes:";

    /**
     * 参数管理 cache key
     */
    public static final String SYS_CONFIG_KEY = "sys_config:";

    /**
     * 字典管理 cache key
     */
    public static final String SYS_DICT_KEY = "sys_dict:";

    /**
     * 登录账户密码错误次数 redis key
     */
    public static final String PWD_ERR_CNT_KEY = "pwd_err_cnt:";

    /**
     * 登录IP黑名单 cache key
     */
    public static final String SYS_LOGIN_BLACKIPLIST = SYS_CONFIG_KEY + "sys.login.blackIPList";

    /**
     * 公司代码主数据
     */
    public static final String MDM_BUKRS = "mdm_bukrs";

    /**
     * 销售组织主数据
     */
    public static final String MDM_VKORG = "mdm_vkorg";

    /**
     * 销售组织与公司代码映射关系
     */
    public static final String MDM_VKORG_BUKRS = "mdm_vkorg_bukrs";

    /**
     * 产品组主数据
     */
    public static final String MDM_SPART = "mdm_spart";

    /**
     * 订单原因主数据
     */
    public static final String MDM_ORDER_REASON = "mdm_order_reason";

    /**
     * 记账用业务线
     */
    public static final String MDM_SAP_YWX = "mdm_sap_ywx";

    /**
     * 关联方客户
     */
    public static final String MDM_SAP_VENDOR_BUKRS = "mdm_sap_vendor_bukrs";
    /**
     * 公司代码信贷范围主数据
     */
    public static final String MDM_CONTROL_AREAS = "mdm_control_areas";

    //系统代码主数据配置
    public static final String MDM_SAP_BELONG_SYSTEM = "mdm_sap_belong_system";

    //HR组织编号与公司代码、销售组织映射关系
    public static final String MDM_BUKRS_VKORG_ORGID = "mdm_bukrs_vkorg_orgid";

    /**
     * 物料大类主数据
     */
    public static final String MDM_MATERIAL_BIG_CLASS = "mdm_material_big_class";

    /**
     * 物料中类主数据
     */
    public static final String MDM_MATERIAL_MIDDLE_CLASS = "mdm_material_middle_class";
    /**
     * 物料小类主数据
     */
    public static final String MDM_MATERIAL_SMALL_CLASS = "mdm_material_small_class";
    /**
     * 物料小小类主数据
     */
    public static final String MDM_MATERIAL_SUB_SMALL_CLASS = "mdm_material_sub_small_class";
    /**
     * AD账号对应的OA用户
     */
    public static final String AD_MAPPED_OA_USER = "ad_mapped_oa_user";

    /**
     * 用户信息
     */
    public static final String SYS_USER = "sys_user";

    /**
     * 加锁场景：对账批次处理
     */
    public static final String LOCK_SCENARIO_BATCH_HANDLE = "batch_handle";

    /**
     * 文件URL地址
     */
    public static final String FILE_URL = "file_url";

    /**
     * ACRC对账基本配置
     */
    public static final String ACCOUNT_BASIC_CFG = "account_basic_cfg";

    /**
     * ACRC对账基本配置：对账提单类型
     */
    public static final String ACCOUNT_BASIC_CFG_ACCOUNT_BILL_TYPE = "account_basic_cfg:account_bill_type";

    /**
     * 问卷调查填写结果
     */
    public static final String AD_SURVEY_RESULT = "ad_survey_result";

    /**
     * 订单渠道-价格组(客户)
     */
    public static final String MDM_SAP_ORDER_CHANNEL = "mdm_sap_order_channel";

    /**
     * 物料组-产线
     */
    public static final String MDM_SAP_MATERIAL_GROUP = "mdm_sap_material_group";

    /**
     * 归属项目组
     */
    public static final String MDM_SAP_PROJECT_TEAM = "mdm_sap_project_team";

    /**
     * SVS证书DN
     */
    public static final String KEY_SVS_CERT_DN = "svs.cert.dn";

    /**
     * AI大模型提示词
     */
    public static final String KEY_AI_PROMPT = "ai_prompt";

    /**
     * CFCA唤醒串号
     */
    public static final String KEY_CFCA_WAKEUP_PARAM = "cfca_wakeup_param";

    public static final String KEY_IAM_TOKEN = "iam_token";

    /**
     * 成本中心
     */
    public static final String COST_CENTER_KEY = "mdm_cost_center";
    /**
     * 销售办事处
     */
    public static final String SALE_OFFICE_KEY = "mdm_sale_office";

    /**
     * 已审核的流程任务
     */
    public static final String APPROVED_FLOW_TASK_KEY = "approved_flow_task::";

}

package com.ruoyi.common.core.constant;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.constant
 * @ClassName: MailConstants
 * @Description: 邮件相关常量类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-24 10:25
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-24 10:25
 * @Comments: 邮件相关常量类
 * @version: V1.0
 */
public class MailConstants {

    /**
     * 邮件请求方法：GET
     */
    public static String ESB_MAIL_METHOD_GET = "GET";

    /**
     * 邮件请求方法：POST
     */
    public static String ESB_MAIL_METHOD_POST = "POST";

    /**
     * 邮件发送方：EMAIL
     */
    public static String ESB_MAIL_TARGET_SYS_ID_EMAIL = "EMAIL";

    /**
     * 发件发送ServiceName：EmailServer
     */
    public static String ESB_MAIL_SERVICE_NAME = "EmailServer";

    /**
     * BIZ_EVENT-邮件服务同步发送操作：SendEmail
     */
    public static String ESB_MAIL_BIZ_EVENT_SYNC = "SendEmail";

    /**
     * BIZ_EVENT-邮件服务异步发送操作不需要返回发送结果：SendEmailAsync
     */
    public static String ESB_MAIL_BIZ_EVENT_ASYN_NRES = "SendEmailAsync";

    /**
     * BIZ_EVENT-邮件服务异步发送操作需要返回发送结果：SendEmailAsyncResponse
     */
    public static String ESB_MAIL_BIZ_EVENT_ASYN_HRES = "SendEmailAsyncResponse";

    /**
     * 同步发送时成功编码：000000
     */
    public static String ESB_MAIL_RESPONSE_SCODE_SUCCESS = "000000";

    /**
     * 异步无返回成功时编码: 000119
     */
    public static String ESB_MAIL_ASYNC_RESPONSE_SCODE_SUCCESS = "000119";

    /**
     * 内容类型: application/json
     */
    public static String ESB_MAIL_CONTENT_TYPE_JSON = "application/json";

    /**
     * 编码类型：UTF-8
     */
    public static String ESB_MAIL_ENCODING_UTF8 = "UTF-8";

    /**
     * 邮件发送人：默认邮箱-wish-system-notification@cn.wilmar-intl.com
     */
    public static String ESB_MAIL_SENDER_DEFAULT = "wish-system-notification@cn.wilmar-intl.com";

    /**
     * 系统参数：邮件发送系统URL-sys.mule.url.sendMail
     */
    public static String CFG_MULE_URL_SEND_MAIL = "sys.mule.url.sendMail";
}

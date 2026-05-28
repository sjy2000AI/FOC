package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;

/**
 * 获取发票令牌请求类
 */
@Data
public class InvoiceTokenReq extends BaseReq {
    /**
     * 账号
     * 测试环境：jcyhxx-SIT
     * 生产环境：
     */
    private String appId;
    /**
     * 密码
     * 测试环境：a5ebf694d8220e48aed9
     * 生产环境：
     */
    private String appSecret;
    /**
     * 租户代码
     * 测试：wilmar
     * 生产：wilmar
     */
    private String tenantCode;
    /**
     * 登录名
     * 最大长度：64
     */
    private String userLoginName;
}

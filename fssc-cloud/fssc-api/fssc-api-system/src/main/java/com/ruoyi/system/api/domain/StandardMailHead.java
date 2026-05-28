package com.ruoyi.system.api.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain
 * @ClassName: StandardMailHead
 * @Description: 标准邮件请求报文头
 * @Author: yangmingrui
 * @CreateAt: 2025-04-23 17:14
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-23 17:14
 * @Comments: 标准邮件请求报文头
 * @version: V1.0
 */
@Data
public class StandardMailHead implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 建议值为已经测试的取值
     */
    //连接主机超时时长（单位：毫秒ms） 30000 （建议）
    private int connectTimeout;

    //从主机读取数据超时时长（单位：毫秒ms） 60000 （建议）
    private int readTimeout;

    //true（建议）
    private boolean doOutput;

    //true（建议）
    private boolean doInput;

    //POST（建议）
    private String requestMethod;

    //false（建议）
    private boolean useCaches;

    //true（建议）
    private boolean instanceFollowRedirects;

    //邮件发起方,需要跟ESB系统申请，不同系统不要混用其他人的
    private String sourceSysId;

    //EMAIL（固定值）邮件发送方(不变)
    private String targetSysId;

    //EmailServer（固定值）邮件服务名称(不变)
    private String serviceName;

    //SendEmail-邮件服务同步发送操作,SendEmailAsync--邮件服务异步发送操作不需要返回发送结果,SendEmailAsyncResponse--邮件服务异步发送操作需要返回发送结果
    private String bizEvent;

}

package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.StandardMail;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.service
 * @InterfaceName: ISendMailService
 * @Description: 发送邮件服务类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-24 8:51
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-24 8:51
 * @Comments: 发送邮件服务类
 * @version: V1.0
 */
public interface ISendMailService {

    /**
     * @MethodName: sendMail
     * @Description: 发送邮件
     * @Author: yangmingrui
     * @Date: 2025/4/24 8:54
     * @param: mail
     * @return: boolean
     */
    boolean sendMail(StandardMail mail);
}

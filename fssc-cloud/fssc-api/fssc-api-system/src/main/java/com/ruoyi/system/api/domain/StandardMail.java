package com.ruoyi.system.api.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain
 * @ClassName: StandardMail
 * @Description: 标准邮件实体
 * @Author: yangmingrui
 * @CreateAt: 2025-04-23 17:24
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-23 17:24
 * @Comments: 标准邮件实体
 * @version: V1.0
 */
@Data
public class StandardMail implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    //邮件表头信息
    private StandardMailHead mailHead;

    //邮件内容
    private StandardMailContent mailContent;

}

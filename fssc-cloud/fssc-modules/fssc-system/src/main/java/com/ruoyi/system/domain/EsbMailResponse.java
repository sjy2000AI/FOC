package com.ruoyi.system.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.domain
 * @ClassName: EsbMailResponse
 * @Description: ESB发送邮件返回消息实体类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-24 14:07
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-24 14:07
 * @Comments: ESB发送邮件返回消息实体类
 * @version: V1.0
 */
@Data
public class EsbMailResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String message;
}

package com.ruoyi.system.api.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain
 * @ClassName: StandardMailFiles
 * @Description: 邮件附件文件类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-23 17:10
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-23 17:10
 * @Comments: 邮件附件文件类
 * @version: V1.0
 */
@Data
public class StandardMailFiles implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 附件名称
     */
    private String fileName;

    /**
     * 附件base64字符串
     */
    private String fileObject;
}

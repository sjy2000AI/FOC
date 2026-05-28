package cn.wilmar.voucher.dto.mail;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.domain
 * @ClassName: EsbMailAttachment
 * @Description: Mule邮件附件对象类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-24 13:11
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-24 13:11
 * @Comments: Mule邮件附件对象类
 * @version: V1.0
 */
@Data
@Builder
public class MailAttachment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 当有附件时，该字段必须存在，同时，不为空,文件名必须包含扩展名
     */
    private String	name;

    /**
     * 附件内容为Base64字符串或者URL，Mule会自动解析
     */
    private String	content;

}

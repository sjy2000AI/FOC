package com.ruoyi.system.domain;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.domain
 * @ClassName: EsbMail
 * @Description: Mule邮件对象类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-24 13:10
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-24 13:10
 * @Comments: Mule邮件对象类
 * @version: V1.0
 */
@Data
@Builder
public class EsbMail implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 邮件标题
     */
    private String	subject;

    /**
     * 邮件接收方，多个接收方使用“,”进行分割
     */
    private String	to;

    /**
     * 抄送，多个接收方使用“,”进行分割。
     */
    private String	cc;

    /**
     * 密送，多个接收方使用“,”进行分割。
     */
    private String	bcc;

    /**
     * 显示的发送邮箱
     */
    private String	sender;

    /**
     * 邮件内容；注意：大小不要超过1.2M
     */
    private String	msgContent;

    /**
     * attachments对象为空时，说明不带附件
     */
    private List<EsbMailAttachment> attachments;

    /**
     * 使用方系统缩写
     */
    private String	sourceSystem;

    /**
     * 分类名称(用于信息费用统计)
     */
    private String	category;

    /**
     * 子分类名称(用于信息费用统计)
     */
    private String	subCategory;
}

package com.ruoyi.system.api.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain
 * @ClassName: StandardMailContent
 * @Description: 标准邮件内容
 * @Author: yangmingrui
 * @CreateAt: 2025-04-23 17:21
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-23 17:21
 * @Comments: 标准邮件内容
 * @version: V1.0
 */
@Data
public class StandardMailContent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    //邮件标题*必输
    private String subject;

    //邮件接收方*必输,多个邮件以逗号分隔  例:lingzw@cn.wilmar-intl.com,dengyangchun@cn.wilmar-intl.com
    private String emailTo;

    //信息发送系统简称*必输
    private String sourceSystem;

    //邮件内容*必输,大小不要超过1.2M
    private String msgContent;

    //抄送*非必输
    private String emailCc;

    //密送*非必输
    private String emailBcc;

    //回复邮箱*非必输
    private String replyTo;

    //用于WCM系统分类统计*非必输 例：NCP
    private String category;

    //用于WCM系统分类统计*非必输
    private String subCategory;

    //附件信息,不带附件时必须为空；有附件时,两个属性必须不能为空
    private List<StandardMailFiles> files = new ArrayList<>();
}

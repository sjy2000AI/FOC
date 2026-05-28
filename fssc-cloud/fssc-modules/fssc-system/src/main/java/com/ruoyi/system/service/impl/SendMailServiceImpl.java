package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MailConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.StandardMail;
import com.ruoyi.system.api.domain.StandardMailContent;
import com.ruoyi.system.api.domain.StandardMailFiles;
import com.ruoyi.system.api.domain.StandardMailHead;
import com.ruoyi.system.domain.EsbMail;
import com.ruoyi.system.domain.EsbMailAttachment;
import com.ruoyi.system.domain.EsbMailResponse;
import com.ruoyi.system.service.ISendMailService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.service.impl
 * @ClassName: SendMailServiceImpl
 * @Description: 发送邮件服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-24 8:55
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-24 8:55
 * @Comments: 发送邮件服务实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class SendMailServiceImpl implements ISendMailService {

    private final RedisService redisService;

    private final HttpMuleService httpMuleService;

    @Autowired
    public SendMailServiceImpl(RedisService redisService,
                               HttpMuleService httpMuleService) {
        this.redisService = redisService;
        this.httpMuleService = httpMuleService;
    }

    @Override
    public boolean sendMail(StandardMail mail) {
        String checkResult = checkMail(mail);
        if(StringUtils.isNotEmpty(checkResult)){
            log.error("邮件校验失败：{}",checkResult);
            return false;
        }

        //设置请求header
        StandardMailHead mailHead = mail.getMailHead();
        Map<String, String> headers = new HashMap<>();
        headers.put(MuleHeaderContants.SOURCE_SYS_ID, mailHead.getSourceSysId());
        headers.put(MuleHeaderContants.TARGET_SYS_ID, MailConstants.ESB_MAIL_TARGET_SYS_ID_EMAIL);
        headers.put(MuleHeaderContants.SERVICE_NAME, MailConstants.ESB_MAIL_SERVICE_NAME);
        headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
        headers.put(MuleHeaderContants.BIZ_EVENT, mailHead.getBizEvent());
        headers.put(MuleHeaderContants.SUBMIT_TIME, DateUtil.now());

        //请求内容
        EsbMail body = convertToEsbMail(mail);
        String jsonStr = JSONUtil.toJsonStr(body);
        log.info("发送邮件请求参数：{}", jsonStr);
        String uri = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + MailConstants.CFG_MULE_URL_SEND_MAIL);

        //调用接口
        String rs = httpMuleService.doPost(uri, jsonStr, headers, "发送邮件", InterfaceType.SAP_STATUS);
        log.info("发送邮件返回结果：{}", rs);
        //返回结果处理
        if(StringUtils.isNotEmpty(rs)){
            JSONObject jsonObject = JSONUtil.parseObj(rs, JSONConfig.create().setIgnoreCase(true));
            EsbMailResponse response = jsonObject.toBean(EsbMailResponse.class);
            return ObjectUtil.isNotEmpty(response) && "successful".equals(response.getMessage());
        }
        return true;
    }

    /**
     * @MethodName: checkMail
     * @Description: 校验邮件信息
     * @Author: yangmingrui
     * @Date: 2025/4/24 11:12
     * @param: mail
     * @return: java.lang.String
     */
    String checkMail(StandardMail mail) {
        StringBuilder errorMessage = new StringBuilder();

        if (mail == null) {
            return "邮件信息不能为空！";
        }

        StandardMailHead head = mail.getMailHead();
        StandardMailContent content = mail.getMailContent();

        // 检查邮件头和内容是否存在
        boolean isHeadValid = checkComponentNotNull(head, "邮件抬头信息", errorMessage);
        boolean isContentValid = checkComponentNotNull(content, "邮件内容", errorMessage);

        if (!isHeadValid || !isContentValid) {
            return errorMessage.toString();
        }

        // 检查邮件字段
        validateMailFields(head, content, errorMessage);

        return errorMessage.toString();
    }

    /**
     * @MethodName: checkComponentNotNull
     * @Description: 检查组件是否存在并收集错误信息
     * @Author: yangmingrui
     * @Date: 2025/4/24 11:13
     * @param: component
     * @param: componentName
     * @param: errors
     * @return: boolean
     */
    private boolean checkComponentNotNull(Object component, String componentName, StringBuilder errors) {
        if (component == null) {
            errors.append(componentName).append("不能为空！");
            return false;
        }
        return true;
    }

    /**
     * @MethodName: validateMailHeadFields
     * @Description: 验证邮件头字段有效性
     * @Author: yangmingrui
     * @Date: 2025/4/24 11:13
     * @param: head
     * @param: errors
     */
    private void validateMailFields(StandardMailHead head, StandardMailContent content, StringBuilder errors) {
        // 必填字段检查
        Map<String, String> requiredFields = new LinkedHashMap<>() {{
            put(head.getSourceSysId(), "来源系统id");
            put(head.getBizEvent(), "bizEvent");
            put(content.getEmailTo(), "收件人");
        }};

        requiredFields.forEach((value, name) -> {
            if (StringUtils.isEmpty(value)) {
                errors.append(name).append("不能为空！");
            }
        });

        // 特殊业务规则校验
        String bizEvent = head.getBizEvent();
        if (!StringUtils.isEmpty(bizEvent) &&
                !MailConstants.ESB_MAIL_BIZ_EVENT_SYNC.equals(bizEvent) &&
                !MailConstants.ESB_MAIL_BIZ_EVENT_ASYN_NRES.equals(bizEvent)) {
            errors.append("不支持的bizEvent！");
        }
    }

    /**
     * @MethodName: convertToEsbMail
     * @Description: 将StandardMail转换为EsbMail
     * @Author: yangmingrui
     * @Date: 2025-4-24 13:36:37
     * @param: mail
     * @return: com.ruoyi.system.domain.EsbMail
     */
    public EsbMail convertToEsbMail(StandardMail mail) {
        StandardMailContent content = mail.getMailContent();

        return EsbMail.builder()
                .subject(content.getSubject())
                .to(content.getEmailTo())
                .cc(content.getEmailCc())
                .bcc(content.getEmailBcc())
                .sender(MailConstants.ESB_MAIL_SENDER_DEFAULT)
                .msgContent(content.getMsgContent())
                .sourceSystem(content.getSourceSystem())
                .category(content.getCategory())
                .subCategory(content.getSubCategory())
                .attachments(
                        content.getFiles().stream()
                                .filter(Objects::nonNull)
                                .map(file -> EsbMailAttachment.builder()
                                        .name(file.getFileName())
                                        .content(file.getFileObject())
                                        .build()
                                )
                                .toList()
                )
                .build();
    }
}

package cn.wilmar.voucher.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.dto.mail.Mail;
import cn.wilmar.voucher.dto.mail.MailAttachment;
import cn.wilmar.voucher.dto.mail.MailResponse;
import cn.wilmar.voucher.service.ISendMailService;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MailConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.StandardMail;
import com.ruoyi.system.api.domain.StandardMailContent;
import com.ruoyi.system.api.domain.StandardMailHead;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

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
        if (StringUtils.isNotEmpty(checkResult)) {
            log.error("邮件校验失败：{}", checkResult);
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
        Mail body = convertToEsbMail(mail);
        String jsonStr = JSONUtil.toJsonStr(body);
        log.info("发送邮件请求参数：{}", jsonStr);
        String uri = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + MailConstants.CFG_MULE_URL_SEND_MAIL);

        //调用接口
        String rs = httpMuleService.doPost(uri, jsonStr, headers, "发送邮件", InterfaceType.SAP_STATUS);
        log.info("发送邮件返回结果：{}", rs);
        //返回结果处理
        if (StringUtils.isNotEmpty(rs)) {
            JSONObject jsonObject = JSONUtil.parseObj(rs, JSONConfig.create().setIgnoreCase(true));
            MailResponse response = jsonObject.toBean(MailResponse.class);
            return ObjectUtil.isNotEmpty(response) && "successful".equals(response.getMessage());
        }
        return true;
    }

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

    private boolean checkComponentNotNull(Object component, String componentName, StringBuilder errors) {
        if (component == null) {
            errors.append(componentName).append("不能为空！");
            return false;
        }
        return true;
    }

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

    public Mail convertToEsbMail(StandardMail mail) {
        StandardMailContent content = mail.getMailContent();

        return Mail.builder()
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
                                .map(file -> MailAttachment.builder()
                                        .name(file.getFileName())
                                        .content(file.getFileObject())
                                        .build()
                                )
                                .toList()
                )
                .build();
    }
}

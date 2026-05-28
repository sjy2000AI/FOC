package com.ruoyi.common.core.utils;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.ListUtil;
import lombok.extern.slf4j.Slf4j;

import javax.mail.BodyPart;
import javax.mail.Part;
import javax.mail.Session;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 使用java mail解析.eml邮件
 * @date 2025/3/13 17:07
 */
@Slf4j
public class EMLReader {

    public static List<String> getMailBody(InputStream mailInputStream, boolean isText) {
        try {
            Session session = Session.getDefaultInstance(new Properties());
            MimeMessage message = new MimeMessage(session, mailInputStream);
            // 解析邮件内容
            List<String> imagesBase64 = new ArrayList<>();
            List<String> builder = new ArrayList<>();
            Object content = message.getContent();
            if (content instanceof MimeMultipart multipart) {
                parseMultipart(multipart, imagesBase64, builder);
            }
            return isText ? builder : imagesBase64;
        } catch (Exception e) {
            log.error("使用Java mail解析.eml邮件出现异常，", e);
        }
        return ListUtil.empty();
    }

    private static void parseMultipart(MimeMultipart multipart, List<String> imagesBase64, List<String> builder) throws Exception {

        // 遍历多部分内容
        for (int i = 0; i < multipart.getCount(); i++) {
            BodyPart bodyPart = multipart.getBodyPart(i);
            String disposition = bodyPart.getDisposition();
            // 获取内容类型
            String contentType = bodyPart.getContentType();
            // 根据内容类型处理不同的部分,忽略掉附件,附件有其他处理逻辑
            if (contentType.startsWith("image/") && !Part.ATTACHMENT.equals(disposition)) {
                // 如果是图片，返回base64
                imagesBase64.add(Base64.encode(bodyPart.getInputStream()));
            } else if (contentType.startsWith("text/plain")) {
                builder.add(bodyPart.getContent().toString());
            } else if (bodyPart.getContent() instanceof MimeMultipart bodyContent) {
                // 如果部分内容仍然是多部分，递归解析
                parseMultipart(bodyContent, imagesBase64, builder);
            }
        }
    }
}

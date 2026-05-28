package com.ruoyi.common.log.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONUtil;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 企业微信消息服务
 * @date 2025/2/20 14:35
 */
@Slf4j
@Service
public class WxMessageService {

    private static final String WX_ROBOT_WEBHOOK = "wx.robot.webhook";
    private final RedisService redisService;

    @Autowired
    public WxMessageService(RedisService redisService) {
        this.redisService = redisService;
    }

    /**
     * 发送文本消息
     *
     * @param message 消息内容
     * @return: void
     * @author: zhanliangliang
     * @time: 2025/2/20 15:49
     */
    public void sendTextMessage(String message) {
        String robotWebhook = getWxRobotWebhook();
        if (StringUtils.isNotEmpty(robotWebhook)) {
            return;
        }
        Map<String, Object> body = Map.of("msgtype", "text", "text", Map.of("content", message));
        HttpRequest.post(robotWebhook)
                .contentType(ContentType.JSON.getValue())
                .charset(CharsetUtil.CHARSET_UTF_8)
                .body(JSONUtil.toJsonStr(body))
                .execute();
    }

    /**
     * 发送markdown消息
     *
     * @param title         消息抬头
     * @param messageFields 消息内容字段
     * @return: void
     * @author: zhanliangliang
     * @time: 2025/2/20 15:49
     */
    @Async
    public void sendMarkdownMessage(String title, Map<String, String> messageFields) {
        log.info("开始通过企业微信机器人发送群消息...");
        String robotWebhook = getWxRobotWebhook();
        if (StringUtils.isEmpty(robotWebhook)) {
            log.error("未获取到企业微信机器人地址，请检查配置！");
            return;
        }
        StringBuilder builder = new StringBuilder();
        builder.append("<font color='warning'>").append(title).append("</font>:\n");
        if (CollUtil.isNotEmpty(messageFields)) {
            messageFields.forEach((key, value) ->
                    builder
                            .append("> ")
                            .append(key)
                            .append(": ")
                            .append("<font color=\"comment\">")
                            .append(value)
                            .append("</font>\n")
            );
        }
        Map<String, Object> body = Map.of("msgtype", "markdown", "markdown", Map.of("content", builder.toString()));
        log.info("企业微信机器人发送群消息内容：{}", JSONUtil.toJsonStr(body));
        HttpRequest.post(robotWebhook)
                .contentType(ContentType.JSON.getValue())
                .charset(CharsetUtil.CHARSET_UTF_8)
                .body(JSONUtil.toJsonStr(body))
                .execute();
    }

    private String getWxRobotWebhook() {
        return redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + WX_ROBOT_WEBHOOK);
    }
}

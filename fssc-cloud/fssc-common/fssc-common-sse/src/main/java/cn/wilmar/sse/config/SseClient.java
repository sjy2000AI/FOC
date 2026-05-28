package cn.wilmar.sse.config;

import cn.hutool.json.JSONUtil;
import com.ruoyi.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: SSE客户端
 * @date 2024/10/18 15:49
 */
@Slf4j
@Component
public class SseClient {

    private static final Map<String, SseEmitter> sseEmitterMap = new ConcurrentHashMap<>();

    private static final long TIME_OUT_MILLIS = 1800 * 1000L;

    /**
     * 创建sse连接
     *
     * @param uid 前端传输的唯一ID
     * @return: org.springframework.web.servlet.mvc.method.annotation.SseEmitter
     * @author: zhanliangliang
     * @time: 2024/10/18 17:41
     */
    public SseEmitter createSse(String uid) {
        log.info("start create Sse connection uid: {}， sseEmitterMap contains uid: {}", uid, sseEmitterMap.containsKey(uid));
        //默认30秒超时
        SseEmitter sseEmitter = new SseEmitter(TIME_OUT_MILLIS);

        //完成后回调
        sseEmitter.onCompletion(() -> {
            log.info("sse client [{}] completed", uid);
            sseEmitterMap.remove(uid);
        });

        //超时回调
        sseEmitter.onTimeout(() -> {
            log.info("sse client [{}] timeout", uid);
        });

        //异常回调
        sseEmitter.onError(throwable -> {
            try {
                log.info("sse client [{}] connect error", uid);
                sseEmitter.send(
                        SseEmitter.event()
                                .id(uid)
                                .name("发生异常！")
                                .data("发生异常请重试！")
                                .reconnectTime(TIME_OUT_MILLIS)
                );
                sseEmitterMap.put(uid, sseEmitter);
            } catch (Exception e) {
                log.error("sse client [{}] error detail:{}", uid, e.getMessage());
            }
            log.info("sse client [{}] error", uid);
        });

        try {
            sseEmitter.send(SseEmitter.event().reconnectTime(TIME_OUT_MILLIS));
        } catch (IOException e) {
            log.error("sse client [{}] send error detail:{}", uid, e.getMessage());
        }
        sseEmitterMap.put(uid, sseEmitter);
        log.info("create sse client [{}] success, sseEmitterMap:{}", uid, JSONUtil.toJsonStr(sseEmitterMap));
        return sseEmitter;
    }

    /**
     * 推送消息
     *
     * @param uid       前端传输的唯一ID
     * @param messageId 消息ID
     * @param message   消息内容
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/10/21 11:05
     */
    public void sendMessage(String uid, String messageId, R<?> message) {
        SseEmitter sseEmitter = sseEmitterMap.get(uid);
        log.info("sseEmitter is null: {},sseEmitterMap: {} uid: {}", null == sseEmitter, JSONUtil.toJsonStr(sseEmitterMap), uid);
        if (null == sseEmitter) {
            return;
        }
        try {
            sseEmitter.send(
                    SseEmitter.event()
                            .id(messageId)
                            .reconnectTime(TIME_OUT_MILLIS)
                            .data(message)
            );
            log.info("send message success, messageId: {}, message: {}", messageId, JSONUtil.toJsonStr(message));
        } catch (Exception e) {
            sseEmitterMap.remove(uid);
            sseEmitter.completeWithError(e);
            log.error("send message error, messageId: {}, message: {}, error info: {}", messageId, message, e.getMessage());
        }
    }

    /**
     * 关闭SSE连接
     *
     * @param uid 前端传输的唯一ID
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/10/21 11:11
     */
    public void closeSse(String uid) {
        log.info("close sse client [{}], contains Uid: {}", uid, sseEmitterMap.containsKey(uid));
        if (sseEmitterMap.containsKey(uid)) {
            SseEmitter sseEmitter = sseEmitterMap.get(uid);
            sseEmitter.complete();
            sseEmitterMap.remove(uid);
            log.info("close sse client [{}], success!", uid);
        }
    }

}

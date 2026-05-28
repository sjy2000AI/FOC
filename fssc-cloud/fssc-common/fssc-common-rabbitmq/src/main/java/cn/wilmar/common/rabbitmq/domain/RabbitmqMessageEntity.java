package cn.wilmar.common.rabbitmq.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: mq消息的基本类
 * @date 2023/12/27 15:09
 */
@Data
public class RabbitmqMessageEntity<T> implements Serializable {
    private static final long serialVersionUID = 8618045341179251075L;

    /**
     * 消息ID
     */
    private String messageId;
    /**
     * 时间戳
     */
    private String timestamp;
    /**
     * 路由key 广播模式不传值
     */
    private String routingKey;
    /**
     * 推送消息的服务名称
     */
    private String serviceName;
    /**
     * 推送消息的服务描述
     */
    private String serviceDescription;
    /**
     * 推送消息服务地址
     */
    private String serviceUri;
    /**
     * 消息来源
     */
    private String source;
    /**
     * 消息内容
     */
    private T data;
}

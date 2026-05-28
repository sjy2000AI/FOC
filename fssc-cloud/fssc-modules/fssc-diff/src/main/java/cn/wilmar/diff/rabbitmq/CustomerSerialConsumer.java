package cn.wilmar.diff.rabbitmq;

import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqKmisAndMdpMasterConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.diff.domain.vo.KmisCustomerSerialVo;
import cn.wilmar.diff.service.IMdmKmisCsService;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * @Description: KMIS厂编消费者
 * @Author: xinpu
 * @Date: 2025-12-15 13:06
 * @Version: v1.0
 **/
@Slf4j
@Component
public class CustomerSerialConsumer {
    private final IMdmKmisCsService mdmKmisCsService;

    public CustomerSerialConsumer(IMdmKmisCsService mdmKmisCsService) {
        this.mdmKmisCsService = mdmKmisCsService;
    }

    @RabbitListener(queues = RabbitmqKmisAndMdpMasterConfig.QUEUE_NAME_CUSTOMER_SERIAL)
    public void receiveMessage(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("消费者已收到待同步的厂编数据消息:{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            if (StringUtils.isNotEmpty(body)) {
                RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
                KmisCustomerSerialVo data = JSONUtil.toBean(jsonObject, KmisCustomerSerialVo.class);
                if (data == null) {
                    log.error("待同步的厂编数据队列消费失败：数据转换失败");
                } else {
                    mdmKmisCsService.saveAndUpdateCsData(data, data.getTransId());
                }
            }
            /*
             * 消息应答方式：
             * channel.basicAck 用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息，可以将其丢弃了;
             * channel.basicNack 用于否定确认;
             * channel.basicReject 用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
             */
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("待同步的厂编数据队列消费失败：", e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = RabbitmqKmisAndMdpMasterConfig.DEAD_QUEUE_NAME_CUSTOMER_SERIAL)
    public void handleDeadQueue(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("待同步的厂编死信队列收到处理失败消息：{} MessageProperties={}  deliveryTag={}", body, message.getMessageProperties(), deliveryTag);
        try {
            /*
             * 消息应答方式：
             * channel.basicAck 用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息，可以将其丢弃了;
             * channel.basicNack 用于否定确认;
             * channel.basicReject 用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
             */
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("死信队列处理异常：{}", e.toString());
        }
    }
}
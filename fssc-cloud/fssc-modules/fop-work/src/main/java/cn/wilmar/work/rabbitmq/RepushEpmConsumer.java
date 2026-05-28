package cn.wilmar.work.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqRePushEpmpendingConfig;
import cn.wilmar.common.rabbitmq.config.RabbitmqWorkAuditResultConfig;
import cn.wilmar.work.controller.EpmpendingController;
import cn.wilmar.work.domain.Epmpending;
import cn.wilmar.work.service.impl.DocumentAuditService;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author kongjie
 * @version 1.0
 * @description: 审批结果重推EPM的rabbitmq消费者
 * @date 2024/6/13 13:56
 */
@Slf4j
@Component
public class RepushEpmConsumer {

    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 1;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    private final EpmpendingController epmpendingController;

    @Autowired
    public RepushEpmConsumer(EpmpendingController epmpendingController) {
        this.epmpendingController = epmpendingController;
    }

    /**
     * 审批结果重推EPM的consumer
     * @author kongjie
     */
    @RabbitListener(queues = RabbitmqRePushEpmpendingConfig.QUEUE_REPUSH)
    public void saveAuditResultS3MQ(Message message, Channel channel) throws IOException, InterruptedException {
        String messageBody = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("rabbitmq消费者[审批结果重推EPM]: 审批结果重推EPMmq收到数据{}", StringUtils.substring(messageBody,0,500));
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            JSONObject bodyJson = JSON.parseObject(messageBody);
            List<Epmpending> epmpendingList = JSONArray.parseArray(JSON.toJSONString(bodyJson.getJSONArray("data")), Epmpending.class);
            if (epmpendingList == null){
                throw new CustomException("消费的message解析出错");
            }
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                // 执行消费逻辑
                success = epmpendingController.repushFocResultToEpm(epmpendingList);
                // 如果失败则重试
                if (!success) {
                    log.error("rabbitmq消费者[审批结果重推EPM]:第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }
            // 消费成功
            if (success){
                /*
                 * 确认消息，参数说明：
                 * long deliveryTag：唯一标识 ID。
                 * boolean multiple：是否批处理，当该参数为 true 时，
                 * 则可以一次性确认 deliveryTag 小于等于传入值的所有消息。
                 */
                channel.basicAck(deliveryTag, false);
                log.info("rabbitmq消费者[审批结果重推EPM]: 消费成功!");
            }
            // 所有重试均失败，进入死信队列
            else{
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("rabbitmq消费者[审批结果重推EPM]: 消费失败, 报文信息：{}", StringUtils.substring(messageBody,0,500));
            }
        }catch(Exception e){
            log.error("rabbitmq消费者[审批结果重推EPM]: 消费出现异常，原因：{}", StringUtils.substring(e.getMessage(),0,500));
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * 死信队列
     *
     * @author kongjie
     */
    @RabbitListener(queues = RabbitmqRePushEpmpendingConfig.DEAD_QUEUE_REPUSH)
    public void deadSaveAuditResultMQ(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("rabbitmq消费者[审批结果重推EPM]: 死信队列收到消息：{}", StringUtils.substring(body,0,500));
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            // 进入死信队列
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            throw e;
        }
    }
}

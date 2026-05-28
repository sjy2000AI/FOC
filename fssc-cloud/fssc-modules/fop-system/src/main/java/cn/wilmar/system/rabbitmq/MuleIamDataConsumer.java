package cn.wilmar.system.rabbitmq;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.system.config.RabbitmqFocIamConfig;
import cn.wilmar.system.domain.IamSyncData;
import cn.wilmar.system.service.IIamUserService;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class MuleIamDataConsumer {
    private final IIamUserService iamUserService;

    @Autowired
    public MuleIamDataConsumer(IIamUserService iamUserService) {
        this.iamUserService = iamUserService;
    }

    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;

    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    /**
     * 保存IAM员工信息 消费者
     *
     * @param message
     * @param channel
     * @return: void
     * @author: shijunyi
     */
    @RabbitListener(queues = RabbitmqFocIamConfig.QUEUE_NAME_IAM)
    public void saveIamUser(Message message, Channel channel) throws Exception {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("IAM员工信息保存队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<String> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            String encryptBody = messageEntity.getData();
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                //保存IAM员工数据
                if (StringUtils.isNotEmpty(encryptBody)) {
                    R<IamSyncData> syncRes = iamUserService.receiveIamUserData(encryptBody);
                    if(R.isSuccess(syncRes)){
                        success = true;
                    }
                }

                // 如果失败则重试
                if (!success) {
                    log.error("IAM员工信息保存队列第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }

            if (success) {
                /*
                 * 确认消息，参数说明：
                 * long deliveryTag：唯一标识 ID。
                 * boolean multiple：是否批处理，当该参数为 true 时，
                 * 则可以一次性确认 deliveryTag 小于等于传入值的所有消息。
                 */
                channel.basicAck(deliveryTag, false);
                log.info("保存IAM员工信息成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("保存IAM员工信息失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("保存IAM员工信息出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }

    }

    /**
     * iam死信队列
     *
     * @author shijunyi
     */
    @RabbitListener(queues = RabbitmqFocIamConfig.DEAD_QUEUE_NAME_IAM)
    public void deadSaveIamUser(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("rabbitmq消费者[iam]: 死信队列收到消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            // 进入死信队列
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            throw e;
        }
    }
}

package cn.wilmar.work.rabbitmq;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqWorkFlawCreateConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.work.service.impl.EpmpendingFlowServiceImpl;
import cn.wilmar.work.service.impl.ProcessExceptionPendingServiceImpl;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * @author shijunyi
 * @version 1.0
 * @description: 生成瑕疵代办 rabbitmq的消费者
 */
@Slf4j
@Component
public class FlawCreateConsumer {
    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    private final EpmpendingFlowServiceImpl epmpendingFlowService;

    @Autowired
    public FlawCreateConsumer(EpmpendingFlowServiceImpl epmpendingFlowService) {
        this.epmpendingFlowService = epmpendingFlowService;
    }


    /**
     * 解析审核结果(S3)并保存的consumer
     * @author shijunyi
     */
    @RabbitListener(queues = RabbitmqWorkFlawCreateConfig.QUEUE_NAME_FLAW)
    public void flawCreate(Message message, Channel channel) throws IOException, InterruptedException {
        String messageBody = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("rabbitmq消费者接收瑕疵代办生成",messageBody);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            // 关键修正：使用TypeReference指定泛型类型为Map<String, Object>
            RabbitmqMessageEntity<Map<String, Object>> messageEntity =
                    JSONUtil.toBean(messageBody, new TypeReference<RabbitmqMessageEntity<Map<String, Object>>>() {}, false);

            // 从dataMap中获取参数
            Map<String, Object> dataMap = messageEntity.getData();
            // 获取documentNumber和pushTimes并做类型转换
            String documentNumber = (String) dataMap.get("documentNumber");
            Integer pushTimes = (Integer) dataMap.get("pushTimes");
            String  userCode =(String) dataMap.get("userCode");
            String  nickName = (String) dataMap.get("nickName");
            String  myDept = (String) dataMap.get("myDept");
            String  myTeam =  (String) dataMap.get("myTeam");

            log.info("mydept",myDept);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                // 解析保存审核结果报文
                if(StringUtils.isNotEmpty(documentNumber)){
                    success = epmpendingFlowService.processSingle(documentNumber,pushTimes,userCode,nickName,myDept,myTeam);
                }
                // 如果失败则重试
                if (!success) {
                    log.error("rabbitmq消费者[接收瑕疵待办生成]:第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }
            // 消费成功
            if (success){
                channel.basicAck(deliveryTag, false);
                log.info("rabbitmq消费者[接收瑕疵待办生成]: 接收瑕疵待办的生成成功!");
            }
            // 所有重试均失败，进入死信队列
            else{
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("rabbitmq消费者[接收瑕疵待办生成]: 接收瑕疵待办的生成失败, 报文信息：{}", messageBody);
            }
        }catch(Exception e){
            log.error("rabbitmq消费者[接收瑕疵待办生成]: 接收瑕疵待办生成发生异常，原因：{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * 瑕疵代办生成死信
     *
     * @author shijunyi
     */
    @RabbitListener(queues = RabbitmqWorkFlawCreateConfig.DEAD_QUEUE_NAME_FLAW)
    public void deadSaveEpmStatus(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("rabbitmq消费者[接收瑕疵待办生成]: 死信队列收到消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            // 进入死信队列
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            throw e;
        }
    }
}

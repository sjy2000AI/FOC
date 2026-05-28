package cn.wilmar.acrc.rabbitmq;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.factory.AcrcWorkflowInvalidOperator;
import cn.wilmar.acrc.factory.AcrcWorkflowInvalidOperatorFactory;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.common.rabbitmq.config.RabbitmqWorkflowInvalidConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @Description: Acrc流程作废的消费者
 * @Author: xinpu
 * @Date: 2024-10-25 9:53
 * @Version: v1.0
 **/
@Component
@Slf4j
public class AcrcWorkflowInvalidConsumer {

    private final ICommCcpHeadService headService;
    private final AsyncLogService asyncLogService;
    //重试次数
    private static final int MAX_RETRIES = 3;
    //重试间隔(秒)
    private static final long RETRY_INTERVAL = 5;

    @Autowired
    public AcrcWorkflowInvalidConsumer(ICommCcpHeadService headService, AsyncLogService asyncLogService) {
        this.headService = headService;
        this.asyncLogService = asyncLogService;
    }

    @RabbitListener(queues = RabbitmqWorkflowInvalidConfig.QUEUE_NAME_ACRC)
    public void workflowInvalid(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("流程作废信息：{}", body);
        // 重试次数
        int retryCount = 0;
        AtomicBoolean success = new AtomicBoolean(false);
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            //create新的JSONConfig，设置不区分大小写
            JSONObject jsonObj = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            FlowTaskVo taskVo = JSONUtil.toBean(jsonObj, FlowTaskVo.class);
            log.info("流程作废信息转实体类：{}", taskVo);
            // 消费失败并且重试次数<=重试上限次数
            while (!success.get() && retryCount < MAX_RETRIES) {
                retryCount++;
                if (ObjectUtil.isNotEmpty(taskVo)) {
                    String flowInstanceId = taskVo.getFlowInstanceId();
                    // 查询表头数据
                    Optional.ofNullable(headService.searchHeadByFlowInstanceId(flowInstanceId))
                            .ifPresent(
                                    ccpHead -> {
                                        String procType = ccpHead.getProcType();
                                        Optional<AcrcWorkflowInvalidOperator> operator = AcrcWorkflowInvalidOperatorFactory.getOperation(procType);
                                        if (operator.isPresent()) {
                                            success.set(operator.get().workflowInvalid(ccpHead));
                                        } else {
                                            //如果不存在响应的要处理的流程类型，手动ACK
                                            try {
                                                success.set(true);
                                                channel.basicAck(deliveryTag, false);
                                            } catch (IOException e) {
                                                log.error("流程作废ACK失败", e);
                                            }
                                        }
                                    }
                            );
                }
                // 如果失败则重试
                if (!success.get()) {
                    log.error("第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }
            if (success.get()) {
                /*
                 * 确认消息，参数说明：
                 * long deliveryTag：唯一标识 ID。
                 * boolean multiple：是否批处理，当该参数为 true 时，
                 * 则可以一次性确认 deliveryTag 小于等于传入值的所有消息。
                 */
                channel.basicAck(deliveryTag, false);
                log.info("流程作废定时任务执行完成!");
            } else {
                /*
                 * 试多次之后仍失败，进入死信队列
                 * 消息应答方式：
                 * basicAck用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息,可以将其丢弃了;
                 * basicNack用于否定确认;
                 * basicReject用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
                 * 第二个参数Multiple：
                 * true代表批量应答channel上未应答的消息，比如说channel上有传送tag的消息5,6,7,8，当前tag是8，那么此时5-8的这些还未应答的消息都会被确认收到消息应答
                 * false同上面相比，只会应答tag=8的消息，5,6,7这3个消息依然会不被确认收到消息应答
                 */
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("流程作废失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("流程作废失败，异常信息：{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * 流程作废死信队列
     *
     * @param: message
     * @param: channel
     */
    @RabbitListener(queues = RabbitmqWorkflowInvalidConfig.DEAD_QUEUE_NAME_ACRC)
    public void deadDeleteDraft(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("对账模块死信队列收到流程作废消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            /*
             * 消息应答方式：
             * channel.basicAck 用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息，可以将其丢弃了;
             * channel.basicNack 用于否定确认;
             * channel.basicReject 用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
             */
            SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
            sysDeadQueueLog.setMessageEntity(body);
            sysDeadQueueLog.setServiceDesc("对账模块流程作废队列");
            sysDeadQueueLog.setExchangeName(RabbitmqWorkflowInvalidConfig.EXCHANGE_NAME);
            sysDeadQueueLog.setQueueName(RabbitmqWorkflowInvalidConfig.QUEUE_NAME_ACRC);
            sysDeadQueueLog.setRoutingKey(RabbitmqWorkflowInvalidConfig.QUEUE_NAME_ACRC_ROUTING_KEY_FULL);
            sysDeadQueueLog.setCreateTime(new Date());

            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("对账模块流程作废死信队列处理异常：{}", e.getMessage());
        }
    }
}

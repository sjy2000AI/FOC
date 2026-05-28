package cn.wilmar.acrc.rabbitmq;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.service.IAcrcFormStacService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.common.rabbitmq.config.RabbitmqAutoMatchRvConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.rabbitmq
 * @ClassName: SatcAutoMtchRvConsumer
 * @Description: 自动匹配RV单消费者
 * @Author: yangmingrui
 * @CreateAt: 2025-05-16 16:15
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-05-16 16:15
 * @Comments: 自动匹配RV单消费者
 * @version: V1.0
 */
@Slf4j
@Component
public class SatcAutoMtchRvConsumer {

    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    private final IAcrcFormStacService stacService;

    private final AsyncLogService asyncLogService;

    private final IProcessService processService;

    private final ICommCcpHeadService headService;

    @Autowired
    public SatcAutoMtchRvConsumer(IAcrcFormStacService stacService,
                                  AsyncLogService asyncLogService,
                                  IProcessService processService,
                                  ICommCcpHeadService headService) {
        this.stacService = stacService;
        this.asyncLogService = asyncLogService;
        this.processService = processService;
        this.headService = headService;
    }

    @RabbitListener(queues = RabbitmqAutoMatchRvConfig.QUEUE_NAME_AUTO_MTCH_RV)
    public void autoMatchRv(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("消费者已收到自动匹配RV单的消息:{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        String businessId = null;
        try {
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                businessId = messageEntity.getData().toString();
                if (StringUtils.isNotEmpty(businessId)) {
                    //自动匹配RV单及未清明细
                    log.info("开始自动匹配RV单及未清明细,业务ID:{}", businessId);
                    success = stacService.autoMatchRvUnPaid(businessId);
                    log.info("自动匹配RV单及未清明细结束,业务ID:{},匹配结果{}", businessId, success);
                }
                // 如果失败则重试
                if (!success) {
                    log.error("自动匹配RV单队列第{}次消费失败{}",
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
                log.info("自动匹配RV单成功!");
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
                log.error("自动匹配RV单失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            //如果自动匹配RV单或者清账报错，则需要结束等待节点，回到共享节点; 比如超时，会返回html格式，按照json转object会报错
            CommCcpHead ccpHead = headService.searchHeadByBusinessId(businessId);
            String flowInstanceId = ccpHead.getFlowInstanceId();
            if(ObjectUtil.isNotEmpty(ccpHead) && StringUtils.isNotEmpty(flowInstanceId)){
                processService.completeWaitTask(flowInstanceId, StacConstant.COMM_RESULT_Y);
            }

            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("自动匹配RV单队列消费失败：", e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = RabbitmqAutoMatchRvConfig.DEAD_QUEUE_NAME_AUTO_MTCH_RV)
    public void handleQueue(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("自动匹配RV单死信队列收到处理失败消息：{} MessageProperties={}  deliveryTag={}",
                body, message.getMessageProperties(), deliveryTag);
        try {
            /*
             * 消息应答方式：
             * channel.basicAck 用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息，可以将其丢弃了;
             * channel.basicNack 用于否定确认;
             * channel.basicReject 用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
             */
            if (StringUtils.isNotEmpty(body)) {
                RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
                sysDeadQueueLog.setMessageEntity(body);
                sysDeadQueueLog.setServiceDesc("自动匹配RV单");
                sysDeadQueueLog.setExchangeName(RabbitmqAutoMatchRvConfig.EXCHANGE_NAME);
                sysDeadQueueLog.setQueueName(RabbitmqAutoMatchRvConfig.QUEUE_NAME_AUTO_MTCH_RV);
                sysDeadQueueLog.setRoutingKey(messageEntity.getRoutingKey());
                sysDeadQueueLog.setCreateTime(new Date());
                asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            }
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("自动匹配RV单死信队列处理异常：{}", e.toString());
        }
    }

}

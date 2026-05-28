package cn.wilmar.acrc.rabbitmq;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.DiffFormInventoryItem;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IDiffFormInventoryItemService;
import cn.wilmar.acrc.service.IDiffFormInventoryService;
import cn.wilmar.acrc.util.InventoryUtils;
import cn.wilmar.common.rabbitmq.config.RabbitmqOaBroadcastConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.rabbitmq
 * @ClassName: AcrcInventoryConsumer
 * @Description: 盘盈亏队列消费者
 * @Author: yangmingrui
 * @CreateAt: 2024-07-18 22:08
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-07-18 22:08
 * @Comments: 盘盈亏队列消费者-处理盘盈亏MQ相关逻辑
 * @version: V1.0
 */
@Component
@Slf4j
public class AcrcInventoryConsumer {

    private final AsyncLogService asyncLogService;
    private final ICommCcpHeadService commCcpHeadService;
    private final IDiffFormInventoryItemService inventoryItemService;
    private final IDiffFormInventoryService inventoryService;

    public AcrcInventoryConsumer(AsyncLogService asyncLogService,
                                 ICommCcpHeadService commCcpHeadService,
                                 IDiffFormInventoryItemService inventoryItemService,
                                 IDiffFormInventoryService inventoryService) {
        this.asyncLogService = asyncLogService;
        this.commCcpHeadService = commCcpHeadService;
        this.inventoryItemService = inventoryItemService;
        this.inventoryService = inventoryService;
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
     * @MethodName: deadExcuteInventory
     * @Description: 使用延迟队列执行盘盈亏操作
     * @Author: yangmingrui
     * @Date: 2024/7/18 22:17
     * @param: message
     * @param: channel
     */
    @RabbitListener(queues = RabbitmqOaBroadcastConfig.DEAD_QUEUE_INVENTORY)
    public void deadExcuteInventory(Message message, Channel channel) throws IOException {
        //使用死信队列实现延迟队列的效果，该队列TTL设置为1分钟，1分钟后超时进入私信队列，再进行业务逻辑处理
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        log.info("消费者已收到盘盈亏处理消息:{}", body);

        SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
        sysDeadQueueLog.setMessageEntity(body);
        sysDeadQueueLog.setServiceDesc("盘盈亏处理");
        sysDeadQueueLog.setExchangeName(RabbitmqOaBroadcastConfig.EXCHANGE_NAME);
        sysDeadQueueLog.setQueueName(RabbitmqOaBroadcastConfig.QUEUE_NAME_INVENTORY);
        sysDeadQueueLog.setRoutingKey(RabbitmqOaBroadcastConfig.ROUTING_KEY_INVENTORY);
        sysDeadQueueLog.setCreateTime(new Date());

        // 重试次数
        int retryCount = 0;
        boolean success = false;
        String flowInstanceId = null;
        String businessId = null;
        try {
            //转化消息
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            FlowTaskResult flowTaskResult = JSONUtil.toBean(jsonObject, FlowTaskResult.class);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                if (ObjectUtil.isNotEmpty(flowTaskResult)) {
                    flowInstanceId = flowTaskResult.getOaRequestId();
                    List<CommCcpHead> commHeadList = commCcpHeadService.list(new LambdaQueryWrapper<CommCcpHead>()
                            .eq(CommCcpHead::getFlowInstanceId, flowInstanceId));
                    if (CollUtil.isNotEmpty(commHeadList)) {
                        CommCcpHead head = commHeadList.getFirst();
                        businessId = head.getBusinessId();
                        List<DiffFormInventoryItem> itemList = inventoryItemService.searchByBusinessId(businessId);
                        //调用盘盈亏接口
                        R<Boolean> rs = inventoryService.excuteSapInventory(head, itemList);
                        success = rs.getData();
                    }
                }
                if (!success) {
                    log.error("第{}次消费失败{}",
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
                log.info("盘盈亏处理成功!");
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
                log.error("盘盈亏处理失败, 参数信息：{}", body);
                //处理失败，记录到日志表
                asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            }
        } catch (Exception e) {
            //如果盘盈亏报错，则需要结束等待节点，回到申请人节点; 比如超时，会返回html格式，按照json转object会报错
            CommCcpHead commHead = commCcpHeadService.searchHeadByBusinessId(businessId);
            InventoryUtils.completeWaitNode(flowInstanceId, 0, commHead);

            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("盘盈亏处理出现异常, 参数信息：{}，异常信息：{}", body, e.toString());
            //处理失败，记录到日志表
            sysDeadQueueLog.setErrorMsg(StringUtils.substring(e.toString(), 0, 2000));
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
        } finally {
            //消息确认
            channel.basicAck(deliveryTag, false);
        }
    }

}

package cn.wilmar.work.rabbitmq;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqWorkflowCompleteConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.work.domain.Flawpending;
import cn.wilmar.work.domain.Suggestion;
import cn.wilmar.work.factory.FocWorkflowOperator;
import cn.wilmar.work.factory.FocWorkflowOperatorFactory;
import cn.wilmar.work.service.IFlawpendingService;
import cn.wilmar.work.service.ISuggestionService;
import cn.wilmar.work.util.MultiTableQueryResult;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.core.utils.StringUtils;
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
 * @author shijunyi
 * @version 1.0
 * @description: 瑕疵待办消费者
 */
@Component
@Slf4j
public class FocWorkflowCompleteConsumer {

    private final AsyncLogService logService;

    private final IFlawpendingService flawpendingService;

    private final ISuggestionService suggestionService;
    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;

    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    @Autowired
    public FocWorkflowCompleteConsumer(AsyncLogService logService, IFlawpendingService flawpendingService, ISuggestionService suggestionService) {
        this.logService = logService;
        this.flawpendingService = flawpendingService;
        this.suggestionService = suggestionService;
    }

    /**
     * 死信队列
     *
     * @param message:
     * @param channel:
     * @return: void
     * @author: shijunyi
     */
    @RabbitListener(queues = RabbitmqWorkflowCompleteConfig.DEAD_QUEUE_NAME_FOC)
    public void deadSaveItemProcess(Message message, Channel channel) throws IOException {
        //使用死信队列实现延迟队列的效果，该队列TTL设置为1分钟，1分钟后超时进入私信队列，再进行业务逻辑处理
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("FOC瑕疵服务延迟队列收到流程结束的消息：{}", body);

        SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
        sysDeadQueueLog.setMessageEntity(body);
        sysDeadQueueLog.setServiceDesc("FOC瑕疵服务延迟队列收到流程结束后的业务逻辑处理");
        sysDeadQueueLog.setExchangeName(RabbitmqWorkflowCompleteConfig.EXCHANGE_NAME);
        sysDeadQueueLog.setQueueName(RabbitmqWorkflowCompleteConfig.QUEUE_NAME_FOC);
        sysDeadQueueLog.setRoutingKey(RabbitmqWorkflowCompleteConfig.QUEUE_NAME_FOC_ROUTING_KEY_FULL);
        sysDeadQueueLog.setCreateTime(new Date());

        // 重试次数
        int retryCount = 0;
        AtomicBoolean success = new AtomicBoolean(false);
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            //create新的JSONConfig，设置不区分大小写
            JSONObject jsonObj = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            FlowTaskResult flowTaskResult = JSONUtil.toBean(jsonObj, FlowTaskResult.class);
            // 消费失败并且重试次数<=重试上限次数
            while (!success.get() && retryCount < MAX_RETRIES) {
                retryCount++;
                if (ObjectUtil.isNotEmpty(flowTaskResult)) {
                    String flowInstanceId = flowTaskResult.getOaRequestId();
                    String actionDomainAccount = flowTaskResult.getCurrentOperatorNodeInfo().getActionDomainAccount();
                    MultiTableQueryResult queryResult = queryFlowInstanceIdInMultiTables(flowInstanceId);
                    if (queryResult.isExist()) {
                        // 任意表查到数据：执行业务逻辑
                        Optional<FocWorkflowOperator> operator = FocWorkflowOperatorFactory.getOperation(queryResult.getProcType());
                        if (operator.isPresent()) {
                            // 操作器存在，执行业务逻辑并设置成功状态
                            success.set(operator.get().workflowComplete(flowInstanceId,actionDomainAccount));
                        } else {
                            // 操作器不存在，手动确认消息并终止循环
                            try {
                                success.set(true);
                                channel.basicAck(deliveryTag, false);
                                log.warn("操作器不存在，procType: {}，已确认消息，flowInstanceId: {}", queryResult.getProcType(), flowInstanceId);
                            } catch (IOException e) {
                                log.error("操作器不存在时确认消息失败，flowInstanceId: {}", flowInstanceId, e);
                            }
                        }
                    }else{
                        log.warn("flowInstanceId: {} 在Flawpending和Suggestion表中均不存在，直接结束处理", flowInstanceId);
                        success.set(true);
                    }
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
                log.info("FOC瑕疵收到流程结束消息后业务逻辑处理成功!");
            } else {
                log.error("FOC瑕疵收到流程结束消息后业务逻辑处理失败, 参数信息：{}", body);
                //处理失败，记录到日志表
                logService.saveDeadQueueLog(sysDeadQueueLog);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("FOC瑕疵收到流程结束消息后业务逻辑处理出现异常, 参数信息：{}，异常信息：{}", body, e.toString());
            //处理失败，记录到日志表
            sysDeadQueueLog.setErrorMsg(StringUtils.substring(e.toString(), 0, 2000));
            logService.saveDeadQueueLog(sysDeadQueueLog);
        } finally {
            channel.basicAck(deliveryTag, false);
        }
    }


    // ========== 新增：多表查询核心方法 ==========
    private MultiTableQueryResult queryFlowInstanceIdInMultiTables(String flowInstanceId) {
        // 1. 先查主表 Flawpending（保持原有逻辑）
        try {
            Optional<Flawpending> flawpendingOpt = flawpendingService.queryFlowInstanceId(flowInstanceId);
            if (flawpendingOpt.isPresent()) {
                log.info("主表Flawpending查到数据，flowInstanceId: {}", flowInstanceId);
                return new MultiTableQueryResult(true, flawpendingOpt.get().getProcType());
            }
        } catch (Exception e) {
            log.error("查询主表Flawpending失败，flowInstanceId: {}", flowInstanceId, e);
        }

        // 2. 查其他表（示例：TableA、TableB，根据实际业务替换）
        try {
            Optional<Suggestion> suggestionOpt = suggestionService.queryFlowInstanceId(flowInstanceId);
            if (suggestionOpt.isPresent()) {
                log.info("表Suggestion查到数据，flowInstanceId: {}", flowInstanceId);
                return new MultiTableQueryResult(true, suggestionOpt.get().getProcType());
            }
        } catch (Exception e) {
            log.error("查询表Suggestion失败，flowInstanceId: {}", flowInstanceId, e);
        }

        // 3. 所有表都没查到（或查询异常）
        log.info("所有表均未查到flowInstanceId: {} 的数据", flowInstanceId);
        return new MultiTableQueryResult(false, null);
    }
}

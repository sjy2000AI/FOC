package cn.wilmar.flowable.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqWorkflowInvalidConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.flowable.rabbitmq.OaBroadcastProducer;
import cn.wilmar.flowable.rabbitmq.WorkflowInvalidProducer;
import org.apache.commons.lang3.StringUtils;

/**
 * @author zhoum
 * @description Mq相关工具类
 * @date 2024年10月10日 11:54
 */
public class RabbitMqUtil {

    /**
     * OA广播通用接口推送到mq
     *
     * @return WxUserId
     */
    public static void produceOaBroadcast(OaBroadcastProducer oaBroadcastProducer,
                                          FlowTaskResult taskResult,
                                          String routingKey) {
        if(oaBroadcastProducer == null || taskResult == null || StringUtils.isEmpty(routingKey)){
            return;
        }

        RabbitmqMessageEntity<FlowTaskResult> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceDescription("OA广播通用接口");
        messageEntity.setData(taskResult);
        messageEntity.setRoutingKey(routingKey);
        oaBroadcastProducer.sendMessage(messageEntity);
    }

    /**
     * @Description 流程作废推送mq
     * @param workflowInvalidProducer 流程作废mq生产者
     * @param taskVo 作废流程信息
     * @Author xinpu
     * @Date 2024-10-25 15:15
     */
    public static void produceWorkflowInvalid(WorkflowInvalidProducer workflowInvalidProducer, FlowTaskVo taskVo) {
        if(workflowInvalidProducer == null || taskVo == null){
            return;
        }
        RabbitmqMessageEntity<FlowTaskVo> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceDescription("流程作废");
        messageEntity.setRoutingKey(RabbitmqWorkflowInvalidConfig.ROUTING_KEY);
        messageEntity.setData(taskVo);
        workflowInvalidProducer.sendMessage(messageEntity);
    }

}

package com.ruoyi.system.rabbitmq;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqMuleIBroadcastDataConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import com.ruoyi.system.domain.IamSyncData;
import com.ruoyi.system.domain.vo.mdm.*;
import com.ruoyi.system.factory.BasicAndRelationOperator;
import com.ruoyi.system.factory.BasicAndRelationOperatorFactory;
import com.ruoyi.system.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: MULE广播的数据的消费者
 * @date 2024/2/2 10:39
 */
@Slf4j
@Component
public class MuleBroadcastDataConsumer {

    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;
    private final IMdmSapDelvoService sapDelvoService;
    private final IMdmSapInvoiceService sapInvoiceService;
    private final IMdmSapSoService sapSoService;
    private final IMdmHrDataService mdmHrDataService;
    private final IMdmSapMaterialService sapMaterialService;
    private final AsyncLogService asyncLogService;
    private final IIamUserService iamUserService;
    @Autowired
    public MuleBroadcastDataConsumer(IMdmSapDelvoService sapDelvoService,
                                     IMdmSapInvoiceService sapInvoiceService,
                                     IMdmSapSoService sapSoService,
                                     IMdmHrDataService mdmHrDataService,
                                     IMdmSapMaterialService sapMaterialService,
                                     AsyncLogService asyncLogService, IIamUserService iamUserService) {
        this.sapDelvoService = sapDelvoService;
        this.sapInvoiceService = sapInvoiceService;
        this.sapSoService = sapSoService;
        this.mdmHrDataService = mdmHrDataService;
        this.sapMaterialService = sapMaterialService;
        this.asyncLogService = asyncLogService;
        this.iamUserService = iamUserService;
    }

    //    @RabbitListener(queues = RabbitmqMuleIBroadcastDataConfig.QUEUE_NAME_BASIC)
    public void saveBasicData(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("MULE广播的关联关系数据保存队列收到数据{}", body);
        saveBasicAndRelationData(message, channel);
    }

    //    @RabbitListener(queues = RabbitmqMuleIBroadcastDataConfig.QUEUE_NAME_RELATION)
    public void saveRelationData(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("MULE广播的关联关系数据保存队列收到数据{}", body);
        saveBasicAndRelationData(message, channel);
    }


    private void saveBasicAndRelationData(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            BasicAndRelationDataRequest request = JSONUtil.toBean(jsonObject, BasicAndRelationDataRequest.class);
            String serviceName = request.getServiceName();
            List<EvaRelations> list = request.getBody();
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                //保存数据
                Optional<BasicAndRelationOperator> optionalOperation = BasicAndRelationOperatorFactory.getOperation(serviceName);
                if (!optionalOperation.isPresent()) {
                    log.info("MULE广播的数据，保存队列次消费失败,未找到处理器:{} ", serviceName);
                    // 未找到处理器直接视为成功
                    success = true;
                    break;
                }
                BasicAndRelationOperator targetOperation = optionalOperation.get();
                if (CollUtil.isNotEmpty(list)) {
                    success = targetOperation.saveData(list);
                }
                // 如果失败则重试
                if (!success) {
                    log.error("MULE广播的数据:{} 保存队列第{}次消费失败{}",
                            serviceName,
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
                log.info("MULE广播的数据:{} 保存成功!", serviceName);
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("MULE广播的数据:{} 保存失败, 参数信息：{}", serviceName, body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("MULE广播的关联关系数据保存时出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * @MethodName: saveSapDelvoData
     * @Description: 保存SAP提单数据的consumer
     * @Author: yangmingrui
     * @Date: 2024/2/21 15:33
     * @param: message
     * @param: channel
     */
//    @RabbitListener(queues = RabbitmqMuleIBroadcastDataConfig.QUEUE_NAME_SAP_DELVO)
    public void saveSapDelvoData(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
//        log.info("SAP提单数据保存队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            //create新的JSONConfig，设置不区分大小写
            JSONArray sapDelvoArray = JSONUtil.parseArray(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            List<SapDelvoIdoc> list = JSONUtil.toList(sapDelvoArray, SapDelvoIdoc.class);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                //保存SAP提单数据
                success = sapDelvoService.receiveSapDelvoData(list);
                // 如果失败则重试
                if (!success) {
                    log.error("SAP提单数据保存队列第{}次消费失败{}",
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
//                log.info("保存SAP提单数据成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("保存SAP提单数据失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("保存SAP提单数据时出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }


    /**
     * @MethodName: saveSapSoData
     * @Description: 保存SAP销售订单数据的consumer
     * @Author: yangmingrui
     * @Date: 2024/2/21 15:33
     * @param: message
     * @param: channel
     */
//    @RabbitListener(queues = RabbitmqMuleIBroadcastDataConfig.QUEUE_NAME_SAP_SO)
    public void saveSapSoData(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
//        log.info("SAP销售订单数据保存队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            //create新的JSONConfig，设置不区分大小写
            JSONArray sapSoArray = JSONUtil.parseArray(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            List<SapSoIdoc> list = JSONUtil.toList(sapSoArray, SapSoIdoc.class);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                //保存SAP销售订单数据
                success = sapSoService.receiveSapSoData(list);
                // 如果失败则重试
                if (!success) {
                    log.error("SAP销售订单数据保存队列第{}次消费失败{}",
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
//                log.info("保存SAP销售订单数据成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("保存SAP销售订单数据失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("保存SAP销售订单数据时出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * @MethodName: saveSapInvoiceData
     * @Description: 保存SAP系统发票数据的consumer
     * @Author: yangmingrui
     * @Date: 2024/2/21 15:33
     * @param: message
     * @param: channel
     */
//    @RabbitListener(queues = RabbitmqMuleIBroadcastDataConfig.QUEUE_NAME_SAP_INVOICE)
    public void saveSapInvoiceData(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
//        log.info("SAP系统发票数据保存队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            //create新的JSONConfig，设置不区分大小写
            JSONArray sapInvoiceArray = JSONUtil.parseArray(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            List<SapInvoiceIdoc> list = JSONUtil.toList(sapInvoiceArray, SapInvoiceIdoc.class);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                //保存SAP系统发票数据
                success = sapInvoiceService.receiveSapInvoiceData(list);
                // 如果失败则重试
                if (!success) {
                    log.error("SAP系统发票数据保存队列第{}次消费失败{}",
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
//                log.info("保存SAP系统发票数据成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("保存SAP系统发票数据失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("保存SAP系统发票数据时出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * 保存SAP HR员工信息
     *
     * @param message
     * @param channel
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/3/14 10:38
     */
//    @RabbitListener(queues = RabbitmqMuleIBroadcastDataConfig.QUEUE_NAME_HR_USER)
    public void saveSapHrUser(Message message, Channel channel) throws Exception {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("SAP HR员工信息保存队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            List<MdmHrEmplVO> hrUserList = JSONUtil.toList(JSONUtil.parseArray(
                    messageEntity.getData(), JSONConfig.create().setIgnoreCase(true)), MdmHrEmplVO.class);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                //保存SAP HR员工信息
                if (CollUtil.isNotEmpty(hrUserList)) {
                    success = mdmHrDataService.receiveHrEmplData(hrUserList);
                }
                // 如果失败则重试
                if (!success) {
                    log.error("SAP HR员工信息保存队列第{}次消费失败{}",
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
                log.info("保存SAP HR员工信息成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("保存SAP HR员工信息失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("保存SAP HR员工信息出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * 保存SAP HR组织信息
     *
     * @param message
     * @param channel
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/3/14 10:41
     */
//    @RabbitListener(queues = RabbitmqMuleIBroadcastDataConfig.QUEUE_NAME_HR_ORG)
    public void saveSapHrOrg(Message message, Channel channel) throws Exception {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("SAP HR组织信息保存队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            JSONArray hrOrgArray = JSONUtil.parseArray(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            List<MdmHrOrgVO> hrOrgList = JSONUtil.toList(hrOrgArray, MdmHrOrgVO.class);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                //保存SAP HR组织信息
                if (CollUtil.isNotEmpty(hrOrgList)) {
                    success = mdmHrDataService.receiveHrOrgData(hrOrgList);
                }
                // 如果失败则重试
                if (!success) {
                    log.error("SAP HR组织信息保存队列第{}次消费失败{}",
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
                log.info("保存SAP HR组织信息成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("保存SAP HR组织信息失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("保存SAP HR组织信息出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * @MethodName: saveSapMaterialData
     * @Description: 保存物料主数据
     * @Author: yangmingrui
     * @Date: 2024/3/21 18:01
     * @param: message
     * @param: channel
     */
//    @RabbitListener(queues = RabbitmqMuleIBroadcastDataConfig.QUEUE_NAME_SAP_MAT)
    public void saveSapMaterialData(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("SAP物料主数据保存队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            //create新的JSONConfig，设置不区分大小写
            JSONArray sapMatArray = JSONUtil.parseArray(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            List<SapMaterialIdoc> list = JSONUtil.toList(sapMatArray, SapMaterialIdoc.class);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                //保存SAP物料主数据
                success = sapMaterialService.receiveSapMaterialData(list);
                // 如果失败则重试
                if (!success) {
                    log.error("SAP物料主数据保存队列第{}次消费失败{}",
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
//                log.info("保存SAP物料主数据成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("保存SAP物料主数据失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("保存SAP物料主数据时出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * 保存IAM员工信息
     *
     * @param message
     * @param channel
     * @return: void
     * @author: zhouming
     * @date 2024年8月5日 16:10
     */
    @RabbitListener(queues = RabbitmqMuleIBroadcastDataConfig.QUEUE_NAME_IAM_USER)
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
                    if (R.isSuccess(syncRes)) {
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

    //    @RabbitListener(queues = RabbitmqMuleIBroadcastDataConfig.DEAD_QUEUE_NAME)
    public void deadMuleBroadcastData(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("MULE广播死信队列消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            /*
             * 消息应答方式：
             * channel.basicAck 用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息，可以将其丢弃了;
             * channel.basicNack 用于否定确认;
             * channel.basicReject 用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
             */
            RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
            sysDeadQueueLog.setMessageEntity(body);
            sysDeadQueueLog.setServiceDesc("MULE广播队列");
            sysDeadQueueLog.setExchangeName(RabbitmqMuleIBroadcastDataConfig.EXCHANGE_NAME);
            sysDeadQueueLog.setRoutingKey(messageEntity.getRoutingKey());
            sysDeadQueueLog.setCreateTime(new Date());
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);

            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("MULE广播死信队列处理异常：{}", e.getMessage());
        }
    }


}

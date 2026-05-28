package cn.wilmar.acrc.rabbitmq;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.*;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.common.rabbitmq.config.RabbitmqAcrcBatchConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.rabbitmq
 * @ClassName: AcrcBatchConsumer
 * @Description: 生成对账批次消费者
 * @Author: yangmingrui
 * @CreateAt: 2024-01-11 16:12
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-11 16:12
 * @Comments: 生成对账批次消费者
 * @version: V1.0
 */
@Component
@Slf4j
public class AcrcBatchConsumer {

    private final IAcrcCustDataService acrcCustDataService;
    private final IAcrcBatchBizLogicService acrcBatchBizLogicService;
    private final IAcrcSapWsService acrcSapWsService;
    private final AsyncLogService asyncLogService;
    private final RedisService redisService;
    private final IAcrcXforceFiDataService acrcXforceFiDataService;
    private final IAcrcFormTaxBillingInfoService taxBillingInfoService;
    private final IAcrcFormSapDataService acrcFormSapDataService;

    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    public AcrcBatchConsumer(IAcrcCustDataService acrcCustDataService,
                             IAcrcBatchBizLogicService acrcBatchBizLogicService,
                             IAcrcSapWsService acrcSapWsService,
                             AsyncLogService asyncLogService,
                             RedisService redisService,
                             IAcrcXforceFiDataService acrcXforceFiDataService,
                             IAcrcFormTaxBillingInfoService taxBillingInfoService, IAcrcFormSapDataService acrcFormSapDataService) {
        this.acrcCustDataService = acrcCustDataService;
        this.acrcBatchBizLogicService = acrcBatchBizLogicService;
        this.acrcSapWsService = acrcSapWsService;
        this.asyncLogService = asyncLogService;
        this.redisService = redisService;
        this.acrcXforceFiDataService = acrcXforceFiDataService;
        this.taxBillingInfoService = taxBillingInfoService;
        this.acrcFormSapDataService = acrcFormSapDataService;
    }

    /**
     * @MethodName: genBatch
     * @Description: 生成对账批次
     * @Author: yangmingrui
     * @Date: 2024/1/11 16:44
     * @param: message
     * @param: channel
     */
    @RabbitListener(queues = RabbitmqAcrcBatchConfig.QUEUE_NAME_GEN_BATCH)
    public void genBatch(Message message, Channel channel) throws IOException {
        log.info("消费者已收到生成对账批次消息");
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
                AcrcRuleForm acrcRuleForm = JSONUtil.toBean(jsonObject, AcrcRuleForm.class);
                if (ObjectUtil.isNotEmpty(acrcRuleForm)) {
                    /*
                     * 生成对账批次整体逻辑：
                     * 1、根据销售组织+客户+事业部，获取我司及客户待对账数据
                     * 2、数据对比
                     * 3、对比后剩余数据生成对账批次
                     */
                    //Step1:获取待对账数据，先获取客户数据，如果客户待对账数据为空，则直接结束
                    CustDataVO custDataVo = new CustDataVO();
                    custDataVo.setSalesOrg(acrcRuleForm.getSalesOrg());
                    custDataVo.setCust(acrcRuleForm.getCustomer());
                    custDataVo.setBu(acrcRuleForm.getBu());
                    custDataVo.setIsAcct(0);
                    custDataVo.setPushTime(BatchFormUtils.getPushTime(acrcRuleForm.getPushTimes()));
                    //查询待对账客户数据
                    List<AcrcFormMarketData> list = acrcCustDataService.queryCustData(custDataVo);
                    if (CollUtil.isNotEmpty(list)) {
                        //131245 按照结算单维度分开生成对账批次 2024-8-20 10:40:39-ymr
                        Map<String, List<AcrcFormMarketData>> mktDataMap = list.stream().collect(
                                Collectors.groupingBy(data ->  StringUtils.isNotEmpty(data.getDocNo()) ? data.getDocNo() : "EMPTY"));
                        if(ObjectUtil.isNotEmpty(mktDataMap)){
                            //按照结算单号生成对账批次
                            for(String docNo : mktDataMap.keySet()){
                                List<AcrcFormMarketData> subList = mktDataMap.get(docNo);
                                if(CollUtil.isNotEmpty(subList)){
                                    //转换待对账数据最小包装单位数量
                                    String checkStr = BatchFormUtils.convertMktUnit(acrcRuleForm.getBalanceCompareNumberType(), subList);
                                    //checkStr返回的是没有物料映射的物料编码，不执行后续操作，直接结束
                                    if (StringUtils.isNotEmpty(checkStr)) {
                                        checkStr = "物料编码：" + checkStr + "没有物料单位转换系数，请检查！";
                                        BatchFormUtils.saveAcctLog(
                                                acrcRuleForm.getSalesOrg(),
                                                acrcRuleForm.getCustomer(),
                                                acrcRuleForm.getBu(),
                                                AcrcConstant.LOG_OP_TYPE_GEN_BATCH,
                                                checkStr, AcrcConstant.MSG_TYPE_ERROR);
                                        //TODO 邮件或企业微信通知,记日志
                                    } else {
//                            //step2:客户数据对比
//                            //账单(对账)类型
//                            String acctType = acrcRuleForm.getBalanceAccountType();
//                            //是否开票前置即2.0流程 1-是；0-否
//                            int preInvoice = acrcRuleForm.getPreInvoice();
//                            /*
//                             * 直挂直对：直接生成对账批次
//                             * 直接账单、勾选账单-共享勾选、勾选账单-业务勾选，并且是1.0的，需要对比数据
//                             */
//                            if (!AcrcRuleConstant.ACRC_ACCOUNT_TYPE_ZGZD.equals(acctType) && 0 == preInvoice) {
//                                //按销售组织+客户+事业部查询之前对账中的对账批次，进行比对
//                                List<AcrcFormMarketData> unAcctList = acrcBatchBizLogicService.compareAcrcCustData(acrcRuleForm, list);
//                                //如果对比后有完全不一致的数据，则将这些数据生成新的对账批次
//                                if (CollUtil.isNotEmpty(unAcctList)) {
//                                    ReturnMsg rsMsg = acrcBatchBizLogicService.genBatchBySpecifiedData(acrcRuleForm, unAcctList);
//                                    success = BatchFormUtils.parseReturnMsg(rsMsg);
//                                }
//                            } else {
//                                //直接生成对账批次
//                                ReturnMsg rsMsg = acrcBatchBizLogicService.genBatchBySpecifiedData(acrcRuleForm, list);
//                                success = BatchFormUtils.parseReturnMsg(rsMsg);
//                            }
                                        //取消对比逻辑，直接生成对账批次
                                        ReturnMsg rsMsg = acrcBatchBizLogicService.genBatchBySpecifiedData4Job(acrcRuleForm, subList);
                                        success = BatchFormUtils.parseReturnMsg(rsMsg);
                                        //记录日志
                                        if (ObjectUtil.isNotEmpty(rsMsg)) {
                                            String msgTxt = MessageFormat.format("结算单号{0}，结果：{1}", docNo, JSONUtil.toJsonStr(rsMsg));
                                            BatchFormUtils.saveAcctLog(
                                                    acrcRuleForm.getSalesOrg(),
                                                    acrcRuleForm.getCustomer(),
                                                    acrcRuleForm.getBu(),
                                                    AcrcConstant.LOG_OP_TYPE_GEN_BATCH,
                                                    msgTxt, AcrcConstant.MSG_TYPE_INFO);
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        //缺少客户待对账数据，直接结束
                        success = true;
                        //记录日志
                        BatchFormUtils.saveAcctLog(
                                acrcRuleForm.getSalesOrg(),
                                acrcRuleForm.getCustomer(),
                                acrcRuleForm.getBu(),
                                AcrcConstant.LOG_OP_TYPE_AUTO_ACCT_JOB,
                                "缺少客户待对账数据,自动对账后台任务结束", AcrcConstant.MSG_TYPE_INFO);
                    }
                }
                // 如果失败则重试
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
                channel.basicAck(deliveryTag, false);
                log.info("生成对账批次定时任务执行完成!");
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
                log.error("生成对账批次失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("生成对账批次失败，异常信息：{}", e.toString());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = RabbitmqAcrcBatchConfig.QUEUE_NAME_GEN_BATCH_DIRECT)
    public void genBatchDirect(Message message, Channel channel) throws IOException {
        log.info("消费者已收到直接开票生成对账批次消息");
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
                AcrcRuleForm acrcRuleForm = JSONUtil.toBean(jsonObject, AcrcRuleForm.class);
                if (ObjectUtil.isNotEmpty(acrcRuleForm)) {
                    BaseBatchVO filter = new BaseBatchVO();
                    filter.setSalesOrg(acrcRuleForm.getSalesOrg());
                    filter.setCust(acrcRuleForm.getCustomer());
                    filter.setBu(acrcRuleForm.getBu());
                    filter.setIsAllowDirectInvoice(CommonConstants.YES_FLAG);
                    List<AcrcFormSapData> sapList =acrcFormSapDataService.querySapBasisData(filter);
                    ReturnMsg rsMsg = acrcBatchBizLogicService.genBatchBySpecifiedData4JobForDirectInvoice(acrcRuleForm, sapList);
                    success = BatchFormUtils.parseReturnMsg(rsMsg);
                    //记录日志
                    if (ObjectUtil.isNotEmpty(rsMsg)) {
                        String msgTxt = JSONUtil.toJsonStr(rsMsg);
                        BatchFormUtils.saveAcctLog(
                                acrcRuleForm.getSalesOrg(),
                                acrcRuleForm.getCustomer(),
                                acrcRuleForm.getBu(),
                                AcrcConstant.LOG_OP_TYPE_GEN_BATCH,
                                msgTxt, AcrcConstant.MSG_TYPE_INFO);
                    }
                }
                // 如果失败则重试
                if (!success) {
                    log.error("第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }
            if (success) {
                channel.basicAck(deliveryTag, false);
                log.info("直接开票生成对账批次定时任务执行完成!");
            } else {
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("直接开票生成对账批次失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            log.error("直接开票生成对账批次失败，异常信息：{}", e.toString());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = RabbitmqAcrcBatchConfig.QUEUE_NAME_INVOICE_STATUS)
    public void updateInvoiceStatus(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("消费者已收到更新对账批次开票状态消息{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                log.info("消费者已收到更新对账批次开票状态消息  data={}", JSONUtil.toJsonStr(messageEntity.getData()));
                JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
                AcrcFormBatchHead head = JSONUtil.toBean(jsonObject, AcrcFormBatchHead.class);
                if (ObjectUtil.isNotEmpty(head)) {
                    success = acrcSapWsService.invokeInvoiceStatusWs(head);
                }
                // 如果失败则重试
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
                channel.basicAck(deliveryTag, false);
                log.info("更新对账批次开票状态成功!");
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
                log.error("更新对账批次开票状态失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("更新对账批次开票状态失败, 异常信息：{}", e.toString());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = RabbitmqAcrcBatchConfig.QUEUE_NAME_UNCLEAR_STATUS)
    public void updateUnclearStatus(Message message, Channel channel) throws IOException {
        log.info("消费者已收到更新对账批次未清状态消息");
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
                AcrcFormBatchHead head = JSONUtil.toBean(jsonObject, AcrcFormBatchHead.class);
                if (ObjectUtil.isNotEmpty(head)) {
                    success = acrcSapWsService.invokeUnclearStatusWs(head);
                }
                // 如果失败则重试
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
                channel.basicAck(deliveryTag, false);
                log.info("更新对账批次未清状态成功!");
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
                log.error("更新对账批次未清状态失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("更新对账批次未清状态失败, 异常信息：{}", e.toString());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * @MethodName: deadGenBatch
     * @Description: 死信队列处理
     * @Author: yangmingrui
     * @Date: 2024/1/11 16:46
     * @param: message
     * @param: channel
     */
    @RabbitListener(queues = RabbitmqAcrcBatchConfig.DEAD_QUEUE_NAME)
    public void deadGenBatch(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("死信队列收到处理失败消息：{} MessageProperties={}  deliveryTag={}", body, message.getMessageProperties(), deliveryTag);
        try {
            /*
             * 消息应答方式：
             * channel.basicAck 用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息，可以将其丢弃了;
             * channel.basicNack 用于否定确认;
             * channel.basicReject 用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
             */
            if(StringUtils.isNotEmpty(body)){
                RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
                sysDeadQueueLog.setMessageEntity(body);
                sysDeadQueueLog.setServiceDesc("AcrcBatchConsumer");
                sysDeadQueueLog.setExchangeName(RabbitmqAcrcBatchConfig.EXCHANGE_NAME);
                sysDeadQueueLog.setQueueName(RabbitmqAcrcBatchConfig.QUEUE_NAME_GEN_BATCH);
                sysDeadQueueLog.setRoutingKey(messageEntity.getRoutingKey());
                sysDeadQueueLog.setCreateTime(new Date());
                asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            }

            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("死信队列处理异常：{}", e.toString());
        }
    }

    @RabbitListener(queues = RabbitmqAcrcBatchConfig.QUEUE_NAME_AUTO_MATCH)
    public void autoMatch(Message message, Channel channel) throws IOException {
        log.info("消费者已收到自动匹配消息");
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        //为防止前端&后台Job同时处理同一批次，需要对批次号加锁，缓存中存在lockKey说明正在操作，不能处理
        String lockKey = "";
        try{
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                JSONObject jsonObject = JSONUtil.parseObj(
                        messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
                AcrcFormBatchHead batchHead = JSONUtil.toBean(jsonObject, AcrcFormBatchHead.class);
                //执行自动对账
                if(ObjectUtil.isNotEmpty(batchHead)){
                    String batchNo = batchHead.getBatchNo();
                    lockKey = String.join(":", CacheConstants.LOCK_SCENARIO_BATCH_HANDLE, batchNo);
                    //判断当前批次是否存在锁
                    boolean hasKey = redisService.hasKey(lockKey);
                    log.info("自动执行对账获取锁{}-是否已有锁-{}",lockKey, hasKey);
                    //不存在锁的情况下，才可以执行后续处理
                    if (!hasKey) {
                        //立即加锁，防止前台同时处理
                        MasterData backendAccount = BatchFormUtils.getBackendAccount();
                        String userId = backendAccount.getValue();
                        redisService.setCacheObject(
                                lockKey, userId,
                                AcrcConstant.LOCK_LEASE_TIME, TimeUnit.SECONDS);
                        //标记删除数据恢复
//                        acrcBatchBizLogicService.withdrawMarkDeleData();
                        //执行匹配方法
                        success = acrcBatchBizLogicService.handleWriteOff4Job(batchNo, true, true, true, null);
                        //handleWriteOff4中已经调用了触发子流程、提交开票、触发通知开票流程，所以这里不需要再执行了
//                        //触发子流程
//                        List<String> msgList = new ArrayList<>();
//                        BatchFormUtils.triggerSubProcess(batchNo, true, msgList);
//                        //匹配完成直接提交金税开票，方法内部会自动判断满足条件的会自动提交金税开票
//                        acrcSapWsService.submitToInvoice(batchNo, true, msgList);
//                        //触发通知开票流程
//                        BatchFormUtils.triggerNoticeInvoiceProc(batchNo, msgList, true);
                        //记录日志
                        String logInfo = success ? "自动匹配成功" : "自动匹配失败";
                        String msgType = success ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
                        BatchFormUtils.saveAcctLog(batchHead, null, AcrcConstant.LOG_OP_TYPE_AUTO_MATCH, logInfo, msgType);
                    }
                }
                // 如果失败则重试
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
                channel.basicAck(deliveryTag, false);

                log.info("自动匹配定时任务执行完成!");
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
                log.error("自动匹配失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("自动匹配失败，异常信息：{}", e.toString());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }finally {
            //释放锁
            log.info("释放锁{}-{}",lockKey, success);
            redisService.deleteObject(lockKey);
        }
    }

    /**
     * @MethodName: receiveXforceFiData
     * @Description: 接收云砺财务数据
     * @Author: yangmingrui
     * @Date: 2024/8/22 11:06
     * @param: message
     * @param: channel
     */
    @RabbitListener(queues = RabbitmqAcrcBatchConfig.QUEUE_NAME_XFORCE_FI_DATA)
    public void receiveXforceFiData(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("消费者已收到云砺财务数据消息");
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
                XforceFinancialDataVO xforceFinancialDataVO = JSONUtil.toBean(jsonObject, XforceFinancialDataVO.class);
//                log.info("接收云砺财务数据{}", xforceFinancialDataVO);
                List<XforceReportBackRequest> reportBackList = new ArrayList<>();
                if (ObjectUtil.isNotEmpty(xforceFinancialDataVO)) {
                    //接收数据处理
                    success = acrcXforceFiDataService.receiveXforceFiData(xforceFinancialDataVO, reportBackList);
                }
                // 如果失败则重试
                if (!success) {
                    //如果是最后一次失败，则调用回告接口，通知云砺处理结果
                    if (retryCount == MAX_RETRIES) {
                        //调用回告接口
                        acrcXforceFiDataService.callXforceFiReportBackWs(xforceFinancialDataVO.getTransId(), reportBackList);
                    }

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
                channel.basicAck(deliveryTag, false);
                log.info("接收云砺财务数据成功!");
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
                log.error("接收云砺财务数据失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("接收云砺财务数据失败, 异常信息：{}", e.toString());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * @MethodName: receiveBatchBillingInfo
     * @Description: 接收金税开票信息
     * @Author: yangmingrui
     * @Date: 2024/11/28 17:40
     * @param: message
     * @param: channel
     */
    @RabbitListener(queues = RabbitmqAcrcBatchConfig.QUEUE_NAME_TAX_BILLING)
    public void receiveBatchBillingInfo(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("消费者已收到金税开票数据消息");
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
                TaxBillingInfoVo taxBillingInfoVo  = JSONUtil.toBean(jsonObject, TaxBillingInfoVo.class);
                if (ObjectUtil.isNotEmpty(taxBillingInfoVo)) {
                    //接收数据处理
                    success = taxBillingInfoService.saveBillingInfo(taxBillingInfoVo);
                }
                // 如果失败则重试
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
                channel.basicAck(deliveryTag, false);
                log.info("接收金税开票数据成功!");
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
                log.error("接收金税开票数据失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("接收金税开票数据失败, 异常信息：{}", e.toString());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = RabbitmqAcrcBatchConfig.QUEUE_NAME_BATCH_MATCH)
    public void batchMatchHandle(Message message, Channel channel) throws IOException {
        //对账批次匹配处理
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("消费者已收到对账批次匹配消息");
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
                BatchMatchParamVO batchMatchParamVO  = JSONUtil.toBean(jsonObject, BatchMatchParamVO.class);
                if (ObjectUtil.isNotEmpty(batchMatchParamVO)) {
                    //执行对账批次匹配方法
                    batchMatchParamVO.setJobTrigger(true);
                    success = acrcBatchBizLogicService.batchMatch(batchMatchParamVO);
                    BatchFormUtils.sendJobMatchSseMessage(batchMatchParamVO.getBatchNo());
                }
                // 如果失败则重试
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
                channel.basicAck(deliveryTag, false);
                log.info("对账批次匹配成功!");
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
                log.error("对账批次匹配失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("对账批次匹配失败, 异常信息：{}", e.toString());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

}

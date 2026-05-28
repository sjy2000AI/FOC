package cn.wilmar.acrc.rabbitmq;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.StacFormProc;
import cn.wilmar.acrc.domain.StacFormRvDetail;
import cn.wilmar.acrc.domain.dto.AcrcStacForm;
import cn.wilmar.acrc.domain.dto.StacResultDTO;
import cn.wilmar.acrc.service.IAcrcFormStacService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.acrc.service.IStacFormProcService;
import cn.wilmar.acrc.service.IStacFormRvDetailService;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.StacUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqOaBroadcastConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.rabbitmq
 * @ClassName: AcrcStacConsumer
 * @Description: 清账流程消费者
 * @Author: yangmingrui
 * @CreateAt: 2024-07-17 16:24
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-07-17 16:24
 * @Comments: 处理清账流程消息队列逻辑
 * @version: V1.0
 */
@Component
@Slf4j
public class AcrcStacConsumer {

    private final AsyncLogService asyncLogService;
    private final IAcrcFormStacService stacService;
    private final IStacFormRvDetailService rvDetailService;
    private final IStacFormProcService procService;
    private final IProcessService processService;
    private final ICommCcpHeadService headService;

    @Autowired
    public AcrcStacConsumer(AsyncLogService asyncLogService,
                            IAcrcFormStacService stacService,
                            IStacFormRvDetailService rvDetailService,
                            IStacFormProcService procService,
                            IProcessService processService,
                            ICommCcpHeadService headService) {
        this.asyncLogService = asyncLogService;
        this.stacService = stacService;
        this.rvDetailService = rvDetailService;
        this.procService = procService;
        this.processService = processService;
        this.headService = headService;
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
     * @MethodName: genVoucher
     * @Description: 清账处理
     * @Author: yangmingrui
     * @Date: 2024/7/17 16:27
     * @param: message
     * @param: channel
     */
    @RabbitListener(queues = RabbitmqOaBroadcastConfig.DEAD_QUEUE_ACCOUNT_VOUCHER)
    public void deadGenVoucher(Message message, Channel channel) throws IOException {
        //使用死信队列实现延迟队列的效果，该队列TTL设置为1分钟，1分钟后超时进入私信队列，再进行业务逻辑处理
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        log.info("消费者已收到清账处理消息:{}", body);

        SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
        sysDeadQueueLog.setMessageEntity(body);
        sysDeadQueueLog.setServiceDesc("清账处理");
        sysDeadQueueLog.setExchangeName(RabbitmqOaBroadcastConfig.EXCHANGE_NAME);
        sysDeadQueueLog.setQueueName(RabbitmqOaBroadcastConfig.QUEUE_NAME_ACCOUNT_VOUCHER);
        sysDeadQueueLog.setRoutingKey(RabbitmqOaBroadcastConfig.ROUTING_KEY_ACCOUNT_VOUCHER);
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
                    businessId = BatchFormUtils.getBusIdByInstId(flowInstanceId);
                    String businessType = BatchFormUtils.getBusinessType(businessId);
                    if (StringUtils.isNotEmpty(businessId)) {
                        //更新是否等待节点
                        procService.update(new LambdaUpdateWrapper<StacFormProc>()
                                .set(StacFormProc::getWaitNodeFlag, 1)
                                .eq(StacFormProc::getBusinessId, businessId));
                        //明细至共享的先自动匹配，然后清账全部在autoMatchRvUnPaid中执行
                        if (StacConstant.BUSINESS_TYPE_QZ0101.equals(businessType)) {
                            log.info("等待节点自动匹配rv及未清明细：{}", businessId);
                            stacService.autoMatchRvUnPaid(businessId);
                        } else {
                            //先处理RV单凭证行项目信息
                            stacService.handleRvBuzei(businessId);
                            List<AcrcStacForm> stacFormList = StacUtil.genStacForm(businessId);
                            if (CollUtil.isNotEmpty(stacFormList)) {
                                /*
                                 * 更新银行流水的清账状态,更新调用FOC标记HandleWaitTask = 'N'
                                 * 两次调用失败第一次会把HandleWaitTask更新为Y，第二次调用完成等待节点时只有HandleWaitTask = 'N'才会调用
                                 * 因此，每次调用前都需要HandleWaitTask = 'N'
                                 * */
                                procService.update(new LambdaUpdateWrapper<StacFormProc>()
                                        .set(StacFormProc::getHandleWaitTask, StacConstant.COMM_RESULT_N)
                                        .eq(StacFormProc::getBusinessId, businessId));
                                for (AcrcStacForm item : stacFormList) {
                                    //判断RV单是否有备注，有备注的也不需要调用接口
                                    List<StacFormRvDetail> rvList = item.getRvDetailList();
                                    boolean isRvRemark = CollUtil.isEmpty(rvList)
                                            || (CollUtil.isNotEmpty(rvList)
                                            && rvList.stream().anyMatch(obj -> StringUtils.isNotEmpty(obj.getRemarks())));
                                    if (isRvRemark) {
                                        continue;
                                    }
                                    //调用SAP记账、清账、冲销接口
                                    StacResultDTO stacResult = stacService.accountVoucherV1(item);
                                    //更新RV单的状态为清账中
                                    if (StacConstant.CHECK_STAC_AMOUNT_CODE_S == stacResult.getErrorCode()) {
                                        rvDetailService.update(new LambdaUpdateWrapper<StacFormRvDetail>()
                                                .set(StacFormRvDetail::getStacStatus, StacConstant.STAC_DOING)
                                                .eq(StacFormRvDetail::getSubProcBusid, item.getRvDetailList().getFirst().getSubProcBusid()));
                                    }
                                }
                            }
                        }
                    } else {
                        log.error("genVoucher businessId is null");
                    }
                    success = true;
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
                log.info("清账处理成功!");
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
                log.error("清账处理失败, 参数信息：{}", body);
                //处理失败，记录到日志表
                asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            }
        } catch (Exception e) {
            //如果清账报错，则需要结束等待节点，回到共享节点; 比如超时，会返回html格式，按照json转object会报错
            CommCcpHead ccpHead = headService.searchHeadByBusinessId(businessId);
            if (ObjectUtil.isNotEmpty(ccpHead) && StringUtils.isNotEmpty(flowInstanceId)) {
                processService.completeWaitTask(flowInstanceId, StacConstant.COMM_RESULT_Y);
            }

            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("清账处理出现异常, 参数信息：{}，异常信息：{}", body, e.toString());
            //处理失败，记录到日志表
            sysDeadQueueLog.setErrorMsg(StringUtils.substring(e.toString(), 0, 2000));
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
        } finally {
            //消息确认
            channel.basicAck(deliveryTag, false);
        }
    }

}

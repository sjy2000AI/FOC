package cn.wilmar.mdm.rabbitmq;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqCustomerDataConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.mdm.service.IMdmCustomerDataService;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.*;
import com.ruoyi.system.api.domain.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 保存客户主数据的消费者
 * @date 2023/12/28 10:27
 */
@Slf4j
@Component
public class CustomerDataSaveConsumer {

    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;


    private final IMdmCustomerDataService customerDataService;
    private final AsyncLogService asyncLogService;

    @Autowired
    public CustomerDataSaveConsumer(IMdmCustomerDataService customerDataService, AsyncLogService asyncLogService) {
        this.customerDataService = customerDataService;
        this.asyncLogService = asyncLogService;
    }

    /**
     * 保存客户主数据的consumer
     *
     * @param message 消息
     * @param channel 通道
     * @return: void
     * @author: zhanliangliang
     * @time: 2023/12/28 10:47
     */
    @RabbitListener(queues = RabbitmqCustomerDataConfig.QUEUE_NAME_SAVE)
    public void saveCustomerData(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("客户主数据保存队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            JSONArray customerDataArray = JSONUtil.parseArray(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            List<MdmCustomerDataVO> customerVoList = JSONUtil.toList(customerDataArray, MdmCustomerDataVO.class);
            List<MdmCustomerBasic> customerDataList = dataTransfer(customerVoList);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                //保存客户主数据
                if (CollUtil.isNotEmpty(customerDataList)) {
                    success = customerDataService.receiveCustomerData(customerDataList);
                }
                // 如果失败则重试
                if (!success) {
                    log.error("客户主数据保存队列第{}次消费失败{}",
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
                log.info("保存客户主数据成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("保存客户主数据失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("保存客户主数据发生异常：{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * 死信队列
     *
     * @param message 消息
     * @param channel 通道
     * @return: void
     * @author: zhanliangliang
     * @time: 2023/12/29 12:52
     */
    @RabbitListener(queues = RabbitmqCustomerDataConfig.DEAD_QUEUE_NAME_SAVE)
    public void deadSaveCustomerData(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("客户主数据保存死信队列收到消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
            sysDeadQueueLog.setMessageEntity(body);
            sysDeadQueueLog.setServiceDesc("客户主数据保存");
            sysDeadQueueLog.setExchangeName(RabbitmqCustomerDataConfig.EXCHANGE_NAME);
            sysDeadQueueLog.setQueueName(RabbitmqCustomerDataConfig.QUEUE_NAME_SAVE);
            sysDeadQueueLog.setRoutingKey(RabbitmqCustomerDataConfig.QUEUE_NAME_SAVE_ROUTING_KEY_FULL);
            sysDeadQueueLog.setCreateTime(new Date());

            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("客户主数据保存死信队列收到消息后处理失败, 参数信息：{}，异常信息：{}", body, e.toString());
        }
    }

    /**
     * 将客户主数据VO转换为客户主数据数据库对象
     *
     * @param customerDataVOS 将客户主数据VO
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmCustomerBasic>
     * @author: zhanliangliang
     * @time: 2024/5/9 10:24
     */
    private List<MdmCustomerBasic> dataTransfer(List<MdmCustomerDataVO> customerDataVOS) {
        if (CollUtil.isEmpty(customerDataVOS)) {
            return ListUtil.empty();
        }
        List<MdmCustomerBasic> customerDataList = new ArrayList<>();
        CopyOptions copyOptions = CopyOptions.create()
                .setIgnoreNullValue(true)
                .setIgnoreError(true);
        customerDataVOS.forEach(customerDataVO -> {
            List<MdmCustomerBasicVO> customers = customerDataVO.getCustomers();
            customers.forEach(customerBasicVO -> {
                //基础属性
                MdmCustomerBasic customerBasic = new MdmCustomerBasic();
                BeanUtil.copyProperties(customerBasicVO, customerBasic, copyOptions);
                customerBasic.setName(StringUtils.trim(customerBasicVO.getName1()) + StringUtils.trim(customerBasicVO.getName2()));
                //信贷范围
                if (CollUtil.isNotEmpty(customerBasicVO.getCreditInformation())) {
                    List<MdmCustomerArea> customerAreas = BeanUtil.copyToList(customerBasicVO.getCreditInformation(), MdmCustomerArea.class, copyOptions);
                    customerBasic.setCreditInformation(customerAreas);
                }
                //客户银行
                if (CollUtil.isNotEmpty(customerBasicVO.getBanks())) {
                    List<MdmCustomerBank> banks = new ArrayList<>();
                    customerBasicVO.getBanks().forEach(bank -> {
                        MdmCustomerBank customerBank = new MdmCustomerBank();
                        BeanUtil.copyProperties(bank, customerBank, true);
                        //获取客户银行主数据签名值
                        String signature = getCustomerBankSign(bank);
                        customerBank.setSignature(signature);
                        //空标识(01: 自然空; 02: 其他情况)
                        List<ExceptionSignInfo> exceptionSign = bank.getExceptionSign();
                        Optional.ofNullable(exceptionSign)
                                .flatMap(sign -> Optional.ofNullable(sign.getFirst()))
                                .ifPresent(s -> {
                                    String receiveFlag = CharSequenceUtil.nullToEmpty(s.getFlag());
                                    String receiveTime = CharSequenceUtil.nullToEmpty(s.getTime());
                                    String receiveSecret = CharSequenceUtil.nullToEmpty(s.getSecret());
                                    customerBank.setFlag(receiveFlag);
                                    customerBank.setTime(receiveTime);
                                    customerBank.setSecret(receiveSecret);
                                });
                        banks.add(customerBank);
                    });
                    customerBasic.setBanks(banks);
                }
                //公司代码视图
                if (CollUtil.isNotEmpty(customerBasicVO.getCompanies())) {
                    List<MdmCustomerCompany> companies = BeanUtil.copyToList(customerBasicVO.getCompanies(), MdmCustomerCompany.class, copyOptions);
                    customerBasic.setCompanies(companies);
                }
                //客户合作伙伴
                if (CollUtil.isNotEmpty(customerBasicVO.getPartners())) {
                    List<MdmCustomerPartner> partners = BeanUtil.copyToList(customerBasicVO.getPartners(), MdmCustomerPartner.class, copyOptions);
                    customerBasic.setPartners(partners);
                }
                //客户销售视图
                if (CollUtil.isNotEmpty(customerBasicVO.getSales())) {
                    List<MdmCustomerSales> sales = BeanUtil.copyToList(customerBasicVO.getSales(), MdmCustomerSales.class, copyOptions);
                    customerBasic.setSales(sales);
                }
                //客户主子关系
                if (CollUtil.isNotEmpty(customerBasicVO.getRelationship())) {
                    List<MdmCustomerRelationship> relationShips = BeanUtil.copyToList(customerBasicVO.getRelationship(), MdmCustomerRelationship.class, copyOptions);
                    customerBasic.setRelationship(relationShips);
                }
                //客户管理属性
                if (CollUtil.isNotEmpty(customerBasicVO.getManagementAttributes())) {
                    List<MdmCustomerMgtAttr> managementAttributes = BeanUtil.copyToList(customerBasicVO.getManagementAttributes(), MdmCustomerMgtAttr.class, copyOptions);
                    customerBasic.setManagementAttributes(managementAttributes);
                }

                customerDataList.add(customerBasic);
            });
        });
        return customerDataList;
    }

    private String getCustomerBankSign(MdmCustomerBankVO bank) {
        List<SignatureInfo> bankSign1 = bank.getBankSign1();
        List<SignatureInfo> bankSign2 = bank.getBankSign2();
        List<SignatureInfo> bankSign3 = bank.getBankSign3();
        List<SignatureInfo> bankSign4 = bank.getBankSign4();
        List<SignatureInfo> bankSign5 = bank.getBankSign5();
        StringBuilder signature = new StringBuilder();
        Optional.ofNullable(bankSign1)
                .flatMap(signs -> Optional.ofNullable(signs.getFirst()))
                .ifPresent(s -> signature.append(CharSequenceUtil.nullToEmpty(s.getZsignature())));
        Optional.ofNullable(bankSign2)
                .flatMap(signs -> Optional.ofNullable(signs.getFirst()))
                .ifPresent(s -> signature.append(CharSequenceUtil.nullToEmpty(s.getZsignature())));
        Optional.ofNullable(bankSign3)
                .flatMap(signs -> Optional.ofNullable(signs.getFirst()))
                .ifPresent(s -> signature.append(CharSequenceUtil.nullToEmpty(s.getZsignature())));
        Optional.ofNullable(bankSign4)
                .flatMap(signs -> Optional.ofNullable(signs.getFirst()))
                .ifPresent(s -> signature.append(CharSequenceUtil.nullToEmpty(s.getZsignature())));
        Optional.ofNullable(bankSign5)
                .flatMap(signs -> Optional.ofNullable(signs.getFirst()))
                .ifPresent(s -> signature.append(CharSequenceUtil.nullToEmpty(s.getZsignature())));
        return signature.toString();
    }
}

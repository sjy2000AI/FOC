package cn.wilmar.acrc.rabbitmq;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.domain.MdmRuleCamInfo;
import cn.wilmar.acrc.domain.dto.RuleAvCreditDto;
import cn.wilmar.acrc.mapper.AcrcFormRuleCaMapper;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IMdmRuleCamInfoService;
import cn.wilmar.common.rabbitmq.config.RabbitmqAcrcRuleCaConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.AcrcCustomerAvCreditDto;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description: 对账规则账期控制类型变更消费者
 * @Author: xinpu
 * @Date: 2024-06-26 15:15
 * @Version: v1.0
 **/
@Slf4j
@Component
public class AcrcRuleCaConsumer {
    private final AsyncLogService asyncLogService;
    private final AcrcFormRuleCaMapper acrcFormRuleCaMapper;
    private final IMdmRuleCamInfoService mdmRuleCamInfoService;
    private final ICommCcpHeadService commCcpHeadService;
    private final IAcrcFormRuleService acrcFormRuleService;
    private final RemoteFlowInstanceService flowInstanceService;
    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    @Autowired
    public AcrcRuleCaConsumer(AsyncLogService asyncLogService,
                              AcrcFormRuleCaMapper acrcFormRuleCaMapper,
                              IMdmRuleCamInfoService mdmRuleCamInfoService,
                              ICommCcpHeadService commCcpHeadService,
                              IAcrcFormRuleService acrcFormRuleService,
                              RemoteFlowInstanceService flowInstanceService) {
        this.asyncLogService = asyncLogService;
        this.acrcFormRuleCaMapper = acrcFormRuleCaMapper;
        this.mdmRuleCamInfoService = mdmRuleCamInfoService;
        this.commCcpHeadService = commCcpHeadService;
        this.acrcFormRuleService = acrcFormRuleService;
        this.flowInstanceService = flowInstanceService;
    }

    /**
     * @Description 接收对账规则账期控制类型变更数据
     * @param message 消息
     * @param channel 通道
     * @Author xinpu
     * @Date 2024-06-26 15:55
     */
    @RabbitListener(queues = RabbitmqAcrcRuleCaConfig.QUEUE_NAME)
    public void receiveRuleCaData(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("消费者已收到对账规则账期控制类型变更数据：{}", body);
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                JSONArray customerDataArray = JSONUtil.parseArray(messageEntity.getData());
                List<AcrcCustomerAvCreditDto> handleData = JSONUtil.toList(customerDataArray, AcrcCustomerAvCreditDto.class);
                success = handleRuleCaData(handleData);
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
                log.info("处理对账规则账期控制类型变更成功!");
            } else {
                /*
                 * 试多次之后仍失败，进入死信队列
                 * 消息应答方式：
                 * basicAck用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息，可以将其丢弃了;
                 * basicNack用于否定确认;
                 * basicReject用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
                 * 第二个参数Multiple：
                 * true代表批量应答channel上未应答的消息，比如说channel上有传送tag的消息5,6,7,8，当前tag是8，那么此时5-8的这些还未应答的消息都会被确认收到消息应答
                 * false同上面相比，只会应答tag=8的消息，5,6,7这3个消息依然会不被确认收到消息应答
                 */
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("处理对账规则账期控制类型变更失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("处理：对账规则账期控制类型变更数据失败, 异常信息：{}", e.toString());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * @Description 死信接收对账规则账期控制类型变更数据
     * @param message 消息
     * @param channel 通道
     * @Author xinpu
     * @Date 2024-06-26 16:05
     */
    @RabbitListener(queues = RabbitmqAcrcRuleCaConfig.DEAD_QUEUE_NAME)
    public void deadReceiveRuleCaData(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("死信队列收到对账规则账期控制类型变更数据：{}", body);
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
            sysDeadQueueLog.setServiceDesc("对账规则账期控制类型变更");
            sysDeadQueueLog.setExchangeName(RabbitmqAcrcRuleCaConfig.EXCHANGE_NAME);
            sysDeadQueueLog.setQueueName(RabbitmqAcrcRuleCaConfig.QUEUE_NAME);
            sysDeadQueueLog.setRoutingKey(messageEntity.getRoutingKey());
            sysDeadQueueLog.setCreateTime(new Date());
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);

            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("对账规则账期控制类型变更数据处理异常：{}", e.toString());
        }
    }

    /**
     * @Description 处理对账规则账期控制类型变更数据
     * @param handleData 对账规则账期控制类型变更数据
     * @return boolean 处理结果
     * @Author xinpu
     * @Date 2024-06-26 16:07
     */
    public boolean handleRuleCaData(List<AcrcCustomerAvCreditDto> handleData) {
        if (CollUtil.isEmpty(handleData)) {
            // 数据为空时，不做处理，返回：真
            return true;
        }
        // 根据最新的客户信贷范围账期控制类型关系主数据中的公司编码，客户号和信贷控制范围
        // 查询对账规则基础表（acrc_form_rule_basis）和智能对账客户清账方式数据表（acrc_form_rule_ca）的对账规则数据。
        List<RuleAvCreditDto> ruleAvCreditDtoList = new ArrayList<>();
        // 每次查询10条
        List<List<AcrcCustomerAvCreditDto>> partition = ListUtil.partition(handleData, 10);
        for (List<AcrcCustomerAvCreditDto> sublist : partition) {
            ruleAvCreditDtoList.addAll(acrcFormRuleCaMapper.getRuleAvCreditDtoList(sublist));
        }
        if (CollUtil.isEmpty(ruleAvCreditDtoList)) {
            // 查不到数据时，说明没有维护过对账规则，不需要处理，返回：真
            return true;
        }

        // 取业务单号清单
        List<String> businessIdList = ruleAvCreditDtoList.stream().map(RuleAvCreditDto::getBusinessId).distinct().toList();
        // 查询流程实例清单
        R<List<FlowInstance>> procInstOutput = flowInstanceService.getProcInstByBIds(businessIdList.toArray(new String[0]), SecurityConstants.INNER);
        if (procInstOutput.getCode() == Constants.SUCCESS) {
            // 根据业务单号，查询单据状态，无流程状态的，说明是草稿。
            Map<String, String> businessStatusMap = new HashMap<>();
            procInstOutput.getData().forEach(flowInstance -> {
                businessStatusMap.put(flowInstance.getBusinessId(), flowInstance.getStatus());
            });
            // 查询回款明细信息来源，账期控制类型，清账方式映射表配置表，数据不大，直接查询
            List<MdmRuleCamInfo> ruleCamInfolist = mdmRuleCamInfoService.list();
            // 配置表转配置key：账期控制类型，回款明细信息来源，清账方式，已逗号拼接
            List<String> ruleCanInfoKeyList = ruleCamInfolist.stream()
                    .map(o -> String.join(AcrcConstant.BALANCE_RULE_DELIMITER, o.getAvCredit(), o.getInforSources(), o.getCam()))
                    .toList();
            // 处理对账规则账期控制类型变更数据，按销售组织，客户号和信贷控制范围分类汇总，值为：新的账期控制类型
            Map<String, String> zqctrlMap = handleData.stream()
                    .collect(Collectors.toMap(o ->
                                    String.join(AcrcConstant.BALANCE_RULE_DELIMITER, o.getVkorg(), o.getKunnr(), o.getKkber()),
                            AcrcCustomerAvCreditDto::getZqctrl,
                            (k1, k2) -> k1));
            // 分析和处理数据
            return analyzeAndHandleData(ruleAvCreditDtoList, zqctrlMap, businessStatusMap, ruleCanInfoKeyList);
        } else {
            log.error("查询流程实例清单失败");
            return false;
        }
    }

    /**
     * @Description 分析和处理数据
     * @param ruleAvCreditDtoList 查询到的对账规则数据
     * @param zqctrlMap 新的账期控制类型map，键：公司编码，客户号和信贷控制范围；值：新的账期控制类型
     * @param businessStatusMap 业务单号流程状态map
     * @param ruleCanInfoKeyList 回款明细信息来源，账期控制类型，清账方式映射表配置表检查key清单：账期控制类型，回款明细信息来源，清账方式，已逗号拼接
     * @return boolean 处理结果
     * @Author xinpu
     * @Date 2024-06-27 13:55
     */
    private boolean analyzeAndHandleData(List<RuleAvCreditDto> ruleAvCreditDtoList, Map<String, String> zqctrlMap, Map<String, String> businessStatusMap, List<String> ruleCanInfoKeyList) {
        boolean result = false;
        // 仅更新账期控制类型的单据map：键-业务单号，值：新账期控制类型，配置匹配的单据，不需考虑流程状态和规则状态
        List<RuleAvCreditDto> onlyUpdateList = new ArrayList<>();
        // 更新账期控制类型，且清空清账方式和回款明细信息来源的单据map：键-业务单号，值：新账期控制类型，配置不匹配，草稿或审批中的单据
        List<RuleAvCreditDto> updateAndClearList = new ArrayList<>();
        // 参考生效的对账规则数据发起流程的单据map， 键-参考的业务单号，值：新账期控制类型，配置不匹配，无审批中的单据
        List<RuleAvCreditDto> onlyRefList = new ArrayList<>();
        // 处理查询到的对账规则数据，按：销售组织，客户号和信贷控制范围分类汇总
        Map<String, List<RuleAvCreditDto>> ruleAvCreditDtoMap = ruleAvCreditDtoList.stream()
                .collect(Collectors.groupingBy(o -> String.join(AcrcConstant.BALANCE_RULE_DELIMITER, o.getSalesOrg(), o.getCustomer(), o.getKkber())));
        // 循环校验查询到的对账规则数据
        ruleAvCreditDtoMap.forEach((k, v) -> {
            // 新的账期控制类型
            String zqctrl = zqctrlMap.get(k);
            if (StringUtils.isNotEmpty(zqctrl)) {
                List<RuleAvCreditDto> tempHandleData = new ArrayList<>(v);
                subtotalData(businessStatusMap, ruleCanInfoKeyList, tempHandleData, zqctrl, onlyUpdateList, updateAndClearList, onlyRefList);
            }
        });
        if (CollUtil.isNotEmpty(onlyUpdateList) || CollUtil.isNotEmpty(updateAndClearList) || CollUtil.isNotEmpty(onlyRefList)) {
            result = handleAnalyzeResult(onlyUpdateList, updateAndClearList, onlyRefList);
        }
        // 处理分析结果
        return result;
    }

    /**
     * @Description 处理分析结果
     * @param onlyUpdateList 仅更新账期控制类型的单据清单
     * @param updateAndClearList 更新账期控制类型，且清空清账方式和回款明细信息来源的单据清单
     * @param onlyRefList 参考生效的对账规则数据发起流程的单据清单
     * @return boolean 处理结果
     * @Author xinpu
     * @Date 2024-06-27 14:29
     */
    private boolean handleAnalyzeResult(List<RuleAvCreditDto> onlyUpdateList, List<RuleAvCreditDto> updateAndClearList, List<RuleAvCreditDto> onlyRefList) {
        boolean result = true;
        String headRemarkTxt = "账期控制类型发生变更，请重新确认清账规则。";
        if (CollUtil.isNotEmpty(onlyUpdateList)) {
            // 仅更新账期控制类型的单据
            result = acrcFormRuleCaMapper.updateRuleAvCreditById(onlyUpdateList) > 0;
        }
        if (result && CollUtil.isNotEmpty(updateAndClearList)) {
            result = acrcFormRuleCaMapper.updateRuleAvCreditById(updateAndClearList) > 0;
            // 更新公共表头备注
            List<String> businessIdList = updateAndClearList.stream().map(RuleAvCreditDto::getBusinessId).distinct().toList();
            result = result && commCcpHeadService.update(new LambdaUpdateWrapper<CommCcpHead>()
                    .set(CommCcpHead::getRemarks, headRemarkTxt)
                    .in(CommCcpHead::getBusinessId, businessIdList));
        }
        if (result && CollUtil.isNotEmpty(onlyRefList)) {
            // 参考生效的对账规则数据发起流程的单据：按发起mq的数据逻辑：销售组织+事业部+客户编码维度，只会有一单参考发起的单据
            Map<String, List<RuleAvCreditDto>> handleMap = onlyRefList.stream().collect(Collectors.groupingBy(RuleAvCreditDto::getBusinessId));
            Set<String> keySet = handleMap.keySet();
            for (String businessId : keySet) {
                List<RuleAvCreditDto> upCaData = handleMap.get(businessId);
                // 清空清账规则
                upCaData.forEach(ruleAvCreditDto -> {
                    ruleAvCreditDto.setCam(null);
                    ruleAvCreditDto.setInforSources(null);
                });
                R r = acrcFormRuleService.referenceStartProcess(businessId, upCaData);
                if (Constants.SUCCESS == r.getCode()) {
                    log.info("参考生效的对账规则数据发起流程成功，参考的业务单号：{}，新业务单号：{}", businessId, r.getData());
                    result = commCcpHeadService.update(new LambdaUpdateWrapper<CommCcpHead>()
                            .set(CommCcpHead::getRemarks, headRemarkTxt)
                            .eq(CommCcpHead::getBusinessId, r.getData()));
                } else {
                    result = false;
                    log.error("参考生效的对账规则数据发起流程失败，参考的业务单号：{}，错误信息：{}", businessId, r.getData());
                }
            }
        }
        return result;
    }

    /**
     * @Description 分类汇总规则单据
     * @param businessStatusMap 业务单号流程状态map
     * @param ruleCanInfoKeyList 回款明细信息来源，账期控制类型，清账方式映射表配置表检查key清单：账期控制类型，回款明细信息来源，清账方式，已逗号拼接
     * @param ruleAvCreditDtoList 相同公司编码，客户号和信贷控制范围分类的对账规则数据
     * @param zqctrl 新的账期控制类型
     * @param onlyUpdateList 仅更新账期控制类型的单据清单
     * @param updateAndClearList 更新账期控制类型，且清空清账方式和回款明细信息来源的单据清单
     * @param onlyRefList 参考生效的对账规则数据发起流程的单据清单
     * @Author xinpu
     * @Date 2024-06-27 14:29
     */
    private static void subtotalData(Map<String, String> businessStatusMap, List<String> ruleCanInfoKeyList, List<RuleAvCreditDto> ruleAvCreditDtoList, String zqctrl, List<RuleAvCreditDto> onlyUpdateList, List<RuleAvCreditDto> updateAndClearList, List<RuleAvCreditDto> onlyRefList) {
        if (StringUtils.isNotEmpty(zqctrl)) {
            // 有规则状态为C且审批完成的单据时，需要忽略规则状态为A的单据
            boolean isExcluded = ruleAvCreditDtoList.stream()
                    .anyMatch(ruleAvCreditDto ->
                            ProcessConstants.Status.COMPLETED.getState().equals(businessStatusMap.get(ruleAvCreditDto.getBusinessId()))
                                    && AcrcRuleConstant.RULE_STATUS_C.equals(ruleAvCreditDto.getRuleStatus())
                    );
            // 当前激活单号
            String activatedBusId = ruleAvCreditDtoList.stream()
                    .filter(ruleAvCreditDto -> AcrcRuleConstant.RULE_STATUS_A.equals(ruleAvCreditDto.getRuleStatus()))
                    .map(RuleAvCreditDto::getBusinessId)
                    .findFirst().orElse(null);
            // 循环赋值新：账期控制类型
            for (int i = ruleAvCreditDtoList.size() - 1; i >= 0; i--) {
                RuleAvCreditDto ruleAvCreditDto = ruleAvCreditDtoList.get(i);
                // 赋值新账期控制类型
                ruleAvCreditDto.setAvCredit(zqctrl);
                // 移除忽略单据
                if (isExcluded && ruleAvCreditDto.getBusinessId().equals(activatedBusId)) {
                    ruleAvCreditDtoList.remove(i);
                }
                // 排除作废的单据
                if (ProcessConstants.Status.CANCELED.getState().equals(businessStatusMap.get(ruleAvCreditDto.getBusinessId()))) {
                    ruleAvCreditDtoList.remove(i);
                }
            }
            // 先判断是否有审批中的单据，有的话不再处理规则状态为A的场景
            boolean hasInProcess = ruleAvCreditDtoList.stream()
                    .anyMatch(o -> ProcessConstants.Status.IN_PROCESS.getState().equals(businessStatusMap.get(o.getBusinessId())));
            if (hasInProcess) {
                // 仅处理流程中的
                handleInProcessData(businessStatusMap, ruleCanInfoKeyList, ruleAvCreditDtoList, onlyUpdateList, updateAndClearList);
            } else {
                // 处理草稿，和规则状态：A的
                handleNotInProcessData(businessStatusMap, ruleCanInfoKeyList, ruleAvCreditDtoList, onlyUpdateList, updateAndClearList, onlyRefList);
            }
        }
    }

    private static void handleNotInProcessData(Map<String, String> businessStatusMap,
                                               List<String> ruleCanInfoKeyList,
                                               List<RuleAvCreditDto> ruleAvCreditDtoList,
                                               List<RuleAvCreditDto> onlyUpdateList,
                                               List<RuleAvCreditDto> updateAndClearList,
                                               List<RuleAvCreditDto> onlyRefList) {
        for (RuleAvCreditDto ruleAvCreditDto : ruleAvCreditDtoList) {
            String businessId = ruleAvCreditDto.getBusinessId();
            String procStatus = businessStatusMap.get(businessId);
            if (!ProcessConstants.Status.IN_PROCESS.getState().equals(procStatus)) {
                // 新校验值：新账期控制类型，回款明细信息来源，清账方式，已逗号拼接
                String checkStr = getCanInfoKey(ruleAvCreditDto);
                // 判断新账期控制类型+单据的清账方式和回款明细信息来源是否在配置数据中存在。
                if (ruleCanInfoKeyList.contains(checkStr)) {
                    // 新校验值在配置表中存在，仅需更新：账期控制类型
                    onlyUpdateList.add(ruleAvCreditDto);
                } else {
                    // 更新：账期控制类型
                    subtotalChangeData(ruleAvCreditDto, procStatus, updateAndClearList, onlyRefList);
                }
            }
        }
    }

    private static void handleInProcessData(Map<String, String> businessStatusMap,
                                            List<String> ruleCanInfoKeyList,
                                            List<RuleAvCreditDto> ruleAvCreditDtoList,
                                            List<RuleAvCreditDto> onlyUpdateList,
                                            List<RuleAvCreditDto> updateAndClearList) {
        for (RuleAvCreditDto ruleAvCreditDto : ruleAvCreditDtoList) {
            String businessId = ruleAvCreditDto.getBusinessId();
            String procStatus = businessStatusMap.get(businessId);
            if (ProcessConstants.Status.IN_PROCESS.getState().equals(procStatus)) {
                // 新校验值：新账期控制类型，回款明细信息来源，清账方式，已逗号拼接
                String checkStr = getCanInfoKey(ruleAvCreditDto);
                // 判断新账期控制类型+单据的清账方式和回款明细信息来源是否在配置数据中存在。
                if (ruleCanInfoKeyList.contains(checkStr)) {
                    // 新校验值在配置表中存在，仅需更新：账期控制类型
                    onlyUpdateList.add(ruleAvCreditDto);
                } else {
                    // 清空清账规则
                    ruleAvCreditDto.setCam(null);
                    ruleAvCreditDto.setInforSources(null);
                    updateAndClearList.add(ruleAvCreditDto);
                }
            }
        }
    }

    /**
     * @Description 获取配置key
     * @param ruleAvCreditDto 规则数据
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-07-10 9:06
     */
    private static String getCanInfoKey(RuleAvCreditDto ruleAvCreditDto) {
        return String.join(AcrcConstant.BALANCE_RULE_DELIMITER, ruleAvCreditDto.getAvCredit(), ruleAvCreditDto.getInforSources(), ruleAvCreditDto.getCam());
    }

    /**
     * @Description 分类汇总新账期控制类型在配置表中不匹配的单据
     * @param ruleAvCreditDto 规则数据
     * @param procStatus 流程状态
     * @param updateAndClearList 更新账期控制类型，且清空清账方式和回款明细信息来源的单据清单
     * @param onlyRefList 参考生效的对账规则数据发起流程的单据清单
     * @Author xinpu
     * @Date 2024-06-27 14:20
     */
    private static void subtotalChangeData(RuleAvCreditDto ruleAvCreditDto, String procStatus, List<RuleAvCreditDto> updateAndClearList, List<RuleAvCreditDto> onlyRefList) {
        String ruleStatus = ruleAvCreditDto.getRuleStatus();
        // 新校验值在配置表中不存在，说明需要变更清账规则，根据单据流程状态处理
        // 由于有期初对账规则数据，没有流程状态，所以，流程状态=null， 规则状态=C时是草稿
        if ((StringUtils.isEmpty(procStatus) && AcrcRuleConstant.RULE_STATUS_C.equals(ruleStatus))
                || ProcessConstants.Status.IN_PROCESS.getState().equals(procStatus)) {
            // 审批中或退回的单据时，更新并清空清账规则
            // 清空清账规则
            ruleAvCreditDto.setCam(null);
            ruleAvCreditDto.setInforSources(null);
            updateAndClearList.add(ruleAvCreditDto);
        } else if (AcrcRuleConstant.RULE_STATUS_A.equals(ruleStatus)
                || (ProcessConstants.Status.COMPLETED.getState().equals(procStatus) && AcrcRuleConstant.RULE_STATUS_C.equals(ruleStatus))) {
            // 已做了排除：流程状态：审批完成且规则状态为C-待处理，说明为待处理激活的单据，需要忽略规则状态为A-激活的数据
            // 参考生效的对账规则数据发起流程
            onlyRefList.add(ruleAvCreditDto);
        }
    }
}
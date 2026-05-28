package cn.wilmar.acrc.rabbitmq;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.domain.CompanyCustomerPair;
import cn.wilmar.acrc.domain.GroupCustomerPair;
import cn.wilmar.acrc.service.IAcrcFormRuleBasisService;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.common.rabbitmq.config.RabbitmqCustomerDataConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.RemoteMdmDataService;
import com.ruoyi.system.api.domain.*;
import com.ruoyi.system.api.domain.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.rabbitmq
 * @className: AcrcRuleCustSaveConsumer
 * @description: 接收客户主数据验证并发起流程的消费者
 * @author: guofeng5
 * @createAt: 2024-01-14 9:12
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-14 9:12
 * @comments: 接收客户主数据验证并发起流程的消费者
 * @version: V1.0
 */
@Slf4j
@Component
public class AcrcRuleCustSaveConsumer {
    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;
    private final IAcrcFormRuleService acrcFormRuleService;
    private final IAcrcMdmService acrcMdmService;
    private final IAcrcFormRuleBasisService ruleBasisService;
    private final AsyncLogService asyncLogService;
    //主数据服务
    private final RemoteMdmDataService mdmDataService;


    @Autowired
    public AcrcRuleCustSaveConsumer(IAcrcFormRuleService acrcFormRuleService,
                                    IAcrcMdmService acrcMdmService,
                                    IAcrcFormRuleBasisService ruleBasisService,
                                    AsyncLogService asyncLogService,
                                    RemoteMdmDataService mdmDataService) {
        this.acrcFormRuleService = acrcFormRuleService;
        this.acrcMdmService = acrcMdmService;
        this.ruleBasisService = ruleBasisService;
        this.asyncLogService = asyncLogService;
        this.mdmDataService = mdmDataService;
    }

    /**
     * 接收客户主数据，更新客户结算规则的客户名称，所属集团，开票类型
     *
     * @param: message
     * @param: channel
     * @return: void
     * @author: guofeng5
     * @createAt: 2024年4月23日23:12:03
     */
    @RabbitListener(queues = RabbitmqCustomerDataConfig.QUEUE_NAME_ACRC_RULE)
    public void saveCustomerRule(Message message, Channel channel) throws IOException {
        log.info("接收客户主数据，更新客户结算规则的客户名称，所属集团，开票类型");
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        Map<String, String> kvermMap = acrcMdmService.loadDictDataMap(DictConstant.KVERM_TO_INVOICE_TYPE);
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                //业务逻辑
                RabbitmqMessageEntity bean = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                JSONArray customerDataArray = JSONUtil.parseArray(bean.getData());
                List<MdmCustomerDataVO> customerVoList = JSONUtil.toList(customerDataArray, MdmCustomerDataVO.class);
                List<MdmCustomerBasic> customerDataList = dataTransfer(customerVoList);
                List<AcrcFormRuleBasis> acrcRuleFormList = new ArrayList<>();
                boolean checkedResult = true;
                boolean checkedMarkDeleteResult = true;
                log.info("开始处理客户主数据={}", customerDataList);
                if (CollUtil.isNotEmpty(customerDataList)) {
                    // 获取系统编码和系统描述主数据
                    Map<String, String> sysInfoMap = new HashMap<>();
                    R<List<MdmSapBelongSystem>> sysListR = mdmDataService.belongSystemList();
                    if (HttpStatus.SUCCESS == sysListR.getCode()) {
                        List<MdmSapBelongSystem> kdgrpList = sysListR.getData();
                        if (CollUtil.isNotEmpty(kdgrpList)) {
                            kdgrpList.forEach(item -> sysInfoMap.put(item.getKdgrp(), item.getKtext()));
                        }
                    }
                    //封装客户号及集团的映射关系
                    Map<String, AcrcFormRuleBasis> ruleBasisMap = new HashMap<>();
                    // 公司&客户编码的开票类型Map
                    Map<String, String> bukrsKunnrKvermMap = new HashMap<>();
                    for (MdmCustomerBasic basic : customerDataList) {
                        String kunnr = basic.getKunnr();
                        String konzs = basic.getKonzs();
                        String name = basic.getName();
                        //获取客户的信贷范围主数据，转换成需要发起流程的事业部
                        List<MdmCustomerArea> customerAreasList = basic.getCreditInformation();
                        if (CollUtil.isEmpty(customerAreasList)) {
                            log.info("客户号:" + kunnr + "的信贷范围为空，不能维护智能对账系统配置");
                            continue;
                        }
                        //销售数据
                        List<MdmCustomerSales> customerSalesList = basic.getSales();
                        if (CollUtil.isEmpty(customerSalesList)) {
                            log.info("客户号:" + kunnr + "的销售数据为空，不能维护智能对账系统配置");
                            continue;
                        }

                        List<MdmCustomerCompany> companies = basic.getCompanies();
                        if (CollUtil.isEmpty(companies)) {
                            log.info("客户号:" + kunnr + "的客户公司视图为空，不能维护智能对账系统配置");
                            continue;
                        }
                        //设置客户的开票类型
                        companies.forEach(company -> {
                            AcrcFormRuleBasis basis = new AcrcFormRuleBasis();
                            if (ruleBasisMap.containsKey(kunnr)) {
                                basis = ruleBasisMap.get(kunnr);
                            }
                            basis.setInvoiceType(kvermMap.get(company.getKverm()));
                            basis.setGrpDesc(konzs);
                            basis.setCustomerTxt(name);
                            ruleBasisMap.put(company.getKunnr(), basis);
                            // 公司&客户编码的开票类型
                            if (StringUtils.isNotEmpty(company.getKverm())) {
                                bukrsKunnrKvermMap.put(String.join(AcrcRuleConstant.SPECIAL_DELIMITER, company.getBukrs(), company.getKunnr()), kvermMap.get(company.getKverm()));
                            }
                        });
                        //将公司代码信息转换成智能对账系统配置
                        Map<String, Map<String, AcrcFormRuleBasis>> bukrsMap = acrcFormRuleService.convertCustomerBukrsInfo(
                                kunnr, basic.getName(), basic.getKonzs(), companies);
                        if (CollUtil.isEmpty(bukrsMap)) {
                            log.error("客户号:" + kunnr + "的客户公司信息，转换成智能对账系统配置为空，不能维护智能对账系统配置");
                            checkedResult = false;
                        }
                        //将客户公司代码与信贷范围数据转换成公司代码，产品线，事业部映射关系
                        Map<String, Map<String, String>> bukrsByBuMap = acrcFormRuleService.convertBukrSpartBuMap(customerAreasList);
                        if (CollUtil.isEmpty(bukrsByBuMap)) {
                            log.error("客户号:" + kunnr + "的客户信贷范围数据转换公司代码，产品线，事业部映射关系为空，不能维护智能对账系统配置");
                            checkedResult = false;
                        }
                        if (checkedResult) {
                            List<AcrcFormRuleBasis> ruleBasisList = acrcFormRuleService.convertCustomerSalesInfo(customerSalesList, bukrsMap, bukrsByBuMap, kunnr);
                            if (CollUtil.isNotEmpty(ruleBasisList)) {
                                ruleBasisList.forEach(item -> {
                                    item.setGrpDesc(konzs);
                                    item.setCustomerTxt(name);
                                    item.setSysTxt(sysInfoMap.get(item.getSysCode()));
                                    item.setInvoiceType(bukrsKunnrKvermMap.get(String.join(AcrcRuleConstant.SPECIAL_DELIMITER, item.getBukrs(), item.getCustomer())));
                                    acrcRuleFormList.add(item);
                                });
                            }
                        }
                    }
                    if (CollUtil.isNotEmpty(acrcRuleFormList)) {
                        //更新历史数据
                        ruleBasisService.updateBatchCustBaseByKey(acrcRuleFormList);
                        //同步智能对账系统配置信息到SAP， BUG 137118 20241018
                        // 根据销售组织，事业部，客户编码查询SAP的规则业务单号
                        List<AcrcFormRuleBasis> acrcFormRuleBases = ruleBasisService.queryRuleKey(acrcRuleFormList);
                        if (CollUtil.isNotEmpty(acrcFormRuleBases)) {
                            acrcFormRuleService.synRuleToSap(acrcFormRuleBases.stream()
                                    .map(AcrcFormRuleBasis::getBusinessId).toList());
                        }
                    }
                    
//                    // 处理客户冻结状态，标记删除规则
                    checkedMarkDeleteResult = handleCustomerFreezeData(customerDataList);
                }
                success = checkedResult && checkedMarkDeleteResult;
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
                log.info("接收客户主数据，发起客户结算规则成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("接收客户主数据，发起客户结算规则失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("接收客户主数据，发起客户结算规则出现异常,", e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * 死信队列
     *
     * @param: message
     * @param: channel
     * @return: void
     * @author: guofeng
     * @createAt: 2024年4月23日23:13:25
     */
    @RabbitListener(queues = RabbitmqCustomerDataConfig.DEAD_QUEUE_NAME_ACRC_RULE)
    public void deadSaveCustomerData(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("发起客户结算规则死信队列收到消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
            sysDeadQueueLog.setMessageEntity(body);
            sysDeadQueueLog.setServiceDesc("发起客户结算规则队列");
            sysDeadQueueLog.setExchangeName(RabbitmqCustomerDataConfig.EXCHANGE_NAME);
            sysDeadQueueLog.setQueueName(RabbitmqCustomerDataConfig.QUEUE_NAME_ACRC_RULE);
            sysDeadQueueLog.setRoutingKey(RabbitmqCustomerDataConfig.QUEUE_NAME_ACRC_RULE_ROUTING_KEY_FULL);
            sysDeadQueueLog.setCreateTime(new Date());

            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("发起客户结算规则死信队列收到消息后处理失败, 参数信息：{}，异常信息：{}", body, e.toString());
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


    /**
     * 根据客户冻结状态获取规则业务ID列表
     *
     * @param customerDataList 客户基础数据列表
     * @return 业务ID列表
     */
    public List<String> getRuleBusinessIdsByCustomerFreeze(List<MdmCustomerBasic> customerDataList) {
        if (CollUtil.isEmpty(customerDataList)) {
            return Collections.emptyList();
        }

        // 收集集团冻结条件 (grpDesc, customer)
        Set<GroupCustomerPair> groupCustomerPairs = customerDataList.stream()
                .filter(customer -> customer.getSperr() != null && customer.getSperr() == 1)
                .map(customer -> new GroupCustomerPair(customer.getKonzs(), customer.getKunnr()))
                .collect(Collectors.toSet());

        // 收集公司冻结条件 (bukrs, customer)
        Set<CompanyCustomerPair> companyCustomerPairs = customerDataList.stream()
                .filter(customer -> CollUtil.isNotEmpty(customer.getCompanies()))
                .flatMap(customer -> customer.getCompanies().stream()
                        .filter(company -> company.getSperr() != null && company.getSperr() == 1)
                        .map(company -> new CompanyCustomerPair(company.getBukrs(), customer.getKunnr())))
                .collect(Collectors.toSet());

        if (groupCustomerPairs.isEmpty() && companyCustomerPairs.isEmpty()) {
            log.info("根据客户冻结状态获取规则业务ID列表weikong");
            return Collections.emptyList();
        }

        log.info("根据客户冻结状态获取规则业务ID列表groupCustomerPairs: {}", groupCustomerPairs);
        log.info("根据客户冻结状态获取规则业务ID列表companyCustomerPairs: {}", companyCustomerPairs);

        // 分批处理，避免查询条件过多
        final int batchSize = 1000; // 每批处理的客户数量
        Set<String> businessIds = new HashSet<>();

        // 处理集团冻结条件
        if (!groupCustomerPairs.isEmpty()) {
            // 将集团冻结条件分组，按customer分组以优化查询
            Map<String, List<GroupCustomerPair>> customerMap = groupCustomerPairs.stream()
                    .collect(Collectors.groupingBy(GroupCustomerPair::getCustomer));
            
            // 分批处理客户
            List<List<Map.Entry<String, List<GroupCustomerPair>>>> partitionedGroups = 
                ListUtil.partition(new ArrayList<>(customerMap.entrySet()), batchSize);
            
            for (List<Map.Entry<String, List<GroupCustomerPair>>> partition : partitionedGroups) {
                LambdaQueryWrapper<AcrcFormRuleBasis> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A);
                
                // 添加 AND 条件组，组内使用 OR 连接
                queryWrapper.and(wrapper -> {
                    partition.forEach(entry -> {
                        String customer = entry.getKey();
                        List<String> grpDescs = entry.getValue().stream()
                                .map(GroupCustomerPair::getGrpDesc)
                                .collect(Collectors.toList());
                        wrapper.or(innerWrapper -> innerWrapper.eq(AcrcFormRuleBasis::getCustomer, customer)
                                .in(AcrcFormRuleBasis::getGrpDesc, grpDescs));
                    });
                });
                
                List<AcrcFormRuleBasis> ruleList = ruleBasisService.list(queryWrapper);
                ruleList.forEach(rule -> businessIds.add(rule.getBusinessId()));
            }
        }

        // 处理公司冻结条件
        if (!companyCustomerPairs.isEmpty()) {
            // 将公司冻结条件分组，按customer分组以优化查询
            Map<String, List<CompanyCustomerPair>> customerMap = companyCustomerPairs.stream()
                    .collect(Collectors.groupingBy(CompanyCustomerPair::getCustomer));
            
            // 分批处理客户
            List<List<Map.Entry<String, List<CompanyCustomerPair>>>> partitionedGroups = 
                ListUtil.partition(new ArrayList<>(customerMap.entrySet()), batchSize);
            
            for (List<Map.Entry<String, List<CompanyCustomerPair>>> partition : partitionedGroups) {
                LambdaQueryWrapper<AcrcFormRuleBasis> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A);
                
                // 添加 AND 条件组，组内使用 OR 连接
                queryWrapper.and(wrapper -> {
                    partition.forEach(entry -> {
                        String customer = entry.getKey();
                        List<String> bukrsList = entry.getValue().stream()
                                .map(CompanyCustomerPair::getBukrs)
                                .collect(Collectors.toList());
                        wrapper.or(innerWrapper -> innerWrapper.eq(AcrcFormRuleBasis::getCustomer, customer)
                                .in(AcrcFormRuleBasis::getBukrs, bukrsList));
                    });
                });
                List<AcrcFormRuleBasis> ruleList = ruleBasisService.list(queryWrapper);
                ruleList.forEach(rule -> businessIds.add(rule.getBusinessId()));
            }
        }

        // 返回去重的业务ID列表
        return new ArrayList<>(businessIds);
    }

    /**
     * 处理客户冻结数据，标记需要删除的规则
     *
     * @param customerDataList 客户数据列表
     */
    /**
     * 处理客户冻结数据，标记需要删除的规则
     *
     * @param customerDataList 客户数据列表
     */
    public boolean handleCustomerFreezeData(List<MdmCustomerBasic> customerDataList) {
        try {
            log.info("处理客户冻结数据并标记删除规则开始");
            log.info("需要处理的客户数据数量：{}", customerDataList.size());
            log.info("需要处理的客户数据：{}", customerDataList);
            // 获取需要标记删除的业务ID列表
            List<String> businessIds = getRuleBusinessIdsByCustomerFreeze(customerDataList);
            log.info("需要标记删除的业务ID列表：{}", businessIds);
            // 标记删除并发送到SAP
            if (CollUtil.isNotEmpty(businessIds)) {
                log.info("需要标记删除的业务ID列表：{}", businessIds);
                acrcFormRuleService.markDeletionAndSendToSap(businessIds);
            }
            return true;
        } catch (Exception e) {
            log.error("处理客户冻结数据并标记删除规则时发生异常", e);
            return false;
        }
    }
}

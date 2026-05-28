package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.rfc.*;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.domain.vo.TaxBillingInfoVo;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.enums.MuleServiceNameAcrcEnum;
import cn.wilmar.acrc.rabbitmq.AcrcBatchProducer;
import cn.wilmar.acrc.rabbitmq.AcrcWorkflowCompleteConsumer;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.common.rabbitmq.config.RabbitmqAcrcBatchConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: AcrcSapWsServiceImpl
 * @Description: 对账平台SAP接口服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2024-03-12 18:25
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-12 18:25
 * @Comments: 对账平台SAP接口服务实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class AcrcSapWsServiceImpl implements IAcrcSapWsService {

    private final IAcrcMdmService acrcMdmService;
    private final IAcrcFormBatchHeadService acrcFormBatchHeadService;
    private final IAcrcFormSapDataService sapDataService;
    private final IAcrcFormMarketDataService marketDataService;
    private final AcrcBatchProducer acrcBatchProducer;
    private final IAcrcFormStacService stacService;
    private final HttpMuleService httpMuleService;
    private final RedisService redisService;
    private final AcrcWorkflowCompleteConsumer acrcWorkflowCompleteConsumer;
    private final IAcrcFormTaxBillingInfoService taxBillingInfoService;
    private final IAcrcManualInvoiceHeadService acrcManualInvoiceHeadService;
    private final IAcrcFormSapDataService acrcFormSapDataService;
    private final IAcrcFormMarketDataService acrcFormMarketDataService;
    private final IAcrcFormRuleService acrcFormRuleService;

    @Autowired
    public AcrcSapWsServiceImpl(IAcrcMdmService acrcMdmService,
                                IAcrcFormBatchHeadService acrcFormBatchHeadService,
                                IAcrcFormSapDataService sapDataService,
                                IAcrcFormMarketDataService marketDataService,
                                AcrcBatchProducer acrcBatchProducer,
                                IAcrcFormStacService stacService,
                                HttpMuleService httpMuleService,
                                RedisService redisService,
                                AcrcWorkflowCompleteConsumer acrcWorkflowCompleteConsumer,
                                IAcrcFormTaxBillingInfoService taxBillingInfoService,
                                IAcrcManualInvoiceHeadService acrcManualInvoiceHeadService,
                                IAcrcFormSapDataService acrcFormSapDataService,
                                IAcrcFormMarketDataService acrcFormMarketDataService,
                                IAcrcFormRuleService acrcFormRuleService) {
        this.acrcMdmService = acrcMdmService;
        this.acrcFormBatchHeadService = acrcFormBatchHeadService;
        this.sapDataService = sapDataService;
        this.marketDataService = marketDataService;
        this.acrcBatchProducer = acrcBatchProducer;
        this.stacService = stacService;
        this.httpMuleService = httpMuleService;
        this.redisService = redisService;
        this.acrcWorkflowCompleteConsumer = acrcWorkflowCompleteConsumer;
        this.taxBillingInfoService = taxBillingInfoService;
        this.acrcManualInvoiceHeadService = acrcManualInvoiceHeadService;
        this.acrcFormSapDataService = acrcFormSapDataService;
        this.acrcFormMarketDataService = acrcFormMarketDataService;
        this.acrcFormRuleService = acrcFormRuleService;
    }

    @Override
    public boolean submitToInvoice(String batchNo, boolean fromMaster, List<String> msgList) {
        /*
         * 满足条件的对账批次自动刚提交金税开票
         * 1、不存在未理货数据；
         * 2、不存在量差及金额差异；
         * 3、所有我司数据均有系统发票；
         * 4、没有审批中的子流程
         */
        boolean rs = true;
        try {
            if (StringUtils.isNotEmpty(batchNo)) {
                rs = submitToInvoiceByBatchNo(batchNo, fromMaster, msgList);
                //触发通知开票流程
                rs = BatchFormUtils.triggerNoticeInvoiceProc(batchNo, msgList, true);
            } else {
                //没有对账批次的，满足条件的自动提交金税开票 MQ
                // 获取一个月之前的日期
                Date oneMonthAago = DateUtil.offset(DateUtil.date(), DateField.MONTH, -1);
                List<AcrcFormBatchHead> headList = acrcFormBatchHeadService.list(
                        new LambdaQueryWrapper<AcrcFormBatchHead>()
                                .gt(AcrcFormBatchHead::getBatchDate,oneMonthAago));
                if (CollUtil.isNotEmpty(headList)) {
                    for (AcrcFormBatchHead head : headList) {
                        if (0 == head.getIsSubmit()) {
                            rs = submitToInvoiceByBatchNo(head.getBatchNo(), fromMaster, msgList);
                        }
                        //触发通知开票流程
                        BatchFormUtils.triggerNoticeInvoiceProc(head.getBatchNo(), msgList, true);
                    }
                }
            }
        } catch (Exception e) {
            log.error("提交金税开票失败，批次号：" + batchNo, e);
            rs = false;
            //记录日志
            BatchFormUtils.saveAcctLog(
                    batchNo, null,
                    AcrcConstant.LOG_OP_TYPE_SUBMIT_INVOICE,
                    "提交金税开票失败", AcrcConstant.MSG_TYPE_ERROR);

        }
        return rs;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean submitToInvoiceForManualInvoice(String businessId, List<Long> sapIds, List<Long> marketIds) {
        try {
            // 1. 调用SAP接口
            ReturnMsg rsMsg = invokeSapInvoiceInterfaceForManualInvoice(businessId, AcrcConstant.INVOICE_OPERATION_TYPE_MOD);

            // 2. 更新发票头信息
            AcrcManualInvoiceHead head = acrcManualInvoiceHeadService.lambdaQuery()
                    .eq(AcrcManualInvoiceHead::getBusinessId, businessId)
                    .one();
            head.setInvoiceResult(String.join("-", rsMsg.getEmType(), rsMsg.getEmMessage()));
            acrcManualInvoiceHeadService.updateById(head);

            // 3. 处理接口返回结果
            if (!StacConstant.COMM_RESULT_S.equals(rsMsg.getEmType())) {
                saveErrorLog(head, "提交金税开票失败: SAP接口返回失败");
                return false;
            }

            // 4. 分批更新SAP数据（处理超过1000条的情况）
            boolean rs1 = updateSapDataInBatches(businessId, sapIds);

            // 5. 分批更新市场数据（处理超过1000条的情况）
            boolean rs2 = updateMarketDataInBatches(businessId, marketIds);

            // 6. 处理更新结果
            if (!rs1 || !rs2) {
                saveErrorLog(head, "提交金税开票失败: 数据更新失败");
                // 手动抛出异常让Spring事务回滚
                throw new ServiceException("数据更新失败，businessId: " + businessId);
            }

            // 7. 保存成功日志
            saveSuccessLog(head, "提交金税开票成功");
            return true;

        } catch (Exception e) {
            log.error("提交金税开票失败，批次号：" + businessId, e);
            saveErrorLog(businessId, "提交金税开票失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 分批更新SAP数据，解决IN语句超过1000条的问题
     */
    private boolean updateSapDataInBatches(String businessId, List<Long> sapIds) {
        if (CollUtil.isEmpty(sapIds)) {
            return true;
        }

        // 分批处理，每批1000条
        List<List<Long>> batches = ListUtil.partition(sapIds, 1000);
        boolean allSuccess = true;

        for (List<Long> batch : batches) {
            boolean success = acrcFormSapDataService.lambdaUpdate()
                    .set(AcrcFormSapData::getManualInvoiceNo, businessId)
                    .in(AcrcFormSapData::getId, batch)
                    .update();

            if (!success) {
                allSuccess = false;
                log.warn("更新SAP数据失败，businessId: {}, batch size: {}", businessId, batch.size());
            }
        }

        return allSuccess;
    }

    /**
     * 分批更新市场数据，解决IN语句超过1000条的问题
     */
    private boolean updateMarketDataInBatches(String businessId, List<Long> marketIds) {
        if (CollUtil.isEmpty(marketIds)) {
            return true;
        }

        // 分批处理，每批1000条
        List<List<Long>> batches = ListUtil.partition(marketIds, 1000);
        boolean allSuccess = true;

        for (List<Long> batch : batches) {
            boolean success = acrcFormMarketDataService.lambdaUpdate()
                    .set(AcrcFormMarketData::getManualInvoiceNo, businessId)
                    .in(AcrcFormMarketData::getId, batch)
                    .update();

            if (!success) {
                allSuccess = false;
                log.warn("更新市场数据失败，businessId: {}, batch size: {}", businessId, batch.size());
            }
        }

        return allSuccess;
    }

    /**
     * 保存成功日志
     */
    private void saveSuccessLog(AcrcManualInvoiceHead head, String message) {
        BatchFormUtils.saveAcctLog(head, null,
                AcrcConstant.LOG_OP_TYPE_SUBMIT_INVOICE,
                message, AcrcConstant.MSG_TYPE_INFO);
    }

    /**
     * 保存错误日志
     */
    private void saveErrorLog(AcrcManualInvoiceHead head, String message) {
        BatchFormUtils.saveAcctLog(head, null,
                AcrcConstant.LOG_OP_TYPE_SUBMIT_INVOICE,
                message, AcrcConstant.MSG_TYPE_ERROR);
    }

    private void saveErrorLog(String businessId, String message) {
        BatchFormUtils.saveAcctLog(businessId, null,
                AcrcConstant.LOG_OP_TYPE_SUBMIT_INVOICE,
                message, AcrcConstant.MSG_TYPE_ERROR);
    }

    @Override
    public void updateInvoiceStatus(Date startDate)  {
        if (ObjectUtil.isNull(startDate)) {
            //如果入参为空，则默认更新最新一个月的数据
            startDate = DateUtil.offset(DateUtil.date(), DateField.MONTH, -1);
        }
        BaseBatchVO filter = new BaseBatchVO();
        filter.setIsSubmit(1);
        filter.setIsInvoice(0);
        filter.setBatchDate(startDate);
        //获取为开票对账批次信息
        List<AcrcFormBatchHead> batchHeadList = acrcFormBatchHeadService.queryAcrcBatchHead(filter);
        if (CollUtil.isNotEmpty(batchHeadList)) {
            //放入MQ处理
            batchHeadList.forEach(head -> {
                RabbitmqMessageEntity<AcrcFormBatchHead> messageEntity = new RabbitmqMessageEntity<>();
                messageEntity.setMessageId(IdUtil.fastUUID());
                messageEntity.setTimestamp(DateUtil.now());
                messageEntity.setData(head);
                messageEntity.setRoutingKey(RabbitmqAcrcBatchConfig.ROUTING_KEY_INVOICE_STATUS);
                acrcBatchProducer.sendMessage(messageEntity);
                //记录日志
                BatchFormUtils.saveAcctLog(
                        head, null,
                        AcrcConstant.LOG_OP_TYPE_UPDATE_INVOICE_STATE,
                        "更新开票状态定时任务", AcrcConstant.MSG_TYPE_INFO);
            });
        }
    }

    @Override
    public boolean invokeInvoiceStatusWs(AcrcFormBatchHead head) {
        boolean rs = true;
        Integer isSubmit = NumberUtil.nullToZero(head.getIsSubmit());
        //提交金税开票的才更新
        if (1 == isSubmit) {
            String batchNo = head.getBatchNo();
            String compareAmtType = head.getBalanceCompareAmountType();
            //获取SAP数据
            List<AcrcFormSapData> sapList = sapDataService.queryFormSapData(batchNo, AcrcConstant.ACCT_DATA_SOURCE_MATCHED);
            if (CollUtil.isNotEmpty(sapList)) {
                //获取已匹配sap数据总金额
                BigDecimal totalPrice = BigDecimal.ZERO;
                List<SapInvoiceStatusDetail> detailList = new ArrayList<>();
                // 创建一个映射，用于根据compareAmtType获取对应的价格计算方法
                Map<String, Function<AcrcFormSapData, BigDecimal>> priceCalculators = new HashMap<>();
                priceCalculators.put(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET, sap -> NumberUtil.nullToZero(sap.getPriceBefDiscExtax()));
                priceCalculators.put(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD, sap -> NumberUtil.nullToZero(sap.getPriceBefDisc()));
                priceCalculators.put(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET, sap -> NumberUtil.nullToZero(sap.getPriceAftDiscExtax()));
                priceCalculators.put(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD, sap -> NumberUtil.nullToZero(sap.getPriceAftDisc()));

                // 遍历sapList，计算总价格并创建detailList
                for (AcrcFormSapData sap : sapList) {
                    // 获取当前sap对应的价格计算方法
                    Function<AcrcFormSapData, BigDecimal> priceCalculator = priceCalculators.getOrDefault(compareAmtType, s -> BigDecimal.ZERO);

                    // 累加价格到totalPrice
                    totalPrice = totalPrice.add(priceCalculator.apply(sap));

                    // 创建SapInvoiceStatusDetail对象并添加到detailList
                    SapInvoiceStatusDetail input = new SapInvoiceStatusDetail();
                    input.setVkorg(sap.getSalesOrg());
                    input.setBukrs(head.getCpyToSo());
                    input.setVbelnfp(sap.getSysInvoice());
                    input.setPosnr(sap.getInvoiceItem());
                    input.setZdzpcid(batchNo);
                    detailList.add(input);
                }

                /*
                 * 先判断是否金税开票字段是否是退货蓝票，如果不是退货蓝票再调用接口获取状态
                 * 退货蓝票：共享分配流水号之后不触发后续金税开票流程，判断批次号中所有已匹配SAP数据总金额为负数，则显示为“退货蓝票”
                 */
                boolean dataChanged = false;
                if (NumberUtil.isLess(totalPrice, BigDecimal.ZERO)) {
                    head.setIsSalesReturn(1);
                    dataChanged = true;
                }

                if (CollUtil.isNotEmpty(detailList)) {
                    dataChanged = invokeZvatNewInterface(head, detailList) || dataChanged;
                }

                //如果数据发生变化，则更新对账批次抬头表
                if (dataChanged) {
                    //更新对账批次抬头表
                    rs = acrcFormBatchHeadService.updateById(head);
                }
            }
        }
        return rs;
    }

    @Override
    public void updateUnclearStatus(Date startDate) {
        if (ObjectUtil.isNull(startDate)) {
            //如果入参为空，则默认更新最新一个月的数据
            startDate = DateUtil.offset(DateUtil.date(), DateField.MONTH, -1);
        }
        BaseBatchVO filter = new BaseBatchVO();
        filter.setIsSubmit(0);
        filter.setBatchDate(startDate);
        //获取为开票对账批次信息
        List<AcrcFormBatchHead> batchHeadList = acrcFormBatchHeadService.queryAcrcBatchHead(filter);
        if (CollUtil.isNotEmpty(batchHeadList)) {
            //放入MQ处理
            batchHeadList.forEach(head -> {
                RabbitmqMessageEntity<AcrcFormBatchHead> messageEntity = new RabbitmqMessageEntity<>();
                messageEntity.setMessageId(IdUtil.fastUUID());
                messageEntity.setTimestamp(DateUtil.now());
                messageEntity.setData(head);
                messageEntity.setRoutingKey(RabbitmqAcrcBatchConfig.ROUTING_KEY_UNCLEAR_STATUS);
                acrcBatchProducer.sendMessage(messageEntity);
                //记录日志
                BatchFormUtils.saveAcctLog(
                        head, null,
                        AcrcConstant.LOG_OP_TYPE_UPDATE_UNCLEAR_STATE,
                        "更新未清状态定时任务", AcrcConstant.MSG_TYPE_INFO);
            });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean invokeUnclearStatusWs(AcrcFormBatchHead head) {
        boolean rs = true;
        Integer isSubmit = head.getIsSubmit();
        //提交金税开票的才更新
        if (1 == isSubmit) {
            String batchNo = head.getBatchNo();
            //获取SAP数据
            List<AcrcFormSapData> sapList = sapDataService.queryFormSapData(batchNo, AcrcConstant.ACCT_DATA_SOURCE_MATCHED);
            if (CollUtil.isNotEmpty(sapList)) {
                //针对sapList的sysInvoice去重得List<String>
                List<String> sysInvoiceList = sapList.stream().map(AcrcFormSapData::getSysInvoice).distinct().toList();
                if (CollUtil.isNotEmpty(sysInvoiceList)) {
                    String vkorg = head.getSalesOrg();
                    UnpaidParam param = new UnpaidParam();
                    param.setImVkorg(vkorg);
                    List<UnpaidParamVbeln> itMainList = new ArrayList<>();
                    sysInvoiceList.forEach(sysInvoice -> {
                        UnpaidParamVbeln vbeln = new UnpaidParamVbeln();
                        vbeln.setVbeln(sysInvoice);
                        itMainList.add(vbeln);
                    });
                    param.setItMain(itMainList);
                    //调用接口返回结果
                    ReturnMsg returnMsg = stacService.callSapUnpaid(MuleServiceNameAcrcEnum.CHECKVF.getServiceName(), param);
                    List<UnpaidParamVbeln> rsList = returnMsg.getItMain();
                    if(CollUtil.isNotEmpty(rsList)){
                        //判断是否存在已处理无需对账的数据
                        rsList = rsList.stream().filter(o -> !AcrcConstant.UNCLEAR_STATUS_HANDLED.equals(o.getZstates())).toList();
                        if(CollUtil.isNotEmpty(rsList)){
                            //过滤sapList,取sapList中sysInvoice在rsList中vbeln的数据，并且dataSource是U的数据
                            List<String> finalRsList = rsList.stream().map(UnpaidParamVbeln::getVbeln).toList();
                            //未匹配中已处理无需对账的数据，需要判断是否在审批中 TODO
                            List<AcrcFormSapData> umMtchList = sapList.stream().filter(
                                    o -> finalRsList.contains(o.getSysInvoice())
                                            && AcrcConstant.ACCT_DATA_SOURCE_UNMATCH.equals(o.getSourceType())).toList();
                            //除未匹配外已处理无需对账的数据，做更新处理
                            List<AcrcFormSapData> excludeUmMtchList = sapList.stream().filter(
                                    o -> finalRsList.contains(o.getSysInvoice())
                                            && !AcrcConstant.ACCT_DATA_SOURCE_UNMATCH.equals(o.getSourceType())).toList();
                            if(CollUtil.isNotEmpty(umMtchList)){
                                List<AcrcFormSapData> splitList = umMtchList.stream().filter(
                                        obj -> 1 ==NumberUtil.nullToZero(obj.getIsSplit())).toList();
                                rs = sapDataService.removeBatchByIds(umMtchList);
                                //同步处理对账记录
                                BatchFormUtils batchFormUtils = new BatchFormUtils();
                                batchFormUtils.disposeAcctAndSplitRecord(false, head, umMtchList, splitList);
                            }
                            if(CollUtil.isNotEmpty(excludeUmMtchList)){
                                excludeUmMtchList.forEach(o -> o.setIsClear(AcrcConstant.UNCLEAR_STATUS_HANDLED));
                                int rows = sapDataService.coverSapData(excludeUmMtchList);
                                rs = rows > 0;
                            }
                        }
                    }
                }
            }
        }
        return rs;
    }

    @Override
    public boolean deleteSapAcctMark(String batchNo) {
        boolean rs = false;
        //撤销提交金税开票操作，删除SAP已对账标记
        if(StringUtils.isNotEmpty(batchNo)){
            ReturnMsg rsMsg = invokeSapInvoiceInterface(batchNo, AcrcConstant.INVOICE_OPERATION_TYPE_DEL);
            log.info("对账批次{}撤销提交金税开票返回信息：{}",batchNo,rsMsg.getEmMessage());
            if (StacConstant.COMM_RESULT_S.equals(rsMsg.getEmType())) {
                rs = true;
                AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
                //更新抬头
                head.setIsSubmit(0);
                head.setSubmitDate(null);
                rs = acrcFormBatchHeadService.updateById(head);
            } else {
                log.error("撤销提交金税开票失败，批次号：" + batchNo + "，返回信息：" + rsMsg.getEmMessage());
            }

            //记录日志
            String msg = rs ? "撤销提交金税开票成功" : "撤销提交金税开票失败";
            String msgType = rs ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
            BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_REVOKE_INVOICE, msg, msgType);
        }
        return rs;
    }

    @Override
    public Map<String, String> getUnClearStatus(String vkorg, List<String> invoiceList) {
        //获取系统发票未清状态信息
        Map<String, String> map = new HashMap<>();
        if(CollUtil.isNotEmpty(invoiceList)){
            UnpaidParam param = new UnpaidParam();
            param.setImVkorg(vkorg);
            List<UnpaidParamVbeln> itMainList = new ArrayList<>();
            invoiceList.forEach(sysInvoice -> {
                UnpaidParamVbeln bean = new UnpaidParamVbeln();
                bean.setVbeln(sysInvoice);
                itMainList.add(bean);
            });
            param.setItMain(itMainList);
            //调用接口返回结果
            ReturnMsg returnMsg = stacService.callSapUnpaid(MuleServiceNameAcrcEnum.CHECKVF.getServiceName(), param);
            List<UnpaidParamVbeln> rsList = returnMsg.getItMain();
            if(CollUtil.isNotEmpty(rsList)){
                map = rsList.stream().collect(Collectors.toMap(
                        UnpaidParamVbeln::getVbeln, UnpaidParamVbeln::getZstates, (existing, replacement) -> existing));
            }
        }
        return map;
    }

    @Override
    public VoucherStatusResponseDTO getUnClearVoucher(String cType, String bukrs, String lifnr) {
        VoucherStatusResponseDTO result = new VoucherStatusResponseDTO();
        //转换SAP接口参数
        VoucherStatusDTO body = convertVoucherStatusDTO(cType, bukrs, lifnr);
        if (ObjectUtil.isNotEmpty(body)) {
            //设置请求header
            Map<String, String> headers = new HashMap<>();
            String uri = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.MULE_URL_UN_CLEAR_VOUCHER);
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
            headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
            headers.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.UNCLEAR_VOUCHER.getServiceName());
            headers.put(MuleHeaderContants.SUBMIT_TIME, DateUtil.now());
            //调用接口
            String jsonStr = JSONUtil.toJsonStr(body);
            String rsMsg = httpMuleService.doPost(uri, jsonStr, headers, MuleServiceNameAcrcEnum.UNCLEAR_VOUCHER.getServiceDescription(), InterfaceType.SAP_VOUCHER);

            if (StringUtils.isNotEmpty(rsMsg)) {
                result = JSONUtil.toBean(rsMsg, JSONConfig.create().setIgnoreCase(true), VoucherStatusResponseDTO.class);
            }
        }
        return result;
    }

    private VoucherStatusDTO convertVoucherStatusDTO(String cType, String bukrs, String lifnr) {
        VoucherStatusDTO result = new VoucherStatusDTO();
        result.setCType(cType);
        List<VoucherStatusDetailDTO> itImport = new ArrayList<>();
        VoucherStatusDetailDTO input = new VoucherStatusDetailDTO();
        input.setBukrs(bukrs);
        input.setLifnr(lifnr);
        itImport.add(input);
        result.setItImport(itImport);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean zgzdSubmitToInvoice() {
        boolean rs = true;
        try {
            //交票日≠按需且≠实时的直挂直对客户，到了交票日的8点，系统自动将该客户下所有可开票的数据提交金税开票
            List<AcrcFormBatchHead> headList = acrcFormBatchHeadService.list(
                    new LambdaQueryWrapper<AcrcFormBatchHead>()
                            .eq(AcrcFormBatchHead::getIsSubmit, 0)
                            .eq(AcrcFormBatchHead::getBalanceAccountType, AcrcRuleConstant.ACRC_ACCOUNT_TYPE_ZGZD)
                            .eq(AcrcFormBatchHead::getOnDemondFlag, 0)
                            .eq(AcrcFormBatchHead::getSubmitRealTime, 0));

            //获取交票日期是今天的规则
            List<AcrcRuleForm> ruleList = acrcFormRuleService.queryAcrcRuleByTimeCategory(
                    AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME, false);

            if (CollUtil.isNotEmpty(headList) && CollUtil.isNotEmpty(ruleList)) {
                Map<String, List<AcrcRuleForm>> ruleMap = ruleList.stream().collect(Collectors.groupingBy(
                        o -> String.join(AcrcConstant.STR_CONNECTOR, o.getSalesOrg(), o.getCustomer(), o.getBu())
                ));
                //相同销售组织，客户，事业部的对账批次号一起提交开票
                Map<String, List<String>> map = headList.stream()
                        .collect(Collectors.groupingBy(
                                o -> String.join(AcrcConstant.STR_CONNECTOR, o.getSalesOrg(), o.getCust(), o.getBu()),
                                Collectors.mapping(AcrcFormBatchHead::getBatchNo, Collectors.toList())
                        ));
                if(ObjectUtil.isNotEmpty(map)){
                    for(String keyStr : map.keySet()){
                        List<String> batchNoList = map.get(keyStr);
                        if(CollUtil.isNotEmpty(batchNoList) && ruleMap.containsKey(keyStr)){
                            List<AcrcFormSapData> sapList = sapDataService.list(new LambdaQueryWrapper<AcrcFormSapData>()
                                    .in(AcrcFormSapData::getBatchNo, batchNoList));
                            List<AcrcFormMarketData> mktList = marketDataService.list(new LambdaQueryWrapper<AcrcFormMarketData>()
                                    .in(AcrcFormMarketData::getBatchNo, batchNoList));
                            //只针对满足条件的提交开票
                            List<String> validList = batchNoList.stream().filter(batchNo -> validToSubmitInvoice(batchNo, sapList, mktList)).toList();
                            if (CollUtil.isNotEmpty(validList)) {
                                List<AcrcFormSapData> validSapList = sapList.stream().filter(o -> validList.contains(o.getBatchNo())).toList();
                                IAcrcSapWsService service = (IAcrcSapWsService) AopContext.currentProxy();
                                ReturnMsg rsMsg = service.submitToInvoiceForZgzd(validList, validSapList);
                                rs = ObjectUtil.isNotEmpty(rsMsg) && StacConstant.COMM_RESULT_S.equals(rsMsg.getEmType());
                                if(rs){
                                    String inoviceResult = rsMsg.getEmMessage();
                                    //触发通知开票流程
                                    String invoiceBatchNo = BatchFormUtils.triggerNoticeInvoiceByBatch(validList, inoviceResult);
                                    if (StringUtils.isNotEmpty(invoiceBatchNo)) {
                                        boolean rs1 = acrcFormBatchHeadService.update(new LambdaUpdateWrapper<AcrcFormBatchHead>()
                                                .set(AcrcFormBatchHead::getIsSubmit, 1)
                                                .set(AcrcFormBatchHead::getSubmitDate, DateUtil.date())
                                                .set(AcrcFormBatchHead::getInvoiceResult, inoviceResult)
                                                .in(AcrcFormBatchHead::getBatchNo, validList));
                                        boolean rs2 = sapDataService.update(new LambdaUpdateWrapper<AcrcFormSapData>()
                                                .set(AcrcFormSapData::getManualInvoiceNo, invoiceBatchNo)
                                                .in(AcrcFormSapData::getBatchNo, validList));
                                        boolean rs3 = marketDataService.update(new LambdaUpdateWrapper<AcrcFormMarketData>()
                                                .set(AcrcFormMarketData::getManualInvoiceNo, invoiceBatchNo)
                                                .in(AcrcFormMarketData::getBatchNo, validList));
                                        if(!(rs1 && rs2 && rs3)){
                                            // 标记事务为回滚
                                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                        }
                                    }else{
                                        // 标记事务为回滚
                                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("直挂直对提交金税开票失败：",  e);
            rs = false;
            //记录日志
            BatchFormUtils.saveAcctLog(
                    "", null,
                    AcrcConstant.LOG_OP_TYPE_SUBMIT_INVOICE,
                    "直挂直对提交金税开票失败", AcrcConstant.MSG_TYPE_ERROR);

        }
        return rs;
    }

    @Override
    public ReturnMsg submitToInvoiceForZgzd(List<String> batchNoList, List<AcrcFormSapData> sapAllList) {
        ReturnMsg rsult = new ReturnMsg();
        if(CollUtil.isNotEmpty(batchNoList) && CollUtil.isNotEmpty(sapAllList)){
            rsult = invokeSapInvoiceInterfaceForBatch(batchNoList, AcrcConstant.INVOICE_OPERATION_TYPE_MOD, sapAllList);
        }
        return rsult;
    }

    private boolean validToSubmitInvoice(String batchNo, List<AcrcFormSapData> sapAllList, List<AcrcFormMarketData> mktAllList){
        List<String> excludeList = new ArrayList<>();
        excludeList.add(AcrcProcTypeEnum.AR0801.getProcType());
        boolean subProcFinished = BatchFormUtils.isValidForSubmitBatch(batchNo, excludeList);
        List<AcrcFormSapData> sapList = sapAllList.stream().filter(o ->
                StringUtils.equals(batchNo, o.getBatchNo())
                        && StringUtils.equals(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH, o.getSourceType())).toList();
        List<AcrcFormMarketData> mktList = mktAllList.stream().filter(o ->
                StringUtils.equals(batchNo, o.getBatchNo())
                        && StringUtils.equals(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH, o.getSourceType())).toList();
        log.info("直挂直对提交金税开票批次号：" + batchNo + "，SAP数据：" + sapList.size() + "，市场数据："
                + mktList.size() + "，子流程审批完成：" + subProcFinished);
        return subProcFinished && CollUtil.isEmpty(sapList) && CollUtil.isEmpty(mktList);
    }

    /**
     * @MethodName: submitToInvoiceByBatchNo
     * @Description: 根据对账批次号提交金税开票
     * @Author: yangmingrui
     * @Date: 2024/3/12 19:21
     * @param: batchNo
     * @return: boolean
     */
    private boolean submitToInvoiceByBatchNo(String batchNo, boolean fromMaster, List<String> msgList) {
        boolean rs = true;
        AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
        if(ObjectUtil.isEmpty(head)
                || (StringUtils.equals(AcrcRuleConstant.ACRC_ACCOUNT_TYPE_ZGZD, head.getBalanceAccountType())
                && 1 != NumberUtil.nullToZero(head.getSubmitRealTime()))
        ){
            log.error("批次号{}不满足提交开票条件，无法提交金税开票{}", batchNo, head);
            return true;
        }
        //指定批次提交金税开票
        //判断是否满足提交条件
        //审批中的子流程是否需要判断
        List<String> excludeList = new ArrayList<>();
        excludeList.add(AcrcProcTypeEnum.AR0801.getProcType());
        boolean subProcFinished = BatchFormUtils.isValidForSubmitBatch(batchNo, excludeList);
        List<AcrcFormSapData> sapList = fromMaster?
                sapDataService.queryFormSapDataFromMaster(batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                : sapDataService.queryFormSapData(batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
        List<AcrcFormMarketData> mktList = fromMaster?
                marketDataService.queryFormMarketDataFromMaster(batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                : marketDataService.queryFormMarketData(batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
        //子流程审批完成并且没有未对账数据才提交金税开票
        log.info("提交金税开票批次号：" + batchNo + "，SAP数据：" + sapList.size() + "，市场数据：" + mktList.size() + "，子流程审批完成：" + subProcFinished);
        if (subProcFinished && CollUtil.isEmpty(sapList) && CollUtil.isEmpty(mktList)) {
            ReturnMsg rsMsg = invokeSapInvoiceInterface(batchNo, AcrcConstant.INVOICE_OPERATION_TYPE_MOD);
            String invoiceResult = rsMsg.getEmMessage();
            log.info("对账批次{}提交金税开票返回信息：{}",batchNo,rsMsg.getEmMessage());
            if (StacConstant.COMM_RESULT_S.equals(rsMsg.getEmType())) {
                //更新抬头
                head.setIsSubmit(1);
                head.setInvoiceResult(invoiceResult);
                head.setSubmitDate(DateUtil.date());
                rs = acrcFormBatchHeadService.updateById(head);
                //保存日志
                BatchFormUtils.saveAcctLog(head, null, AcrcConstant.LOG_OP_TYPE_SUBMIT_INVOICE, "提交金税开票成功", AcrcConstant.MSG_TYPE_INFO);
            } else {
                //更新抬头
                head.setInvoiceResult(invoiceResult);
                head.setSubmitDate(DateUtil.date());
                acrcFormBatchHeadService.updateById(head);
                rs = false;
                log.error("提交金税开票失败，批次号：" + batchNo + "，返回信息：" + rsMsg.getEmMessage());
                msgList.add("提交金税开票失败");
                //保存日志
                BatchFormUtils.saveAcctLog(head, null, AcrcConstant.LOG_OP_TYPE_SUBMIT_INVOICE, "提交金税开票失败", AcrcConstant.MSG_TYPE_ERROR);
            }
        }
        return rs;
    }

    /**
     * @MethodName: invokeSapInvoiceInterface
     * @Description: 调用SAP提交（撤销）金税开票接口
     * @Author: yangmingrui
     * @Date: 2024/3/4 13:34
     * @param: batchNo
     * @param: operationType
     * @return: boolean
     */
    private ReturnMsg invokeSapInvoiceInterface(String batchNo, String operationType) {
        ReturnMsg returnMsg = new ReturnMsg();
        //转换SAP接口参数
        SapInvoiceOperationBody body = BatchFormUtils.convertInvoiceBody(batchNo, operationType);
        log.info("invokeSapInvoiceInterface body {} = {}",batchNo, body);
        if (ObjectUtil.isNotEmpty(body)) {
            //设置请求header
            Map<String, String> headers = new HashMap<>();
            String uri = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.MULE_URL_INVOICE_OPER);
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
            String transId = IdUtil.fastUUID();
            headers.put(MuleHeaderContants.TRANS_ID, transId);
            headers.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.SUBMIT_INVOICE.getServiceName());
            //调用接口
            String jsonStr = JSONUtil.toJsonStr(body);
            String rsMsg = httpMuleService.doPost(uri, jsonStr, headers, MuleServiceNameAcrcEnum.SUBMIT_INVOICE.getServiceDescription(), InterfaceType.SAP_VOUCHER);

            if (StringUtils.isNotEmpty(rsMsg)) {
                returnMsg = JSONUtil.toBean(rsMsg, JSONConfig.create().setIgnoreCase(true), ReturnMsg.class);
            }
        }
        return returnMsg;
    }

    /**
     * @MethodName: invokeSapInvoiceInterface
     * @Description: 调用SAP提交（撤销）金税开票接口
     * @Author: yangmingrui
     * @Date: 2024/3/4 13:34
     * @param: batchNo
     * @param: operationType
     * @return: boolean
     */
    public ReturnMsg invokeSapInvoiceInterfaceForManualInvoice(String businessId, String operationType) {
        ReturnMsg returnMsg = new ReturnMsg();
        //转换SAP接口参数
        SapInvoiceOperationBody body = BatchFormUtils.convertInvoiceBodyForManualInvoice(businessId, operationType);
        log.info("invokeSapInvoiceInterface body {} = {}", businessId, body);
        if (ObjectUtil.isNotEmpty(body)) {
            //设置请求header
            Map<String, String> headers = new HashMap<>();
            String uri = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.MULE_URL_INVOICE_OPER);
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
            String transId = IdUtil.fastUUID();
            headers.put(MuleHeaderContants.TRANS_ID, transId);
            headers.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.SUBMIT_INVOICE.getServiceName());
            //调用接口
            String jsonStr = JSONUtil.toJsonStr(body);
            String rsMsg = httpMuleService.doPost(uri, jsonStr, headers, MuleServiceNameAcrcEnum.SUBMIT_INVOICE.getServiceDescription(), InterfaceType.SAP_VOUCHER);

            if (StringUtils.isNotEmpty(rsMsg)) {
                returnMsg = JSONUtil.toBean(rsMsg, JSONConfig.create().setIgnoreCase(true), ReturnMsg.class);
            }
        }
        return returnMsg;
    }

    /**
     * @MethodName: invokeSapInvoiceInterfaceForBatch
     * @Description: 调用SAP提交（撤销）金税开票接口
     * @Author: yangmingrui
     * @Date: 2024/3/12 19:21
     * @param: batchNoList
     * @param: operationType
     * @param: sapList
     * @return: boolean
     */
    private ReturnMsg invokeSapInvoiceInterfaceForBatch(List<String> batchNoList, String operationType, List<AcrcFormSapData> sapList) {
        ReturnMsg returnMsg = new ReturnMsg();
        //转换SAP接口参数
        SapInvoiceOperationBody body = BatchFormUtils.convertInvoiceBodyForBatch(batchNoList, operationType, sapList);
        log.info("invokeSapInvoiceInterfaceForBatch body {} = {}",batchNoList, body);
        if (ObjectUtil.isNotEmpty(body)) {
            //设置请求header
            Map<String, String> headers = new HashMap<>();
            String uri = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.MULE_URL_INVOICE_OPER);
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
            String transId = IdUtil.fastUUID();
            headers.put(MuleHeaderContants.TRANS_ID, transId);
            headers.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.SUBMIT_INVOICE.getServiceName());
            //调用接口
            String jsonStr = JSONUtil.toJsonStr(body);
            String rsMsg = httpMuleService.doPost(uri, jsonStr, headers, MuleServiceNameAcrcEnum.SUBMIT_INVOICE.getServiceDescription(), InterfaceType.SAP_VOUCHER);

            if (StringUtils.isNotEmpty(rsMsg)) {
                returnMsg = JSONUtil.toBean(rsMsg, JSONConfig.create().setIgnoreCase(true), ReturnMsg.class);
            }
        }
        return returnMsg;
    }

    /**
     * @MethodName: invokeZvatNewInterface
     * @Description: 调用接口获取金税开票状态
     * @Author: yangmingrui
     * @Date: 2024/3/17 14:12
     * @param: head
     * @param: list
     * @return: boolean
     */
    private boolean invokeZvatNewInterface(AcrcFormBatchHead head, List<SapInvoiceStatusDetail> list) {
        boolean statusChanged = false;
        SapInvoiceStatusBody body = new SapInvoiceStatusBody();
        body.setItVattodz(list);
        //设置请求header
        Map<String, String> headers = new HashMap<>();
        String uri = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.MULE_URL_INVOICE_STATUS);
        headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
        String transId = IdUtil.fastUUID();
        headers.put(MuleHeaderContants.TRANS_ID, transId);
        headers.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.INVOICE_STATUS.getServiceName());
        //调用接口
        String jsonStr = JSONUtil.toJsonStr(body);
        String rs = httpMuleService.doPost(uri, jsonStr, headers, MuleServiceNameAcrcEnum.INVOICE_STATUS.getServiceDescription(), InterfaceType.SAP_STATUS);
        //执行结果判断
        if (StringUtils.isNotEmpty(rs)) {
            JSONObject jsonObject = JSONUtil.parseObj(rs, JSONConfig.create().setIgnoreCase(true));
            SapInvoiceStatusResponse response = jsonObject.toBean(SapInvoiceStatusResponse.class);
            if (ObjectUtil.isNotEmpty(response)) {
                List<SapInvoiceStatusResponseDetail> statusList = response.getStatusList();
                List<SapInvoiceStatusResponseDetail> billInfo = statusList;
                if (CollUtil.isNotEmpty(statusList)) {
                    /*
                     * 1）如接口表未返回值，则“是否分配流水号”=否，是否开金税=否；
                     * 2）如接口表取到值，排除VAT状态（VATSTA）= C、D、S、T、R的行项目，再按流水号分配日期+时间取最晚的一条，判断：
                     * 如排除后已无数据，则“是否分配流水号”=否，是否开金税=否；
                     * 如排除后，时间最晚一条数据ZEVAT_SFHC=X（红冲标记），则“是否分配流水号”=否，是否开金税=否；
                     * 如排除后，时间最晚一条数据ZEVAT_SFHC=空，则“是否分配流水号”=是；再判断“VAT号码”是否为空，如为空，则“是否开金税”=否，如不为空则“是否开金税”=是
                     * 注：由于SAP已经按流水号分配日期+时间排序，直接排除VAT状态（VATSTA）= C、D、S、T、R的行项目后取最后一条即可
                     * 金税发票状态说明：
                     * I-正数开票；C-作废；A-负数发票；R-红冲正数发票；D-流水号被删除标识；
                     * G-共享中心分配流水号；S-共享中心删除流水号；T-工厂已下载未打印退回；
                     */
                    List<MasterData> dictList = acrcMdmService.loadDictData(DictConstant.AR99_EXCLUED_VAT_STATUS);
                    List<String> excludedStatus =
                            Optional.ofNullable(dictList).orElse(new ArrayList<>()).stream().map(MasterData::getValue).toList();
                    statusList = statusList.stream().filter(o -> !excludedStatus.contains(o.getVatsta())).toList();
                    if(CollUtil.isNotEmpty(statusList)){
                        SapInvoiceStatusResponseDetail responseDetail =
                                Optional.ofNullable(statusList.getLast()).orElse(new SapInvoiceStatusResponseDetail());
                        if (StringUtils.equals(SapConstant.DELETE_X, responseDetail.getVatSfhc())) {
                            //红冲标记
                            head.setIsDistserNo(0);
                            head.setIsInvoice(0);
                            statusChanged = true;
                        } else {
                            head.setIsDistserNo(1);
                            head.setIsInvoice(StringUtils.isNotEmpty(responseDetail.getVatNum()) ? 1 : 0);
                            statusChanged = true;
                        }
                    }else{
                        //如排除后已无数据，则“是否分配流水号”=否，是否开金税=否；
                        head.setIsDistserNo(0);
                        head.setIsInvoice(0);
                        statusChanged = true;
                    }

                    //RabbitMQ处理，保存金税信息，留待自动清账使用
                    TaxBillingInfoVo taxBillingInfoVo = new TaxBillingInfoVo();
                    taxBillingInfoVo.setBatchHead(head);
                    taxBillingInfoVo.setStatusList(billInfo);
                    log.info("金税开票状态信息：{}", JSONUtil.toJsonStr(taxBillingInfoVo));
                    taxBillingInfoService.saveBillingInfo(taxBillingInfoVo);
//                    RabbitmqMessageEntity<TaxBillingInfoVo> messageEntity = new RabbitmqMessageEntity<>();
//                    messageEntity.setMessageId(IdUtil.fastUUID());
//                    messageEntity.setTimestamp(DateUtil.now());
//                    messageEntity.setData(taxBillingInfoVo);
//                    messageEntity.setRoutingKey(RabbitmqAcrcBatchConfig.ROUTING_KEY_TAX_BILLING);
//                    acrcBatchProducer.sendMessage(messageEntity);
                }else{
                    //如接口表未返回值，则“是否分配流水号”=否，是否开金税=否；
                    head.setIsDistserNo(0);
                    head.setIsInvoice(0);
                    statusChanged = true;
                }
            }
        }
        return statusChanged;
    }

}

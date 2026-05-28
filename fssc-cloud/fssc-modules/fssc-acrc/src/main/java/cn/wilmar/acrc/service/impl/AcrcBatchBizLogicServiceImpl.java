package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.domain.AcrcFormDiscountFee;
import cn.wilmar.acrc.domain.AcrcFormSettlementData;
import cn.wilmar.acrc.domain.DiffFormBillMergeDetail;
import cn.wilmar.acrc.domain.DiffFormInventoryItem;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.domain.vo.BatchMatchParamVO;
import cn.wilmar.acrc.domain.vo.GenAcctKeyParamVO;
import cn.wilmar.acrc.domain.vo.MergeAcctDataVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.rabbitmq.AcrcBatchProducer;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.MatchUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqAcrcBatchConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.*;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.RemoteMdmSapDelvoService;
import com.ruoyi.system.api.RemoteMdmSapInvoiceService;
import com.ruoyi.system.api.domain.*;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: AcrcBatchBizLogicServiceImpl
 * @Description: 对账批次公共服务类
 * @Author: yangmingrui
 * @CreateAt: 2024-03-12 14:54
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-12 14:54
 * @Comments: 对账批次公共服务类
 * @version: V1.0
 */
@Service
@Slf4j
public class AcrcBatchBizLogicServiceImpl implements IAcrcBatchBizLogicService {

    private final IAcrcBatchFormService acrcBatchFormService;
    private final IAcrcFormBatchHeadService acrcFormBatchHeadService;
    private final IAcrcFormSapDataService acrcFormSapDataService;
    private final IAcrcFormMarketDataService acrcFormMarketDataService;
    private final IAcrcFormRuleService acrcFormRuleService;
    private final IAcrcCustDataService acrcCustDataService;
    private final IAcrcMdmService acrcMdmService;
    private final AcrcBatchProducer acrcBatchProducer;
    private final IAcrcFormItemProcessService acrcFormItemProcessService;
    private final IDiffCfgMrtlMapService cfgMrtlMapService;
    private final IAcrcFormSettlementDataService settlementDataService;
    private final IAcrcSapWsService acrcSapWsService;
    private final RemoteMdmSapInvoiceService remoteMdmSapInvoiceService;
    private final RemoteMdmSapDelvoService remoteMdmSapDelvoService;
    private final RedisService redisService;
    private final IAcrcFormDiscountFeeService discountFeeService;
    private final IAcrcFormMarketDataDeleService acrcFormMarketDataDeleService;
    private final ICommCcpHeadService commCcpHeadService;
    private final ThreadPoolTaskExecutor acrcTaskExecutor;
    private final IDiffFormBillMergeDetailService billMergeDetailService;

    @Autowired
    public AcrcBatchBizLogicServiceImpl(IAcrcBatchFormService acrcBatchFormService,
                                        IAcrcFormBatchHeadService acrcFormBatchHeadService,
                                        IAcrcFormSapDataService acrcFormSapDataService,
                                        IAcrcFormMarketDataService acrcFormMarketDataService,
                                        IAcrcFormRuleService acrcFormRuleService,
                                        IAcrcCustDataService acrcCustDataService,
                                        IAcrcMdmService acrcMdmService,
                                        AcrcBatchProducer acrcBatchProducer,
                                        IAcrcFormItemProcessService acrcFormItemProcessService,
                                        IDiffCfgMrtlMapService cfgMrtlMapService,
                                        IAcrcFormSettlementDataService settlementDataService,
                                        IAcrcSapWsService acrcSapWsService,
                                        RemoteMdmSapInvoiceService remoteMdmSapInvoiceService,
                                        RemoteMdmSapDelvoService remoteMdmSapDelvoService,
                                        RedisService redisService,
                                        IAcrcFormDiscountFeeService discountFeeService,
                                        IAcrcFormMarketDataDeleService acrcFormMarketDataDeleService,
                                        ICommCcpHeadService commCcpHeadService,
                                        @Qualifier("acrcTaskExecutor") ThreadPoolTaskExecutor acrcTaskExecutor,
                                        IDiffFormBillMergeDetailService billMergeDetailService) {
        this.acrcBatchFormService = acrcBatchFormService;
        this.acrcFormBatchHeadService = acrcFormBatchHeadService;
        this.acrcFormSapDataService = acrcFormSapDataService;
        this.acrcFormMarketDataService = acrcFormMarketDataService;
        this.acrcFormRuleService = acrcFormRuleService;
        this.acrcCustDataService = acrcCustDataService;
        this.acrcMdmService = acrcMdmService;
        this.acrcBatchProducer = acrcBatchProducer;
        this.acrcFormItemProcessService = acrcFormItemProcessService;
        this.cfgMrtlMapService = cfgMrtlMapService;
        this.settlementDataService = settlementDataService;
        this.acrcSapWsService = acrcSapWsService;
        this.remoteMdmSapInvoiceService = remoteMdmSapInvoiceService;
        this.remoteMdmSapDelvoService = remoteMdmSapDelvoService;
        this.redisService = redisService;
        this.discountFeeService = discountFeeService;
        this.acrcFormMarketDataDeleService = acrcFormMarketDataDeleService;
        this.commCcpHeadService = commCcpHeadService;
        this.acrcTaskExecutor = acrcTaskExecutor;
        this.billMergeDetailService = billMergeDetailService;
    }

    @Override
    public ReturnMsg genBatchBySpecifiedData(AcrcRuleForm acrcRuleForm, List<AcrcFormMarketData> list) {
        ReturnMsg msg = new ReturnMsg();
        boolean rs = true;
        List<String> msgList = new ArrayList<>();
        String batchNo = acrcMdmService.genBusinessId(acrcRuleForm.getBukrs(), AcrcConstant.ACRC_ACCT_FUNC_TYPE);
        msg.setEmMsg(batchNo);
        log.info("指定数据生成对账批次开始，批次号：{}", batchNo);
        try {
            //指定数据单独生成对账批次
            if (ObjectUtil.isNotEmpty(acrcRuleForm) && CollUtil.isNotEmpty(list)) {
                //查询物料扩展映射表
                String saleOrg = acrcRuleForm.getSalesOrg();
                String cust = acrcRuleForm.getCustomer();
                String bu = acrcRuleForm.getBu();
//                //得到合并后的票折数据
//                List<BillMergeDataDTO> billMergeData = BatchFormUtils.mergeBillDiscountData(saleOrg, cust, bu, list);
                //转换待对账数据最小包装单位数量
                String checkStr = BatchFormUtils.convertMktUnit(acrcRuleForm.getBalanceCompareNumberType(), list);
                //checkStr返回的是没有物料映射的物料编码，不执行后续操作，直接结束
                if (StringUtils.isNotEmpty(checkStr)) {
                    checkStr = "物料编码：" + checkStr + "没有物料单位转换系数，请检查！";
                    msg = BatchFormUtils.convertResult2ReturnMsg(false, "生成对账批次失败！具体原因：" + checkStr);
                    return msg;
                } else {
                    //分组号Map，key:对账关键字；value:分组号，生成对账批次，map默认是空的
                    Map<String, Integer> grpNoMap = new HashMap<>();
                    String docNo = list.getFirst().getDocNo();
                    AcrcFormBatchHead batchHead = BatchFormUtils.createBatchHead(batchNo, acrcRuleForm, docNo);
                    //查询物料扩展映射表
                    Map<String, Integer> mrtlMap = BatchFormUtils.getMrtlMap(saleOrg, cust, bu);
                    for (AcrcFormMarketData acrcFormMarketData : list) {
                        String acctKey = BatchFormUtils.getAcctKey(batchHead, AcrcConstant.ACCT_DATA_TYPE_MARKET, acrcFormMarketData, mrtlMap, false);
                        acrcFormMarketData.setMtchKey(acctKey);
                        Integer grpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, false);
                        acrcFormMarketData.setGroupNo(grpNo);
                        acrcFormMarketData.setBatchNo(batchNo);
                        acrcFormMarketData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                        acrcFormMarketData.setSysCode(acrcRuleForm.getSysCode());
                        acrcFormMarketData.setSysTxt(acrcRuleForm.getSysTxt());
                        acrcFormMarketData.setBu(acrcRuleForm.getBu());
                        acrcFormMarketData.setBuTxt(acrcRuleForm.getBuTxt());
                        acrcFormMarketData.setGrpDesc(acrcRuleForm.getGrpDesc());
                    }
                    AcrcBatchForm batchForm = new AcrcBatchForm();
                    batchForm.setBatchNo(batchNo);
                    batchForm.setHead(batchHead);
                    batchForm.setMktList(list);
//                    batchForm.setBillMergeData(billMergeData);
                    rs = acrcBatchFormService.saveBatchForm(batchForm);
                    IAcrcBatchBizLogicService bizLogicService = (IAcrcBatchBizLogicService) AopContext.currentProxy();
//                    //和票折合并数据一起保存对账批次信息，保持事务一致性
//                    rs = bizLogicService.saveBatchFormWithMergeData(batchForm);
                    log.info("saveBatchForm，批次号：{}，保存结果：{}", batchNo, rs);
                    if (rs) {
                        //重新匹配对账批次数据
                        log.info("matchDataByBatchNo准备开始");
                        log.info("matchDataByBatchNo start " + DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss.SSS"));
                        bizLogicService.matchDataByBatchNo(batchNo, msgList, true, null, null, false);
                        //触发子流程
                        BatchFormUtils.triggerSubProcess(batchNo, true, msgList);
                        //匹配完成直接提交金税开票，方法内部会自动判断满足条件的会自动提交金税开票
                        acrcSapWsService.submitToInvoice(batchNo, true, msgList);
                        //触发通知开票流程
                        BatchFormUtils.triggerNoticeInvoiceProc(batchNo, msgList, true);
                        log.info("matchDataByBatchNo end " + DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss.SSS"));
                    }
                }
            }
        } catch (Exception e) {
            log.error("生成对账批次执行genBatchBySpecifiedData方法失败，批次号{}：{}", batchNo, e.getMessage());
            msgList.add(e.getMessage());
        }
        if (rs) {
            msg.setEmType(StacConstant.COMM_RESULT_S);
            msg.setEmMessage(batchNo);
        } else {
            msg.setEmType(StacConstant.COMM_RESULT_E);
            msg.setEmMessage("生成对账批次失败！");
        }
        if (CollUtil.isNotEmpty(msgList)) {
            String emMsg = msg.getEmMessage();
            msg.setEmMessage(String.join(AcrcRuleConstant.SEMICOLON_CN, emMsg, String.join(AcrcRuleConstant.SEMICOLON_CN, msgList)));
        }
        return msg;
    }

    @Override
    public ReturnMsg genBatchBySpecifiedData4Job(AcrcRuleForm acrcRuleForm, List<AcrcFormMarketData> list) {
        ReturnMsg msg = new ReturnMsg();
        boolean rs = true;
        List<String> msgList = new ArrayList<>();
        String batchNo = acrcMdmService.genBusinessId(acrcRuleForm.getBukrs(), AcrcConstant.ACRC_ACCT_FUNC_TYPE);
        msg.setEmMsg(batchNo);
        log.info("指定数据生成对账批次开始，批次号：{}", batchNo);
        try {
            //指定数据单独生成对账批次
            if (ObjectUtil.isNotEmpty(acrcRuleForm) && CollUtil.isNotEmpty(list)) {
                //处理票折数据数据合并
                String saleOrg = acrcRuleForm.getSalesOrg();
                String cust = acrcRuleForm.getCustomer();
                String bu = acrcRuleForm.getBu();
//                //得到合并后的票折数据
//                List<BillMergeDataDTO> billMergeData = BatchFormUtils.mergeBillDiscountData(saleOrg, cust, bu, list);
                //转换待对账数据最小包装单位数量
                String checkStr = BatchFormUtils.convertMktUnit(acrcRuleForm.getBalanceCompareNumberType(), list);
                //checkStr返回的是没有物料映射的物料编码，不执行后续操作，直接结束
                if (StringUtils.isNotEmpty(checkStr)) {
                    checkStr = "物料编码：" + checkStr + "没有物料单位转换系数，请检查！";
                    msg = BatchFormUtils.convertResult2ReturnMsg(false, "生成对账批次失败！具体原因：" + checkStr);
                    return msg;
                } else {
                    //分组号Map，key:对账关键字；value:分组号，生成对账批次，map默认是空的
                    Map<String, Integer> grpNoMap = new HashMap<>();
                    String docNo = list.getFirst().getDocNo();
                    AcrcFormBatchHead batchHead = BatchFormUtils.createBatchHead(batchNo, acrcRuleForm, docNo);
                    //查询物料扩展映射表
                    Map<String, Integer> mrtlMap = BatchFormUtils.getMrtlMap(saleOrg, cust, bu);
                    for (AcrcFormMarketData acrcFormMarketData : list) {
                        String acctKey = BatchFormUtils.getAcctKey(batchHead, AcrcConstant.ACCT_DATA_TYPE_MARKET, acrcFormMarketData, mrtlMap, false);
                        acrcFormMarketData.setMtchKey(acctKey);
                        Integer grpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, false);
                        acrcFormMarketData.setGroupNo(grpNo);
                        acrcFormMarketData.setBatchNo(batchNo);
                        acrcFormMarketData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                        acrcFormMarketData.setSysCode(acrcRuleForm.getSysCode());
                        acrcFormMarketData.setSysTxt(acrcRuleForm.getSysTxt());
                        acrcFormMarketData.setBu(acrcRuleForm.getBu());
                        acrcFormMarketData.setBuTxt(acrcRuleForm.getBuTxt());
                        acrcFormMarketData.setGrpDesc(acrcRuleForm.getGrpDesc());
                    }
                    AcrcBatchForm batchForm = new AcrcBatchForm();
                    batchForm.setBatchNo(batchNo);
                    batchForm.setHead(batchHead);
                    batchForm.setMktList(list);
//                    batchForm.setBillMergeData(billMergeData);
                    rs = acrcBatchFormService.saveBatchForm(batchForm);
//                    IAcrcBatchBizLogicService bizLogicService = (IAcrcBatchBizLogicService) AopContext.currentProxy();
//                    //和票折合并数据一起保存对账批次信息，保持事务一致性
//                    rs = bizLogicService.saveBatchFormWithMergeData(batchForm);
                    log.info("saveBatchForm，批次号：{}，保存结果：{}", batchNo, rs);
                    if (rs) {
                        //改为MQ处理
                        BatchMatchParamVO params = new BatchMatchParamVO();
                        params.setBatchNo(batchNo);
                        params.setFromMaster(true);
                        params.setMsgList(msgList);
                        params.setFetchSapData(true);
                        RabbitmqMessageEntity<BatchMatchParamVO> messageEntity = new RabbitmqMessageEntity<>();
                        messageEntity.setMessageId(IdUtil.fastUUID());
                        messageEntity.setTimestamp(DateUtil.now());
                        messageEntity.setData(params);
                        messageEntity.setRoutingKey(RabbitmqAcrcBatchConfig.ROUTING_KEY_BATCH_MATCH);
                        acrcBatchProducer.sendMessage(messageEntity);
                    }
                }
            }
        } catch (Exception e) {
            log.error("生成对账批次执行genBatchBySpecifiedData方法失败，批次号{}：{}", batchNo, e.getMessage());
            msgList.add(e.getMessage());
        }
        msg = BatchFormUtils.convertResult2ReturnMsg(rs, rs ? batchNo : "生成对账批次失败！");
        if (CollUtil.isNotEmpty(msgList)) {
            String emMsg = msg.getEmMessage();
            msg.setEmMessage(String.join(AcrcRuleConstant.SEMICOLON_CN, emMsg, String.join(AcrcRuleConstant.SEMICOLON_CN, msgList)));
        }
        return msg;
    }

    @Override
    public ReturnMsg genBatchBySpecifiedData4JobForDirectInvoice(AcrcRuleForm acrcRuleForm, List<AcrcFormSapData> list) {
        ReturnMsg msg = new ReturnMsg();
        boolean rs = true;
        List<String> msgList = new ArrayList<>();
        String batchNo = acrcMdmService.genBusinessId(acrcRuleForm.getBukrs(), AcrcConstant.ACRC_ACCT_FUNC_TYPE);
        msg.setEmMsg(batchNo);
        log.info("指定数据生成对账批次开始，批次号：{}", batchNo);
        try {
            //指定数据单独生成对账批次
            if (ObjectUtil.isNotEmpty(acrcRuleForm) && CollUtil.isNotEmpty(list)) {
                //处理票折数据数据合并
                String saleOrg = acrcRuleForm.getSalesOrg();
                String cust = acrcRuleForm.getCustomer();
                String bu = acrcRuleForm.getBu();

                //分组号Map，key:对账关键字；value:分组号，生成对账批次，map默认是空的
                Map<String, Integer> grpNoMap = new HashMap<>();
                String docNo = "";
                AcrcFormBatchHead batchHead = BatchFormUtils.createBatchHead(batchNo, acrcRuleForm, docNo);
                //查询物料扩展映射表
                Map<String, Integer> mrtlMap = BatchFormUtils.getMrtlMap(saleOrg, cust, bu);
                for (AcrcFormSapData acrcFormMarketData : list) {
                    String acctKey = BatchFormUtils.getAcctKey(batchHead, AcrcConstant.ACCT_DATA_TYPE_SAP, acrcFormMarketData, mrtlMap, false);
                    acrcFormMarketData.setMtchKey(acctKey);
                    Integer grpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, false);
                    acrcFormMarketData.setGroupNo(grpNo);
                    acrcFormMarketData.setBatchNo(batchNo);
                    acrcFormMarketData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_MATCHED);
                    acrcFormMarketData.setBu(acrcRuleForm.getBu());
                    acrcFormMarketData.setBuTxt(acrcRuleForm.getBuTxt());
                }
                AcrcBatchForm batchForm = new AcrcBatchForm();
                batchForm.setBatchNo(batchNo);
                batchForm.setHead(batchHead);
                batchForm.setSapList(list);
                rs = acrcBatchFormService.saveBatchForm(batchForm);
                log.info("saveBatchForm，批次号：{}，保存结果：{}", batchNo, rs);
                acrcSapWsService.submitToInvoice(batchNo, true, msgList);
            }
        } catch (Exception e) {
            log.error("生成对账批次执行genBatchBySpecifiedData方法失败，批次号{}：{}", batchNo, e.getMessage());
            msgList.add(e.getMessage());
        }
        msg = BatchFormUtils.convertResult2ReturnMsg(rs, rs ? batchNo : "生成对账批次失败！");
        if (CollUtil.isNotEmpty(msgList)) {
            String emMsg = msg.getEmMessage();
            msg.setEmMessage(String.join(AcrcRuleConstant.SEMICOLON_CN, emMsg, String.join(AcrcRuleConstant.SEMICOLON_CN, msgList)));
        }
        return msg;
    }

    @Override
    public ReturnMsg
    joinSpecifiedBatch(AcrcRuleForm ruleForm, BaseBatchVO filter, List<AcrcFormSettlementData> stList,
                       List<AcrcFormDiscountFee> dfList, List<AcrcFormMarketData> mktList) {
        ReturnMsg msg = new ReturnMsg();
        try {
            String batchNo = filter.getBatchNo();
            //获取对账开票规则
            String salesOrg = filter.getSalesOrg();
            String cust = filter.getCust();
            String bu = filter.getBu();
//            AcrcRuleForm ruleForm = null;
//            if (StringUtils.isNotEmpty(salesOrg) && StringUtils.isNotEmpty(cust)
//                    && StringUtils.isNotEmpty(bu) && CollUtil.isNotEmpty(mktList)) {
//                ruleForm = acrcFormRuleService.queryRuleFormByBusKey(salesOrg, bu, cust);
//            }
            //有对账批次号的，则将数据加入指定批次，没有对账批次的，则list中的数据重新生成新的对账批次
            if (StringUtils.isNotEmpty(batchNo)) {
                if (CollUtil.isNotEmpty(stList) || CollUtil.isNotEmpty(dfList)) {
                    List<String> msgList = new ArrayList<>();
                    boolean rs = acrcCustDataService.joinBatch(ruleForm, stList, dfList, msgList);
                    msg = BatchFormUtils.convertResult2ReturnMsg(rs, rs ? batchNo : "加入指定批次失败！具体原因：" + msgList);
                    if (rs) {
                        //重新匹配对账批次数据
                        IAcrcBatchBizLogicService bizLogicService = (IAcrcBatchBizLogicService) AopContext.currentProxy();
                        bizLogicService.matchDataByBatchNo(batchNo, msgList, true, null, null, false);
                        try {
                            //触发子流程
                            BatchFormUtils.triggerSubProcess(batchNo, true, msgList);
                            //匹配完成直接提交金税开票，方法内部会自动判断满足条件的会自动提交金税开票
                            acrcSapWsService.submitToInvoice(batchNo, true, msgList);
                            //触发通知开票流程
                            BatchFormUtils.triggerNoticeInvoiceProc(batchNo, msgList, true);
                        } catch (Exception e) {
                            msgList.add(e.getMessage());
                        }

                        //处理返回消息
                        if (CollUtil.isNotEmpty(msgList)) {
                            String emMsg = msg.getEmMessage();
                            msg.setEmMessage(String.join(AcrcRuleConstant.SEMICOLON_CN, emMsg, String.join(AcrcRuleConstant.SEMICOLON_CN, msgList)));
                        }
                    }
                }
            } else {
                //没有对账批次号的，则将list数据单独生成新的对账批次
                if (StringUtils.isNotEmpty(salesOrg) && StringUtils.isNotEmpty(cust)
                        && StringUtils.isNotEmpty(bu) && ObjectUtil.isNotEmpty(ruleForm) && CollUtil.isNotEmpty(mktList)) {
                    msg = genBatchBySpecifiedData(ruleForm, mktList);
                }
            }
        } catch (Exception e) {
            log.error("生成对账批次执行joinSpecifiedBatch方法失败：{}", e.getMessage());
        }

        return msg;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean matchDataByBatchNo(String batchNo, List<String> msgList, boolean fetchSapData,
                                      List<AcrcFormSapData> initiateSapList, List<Integer> groupNoList, boolean fromJob) throws Exception {
        boolean rs = true;
        log.info("对账批次{}匹配开始", batchNo);
        try {
            //查询表头，获取对账规则信息
            AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHeadFromMaster(batchNo);
            if (ObjectUtil.isNotEmpty(head)) {
                //抓取最新的我司待对账数据
                if (fetchSapData) {
                    // #5113 按采购订单号、验收单号、提单号对账逻辑优化
                    fetchLatestSapData(batchNo, true, head, initiateSapList, fromJob);
                }

                //按提单单位对账时，处理卖场数据对账数量
                if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(head.getBalanceCompareNumberType())) {
                    List<AcrcFormSapData> allSapList = acrcFormSapDataService.getDataByGrpNoFromMaster(
                            batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH, groupNoList);
                    List<AcrcFormMarketData> allMktList = acrcFormMarketDataService.getDataByGrpNoFromMaster(
                            batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH, groupNoList);
                    IAcrcBatchBizLogicService currentProxy = (IAcrcBatchBizLogicService) AopContext.currentProxy();
                    currentProxy.handleAcctDataByBolUnit(true, false, head, allSapList, allMktList);
                }

                //查询未匹配数据
                List<AcrcFormMarketData> mktList = acrcFormMarketDataService.getDataByGrpNoFromMaster(
                        batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH, groupNoList);
                List<AcrcFormSapData> sapList = acrcFormSapDataService.getDataByGrpNoFromMaster(
                        batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH, groupNoList);

                //如果数据不为空，则继续处理
                if (CollUtil.isNotEmpty(mktList) || CollUtil.isNotEmpty(sapList)) {
                    // #7000 客户结算规则增加数量容差字段 需要重置：是否有量差和容差相关字段
                    if (CollUtil.isNotEmpty(mktList)) {
                        mktList.stream()
                                .collect(Collectors.groupingBy(AcrcFormMarketData::getGroupNo))
                                .forEach((key, values) -> {
                                    head.setUsedQt(NumberUtil.nullToZero(head.getUsedQt()).subtract(NumberUtil.nullToZero(values.getFirst().getQuantityTolerance())));
                                    values.forEach(mkt -> {
                                        mkt.setMatchedSingleSideFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                                        mkt.setQuantityTolerance(BigDecimal.ZERO);
                                    });
                                });
                    }
                    if (CollUtil.isNotEmpty(sapList)) {
                        sapList.stream()
                                .collect(Collectors.groupingBy(AcrcFormSapData::getGroupNo))
                                .forEach((key, values) -> {
                                    values.forEach(sap -> {
                                        sap.setMatchedSingleSideFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                                        sap.setQuantityTolerance(BigDecimal.ZERO);
                                    });
                                });
                    }
                    //对账数量比较
                    String compareNumType = head.getBalanceCompareNumberType();
                    //对账金额比较：折前/折后，含税/未税
                    String compareAmtType = head.getBalanceCompareAmountType();
                    mktList = BatchFormUtils.handleSapSingleData(batchNo, mktList, sapList);
                    //处理卖场数据分组号
                    BatchFormUtils.handleMktGrpNo(head, true, mktList);
                    //将对账数据转换为map，key为对账关键字，value为包含相同对账关键字的我司及卖场数据
                    Map<String, CompareDataDTO> mtchMap = getMatchDataMap(batchNo, head, sapList, mktList);

                    List<AcrcFormSapData> tmpSapList = new ArrayList<>();
                    List<AcrcFormMarketData> tmpMktList = new ArrayList<>();
                    //相同对账关键字，计算差异数量，差异金额等
                    //判断是否有量差，有量差的不需要继续比较金额，没有量差的才继续比较金额
                    boolean existQuanDiff = false;
                    boolean existUnTally = false;
                    boolean existPriceDiff = false;
                    if (CollUtil.isNotEmpty(mtchMap)) {
                        long begin = System.currentTimeMillis();
                        //将sapList和mktList转成Map，方便后续处理
                        Map<Long, AcrcFormSapData> sapTmpMap = sapList.stream()
                                .collect(Collectors.toMap(AcrcFormSapData::getId, obj -> obj, (key1, key2) -> key1));
                        Map<Long, AcrcFormMarketData> mktTmpMap = mktList.stream()
                                .collect(Collectors.toMap(AcrcFormMarketData::getId, obj -> obj, (key1, key2) -> key1));
                        //获取分组号Map
                        Map<String, Integer> grpNoMap = BatchFormUtils.getGrpNoMap(batchNo, true);
                        //设置差异字段
                        for (Map.Entry<String, CompareDataDTO> entry : mtchMap.entrySet()) {
                            String keyStr = entry.getKey();
                            CompareDataDTO compareData = entry.getValue();
                            //计算并设置差异字段
                            setCompareDataDiffFields(existUnTally, compareData, compareAmtType, compareNumType);
                            List<CompareDataDetailDTO> compareDetailList = compareData.getList();
                            compareDetailList.sort(Comparator.comparing(
                                    CompareDataDetailDTO::getDataType,
                                    Comparator.nullsLast(Comparator.naturalOrder())
                            ).reversed());
                            //更新我方数据及卖场数据差异金额，差异数量等字段
                            //判断原始数量是否对平
                            boolean isOriginQuanMtched = BatchFormUtils.isOriginQuanMtched(compareNumType, compareData);
                            //如果是按箱数对比，如果数量不匹配的，会转成最小单位对比，所以需要结合DiffQuantity和DiffQuanMinUnit两个字段判断数量是否匹配
                            if (!AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumType)) {
                                //不是按箱匹配的情况下，将diffTotalQuan赋给diffQuanMinUnit,后续判断数量是否匹配均按diffQuanMinUnit判断
                                compareData.setDiffQuanMinUnit(isOriginQuanMtched ? BigDecimal.ZERO : compareData.getDiffQuantity());
                            }
                            // 当前匹配数据是否有量差
                            boolean isCurrMatchedExistQuanDiff = isOriginQuanMtched || !BatchFormUtils.existQuanDiff(compareNumType, compareData);
                            String acctUnit = StringUtils.EMPTY;
                            for (CompareDataDetailDTO dto : compareDetailList) {
                                String dataType = dto.getDataType();
                                Long id = dto.getId();
                                if (AcrcConstant.ACCT_DATA_TYPE_SAP.equals(dataType)) {
                                    AcrcFormSapData sap = sapTmpMap.get(id);
                                    // #7000 客户结算规则增加数量容差字段 是否有量差 = 0时才处理量差
                                    if (ObjectUtil.isNotEmpty(sap)) {
                                        // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断，默认= 0
                                        sap.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                                        sap.setDiffMoney(compareData.getDiffTotalAmt());
                                        if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(compareNumType)) {
                                            if (compareData.isSameSapSalesUnit()) {
                                                sap.setDiffAmt(isOriginQuanMtched ? BigDecimal.ZERO : compareData.getDiffQuantity());
                                            } else {
                                                sap.setDiffAmt(compareData.getDiffQuantity());
                                            }
                                        } else {
                                            sap.setDiffAmt(compareData.getDiffQuantity());
                                        }
                                        if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumType)) {
                                            sap.setDiffMinAmt(compareData.getDiffQuanMinUnit());
                                        }
                                        // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                                        if (isCurrMatchedExistQuanDiff) {
                                            sap.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                                        }
                                        sap.setMtchKey(keyStr);
                                        Integer grpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, keyStr, false);
                                        sap.setGroupNo(grpNo);

                                        if (isOriginQuanMtched) {
                                            sap.setAcctNum(sap.getSalesAmt());
                                            acctUnit = sap.getSalesUnit();
                                            sap.setAcctUnit(acctUnit);
                                        }
                                        tmpSapList.add(sap);
                                    }
                                } else if (AcrcConstant.ACCT_DATA_TYPE_MARKET.equals(dataType)) {
                                    AcrcFormMarketData mkt = mktTmpMap.get(id);
                                    // #7000 客户结算规则增加数量容差字段 是否有量差 = 0时才处理量差
                                    if (ObjectUtil.isNotEmpty(mkt)) {
                                        // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断，默认= 0
                                        mkt.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                                        mkt.setDiffMoney(compareData.getDiffTotalAmt());
                                        if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(compareNumType)) {
                                            if (compareData.isSameSapSalesUnit()) {
                                                mkt.setDiffAmt(isOriginQuanMtched ? BigDecimal.ZERO : compareData.getDiffQuantity());
                                            } else {
                                                mkt.setDiffAmt(compareData.getDiffQuantity());
                                            }
                                        } else {
                                            mkt.setDiffAmt(compareData.getDiffQuantity());
                                        }
                                        if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumType)) {
                                            mkt.setDiffMinAmt(compareData.getDiffQuanMinUnit());
                                        }

                                        // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                                        if (isCurrMatchedExistQuanDiff) {
                                            mkt.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                                        }
                                        // 票折数据默认无量差
                                        if (AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(mkt.getSlDataType())) {
                                            mkt.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                                        }

                                        mkt.setMtchKey(keyStr);
                                        Integer grpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, keyStr, false);
                                        mkt.setGroupNo(grpNo);
                                        if (isOriginQuanMtched) {
                                            mkt.setAcctNum(mkt.getAmtInbox());
                                            mkt.setAcctUnit(acctUnit);
                                        }
                                        tmpMktList.add(mkt);
                                    }
                                }
                            }

                            //重新判断是否有量差
                            if (!existQuanDiff) {
                                existQuanDiff = !isOriginQuanMtched && BatchFormUtils.existQuanDiff(compareNumType, compareData);
                            }
                            //重新判断是否有价差
                            if (!existPriceDiff) {
                                existPriceDiff = 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(compareData.getDiffTotalAmt()));
                            }

                        }
                        log.error("刷新匹配-处理匹配数据-end，批次号：{}，耗时：{}, existQuanDiff-{},existPriceDiff-{}", batchNo, System.currentTimeMillis() - begin, existQuanDiff, existPriceDiff);
                    }

                    //更新数据，分组号，差异金额，差异数量等字段
//                    if (CollUtil.isNotEmpty(tmpSapList) || CollUtil.isNotEmpty(tmpMktList)) {
//                        log.info("对账批次{}匹配开始，更新数据，我司数据量{}，卖场数据量{};", batchNo, tmpSapList.size(), tmpMktList.size());
//                        AcrcBatchForm acrcBatchForm = new AcrcBatchForm();
//                        acrcBatchForm.setSapList(tmpSapList);
//                        acrcBatchForm.setMktList(tmpMktList);
//                        rs = acrcBatchFormService.saveOrUpdateBatchForm(acrcBatchForm);
//                    }
                    // #7000 处理量差容差
                    handleQuantityTolerance(head, tmpSapList, tmpMktList);
                    // #7000 容差处理后无条件重新判断是否有量差（容差可能消除之前判断的量差，必须以最终状态为准）
                    existQuanDiff = tmpMktList.stream().anyMatch(mkt -> mkt.getMatchedQuantityFlag() == AcrcConstant.MATCHED_QUANTITY_FLAG_NO);

                    // #7000 客户结算规则增加数量容差字段 更新表头已用数量容差
                    acrcFormBatchHeadService.updateById(head);
                    //单独更新
                    if (CollUtil.isNotEmpty(tmpSapList)) {
                        acrcFormSapDataService.updateBatchById(tmpSapList);
                    }

                    if (CollUtil.isNotEmpty(tmpMktList)) {
                        acrcFormMarketDataService.updateBatchById(tmpMktList);
                    }

                    //如果不存在量差，但有审批中的量差单据，则直接结束量差流程
                    boolean existWholeBatchQuanDiff = BatchFormUtils.existWholeBatchQuanDiff(compareNumType, batchNo);
                    log.info("刷新匹配-直接结束量差流程批次号{} =是否存在量差={}=", batchNo, existWholeBatchQuanDiff);
                    if (!existWholeBatchQuanDiff) {
                        //如果不存在量差，但有审批中的量差单据，则直接结束量差流程
                        boolean lcExistUnTally = false;
                        if (CollUtil.isNotEmpty(sapList)) {
                            lcExistUnTally = sapList.stream().anyMatch(sap -> StringUtils.isEmpty(sap.getSysInvoice()));
                        }
                        log.info("刷新匹配-直接结束量差流程批次号{} ={}=={}", batchNo, CollUtil.isNotEmpty(sapList), lcExistUnTally);
                        //获取审批中的无法匹配跟进流程单据号
                        CommCcpHead commHead = BatchFormUtils.getInProcUnMatchBusId(batchNo);
                        if (!lcExistUnTally && ObjectUtil.isNotEmpty(commHead)) {
                            completeProcess(commHead.getBusinessId(), commHead.getFlowInstanceId());
                        }

                    }
                    //如果不存在量差，则继续判断金额差异
                    if (!existUnTally && !existQuanDiff) {
                        //针对mtchMap中的数据进行对比处理,只剩下对账关键字下包含双方数据的
                        Map<String, CompareDataDTO> rangeAllMap = mtchMap.entrySet().stream()
                                .filter(entry -> AcrcConstant.ACCT_DATA_TYPE_ALL.equals(entry.getValue().getDataRange()))
                                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

                        //已匹配数据处理，没有差异数量，已经理货的,只过滤已理货，并且数量差异为0的，金额差异结合容差判断
                        //没有金额差异的，直接转到已匹配
                        handleNoPrcDiffData(rangeAllMap, sapList, mktList);
                        //有差异金额的结合容差判断
                        Map<String, CompareDataDTO> mtchedMap = rangeAllMap.entrySet().stream()
                                .filter(entry -> {
                                    CompareDataDTO data = entry.getValue();
                                    int tallyState = NumberUtil.nullToZero(data.getTallyState());
                                    BigDecimal diffTotalAmt = NumberUtil.nullToZero(data.getDiffTotalAmt());
                                    //已理货并且差异金额不为0
                                    return tallyState == 1 && diffTotalAmt.compareTo(BigDecimal.ZERO) != 0;
                                })
                                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
                        //继续结合容差判断金额差异
                        if (CollUtil.isNotEmpty(mtchedMap)) {
                            //判断容差是否合理
                            boolean rcValid = judgeRcValid(batchNo, head);
                            //如果容差均在范围内或者不存在任何金额差异，则所有匹配的数据全部转到已匹配
                            if (!existPriceDiff || rcValid) {
                                changeToMtched(sapList, mktList, mtchedMap);
                            }
                        }
                    }
                }
            }
            //记录日志
            BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_BATCH_MATCH, "对账批次匹配", AcrcConstant.MSG_TYPE_INFO);

            //按物料匹配
            IAcrcBatchBizLogicService bizLogicService = (IAcrcBatchBizLogicService) AopContext.currentProxy();
            bizLogicService.matchByMrtl(batchNo, fetchSapData, msgList, initiateSapList, groupNoList, fromJob);

//            handleNoTransRelationSituation(batchNo, head.getBalanceCompareNumberType(), msgList, initiateSapList);

        } catch (Exception e) {
            log.error("对账批次匹配执行matchDataByBatchNo方法失败", e);
            throw new ServiceException("对账批次匹配执行失败:" + e);
        }
        return rs;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean matchByMrtl(String batchNo, boolean fetchSapData, List<String> msgList,
                               List<AcrcFormSapData> initiateSapList, List<Integer> groupNoList, boolean fromJob) throws Exception {
        boolean rs = true;
        log.info("对账批次{}按物料匹配开始", batchNo);
        try {
            //先判断是否可以按物料匹配
            if (BatchFormUtils.canMtchByMrtl(batchNo)) {
                log.info("对账批次{}允许按物料匹配", batchNo);
                //查询表头，获取对账规则信息
                AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHeadFromMaster(batchNo);
                if (ObjectUtil.isNotEmpty(head)) {
                    //抓取最新的我司待对账数据
                    head.setMtchByMrtl(true);
                    if (fetchSapData) {
                        // #5113 按采购订单号、验收单号、提单号对账逻辑优化
                        fetchLatestSapData(batchNo, true, head, initiateSapList, fromJob);
                    }

                    //按提单单位对账时，处理卖场数据对账数量
                    if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(head.getBalanceCompareNumberType())) {
                        List<AcrcFormSapData> allSapList = acrcFormSapDataService.getDataByGrpNoFromMaster(
                                batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH, groupNoList);
                        List<AcrcFormMarketData> allMktList = acrcFormMarketDataService.getDataByGrpNoFromMaster(
                                batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH, groupNoList);
                        IAcrcBatchBizLogicService currentProxy = (IAcrcBatchBizLogicService) AopContext.currentProxy();
                        currentProxy.handleAcctDataByBolUnit(true, false, head, allSapList, allMktList);
                    }

                    //查询未匹配数据
                    List<AcrcFormMarketData> mktList = acrcFormMarketDataService.getDataByGrpNoFromMaster(
                            batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH, groupNoList);
                    List<AcrcFormSapData> sapList = acrcFormSapDataService.getDataByGrpNoFromMaster(
                            batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH, groupNoList);

                    //如果数据不为空，则继续处理
                    if (CollUtil.isNotEmpty(mktList) || CollUtil.isNotEmpty(sapList)) {
                        //对账数量比较
                        String compareNumType = head.getBalanceCompareNumberType();
                        //对账金额比较：折前/折后，含税/未税
                        String compareAmtType = head.getBalanceCompareAmountType();
                        mktList = BatchFormUtils.handleSapSingleData(batchNo, mktList, sapList);
                        //将对账数据转换为map，key为对账关键字，value为包含相同对账关键字的我司及卖场数据
                        // #7000 客户结算规则增加数量容差字段 需要重置：是否有量差和容差相关字段
                        if (CollUtil.isNotEmpty(mktList)) {
                            mktList.stream()
                                    .collect(Collectors.groupingBy(AcrcFormMarketData::getGroupNo))
                                    .forEach((key, values) -> {
                                        head.setUsedQt(NumberUtil.nullToZero(head.getUsedQt()).subtract(NumberUtil.nullToZero(values.getFirst().getQuantityTolerance())));
                                        values.forEach(mkt -> {
                                            mkt.setMatchedSingleSideFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                                            mkt.setQuantityTolerance(BigDecimal.ZERO);
                                        });
                                    });
                        }
                        if (CollUtil.isNotEmpty(sapList)) {
                            sapList.stream()
                                    .collect(Collectors.groupingBy(AcrcFormSapData::getGroupNo))
                                    .forEach((key, values) -> {
                                        values.forEach(sap -> {
                                            sap.setMatchedSingleSideFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                                            sap.setQuantityTolerance(BigDecimal.ZERO);
                                        });
                                    });
                        }
                        //处理卖场数据分组号
                        head.setMtchByMrtl(false);
                        BatchFormUtils.handleMktGrpNo(head, true, mktList);
                        //将对账数据转换为map，key为对账关键字，value为包含相同对账关键字的我司及卖场数据
                        Map<String, CompareDataDTO> mtchMap = getMatchDataMap(batchNo, head, sapList, mktList);

                        List<AcrcFormSapData> tmpSapList = new ArrayList<>();
                        List<AcrcFormMarketData> tmpMktList = new ArrayList<>();
                        //相同对账关键字，计算差异数量，差异金额等
                        //判断是否有量差，有量差的不需要继续比较金额，没有量差的才继续比较金额
                        boolean existQuanDiff = false;
                        boolean existUnTally = false;
                        boolean existPriceDiff = false;
                        if (CollUtil.isNotEmpty(mtchMap)) {
                            long begin = System.currentTimeMillis();
                            //将sapList和mktList转成Map，方便后续处理
                            Map<Long, AcrcFormSapData> sapTmpMap = sapList.stream()
                                    .collect(Collectors.toMap(AcrcFormSapData::getId, obj -> obj, (key1, key2) -> key1));
                            Map<Long, AcrcFormMarketData> mktTmpMap = mktList.stream()
                                    .collect(Collectors.toMap(AcrcFormMarketData::getId, obj -> obj, (key1, key2) -> key1));
                            //获取分组号Map
                            Map<String, Integer> grpNoMap = BatchFormUtils.getGrpNoMap(batchNo, true);
                            //设置差异字段
                            for (Map.Entry<String, CompareDataDTO> entry : mtchMap.entrySet()) {
                                String keyStr = entry.getKey();
                                CompareDataDTO compareData = entry.getValue();
                                //计算并设置差异字段
                                setCompareDataDiffFields(existUnTally, compareData, compareAmtType, compareNumType);
                                List<CompareDataDetailDTO> compareDetailList = compareData.getList();
                                compareDetailList.sort(Comparator.comparing(
                                        CompareDataDetailDTO::getDataType,
                                        Comparator.nullsLast(Comparator.naturalOrder())
                                ).reversed());
                                //更新我方数据及卖场数据差异金额，差异数量等字段
                                //判断原始数量是否对平
                                boolean isOriginQuanMtched = BatchFormUtils.isOriginQuanMtched(compareNumType, compareData);

                                //如果是按箱数对比，如果数量不匹配的，会转成最小单位对比，所以需要结合DiffQuantity和DiffQuanMinUnit两个字段判断数量是否匹配
                                if (!AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumType)) {
                                    //不是按箱匹配的情况下，将diffTotalQuan赋给diffQuanMinUnit,后续判断数量是否匹配均按diffQuanMinUnit判断
                                    compareData.setDiffQuanMinUnit(isOriginQuanMtched ? BigDecimal.ZERO : compareData.getDiffQuantity());
                                }

                                // 当前匹配数据是否有量差
                                boolean isCurrMatchedExistQuanDiff = isOriginQuanMtched || !BatchFormUtils.existQuanDiff(compareNumType, compareData);
                                String acctUnit = StringUtils.EMPTY;
                                for (CompareDataDetailDTO dto : compareDetailList) {
                                    String dataType = dto.getDataType();
                                    Long id = dto.getId();
                                    if (AcrcConstant.ACCT_DATA_TYPE_SAP.equals(dataType)) {
                                        AcrcFormSapData sap = sapTmpMap.get(id);
                                        // #7000 客户结算规则增加数量容差字段 是否有量差 = 0时才处理量差
                                        if (ObjectUtil.isNotEmpty(sap)) {
                                            // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断，默认= 0
                                            sap.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                                            sap.setDiffMoney(compareData.getDiffTotalAmt());
                                            if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(compareNumType)) {
                                                if (compareData.isSameSapSalesUnit()) {
                                                    sap.setDiffAmt(isOriginQuanMtched ? BigDecimal.ZERO : compareData.getDiffQuantity());
                                                } else {
                                                    sap.setDiffAmt(compareData.getDiffQuantity());
                                                }
                                            } else {
                                                sap.setDiffAmt(compareData.getDiffQuantity());
                                            }
                                            if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumType)) {
                                                sap.setDiffMinAmt(compareData.getDiffQuanMinUnit());
                                            }
                                            // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                                            if (isCurrMatchedExistQuanDiff) {
                                                sap.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                                            }
                                            sap.setMtchKey(keyStr);
                                            Integer grpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, keyStr, false);
                                            sap.setGroupNo(grpNo);
                                            if (isOriginQuanMtched) {
                                                sap.setAcctNum(sap.getSalesAmt());
                                                acctUnit = sap.getSalesUnit();
                                                sap.setAcctUnit(acctUnit);
                                            }
                                            tmpSapList.add(sap);
                                        }
                                    } else if (AcrcConstant.ACCT_DATA_TYPE_MARKET.equals(dataType)) {
                                        AcrcFormMarketData mkt = mktTmpMap.get(id);
                                        // #7000 客户结算规则增加数量容差字段 是否有量差 = 0时才处理量差
                                        if (ObjectUtil.isNotEmpty(mkt)) {
                                            // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断，默认= 0
                                            mkt.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                                            mkt.setDiffMoney(compareData.getDiffTotalAmt());
                                            if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(compareNumType)) {
                                                if (compareData.isSameSapSalesUnit()) {
                                                    mkt.setDiffAmt(isOriginQuanMtched ? BigDecimal.ZERO : compareData.getDiffQuantity());
                                                } else {
                                                    mkt.setDiffAmt(compareData.getDiffQuantity());
                                                }
                                            } else {
                                                mkt.setDiffAmt(compareData.getDiffQuantity());
                                            }
                                            if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumType)) {
                                                mkt.setDiffMinAmt(compareData.getDiffQuanMinUnit());
                                            }
                                            // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                                            if (isCurrMatchedExistQuanDiff) {
                                                mkt.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                                            }
                                            mkt.setMtchKey(keyStr);
                                            Integer grpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, keyStr, false);
                                            mkt.setGroupNo(grpNo);
                                            if (isOriginQuanMtched) {
                                                mkt.setAcctNum(mkt.getAmtInbox());
                                                mkt.setAcctUnit(acctUnit);
                                            }
                                            tmpMktList.add(mkt);
                                        }
                                    }
                                }

                                //重新判断是否有量差
                                if (!existQuanDiff) {
                                    existQuanDiff = !isOriginQuanMtched && BatchFormUtils.existQuanDiff(compareNumType, compareData);
                                }
                                //重新判断是否有价差
                                if (!existPriceDiff) {
                                    existPriceDiff = 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(compareData.getDiffTotalAmt()));
                                }

                            }
                            log.error("刷新匹配按物料-处理匹配数据-end，批次号：{}，耗时：{}, existQuanDiff-{},existPriceDiff-{}", batchNo, System.currentTimeMillis() - begin, existQuanDiff, existPriceDiff);
                        }

                        //更新数据，分组号，差异金额，差异数量等字段
                        //单独更新
                        // #7000 处理量差容差
                        handleQuantityTolerance(head, tmpSapList, tmpMktList);
                        // #7000 容差处理后无条件重新判断是否有量差（容差可能消除之前判断的量差，必须以最终状态为准）
                        existQuanDiff = tmpMktList.stream().anyMatch(mkt -> mkt.getMatchedQuantityFlag() == AcrcConstant.MATCHED_QUANTITY_FLAG_NO);

                        // #7000 客户结算规则增加数量容差字段 更新表头已用数量容差
                        acrcFormBatchHeadService.updateById(head);

                        if (CollUtil.isNotEmpty(tmpSapList)) {
                            acrcFormSapDataService.updateBatchById(tmpSapList);
                        }

                        if (CollUtil.isNotEmpty(tmpMktList)) {
                            acrcFormMarketDataService.updateBatchById(tmpMktList);
                        }

                        //如果不存在量差，但有审批中的量差单据，则直接结束量差流程
                        boolean existWholeBatchQuanDiff = BatchFormUtils.existWholeBatchQuanDiff(compareNumType, batchNo);
                        log.info("刷新匹配按物料-直接结束量差流程批次号{} =是否存在量差={}=", batchNo, existWholeBatchQuanDiff);
                        if (!existWholeBatchQuanDiff) {
                            //如果不存在量差，但有审批中的量差单据，则直接结束量差流程
                            boolean lcExistUnTally = false;
                            if (CollUtil.isNotEmpty(sapList)) {
                                lcExistUnTally = sapList.stream().anyMatch(sap -> org.apache.commons.lang3.StringUtils.isEmpty(sap.getSysInvoice()));
                            }
                            log.info("刷新匹配按物料-直接结束量差流程批次号{} ={}=={}", batchNo, CollUtil.isNotEmpty(sapList), lcExistUnTally);
                            //获取审批中的无法匹配跟进流程单据号
                            CommCcpHead commHead = BatchFormUtils.getInProcUnMatchBusId(batchNo);
                            if (!lcExistUnTally && ObjectUtil.isNotEmpty(commHead)) {
                                completeProcess(commHead.getBusinessId(), commHead.getFlowInstanceId());
                            }

                        }
                        //如果不存在量差，则继续判断金额差异
                        if (!existUnTally && !existQuanDiff) {
                            //针对mtchMap中的数据进行对比处理,只剩下对账关键字下包含双方数据的
                            Map<String, CompareDataDTO> rangeAllMap = mtchMap.entrySet().stream()
                                    .filter(entry -> AcrcConstant.ACCT_DATA_TYPE_ALL.equals(entry.getValue().getDataRange()))
                                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

                            //已匹配数据处理，没有差异数量，已经理货的,只过滤已理货，并且数量差异为0的，金额差异结合容差判断
                            //没有金额差异的，直接转到已匹配
                            handleNoPrcDiffData(rangeAllMap, sapList, mktList);
                            //有差异金额的结合容差判断
                            Map<String, CompareDataDTO> mtchedMap = rangeAllMap.entrySet().stream()
                                    .filter(entry -> {
                                        CompareDataDTO data = entry.getValue();
                                        int tallyState = NumberUtil.nullToZero(data.getTallyState());
                                        BigDecimal diffTotalAmt = NumberUtil.nullToZero(data.getDiffTotalAmt());
                                        //已理货并且差异金额不为0
                                        return tallyState == 1 && diffTotalAmt.compareTo(BigDecimal.ZERO) != 0;
                                    })
                                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
                            //继续结合容差判断金额差异
                            if (CollUtil.isNotEmpty(mtchedMap)) {
                                //判断容差是否合理
                                boolean rcValid = judgeRcValid(batchNo, head);
                                //如果容差均在范围内或者不存在任何金额差异，则所有匹配的数据全部转到已匹配
                                if (!existPriceDiff || rcValid) {
                                    changeToMtched(sapList, mktList, mtchedMap);
                                }
                            }
                        }
                    }
                }
                //记录日志
                BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_BATCH_MATCH, "对账批次按物料匹配", AcrcConstant.MSG_TYPE_INFO);
            }
        } catch (Exception e) {
            log.error("对账批次按物料匹配执行matchByMrtl方法失败", e);
            throw new ServiceException("对账批次按物料匹配执行失败:" + e);
        }
        return rs;
    }

    private void handleQuantityTolerance(AcrcFormBatchHead head, List<AcrcFormSapData> sapList, List<AcrcFormMarketData> mktList) {
        // 逻辑上不会有我司单边数据，所以，以卖场分组号的第一行数据判断
        if (head == null || head.getQuantityTolerance() == 0 || CollUtil.isEmpty(mktList)) {
            return;
        }
        // 已分组号分组
        Map<Integer, List<AcrcFormMarketData>> mKtGroupMap = mktList.stream()
                .collect(Collectors.groupingBy(AcrcFormMarketData::getGroupNo));
        Map<Integer, List<AcrcFormSapData>> sapGroupMap = CollUtil.isEmpty(sapList) ?
                new HashMap<>() : sapList.stream()
                .collect(Collectors.groupingBy(AcrcFormSapData::getGroupNo));
        // 对账数量比较
        String compareNumType = head.getBalanceCompareNumberType();
        // 数量容差起    正负都有可能
        BigDecimal quantityToleranceL = NumberUtil.nullToZero(head.getQuantityToleranceL());
        // 数量容差止    正负都有可能
        BigDecimal quantityToleranceH = NumberUtil.nullToZero(head.getQuantityToleranceH());
        mKtGroupMap.forEach((groupNo, mktData) -> {
            AcrcFormMarketData mktFirstItem = mktData.getFirst();
            // 只判断有量差标记的，且有我司数据的
            if (mktFirstItem.getMatchedQuantityFlag() == AcrcConstant.MATCHED_QUANTITY_FLAG_NO && sapGroupMap.containsKey(groupNo)) {
                // 已用容差     正负都有可能
                BigDecimal usedQt = NumberUtil.nullToZero(head.getUsedQt());
                // 当前差异数量   正负都有可能
                // 待确认容差数量取值
                boolean isBox = AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumType);
                BigDecimal currDiffQuan = isBox ? NumberUtil.nullToZero(mktFirstItem.getDiffMinAmt()) : NumberUtil.nullToZero(mktFirstItem.getDiffAmt());
                // 按分组判断：直接用本次差异数量判断是否在 [L, H] 区间内，不叠加已用容差
                boolean isWithinLower = currDiffQuan.compareTo(quantityToleranceL) >= 0;
                boolean isWithinUpper = currDiffQuan.compareTo(quantityToleranceH) <= 0;
                if (isWithinLower && isWithinUpper) {
                    // 命中容差：记录累计已用容差（usedQt += currDiffQuan），并设置所有差异数量为0
                    head.setUsedQt(usedQt.add(currDiffQuan));
                    mktData.forEach(item -> {
                        if (isBox) {
                            item.setDiffMinAmt(BigDecimal.ZERO);
                        } else {
                            item.setDiffAmt(BigDecimal.ZERO);
                        }
                        item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                        item.setQuantityTolerance(currDiffQuan);
                    });
                    if (sapGroupMap.containsKey(groupNo)) {
                        sapGroupMap.get(groupNo).forEach(item -> {
                            if (isBox) {
                                item.setDiffMinAmt(BigDecimal.ZERO);
                            } else {
                                item.setDiffAmt(BigDecimal.ZERO);
                            }
                            item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                            item.setQuantityTolerance(currDiffQuan);
                        });
                    }
                }
            }
        });
    }

    private void handleNoTransRelationSituation(String batchNo, String compareNumType, List<String> msgList,
                                                List<AcrcFormSapData> initiateSapList) throws Exception {
        //如果是按提单单位对账，没有转换系数也会加入批次，但是如果存在量差没有匹平，则需要从批次删除，对账批次重新匹配
        // 提前检查条件，避免不必要的查询
        if (StringUtils.isEmpty(batchNo) || !AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(compareNumType)) {
            return;
        }

        List<AcrcFormSapData> sapList = acrcFormSapDataService.queryFormSapDataFromMaster(batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
        if (CollUtil.isEmpty(sapList)) {
            return;
        }

        // 使用谓词过滤目标数据
        Predicate<AcrcFormSapData> noTransRelationPredicate = sap ->
                1 == NumberUtil.nullToZero(sap.getNoTransRelation());

        Predicate<AcrcFormSapData> amountDifferencePredicate = sap -> {
            BigDecimal diffAmt = NumberUtil.nullToZero(sap.getDiffAmt());
            BigDecimal salesAmt = NumberUtil.nullToZero(sap.getSalesAmt());
            BigDecimal acctNum = NumberUtil.nullToZero(sap.getAcctNum());

            return BigDecimal.ZERO.compareTo(diffAmt) != 0 ||
                    (BigDecimal.ZERO.compareTo(salesAmt) != 0 &&
                            BigDecimal.ZERO.compareTo(acctNum) == 0);
        };

        List<AcrcFormSapData> result = sapList.stream()
                .filter(noTransRelationPredicate.and(amountDifferencePredicate))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(result)) {
            return;
        }

        // 简化删除和重新匹配逻辑
        if (!acrcFormSapDataService.removeBatchByIds(result)) {
            return;
        }

        IAcrcBatchBizLogicService bizLogicService = (IAcrcBatchBizLogicService) AopContext.currentProxy();
        bizLogicService.matchDataByBatchNo(batchNo, msgList, false, initiateSapList, null, false);
    }

    /**
     * @MethodName: completeProcess
     * @Description: 结束流程
     * @Author: yangmingrui
     * @Date: 2024/9/26 23:03
     * @param: businessId 业务单据号
     * @param: flowInstanceId 流程实例号
     */
    private void completeProcess(String businessId, String flowInstanceId) {
        IProcessService processService = SpringUtils.getBean(IProcessService.class);
        R r = processService.autoComplete(flowInstanceId);
        log.info("业务单号：{}，流程单号：{}，自动结束流程结果编码：{}，自动结束流程结果数据：{}，自动结束流程结果消息：{}",
                businessId, flowInstanceId, r.getCode(), r.getData(), r.getMsg());
        if (r.getCode() == Constants.SUCCESS) {
            log.info("业务单号：{}，流程单号：{}自动结束流程成功！", businessId, flowInstanceId);
        } else {
            log.error("业务单号：{}，流程单号：{}自动结束流程失败！", businessId, flowInstanceId);
        }
    }

    /**
     * @MethodName: fetchLatestSapData
     * @Description: 抓取最新的能匹配上的我司数据
     * @Author: yangmingrui
     * @Date: 2024/8/12 23:09
     * @param: batchNo 对账批次号
     * @param: fromMaster 是否从主库查询
     * @param: head 对账批次抬头信息
     * @param: initiateSapList 匹配上的新加入批次的我司数据，返回给前端
     * @param: fromJob 是否由定时任务触发
     */
    private void fetchLatestSapData(String batchNo, boolean fromMaster, AcrcFormBatchHead head,
                                    List<AcrcFormSapData> initiateSapList, boolean fromJob) {
        long begin = System.currentTimeMillis();
        /*
         * 如果需要抓取我司数据，需要先把对账批次中未匹配的，匹配方式不是手工匹配的拆分数据删除
         * 比如批次中已经有一个8了，剩余的2下次刷新又匹配进来了，那就是8和2两条数据，不利于后续处理，
         * 所以需要将8删除，再查询待对账数据，则会查询到一条数量为10的数据
         */
        List<AcrcFormSapData> basisSapList = new ArrayList<>();
        BatchFormUtils.disposeBatchSplitData(head, batchNo, fromMaster);
        BaseBatchVO filter = new BaseBatchVO();
        filter.setBatchNo(batchNo);
        filter.setSalesOrg(head.getSalesOrg());
        filter.setCust(head.getCust());
        filter.setBu(head.getBu());
        filter.setBukrs(head.getCpyToSo());
        filter.setExcludeSapZeroAmt(true);
        filter.setIsAllowDirectInvoice(CommonConstants.NO_FLAG);
        basisSapList = acrcFormSapDataService.querySapBasisData(filter);
        log.error("刷新匹配-抓取最新的我司待对账数据-end，批次号：{}，耗时：{}", batchNo, System.currentTimeMillis() - begin);
        if (CollUtil.isNotEmpty(basisSapList)) {
            //查询客户数据，以客户数据为准，抓取能匹配上的我司数据
            List<AcrcFormMarketData> batchMktList = acrcFormMarketDataService.queryFormMarketDataFromMaster(batchNo, null);
            if (CollUtil.isEmpty(batchMktList)) {
                return;
            }
            // #7697 执行刷新匹配时，不可影响因单边数据匹配形成的分组关系
            batchMktList = batchMktList.stream()
                    .filter(Objects::nonNull)
                    .filter(item -> item.getMatchedSingleSideFlag() == 0)
                    .toList();
            if (CollUtil.isEmpty(batchMktList)) {
                return;
            }
            Map<String, Integer> grpNoMap = BatchFormUtils.getGrpNoMap(batchNo, fromMaster);
            //按最新的卖场数据抓取能匹配的我司数据存入数据库
            // #5113 按采购订单号、验收单号、提单号对账逻辑优化
            // #8097 job触发时，无法匹配流程结束后，无量差的卖场数据，不再进行重新匹配
            if (fromJob && BatchFormUtils.hasCompletedProcFlow(batchNo, AcrcConstant.BUSINESS_TYPE_MATCH)) {
                List<AcrcFormMarketData> handleMktList = new ArrayList<>(batchMktList
                        .stream()
                        .filter(mkt -> mkt.getMatchedQuantityFlag() == 0)
                        .toList()
                );
                if (CollUtil.isEmpty(handleMktList)) {
                    return;
                }
                fetchMtchedSapData(head, handleMktList, grpNoMap, basisSapList, initiateSapList);
            } else {
                fetchMtchedSapData(head, batchMktList, grpNoMap, basisSapList, initiateSapList);
            }

            //每次匹配需要查询是否有当前批次的借贷项，需要抓取加入当前批次
            fetchInventoryData(batchNo, head, basisSapList);
        }
    }

    /**
     * @MethodName: getMatchDataMap
     * @Description: 获取数据匹配Map
     * @Author: yangmingrui
     * @Date: 2024/8/12 23:10
     * @param: batchNo 对账批次号
     * @param: head 对账批次抬头信息
     * @param: sapList 我司数据
     * @param: mktList 卖场数据
     * @return: java.util.Map<java.lang.String, cn.wilmar.acrc.domain.dto.CompareDataDTO>
     */
    private Map<String, CompareDataDTO> getMatchDataMap(String batchNo, AcrcFormBatchHead head, List<AcrcFormSapData> sapList,
                                                        List<AcrcFormMarketData> mktList) {
        //以卖场数据对账匹配关键字
        Map<String, CompareDataDTO> mtchMap = new HashMap<>();
        //销售组织
        String saleOrg = head.getSalesOrg();
        //客户
        String cust = head.getCust();
        //事业部
        String bu = head.getBu();

        //查询物料扩展映射表
        Map<String, Integer> mrtlMap = BatchFormUtils.getMrtlMap(saleOrg, cust, bu);
        //获取子流程信息
        Map<String, String> itemMap = acrcFormItemProcessService.initItemProcMap(batchNo);

        //以卖场数据为准，get待匹配数据
        matchDataDealMkt(head, mtchMap, mktList, itemMap, mrtlMap);
        //处理我司数据
        matchDataDealSap(head, mtchMap, sapList, itemMap, mrtlMap);

        return mtchMap;
    }

    /**
     * @MethodName: setCompareDataDiffFields
     * @Description: 设置CompareData差异字段
     * @Author: yangmingrui
     * @Date: 2024/8/12 23:21
     * @param: existUnTally 是否存在未理货数据
     * @param: compareData 对比数据
     * @param: compareAmtType 对账金额比较
     * @param: compareNumType 对账数量比较
     */
    private void setCompareDataDiffFields(boolean existUnTally, CompareDataDTO compareData,
                                          String compareAmtType, String compareNumType) {
        //是否存在未理或数据
        existUnTally = 0 == NumberUtil.nullToZero(compareData.getTallyState());
        List<CompareDataDetailDTO> compareDetailList = compareData.getList();
        // 我司对账比较金额汇总
        BigDecimal sapTotalAmt = BatchFormUtils.getSumSapCompareAmt(compareAmtType, compareDetailList);
        // 卖场对账比较金额汇总
        BigDecimal mktTotalAmt = BatchFormUtils.getSumMktCompareAmt(compareAmtType, compareDetailList);
        // 差异金额,计算公式：∑对方数据“金额” -∑我方数据“金额”
        BigDecimal diffTotalAmt = NumberUtil.round(mktTotalAmt.subtract(sapTotalAmt), 2);

        // 我司数量汇总
        BigDecimal sapTotalQuan = BatchFormUtils.getSumSapCompareQuan(compareNumType, compareDetailList);
        BigDecimal sapTotalMinUnitQuan = BatchFormUtils.getSumSapCompareQuan(AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT, compareDetailList);
        // 卖场数量汇总
        BigDecimal mktTotalQuan = BatchFormUtils.getSumMktCompareQuan(compareNumType, compareDetailList);
        BigDecimal mktTotalMinUnitQuan = BatchFormUtils.getSumMktCompareQuan(AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT, compareDetailList);
        // 差异数量  :∑对方数据“数量” -∑我方数据“数量”
        BigDecimal diffTotalQuan = NumberUtil.round(mktTotalQuan.subtract(sapTotalQuan), 3);
        BigDecimal diffTotalQuanMinUnit = NumberUtil.round(mktTotalMinUnitQuan.subtract(sapTotalMinUnitQuan), 3);
        compareData.setDiffQuantity(diffTotalQuan);
        compareData.setDiffTotalAmt(diffTotalAmt);
        compareData.setDiffQuanMinUnit(diffTotalQuan);

        //原始的数量差异，即：amountInBox和salesAmt差异
        BigDecimal sapTotalSalesQuan = BatchFormUtils.getSumSapSalesQuan(compareDetailList);
        BigDecimal mktTotalSettlementQuan = BatchFormUtils.getSumMktAmtInBoxQuan(compareDetailList);
        BigDecimal originDiffAmt = NumberUtil.round(mktTotalSettlementQuan.subtract(sapTotalSalesQuan), 3);
        compareData.setOriginDiffAmt(originDiffAmt);

        //判断我司数据是否是同一销售单位
        List<CompareDataDetailDTO> sapList = compareDetailList.stream().filter(
                bean -> AcrcConstant.ACCT_DATA_TYPE_SAP.equals(bean.getDataType())).toList();
        boolean sameSapSalesUnit = CollUtil.isNotEmpty(sapList) &&
                sapList.stream().map(CompareDataDetailDTO::getSalesUnit).distinct().count() == 1;
        compareData.setSameSapSalesUnit(sameSapSalesUnit);
    }

    /**
     * @MethodName: judgeRcValid
     * @Description: 判断容差是否合理
     * @Author: yangmingrui
     * @Date: 2024/8/12 22:16
     * @param: batchNo 对账批次号
     * @param: head 对账批次抬头信息
     * @return: boolean
     */
    private boolean judgeRcValid(String batchNo, AcrcFormBatchHead head) throws Exception {
        /*
         * 发起价差流程前按照客户结算规则维护的收票容差判断是否在容差范围内：
         * 1、若在容差范围内，无需发起价差流程
         * 2、若不在容差范围内，发起价差流程生成借贷项后校验对账批次内双方的对账比较金额是否在系统配置容差范围内【-1,1】：
         * 2.1、在范围内自动匹配通过；
         * 2.2、不在范围内匹配不通过，人工处理；
         */
        boolean rcValid = false;
        //是否存在价差借贷项
        boolean existsPriceLoan = 1 == NumberUtil.nullToZero(head.getExistsPriceLoan());
        //收票容差金额类型：折前/折后，含税/未税
        String rcType = existsPriceLoan ? head.getBalanceCompareAmountType() : head.getTicketToleranceType();
        //收票容差维度：按批次，按税率，按采购订单号
        String rcDims = existsPriceLoan ? AcrcRuleConstant.TICKET_TOLERANCE_CONDITION_BATCH : head.getTicketToleranceCondition();
        //收票容差起止范围
        BigDecimal rcL = NumberUtil.nullToZero(head.getTicketToleranceL());
        BigDecimal rcH = NumberUtil.nullToZero(head.getTicketToleranceH());

        //处理容差，如果是存在价差借贷项，则容差需要取系统配置容差
        BigDecimal[] newTolerances = BatchFormUtils.dealTolerance(rcL, rcH, existsPriceLoan);
        rcL = newTolerances[0];
        rcH = newTolerances[1];

        //获取已有容差
        Map<String, BigDecimal> rcMap = SpringUtil.getBean(this.getClass()).getExistTolerance(batchNo, rcType, rcDims);

        if (CollUtil.isNotEmpty(rcMap)) {
            //判断容差是否均在范围内,使用allMatch
            BigDecimal finalRcL = rcL;
            BigDecimal finalRcH = rcH;
            rcValid = rcMap.entrySet().stream().allMatch(entry -> BatchFormUtils.between(entry.getValue(), finalRcL, finalRcH));
        }
        return rcValid;
    }

    /**
     * @MethodName: changeToMtched
     * @Description: 将满足条件的数据转为已匹配
     * @Author: yangmingrui
     * @Date: 2024/8/12 22:11
     * @param: sapList 我司数据
     * @param: mktList 客户数据
     * @param: mtchedMap 匹配数据map
     */
    private void changeToMtched(List<AcrcFormSapData> sapList, List<AcrcFormMarketData> mktList,
                                Map<String, CompareDataDTO> mtchedMap) throws Exception {
        //将我司数据及卖场数据转为map方便后续使用
        Map<Long, AcrcFormSapData> sapMap = sapList.stream()
                .collect(Collectors.toMap(AcrcFormSapData::getId, obj -> obj, (key1, key2) -> key1));
        Map<Long, AcrcFormMarketData> mktMap = mktList.stream()
                .collect(Collectors.toMap(AcrcFormMarketData::getId, obj -> obj, (key1, key2) -> key1));
        //创建已匹配我司及卖场数据变量
        List<AcrcFormSapData> mtchSapList = new ArrayList<>();
        List<AcrcFormMarketData> mtchMktList = new ArrayList<>();
        //针对匹配数据开始对差异金额处理
        for (CompareDataDTO compareData : mtchedMap.values()) {
            BigDecimal diffQuan = NumberUtil.nullToZero(compareData.getDiffQuantity());
            List<CompareDataDetailDTO> detailList = compareData.getList();
            if (CollUtil.isNotEmpty(detailList)) {
                //直接到已匹配
                //如果差异数量不为0，但最小单位数量差异为0，说明是转换成最小单位配的，需要标记为尾差
                String matchRemark = diffQuan.compareTo(BigDecimal.ZERO) != 0 ? "TailDiff" : "";

                for (CompareDataDetailDTO detail : detailList) {
                    String dataType = detail.getDataType();
                    Long id = detail.getId();
                    switch (dataType) {
                        //我司数据处理
                        case AcrcConstant.ACCT_DATA_TYPE_SAP -> {
                            AcrcFormSapData sap = sapMap.get(id);
                            Integer mtchMode = sap.getMtchMode() == null ? MatchConstant.MTCH_MODE_AUTO : sap.getMtchMode();
                            if (ObjectUtil.isNotEmpty(sap)) {
                                sap.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_MATCHED);
                                sap.setMatchNo(BatchFormUtils.generateMatchNo(sap.getGroupNo()));
                                sap.setMtchMode(mtchMode);
                                sap.setMtchReasonRemark(matchRemark);
                                mtchSapList.add(sap);
                            }
                        }
                        //卖场数据处理
                        case AcrcConstant.ACCT_DATA_TYPE_MARKET -> {
                            AcrcFormMarketData mkt = mktMap.get(id);
                            Integer mtchMode = mkt.getMtchMode() == null ? MatchConstant.MTCH_MODE_AUTO : mkt.getMtchMode();
                            if (ObjectUtil.isNotEmpty(mkt)) {
                                mkt.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_MATCHED);
                                mkt.setMatchNo(BatchFormUtils.generateMatchNo(mkt.getGroupNo()));
                                mkt.setMtchMode(mtchMode);
                                mkt.setMtchReasonRemark(matchRemark);
                                mtchMktList.add(mkt);
                            }
                        }
                        default -> {
                        }
                    }
                }
            }
        }
        //保存数据
        if (CollUtil.isNotEmpty(mtchSapList) && CollUtil.isNotEmpty(mtchMktList)) {
//            AcrcBatchForm acrcBatchForm = new AcrcBatchForm();
//            acrcBatchForm.setSapList(mtchSapList);
//            acrcBatchForm.setMktList(mtchMktList);
//            acrcBatchFormService.saveOrUpdateBatchForm(acrcBatchForm);
            acrcFormSapDataService.updateBatchById(mtchSapList);
            acrcFormMarketDataService.updateBatchById(mtchMktList);
        }
    }

    /**
     * @MethodName: handleNoPrcDiffData
     * @Description: 针对包含双方数据的匹配数据进行处理
     * @Author: yangmingrui
     * @Date: 2024/7/26 14:20
     * @param: rangeAllMap 包含双方数据的匹配数据
     * @param: sapList
     * @param: mktList
     */
    private void handleNoPrcDiffData(Map<String, CompareDataDTO> rangeAllMap,
                                     List<AcrcFormSapData> sapList, List<AcrcFormMarketData> mktList) throws Exception {
        //获取没有差异金额的
        Map<String, CompareDataDTO> mtchedMap = rangeAllMap.entrySet()
                .stream()
                .filter(entry -> 1 == NumberUtil.nullToZero(entry.getValue().getTallyState())
                        //差异金额为0
                        && 0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(entry.getValue().getDiffTotalAmt())))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        if (CollUtil.isNotEmpty(mtchedMap)) {
            //将我司数据及卖场数据转为map方便后续使用
            Map<Long, AcrcFormSapData> sapMap = sapList.stream()
                    .collect(Collectors.toMap(AcrcFormSapData::getId, obj -> obj, (key1, key2) -> key1));
            Map<Long, AcrcFormMarketData> mktMap = mktList.stream()
                    .collect(Collectors.toMap(AcrcFormMarketData::getId, obj -> obj, (key1, key2) -> key1));
            //创建已匹配我司及卖场数据变量
            List<AcrcFormSapData> mtchSapList = new ArrayList<>();
            List<AcrcFormMarketData> mtchMktList = new ArrayList<>();
            //针对匹配数据开始对差异金额处理
            for (CompareDataDTO compareData : mtchedMap.values()) {
                BigDecimal diffQuan = NumberUtil.nullToZero(compareData.getDiffQuantity());
                List<CompareDataDetailDTO> detailList = compareData.getList();
                if (CollUtil.isNotEmpty(detailList)) {
                    //直接到已匹配
                    //如果差异数量不为0，但最小单位数量差异为0，说明是转换成最小单位配的，需要标记为尾差
                    String matchRemark = "";
                    if (0 != diffQuan.compareTo(BigDecimal.ZERO)) {
                        matchRemark = "TailDiff";
                    }

                    for (CompareDataDetailDTO detail : detailList) {
                        String dataType = detail.getDataType();
                        Long id = detail.getId();
                        switch (dataType) {
                            //我司数据处理
                            case AcrcConstant.ACCT_DATA_TYPE_SAP -> {
                                AcrcFormSapData sap = sapMap.get(id);
                                Integer mtchMode = sap.getMtchMode();
                                mtchMode = null == mtchMode ? MatchConstant.MTCH_MODE_AUTO : mtchMode;
                                if (ObjectUtil.isNotEmpty(sap)) {
                                    sap.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_MATCHED);
                                    sap.setMatchNo(BatchFormUtils.generateMatchNo(sap.getGroupNo()));
                                    sap.setMtchMode(mtchMode);
                                    sap.setMtchReasonRemark(matchRemark);
                                    mtchSapList.add(sap);
                                }
                            }
                            //卖场数据处理
                            case AcrcConstant.ACCT_DATA_TYPE_MARKET -> {
                                AcrcFormMarketData mkt = mktMap.get(id);
                                Integer mtchMode = mkt.getMtchMode();
                                mtchMode = null == mtchMode ? MatchConstant.MTCH_MODE_AUTO : mtchMode;
                                if (ObjectUtil.isNotEmpty(mkt)) {
                                    mkt.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_MATCHED);
                                    mkt.setMatchNo(BatchFormUtils.generateMatchNo(mkt.getGroupNo()));
                                    mkt.setMtchMode(mtchMode);
                                    mkt.setMtchReasonRemark(matchRemark);
                                    mtchMktList.add(mkt);
                                }
                            }
                            default -> {
                            }
                        }
                    }
                }
            }
            //保存数据
            if (CollUtil.isNotEmpty(mtchSapList) && CollUtil.isNotEmpty(mtchMktList)) {
//                AcrcBatchForm acrcBatchForm = new AcrcBatchForm();
//                acrcBatchForm.setSapList(mtchSapList);
//                acrcBatchForm.setMktList(mtchMktList);
//                acrcBatchFormService.saveOrUpdateBatchForm(acrcBatchForm);
                acrcFormSapDataService.updateBatchById(mtchSapList);
                acrcFormMarketDataService.updateBatchById(mtchMktList);
            }
        }
    }

    @Override
    public boolean triggerSubProcess(String batchNo, boolean fromMaster, List<String> msgList) throws Exception {
        boolean rs = true;
        rs = BatchFormUtils.triggerSubProcess(batchNo, fromMaster, msgList);
        return rs;
    }

    @Override
    public Map<String, BigDecimal> getExistTolerance(String batchNo, String toleranceType, String toleranceDimension) throws Exception {
        /*
         * 根据批次号，容差类型，容差维度获取批次中的容差
         * key：容差维度，如果是对账批次，则是批次号；如果是税率，则是税率，如果是采购订单号，则是采购订单号；
         * value：对应容差维度下的容差
         */
        Map<String, BigDecimal> rcMap = new HashMap<>();
        if (StringUtils.isNotEmpty(toleranceDimension) && StringUtils.isNotEmpty(toleranceType)) {
            List<AcrcFormSapData> sapList = acrcFormSapDataService.queryFormSapDataFromMaster(batchNo, null);
            List<AcrcFormMarketData> mktList = acrcFormMarketDataService.queryFormMarketDataFromMaster(batchNo, null);
            //差异金额,计算公式：∑对方数据金额 -∑我方数据金额
            Map<String, BigDecimal> sapMap = getSapTolerance(toleranceDimension, toleranceType, sapList);
            Map<String, BigDecimal> mktMap = getMktTolerance(toleranceDimension, toleranceType, mktList);

            //两个Map合并，计算已有容差
            rcMap = Stream.concat(sapMap.entrySet().stream(), mktMap.entrySet().stream())
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, BigDecimal::add));
        }

        return rcMap;
    }

    /**
     * @MethodName: getSapTolerance
     * @Description: 计算已有容差获取我司数据金额
     * @Author: yangmingrui
     * @Date: 2024/3/14 21:15
     * @param: toleranceDimension
     * @param: toleranceType
     * @param: list
     * @return: java.util.Map<java.lang.String, java.math.BigDecimal>
     */
    private Map<String, BigDecimal> getSapTolerance(
            String toleranceDimension, String toleranceType, List<AcrcFormSapData> list) {
        Map<String, BigDecimal> map = new HashMap<>();

        // 定义一个映射来根据toleranceDimension获取key生成函数
        Map<String, Function<AcrcFormSapData, String>> keyGenerators = Map.of(
                AcrcRuleConstant.TICKET_TOLERANCE_CONDITION_BATCH, AcrcFormSapData::getBatchNo,
                AcrcRuleConstant.TICKET_TOLERANCE_CONDITION_TAX, sap -> NumberUtil.toStr(NumberUtil.nullToZero(sap.getTax())),
                AcrcRuleConstant.TICKET_TOLERANCE_CONDITION_PO, sap -> StringUtils.isNotEmpty(sap.getNewPoNo()) ? sap.getNewPoNo() : sap.getPoNo()
        );

        // 定义一个映射来根据toleranceType获取sapAmt生成函数
        Map<String, Function<AcrcFormSapData, BigDecimal>> amtGenerators = Map.of(
                AcrcRuleConstant.TICKET_TOLERANCE_TYPE_PBDET, sap -> NumberUtil.nullToZero(sap.getPriceBefDiscExtax()).negate(),
                AcrcRuleConstant.TICKET_TOLERANCE_TYPE_PBD, sap -> NumberUtil.nullToZero(sap.getPriceBefDisc()).negate(),
                AcrcRuleConstant.TICKET_TOLERANCE_TYPE_PADET, sap -> NumberUtil.nullToZero(sap.getPriceAftDiscExtax()).negate(),
                AcrcRuleConstant.TICKET_TOLERANCE_TYPE_PAD, sap -> NumberUtil.nullToZero(sap.getPriceAftDisc()).negate()
        );

        // 根据toleranceDimension和toleranceType获取对应的key和sapAmt生成函数
        Function<AcrcFormSapData, String> keyGenerator = keyGenerators.getOrDefault(toleranceDimension, k -> "");
        Function<AcrcFormSapData, BigDecimal> amtGenerator = amtGenerators.getOrDefault(toleranceType, s -> BigDecimal.ZERO);

        // 使用map来收集key和sapAmt，并合并到sapAmtMap中
        Map<String, BigDecimal> collectedAmtMap = list.stream()
                .collect(Collectors.toMap(
                        keyGenerator, // key映射函数
                        amtGenerator, // value映射函数
                        BigDecimal::add // 合并函数
                ));

        // 将新收集到的map合并到sapAmtMap中
        collectedAmtMap.forEach((key, amt) -> map.merge(key, amt, BigDecimal::add));

        return map;
    }

    /**
     * @MethodName: getMktTolerance
     * @Description: 计算已有容差获取卖场数据金额
     * @Author: yangmingrui
     * @Date: 2024/3/14 21:16
     * @param: toleranceDimension
     * @param: toleranceType
     * @param: list
     * @return: java.util.Map<java.lang.String, java.math.BigDecimal>
     */
    private Map<String, BigDecimal> getMktTolerance(
            String toleranceDimension, String toleranceType, List<AcrcFormMarketData> list) {
        Map<String, BigDecimal> map = new HashMap<>();
        // 定义一个映射来根据toleranceDimension获取key生成函数
        Map<String, Function<AcrcFormMarketData, String>> keyGenerators = Map.of(
                AcrcRuleConstant.TICKET_TOLERANCE_CONDITION_BATCH, AcrcFormMarketData::getBatchNo,
                AcrcRuleConstant.TICKET_TOLERANCE_CONDITION_TAX, AcrcFormMarketData::getTax,
                AcrcRuleConstant.TICKET_TOLERANCE_CONDITION_PO, AcrcFormMarketData::getPoNo
        );

        // 定义一个映射来根据toleranceType获取sapAmt生成函数
        Map<String, Function<AcrcFormMarketData, BigDecimal>> amtGenerators = Map.of(
                AcrcRuleConstant.TICKET_TOLERANCE_TYPE_PBDET, sap -> NumberUtil.nullToZero(sap.getPriceBefDiscExtax()),
                AcrcRuleConstant.TICKET_TOLERANCE_TYPE_PBD, sap -> NumberUtil.nullToZero(sap.getPriceBefDisc()),
                AcrcRuleConstant.TICKET_TOLERANCE_TYPE_PADET, sap -> NumberUtil.nullToZero(sap.getPriceAftDiscExtax()),
                AcrcRuleConstant.TICKET_TOLERANCE_TYPE_PAD, sap -> NumberUtil.nullToZero(sap.getPriceAftDisc())
        );

        // 根据toleranceDimension和toleranceType获取对应的key和sapAmt生成函数
        Function<AcrcFormMarketData, String> keyGenerator = keyGenerators.getOrDefault(toleranceDimension, k -> "");
        Function<AcrcFormMarketData, BigDecimal> amtGenerator = amtGenerators.getOrDefault(toleranceType, s -> BigDecimal.ZERO);

        // 使用map来收集key和sapAmt，并合并到sapAmtMap中
        Map<String, BigDecimal> collectedAmtMap = list.stream()
                .collect(Collectors.toMap(
                        keyGenerator, // key映射函数
                        amtGenerator, // value映射函数
                        BigDecimal::add // 合并函数
                ));

        // 将新收集到的map合并到sapAmtMap中
        collectedAmtMap.forEach((key, amt) -> map.merge(key, amt, BigDecimal::add));

        return map;
    }

    @Override
    public boolean getDataToAcrc(String salesOrg, String cust, String bu) {
        /*
         * 如果入参三个字段不为空，则根据入参抓取数据生成对账批次；
         * 如果入参三个字段为空，则自动生成对账批次
         */
        boolean rs = true;
        List<AcrcRuleForm> list = new ArrayList<>();
        if (StringUtils.isNotEmpty(salesOrg) && StringUtils.isNotEmpty(cust) && StringUtils.isNotEmpty(bu)) {
            //针对指定的入参条件，生成对账批次
            AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(salesOrg, bu, cust);
            if (ObjectUtil.isNotEmpty(ruleForm)) {
                list.add(ruleForm);
            }
        } else if (StringUtils.isEmpty(salesOrg) && StringUtils.isEmpty(cust) && StringUtils.isEmpty(bu)) {
            //根据当前小时数，从对账规则获取账单时间是当前时间点的销售组织+客户+事业部
            list = acrcFormRuleService.queryAcrcRuleBySearcheType(AcrcRuleConstant.ACRC_RULE_BILL_TIME);
        }

        //生成对账批次
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(bean -> {
                //RobbitMQ处理，生成对账批次
                RabbitmqMessageEntity<AcrcRuleForm> messageEntity = new RabbitmqMessageEntity<>();
                messageEntity.setMessageId(IdUtil.fastUUID());
                messageEntity.setTimestamp(DateUtil.now());
                messageEntity.setData(bean);
                messageEntity.setRoutingKey(RabbitmqAcrcBatchConfig.ROUTING_KEY_GEN_BATCH);
                acrcBatchProducer.sendMessage(messageEntity);
                //记录日志
                String jsonStr = JSONUtil.toJsonStr(bean);
                BatchFormUtils.saveAcctLog(
                        bean.getSalesOrg(),
                        bean.getCustomer(),
                        bean.getBu(),
                        AcrcConstant.LOG_OP_TYPE_AUTO_ACCT_JOB,
                        jsonStr, AcrcConstant.MSG_TYPE_INFO);
            });
        } else {
            log.info("未查询到符合生成对账批次的规则");
        }
        return rs;
    }

    @Override
    public boolean directInvoice() {
        List<AcrcRuleForm> list = acrcFormRuleService.queryAcrcRuleByGrpDesc(AcrcRuleConstant.TONGWEI);
        //生成对账批次
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(bean -> {
                //RobbitMQ处理，生成对账批次
                RabbitmqMessageEntity<AcrcRuleForm> messageEntity = new RabbitmqMessageEntity<>();
                messageEntity.setMessageId(IdUtil.fastUUID());
                messageEntity.setTimestamp(DateUtil.now());
                messageEntity.setData(bean);
                messageEntity.setRoutingKey(RabbitmqAcrcBatchConfig.ROUTING_KEY_GEN_BATCH_DIRECT);
                acrcBatchProducer.sendMessage(messageEntity);
                //记录日志
                String jsonStr = JSONUtil.toJsonStr(bean);
                BatchFormUtils.saveAcctLog(
                        bean.getSalesOrg(),
                        bean.getCustomer(),
                        bean.getBu(),
                        AcrcConstant.LOG_OP_TYPE_AUTO_ACCT_JOB,
                        jsonStr, AcrcConstant.MSG_TYPE_INFO);
            });
        } else {
            log.info("未查询到符合生成对账批次的规则");
        }
        return true;
    }

    @Override
    public List<AcrcFormMarketData> compareAcrcCustData(AcrcRuleForm acrcRuleForm, List<AcrcFormMarketData> list) throws Exception {
        List<AcrcFormMarketData> rsList = new ArrayList<>();
        String salesOrg = acrcRuleForm.getSalesOrg();
        String cust = acrcRuleForm.getCustomer();
        String bu = acrcRuleForm.getBu();
        int isSubmit = 0;
        BaseBatchVO filter = new BaseBatchVO();
        filter.setSalesOrg(salesOrg);
        filter.setCust(cust);
        filter.setBu(bu);
        filter.setIsSubmit(isSubmit);
        List<AcrcFormBatchHead> headList = acrcFormBatchHeadService.queryAcrcBatchHead(filter);
        if (CollUtil.isNotEmpty(headList)) {
            //查询对账中的客户数据等待对比
            List<String> batchNoList = headList.stream().map(AcrcFormBatchHead::getBatchNo).toList();
            List<AcrcFormMarketData> custDataList = acrcFormMarketDataService.queryCustData(batchNoList);
            //如果存在对账中的数据则进行对比
            if (CollUtil.isNotEmpty(custDataList)) {
                //行项目子流程信息，用于更新行项目子流程信息
                Map<Long, List<AcrcFormItemProcess>> itemProcMap = new HashMap<>();
                List<AcrcFormItemProcess> itemProcList = acrcFormItemProcessService.getItemProcByList(batchNoList);
                if (CollUtil.isNotEmpty(itemProcList)) {
                    List<AcrcFormItemProcess> tmpList = itemProcList.stream().filter(
                            bean -> AcrcConstant.ACCT_DATA_TYPE_MARKET.equals(bean.getDataCatg())).toList();
                    if (CollUtil.isNotEmpty(tmpList)) {
                        itemProcMap = tmpList.stream().collect(Collectors.groupingBy(AcrcFormItemProcess::getItemId));
                    }
                }
                //真正开始比对
                rsList = custDataCompareDetail(acrcRuleForm, list, custDataList, batchNoList, itemProcMap);
            } else {
                //不存在对账中的数据，则将传入的数据，全部生成新的对账批次
                rsList = list;
            }
        }
        return rsList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelMatch(List<String> matchNoList) {
        boolean rs = true;
        //已匹配我司数据
        List<AcrcFormSapData> sapList = acrcFormSapDataService.querySapDataByMtchNo(matchNoList);
        if (CollUtil.isNotEmpty(sapList)) {
            sapList.forEach(sap -> {
                sap.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                sap.setMatchNo(null);
                sap.setVirtualNo(null);
                sap.setMtchKey(null);
                sap.setMtchMode(null);
                sap.setMtchReason(null);
                sap.setMtchReasonTxt(null);
                sap.setMtchReasonRemark(null);
            });
            acrcFormSapDataService.coverSapData(sapList);
        }

        //已匹配客户数据
        List<AcrcFormMarketData> custList = acrcFormMarketDataService.queryDataByMtchNo(matchNoList);
        if (CollUtil.isNotEmpty(custList)) {
            custList.forEach(mkt -> {
                mkt.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                mkt.setMatchNo(null);
                mkt.setVirtualNo(null);
                mkt.setMtchKey(null);
                mkt.setMtchReason(null);
                mkt.setMtchReasonTxt(null);
                mkt.setMtchReasonRemark(null);
            });
            acrcFormMarketDataService.coverMarketData(custList);
        }

        return rs;
    }

    @Override
    public void fetchInventoryData(String batchNo, AcrcFormBatchHead head, List<AcrcFormSapData> basisSapList) {
        //抓取当前批次生成的盘盈亏信息:
        if (null == head) {
            head = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
        }
        //获取当前批次的盘盈亏信息,只有系统触发的，才直接加入对应批次
        List<DiffFormInventoryItem> inventoryDelvoList = BatchFormUtils.getInventoryDelvo(batchNo);
        //处理盘盈亏数据
        if (null != head && CollUtil.isNotEmpty(inventoryDelvoList) && CollUtil.isNotEmpty(basisSapList)) {
            List<AcrcFormSapData> mtchedSapList = new ArrayList<>();
            for (DiffFormInventoryItem item : inventoryDelvoList) {
                String bolNo = item.getSapDelvNo();
                String virtualNo = item.getVirtualNo();
                AcrcFormSapData sapData = basisSapList.stream().filter(
                        obj -> StringUtils.equals(bolNo, obj.getBolNo())).findFirst().orElse(null);
                //抬头文本包含批次号的说明是当前批次生成的借贷项及盘盈亏信息，需要自动加入对账批次
                if (ObjectUtil.isNotEmpty(sapData)) {
                    sapData.setBatchNo(batchNo);
                    sapData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                    sapData.setVirtualNo(virtualNo);
                    sapData.setMtchKey(virtualNo);
                    sapData.setGroupNo(NumberUtil.parseInt(virtualNo));
                    mtchedSapList.add(sapData);
                }
            }
            //保存数据
            if (CollUtil.isNotEmpty(mtchedSapList)) {
                List<AcrcFormSapData> splitList = mtchedSapList.stream().filter(
                        obj -> null == obj.getId() && 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                acrcFormSapDataService.coverSapData(mtchedSapList);
                //同步处理对账记录
                BatchFormUtils batchFormUtils = new BatchFormUtils();
                batchFormUtils.disposeAcctAndSplitRecord(true, head, mtchedSapList, splitList);
            }
        }
    }

    @Override
    public boolean refreshSapData(String batchNo) {
        /*
         * 刷新SAP数据：刷新系统发票及zdf提单信息
         * 1、系统发票字段为空的，需要刷新；
         * 2、刷新提单是否做了ZDF调整，如有则需要加入批次
         */
        boolean rs = true;
        try {
            if (StringUtils.isNotEmpty(batchNo)) {
                refreshInvoiceZdf(batchNo, true);
            } else {
                // 获取一个月之前的日期
                Date oneMonthAgo = DateUtil.offset(DateUtil.date(), DateField.MONTH, -1);
                BaseBatchVO filter = new BaseBatchVO();
                filter.setBatchDate(oneMonthAgo);
                filter.setIsSubmit(0);
                List<AcrcFormBatchHead> headList = acrcFormBatchHeadService.queryAcrcBatchHead(filter);
                if (CollUtil.isNotEmpty(headList)) {
                    for (AcrcFormBatchHead head : headList) {
                        refreshInvoiceZdf(head.getBatchNo(), true);
                    }
                }
            }
        } catch (Exception e) {
            rs = false;
            log.error("刷新SAP数据异常", e);
        }
        return rs;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void refreshInvoiceZdf(String batchNo, boolean fromJob) throws Exception {
        /*
         * 针对指定的批次刷新发票及ZDF信息：
         * 1、对于指定批次中没有系统发票相关信息的，需要根据提单查询并更新系统发票信息；
         * 2、对于批次中的提单做了ZDF需要将调整的提单抓入对账批次，调整提单的相关字段需要显示成原提单一致；
         */
        try {
            if (StringUtils.isNotEmpty(batchNo)) {
                AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
                //只处理未提交的对账批次
                if (ObjectUtil.isNotEmpty(head) && 0 == NumberUtil.nullToZero(head.getIsSubmit())) {
                    //优先处理没有系统发票信息的，刷新系统发票信息
                    List<AcrcFormSapData> batchSapList = acrcFormSapDataService.queryFormSapData(
                            batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                    if (CollUtil.isNotEmpty(batchSapList)) {
                        //需要排除拆分的
                        List<AcrcFormSapData> sapList = batchSapList.stream().filter(obj ->
                                0 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                        if (CollUtil.isNotEmpty(sapList)) {
                            //优先处理没有系统发票信息的，刷新系统发票信息
                            refreshInvoiceInfo(sapList);
//                            //刷新zdf信息，判断是否有重新理货的提单，由于上一步有保存，需要重新查询
//                            sapList = acrcFormSapDataService.queryFormSapDataFromMaster(
//                                    batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
//                            136609，调整单和原提单拆分两行显示，不需要再刷新调整单信息
//                            if (CollUtil.isNotEmpty(sapList)) {
//                                refreshZdfInfo(head, sapList);
//                            }
                            //重新匹配数据
                            if (fromJob) {
                                //改用Mq处理
                                BatchMatchParamVO params = new BatchMatchParamVO();
                                params.setBatchNo(batchNo);
                                params.setFromMaster(true);
                                params.setMsgList(new ArrayList<>());
                                params.setFetchSapData(false);
                                RabbitmqMessageEntity<BatchMatchParamVO> messageEntity = new RabbitmqMessageEntity<>();
                                messageEntity.setMessageId(IdUtil.fastUUID());
                                messageEntity.setTimestamp(DateUtil.now());
                                messageEntity.setData(params);
                                messageEntity.setRoutingKey(RabbitmqAcrcBatchConfig.ROUTING_KEY_BATCH_MATCH);
                                acrcBatchProducer.sendMessage(messageEntity);
                            } else {
                                List<String> msgList = new ArrayList<>();
                                IAcrcBatchBizLogicService bizLogicService = (IAcrcBatchBizLogicService) AopContext.currentProxy();
                                bizLogicService.matchDataByBatchNo(batchNo, msgList, false, null, null, false);
                            }
                        }
                    }
                }
                //记录日志
                BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_REFRESH_SAP,
                        "刷新我司数据开票及ZDF信息",
                        AcrcConstant.MSG_TYPE_INFO);
            }
        } catch (Exception e) {
            log.error("刷新系统发票及ZDF信息异常", e);
            throw e;
        }
    }

    @Override
    public void autoMatch(Date startDate) {
        if (ObjectUtil.isNull(startDate)) {
            //如果入参为空，则默认更新最新一个月的数据
            startDate = DateUtil.offset(DateUtil.date(), DateField.MONTH, -1);
        }
        BaseBatchVO filter = new BaseBatchVO();
        filter.setIsSubmit(0);
        filter.setBatchDate(startDate);
        //获取未提交金税开票的对账批次信息
        List<AcrcFormBatchHead> batchHeadList = acrcFormBatchHeadService.queryAcrcBatchHead(filter);
        if (CollUtil.isNotEmpty(batchHeadList)) {
            for (AcrcFormBatchHead batchHead : batchHeadList) {
                //RobbitMQ处理，自动匹配
                RabbitmqMessageEntity<AcrcFormBatchHead> messageEntity = new RabbitmqMessageEntity<>();
                messageEntity.setMessageId(IdUtil.fastUUID());
                messageEntity.setTimestamp(DateUtil.now());
                messageEntity.setData(batchHead);
                messageEntity.setRoutingKey(RabbitmqAcrcBatchConfig.ROUTING_KEY_AUTO_MATCH);
                acrcBatchProducer.sendMessage(messageEntity);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleSapDataWriteOff(String batchNo, Map<Integer, String> groupNoMap) {
        long begin = System.currentTimeMillis();
        boolean dataChanged = false;
        /*
         * 我司数据反向流程整体处理逻辑：
         * 1、与系统发票idoc比较，判断此系统发票是否已被冲销，若冲销删对账平台系统发票数据、删idoc里的两行系统发票数据
         * 2、与提单idoc比较，判断此提单PGI状态:
         * 若是C，则更新对账平台提单数据（考虑金额）;
         * 若是A，则删除对账平台提单数据;
         * 若未找到提单，则删除对账平台提单数据;
         * 注意：需要先处理提单，有可能提单对应的系统发票被冲销，重新开票，所以需要先获取提单的最新信息，然后判断最新的系统发票信息；
         */
        List<AcrcFormSapData> batchSapList = acrcFormSapDataService.queryFormSapDataFromMaster(batchNo, null);
        log.error("我司数据反向流程整体处理逻辑-查询我司数据，批次号：{}，耗时：{}", batchNo, System.currentTimeMillis() - begin);
        if (CollUtil.isNotEmpty(batchSapList)) {
            //需要排除拆分的
            List<AcrcFormSapData> sapList = batchSapList.stream().filter(obj -> 0 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
            if (CollUtil.isNotEmpty(sapList)) {
                //获取提单信息
                Map<String, MdmSapDelvoHead> delvoMap = getDelvoMap(sapList);

                //处理我司数据
                List<AcrcFormSapData> deleList = new ArrayList<>();
                List<AcrcFormSapData> updateList = new ArrayList<>();
                for (AcrcFormSapData sapData : sapList) {
                    String dataTypeFlag = sapData.getDataTypeFlag();
                    String bolNo = sapData.getBolNo();
                    String zdfBolNo = sapData.getZdfBolNo();
                    //参照的退货单，提单信息是参照的，不能作为依据，需要用实际提单zdfBolNo为准，进行判断
                    if ((AcrcConstant.DATA_TYPE_FLAG_TH.equals(dataTypeFlag)
                            || AcrcConstant.DATA_TYPE_FLAG_TZ.equals(dataTypeFlag)
                            || AcrcConstant.DATA_TYPE_FLAG_OD.equals(dataTypeFlag)) && StringUtils.isNotEmpty(zdfBolNo)) {
                        bolNo = zdfBolNo;
                    }
                    //1、判断需要删除的情况
                    if (!delvoMap.containsKey(bolNo)
                            //删除标记
                            || (delvoMap.containsKey(bolNo) && 1 == NumberUtil.nullToZero(delvoMap.get(bolNo).getDelflg()))
                            //最新的PGI状态是A的
                            || (delvoMap.containsKey(bolNo)
                            && StringUtils.equals(AcrcConstant.DELVO_PGI_STATE_UNCOMPLETED, delvoMap.get(bolNo).getWbstk()))) {
                        deleList.add(sapData);
                    } else {
                        //2、判断提单需要更新的情况
                        if (delvoMap.containsKey(bolNo)
                                && StringUtils.equals(AcrcConstant.DELVO_PGI_STATE_COMPLETED, delvoMap.get(bolNo).getWbstk())) {
                            updateList.add(sapData);
                        }
                    }
                }

                //数据库操作
                AcrcFormBatchHead batchHead = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
                //更新操作
                List<AcrcFormSapData> changeList = new ArrayList<>();
                if (CollUtil.isNotEmpty(updateList)) {
                    List<AcrcFormSapData> basisList = acrcFormSapDataService.querySapBasisDataByBatch(batchHead, updateList);
                    if (CollUtil.isNotEmpty(basisList)) {
                        //处理zdf信息，将提单及对应的调整单合并一行显示
                        basisList = BatchFormUtils.disposeZdf(batchHead.getCpyToSo(), basisList);
//                        Map<String, AcrcFormSapData> map = basisList.stream().collect(Collectors.toMap(
//                                item -> item.getBolNo() + AcrcConstant.STR_CONNECTOR + item.getBolItemNo(),
//                                item -> item,
//                                (existing, replacement) -> existing));
                        Map<String, AcrcFormSapData> map = new HashMap<>();
                        for (AcrcFormSapData bean : basisList) {
                            String refBolNo = bean.getZdfBolNo();
                            String refBolItemNo = bean.getZdfBolItemNo();
                            if (StringUtil.isNotEmpty(refBolNo) && StringUtil.isNotEmpty(refBolItemNo)) {
                                String refKey = refBolNo + AcrcConstant.STR_CONNECTOR + refBolItemNo;
                                map.put(refKey, bean);
                            } else {
                                String bolNo = bean.getBolNo();
                                String bolItemNo = bean.getBolItemNo();
                                String key = bolNo + AcrcConstant.STR_CONNECTOR + bolItemNo;
                                map.put(key, bean);
                            }
                        }

                        //对比数据，判断update中的数据是否真的发生变化，PGI状态是C的，可能一直没发生过变化，需要比较具体字段，数量，系统发票等
                        for (AcrcFormSapData sapData : updateList) {
                            String bolNo = sapData.getBolNo();
                            String bolItemNo = sapData.getBolItemNo();
                            String key = bolNo + AcrcConstant.STR_CONNECTOR + bolItemNo;
                            String sysInvoice = sapData.getSysInvoice();
                            String invoiceItem = sapData.getInvoiceItem();
                            String dataTypeFlag = sapData.getDataTypeFlag();
                            String refBolNo = sapData.getZdfBolNo();
                            String refBolItemNo = sapData.getZdfBolItemNo();
                            String refKey = refBolNo + AcrcConstant.STR_CONNECTOR + refBolItemNo;
                            //如果是退货的，提单号是参照的，需要以真实的提单信息为准查询
                            if ((AcrcConstant.DATA_TYPE_FLAG_TH.equals(dataTypeFlag)
                                    || AcrcConstant.DATA_TYPE_FLAG_TZ.equals(dataTypeFlag)
                                    || AcrcConstant.DATA_TYPE_FLAG_OD.equals(dataTypeFlag)) && StringUtils.isNotEmpty(refBolNo)) {
                                key = refKey;
                            }
                            String ivKey = sysInvoice + AcrcConstant.STR_CONNECTOR + invoiceItem;
                            BigDecimal salesAmt = NumberUtil.nullToZero(sapData.getSalesAmt());
                            if (map.containsKey(key)) {
                                //获取最新的我司数据信息
                                AcrcFormSapData source = map.get(key);
                                BigDecimal basisSaleAmt = NumberUtil.nullToZero(source.getSalesAmt());
                                String basisDataTypeFlag = source.getDataTypeFlag();
                                //获取系统发票信息
                                String basisSysInvoice = source.getSysInvoice();
                                String basisInvoiceItem = source.getInvoiceItem();
                                String basisIvKey = basisSysInvoice + AcrcConstant.STR_CONNECTOR + basisInvoiceItem;

                                //先判断对账数据排除有系统发票号且金额=0的数据（即系统发票号有值且KZWI1=0）
                                if (BatchFormUtils.sapZeroAmount(source)) {
                                    deleList.add(sapData);
                                } else {
                                    //原有逻辑
                                    if ((!AcrcConstant.DATA_TYPE_FLAG_TH.equals(dataTypeFlag)
                                            && !AcrcConstant.DATA_TYPE_FLAG_TH.equals(basisDataTypeFlag))
                                            || StringUtils.equals(dataTypeFlag, basisDataTypeFlag)) {
                                        if (StringUtil.isNotEmpty(sysInvoice) && StringUtil.isNotEmpty(invoiceItem)
                                                && StringUtil.isEmpty(basisSysInvoice) && StringUtil.isEmpty(basisInvoiceItem)) {
                                            //如果原系统发票信息有值，最新的系统发票信息为空，则说明原系统发票被冲销
                                            deleList.add(sapData);
                                        } else if (0 != salesAmt.compareTo(basisSaleAmt) || !ivKey.equals(basisIvKey)) {
                                            //数量发生变化，或者系统发票发生变化，则需要更新,id,mtchKey,groupId不需要更新
                                            BatchFormUtils.copySapExcludeKeyAttr(source, sapData);
                                            changeList.add(sapData);
                                        }
                                    }
                                }
                            }
                        }
                        //更新数据
                        if (CollUtil.isNotEmpty(changeList)) {
                            dataChanged = true;
                            int rows = acrcFormSapDataService.coverSapData(changeList);
                            //记录日志
                            String msg = "更新我司数据" + changeList.size() + "条," + (rows > 0 ? "成功" : "失败");
                            String msgType = rows > 0 ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
                            BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_WRITE_OFF_SAP, msg, msgType);
                        }
                    }
                }

                //删除操作
                if (CollUtil.isNotEmpty(deleList)) {
                    BatchFormUtils batchFormUtils = new BatchFormUtils();
                    dataChanged = true;
                    List<AcrcFormSapData> splitList = deleList.stream().filter(
                            obj -> 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                    boolean rs = acrcFormSapDataService.removeBatchByIds(deleList);
                    //处理拆分记录及对账记录
                    batchFormUtils.disposeAcctAndSplitRecord(false, batchHead, deleList, splitList);
                    //记录日志
                    String msg = "删除我司数据" + deleList.size() + "条," + (rs ? "成功" : "失败");
                    String msgType = rs ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
                    BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_WRITE_OFF_SAP, msg, msgType);
                }

                //涉及到删除或者更新的相同分组号的，都需要重置为未匹配，等待后续重新匹配
                // 合并两个列表
                List<AcrcFormSapData> combinedList = new ArrayList<>(deleList);
                combinedList.addAll(changeList);

                // 使用流来提取groupNo并创建一个去重且排除空值的Map
                Map<Integer, String> sapGnMap = combinedList.stream().map(AcrcFormSapData::getGroupNo).filter(Objects::nonNull).distinct()
                        .collect(Collectors.toMap(Function.identity(), s -> "", (oldValue, newValue) -> oldValue, HashMap::new));
                sapGnMap.forEach(groupNoMap::putIfAbsent);
            }
        }
        log.error("我司数据反向流程整体处理逻辑-end，批次号：{}，耗时：{}", batchNo, System.currentTimeMillis() - begin);
        return dataChanged;
    }

    /**
     * @MethodName: getDelvoMap
     * @Description: 获取我司数据对应的提单信息
     * @Author: yangmingrui
     * @Date: 2024/8/6 21:26
     * @param: sapList 我司数据
     * @return: java.util.Map<java.lang.String, com.ruoyi.system.api.domain.MdmSapDelvoHead>
     */
    private Map<String, MdmSapDelvoHead> getDelvoMap(List<AcrcFormSapData> sapList) {
        log.error("获取我司数据对应的提单信息-start，线程名：{}", Thread.currentThread().getName());
        long begin = System.currentTimeMillis();
        Map<String, MdmSapDelvoHead> delvoMap = new HashMap<>();
        List<String> bolList = new ArrayList<>(sapList.stream().map(AcrcFormSapData::getBolNo).distinct().toList());
        List<String> zdfBolNoList = sapList.stream().map(AcrcFormSapData::getZdfBolNo).filter(StringUtils::isNotEmpty).distinct().toList();
        if (CollUtil.isNotEmpty(zdfBolNoList)) {
            bolList.addAll(zdfBolNoList);
        }
        if (CollUtil.isNotEmpty(bolList)) {
            R<List<MdmSapDelvoHead>> result = remoteMdmSapDelvoService.getSapDelvoTallyStatus(bolList, SecurityConstants.INNER);
            if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
                delvoMap = result.getData().stream().collect(Collectors.toMap(
                        MdmSapDelvoHead::getVbeln, obj -> obj, (existing, replacement) -> existing));
            } else {
                throw new ServiceException("远程服务获取我司数据对应的提单信息失败！");
            }

        }
        log.error("获取我司数据对应的提单信息-end，耗时：{}", System.currentTimeMillis() - begin);
        return delvoMap;
    }

    /**
     * @MethodName: getWriteOffInvoiceMap
     * @Description: 获取冲销的系统发票信息
     * @Author: yangmingrui
     * @Date: 2024/8/6 21:34
     * @param: sapList
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    private Map<String, String> getWriteOffInvoiceMap(List<AcrcFormSapData> sapList) {
        log.error("获取冲销的系统发票信息-start，线程名：{}", Thread.currentThread().getName());
        long begin = System.currentTimeMillis();
        Map<String, String> writeOffIvMap = new HashMap<>();
        List<String> invoiceList = sapList.stream().map(AcrcFormSapData::getSysInvoice).distinct().toList();
        if (CollUtil.isNotEmpty(invoiceList)) {
            R<List<MdmSapInvoiceHead>> result = remoteMdmSapInvoiceService.getWriteOffIvHead(invoiceList, SecurityConstants.INNER);
            if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
                for (MdmSapInvoiceHead ivHead : result.getData()) {
                    //冲销的红字发票
                    String invoice = ivHead.getVbeln();
                    //被冲销的原发票
                    String sfakn = ivHead.getSfakn();
                    //都需要删除，全部都在writeOffIvMap中
                    if (StringUtils.isNotEmpty(invoice)) {
                        writeOffIvMap.put(invoice, invoice);
                    }
                    if (StringUtils.isNotEmpty(sfakn)) {
                        writeOffIvMap.put(sfakn, sfakn);
                    }
                }
            }
        }
        log.error("获取冲销的系统发票信息-end，耗时：{}", System.currentTimeMillis() - begin);
        return writeOffIvMap;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleCustDataWriteOff(String batchNo, Map<Integer, String> groupNoMap) throws Exception {
        long begin = System.currentTimeMillis();
        boolean dataChanged = false;
        try {
            /*
             * 客户数据反向流程整体处理逻辑：
             * 1、客户数据发生修改或删除时，更新对账平台数据时间点：
             *   后台运行JOB、前台点击刷新匹配、量差流程结束调匹配逻辑时、前置价差系统发票收齐调匹配逻辑时、非前置价差流程审批完成时
             * 2、更新客户数据并重新匹配后，若group中已经没有客户数据，则删除此分组
             * 3、无法匹配流程中的数据需同步更新，其余流程无需更新
             * */
            List<AcrcFormMarketData> mktList = acrcFormMarketDataService.queryFormMarketDataFromMaster(batchNo, null);
            int mktSize = 0;
            if (CollUtil.isNotEmpty(mktList)) {
                AcrcFormBatchHead batchHead = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
                mktSize = mktList.size();
                List<AcrcFormMarketData> deleList = new ArrayList<>();
                List<AcrcFormMarketData> updateList = new ArrayList<>();

                //收退结算单处理
                CompletableFuture<Void> stFuture = CompletableFuture.runAsync(
                        () -> writeOffSettlement(mktList, deleList, updateList), acrcTaskExecutor);
                //折让费用处理
                CompletableFuture<Void> zrFuture = CompletableFuture.runAsync(
                        () -> writeOffDiscountFee(batchNo, mktList, deleList, updateList), acrcTaskExecutor);

                // 等待两个异步任务都完成
                CompletableFuture.allOf(stFuture, zrFuture).join();

//                // 针对合并的票折数据，删除原数据，直接查询最新的明细数据，并合并，替换原数据，对账标记不需要处理
//                // 获取合并的票折数据
//                List<AcrcFormMarketData> changedList = Stream.concat(
//                                CollUtil.isEmpty(deleList) ? Stream.empty() : deleList.stream(),
//                                CollUtil.isEmpty(updateList) ? Stream.empty() : updateList.stream()
//                        )
//                        .filter(item ->
//                                NumberUtil.nullToZero(item.getIsMerge()) == 1 &&
//                                        AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(item.getSlDataType()))
//                        .toList();
//                //获取合并的票折数据，对应的最新的合并数据
//                List<AcrcFormMarketData> LatestBillMergeData = getLatestBillMergeData(batchHead, changedList);

                //判断是否全部标记删除
                boolean isAllDele = mktSize == deleList.size();
                log.info("对账批次{}整单标记删除，isAllDele-{}", batchNo, isAllDele);
                if (isAllDele) {
                    log.info("整单删除处理：{}", batchNo);
                    //整单都存在删除标记，则自动结束进行中的所有流程（包含量差、价差、票折、实销实补）并删除对账批次及表头
                    acrcBatchFormService.markDeleBatch(batchNo, UserConstants.SYS_USER, AcrcConstant.DELE_RESON_TXT_SYS);
                    //作废所有流程
                    IAcrcBatchBizLogicService bizLogicService = (IAcrcBatchBizLogicService) AopContext.currentProxy();
                    bizLogicService.invalidInProcessProc(batchNo);
                } else {
                    //数据库操作
                    //标记删除，标记删除是将数据存入标记删除的表，原对账批次中的数据删除
                    //合并的票折数据需要单独处理，排除合并的票折数据
                    List<AcrcFormMarketData> filterDeleList = CollUtil.isNotEmpty(deleList) ?
                            deleList.stream().filter(item -> !(NumberUtil.nullToZero(item.getIsMerge()) == 1 &&
                                    AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(item.getSlDataType()))).toList()
                            : deleList;
                    if (CollUtil.isNotEmpty(filterDeleList)) {
                        dataChanged = true;
                        //标记删除数据单独存表
                        List<AcrcFormMarketDataDele> markDeleList = BatchFormUtils.changeToMarkDele(
                                filterDeleList, AcrcConstant.DELE_RESON_TXT_SYS, UserConstants.SYS_USER);
                        acrcFormMarketDataDeleService.coverMarketDataDele(markDeleList);
                        boolean rs = true;

                        //对账批次的数据删除
                        rs = acrcFormMarketDataService.removeBatchByIds(filterDeleList);
                        //删除可能出现的单边数据(同一分组号下只有我司数据)
                        List<AcrcFormSapData> singleSapData = acrcFormSapDataService.querySingleSapData(batchNo);
//                        log.error("handleCustDataWriteOff singleSapData  对账批次号{}，单边我司数据{}", batchNo, JSONUtil.toJsonStr(singleSapData));
                        if (CollUtil.isNotEmpty(singleSapData)) {
                            //过滤单边我司数据中拆分的
                            List<AcrcFormSapData> splitList = singleSapData.stream().filter(
                                    obj -> 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                            //删除单边我司数据
                            acrcFormSapDataService.deleteSingleSapData(batchNo);
                            //处理拆分记录及对账记录
                            BatchFormUtils batchFormUtils = new BatchFormUtils();
                            batchFormUtils.disposeAcctAndSplitRecord(false, batchHead, singleSapData, splitList);
                        }

                        //记录日志
                        String msg = "标记删除客户数据" + filterDeleList.size() + "条," + (rs ? "成功" : "失败");
                        String msgType = rs ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
                        BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_WRITE_OFF_CUST, msg, msgType);
                    }

                    //更新数据
                    //合并的票折数据需要单独处理，排除合并的票折数据
                    List<AcrcFormMarketData> filterUpdateList = CollUtil.isNotEmpty(updateList) ?
                            updateList.stream().filter(item -> !(NumberUtil.nullToZero(item.getIsMerge()) == 1 &&
                                    AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(item.getSlDataType()))).toList()
                            : updateList;
                    if (CollUtil.isNotEmpty(filterUpdateList)) {
                        dataChanged = true;
                        //如果数据有更新，需要重新处理物料映射转换关系
                        AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
                        AcrcRuleForm acrcRuleForm = new AcrcRuleForm();
                        acrcRuleForm.setBalanceCompareNumberType(head.getBalanceCompareNumberType());
                        BatchFormUtils.convertMktUnit(acrcRuleForm.getBalanceCompareNumberType(), filterUpdateList);
                        int rows = acrcFormMarketDataService.coverMarketData(filterUpdateList);
                        //记录日志
                        String msg = "更新客户数据" + filterUpdateList.size() + "条," + (rows > 0 ? "成功" : "失败");
                        String msgType = rows > 0 ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
                        BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_WRITE_OFF_CUST, msg, msgType);
                    }

//                    //处理合并数据
//                    //由于是变更，明细数据不变，不需要处理对账标记
//                    if(CollUtil.isNotEmpty(changedList)){
//                        acrcFormMarketDataService.removeBatchByIds(changedList);
//                    }
//                    if(CollUtil.isNotEmpty(LatestBillMergeData)){
//                        acrcFormMarketDataService.saveOrUpdateBatch(LatestBillMergeData);
//                    }

                    // 合并两个列表
                    List<AcrcFormMarketData> combinedList = new ArrayList<>(deleList);
                    combinedList.addAll(updateList);

                    // 使用流来提取groupNo并创建一个去重且排除空值的Map
                    Map<Integer, String> mktGnMap = combinedList.stream().map(AcrcFormMarketData::getGroupNo).filter(Objects::nonNull).distinct()
                            .collect(Collectors.toMap(Function.identity(), s -> "", (oldValue, newValue) -> oldValue, HashMap::new));
                    mktGnMap.forEach(groupNoMap::putIfAbsent);
                }
            }
        } catch (Exception e) {
            log.error("客户数据反向流程整体处理逻辑异常，批次号：{}", batchNo, e);
            throw e;
        }
        log.error("客户数据反向流程整体处理逻辑-end，批次号：{}，耗时：{}", batchNo, System.currentTimeMillis() - begin);
        return dataChanged;
    }

    @Override
    public boolean handleWriteOff(String batchNo, boolean fromMaster, boolean fetchSapData, boolean needMatch, List<AcrcFormSapData> initiateSapList) {
        if(isBatchSubmit(batchNo)){
            return true;
        }

        String unMtchBusinessId = BatchFormUtils.getInProcBusinessId(batchNo, AcrcConstant.BUSINESS_TYPE_MATCH);
        try {
            long begin = System.currentTimeMillis();
            // 分别处理我司及客户数据方向冲销情况
            Map<Integer, String> groupNoMap = new HashMap<>();
            boolean custDataChanged = SpringUtils.getBean(this.getClass()).handleCustDataWriteOff(batchNo, groupNoMap);
            sendUnMtchSseMessage(unMtchBusinessId, new SseUnMatchResponseDTO(30, "正在刷新客户数据", false), "正在刷新我司数据", false);
            boolean sapDataChanged = SpringUtils.getBean(this.getClass()).handleSapDataWriteOff(batchNo, groupNoMap);
            sendUnMtchSseMessage(unMtchBusinessId, new SseUnMatchResponseDTO(60, "数据匹配中", false), "数据匹配中", false);
            //反向冲销或更新处理后，需要对涉及到的groupNo数据重置为未匹配，等待重新匹配
            if (ObjectUtil.isNotEmpty(groupNoMap)) {
                updateDataAfterWriteOff(batchNo, groupNoMap);
            }

            // 根据结果决定是否需要进行数据匹配
            if (custDataChanged || sapDataChanged || needMatch) {
                // 同步执行数据匹配
                List<String> msgList = new ArrayList<>();
                IAcrcBatchBizLogicService bizLogicService = (IAcrcBatchBizLogicService) AopContext.currentProxy();
                bizLogicService.matchDataByBatchNo(batchNo, msgList, fetchSapData, initiateSapList, null, false);
            }
            log.info("对账数据更新或反向冲销处理逻辑-end，批次号：{}，耗时：{}ms", batchNo, System.currentTimeMillis() - begin);
            // 假设所有操作都成功完成

            return true;
        } catch (Exception e) {
            // 处理等待异步任务完成时抛出的异常
            log.error("对账批次反向处理中发生异常，批次号：{}，异常信息：{}", batchNo, e.toString());
            sendUnMtchSseMessage(unMtchBusinessId, new SseUnMatchResponseDTO(100, "刷新匹配异常", false), "刷新匹配异常", true);
        }
        return true;
    }

    @Override
    public boolean handleWriteOff4Job(String batchNo, boolean fromMaster, boolean fetchSapData, boolean needMatch, List<AcrcFormSapData> initiateSapList) {
        if(isBatchSubmit(batchNo)){
            return true;
        }

        String unMtchBusinessId = BatchFormUtils.getInProcBusinessId(batchNo, AcrcConstant.BUSINESS_TYPE_MATCH);
        try {
            long begin = System.currentTimeMillis();
            // 分别处理我司及客户数据方向冲销情况
            Map<Integer, String> groupNoMap = new HashMap<>();
            boolean custDataChanged = SpringUtils.getBean(this.getClass()).handleCustDataWriteOff(batchNo, groupNoMap);
            sendUnMtchSseMessage(unMtchBusinessId, new SseUnMatchResponseDTO(30, "正在刷新我司数据", false), "正在刷新我司数据", false);
            boolean sapDataChanged = SpringUtils.getBean(this.getClass()).handleSapDataWriteOff(batchNo, groupNoMap);
            sendUnMtchSseMessage(unMtchBusinessId, new SseUnMatchResponseDTO(60, "数据匹配中", false), "数据匹配中", false);
            //反向冲销或更新处理后，需要对涉及到的groupNo数据重置为未匹配，等待重新匹配
            if (ObjectUtil.isNotEmpty(groupNoMap)) {
                updateDataAfterWriteOff(batchNo, groupNoMap);
            }

            // 根据结果决定是否需要进行数据匹配
            if (custDataChanged || sapDataChanged || needMatch) {
                // 同步执行数据匹配
                BatchMatchParamVO params = new BatchMatchParamVO();
                params.setBatchNo(batchNo);
                params.setFromMaster(fromMaster);
                params.setMsgList(new ArrayList<>());
                params.setFetchSapData(fetchSapData);
                RabbitmqMessageEntity<BatchMatchParamVO> messageEntity = new RabbitmqMessageEntity<>();
                messageEntity.setMessageId(IdUtil.fastUUID());
                messageEntity.setTimestamp(DateUtil.now());
                messageEntity.setData(params);
                messageEntity.setRoutingKey(RabbitmqAcrcBatchConfig.ROUTING_KEY_BATCH_MATCH);
                acrcBatchProducer.sendMessage(messageEntity);
            }
            log.info("对账数据更新或反向冲销处理逻辑-end，批次号：{}，耗时：{}ms", batchNo, System.currentTimeMillis() - begin);
            // 假设所有操作都成功完成

            return true;
        } catch (Exception e) {
            // 处理等待异步任务完成时抛出的异常
            log.error("对账批次反向处理中发生异常，批次号：{}，异常信息：{}", batchNo, e.toString());
            sendUnMtchSseMessage(unMtchBusinessId, new SseUnMatchResponseDTO(100, "刷新匹配异常", false), "刷新匹配异常", true);
        }
        return true;
    }

    private boolean isBatchSubmit(String batchNo){
        AcrcFormBatchHead batchHead = acrcFormBatchHeadService.queryFormBatchHeadFromMaster(batchNo);
        return ObjectUtil.isNotEmpty(batchHead) && 1 == NumberUtil.nullToZero(batchHead.getIsSubmit());
    }

    @Override
    public boolean batchDataChanged(String batchNo) {
        //判断批次数据是否有变化，如果有变化需要提示前台更新
        if (StringUtils.isNotEmpty(batchNo)) {
//            boolean custDataChanged = custDataChanged(batchNo);
//            boolean sapDataChanged = sapDataChanged(batchNo);
//            return custDataChanged || sapDataChanged;
            // 只校验客户数据
            return custDataChanged(batchNo);
        }
        return false;
    }

    /**
     * @MethodName: updateDataAfterWriteOff
     * @Description: 反向冲销或更新处理后，需要对涉及到的groupNo数据重置为未匹配，等待重新匹配
     * @Author: yangmingrui
     * @Date: 2024/6/18 9:30
     * @param: batchNo 对账批次号
     * @param: groupNoMap 涉及到的分组号集合
     */
    private void updateDataAfterWriteOff(String batchNo, Map<Integer, String> groupNoMap) {
        //涉及到删除或者更新的相同分组号的，都需要重置为未匹配，等待后续重新匹配
        if (ObjectUtil.isNotEmpty(groupNoMap)) {
            //卖场数据
            updateMktDataAftWriteOff(batchNo, groupNoMap);

            //我司数据
            updateSapDataAftWriteOff(batchNo, groupNoMap);
        }
    }

    /**
     * @MethodName: updateSapDataAftWriteOff
     * @Description: 反向冲销或更新处理后，需要对涉及到的groupNo的我司数据重置为未匹配，等待重新匹配
     * @Author: yangmingrui
     * @Date: 2024/8/6 22:35
     * @param: batchNo 对账批次号
     * @param: groupNoMap
     */
    private void updateSapDataAftWriteOff(String batchNo, Map<Integer, String> groupNoMap) {
        log.error("反向冲销结束更新我司数据-start，线程名：{}", Thread.currentThread().getName());
        long begin = System.currentTimeMillis();
        //涉及到删除或者更新的相同分组号的，都需要重置为未匹配，等待后续重新匹配
        if (ObjectUtil.isNotEmpty(groupNoMap)) {
            //我司数据
            List<AcrcFormSapData> sapList = acrcFormSapDataService.queryFormSapDataFromMaster(batchNo, null);
            if (CollUtil.isNotEmpty(sapList)) {
                List<AcrcFormSapData> filterList = sapList.stream().filter(obj -> groupNoMap.containsKey(obj.getGroupNo())).toList();
                if (CollUtil.isNotEmpty(filterList)) {
                    filterList.forEach(obj -> {
                        obj.setMatchNo(null);
                        obj.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                    });
                    //更新数据
                    acrcFormSapDataService.coverSapData(filterList);
                }
            }
        }
        log.error("反向冲销结束更新我司数据-end，耗时：{}", System.currentTimeMillis() - begin);
    }

    /**
     * @MethodName: updateMktDataAftWriteOff
     * @Description: 反向冲销或更新处理后，需要对涉及到的groupNo的客户数据重置为未匹配，等待重新匹配
     * @Author: yangmingrui
     * @Date: 2024/8/6 22:36
     * @param: batchNo 对账批次号
     * @param: groupNoMap
     */
    private void updateMktDataAftWriteOff(String batchNo, Map<Integer, String> groupNoMap) {
        log.error("反向冲销结束更新卖场数据-start，线程名：{}", Thread.currentThread().getName());
        long begin = System.currentTimeMillis();
        //涉及到删除或者更新的相同分组号的，都需要重置为未匹配，等待后续重新匹配
        if (ObjectUtil.isNotEmpty(groupNoMap)) {
            //卖场数据
            List<AcrcFormMarketData> mktList = acrcFormMarketDataService.queryFormMarketDataFromMaster(batchNo, null);
            if (CollUtil.isNotEmpty(mktList)) {
                List<AcrcFormMarketData> filterList = mktList.stream().filter(obj -> groupNoMap.containsKey(obj.getGroupNo())).toList();
                if (CollUtil.isNotEmpty(filterList)) {
                    filterList.forEach(obj -> {
                        obj.setMatchNo(null);
                        obj.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                    });
                    //更新数据
                    acrcFormMarketDataService.coverMarketData(filterList);
                }
            }
        }
        log.error("反向冲销结束更新卖场数据-end，耗时：{}", System.currentTimeMillis() - begin);
    }

    /**
     * @MethodName: writeOffSettlement
     * @Description: 收退货结算单反向处理
     * @Author: yangmingrui
     * @Date: 2024/6/17 10:27
     * @param: mktList
     * @param: deleList
     * @param: updateList
     */
    private void writeOffSettlement(List<AcrcFormMarketData> mktList, List<AcrcFormMarketData> deleList,
                                    List<AcrcFormMarketData> updateList) {
        //收退货结算单
        List<AcrcFormMarketData> stMktList = mktList.stream().filter(
                obj -> AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(obj.getSlDataType())).toList();
        //查询收退货结算单信息
        if (CollUtil.isNotEmpty(stMktList)) {
            List<String> uuidList = stMktList.stream().map(AcrcFormMarketData::getSlNo).toList();
            List<AcrcFormSettlementData> stList = settlementDataService.getListByUuid(uuidList);
            //查询结果转化为map，方便后续处理
            if (CollUtil.isNotEmpty(stList)) {
                Map<String, AcrcFormSettlementData> map = stList.stream().collect(Collectors.toMap(
                        AcrcFormSettlementData::getUuid,
                        obj -> obj,
                        (existing, replacement) -> existing));
                //对对账批次中的数据进行处理
                for (AcrcFormMarketData mktData : stMktList) {
                    String uuid = mktData.getSlNo();
                    Date batchCreateAt = mktData.getCreateTime();
                    BigDecimal amt = NumberUtil.nullToZero(mktData.getAmtInbox());
                    if (map.containsKey(uuid)) {
                        AcrcFormSettlementData source = map.get(uuid);
                        if (ObjectUtil.isNotEmpty(source)) {
                            String gxbj = source.getGxbj();
                            String dele = source.getDele();
                            Date updateTime = source.getUpdateTime();
                            BigDecimal sourceAmt = NumberUtil.nullToZero(source.getJsxs());
                            //更新数据
                            if (CommonConstants.YES_FLAG.equalsIgnoreCase(gxbj)) {
                                if (null != batchCreateAt && null != updateTime && batchCreateAt.before(updateTime)
                                        && 0 != amt.compareTo(sourceAmt)) {
                                    BatchFormUtils.copySettleToMktData(source, mktData, true);
                                    updateList.add(mktData);
                                }
                            }

                            if (CommonConstants.YES_FLAG.equalsIgnoreCase(dele)) {
                                //删除数据
                                BatchFormUtils.setMktDeleInfo(mktData, AcrcConstant.DELE_RESON_TXT_SYS);
                                deleList.add(mktData);
                            }
                        }
                    } else {
                        //删除数据
                        BatchFormUtils.setMktDeleInfo(mktData, AcrcConstant.DELE_RESON_TXT_SYS);
                        deleList.add(mktData);
                    }
                }
            }
        }
    }

    /**
     * @MethodName: writeOffDiscountFee
     * @Description: 折让费用反向处理
     * @Author: yangmingrui
     * @Date: 2024/6/17 10:47
     * @param: mktList
     * @param: deleList
     * @param: updateList
     */
    private void writeOffDiscountFee(String batchNo, List<AcrcFormMarketData> mktList, List<AcrcFormMarketData> deleList,
                                     List<AcrcFormMarketData> updateList) {
        //折让费用
        List<AcrcFormMarketData> zrMktList = mktList.stream().filter(
                obj -> AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(obj.getSlDataType())).toList();

        //查询折让费用信息
        if (CollUtil.isNotEmpty(zrMktList)) {
//            //获取票折数据,为合并数据处理做准备,票折数据会进行合并，合并数据是否变化需要根据明细数据判断
//            List<DiffFormBillMergeDetail> billMergeData = billMergeDetailService.searchByBatchNoFromMaster(batchNo);
//            //mergeMap保存合并数据的slno和具体数据，用于后续判断数据是否发生变化，取值
//            Map<String, List<DiffFormBillMergeDetail>> mergeMap = new HashMap<>();
//            List<String> mergeUuidList = new ArrayList<>();
//            if (CollUtil.isNotEmpty(billMergeData)) {
//                mergeUuidList = billMergeData.stream().map(DiffFormBillMergeDetail::getUuid).toList();
//                mergeMap = billMergeData.stream()
//                        .collect(Collectors.groupingBy(DiffFormBillMergeDetail::getSlNo));
//            }
            List<String> uuidList = zrMktList.stream().map(AcrcFormMarketData::getSlNo).toList();
//            CollUtil.addAll(uuidList, mergeUuidList);
            List<AcrcFormDiscountFee> zrList = discountFeeService.getListByUuid(uuidList);
            //查询结果转化为map，方便后续处理
            if (CollUtil.isNotEmpty(zrList)) {
                Map<String, AcrcFormDiscountFee> map = zrList.stream().collect(Collectors.toMap(
                        AcrcFormDiscountFee::getUuid,
                        obj -> obj,
                        (existing, replacement) -> existing));
//                Map<String, String> deleAllFlagMap = BatchFormUtils.judgeMergeDelete(billMergeData, zrList);
                //对对账批次中的数据进行处理
                for (AcrcFormMarketData mktData : zrMktList) {
//                    int isMerge = NumberUtil.nullToZero(mktData.getIsMerge());
                    String slNo = mktData.getSlNo();
//                    if(1 == isMerge){
//                        String deleAllFlag = deleAllFlagMap.get(slNo);
//                        //合并数据全部标记才可以删除
//                        if(CommonConstants.YES_FLAG.equalsIgnoreCase(deleAllFlag)){
//                            //删除数据
//                            BatchFormUtils.setMktDeleInfo(mktData, AcrcConstant.DELE_RESON_TXT_SYS);
//                            deleList.add(mktData);
//                        }else{
//                            List<DiffFormBillMergeDetail> mergeDetailList = mergeMap.get(slNo);
//                            if(CollUtil.isNotEmpty(mergeDetailList)){
//                                for(DiffFormBillMergeDetail megerDetail : mergeDetailList){
//                                    String uuid = megerDetail.getUuid();
//                                    Date batchCreateAt = megerDetail.getCreateTime();
//                                    if(map.containsKey(uuid)){
//                                        AcrcFormDiscountFee source = map.get(uuid);
//                                        if (ObjectUtil.isNotEmpty(source)) {
//                                            String gxbj = source.getGxbj();
//                                            String dele = source.getDele();
//                                            Date updateTime = source.getUpdateTime();
//                                            //更新数据
//                                            if(CommonConstants.YES_FLAG.equalsIgnoreCase(gxbj)){
//                                                if(null != batchCreateAt && null != updateTime && batchCreateAt.before(updateTime)){
//                                                    BatchFormUtils.copyDisctFeeToMktData(source, mktData, true);
//                                                    updateList.add(mktData);
//                                                }
//                                            }
//                                            if(CommonConstants.YES_FLAG.equalsIgnoreCase(dele)){
//                                                //不是全部删除的情况下，即使有删除标记，也是放在更新list中
//                                                updateList.add(mktData);
//                                            }
//                                        }
//                                    }else{
//                                        //不是全部删除的情况下，即使有查不到数据，也是放在更新list中
//                                        updateList.add(mktData);
//                                    }
//                                }
//                            }
//                        }
//                    }else{
                    Date batchCreateAt = mktData.getCreateTime();
                    if (map.containsKey(slNo)) {
                        AcrcFormDiscountFee source = map.get(slNo);
                        if (ObjectUtil.isNotEmpty(source)) {
                            String gxbj = source.getGxbj();
                            String dele = source.getDele();
                            Date updateTime = source.getUpdateTime();
                            //更新数据
                            if (CommonConstants.YES_FLAG.equalsIgnoreCase(gxbj)) {
                                if (null != batchCreateAt && null != updateTime && batchCreateAt.before(updateTime)) {
                                    BatchFormUtils.copyDisctFeeToMktData(source, mktData, true);
                                    updateList.add(mktData);
                                }
                            }
                            if (CommonConstants.YES_FLAG.equalsIgnoreCase(dele)) {
                                //删除数据
                                BatchFormUtils.setMktDeleInfo(mktData, AcrcConstant.DELE_RESON_TXT_SYS);
                                deleList.add(mktData);
                            }
                        }
                    } else {
                        //删除数据
                        BatchFormUtils.setMktDeleInfo(mktData, AcrcConstant.DELE_RESON_TXT_SYS);
                        deleList.add(mktData);
                    }
//                    }
                }
            }
        }
    }

    /**
     * @MethodName: getLatestBillMergeData
     * @Description: 获取最新的票折合并数据
     * @Author: yangmingrui
     * @Date: 2025/4/12 22:00
     * @param: batchHead
     * @param: changedList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    private List<AcrcFormMarketData> getLatestBillMergeData(AcrcFormBatchHead batchHead,
                                                            List<AcrcFormMarketData> changedList) {
        if (CollUtil.isEmpty(changedList)) {
            return Collections.emptyList();
        }

        // 构建查询特征集合（过滤空值）
        Set<String> slNoSet = changedList.stream()
                .map(AcrcFormMarketData::getSlNo)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (CollUtil.isEmpty(slNoSet)) {
            return Collections.emptyList();
        }

        // 获取合并明细数据
        IDiffFormBillMergeDetailService mergeDetailService = SpringUtils.getBean(IDiffFormBillMergeDetailService.class);
        List<DiffFormBillMergeDetail> mergeDataList = mergeDetailService.searchByBatchNoFromMaster(batchHead.getBatchNo());

        if (CollUtil.isEmpty(mergeDataList)) {
            return Collections.emptyList();
        }

        // 提取有效UUID集合
        List<String> mergeDetailUuids = mergeDataList.stream()
                .filter(item -> slNoSet.contains(item.getSlNo()))
                .map(DiffFormBillMergeDetail::getUuid)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(mergeDetailUuids)) {
            return Collections.emptyList();
        }

        // 获取原始折扣费用数据
        List<AcrcFormDiscountFee> originZrList = discountFeeService.getListByUuid(mergeDetailUuids);
        if (CollUtil.isEmpty(originZrList)) {
            return Collections.emptyList();
        }

        // 过滤有效数据并转换格式
        List<AcrcFormMarketData> originList = BatchFormUtils.changeDisctFeeToMktData(
                originZrList.stream()
                        .filter(item -> !StacConstant.COMM_RESULT_Y.equals(item.getDele()))
                        .collect(Collectors.toList())
        );

        // 返回最终合并结果
        return CollUtil.isNotEmpty(originList)
                ? BatchFormUtils.getMergedMarketData(batchHead, originList)
                : Collections.emptyList();
    }

    /**
     * @MethodName: matchDataDealMkt
     * @Description: 数据匹配过程卖场数据处理
     * @Author: yangmingrui
     * @Date: 2024/1/22 17:24
     * @param: head
     * @param: mtchMap
     * @param: mktList
     * @param: itemMap
     * @param: mrtlMap
     */
    private void matchDataDealMkt(
            AcrcFormBatchHead head, Map<String, CompareDataDTO> mtchMap, List<AcrcFormMarketData> mktList,
            Map<String, String> itemMap, Map<String, Integer> mrtlMap) {
        String acctRule = head.getBalanceAccountRule();
        //如果是按物料对账，则需要把对账规则中的条码号或者商品编码替换为物料号
        acctRule = BatchFormUtils.replaceRuleByMrtl(head.isMtchByMrtl(), acctRule);
        String finalAcctRule = acctRule;
        mktList.forEach(bean -> {
            //是否是新生成的key
            boolean isNewKey = false;
            try {
                GenAcctKeyParamVO paramVO = new GenAcctKeyParamVO();
                paramVO.setAcctRule(finalAcctRule);
                paramVO.setObj(bean);
                paramVO.setDataType(AcrcConstant.ACCT_DATA_TYPE_MARKET);
                paramVO.setItemMap(itemMap);
                paramVO.setMrtlMap(mrtlMap);
                // 为啥又重新获取了一次匹配key？ 在fetchLatestSapData中已经处理过匹配key了，为啥不直接用？
                // BatchFormUtils.genAcrcCompareKey(paramVO);
                String key = bean.getMtchKey();
                if (StringUtils.isNotEmpty(key)) {
                    CompareDataDTO compareDataDTO = new CompareDataDTO();
                    List<CompareDataDetailDTO> list = new ArrayList<>();
                    //处理对比数据java bean
                    if (mtchMap.containsKey(key)) {
                        compareDataDTO = mtchMap.get(key);
                        if (ObjectUtil.isNotEmpty(compareDataDTO)) {
                            List<CompareDataDetailDTO> tmpList = compareDataDTO.getList();
                            list = CollUtil.isNotEmpty(tmpList) ? tmpList : new ArrayList<>();
                        } else {
                            compareDataDTO = new CompareDataDTO();
                            list = new ArrayList<>();
                        }
                    } else {
                        isNewKey = true;
                    }

                    //暂存客户数据
                    CompareDataDetailDTO compareDataDetailDTO = BatchFormUtils.assignCompareDetailFromMkt(bean);
                    list.add(compareDataDetailDTO);

                    //compareDataDTO中的dataRange表示包含的数据范围：ALL-包含我司及客户数据；S-仅包含我司数据；M-仅包含客户数据；
                    if (isNewKey) {
                        compareDataDTO.setDataRange(AcrcConstant.ACCT_DATA_TYPE_MARKET);
                    } else if (!AcrcConstant.ACCT_DATA_TYPE_MARKET.equals(compareDataDTO.getDataRange())) {
                        compareDataDTO.setDataRange(AcrcConstant.ACCT_DATA_TYPE_ALL);
                    }

                    compareDataDTO.setList(list);
                    mtchMap.put(key, compareDataDTO);
                }
            } catch (Exception e) {
                log.error("对账批次匹配执行matchDataDealMkt方法失败：{}", e);
                throw new ServiceException("对账批次匹配执行matchDataDealMkt方法失败：" + e.getMessage());
            }
        });
    }

    /**
     * @MethodName: matchDataDealSap
     * @Description: 匹配过程中我司数据处理
     * @Author: yangmingrui
     * @Date: 2024/1/22 17:24
     * @param: head
     * @param: mtchMap
     * @param: sapList
     * @param: itemMap
     * @param: mrtlMap
     */
    private void matchDataDealSap(
            AcrcFormBatchHead head, Map<String, CompareDataDTO> mtchMap, List<AcrcFormSapData> sapList,
            Map<String, String> itemMap, Map<String, Integer> mrtlMap) {
        String acctRule = head.getBalanceAccountRule();
        //如果是按物料对账，则需要把对账规则中的条码号或者商品编码替换为物料号
        acctRule = BatchFormUtils.replaceRuleByMrtl(head.isMtchByMrtl(), acctRule);
        String finalAcctRule = acctRule;
        sapList.forEach(bean -> {
            //是否是新生成的key
            boolean isNewKey = false;
            try {
                GenAcctKeyParamVO paramVO = new GenAcctKeyParamVO();
                paramVO.setAcctRule(finalAcctRule);
                paramVO.setObj(bean);
                paramVO.setDataType(AcrcConstant.ACCT_DATA_TYPE_SAP);
                paramVO.setItemMap(itemMap);
                paramVO.setMrtlMap(mrtlMap);
                // 为啥又重新获取了一次匹配key？ 在fetchLatestSapData中已经处理过匹配key了，为啥不直接用？
                // BatchFormUtils.genAcrcCompareKey(paramVO);
                String key = bean.getMtchKey();
                //以卖场数据为准，所以取我司数据匹配时，只取key值与mtchMap相同的
                if (StringUtils.isNotEmpty(key) && mtchMap.containsKey(key)) {
                    CompareDataDTO compareDataDTO = new CompareDataDTO();
                    List<CompareDataDetailDTO> list = new ArrayList<>();
                    //处理对比数据java bean
                    if (mtchMap.containsKey(key)) {
                        compareDataDTO = mtchMap.get(key);
                        if (ObjectUtil.isNotEmpty(compareDataDTO)) {
                            List<CompareDataDetailDTO> tmpList = compareDataDTO.getList();
                            list = CollUtil.isNotEmpty(tmpList) ? tmpList : new ArrayList<>();
                        } else {
                            compareDataDTO = new CompareDataDTO();
                            list = new ArrayList<>();
                        }
                    } else {
                        isNewKey = true;
                    }
                    //暂存客户数据
                    CompareDataDetailDTO compareDataDetailDTO = BatchFormUtils.assignCompareDetailFromSap(
                            head.getBalanceCompareNumberType(), bean);
                    compareDataDTO.setList(list);
                    if (!TallyConstant.TALLY_STATUS_YES_ZDF.equals(compareDataDetailDTO.getTallyState())) {
                        compareDataDTO.setTallyState(0);
                    }
                    list.add(compareDataDetailDTO);

                    //compareDataDTO中的dataRange表示包含的数据范围：ALL-包含我司及客户数据；S-仅包含我司数据；M-仅包含客户数据；
                    if (isNewKey) {
                        compareDataDTO.setDataRange(AcrcConstant.ACCT_DATA_TYPE_SAP);
                    } else if (!AcrcConstant.ACCT_DATA_TYPE_SAP.equals(compareDataDTO.getDataRange())) {
                        compareDataDTO.setDataRange(AcrcConstant.ACCT_DATA_TYPE_ALL);
                    }
                    if (1 == NumberUtil.nullToZero(bean.getNoTransRelation())) {
                        compareDataDTO.setSapNoTrans(true);
                    }
                    mtchMap.put(key, compareDataDTO);
                }
            } catch (Exception e) {
                log.error("对账批次匹配执行matchDataDealSap方法失败：{}", e.getMessage());
                throw new ServiceException("对账批次匹配执行matchDataDealSap方法失败：" + e.getMessage());
            }
        });
    }

    /**
     * @MethodName: custDataCompareDetail
     * @Description: 待对账卖场数据对比处理明细
     * @Author: yangmingrui
     * @Date: 2024/1/16 14:04
     * @param: waitList
     * @param: inBtchList
     * @param: batchNoList
     * @param: itemProcMap
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    private List<AcrcFormMarketData> custDataCompareDetail(AcrcRuleForm acrcRuleForm,
                                                           List<AcrcFormMarketData> waitList, List<AcrcFormMarketData> inBtchList, List<String> batchNoList,
                                                           Map<Long, List<AcrcFormItemProcess>> itemProcMap) throws Exception {
        /*
         * 将待对账数据与对账中的数据进行对比，涉及以下数据处理:
         * 1、对账批次中的卖场数据;
         * 2、子流程中的卖场数据;
         * 3、子流程行项目信息;
         * 对比原则，按结算单维度同一个结算单的一起对比:
         * 如果一个结算单中有一行与之前的批次的任意一行比对一致，就加入直接的对账批次；如果全部不一致，就生成新的对账批次;
         * 加入之前的对账批次的话，比对一致的是直接覆盖，不一致的新增;如果对账批次中的没有对比一致的，则需要标记删除;
         */
        List<AcrcFormMarketData> rslist = new ArrayList<>();
        String compareAmountType = acrcRuleForm.getBalanceCompareAmountType();
        //行项目子流程信息，用于更新key-uuid,value-待删除数据
        Map<Long, List<AcrcFormItemProcess>> itemDeleteMap = new HashMap<>();
        //记录原对账批次中id对应的替换的待对账数据的uuid关系，用于后续更新itemProcess信息
        Map<Long, List<String>> relateMap = new HashMap<>();
        //对比一致需要加入对账皮次的数据以及原对账批次中需要标记删除数据，用一个list处理即可，保存和更新是一个方法
        List<AcrcFormMarketData> updateList = new ArrayList<>();
        //待对账数据按结算单分组
        Map<String, List<AcrcFormMarketData>> waitMap = waitList.stream()
                .collect(Collectors.groupingBy(AcrcFormMarketData::getDocNo));
        //记录没每个结算单号是否与之前对账中的客户数据有对比一致的,以及对应的批次号
        Map<String, String> docNoMap = new HashMap<>();

        //针对待对账数据开始循环对比对账批次中的数据,key是结算单号
        waitMap.forEach(
                (key, value) -> value.forEach(waitBean -> inBtchList.forEach(bean -> {
                    /*
                     * 将查询到的待对账数据和对账中的数据进行对比
                     * 如果一个结算单中有一行与之前的批次的任意一行比对一致，就加入直接的对账批次；如果全部不一致，就生成新的对账批次;
                     * 加入之前的对账批次的话，比对一致的是直接覆盖，不一致的新增;如果对账批次中的没有对比一致的，则需要标记删除
                     */
                    String waitKey = BatchFormUtils.getMktCompareKey(compareAmountType, waitBean);
                    String uuid = waitBean.getSlNo();
                    String batchKey = BatchFormUtils.getMktCompareKey(compareAmountType, bean);
                    String batchNo = bean.getBatchNo();
                    Long id = bean.getId();
                    if (StringUtils.isNotEmpty(waitKey) && StringUtils.isNotEmpty(batchKey) && waitKey.equals(batchKey)) {
                        //对比有一致的需要记录，key为结算单号，如果结算单有更新标记，则该结算单下所有数据都要加入对应批次，没有更新标记的结算单，等待生成新的批次
                        docNoMap.put(key, batchNo);
                        /*
                         * 对比一致的处理，整个更新
                         * 原对账批次的，标记删除,保留备注等字段；itemProcess需要替换slNo
                         */
                        //待对账数据处理，覆盖对应的数据，对比一致的，原来数据id不能变
                        waitBean.setBatchNo(batchNo);
                        waitBean.setSgbz(bean.getSgbz());
                        waitBean.setId(id);
                        //原对账批次中的数据标记删除
                        bean.setId(null);
                        //行项目子流程信息处理，替换行项目id(需要数据保存后才知道),原来的删除
                        List<AcrcFormItemProcess> tmpList = itemProcMap.get(id);
                        if (CollUtil.isNotEmpty(tmpList)) {
                            if (itemDeleteMap.containsKey(id)) {
                                tmpList.addAll(itemDeleteMap.get(id));
                            }
                            itemDeleteMap.put(id, tmpList);
                        }

                        //保留原数据id是被待对账数据哪个uuid替换的，用于后续更新
                        List<String> strList = new ArrayList<>();
                        if (relateMap.containsKey(id)) {
                            CollUtil.addAll(strList, relateMap.get(id));
                        } else {
                            strList.add(uuid);
                        }

                        relateMap.put(id, strList);
                    }
                })));

        /*
         * 1、针对待对账数据，先查出没有和对账批次有任何一条对比一致数据的，等待生成新的对账批次，放入rsList;
         * 结算单下只要有一个对比一致的，将结算单下所有数据全部加入对应批次；注意需要更新itemProcess表itemNo，原来的删除；
         * 2、对账批次数据中，对比一致的标记删除，对比一致的批次下有对比不一致的，也标记删除；
         * 3、待对账数据保存成功后，拿到最新的item的id更新itemProcess, 并删除之前的itemProcess信息
         */
        //有对比一致的结算单信息,加入对应批次
        List<AcrcFormMarketData> saveList = waitList.stream().filter(bean -> docNoMap.containsKey(bean.getDocNo())).toList();
        if (CollUtil.isNotEmpty(saveList)) {
            saveList.forEach(bean -> {
                String docNo = bean.getDocNo();
                String batchNo = docNoMap.get(docNo);
                bean.setBatchNo(batchNo);
            });
            updateList.addAll(saveList);
        }

        //没有对比一致的结算单信息,等待生成新的批次
        List<AcrcFormMarketData> newGenList = waitList.stream().filter(bean -> !docNoMap.containsKey(bean.getDocNo())).toList();
        //rslist不能为null，否则CollUtil.addAll后，rslist仍为null
        CollUtil.addAll(rslist, newGenList);

        //只要对比出有一致数据的批次，之前的客户数据都要标记删除
        List<AcrcFormMarketData> markDeleList = inBtchList.stream().filter(
                bean -> docNoMap.containsValue(bean.getBatchNo())).toList();
        if (CollUtil.isNotEmpty(markDeleList)) {
            markDeleList.forEach(bean -> {
                bean.setBatchNo(null);
                bean.setIsDelete(1);
                bean.setDeleteReason("客户重出结算");
                bean.setDeleteTime(DateUtil.now());
                bean.setDeleteBy("System");
                updateList.add(bean);
            });
        }
        //保存待对账数据及更新原批次标记删除数据
        if (CollUtil.isNotEmpty(updateList)) {
            List<String> matchNoList = updateList.stream()
                    .map(AcrcFormMarketData::getMatchNo)
                    .filter(matchNo -> StringUtils.isNotEmpty(matchNo)).toList();
            //取消匹配
            if (CollUtil.isNotEmpty(matchNoList)) {
                SpringUtils.getBean(this.getClass()).cancelMatch(matchNoList);
            }
            //更新客户数据
            acrcFormMarketDataService.coverMarketData(updateList);
            //更新客户基础数据表对账标记
            acrcCustDataService.updateCustDataAcctFlag(false, updateList);

        }

        //itemProcess处理
        if (MapUtil.isNotEmpty(itemDeleteMap)) {
            //查出原来批次保存后的uuid对应的id，用以更新itemProcess
            List<AcrcFormMarketData> newCustDataList = acrcFormMarketDataService.queryCustData(batchNoList);
            if (CollUtil.isNotEmpty(newCustDataList)) {
                Map<String, Long> map = newCustDataList.stream()
                        .collect(Collectors.toMap(AcrcFormMarketData::getSlNo, AcrcFormMarketData::getId, (oldValue, newValue) -> oldValue));
                List<AcrcFormItemProcess> itemDeleteList = new ArrayList<>();
                List<AcrcFormItemProcess> itemSaveList = new ArrayList<>();
                //循环需要更新的itemProcess
                itemDeleteMap.forEach((id, itemList) -> {
                    //
                    List<String> uuidList = relateMap.get(id);
                    if (CollUtil.isNotEmpty(uuidList)) {
                        //说明数据是有被替换的，需要将数据更新
                        itemList.forEach(bean -> {
                            uuidList.forEach(uuid -> {
                                Long newId = map.get(uuid);
                                AcrcFormItemProcess itemSave = BatchFormUtils.copyItemProcess(bean);
                                itemSave.setItemId(newId);
                                itemSave.setId(null);
                                itemSaveList.add(itemSave);
                            });
                            itemDeleteList.add(bean);
                        });
                    }
                });
                acrcFormItemProcessService.removeBatchByIds(itemDeleteList);
                acrcFormItemProcessService.coverItemProcData(itemSaveList);
            } else {
                //TODO 如果为空，是否需要rollback
            }
        }

        //TODO 有子流程的，存入中间表，子流程中通知

        return rslist;
    }

    /**
     * @MethodName: getCurTolerance
     * @Description: 获取当前匹配关系下的容差Map
     * @Author: yangmingrui
     * @Date: 2024/3/13 14:18
     * @param: detailList
     * @param: sapMap
     * @param: mktMap
     * @param: toleranceType
     * @param: toleranceDimension
     * @return: java.util.Map<java.lang.String, java.math.BigDecimal>
     */
    public Map<String, BigDecimal> getCurTolerance(
            List<CompareDataDetailDTO> detailList, Map<Long, AcrcFormSapData> sapMap, Map<Long, AcrcFormMarketData> mktMap,
            String toleranceType, String toleranceDimension) throws Exception {
        Map<String, BigDecimal> rcMap = new HashMap<>();
        try {
            List<AcrcFormSapData> sList = new ArrayList<>();
            List<AcrcFormMarketData> mList = new ArrayList<>();

            detailList.forEach(detail -> {
                String dataType = detail.getDataType();
                Long id = detail.getId();
                switch (dataType) {
                    case AcrcConstant.ACCT_DATA_TYPE_SAP:
                        Optional.ofNullable(sapMap.get(id)).ifPresent(sList::add);
                        break;
                    case AcrcConstant.ACCT_DATA_TYPE_MARKET:
                        Optional.ofNullable(mktMap.get(id)).ifPresent(mList::add);
                        break;
                    default: // 忽略未知数据类型
                        break;
                }
            });

            //差异金额,计算公式：∑对方数据金额 -∑我方数据金额
            Map<String, BigDecimal> sapAmtMap = getSapTolerance(toleranceDimension, toleranceType, sList);
            Map<String, BigDecimal> mktAmtMap = getMktTolerance(toleranceDimension, toleranceType, mList);

            //两个Map合并，计算已有容差
            rcMap = Stream.concat(sapAmtMap.entrySet().stream(), mktAmtMap.entrySet().stream())
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, BigDecimal::add));

        } catch (Exception e) {
            log.error("执行计算容差方法getCurTolerance异常", e);
            throw e;
        }
        return rcMap;
    }

    /**
     * @MethodName: fetchMtchedSapData
     * @Description: 根据卖场数据抓取最新的能匹配的我司数据
     * @Author: yangmingrui
     * @Date: 2024/4/25 14:19
     * @param: batchHead
     * @param: list
     * @param: grpNoMap
     */
    private void fetchMtchedSapData(AcrcFormBatchHead batchHead, List<AcrcFormMarketData> list,
                                    Map<String, Integer> grpNoMap, List<AcrcFormSapData> basisSapList, List<AcrcFormSapData> initiateSapList) {
        try {
            // #8097 无量差的卖场数据，不再进行重新匹配
            if (CollUtil.isNotEmpty(basisSapList) && CollUtil.isNotEmpty(list)) {
                String batchNo = batchHead.getBatchNo();
                //处理zdf，优先处理zdf数据，zdf相关字段需要显示成和原提单一致，必须在getMtchedSapData方法前处理，否则无法匹配
                basisSapList = BatchFormUtils.disposeZdf(batchHead.getCpyToSo(), basisSapList);
                //获取能够匹配的我司数据,mrtlGrpNoMap记录用物料号替换后的对账关键字的分组号
                Map<String, Integer> mrtlGrpNoMap = new HashMap<>();
                List<AcrcFormSapData> mtchedSapList = BatchFormUtils.getMtchedSapData(batchHead, list, basisSapList, mrtlGrpNoMap);
                // #5113处理卖场数据分组号，更新卖场数据，重新获取key和gorupNo关系
                // 最新的groupNo与匹配key
                Map<Integer, String> newMarketGroupKeyMap = new HashMap<>();
                // 旧groupNo与新groupNo关系Map
                Map<Integer, Integer> oldGroupNoNewGroupNoMap = new HashMap<>();
                list.stream()
                        .filter(item -> StringUtils.isNotEmpty(item.getMtchKey()))
                        .collect(Collectors.groupingBy(AcrcFormMarketData::getMtchKey))
                        .forEach((key, value) -> {
                            // 取第一行的groupNo 更新
                            Integer groupNo = value.getFirst().getGroupNo();
                            newMarketGroupKeyMap.put(groupNo, key);
                            if (CollUtil.isNotEmpty(value)) {
                                value.forEach(item -> {
                                    // 旧groupNo与新groupNo关系Map
                                    oldGroupNoNewGroupNoMap.put(item.getGroupNo(), groupNo);
                                    item.setGroupNo(groupNo);
                                });
                            }
                        });
                acrcFormMarketDataService.saveOrUpdateBatch(list, 500);
                // 更新我司对账数据
                if (CollUtil.isNotEmpty(oldGroupNoNewGroupNoMap)) {
                    List<AcctGroupNoDto> tempHandleGroupNoData = new ArrayList<>();
                    oldGroupNoNewGroupNoMap.forEach((oldGroupNo, newGroupNo) -> {
                        AcctGroupNoDto dto = new AcctGroupNoDto();
                        dto.setOldGroupNo(oldGroupNo);
                        dto.setNewGroupNo(newGroupNo);
                        dto.setMtchKey(newMarketGroupKeyMap.get(newGroupNo));
                        tempHandleGroupNoData.add(dto);
                    });
                    acrcFormSapDataService.updateNewGrpNo(batchNo, tempHandleGroupNoData);
                }
                // 已经处理了匹配key，取消再次获取匹配key xinpu20251202
                // grpNoMap = BatchFormUtils.getGrpNoMap(batchNo, true);

                if (CollUtil.isNotEmpty(mtchedSapList)) {
                    if (!batchHead.isMtchByMrtl()) {
                        //查询物料扩展映射表
                        String saleOrg = batchHead.getSalesOrg();
                        String cust = batchHead.getCust();
                        String bu = batchHead.getBu();
                        String compareAmtType = batchHead.getBalanceCompareAmountType();
                        // 已经处理了匹配key，取消再次获取匹配key xinpu20251202
                        // Map<String, Integer> mrtlMap = BatchFormUtils.getMrtlMap(saleOrg, cust, bu);
                        for (AcrcFormSapData acrcFormSapData : mtchedSapList) {
                            // 已经处理了匹配key，取消再次获取匹配key xinpu20251202
                            /*
                            String acctKey = BatchFormUtils.getAcctKey(batchHead, AcrcConstant.ACCT_DATA_TYPE_SAP, acrcFormSapData, mrtlMap, false);
                            acrcFormSapData.setMtchKey(acctKey);
                            Integer grpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, false);
                            acrcFormSapData.setGroupNo(grpNo);
                            */
                            acrcFormSapData.setBatchNo(batchNo);
                            acrcFormSapData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                            acrcFormSapData.setAcctAmt(BatchFormUtils.getSapAcctAmt(compareAmtType, acrcFormSapData));
                        }

                        //返回给前端使用
                        if (initiateSapList != null) {
                            initiateSapList.addAll(mtchedSapList);
                        }

                        //保存数据
                        List<AcrcFormSapData> splitList = mtchedSapList.stream().filter(
                                obj -> null == obj.getId() && 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                        acrcFormSapDataService.coverSapData(mtchedSapList);
                        //同步处理对账记录
                        BatchFormUtils batchFormUtils = new BatchFormUtils();
                        batchFormUtils.disposeAcctAndSplitRecord(true, batchHead, mtchedSapList, splitList);
                    } else {
                        List<Integer> effectList = new ArrayList<>();
                        //按物料替换后匹配上的
                        //查询物料扩展映射表
                        String saleOrg = batchHead.getSalesOrg();
                        String cust = batchHead.getCust();
                        String bu = batchHead.getBu();
                        String compareAmtType = batchHead.getBalanceCompareAmountType();
                        // 已经处理了匹配key，取消再次获取匹配key xinpu20251202
                        // Map<String, Integer> mrtlMap = BatchFormUtils.getMrtlMap(saleOrg, cust, bu);
                        for (AcrcFormSapData acrcFormSapData : mtchedSapList) {
                            // 已经处理了匹配key，取消再次获取匹配key xinpu20251202
                            /*
                            String acctKey = BatchFormUtils.getAcctKey(batchHead, AcrcConstant.ACCT_DATA_TYPE_SAP, acrcFormSapData, mrtlMap, false);
                            Integer grpNo = mrtlGrpNoMap.get(acctKey);
                            acrcFormSapData.setMtchKey(acctKey);
                            acrcFormSapData.setGroupNo(grpNo);
                             */
                            acrcFormSapData.setBatchNo(batchNo);
                            acrcFormSapData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                            acrcFormSapData.setAcctAmt(BatchFormUtils.getSapAcctAmt(compareAmtType, acrcFormSapData));
                            effectList.add(acrcFormSapData.getGroupNo());
                        }

                        //返回给前端使用
                        if (initiateSapList != null) {
                            initiateSapList.addAll(mtchedSapList);
                        }

                        //处理客户数据

                        //保存数据
                        List<AcrcFormSapData> splitList = mtchedSapList.stream().filter(
                                obj -> null == obj.getId() && 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                        acrcFormSapDataService.coverSapData(mtchedSapList);
                        //同步处理对账记录
                        BatchFormUtils batchFormUtils = new BatchFormUtils();
                        batchFormUtils.disposeAcctAndSplitRecord(true, batchHead, mtchedSapList, splitList);

                        //批量处理虚拟单号
                        if (CollUtil.isNotEmpty(effectList)) {
                            log.info("对账批次 {} 批量处理虚拟单号 {}", batchNo, effectList);
                            List<Integer> grpNolist = effectList.stream().filter(Objects::nonNull).distinct().toList();
                            List<List<Integer>> grpNoPartitions = ListUtil.partition(grpNolist, 1000);
                            grpNoPartitions.forEach(partition -> {
                                LambdaUpdateWrapper<AcrcFormSapData> wrapper = new LambdaUpdateWrapper<>();
                                wrapper.setSql(" virtual_no = group_no ")
                                        .eq(AcrcFormSapData::getBatchNo, batchNo)
                                        .in(AcrcFormSapData::getGroupNo, partition);
                                acrcFormSapDataService.update(wrapper);

                                LambdaUpdateWrapper<AcrcFormMarketData> wrapper1 = new LambdaUpdateWrapper<>();
                                wrapper1.setSql(" virtual_no = group_no ")
                                        .eq(AcrcFormMarketData::getBatchNo, batchNo)
                                        .in(AcrcFormMarketData::getGroupNo, partition);
                                acrcFormMarketDataService.update(wrapper1);
                            });
                        }
                    }

                    log.info("saveBatchForm，批次号：{}，coverSapData，保存结果：{}", batchNo);
                }
            }
        } catch (Exception e) {
            log.error("根据卖场数据抓取最新的能匹配的我司数据出现异常：{}", e.toString());
            throw new ServiceException("根据卖场数据抓取最新的能匹配的我司数据出现异常：" + e.getMessage());
        }
    }

    /**
     * @MethodName: handleMktAcctData
     * @Description: 按提单单位对账时，处理卖场数据对账单位及数量
     * @Author: yangmingrui
     * @Date: 2025/6/3 10:51
     * @param: batchHead
     * @param: sapDataList
     * @param: marketDataList
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handleAcctDataByBolUnit(boolean saveData, boolean onlyOneGrp, AcrcFormBatchHead batchHead, List<AcrcFormSapData> sapDataList,
                                        List<AcrcFormMarketData> marketDataList) {
        /*
         * 2、客户数据的数量转换时，优先“客户结算单位”，未维护时，则按对账比较单位
         * 2.1、若维护【按外包装单位】：将“客户结算数量”转换成最小包装单位数量，即客户的“对账数量”为最小包装单位数量，计算数量差异时，按最小包装数量计算
         * 2.2、若维护【按提单单位】，待客户数据匹配上我司数据后
         * 2.2.1、若分组内我司数据的提单单位仅有一种，则所有数据的对账数量取最小包装单位数量，计算数量差异时，按最小包装数量计算
         * 2.2.3、若分组内我司数据的提单单位不止一种，则客户对账数量为空，需先选择客户结算单位后再转换成最小包装单位；未选择就进行勾选匹配，
         * 则报错：我司数据包含一种以上提单单位，请确认客户结算单位
         */
        if (!AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(batchHead.getBalanceCompareNumberType())
                || CollUtil.isEmpty(sapDataList) || CollUtil.isEmpty(marketDataList)) {
            return;
        }

        // 1. 准备物料数据映射
        List<String> materialNumbers = Stream.concat(
                        marketDataList.stream()
                                .filter(data -> AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(data.getSlDataType()))
                                .map(AcrcFormMarketData::getMrtl),

                        sapDataList.stream()
                                .map(AcrcFormSapData::getMrtl)
                )
                .filter(Objects::nonNull)
                .filter(mrtl -> !mrtl.trim().isEmpty())
                .distinct()
                .collect(Collectors.toList());

        //物料抬头信息
        Map<String, MdmSapMaterialHead> materialHeadMap = BatchFormUtils.getMatHeadMap(materialNumbers);
        //物料计量单位信息
        Map<String, List<MdmSapMaterialUnit>> materialUnitMap = BatchFormUtils.getMatUnitMap(materialNumbers);
        //物料主数据不存在，则直接返回
        if (CollUtil.isEmpty(materialHeadMap) || CollUtil.isEmpty(materialUnitMap)) {
            return;
        }

        // 2. 按分组处理SAP数据
        Map<Integer, List<AcrcFormSapData>> sapGroupMap;
        if (onlyOneGrp) {
            // 强制所有数据归到同一组（使用任意固定组号，此处用0）
            sapGroupMap = Collections.singletonMap(0, sapDataList);
        } else {
            // 原始分组逻辑
            sapGroupMap = sapDataList.stream()
                    .collect(Collectors.groupingBy(AcrcFormSapData::getGroupNo));
        }
        sapGroupMap.forEach((groupNo, sapGroupData) -> {
            //按分组号依次处理数据
            String firstSapMeins = materialHeadMap.getOrDefault(sapGroupData.getFirst().getMrtl(), new MdmSapMaterialHead()).getMeins();
            //获取提单单位
            List<String> bolUnits = sapGroupData.stream()
                    .map(AcrcFormSapData::getSalesUnit)
                    .distinct()
                    .filter(StringUtils::isNotEmpty)
                    .toList();
            String settlementUnit;
            boolean existSettlementUnit = false;
            boolean oneBolUnit = false;
            boolean isFixedQuanPack = false;
            // 3. 处理卖场数据
            List<AcrcFormMarketData> tmpMktList;
            if (onlyOneGrp) {
                // 单组模式：处理所有市场数据（忽略groupNo）
                tmpMktList = marketDataList;
            } else {
                // 正常模式：按当前分组号过滤
                tmpMktList = marketDataList.stream()
                        .filter(data -> Objects.equals(groupNo, data.getGroupNo()))
                        .toList();
            }

            if (CollUtil.isNotEmpty(tmpMktList)) {
                //是否存在结算单位，需要判断改分组下是否所有客户数据都有结算单位
                existSettlementUnit = tmpMktList.stream().allMatch(obj -> StringUtils.isNotEmpty(obj.getSettlementUnit()));
                for (AcrcFormMarketData marketData : tmpMktList) {
                    String materialNo = marketData.getMrtl();
                    BigDecimal sourceQty = NumberUtil.nullToZero(marketData.getAmtInbox());

                    MdmSapMaterialHead materialHead = materialHeadMap.get(materialNo);
                    if (materialHead == null) {
                        return;
                    }

                    //是否定量包装
                    String fixedQuanPack = materialHead.getZbzlx();
                    marketData.setFixedQuanPack(fixedQuanPack);
                    isFixedQuanPack = StringUtils.equals(CommonConstants.YES_FLAG, fixedQuanPack);

                    //最小包装单位
                    String zbUnit = StringUtils.trim(materialHead.getZbunit());
                    // 根据同分组的提单单位数量，确定转换源单位

                    String sourceUnit = StringUtils.EMPTY;
                    settlementUnit = marketData.getSettlementUnit();
                    if (CollUtil.size(bolUnits) == 1) {
                        //如果提单单位唯一，则取提单单位
                        sourceUnit = existSettlementUnit ? settlementUnit : bolUnits.getFirst();
                        oneBolUnit = true;
                    } else if (CollUtil.size(bolUnits) > 1) {
                        //提单单位不唯一的时候，判断结算单位是否有值，有值则取结算单位
                        sourceUnit = existSettlementUnit ? settlementUnit : null;
                    }

                    if (StringUtils.isEmpty(sourceUnit)) {
                        //Java8中的lambda表达式foreach()不支持continue和break关键字，return: 结束当前循环，进入下一循环
                        return;
                    }

                    if (oneBolUnit) {
                        // 执行单位转换
                        if (isFixedQuanPack) {
                            BigDecimal convertedQty = null;
                            //确认是定量包装，则用最小包装对账，有最小包装数量，双方对账数量取最小包装数量
                            if (StringUtils.isNotEmpty(zbUnit)) {
                                AtomicBoolean noMrtlMapping = new AtomicBoolean(false);
                                convertedQty = convertQuantity(
                                        sourceQty,
                                        sourceUnit,
                                        zbUnit,
                                        materialUnitMap.get(materialNo),
                                        noMrtlMapping
                                );
                            }
                            // 更新市场数据
                            marketData.setMinUnitNum(NumberUtil.round(convertedQty, 0));
                            marketData.setMinUnit(materialHead.getZbunit());
                            marketData.setAcctNum(convertedQty);
                            marketData.setAcctUnit(materialHead.getZbunit());
                        } else {
                            if(existSettlementUnit && StringUtils.isNotEmpty(firstSapMeins)){
                                BigDecimal convertedQty = null;
                                //结算单位转基本单位（取分组内第一行我司数据的基本计量单位）
                                AtomicBoolean noMrtlMapping = new AtomicBoolean(false);
                                convertedQty = convertQuantity(
                                        sourceQty,
                                        settlementUnit,
                                        firstSapMeins,
                                        materialUnitMap.get(materialNo),
                                        noMrtlMapping
                                );
                                // 更新市场数据
                                marketData.setAcctNum(convertedQty);
                                marketData.setAcctUnit(firstSapMeins);
                            }else{
                                //如果无法确认是定量包装，则直接按卖场数量对账
                                marketData.setAcctNum(marketData.getAmtInbox());
                                marketData.setAcctUnit(existSettlementUnit ? settlementUnit : bolUnits.getFirst());
                            }
                        }
                    } else {
                        //同以分组有多个提单单位，但是选择了结算单位
                        //判断是否是定量包装，是定量包装，则用最小包装对账；如果不是，则都转换成基本单位对账(取分组内第一行我司数据的基本计量单位)
                        String targetUnit = isFixedQuanPack ? zbUnit : firstSapMeins;
                        if (StringUtils.isNotEmpty(targetUnit)) {
                            BigDecimal convertedQty = null;
                            //确认是外包装单位，则用最小包装对账
                            AtomicBoolean noMrtlMapping = new AtomicBoolean(false);
                            convertedQty = convertQuantity(
                                    sourceQty,
                                    sourceUnit,
                                    targetUnit,
                                    materialUnitMap.get(materialNo),
                                    noMrtlMapping
                            );
                            // 更新市场数据
                            marketData.setAcctNum(isFixedQuanPack ? NumberUtil.round(convertedQty, 0) : convertedQty);
                            marketData.setAcctUnit(targetUnit);
                        }
                    }
                }
            }
        });

        // 4. 持久化更新后的市场数据
        if (saveData) {
            acrcFormMarketDataService.coverMarketData(marketDataList);
        }

        //处理我司数据
        IAcrcBatchBizLogicService currentProxy = (IAcrcBatchBizLogicService) AopContext.currentProxy();
        currentProxy.handleSapDataAcctByBolUnit(saveData, null, sapDataList, marketDataList);
    }

    /**
     * @MethodName: handleSapDataAcctByBolUnit
     * @Description: 按提单对账处理我司数据
     * @Author: yangmingrui
     * @Date: 2025/6/17 22:15
     * @param: map
     * @param: list
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handleSapDataAcctByBolUnit(boolean saveData, String firstSapMeins, List<AcrcFormSapData> list, List<AcrcFormMarketData> mktList) {
        if (CollUtil.isNotEmpty(list)) {
            List<String> wlList = list.stream().map(AcrcFormSapData::getMrtl).distinct().toList();
            Map<String, MdmSapMaterialHead> matHeadMap = BatchFormUtils.getMatHeadMap(wlList);
            Map<String, List<MdmSapMaterialUnit>> matUnitMap = BatchFormUtils.getMatUnitMap(wlList);
            Map<Integer, Boolean> grpsSettleUnitMap = getGrpSettleUnitMap(mktList);
            for (AcrcFormSapData sapData : list) {
                int groupNo = NumberUtil.nullToZero(sapData.getGroupNo());
                if (StringUtils.isEmpty(firstSapMeins)) {
                    List<AcrcFormSapData> sameGroupList = list.stream().filter(data -> groupNo == NumberUtil.nullToZero(sapData.getGroupNo())).toList();
                    if (CollUtil.isNotEmpty(sameGroupList)) {
                        firstSapMeins = matHeadMap.getOrDefault(sameGroupList.getFirst().getMrtl(), new MdmSapMaterialHead()).getMeins();
                    }
                }
                String mrtl = sapData.getMrtl();
                MdmSapMaterialHead matHead = matHeadMap.get(mrtl);
                List<MdmSapMaterialUnit> unitList = matUnitMap.get(mrtl);
                if (ObjectUtil.isNotNull(matHead) && CollUtil.isNotEmpty(unitList)) {
                    sapData.setFixedQuanPack(matHead.getZbzlx());
                    processSapData(sapData, matHead, firstSapMeins, unitList, grpsSettleUnitMap);
                } else {
                    //没有物料映射关系
                    sapData.setAcctNum(null);
                }
            }
        }
        //保存数据
        if (saveData) {
            acrcFormSapDataService.coverSapData(list);
        }
    }

    private Map<Integer, Boolean> getGrpSettleUnitMap(List<AcrcFormMarketData> mktList){
        if(CollUtil.isEmpty(mktList)){
            return Collections.emptyMap();
        }
        Map<Integer, Boolean> result = new HashMap<>();
        Map<Integer, List<AcrcFormMarketData>> mktGrpMap = mktList.stream().collect(Collectors.groupingBy(AcrcFormMarketData::getGroupNo));
        mktGrpMap.forEach((groupNo, mktGroupData) -> {
            boolean existSettlementUnit = false;
            if(CollUtil.isNotEmpty(mktGroupData) && mktGroupData.stream().allMatch(item -> StringUtils.isNotEmpty(item.getSettlementUnit()))){
                existSettlementUnit = true;
            }
            result.put(groupNo, existSettlementUnit);
        });
        return result;
    }

    /**
     * @MethodName: processSapData
     * @Description: 提单单位对账处理我司数据转换
     * @Author: yangmingrui
     * @Date: 2025/6/18 14:03
     * @param: sapData
     * @param: matHead
     * @param: unitList
     */
    private void processSapData(AcrcFormSapData sapData, MdmSapMaterialHead matHead, String firstSapMeins, List<MdmSapMaterialUnit> unitList, Map<Integer, Boolean> grpsSettleUnitMap) {
        boolean isFixedQuanPack = StringUtils.equals(CommonConstants.YES_FLAG, sapData.getFixedQuanPack());
        String minUnit = matHead.getZbunit();
        if (isFixedQuanPack) {
            //定量包装：对账单位=最小包装单位，双方数量转成最小包装数量
            if (StringUtils.isEmpty(minUnit)) {
                //无最小包装数量，对账数量为空，不能为0
                sapData.setAcctNum(null);
            } else {
                //有最小包装数量，双方对账数量取最小包装数量
                AtomicBoolean noMrtlMapping = new AtomicBoolean(false);
                BigDecimal convertedQty = convertQuantity(
                        sapData.getSalesAmt(), sapData.getSalesUnit(), minUnit, unitList, noMrtlMapping);
                if (noMrtlMapping.get()) {
                    //没有物料映射关系
                    sapData.setAcctNum(null);
                } else {
                    sapData.setAcctNum(NumberUtil.round(convertedQty, 0));
                }
            }
            sapData.setAcctUnit(minUnit);
        } else {
            //非定量包装：对账单位=提单单位，客户对账数量=客户结算数量，我司对账数量=我司提单数量
//            sapData.setAcctUnit(sapData.getSalesUnit());
//            sapData.setAcctNum(sapData.getSalesAmt());

            //判断客户结算单位是否有值
            boolean existSettleUnit = grpsSettleUnitMap.get(sapData.getGroupNo());
            if (existSettleUnit) {
                BigDecimal convertedQty = null;
                if (StringUtils.isNotEmpty(firstSapMeins) && StringUtils.isNotEmpty(sapData.getSalesUnit())) {
                    AtomicBoolean noMrtlMapping = new AtomicBoolean(false);
                    convertedQty = convertQuantity(
                            sapData.getSalesAmt(),
                            sapData.getSalesUnit(),
                            firstSapMeins,
                            unitList,
                            noMrtlMapping
                    );
                }
                // 更新市场数据
                sapData.setAcctNum(convertedQty);
                sapData.setAcctUnit(firstSapMeins);
            }else{
                sapData.setAcctUnit(sapData.getSalesUnit());
                sapData.setAcctNum(sapData.getSalesAmt());
            }
        }
    }

    /**
     * @MethodName: determineSourceUnit
     * @Description: 确定卖场对账单位转化的原单位
     * @Author: yangmingrui
     * @Date: 2025/6/3 10:38
     * @param: bolUnits
     * @param: settlementUnit
     * @return: java.lang.String
     */
    private String determineSourceUnit(List<String> bolUnits, String settlementUnit) {
        //如果提单单位唯一，则取提单单位
        if (CollUtil.size(bolUnits) == 1) {
            return bolUnits.getFirst();
        }
        //提单单位不唯一的时候，判断结算单位是否有值，有值则取结算单位
        return StringUtils.isNotEmpty(settlementUnit) ? settlementUnit : null;
    }

    /**
     * @MethodName: convertQuantity
     * @Description: 根据原单位和目标单位转换卖场数据对账数量
     * @Author: yangmingrui
     * @Date: 2025/6/3 10:41
     * @param: sourceQty 原数量
     * @param: sourceUnit 原单位
     * @param: targetUnit 目标单位
     * @param: conversionRules 物料单位转换系数
     * @return: java.math.BigDecimal
     */
    private BigDecimal convertQuantity(BigDecimal sourceQty, String sourceUnit, String targetUnit,
                                       List<MdmSapMaterialUnit> conversionRules, AtomicBoolean noMrtlMapping) {
        if (StringUtils.equals(sourceUnit, targetUnit)) {
            return sourceQty;
        }

        MdmSapMaterialUnit sourceRule = conversionRules.stream()
                .filter(r -> StringUtils.equalsIgnoreCase(r.getMeinh(), sourceUnit))
                .findFirst()
                .orElse(null);

        MdmSapMaterialUnit targetRule = conversionRules.stream()
                .filter(r -> StringUtils.equalsIgnoreCase(r.getMeinh(), targetUnit))
                .findFirst()
                .orElse(null);

        if (sourceRule == null || targetRule == null) {
            noMrtlMapping.set(true);
            return BigDecimal.ZERO;
        }

        BigDecimal umrez1 = NumberUtil.toBigDecimal(StringUtils.trim(sourceRule.getUmrez()));
        BigDecimal umren1 = NumberUtil.toBigDecimal(StringUtils.trim(sourceRule.getUmren()));
        BigDecimal umrez2 = NumberUtil.toBigDecimal(StringUtils.trim(targetRule.getUmrez()));
        BigDecimal umren2 = NumberUtil.toBigDecimal(StringUtils.trim(targetRule.getUmren()));

        BigDecimal numerator = NumberUtil.mul(sourceQty, umrez1, umren2);
        BigDecimal denominator = NumberUtil.mul(umren1, umrez2);

        if (!NumberUtil.equals(denominator, BigDecimal.ZERO)) {
            return NumberUtil.div(numerator, denominator, 4, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }

    /**
     * @MethodName: refreshInvoiceInfo
     * @Description: 刷新发票信息
     * @Author: yangmingrui
     * @Date: 2024/5/5 16:49
     * @param: sapList
     */
    private void refreshInvoiceInfo(List<AcrcFormSapData> sapList) {
        if (CollUtil.isEmpty(sapList)) return;

        // 初始化辅助数据
        String batchNo = sapList.getFirst().getBatchNo();
        Map<Integer, String> groupNoMap = new HashMap<>();
        List<AcrcFormSapData> deleList = new ArrayList<>();
        List<AcrcFormSapData> needRefreshList = sapList.stream()
                .filter(sap -> StringUtils.isEmpty(sap.getSysInvoice()))
                .collect(Collectors.toList());

        // 无需要刷新的数据时直接返回
        if (CollUtil.isEmpty(needRefreshList)) {
            return;
        }

        // 步骤1: 获取发票信息
        List<MdmSapInvoiceItem> ivItemList = getInvoiceItems(needRefreshList);
        if (CollUtil.isEmpty(ivItemList)) {
            return;
        }

        // 步骤2: 获取发票抬头并刷新数据
        Map<String, MdmSapInvoiceHead> ivHeadMap = getInvoiceHeads(ivItemList);
        refreshSapData(needRefreshList, ivItemList, ivHeadMap, deleList, groupNoMap);

        // 步骤3: 处理业务数据
        processBusinessData(sapList, deleList, groupNoMap, batchNo);
    }

    private List<MdmSapInvoiceItem> getInvoiceItems(List<AcrcFormSapData> needRefreshList) {
        // 构建查询参数
        List<MdmSapDelvoItem> delvoItemList = needRefreshList.stream().map(sap -> {
            MdmSapDelvoItem item = new MdmSapDelvoItem();
            item.setCharg(sap.getBolNo());
            item.setPosnr(sap.getBolItemNo());
            return item;
        }).collect(Collectors.toList());

        // 获取发票行项目
        R<List<MdmSapInvoiceItem>> ivResult = remoteMdmSapInvoiceService.getInvoiceItemByDelvo(
                delvoItemList, SecurityConstants.INNER);

        return (ivResult.getCode() == HttpStatus.SUCCESS) ? ivResult.getData() : Collections.emptyList();
    }

    private Map<String, MdmSapInvoiceHead> getInvoiceHeads(List<MdmSapInvoiceItem> ivItemList) {
        List<String> bolList = ivItemList.stream()
                .map(MdmSapInvoiceItem::getVgbel)
                .distinct()
                .collect(Collectors.toList());

        R<List<MdmSapInvoiceHead>> headResult = remoteMdmSapInvoiceService.getSapInvoiceStatusByBolNo(
                bolList, SecurityConstants.INNER);

        if (headResult.getCode() != HttpStatus.SUCCESS || CollUtil.isEmpty(headResult.getData())) {
            return Collections.emptyMap();
        }

        return headResult.getData().stream()
                .collect(Collectors.toMap(MdmSapInvoiceHead::getVbeln, Function.identity()));
    }

    private void refreshSapData(List<AcrcFormSapData> refreshList,
                                List<MdmSapInvoiceItem> ivItemList,
                                Map<String, MdmSapInvoiceHead> ivHeadMap,
                                List<AcrcFormSapData> deleList,
                                Map<Integer, String> groupNoMap) {
        // 创建快速查找映射
        Map<String, MdmSapInvoiceItem> itemMap = ivItemList.stream()
                .collect(Collectors.toMap(
                        item -> item.getVgbel() + "|" + item.getVgpos(),
                        Function.identity(),
                        (existing, replacement) -> existing // 如果有重复键，保留现有值
                ));

        for (AcrcFormSapData sap : refreshList) {
            String key = sap.getBolNo() + "|" + sap.getBolItemNo();
            MdmSapInvoiceItem ivItem = itemMap.get(key);
            if (ivItem == null) continue;

            MdmSapInvoiceHead ivHead = ivHeadMap.getOrDefault(ivItem.getInvoice(), new MdmSapInvoiceHead());

            // 填充基础发票信息
            sap.setSysInvoice(ivItem.getInvoice());
            sap.setInvoiceItem(ivItem.getPosnr());
            sap.setCrcy(ivHead.getWaerk());
            sap.setCrcyTxt(ivHead.getWaerk());
            sap.setInvoiceDate(ivHead.getFkdat());
            sap.setInvoiceType(ivHead.getFkart());
            sap.setInvoicedNum(ivItem.getFkimg());
            sap.setZdfDate(ivHead.getFkdat());

            // 金额计算
            BigDecimal kzwi1 = NumberUtil.nullToZero(ivItem.getKzwi1());
            BigDecimal kzwi2 = NumberUtil.nullToZero(ivItem.getKzwi2());
            sap.setPriceAftDisc(kzwi1);
            sap.setPriceAftDiscExtax(kzwi1.subtract(kzwi2));

            // 折扣金额计算
            BigDecimal priceAftDisc = NumberUtil.nullToZero(sap.getPriceAftDisc());
            BigDecimal priceAftDiscExtax = NumberUtil.nullToZero(sap.getPriceAftDiscExtax());
            BigDecimal discountAmount = NumberUtil.nullToZero(sap.getDiscountAmount()).abs();
            BigDecimal divisor = BigDecimal.ONE.subtract(
                    NumberUtil.nullToZero(sap.getSapDeductPoint())
                            .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP).abs()
            );

            // 折前金额计算
            if (divisor.compareTo(BigDecimal.ZERO) != 0) {
                sap.setPriceBefDisc(priceAftDisc.add(discountAmount).divide(divisor, 4, RoundingMode.HALF_UP));
                sap.setPriceBefDiscExtax(priceAftDiscExtax.add(discountAmount).divide(divisor, 4, RoundingMode.HALF_UP));
            }

            // 单价计算
            BigDecimal invoicedNum = NumberUtil.nullToZero(sap.getInvoicedNum());
            if (invoicedNum.compareTo(BigDecimal.ZERO) != 0 && divisor.compareTo(BigDecimal.ZERO) != 0) {
                BigDecimal unitPrice = priceAftDisc.divide(invoicedNum.multiply(divisor), 4, RoundingMode.HALF_UP);
                sap.setUnitPrice(unitPrice);
            }

            // 处理退货
            List<MasterData> negFlagList = acrcMdmService.loadDictData(AcrcConstant.NEG_NUM_FLAG);
            if (BatchFormUtils.isNegativeNum(sap.getInvoiceType(), negFlagList)) {
                // 对数值字段取反
                sap.setSalesAmt(NumberUtil.nullToZero(sap.getSalesAmt()).negate());
                sap.setPriceAftDisc(NumberUtil.nullToZero(sap.getPriceAftDisc()).negate());
                sap.setPriceAftDiscExtax(NumberUtil.nullToZero(sap.getPriceAftDiscExtax()).negate());
                sap.setPriceBefDisc(NumberUtil.nullToZero(sap.getPriceBefDisc()).negate());
                sap.setPriceBefDiscExtax(NumberUtil.nullToZero(sap.getPriceBefDiscExtax()).negate());
                sap.setTonAmt(NumberUtil.nullToZero(sap.getTonAmt()).negate());
                sap.setZdfNum(NumberUtil.nullToZero(sap.getZdfNum()).negate());
                sap.setInvoicedNum(NumberUtil.nullToZero(sap.getInvoicedNum()).negate());
                sap.setBoxNum(NumberUtil.nullToZero(sap.getBoxNum()).negate());
                sap.setTonNum(NumberUtil.nullToZero(sap.getTonNum()).negate());
                sap.setMinUnitNum(NumberUtil.nullToZero(sap.getMinUnitNum()).negate());
                sap.setBolUnitNum(NumberUtil.nullToZero(sap.getBolUnitNum()).negate());
            }

            // 检查是否为零金额需要删除
            if (BatchFormUtils.sapZeroAmount(sap)) {
                deleList.add(sap);
                groupNoMap.put(sap.getGroupNo(), StringUtils.EMPTY);
            }
        }
    }

    private void processBusinessData(List<AcrcFormSapData> sapList,
                                     List<AcrcFormSapData> deleList,
                                     Map<Integer, String> groupNoMap,
                                     String batchNo) {
        // 保存数据
        acrcFormSapDataService.coverSapData(sapList);

        // 处理拆分记录
        List<AcrcFormSapData> splitList = sapList.stream()
                .filter(obj -> obj.getId() == null && NumberUtil.nullToZero(obj.getIsSplit()) == 1)
                .collect(Collectors.toList());

        AcrcFormSapData firstSap = sapList.get(0);
        AcrcFormBatchHead head = new AcrcFormBatchHead();
        head.setSalesOrg(firstSap.getSalesOrg());
        head.setCust(firstSap.getSaleTo());
        head.setBu(firstSap.getBu());

        BatchFormUtils batchFormUtils = new BatchFormUtils();
        batchFormUtils.disposeAcctAndSplitRecord(true, head, sapList, splitList);

        // 删除操作
        if (CollUtil.isNotEmpty(deleList)) {
            List<AcrcFormSapData> splitDeleList = deleList.stream()
                    .filter(obj -> NumberUtil.nullToZero(obj.getIsSplit()) == 1)
                    .collect(Collectors.toList());

            boolean rs = acrcFormSapDataService.removeBatchByIds(deleList);
            batchFormUtils.disposeAcctAndSplitRecord(false, head, deleList, splitDeleList);

            // 日志记录
            String msg = "删除我司数据" + deleList.size() + "条," + (rs ? "成功" : "失败");
            String msgType = rs ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
            BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_WRITE_OFF_SAP, msg, msgType);

            // 更新关联数据状态
            if (!groupNoMap.isEmpty()) {
                updateMktDataAftWriteOff(batchNo, groupNoMap);
                updateSapDataAftWriteOff(batchNo, groupNoMap);
            }
        }
    }

    /**
     * @MethodName: refreshZdfInfo
     * @Description: 刷新对账批次我方数据重做ZDF的
     * @Author: yangmingrui
     * @Date: 2024/5/5 16:52
     * @param: sapList
     */
    private void refreshZdfInfo(AcrcFormBatchHead batchHead, List<AcrcFormSapData> sapList) {
        //针对sapList中的提单判断是否有调整提单
        List<AcrcFormSapData> updateList = new ArrayList<>();
        List<AcrcRecordDelvo> recordsList = new ArrayList<>();
        //将批次中的我司数据按提单号+系统发票行项目号分组
        Map<String, List<AcrcFormSapData>> originSapMap = sapList.stream().collect(
                Collectors.groupingBy(x -> x.getBolNo() + AcrcConstant.STR_CONNECTOR + x.getInvoiceItem()));
        if (CollUtil.isNotEmpty(originSapMap)) {
            //查询最新的待对账数据，调整单会在待对账数据中
            String salesOrg = batchHead.getSalesOrg();
            String cust = batchHead.getCust();
            String bu = batchHead.getBu();
            String batchNo = batchHead.getBatchNo();
            String bukrs = batchHead.getCpyToSo();
            BaseBatchVO filter = new BaseBatchVO();
            filter.setBatchNo(batchNo);
            filter.setSalesOrg(salesOrg);
            filter.setCust(cust);
            filter.setBu(bu);
            filter.setBukrs(bukrs);
            List<AcrcFormSapData> basisSapList = acrcFormSapDataService.querySapBasisData(filter);
            if (CollUtil.isNotEmpty(basisSapList)) {
                //公司类型
                int gsType = BatchFormUtils.getGsType(bukrs);
                //过滤出调整提单数据
                List<AcrcFormSapData> tzList = basisSapList.stream().filter(obj ->
                        BatchFormUtils.isZdfDelvo(obj.getOrderType()) || BatchFormUtils.isOverDelivery(obj.getOrderType())).toList();
                //开始处理调整单
                if (CollUtil.isNotEmpty(tzList)) {
                    for (AcrcFormSapData sap : tzList) {
                        boolean isZdfDelvo = BatchFormUtils.isZdfDelvo(sap.getOrderType());
                        boolean isOverDelivery = BatchFormUtils.isOverDelivery(sap.getOrderType());
                        //找出原提单信息:调整提单的charg字段等于原提单提单号，调整提单的系统发票行项目号等于原提单的系统发票行项目号
                        String originKey = sap.getCharg() + AcrcConstant.STR_CONNECTOR + sap.getInvoiceItem();
                        //找出原提单对应的我司数据
                        if (originSapMap.containsKey(originKey)) {
                            List<AcrcFormSapData> originSapList = originSapMap.get(originKey);
                            if (CollUtil.isNotEmpty(originSapList)) {
                                AcrcFormSapData originSap = originSapList.getFirst();
                                if (ObjectUtil.isNotNull(originSap)) {
                                    String bolNo = sap.getBolNo();
                                    String bolItem = sap.getBolItemNo();
                                    //原提单的金额数量需要加上调整单的金额数量
                                    BigDecimal salesAmt = NumberUtil.nullToZero(sap.getSalesAmt());
                                    BigDecimal priceAftDisc = NumberUtil.nullToZero(sap.getPriceAftDisc());
                                    BigDecimal priceAftDiscExtax = NumberUtil.nullToZero(sap.getPriceAftDiscExtax());
                                    BigDecimal pricebefDisc = NumberUtil.nullToZero(sap.getPriceBefDisc());
                                    BigDecimal pricebefDiscExtax = NumberUtil.nullToZero(sap.getPriceBefDiscExtax());
                                    BigDecimal tonAmt = NumberUtil.nullToZero(sap.getTonAmt());
                                    BigDecimal zdfNum = NumberUtil.nullToZero(sap.getZdfNum());
                                    BigDecimal invoicedNum = NumberUtil.nullToZero(sap.getInvoicedNum());
                                    BigDecimal boxNum = NumberUtil.nullToZero(sap.getBoxNum());
                                    BigDecimal tonNum = NumberUtil.nullToZero(sap.getTonNum());
                                    BigDecimal minUnitNum = NumberUtil.nullToZero(sap.getMinUnitNum());
                                    BigDecimal bolUnitNum = NumberUtil.nullToZero(sap.getBolUnitNum());
                                    //原提单处理,金额数量加上调整提单的
                                    originSap.setSalesAmt(NumberUtil.nullToZero(originSap.getSalesAmt()).add(salesAmt));
                                    originSap.setPriceAftDisc(NumberUtil.nullToZero(originSap.getPriceAftDisc()).add(priceAftDisc));
                                    originSap.setPriceAftDiscExtax(NumberUtil.nullToZero(originSap.getPriceAftDiscExtax()).add(priceAftDiscExtax));
                                    originSap.setPriceBefDisc(NumberUtil.nullToZero(originSap.getPriceBefDisc()).add(pricebefDisc));
                                    originSap.setPriceBefDiscExtax(NumberUtil.nullToZero(originSap.getPriceBefDiscExtax()).add(pricebefDiscExtax));
                                    originSap.setTonAmt(NumberUtil.nullToZero(originSap.getTonAmt()).add(tonAmt));
                                    originSap.setZdfNum(NumberUtil.nullToZero(originSap.getZdfNum()).add(zdfNum));
                                    originSap.setInvoicedNum(NumberUtil.nullToZero(originSap.getInvoicedNum()).add(invoicedNum));
                                    originSap.setBoxNum(NumberUtil.nullToZero(originSap.getBoxNum()).add(boxNum));
                                    originSap.setTonNum(NumberUtil.nullToZero(originSap.getTonNum()).add(tonNum));
                                    originSap.setMinUnitNum(NumberUtil.nullToZero(originSap.getMinUnitNum()).add(minUnitNum));
                                    originSap.setBolUnitNum(NumberUtil.nullToZero(originSap.getBolUnitNum()).add(bolUnitNum));
                                    //记录调整单提单号
                                    originSap.setZdfBolNo(bolNo);
                                    originSap.setZdfBolItemNo(bolItem);
//                                    //需要保存原始调整单的系统发票信息
//                                    originSap.setRefSysInvoice(sap.getSysInvoice());
//                                    originSap.setRefInvoiceItem(sap.getInvoiceItem());
                                    //标记是有调整单的提单
                                    if (isZdfDelvo) {
                                        originSap.setDataTypeFlag(AcrcConstant.DATA_TYPE_FLAG_TZ);
                                    }
                                    if (isOverDelivery) {
                                        originSap.setDataTypeFlag(AcrcConstant.DATA_TYPE_FLAG_OD);
                                    }
                                    updateList.add(originSap);
                                    //刷新到的调整单信息也要加入对账记录表中
                                    AcrcRecordDelvo record = new AcrcRecordDelvo();
                                    record.setVbeln(bolNo);
                                    record.setPosnr(bolItem);
                                    record.setBatchNo(originSap.getBatchNo());
                                    recordsList.add(record);
                                }
                            }
                        }
                    }
                }
            }
            //更新数据
            if (CollUtil.isNotEmpty(updateList)) {
                acrcFormSapDataService.coverSapData(updateList);
            }
            //处理对账记录
            if (CollUtil.isNotEmpty(recordsList)) {
                RemoteMdmSapDelvoService remoteMdmSapDelvoService = SpringUtils.getBean(RemoteMdmSapDelvoService.class);
                remoteMdmSapDelvoService.saveRecord(recordsList, SecurityConstants.INNER);
                //记录日志
                String msg = JSONUtil.toJsonStr(recordsList);
                BatchFormUtils.saveAcctLog(batchHead, null, AcrcConstant.LOG_OP_TYPE_SAVE_ACCT_RECORD, msg, AcrcConstant.MSG_TYPE_INFO);
            }
        }
    }

    /**
     * @MethodName: withdrawMarkDeleData
     * @Description: 恢复标记删除的卖场数据
     * @Author: yangmingrui
     * @Date: 2024/9/27 15:13
     */
    @Override
    public void withdrawMarkDeleData() throws Exception {
        /*
         * 如果对账基础数据表中，已经标记删除的数据如果取消了删除标记，则标记删除的数据需要恢复
         * 1、需要判断时间，商联更新时间必须是在标记删除时间之后；
         * 2、要恢复的数据，如果有对账批次号的，还要判断对账批次是否存在：
         * 2.1、对账批次号不存在，则恢复至待对账；
         * 2.2、如果对账批次号存在，则需要视对账批次状态确定：对账完成的不能恢复，对账中的直接恢复到未匹配；
         */
        try {
            List<AcrcFormMarketDataDele> markDeleList = acrcFormMarketDataDeleService.queryDataFromMaster(
                    null, AcrcConstant.ACCT_DATA_SOURCE_DELETED);
            if (CollUtil.isNotEmpty(markDeleList)) {
                //获取批次信息
                List<String> batchNoList = markDeleList.stream().map(AcrcFormMarketDataDele::getBatchNo)
                        .filter(StringUtil::isNotEmpty).distinct().toList();
                Map<String, AcrcFormBatchHead> headMap = new HashMap<>();
                if (CollUtil.isNotEmpty(batchNoList)) {
                    List<AcrcFormBatchHead> headList = acrcFormBatchHeadService.queryHeadByList(batchNoList);
                    headMap = headList.stream().collect(Collectors.toMap(
                            AcrcFormBatchHead::getBatchNo,
                            obj -> obj,
                            (existing, replacement) -> existing));
                }
                //待恢复数据
                List<AcrcFormMarketDataDele> restoreList = new ArrayList<>();
                //待恢复至指定批次的数据
                List<AcrcFormMarketDataDele> restoreBatchList = new ArrayList<>();
                //无法处理需要生成通知对账流程由共享处理的数据
                List<AcrcFormMarketDataDele> noticeAcctList = new ArrayList<>();
                //处理收退货数据
                withdrawStMarkDeleData(markDeleList, headMap, restoreList, restoreBatchList, noticeAcctList);
                //处理折让费用信息
                withdrawZrMarkDeleData(markDeleList, headMap, restoreList, restoreBatchList, noticeAcctList);

                //处理待恢复数据
                if (CollUtil.isNotEmpty(restoreList)) {
                    //删除标记删除数据，恢复至待对账
                    acrcFormMarketDataDeleService.removeBatchByIds(restoreList);
                    List<AcrcFormMarketData> uuidList = new ArrayList<>();
                    for (AcrcFormMarketDataDele bean : restoreList) {
                        AcrcFormMarketData uuidBean = new AcrcFormMarketData();
                        uuidBean.setSlNo(bean.getSlNo());
                        uuidList.add(uuidBean);
                    }
                    acrcCustDataService.updateCustDataAcctFlag(true, uuidList);
                }

                //处理待恢复至指定批次的数据
                if (CollUtil.isNotEmpty(restoreBatchList)) {
                    //数据恢复到对应的批次
                    List<AcrcFormMarketData> mktList = BatchFormUtils.changeToMarketData(restoreBatchList);
                    acrcFormMarketDataService.coverMarketData(mktList);
                    //删除标记删除数据，恢复至待对账
                    acrcFormMarketDataDeleService.removeBatchByIds(restoreBatchList);
                    //不需要处理商联表对账标记，标记删除的也是已对账
                }

                //无法处理的数据需要生成通知对账流程由共享处理
                if (CollUtil.isNotEmpty(noticeAcctList)) {
                    //TODO
                }
            }
        } catch (Exception e) {
            log.error("恢复标记删除客户数据异常，异常信息：{}", e.getMessage());
            throw e;
        }
    }

    @Override
    public boolean batchMatch(BatchMatchParamVO params) {
        try {
            if (ObjectUtil.isNotEmpty(params)) {
                //对账批次号
                String batchNo = params.getBatchNo();
                //是否从主库查询
                boolean fromMaster = params.isFromMaster();
                //提示消息
                List<String> msgList = params.getMsgList();
                //是否要抓取我司未对账数据
                boolean fetchSapData = params.isFetchSapData();
                //刷新匹配新加入对账批次的我司数据
                List<AcrcFormSapData> initiateSapList = params.getInitiateSapList();
                if (StringUtil.isNotEmpty(batchNo)) {
                    IAcrcBatchBizLogicService currentProxy = (IAcrcBatchBizLogicService) AopContext.currentProxy();
                    currentProxy.matchDataByBatchNo(batchNo, msgList, fetchSapData, initiateSapList, null, params.isJobTrigger());
                    //触发子流程
                    BatchFormUtils.triggerSubProcess(batchNo, fromMaster, msgList);
                    //匹配完成直接提交金税开票，方法内部会自动判断满足条件的会自动提交金税开票
                    acrcSapWsService.submitToInvoice(batchNo, fromMaster, msgList);
                    //触发通知开票流程
                    BatchFormUtils.triggerNoticeInvoiceProc(batchNo, msgList, fromMaster);
                }
            }
        } catch (Exception e) {
            log.error("对账批次匹配逻辑处理异常，参数：{},异常信息：{}", params, e.getMessage());
            return false;
        }
        return true;
    }

    @Override
    public boolean invalidInProcessProc(String batchNo) {
        //如果有审批中的流程，需要作废
        if (StringUtil.isNotEmpty(batchNo)) {
            List<CommCcpHead> commHeadList = BatchFormUtils.getInProcessProc(batchNo);
            if (CollUtil.isNotEmpty(commHeadList)) {
                for (CommCcpHead head : commHeadList) {
                    acrcBatchFormService.cancelProcessHandle(head.getBusinessId());
                }
            }
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveBatchFormWithMergeData(AcrcBatchForm batchForm) throws Exception {
        acrcBatchFormService.saveBatchForm(batchForm);
        //对账数据保存成功后，才可以保存票折合并数据对应关系
        String batchNo = BatchFormUtils.getBatchNo(batchForm);
        List<BillMergeDataDTO> billMergeData = batchForm.getBillMergeData();
        acrcBatchFormService.saveBillMergeData(batchNo, billMergeData);
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public RuleResultMsg mergeAcct(MergeAcctDataVO mergeAcctDataVO) throws Exception {
        RuleResultMsg rsMsg = new RuleResultMsg();
        rsMsg.setEmType(CommonConstants.SUCCESS);
        /*
         * 合并对账处理逻辑：
         * 2、前端勾选确定后，校验勾选的对账批次是否已存在其他流程（包括价差流程、票折流程、实销实补流程），审批中，审批完成均不能校验通过，作废的可以；
         * 2.1若已存在其他流程，则不允许合并，报错提示：当前批次存在XX流程，不允许合并
         * 2.2若不存在其他流程，则将被勾选的对账批次中的数据加入到本次对账批次中
         * 2.2.1被勾选数据的对账批次号覆盖为本流程对账批次号，原量差流程及对账批次号作废
         * 2,2.2被勾选数据无法匹配流程的未匹配、未开系统票、已匹配、已取消页签数据与本流程中的数据合并
         * 2.2.3被勾选数据合并时无法匹配流程中人工匹配的数据保留匹配关系
         * 合并对账的批次记录合并对账标识，用于通知开票流程
         * 对账规则按照当前批次的规则继续处理，其他被合并的批次，批次号都需要更新，包括已取消的；已匹配的数据不做处理，仍保持已匹配状态
         * 合并的批次号需要保存
         */
        String checkStr = checkMergeAcct(mergeAcctDataVO);
        if (StringUtils.isNotEmpty(checkStr)) {
            rsMsg.setEmType(CommonConstants.FAIL);
            rsMsg.setEmMsg(checkStr);
            return rsMsg;
        }

        String batchNo = mergeAcctDataVO.getBatchNo();
        String businessId = mergeAcctDataVO.getBusinessId();
        List<String> mergeList = mergeAcctDataVO.getMergeList();
        String mergeBatchNoStr = String.join(AcrcRuleConstant.DELIMITER, mergeList);
        for (String mergeBatchNo : mergeList) {
            //替换批次号
            acrcBatchFormService.replaceBatchForm(batchNo, mergeBatchNo);
            //结束审批中的流程
            IAcrcBatchBizLogicService bizLogicService = (IAcrcBatchBizLogicService) AopContext.currentProxy();
            bizLogicService.invalidInProcessProc(mergeBatchNo);
        }

        //更新合并对账批次号
        AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHeadFromMaster(batchNo);
        if (ObjectUtil.isNotEmpty(head)) {
            head.setMergeBatchNo(mergeBatchNoStr);
            List<AcrcFormBatchHead> headList = new ArrayList<>();
            headList.add(head);

            acrcFormBatchHeadService.coverBatchHeadData(headList);
        }
        rsMsg.setEmMsg("合并对账成功！");
        //记录日志
        BatchFormUtils.saveAcctLog(
                batchNo, businessId,
                AcrcConstant.LOG_OP_TYPE_MERGE_ACCT,
                mergeBatchNoStr, AcrcConstant.MSG_TYPE_INFO);

        return rsMsg;
    }

    /**
     * @MethodName: checkMergeAcct
     * @Description: 校验合并对账数据
     * @Author: yangmingrui
     * @Date: 2025/5/14 21:46
     * @param: mergeAcctDataVO
     * @return: java.lang.String
     */
    private String checkMergeAcct(MergeAcctDataVO mergeAcctDataVO) {
        StringBuilder sbd = new StringBuilder();
        if (ObjectUtil.isEmpty(mergeAcctDataVO) || StringUtils.isEmpty(mergeAcctDataVO.getBatchNo())
                || CollUtil.isEmpty(mergeAcctDataVO.getMergeList())) {
            return "合并对账数据不能为空";
        }
        List<String> batchNoList = mergeAcctDataVO.getMergeList();
        for (String batchNo : batchNoList) {
            String checkStr = MatchUtil.validMergeAcct(batchNo);
            if (StringUtils.isNotEmpty(checkStr)) {
                sbd.append("批次").append(batchNo).append("存在").append(checkStr).append(",不允许合并;");
            }
        }

        return sbd.toString();
    }

    /**
     * @MethodName: withdrawStMarkDeleData
     * @Description: 恢复标记删除的卖场数据-收退货结算单
     * @Author: yangmingrui
     * @Date: 2024/10/8 11:46
     * @param: list 待处理数据
     * @param: headMap 对账批次抬头信息
     * @param: restoreList 待恢复数据
     * @param: restoreBatchList 待恢复至具体批次的数据
     * @return: void
     */
    private void withdrawStMarkDeleData(List<AcrcFormMarketDataDele> list, Map<String, AcrcFormBatchHead> headMap,
                                        List<AcrcFormMarketDataDele> restoreList, List<AcrcFormMarketDataDele> restoreBatchList,
                                        List<AcrcFormMarketDataDele> noticeAcctList) {
        List<AcrcFormMarketDataDele> stMktList = list.stream().filter(
                obj -> AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(obj.getSlDataType())).toList();
        if (CollUtil.isNotEmpty(stMktList)) {
            List<String> uuidList = stMktList.stream().map(AcrcFormMarketDataDele::getSlNo).toList();
            List<AcrcFormSettlementData> stList = settlementDataService.getListByUuid(uuidList);
            if (CollUtil.isNotEmpty(stList)) {
                //如果删除标记不是N，并且商联表的更新时间在标记删除时间之后，则恢复数据，还要判断对应的批次是否存在
                Map<String, AcrcFormSettlementData> stMap = stList.stream().collect(Collectors.toMap(
                        AcrcFormSettlementData::getUuid,
                        obj -> obj,
                        (existing, replacement) -> existing));
                //开始处理数据
                for (AcrcFormMarketDataDele markDele : stMktList) {
                    String slNo = markDele.getSlNo();
                    String batchNo = markDele.getBatchNo();
                    Date pageLoadingTime = markDele.getPageLoadingTime();
                    Date deleTime = markDele.getCreateTime();
                    Date judgeTime = null != pageLoadingTime ? pageLoadingTime : deleTime;
                    AcrcFormSettlementData stBean = stMap.get(slNo);
                    String deleFlag = stBean.getDele();
                    Date updateTime = stBean.getUpdateTime();
                    String sourceType = markDele.getSourceType();
                    String voucherType = markDele.getVoucherType();
                    //判断商联删除标记不是Y,并且商联更新时间在标记删除时间之后
                    if (!updateTime.before(judgeTime) && !StacConstant.COMM_RESULT_Y.equals(deleFlag)) {
                        if (headMap.containsKey(batchNo)) {
                            /*
                             * 恢复逻辑：
                             * 1、检查被删除数据记录的原批次号是否存在，若存在
                             * 2、对账状态不是对账中：触发通知对账流程给共享（新流程场景待补充，由共享人工判断应如何处理）
                             * 3、对账状态是对账中
                             *   3.1、检查原数据是不是在审批中的单据中，且状态是已取消待更新，是则直接更新
                             *   3.2、若3.1判断为否，判断是否有审批中的单据，若没有则直接加入批次，若有：
                             *      3.2.1、对账中-量差：直接恢复（弹窗、倒计时结束后自动更新）；
                             *      3.2.2、对账中-非量差：触发通知对账流程给共享（新流程场景待补充，由共享人工判断应如何处理）
                             */
                            Integer isSubmit = headMap.get(batchNo).getIsSubmit();
                            if (0 == NumberUtil.nullToZero(isSubmit)) {
                                List<String> excludeList = new ArrayList<>();
                                excludeList.add(AcrcProcTypeEnum.AR0801.getProcType());
                                boolean subProcFinished = BatchFormUtils.isBatchSubProcFinished(batchNo, excludeList);
                                //判断是否有审批中的子流程
                                if (subProcFinished) {
                                    restoreBatchList.add(markDele);
                                } else {
                                    if (AcrcConstant.SETTLEMENT_TYPE_ASRC.equals(voucherType)
                                            && BatchFormUtils.hasInProcFlow(batchNo, AcrcProcTypeEnum.AR06.getProcType())) {
                                        //触发通知对账流程
                                        noticeAcctList.add(markDele);
                                    } else if (!AcrcConstant.SETTLEMENT_TYPE_ASRC.equals(voucherType)
                                            && BatchFormUtils.hasInProcFlow(batchNo, AcrcConstant.BUSINESS_TYPE_MATCH)) {
                                        restoreBatchList.add(markDele);
                                    } else {
                                        //触发通知对账流程
                                        noticeAcctList.add(markDele);
                                    }
                                }
                            } else {
                                //触发通知对账流程
                                noticeAcctList.add(markDele);
                            }
                        } else {
                            //触发通知对账流程
                            noticeAcctList.add(markDele);
                        }
                    }
                }
            }
        }
    }

    /**
     * @MethodName: withdrawZrMarkDeleData
     * @Description: 恢复标记删除的卖场数据-折让费用
     * @Author: yangmingrui
     * @Date: 2024-10-8 11:47
     * @param: list 待处理数据
     * @param: headMap 对账批次抬头信息
     * @param: restoreList 待恢复数据
     * @param: restoreBatchList 待恢复至具体批次的数据
     */
    private void withdrawZrMarkDeleData(List<AcrcFormMarketDataDele> list, Map<String, AcrcFormBatchHead> headMap,
                                        List<AcrcFormMarketDataDele> restoreList, List<AcrcFormMarketDataDele> restoreBatchList,
                                        List<AcrcFormMarketDataDele> noticeAcctList) {
        List<AcrcFormMarketDataDele> zrMktList = list.stream().filter(
                obj -> AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(obj.getSlDataType())).toList();
        if (CollUtil.isNotEmpty(zrMktList)) {
            List<String> uuidList = zrMktList.stream().map(AcrcFormMarketDataDele::getSlNo).toList();
            List<AcrcFormDiscountFee> zrList = discountFeeService.getListByUuid(uuidList);
            if (CollUtil.isNotEmpty(zrList)) {
                //如果删除标记不是N，并且商联表的更新时间在标记删除时间之后，则恢复数据，还要判断对应的批次是否存在
                Map<String, AcrcFormDiscountFee> zrMap = zrList.stream().collect(Collectors.toMap(
                        AcrcFormDiscountFee::getUuid,
                        obj -> obj,
                        (existing, replacement) -> existing));
                //开始处理数据
                for (AcrcFormMarketDataDele markDele : zrMktList) {
                    String slNo = markDele.getSlNo();
                    String batchNo = markDele.getBatchNo();
                    Date pageLoadingTime = markDele.getPageLoadingTime();
                    Date deleTime = markDele.getCreateTime();
                    Date judgeTime = null != pageLoadingTime ? pageLoadingTime : deleTime;
                    AcrcFormDiscountFee zrBean = zrMap.get(slNo);
                    String deleFlag = zrBean.getDele();
                    Date updateTime = zrBean.getUpdateTime();
                    String sourceType = markDele.getSourceType();
                    //判断商联删除标记不是Y,并且商联更新时间在标记删除时间之后
                    if (!updateTime.before(judgeTime) && !StacConstant.COMM_RESULT_Y.equals(deleFlag)) {
                        if (headMap.containsKey(batchNo)) {
                            /*
                             * 恢复逻辑：
                             * 1、检查被删除数据记录的原批次号是否存在，若存在
                             * 2、对账状态不是对账中：触发通知对账流程给共享（新流程场景待补充，由共享人工判断应如何处理）
                             * 3、对账状态是对账中
                             *   3.1、检查原数据是不是在审批中的单据中，且状态是已取消待更新，是则直接更新
                             *   3.2、若3.1判断为否，判断是否有审批中的单据，若没有则直接加入批次，若有：
                             *      3.2.1、对账中-量差：直接恢复（弹窗、倒计时结束后自动更新）；
                             *      3.2.2、对账中-非量差：触发通知对账流程给共享（新流程场景待补充，由共享人工判断应如何处理）
                             */
                            Integer isSubmit = headMap.get(batchNo).getIsSubmit();
                            if (0 == NumberUtil.nullToZero(isSubmit)) {
                                List<String> excludeList = new ArrayList<>();
                                excludeList.add(AcrcProcTypeEnum.AR0801.getProcType());
                                boolean subProcFinished = BatchFormUtils.isBatchSubProcFinished(batchNo, excludeList);
                                //判断是否有审批中的子流程
                                if (subProcFinished) {
                                    restoreBatchList.add(markDele);
                                } else {
                                    //触发通知对账流程
                                    noticeAcctList.add(markDele);
                                }
                                restoreBatchList.add(markDele);
                            } else {
                                //触发通知对账流程
                                noticeAcctList.add(markDele);
                            }
                        } else {
                            //触发通知对账流程
                            noticeAcctList.add(markDele);
                        }
                    }
                }
            }
        }
    }

    /**
     * @MethodName: cancelProcByBatch
     * @Description: 根据批次号作废子流程
     * @Author: yangmingrui
     * @Date: 2024/10/14 15:36
     * @param: batchNo 对账批次号
     */
    public void cancelProcByBatch(String batchNo) {
        //标记删除如果删除了整个批次，需要作废批次下流程
        if (StringUtil.isNotEmpty(batchNo)) {
            List<CommCcpHead> headList = commCcpHeadService.searchCommByBatchNo(batchNo);
            if (CollUtil.isNotEmpty(headList)) {
                List<String> busIdList = headList.stream().map(CommCcpHead::getBusinessId).filter(StringUtil::isNotEmpty).toList();
                Map<String, String> statusMap = BatchFormUtils.getProcStatus(busIdList);
                if (ObjectUtil.isNotEmpty(statusMap)) {
                    for (CommCcpHead head : headList) {
                        String businessId = head.getBusinessId();
                        String procStatus = statusMap.getOrDefault(businessId, null);
                        if (null == procStatus) {
                            //草稿的需要删除草稿
                        } else if (!ProcessConstants.Status.COMPLETED.getState().equals(procStatus)
                                && !ProcessConstants.Status.CANCELED.getState().equals(procStatus)) {
                            //不是审批完成，不是作废的，就需要作废
                        }
                    }
                }
            }
        }
    }

    /**
     * @MethodName: custDataChanged
     * @Description: 判断客户数据是否变化
     * @Author: yangmingrui
     * @Date: 2024/10/28 14:08
     * @param: batchNo 对账批次号
     * @return: boolean
     */
    private boolean custDataChanged(String batchNo) {
        boolean dataChanged = false;
        //判断客户数据是否变化
        List<AcrcFormMarketData> mktList = acrcFormMarketDataService.queryFormMarketDataFromMaster(batchNo, null);
        if (CollUtil.isNotEmpty(mktList)) {
            List<AcrcFormMarketData> deleList = new ArrayList<>();
            List<AcrcFormMarketData> updateList = new ArrayList<>();

            //收退结算单处理
            CompletableFuture<Void> stFuture = CompletableFuture.runAsync(
                    () -> writeOffSettlement(mktList, deleList, updateList), acrcTaskExecutor);
            //折让费用处理
            CompletableFuture<Void> zrFuture = CompletableFuture.runAsync(
                    () -> writeOffDiscountFee(batchNo, mktList, deleList, updateList), acrcTaskExecutor);

            // 等待两个异步任务都完成
            CompletableFuture.allOf(stFuture, zrFuture).join();

            //只要有标记删除数据或者变更数据，就算变更
            if (CollUtil.isNotEmpty(deleList) || CollUtil.isNotEmpty(updateList)) {
                dataChanged = true;
            }

        }
        return dataChanged;
    }

    /**
     * @MethodName: sapDataChanged
     * @Description: 判断我司数据是否变化
     * @Author: yangmingrui
     * @Date: 2024/10/28 14:13
     * @param: batchNo 对账批次号
     * @return: boolean
     */
    private boolean sapDataChanged(String batchNo) {
        boolean dataChanged = false;
        //判断我司数据是否变化
        List<AcrcFormSapData> batchSapList = acrcFormSapDataService.queryFormSapDataFromMaster(batchNo, null);
        if (CollUtil.isNotEmpty(batchSapList)) {
            //需要排除拆分的
            List<AcrcFormSapData> sapList = batchSapList.stream().filter(obj -> 0 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
            if (CollUtil.isNotEmpty(sapList)) {
                //获取提单信息
                Map<String, MdmSapDelvoHead> delvoMap = getDelvoMap(sapList);

                //处理我司数据
                List<AcrcFormSapData> deleList = new ArrayList<>();
                List<AcrcFormSapData> updateList = new ArrayList<>();
                for (AcrcFormSapData sapData : sapList) {
                    String dataTypeFlag = sapData.getDataTypeFlag();
                    String bolNo = sapData.getBolNo();
                    String zdfBolNo = sapData.getZdfBolNo();
                    //参照的退货单，提单信息是参照的，不能作为依据，需要用实际提单zdfBolNo为准，进行判断
                    if ((AcrcConstant.DATA_TYPE_FLAG_TH.equals(dataTypeFlag)
                            || AcrcConstant.DATA_TYPE_FLAG_TZ.equals(dataTypeFlag)
                            || AcrcConstant.DATA_TYPE_FLAG_OD.equals(dataTypeFlag)) && StringUtils.isNotEmpty(zdfBolNo)) {
                        bolNo = zdfBolNo;
                    }
                    //1、判断需要删除的情况
                    if (!delvoMap.containsKey(bolNo)
                            //删除标记
                            || (delvoMap.containsKey(bolNo) && 1 == NumberUtil.nullToZero(delvoMap.get(bolNo).getDelflg()))
                            //最新的PGI状态是A的
                            || (delvoMap.containsKey(bolNo)
                            && StringUtils.equals(AcrcConstant.DELVO_PGI_STATE_UNCOMPLETED, delvoMap.get(bolNo).getWbstk()))) {
                        deleList.add(sapData);
                    } else {
                        //2、判断提单需要更新的情况
                        if (delvoMap.containsKey(bolNo)
                                && StringUtils.equals(AcrcConstant.DELVO_PGI_STATE_COMPLETED, delvoMap.get(bolNo).getWbstk())) {
                            updateList.add(sapData);
                        }
                    }
                }

                //数据库操作
                AcrcFormBatchHead batchHead = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
                //更新操作
                List<AcrcFormSapData> changeList = new ArrayList<>();
                if (CollUtil.isNotEmpty(updateList)) {
                    List<AcrcFormSapData> basisList = acrcFormSapDataService.querySapBasisDataByBatch(batchHead, updateList);
                    if (CollUtil.isNotEmpty(basisList)) {
                        //处理zdf信息，将提单及对应的调整单合并一行显示
                        basisList = BatchFormUtils.disposeZdf(batchHead.getCpyToSo(), basisList);
                        Map<String, AcrcFormSapData> map = new HashMap<>();
                        for (AcrcFormSapData bean : basisList) {
                            String refBolNo = bean.getZdfBolNo();
                            String refBolItemNo = bean.getZdfBolItemNo();
                            if (StringUtil.isNotEmpty(refBolNo) && StringUtil.isNotEmpty(refBolItemNo)) {
                                String refKey = refBolNo + AcrcConstant.STR_CONNECTOR + refBolItemNo;
                                map.put(refKey, bean);
                            } else {
                                String bolNo = bean.getBolNo();
                                String bolItemNo = bean.getBolItemNo();
                                String key = bolNo + AcrcConstant.STR_CONNECTOR + bolItemNo;
                                map.put(key, bean);
                            }
                        }

                        //对比数据，判断update中的数据是否真的发生变化，PGI状态是C的，可能一直没发生过变化，需要比较具体字段，数量，系统发票等
                        for (AcrcFormSapData sapData : updateList) {
                            String bolNo = sapData.getBolNo();
                            String bolItemNo = sapData.getBolItemNo();
                            String key = bolNo + AcrcConstant.STR_CONNECTOR + bolItemNo;
                            String sysInvoice = sapData.getSysInvoice();
                            String invoiceItem = sapData.getInvoiceItem();
                            String dataTypeFlag = sapData.getDataTypeFlag();
                            String refBolNo = sapData.getZdfBolNo();
                            String refBolItemNo = sapData.getZdfBolItemNo();
                            String refKey = refBolNo + AcrcConstant.STR_CONNECTOR + refBolItemNo;
                            //如果是退货的，提单号是参照的，需要以真实的提单信息为准查询
                            if ((AcrcConstant.DATA_TYPE_FLAG_TH.equals(dataTypeFlag)
                                    || AcrcConstant.DATA_TYPE_FLAG_TZ.equals(dataTypeFlag)
                                    || AcrcConstant.DATA_TYPE_FLAG_OD.equals(dataTypeFlag)) && StringUtils.isNotEmpty(refBolNo)) {
                                key = refKey;
                            }
                            String ivKey = sysInvoice + AcrcConstant.STR_CONNECTOR + invoiceItem;
                            BigDecimal salesAmt = NumberUtil.nullToZero(sapData.getSalesAmt());
                            if (map.containsKey(key)) {
                                //获取最新的我司数据信息
                                AcrcFormSapData source = map.get(key);
                                BigDecimal basisSaleAmt = NumberUtil.nullToZero(source.getSalesAmt());
                                String basisDataTypeFlag = source.getDataTypeFlag();
                                //获取系统发票信息
                                String basisSysInvoice = source.getSysInvoice();
                                String basisInvoiceItem = source.getInvoiceItem();
                                String basisIvKey = basisSysInvoice + AcrcConstant.STR_CONNECTOR + basisInvoiceItem;

                                if ((!AcrcConstant.DATA_TYPE_FLAG_TH.equals(dataTypeFlag)
                                        && !AcrcConstant.DATA_TYPE_FLAG_TH.equals(basisDataTypeFlag))
                                        || StringUtils.equals(dataTypeFlag, basisDataTypeFlag)) {
                                    if (StringUtil.isNotEmpty(sysInvoice) && StringUtil.isNotEmpty(invoiceItem)
                                            && StringUtil.isEmpty(basisSysInvoice) && StringUtil.isEmpty(basisInvoiceItem)) {
                                        //如果原系统发票信息有值，最新的系统发票信息为空，则说明原系统发票被冲销
                                        deleList.add(sapData);
                                    } else if (0 != salesAmt.compareTo(basisSaleAmt) || !ivKey.equals(basisIvKey)) {
                                        //数量发生变化，或者系统发票发生变化，则需要更新,id,mtchKey,groupId不需要更新
                                        BatchFormUtils.copySapExcludeKeyAttr(source, sapData);
                                        changeList.add(sapData);
                                    }
                                }
                            }
                        }
                        //更新数据
                        if (CollUtil.isNotEmpty(changeList)) {
                            dataChanged = true;
                        }
                    }
                }

                //删除操作
                if (CollUtil.isNotEmpty(deleList)) {
                    dataChanged = true;
                }
            }
        }
        return dataChanged;
    }

    /**
     * @MethodName: sendUnMtchSseMessage
     * @Description: 刷新匹配通知前端消息
     * @Author: yangmingrui
     * @Date: 2024/12/9 10:49
     * @param: businessId
     * @param: data
     * @param: msg
     * @param: isError
     */
    private <T> void sendUnMtchSseMessage(String businessId, T data, String msg, boolean isError) {
        if (StringUtils.isNotEmpty(businessId)) {
            String uid = String.join("@", businessId, AcrcConstant.LOG_OP_TYPE_REFRESH_MATCH);
            BatchFormUtils.sseSendMsg(uid, data, msg, isError);
        }
    }

}

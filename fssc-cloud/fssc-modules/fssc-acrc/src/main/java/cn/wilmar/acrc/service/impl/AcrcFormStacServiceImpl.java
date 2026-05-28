package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.rfc.*;
import cn.wilmar.acrc.domain.vo.AutoStacFormVO;
import cn.wilmar.acrc.domain.vo.PaymentCollectionFormVO;
import cn.wilmar.acrc.domain.vo.RvUsedDetailVO;
import cn.wilmar.acrc.enums.MuleServiceNameAcrcEnum;
import cn.wilmar.acrc.rabbitmq.SatcAutoMtchRvProducer;
import cn.wilmar.acrc.rabbitmq.StartStacProcProducer;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.PaymentCollectionUtils;
import cn.wilmar.acrc.util.StacUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqAutoMatchRvConfig;
import cn.wilmar.common.rabbitmq.config.RabbitmqStacProcConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.file.api.RemoteFileService;
import cn.wilmar.file.api.domain.FileFormInfo;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.voucher.api.RemoteVoucherService;
import cn.wilmar.voucher.api.domain.BussOperatorDto;
import cn.wilmar.voucher.api.domain.PushBussSysDataDto;
import com.alibaba.nacos.common.utils.JacksonUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.*;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.domain.CustomerDTO;
import com.ruoyi.system.api.domain.MdmCustomerSales;
import com.ruoyi.system.api.domain.MdmSapSalesLine;
import com.ruoyi.system.api.domain.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.service.impl
 * @className: AcrcFormStacServiceImpl
 * @description: 赊销客户应收清账申请服务
 * @author: guofeng5
 * @createAt: 2024-02-01 16:39
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-01 16:39
 * @comments: 赊销客户应收清账申请服务
 * @version: V1.0
 */
@Service
@Slf4j
public class AcrcFormStacServiceImpl implements IAcrcFormStacService {
    private final IStacFormReceiveRvService receiveRvService;
    private final IStacFormRvDetailService rvDetailService;
    private final IStacFormPayDetailService payDetailService;
    private final IStacFormProcService procService;
    private final IAcrcMdmService acrcMdmService;
    private final IAcrcFormRuleBasisService ruleBasisService;
    private final IAcrcFormRuleCaService ruleCaService;
    private final IStacCfgTailDifferenceService tailDifferenceService;
    private final IStacPayDataService payDataService;
    private final ICommCcpHeadService headService;
    private final StartStacProcProducer stacProducer;
    private final IAcrcFormRuleService ruleService;
    private final IProcessService processService;
    private final IMdmRuleCamInfoService ruleCamInfoService;
    private final IAcrcFormOperationLogService logService;
    private final IStacFormRvKunnrNoDetailService kunnrNoDetailService;
    private final HttpMuleService muleService;
    private final IStacFormHkInvoiceService fpService;
    private final IStacEmailPayDetailService stacEmailPayDetailService;
    private final RedisService redisService;
    private final RemoteFileService remoteFileService;
    private final SatcAutoMtchRvProducer autoMtchRvProducer;
    private final RabbitmqAutoMatchRvConfig rabbitmqAutoMatchRvConfig;
    private final RemoteVoucherService remoteVoucherService;
    private final IDiffFormBatchHeadService diffFormBatchHeadService;
    private final IAcrcFormPaymentCollectionInvoiceService pcInvoiceService;
    private final IAcrcFormPaymentCollectionZkService pcZkService;

    @Autowired
    public AcrcFormStacServiceImpl(IStacFormReceiveRvService receiveRvService,
                                   IStacFormRvDetailService rvDetailService,
                                   IStacFormPayDetailService payDetailService,
                                   IStacFormProcService procService,
                                   IAcrcMdmService acrcMdmService,
                                   IAcrcFormRuleBasisService ruleBasisService,
                                   IAcrcFormRuleCaService ruleCaService,
                                   IStacCfgTailDifferenceService tailDifferenceService,
                                   IStacPayDataService payDataService,
                                   ICommCcpHeadService headService,
                                   StartStacProcProducer stacProducer,
                                   IAcrcFormRuleService ruleService,
                                   IProcessService processService,
                                   IMdmRuleCamInfoService ruleCamInfoService,
                                   IAcrcFormOperationLogService logService,
                                   IStacFormRvKunnrNoDetailService kunnrNoDetailService,
                                   HttpMuleService muleService,
                                   IStacFormHkInvoiceService fpService,
                                   IStacEmailPayDetailService stacEmailPayDetailService,
                                   RedisService redisService,
                                   RemoteFileService remoteFileService,
                                   SatcAutoMtchRvProducer autoMtchRvProducer,
                                   RabbitmqAutoMatchRvConfig rabbitmqAutoMatchRvConfig,
                                   RemoteVoucherService remoteVoucherService,
                                   IDiffFormBatchHeadService diffFormBatchHeadService,
                                   IAcrcFormPaymentCollectionInvoiceService pcInvoiceService,
                                   IAcrcFormPaymentCollectionZkService pcZkService) {
        this.receiveRvService = receiveRvService;
        this.rvDetailService = rvDetailService;
        this.payDetailService = payDetailService;
        this.procService = procService;
        this.acrcMdmService = acrcMdmService;
        this.ruleBasisService = ruleBasisService;
        this.ruleCaService = ruleCaService;
        this.tailDifferenceService = tailDifferenceService;
        this.payDataService = payDataService;
        this.headService = headService;
        this.stacProducer = stacProducer;
        this.ruleService = ruleService;
        this.processService = processService;
        this.ruleCamInfoService = ruleCamInfoService;
        this.logService = logService;
        this.kunnrNoDetailService = kunnrNoDetailService;
        this.muleService = muleService;
        this.fpService = fpService;
        this.stacEmailPayDetailService = stacEmailPayDetailService;
        this.redisService = redisService;
        this.remoteFileService = remoteFileService;
        this.autoMtchRvProducer = autoMtchRvProducer;
        this.rabbitmqAutoMatchRvConfig = rabbitmqAutoMatchRvConfig;
        this.remoteVoucherService = remoteVoucherService;
        this.diffFormBatchHeadService = diffFormBatchHeadService;
        this.pcInvoiceService = pcInvoiceService;
        this.pcZkService = pcZkService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EsbReturnMsg rvInfoTriggerProc(StacReceiveRv receiveRv) {
        EsbReturnMsg msg = new EsbReturnMsg();
        if (receiveRvService.checkValid(receiveRv)) {
            msg.setRspRslt(genResponseResult(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED, "申请人、银行流水号、销售组织、客户、信贷范围、凭证号，记账日期不能为空"));
            return msg;
        }
        //保存接口推送过来的数据信息
        StacFormReceiveRv rvInfo = new StacFormReceiveRv();
        BeanUtils.copyProperties(receiveRv, rvInfo);
        boolean save = receiveRvService.save(rvInfo);
        if (!save) {
            msg.setRspRslt(genResponseResult(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED, "保存数据失败"));
            return msg;
        }
        //按银行流水号判断，银行流水号金额与银行流水号汇总的RV单金额是否一致，如一致则发起流程，且包含手工清账的RV单，需要发起流程
        //获取推送过来RV单的总金额
        String bankrefid = receiveRv.getBankrefid();
        //银行流水号最后一次发起单据的单据号
        String lastBusId = rvDetailService.queryLastBusId(bankrefid);
        //用银行流水号判断是否存在已发起的流程
        boolean triggerProc = rvDetailService.checkTriggerProc(bankrefid, receiveRv, lastBusId);
        String rvKey = StacUtil.genKkberRvKey(rvInfo.getKkber(), rvInfo.getXblnr());
        if (!triggerProc) {
            //按银行流水号汇总金额与银行流水号金额不一致时，返回消息返回公司代码+RV单号
            msg.setRspRslt(genResponseResult(AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS, rvKey));
            return msg;
        }
        //按银行流水号获取收款数据信息
        List<StacFormReceiveRv> receiveRvs = receiveRvService.list(new LambdaQueryWrapper<StacFormReceiveRv>()
                .eq(StacFormReceiveRv::getBankrefid, bankrefid)
                .orderByAsc(StacFormReceiveRv::getId));

        //设置收款数据的回款明细信息来源，RV单数据，接收数据有验证信贷范围不能为空，此处不再判断信贷范围是否为空
        Map<String, List<MdmSapSalesLine>> kkberMap = acrcMdmService.queryYlineByKkber(receiveRvs.stream().map(StacFormReceiveRv::getKkber).distinct().toList());
        List<StacFormRvDetail> rvDetailList = new ArrayList<>();
        //设置行项目事业部
        int index = 1;
        for (StacFormReceiveRv item : receiveRvs) {
            if (kkberMap.containsKey(item.getKkber())) {
                item.setBu(kkberMap.get(item.getKkber()).getFirst().getYline());
            }
            item.setJzdatYear(DateUtils.parseDateToStr(DateUtils.YYYY, item.getBudat()));
            StacFormRvDetail detail = BeanUtil.copyProperties(item, StacFormRvDetail.class);
            detail.setBu(item.getBu());
            detail.setWrbtrrv(item.getWrbtrRv());
            detail.setId(null);
            //重置RV单行项目号
            detail.setRvId(index++);
            detail.setStacStatus(StacConstant.STAC_UN_DONE);
            //SAP推送过来的数据，没有特别总账标识，设置默认值为A
            detail.setUmskz(StacConstant.UMSKZ_A);
            rvDetailList.add(detail);
        }

        Map<String, AcrcFormRuleBasis> ruleBasisMap = rvDetailService.queryRuleBusId(rvDetailList);
        if (CollUtil.isEmpty(ruleBasisMap)) {
            //未维护客户结算规则，删除此银行流水号数据
            receiveRvService.receiveRvBack(bankrefid, "");
            msg.setRspRslt(genResponseResult(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED, "包含未维护智能对账系统配置数据，不能发起流程"));
            saveLogs("包含未维护智能对账系统配置数据，不能发起流程", bankrefid, StacConstant.RV_INFO_NO_NEED_START_PROC, AcrcConstant.MSG_TYPE_ERROR);
            return msg;
        }
        //权限key,销售组织-客户-信贷范围(销售组织-事业部-客户)
        String authKey = "%s-%s-%s";
        Set<String> ruleBasisBusIdSet = ruleBasisMap.keySet();
        Set<String> cfgRuleBasisSet = new HashSet<>();
        for (Map.Entry<String, AcrcFormRuleBasis> entry : ruleBasisMap.entrySet()) {
            AcrcFormRuleBasis ruleBasis = entry.getValue();
            cfgRuleBasisSet.add(String.format(authKey, ruleBasis.getSalesOrg(), ruleBasis.getBu(), ruleBasis.getCustomer()));
        }
        //所有行项目是否都有维护客户结算规则
        boolean allMatch = receiveRvs.stream().allMatch(item -> cfgRuleBasisSet.contains(String.format(authKey, item.getVkorg(), item.getBu(), item.getKunnr())));
        if (!allMatch) {
            //如任一行未维护客户结算规则，则删除此银行流水的行项目
            receiveRvService.receiveRvBack(bankrefid, "");
            msg.setRspRslt(genResponseResult(AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS, StacConstant.NOT_FIND_RULE_DATA));
            saveLogs(StacConstant.NOT_FIND_RULE_DATA, bankrefid, StacConstant.RV_INFO_NO_NEED_START_PROC, AcrcConstant.MSG_TYPE_INFO);
            return msg;
        }
        //智能对账系统配置业务单号
        List<AcrcFormRuleCa> ruleCaList = ruleCaService.list(new LambdaQueryWrapper<AcrcFormRuleCa>().in(AcrcFormRuleCa::getBusinessId, ruleBasisBusIdSet));
        if (CollUtil.isEmpty(ruleCaList)) {
            //未未维护智能对账系统配置信贷范围与清账方式数据，删除此银行流水号数据
            receiveRvService.receiveRvBack(bankrefid, "");
            msg.setRspRslt(genResponseResult(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED, StacConstant.NOT_FIND_RULE_DATA));
            saveLogs(StacConstant.NOT_FIND_RULE_DATA, bankrefid, StacConstant.RV_INFO_NO_NEED_START_PROC, AcrcConstant.MSG_TYPE_INFO);
            return msg;
        }
        //获取手动清账的清账方式
        Map<String, String> handleCamMap = ruleCaService.queryHandleCamMap();
        //获取自动清账的清账试
        Map<String, String> autoCamMap = ruleCaService.queryAutoCamMap();
        //是否包含自动清账的清账方式
        boolean autoCam = ruleCaList.stream().anyMatch(item -> autoCamMap.containsKey(item.getCam()));
        //是否包含手工清账方式
        boolean hasHandleCam = ruleCaList.stream().anyMatch(item -> handleCamMap.containsKey(item.getCam()));
        if (!hasHandleCam && !autoCam) {
            //清账方式不包含手工清账规则，删除此银行流水号数据
            receiveRvService.receiveRvBack(bankrefid, "");
            msg.setRspRslt(genResponseResult(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED, "不包含手工清账规则，不能发起流程"));
            saveLogs("不包含手工清账规则，不能发起流程", bankrefid, StacConstant.RV_INFO_NO_NEED_START_PROC, AcrcConstant.MSG_TYPE_ERROR);
            return msg;
        }
        Map<String, List<AcrcFormRuleCa>> camMap = ruleCaList.stream().collect(Collectors.groupingBy(AcrcFormRuleCa::getBusinessId));
        //将清账规则转换成信贷范围-清账规则的格式
        Map<String, AcrcFormRuleCa> ruleCaMap = new HashMap<>();
        //按销售组织，客户，信贷范围，生成rv单的key
        ruleBasisMap.forEach((key, item) -> {
            if (camMap.containsKey(key)) {
                List<AcrcFormRuleCa> list = camMap.get(key);
                list.forEach(ruleCa -> {
                    String ruleCaKey = String.format(authKey, item.getSalesOrg(), item.getCustomer(), ruleCa.getKkber());
                    ruleCaMap.put(ruleCaKey, ruleCa);
                });
            }
        });
        rvDetailList.forEach(item -> {
            String ruleCaKey = String.format(authKey, item.getVkorg(), item.getKunnr(), item.getKkber());
            if (ruleCaMap.containsKey(ruleCaKey)) {
                AcrcFormRuleCa ruleCa = ruleCaMap.get(ruleCaKey);
                item.setInforSources(ruleCa.getInforSources());
                item.setCam(ruleCa.getCam());
            }
        });
        //备份客户无明细数据
        kunnrNoDetailService.saveNoDetailData(rvDetailList);

        boolean allMatchCam = receiveRvs.stream().allMatch(item -> ruleCaMap.containsKey(String.format(authKey, item.getVkorg(), item.getKunnr(), item.getKkber())));
        if (!allMatchCam) {
            //如任一行未维护客户结算规则，则删除此银行流水的行项目
            receiveRvService.receiveRvBack(bankrefid, "");
            msg.setRspRslt(genResponseResult(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED, "包含未维护智能对账系统配置信贷范围与清账方式数据，不能发起流程"));
            saveLogs("包含未维护智能对账系统配置信贷范围与清账方式数据，不能发起流程", bankrefid, StacConstant.RV_INFO_NO_NEED_START_PROC, AcrcConstant.MSG_TYPE_ERROR);
            return msg;
        }

        List<MdmRuleCamInfo> list = new ArrayList<>();
        if (autoCam) {
            Optional<StacFormRvDetail> first = rvDetailList.stream().filter(item -> autoCamMap.containsKey(item.getCam())).findFirst();
            if (first.isPresent()) {
                StacFormRvDetail rvDetail = first.get();
                list = ruleCamInfoService.list(new LambdaQueryWrapper<MdmRuleCamInfo>()
                        .eq(MdmRuleCamInfo::getInforSources, rvDetail.getInforSources())
                        .eq(MdmRuleCamInfo::getCam, rvDetail.getCam()));
            }
        } else {
            Optional<StacFormRvDetail> first = rvDetailList.stream().filter(item -> handleCamMap.containsKey(item.getCam())).findFirst();
            if (first.isPresent()) {
                StacFormRvDetail rvDetail = first.get();
                list = ruleCamInfoService.list(new LambdaQueryWrapper<MdmRuleCamInfo>()
                        .eq(MdmRuleCamInfo::getInforSources, rvDetail.getInforSources())
                        .eq(MdmRuleCamInfo::getCam, rvDetail.getCam()));
            }
        }
        if (CollUtil.isEmpty(list)) {
            //如任一行未维护客户结算规则，则删除此银行流水的行项目
            receiveRvService.receiveRvBack(bankrefid, "");
            msg.setRspRslt(genResponseResult(AcrcConstant.CUST_DATA_MSG_TYPE_FAILED, "回款明细信息来源，清账方式未维护映射表，不能发起流程"));
            saveLogs("回款明细信息来源，清账方式未维护映射表，不能发起流程", bankrefid, StacConstant.RV_INFO_NO_NEED_START_PROC, AcrcConstant.MSG_TYPE_ERROR);
            return msg;
        }
        MdmRuleCamInfo ruleCamInfo = list.getFirst();
        String triggerProcess = ruleCamInfo.getTriggerProcess();
        if (AcrcRuleConstant.TRIGGER_PROCESS_NO_TASK.equals(triggerProcess) ||   //不触发任务
                AcrcRuleConstant.TRIGGER_PROCESS_NOTICE.equals(triggerProcess)) {//触发通知的，不需要发起任务
            //不触发任务，也不触发通知
            receiveRvService.receiveRvBack(bankrefid, "");
            msg.setRspRslt(genResponseResult(AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS, "数据接收成功，不需要发起流程"));
            saveLogs("数据接收成功，不需要发起流程", bankrefid, StacConstant.RV_INFO_NO_NEED_START_PROC, AcrcConstant.MSG_TYPE_INFO);
            //TODO 触发通知 AcrcRuleConstant.TRIGGER_PROCESS_NOTICE.equals(triggerProcess)
            return msg;
        }
        //按银行流水号获取已发起流程且清账成功的RV单数据
        if (StringUtils.isNotEmpty(lastBusId)) {
            List<StacFormRvDetail> hisRvList = rvDetailService.queryStacRvDataById(lastBusId);
            if (CollUtil.isNotEmpty(hisRvList) && hisRvList.stream().anyMatch(item -> StacConstant.STAC_DONE.equals(item.getStacStatus()))) {
                List<StacFormRvDetail> closeRvList = hisRvList.stream()
                        .filter(item -> StacConstant.STAC_DONE.equals(item.getStacStatus()))
                        .toList();
                closeRvList.forEach(item -> item.setId(null));
                rvDetailList.addAll(closeRvList);
            }
        }
        StacFormProc procInfo = new StacFormProc();
        //RV单触发单据不是子流程
        procInfo.setIsSubProc(StacConstant.IS_SUB_PROC_FALSE);
        //是否RV单触发，是
        procInfo.setIsRvTrigger(AcrcRuleConstant.ACRC_COMMON_YES);
        MasterData backendAccount = BatchFormUtils.getBackendAccount();
        String userId = backendAccount.getValue();
        String userName = backendAccount.getLabel();
        procInfo.setApplicant(userId);
        procInfo.setApplicantTxt(userName);
        AcrcStacForm stacForm = new AcrcStacForm();
        stacForm.setProcInfo(procInfo);
        String businessId = acrcMdmService.genBusinessId(rvInfo.getBukrs(), StacConstant.PROC_TYPE);
        stacForm.setBusinessId(businessId);
        stacForm.setRvDetailList(rvDetailList);
        //触发赊销客户应收清账申请流程,不检查RV单
        triggerStacProc(stacForm);
        msg.setRspRslt(genResponseResult(AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS, rvKey + "-CCP已收到数据，触发流程中"));
        saveLogs(JSONUtil.toJsonStr(stacForm), bankrefid, StacConstant.RV_INFO_NEED_START_PROC, AcrcConstant.MSG_TYPE_INFO);
        return msg;
    }

    @Slave
    @Override
    public AcrcStacForm queryStacFormById(String businessId) {
        AcrcStacForm stacForm = new AcrcStacForm();
        stacForm.setBusinessId(businessId);
        //获取流程状态
        StacFormProc proc = procService.queryStacFormById(businessId);
        if (ObjectUtil.isEmpty(proc) || StringUtils.isEmpty(proc.getBukrs())) {
            return null;
        }
        stacForm.setProcInfo(proc);
        List<StacFormRvDetail> rvDetailList = rvDetailService.queryStacRvDataById(businessId);
        List<StacFormPayDetail> payDetails = payDetailService.queryStacPayDataById(businessId);
        if (CollUtil.isNotEmpty(payDetails)) {
            //只查询清账凭证是空的数据
            payDetails = payDetails.stream().filter(item -> StringUtils.isEmpty(item.getToeccType())).toList();
        }
        stacForm.setPayDetailList(payDetails);
        stacForm.setRvDetailList(rvDetailList);
        return stacForm;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StacResultMsg saveStacForm(AcrcStacForm proc, String businessId, boolean startProcFlag, String oaNodeType) throws SQLException {
        log.info("清账触发流程处理：单据号：{}，触发流程标记：{}", businessId, startProcFlag);
        StacResultMsg returnMsg = new StacResultMsg();
        returnMsg.setEmMsg(MessageUtil.getMessage(StacConstant.SAVE_FAILED));
        returnMsg.setEmType(StacConstant.COMM_RESULT_E);
        //获取当前账号
        String userName = SecurityUtils.getUsername();
        StacFormProc formProc = proc.getProcInfo();
        formProc = ObjectUtil.isNotEmpty(formProc) ? formProc : new StacFormProc();
        if (ObjectUtil.isNotEmpty(formProc) && StringUtils.isNotEmpty(formProc.getApplicant())) {
            //如传输用户，则使用传输用户
            userName = formProc.getApplicant();
        }
        String createBy = userName;

        List<StacFormRvDetail> rvDetailList = proc.getRvDetailList();
        StacFormRvDetail first = rvDetailList.getFirst();
        String bukrs = first.getBukrs();
        String vkorg = first.getVkorg();//销售组织
        String kunnr = first.getKunnr();//客户
        String kkber = first.getKkber();//信贷范围
        String bu = first.getBu();//事业部
        String kvgr3 = "";//客户组3
        String bzirk = "";//销售地区

        //按销售组织，事业部，客户，加载客户基本信息
        List<MdmCustomerSales> list = acrcMdmService.queryCustomerSales(vkorg, kunnr, kkber);
        if (CollUtil.isNotEmpty(list)) {
            //按销售组织，事业部，客户，加载销售地址
            //客户组3
            List<String> kvgr3List = list.stream().map(MdmCustomerSales::getKvgr3).distinct().toList();
            if (CollUtil.isNotEmpty(kvgr3List) && StringUtils.isNotEmpty(kvgr3List.getFirst())) {
                //按销售组织，客户：信贷范围未查询到客户组3
                kvgr3 = kvgr3List.getFirst();
            }
            //销售地区
            List<String> bzirkList = list.stream().map(MdmCustomerSales::getBzirk).distinct().toList();
            if (CollUtil.isNotEmpty(bzirkList) && StringUtils.isNotEmpty(bzirkList.getFirst())) {
                bzirk = bzirkList.getFirst();
            }
        }
        // 汇总RV单总金额
        BigDecimal rvTotalAmount = rvDetailService.getRvTotalAmount(rvDetailList);
        //设置业务单号
        Map<String, String> vkorgMap = new HashMap<>();
        List<MasterData> vkorgList = acrcMdmService.queryVkorg();
        if (CollUtil.isNotEmpty(vkorgList)) {
            vkorgList.forEach(item -> vkorgMap.put(item.getValue(), item.getLabel()));
        }
        Map<String, String> kunnrMap = new HashMap<>();
        rvDetailList.forEach(item -> {
            item.setBusinessId(businessId);
            item.setCreateBy(createBy);
            item.setUpdateBy(createBy);
            if (ObjectUtil.isNotEmpty(item.getJzdat())) {
                item.setJzdatYear(DateUtils.parseDateToStr(DateUtils.YYYY, item.getJzdat()));
            }
            if (StringUtils.isEmpty(item.getGjahr())) {
                item.setGjahr(item.getJzdatYear());
            }
            //设置销售组织描述
            if (StringUtils.isNotEmpty(item.getVkorg())) {
                item.setVkorgTxt(vkorgMap.get(item.getVkorg()));
            }
            //设置客户描述
            String rvKunnr = item.getKunnr();
            if (StringUtils.isNotEmpty(rvKunnr)) {
                if (kunnrMap.containsKey(rvKunnr)) {
                    item.setKunnrTxt(kunnrMap.get(rvKunnr));
                } else {
                    String kunnrTxt = acrcMdmService.queryCustomerName(rvKunnr);
                    item.setKunnrTxt(kunnrTxt);
                    kunnrMap.put(rvKunnr, kunnrTxt);
                }
            }
        });
        //保存RV单信息
        rvDetailService.saveOrUpdateBatch(rvDetailList);
        CustomerDTO dto = acrcMdmService.queryCustomerInfo("", vkorg, kunnr, kkber);
        int isSubProc = 0;
        int isRvTrigger = 0;
        if (ObjectUtil.isNotEmpty(formProc)) {
            isSubProc = NumberUtil.nullToZero(formProc.getIsSubProc());
            isRvTrigger = NumberUtil.nullToZero(formProc.getIsRvTrigger());
        }
        String businessType = formProc.getBusinessType();
        String businessTypeTxt = formProc.getBusinessTypeTxt();
        setApplicantInfo(formProc, userName);
        //设置表头单据中客户信息
        formProc.setIsSubProc(isSubProc);
        formProc.setIsRvTrigger(isRvTrigger);
        //设置业务类型
        if (StringUtils.isNotEmpty(businessType)) {
            formProc.setBusinessType(businessType);
            formProc.setBusinessTypeTxt(businessTypeTxt);
        }
        queryBusinessType(rvDetailList, formProc);

        formProc.setBukrs(bukrs);
        formProc.setBukrsTxt(acrcMdmService.queryBukrsTxt(bukrs));
        formProc.setKkber(kkber);
        formProc.setBankrefid(first.getBankrefid());
        if (ObjectUtil.isNotEmpty(dto)) {
            formProc.setKonzs(dto.getGrpDesc());
            formProc.setKdgrp(dto.getSysCode());
            formProc.setKdgrpTxt(acrcMdmService.queryKdgrpTxt(dto.getSysCode()));
        }

        formProc.setVkorg(vkorg);
        formProc.setKunnr(kunnr);
        formProc.setKunnrTxt(kunnrMap.get(kunnr));
        formProc.setBudat(proc.getBudat());
        //是否子流程，默认子流程0,主流程通过银行流程号动态判断，自动触发
        formProc.setIsSubProc(StacConstant.IS_SUB_PROC_TRUE);
        formProc.setBu(bu);//事业部
        formProc.setBzirk(bzirk);//销售地区
        formProc.setKvgr3(kvgr3);//客户组3
        formProc.setBusinessId(businessId);
        formProc.setRvTotalAmount(rvTotalAmount);
        //设置业务员
        StacUtil.setSalesEmployee(formProc);
        CommCcpHead head = convertCommCcpHead(formProc);
//        headService.(head);
        headService.completeHead(head);
        headService.saveOrUpdate(head);
        formProc.setZkhxldm(head.getZkhxldm());
        //判断是否需要清账，如果RV单全部有备注，则不需要清账
        Integer needStac = isNeedStac(businessId);
        log.info("saveStacForm 流程发起,判断是否需要清账 {}-{}", businessId, needStac);
        formProc.setNeedStac(needStac);
        Integer needWait = startProcFlag && !StacUtil.satisfiedWaitTime(businessId) ? 1 : 0;
        log.info("流程发起,判断是否需要等待 {}-{}", businessId, needWait);
        formProc.setNeedWait(needWait);
        procService.saveOrUpdate(formProc);

        if (startProcFlag) {
            //流程发起成功，发起子流程
            String procState = acrcMdmService.getProcState(businessId);
            if (ProcessConstants.Status.APPL.getState().equals(procState)) {
                //自动关联RV单及应收付款明细
                if (StacConstant.BUSINESS_TYPE_QZ0101.equals(formProc.getBusinessType())) {
                    log.info("触发流程时，判断是否自动关联RV单及应收付款明细{}", businessId);
                    autoClearAccount(businessId);
                }

                List<String> employesList = new ArrayList<>();
                if (StacConstant.BUSINESS_TYPE_QZ0102.equals(formProc.getBusinessType()) || StacConstant.BUSINESS_TYPE_QZ0101.equals(formProc.getBusinessType())) {
                    //客户明细至业务贸易时，需要查询业务员
                    List<AcrcFormRuleContactsDTO> contactsList = ruleService.querySalesMan(formProc.getVkorg(), formProc.getBu(), formProc.getKunnr());
                    if (CollUtil.isNotEmpty(contactsList)) {
                        String contactsEmpId = contactsList.getFirst().getContactsEmpId();
                        employesList.add(contactsEmpId);
                    }
                }
                if (processService.startProc(head, employesList)) {
                    //数据保存成功，发起流程成功
                    returnMsg.setEmMsg(MessageUtil.getMessageParam(StacConstant.START_PROC_SUCCESS, businessId));
                    returnMsg.setEmType(StacConstant.COMM_RESULT_S);
                    returnMsg.setBusinessId(businessId);
                    //124654 发起成功，需要回传SAP，只有sap推送生成代办的才回传,即业务类型AR0901和AR0902
                    if (!StacConstant.BUSINESS_TYPE_QZ0103.equals(formProc.getBusinessType())) {
                        SpringUtils.getBean(this.getClass()).sendStartProcResult(businessId);
                    }
                    //流程发起成功，将接收到的RV单数据迁移到历史表中
                    log.info("流程发起成功，准备将接收到的RV单信息迁移到备份表：银行流水：{}，单据号：{}", first.getBankrefid(), businessId);
                    receiveRvService.receiveRvBack(first.getBankrefid(), businessId);
                    return returnMsg;
                } else {
                    //保存数据成功，发起流程异常
                    returnMsg.setEmMsg(MessageUtil.getMessageParam(StacConstant.START_PROC_FAILED, businessId));
                    returnMsg.setEmType(StacConstant.COMM_RESULT_E);
                    returnMsg.setBusinessId(businessId);
                    return returnMsg;
                }
            } else if (OaNodeType.CREATE.getCode().equals(oaNodeType)) {
                processService.resubmit(businessId);
                //数据保存成功，发起流程成功
                returnMsg.setEmMsg(MessageUtil.getMessageParam(StacConstant.START_PROC_SUCCESS, businessId));
                returnMsg.setEmType(StacConstant.COMM_RESULT_S);
                returnMsg.setBusinessId(businessId);
                return returnMsg;
            }
        }
        boolean saveDraftFlag = processService.saveDraft(head, ProcessConstants.Status.APPL.getState());
        if (saveDraftFlag) {
            //保存数据成功
            returnMsg.setEmMsg(MessageUtil.getMessageParam(StacConstant.SAVE_SUCCESS_BUS_ID, businessId));
            returnMsg.setEmType(StacConstant.COMM_RESULT_S);
            returnMsg.setBusinessId(businessId);
            return returnMsg;
        }
        //保存数据成功，发起流程异常
        returnMsg.setEmMsg(MessageUtil.getMessageParam(StacConstant.SAVE_FAILED, businessId));
        returnMsg.setEmType(StacConstant.COMM_RESULT_E);
        returnMsg.setBusinessId(businessId);
        return returnMsg;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StacResultMsg saveStacNoDetailForm(AcrcStacFormNotDetail stacFormNotDetail, boolean startProcFlag, String oaNodeType) {
        StacResultMsg returnMsg = new StacResultMsg();
        returnMsg.setEmMsg(MessageUtil.getMessage(StacConstant.SAVE_FAILED));
        returnMsg.setEmType(StacConstant.COMM_RESULT_E);
        //要保存的数据，包含未处理rv单，和已经匹配的rv单
        List<AcrcStacForm> stacFormList = stacFormNotDetail.getStacFormList();
        //AR09业务单号
        String tempBusId = "";
        if (ObjectUtil.isNotEmpty(stacFormList.getFirst())) {
            List<StacFormRvDetail> rvDetailList = stacFormList.getFirst().getRvDetailList();
            if (CollUtil.isNotEmpty(rvDetailList)) {
                StacFormRvDetail first = rvDetailList.getFirst();
                if (ObjectUtil.isEmpty(first)) {
                    returnMsg.setEmMsg(MessageUtil.getMessage(StacConstant.DELIMITER, StacConstant.SAVE_FAILED, StacConstant.FORM_RV_DATA, AcrcRuleConstant.CAN_NOT_EMPTY));
                    returnMsg.setEmType(StacConstant.COMM_RESULT_E);
                    return returnMsg;
                }
                tempBusId = genStacBusinessId(first.getBusinessId(), first);
            }
        }
        String businessId = tempBusId;
        int index = 1;
        List<StacFormRvDetail> rvDetails = new ArrayList<>();
        //要保存的数据，包含未处理rv单，和已经匹配的rv单
        for (AcrcStacForm stacForm : stacFormList) {
            // 设置业务单号
            List<StacFormRvDetail> rvDetailList = stacForm.getRvDetailList();
            rvDetailList.forEach(item -> item.setBusinessId(businessId));
            CollUtil.addAll(rvDetails, rvDetailList);
            //设置关联应收明细单号
            String stacRefBusId;
            //未清明细不为空，说明匹配上了数据
            if (CollUtil.isNotEmpty(stacForm.getPayDetailList())) {
                stacRefBusId = genStacRefBusId(rvDetailList.getFirst(), StacConstant.SEARCH_HIS_FLAG_FALSE, index++);
                String finalStacRefBusId = stacRefBusId;
                stacForm.getPayDetailList().forEach(item -> item.setBusinessId(finalStacRefBusId));
                rvDetailList.forEach(item -> item.setSubProcBusid(finalStacRefBusId));
            } else {
                stacRefBusId = "";
            }

            //回款发票明细不为空，说明rv单也匹配到了数据
            if (CollUtil.isNotEmpty(stacForm.getInvoiceList())) {
                if (StringUtils.isEmpty(stacRefBusId)) {
                    stacRefBusId = genStacRefBusId(rvDetailList.getFirst(), StacConstant.SEARCH_HIS_FLAG_FALSE, index++);
                }
                String finalStacRefBusId1 = stacRefBusId;
                stacForm.getInvoiceList().forEach(item -> {
                    item.setStacBusinessId(businessId);
                    item.setSubProcBusid(finalStacRefBusId1);
                });
                rvDetailList.forEach(item -> item.setSubProcBusid(finalStacRefBusId1));
            }

            if (CollUtil.isNotEmpty(stacForm.getZkList())) {
                String finalStacRefBusId2 = stacRefBusId;
                stacForm.getZkList().forEach(item -> {
                    item.setStacBusinessId(businessId);
                    item.setSubProcBusid(finalStacRefBusId2);
                });
                rvDetailList.forEach(item -> item.setSubProcBusid(finalStacRefBusId2));
            }
        }

        AcrcStacForm proc = new AcrcStacForm();
        proc.setBusinessId(businessId);
        StacFormProc formProc = procService.queryStacFormById(businessId);
        if (ObjectUtil.isNull(formProc)) {
            formProc = new StacFormProc();
        }
        formProc.setBusinessType(StacConstant.BUSINESS_TYPE_QZ0103);
        formProc.setBusinessTypeTxt(StacConstant.BUSINESS_TYPE_QZ0103_TXT);
        proc.setBusinessType(StacConstant.BUSINESS_TYPE_QZ0103);
        proc.setProcInfo(formProc);
        proc.setRvDetailList(rvDetails);
        try {
            IAcrcFormStacService currentProxy = (IAcrcFormStacService) AopContext.currentProxy();
            StacResultMsg resultMsg = currentProxy.saveStacForm(proc, businessId, startProcFlag, oaNodeType);
            if (StacConstant.COMM_RESULT_S.equals(resultMsg.getEmType())) {
                //发起流程成功
                return resultMsg;
            }
        } catch (SQLException e) {
            throw new ServiceException("清账触发流程失败：" + e);
        }
        return returnMsg;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStacFormById(List<String> busIdList) {
        if (CollUtil.isEmpty(busIdList)) {
            throw new ServiceException("删除数据时，业务单号不能为空");
        }
        procService.remove(new LambdaUpdateWrapper<StacFormProc>().in(StacFormProc::getBusinessId, busIdList));
        //通过RV单关联应收明细的单号删除应收明细
        List<String> stacRefIdList = rvDetailService.queryStacRefId(busIdList);
        if (CollUtil.isNotEmpty(stacRefIdList)) {
            payDetailService.remove(new LambdaUpdateWrapper<StacFormPayDetail>().in(StacFormPayDetail::getBusinessId, stacRefIdList));
        }
        rvDetailService.remove(new LambdaUpdateWrapper<StacFormRvDetail>().in(StacFormRvDetail::getBusinessId, busIdList));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStacData(String businessId, String subProcBusid) throws SQLException {
        if (StringUtils.isEmpty(businessId) || StringUtils.isEmpty(subProcBusid)) {
            throw new ServiceException("删除数据时，业务单号不能为空");
        }
        payDetailService.remove(new LambdaUpdateWrapper<StacFormPayDetail>().eq(StacFormPayDetail::getBusinessId, subProcBusid));
        rvDetailService.update(new LambdaUpdateWrapper<StacFormRvDetail>()
                .set(StacFormRvDetail::getSubProcBusid, "")
                .eq(StacFormRvDetail::getBusinessId, businessId)
                .eq(StacFormRvDetail::getSubProcBusid, subProcBusid));
    }

    @Override
    public void updateAttachInfo(String businessId, int attachmentNum) {
        procService.update(new LambdaUpdateWrapper<StacFormProc>().set(StacFormProc::getAttachmentNum, attachmentNum)
                .eq(StacFormProc::getBusinessId, businessId));
    }

    @Override
    public boolean updateRvDetailRemarks(List<StacRvDetailDTO> list) {
        if (CollUtil.isEmpty(list)) {
            return false;
        }
        List<StacFormRvDetail> rvDetails = new ArrayList<>();
        list.forEach(item -> {
            StacFormRvDetail detail = new StacFormRvDetail();
            detail.setId(item.getId());
            detail.setRemarks(item.getRemarks());
            rvDetails.add(detail);
        });
        int updateRows = rvDetailService.updateRvDetailRemarks(rvDetails);
        //如果都是填写了备注，则不需要清账，需要更新标记回传OA
        String businessId = list.getFirst().getBusinessId();
        Integer needStac = isNeedStac(businessId);
        log.info("更新是否需要清账标记，单户号{},对否需要清账标记{}:", businessId, needStac);
        //更新是否需要清账标记
        procService.update(new LambdaUpdateWrapper<StacFormProc>()
                .set(StacFormProc::getNeedStac, needStac)
                .eq(StacFormProc::getBusinessId, businessId));
        //标记字段需要回传OA
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        processService.saveDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        return updateRows > 0;
    }

    @Slave
    @Override
    public StacAccountReslutDTO queryStacReslut(String businessId) {
        StacAccountReslutDTO reslutDTO = new StacAccountReslutDTO();
        StacFormProc proc = procService.queryStacFormById(businessId);
        if (ObjectUtil.isNotEmpty(proc)) {
            reslutDTO.setBudat(proc.getBudat());
        }
        List<StacFormPayDetail> payDetails = payDetailService.queryStacPayDataById(businessId);
        if (CollUtil.isEmpty(payDetails)) {
            return reslutDTO;
        }
        reslutDTO.setSuccessList(payDetails.stream().filter(item -> StacConstant.COMM_RESULT_S.equals(item.getToeccType())).toList());
        reslutDTO.setErrList(payDetails.stream().filter(item -> StacConstant.COMM_RESULT_E.equals(item.getToeccType())).toList());
        return reslutDTO;
    }

    @Override
    public List<String> check(AcrcStacForm stacForm) {
        List<String> checkList = new ArrayList<>();
        List<StacFormRvDetail> rvDetailList = stacForm.getRvDetailList();
        List<StacFormPayDetail> payDetailList = stacForm.getPayDetailList();
        List<AcrcFormPaymentCollectionInvoice> invoiceList = stacForm.getInvoiceList();
        List<AcrcFormPaymentCollectionZk> zkList = stacForm.getZkList();
        boolean mtchByPc = CollUtil.isNotEmpty(rvDetailList) && rvDetailList.stream().anyMatch(
                item -> StacConstant.MTCH_DATA_TYPE_PC.equals(item.getMtchDataType()));
        StacFormRvDetail first = rvDetailList.getFirst();
        String kunnr = first.getKunnr();
        String kkber = first.getKkber();
        String vkorg = first.getVkorg();
        if (ObjectUtil.isEmpty(stacForm.getBudat()) && ObjectUtil.isNotEmpty(stacForm.getProcInfo())) {
            stacForm.setBudat(stacForm.getProcInfo().getBudat());
        }
        if (ObjectUtil.isEmpty(stacForm.getBudat())) {
            checkList.add(MessageUtil.getMessage(StacConstant.DELIMITER, StacConstant.BUDAT, AcrcRuleConstant.CAN_NOT_EMPTY));
        }
        //验证RV单
        CollUtil.addAll(checkList, rvDetailService.checkRvDetail(rvDetailList));
        //验证应收明细信息
        if (CollUtil.isNotEmpty(payDetailList)) {
            CollUtil.addAll(checkList, payDetailService.checkPayDetail(vkorg, kunnr, kkber, first.getBusinessId(), payDetailList));
        }
        //验证回款明细信息
        CollUtil.addAll(checkList, checkPcInvoiceDetail(vkorg, kunnr, kkber, first.getBusinessId(), invoiceList));
        //获取RV单金额
        BigDecimal rvTotalAmount = rvDetailService.getRvTotalAmount(rvDetailList);
        //统计金税票号金额
        BigDecimal payTotalAmount = getPayTotalAmountByPc(invoiceList, zkList);
        List<MdmCustomerSales> list = acrcMdmService.queryCustomerSales(vkorg, kunnr, kkber);
        if (CollUtil.isEmpty(list)) {
            //按销售组织，客户：，信贷范围：未查询到客户销售组织信息
            checkList.add(MessageUtil.getMessageParam(StacConstant.CUSTOMER_SALES, vkorg, kunnr, kkber));
        } else {
            StacFormProc formProc = stacForm.getProcInfo();
            if (ObjectUtil.isEmpty(formProc)) {
                formProc = new StacFormProc();
            }
            formProc.setRvTotalAmount(rvTotalAmount);
            formProc.setPayTotalAmount(payTotalAmount);
            //按销售组织，事业部，客户，加载销售地址
            //客户组3
            List<String> kvgr3List = list.stream().map(MdmCustomerSales::getKvgr3).distinct().toList();
            if (CollUtil.size(kvgr3List) == 1) {
                formProc.setKvgr3(kvgr3List.getFirst());
            } else {
                //按销售组织，客户：，信贷范围：查询到多个客户组3
                checkList.add(MessageUtil.getMessageParam(StacConstant.CUSTOMER_KVGR3_MULTIPLE, vkorg, kunnr, kkber, kvgr3List.toString()));
            }
            //销售地区
            List<String> bzirkList = list.stream().map(MdmCustomerSales::getBzirk).distinct().toList();
            if (CollUtil.size(bzirkList) == 1) {
                formProc.setBzirk(bzirkList.getFirst());
            } else {
                //按销售组织，客户：，信贷范围：查询到多个客户销售地区
                checkList.add(MessageUtil.getMessageParam(StacConstant.CUSTOMER_BZIRK_MULTIPLE, vkorg, kunnr, kkber));
            }
            if (StringUtils.isNotEmpty(formProc.getKvgr3())) {
                stacForm.setProcInfo(formProc);
                String zkhxldm = acrcMdmService.queryCustMgtAttrByBu(vkorg, first.getBu(), kunnr);
                int hasLimitAmount = setTailDifferenceFlagPc(rvTotalAmount, rvDetailList, payTotalAmount, invoiceList, formProc.getKvgr3(), zkhxldm);
                //没有修正金额时，验证是否包含尾差
                invoiceList.forEach(item -> {
                    if (StacConstant.DOC_TYPE_1.equals(item.getDoctyp())) {
                        item.setHasLimitAmount(hasLimitAmount);
                    }
                });
            }
        }

        //清账操作，验证是否包含尾差，如包含尾差，需要先记账，再清账，记账操作不验证
        if (mtchByPc) {
            if (StacConstant.VOUCHER_OPERATE_C.equals(stacForm.getVoucherType()) &&
                    invoiceList.stream().anyMatch(item ->
                            (ObjectUtil.isNotEmpty(item.getHasLimitAmount()) && StacConstant.HAS_LIMIT_AMOUNT_1 == item.getHasLimitAmount()) &&
                                    StringUtils.isEmpty(item.getBelnrZq()))) {
                //"包含尾差，需要先记账，再清账"
                stacForm.setVoucherType(StacConstant.VOUCHER_OPERATE_P);
            }
        }else{
            if (StacConstant.VOUCHER_OPERATE_C.equals(stacForm.getVoucherType()) &&
                    invoiceList.stream().anyMatch(item ->
                            (ObjectUtil.isNotEmpty(item.getHasLimitAmount()) && StacConstant.HAS_LIMIT_AMOUNT_1 == item.getHasLimitAmount()) &&
                                    StringUtils.isEmpty(item.getBelnrZq()))) {
                //"包含尾差，需要先记账，再清账"
                stacForm.setVoucherType(StacConstant.VOUCHER_OPERATE_P);
            }
        }
        return checkList;
    }

    List<String> checkPcInvoiceDetail(String vkorg, String kunnr, String kkber, String businessId, List<AcrcFormPaymentCollectionInvoice> invoiceList){
        List<String> checkList = new ArrayList<>();
        //金税票号的行项目，SAP金税票号字段不能为空
        if (invoiceList.stream()
                .anyMatch(item -> StringUtils.isEmpty(item.getVatNum()))) {
            checkList.add(MessageUtil.getMessage(StacConstant.DELIMITER, StacConstant.INVOICE_NUM, AcrcRuleConstant.CAN_NOT_EMPTY));
        }
        String systemParam = acrcMdmService.getSystemParam(DictConstant.STAC_MAX_ITEMS);
        if (StringUtils.isNotEmpty(systemParam)) {
            int maxItems = Integer.parseInt(systemParam);
            //付款明细行项目大于990行，不能记账、清账
            if (invoiceList.size() > maxItems) {
                checkList.add(MessageUtil.getMessageParam(StacConstant.PAY_DETAIL_ITEM, systemParam));
            }
        }
//        List<String> busIdList = new ArrayList<>();
//        busIdList.add(businessId);
//        List<StacFormPayDetail> handlePayDetailList = queryInProcInfo(vkorg, kunnr, kkber, rvDetailService.queryStacRefId(busIdList), payDetailList);
//        if (CollUtil.isNotEmpty(handlePayDetailList)) {
//            //在途单据
//            //商联数据按uuid判断是否
//            Map<String, String> slUuidMap = new HashMap<>();
//            if (handlePayDetailList.stream().anyMatch(item -> ObjectUtil.isNotEmpty(item.getSlId()))) {
//                slUuidMap.putAll(handlePayDetailList.stream()
//                        .filter(item -> ObjectUtil.isNotEmpty(item.getSlId()))
//                        .collect(Collectors.toMap(item -> item.getSlId() + "", StacFormPayDetail::getBusinessId, (key1, key2) -> key1)));
//            }
//            //金税票号行项目，按金税票号+开具增值税发票日期的年份作为key
//            Map<String, String> vatNumMap = new HashMap<>();
//            if (handlePayDetailList.stream().anyMatch(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()))) {
//                handlePayDetailList.forEach(item -> {
//                    if (StacConstant.DOC_TYPE_1.equals(item.getDoctyp())) {
//                        vatNumMap.put(queryPayItemKey(item), item.getBusinessId());
//                    }
//                });
//            }
//            payDetailList.forEach(item -> {
//                String itemKey = queryPayItemKey(item);
//                if (StacConstant.DOC_TYPE_1.equals(item.getDoctyp())) {
//                    if (vatNumMap.containsKey(itemKey)) {
//                        checkList.add(MessageUtil.getMessageParam(StacConstant.STAC_HANDLE_PAY, item.getPayId(), vatNumMap.get(itemKey)));
//                    }
//                } else if (slUuidMap.containsKey(itemKey)) {
//                    checkList.add(MessageUtil.getMessageParam(StacConstant.STAC_HANDLE_PAY, item.getPayId(), slUuidMap.get(item.getSlId() + "")));
//                }
//            });
//        }
        return checkList;
    }

    @Override
    public List<String> checkNoDetail(AcrcStacFormNotDetail stacFormNotDetail) {
        List<String> checkList = new ArrayList<>();
        List<AcrcStacForm> stacFormList = stacFormNotDetail.getStacFormList();
        if (stacFormList.stream().anyMatch(item -> CollUtil.isEmpty(item.getPayDetailList()) && CollUtil.isEmpty(item.getInvoiceList()))) {
            //"客户无明细业务，按组保存RV单应收明细数据不能为空"
            checkList.add(MessageUtil.getMessage(StacConstant.FORM_PAY_DATA, AcrcRuleConstant.CAN_NOT_EMPTY));
            return checkList;
        }
        List<String> groupNoList = stacFormNotDetail.getGroupNoList();
        if (CollUtil.isNotEmpty(groupNoList)) {
            //如果包含分组号，则按分组号清空应收明细中修正金额
            stacFormList.forEach(item -> {
                //验证分组号不能为空
                if (StacConstant.CLEAR_MODIFY_AMOUNT.equals(stacFormNotDetail.getClearModifyAmount())
                        && groupNoList.contains(item.getRvDetailList().getFirst().getGroupNo())) {
                    if (CollUtil.isNotEmpty(item.getPayDetailList())) {
                        item.getPayDetailList().forEach(payDetail -> payDetail.setShareAmount(null));
                    }

                    if (CollUtil.isNotEmpty(item.getInvoiceList())) {
                        item.getInvoiceList().forEach(invoice -> invoice.setShareAmount(null));
                    }
                }
            });
        }
        // 验证每一组数据是否符合清账条件
        stacFormList.forEach(item ->
                CollUtil.addAll(checkList, check(item))
        );
        return checkList;
    }

    @Override
    public StacResultDTO checkStacAmount(AcrcStacForm stacForm) {
        StacResultDTO returnMsg = new StacResultDTO();
        List<StacFormRvDetail> rvDetailList = stacForm.getRvDetailList();
        List<StacFormPayDetail> payDetailList = stacForm.getPayDetailList();
        StacFormProc formProc = stacForm.getProcInfo();
        BigDecimal rvTotalAmount = formProc.getRvTotalAmount();
        BigDecimal payTotalAmount = formProc.getPayTotalAmount();
        //是否维护过修正金额
        boolean hasShareAmount = payDetailList.stream().anyMatch(item -> ObjectUtil.isNotEmpty(item.getShareAmount()) && BigDecimal.ZERO.compareTo(item.getShareAmount()) != 0);
        boolean hasTailAmount = payDetailList.stream().anyMatch(item -> ObjectUtil.isNotEmpty(item.getHasLimitAmount()) && StacConstant.HAS_LIMIT_AMOUNT_1 == item.getHasLimitAmount());
        //计算RV单与应收明细的差额
        BigDecimal limitAmount = rvTotalAmount.subtract(payTotalAmount);
        //设置当前分组
        returnMsg.setGroupNo(rvDetailList.getFirst().getGroupNo());
        //包含修正金额
        if (!hasTailAmount && hasShareAmount && rvTotalAmount.compareTo(payTotalAmount) != 0) {
            //包含修正金额，且RV单与应收明细金额不等时，报错《RV单合计金额与应收明细金额合计不一致，请确认是否自动修正金额》
            returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_2);
            returnMsg.setErrorMsg(MessageUtil.getMessage(StacConstant.MODIFY_SHARE_AMOUNT));
            return returnMsg;
        }
        //不包含尾差，且不包含修正金额
        if (!hasTailAmount && !hasShareAmount) {
            if (limitAmount.signum() > 0) {
                //多勾选的RV单
                List<String> xblnrList = rvDetailList.stream()
                        .filter(item -> item.getWrbtrrv().compareTo(limitAmount) <= 0)
                        .map(StacFormRvDetail::getXblnr).toList();
                if (CollUtil.isNotEmpty(xblnrList)) {
                    //RV单XXX不参与本次清账，请取消勾选
                    returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1);
                    returnMsg.setErrorMsg(MessageUtil.getMessageParam(StacConstant.SURPLUS_XBLNR, xblnrList.toString()));
                    return returnMsg;
                }
            } else if (limitAmount.signum() < 0) {
                BigDecimal limitAmountAbs = limitAmount.abs();
                //获取多勾选的金税票号行项目
                if (payDetailList.stream().anyMatch(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()))) {
                    //包含金税票号
                    if (payDetailList.stream().anyMatch(item -> NumberUtil.nullToZero(item.getUsedAmount()).compareTo(limitAmountAbs) <= 0)) {
                        List<String> vatNums = payDetailList.stream()
                                .filter(item -> NumberUtil.nullToZero(item.getUsedAmount()).compareTo(limitAmountAbs) <= 0)
                                .map(StacFormPayDetail::getInvoicenum)
                                .toList();
                        //包含多勾选的应收明细，且有修正金额，则返回报错
                        //金税票号xxxx不参与本次清账，请取消勾选或调整修正金额
                        returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1);
                        returnMsg.setErrorMsg(MessageUtil.getMessageParam(StacConstant.SURPLUS_VAT_NUM, vatNums.toString()));
                        return returnMsg;
                    } else {
                        //增值税发票日期都为空时，修正金额
                        if (payDetailList.stream().allMatch(item -> ObjectUtil.isEmpty(item.getZivdate()))) {
                            //不包含尾差，且不包含修正金额，剩余金额小于任一行金税票号的金额，填写到金税票号的行项目中
                            Optional<StacFormPayDetail> payVatItem = payDetailList.stream().filter(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()) && limitAmountAbs.compareTo(NumberUtil.nullToZero(item.getUsedAmount())) < 0).findFirst();
                            if (payVatItem.isPresent()) {
                                StacFormPayDetail payDetail = payVatItem.get();
                                payDetail.setShareAmount(payDetail.getWrbtrVat().subtract(limitAmountAbs));
                            }
                        } else {
                            //金税票号行项目增值税发票日期最大的一行设置修正金额
                            List<StacFormPayDetail> payVatItem = payDetailList.stream().filter(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()) && ObjectUtil.isNotEmpty(item.getZivdate()) && limitAmountAbs.compareTo(NumberUtil.nullToZero(item.getUsedAmount())) < 0).toList();
                            if (CollUtil.isNotEmpty(payVatItem)) {
                                Optional<StacFormPayDetail> maxDateItem = payVatItem.stream().max(Comparator.comparing(StacFormPayDetail::getZivdate));
                                if (maxDateItem.isPresent()) {
                                    StacFormPayDetail payDetail = maxDateItem.get();
                                    payDetail.setShareAmount(payDetail.getWrbtrVat().subtract(limitAmountAbs));
                                }
                            }
                        }
                    }
                } else {
                    //应收明细金额大于收款金额，不能记账、清账
                    returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1);
                    returnMsg.setErrorMsg(MessageUtil.getMessage(StacConstant.PAY_DETAIL_AMOUNT));
                    return returnMsg;
                }
            } else {
                //RV单与应收明细的差额为0,不做任何处理
            }
        }
        returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_S);
        returnMsg.setErrorMsg(StacConstant.COMM_RESULT_S);
        return returnMsg;
    }

    @Override
    public StacResultDTO checkStacAmountByPc(AcrcStacForm stacForm) {
        StacResultDTO returnMsg = new StacResultDTO();
        List<StacFormRvDetail> rvDetailList = stacForm.getRvDetailList();
        List<AcrcFormPaymentCollectionInvoice> invoiceList = stacForm.getInvoiceList();
        List<AcrcFormPaymentCollectionZk> zkList = stacForm.getZkList();
        StacFormProc formProc = stacForm.getProcInfo();
        BigDecimal rvTotalAmount = formProc.getRvTotalAmount();
        BigDecimal payTotalAmount = getPayTotalAmountByPc(invoiceList, zkList);
        //是否维护过修正金额
        boolean hasShareAmount = invoiceList.stream().anyMatch(item -> ObjectUtil.isNotEmpty(item.getShareAmount()) && BigDecimal.ZERO.compareTo(item.getShareAmount()) != 0);
        boolean hasTailAmount = invoiceList.stream().anyMatch(item -> ObjectUtil.isNotEmpty(item.getHasLimitAmount()) && StacConstant.HAS_LIMIT_AMOUNT_1 == item.getHasLimitAmount());
        //计算RV单与应收明细的差额
        BigDecimal limitAmount = rvTotalAmount.subtract(payTotalAmount);
        //设置当前分组
        returnMsg.setGroupNo(rvDetailList.getFirst().getGroupNo());
        //包含修正金额
        if (!hasTailAmount && hasShareAmount && rvTotalAmount.compareTo(payTotalAmount) != 0) {
            //包含修正金额，且RV单与应收明细金额不等时，报错《RV单合计金额与应收明细金额合计不一致，请确认是否自动修正金额》
            returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_2);
            returnMsg.setErrorMsg(MessageUtil.getMessage(StacConstant.MODIFY_SHARE_AMOUNT));
            return returnMsg;
        }
        //不包含尾差，且不包含修正金额
        if (!hasTailAmount && !hasShareAmount) {
            if (limitAmount.signum() > 0) {
                //多勾选的RV单
                List<String> xblnrList = rvDetailList.stream()
                        .filter(item -> item.getWrbtrrv().compareTo(limitAmount) <= 0)
                        .map(StacFormRvDetail::getXblnr).toList();
                if (CollUtil.isNotEmpty(xblnrList)) {
                    //RV单XXX不参与本次清账，请取消勾选
                    returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1);
                    returnMsg.setErrorMsg(MessageUtil.getMessageParam(StacConstant.SURPLUS_XBLNR, xblnrList.toString()));
                    return returnMsg;
                }
            } else if (limitAmount.signum() < 0) {
                BigDecimal limitAmountAbs = limitAmount.abs();
                //获取多勾选的金税票号行项目
//                if (invoiceList.stream().anyMatch(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()))) {
                    //包含金税票号
                    if (invoiceList.stream().anyMatch(item -> NumberUtil.nullToZero(item.getUsedAmount()).compareTo(limitAmountAbs) <= 0)) {
                        List<String> vatNums = invoiceList.stream()
                                .filter(item -> NumberUtil.nullToZero(item.getUsedAmount()).compareTo(limitAmountAbs) <= 0)
                                .map(AcrcFormPaymentCollectionInvoice::getVatNum)
                                .toList();
                        //包含多勾选的应收明细，且有修正金额，则返回报错
                        //金税票号xxxx不参与本次清账，请取消勾选或调整修正金额
                        returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1);
                        returnMsg.setErrorMsg(MessageUtil.getMessageParam(StacConstant.SURPLUS_VAT_NUM, vatNums.toString()));
                        return returnMsg;
                    } else {
                        //增值税发票日期都为空时，修正金额
                        if (invoiceList.stream().allMatch(item -> ObjectUtil.isEmpty(item.getVatDate()))) {
                            //不包含尾差，且不包含修正金额，剩余金额小于任一行金税票号的金额，填写到金税票号的行项目中
                            Optional<AcrcFormPaymentCollectionInvoice> payVatItem = invoiceList.stream().filter(item -> limitAmountAbs.compareTo(NumberUtil.nullToZero(item.getUsedAmount())) < 0).findFirst();
                            if (payVatItem.isPresent()) {
                                AcrcFormPaymentCollectionInvoice payDetail = payVatItem.get();
                                payDetail.setShareAmount((1 == NumberUtil.nullToZero(payDetail.getPartStac()) ? NumberUtil.nullToZero(payDetail.getClearAmount()) : NumberUtil.nullToZero(payDetail.getVatAmount())).subtract(limitAmountAbs));
                            }
                        } else {
                            //金税票号行项目增值税发票日期最大的一行设置修正金额
                            List<AcrcFormPaymentCollectionInvoice> payVatItem = invoiceList.stream().filter(item -> ObjectUtil.isNotEmpty(item.getVatDate()) && limitAmountAbs.compareTo(NumberUtil.nullToZero(item.getUsedAmount())) < 0).toList();
                            if (CollUtil.isNotEmpty(payVatItem)) {
                                Optional<AcrcFormPaymentCollectionInvoice> maxDateItem = payVatItem.stream().max(Comparator.comparing(AcrcFormPaymentCollectionInvoice::getVatDate));
                                if (maxDateItem.isPresent()) {
                                    AcrcFormPaymentCollectionInvoice payDetail = maxDateItem.get();
                                    payDetail.setShareAmount((1 == NumberUtil.nullToZero(payDetail.getPartStac()) ? NumberUtil.nullToZero(payDetail.getClearAmount()) : NumberUtil.nullToZero(payDetail.getVatAmount())).subtract(limitAmountAbs));
                                }
                            }
                        }
                    }
//                } else {
//                    //应收明细金额大于收款金额，不能记账、清账
//                    returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1);
//                    returnMsg.setErrorMsg(MessageUtil.getMessage(StacConstant.PAY_DETAIL_AMOUNT));
//                    return returnMsg;
//                }
            } else {
                //RV单与应收明细的差额为0,不做任何处理
            }
        }
        returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_S);
        returnMsg.setErrorMsg(StacConstant.COMM_RESULT_S);
        return returnMsg;
    }

    @Override
    public List<StacResultDTO> checkStacNoDetailAmount(AcrcStacFormNotDetail stacFormNotDetail) {
        List<StacResultDTO> checkList = new ArrayList<>();
        stacFormNotDetail.getStacFormList().forEach(item -> {
            if (CollUtil.isNotEmpty(item.getRvDetailList())
                    && item.getRvDetailList().stream().anyMatch(
                            obj -> StacConstant.MTCH_DATA_TYPE_PC.equals(obj.getMtchDataType()))) {
                CollUtil.addAll(checkList, checkStacAmountByPc(item));
            } else {
                CollUtil.addAll(checkList, checkStacAmountByPc(item));
            }
        });
        return checkList;
    }

    @Override
    public String approveCheck(String businessId) {
        List<StacFormRvDetail> list = rvDetailService.queryStacRvDataById(businessId);
        List<StacFormRvDetail> unStacList = list.stream().filter(item -> !StacConstant.STAC_DONE.equals(item.getStacStatus()) && StringUtils.isEmpty(item.getRemarks())).toList();
        if (CollUtil.isNotEmpty(unStacList)) {
            // 包含清账中的RV单时
            // 1,按RV单关联应收明细的单号查询应收明细行项目,
            // 2,判断是否包含清账凭证为空的行项目,
            // 3,如果有,则返回对应的RV单号,流程不能结束
            // 4,如果所有行项目都包含清账凭证,则更新RV单的清账状态,返回成功,可以结束流程
            List<String> stacRefList = unStacList.stream().map(StacFormRvDetail::getSubProcBusid).filter(StringUtils::isNotEmpty).distinct().toList();
            if (CollUtil.isEmpty(stacRefList)) {
                //行项目未包含关联应收明细号,则直接返回RV单号
                return unStacList.stream().map(StacFormRvDetail::getXblnr).collect(Collectors.joining(StacConstant.DELIMITER));
            }
            List<StacFormPayDetail> payDetails = payDetailService.queryPayDetailByStacRefId(stacRefList);
            if (CollUtil.isNotEmpty(payDetails)) {
                if (payDetails.stream().anyMatch(item -> StringUtils.isNotEmpty(item.getBelnrQz()))) {
                    List<String> payStacRefIdList = payDetails.stream().filter(item -> StringUtils.isNotEmpty(item.getBelnrQz()))
                            .map(StacFormPayDetail::getBusinessId).toList();
                    //包含清账成功的行项目,更新清账成功的状态
                    rvDetailService.update(new LambdaUpdateWrapper<StacFormRvDetail>()
                            .set(StacFormRvDetail::getStacStatus, StacConstant.STAC_DONE)
                            .in(StacFormRvDetail::getSubProcBusid, payStacRefIdList));
                    //设置查询出来的行项目状态为已清账
                    list.stream().filter(item -> payStacRefIdList.contains(item.getSubProcBusid()))
                            .forEach(item -> item.setStacStatus(StacConstant.STAC_DONE));
                }
                if (payDetails.stream().anyMatch(item -> StringUtils.isEmpty(item.getBelnrQz()))) {
                    //未清应收明细
                    List<String> unCaList = payDetails.stream().filter(item -> StringUtils.isEmpty(item.getBelnrQz()))
                            .map(StacFormPayDetail::getBusinessId).toList();
                    return MessageUtil.getMessageParam(StacConstant.APPROVE_CHECK, unStacList.stream().filter(item -> unCaList.contains(item.getSubProcBusid()))
                            .map(StacFormRvDetail::getXblnr)
                            .collect(Collectors.joining(StacConstant.DELIMITER)));
                }
            }
        }
        StacFormProc proc = procService.queryStacFormById(businessId);
        //AR0901明细至共享，上传附件控制:清账状态为已清账的行，存在回款明细至共享(邮件)、回款明细至共享(网站)、回款明细至共享(通讯工具)的控制必须上传附件(附件数量>0)
        if (StacConstant.BUSINESS_TYPE_QZ0101.equals(proc.getBusinessType()) &&
                (ObjectUtil.isEmpty(proc.getAttachmentNum()) || proc.getAttachmentNum() == 0) &&
                list.stream().anyMatch(item -> StacConstant.STAC_DONE.equals(item.getStacStatus()) &&
                        (AcrcRuleConstant.ACRC_INFO_SOURCE_E_MAIL.equals(item.getInforSources()) ||
                                AcrcRuleConstant.ACRC_INFO_SOURCE_SITE.equals(item.getInforSources()) ||
                                AcrcRuleConstant.ACRC_INFO_SOURCE_COMMUNICATE_TOOLS.equals(item.getInforSources())))
        ) {
            return MessageUtil.getMessage(StacConstant.NO_ATTACHMENTS);
        }
        return "";
    }

    @Slave
    @Override
    public StacRvEmStatus rvStatusCallback(String businessId) {
        StacRvEmStatus rvEmStatus = new StacRvEmStatus();
        rvEmStatus.setEmResult(StacConstant.COMM_RESULT_S);
        if (StringUtils.isEmpty(businessId)) {
            rvEmStatus.setEmResultMsg("业务单号不能为空");
            return rvEmStatus;
        }
        //只回传未清的RV单
        List<StacFormRvDetail> list = rvDetailService.list(new LambdaQueryWrapper<StacFormRvDetail>()
                .eq(StacFormRvDetail::getBusinessId, businessId)
                .ne(StacFormRvDetail::getStacStatus, StacConstant.STAC_DONE)
                .select(StacFormRvDetail::getKkber, StacFormRvDetail::getXblnr, StacFormRvDetail::getRemarks));
        if (CollUtil.isEmpty(list)) {
            rvEmStatus.setEmResultMsg("未查询到RV单数据信息");
            return rvEmStatus;
        }

        //请求头
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, AcrcMuleRequestUriConstant.SOURCE_SYS_ID_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, AcrcMuleRequestUriConstant.TARGET_SYS_ID_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.CLOSE_RV_CALL_BACK.getServiceName());
        String esbAddress = acrcMdmService.getEsbAddress(AcrcMuleRequestUriConstant.MULE_CLOSE_RV_CALL_BACK);
        List<StacRvEmStatus> emStatusList = new ArrayList<>();
        list.forEach(item -> {
            String rvKey = StacUtil.genKkberRvKey(item.getKkber(), item.getXblnr());
            StacCallBackRvStatus rvStatus = new StacCallBackRvStatus();
            rvStatus.setImUname(UserConstants.SYS_USER);
            rvStatus.setImBname(UserConstants.SYS_USER);
            rvStatus.setImOptStatus(ProcessConstants.Status.CANCELED.getState());
            rvStatus.setImBusinessId(businessId);
//            rvStatus.setImBusinessIdNew(businessId);
            String jsonStr = JSONUtil.toJsonStr(rvStatus);
            String s = muleService.doPost(esbAddress, jsonStr, header, "RV单状态回传SAP", InterfaceType.STAC_RV_DATA);
            StacRvEmStatus bean = JSONUtil.toBean(s, StacRvEmStatus.class);
            emStatusList.add(bean);
        });
        if (CollUtil.isNotEmpty(emStatusList)) {
            if (emStatusList.stream().allMatch(item -> StacConstant.COMM_RESULT_S.equals(item.getEmResult()))) {
                rvEmStatus.setEmResultMsg("推送成功");
                return rvEmStatus;
            } else {
                List<String> errorMsg = emStatusList.stream().map(StacRvEmStatus::getEmResultMsg).toList();
                rvEmStatus.setEmResult(StacConstant.COMM_RESULT_E);
                rvEmStatus.setEmResultMsg(errorMsg.toString());
                return rvEmStatus;
            }
        }
        rvEmStatus.setEmResultMsg("未查询到RV单数据信息");
        return rvEmStatus;
    }

    /**
     * 验证行项目是否包含尾差标记
     * 包含尾差，返回1，不包含尾差，返回0
     *
     * @param: rvTotalAmount
     * @param: rvDetailList
     * @param: payTotalAmount
     * @param: payDetailList
     * @param: kvgr3
     */
    private int setTailDifferenceFlag(BigDecimal rvTotalAmount,
                                      List<StacFormRvDetail> rvDetailList,
                                      BigDecimal payTotalAmount,
                                      List<StacFormPayDetail> payDetails,
                                      String kvgr3, String zkhxldm) {
        //默认不包含尾差
        int hasLimitAmount = StacConstant.NO_LIMIT_AMOUNT_0;
        String bu = rvDetailList.getFirst().getBu();
        //按事业部获取尾差配置
        Map<String, BigDecimal> tailDiffAmountMap = tailDifferenceService.queryTailDiffAmount(bu);
        if (CollUtil.isEmpty(tailDiffAmountMap)) {
            //当前事业部未维护尾差配置表，无须验证是否包含尾差
            return hasLimitAmount;
        }
        //尾差配置表是否只到事业部维度
        boolean onlyBuDimension = tailDifferenceService.isOnlyBuDimension(bu);
        //事业部+客户中类+客户小类的key
        String tailDiffKey = onlyBuDimension ? bu : tailDifferenceService.genTailDiffKey(bu, kvgr3, zkhxldm);
        log.info("tailDiffKey:{}", tailDiffKey);

        //RV单与应收明细的差额
        BigDecimal tailAmount = rvTotalAmount.subtract(payTotalAmount);
        BigDecimal tailAmountAbs = tailAmount.abs();
        log.info("tailAmount:{},tailDiffAmountMap:{}", tailAmount, JSONUtil.toJsonStr(tailDiffAmountMap));
        //获取配置的尾差金额
        if (tailDiffAmountMap.containsKey(tailDiffKey)) {
            //计算差额
            BigDecimal limitAmount = ObjectUtil.isEmpty(tailDiffAmountMap.get(tailDiffKey)) ? BigDecimal.ZERO : tailDiffAmountMap.get(tailDiffKey);
            if (ObjectUtil.isNotEmpty(tailAmountAbs) && tailAmountAbs.doubleValue() > 0 && limitAmount != null && limitAmount.doubleValue() > 0 && tailAmountAbs.compareTo(limitAmount) < 1) {
                hasLimitAmount = StacConstant.HAS_LIMIT_AMOUNT_1;
            }
        }
        //TODO 暂时取消此逻辑---RV单金额小于应收明细金额时，才需要自动维护修正金额  && tailAmount.signum() < 0
        if (ObjectUtil.isNotEmpty(hasLimitAmount) && StacConstant.HAS_LIMIT_AMOUNT_1 == hasLimitAmount) {
            //设置尾差标记
            Optional<StacFormPayDetail> first = payDetails.stream().filter(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp())).findFirst();
            if (first.isPresent()) {
                StacFormPayDetail payDetail = first.get();
                payDetail.setShareAmount(payDetail.getWrbtrVat().add(tailAmount));
            }
        }


        //应该明细包含修正金额，判断是否包含尾差
        if (tailDiffAmountMap.containsKey(tailDiffKey) &&
                StacConstant.NO_LIMIT_AMOUNT_0 == hasLimitAmount &&
                payDetails.stream().anyMatch(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()) &&
                        ObjectUtil.isNotEmpty(item.getShareAmount()))) {
            //按事业部，客户中类，客户小类，获取尾差配置金额
            BigDecimal limitAmount = ObjectUtil.isEmpty(tailDiffAmountMap.get(tailDiffKey)) ? BigDecimal.ZERO : tailDiffAmountMap.get(tailDiffKey);
            //应收明细包含修正金额的行项目是否存在任一行包含尾差
            if (payDetails.stream().anyMatch(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()) &&
                    ObjectUtil.isNotEmpty(item.getShareAmount()) &&
                    item.getWrbtrVat().subtract(item.getShareAmount()).abs().compareTo(BigDecimal.ZERO) != 0 &&
                    item.getWrbtrVat().subtract(item.getShareAmount()).abs().compareTo(limitAmount) < 1)) {
                hasLimitAmount = StacConstant.HAS_LIMIT_AMOUNT_1;
            }
        }
        return hasLimitAmount;
    }

    private int setTailDifferenceFlagPc(BigDecimal rvTotalAmount,
                                      List<StacFormRvDetail> rvDetailList,
                                      BigDecimal payTotalAmount,
                                      List<AcrcFormPaymentCollectionInvoice> invoiceList,
                                      String kvgr3, String zkhxldm) {
        //默认不包含尾差
        int hasLimitAmount = StacConstant.NO_LIMIT_AMOUNT_0;
        String bu = rvDetailList.getFirst().getBu();
        //按事业部获取尾差配置
        Map<String, BigDecimal> tailDiffAmountMap = tailDifferenceService.queryTailDiffAmount(bu);
        if (CollUtil.isEmpty(tailDiffAmountMap)) {
            //当前事业部未维护尾差配置表，无须验证是否包含尾差
            return hasLimitAmount;
        }
        //尾差配置表是否只到事业部维度
        boolean onlyBuDimension = tailDifferenceService.isOnlyBuDimension(bu);
        //事业部+客户中类+客户小类的key
        String tailDiffKey = onlyBuDimension ? bu : tailDifferenceService.genTailDiffKey(bu, kvgr3, zkhxldm);
        log.info("tailDiffKey:{}", tailDiffKey);

        //RV单与应收明细的差额
        BigDecimal tailAmount = rvTotalAmount.subtract(payTotalAmount);
        BigDecimal tailAmountAbs = tailAmount.abs();
        log.info("tailAmount:{},tailDiffAmountMap:{}", tailAmount, JSONUtil.toJsonStr(tailDiffAmountMap));
        //获取配置的尾差金额
        if (tailDiffAmountMap.containsKey(tailDiffKey)) {
            //计算差额
            BigDecimal limitAmount = ObjectUtil.isEmpty(tailDiffAmountMap.get(tailDiffKey)) ? BigDecimal.ZERO : tailDiffAmountMap.get(tailDiffKey);
            if (ObjectUtil.isNotEmpty(tailAmountAbs) && tailAmountAbs.doubleValue() > 0 && limitAmount != null && limitAmount.doubleValue() > 0 && tailAmountAbs.compareTo(limitAmount) < 1) {
                hasLimitAmount = StacConstant.HAS_LIMIT_AMOUNT_1;
            }
        }
        //TODO 暂时取消此逻辑---RV单金额小于应收明细金额时，才需要自动维护修正金额  && tailAmount.signum() < 0
        if (ObjectUtil.isNotEmpty(hasLimitAmount) && StacConstant.HAS_LIMIT_AMOUNT_1 == hasLimitAmount) {
            //设置尾差标记
            Optional<AcrcFormPaymentCollectionInvoice> first = invoiceList.stream().filter(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp())).findFirst();
            if (first.isPresent()) {
                AcrcFormPaymentCollectionInvoice payDetail = first.get();
                payDetail.setShareAmount(PaymentCollectionUtils.getPcInvoiceAmt(payDetail).add(tailAmount));
            }
        }


        //应该明细包含修正金额，判断是否包含尾差
        if (tailDiffAmountMap.containsKey(tailDiffKey) &&
                StacConstant.NO_LIMIT_AMOUNT_0 == hasLimitAmount &&
                invoiceList.stream().anyMatch(item -> ObjectUtil.isNotEmpty(item.getShareAmount()))) {
            //按事业部，客户中类，客户小类，获取尾差配置金额
            BigDecimal limitAmount = ObjectUtil.isEmpty(tailDiffAmountMap.get(tailDiffKey)) ? BigDecimal.ZERO : tailDiffAmountMap.get(tailDiffKey);
            //应收明细包含修正金额的行项目是否存在任一行包含尾差
            if (invoiceList.stream().anyMatch(item -> ObjectUtil.isNotEmpty(item.getShareAmount()) &&
                    PaymentCollectionUtils.getPcInvoiceAmt(item).subtract(item.getShareAmount()).abs().compareTo(BigDecimal.ZERO) != 0 &&
                    PaymentCollectionUtils.getPcInvoiceAmt(item).subtract(item.getShareAmount()).abs().compareTo(limitAmount) < 1)) {
                hasLimitAmount = StacConstant.HAS_LIMIT_AMOUNT_1;
            }
        }
        return hasLimitAmount;
    }

    @Override
    public StacResultMsg unpaid(String vkorg, String kunnr, String kkber, String businessId) {
        StacResultMsg resultMsg = new StacResultMsg();
        resultMsg.setEmMsg(StacConstant.COMM_RESULT_E);
        //获取SAP未清项
        List<StacFormPayDetail> payDetailList = new ArrayList<>();
        List<UnpaidResult> unpaidResults = new ArrayList<>();
        UnpaidParam param = new UnpaidParam();
        param.setImVkorg(vkorg);
        param.setImKunnr(kunnr);
        param.setImKkber(kkber);
        //获取SAP未清项
        ReturnMsg msg = callSapUnpaid(MuleServiceNameAcrcEnum.SYN_FICO_VOUCHER.getServiceName(), param);
        if (StacConstant.COMM_RESULT_E.equals(msg.getEmType())) {
            //SAP返回异常，则不再继续执行
            resultMsg.setEmMsg(msg.getEmMsg());
            return resultMsg;
        }
        CollUtil.addAll(unpaidResults, msg.getUnpaidResults());
        if (CollUtil.isNotEmpty(unpaidResults)) {
            List<UnpaidResult> list = unpaidResults.stream().filter(item -> StringUtils.isEmpty(item.getUmskz()) && StringUtils.isNotEmpty(item.getVatnum())).toList();
            if (CollUtil.isNotEmpty(list)) {
                Map<String, String> docTypMap = acrcMdmService.loadDictDataMap(DictConstant.DOC_TYP);
                list.forEach(item -> {
                    StacFormPayDetail payDetail = new StacFormPayDetail();
                    payDetail.setDoctyp(StacConstant.DOC_TYPE_1);
                    payDetail.setDoctypTxt(docTypMap.get(payDetail.getDoctyp()));
                    payDetail.setVkorg(vkorg);
                    payDetail.setKunnr(kunnr);
                    payDetail.setInvoicenum(item.getVatnum());
                    payDetail.setWrbtrVat(item.getWrbtrVat());
                    payDetail.setZivdate(item.getZivdate());//增值税发票日期
                    payDetailList.add(payDetail);
                });
            }
        }
        //业务业务单号不为空，则按业务单号+RV单号，更新凭证行项目号
        if (StringUtils.isNotEmpty(businessId)) {
            List<UnpaidResult> rvList = unpaidResults.stream().filter(item -> StringUtils.isNotEmpty(item.getUmskz())).toList();
            if (CollUtil.isNotEmpty(rvList)) {
                //按业务单号获取当前当前的RV单信息
                List<StacFormRvDetail> rvDetailList = rvDetailService.queryStacRvDataById(businessId);
                List<String> xblnrList = rvDetailList.stream().map(StacFormRvDetail::getXblnr).toList();
                if (rvList.stream().anyMatch(item -> xblnrList.contains(item.getXblnr()))) {
                    List<StacFormRvDetail> rvDetails = rvList.stream()
                            .filter(item -> xblnrList.contains(item.getXblnr()))
                            .map(item -> {
                                StacFormRvDetail rvDetail = new StacFormRvDetail();
                                rvDetail.setBusinessId(businessId);
                                rvDetail.setXblnr(item.getXblnr());
                                rvDetail.setBuzei(item.getBuzei());
                                return rvDetail;
                            }).toList();
                    rvDetailService.batchUpdateBelnr(rvDetails);
                    //savelog
                    saveLogs(JSONUtil.toJsonStr(rvDetails), businessId, "unpaid", AcrcConstant.MSG_TYPE_INFO);
                }
            }
        }
//        //获取回款发票
//        List<StacFormPayDetail> hkList = payDataService.queryHkInvoice(vkorg, kunnr);
//        payDetailList.addAll(hkList);
        //排除在途单据
        List<String> stacRefBusIdList = new ArrayList<>();
        List<StacFormPayDetail> resultList = payDetailService.setInProcInfo(vkorg, kunnr, kkber, stacRefBusIdList, payDetailList);
        if (CollUtil.isNotEmpty(resultList)) {
            //不包含在途单据，默认设置可勾选
            int size = resultList.size();
            for (int i = 0; i < size; i++) {
                StacFormPayDetail payDetail = resultList.get(i);
                payDetail.setPayId(i + 1);
                payDetail.setChack(StacConstant.ENABLE);
                payDetail.setPayItemKey(payDetailService.queryPayItemKey(payDetail));
            }
        }
        resultMsg.setEmType(StacConstant.COMM_RESULT_S);
        resultMsg.setPayDetailList(resultList);
        return resultMsg;
    }

    @Override
    public AcrcStacNoDetailForm unpaidPc(StacFormRvDetail rvDetail) {
        if (ObjectUtil.isEmpty(rvDetail)) {
            return null;
        }

        List<PaymentCollectionFormVO> pcData = StacUtil.getPaymentDataByRv(rvDetail);
        if (CollUtil.isEmpty(pcData)) {
            return null;
        }

        AcrcStacNoDetailForm result = new AcrcStacNoDetailForm();

        // 收集所有发票列表
        List<AcrcFormPaymentCollectionInvoice> allInvoices = pcData.stream()
                .map(PaymentCollectionFormVO::getInvoiceList)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .peek(invoice -> {
                    if (invoice.getClearAmount() != null && invoice.getClearAmount().compareTo(BigDecimal.ZERO) == 0) {
                        invoice.setClearAmount(null);
                    }
                })
                .collect(Collectors.toList());

        // 收集所有Zk列表
        List<AcrcFormPaymentCollectionZk> allZkList = pcData.stream()
                .map(PaymentCollectionFormVO::getZkList)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .collect(Collectors.toList());

        //处理描述
        PaymentCollectionUtils.convertDesc(false, allInvoices, allZkList);
        result.setZkList(allZkList);
        result.setInvoiceList(allInvoices);

        return result;
    }

    @Override
    @Slave
    public StacResultMsg unpaidRv(String vkorg, String kunnr, boolean excludeInProc, boolean excludeAutoStac) {
        StacResultMsg resultMsg = new StacResultMsg();
        resultMsg.setEmMsg(StacConstant.COMM_RESULT_E);
        //按销售组织，客户，查询智能对账系统配置
        List<AcrcFormRuleBasis> ruleBasisList = ruleBasisService.list(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                .eq(AcrcFormRuleBasis::getSalesOrg, vkorg)
                .eq(AcrcFormRuleBasis::getCustomer, kunnr)
                .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                .select(AcrcFormRuleBasis::getBusinessId));
        if (CollUtil.isEmpty(ruleBasisList)) {
            resultMsg.setEmMsg(MessageUtil.getMessageParam(StacConstant.STAC_SEARCH_ACRC_RULE, vkorg, kunnr));
            return resultMsg;
        }
        List<UnpaidResult> unpaidResults = new ArrayList<>();
        List<StacFormRvDetail> rvDetailList = new ArrayList<>();
        //获取SAP未清项
        UnpaidParam param = new UnpaidParam();
        param.setImVkorg(vkorg);
        param.setImKunnr(kunnr);
        ReturnMsg returnMsg = callSapUnpaid(MuleServiceNameAcrcEnum.SYN_FICO_VOUCHER.getServiceName(), param);
        String emType = returnMsg.getEmType();
        if (StacConstant.COMM_RESULT_E.equals(emType)) {
            resultMsg.setEmMsg(MessageUtil.getMessageParam(StacConstant.SEARCH_RV_ERROR, vkorg, kunnr, returnMsg.getEmMsg()));
            return resultMsg;
        }
        if (CollUtil.isEmpty(returnMsg.getUnpaidResults())) {
            resultMsg.setEmMsg(MessageUtil.getMessageParam(StacConstant.SEARCH_RV, vkorg, kunnr));
            return resultMsg;
        }
        CollUtil.addAll(unpaidResults, returnMsg.getUnpaidResults());
        //特别总账标识为A的，是RV单，
        List<UnpaidResult> list = unpaidResults.stream().filter(item -> StacConstant.UMSKZ_A.equals(item.getUmskz())).toList();
        if (CollUtil.isEmpty(list)) {
            resultMsg.setEmMsg(MessageUtil.getMessageParam(StacConstant.SEARCH_RV, vkorg, kunnr));
            return resultMsg;
        }

        //按公司代码获取信贷范围主数据
        Map<String, String> kkberMap = acrcMdmService.queryControlAreas(list.getFirst().getBukrs());
        List<String> rvKkberList = list.stream().map(UnpaidResult::getKkber).distinct().toList();
        //事业部与信贷范围映射关系,查询RV单时，涉及事业部
        Map<String, String> kkberByBuMap = acrcMdmService.queryYline(rvKkberList);
        Map<String, String> stacStatusMap = acrcMdmService.loadDictDataMap(DictConstant.STAC_STATUS);
        list.forEach(item -> {
            StacFormRvDetail addRvEle = new StacFormRvDetail();
            addRvEle.setVkorg(vkorg);
            addRvEle.setKunnr(item.getKunnr());
            addRvEle.setXblnr(item.getXblnr());
            String kkber = item.getKkber();
            addRvEle.setKkber(kkber);
            if (kkberMap.containsKey(kkber)) {
                addRvEle.setKkberTxt(kkberMap.get(kkber));
            }
            if (kkberByBuMap.containsKey(kkber)) {
                addRvEle.setBu(kkberByBuMap.get(kkber));
            }
            Date budat = item.getBudat();
            addRvEle.setBudat(ObjectUtil.isEmpty(budat) ? null : new Timestamp(budat.getTime()));
            Date jzdat = item.getJzdat();
            addRvEle.setJzdat(ObjectUtil.isEmpty(jzdat) ? null : new Timestamp(jzdat.getTime()));
            addRvEle.setWrbtrrv(item.getWrbtrRv());
            addRvEle.setAmount(item.getAmount());
            addRvEle.setBankrefid(item.getBankrefid());

            addRvEle.setBukrs(item.getBukrs());

            addRvEle.setBelnr(item.getBelnr());
            addRvEle.setBuzei(item.getBuzei());
            addRvEle.setSgtxt(item.getSgtxt());
            addRvEle.setWaers(item.getWaers());
            addRvEle.setUmskz(item.getUmskz());
            addRvEle.setGjahr(item.getGjahr());

            //查询到的RV单，默认未清账
            addRvEle.setStacStatus(StacConstant.STAC_UN_DONE);
            addRvEle.setStacStatusTxt(stacStatusMap.get(addRvEle.getStacStatus()));
            //查询RV单时，将RV单中记录日期的年份另存到记账日期年份字段中
            addRvEle.setJzdatYear(item.getGjahr());
            addRvEle.setRvItemKey(StacUtil.queryRvItemKey(addRvEle.getBukrs(), addRvEle.getBelnr(), addRvEle.getJzdatYear()));
            rvDetailList.add(addRvEle);
        });

        // 如果是款项合并 不显示自动清账的rv（需要过滤掉）
        List<StacFormRvDetail> filteredRvDetailList;
        if (excludeAutoStac) {
            Map<String, String> autoCamMap = ruleCaService.queryAutoCamMap();
            filteredRvDetailList = rvDetailList.stream()
                    .filter(rvDetail -> !autoCamMap.containsKey(rvDetail.getCam()))
                    .collect(Collectors.toList());
        } else {
            filteredRvDetailList = rvDetailList;
        }

        List<StacFormRvDetail> rvDetailList1 = rvDetailService.setInProcInfo("", filteredRvDetailList, excludeInProc);
        List<StacFormRvDetail> result = new ArrayList<>();
        //按银行流水号排序
        if (CollUtil.isNotEmpty(rvDetailList1)) {
            result.addAll(rvDetailList1);
            result.sort(Comparator.nullsFirst(Comparator.comparing(StacFormRvDetail::getBankrefid, Comparator.nullsLast(Comparator.naturalOrder()))));
            // 使用Map来按银行流水ID分组RV单，并检查是否需要清账
            Map<String, List<StacFormRvDetail>> groupedByBankTransaction = result.stream()
                    .collect(Collectors.groupingBy(StacFormRvDetail::getBankrefid));

            // 过滤掉所有银行流水对应的RV单均不需要清账的行项目
            Set<String> unNeedStacBankrefIdSet = groupedByBankTransaction.entrySet().stream()
                    .filter(entry -> entry.getValue().stream().allMatch(rvDetail -> StacConstant.STAC_UN_NEED.equals(rvDetail.getStacStatus())))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toSet());
            int index = 1;
            Map<String, String> vkorgMap = new HashMap<>();
            List<MasterData> vkorgList = acrcMdmService.queryVkorg();
            if (CollUtil.isNotEmpty(vkorgList)) {
                vkorgList.forEach(item -> vkorgMap.put(item.getValue(), item.getLabel()));
            }
            Map<String, String> kunnrMap = new HashMap<>();
            for (StacFormRvDetail item : result) {
                if (StringUtils.isNotEmpty(item.getVkorg())) {
                    item.setVkorgTxt(vkorgMap.get(item.getVkorg()));
                }
                String rvKunnr = item.getKunnr();
                if (StringUtils.isNotEmpty(rvKunnr)) {
                    if (kunnrMap.containsKey(rvKunnr)) {
                        item.setKunnrTxt(kunnrMap.get(rvKunnr));
                    } else {
                        String kunnrTxt = acrcMdmService.queryCustomerName(rvKunnr);
                        item.setKunnrTxt(kunnrTxt);
                        kunnrMap.put(rvKunnr, kunnrTxt);
                    }
                }
                item.setBusChack(StacConstant.ENABLE);
                item.setFsscChack(StacConstant.ENABLE);
                item.setRvId(index++);
                if (StacConstant.STAC_UN_NEED.equals(item.getStacStatus())) {
                    item.setBusChack(StacConstant.DISABLED);
                    item.setFsscChack(StacConstant.DISABLED);
                }
            }
            // 根据过滤后的银行流水ID列表，过滤原始列表
            resultMsg.setEmType(StacConstant.COMM_RESULT_S);
            resultMsg.setRvDetailList(result);

            if (CollUtil.isNotEmpty(unNeedStacBankrefIdSet)) {
                //统计不需要清账的银行流水金额
                List<StacFormRvDetail> result1 = result.stream()
                        .filter(rvDetail -> !unNeedStacBankrefIdSet.contains(rvDetail.getBankrefid())).toList();
                index = 1;
                for (StacFormRvDetail item : result1) {
                    item.setRvId(index++);
                }
                resultMsg.setRvDetailList(result1);
            }
            return resultMsg;
        }
        resultMsg.setEmType(StacConstant.COMM_RESULT_S);
        resultMsg.setRvDetailList(result);
        return resultMsg;
    }

    @Override
    public StacResultMsg unClearVatInfo(String vkorg, String kunnr, String kkber) {
        StacResultMsg resultMsg = new StacResultMsg();
        resultMsg.setEmMsg(StacConstant.COMM_RESULT_E);
        //获取SAP未清项
        List<StacFormPayDetail> payDetailList = new ArrayList<>();
        List<UnpaidResult> unpaidResults = new ArrayList<>();
        UnpaidParam param = new UnpaidParam();
        param.setImVkorg(vkorg);
        param.setImKunnr(kunnr);
        param.setImKkber(kkber);
        //获取SAP未清项
        ReturnMsg msg = callSapUnpaid(MuleServiceNameAcrcEnum.SYN_FICO_VOUCHER.getServiceName(), param);
        if (StacConstant.COMM_RESULT_E.equals(msg.getEmType())) {
            //SAP返回异常，则不再继续执行
            resultMsg.setEmMsg(msg.getEmMsg());
            return resultMsg;
        }
        CollUtil.addAll(unpaidResults, msg.getUnpaidResults());
        if (CollUtil.isNotEmpty(unpaidResults)) {
            List<UnpaidResult> list = unpaidResults.stream().filter(item -> StringUtils.isEmpty(item.getUmskz())
                    && StringUtils.isNotEmpty(item.getVatnum())).toList();
            if (CollUtil.isNotEmpty(list)) {
                Map<String, MasterData> kkberYlineMap = acrcMdmService.queryYlineByKkber(kkber);
                String bu;
                if(ObjectUtil.isNotEmpty(kkberYlineMap) && kkberYlineMap.containsKey(kkber)){
                    bu = kkberYlineMap.getOrDefault(kkber, new MasterData("", "")).getValue();
                } else {
                    bu = null;
                }
                Map<String, String> docTypMap = acrcMdmService.loadDictDataMap(DictConstant.DOC_TYP);
                list.forEach(item -> {
                    StacFormPayDetail payDetail = new StacFormPayDetail();
                    payDetail.setDoctyp(StacConstant.DOC_TYPE_1);
                    payDetail.setDoctypTxt(docTypMap.get(payDetail.getDoctyp()));
                    payDetail.setVkorg(vkorg);
                    payDetail.setKunnr(kunnr);
                    payDetail.setInvoicenum(item.getVatnum());
                    payDetail.setWrbtrVat(item.getWrbtrVat());
                    payDetail.setZivdate(item.getZivdate());//增值税发票日期
                    if (StringUtils.isNotEmpty(kkber)) {
                        payDetail.setKkber(kkber);
                    }else{
                        payDetail.setKkber(item.getKkber());
                    }
                    payDetail.setBu(bu);
                    payDetailList.add(payDetail);
                });
            }
        }

        resultMsg.setEmType(StacConstant.COMM_RESULT_S);
        resultMsg.setPayDetailList(payDetailList);
        return resultMsg;
    }

    /**
     * 款项合并时调用
     *
     * @param vkorg
     * @param kunnr
     * @param excludeInProc
     * @return
     */
    public StacResultMsg unpaidRvForMerge(String vkorg, String kunnr, boolean excludeInProc) {
        // 调用通用方法，排除自动清账的RV单
        return unpaidRv(vkorg, kunnr, excludeInProc, true);
    }

    @Override
    public ReturnMsg callSapUnpaid(String serviceName, UnpaidParam param) {
        String esbAddress = acrcMdmService.getEsbAddress(AcrcMuleRequestUriConstant.MULE_UNPAID);
        if (StringUtils.isEmpty(esbAddress)) {
            //未获取到ESB请求地址，返回空集合
            ReturnMsg returnMsg = new ReturnMsg();
            returnMsg.setEmMsg(StacConstant.COMM_RESULT_E);
            returnMsg.setEmMsg("未获取到ESB请求地址");
            return returnMsg;
        }
        List<UnpaidParamVbeln> itMain = param.getItMain();
        if (CollUtil.isEmpty(itMain)) {
            CustomerDTO dto = acrcMdmService.queryCustomerInfo(param.getImBukrs(), param.getImVkorg(), param.getImKunnr(), param.getImKkber());
            //请求参数
            param.setImBukrs(dto.getBukrs());//公司代码
            param.setImKonzs(dto.getGrpDesc());//组代码/集团
            param.setImKdgrp(dto.getSysCode());//客户组/所属系统
        }

        //请求头
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, AcrcMuleRequestUriConstant.SOURCE_SYS_ID_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, AcrcMuleRequestUriConstant.TARGET_SYS_ID_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, serviceName);
        String jsonStr = JSONUtil.toJsonStr(param);
        String resultStr = muleService.doPost(esbAddress, jsonStr, header, "查询SAP未清项接口", InterfaceType.STAC_RV_DATA);
        if (MuleServiceNameAcrcEnum.SYN_FICO_VOUCHER.getServiceName().equals(serviceName)) {
            return JacksonUtils.toObj(resultStr, ReturnMsg.class);
        }
        return JSONUtil.toBean(resultStr, ReturnMsg.class);
    }

    @Override
    public StacResultDTO accountVoucher(AcrcStacForm stacForm) {
        StacResultDTO returnMsg = new StacResultDTO();
        String eabAccountVoucher = acrcMdmService.getEsbAddress(AcrcMuleRequestUriConstant.MULE_ACCOUNT_VOUCHER);
        if (StringUtils.isEmpty(eabAccountVoucher)) {
            returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1);
            returnMsg.setErrorMsg("未配置mule请求地址");
            //未获取到ESB请求地址，返回空集合
            return returnMsg;
        }

        List<StacFormRvDetail> rvDetailList = stacForm.getRvDetailList();
        //设置调用SAP的行项目号
        List<StacFormPayDetail> payDetailList = stacForm.getPayDetailList();

        if(CollUtil.isEmpty(rvDetailList) || CollUtil.isEmpty(payDetailList)){
            returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1);
            returnMsg.setErrorMsg("rv单或者未清付款明细为空！");
            return returnMsg;
        }

        //凭证类型，凭证类型，P-记账、C-清账、R-冲销,N强制结束
        String voucherType = stacForm.getVoucherType();

        //RV单与应收明细的关联单号
        String businessId = stacForm.getBusinessId();
        //记账日期
        Date budat = stacForm.getBudat();
        //请求参数
        StacVoucherSap voucherSap = new StacVoucherSap();
        voucherSap.setImFlag(voucherType);
        if (StacConstant.VOUCHER_OPERATE_P.equals(voucherType)) {
            List<StacItemOperateP> list = new ArrayList<>();
            //记账操作
            CollUtil.addAll(list, rvDetailService.convertRvItemDataP(businessId, budat, rvDetailList));
            String waers = "";
            List<StacFormRvDetail> temp = rvDetailList.stream().filter(item -> StringUtils.isNotEmpty(item.getWaers())).toList();
            if (CollUtil.isNotEmpty(temp)) {
                waers = temp.getFirst().getWaers();
            }
            list.addAll(payDetailService.convertPayItemDataP(businessId, waers, budat, payDetailList));
            voucherSap.setItFlagP(list);
        } else if (StacConstant.VOUCHER_OPERATE_C.equals(voucherType)) {
            //清账操作
            List<StacItemOperateC> list = new ArrayList<>();
            list.addAll(rvDetailService.convertRvItemDataC(businessId, budat, rvDetailList));
            list.addAll(payDetailService.convertPayItemDataC(businessId, budat, payDetailList));
            voucherSap.setItFlagC(list);
        } else if (StacConstant.VOUCHER_OPERATE_R.equals(voucherType)) {
            //冲销操作
            List<StacItemOperateR> list = new ArrayList<>();
            CollUtil.addAll(list, payDetailService.convertPayItemDataR(businessId, payDetailList));
            voucherSap.setItFlagR(list);
        } else if (StacConstant.FORCE_END.equals(voucherType)) {
            //强制冲销结束
            List<StacItemForceEnd> list = new ArrayList<>();
            list.addAll(payDetailService.convertPayItemDataForceEnd(businessId, payDetailList));
            list.addAll(rvDetailService.convertRvItemDataForceEnd(businessId, rvDetailList));
            voucherSap.setItMain(list);
        }
        //请求头
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.ACCOUNT_DEDUCTION.getServiceName());
        // 创建JSON配置对象
        JSONConfig config = new JSONConfig();
        // 设置日期格式
        config.setDateFormat("yyyyMMdd");
//        voucherSap.setImFlag("C");
//        voucherSap.setItFlagC(null);
//        voucherSap.setItFlagR(null);
//        voucherSap.setItFlagP(null);
//        voucherSap.setItMain(null);
        String jsonStr = JSONUtil.toJsonStr(voucherSap, config);
        //保存日志，记录10天
        saveLogs(jsonStr, businessId, voucherType, AcrcConstant.MSG_TYPE_INFO);
        String resultStr = muleService.doPost(eabAccountVoucher, jsonStr, header, "记账、清账接口", InterfaceType.STAC_RV_DATA);
        log.error("清账接口返回：" + resultStr);
        ReturnMsg bean = JSONUtil.toBean(resultStr, ReturnMsg.class);
        if (StacConstant.COMM_RESULT_S.equals(bean.getEmType())) {
            returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_S);
        } else {
            //125909 需要结束等待节点,流转至共享中心节点
            String realBusinessId = StacUtil.getBusinessId(businessId);
            CommCcpHead ccpHead = headService.searchHeadByBusinessId(realBusinessId);
            if (ObjectUtil.isNotEmpty(ccpHead) && StringUtils.isNotEmpty(ccpHead.getFlowInstanceId())) {
                processService.completeWaitTask(ccpHead.getFlowInstanceId(), StacConstant.COMM_RESULT_Y);
            }
            returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1);
        }
        returnMsg.setErrorMsg(bean.getEmMsg());
        return returnMsg;
    }

    @Override
    public StacResultDTO accountVoucherV1(AcrcStacForm stacForm) {
        StacResultDTO returnMsg = new StacResultDTO();
        String eabAccountVoucher = acrcMdmService.getEsbAddress(AcrcMuleRequestUriConstant.MULE_ACCOUNT_VOUCHER);
        if (StringUtils.isEmpty(eabAccountVoucher)) {
            returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1);
            returnMsg.setErrorMsg("未配置mule请求地址");
            //未获取到ESB请求地址，返回空集合
            return returnMsg;
        }

        List<StacFormRvDetail> rvDetailList = stacForm.getRvDetailList();
        //设置调用SAP的行项目号
        List<StacFormPayDetail> payDetailList = stacForm.getPayDetailList();

        List<AcrcFormPaymentCollectionZk> zkList = stacForm.getZkList();

        if(CollUtil.isEmpty(rvDetailList) || CollUtil.isEmpty(payDetailList)){
            returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1);
            returnMsg.setErrorMsg("rv单或者未清付款明细为空！");
            return returnMsg;
        }

        String bukrs = rvDetailList.getFirst().getBukrs();

        //凭证类型，凭证类型，P-记账、C-清账、R-冲销,N强制结束
        String voucherType = stacForm.getVoucherType();

        //RV单与应收明细的关联单号
        String businessId = stacForm.getBusinessId();
        //记账日期
        Date budat = stacForm.getBudat();
        //请求参数
        StacVoucherSap voucherSap = new StacVoucherSap();
        voucherSap.setImFlag(voucherType);
        if (StacConstant.VOUCHER_OPERATE_P.equals(voucherType)) {
            List<StacItemOperateP> list = new ArrayList<>();
            //记账操作
            CollUtil.addAll(list, rvDetailService.convertRvItemDataP(businessId, budat, rvDetailList));
            String waers = "";
            List<StacFormRvDetail> temp = rvDetailList.stream().filter(item -> StringUtils.isNotEmpty(item.getWaers())).toList();
            if (CollUtil.isNotEmpty(temp)) {
                waers = temp.getFirst().getWaers();
            }
            list.addAll(payDetailService.convertPayItemDataP(businessId, waers, budat, payDetailList));
            voucherSap.setItFlagP(list);
        } else if (StacConstant.VOUCHER_OPERATE_C.equals(voucherType)) {
            //清账操作
            List<StacItemOperateC> list = new ArrayList<>();
            list.addAll(rvDetailService.convertRvItemDataC(businessId, budat, rvDetailList));
            list.addAll(payDetailService.convertPayItemDataC(businessId, budat, payDetailList));
            list.addAll(convertZkItemDataC(businessId, bukrs, budat, zkList));
            voucherSap.setItFlagC(list);
        } else if (StacConstant.VOUCHER_OPERATE_R.equals(voucherType)) {
            //冲销操作
            List<StacItemOperateR> list = new ArrayList<>();
            CollUtil.addAll(list, payDetailService.convertPayItemDataR(businessId, payDetailList));
            voucherSap.setItFlagR(list);
        } else if (StacConstant.FORCE_END.equals(voucherType)) {
            //强制冲销结束
            List<StacItemForceEnd> list = new ArrayList<>();
            list.addAll(payDetailService.convertPayItemDataForceEnd(businessId, payDetailList));
            list.addAll(rvDetailService.convertRvItemDataForceEnd(businessId, rvDetailList));
            voucherSap.setItMain(list);
        }
        //请求头
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.ACCOUNT_DEDUCTION.getServiceName());
        // 创建JSON配置对象
        JSONConfig config = new JSONConfig();
        // 设置日期格式
        config.setDateFormat("yyyyMMdd");
        String jsonStr = JSONUtil.toJsonStr(voucherSap, config);
        //保存日志，记录10天
        saveLogs(jsonStr, businessId, voucherType, AcrcConstant.MSG_TYPE_INFO);
        String resultStr = muleService.doPost(eabAccountVoucher, jsonStr, header, "记账、清账接口", InterfaceType.STAC_RV_DATA);
        log.error("清账接口返回：" + resultStr);
        ReturnMsg bean = JSONUtil.toBean(resultStr, ReturnMsg.class);
        if (StacConstant.COMM_RESULT_S.equals(bean.getEmType())) {
            returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_S);
        } else {
            //125909 需要结束等待节点,流转至共享中心节点
            String realBusinessId = StacUtil.getBusinessId(businessId);
            CommCcpHead ccpHead = headService.searchHeadByBusinessId(realBusinessId);
            if (ObjectUtil.isNotEmpty(ccpHead) && StringUtils.isNotEmpty(ccpHead.getFlowInstanceId())) {
                processService.completeWaitTask(ccpHead.getFlowInstanceId(), StacConstant.COMM_RESULT_Y);
            }
            returnMsg.setErrorCode(StacConstant.CHECK_STAC_AMOUNT_CODE_E_1);
        }
        returnMsg.setErrorMsg(bean.getEmMsg());
        return returnMsg;
    }

    List<StacItemOperateC> convertZkItemDataC(String businessId, String bukrs, Date budat, List<AcrcFormPaymentCollectionZk> zkList){
        List<StacItemOperateC> list = new ArrayList<>();
        if (CollUtil.isEmpty(zkList)) {
            return list;
        }
        Map<String, String> docTypMap = acrcMdmService.loadDictDataMap(DictConstant.DOC_TYP);
        zkList.forEach(item -> {
            StacItemOperateC bean = new StacItemOperateC();
            bean.setVkorg(item.getSalesOrg());
            bean.setBukrs(bukrs);
            bean.setNum(businessId);
            bean.setSid(item.getId().toString());
            bean.setBudat(budat);
            bean.setKunnr(item.getStacCust());
            bean.setZtype(StrUtil.toString(item.getDocType()));
            bean.setZttxt(docTypMap.get(item.getDocType()));//单据类型描述
            bean.setVatnum(null);
            bean.setWrbtrVat(item.getDeductionAmount());
            bean.setWrbtrUpt(item.getDeductionAmount());
//            if (StacConstant.DOC_TYPE_1.equals(item.getDoctyp()) && ObjectUtil.isNotEmpty(item.getShareAmount())) {
//                bean.setWrbtrUpt(item.getShareAmount());
//            }
//            if (ObjectUtil.isNotEmpty(item.getHasLimitAmount()) && StacConstant.HAS_LIMIT_AMOUNT_1 == item.getHasLimitAmount()) {
//                bean.setWcbs(StacConstant.SAP_LIMIT_FLAG);
//            }
            list.add(bean);
        });
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setToEccInfo(boolean saveDraft, boolean partStac, AcrcStacForm stacForm) {
        List<StacFormRvDetail> rvDetailList = stacForm.getRvDetailList();
        //判断RV单是不是匹配的是不是回款明细信息
        boolean mtchPc = CollUtil.isNotEmpty(rvDetailList) && rvDetailList.stream().anyMatch(
                item -> StacConstant.MTCH_DATA_TYPE_PC.equals(item.getMtchDataType()));
        //生成RV单与应收明细的关联单号
        StacFormRvDetail first = stacForm.getRvDetailList().getFirst();
        String subProcBusid = first.getSubProcBusid();
        if (StringUtils.isEmpty(subProcBusid)) {
            //生成RV单与应收明细的关联单号
            subProcBusid = genStacRefBusId(first, StacConstant.SEARCH_HIS_FLAG_TRUE, StacConstant.INDEX);
        }
        //获取业务单号
        stacForm.setBusinessId(subProcBusid);
        try {
            String qzBusinessId = CollUtil.isNotEmpty(rvDetailList) ? rvDetailList.getFirst().getBusinessId() : null;

            //设置状态为清账中，设置RV单与应收明细的关联单号，设置toecc行号
            rvDetailService.setToEccInfo(rvDetailList, subProcBusid);
            stacForm.setRvDetailList(rvDetailList);

            //设置BusinessId和行项目编号
            CustomerDTO dto = acrcMdmService.queryCustomerInfo(first.getBukrs(),
                    first.getVkorg(), first.getKunnr(), first.getKkber());
            String bukrs = first.getBukrs();
            String vkorg = first.getVkorg();
            String kunnr = first.getKunnr();
            String bu = first.getBu();
            String kkber = first.getKkber();

            BigDecimal rvTotalAmount = rvDetailService.getRvTotalAmount(rvDetailList);

            List<AcrcFormPaymentCollectionZk> zkList = stacForm.getZkList();
            List<AcrcFormPaymentCollectionInvoice> invoiceList = stacForm.getInvoiceList();

            //设置toecc行号
            List<StacFormPayDetail> payDetailList = StacUtil.convertZkInvoiceToPayDetail(invoiceList);
            stacForm.setPayDetailList(stacForm.getPayDetailList());

            //应收明细单合计金额
            BigDecimal payTotalAmount = BigDecimal.ZERO;

            if (!mtchPc) {
                payTotalAmount = payDetailService.getPayTotalAmount(payDetailList);

                BigDecimal payAmount = BigDecimal.ZERO;
                int payIndex = 1;
                for (StacFormPayDetail payDetail : payDetailList) {
                    payDetail.setPayId(payIndex);
                    payDetail.setToeccLinenum("P" + (payIndex++));
                    payDetail.setSid(payDetail.getToeccLinenum());
                    payDetail.setBusinessId(subProcBusid);
                    payDetail.setBukrs(bukrs);//公司代码
                    payDetail.setVkorg(vkorg);
                    payDetail.setKunnr(kunnr);//客户
                    payDetail.setBu(bu);
                    payDetail.setKkber(kkber);
                    payDetail.setDoctyp(StacConstant.DOC_TYPE_1);
                    if (ObjectUtil.isNotEmpty(dto)) {
                        payDetail.setKonzs(dto.getGrpDesc());
                        payDetail.setKdgrp(dto.getSysCode());
                    }
                    payDetail.setCreateBy(first.getCreateBy());
                    payDetail.setUpdateBy(first.getCreateBy());
                    //保存数据，或清账前，设置清账状态为空，SAP接口返回消息为空
    //                payDetail.setToeccType(StacConstant.EMPTY_STR);
    //                payDetail.setToeccMsg(StacConstant.EMPTY_STR);
                    if (StacConstant.DOC_TYPE_1.equals(payDetail.getDoctyp())) {
                        //单据类型为金税票号时，统计SAP发票未清金额
                        payAmount = NumberUtil.add(payAmount, payDetail.getWrbtrVat());
                    } else if (!StacConstant.DOC_TYPE_6.equals(payDetail.getDoctyp())) {
                        //单据类型非金税票号，尾差调整时，获取单据金额
                        payAmount = NumberUtil.add(payAmount, payDetail.getDocAmount());
                    }
                }
                //判断是否为部分清账
                if (saveDraft) {
                    rvDetailList.forEach(item -> item.setPartStac(partStac ? StacConstant.COMM_RESULT_Y : StacConstant.COMM_RESULT_N));
                    if (partStac) {
                        // 是否是否包含部分清账，更新单据的部分清账标记
                        procService.update(new LambdaUpdateWrapper<StacFormProc>()
                                .set(StacFormProc::getPartStac, AcrcConstant.COMM_YES_NUMBER)
                                .eq(StacFormProc::getBusinessId, first.getBusinessId()));
                        headService.update(new LambdaUpdateWrapper<CommCcpHead>()
                                .set(CommCcpHead::getPartStac, AcrcConstant.COMM_YES_NUMBER)
                                .eq(CommCcpHead::getBusinessId, first.getBusinessId()));
                    }
                } else {
                    //小于，返回-1，大于，返回1，等于，返回0
                    int compare = rvTotalAmount.compareTo(payAmount);
                    // 这边判断的时候金税发票金额都是按原金额，不是修正金额
                    if ((compare > 0 &&
                            payDetailList.stream().allMatch(item -> ObjectUtil.isNotEmpty(item.getHasLimitAmount()) &&
                                    StacConstant.NO_LIMIT_AMOUNT_0 == item.getHasLimitAmount())) ||
                            (compare < 0 &&
                                    payDetailList.stream().anyMatch(item -> (ObjectUtil.isEmpty(item.getHasLimitAmount()) ||
                                            StacConstant.NO_LIMIT_AMOUNT_0 == item.getHasLimitAmount()) &&
                                            ObjectUtil.isNotEmpty(item.getShareAmount())))) {
                        //1、RV单金额＞金税发票金额，所有行项目不包含尾差标识
                        //2、RV单金额＜金税发票金额，任一不包含尾差标识，存在修正金额
                        rvDetailList.forEach(item -> item.setPartStac(StacConstant.COMM_RESULT_Y));
                        // 是否是否包含部分清账，更新单据的部分清账标记
                        procService.update(new LambdaUpdateWrapper<StacFormProc>()
                                .set(StacFormProc::getPartStac, AcrcConstant.COMM_YES_NUMBER)
                                .eq(StacFormProc::getBusinessId, first.getBusinessId()));
                        headService.update(new LambdaUpdateWrapper<CommCcpHead>()
                                .set(CommCcpHead::getPartStac, AcrcConstant.COMM_YES_NUMBER)
                                .eq(CommCcpHead::getBusinessId, first.getBusinessId()));
                    }
                }
            }else{
                //如果是匹配的AR10数据，那就要用ar10的发票和账扣数据来计算
                payTotalAmount = getPayTotalAmountByPc(invoiceList, zkList);

                BigDecimal payAmount = BigDecimal.ZERO;
                int payIndex = 1;
                for (AcrcFormPaymentCollectionInvoice invoice : invoiceList) {
                    invoice.setToeccLinenum("P" + (payIndex++));
                    invoice.setSid(invoice.getToeccLinenum());
                    invoice.setSubProcBusid(subProcBusid);
                    invoice.setCreateBy(first.getCreateBy());
                    invoice.setUpdateBy(first.getCreateBy());
                    if (1 == NumberUtil.nullToZero(invoice.getPartStac())) {
                        payAmount = NumberUtil.add(payAmount, invoice.getClearAmount());
                    }else{
                        payAmount = NumberUtil.add(payAmount, invoice.getSapVatAmount());
                    }
                }
                //判断是否为部分清账
                if (saveDraft) {
                    rvDetailList.forEach(item -> item.setPartStac(partStac ? StacConstant.COMM_RESULT_Y : StacConstant.COMM_RESULT_N));
                    if (partStac) {
                        // 是否是否包含部分清账，更新单据的部分清账标记
                        procService.update(new LambdaUpdateWrapper<StacFormProc>()
                                .set(StacFormProc::getPartStac, AcrcConstant.COMM_YES_NUMBER)
                                .eq(StacFormProc::getBusinessId, first.getBusinessId()));
                        headService.update(new LambdaUpdateWrapper<CommCcpHead>()
                                .set(CommCcpHead::getPartStac, AcrcConstant.COMM_YES_NUMBER)
                                .eq(CommCcpHead::getBusinessId, first.getBusinessId()));
                    }
                } else {
                    //小于，返回-1，大于，返回1，等于，返回0
                    int compare = rvTotalAmount.compareTo(payAmount);
                    // 这边判断的时候金税发票金额都是按原金额，不是修正金额
                    if ((compare > 0 &&
                            invoiceList.stream().allMatch(item -> ObjectUtil.isNotEmpty(item.getHasLimitAmount()) &&
                                    StacConstant.NO_LIMIT_AMOUNT_0 == item.getHasLimitAmount())) ||
                            (compare < 0 &&
                                    invoiceList.stream().anyMatch(item -> (ObjectUtil.isEmpty(item.getHasLimitAmount()) ||
                                            StacConstant.NO_LIMIT_AMOUNT_0 == item.getHasLimitAmount()) &&
                                            ObjectUtil.isNotEmpty(item.getShareAmount())))) {
                        //1、RV单金额＞金税发票金额，所有行项目不包含尾差标识
                        //2、RV单金额＜金税发票金额，任一不包含尾差标识，存在修正金额
                        rvDetailList.forEach(item -> item.setPartStac(StacConstant.COMM_RESULT_Y));
                        // 是否是否包含部分清账，更新单据的部分清账标记
                        procService.update(new LambdaUpdateWrapper<StacFormProc>()
                                .set(StacFormProc::getPartStac, AcrcConstant.COMM_YES_NUMBER)
                                .eq(StacFormProc::getBusinessId, first.getBusinessId()));
                        headService.update(new LambdaUpdateWrapper<CommCcpHead>()
                                .set(CommCcpHead::getPartStac, AcrcConstant.COMM_YES_NUMBER)
                                .eq(CommCcpHead::getBusinessId, first.getBusinessId()));
                    }
                }

                if(CollUtil.isNotEmpty(zkList)){
                    for(AcrcFormPaymentCollectionZk zk : zkList){
                        zk.setStacBusinessId(qzBusinessId);
                        zk.setSubProcBusid(subProcBusid);
                    }
                    pcZkService.saveOrUpdateBatch(zkList);
                }

                //更新回款明细发票信息
                if (CollUtil.isNotEmpty(invoiceList)) {
                    for(AcrcFormPaymentCollectionInvoice invoice : invoiceList){
                        invoice.setStacBusinessId(qzBusinessId);
                        invoice.setSubProcBusid(subProcBusid);
                    }
                    pcInvoiceService.saveOrUpdateBatch(invoiceList);
                }
            }

            //保存数据
            rvDetailService.saveOrUpdateBatch(rvDetailList);
            payDetailService.saveOrUpdateBatch(payDetailList);
            //更新回款发票信息
            StacFormProc formProc = procService.queryStacFormById(subProcBusid);
            if (ObjectUtil.isEmpty(formProc)) {
                formProc = new StacFormProc();
            }
            formProc.setBukrs(bukrs);
            formProc.setKkber(kkber);
            formProc.setBankrefid(first.getBankrefid());
            if (ObjectUtil.isNotEmpty(dto)) {
                formProc.setKonzs(dto.getGrpDesc());
                formProc.setKdgrp(dto.getSysCode());
                formProc.setKdgrpTxt(dto.getSysTxt());
            }
//            formProc.setKvgr3(stacForm.getProcInfo().getKvgr3());
            MdmCustomerSales mdmCustomerSales = BatchFormUtils.queryMdmCustSales(
                    first.getVkorg(), first.getBukrs(), first.getKunnr(), first.getBu());
            if (ObjectUtil.isNotEmpty(mdmCustomerSales)) {
                formProc.setKvgr3(mdmCustomerSales.getKvgr3());
            }
            formProc.setVkorg(vkorg);
            formProc.setKunnr(kunnr);
            formProc.setBudat(stacForm.getBudat());
            formProc.setBu(bu);//事业部
            formProc.setBusinessId(subProcBusid);
            formProc.setRvTotalAmount(rvTotalAmount);
            formProc.setPayTotalAmount(payTotalAmount);
            procService.saveOrUpdate(formProc);
            return true;
        } catch (Exception e) {
            log.error("数据保存异常，不能创建记账、清账凭证:" + e.getMessage());
            return false;
        }
    }

    private BigDecimal getPayTotalAmountByPc(List<AcrcFormPaymentCollectionInvoice> invoiceList, List<AcrcFormPaymentCollectionZk> zkList){
        BigDecimal invoiceAmt = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(invoiceList)) {
            invoiceAmt = invoiceList.stream().map(item -> {
                BigDecimal amount = NumberUtil.nullToZero(item.getSapVatAmount());
                int partStac = NumberUtil.nullToZero(item.getPartStac());
                if (1 == partStac) {
                    //如已维护修正金额，则取修改金额
                    amount = NumberUtil.nullToZero(item.getClearAmount());
                    if (ObjectUtil.isNotEmpty(item.getShareAmount())) {
                        amount = NumberUtil.nullToZero(item.getShareAmount());
                    }
                    item.setUsedAmount(amount);
                }
                return amount;
            }).reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        BigDecimal zkAmt = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(zkList)) {
            zkAmt = zkList.stream().map(item ->
                    NumberUtil.nullToZero(item.getDeductionAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        return invoiceAmt.add(zkAmt);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EsbReturnMsg receiveVoucher(List<StacResult> list) {
        EsbReturnMsg returnMsg = new EsbReturnMsg();
        ResponseResult result = new ResponseResult();
        StacResult first = list.getFirst();
        String stacBusinessId = first.getNum();
        String flag = first.getFlag();//操作类型：P-记账、C-清账、R-冲销
        List<StacFormPayDetail> payDetails = payDetailService.queryStacPayDataById(stacBusinessId);
        if (CollUtil.isEmpty(payDetails)) {
            result.setResponseDesc("按流程单号：" + stacBusinessId + "获取表单数据异常");
            result.setResponseCode(StacConstant.COMM_RESULT_E);
            returnMsg.setRspRslt(result);
            return returnMsg;
        }

        //AR10添加回款明细获取流程处理
        List<AcrcFormPaymentCollectionInvoice> pcInvoiceList = pcInvoiceService.list(
                new LambdaQueryWrapper<AcrcFormPaymentCollectionInvoice>()
                        .eq(AcrcFormPaymentCollectionInvoice::getSubProcBusid, stacBusinessId));
        Map<Long, AcrcFormPaymentCollectionInvoice> pcInvoiceMap = new HashMap<>();
        if (CollUtil.isNotEmpty(pcInvoiceList)) {
            pcInvoiceMap = pcInvoiceList.stream()
                    .collect(Collectors.toMap(
                            AcrcFormPaymentCollectionInvoice::getId,  // key: 主键ID
                            Function.identity(),                       // value: 对象本身
                            (existing, replacement) -> existing        // 如果key冲突，保留已有的
                    ));
        }
        List<AcrcFormPaymentCollectionInvoice> pcInvoiceUpdateList = new ArrayList<>();

        //将SAP返回数据转换成<Sid, ZSAR0025>格式
        Map<String, StacResult> resultMap = new HashMap<>();
        //用户记录SID，冲销时传输,key为记账凭证、记账预提接单，value为R1,R2,R3的形式
        Map<String, String> sidMap = new HashMap<>();
        int index = 1;
        String itemKey = "%s-%s";
        for (StacResult item : list) {
            resultMap.put(item.getSid(), item);
            int finalIndex = index++;
            //key不存在时，将key，value添加到map中
            sidMap.computeIfAbsent(String.format(itemKey, item.getBelnrZq(), item.getBelnrYt()), k -> "R" + finalIndex);
        }
        //更新记账凭证
        boolean voucherOperateP = StacConstant.VOUCHER_OPERATE_P.equals(flag);
        //更新清账凭证
        boolean voucherOperateC = StacConstant.VOUCHER_OPERATE_C.equals(flag);
        List<StacFormPayDetail> updateList = new ArrayList<>();
        Date vbelnDate = DateUtils.getNowDate();
        Map<Long, AcrcFormPaymentCollectionInvoice> finalPcInvoiceMap = pcInvoiceMap;
        payDetails.forEach(item -> {
            if (voucherOperateP) {
                if (resultMap.containsKey(item.getToeccLinenum())) {
                    StacResult stacResult = resultMap.get(item.getToeccLinenum());
//                    item.setToeccMsg(stacResult.getMsg());
//                    item.setToeccType(stacResult.getReturnType());
                    String msg = stacResult.getMsg();
                    if (StacConstant.COMM_RESULT_S.equals(stacResult.getMsg())) {
                        msg = "记账成功！";
                    }
                    item.setToeccMsgJz(msg);
                    item.setToeccTypeJz(stacResult.getReturnType());
                    //记账操作更新SID
                    String key = String.format(itemKey, stacResult.getBelnrZq(), stacResult.getBelnrYt());
                    item.setSid(sidMap.get(key));
                    item.setVbelnDate(vbelnDate);
                    item.setBelnrZq(stacResult.getBelnrZq());
                    item.setGjahrZq(stacResult.getGjahrZq());
                    updateList.add(item);
                }
            } else if (voucherOperateC) {
                item.setBelnrQz(first.getBelnrQz());
                item.setGjahrQz(first.getGjahrQz());
                item.setToeccType(first.getReturnType());
                item.setToeccMsg(StringUtils.substring(first.getMsg(), 0, 100));
                item.setBusinessId(stacBusinessId);
                updateList.add(item);
            }

            //AR10处理
            if(null != item.getPcInvoiceId() && finalPcInvoiceMap.containsKey(item.getPcInvoiceId())){
                AcrcFormPaymentCollectionInvoice pcInvoice = finalPcInvoiceMap.get(item.getPcInvoiceId());
                if(ObjectUtil.isNotEmpty(pcInvoice)){
                    pcInvoice.setToeccMsgJz(item.getToeccMsgJz());
                    pcInvoice.setToeccTypeJz(item.getToeccTypeJz());
                    pcInvoice.setSid(item.getSid());
                    pcInvoice.setVbelnDate(item.getVbelnDate());
                    pcInvoice.setBelnrZq(item.getBelnrZq());
                    pcInvoice.setGjahrZq(item.getGjahrZq());
                    pcInvoice.setBelnrQz(item.getBelnrQz());
                    pcInvoice.setGjahrQz(item.getGjahrQz());
                    pcInvoice.setToeccType(item.getToeccType());
                    pcInvoice.setToeccMsg(item.getToeccMsg());
                    pcInvoiceUpdateList.add(pcInvoice);
                }
            }
        });
        if (CollUtil.isEmpty(updateList)) {
            result.setResponseDesc("按流程单号：" + stacBusinessId + "更新数据，未匹配到可更新的数据");
            result.setResponseCode(StacConstant.COMM_RESULT_E);
            returnMsg.setRspRslt(result);
            return returnMsg;
        }
        payDetailService.updateBatchVoucher(updateList);

        //AR10数据更新
        if (CollUtil.isNotEmpty(pcInvoiceUpdateList)) {
            pcInvoiceService.saveOrUpdateBatch(pcInvoiceUpdateList);
        }
        boolean successFlag = updateList.stream().allMatch(item ->
                (StacConstant.VOUCHER_OPERATE_C.equals(flag) && StacConstant.COMM_RESULT_S.equals(item.getToeccType()))
                        || (StacConstant.VOUCHER_OPERATE_P.equals(flag) && StacConstant.COMM_RESULT_S.equals(item.getToeccTypeJz()))
        );
        boolean generateVoucherRs = true;
        if (successFlag) {
            //处理清账成功
            log.info("generateVoucherSuccess");
            generateVoucherRs = generateVoucherSuccess(voucherOperateP, voucherOperateC, stacBusinessId, updateList);
        } else {
            //处理清账失败
            log.info("generateVoucherFailure");
            generateVoucherRs = generateVoucherFailure(stacBusinessId);
        }

//        result.setResponseDesc("凭证更新成功");
//        result.setResponseCode(StacConstant.COMM_RESULT_S);
//        returnMsg.setRspRslt(result);

        if (generateVoucherRs) {
            result.setResponseDesc("处理清账成功");
            result.setResponseCode(StacConstant.COMM_RESULT_S);
            returnMsg.setRspRslt(result);
        } else {
            result.setResponseDesc("处理清账失败");
            result.setResponseCode(StacConstant.COMM_RESULT_E);
            returnMsg.setRspRslt(result);
        }

        return returnMsg;
    }

    /**
     * 记账，清账成功处理
     * 1、更新RV单状态为清账成功
     * 2、更新应收明细返回类型，接口消息
     * 3、如单据无客户无明细，则流程结束，不进入FOC
     */
    public boolean generateVoucherSuccess(boolean voucherOperateP,
                                          boolean voucherOperateC,
                                          String stacBusinessId,
                                          List<StacFormPayDetail> updateList) {
        boolean rs = true;
        if (voucherOperateC) {
            //更新RV的状态状态
            rvDetailService.update(new LambdaUpdateWrapper<StacFormRvDetail>()
                    .set(StacFormRvDetail::getStacStatus, StacConstant.STAC_DONE)
                    .eq(StacFormRvDetail::getSubProcBusid, stacBusinessId));
            //当前操作为清账，且所有行项目清账成功时
            payDataService.updateHkDataSapWrbtrvat(updateList);

            //更新RV单的清账状态
            List<StacFormRvDetail> rvDetailList = rvDetailService.queryRvDetailByStacBusinessId(stacBusinessId);
            rvDetailList.stream().filter(item -> stacBusinessId.equals(item.getSubProcBusid()))
                    .forEach(item -> item.setStacStatus(StacConstant.STAC_DONE));
            String businessId = rvDetailList.getFirst().getBusinessId();
            //验证银行流水号的所有RV单是否都已清账成功，或维护备注，则流程自动审批完成
            if (rvDetailList.stream().allMatch(item -> (StacConstant.STAC_DONE.equals(item.getStacStatus()) ||
                    StringUtils.isNotEmpty(item.getRemarks())))) {
                AcrcStacForm stacForm = queryStacFormById(businessId);
                //所有行项目都清账完成，按业务单号结束流程
                if (ObjectUtil.isNotEmpty(stacForm) && ObjectUtil.isNotEmpty(stacForm.getProcInfo()) &&
                        ProcessConstants.Status.IN_PROCESS.getState().equals(acrcMdmService.queryProcStatus(businessId))) {
                    List<String> busIdList = new ArrayList<>();
                    busIdList.add(businessId);
                    List<FlowInstance> flowInstances = acrcMdmService.queryProcStatusMap(busIdList);
                    if (CollUtil.isNotEmpty(flowInstances) && ObjectUtil.isNotEmpty(flowInstances.getFirst())) {
                        FlowInstance flowInstance = flowInstances.getFirst();
                        StacFormProc procInfo = stacForm.getProcInfo();
                        if (StacConstant.BUSINESS_TYPE_QZ0103.equals(procInfo.getBusinessType())) {
                            //客户无明细单据，清账成功，自动审批完成
                            //更新银行流水的清账状态
                            procService.update(new LambdaUpdateWrapper<StacFormProc>()
                                    .set(StacFormProc::getStacStatus, StacConstant.STAC_DONE)
                                    .eq(StacFormProc::getBusinessId, businessId));
                            // #7685提交流程事务管理逻辑优化 xinpu 20250113
                            //清账状态字段需要回传OA
                            // StacUtil.backKickOA(businessId, ProcessConstants.Status.IN_PROCESS.getState());
                            //清账成功，不到FOC，流程结束
                            log.info("清账成功自动结束单据：" + businessId + "-----" + DateUtils.getNowDate());
                            R<String> completeResult = processService.completeWaitTask(flowInstance.getFlowInstanceId(), StacConstant.COMM_RESULT_N);
                            if (HttpStatus.SUCCESS == completeResult.getCode()) {
                                log.info("自动结束流程成功：" + completeResult.getData() + "-" + completeResult.getMsg());
                            } else {
                                rs = false;
                                log.error("自动结束流程失败：" + completeResult.getMsg());
                            }
                        } else {
                            //取消附件校验，foc共享提交时前端已校验，并且附件数量不再存表 2024-11-11 14:07:13-ymr
//                            //AR0901明细至共享，上传附件控制:清账状态为已清账的行，存在回款明细至共享(邮件)、回款明细至共享(网站)、回款明细至共享(通讯工具)的控制必须上传附件(附件数量>0)
//                            if(StacConstant.BUSINESS_TYPE_QZ0101.equals(procInfo.getBusinessType()) &&
//                                    (ObjectUtil.isEmpty(procInfo.getAttachmentNum()) || procInfo.getAttachmentNum() == 0) &&
//                                    rvDetailList.stream().anyMatch(item->StacConstant.STAC_DONE.equals(item.getStacStatus()) &&
//                                            (AcrcRuleConstant.ACRC_INFO_SOURCE_E_MAIL.equals(item.getInforSources()) ||
//                                                    AcrcRuleConstant.ACRC_INFO_SOURCE_SITE.equals(item.getInforSources()) ||
//                                                    AcrcRuleConstant.ACRC_INFO_SOURCE_COMMUNICATE_TOOLS.equals(item.getInforSources())))){
//                                log.info("业务单号："+businessId+"清账成功，附件数量为0，不能结束待办，需要上传附件");
//                            } else {
                            //更新银行流水的清账状态
                            procService.update(new LambdaUpdateWrapper<StacFormProc>()
                                    .set(StacFormProc::getStacStatus, StacConstant.STAC_DONE)
                                    .eq(StacFormProc::getBusinessId, businessId));
                            //推送轮次
                            // 调用FOC方法，结束待办，传输businessId，submitRound flowInstance.getSubmitRound()
                            //processService.completeFocTask(flowInstance, "清账成功，自动审批完成");
                            //不再直接调用FOC方法，通过流程引擎结束待办
                            log.info("清账成功自动结束单据：" + businessId + "-----" + DateUtils.getNowDate());
                            // // #7685提交流程事务管理逻辑优化 xinpu 20250113
                            //清账状态字段需要回传OA
                            // StacUtil.backKickOA(businessId, ProcessConstants.Status.IN_PROCESS.getState());
                            R<String> completeResult = processService.completeWaitTask(flowInstance.getFlowInstanceId(), StacConstant.COMM_RESULT_N);
                            if (HttpStatus.SUCCESS == completeResult.getCode()) {
                                log.info("自动结束流程成功：" + completeResult.getData() + "-" + completeResult.getMsg());
                            } else {
                                rs = false;
                                log.error("自动结束流程失败：" + completeResult.getMsg());
                            }
//                            }
                        }
                    }
                }
            }
        }
        if (voucherOperateP) {
            //更新RV单的清账状态
            List<StacFormRvDetail> rvDetailList = rvDetailService.queryRvDetailByStacBusinessId(stacBusinessId);
            //当前为记账操作，并记账成功后，调用清账接口
            StacFormProc proc = procService.queryStacFormById(stacBusinessId);
            List<StacFormRvDetail> currentRvDetail = rvDetailList.stream().filter(item -> stacBusinessId.equals(item.getSubProcBusid())).toList();
            //记账成功后，封装清账参数，调用接口清账
            AcrcStacForm stacForm = new AcrcStacForm();
            stacForm.setProcInfo(proc);
            stacForm.setBusinessId(stacBusinessId);
            stacForm.setBudat(proc.getBudat());
            stacForm.setVoucherType(StacConstant.VOUCHER_OPERATE_C);
            stacForm.setRvDetailList(currentRvDetail);
            stacForm.setPayDetailList(payDetailService.queryStacPayDataById(stacBusinessId));
            StacResultDTO acResult = accountVoucher(stacForm);
            if (ObjectUtil.isNotEmpty(acResult) && StacConstant.CHECK_STAC_AMOUNT_CODE_S != acResult.getErrorCode()) {
                rs = false;
            }
        }
        return rs;
    }

    /**
     * 记账，清账失败处理
     * 1、更新RV单状态为清账失败
     * 2、更新应收明细返回类型，接口消息
     * 3、如单据无客户无明细，则流程流转至FOC
     */
    public boolean generateVoucherFailure(String stacBusinessId) {
        boolean rs = true;
        //更新RV的状态状态
        rvDetailService.update(new LambdaUpdateWrapper<StacFormRvDetail>()
                .set(StacFormRvDetail::getStacStatus, StacConstant.STAC_FAIL)
                .eq(StacFormRvDetail::getSubProcBusid, stacBusinessId));
        //获取单据所有RV单
        List<StacFormRvDetail> rvDetailList = rvDetailService.queryRvDetailByStacBusinessId(stacBusinessId);
        //设置当前关联单号的清账状态为清账失败
        rvDetailList.stream().filter(item -> stacBusinessId.equals(item.getSubProcBusid()))
                .forEach(item -> item.setStacStatus(StacConstant.STAC_FAIL));
        //不包含未清账或未清账的行项目已填写备注的情况下，清账失败的行项目自动到FOC
        if (rvDetailList.stream().allMatch(item ->
                !StacConstant.STAC_UN_DONE.equals(item.getStacStatus()) ||
                        StringUtils.isNotEmpty(item.getRemarks()))) {
            String businessId = rvDetailList.getFirst().getBusinessId();
            StacFormProc proc = procService.queryStacFormById(businessId);
            //未调用过自动结束
            if (ObjectUtil.isNotEmpty(proc) && StacConstant.COMM_RESULT_N.equals(proc.getHandleWaitTask())) {
                //不包含未清账的行项目
                log.info("清账失败自动结束单据：" + businessId + "-----" + DateUtils.getNowDate());
                CommCcpHead ccpHead = headService.searchHeadByBusinessId(businessId);
                if (ObjectUtil.isNotEmpty(ccpHead) && StringUtils.isNotEmpty(ccpHead.getFlowInstanceId()) &&
                        rvDetailList.stream().noneMatch(item -> StacConstant.STAC_UN_DONE.equals(item.getStacStatus()))) {
                    R<String> completeResult = processService.completeWaitTask(ccpHead.getFlowInstanceId(), StacConstant.COMM_RESULT_Y);
                    if (HttpStatus.SUCCESS == completeResult.getCode()) {
                        log.info("自动结束流程成功：" + completeResult.getData() + "-" + completeResult.getMsg());
                    } else {
                        rs = false;
                        log.error("自动结束流程失败：" + completeResult.getMsg());
                    }
                }
                //更新银行流水的清账状态,更新调用FOC标记
                procService.update(new LambdaUpdateWrapper<StacFormProc>()
                        .set(StacFormProc::getStacStatus, StacConstant.STAC_DOING)
                        .set(StacFormProc::getHandleWaitTask, StacConstant.COMM_RESULT_Y)
                        .eq(StacFormProc::getBusinessId, businessId));
            }
        }
        //临时注释，后续需要判断非人工填写的才需要清空
//        //清空付款明细修正金额
//        payDetailService.update(new LambdaUpdateWrapper<StacFormPayDetail>()
//                .set(StacFormPayDetail::getShareAmount, null)
//                .eq(StacFormPayDetail::getBusinessId, stacBusinessId));
        return rs;
    }


    @Override
    public boolean manualVoucher(ValidateList<StacFormPayVoucherDTO> list) {
        boolean checkBelnr = list.stream().allMatch(item -> StacUtil.isBelnr(item.getBelnrQz()));
        if (!checkBelnr) {
            return false;
        }
        String businessId = StringUtils.EMPTY;
        List<StacFormPayDetail> payDetails = new ArrayList<>();
        String msg = SecurityUtils.getUsername() + "手工更新凭证" + DateUtils.getTime();
        list.forEach(item -> {
            StacFormPayDetail payDetail = new StacFormPayDetail();
            payDetail.setId(item.getId());
            if (StringUtils.isNotEmpty(item.getBelnrZq())) {
                String[] zqInfo = item.getBelnrZq().split(StacConstant.SPLIT_DELIMITER);
                payDetail.setBelnrZq(zqInfo[0]);
                payDetail.setGjahrZq(zqInfo[1]);
            }
            if (StringUtils.isNotEmpty(item.getBelnrQz())) {
                String[] qzInfo = item.getBelnrQz().split(StacConstant.SPLIT_DELIMITER);
                payDetail.setBelnrQz(qzInfo[0]);
                payDetail.setGjahrQz(qzInfo[1]);
            }
            payDetail.setToeccType(StacConstant.COMM_RESULT_S);
            payDetail.setToeccMsg(msg);
            payDetails.add(payDetail);
        });
        payDetailService.updateBatchVoucher(payDetails);
        //通过付款明细id获取业务单号
        List<StacFormPayDetail> payDetailList = payDetailService.list(new LambdaQueryWrapper<StacFormPayDetail>()
                .in(StacFormPayDetail::getId, list.stream().map(StacFormPayVoucherDTO::getId).toList())
                .select(StacFormPayDetail::getBusinessId, StacFormPayDetail::getDataSource, StacFormPayDetail::getSlId));
        if (CollUtil.isNotEmpty(payDetailList)) {
            List<String> busIdList = payDetailList.stream().map(StacFormPayDetail::getBusinessId).distinct().toList();
            //按主流程RV单id更新清账状态
            rvDetailService.update(new LambdaUpdateWrapper<StacFormRvDetail>()
                    .set(StacFormRvDetail::getStacStatus, StacConstant.STAC_DONE)
                    .in(StacFormRvDetail::getSubProcBusid, busIdList));
            //包含回款发票，按回款发票表主键id，更新剩余金额
            payDataService.updateHkDataSapWrbtrvat(payDetailList);
            //获取businessId
            String subProcBusId = payDetailList.getFirst().getBusinessId();
            List<StacFormRvDetail> rvList = rvDetailService.queryRvDetailByStacBusinessId(subProcBusId);
            if (CollUtil.isNotEmpty(rvList)) {
                businessId = rvList.getFirst().getBusinessId();
            }
        }
        //判断是否需要清账
        Integer needStac = isNeedStac(businessId);
        log.info("手动输入凭证更新是否需要清账标记，单户号{},对否需要清账标记{}:", businessId, needStac);
        //更新是否需要清账标记
        procService.update(new LambdaUpdateWrapper<StacFormProc>()
                .set(StacFormProc::getNeedStac, needStac)
                .eq(StacFormProc::getBusinessId, businessId));
        //标记字段需要回传OA
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        processService.saveDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rvMerge(MergeRvInfoDTO rvInfoDTO) {
        String businessId = rvInfoDTO.getBusinessId();
        List<Long> rvIdList = rvInfoDTO.getRvIdList();
        //1、通过ID查询需要款项合并的RV单信息
        //2、通过业务单号将需要合并的RV单添加到本地，并将RV单的业务单号更新至款项合并原业务单据号
        List<StacFormRvDetail> rvDetailList = rvDetailService.listByIds(rvIdList);
        if (CollUtil.isEmpty(rvDetailList)) {
            //未查询到RV单数据，直接返回
            return;
        }
        //获取当前业务单号的最大行项目号
        int rvId = rvDetailService.queryRvDetailMaxRvId(businessId);
        rvId++;
        //获取银行流程号
        List<String> bankrefidList = new ArrayList<>();
        for (StacFormRvDetail item : rvDetailList) {
            //将id置空
            item.setId(null);
            item.setRvId(rvId++);
            //将原业务单号赋值到款项合并原业务单据号
            item.setOriginalBusId(item.getBusinessId());
            //将当前业务单号赋值到业务单号中
            item.setBusinessId(businessId);
            bankrefidList.add(item.getBankrefid());
        }
        //去重
        List<String> bankList = bankrefidList.stream().distinct().toList();
        //防止重复合并，合并先，先删除当前单据的银行流程号行项目
        rvDetailService.remove(new LambdaUpdateWrapper<StacFormRvDetail>()
                .eq(StacFormRvDetail::getBusinessId, businessId)
                .in(StacFormRvDetail::getBankrefid, bankList));
        //将款项合并的银行流程添加到当前流程中
        rvDetailService.saveOrUpdateBatch(rvDetailList);
    }

    @Slave
    @Override
    public List<VkorgDTO> initVkorgInfo() {
        List<VkorgDTO> list = new ArrayList<>();
        //取客户结算规则下的业务员应对的销售组织
        SysUser sysUser = acrcMdmService.queryCurrentUser();
        if (ObjectUtil.isNotEmpty(sysUser)) {
            //获取域账号
            CollUtil.addAll(list, ruleBasisService.querySalesOrg(sysUser.getUserName()));

            if (CollUtil.isNotEmpty(list)) {
                return list;
            }
        }
        //当前用户为共享中心用户，获取所有销售组织，公司代码信息
        CollUtil.addAll(list, acrcMdmService.queryVkorgBukrsInfo().values().stream().toList());
        return list;
    }

    @Slave
    @Override
    public List<CustomerDTO> initKunnr(String vkorg) {
        List<AcrcFormRuleBasis> ruleBasisList = ruleBasisService.list(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                .eq(AcrcFormRuleBasis::getSalesOrg, vkorg)
                .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A)
                .select(AcrcFormRuleBasis::getBusinessId,
                        AcrcFormRuleBasis::getBukrs,
                        AcrcFormRuleBasis::getCustomer,
                        AcrcFormRuleBasis::getCustomerTxt,
                        AcrcFormRuleBasis::getGrpDesc,
                        AcrcFormRuleBasis::getSysCode));
        if (CollUtil.isEmpty(ruleBasisList)) {
            return Collections.emptyList();
        }
        Set<String> kunnrSet = new HashSet<>();
        List<CustomerDTO> customerDTOList = new ArrayList<>();
        ruleBasisList.forEach(item -> {
            if (!kunnrSet.contains(item.getCustomer())) {
                customerDTOList.add(new CustomerDTO(
                        item.getCustomer(), AcrcRuleUtil.queryExportFieldDesc(item.getCustomer(), item.getCustomerTxt()),
                        item.getBukrs(), vkorg,
                        item.getGrpDesc(), item.getSysCode(), item.getSysTxt(), StacConstant.EMPTY_STR, 
                        StacConstant.EMPTY_STR, StacConstant.EMPTY_STR, null, null, null, null, null));
                kunnrSet.add(item.getCustomer());
            }
        });
        return customerDTOList;
    }

    @Override
    public List<MasterData> initBusinessTypt() {
        SysUser sysUser = acrcMdmService.queryCurrentUser();
        if (ObjectUtil.isNotEmpty(sysUser) && AcrcRuleConstant.FSSC_BUKRS.equals(sysUser.getBukrs())) {
            return acrcMdmService.loadDictData(DictConstant.QZ01_FSSC_BUSINESS_TYPE);
        } else {
            return acrcMdmService.loadDictData(DictConstant.QZ01_ENTERPRISE_BUSINESS_TYPE);
        }
    }

    @Override
    public String genStacBusinessId(String businessId, StacFormRvDetail rvDetail) {
        //业务单号不为空时，返回当前业务单号
        if (StringUtils.isNotEmpty(businessId)) {
            return businessId;
        }
        //业务单号为空时，默认按WX生成业务单号
        String bukrs = AcrcRuleConstant.FSSC_BUKRS;
        //如果rv单信息不为空，且rv单中的公司代码不为空
        //则按RV单中的公司代码生成业务单号
        if (ObjectUtil.isNotEmpty(rvDetail) && StringUtils.isNotEmpty(rvDetail.getBukrs())) {
            bukrs = rvDetail.getBukrs();
        }
        //调用编号生成业务单号逻辑，返回业务单号
        return acrcMdmService.genBusinessId(bukrs, StacConstant.PROC_TYPE);
    }

    @Override
    public CommCcpHead convertCommCcpHead(StacFormProc stacForm) {
        CommCcpHead head = new CommCcpHead();
        List<CommCcpHead> list = headService.list(new LambdaQueryWrapper<CommCcpHead>().eq(CommCcpHead::getBusinessId, stacForm.getBusinessId()));
        if (CollUtil.isNotEmpty(list) && ObjectUtil.isNotEmpty(list.getFirst())) {
            head.setId(list.getFirst().getId());
        }
        //业务单号
        head.setBusinessId(stacForm.getBusinessId());
        //流程类型
        head.setProcType(StacConstant.PROC_TYPE);
        //流程类型描述
        head.setProcTypeTxt(StacConstant.PROC_TYPE_TXT);
        //业务类型
        head.setBusinessType(stacForm.getBusinessType());
        if (StringUtils.isEmpty(stacForm.getBusinessType())) {
            head.setBusinessType(StacConstant.BUSINESS_TYPE_QZ0101);
        }
        //业务类型描述
        head.setBusinessTypeTxt(stacForm.getBusinessTypeTxt());

        //申请人id
        head.setApplicant(stacForm.getApplicant());
        //申请人姓名
        head.setApplicantTxt(stacForm.getApplicantTxt());
        //申请人级别
        head.setApplicantLevel(stacForm.getApplicantLevel());
        //申请人级别描述
        //申请人公司代码
        head.setCompany(stacForm.getApplicantBukrs());
        //申请人公司名称
        head.setCustomerTxt(stacForm.getApplicantBukrsTxt());
        //申请人部门id
        head.setDepartment(stacForm.getApplicantDepartment());
        //申请人部门名称
        head.setDepartmentTxt(stacForm.getApplicantDepartmentTxt());
        //申请人联系电话
        head.setTelNum(stacForm.getApplicantTelNum());
        //销售组织代码
        head.setSalesOrg(stacForm.getVkorg());
        //销售组织名称
        head.setSalesOrgTxt(acrcMdmService.queryVkorgTxt(stacForm.getVkorg()));
        //销售组织对应公司代码
        head.setBukrs(stacForm.getBukrs());
        //销售组织对应公司名称
        head.setBukrsTxt(stacForm.getBukrsTxt());
        //集团
        head.setGrpDesc(stacForm.getKonzs());
        //系统代码
        head.setSysCode(stacForm.getKdgrp());
        //系统描述
        head.setSysTxt(stacForm.getKdgrpTxt());
        //事业部代码
        head.setBu(stacForm.getBu());
        //事业部描述
        head.setBuTxt(acrcMdmService.queryBuTxt(stacForm.getBu()));
        //客户
        head.setCustomer(stacForm.getKunnr());
        //客户描述
        head.setCustomerTxt(stacForm.getKunnrTxt());
        head.setCreateBy(stacForm.getApplicant());
        head.setCreateByTxt(stacForm.getApplicantTxt());
        head.setCreateTime(DateUtils.getNowDate());
        head.setUpdateBy(stacForm.getApplicant());
        head.setUpdateTime(DateUtils.getNowDate());
        //补全开票方式信息
        BatchFormUtils.fillOutInvoiceMethod(head);
        head.setSaleEmployees(stacForm.getSaleEmployees());
        return head;
    }

    @Override
    public void triggerStacProc(AcrcStacForm stacForm) {
        RabbitmqMessageEntity<AcrcStacForm> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setData(stacForm);
        messageEntity.setRoutingKey(RabbitmqStacProcConfig.ROUTING_KEY_STACPROC);
        stacProducer.triggerStacProc(messageEntity);
    }

    @Override
    public AcrcStacFormNotDetailShowDTO queryStacNoDetailFormById(String businessId) {
        List<StacFormRvDetail> rvDetailList = rvDetailService.queryStacRvDataById(businessId);
        if (CollUtil.isNotEmpty(rvDetailList)) {
            AcrcStacFormNotDetailShowDTO showDTO = new AcrcStacFormNotDetailShowDTO();
            //查询关联到了付款明细或者回款明细的rv单数据，进行处理
            if (rvDetailList.stream().anyMatch(item -> StringUtils.isNotEmpty(item.getSubProcBusid()))) {
                //安分组号分组处理
                Map<String, List<StacFormRvDetail>> stacRefIdMap = rvDetailList.stream().filter(
                        item -> StringUtils.isNotEmpty(item.getSubProcBusid())).collect(
                                Collectors.groupingBy(StacFormRvDetail::getSubProcBusid));
                //获取子流程编号
                List<String> stacRefIdList = stacRefIdMap.keySet().stream().filter(StringUtils::isNotEmpty)
                        .sorted((s1, s2) -> {
                            // 提取字符串中的数字部分（从第7个字符开始）
                            String stacRefId1 = s1.substring(StacConstant.STAC_REF_ID);
                            String stacRefId2 = s2.substring(StacConstant.STAC_REF_ID);
                            // 将字符串转换为整数并进行比较
                            return Integer.compare(Integer.parseInt(stacRefId1), Integer.parseInt(stacRefId2));
                        }).toList();

                //获取未清付款明细数据
                Map<String, List<StacFormPayDetail>> payMap = new HashMap<>();
                List<StacFormPayDetail> payDetails = payDetailService.queryPayDetailByStacRefId(stacRefIdList);
                if (CollUtil.isNotEmpty(payDetails)) {
                    payDetails.forEach(item -> item.setHasLimitAmountTxt(StacUtil.getHasLimitAmountTxt(item.getHasLimitAmount())));
                    payMap.putAll(payDetails.stream().collect(Collectors.groupingBy(StacFormPayDetail::getBusinessId)));
                }
                //获取proc信息
                Map<String, StacFormProc> procMap = procService.queryStacRefId(stacRefIdList);

                //获取AR10回款明细信息
                List<PaymentCollectionFormVO> pcDataList = StacUtil.getPaymentDataByStacRefId(stacRefIdList);
                Map<String, List<PaymentCollectionFormVO>> pcDataMap = new HashMap<>();
                if(CollUtil.isNotEmpty(pcDataList)){
                    pcDataMap.putAll(pcDataList.stream().collect(Collectors.groupingBy(PaymentCollectionFormVO::getSubProcBusid)));
                }

                //处理要返回的数据
                List<AcrcStacNoDetailForm> stacFormList = new ArrayList<>();
                stacRefIdList.forEach(stacRefId -> {
                    if(pcDataMap.containsKey(stacRefId)){
                        //匹配到回款明细获取流程的
                        AcrcStacNoDetailForm stacForm = new AcrcStacNoDetailForm();
                        stacForm.setRvDetailList(stacRefIdMap.get(stacRefId));
                        PaymentCollectionFormVO pcForm = pcDataMap.get(stacRefId).getFirst();
                        if (ObjectUtil.isNotEmpty(pcForm)) {
                            List<AcrcFormPaymentCollectionInvoice> invoiceList = pcForm.getInvoiceList();
                            List<AcrcFormPaymentCollectionZk> zkList = pcForm.getZkList();
                            List<StacFormPayDetail> invoicePayList = StacUtil.convertZkInvoiceToPayDetail(invoiceList);
                            if (invoicePayList.stream().anyMatch(item -> StringUtils.isEmpty(item.getToeccType()))) {
                                stacForm.setPayDetailList(invoicePayList.stream().filter(item -> StringUtils.isEmpty(item.getToeccType())).toList());
                                stacForm.setZkList(zkList);
                                stacForm.setInvoiceList(invoiceList);
                            }
                            if (invoicePayList.stream().anyMatch(item -> StringUtils.isNotEmpty(item.getToeccType())
                                    && StacConstant.COMM_RESULT_E.equals(item.getToeccType()))) {
                                stacForm.setFailStacPayDetailList(invoicePayList.stream().filter(item -> StringUtils.isNotEmpty(item.getToeccType())
                                        && StacConstant.COMM_RESULT_E.equals(item.getToeccType())).toList());
                                stacForm.setFailZkList(zkList);
                                stacForm.setFailInvoiceList(invoiceList);
                            }
                            if (invoicePayList.stream().anyMatch(item -> StringUtils.isNotEmpty(item.getToeccType())
                                    && StacConstant.COMM_RESULT_S.equals(item.getToeccType()))) {
                                stacForm.setSuccessStacPayDetailList(invoicePayList.stream().filter(item -> StringUtils.isNotEmpty(item.getToeccType())
                                        && StacConstant.COMM_RESULT_S.equals(item.getToeccType())).toList());
                                stacForm.setSuccessZkList(zkList);
                                stacForm.setSuccessInvoiceList(invoiceList);
                            }
                        }
                        if (CollUtil.isNotEmpty(procMap) && procMap.containsKey(stacRefId)) {
                            StacFormProc proc = procMap.get(stacRefId);
                            if (ObjectUtil.isNotEmpty(proc)) {
                                stacForm.setProcInfo(proc);
                                stacForm.setBudat(proc.getBudat());
                            }
                        }
                        stacFormList.add(stacForm);
                    }
                    //sap未清付款明细处理
                    else if (payMap.containsKey(stacRefId)) {
                        AcrcStacNoDetailForm stacForm = new AcrcStacNoDetailForm();
                        stacForm.setRvDetailList(stacRefIdMap.get(stacRefId));
                        List<StacFormPayDetail> payList = payMap.get(stacRefId);
                        if (CollUtil.isNotEmpty(payList)) {
                            if (payList.stream().anyMatch(item -> StringUtils.isEmpty(item.getToeccType()))) {
                                List<StacFormPayDetail> tmpList = payList.stream().filter(item -> StringUtils.isEmpty(item.getToeccType())).toList();
                                stacForm.setPayDetailList(tmpList);
                                stacForm.setInvoiceList(StacUtil.convertPayDetailToZkInvoice(tmpList));
                            }
                            if (payList.stream().anyMatch(item -> StringUtils.isNotEmpty(item.getToeccType())
                                    && StacConstant.COMM_RESULT_E.equals(item.getToeccType()))) {
                                List<StacFormPayDetail> tmpList = payList.stream().filter(item -> StringUtils.isNotEmpty(item.getToeccType())
                                        && StacConstant.COMM_RESULT_E.equals(item.getToeccType())).toList();
                                stacForm.setFailStacPayDetailList(tmpList);
                                stacForm.setFailInvoiceList(StacUtil.convertPayDetailToZkInvoice(tmpList));
                            }
                            if (payList.stream().anyMatch(item -> StringUtils.isNotEmpty(item.getToeccType())
                                    && StacConstant.COMM_RESULT_S.equals(item.getToeccType()))) {
                                List<StacFormPayDetail> tmpList = payList.stream().filter(item -> StringUtils.isNotEmpty(item.getToeccType())
                                        && StacConstant.COMM_RESULT_S.equals(item.getToeccType())).toList();
                                stacForm.setSuccessStacPayDetailList(tmpList);
                                stacForm.setSuccessInvoiceList(StacUtil.convertPayDetailToZkInvoice(tmpList));
                            }
                        }
                        if (CollUtil.isNotEmpty(procMap) && procMap.containsKey(stacRefId)) {
                            StacFormProc proc = procMap.get(stacRefId);
                            if (ObjectUtil.isNotEmpty(proc)) {
                                stacForm.setProcInfo(proc);
                                stacForm.setBudat(proc.getBudat());
                            }
                        }
                        stacFormList.add(stacForm);
                    }


                });
                showDTO.setStacFormList(stacFormList);
            }
            //没有关联付款明细或者回款明细的rv单数据
            if (rvDetailList.stream().anyMatch(item -> StringUtils.isEmpty(item.getSubProcBusid()))) {
                showDTO.setRvDetailList(rvDetailList.stream().filter(item -> StringUtils.isEmpty(item.getSubProcBusid())).toList());
            }
            return showDTO;
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StacResultMsg saveRvPayRelation(AcrcStacForm stacForm) {
        /*
         * 保存RV单及付款明细关联关系:
         * 1、如果关联单号为空，则为新增情况，生成新的关联单号保存rv单及付款明细关联关系；
         * 2、如果关联单号不为空，则需要按照关联单号清空rv单关联单号字段，按照关联单号删除付款明细，
         * 重新生成新的关联单号，保存rv单及付款明细关联关系；
         */
        StacResultMsg returnMsg = new StacResultMsg();
        returnMsg.setEmMsg(MessageUtil.getMessage(StacConstant.SAVE_FAILED));
        returnMsg.setEmType(StacConstant.COMM_RESULT_E);
        //获取RV单及付款明细信息
        List<StacFormRvDetail> rvList = stacForm.getRvDetailList();
        List<StacFormPayDetail> payDetailList = stacForm.getPayDetailList();
        List<StacFormRvDetail> sameRelateNoList;
        if (CollUtil.isNotEmpty(rvList) && CollUtil.isNotEmpty(payDetailList)) {
            //获取RV单的关联单号，判断是否存在关联单号
            List<String> relateNoList = rvList.stream().map(
                    StacFormRvDetail::getSubProcBusid).filter(StringUtils::isNotEmpty).distinct().toList();
            if (CollUtil.isNotEmpty(relateNoList)) {
                //2、关联单号不为空，则需要按照关联单号清空rv单关联单号字段，按照关联单号删除付款明细，重新生成新的关联单号，保存rv单及付款明细关联关系
                String relateNo = relateNoList.getFirst();
                //查出相同关联单号的，需要把关联单号清空
                sameRelateNoList = rvDetailService.list(
                        new LambdaQueryWrapper<StacFormRvDetail>().eq(StacFormRvDetail::getSubProcBusid, relateNo));
                if (CollUtil.isNotEmpty(sameRelateNoList)) {
                    //已有的相同关联单号的，需要情况
                    sameRelateNoList.forEach(rv -> rv.setSubProcBusid(null));
                    //数据库更新操作
                    rvDetailService.updateSubProcBusid(sameRelateNoList);
                }
            }
            StacFormRvDetail first = rvList.getFirst();
            //生成RV单与应收明细的关联单号
            String relateNo = genStacRefBusId(first, StacConstant.SEARCH_HIS_FLAG_TRUE, StacConstant.INDEX);
            //设置关联单号
            rvList.forEach(rvDetail -> rvDetail.setSubProcBusid(relateNo));
            payDetailList.forEach(payDetail -> payDetail.setBusinessId(relateNo));
            //数据库操作
            rvDetailService.updateSubProcBusid(rvList);
            payDetailService.updateBatchById(payDetailList);
            //返回结果
            //数据保存成功，发起流程成功
            returnMsg.setEmMsg(MessageUtil.getMessage(StacConstant.UPDATE_SUCCESS));
            returnMsg.setEmType(StacConstant.COMM_RESULT_S);
        } else {
            //保存关联关系要求RV单及付款明细必须都有数据
            returnMsg.setEmMsg(MessageUtil.getMessage(StacConstant.RV_PAY_FAILED));
        }
        return returnMsg;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public StacResultMsg clearAccount(String businessId) {
        //执行清账操作，需要按照关联单号分组依次清账
        StacResultMsg returnMsg = new StacResultMsg();
        returnMsg.setEmMsg(MessageUtil.getMessage(StacConstant.SAVE_FAILED));
        returnMsg.setEmType(StacConstant.COMM_RESULT_E);

        //查询RV单及付款明细信息
        List<StacFormRvDetail> rvList = rvDetailService.queryStacRvDataById(businessId);
        if (CollUtil.isNotEmpty(rvList)) {
            //判断有没有关联单号为空，备注也为空的
            List<StacFormRvDetail> invalidList = rvList.stream().filter(
                    obj -> StringUtils.isEmpty(obj.getSubProcBusid()) && StringUtils.isEmpty(obj.getRemarks())).toList();
            if (CollUtil.isEmpty(invalidList)) {
                //按照关联单号分组
                Map<String, List<StacFormRvDetail>> rvMap = rvList.stream().collect(
                        Collectors.groupingBy(StacFormRvDetail::getSubProcBusid));
                if (ObjectUtil.isNotEmpty(rvMap)) {
                    for (String relateNo : rvMap.keySet()) {
                        List<StacFormRvDetail> rvDetailList = rvMap.get(relateNo);
                        //根据关联单号获取付款明细信息
                        List<StacFormPayDetail> payDetailList = payDetailService.queryStacPayDataById(relateNo);
                        if (CollUtil.isNotEmpty(rvDetailList) && CollUtil.isNotEmpty(payDetailList)) {
                            //分组清账
                            AcrcStacForm stacForm = new AcrcStacForm();
                            stacForm.setRvDetailList(rvDetailList);
                            stacForm.setPayDetailList(payDetailList);
                            stacForm.setVoucherType(StacConstant.VOUCHER_OPERATE_C);
                            stacForm.setBudat(null);
                            stacForm.setBusinessId(businessId);
                            //校验
                            List<String> checkList = check(stacForm);
                            if (CollUtil.isEmpty(checkList)) {
                                //调用接口
                                SpringUtils.getBean(this.getClass()).accountVoucher(stacForm);
                            } else {
                                returnMsg.setEmMsg(checkList.toString());
                            }
                        } else {
                            returnMsg.setEmMsg("存在未处理完成的RV单");
                        }
                    }
                }
            } else {
                returnMsg.setEmMsg("存在未处理完成的RV单");
            }
        }
        return returnMsg;
    }

    @Slave
    @Override
    public StacRvEmStatus sendStartProcResult(String businessId) {
        StacRvEmStatus rvEmStatus = new StacRvEmStatus();
        rvEmStatus.setEmResult(StacConstant.COMM_RESULT_S);
        if (StringUtils.isEmpty(businessId)) {
            rvEmStatus.setEmResultMsg("业务单号不能为空");
            return rvEmStatus;
        }
        // 查询所有RV明细
        List<StacFormRvDetail> list = rvDetailService.queryStacRvDataById(businessId);
        if (CollUtil.isEmpty(list)) {
            rvEmStatus.setEmResultMsg("未查询到RV单数据信息");
            return rvEmStatus;
        }

        //请求头
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, AcrcMuleRequestUriConstant.SOURCE_SYS_ID_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, AcrcMuleRequestUriConstant.TARGET_SYS_ID_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.CLOSE_RV_CALL_BACK.getServiceName());
        String esbAddress = acrcMdmService.getEsbAddress(AcrcMuleRequestUriConstant.MULE_CLOSE_RV_CALL_BACK);
        List<StacRvEmStatus> emStatusList = new ArrayList<>();
        list.forEach(item -> {
            String rvKey = StacUtil.genKkberRvKey(item.getKkber(), item.getXblnr());
            StacCallBackRvStatus rvStatus = new StacCallBackRvStatus();
            rvStatus.setImUname(UserConstants.SYS_USER);
            rvStatus.setImBname(UserConstants.SYS_USER);
            rvStatus.setImOptStatus(ProcessConstants.Status.IN_PROCESS.getState());
            rvStatus.setImBusinessId(rvKey);
            rvStatus.setImBusinessIdNew(businessId);
            String jsonStr = JSONUtil.toJsonStr(rvStatus);
            String s = muleService.doPost(esbAddress, jsonStr, header, "RV起流程状态回传SAP", InterfaceType.STAC_RV_DATA);
            StacRvEmStatus bean = JSONUtil.toBean(s, StacRvEmStatus.class);
            emStatusList.add(bean);
        });
        if (CollUtil.isNotEmpty(emStatusList)) {
            if (emStatusList.stream().allMatch(item -> StacConstant.COMM_RESULT_S.equals(item.getEmResult()))) {
                rvEmStatus.setEmResultMsg("推送成功");
                return rvEmStatus;
            } else {
                List<String> errorMsg = emStatusList.stream().map(StacRvEmStatus::getEmResultMsg).toList();
                rvEmStatus.setEmResult(StacConstant.COMM_RESULT_E);
                rvEmStatus.setEmResultMsg(errorMsg.toString());
                return rvEmStatus;
            }
        }
        rvEmStatus.setEmResultMsg("未查询到RV单数据信息");
        return rvEmStatus;
    }

    @Override
    public StacRvEmStatus autoClearAccount(String businessId) {
        //自动清账
        StacRvEmStatus rvEmStatus = new StacRvEmStatus();
        rvEmStatus.setEmResult(StacConstant.COMM_RESULT_S);
        //校验
        String checkStr = autoClearCheck(businessId);
        if (StringUtils.isNotEmpty(checkStr)) {
            rvEmStatus.setEmResult(StacConstant.COMM_RESULT_E);
            rvEmStatus.setEmResultMsg(checkStr);
            return rvEmStatus;
        }

        // 查询业务单头信息
        StacFormProc head = procService.queryStacFormById(businessId);

        String bizType = head.getBusinessType();

        // 查询所有RV明细
        List<StacFormRvDetail> rvDetailList = new ArrayList<>();
        List<StacFormRvDetail> rvList = rvDetailService.queryStacRvDataById(businessId);
        //排除已经有分组号的，或者填写了备注的（不需要清账）
        rvDetailList = rvList.stream().filter(obj -> StringUtils.isEmpty(obj.getSubProcBusid())
                && StringUtils.isEmpty(obj.getRemarks())).toList();

        //用来暂存rv单及付款明细关联关系，一对配关系对应一个AcrcStacForm
        List<AutoStacFormVO> formList = new ArrayList<>();
        String kvgr3 = head.getKvgr3();
        String zkhxldm = head.getZkhxldm();
        StringBuilder sbd = new StringBuilder();
        //针对每一个RV明细，自动关联付款明细
        for (StacFormRvDetail rvItem : rvDetailList) {
            //销售组织
            String vkorg = rvItem.getVkorg();
            //客户
            String kunnr = rvItem.getKunnr();
            //信贷范围
            String kkber = rvItem.getKkber();
            //事业部
            String bu = rvItem.getBu();
            //获取尾差配置表金额
            BigDecimal cfgTailAmount = getCfgTailAmount(bu, kvgr3, zkhxldm);
            //获取sap未清项明细
            List<UnpaidResult> sapUnPaidList = getSapUnPaid(vkorg, kunnr, kkber);
            //更新RV单凭证行项目
            updateRvBuzeiByItem(sapUnPaidList, rvItem);
            //获取排除在途单之后的sap未清项
            List<StacFormPayDetail> sapUnClearList = getSapUnpaidExcludeInProc(vkorg, kunnr, sapUnPaidList);
            if (CollUtil.isNotEmpty(sapUnClearList)) {
                //回款明细信息来源
                String infoSource = rvItem.getInforSources();

//                //清账方式
//                String cam = rvItem.getCam();
//                //客户结算规则中清账规则为7按开具金税发票金额-自动
//                if(StringUtils.equals(AcrcRuleConstant.ACRC_CAM_TIME_SEQ_INVOICE_DATE_AUTO_TEPM, cam)){
//                    if(!autoClearAccountByDirectType(sbd, rvItem, sapUnClearList, cfgTailAmount, formList)){
//                        rvEmStatus.setEmResult(StacConstant.COMM_RESULT_E);
//                        rvEmStatus.setEmResultMsg(sbd.toString());
//                        return rvEmStatus;
//                    }
//                }else if (StringUtils.equals(AcrcRuleConstant.ACRC_CAM_TIME_SEQ_INVOICE_DATE_AUTO, cam)){
//                    //客户结算规则中清账规则为8按时间先后-开具金税发票日期-自动
//                    autoClearAccountForCam08(sbd, rvItem, sapUnClearList, cfgTailAmount, formList);
//                }


                if (AcrcRuleConstant.ACRC_INFO_SOURCE_DIRECT.equals(infoSource)) {
                    //客户回款明细至共享（直连）
                    if (!autoClearAccountByDirectType(sbd, rvItem, sapUnClearList, cfgTailAmount, formList)) {
                        if (!autoClearAccountByEmailType(sbd, rvItem, sapUnClearList, cfgTailAmount, formList)) {
                            rvEmStatus.setEmResult(StacConstant.COMM_RESULT_E);
                            rvEmStatus.setEmResultMsg(sbd.toString());
                            return rvEmStatus;
                        }
                    }
                } else if (AcrcRuleConstant.ACRC_INFO_SOURCE_E_MAIL.equals(infoSource)) {
                    // 客户回款明细至共享（邮件）
                    if (!autoClearAccountByEmailType(sbd, rvItem, sapUnClearList, cfgTailAmount, formList)) {
                        rvEmStatus.setEmResult(StacConstant.COMM_RESULT_E);
                        rvEmStatus.setEmResultMsg(sbd.toString());
                        return rvEmStatus;
                    }
                }

                //新增匹配回款明细获取流程数据 2026-3-13 16:43:14-ymr
                else if(!StacConstant.BUSINESS_TYPE_QZ0103.equals(bizType)){
                    if(!autoClearAccountByPaymentCollection(sbd, rvItem, cfgTailAmount, formList)){
                        rvEmStatus.setEmResult(StacConstant.COMM_RESULT_E);
                        rvEmStatus.setEmResultMsg(sbd.toString());
                        return rvEmStatus;
                    }
                }


                else {
                    rvEmStatus.setEmResult(StacConstant.COMM_RESULT_E);
                    rvEmStatus.setEmResultMsg("只有回款明细信息来源是客户回款明细至共享（直连）、客户回款明细至共享（邮件）的RV单才可以自动匹配应收明细数据！");
                    return rvEmStatus;
                }
            }
        }

        //保存关联关系
        if (CollUtil.isNotEmpty(formList)) {
            //保存rv单及付款明细关联关系
            IAcrcFormStacService formStacService = (IAcrcFormStacService) AopContext.currentProxy();
//            formStacService.autoClearSaveRelation(businessId, formList);
                formStacService.autoClearSaveRelationV1(businessId, formList);
        }
        rvEmStatus.setEmResultMsg("RV单自动匹配应收明细数据成功！");
        return rvEmStatus;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoClearSaveRelation(String businessId, List<AutoStacFormVO> list) {
        //保存RV单及付款明细关联关系
        for (AutoStacFormVO stacForm : list) {
            //获取RV单及付款明细信息
            List<StacFormRvDetail> rvList = stacForm.getRvDetailList();
            List<StacFormPayDetail> payDetailList = stacForm.getPayDetailList();
            List<StacFormHkInvoice> hkList = stacForm.getHkList();
            Map<String, Long> hkMap = CollUtil.isNotEmpty(hkList) ? hkList.stream().collect(Collectors.toMap(
                    StacFormHkInvoice::getFph, StacFormHkInvoice::getId, (existing, replacement) -> existing)) : new HashMap<>();
            List<StacEmailPayDetail> emailList = stacForm.getEmailList();
            Map<String, Long> emailMap = CollUtil.isNotEmpty(emailList) ? emailList.stream().collect(Collectors.toMap(
                    StacEmailPayDetail::getFph, StacEmailPayDetail::getId, (existing, replacement) -> existing)) : new HashMap<>();
            if (CollUtil.isNotEmpty(rvList) && CollUtil.isNotEmpty(payDetailList)
                    && (CollUtil.isNotEmpty(hkList) || CollUtil.isNotEmpty(emailList))) {
                log.info("开始保存RV单及付款明细关联关系，业务单号：{},payDetailList={},hkList={},emailList={}, hkMap={},emailMap={}",
                        businessId, JSONUtil.toJsonStr(payDetailList), JSONUtil.toJsonStr(hkList),
                        JSONUtil.toJsonStr(emailList), JSONUtil.toJsonStr(hkMap), JSONUtil.toJsonStr(emailMap));
                StacFormRvDetail first = rvList.getFirst();
                //生成RV单与应收明细的关联单号
                String relateNo = genStacRefBusId(first, StacConstant.SEARCH_HIS_FLAG_TRUE, StacConstant.INDEX);
                //每个匹配分组需要生成一个抬头StacFormProc,businessId存的是rv单信息中的sub_proc_busid
                StacFormProc procInfo = genMtchHead(relateNo, stacForm);
                //RV单设置关联单号
                AtomicInteger rvIdx = new AtomicInteger(1);
                rvList.forEach(rvDetail -> {
                    rvDetail.setSubProcBusid(relateNo);
                    rvDetail.setGroupNo(String.valueOf(rvIdx.getAndIncrement()));
                });
                //付款明细字段更新
                String bukrs = first.getBukrs();
                String vkorg = first.getVkorg();
                String kunnr = first.getKunnr();
                String bu = first.getBu();
                String kkber = first.getKkber();
                CustomerDTO dto = acrcMdmService.queryCustomerInfo(bukrs, vkorg, kunnr, kkber);
                AtomicInteger idx = new AtomicInteger(1);
                payDetailList.forEach(payDetail -> {
                    int payIndex = idx.getAndIncrement();
                    payDetail.setToeccLinenum("P" + (payIndex++));
                    payDetail.setSid(payDetail.getToeccLinenum());
                    payDetail.setPayId(payIndex);
                    payDetail.setBusinessId(relateNo);
                    payDetail.setBukrs(bukrs);//公司代码
                    payDetail.setVkorg(vkorg);
                    payDetail.setKunnr(kunnr);//客户
                    payDetail.setBu(bu);
                    payDetail.setKkber(kkber);
                    if (ObjectUtil.isNotEmpty(dto)) {
                        payDetail.setKonzs(dto.getGrpDesc());
                        payDetail.setKdgrp(dto.getSysCode());
                    }
                    //设置使用到的
                    if (CollUtil.isNotEmpty(hkList)) {
                        payDetail.setDataSource(StacConstant.DATA_SOURCE_I);
                        payDetail.setSlId(hkMap.get(payDetail.getInvoicenum()));
                    }
                    if (CollUtil.isNotEmpty(emailList)) {
                        payDetail.setDataSource(StacConstant.DATA_SOURCE_E);
                        payDetail.setSlId(emailMap.get(payDetail.getInvoicenum()));
                    }
                });
                //数据库操作
                //保存匹配关系表头
                procInfo.setNeedWait(0);
                procService.saveOrUpdate(procInfo);
                //更新rv单信息
                rvDetailService.saveOrUpdateBatch(rvList);
                //付款明细是自动关联上的新增数据，要保存
                payDetailService.saveOrUpdateBatch(payDetailList);
                //更新回款发票信息已使用标记
                if (CollUtil.isNotEmpty(hkList)) {
                    fpService.saveOrUpdateBatch(hkList);
                }
                //更新邮件回款发票信息已使用标记
                if (CollUtil.isNotEmpty(emailList)) {
                    stacEmailPayDetailService.saveOrUpdateBatch(emailList);
                    //将邮件关联到清账流程
                    ValidateList<FileFormInfo> fileFormList = convertToStacFileInfo(businessId, emailList);
                    if (CollUtil.isNotEmpty(fileFormList)) {
                        remoteFileService.saveFile(fileFormList, SecurityConstants.INNER);
                    }
                }
            }
        }

        //更新自动清账标记
        procService.update(new LambdaUpdateWrapper<StacFormProc>().set(StacFormProc::getAutoStac, 1)
                .eq(StacFormProc::getBusinessId, businessId));
    }

    @Override
    public void autoClearSaveRelationV1(String businessId, List<AutoStacFormVO> list) {
        //保存RV单及付款明细关联关系
        for (AutoStacFormVO stacForm : list) {
            //获取RV单及付款明细信息
            List<StacFormRvDetail> rvList = stacForm.getRvDetailList();
            List<StacFormPayDetail> payDetailList = stacForm.getPayDetailList();
            List<StacFormHkInvoice> hkList = stacForm.getHkList();
            List<AcrcFormPaymentCollectionInvoice> invoiceList = stacForm.getInvoiceList();
            List<AcrcFormPaymentCollectionZk> zkList = stacForm.getZkList();
            if(CollUtil.isNotEmpty(payDetailList)){
                Map<String, Long> hkMap = CollUtil.isNotEmpty(hkList) ? hkList.stream().collect(Collectors.toMap(
                        StacFormHkInvoice::getFph, StacFormHkInvoice::getId, (existing, replacement) -> existing)) : new HashMap<>();
                List<StacEmailPayDetail> emailList = stacForm.getEmailList();
                Map<String, Long> emailMap = CollUtil.isNotEmpty(emailList) ? emailList.stream().collect(Collectors.toMap(
                        StacEmailPayDetail::getFph, StacEmailPayDetail::getId, (existing, replacement) -> existing)) : new HashMap<>();
                if (CollUtil.isNotEmpty(rvList) && CollUtil.isNotEmpty(payDetailList)
                        && (CollUtil.isNotEmpty(hkList) || CollUtil.isNotEmpty(emailList))) {
                    log.info("开始保存RV单及付款明细关联关系，业务单号：{},payDetailList={},hkList={},emailList={}, hkMap={},emailMap={}",
                            businessId, JSONUtil.toJsonStr(payDetailList), JSONUtil.toJsonStr(hkList),
                            JSONUtil.toJsonStr(emailList), JSONUtil.toJsonStr(hkMap), JSONUtil.toJsonStr(emailMap));
                    StacFormRvDetail first = rvList.getFirst();
                    //生成RV单与应收明细的关联单号
                    String relateNo = genStacRefBusId(first, StacConstant.SEARCH_HIS_FLAG_TRUE, StacConstant.INDEX);
                    //每个匹配分组需要生成一个抬头StacFormProc,businessId存的是rv单信息中的sub_proc_busid
                    StacFormProc procInfo = genMtchHead(relateNo, stacForm);
                    //RV单设置关联单号
                    AtomicInteger rvIdx = new AtomicInteger(1);
                    rvList.forEach(rvDetail -> {
                        rvDetail.setSubProcBusid(relateNo);
                        rvDetail.setGroupNo(String.valueOf(rvIdx.getAndIncrement()));
                    });
                    //付款明细字段更新
                    String bukrs = first.getBukrs();
                    String vkorg = first.getVkorg();
                    String kunnr = first.getKunnr();
                    String bu = first.getBu();
                    String kkber = first.getKkber();
                    CustomerDTO dto = acrcMdmService.queryCustomerInfo(bukrs, vkorg, kunnr, kkber);
                    AtomicInteger idx = new AtomicInteger(1);
                    payDetailList.forEach(payDetail -> {
                        int payIndex = idx.getAndIncrement();
                        payDetail.setToeccLinenum("P" + (payIndex++));
                        payDetail.setSid(payDetail.getToeccLinenum());
                        payDetail.setPayId(payIndex);
                        payDetail.setBusinessId(relateNo);
                        payDetail.setBukrs(bukrs);//公司代码
                        payDetail.setVkorg(vkorg);
                        payDetail.setKunnr(kunnr);//客户
                        payDetail.setBu(bu);
                        payDetail.setKkber(kkber);
                        if (ObjectUtil.isNotEmpty(dto)) {
                            payDetail.setKonzs(dto.getGrpDesc());
                            payDetail.setKdgrp(dto.getSysCode());
                        }
                        //设置使用到的
                        if (CollUtil.isNotEmpty(hkList)) {
                            payDetail.setDataSource(StacConstant.DATA_SOURCE_I);
                            payDetail.setSlId(hkMap.get(payDetail.getInvoicenum()));
                        }
                        if (CollUtil.isNotEmpty(emailList)) {
                            payDetail.setDataSource(StacConstant.DATA_SOURCE_E);
                            payDetail.setSlId(emailMap.get(payDetail.getInvoicenum()));
                        }
                    });
                    //数据库操作
                    //保存匹配关系表头
                    procInfo.setNeedWait(0);
                    procService.saveOrUpdate(procInfo);
                    //更新rv单信息
                    rvDetailService.saveOrUpdateBatch(rvList);
                    //付款明细是自动关联上的新增数据，要保存
                    payDetailService.saveOrUpdateBatch(payDetailList);
                    //更新回款发票信息已使用标记
                    if (CollUtil.isNotEmpty(hkList)) {
                        fpService.saveOrUpdateBatch(hkList);
                    }
                    //更新邮件回款发票信息已使用标记
                    if (CollUtil.isNotEmpty(emailList)) {
                        stacEmailPayDetailService.saveOrUpdateBatch(emailList);
                        //将邮件关联到清账流程
                        ValidateList<FileFormInfo> fileFormList = convertToStacFileInfo(businessId, emailList);
                        if (CollUtil.isNotEmpty(fileFormList)) {
                            remoteFileService.saveFile(fileFormList, SecurityConstants.INNER);
                        }
                    }
                }
            }else if(CollUtil.isNotEmpty(rvList) && CollUtil.isNotEmpty(invoiceList)){
                //匹配到的是回款明细
                StacFormRvDetail first = rvList.getFirst();
                //生成RV单与应收明细的关联单号
                String relateNo = genStacRefBusId(first, StacConstant.SEARCH_HIS_FLAG_TRUE, StacConstant.INDEX);
                //每个匹配分组需要生成一个抬头StacFormProc,businessId存的是rv单信息中的sub_proc_busid
                StacFormProc procInfo = genMtchHead(relateNo, stacForm);
                //RV单设置关联单号
                AtomicInteger rvIdx = new AtomicInteger(1);
                rvList.forEach(rvDetail -> {
                    rvDetail.setSubProcBusid(relateNo);
                    rvDetail.setGroupNo(String.valueOf(rvIdx.getAndIncrement()));
                });
                AtomicInteger idx = new AtomicInteger(1);
                invoiceList.forEach(invoiceDetail -> {
                    int payIndex = idx.getAndIncrement();
                    invoiceDetail.setToeccLinenum("P" + (payIndex++));
                    invoiceDetail.setStacBusinessId(businessId);
                    invoiceDetail.setSubProcBusid(relateNo);
                });

                if (CollUtil.isNotEmpty(zkList)) {
                    zkList.forEach(zkDetail -> {
                        zkDetail.setStacBusinessId(businessId);
                        zkDetail.setSubProcBusid(relateNo);
                    });
                }

                //数据库操作
                //保存匹配关系表头
                procInfo.setNeedWait(0);
                procService.saveOrUpdate(procInfo);
                //更新rv单信息
                rvDetailService.saveOrUpdateBatch(rvList);
                //更新回款明细发票信息
                pcInvoiceService.saveOrUpdateBatch(invoiceList);
                //更新回款发票信息已使用标记
                if (CollUtil.isNotEmpty(zkList)) {
                    pcZkService.saveOrUpdateBatch(zkList);
                }
            }
        }

        //更新自动清账标记
        procService.update(new LambdaUpdateWrapper<StacFormProc>().set(StacFormProc::getAutoStac, 1)
                .eq(StacFormProc::getBusinessId, businessId));
    }

    @Override
    public void updateTwsHkInvoiceInfo(Date startDate) {
        if (ObjectUtil.isNull(startDate)) {
            //如果入参为空，则默认更新最新一个月的数据
            startDate = DateUtil.offset(DateUtil.date(), DateField.MONTH, -1);
        }
        List<StacFormHkInvoice> list = fpService.list(
                new LambdaQueryWrapper<StacFormHkInvoice>()
                        .eq(StacFormHkInvoice::getSourceSysId, AcrcConstant.SOURCE_SYS_ID_TWS)
                        .gt(StacFormHkInvoice::getCreatetime, startDate));
        if (CollUtil.isNotEmpty(list)) {
            // 过滤发票号为空的，没有删除标记的
            List<StacFormHkInvoice> rsList = list.stream().filter(
                    obj -> StringUtils.isEmpty(obj.getFph())
                            && StringUtils.isNotEmpty(obj.getDjbh())
                            && !CommonConstants.YES_FLAG.equals(obj.getDele())).toList();
            if (CollUtil.isNotEmpty(rsList)) {
                //调用接口反查回款发票金税信息
                List<StacSettlementVatResponseDetail> detailList = invokeSettlementVatInterface(rsList);
                if (CollUtil.isNotEmpty(detailList)) {
                    Map<String, List<StacSettlementVatResponseDetail>> map = detailList.stream().collect(
                            Collectors.groupingBy(StacSettlementVatResponseDetail::getDocNo));
                    List<StacFormHkInvoice> updateList = new ArrayList<>();
                    for (StacFormHkInvoice hkInvoice : rsList) {
                        String jsdh = hkInvoice.getDjbh();
                        if (map.containsKey(jsdh) && CollUtil.isNotEmpty(map.get(jsdh))) {
                            StacSettlementVatResponseDetail rsDetail = map.get(jsdh).getFirst();
                            hkInvoice.setFph(rsDetail.getVatNum());
                            hkInvoice.setFprq(rsDetail.getZivDate());
                            hkInvoice.setFpje(rsDetail.getNetwrx());
                            updateList.add(hkInvoice);
                        }
                    }
                    //更新数据
                    if (CollUtil.isNotEmpty(updateList)) {
                        fpService.updateBatchById(updateList);
                    }
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStacGroup(String businessId, List<String> list) throws SQLException {
        if (StringUtils.isEmpty(businessId) || CollUtil.isEmpty(list)) {
            throw new ServiceException("删除数据时，业务单号不能为空");
        }

        //AR10判断是否有回款明细获取流程数据
        List<StacFormRvDetail> pcRvList = rvDetailService.list(new LambdaQueryWrapper<StacFormRvDetail>()
                .eq(StacFormRvDetail::getMtchDataType, StacConstant.MTCH_DATA_TYPE_PC)
                .in(StacFormRvDetail::getSubProcBusid, list));
        boolean hasPcData = CollUtil.isNotEmpty(pcRvList);

        //重置回款发票或者邮件明细已使用标记
        List<StacFormPayDetail> payDetailList = payDetailService.list(
                new LambdaQueryWrapper<StacFormPayDetail>().in(StacFormPayDetail::getBusinessId, list));
        if (CollUtil.isNotEmpty(payDetailList)) {
            //回款发票
            List<StacFormPayDetail> hkPayDetialList = payDetailList.stream().filter(
                    obj -> StacConstant.DATA_SOURCE_I.equals(obj.getDataSource())).toList();
            if (CollUtil.isNotEmpty(hkPayDetialList)) {
                List<Long> hkIdList = hkPayDetialList.stream().map(StacFormPayDetail::getSlId)
                        .filter(Objects::nonNull).distinct().toList();
                fpService.update(new LambdaUpdateWrapper<StacFormHkInvoice>()
                        .set(StacFormHkInvoice::getSapWrbtrvat, new BigDecimal("1"))
                        .in(StacFormHkInvoice::getId, hkIdList));
            }
            //邮件信息
            List<StacFormPayDetail> emailPayDetialList = payDetailList.stream().filter(
                    obj -> StacConstant.DATA_SOURCE_E.equals(obj.getDataSource())).toList();
            if (CollUtil.isNotEmpty(emailPayDetialList)) {
                List<Long> emialIdList = emailPayDetialList.stream().map(StacFormPayDetail::getSlId)
                        .filter(Objects::nonNull).distinct().toList();
                if (CollUtil.isNotEmpty(emialIdList)) {
                    stacEmailPayDetailService.update(new LambdaUpdateWrapper<StacEmailPayDetail>()
                            .set(StacEmailPayDetail::getStatus, StacConstant.AutoStacStatus.UN_DONE.getState())
                            .set(StacEmailPayDetail::getStacBusinessId, null)
                            .in(StacEmailPayDetail::getId, emialIdList));
                }
            }
            //处理附件
            removeEmailAttachment(businessId, payDetailList);
        }

        payDetailService.remove(new LambdaUpdateWrapper<StacFormPayDetail>().in(StacFormPayDetail::getBusinessId, list));
        rvDetailService.update(new LambdaUpdateWrapper<StacFormRvDetail>()
                .set(StacFormRvDetail::getSubProcBusid, null)
                .set(StacFormRvDetail::getGroupNo, null)
                .set(StacFormRvDetail::getPartStacReason, null)
                .set(StacFormRvDetail::getPartStac, StacConstant.COMM_RESULT_N)
                .eq(StacFormRvDetail::getBusinessId, businessId)
                .in(StacFormRvDetail::getSubProcBusid, list));

        //AR10回款明细获取流程数据处理
        if(hasPcData){
            pcInvoiceService.update(new LambdaUpdateWrapper<AcrcFormPaymentCollectionInvoice>()
                    .set(AcrcFormPaymentCollectionInvoice::getStacBusinessId, null)
                    .set(AcrcFormPaymentCollectionInvoice::getSubProcBusid, null)
                    .eq(AcrcFormPaymentCollectionInvoice::getStacBusinessId, businessId)
                    .in(AcrcFormPaymentCollectionInvoice::getSubProcBusid, list));
            pcZkService.update(new LambdaUpdateWrapper<AcrcFormPaymentCollectionZk>()
                    .set(AcrcFormPaymentCollectionZk::getStacBusinessId, null)
                    .set(AcrcFormPaymentCollectionZk::getSubProcBusid, null)
                    .eq(AcrcFormPaymentCollectionZk::getStacBusinessId, businessId)
                    .in(AcrcFormPaymentCollectionZk::getSubProcBusid, list));
        }

        procService.remove(new LambdaUpdateWrapper<StacFormProc>().in(StacFormProc::getBusinessId, list));
        //重置自动清账标记
        procService.update(new LambdaUpdateWrapper<StacFormProc>()
                .set(StacFormProc::getAutoStac, 0)
                .set(StacFormProc::getPartStac, AcrcConstant.COMM_NO_NUMBER)
                .eq(StacFormProc::getBusinessId, businessId));
        //重置公共表头标记
        headService.update(new LambdaUpdateWrapper<CommCcpHead>()
                .set(CommCcpHead::getPartStac, AcrcConstant.COMM_NO_NUMBER)
                .eq(CommCcpHead::getBusinessId, businessId));

    }

    @Override
    public boolean isPartStac(AcrcStacForm stacForm) {
        // 获取RV单数据
        List<StacFormRvDetail> rvDetailList = stacForm.getRvDetailList();
        // 获取应收付款明细数据
        List<StacFormPayDetail> payDetailList = stacForm.getPayDetailList();

        List<AcrcFormPaymentCollectionInvoice> invoicelist = stacForm.getInvoiceList();

        if (CollUtil.isNotEmpty(rvDetailList) && CollUtil.isNotEmpty(payDetailList)) {
            //应收明细单合计金额
            BigDecimal payAmount = BigDecimal.ZERO;
            for (StacFormPayDetail payDetail : payDetailList) {
                if (StacConstant.DOC_TYPE_1.equals(payDetail.getDoctyp())) {
                    //单据类型为金税票号时，统计SAP发票未清金额
                    payAmount = NumberUtil.add(payAmount, payDetail.getWrbtrVat());
                } else if (!StacConstant.DOC_TYPE_6.equals(payDetail.getDoctyp())) {
                    //单据类型非金税票号，尾差调整时，获取单据金额
                    payAmount = NumberUtil.add(payAmount, payDetail.getDocAmount());
                }
            }

            //获取RV单金额
            BigDecimal rvTotalAmount = rvDetailService.getRvTotalAmount(rvDetailList);
            //统计金税票号金额
            BigDecimal payTotalAmount = payDetailService.getPayTotalAmount(payDetailList);
            log.info("payAmount：{}，rvTotalAmount：{}，payTotalAmount：{}", payAmount, rvTotalAmount, payTotalAmount);
            StacFormRvDetail first = rvDetailList.getFirst();
            String kunnr = first.getKunnr();
            String kkber = first.getKkber();
            String vkorg = first.getVkorg();
            String bu = first.getBu();
            log.info("客户：{}，业务类型：{}，组织：{}，事业部：{}", kunnr, kkber, vkorg, bu);
            String kvgr3 = "";
            List<MdmCustomerSales> list = acrcMdmService.queryCustomerSales(vkorg, kunnr, kkber);
            if (CollUtil.isNotEmpty(list)) {
                List<String> kvgr3List = list.stream().map(MdmCustomerSales::getKvgr3).distinct().toList();
                kvgr3 = kvgr3List.getFirst();
            }
            String zkhxldm = acrcMdmService.queryCustMgtAttrByBu(vkorg, bu, kunnr);
            log.info("客户组3：{}，客户小类：{}", kvgr3, zkhxldm);
            int hasLimitAmount = setTailDifferenceFlagPc(rvTotalAmount, rvDetailList, payTotalAmount, invoicelist, kvgr3, zkhxldm);
            log.info("hasLimitAmount：{}", hasLimitAmount);
            //没有修正金额时，验证是否包含尾差
            payDetailList.forEach(item -> {
                if (StacConstant.DOC_TYPE_1.equals(item.getDoctyp())) {
                    item.setHasLimitAmount(hasLimitAmount);
                }
            });

            //设置修正金额
            calculateShareAmount(rvTotalAmount, payTotalAmount, payDetailList);
            //判断是否为部分清账
            //小于，返回-1，大于，返回1，等于，返回0
            int compare = rvTotalAmount.compareTo(payAmount);
            // 这边判断的时候金税发票金额都是按原金额，不是修正金额
            if ((compare > 0 &&
                    payDetailList.stream().allMatch(item -> ObjectUtil.isNotEmpty(item.getHasLimitAmount()) &&
                            StacConstant.NO_LIMIT_AMOUNT_0 == item.getHasLimitAmount())) ||
                    (compare < 0 &&
                            payDetailList.stream().anyMatch(item -> (ObjectUtil.isEmpty(item.getHasLimitAmount()) ||
                                    StacConstant.NO_LIMIT_AMOUNT_0 == item.getHasLimitAmount()) &&
                                    ObjectUtil.isNotEmpty(item.getShareAmount())))) {
                //1、RV单金额＞金税发票金额，所有行项目不包含尾差标识
                //2、RV单金额＜金税发票金额，任一不包含尾差标识，存在修正金额
                return true;
            }
        }
        return false;
    }

    @Override
    public void handleRvBuzei(String businessId) {
        //如果RV单凭证行项目为空，则需要更新
        log.info("handleRvBuzei:{} start", businessId);
        if (StringUtils.isNotEmpty(businessId)) {
            List<StacFormRvDetail> rvList = rvDetailService.list(
                    new LambdaQueryWrapper<StacFormRvDetail>().eq(StacFormRvDetail::getBusinessId, businessId));
            //判断是否有凭证号为空的行项目
            if (CollUtil.isNotEmpty(rvList) &&
                    rvList.stream().anyMatch(item -> StringUtils.isEmpty(item.getBuzei()))) {
                List<StacFormRvDetail> emptyList = rvList.stream().filter(item -> StringUtils.isEmpty(item.getBuzei())).toList();
                for (StacFormRvDetail rvItem : emptyList) {
                    //销售组织
                    String vkorg = rvItem.getVkorg();
                    //客户
                    String kunnr = rvItem.getKunnr();
                    //信贷范围
                    String kkber = rvItem.getKkber();
                    //获取sap未清项明细
                    List<UnpaidResult> sapUnPaidList = getSapUnPaid(vkorg, kunnr, kkber);
                    //更新rv单的凭证行项目号，未清项中特殊总账标记不为空的是RV单，为空的是未清项
                    if (CollUtil.isNotEmpty(sapUnPaidList)) {
                        Optional<UnpaidResult> rvOptional = sapUnPaidList.stream()
                                .filter(item -> StringUtils.isNotEmpty(
                                        item.getUmskz()) && rvItem.getXblnr().equals(item.getXblnr()))
                                .findFirst();
                        //如果不为空，则更新RV单凭证行项目号
                        if (rvOptional.isPresent()) {
                            UnpaidResult rv = rvOptional.get();
                            rvItem.setBuzei(rv.getBuzei());
                        }
                    }
                }
                //更新数据
                rvDetailService.updateBatchById(emptyList);
            }
        }
    }

    @Override
    public void autoMatchRvForJob(String businessId) {
        if (StringUtils.isNotEmpty(businessId) &&
                StacConstant.BUSINESS_TYPE_QZ0101.equals(BatchFormUtils.getBusinessType(businessId))) {
            processBusiness(businessId);
        } else {
            processPendingBusinesses();
        }
    }

    private void processBusiness(String busId) {
        List<StacFormRvDetail> tmpList = rvDetailService.queryStacRvDataById(busId);
        List<StacFormRvDetail> unMatchedRvList = rvDetailService.queryUnMtchRvList(tmpList);

        if (CollUtil.isNotEmpty(unMatchedRvList) &&
                unMatchedRvList.stream().allMatch(item -> StringUtils.isEmpty(item.getRemarks()))) {
            sendAutoMatchMessage(busId);
        }
    }

    private void processPendingBusinesses() {
        List<String> pendingIds = getInProcRvList();
        if (CollUtil.isEmpty(pendingIds)) {
            return;
        }

        for (String id : pendingIds) {
            if (StringUtils.isNotEmpty(id) &&
                    StacConstant.BUSINESS_TYPE_QZ0101.equals(BatchFormUtils.getBusinessType(id))) {
                processBusiness(id);
            }
        }
    }

    private void sendAutoMatchMessage(String busId) {
        log.info("发送自动匹配RV单消息:{}", busId);
        RabbitmqMessageEntity<String> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceDescription("自动匹配RV单");
        messageEntity.setRoutingKey(RabbitmqAutoMatchRvConfig.ROUTING_KEY_AUTO_MTCH_RV);
        messageEntity.setData(busId);
        autoMtchRvProducer.sendMessage(messageEntity);
    }

    @Override
    public boolean autoMatchRvUnPaid(String businessId) throws Exception {
        //自动匹配RV单和未清明细
        log.info("自动匹配RV单和未清明细:{} start", businessId);
        if (StacUtil.isWaitNode(businessId)) {
            List<StacFormRvDetail> rvList = rvDetailService.queryStacRvDataById(businessId);
            if (CollUtil.isNotEmpty(rvList)) {
                IAcrcFormStacService stacService = (IAcrcFormStacService) AopContext.currentProxy();
                //如果存在rv单未关联应收明细的，并且备注为空，才需要自动匹配RV单和未清明细
                if (rvList.stream().anyMatch(item -> StringUtils.isEmpty(item.getSubProcBusid())
                        && StringUtils.isEmpty(item.getRemarks()))) {
                    log.info("存在未匹配的rv单：{}", businessId);
                    if (StacUtil.satisfiedWaitTime(businessId)) {
                        log.info("超过等待时间还没匹上：{}", businessId);
                        //超过等待时间还没匹上，需要人工介入，回到等待节点
                        endWaitNode(businessId, StacConstant.COMM_RESULT_Y);
                        return true;
                    } else {
                        log.info("没有超出等待时长的：{}", businessId);
                        //没有超出等待时长的，继续自动匹配
                        stacService.autoClearAccount(businessId);
                        //原等待节点清账操作
                        List<StacFormRvDetail> lastRvList = rvDetailService.queryRvDetailFromMaster(businessId);
                        if (lastRvList.stream().allMatch(item -> StringUtils.isNotEmpty(item.getSubProcBusid())
                                || StringUtils.isNotEmpty(item.getRemarks()))) {
                            //全部匹配上才继续清账
                            log.info("全部匹配上才继续清账：{}", businessId);
                            stacService.accountClearAtWaitNode(businessId);
                        }
                    }
                } else {
                    //原等待节点清账操作
                    log.info("RV已经全部匹配上直接清账：{}", businessId);
                    stacService.accountClearAtWaitNode(businessId);
                }
            } else {
                //结束等待节点回到共享
                log.info("rv单为空：{}", businessId);
                endWaitNode(businessId, StacConstant.COMM_RESULT_Y);
            }
        } else {
            log.info("清账流程：{}当前节点非等待节点", businessId);
        }
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void accountClearAtWaitNode(String businessId) throws Exception {
        //先处理RV单凭证行项目信息
        IAcrcFormStacService stacService = (IAcrcFormStacService) AopContext.currentProxy();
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
                    .set(StacFormProc::getNeedWait, 0)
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
                StacResultDTO stacResult = stacService.accountVoucher(item);
                log.info("调用SAP记账、清账、冲销接口结果：{}", stacResult);
                //更新RV单的状态为清账中
                if (StacConstant.CHECK_STAC_AMOUNT_CODE_S == stacResult.getErrorCode()) {
                    rvDetailService.update(new LambdaUpdateWrapper<StacFormRvDetail>()
                            .set(StacFormRvDetail::getStacStatus, StacConstant.STAC_DOING)
                            .eq(StacFormRvDetail::getSubProcBusid, item.getRvDetailList().getFirst().getSubProcBusid()));
                }
            }
        } else {
            //结束等待节点回到共享
            log.info("没有可清账数据：{}", businessId);
            endWaitNode(businessId, StacConstant.COMM_RESULT_Y);
        }
    }

    @Override
    public void endStacWaitNode(String businessId, String isFocPool) throws Exception {
        endWaitNode(businessId, isFocPool);
    }

    @Override
    public List<StacFormRvDetail> queryFundsMergeData(StacRvMergeFilter filter) {
        // 提取过滤条件
        String businessId = filter.getBusinessId();
        String vkorg = filter.getVkorg();
        String kunnr = filter.getKunnr();
        String kkber = filter.getKkber();
        String inforSources = filter.getInforSources();

        // 获取当前代理并调用SAP接口
        IAcrcFormStacService currentProxy = (IAcrcFormStacService) AopContext.currentProxy();
        StacResultMsg returnMsg = currentProxy.unpaidRvForMerge(vkorg, kunnr, false);

        // 接口调用失败直接返回空列表
        if (!StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
            return Collections.emptyList();
        }

        // 处理空结果
        List<StacFormRvDetail> rvDetailList = returnMsg.getRvDetailList();
        if (CollUtil.isEmpty(rvDetailList)) {
            return Collections.emptyList();
        }

        // 查询处理中的RV详情并替换数据
        List<String> xblnrList = rvDetailList.stream()
                .map(StacFormRvDetail::getXblnr)
                .distinct()
                .collect(Collectors.toList());

        Map<String, RvUsedDetailVO> rvUsedMap = rvDetailService.queryRvUsedDetail(xblnrList);
        if (CollUtil.isNotEmpty(rvUsedMap)) {
            for(StacFormRvDetail detail : rvDetailList){
                String xblnr = detail.getXblnr();
                RvUsedDetailVO usedRvDetailVO = rvUsedMap.get(xblnr);
                if(ObjectUtil.isNotEmpty(usedRvDetailVO)){
//                    BigDecimal wrbtrRv = NumberUtil.nullToZero(detail.getWrbtrrv());
//                    BigDecimal usedAmt = usedRvDetailVO.getUsedAmt();
//                    BigDecimal restAmt = NumberUtil.sub(wrbtrRv, usedAmt);
//                    detail.setWrbtrrv(restAmt);
                    String businessIdNew = CollUtil.isNotEmpty(usedRvDetailVO.getBizIdList())
                            ? usedRvDetailVO.getBizIdList().getFirst() : StringUtils.EMPTY;
                    detail.setBusinessId(businessIdNew);
                    String procStatus = CollUtil.isNotEmpty(usedRvDetailVO.getProcStatusList())
                            ? usedRvDetailVO.getProcStatusList().getFirst() : StringUtils.EMPTY;
                    detail.setProcStatus(procStatus);
                }
            }
        }

        // 合并过滤条件并执行过滤
        List<StacFormRvDetail> result = rvDetailList.stream()
                .filter(obj -> StringUtils.isEmpty(kkber) || kkber.equals(obj.getKkber()))
                .filter(obj -> StringUtils.isEmpty(inforSources) || inforSources.equals(obj.getInforSources()))
                .filter(obj -> !StringUtils.equals(businessId, obj.getBusinessId()))
                .filter(obj -> 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(obj.getWrbtrrv())))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(result)) {
            return Collections.emptyList();
        }

        List<StacFormRvDetail> list1 = result.stream()
                .sorted(Comparator.comparing(
                        StacFormRvDetail::getBankrefid,
                        Comparator.nullsFirst(Comparator.naturalOrder()) // 空值排在最前面
                )).toList();
        //加载清账状态字典码配置
        Map<String, String> stacStatusMap = acrcMdmService.loadDictDataMap(DictConstant.STAC_STATUS);
        //获取回款明细信息来源字典码配置
        Map<String, String> inforSourceMap = acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES);
        //获取CAM字典码配置
        Map<String, String> camMap = acrcMdmService.loadDictDataMap(DictConstant.CAM);
        //按公司代码获取信贷范围主数据信息
        Map<String, String> kkberMap = acrcMdmService.queryControlAreas(list1.getFirst().getBukrs());

        list1.forEach(item -> {
            item.setInforSourcesTxt(StringUtils.trimToEmpty(inforSourceMap.get(item.getInforSources())) + "&" + camMap.get(item.getCam()));
            item.setRvItemKey(StacUtil.queryRvItemKey(item.getBukrs(), item.getBelnr(), item.getJzdatYear()));
            item.setBusChack(StacConstant.ENABLE);
            item.setFsscChack(StacConstant.ENABLE);
            item.setKkberTxt(kkberMap.get(item.getKkber()));
            item.setStacStatusTxt(stacStatusMap.get(item.getStacStatus()));
        });
        return list1;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String fundsMerge(MergeRvInfoDTO rvInfoDTO) {
        String businessId = rvInfoDTO.getBusinessId();
        StacFormProc stacFormProc = procService.queryStacFormById(businessId);
        if (ObjectUtil.isNull(stacFormProc)) {
            return "未查询到清账单据信息！";
        }
        StacRvMergeFilter filter = new StacRvMergeFilter();
        filter.setVkorg(stacFormProc.getVkorg());
        filter.setKunnr(stacFormProc.getKunnr());
        filter.setBusinessId(businessId);
        //获取最新的未清账的rv单
        IAcrcFormStacService currentProxy = (IAcrcFormStacService) AopContext.currentProxy();
        List<StacFormRvDetail> unpaidRvList = currentProxy.queryFundsMergeData(filter);
        if (CollUtil.isEmpty(unpaidRvList)) {
            return "所选RV单均已清账！";
        }

        Map<String, StacFormRvDetail> originMap = unpaidRvList.stream().collect(Collectors.toMap(
                StacFormRvDetail::getXblnr,
                detail -> detail,
                (existing, replacement) -> existing
        ));

        List<String> rvList = rvInfoDTO.getRvList();
        List<StacFormRvDetail> selectedList = unpaidRvList.stream().filter(
                obj -> rvList.contains(obj.getXblnr())).toList();
        if (CollUtil.isEmpty(selectedList)) {
            return "所选RV单均已清账！";
        }
        StringBuilder sbd = new StringBuilder();
        //判断在途单据
        List<StacFormRvDetail> inProcList = selectedList.stream().filter(
                obj -> StringUtils.isNotEmpty(obj.getProcStatus())
                        && AcrcRuleUtil.isHandle(obj.getProcStatus())).toList();
        String msgFormat = "{0}在审批中，业务单号{1}，请将该单据结束后再合并清账;";
        if (CollUtil.isNotEmpty(inProcList)) {
            for (StacFormRvDetail item : inProcList) {
                sbd.append(MessageFormat.format(msgFormat, item.getXblnr(), item.getBusinessId()));
            }
            return sbd.toString();
        }

        //款项合并处理
        Map<String, String> stacStatusMap = acrcMdmService.loadDictDataMap(DictConstant.STAC_STATUS);
        //获取当前业务单号的最大行项目号
        int rvId = rvDetailService.queryRvDetailMaxRvId(businessId);
        rvId++;
        //获取银行流程号
        List<String> bankrefidList = new ArrayList<>();
        for (StacFormRvDetail item : selectedList) {
            //将id置空
            item.setId(null);
            item.setRvId(rvId++);
            //将原业务单号赋值到款项合并原业务单据号
            item.setOriginalBusId(item.getBusinessId());
            //将当前业务单号赋值到业务单号中
            item.setBusinessId(businessId);
            bankrefidList.add(item.getBankrefid());
            //重置字段
            StacFormRvDetail originRvDetail = originMap.get(item.getXblnr());
            if (ObjectUtil.isNotNull(originRvDetail)) {
                Date budat = originRvDetail.getBudat();
                item.setBudat(ObjectUtil.isEmpty(budat) ? null : new Timestamp(budat.getTime()));
                Date jzdat = originRvDetail.getJzdat();
                item.setJzdat(ObjectUtil.isEmpty(jzdat) ? null : new Timestamp(jzdat.getTime()));
            }
            //清账标记：未清账
            item.setStacStatus(StacConstant.STAC_UN_DONE);
            item.setStacStatusTxt(stacStatusMap.get(StacConstant.STAC_UN_DONE));
            item.setBusChack(StacConstant.ENABLE);
            item.setFsscChack(StacConstant.ENABLE);
            item.setSubProcBusid(null);
            item.setToeccLinenum(null);
            item.setRemarks(null);
            item.setGroupNo(null);
            item.setPartStac(null);
            item.setPartStacReason(null);
        }
        //去重
        List<String> bankList = bankrefidList.stream().distinct().toList();
        //防止重复合并，合并先，先删除当前单据的银行流程号行项目
        rvDetailService.remove(new LambdaUpdateWrapper<StacFormRvDetail>()
                .eq(StacFormRvDetail::getBusinessId, businessId)
                .in(StacFormRvDetail::getBankrefid, bankList));
        //将款项合并的银行流程添加到当前流程中
        rvDetailService.saveOrUpdateBatch(selectedList);
        return StringUtils.EMPTY;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean receiveStacAccountResult(PushBussSysDataDto data) {
        if(ObjectUtil.isEmpty(data) || ObjectUtil.isEmpty(data.getBody())){
            log.error("账扣清账记账凭证返回结果为空！");
            return false;
        }
        PushBussSysDataDto.Result result = data.getBody();
        String businessId = result.getBusinessId();
        if(StringUtils.isEmpty(businessId)){
            log.error("账扣清账接收记账凭证结果，业务单号为空！");
            return false;
        }

        //凭证状态
        String voucherStatus = result.getVoucherStatus();

        //如果是NON_PUSH-已生成未推送，需要调用指令接口通知记账引擎可以推送sap
        if(VoucherConstant.VOUCHER_STATUS_NON_PUSH.equals(voucherStatus)){
            remoteVoucherService.revBussOpr(new BussOperatorDto(businessId, businessId,
                    VoucherConstant.VOUCHER_TYPE_GL, VoucherConstant.OPERATE_TYPE_PUSH));
        }else{
            // 查询公共表头
            CommCcpHead head = headService.searchHeadByBusinessId(businessId);
            // 查询对账业务表头信息
            DiffFormBatchHead formBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);

            //凭证id
            Long voucherId = result.getVoucherId();
            //凭证编码
            String voucherCode = result.getVoucherCode();
            //凭证名称
            String voucherName = result.getVoucherName();
            //失败原因
            String errMsg = result.getErrMsg();
        }

        return false;
    }

    @Override
    public String checkGroupAmt(AcrcStacFormNotDetail stacForm) {
        if(ObjectUtil.isEmpty(stacForm) || CollUtil.isEmpty(stacForm.getStacFormList())){
            return StringUtils.EMPTY;
        }
        List<AcrcStacForm> stacFormList = stacForm.getStacFormList();
        for (AcrcStacForm form : stacFormList) {
            List<StacFormRvDetail> rvDetailList = form.getRvDetailList();
            List<StacFormPayDetail> payDetailList  = getPayDetailList(form);
            if(CollUtil.isNotEmpty(rvDetailList) && CollUtil.isNotEmpty(payDetailList)
            && payDetailList.stream().anyMatch(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp())
                    && 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(item.getShareAmount())))){
                //获取RV单金额
                BigDecimal rvTotalAmount = NumberUtil.nullToZero(rvDetailService.getRvTotalAmount(rvDetailList));
                boolean mtchByPc = rvDetailList.stream().anyMatch(
                        item -> StacConstant.MTCH_DATA_TYPE_PC.equals(item.getMtchDataType()));
                //统计金税票号金额
                BigDecimal payTotalAmount = mtchByPc ? getPayTotalAmountByPc(form.getInvoiceList(), form.getZkList())
                        : NumberUtil.nullToZero(payDetailService.getPayTotalAmount(payDetailList));
                if(0 != rvTotalAmount.compareTo(payTotalAmount)){
                    return "差额不为0，请确认修正金额";
                }
            }
        }
        return StringUtils.EMPTY;
    }

    @Override
    public String checkPcData(AcrcStacFormNotDetail stacForm) {
        // 前置校验
        if (ObjectUtil.isEmpty(stacForm) || CollUtil.isEmpty(stacForm.getStacFormList())) {
            return StringUtils.EMPTY;
        }

        // 收集所有未完成的PC业务ID
        List<String> incompletePcBizIds = stacForm.getStacFormList().stream()
                .map(AcrcStacForm::getPayDetailList)
                .filter(CollUtil::isNotEmpty)
                .flatMap(Collection::stream)
                .map(StacFormPayDetail::getPcBusinessId)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .collect(Collectors.toList());

        // 如果没有PC业务ID，直接返回
        if (CollUtil.isEmpty(incompletePcBizIds)) {
            return StringUtils.EMPTY;
        }

        // 批量查询流程状态
        Map<String, String> procMap = BatchFormUtils.getProcStatus(incompletePcBizIds);

        // 筛选未完成的流程
        List<String> unfinishedBizIds = incompletePcBizIds.stream()
                .filter(bizId -> !ProcessConstants.Status.COMPLETED.getState().equals(procMap.get(bizId)))
                .collect(Collectors.toList());

        // 返回结果
        return CollUtil.isNotEmpty(unfinishedBizIds)
                ? MessageFormat.format("回款明细获取流程{0}未审批完成！", String.join(",", unfinishedBizIds))
                : StringUtils.EMPTY;
    }

    @Override
    public String getBusinessType(List<StacFormRvDetail> rvDetails) {
        return getBusinessTypeByRv(rvDetails);
    }

    private List<StacFormPayDetail> getPayDetailList(AcrcStacForm stacForm){
        if(ObjectUtil.isEmpty(stacForm)){
            return Collections.emptyList();
        }
        if(CollUtil.isNotEmpty(stacForm.getPayDetailList())){
            return stacForm.getPayDetailList();
        }
        if(CollUtil.isNotEmpty(stacForm.getFailStacPayDetailList())){
            return stacForm.getFailStacPayDetailList();
        }
        if(CollUtil.isNotEmpty(stacForm.getFailStacPayDetailList())){
            return stacForm.getFailStacPayDetailList();
        }
        return Collections.emptyList();
    }

    /**
     * @MethodName: endWaitNode
     * @Description: 结束等待节点
     * @Author: yangmingrui
     * @Date: 2025/7/7 13:48
     * @param: businessId
     * @param: isFocPool
     */
    private void endWaitNode(String businessId, String isFocPool) {
        CommCcpHead ccpHead = headService.searchHeadByBusinessId(businessId);
        String flowInstanceId = ccpHead.getFlowInstanceId();
        if (ObjectUtil.isNotEmpty(ccpHead) && StringUtils.isNotEmpty(flowInstanceId)) {
            String businessType = BatchFormUtils.getBusinessType(businessId);
            if (StacConstant.BUSINESS_TYPE_QZ0101.equals(businessType)) {
                //更新是否需要等待标记
                Integer needWait = !StacUtil.satisfiedWaitTime(businessId) ? 1 : 0;
                log.info("更新是否需要等待标记：{}-{}", businessId, needWait);
                procService.update(new LambdaUpdateWrapper<StacFormProc>()
                        .set(StacFormProc::getNeedWait, needWait)
                        .eq(StacFormProc::getBusinessId, businessId));
            }
            //更新是否等待节点
            procService.update(new LambdaUpdateWrapper<StacFormProc>()
                    .set(StacFormProc::getWaitNodeFlag, 0)
                    .eq(StacFormProc::getBusinessId, businessId));
            // #7686结束等待接点方法优化 xinpu 20260113
            // processService.saveDraft(ccpHead, ProcessConstants.Status.IN_PROCESS.getState());
            processService.completeWaitTask(flowInstanceId, isFocPool);
        }
    }

    /**
     * @MethodName: getInProcRvList
     * @Description: 获取审批中的清账流程单据
     * @Author: yangmingrui
     * @Date: 2025/6/23 21:26
     * @return: java.util.List<java.lang.String>
     */
    private List<String> getInProcRvList() {
        List<String> ids = new ArrayList<>();
        // 获取当前日期
        Calendar calendar = Calendar.getInstance();
        Date currentDate = calendar.getTime();
        // 减去两周
        calendar.add(Calendar.WEEK_OF_YEAR, -2);
        Date twoWeeksAgoDate = calendar.getTime();
        List<StacFormProc> procList = procService.list(new LambdaQueryWrapper<StacFormProc>()
                .eq(StacFormProc::getBusinessType, StacConstant.BUSINESS_TYPE_QZ0101)
                .gt(StacFormProc::getCreateTime, twoWeeksAgoDate));
        if (CollUtil.isNotEmpty(procList)) {
            List<FlowInstance> flowList = acrcMdmService.queryProcStatusMap(
                    procList.stream().map(StacFormProc::getBusinessId).toList());
            if (CollUtil.isNotEmpty(flowList)) {
                ids = flowList.stream().filter(item ->
                                ProcessConstants.Status.IN_PROCESS.getState().equals(item.getStatus()))
                        .map(FlowInstance::getBusinessId).toList();
            }
        }
        return ids;
    }

    /**
     * @MethodName: removeEmailAttachment
     * @Description: 解除附件关联关系
     * @Author: yangmingrui
     * @Date: 2025/1/1 21:05
     * @param: businessId 业务单号
     * @param: delePayDetailList
     */
    private void removeEmailAttachment(String businessId, List<StacFormPayDetail> delePayDetailList) {
        // 过滤出要删除的、数据源为E的付款明细的ID
        Set<Long> deleSlIds = delePayDetailList.stream()
                .filter(detail -> StacConstant.DATA_SOURCE_E.equals(detail.getDataSource()))
                .map(StacFormPayDetail::getSlId)
                .collect(Collectors.toSet());

        if (deleSlIds.isEmpty()) {
            // 如果没有要删除的ID，直接返回
            return;
        }

        // 查询与业务ID相关的子业务ID
        Set<String> wholeSubBusIds = rvDetailService.list(
                        new LambdaQueryWrapper<StacFormRvDetail>()
                                .eq(StacFormRvDetail::getBusinessId, businessId)
                                .select(StacFormRvDetail::getSubProcBusid)
                ).stream()
                .map(StacFormRvDetail::getSubProcBusid)
                .collect(Collectors.toSet());

        if (wholeSubBusIds.isEmpty()) {
            return; // 如果没有相关的子业务ID，直接返回
        }

        // 查询所有相关的付款明细，并过滤出数据源为E的明细的ID
        Set<Long> emailSlIds = payDetailService.list(
                        new LambdaQueryWrapper<StacFormPayDetail>()
                                .in(StacFormPayDetail::getBusinessId, wholeSubBusIds)
                ).stream()
                .filter(detail -> StacConstant.DATA_SOURCE_E.equals(detail.getDataSource()))
                .map(StacFormPayDetail::getSlId)
                .collect(Collectors.toSet());

        // 查询所有相关的Email付款详情
        List<StacEmailPayDetail> wholeEmailList = stacEmailPayDetailService.list(
                new LambdaQueryWrapper<StacEmailPayDetail>()
                        .in(StacEmailPayDetail::getId, emailSlIds)
        );

        // 计算所有Email付款详情的webLink数量
        Map<String, Long> webLinkCountMap = wholeEmailList.stream()
                .collect(Collectors.groupingBy(StacEmailPayDetail::getFileKey, Collectors.counting()));

        // 计算要删除的Email付款详情的webLink数量
        Map<String, Long> deleWebLinkCountMap = wholeEmailList.stream()
                .filter(detail -> deleSlIds.contains(detail.getId()))
                .collect(Collectors.groupingBy(StacEmailPayDetail::getFileKey, Collectors.counting()));

        // 找出要删除的webLink（即在整个列表中计数为0或在删除列表中计数与整个列表计数相等的webLink）
        List<String> deleWebLinks = deleWebLinkCountMap.entrySet().stream()
                .filter(entry -> webLinkCountMap.getOrDefault(entry.getKey(), 0L).equals(entry.getValue()))
                .map(Map.Entry::getKey).toList();

        if (CollUtil.isNotEmpty(deleWebLinks)) {
            List<FileFormInfo> fileInfoList = Optional.ofNullable(
                            remoteFileService.getByBusinessId(businessId, SecurityConstants.INNER))
                    .map(R::getData).orElseGet(Collections::emptyList);
            if (CollUtil.isNotEmpty(fileInfoList)) {
                List<Long> deleFileList = fileInfoList.stream().filter(
                                obj -> deleWebLinks.contains(obj.getFileKey()))
                        .map(FileFormInfo::getId).toList();
                if (CollUtil.isNotEmpty(deleFileList)) {
                    remoteFileService.deleteFileNoIdentity(deleFileList.toArray(new Long[0]), SecurityConstants.INNER);
                }
            }
        }
    }

    /**
     * @MethodName: autoClearCheck
     * @Description: 自动清账校验
     * @Author: yangmingrui
     * @Date: 2024/11/19 15:42
     * @param: businessId 单据号
     * @return: java.lang.String
     */
    private String autoClearCheck(String businessId) {
        // 检查业务单号是否为空
        if (StringUtils.isEmpty(businessId)) {
            return "业务单号不能为空!";
        }

        // 查询业务单头信息
        StacFormProc head = procService.queryStacFormById(businessId);
        if (ObjectUtil.isEmpty(head)) {
            return "未查询到业务单信息!";
        }

        // 查询所有RV明细
        List<StacFormRvDetail> rvList = rvDetailService.queryStacRvDataById(businessId);
        if (CollUtil.isEmpty(rvList)) {
            return "未查询到RV单数据信息!";
        }

        // 过滤出需要清账的RV明细
        List<StacFormRvDetail> rvDetailList = rvList.stream()
                .filter(detail -> StringUtils.isEmpty(detail.getSubProcBusid()) && StringUtils.isEmpty(detail.getRemarks()))
                .toList();

        // 检查是否有需要清账的RV明细
        if (CollUtil.isEmpty(rvDetailList)) {
            return "所有RV单已关联付款明细，不需要自动匹配!";
        }

        // 如果没有错误，返回空字符串表示成功
        return AcrcConstant.EMPTY_STRING;
    }

    /**
     * @MethodName: getCfgTailAmount
     * @Description:
     * @Author: yangmingrui
     * @Date: 2024/11/19 15:56
     * @param: bu
     * @param: kvgr3
     * @param: zkhxldm
     * @return: java.math.BigDecimal
     */
    private BigDecimal getCfgTailAmount(String bu, String kvgr3, String zkhxldm) {
        //尾差配置表是否只到事业部维度
        boolean onlyBuDimension = tailDifferenceService.isOnlyBuDimension(bu);
        //事业部+客户中类+客户小类的key
        String tailDiffKey = onlyBuDimension ? bu : tailDifferenceService.genTailDiffKey(bu, kvgr3, zkhxldm);
        //按事业部获取尾差配置
        Map<String, BigDecimal> tailDiffAmountMap = tailDifferenceService.queryTailDiffAmount(bu);
        return tailDiffAmountMap.containsKey(tailDiffKey) ?
                NumberUtil.nullToZero(tailDiffAmountMap.get(tailDiffKey)).abs() : BigDecimal.ZERO;
    }

    /**
     * @MethodName: updateRvBuzeiByItem
     * @Description: 更新RV单凭证行项目
     * @Author: yangmingrui
     * @Date: 2024/11/19 15:34
     * @param: unpaidResults 未清项
     * @param: rvItem rv单信息
     */
    private void updateRvBuzeiByItem(List<UnpaidResult> unpaidResults, StacFormRvDetail rvItem) {
        //更新rv单的凭证行项目号，未清项中特殊总账标记不为空的是RV单，为空的是未清项
        if (CollUtil.isNotEmpty(unpaidResults)) {
            Optional<UnpaidResult> rvOptional = unpaidResults.stream()
                    .filter(item -> StringUtils.isNotEmpty(item.getUmskz()) && rvItem.getXblnr().equals(item.getXblnr()))
                    .findFirst();

            if (rvOptional.isPresent()) {
                UnpaidResult rv = rvOptional.get();
                rvItem.setBuzei(rv.getBuzei());
            }
        }
    }

    /**
     * @MethodName: getSapUnpaidExcludeInProc
     * @Description: 获取sap未清项，排除在途的
     * @Author: yangmingrui
     * @Date: 2024/11/19 16:09
     * @param: vkorg 销售组织
     * @param: kunnr 客户
     * @param: unpaidResults 未清项
     * @return: java.util.List<cn.wilmar.acrc.domain.StacFormPayDetail>
     */
    private List<StacFormPayDetail> getSapUnpaidExcludeInProc(String vkorg, String kunnr, List<UnpaidResult> unpaidResults) {
        List<StacFormPayDetail> payDetailList = new ArrayList<>();
        if (CollUtil.isNotEmpty(unpaidResults)) {
            //特殊总账标识为空的是未清项，不为空的是RV单
            List<UnpaidResult> list = unpaidResults.stream().filter(item -> StringUtils.isEmpty(item.getUmskz())
                    && StringUtils.isNotEmpty(item.getVatnum())).toList();
            if (CollUtil.isNotEmpty(list)) {
                Map<String, String> docTypMap = acrcMdmService.loadDictDataMap(DictConstant.DOC_TYP);
                list.forEach(item -> {
                    StacFormPayDetail payDetail = new StacFormPayDetail();
                    payDetail.setDoctyp(StacConstant.DOC_TYPE_1);
                    payDetail.setDoctypTxt(docTypMap.get(payDetail.getDoctyp()));
                    payDetail.setVkorg(vkorg);
                    payDetail.setKunnr(kunnr);
                    payDetail.setInvoicenum(item.getVatnum());
                    payDetail.setWrbtrVat(item.getWrbtrVat());
                    payDetail.setZivdate(item.getZivdate());//增值税发票日期
                    payDetailList.add(payDetail);
                });
            }
        }
        return payDetailList;
    }

    /**
     * @MethodName: autoClearAccountByDirectType
     * @Description: 客户回款明细至共享（直连）自动清账数据匹配
     * @Author: yangmingrui
     * @Date: 2024/11/18 14:10
     * @param: rvItem
     * @param: sapUnPaidList
     * @param: cfgTailAmount
     * @param: formList
     * @return: boolean
     */
    private boolean autoClearAccountByDirectType(StringBuilder sbd, StacFormRvDetail rvItem, List<StacFormPayDetail> sapUnPaidList,
                                                 BigDecimal cfgTailAmount, List<AutoStacFormVO> formList) {
        boolean autoMtched = false;
        //销售组织
        String vkorg = rvItem.getVkorg();
        //客户
        String kunnr = rvItem.getKunnr();
        //查询回款发票信息
        List<StacFormHkInvoice> hkList = fpService.queryHkInvoiceForStac(vkorg, kunnr);
        if (CollUtil.isNotEmpty(hkList)) {
            /**
             * 4.1在数据库查询客户回款明细数据“销售组织+客户号+付款总金额”与清账任务中RV单的“销售组织+客户号+银行流水金额”一致的数据
             * 4.1.1若未查询到客户回款明细数据，则创建待办，流转至人工处理
             * 4.2	"若查询到客户回款明细数据（以下查询及使用数据时，注意数据的锁定，避免重复使用数据）
             * ①按照客户回款明细数据的“金税发票号”，匹配我司SAP待清账发票数据“SAP金税票号”（按客户数据是否查到我司数据）
             * ②逐行校验客户回款明细数据的“金税发票金额”与我司SAP待清账发票数据的“SAP发票未清金额”是否在尾差范围内（±1元，和对账价差容差是同一个）（客户数据与我司数据是否一致）
             * ③校验我司SAP待清账发票数据的“SAP发票未清金额”合计与“银行流水金额”是否在尾差范围内（尾差配置表）（清账明细与清账总金额是否一致）
             * 4.2.1若任一校验不通过，则创建待办，流转至共享中心人工处理
             * 4.3若校验均通过
             * 1、自动清账
             * 2、在数据库中将已使用的客户回款明细数据标记删除
             * 3、清账流程结束
             * 4.3.1若清账失败、数据删除异常、流程结束失败，则创建待办，流转至共享中心人工处理
             * 5转人工处理的单据，若不需要清账，则人工结束流程系统无需做处理；若需要清账，确认是时间差或者客户已提供正确的明细，在待办中刷新，可再次运行自动清账逻辑
             */
            //银行流水金额
            BigDecimal amount = NumberUtil.nullToZero(rvItem.getWrbtrrv());
            //找到和rv单银行流水金额一致的回款发票信息
            List<StacFormHkInvoice> hkMtchedList = hkList.stream().filter(
                    obj -> NumberUtil.nullToZero(obj.getFkzje()).compareTo(amount) == 0).toList();
            if (CollUtil.isNotEmpty(hkMtchedList)) {
                Map<String, BigDecimal> hkMap = hkMtchedList.stream().collect(Collectors.toMap(
                        StacFormHkInvoice::getFph, detail -> NumberUtil.nullToZero(detail.getFpje()), (existing, replacement) -> existing));
                String strLoanRc = acrcMdmService.getSystemParam(AcrcConstant.PRICE_LOAN_TOLERANCE);
                BigDecimal loanRc = StringUtils.isNotEmpty(strLoanRc) ?
                        BatchFormUtils.strToBigDecimal(strLoanRc) : BigDecimal.ZERO;
                BigDecimal newRcL = loanRc.negate();
                BigDecimal newRcH = loanRc;
                //获取AP发票未清金额和回款发票金额在±1内的sap未清项
                List<StacFormPayDetail> mtchedSapList = sapUnPaidList.stream().filter(
                        obj -> hkMap.containsKey(obj.getInvoicenum())
                                && BatchFormUtils.between(
                                NumberUtil.nullToZero(obj.getWrbtrVat()).subtract(hkMap.get(obj.getInvoicenum())),
                                newRcL, newRcH)).toList();
                if (CollUtil.isNotEmpty(mtchedSapList)) {
                    BigDecimal totalWrbtrVat = mtchedSapList.stream().map(
                            dto -> NumberUtil.nullToZero(dto.getWrbtrVat())).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal diffAmt = totalWrbtrVat.subtract(amount).abs();
                    //进一步判断sap未清项未清总金额和rv单银行流水金额在尾差配置表范围内
                    if (diffAmt.compareTo(cfgTailAmount) < 1) {
                        //满足条件可以自动清账，处理sap未清明细
                        AutoStacFormVO form = new AutoStacFormVO();
                        List<StacFormRvDetail> rvDetailList = new ArrayList<>();
                        rvDetailList.add(rvItem);
                        form.setRvDetailList(rvDetailList);
                        //回款发票信息更新已使用标记
                        if (diffAmt.compareTo(BigDecimal.ZERO) != 0 && diffAmt.compareTo(cfgTailAmount) < 1) {
                            mtchedSapList.forEach(item -> {
                                if (StacConstant.DOC_TYPE_1.equals(item.getDoctyp())) {
                                    item.setHasLimitAmount(1);
                                }
                            });
                            //处理修正金额
                            calculateAutoShareAmount(amount, totalWrbtrVat, mtchedSapList);
                        }
                        form.setPayDetailList(mtchedSapList);
                        List<StacFormHkInvoice> matchedHkDetails = hkList.stream()
                                .filter(emailDetail -> mtchedSapList.stream()
                                        .anyMatch(sapDetail -> sapDetail.getInvoicenum().equals(emailDetail.getFph())))
                                .toList();
                        matchedHkDetails.forEach(detail -> detail.setSapWrbtrvat(new BigDecimal("-1")));
                        form.setHkList(matchedHkDetails);
                        formList.add(form);
                        autoMtched = true;
                    } else {
                        sbd.append("“RV单金额”与“SAP发票未清金额”合计不一致且超尾差范围!");
                    }
                } else {
                    //需要具体区分是发票号没匹上还是金额不在尾差范围内
                    boolean vatNumSame = sapUnPaidList.stream().anyMatch(obj -> hkMap.containsKey(obj.getInvoicenum()));
                    if (vatNumSame) {
                        sbd.append("客户提供回款明细“金税发票金额”与我司“SAP发票未清金额”不一致且超尾差范围!");
                    } else {
                        sbd.append("客户提供回款明细“金税发票号”无法匹配到我司“SAP金税票号”!");
                    }
                }
            } else {
                sbd.append("未查询到与当前RV单金额一致的客户回款明细!");
            }
        } else {
            sbd.append("未查询到客户回款明细数据！");
        }
        return autoMtched;
    }

    /**
     * @MethodName: autoClearAccountByEmailType
     * @Description: 客户回款明细至共享（邮件）自动清账数据匹配
     * @Author: yangmingrui
     * @Date: 2024/11/18 14:10
     * @param: rvItem
     * @param: sapUnPaidList
     * @return: boolean
     */
    private boolean autoClearAccountByEmailType(StringBuilder sbd, StacFormRvDetail rvItem, List<StacFormPayDetail> sapUnPaidList,
                                                BigDecimal cfgTailAmount, List<AutoStacFormVO> formList) {
        boolean autoMtched = false;
        //销售组织
        String vkorg = rvItem.getVkorg();
        //客户
        String kunnr = rvItem.getKunnr();
        //事业部
        String bu = rvItem.getBu();
        //查询回款发票信息
        List<StacEmailPayDetail> emailList = payDetailService.queryEmailPayDetail(vkorg, bu, kunnr);
        if (CollUtil.isNotEmpty(emailList)) {
            /**
             * 4.1在数据库查询客户回款明细数据“销售组织+客户号+付款总金额”与清账任务中RV单的“销售组织+客户号+银行流水金额”一致的数据
             * 4.1.1若未查询到客户回款明细数据，则创建待办，流转至人工处理
             * 4.2	"若查询到客户回款明细数据（以下查询及使用数据时，注意数据的锁定，避免重复使用数据）
             * ①按照客户回款明细数据的“金税发票号”，匹配我司SAP待清账发票数据“SAP金税票号”（按客户数据是否查到我司数据）
             * ②逐行校验客户回款明细数据的“金税发票金额”与我司SAP待清账发票数据的“SAP发票未清金额”是否在尾差范围内（±1元，和对账价差容差是同一个）（客户数据与我司数据是否一致）
             * ③校验我司SAP待清账发票数据的“SAP发票未清金额”合计与“银行流水金额”是否在尾差范围内（尾差配置表）（清账明细与清账总金额是否一致）
             * 4.2.1若任一校验不通过，则创建待办，流转至共享中心人工处理
             * 4.3若校验均通过
             * 1、自动清账
             * 2、在数据库中将已使用的客户回款明细数据标记删除
             * 3、将数据库中已使用的客户回款明细数据对应的邮件关联至此清账流程
             * 4、清账流程结束
             * 4.3.1若清账失败、数据删除异常、流程结束失败，则创建待办，流转至共享中心人工处理
             * 5转人工处理的单据，若不需要清账，则人工结束流程系统无需做处理；若需要清账，确认是时间差或者客户已提供正确的明细，在待办中刷新，可再次运行自动清账逻辑
             */
            //银行流水金额
            BigDecimal amount = NumberUtil.nullToZero(rvItem.getWrbtrrv());
            //找到和rv单银行流水金额一致的回款发票信息
            List<StacEmailPayDetail> emailMtchedList = emailList.stream().filter(
                    obj -> NumberUtil.nullToZero(obj.getFkzje()).compareTo(amount) == 0).toList();
            if (CollUtil.isNotEmpty(emailMtchedList)) {
                Map<String, BigDecimal> emailMap = emailMtchedList.stream().collect(Collectors.toMap(
                        StacEmailPayDetail::getFph,
                        detail -> NumberUtil.nullToZero(detail.getFpje()),
                        (existing, replacement) -> existing));
                String strLoanRc = acrcMdmService.getSystemParam(AcrcConstant.PRICE_LOAN_TOLERANCE);
                BigDecimal loanRc = StringUtils.isNotEmpty(strLoanRc) ?
                        BatchFormUtils.strToBigDecimal(strLoanRc) : BigDecimal.ZERO;
                BigDecimal newRcL = loanRc.negate();
                BigDecimal newRcH = loanRc;
                //获取AP发票未清金额和回款发票金额在±1内的sap未清项
                /*
                 * #1793 2025-4-3 10:38:52-ymr
                 * 根据邮件解析数据，自动清账匹配时只取状态是0的（未匹配），如果金税发票金额为空，
                 * 则不校验客户回款明细数据的“金税发票金额”与我司SAP待清账发票数据的“SAP发票未清金额”是否在尾差范围内（±1元）
                 */
                List<StacFormPayDetail> mtchedSapList = sapUnPaidList.stream().filter(
                        obj -> emailMap.containsKey(obj.getInvoicenum())
                                && (BatchFormUtils.between(
                                NumberUtil.nullToZero(obj.getWrbtrVat()).subtract(emailMap.get(obj.getInvoicenum())),
                                newRcL, newRcH)
                                || 0 == NumberUtil.nullToZero(emailMap.get(obj.getInvoicenum())).compareTo(BigDecimal.ZERO)
                        )).toList();
                if (CollUtil.isNotEmpty(mtchedSapList)) {
                    BigDecimal totalWrbtrVat = mtchedSapList.stream().map(
                            dto -> NumberUtil.nullToZero(dto.getWrbtrVat())).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal diffAmt = totalWrbtrVat.subtract(amount).abs();
                    //进一步判断sap未清项未清总金额和rv单银行流水金额在尾差配置表范围内
                    if (diffAmt.compareTo(cfgTailAmount) < 1) {
                        //满足条件可以自动清账，处理sap未清明细
                        AutoStacFormVO form = new AutoStacFormVO();
                        List<StacFormRvDetail> rvDetailList = new ArrayList<>();
                        rvDetailList.add(rvItem);
                        form.setRvDetailList(rvDetailList);
                        //回款发票信息更新已使用标记，设置尾差标记，是否有尾差,要排除差异金额为0的情况
                        if (diffAmt.compareTo(BigDecimal.ZERO) != 0 && diffAmt.compareTo(cfgTailAmount) < 1) {
                            mtchedSapList.forEach(item -> {
                                if (StacConstant.DOC_TYPE_1.equals(item.getDoctyp())) {
                                    item.setHasLimitAmount(1);
                                }
                            });
                            //处理修正金额
                            calculateAutoShareAmount(amount, totalWrbtrVat, mtchedSapList);
                        }
                        form.setPayDetailList(mtchedSapList);
                        //邮件回款信息
                        List<StacEmailPayDetail> matchedEmailDetails = emailList.stream()
                                .filter(emailDetail -> mtchedSapList.stream()
                                        .anyMatch(sapDetail -> sapDetail.getInvoicenum().equals(emailDetail.getFph())))
                                .toList();
                        matchedEmailDetails.forEach(detail -> {
                            detail.setStatus(StacConstant.AutoStacStatus.DONE.getState());
                            detail.setStacBusinessId(rvItem.getBusinessId());
                        });
                        form.setEmailList(matchedEmailDetails);
                        formList.add(form);
                        autoMtched = true;
                    } else {
                        sbd.append("“RV单金额”与“SAP发票未清金额”合计不一致且超尾差范围!");
                    }
                } else {
                    //需要具体区分是发票号没匹上还是金额不在尾差范围内
                    boolean vatNumSame = sapUnPaidList.stream().anyMatch(obj -> emailMap.containsKey(obj.getInvoicenum()));
                    if (vatNumSame) {
                        sbd.append("客户提供回款明细“金税发票金额”与我司“SAP发票未清金额”不一致且超尾差范围!");
                    } else {
                        sbd.append("客户提供回款明细“金税发票号”无法匹配到我司“SAP金税票号”!");
                    }
                }
            } else {
                sbd.append("未查询到与当前RV单金额一致的客户回款明细!");
            }
        } else {
            sbd.append("未查询到客户回款明细数据!");
        }
        return autoMtched;
    }

    /**
     * @MethodName: autoClearAccountByPaymentCollection
     * @Description: 自动匹配rv单和回款明细获取流程数据
     * @Author: yangmingrui
     * @Date: 2026/3/6 16:28
     * @param: sbd
     * @param: rvItem
     * @param: cfgTailAmount
     * @param: formList
     * @return: boolean
     */
    private boolean autoClearAccountByPaymentCollection(StringBuilder sbd, StacFormRvDetail rvItem,
                                                BigDecimal cfgTailAmount, List<AutoStacFormVO> formList) {
        boolean autoMtched = false;
        //销售组织
        String vkorg = rvItem.getVkorg();
        //客户
        String kunnr = rvItem.getKunnr();
        //事业部
        String bu = rvItem.getBu();
        //信贷范围
        String kkber = rvItem.getKkber();
        //查询回款明细信息
        List<PaymentCollectionFormVO> pcList = StacUtil.getPaymentDataByRv(rvItem);
        if (CollUtil.isNotEmpty(pcList)) {
            //银行流水金额
            BigDecimal amount = NumberUtil.nullToZero(rvItem.getWrbtrrv());
            //找到和rv单银行流水金额和回款明细金额在尾差范围的回款明细数据
            List<PaymentCollectionFormVO> mtchedPcList = pcList.stream().filter(
                    obj -> amount.subtract(obj.getTotalAmount()).abs().compareTo(cfgTailAmount) < 1).toList();
            if(CollUtil.isNotEmpty(mtchedPcList)){
                //取差额绝对值最小的一条
                PaymentCollectionFormVO pcFormVo = mtchedPcList.stream()
                        .min(Comparator.comparing(obj -> amount.subtract(obj.getTotalAmount()).abs()))
                        .orElse(null);
                if (ObjectUtil.isNotEmpty(pcFormVo)) {
                    BigDecimal totalAmt = pcFormVo.getTotalAmount();
                    BigDecimal diffAmt = totalAmt.subtract(amount).abs();
                    //进一步判断sap未清项未清总金额和rv单银行流水金额在尾差配置表范围内
                    if (diffAmt.compareTo(cfgTailAmount) < 1) {
                        //满足条件可以自动清账，处理sap未清明细
                        AutoStacFormVO form = new AutoStacFormVO();
                        List<StacFormRvDetail> rvDetailList = new ArrayList<>();
                        //设置匹配数据类型，按回款明细流程数据匹配
                        rvItem.setMtchDataType(StacConstant.MTCH_DATA_TYPE_PC);
                        rvDetailList.add(rvItem);
                        form.setRvDetailList(rvDetailList);
                        //回款发票信息更新已使用标记，设置尾差标记，是否有尾差,要排除差异金额为0的情况
                        if (diffAmt.compareTo(BigDecimal.ZERO) != 0 && diffAmt.compareTo(cfgTailAmount) < 1) {
                            pcFormVo.getInvoiceList().forEach(item -> {
                                item.setHasLimitAmount(1);
                                item.setStacBusinessId(rvItem.getBusinessId());
                            });
                            //处理修正金额
                            calculateAutoShareAmountPc(amount, totalAmt, pcFormVo.getInvoiceList());
                        }else{
                            pcFormVo.getInvoiceList().forEach(item -> {
                                item.setHasLimitAmount(1);
                                item.setStacBusinessId(rvItem.getBusinessId());
                            });
                        }
                        form.setInvoiceList(pcFormVo.getInvoiceList());
                        //回款账扣信息
                        pcFormVo.getZkList().forEach(item -> {
                            item.setStacBusinessId(rvItem.getBusinessId());
                        });
                        form.setZkList(pcFormVo.getZkList());
                        formList.add(form);
                        autoMtched = true;
                    } else {
                        sbd.append("“RV单金额”与“SAP发票未清金额”合计不一致且超尾差范围!");
                    }
                }
            }else{
                sbd.append("未查询到与当前RV单金额差额在尾差范围内的的回款明细获取流程数据!");
            }
        } else {
            sbd.append("未查询到回款明细获取流程数据!");
        }
        return autoMtched;
    }

    /**
     * @param rvTotalAmount  RV单总金额
     * @param payTotalAmount 支付总金额
     * @param payDetailList  支付明细列表
     * @MethodName: calculateAutoShareAmount
     * @Description: 自动清账处理修正金额
     * @Author: yangmingrui
     * @Date: 2025/4/1 13:21
     */
    public void calculateAutoShareAmount(BigDecimal rvTotalAmount, BigDecimal payTotalAmount, List<StacFormPayDetail> payDetailList) {
        // 计算RV单与应收明细的差额
        BigDecimal limitAmount = rvTotalAmount.subtract(payTotalAmount);
        BigDecimal limitAmountAbs = limitAmount.abs();

        if (limitAmount.signum() < 0) {
            // RV单金额小于未清金额
            boolean hasVatDocuments = payDetailList.stream().anyMatch(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()));
            if (hasVatDocuments) {
                // 判断是否所有增值税发票日期为空
                boolean allZivdateEmpty = payDetailList.stream().allMatch(item -> ObjectUtil.isEmpty(item.getZivdate()));

                List<StacFormPayDetail> eligibleVatItems = payDetailList.stream()
                        .filter(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp())
                                && limitAmountAbs.compareTo(item.getWrbtrVat()) < 0)
                        .toList();

                if (!eligibleVatItems.isEmpty()) {
                    StacFormPayDetail payDetail;
                    if (allZivdateEmpty) {
                        // 不包含尾差，且不包含修正金额，剩余金额小于任一行金税票号的金额，填写到金税票号的行项目中
                        payDetail = eligibleVatItems.getFirst(); // 任意取一个符合条件的（因为所有日期为空）
                    } else {
                        // 金税票号行项目增值税发票日期最大的一行设置修正金额
                        payDetail = eligibleVatItems.stream()
                                .max(Comparator.comparing(StacFormPayDetail::getZivdate))
                                .orElse(null);
                    }

                    if (payDetail != null) {
                        payDetail.setShareAmount(payDetail.getWrbtrVat().subtract(limitAmountAbs));
                    }
                }
            }
        } else if (limitAmount.signum() > 0) {
            // RV单金额大于未清金额
            payDetailList.stream()
                    .filter(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()))
                    .findFirst()
                    .ifPresent(payDetail -> payDetail.setShareAmount(payDetail.getWrbtrVat().add(limitAmount)));
        }
    }

    /**
     * @param rvTotalAmount  RV单总金额
     * @param payTotalAmount 支付总金额
     * @param invoiceList  支付明细列表
     * @MethodName: calculateAutoShareAmountPc
     * @Description: 自动清账处理修正金额
     * @Author: yangmingrui
     * @Date: 2026-3-9 17:56:14
     */
    public void calculateAutoShareAmountPc(BigDecimal rvTotalAmount, BigDecimal payTotalAmount, List<AcrcFormPaymentCollectionInvoice> invoiceList) {
        // 计算RV单与应收明细的差额
        BigDecimal limitAmount = rvTotalAmount.subtract(payTotalAmount);
        BigDecimal limitAmountAbs = limitAmount.abs();

        if (limitAmount.signum() < 0) {
            // 判断是否所有增值税发票日期为空
            boolean allZivdateEmpty = invoiceList.stream().allMatch(item -> ObjectUtil.isEmpty(item.getVatDate()));
            List<AcrcFormPaymentCollectionInvoice> eligibleVatItems = invoiceList.stream()
                    .filter(item -> limitAmountAbs.compareTo(getInvoiceAmount(item)) < 0)
                    .toList();

            if (!eligibleVatItems.isEmpty()) {
                AcrcFormPaymentCollectionInvoice invoiceItem;
                if (allZivdateEmpty) {
                    // 不包含尾差，且不包含修正金额，剩余金额小于任一行金税票号的金额，填写到金税票号的行项目中
                    invoiceItem = eligibleVatItems.getFirst(); // 任意取一个符合条件的（因为所有日期为空）
                } else {
                    // 金税票号行项目增值税发票日期最大的一行设置修正金额
                    invoiceItem = eligibleVatItems.stream()
                            .max(Comparator.comparing(AcrcFormPaymentCollectionInvoice::getVatDate))
                            .orElse(null);
                }

                if (invoiceItem != null) {
                    invoiceItem.setShareAmount(getInvoiceAmount(invoiceItem).subtract(limitAmountAbs));
                }
            }
        } else if (limitAmount.signum() > 0) {
            // RV单金额大于未清金额
            invoiceList.stream().findFirst()
                    .ifPresent(item -> item.setShareAmount(getInvoiceAmount(item).add(limitAmount)));
        }
    }

    BigDecimal getInvoiceAmount(AcrcFormPaymentCollectionInvoice invoiceItem){
        return 0 == NumberUtil.nullToZero(invoiceItem.getClearAmount()).compareTo(BigDecimal.ZERO) ?
                NumberUtil.nullToZero(invoiceItem.getVatAmount()) :
                NumberUtil.nullToZero(invoiceItem.getClearAmount());
    }

    private boolean autoClearAccountForCam08(StringBuilder sbd, StacFormRvDetail rvItem, List<StacFormPayDetail> sapUnPaidList,
                                                 BigDecimal cfgTailAmount, List<AutoStacFormVO> formList) {
        boolean autoMtched = false;
        //销售组织
        String vkorg = rvItem.getVkorg();
        //客户
        String kunnr = rvItem.getKunnr();
        //查询回款发票信息
        List<StacFormHkInvoice> hkList = fpService.queryHkInvoiceForStac(vkorg, kunnr);
        if (CollUtil.isNotEmpty(hkList)) {
            /*
             * 2.1录款后自动触发任务
             * 2.2在金税发票报表中查询“销售组织+客户号+信贷范围”与RV单的“销售组织+客户号+信贷范围”一致的金税发票号
             * 2.2.1若查询到数据，将金税发票号按照金税发票日期先后顺序排序（示例如下），按照银行流水金额为限挑选日期在最前的金税发票号，
             * 将RV单与金税发票号建立匹配关系;
             * 2.2.1.1若匹配的金税发票合计金额大于RV单金额，需判断差额是否在尾差范围内
             * ①若在尾差范围内，则标记尾差，修正日期最晚的金税发票金额，推送sap自动记账清账
             * ②若超过尾差范围，则根据差额自动修正日期最晚的金税发票金额，推送sap自动记账清账
             * 2.2.1.2若匹配的金税发票合计金额小于RV单金额，需判断差额是否在尾差范围内
             * ①若在尾差范围内，则标记尾差，推送sap自动记账清账
             * ②若超过尾差范围，RV单部分清账，存储部分清账标识，推送sap自动清账
             * 2.2.2若未查询到数据，则流转至共享中心，人工处理
             */
            //银行流水金额
            BigDecimal amount = NumberUtil.nullToZero(rvItem.getWrbtrrv());
            //找到和rv单银行流水金额一致的回款发票信息
            List<StacFormHkInvoice> hkMtchedList = hkList.stream().filter(
                    obj -> NumberUtil.nullToZero(obj.getFkzje()).compareTo(amount) == 0).toList();
            if (CollUtil.isNotEmpty(hkMtchedList)) {
                Map<String, BigDecimal> hkMap = hkMtchedList.stream().collect(Collectors.toMap(
                        StacFormHkInvoice::getFph, detail -> NumberUtil.nullToZero(detail.getFpje()), (existing, replacement) -> existing));
                String strLoanRc = acrcMdmService.getSystemParam(AcrcConstant.PRICE_LOAN_TOLERANCE);
                BigDecimal loanRc = StringUtils.isNotEmpty(strLoanRc) ?
                        BatchFormUtils.strToBigDecimal(strLoanRc) : BigDecimal.ZERO;
                BigDecimal newRcL = loanRc.negate();
                BigDecimal newRcH = loanRc;
                //获取AP发票未清金额和回款发票金额在±1内的sap未清项
                List<StacFormPayDetail> mtchedSapList = sapUnPaidList.stream().filter(
                        obj -> hkMap.containsKey(obj.getInvoicenum())
                                && BatchFormUtils.between(
                                NumberUtil.nullToZero(obj.getWrbtrVat()).subtract(hkMap.get(obj.getInvoicenum())),
                                newRcL, newRcH)).toList();
                if (CollUtil.isNotEmpty(mtchedSapList)) {
                    BigDecimal totalWrbtrVat = mtchedSapList.stream().map(
                            dto -> NumberUtil.nullToZero(dto.getWrbtrVat())).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal diffAmt = totalWrbtrVat.subtract(amount).abs();
                    //进一步判断sap未清项未清总金额和rv单银行流水金额在尾差配置表范围内
                    if (diffAmt.compareTo(cfgTailAmount) < 1) {
                        //满足条件可以自动清账，处理sap未清明细
                        AutoStacFormVO form = new AutoStacFormVO();
                        List<StacFormRvDetail> rvDetailList = new ArrayList<>();
                        rvDetailList.add(rvItem);
                        form.setRvDetailList(rvDetailList);
                        //回款发票信息更新已使用标记
                        if (diffAmt.compareTo(BigDecimal.ZERO) != 0 && diffAmt.compareTo(cfgTailAmount) < 1) {
                            mtchedSapList.forEach(item -> {
                                if (StacConstant.DOC_TYPE_1.equals(item.getDoctyp())) {
                                    item.setHasLimitAmount(1);
                                }
                            });
                            //处理修正金额
                            calculateAutoShareAmount(amount, totalWrbtrVat, mtchedSapList);
                        }
                        form.setPayDetailList(mtchedSapList);
                        List<StacFormHkInvoice> matchedHkDetails = hkList.stream()
                                .filter(emailDetail -> mtchedSapList.stream()
                                        .anyMatch(sapDetail -> sapDetail.getInvoicenum().equals(emailDetail.getFph())))
                                .toList();
                        matchedHkDetails.forEach(detail -> detail.setSapWrbtrvat(new BigDecimal("-1")));
                        form.setHkList(matchedHkDetails);
                        formList.add(form);
                        autoMtched = true;
                    } else {
                        sbd.append("“RV单金额”与“SAP发票未清金额”合计不一致且超尾差范围!");
                    }
                } else {
                    //需要具体区分是发票号没匹上还是金额不在尾差范围内
                    boolean vatNumSame = sapUnPaidList.stream().anyMatch(obj -> hkMap.containsKey(obj.getInvoicenum()));
                    if (vatNumSame) {
                        sbd.append("客户提供回款明细“金税发票金额”与我司“SAP发票未清金额”不一致且超尾差范围!");
                    } else {
                        sbd.append("客户提供回款明细“金税发票号”无法匹配到我司“SAP金税票号”!");
                    }
                }
            } else {
                sbd.append("未查询到与当前RV单金额一致的客户回款明细!");
            }
        } else {
            sbd.append("未查询到客户回款明细数据！");
        }
        return autoMtched;
    }

    /**
     * @MethodName: getSapUnPaid
     * @Description: 获取SAP未清项
     * @Author: yangmingrui
     * @Date: 2024/11/18 13:32
     * @param: vkorg 销售组织
     * @param: kunnr 客户
     * @param: kkber 信贷范围
     * @return: java.util.List<cn.wilmar.acrc.domain.rfc.UnpaidResult>
     */
    private List<UnpaidResult> getSapUnPaid(String vkorg, String kunnr, String kkber) {
        List<UnpaidResult> unpaidResults = new ArrayList<>();
        UnpaidParam param = new UnpaidParam();
        param.setImVkorg(vkorg);
        param.setImKunnr(kunnr);
        param.setImKkber(kkber);
        //获取SAP未清项
        ReturnMsg msg = callSapUnpaid(MuleServiceNameAcrcEnum.SYN_FICO_VOUCHER.getServiceName(), param);
        if (ObjectUtil.isNotEmpty(msg)) {
            CollUtil.addAll(unpaidResults, msg.getUnpaidResults());
        }
        return unpaidResults;
    }

    public void setApplicantInfo(StacFormProc proc, String username) {
        SysUser sysUser;
        //通过用户名称获取当前人
        if (StringUtils.isEmpty(username)) {
            sysUser = acrcMdmService.queryCurrentUser();
        } else {
            sysUser = acrcMdmService.querySysUser(username);
        }
        //如果当前人的HrUserId不为空，获取HR表中员工信息
        if (ObjectUtil.isNotEmpty(sysUser)) {
            //按员工号获取员工主数据
            String applicant = sysUser.getUserName();
            //创建时间为空时，维护申请人信息及创建时间
            proc.setApplicant(applicant);
            proc.setApplicantTxt(sysUser.getUserFullName());
            proc.setCreateBy(applicant);
            proc.setApplicantBukrs(sysUser.getBukrs());
            proc.setApplicantBukrsTxt(sysUser.getBukrs());
            proc.setApplicantDepartment(sysUser.getDeptId());
            proc.setApplicantDepartmentTxt(sysUser.getDeptId());
            proc.setApplicantLevel(sysUser.getEmpLevel());
            proc.setApplicantTelNum(sysUser.getPhonenumber());
            //维护修改人及修改时间
            proc.setUpdateBy(applicant);
        } else {
            proc.setApplicant(username);
            proc.setApplicantTxt(username);
            proc.setCreateBy(username);
            proc.setUpdateBy(username);
        }
        Date nowDate = DateUtils.getNowDate();
        proc.setCreateTime(nowDate);
        proc.setUpdateTime(nowDate);
        proc.setProcType(StacConstant.PROC_TYPE);
        proc.setProcTypeTxt(StacConstant.PROC_TYPE_TXT);

        MasterData backendAccount = BatchFormUtils.getBackendAccount();
        String userId = backendAccount.getValue();
        String userName = backendAccount.getLabel();
        if (StringUtils.isNotEmpty(userId) && userId.equals(proc.getApplicant())) {
            proc.setApplicantTxt(userName);
        }
    }

    private void queryBusinessType(List<StacFormRvDetail> rvDetails, StacFormProc formProc) {
//        if(StringUtils.isNotEmpty(formProc.getBusinessType())){
//            //如果当前单据已设置业务类型，则直接返回
//            return;
//        }
        if (CollUtil.isEmpty(rvDetails)) {
            formProc.setBusinessType(StacConstant.BUSINESS_TYPE_QZ0103);
            formProc.setBusinessTypeTxt(StacConstant.BUSINESS_TYPE_QZ0103_TXT);
        }

//        //清账方式07和08的设置业务类型:客户无明细
//        if(rvDetails.stream().anyMatch(item ->
//                StringUtils.equals(item.getCam(), AcrcRuleConstant.ACRC_CAM_TIME_SEQ_INVOICE_DATE_AUTO_TEPM)
//                        || StringUtils.equals(item.getCam(), AcrcRuleConstant.ACRC_CAM_TIME_SEQ_INVOICE_DATE_AUTO))){
//            formProc.setBusinessType(StacConstant.BUSINESS_TYPE_QZ0103);
//            formProc.setBusinessTypeTxt(StacConstant.BUSINESS_TYPE_QZ0103_TXT);
//            return;
//        }

        //获取需要触发流程的自动清账方式
        Set<String> triggerProcAutoCamSet = StacUtil.getTriggerProcAutoCam();
        if (CollUtil.isNotEmpty(triggerProcAutoCamSet) && rvDetails.stream().anyMatch(
                item -> triggerProcAutoCamSet.contains(item.getCam()))) {
            //清账方式是自动清账并且需要触发流程的，业务类型是明细至共享
            formProc.setBusinessType(StacConstant.BUSINESS_TYPE_QZ0101);
            formProc.setBusinessTypeTxt(StacConstant.BUSINESS_TYPE_QZ0101_TXT);
            return;
        }

        //获取回款明细信息来源至共享的值
        Map<String, String> inforSourceFsscMap = acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES_FSSC);
        if (rvDetails.stream().anyMatch(item -> inforSourceFsscMap.containsKey(item.getInforSources()))) {
            formProc.setBusinessType(StacConstant.BUSINESS_TYPE_QZ0101);
            formProc.setBusinessTypeTxt(StacConstant.BUSINESS_TYPE_QZ0101_TXT);
            return;
        }
        //获取回款明细信息来源至企业的值
        Map<String, String> inforSourceBusMap = acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES_BUS);
        if (rvDetails.stream().anyMatch(item -> inforSourceBusMap.containsKey(item.getInforSources()))) {
            formProc.setBusinessType(StacConstant.BUSINESS_TYPE_QZ0102);
            formProc.setBusinessTypeTxt(StacConstant.BUSINESS_TYPE_QZ0102_TXT);
            return;
        }
        formProc.setBusinessType(StacConstant.BUSINESS_TYPE_QZ0103);
        formProc.setBusinessTypeTxt(StacConstant.BUSINESS_TYPE_QZ0103_TXT);
    }

    private String getBusinessTypeByRv(List<StacFormRvDetail> rvDetails) {

        if (CollUtil.isEmpty(rvDetails)) {
            return StacConstant.BUSINESS_TYPE_QZ0103;
        }

//        //清账方式07和08的设置业务类型:客户无明细
//        if(rvDetails.stream().anyMatch(item ->
//                StringUtils.equals(item.getCam(), AcrcRuleConstant.ACRC_CAM_TIME_SEQ_INVOICE_DATE_AUTO_TEPM)
//                        || StringUtils.equals(item.getCam(), AcrcRuleConstant.ACRC_CAM_TIME_SEQ_INVOICE_DATE_AUTO))){
//            formProc.setBusinessType(StacConstant.BUSINESS_TYPE_QZ0103);
//            formProc.setBusinessTypeTxt(StacConstant.BUSINESS_TYPE_QZ0103_TXT);
//            return;
//        }

        //获取需要触发流程的自动清账方式
        Set<String> triggerProcAutoCamSet = StacUtil.getTriggerProcAutoCam();
        if (CollUtil.isNotEmpty(triggerProcAutoCamSet) && rvDetails.stream().anyMatch(
                item -> triggerProcAutoCamSet.contains(item.getCam()))) {
            //清账方式是自动清账并且需要触发流程的，业务类型是明细至共享
            return StacConstant.BUSINESS_TYPE_QZ0101;
        }

        //获取回款明细信息来源至共享的值
        Map<String, String> inforSourceFsscMap = acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES_FSSC);
        if (rvDetails.stream().anyMatch(item -> inforSourceFsscMap.containsKey(item.getInforSources()))) {
            return StacConstant.BUSINESS_TYPE_QZ0101;
        }
        //获取回款明细信息来源至企业的值
        Map<String, String> inforSourceBusMap = acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES_BUS);
        if (rvDetails.stream().anyMatch(item -> inforSourceBusMap.containsKey(item.getInforSources()))) {
            return StacConstant.BUSINESS_TYPE_QZ0102;
        }
        return StacConstant.BUSINESS_TYPE_QZ0103;
    }

    /**
     * 封装返回的responseResult
     *
     * @param: code
     * @param: desc
     * @return:
     */
    private ResponseResult genResponseResult(String code, String desc) {
        ResponseResult result = new ResponseResult();
        result.setResponseCode(code);
        result.setResponseDesc(desc);
        return result;
    }

    /**
     * @MethodName: saveLogs
     * @Description: 记账、清账操作，记录系统日志
     * @Author: yangmingrui
     * @Date: 2024/10/31 14:22
     * @param: json
     * @param: businessId
     * @param: operateType
     * @param: msgType
     */
    private void saveLogs(String json, String businessId, String operateType, String msgType) {
        //默认删除10天前的日志
        logService.remove(new LambdaUpdateWrapper<AcrcFormOperationLog>()
                .eq(AcrcFormOperationLog::getProcType, StacConstant.PROC_TYPE)
                .le(AcrcFormOperationLog::getCreateTime, DateUtil.offsetDay(DateUtil.date(), -10)));
        //保存记账、清账保存日志
        AcrcFormOperationLog log = new AcrcFormOperationLog();
        log.setProcType(StacConstant.PROC_TYPE);
        log.setProcTypeTxt(StacConstant.PROC_TYPE_TXT);
        log.setBusinessId(businessId);
        log.setMessage(StringUtils.substring(json, 0, 1490));
        log.setOperateType(operateType);
        log.setMsgType(msgType);
        logService.save(log);
    }

    /**
     * 生成RV单关联应收明细清账的业务单号
     * 如果公司代码为4位，则取后2位
     *
     * @param: rvDetail
     * @param: searchHisFlag //是否需要查数据库中历史数据，false不查询，true查询
     * @return: RV单关联应收明细单号，格式如：DB24050000001001
     */
    private String genStacRefBusId(StacFormRvDetail rvDetail, boolean searchHisFlag, int index) {
        String businessId = rvDetail.getBusinessId();
        String subProcBusid = rvDetail.getSubProcBusid();
        if (StringUtils.isNotEmpty(subProcBusid)) {
            return subProcBusid;
        }
        List<StacFormRvDetail> rvDetailList = rvDetailService.queryStacRvDataById(businessId);
        if (searchHisFlag) {
            if (CollUtil.isEmpty(rvDetailList) || rvDetailList.stream().allMatch(item -> StringUtils.isEmpty(item.getSubProcBusid()))) {
                //所有RV单都没有关联单号时，序号默认1
                index = 1;
            } else {
                //排除空的关联单号，统计非空单号有几个，编号再加1
                List<String> list = rvDetailList.stream().map(StacFormRvDetail::getSubProcBusid)
                        .filter(StringUtils::isNotEmpty)
                        .distinct().toList();
                //统计关联单号个数，加1，生成新的关联单号编号
                index = CollUtil.size(list) + 1;
            }
        }
        String busIdIndex;
        //公司代码，如4位取后两位
        String bukrs = rvDetail.getBukrs();
        //年月取4位，如：2405
        String yearMonth = StringUtils.substring(businessId, 4, 8);
        busIdIndex = StringUtils.substring(businessId, 12, 19);
        if (bukrs.length() == 4) {
            bukrs = StringUtils.substring(bukrs, 2, 4);
            yearMonth = StringUtils.substring(businessId, 6, 10);
            busIdIndex = StringUtils.substring(businessId, 14, 21);
        }
        return String.format("%s%s%s%s", bukrs, yearMonth, busIdIndex, AcrcRuleUtil.addPreZero(index + "", 3));
    }

    /**
     * @MethodName: genMtchHead
     * @Description: 生成匹配关系表头
     * @Author: yangmingrui
     * @Date: 2024/11/29 15:44
     * @param: subBusId
     * @param: stacForm
     * @param: head
     * @return: cn.wilmar.acrc.domain.StacFormProc
     */
    private StacFormProc genMtchHead(String subBusId, AutoStacFormVO stacForm) {
        StacFormProc formProc = new StacFormProc();
        List<StacFormRvDetail> rvList = stacForm.getRvDetailList();
        List<StacFormPayDetail> payDetailList = stacForm.getPayDetailList();
        StacFormRvDetail first = rvList.getFirst();
        String bukrs = first.getBukrs();
        String vkorg = first.getVkorg();
        String kunnr = first.getKunnr();
        String bu = first.getBu();
        String kkber = first.getKkber();
        formProc.setBukrs(bukrs);
        formProc.setKkber(kkber);
        formProc.setBankrefid(first.getBankrefid());
        CustomerDTO dto = acrcMdmService.queryCustomerInfo(first.getBukrs(),
                first.getVkorg(), first.getKunnr(), first.getKkber());
        if (ObjectUtil.isNotEmpty(dto)) {
            formProc.setKonzs(dto.getGrpDesc());
            formProc.setKdgrp(dto.getSysCode());
            formProc.setKdgrpTxt(dto.getSysTxt());
        }
        MdmCustomerSales mdmCustomerSales = BatchFormUtils.queryMdmCustSales(
                first.getVkorg(), first.getBukrs(), first.getKunnr(), first.getBu());
        formProc.setKvgr3(ObjectUtil.isNotEmpty(mdmCustomerSales) ? mdmCustomerSales.getKvgr3() : null);
        formProc.setVkorg(vkorg);
        formProc.setKunnr(kunnr);
        //记账日期默认当天
        formProc.setBudat(ObjectUtil.isNotEmpty(stacForm.getBudat()) ? stacForm.getBudat() : DateUtil.date());

        formProc.setBu(bu);//事业部
        formProc.setBusinessId(subBusId);
        BigDecimal rvTotalAmount = rvDetailService.getRvTotalAmount(rvList);
        //应收明细单合计金额
        BigDecimal payTotalAmount = payDetailService.getPayTotalAmount(payDetailList);
        formProc.setRvTotalAmount(rvTotalAmount);
        formProc.setPayTotalAmount(payTotalAmount);
        formProc.setAutoStac(1);
        return formProc;
    }

    private StacFormProc genMtchHeadByPaymentData(String subBusId, AutoStacFormVO stacForm) {
        StacFormProc formProc = new StacFormProc();
        List<StacFormRvDetail> rvList = stacForm.getRvDetailList();
        List<AcrcFormPaymentCollectionInvoice> invoiceList = stacForm.getInvoiceList();
        List<AcrcFormPaymentCollectionZk> zkList = stacForm.getZkList();
        StacFormRvDetail first = rvList.getFirst();
        String bukrs = first.getBukrs();
        String vkorg = first.getVkorg();
        String kunnr = first.getKunnr();
        String bu = first.getBu();
        String kkber = first.getKkber();
        formProc.setBukrs(bukrs);
        formProc.setKkber(kkber);
        formProc.setBankrefid(first.getBankrefid());
        CustomerDTO dto = acrcMdmService.queryCustomerInfo(first.getBukrs(),
                first.getVkorg(), first.getKunnr(), first.getKkber());
        if (ObjectUtil.isNotEmpty(dto)) {
            formProc.setKonzs(dto.getGrpDesc());
            formProc.setKdgrp(dto.getSysCode());
            formProc.setKdgrpTxt(dto.getSysTxt());
        }
        MdmCustomerSales mdmCustomerSales = BatchFormUtils.queryMdmCustSales(
                first.getVkorg(), first.getBukrs(), first.getKunnr(), first.getBu());
        formProc.setKvgr3(ObjectUtil.isNotEmpty(mdmCustomerSales) ? mdmCustomerSales.getKvgr3() : null);
        formProc.setVkorg(vkorg);
        formProc.setKunnr(kunnr);
        //记账日期默认当天
        formProc.setBudat(ObjectUtil.isNotEmpty(stacForm.getBudat()) ? stacForm.getBudat() : DateUtil.date());

        formProc.setBu(bu);//事业部
        formProc.setBusinessId(subBusId);
        BigDecimal rvTotalAmount = rvDetailService.getRvTotalAmount(rvList);
        //应收明细单合计金额
        BigDecimal payTotalAmount = invoiceList.stream().map(
                obj -> 0 == NumberUtil.nullToZero(obj.getClearAmount()).compareTo(BigDecimal.ZERO) ?
                        NumberUtil.nullToZero(obj.getVatAmount()) :
                        NumberUtil.nullToZero(obj.getClearAmount())
        ).reduce(BigDecimal.ZERO, BigDecimal::add);
        formProc.setRvTotalAmount(rvTotalAmount);
        formProc.setPayTotalAmount(payTotalAmount);
        formProc.setAutoStac(1);
        return formProc;
    }

    /**
     * @MethodName: invokeSettlementVatInterface
     * @Description: 调用接口反查回款发票金税信息
     * @Author: yangmingrui
     * @Date: 2024/12/2 11:07
     * @param: list
     * @return: java.util.List<cn.wilmar.acrc.domain.StacSettlementVatResponseDetail>
     */
    private List<StacSettlementVatResponseDetail> invokeSettlementVatInterface(List<StacFormHkInvoice> list) {
        List<StacSettlementVatResponseDetail> detailList = new ArrayList<>();
        //转换SAP接口参数
        StacSettlementVatBody body = StacUtil.convertToSettlementVatBody(list);
        if (ObjectUtil.isNotEmpty(body)) {
            //设置请求header
            Map<String, String> headers = new HashMap<>();
            String uri = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.MULE_URL_SETTLEMENT_VAT);
            headers.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
            headers.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
            String transId = IdUtil.fastUUID();
            headers.put(MuleHeaderContants.TRANS_ID, transId);
            headers.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.SETTLEMENT_VAT.getServiceName());
            //调用接口
            String jsonStr = JSONUtil.toJsonStr(body);

            String rs = muleService.doPost(uri, jsonStr, headers,
                    MuleServiceNameAcrcEnum.SETTLEMENT_VAT.getServiceDescription(), InterfaceType.OTHER);
//            log.info("invokeSettlementVatInterface uri={}  jsonStr={}  headers={} rs={}", uri, jsonStr, JSONUtil.toJsonStr(headers), rs);
            if (StringUtils.isNotEmpty(rs)) {
                JSONObject jsonObject = JSONUtil.parseObj(rs, JSONConfig.create().setIgnoreCase(true));
                StacSettlementVatResponse response = jsonObject.toBean(StacSettlementVatResponse.class);
                if (ObjectUtil.isNotEmpty(response)) {
                    detailList = response.getList();
                }
            }
        }
        return detailList;
    }

    /**
     * @MethodName: convertToStacFileInfo
     * @Description: 转换附件信息
     * @Author: yangmingrui
     * @Date: 2024/12/25 14:22
     * @param: businessId 单据号
     * @param: emailList 回款明细邮件结构化数据
     * @return: com.ruoyi.common.core.domain.ValidateList<cn.wilmar.file.api.domain.FileFormInfo>
     */
    ValidateList<FileFormInfo> convertToStacFileInfo(String businessId, List<StacEmailPayDetail> emailList) {
        // 使用toMap收集器确保每个webLink是唯一的，如果遇到重复则保留第一个
        Map<String, StacEmailPayDetail> emailMap = emailList.stream()
                .collect(Collectors.toMap(
                        StacEmailPayDetail::getMailWebLink,
                        detail -> detail,
                        (existing, replacement) -> existing
                ));

        // 获取file_key清单
        Map<String, String> fileUrlMap = new HashMap<>();
        List<String> fileKeyList = emailMap.values()
                .stream()
                .map(StacEmailPayDetail::getFileKey)
                .toList();
        R<Map<String, String>> fileUrlR = remoteFileService.getFileUrlByFileKeys(fileKeyList);
        if (fileUrlR.getCode() == Constants.SUCCESS) {
            fileUrlMap.putAll(fileUrlR.getData());
        }
        //生成附件信息
        List<FileFormInfo> fileInfoList = emailMap.values()
                .stream()
                .map(emailDetail -> {
                    FileFormInfo fileFormInfo = new FileFormInfo();
                    String fileUrl = fileUrlMap.get(emailDetail.getFileKey());
                    fileFormInfo.setBusinessId(businessId);
                    fileFormInfo.setFileUrl(StringUtils.isNotEmpty(fileUrl) ? fileUrl : emailDetail.getMailWebLink());
                    fileFormInfo.setFileName(emailDetail.getMailSubject());
                    fileFormInfo.setFileKey(emailDetail.getFileKey());
                    fileFormInfo.setFileBussType("commonAttachFoc");
                    fileFormInfo.setFileUploadFlag("0");
                    fileFormInfo.setDelFlag(0);
                    fileFormInfo.setFileGroup("0");
                    fileFormInfo.setFileType(emailDetail.getFileType());
                    fileFormInfo.setFileSize(emailDetail.getFileSize());
                    // 如果这些字段不是必需的，可以考虑省略设置null的操作
                    // fileFormInfo.setFileSource(null);
                    // fileFormInfo.setIpAddress(null);
                    return fileFormInfo;
                }).toList();

        return new ValidateList<>(fileInfoList);
    }

    /**
     * @MethodName: calculateShareAmount
     * @Description: 计应收付款明细修正金额
     * @Author: yangmingrui
     * @Date: 2025/2/10 15:03
     * @param: rvTotalAmount
     * @param: payTotalAmount
     * @param: payDetailList
     */
    public void calculateShareAmount(BigDecimal rvTotalAmount, BigDecimal payTotalAmount, List<StacFormPayDetail> payDetailList) {
        //是否维护过修正金额
        boolean hasShareAmount = payDetailList.stream().anyMatch(item -> ObjectUtil.isNotEmpty(item.getShareAmount()) && BigDecimal.ZERO.compareTo(item.getShareAmount()) != 0);
        boolean hasTailAmount = payDetailList.stream().anyMatch(item -> ObjectUtil.isNotEmpty(item.getHasLimitAmount()) && StacConstant.HAS_LIMIT_AMOUNT_1 == item.getHasLimitAmount());
        //计算RV单与应收明细的差额
        BigDecimal limitAmount = rvTotalAmount.subtract(payTotalAmount);
        BigDecimal limitAmountAbs = limitAmount.abs();
        //不包含尾差，且不包含修正金额
        if (!hasTailAmount && !hasShareAmount && limitAmount.signum() < 0) {
            //获取多勾选的金税票号行项目
            if (payDetailList.stream().anyMatch(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()))) {
                //包含金税票号
                if (payDetailList.stream().anyMatch(item -> NumberUtil.nullToZero(item.getUsedAmount()).compareTo(limitAmountAbs) <= 0)) {
                    List<String> vatNums = payDetailList.stream()
                            .filter(item -> NumberUtil.nullToZero(item.getUsedAmount()).compareTo(limitAmountAbs) <= 0)
                            .map(StacFormPayDetail::getInvoicenum)
                            .toList();
                    //包含多勾选的应收明细，且有修正金额，则返回报错
                    //金税票号xxxx不参与本次清账，请取消勾选或调整修正金额
                    String errorMsg = MessageUtil.getMessageParam(StacConstant.SURPLUS_VAT_NUM, vatNums.toString());
                    throw new ServiceException(errorMsg);
                } else {
                    //增值税发票日期都为空时，修正金额
                    if (payDetailList.stream().allMatch(item -> ObjectUtil.isEmpty(item.getZivdate()))) {
                        //不包含尾差，且不包含修正金额，剩余金额小于任一行金税票号的金额，填写到金税票号的行项目中
                        Optional<StacFormPayDetail> payVatItem = payDetailList.stream().filter(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()) && limitAmountAbs.compareTo(NumberUtil.nullToZero(item.getUsedAmount())) < 0).findFirst();
                        if (payVatItem.isPresent()) {
                            StacFormPayDetail payDetail = payVatItem.get();
                            payDetail.setShareAmount(payDetail.getWrbtrVat().subtract(limitAmountAbs));
                        }
                    } else {
                        //金税票号行项目增值税发票日期最大的一行设置修正金额
                        List<StacFormPayDetail> payVatItem = payDetailList.stream().filter(item -> StacConstant.DOC_TYPE_1.equals(item.getDoctyp()) && ObjectUtil.isNotEmpty(item.getZivdate()) && limitAmountAbs.compareTo(NumberUtil.nullToZero(item.getUsedAmount())) < 0).toList();
                        if (CollUtil.isNotEmpty(payVatItem)) {
                            Optional<StacFormPayDetail> maxDateItem = payVatItem.stream().max(Comparator.comparing(StacFormPayDetail::getZivdate));
                            if (maxDateItem.isPresent()) {
                                StacFormPayDetail payDetail = maxDateItem.get();
                                payDetail.setShareAmount(payDetail.getWrbtrVat().subtract(limitAmountAbs));
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * @MethodName: isNeedStac
     * @Description: 判断是否需要清账
     * @Author: yangmingrui
     * @Date: 2025/3/27 18:18
     * @param: businessId
     * @return: java.lang.Integer
     */
    private Integer isNeedStac(String businessId) {
        log.info("isNeedStac businessId={}", businessId);
        if (StringUtils.isEmpty(businessId)) {
            return 1;
        }
        List<StacFormRvDetail> rvList = rvDetailService.queryRvDetailFromMaster(businessId);
        if (CollUtil.isEmpty(rvList)) {
            return 1;
        }
        boolean rvClosed = rvList.stream().allMatch(item -> StringUtils.isNotEmpty(item.getRemarks()));
        log.info("isNeedStac businessId={},rvClosed={}", businessId, rvClosed);
        List<String> subProcIdList = rvList.stream().map(StacFormRvDetail::getSubProcBusid).distinct().toList();
        if (CollUtil.isEmpty(subProcIdList)) {
            log.info("isNeedStac1 businessId={},rvClosed={}", businessId, rvClosed);
            return rvClosed ? 0 : 1;
        }
        List<StacFormPayDetail> payList = payDetailService.queryPayDetailFromMaster(subProcIdList);
        boolean manualQz = CollUtil.isNotEmpty(payList) &&
                payList.stream().allMatch(item -> StringUtils.isNotEmpty(item.getBelnrQz()));
        log.info("isNeedStac1 businessId={},rvClosed={},manualQz={}", businessId, rvClosed, manualQz);
        return (rvClosed || manualQz) ? 0 : 1;
    }
}

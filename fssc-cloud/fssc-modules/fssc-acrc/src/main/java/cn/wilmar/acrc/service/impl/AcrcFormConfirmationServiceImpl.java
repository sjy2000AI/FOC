package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.AcrcFormRuleContacts;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcMuleRequestUriConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.ConfirmationConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.domain.AcrcFormConfirmationHead;
import cn.wilmar.acrc.domain.AcrcFormConfirmationItem;
import cn.wilmar.acrc.domain.AcrcFormConfirmationSource;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.dto.ConfirmationReportDTO;
import cn.wilmar.acrc.domain.vo.ConfirmationFormVO;
import cn.wilmar.acrc.domain.vo.ConfirmationQueryVO;
import cn.wilmar.acrc.domain.vo.ConfirmationReportVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.rabbitmq.AcrcMailProducer;
import cn.wilmar.acrc.rabbitmq.ConfirmationProducer;
import cn.wilmar.acrc.service.IAcrcFormConfirmationHeadService;
import cn.wilmar.acrc.service.IAcrcFormConfirmationItemService;
import cn.wilmar.acrc.service.IAcrcFormConfirmationService;
import cn.wilmar.acrc.service.IAcrcFormConfirmationSourceService;
import cn.wilmar.acrc.service.IAcrcFormRuleBasisService;
import cn.wilmar.acrc.service.IAcrcFormRuleContactsService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.acrc.util.ConfirmationUtils;
import cn.wilmar.common.rabbitmq.config.RabbitmqConfirmationConfig;
import cn.wilmar.common.rabbitmq.config.RabbitmqMailConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.file.api.RemoteFileService;
import cn.wilmar.file.api.domain.FileFormInfo;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.vo.FlowNodeInfoVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.MailConstants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MultiVauleFilterUtil;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.RemoteMdmCustomerService;
import com.ruoyi.system.api.RemoteMdmDataService;
import com.ruoyi.system.api.domain.MdmCustomerBasic;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import com.ruoyi.system.api.domain.StandardMail;
import com.ruoyi.system.api.domain.StandardMailContent;
import com.ruoyi.system.api.domain.StandardMailFiles;
import com.ruoyi.system.api.domain.StandardMailHead;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: AcrcFormConfirmationServiceImpl
 * @Description: 询证函服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-08 18:02
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-08 18:02
 * @Comments: 询证函服务实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class AcrcFormConfirmationServiceImpl implements IAcrcFormConfirmationService {

    private final IAcrcFormConfirmationItemService confirmationItemService;

    private final ICommCcpHeadService commCcpHeadService;

    private final IAcrcFormRuleBasisService ruleBasisService;

    private final IAcrcFormRuleContactsService ruleContactsService;

    private final RemoteMdmCustomerService custBasicService;

    private final IAcrcMdmService acrcMdmService;

    private final RemoteMdmDataService mdmDataService;

    private final IProcessService processService;

    private final IAcrcFormConfirmationHeadService confirmationHeadService;

    private final IAcrcFormConfirmationSourceService confirmationSourceService;

    private final ConfirmationProducer confirmationProducer;

    private final RemoteFlowInstanceService flowInstanceService;

    private final RemoteFileService remoteFileService;

    private final AcrcMailProducer acrcMailProducer;


    @Autowired
    public AcrcFormConfirmationServiceImpl(IAcrcFormConfirmationItemService confirmationItemService,
                                           ICommCcpHeadService commCcpHeadService,
                                           IAcrcFormRuleBasisService ruleBasisService,
                                           IAcrcFormRuleContactsService ruleContactsService,
                                           RemoteMdmCustomerService custBasicService,
                                           IAcrcMdmService acrcMdmService,
                                           RemoteMdmDataService mdmDataService,
                                           IProcessService processService,
                                           IAcrcFormConfirmationHeadService confirmationHeadService,
                                           IAcrcFormConfirmationSourceService confirmationSourceService,
                                           ConfirmationProducer confirmationProducer,
                                           RemoteFlowInstanceService flowInstanceService,
                                           RemoteFileService remoteFileService,
                                           AcrcMailProducer acrcMailProducer, RabbitmqMailConfig rabbitmqMailConfig) {
        this.confirmationItemService = confirmationItemService;
        this.commCcpHeadService = commCcpHeadService;
        this.ruleBasisService = ruleBasisService;
        this.ruleContactsService = ruleContactsService;
        this.custBasicService = custBasicService;
        this.acrcMdmService = acrcMdmService;
        this.mdmDataService = mdmDataService;
        this.processService = processService;
        this.confirmationHeadService = confirmationHeadService;
        this.confirmationSourceService = confirmationSourceService;
        this.confirmationProducer = confirmationProducer;
        this.flowInstanceService = flowInstanceService;
        this.remoteFileService = remoteFileService;
        this.acrcMailProducer = acrcMailProducer;
    }

    @Slave
    @Override
    public List<AcrcFormConfirmationItem> querItems(ConfirmationQueryVO filter, Map<String, MultiVauleFilterVo> multiFilters) {
        // 构建过滤条件
        LambdaQueryWrapper<AcrcFormConfirmationSource> qw = MultiVauleFilterUtil.buildFilterConditions(multiFilters, AcrcFormConfirmationSource.class);
        qw.eq(StringUtils.isNotEmpty(filter.getBukrs()), AcrcFormConfirmationSource::getBukrs, filter.getBukrs())
                .eq(StringUtils.isNotEmpty(filter.getKunnr()), AcrcFormConfirmationSource::getKunnr, filter.getKunnr())
                .lt(null != filter.getDeadLine(), AcrcFormConfirmationSource::getBudat, filter.getDeadLine());
        List<AcrcFormConfirmationSource> sourceList = confirmationSourceService.list(qw);
        //转换为行项目数据
        return ConfirmationUtils.convertSourceToItem(sourceList);
    }

    @Override
    public ConfirmationFormVO complementFormHead(ConfirmationQueryVO filter) {
        ConfirmationFormVO formVo = new ConfirmationFormVO();
        if(null != filter){
            String bukrs = filter.getBukrs();
            String kunnr = filter.getKunnr();
            Date deadLine = filter.getDeadLine();
            //公共表头
            CommCcpHead commCcpHead = new CommCcpHead();
            //补全公共表头信息
            complementCommonHead(bukrs, kunnr, commCcpHead);
            formVo.setCommHead(commCcpHead);
            //业务表头
            AcrcFormConfirmationHead bizHead  = new AcrcFormConfirmationHead();
            //补全业务表头信息
            complementBizHead(bukrs, kunnr, deadLine, bizHead);
            //补全询证概览信息
            complementOverview(filter, bizHead);
            formVo.setHead(bizHead);
        }
        return formVo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommFormSaveRespDto submitForm(ConfirmationFormVO confirmationFormVO, String nodeType) {
        // 先保存表单，再提交流程
        SpringUtils.getAopProxy(this).saveForm(confirmationFormVO, nodeType);
        boolean flag;
        CommCcpHead head = confirmationFormVO.getCommHead();
        //首次提交流程
        if (OaNodeType.CREATE.getCode().equals(nodeType)) {
            //业务员
            List<String> approvers = new ArrayList<>();
            if (com.ruoyi.common.core.utils.StringUtils.isNotEmpty(head.getSaleEmployees())) {
                approvers.add(head.getSaleEmployees());
            }
            flag = processService.startProc(head, approvers);
        } else {
            flag = processService.resubmit(head.getBusinessId());
        }
        if (flag) {
            CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
            commFormSaveRespDto.setBusinessId(head.getBusinessId());
            return commFormSaveRespDto;
        }
        throw new ServiceException("客户询证流程提交失败!");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommFormSaveRespDto saveForm(ConfirmationFormVO confirmationFormVO, String nodeType) {
        CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
        //公共表头
        CommCcpHead commCcpHead = confirmationFormVO.getCommHead();
        //获取单据号
        String businessId = commCcpHead.getBusinessId();
        String bukrs = commCcpHead.getBukrs();
        String kunnr = commCcpHead.getCustomer();

        //业务表头
        AcrcFormConfirmationHead bizHead = confirmationFormVO.getHead();
        Date deadLine = bizHead.getDeadline();

        //行项目数据
        List<AcrcFormConfirmationItem> items = confirmationFormVO.getItems();
        if(CollUtil.isEmpty(items)){
            ConfirmationQueryVO filter = new ConfirmationQueryVO(bukrs, kunnr, deadLine);
            items = SpringUtils.getAopProxy(this).querItems(filter, null);
        }

        //生成单据号
        if (StringUtils.isEmpty(businessId)) {
            //完善公共表头信息
            complementCommonHead(bukrs, kunnr, commCcpHead);
            //完善业务表头信息
            complementBizHead(bukrs, kunnr, deadLine, bizHead);
            // 根据销售组织对应的公司编码，流程类型编码获取业务单号
            businessId = processService.generateBusinessId(commCcpHead);
            commCcpHead.setBusinessId(businessId);
            bizHead.setBusinessId(businessId);
            if(CollUtil.isNotEmpty(items)){
                String finalBusinessId = businessId;
                items.forEach(item -> item.setBusinessId(finalBusinessId));
            }
        }
        //返回消息设置单据号
        commFormSaveRespDto.setBusinessId(businessId);

        //保存公共表头信息
        boolean flag = commCcpHeadService.saveOrUpdate(commCcpHead);
        //保存业务表头信息
        flag = flag && confirmationHeadService.saveOrUpdate(bizHead);
        //保存通知对账表单信息
        if (CollUtil.isNotEmpty(items)) {
            flag = flag && confirmationItemService.saveOrUpdateBatch(items);
        }
        //首次提交流程才需要保存草稿
        if (OaNodeType.CREATE.getCode().equals(nodeType)) {
            flag = flag && processService.saveDraft(commCcpHead, ProcessConstants.Status.APPL.getState());
        } else {
            flag = flag && processService.saveDraft(commCcpHead, ProcessConstants.Status.IN_PROCESS.getState());
        }
        if (flag) {
            return commFormSaveRespDto;
        }
        throw new ServiceException("客户询证表单数据保存失败!");
    }

    @Override
    public void sendMqMessage(ConfirmationQueryVO filter) {
        RabbitmqMessageEntity<ConfirmationQueryVO> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceDescription("自动触发客户询证流程");
        messageEntity.setRoutingKey(RabbitmqConfirmationConfig.ROUTING_KEY_CONFIRMATION);
        messageEntity.setData(filter);
        confirmationProducer.sendMessage(messageEntity);
    }

    @Override
    public boolean sendConfirmationEmail(String businessId) {
        if (StringUtils.isEmpty(businessId)) {
            log.error("自动触发客户询证流程失败，业务单号不能为空！");
            return false;
        }

        //获取询证表头
        AcrcFormConfirmationHead bizHead = confirmationHeadService.getOne(
                new LambdaQueryWrapper<AcrcFormConfirmationHead>()
                        .eq(AcrcFormConfirmationHead::getBusinessId, businessId)
                        .last("limit 1"));
        //获取询证函PDF
        String pdfBase64 = getPdfFromS3(businessId);
        //获取询证函Excel
        String itemExcelBase64 = getExcelBase64(businessId);
        if (ObjectUtil.isEmpty(bizHead) || StringUtils.isEmpty(pdfBase64) || StringUtils.isEmpty(itemExcelBase64)) {
            log.error("客户询证流程{}发送邮件失败，抬头信息、PDF或Excel为空！", businessId);
            return false;
        }

        //转成邮件
        StandardMail mail = generateMail(bizHead, itemExcelBase64, pdfBase64);

        RabbitmqMessageEntity<StandardMail> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceDescription("客户询证流程发送邮件");
        messageEntity.setRoutingKey(RabbitmqMailConfig.ROUTING_KEY_SEND_MAIL);
        messageEntity.setData(mail);
        confirmationProducer.sendMessage(messageEntity);

        return true;
    }

    @Override
    public void autoConfirmation(String bukrs, String kunnr, boolean isCashSale) {
        //job自动触发客户询证流程
        if (StringUtils.isNotEmpty(bukrs) && StringUtils.isNotEmpty(kunnr)) {
            //如果公司代码和客户代码不为空，则自动触发客户询证流程
            if ((isCashSale && ConfirmationUtils.isCashSaleCust(bukrs, kunnr))
                    || (!isCashSale && ConfirmationUtils.isCreditSaleCust(bukrs, kunnr))) {
                SpringUtils.getAopProxy(this).sendMqMessage(
                        new ConfirmationQueryVO(bukrs, kunnr, DateUtil.date())
                );
            }
        } else {
            //如果公司和客户代码为空，则针对结算规则中的所有公司+客户自动触发客户询证流程
            QueryWrapper<AcrcFormRuleBasis> queryWrapper = new QueryWrapper<>();
            queryWrapper.select(" distinct bukrs, customer ")
                    .lambda().eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A);
            List<AcrcFormRuleBasis> ruleList = ruleBasisService.list(queryWrapper);
            if(CollUtil.isNotEmpty(ruleList)){
                Map<String, Integer> saleTypeMap = ConfirmationUtils.getCustSaleType(ruleList);
                ruleList.forEach(item -> {
                    String key = String.join(AcrcConstant.STR_CONNECTOR, item.getBukrs(), item.getCustomer());
                    if ((isCashSale && saleTypeMap.containsKey(key) && 0 == NumberUtil.nullToZero(saleTypeMap.get(key)))
                            || (!isCashSale && saleTypeMap.containsKey(key) && 1 == NumberUtil.nullToZero(saleTypeMap.get(key)))) {
                        SpringUtils.getAopProxy(this).sendMqMessage(
                                new ConfirmationQueryVO(item.getBukrs(), item.getCustomer(), DateUtil.date())
                        );
                    }
                });
            }
        }
    }

    @Override
    public boolean createFormForJob(ConfirmationQueryVO filter) {
        ConfirmationFormVO formVo = SpringUtils.getAopProxy(this).complementFormHead(filter);
        if (ObjectUtil.isNotEmpty(formVo)) {
            List<AcrcFormConfirmationItem> itemList = SpringUtils.getAopProxy(this).querItems(filter, null);
            if (CollUtil.isNotEmpty(itemList)) {
                formVo.setItems(itemList);
                SpringUtils.getAopProxy(this).submitForm(formVo, OaNodeType.CREATE.getCode());
            }else{
                throw new ServiceException("获取客户询证表单行项目数据失败!");
            }
        }else{
            throw new ServiceException("获取客户询证表单抬头数据失败!");
        }
        return true;
    }

    @Override
    public List<ConfirmationReportDTO> queryConfirmationReport(ConfirmationReportVO confirmationReportVO) {
        List<ConfirmationReportDTO> list = confirmationHeadService.queryConfirmationReport(confirmationReportVO);
        if(CollUtil.isNotEmpty(list)){
            //查询流程实例信息
            String[] businessIds = list.stream().map(
                    ConfirmationReportDTO::getBusinessId).filter(Objects::nonNull).distinct().toArray(String[]::new);
            R<List<FlowInstance>> result = flowInstanceService.getProcInstByBIds(businessIds, SecurityConstants.INNER);
            if(HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())){
                List<FlowInstance> procInsList = result.getData();
                if(CollUtil.isNotEmpty(procInsList)){
                    //流程状态
                    Map<String, String> statusMap = acrcMdmService.loadDictDataMap(DictConstant.FLOW_STATUS);
                    Map<String, FlowInstance> procInsMap = procInsList.stream()
                            .collect(Collectors.toMap(FlowInstance::getBusinessId, bean -> bean));
                    list.forEach(item -> {
                        FlowInstance procIns = procInsMap.get(item.getBusinessId());
                        if(ObjectUtil.isNotEmpty(procIns)){
                            item.setCreateTime(procIns.getCreateTime());
                            item.setStatus(procIns.getStatus());
                            item.setStatusTxt(statusMap.get(procIns.getStatus()));
                            item.setCompletedTime(procIns.getCompletedTime());
                            //流程耗时（天数）,从发起到当前状态的消耗时长，保留两位小数；审批完成：审批完成时间-发起时间；审批中：当前时间-发起时间
                            Date completedTime = null != item.getCompletedTime() ? item.getCompletedTime() : DateUtil.date();
                            Date createTime = item.getCreateTime();
                            if (null != createTime) {
                                Long durationMs = (completedTime.getTime() - createTime.getTime());
                                BigDecimal durationDay = NumberUtil.div(
                                        new BigDecimal(durationMs), new BigDecimal(1000 * 60 * 60 * 24), 2);
                                item.setApproveDuration(durationDay);
                            }
                            FlowNodeInfoVo curNodeInfo = procIns.getCurrentNode();
                            if (ObjectUtil.isNotEmpty(curNodeInfo)) {
                                item.setCurrentNodeId(curNodeInfo.getNodeId());
                                item.setCurrentNodeName(curNodeInfo.getNodeName());
                            }
                        }
                    });
                }
            }
        }
        return list;
    }

    /**
     * @MethodName: checkReportFilter
     * @Description: 检查报表查询条件是否为空
     * @Author: yangmingrui
     * @Date: 2025/4/23 13:18
     * @param: confirmationReportVO
     * @return: boolean
     */
    private boolean checkReportFilter(ConfirmationReportVO confirmationReportVO) {
        // 1. 提前返回空对象检查
        if (ObjectUtil.isEmpty(confirmationReportVO)) {
            return false;
        }

        // 2. 使用流式处理集合字段的空值检查
        return Stream.of(
                confirmationReportVO.getBukrs(),
                confirmationReportVO.getKunnr(),
                confirmationReportVO.getKonzs(),
                confirmationReportVO.getKdgrp()
        ).anyMatch(CollUtil::isNotEmpty)
                // 3. 合并截止日期检查（使用短路或操作）
                || ObjectUtil.isNotEmpty(confirmationReportVO.getDeadLine());
    }

    /**
     * @MethodName: complementCommonHead
     * @Description:
     * @Author: yangmingrui
     * @Date: 2025/4/18 16:27
     * @param: bukrs
     * @param: kunnr
     * @param: commCcpHead
     */
    private void complementCommonHead(String bukrs, String kunnr, CommCcpHead commCcpHead){
        commCcpHead.setBukrs(bukrs);
        commCcpHead.setBukrsTxt(acrcMdmService.queryBukrsTxt(bukrs));
        commCcpHead.setCustomer(kunnr);
        MdmCustomerBasic custBasic = acrcMdmService.getCustBasic(kunnr);
        if(ObjectUtil.isNotEmpty(custBasic)){
            commCcpHead.setGrpDesc(custBasic.getKonzs());
            commCcpHead.setCustomerTxt(acrcMdmService.queryCustomerName(kunnr));
        }
        List<AcrcFormRuleBasis> ruleList = ruleBasisService.list(new LambdaQueryWrapper<AcrcFormRuleBasis>()
                .eq(AcrcFormRuleBasis::getBukrs, bukrs)
                .eq(AcrcFormRuleBasis::getCustomer, kunnr));
        if(CollUtil.isNotEmpty(ruleList)){
            commCcpHead.setSysCode(ruleList.getFirst().getSysCode());
            commCcpHead.setSysTxt(ruleList.getFirst().getSysTxt());
        }
        commCcpHead.setProcType(AcrcProcTypeEnum.AR14.getProcType());
        commCcpHead.setProcTypeTxt(AcrcProcTypeEnum.AR14.getProcTypeDesc());
        //补全申请人信息
        commCcpHeadService.fillUpCommonFields(commCcpHead);
    }

    /**
     * @MethodName: complementBizHead
     * @Description: 补充完善业务表头信息
     * @Author: yangmingrui
     * @Date: 2025/4/17 21:13
     * @param: bukrs 公司
     * @param: kunnr 客户
     * @param: deadLine 截止日期
     * @param: bizHead 业务表头
     */
    private void complementBizHead(String bukrs, String kunnr, Date deadLine, AcrcFormConfirmationHead bizHead){
        //截止日期
        bizHead.setDeadline(deadLine);
        //获取智能对账系统配置基础数据信息，只查询生效数据
        List<AcrcFormRuleBasis> list = ruleBasisService.list(
                new LambdaQueryWrapper<AcrcFormRuleBasis>()
                        .eq(AcrcFormRuleBasis::getBukrs, bukrs)
                        .eq(AcrcFormRuleBasis::getCustomer, kunnr)
                        .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A));
        if (CollUtil.isNotEmpty(list)) {
            List<AcrcFormRuleContacts> contactList = ruleContactsService.list(
                    new LambdaQueryWrapper<AcrcFormRuleContacts>()
                            .in(AcrcFormRuleContacts::getBusinessId, list.stream().map(AcrcFormRuleBasis::getBusinessId).toList())
                            .eq(AcrcFormRuleContacts::getIsInquirer, 1)
                            .orderByDesc(AcrcFormRuleContacts::getId)
            );
            if (CollUtil.isNotEmpty(contactList)) {
                AcrcFormRuleContacts contact = contactList.getFirst();
                bizHead.setCustTel(contact.getContactsPhone());
                bizHead.setCustEmail(contact.getContactsEmail());
            }
        }

        //查询客户主数据信息
        R<MdmCustomerBasic> custResult = custBasicService.getCustBasic(kunnr);
        if(HttpStatus.SUCCESS == custResult.getCode() && ObjectUtil.isNotEmpty(custResult.getData())){
            bizHead.setCustAddress(custResult.getData().getStras());
            bizHead.setCustCreditCode(custResult.getData().getStceg());
        }

        //查询我司统一信用代码，地址信息
        R<MdmSapBukrs> bukrsResult = mdmDataService.getByBukrs(bukrs);
        if (HttpStatus.SUCCESS == bukrsResult.getCode() && ObjectUtil.isNotEmpty(bukrsResult.getData())) {
            bizHead.setAddress(bukrsResult.getData().getStreet());
            bizHead.setCreditCode(bukrsResult.getData().getStceg());
        }
    }

    /**
     * @MethodName: complementOverview
     * @Description: 完善概要信息
     * @Author: yangmingrui
     * @Date: 2025/4/19 10:53
     * @param: filter
     * @param: bizHead
     */
    private void complementOverview(ConfirmationQueryVO filter, AcrcFormConfirmationHead bizHead){
        List<AcrcFormConfirmationItem> items = SpringUtils.getAopProxy(this).querItems(filter, null);
        if(CollUtil.isNotEmpty(items)){
            // 应收账款（类型为"应收账款"的期末余额e总和）
            BigDecimal accountsReceivable = items.stream()
                    .filter(item -> ConfirmationConstant.AMOUNT_TYPE_ACCOUNTS_RECEIVABLE.equals(item.getTypeText()))
                    .map(item -> NumberUtil.toBigDecimal(item.getFse()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            bizHead.setAccountsReceivable(accountsReceivable);

            // 预收账款（类型为"货款A"的期末余额总和）
            BigDecimal unearnedRevenue = items.stream()
                    .filter(item -> ConfirmationConstant.AMOUNT_TYPE_UNEARNED_REVENUE.equals(item.getTypeText()))
                    .map(item -> NumberUtil.toBigDecimal(item.getFse()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            bizHead.setUnearnedRevenue(unearnedRevenue);

            // 其他应收款（类型为"其他应收款"的期末余额总和）
            BigDecimal otherReceivables = items.stream()
                    .filter(item -> ConfirmationConstant.AMOUNT_TYPE_OTHER_RECEIVABLES.equals(item.getTypeText()))
                    .map(item -> NumberUtil.toBigDecimal(item.getFse()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            bizHead.setOtherReceivables(otherReceivables);

            // 代垫费（类型为"代垫费"的期末余额总和）
            BigDecimal reimbursableExpenses = items.stream()
                    .filter(item -> ConfirmationConstant.AMOUNT_TYPE_REIMBURSABLE_EXPENSES.equals(item.getTypeText()))
                    .map(item -> NumberUtil.toBigDecimal(item.getFse()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            bizHead.setReimbursableExpenses(reimbursableExpenses);

            // 定金（类型为"定金"的期末余额总和）
            BigDecimal earnestMoney = items.stream()
                    .filter(item -> ConfirmationConstant.AMOUNT_TYPE_EARNEST_MONEY.equals(item.getTypeText()))
                    .map(item -> NumberUtil.toBigDecimal(item.getFse()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            bizHead.setEarnestMoney(earnestMoney);

            // 保证金（类型为"保证金"的期末余额总和）
            BigDecimal securityDeposit = items.stream()
                    .filter(item -> ConfirmationConstant.AMOUNT_TYPE_SECURITY_DEPOSIT.equals(item.getTypeText()))
                    .map(item -> NumberUtil.toBigDecimal(item.getFse()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            bizHead.setSecurityDeposit(securityDeposit);

            // 押金保证金（类型为"押金保证金"的期末余额总和）
            BigDecimal depositAmt = items.stream()
                    .filter(item -> ConfirmationConstant.AMOUNT_TYPE_DEPOSIT.equals(item.getTypeText()))
                    .map(item -> NumberUtil.toBigDecimal(item.getFse()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            bizHead.setDepositAmt(depositAmt);

            // 其他应付款（取类型为“代垫费、定金、保证金、押金保证金”的期末余额之和）
            Set<String> otherPayablesTypes = Set.of(
                    ConfirmationConstant.AMOUNT_TYPE_REIMBURSABLE_EXPENSES,
                    ConfirmationConstant.AMOUNT_TYPE_EARNEST_MONEY,
                    ConfirmationConstant.AMOUNT_TYPE_SECURITY_DEPOSIT,
                    ConfirmationConstant.AMOUNT_TYPE_DEPOSIT);
            BigDecimal otherPayables = items.stream()
                    .filter(item -> otherPayablesTypes.contains(item.getTypeText()))
                    .map(item -> NumberUtil.toBigDecimal(item.getFse()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            bizHead.setOtherPayables(otherPayables);
        }
    }

    /**
     * @MethodName: getPdfFromS3
     * @Description: 获取询证函PDF base64
     * @Author: yangmingrui
     * @Date: 2025/4/24 15:14
     * @param: businessId
     * @return: java.lang.String
     */
    private String getPdfFromS3(String businessId){
        R<List<FileFormInfo>> result = remoteFileService.getByBusinessId(businessId, SecurityConstants.INNER);
        if(HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())){
            List<FileFormInfo> fileList = result.getData().stream().filter(file ->
                            ConfirmationConstant.FILE_BUSS_TYPE.equals(file.getFileGroup())).toList();
            if(CollUtil.isNotEmpty(fileList)){
                R<byte[]> fileBytesResult = remoteFileService.downloadFile(fileList.getFirst(), SecurityConstants.INNER);
                if(HttpStatus.SUCCESS == fileBytesResult.getCode() && ObjectUtil.isNotEmpty(fileBytesResult.getData())){
                    return Base64.getEncoder().encodeToString(fileBytesResult.getData());
                }
            }
        }
        return StringUtils.EMPTY;
    }

    /**
     * @MethodName: getExcelBase64
     * @Description: 获取询证明细Excel base64
     * @Author: yangmingrui
     * @Date: 2025/4/24 15:38
     * @param: businessId
     * @return: java.lang.String
     */
    public String getExcelBase64(String businessId) {
        List<AcrcFormConfirmationItem> data = confirmationItemService.searchDataByBusinessId(businessId, null);
        if (CollUtil.isNotEmpty(data)) {
            // 生成字节数组
            ExcelUtil<AcrcFormConfirmationItem> util = new ExcelUtil<>(AcrcFormConfirmationItem.class);
            String sheetName = "询证函明细";
            byte[] excelBytes = util.exportExcelToBytes(data, sheetName, StringUtils.EMPTY);
            if (ObjectUtil.isNotEmpty(excelBytes)) {
                // 转为Base64
                return Base64.getEncoder().encodeToString(excelBytes);
            }
        }
        return StringUtils.EMPTY;
    }

    /**
     * @MethodName: generateMail
     * @Description: 生成标准邮件对象
     * @Author: yangmingrui
     * @Date: 2025/4/24 16:02
     * @param: bizHead
     * @param: excelBase64
     * @param: pdfBase64
     * @return: com.ruoyi.system.api.domain.StandardMail
     */
    StandardMail generateMail(AcrcFormConfirmationHead bizHead, String excelBase64, String pdfBase64) {
        StandardMail mail = new StandardMail();
        String businessId = bizHead.getBusinessId();
        Date deadLine = bizHead.getDeadline();
        String strDeadLine = formatDate(deadLine);
        //设置邮件抬头信息
        StandardMailHead mailHead = new StandardMailHead();
        mailHead.setSourceSysId(AcrcMuleRequestUriConstant.SOURCE_SYS_ID_CCP);
        mailHead.setBizEvent(MailConstants.ESB_MAIL_BIZ_EVENT_SYNC);
        mail.setMailHead(mailHead);

        //设置邮件内容信息
        StandardMailContent mailContent = new StandardMailContent();
        //标题
        String subject= "【益海嘉里】截止" + strDeadLine + "询证函，流程号：" + businessId;
        mailContent.setSubject(subject);
        //接收人
        mailContent.setEmailTo(bizHead.getCustEmail());
        //信息发送系统
        mailContent.setSourceSystem(AcrcMuleRequestUriConstant.SOURCE_SYS_ID_CCP);
        //邮件内容
        String emailContent = "尊敬的客户：\n\n" +
                "截止" + strDeadLine + "询证数据已发送，请点击下方链接查看及处理，询证明细数据详见邮件附件；\n" +
                "链接地址："+ bizHead.getBusinessId() + "\n\n" ;
        mailContent.setMsgContent(emailContent);
        //抄送人
        mailContent.setEmailCc(null);
        //密送人
        mailContent.setEmailBcc(null);
        //邮件分类
        mailContent.setCategory(null);
        //邮件分类
        mailContent.setSubCategory(null);
        //附件
        List<StandardMailFiles> fileList = new ArrayList<>();
        //询证函PDF处理
        StandardMailFiles pdfFile = new StandardMailFiles();
        pdfFile.setFileName("询证函.pdf");
        pdfFile.setFileObject(pdfBase64);
        fileList.add(pdfFile);
        //询证明细Excel处理
        StandardMailFiles excelFile = new StandardMailFiles();
        excelFile.setFileName("询证函明细.xlsx");
        excelFile.setFileObject(excelBase64);
        fileList.add(excelFile);
        mailContent.setFiles(fileList);
        mail.setMailContent(mailContent);

        return mail;
    }

    /**
     * @MethodName: formatDate
     * @Description: 日期格式转换
     * @Author: yangmingrui
     * @Date: 2025/4/24 16:44
     * @param: date
     * @return: java.lang.String
     */
    String formatDate(Date date) {
        if (date == null) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年M月d日");
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .format(formatter);
    }


}

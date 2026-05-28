package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.domain.AcrcManualInvoiceHead;
import cn.wilmar.acrc.domain.AcrcManualInvoiceHongqiConfig;
import cn.wilmar.acrc.domain.AcrcManualInvoiceMarketData;
import cn.wilmar.acrc.domain.AcrcManualInvoiceSapData;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.dto.ManualInvoiceSubmitDTO;
import cn.wilmar.acrc.domain.vo.AcrcFormBatchHeadVO;
import cn.wilmar.acrc.domain.vo.AcrcManualInvoiceHeadVO;
import cn.wilmar.acrc.domain.vo.OrgBuCustomerVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.mapper.AcrcManualInvoiceHeadMapper;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.MatchUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AcrcManualInvoiceHeadServiceImpl extends ServiceImpl<AcrcManualInvoiceHeadMapper, AcrcManualInvoiceHead> implements IAcrcManualInvoiceHeadService {
    /**
     * 流程服务
     */
    private final IProcessService processService;
    /**
     * 通知对账表头服务
     */
    private final ICommCcpHeadService commCcpHeadService;
    /**
     * 人工开票我司数据服务
     */
    private final IAcrcManualInvoiceSapDataService acrcManualInvoiceSapDataService;
    /**
     * 人工开票客户数据服务
     */
    private final IAcrcManualInvoiceMarketDataService acrcManualInvoiceMarketDataService;
    /**
     * 表单规则服务
     */
    private final IAcrcFormRuleBasisService acrcFormRuleBasisService;

    private final IAcrcFormBatchHeadService acrcFormBatchHeadService;

    private final IAcrcFormSapDataService acrcFormSapDataService;

    private final IAcrcFormMarketDataService acrcFormMarketDataService;

    private final IAcrcMdmService acrcMdmService;

    private final IAcrcManualInvoiceHongqiConfigService acrcManualInvoiceHongqiConfigService;

    private final static String HONGQI_SYS_CODE = "BE";

    @Autowired
    public AcrcManualInvoiceHeadServiceImpl(IProcessService processService,
                                            ICommCcpHeadService commCcpHeadService,
                                            IAcrcManualInvoiceSapDataService acrcManualInvoiceSapDataService,
                                            IAcrcManualInvoiceMarketDataService acrcManualInvoiceMarketDataService,
                                            IAcrcFormRuleBasisService acrcFormRuleBasisService,
                                            IAcrcFormBatchHeadService acrcFormBatchHeadService,
                                            IAcrcFormSapDataService acrcFormSapDataService,
                                            IAcrcFormMarketDataService acrcFormMarketDataService,
                                            IAcrcMdmService acrcMdmService,
                                            IAcrcManualInvoiceHongqiConfigService acrcManualInvoiceHongqiConfigService) {
        this.processService = processService;
        this.commCcpHeadService = commCcpHeadService;
        this.acrcManualInvoiceSapDataService = acrcManualInvoiceSapDataService;
        this.acrcManualInvoiceMarketDataService = acrcManualInvoiceMarketDataService;
        this.acrcFormRuleBasisService = acrcFormRuleBasisService;
        this.acrcFormBatchHeadService = acrcFormBatchHeadService;
        this.acrcFormSapDataService = acrcFormSapDataService;
        this.acrcFormMarketDataService = acrcFormMarketDataService;
        this.acrcMdmService = acrcMdmService;
        this.acrcManualInvoiceHongqiConfigService = acrcManualInvoiceHongqiConfigService;
    }

    /**
     * @see #submitForm(AcrcManualInvoiceHeadVO, String)
     */
    @Override
    public CommFormSaveRespDto submitForm(AcrcManualInvoiceHeadVO vo, String nodeType) {
        // 先保存表单，再提交流程
        SpringUtils.getAopProxy(this).saveForm(vo, nodeType);
        boolean flag;
        CommCcpHead head = vo.getHead();

        //首次提交流程，nodeType=0并且流程号为空
        if (OaNodeType.CREATE.getCode().equals(nodeType) && StringUtils.isEmpty(head.getFlowInstanceId())) {
            commCcpHeadService.fillUpCommonFields(head);
            //业务员
            List<String> approvers = new ArrayList<>();
            if (StringUtils.isNotEmpty(head.getSaleEmployees())) {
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
        throw new ServiceException("人工开票流程提交失败!");
    }

    /**
     * @see #saveForm(AcrcManualInvoiceHeadVO, String)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommFormSaveRespDto saveForm(AcrcManualInvoiceHeadVO vo, String nodeType) {
        CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
        CommCcpHead head = vo.getHead();
        commCcpHeadService.fillUpCommonFields(head);
        AcrcManualInvoiceHead acrcManualInvoiceHead = vo.getAcrcManualInvoiceHead();
        String businessId = head.getBusinessId();
        if (StringUtils.isEmpty(businessId)) {
            // 赋值流程类型和业务类型，描述统一在公共表头服务中处理
            head.setProcType(AcrcProcTypeEnum.AR08.getProcType());
            // 根据销售组织对应的公司编码，流程类型编码获取业务单号
            businessId = processService.generateBusinessId(head);
            acrcManualInvoiceHead.setBusinessId(businessId);
            head.setBusinessId(businessId);
        }
        //业务员赋值
        if (StringUtils.isEmpty(head.getSaleEmployees())) {
            String salesEmployee = BatchFormUtils.getSaleEmployees(head.getSalesOrg(), head.getCustomer(), head.getBu());
            head.setSaleEmployees(salesEmployee);
        }
        commFormSaveRespDto.setBusinessId(businessId);

        //保存通知对账表单信息
        boolean flag = SpringUtils.getAopProxy(this).saveOrUpdate(vo);

        //首次提交流程才需要保存草稿
        if (OaNodeType.CREATE.getCode().equals(nodeType) && StringUtils.isEmpty(head.getFlowInstanceId())) {
            flag = flag && processService.saveDraft(head, ProcessConstants.Status.APPL.getState());
        } else {
            flag = flag && processService.saveDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        }
        if (flag) {
            return commFormSaveRespDto;
        }
        throw new ServiceException("人工开票表单数据保存失败!");
    }

    /**
     * @see #getFormData(String)
     */
    @Slave
    @Override
    public AcrcManualInvoiceHeadVO getFormData(String businessId) {
        AcrcManualInvoiceHeadVO acrcFormNotifyAcctVO = new AcrcManualInvoiceHeadVO();
        CommCcpHead commCcpHead = commCcpHeadService.getOne(Wrappers.<CommCcpHead>lambdaQuery().eq(CommCcpHead::getBusinessId, businessId));
        if (Objects.isNull(commCcpHead)) {
            return null;
        }
        AcrcManualInvoiceHead acrcManualInvoiceHead = this.lambdaQuery()
                .eq(AcrcManualInvoiceHead::getBusinessId, businessId)
                .one();
        if (Objects.nonNull(acrcManualInvoiceHead)) {
            List<AcrcManualInvoiceSapData> acrcManualInvoiceSapDataList = acrcManualInvoiceSapDataService.lambdaQuery()
                    .eq(AcrcManualInvoiceSapData::getHeadId, acrcManualInvoiceHead.getId())
                    .list();
            List<AcrcManualInvoiceMarketData> acrcManualInvoiceMarketDataList = acrcManualInvoiceMarketDataService.lambdaQuery()
                    .eq(AcrcManualInvoiceMarketData::getHeadId, acrcManualInvoiceHead.getId())
                    .list();
            acrcManualInvoiceHead.setAcrcManualInvoiceMarketDataList(acrcManualInvoiceMarketDataList);
            acrcManualInvoiceHead.setAcrcManualInvoiceSapDataList(acrcManualInvoiceSapDataList);
        }
        acrcFormNotifyAcctVO.setHead(commCcpHead);
        acrcFormNotifyAcctVO.setAcrcManualInvoiceHead(acrcManualInvoiceHead);
        return acrcFormNotifyAcctVO;
    }

    /**
     * @see #saveOrUpdate(AcrcManualInvoiceHeadVO)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveOrUpdate(AcrcManualInvoiceHeadVO vo) {
        AcrcManualInvoiceHead acrcManualInvoiceHead = vo.getAcrcManualInvoiceHead();
        if (Objects.nonNull(acrcManualInvoiceHead)) {
            AcrcManualInvoiceHead oldAcrcManualInvoiceHead = this.lambdaQuery()
                    .eq(AcrcManualInvoiceHead::getBusinessId, acrcManualInvoiceHead.getBusinessId())
                    .one();
            if (Objects.nonNull(oldAcrcManualInvoiceHead)) {
                acrcManualInvoiceHead.setId(oldAcrcManualInvoiceHead.getId());
            }
            this.saveOrUpdate(acrcManualInvoiceHead);
            List<AcrcManualInvoiceMarketData> acrcManualInvoiceMarketDataList = acrcManualInvoiceHead.getAcrcManualInvoiceMarketDataList();
            List<AcrcManualInvoiceSapData> acrcManualInvoiceSapDataList = acrcManualInvoiceHead.getAcrcManualInvoiceSapDataList();
            acrcManualInvoiceSapDataService.lambdaUpdate()
                    .eq(AcrcManualInvoiceSapData::getHeadId, acrcManualInvoiceHead.getId())
                    .remove();
            acrcManualInvoiceMarketDataService.lambdaUpdate()
                    .eq(AcrcManualInvoiceMarketData::getHeadId, acrcManualInvoiceHead.getId())
                    .remove();
            if (!CollectionUtils.isEmpty(acrcManualInvoiceSapDataList)) {
                acrcManualInvoiceSapDataList.forEach(item -> {
                    item.setId(null);
                    item.setHeadId(acrcManualInvoiceHead.getId());
                });
                acrcManualInvoiceSapDataService.saveBatch(acrcManualInvoiceSapDataList);
            }
            if (!CollectionUtils.isEmpty(acrcManualInvoiceMarketDataList)) {
                acrcManualInvoiceMarketDataList.forEach(item -> {
                    item.setId(null);
                    item.setHeadId(acrcManualInvoiceHead.getId());
                });
                acrcManualInvoiceMarketDataService.saveBatch(acrcManualInvoiceMarketDataList);
            }
        }
        return true;
    }

    /**
     * @see #getDirectOrgBuCustomerVO()
     */
    @Slave
    @Override
    public List<OrgBuCustomerVO> getDirectOrgBuCustomerVO() {
        return acrcFormRuleBasisService.getDirectOrgBuCustomerVO();
    }

    /**
     * @see #matchBatchInfo(String)
     */
    @Slave
    @Override
    public List<AcrcFormBatchHeadVO> matchBatchInfo(String businessId) {
        List<AcrcFormBatchHeadVO> acrcFormBatchHeadVOList = new ArrayList<>();
        AcrcManualInvoiceHead acrcManualInvoiceHead = this.lambdaQuery()
                .eq(AcrcManualInvoiceHead::getBusinessId, businessId)
                .one();
        if (Objects.isNull(acrcManualInvoiceHead)) {
            return acrcFormBatchHeadVOList;
        }
        String salesOrg = acrcManualInvoiceHead.getSalesOrg();
        String bu = acrcManualInvoiceHead.getBu();
        String customer = acrcManualInvoiceHead.getCustomer();
        List<AcrcFormRuleBasis> list = acrcFormRuleBasisService.list(
                new LambdaQueryWrapper<AcrcFormRuleBasis>()
                        .eq(AcrcFormRuleBasis::getSalesOrg, salesOrg)
                        .eq(StringUtils.isNotEmpty(bu), AcrcFormRuleBasis::getBu, bu)
                        .eq(AcrcFormRuleBasis::getCustomer, customer)
                        .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A));
        if (CollUtil.isEmpty(list)) {
            return new ArrayList<>();
        }
        AcrcFormRuleBasis ruleBasis = list.getFirst();
        String balanceCompareAmountType = ruleBasis.getBalanceCompareAmountType();
        List<AcrcFormBatchHead> marketAcrcFormBatchHeadList = acrcFormBatchHeadService.queryMarketBySalesOrgBuCust(salesOrg, bu, customer);
        if (CollectionUtils.isEmpty(marketAcrcFormBatchHeadList)) {
            return acrcFormBatchHeadVOList;
        }
        Map<String, Integer> mrtlMap = BatchFormUtils.getMrtlMap(salesOrg, customer, bu);
        marketAcrcFormBatchHeadList.forEach(head -> {
            Map<String, Integer> grpNoMap = BatchFormUtils.getGrpNoMap(head.getBatchNo(), true);
            AcrcFormBatchHeadVO acrcFormBatchHeadVO = new AcrcFormBatchHeadVO();
            acrcFormBatchHeadVO.setAcrcFormBatchHead(head);
            List<AcrcFormSapData> sapDataList = acrcFormSapDataService.lambdaQuery()
                    .eq(AcrcFormSapData::getBatchNo, head.getBatchNo())
                    .isNull(AcrcFormSapData::getManualInvoiceNo)
                    .list();
            if (!CollectionUtils.isEmpty(sapDataList)) {
                sapDataList.forEach(bean -> {
                    String acctKey = BatchFormUtils.getAcctKey(head, AcrcConstant.ACCT_DATA_TYPE_SAP, bean, mrtlMap, false);
                    Integer grpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, false);
                    bean.setGroupNo(grpNo);
                    bean.setGroup(MatchUtil.generateGroupId(bean.getGroupNo()));
                    bean.setBatchDate(head.getBatchDate());
                    if (StringUtils.equals(balanceCompareAmountType, AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET)) {
                        bean.setBalanceCompareAmount(bean.getPriceBefDiscExtax());
                    } else if (StringUtils.equals(balanceCompareAmountType, AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD)) {
                        bean.setBalanceCompareAmount(bean.getPriceBefDisc());
                    } else if (StringUtils.equals(balanceCompareAmountType, AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET)) {
                        bean.setBalanceCompareAmount(bean.getPriceAftDiscExtax());
                    } else {
                        bean.setBalanceCompareAmount(bean.getPriceAftDisc());
                    }
                });
            }
            acrcFormBatchHeadVO.setAcrcFormSapDataList(sapDataList);
            List<AcrcFormMarketData> marketDataList = acrcFormMarketDataService.lambdaQuery()
                    .eq(AcrcFormMarketData::getBatchNo, head.getBatchNo())
                    .isNull(AcrcFormMarketData::getManualInvoiceNo)
                    .list();
            if (!CollectionUtils.isEmpty(marketDataList)) {
                marketDataList.forEach(bean -> {
                    String acctKey = BatchFormUtils.getAcctKey(head, AcrcConstant.ACCT_DATA_TYPE_MARKET, bean, mrtlMap, false);
                    Integer grpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, false);
                    bean.setGroupNo(grpNo);
                    bean.setGroup(MatchUtil.generateGroupId(bean.getGroupNo()));
                    bean.setBatchDate(head.getBatchDate());
                    if (StringUtils.equals(balanceCompareAmountType, AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET)) {
                        bean.setBalanceCompareAmount(bean.getPriceBefDiscExtax());
                    } else if (StringUtils.equals(balanceCompareAmountType, AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD)) {
                        bean.setBalanceCompareAmount(bean.getPriceBefDisc());
                    } else if (StringUtils.equals(balanceCompareAmountType, AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET)) {
                        bean.setBalanceCompareAmount(bean.getPriceAftDiscExtax());
                    } else {
                        bean.setBalanceCompareAmount(bean.getPriceAftDisc());
                    }
                });
            }
            acrcFormBatchHeadVO.setAcrcFormMarketDataList(marketDataList);
            acrcFormBatchHeadVOList.add(acrcFormBatchHeadVO);
        });
        // 红旗逻辑
        String sysCode = acrcManualInvoiceHead.getSysCode();
        if (StringUtils.isNotEmpty(sysCode) && StringUtils.equals(sysCode, HONGQI_SYS_CODE)) {
            Map<String, String> midClassMap = getHqMidClassMap(acrcManualInvoiceHead.getCurrentInvoiceDataScope());
            acrcFormBatchHeadVOList.forEach(head -> {
                List<AcrcFormSapData> sapDatas = new ArrayList<>();
                List<AcrcFormSapData> acrcFormSapDataList = head.getAcrcFormSapDataList();
//                // 读取分类字典，取对应分类的数据中类展示
//                Map<String, String> dictDataMap = acrcMdmService.loadDictDataMap(DictConstant.HONGQI_DATA_RANGE_CATEGORY);
                acrcFormSapDataList.forEach(data -> {
                    // currentInvoiceDataScope的值取自字典acrc_oil_flag
//                    String dictLabel = dictDataMap.get(acrcManualInvoiceHead.getCurrentInvoiceDataScope());
//                    if (dictLabel.contains(data.getMrtlClass())) {
//                        sapDatas.add(data);
//                    }
                    if (midClassMap.containsKey(data.getMrtlClassCode())) {
                        data.setBatchDate(head.getAcrcFormBatchHead().getBatchDate());
                        sapDatas.add(data);
                    }
                });
                List<AcrcFormMarketData> marketDataList = new ArrayList<>();
                List<AcrcFormMarketData> acrcFormMarketDataList = head.getAcrcFormMarketDataList();
                List<String> wlList = acrcFormMarketDataList.stream().map(AcrcFormMarketData::getMrtl).distinct().toList();
                Map<String, MdmSapMaterialHead> matHeadMap = BatchFormUtils.getMatHeadMap(wlList);
                acrcFormMarketDataList.forEach(data -> {
                    MdmSapMaterialHead matHead = matHeadMap.get(data.getMrtl());
                    // currentInvoiceDataScope的值取自字典acrc_oil_flag
//                    String dictLabel = dictDataMap.get(acrcManualInvoiceHead.getCurrentInvoiceDataScope());
//                    if (Objects.nonNull(matHead) && dictLabel.contains(matHead.getXilei())) {
//                        marketDataList.add(data);
//                    }
                    if (Objects.nonNull(matHead) && midClassMap.containsKey(matHead.getXilei())) {
                        data.setBatchDate(head.getAcrcFormBatchHead().getBatchDate());
                        marketDataList.add(data);
                    }
                });
                // 按收退货日期排序
                if (!CollectionUtils.isEmpty(marketDataList)) {
                    marketDataList.sort((data1, data2) -> {
                        if (data1.getRrDate() == null) {
                            return -1;
                        }
                        if (data2.getRrDate() == null) {
                            return 1;
                        }
                        return data1.getRrDate().compareTo(data2.getRrDate());
                    });
                }
                List<AcrcFormSapData> sapDataList = new ArrayList<>();
                if (!CollectionUtils.isEmpty(sapDatas)) {
                    // 提取marketDataList中的物料编码顺序
                    List<String> materialOrder = marketDataList.stream().map(AcrcFormMarketData::getMrtl).distinct().toList();
                    // 创建物料编码到索引的映射
                    Map<String, Integer> materialIndexMap = new HashMap<>();
                    for (int i = 0; i < materialOrder.size(); i++) {
                        materialIndexMap.put(materialOrder.get(i), i);
                    }
                    // 按照物料顺序对sapDataList排序
                    sapDataList = sapDatas.stream().sorted(Comparator.comparing(data -> materialIndexMap.getOrDefault(data.getMrtl(), Integer.MAX_VALUE))).collect(Collectors.toList());
                }
                head.setAcrcFormSapDataList(sapDataList);
                head.setAcrcFormMarketDataList(marketDataList);
            });
        }
        return acrcFormBatchHeadVOList;
    }

    /**
     * @see #validateCommit(String)
     */
    @Slave
    @Override
    public Boolean validateCommit(String businessId) {
        AcrcManualInvoiceHead acrcManualInvoiceHead = this.lambdaQuery()
                .eq(AcrcManualInvoiceHead::getBusinessId, businessId)
                .one();
        if (Objects.isNull(acrcManualInvoiceHead)) {
            String msg = MessageFormat.format("业务单号：{0}的业务表头数据不存在", businessId);
            log.error(msg);
            throw new ServiceException(msg);
        }

        String invoiceResult = acrcManualInvoiceHead.getInvoiceResult();
        if(StringUtils.isEmpty(invoiceResult)){
            String msg = MessageFormat.format("业务单号：{0}的开票结果为空,请确认是否提交金税开票", businessId);
            log.error(msg);
            throw new ServiceException(msg);
        }


        if (!invoiceResult.startsWith(CommonConstants.SUCCESS)) {
            String msg = MessageFormat.format("业务单号：{0}提交金税开票失败{1}", businessId, acrcManualInvoiceHead.getInvoiceResult());
            log.error(msg);
            throw new ServiceException(msg);
        }
        return true;
    }

    @Override
    public boolean submitToInvoice(ManualInvoiceSubmitDTO submitDTO) {
        if(ObjectUtil.isEmpty(submitDTO) || StringUtils.isEmpty(submitDTO.getBusinessId())
                || CollUtil.isEmpty(submitDTO.getSapList()) || CollUtil.isEmpty(submitDTO.getMktList())){
            return false;
        }

        String businessId = submitDTO.getBusinessId();
        List<AcrcFormSapData> sapList = submitDTO.getSapList();
        List<AcrcFormMarketData> mktList = submitDTO.getMktList();
        AcrcManualInvoiceHead head = this.lambdaQuery().eq(AcrcManualInvoiceHead::getBusinessId, businessId).one();
        if (Objects.isNull(head)) {
            return false;
        }

        //获取开票金额和结算金额
        String balanceCompareAmountType = getBalanceCompareAmountType(head);
        if (CollUtil.isNotEmpty(mktList)) {
            head.setSettleAmount(NumberUtil.nullToZero(BatchFormUtils.getAcctAmt(balanceCompareAmountType, mktList)).toString());
        }
        if (CollUtil.isNotEmpty(sapList)) {
            head.setInvoiceAmount(NumberUtil.nullToZero(BatchFormUtils.getInvoiceAmt(balanceCompareAmountType, sapList)).toString());
        }

        //1、先覆盖数据，只保存勾选的，即前端传入的数据（事务内）
        if (!SpringUtils.getAopProxy(this).saveManualInvoiceSubmitData(head, sapList, mktList)) {
            return false;
        }

        //2、提交开票（事务外，避免外部接口导致长事务）
        List<Long> sapIds = sapList.stream().map(AcrcFormSapData::getId).toList();
        List<Long> mktIds = mktList.stream().map(AcrcFormMarketData::getId).toList();
        IAcrcSapWsService sapWsService = SpringUtils.getBean(IAcrcSapWsService.class);
        return sapWsService.submitToInvoiceForManualInvoice(businessId, sapIds, mktIds);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveManualInvoiceSubmitData(AcrcManualInvoiceHead head, List<AcrcFormSapData> sapList, List<AcrcFormMarketData> mktList) {
        Long headId = head.getId();
        acrcManualInvoiceSapDataService.remove(new LambdaQueryWrapper<AcrcManualInvoiceSapData>().eq(AcrcManualInvoiceSapData::getHeadId, headId));
        acrcManualInvoiceMarketDataService.remove(new LambdaQueryWrapper<AcrcManualInvoiceMarketData>().eq(AcrcManualInvoiceMarketData::getHeadId, headId));

        List<AcrcManualInvoiceSapData> sapDataList = new ArrayList<>();
        for (AcrcFormSapData data : sapList){
            AcrcManualInvoiceSapData sapData = new AcrcManualInvoiceSapData();
            BeanUtils.copyProperties(data, sapData);
            sapData.setHeadId(headId);
            sapData.setSapId(data.getId());
            sapDataList.add(sapData);
        }
        List<AcrcManualInvoiceMarketData> mktDataList = new ArrayList<>();
        for (AcrcFormMarketData data : mktList){
            AcrcManualInvoiceMarketData mktData = new AcrcManualInvoiceMarketData();
            BeanUtils.copyProperties(data, mktData);
            mktData.setHeadId(headId);
            mktData.setMktId(data.getId());
            mktDataList.add(mktData);
        }

        boolean rs = super.updateById(head);
        boolean rs1 = acrcManualInvoiceSapDataService.saveOrUpdateBatch(sapDataList);
        boolean rs2 = acrcManualInvoiceMarketDataService.saveOrUpdateBatch(mktDataList);
        return rs && rs1 && rs2;
    }

    /**
     * @MethodName: getHqMidClassMap
     * @Description: 获取红旗物料中类配置表
     * @Author: yangmingrui
     * @Date: 2026/2/2 13:30
     * @param: currentInvoiceDataScope
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    private Map<String, String> getHqMidClassMap(String currentInvoiceDataScope){
        if(StringUtils.isEmpty(currentInvoiceDataScope)){
            return Collections.emptyMap();
        }

        List<AcrcManualInvoiceHongqiConfig> cfgList = acrcManualInvoiceHongqiConfigService.list(
                new LambdaQueryWrapper<AcrcManualInvoiceHongqiConfig>()
                        .eq(AcrcManualInvoiceHongqiConfig::getType, currentInvoiceDataScope)
                        .select(AcrcManualInvoiceHongqiConfig::getMidClass)
        );
        if(CollUtil.isEmpty(cfgList)){
            return Collections.emptyMap();
        }

        Map<String, String> midClassMap = new HashMap<>();
        for (AcrcManualInvoiceHongqiConfig cfg : cfgList) {
            String midClass = cfg.getMidClass();
            if (StringUtils.isNotBlank(midClass)) {
                // 使用StringUtils.split避免空值，并去除空格
                String[] items = StringUtils.split(midClass, ',');
                for (String item : items) {
                    String trimmedItem = item.trim();
                    if (!trimmedItem.isEmpty()) {
                        midClassMap.put(trimmedItem, trimmedItem);
                    }
                }
            }
        }

        return midClassMap;
    }

    private String getBalanceCompareAmountType(AcrcManualInvoiceHead acrcManualInvoiceHead){
        if (Objects.isNull(acrcManualInvoiceHead)) {
            return StringUtils.EMPTY;
        }
        String salesOrg = acrcManualInvoiceHead.getSalesOrg();
        String bu = acrcManualInvoiceHead.getBu();
        String customer = acrcManualInvoiceHead.getCustomer();
        List<AcrcFormRuleBasis> list = acrcFormRuleBasisService.list(
                new LambdaQueryWrapper<AcrcFormRuleBasis>()
                        .eq(AcrcFormRuleBasis::getSalesOrg, salesOrg)
                        .eq(StringUtils.isNotEmpty(bu), AcrcFormRuleBasis::getBu, bu)
                        .eq(AcrcFormRuleBasis::getCustomer, customer)
                        .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A));
        if (CollUtil.isEmpty(list)) {
            return StringUtils.EMPTY;
        }
        return list.getFirst().getBalanceCompareAmountType();
    }
}

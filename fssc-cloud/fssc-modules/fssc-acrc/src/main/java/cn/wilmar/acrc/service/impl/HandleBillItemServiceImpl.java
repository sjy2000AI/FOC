package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcMuleRequestUriConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.constant.SpreadConstant;
import cn.wilmar.acrc.constant.VoucherConstant;
import cn.wilmar.acrc.domain.AcrcFormContractDeductDetail;
import cn.wilmar.acrc.domain.CfgDeductionTypeCauseRelation;
import cn.wilmar.acrc.domain.CfgDiscountFeeMapping;
import cn.wilmar.acrc.domain.CfgDiscountTypeMode;
import cn.wilmar.acrc.domain.CfgLoanBusinessReason;
import cn.wilmar.acrc.domain.CfgMatchContractTerm;
import cn.wilmar.acrc.domain.CreateCcostInput;
import cn.wilmar.acrc.domain.CreateCcostInputDetail;
import cn.wilmar.acrc.domain.DiffFormAccountItem;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.DiffFormBillMrtl;
import cn.wilmar.acrc.domain.DiffFormBillReimbRelation;
import cn.wilmar.acrc.domain.DiffFormReductionDetail;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.vo.ContractTermFilterVO;
import cn.wilmar.acrc.domain.vo.DiffBillVo;
import cn.wilmar.acrc.domain.vo.DiffFormReductionVO;
import cn.wilmar.acrc.domain.vo.Fssc2ProcessFormDetail;
import cn.wilmar.acrc.domain.vo.Fssc2ProcessFormHead;
import cn.wilmar.acrc.domain.vo.Fssc2ProcessFormHeadEx;
import cn.wilmar.acrc.domain.vo.Fssc2ProcessFormVO;
import cn.wilmar.acrc.domain.vo.Fssc2ProcessMeHead;
import cn.wilmar.acrc.domain.vo.Fssc2ProcessPayment;
import cn.wilmar.acrc.domain.vo.HandleReductionDiffVO;
import cn.wilmar.acrc.domain.vo.ReimburseDataVO;
import cn.wilmar.acrc.domain.vo.TBpmContractTermFormVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.rabbitmq.AdjustContractDeductProducer;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.DictUtil;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import cn.wilmar.common.rabbitmq.config.RabbitmqAdjustContractDeductConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.file.api.domain.FileFormInfo;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.voucher.api.RemoteVoucherService;
import cn.wilmar.voucher.api.domain.BussDataBase;
import cn.wilmar.voucher.api.domain.BussOperatorDto;
import cn.wilmar.voucher.api.domain.PushBussSysDataDto;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.*;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.EncryptUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import com.ruoyi.system.api.domain.SapIdocStatusData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Description: 票折流程处理实现类
 * @Author: xinpu
 * @Date: 2024-12-11 8:34
 * @Version: v1.0
 **/
@Service
@Slf4j
public class HandleBillItemServiceImpl implements IHandleBillItemService {

    private final ICommCcpHeadService headService;
    private final IDiffFormBatchHeadService diffFormBatchHeadService;
    private final IAcrcFormItemProcessService itemProcessService;
    private final IProcessService processService;
    private final IDiffFormBillItemService diffFormBillItemService;
    private final IDiffFormBillActService diffFormBillActService;
    private final IAcrcFormRuleService ruleService;
    private final IHandleBillAutoMrtlService autoMrtlService;
    private final IFssc2Service fssc2Service;
    private final IDiffFormReductionService diffFormReductionService;
    private final RedisService redisService;
    private final HttpMuleService httpMuleService;
    private final IDiffFormAccountItemService diffFormAccountItemService;
    private final IDiffFormBillMrtlService billMrtlService;
    private final ICfgDiscountFeeMappingService feeMappingService;
    private final ICfgMatchContractTermService matchContractTermService;
    private final IDiffFormReductionDetailService diffFormReductionDetailService;
    private final IDiffFormBillReimbRelationService reimbRelationService;
    private final ICfgDiscountTypeModeService cfgDiscountTypeModeService;
    private final IAcrcFormSapDataService sapDataService;
    private final ICfgDeductionTypeCauseRelationService deductionTypeCauseRelationService;
    private final RemoteVoucherService remoteVoucherService;
    private final IAcrcFormContractDeductDetailService deductDetailService;
    private final AdjustContractDeductProducer adjustContractDeductProducer;
    private final IDiffFormLoanService loanService;
    private final IAcrcSapWsService sapWsService;
    private final IAcrcMdmService acrcMdmService;

    @Value("${epm.secret.epmEncryptKey}")
    private String epmEncryptKey;

    @Autowired
    public HandleBillItemServiceImpl(ICommCcpHeadService headService,
                                     IDiffFormBatchHeadService diffFormBatchHeadService,
                                     IAcrcFormItemProcessService itemProcessService,
                                     IProcessService processService,
                                     IDiffFormBillItemService diffFormBillItemService,
                                     IDiffFormBillActService diffFormBillActService,
                                     IAcrcFormRuleService ruleService,
                                     IHandleBillAutoMrtlService autoMrtlService,
                                     IFssc2Service fssc2Service,
                                     IDiffFormReductionService diffFormReductionService,
                                     RedisService redisService,
                                     HttpMuleService httpMuleService,
                                     IDiffFormAccountItemService diffFormAccountItemService,
                                     IDiffFormBillMrtlService billMrtlService,
                                     ICfgDiscountFeeMappingService feeMappingService,
                                     ICfgMatchContractTermService matchContractTermService,
                                     IDiffFormReductionDetailService diffFormReductionDetailService,
                                     IDiffFormBillReimbRelationService reimbRelationService,
                                     ICfgDiscountTypeModeService cfgDiscountTypeModeService,
                                     IAcrcFormSapDataService sapDataService,
                                     ICfgDeductionTypeCauseRelationService deductionTypeCauseRelationService,
                                     RemoteVoucherService remoteVoucherService,
                                     IAcrcFormContractDeductDetailService deductDetailService,
                                     AdjustContractDeductProducer adjustContractDeductProducer,
                                     IDiffFormLoanService loanService,
                                     IAcrcSapWsService sapWsService,
                                     IAcrcMdmService acrcMdmService) {
        this.headService = headService;
        this.diffFormBatchHeadService = diffFormBatchHeadService;
        this.itemProcessService = itemProcessService;
        this.processService = processService;
        this.diffFormBillItemService = diffFormBillItemService;
        this.diffFormBillActService = diffFormBillActService;
        this.ruleService = ruleService;
        this.autoMrtlService = autoMrtlService;
        this.fssc2Service = fssc2Service;
        this.diffFormReductionService = diffFormReductionService;
        this.redisService = redisService;
        this.httpMuleService = httpMuleService;
        this.diffFormAccountItemService = diffFormAccountItemService;
        this.billMrtlService = billMrtlService;
        this.feeMappingService = feeMappingService;
        this.matchContractTermService = matchContractTermService;
        this.diffFormReductionDetailService = diffFormReductionDetailService;
        this.reimbRelationService = reimbRelationService;
        this.cfgDiscountTypeModeService = cfgDiscountTypeModeService;
        this.sapDataService = sapDataService;
        this.deductionTypeCauseRelationService = deductionTypeCauseRelationService;
        this.remoteVoucherService = remoteVoucherService;
        this.deductDetailService = deductDetailService;
        this.adjustContractDeductProducer = adjustContractDeductProducer;
        this.loanService = loanService;
        this.sapWsService = sapWsService;
        this.acrcMdmService = acrcMdmService;
    }

    @Override
    public Map<String, List<DicDataDto>> pageInitData() {
        // 取字典码：扣款类型，差异承担方，是否卖场一次性扣除
        return DictUtil.getDicData(
                DiscountConstant.DEDUCTION_TYPE,
                DiscountConstant.AR05_DIFF_BEARER,
                DictConstant.ACRC_YES_NO,
                DiscountConstant.AR05_HANDE_MODE,
                DiscountConstant.CAUSE_CATEGORY);
    }

    @Slave
    @Override
    public Map<String, List<DicDataDto>> triggerDiffInitData(DiffFormBillItem item) {
        Map<String, List<DicDataDto>> output = new HashMap<>();
        String deductionType = item.getDeductionType();
        boolean hasDeductionType = StringUtils.isNotEmpty(deductionType);

        Map<String, Map<String, String>> dictMap = DictUtil.getDictDataMap(true,
                DiscountConstant.AR05_HANDE_MODE,
                DiscountConstant.CAUSE_CATEGORY);
        Map<String, String> hmMap = dictMap.get(StringUtils.toCamelCase(DiscountConstant.AR05_HANDE_MODE));
        Map<String, String> ccMap = dictMap.get(StringUtils.toCamelCase(DiscountConstant.CAUSE_CATEGORY));

        // 处理方式
        List<CfgDiscountTypeMode> typeModeList = cfgDiscountTypeModeService.list(
                new QueryWrapper<CfgDiscountTypeMode>()
                        .select("distinct discount_mode_code")
                        .lambda()
                        .eq(CfgDiscountTypeMode::getProcType, AcrcProcTypeEnum.AR05.getProcType())
                        .eq(hasDeductionType, CfgDiscountTypeMode::getDeductionTypeCode, deductionType)
        );

        if (CollUtil.isNotEmpty(typeModeList)) {
            List<DicDataDto> hmList = typeModeList.stream()
                    .map(typeMode -> new DicDataDto(typeMode.getId(), hmMap.get(typeMode.getDiscountModeCode()), typeMode.getDiscountModeCode()))
                    .collect(Collectors.toList());
            output.put(StringUtils.toCamelCase(DiscountConstant.AR05_HANDE_MODE), hmList);
        }

        // 原因分类
        List<CfgDeductionTypeCauseRelation> causeRelationList = deductionTypeCauseRelationService.list(
                new QueryWrapper<CfgDeductionTypeCauseRelation>()
                        .select("distinct cause_category_code")
                        .lambda()
                        .eq(CfgDeductionTypeCauseRelation::getProcType, AcrcProcTypeEnum.AR05.getProcType())
                        .eq(hasDeductionType, CfgDeductionTypeCauseRelation::getDeductionTypeCode, deductionType)
        );

        if (CollUtil.isNotEmpty(causeRelationList)) {
            List<DicDataDto> ccList = causeRelationList.stream()
                    .map(causeRelation -> new DicDataDto(causeRelation.getId(), ccMap.get(causeRelation.getCauseCategoryCode()), causeRelation.getCauseCategoryCode()))
                    .collect(Collectors.toList());
            output.put(StringUtils.toCamelCase(DiscountConstant.CAUSE_CATEGORY), ccList);
        }

        return output;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createForm(DiffBillVo data) {
        try {
            // 根据开票对账规则判断是否前置流程
            CommCcpHead head = data.getHead();
            List<AcrcFormItemProcess> itemProcesslist = data.getItemProcesslist();
            DiffFormBatchHead formBatchHead = data.getFormBatchHead();
            List<DiffFormBillItem> items = data.getItems();
            // 根据销售组织，事业部，客户编码查询对账规则
            AcrcRuleForm acrcRuleForm = ruleService.queryRuleFormByBusKey(head.getSalesOrg(), head.getBu(), head.getCustomer());
            // 处理对账规则相关：是否前置流程，业务员
            if (ObjectUtil.isNotNull(acrcRuleForm)) {
                // 票折费用分摊要求配置ID
                formBatchHead.setBillDiscountShare(acrcRuleForm.getBillDiscountShare());
                // 是否前置流程
                head.setAdvance(acrcRuleForm.getPreInvoice());
                formBatchHead.setAdvance(acrcRuleForm.getPreInvoice());
                formBatchHead.setCostCenter(acrcRuleForm.getCostCenter());
                formBatchHead.setCostCenterTxt(acrcRuleForm.getCostCenterTxt());
                // 赋值业务表头数据的业务员
                List<AcrcFormRuleContactsDTO> salesMan = ruleService.querySalesMan(head.getSalesOrg(), head.getBu(), head.getCustomer());
                if (CollUtil.isNotEmpty(salesMan)) {
                    formBatchHead.setSaleEmployees(salesMan.getFirst().getContactsEmpId());
                }
            }
            // 判断是否存在业务员
            String saleEmployees = formBatchHead.getSaleEmployees();
            if (StringUtils.isEmpty(saleEmployees)) {
                log.error("根据对账规则单号：{}没有找到业务员", acrcRuleForm.getBusinessId());
                return false;
            } else {
                // 表头赋值业务员
                head.setSaleEmployees(saleEmployees);
            }
            // 赋值流程类型和业务类型
            head.setProcType(AcrcProcTypeEnum.AR05.getProcType());
            head.setProcTypeTxt(AcrcProcTypeEnum.AR05.getProcTypeDesc());
            if (SpreadConstant.ADVANCE_FLAG == head.getAdvance()) {
                // 前置流程
                head.setBusinessType(AcrcProcTypeEnum.AR0501.getProcType());
                head.setBusinessTypeTxt(AcrcProcTypeEnum.AR0501.getProcTypeDesc());
            } else {
                // 正常流程
                head.setBusinessType(AcrcProcTypeEnum.AR0502.getProcType());
                head.setBusinessTypeTxt(AcrcProcTypeEnum.AR0502.getProcTypeDesc());
            }
            // 根据销售组织对应的公司编码，流程类型编码获取业务单号
            final String businessId = processService.generateBusinessId(head);
            // 补齐表头数据：待补齐字段：公司性质（1营销公司），HR组织编码，HR组织描述，集团，系统，客户组3编码，销售区域信息
            headService.completeHead(head);

            // 赋值业务单号
            itemProcesslist.forEach(item -> {
                item.setBusinessId(businessId);
                item.setProcType(head.getProcType());
            });

            // 差异数据处理
            // 实扣金额合计（折后含税金额）
            BigDecimal billTotalBuckleAmount = BigDecimal.ZERO;
            // 实扣金额合计（折后未税金额）
            BigDecimal billTotalBuckleAmountNoTax = BigDecimal.ZERO;
            // 实扣金额合计（对账比较金额）
            BigDecimal billTotalBuckleBatch = BigDecimal.ZERO;
            for (int i = 0; i < items.size(); i++) {
                DiffFormBillItem item = items.get(i);
                item.setBusinessId(businessId);
                item.setItemIndex(new BigDecimal(i + 1));
                // 数据处理类型：1-待确认和0-已取消
                item.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM);
                // 税率=费用税率
                item.setTax(item.getCostTax());
                // 实扣金额合计（折后含税金额）
                billTotalBuckleAmount = billTotalBuckleAmount.add(NumberUtil.nullToZero(item.getBuckleAmount()));
                // 实扣金额合计（折后未税金额）
                billTotalBuckleAmountNoTax = billTotalBuckleAmountNoTax.add(NumberUtil.nullToZero(item.getBuckleAmountNoTax()));
                // 实扣金额合计（对账比较金额）
                billTotalBuckleBatch = billTotalBuckleBatch.add(NumberUtil.nullToZero(item.getBatchAmount()));
            }
            // 赋值业务表头数据：业务单号，客户组3和客户小类，实扣金额合计（折后含税金额），实扣金额合计（对账比较金额）
            formBatchHead.setBusinessId(businessId);
            formBatchHead.setKvgr3(head.getKvgr3());
            formBatchHead.setZkhxldm(head.getZkhxldm());
            formBatchHead.setBillTotalBuckleAmount(billTotalBuckleAmount);
            formBatchHead.setBillTotalBuckleBatch(billTotalBuckleBatch);
            formBatchHead.setTotalBuckleAmountNoTax(billTotalBuckleAmountNoTax);

            //自动处理业务原因和合同数据
            fillContractInfo(formBatchHead, items);
            handleDefaultOrderReason(formBatchHead.getDisplayDiscount(), items);

            // 执行入库
            boolean isSaveHead = headService.completeAndSaveHead(head);
            boolean isSaveItemProcessList = itemProcessService.saveBatch(itemProcesslist);
            boolean isSaveBatchHead = diffFormBatchHeadService.save(formBatchHead);
            IHandleBillItemService service = (IHandleBillItemService) AopContext.currentProxy();
            boolean isSaveItem = service.saveOrUpdateItemData(businessId, TicketDiscountUtils.changeToValidList(items));
            // 生成借贷项数据，统一由等待节点触发
            if (isSaveHead && isSaveItemProcessList && isSaveBatchHead && isSaveItem) {
                // 发起流程
                List<String> approvers = new ArrayList<>();
                approvers.add(saleEmployees);
                //saveOrUpdateItemData中会更新oa字段
                formBatchHead = diffFormBatchHeadService.searchBatchHeadFromMaster(businessId);
                head.setDiffFormBatchHead(formBatchHead);
                return processService.startProc(head, approvers);
            } else {
                // 标记事务为回滚
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return false;
            }
        } catch (Exception e) {
            // 标记事务为回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw e;
        }
    }

    /**
     * @MethodName: fillContractInfo
     * @Description: 完善合同相关信息
     * @Author: yangmingrui
     * @Date: 2025/8/25 14:31
     * @param: formBatchHead
     * @param: items
     */
    private void fillContractInfo(DiffFormBatchHead formBatchHead, List<DiffFormBillItem> items){
        /*
         * 3、根据费用映射表自动带出是否合同内费用，费用投入小类，厂编，合同费用名称（配置表合同条款内容），不在映射表中的费用是否合同内费用、费用投入小类为空，人工编辑;
         * 4、是否建立映射选择”是“，可将账单扣费名称与合同费用名称或费用投入小类的映射关系加入到映射表中;
         * 5、根据合同条款匹配基本逻辑（销售组织+系统+账单扣费名称+合同扣费区间）及匹配逻辑配置表匹配合同条款：
         * ①根据票折流程中销售组织+系统在合同条款报表中找相同销售组织+系统的数据
         * ②账单扣费名称或映射的费用名称与合同条款内容一致
         * ③合同条款的生效日期和结束时间完全覆盖合同费用区间：生效日期≤合同费用区间开始日期，结束时间≥合同费用区间截止日期
         * 5.1若匹配到唯一合同条款，则自动带出该合同条款的合同条款编号（后台记录key值：合同条款编号+合同条款附加编号+内部审批单号）
         * 5.2若不能匹配到合同条款或者匹配到2个及以上合同条款，则不自动带出合同条款，需人工选择
         */

        String vkorg = formBatchHead.getSalesOrg();
        String kdgrp = formBatchHead.getSys();
        String cust = formBatchHead.getCust();
        String bu = formBatchHead.getBu();

        //查询费用映射表
        CfgDiscountFeeMapping filter = new CfgDiscountFeeMapping();
        filter.setVkorg(vkorg);
        filter.setKdgrp(kdgrp);
        filter.setDeductionMethod(DiscountConstant.DEDUCTION_METHOD_PZ);
        List<CfgDiscountFeeMapping> feeMappingList = feeMappingService.queryBillFeeMapping(filter);

        //匹配维度
        String mtchDimension=null;
        //合同条款匹配配置表
        CfgMatchContractTerm cfgMatchFilter = new CfgMatchContractTerm();
        cfgMatchFilter.setVkorg(vkorg);
        cfgMatchFilter.setKdgrp(kdgrp);
        List<CfgMatchContractTerm> cfgMtchContrList = matchContractTermService.queryMtchContract(cfgMatchFilter);
        if(CollUtil.isNotEmpty(cfgMtchContrList)){
            mtchDimension = cfgMtchContrList.getFirst().getMatchDimension();
        }

        //2.0合同条款清单
        List<ContractTermDetailDTO> contractTermList=null;
        //查询2.0合同条款
        ContractTermFilterVO contractFilter = new ContractTermFilterVO();
        contractFilter.setVkorg(vkorg);
        contractFilter.setSys(kdgrp);
        //票折查询合同费用查扣款方式是票扣的
        contractFilter.setDeductType(DiscountConstant.DEDUCTION_TYPE_TICKET);
        contractTermList = fssc2Service.queryContractTermDetail(contractFilter);

        //物料抬头信息
        List<String> wllist = items.stream().map(DiffFormBillItem::getMrtl).distinct().toList();
        Map<String, MdmSapMaterialHead> MatHeadMap = BatchFormUtils.getMatHeadMap(wllist);
        
        //合同条款计提信息
        List<ContractTermItemDTO> accrueList = fssc2Service.queryContractAccrueInfo(vkorg, cust, null);
        Map<String, List<ContractTermItemDTO>> accrueMap = new HashMap<>();
        if(ObjectUtil.isNotEmpty(accrueList)){
            accrueMap = accrueList.stream().collect(
                    Collectors.groupingBy(obj -> String.join(AcrcConstant.STR_CONNECTOR,
                            obj.getContractTermsId(),
                            obj.getContractTermsSubId(),
                            obj.getOrderid())));
        }
        //行项目处理
        if (CollUtil.isNotEmpty(feeMappingList)) {
            Map<String, List<CfgDiscountFeeMapping>> feeMap = feeMappingList.stream().collect(Collectors.groupingBy(CfgDiscountFeeMapping::getExpenseName));
            Map<String, BigDecimal> deductMap = TicketDiscountUtils.getDeductionRecords(formBatchHead);
            for (DiffFormBillItem item : items) {
                String mrtl = item.getMrtl();
                MdmSapMaterialHead matHead = null != MatHeadMap.get(mrtl) ? MatHeadMap.get(mrtl) : new MdmSapMaterialHead();
                List<CfgDiscountFeeMapping> mappingList = feeMap.get(item.getExpenseName());
                if (CollUtil.isNotEmpty(mappingList)) {
                    item.setCostSubType(String.join(",", mappingList.stream().map(
                            CfgDiscountFeeMapping::getInvestSubCategory).filter(StringUtils::isNotEmpty).distinct().toList()));
                    item.setContractTermsType(String.join(",", mappingList.stream().map(
                            CfgDiscountFeeMapping::getContractTermsType).filter(StringUtils::isNotEmpty).distinct().toList()));
                    item.setCscode(null);
                    item.setBrand(matHead.getPinpa());
                    item.setMrtlMidClss(matHead.getXilei());
                    //进一步，根据匹配合同条款配置表匹配合同条款,自动赋值
                    ContractTermDetailDTO contractTerm = TicketDiscountUtils.getMtchedContractTerm(
                            mtchDimension, item, contractTermList);
                    if (ObjectUtil.isNotNull(contractTerm)) {
                        item.setContractTermsId(contractTerm.getContractTermsId());
                        item.setContractTermsSubId(contractTerm.getContractTermsSubId());
                        item.setOrderId(contractTerm.getOrderid());
                        item.setContractTermsType(contractTerm.getContractTermsType());
                        item.setContractId(contractTerm.getContractId());
                        item.setContractTermsTxt(contractTerm.getContractTermsTxt());
                        item.setContractCostType(contractTerm.getCostType());
                        if(AcrcRuleConstant.KPDZ_YES.equals(contractTerm.getRebateNeedConfirm())){
                            item.setRebateNeedConfirm(CommonConstants.YES_FLAG);
                        }else if(AcrcRuleConstant.KPDZ_NO.equals(contractTerm.getRebateNeedConfirm())){
                            item.setRebateNeedConfirm(CommonConstants.NO_FLAG);
                        }
                        item.setCostCategory(contractTerm.getCostCategory());
                        item.setContractAppYear(contractTerm.getAppyear());
                        item.setSimplify(contractTerm.getSimplify());
                        //设置返利信息，可扣金额等
                        if (!StringUtils.equals(CommonConstants.YES_FLAG, item.getRebateNeedConfirm())) {
                            TicketDiscountUtils.setRebateInfo(item, contractTerm, accrueMap, deductMap);
                            //每一行都需要加入已扣map
                            String deductKey = String.join(AcrcConstant.STR_CONNECTOR, item.getContractTermsId(),
                                    item.getContractTermsSubId(), item.getOrderId());
                            BigDecimal deductAmount = NumberUtil.nullToZero(item.getBuckleAmount()).multiply(new BigDecimal("-1"));
                            if(!deductMap.containsKey(deductKey)){
                                deductMap.put(deductKey, deductAmount);
                            }else{
                                deductMap.put(deductKey, NumberUtil.nullToZero(deductMap.get(deductKey)).add(deductAmount));
                            }
                        }
                    }
                }
                /*
                 * 设置是否否通费用标识
                 * 3.1 映射到合同费用名称，是否合同内费用为是
                 * 3.2 未映射到合同费用名称，映射到费用投入小类，是否合同内费用为否
                 * 3.3未映射到合同费用名称和费用投入小类，是否合同内费用不自动带出，为空值
                 */
                String contractTermType = item.getContractTermsType();
                String costSubType = item.getCostSubType();
                Integer contractFeeFlag = null;
                if(StringUtils.isNotEmpty(contractTermType)) {
                    contractFeeFlag = 1;
                }
                if(StringUtils.isEmpty(contractTermType) && StringUtils.isNotEmpty(costSubType)){
                    contractFeeFlag = 0;
                }
                item.setContractFeeFlag(contractFeeFlag);
                TicketDiscountUtils.judgeOverDeductibleFlag(item);
            }
        }
    }

    /**
     * @MethodName: handleDefaultOrderReason
     * @Description: 处理默认订单原因及业务原因
     * @Author: yangmingrui
     * @Date: 2025/9/10 16:54
     * @param: displayDiscount
     * @param: billItemList
     */
    private void handleDefaultOrderReason(Integer displayDiscountFlag, List<DiffFormBillItem> billItemList){
        /*
         * 订单原因处理逻辑：
         * 8.1是否合同内费用为是且关联的合同条款费用类型为返利费用时，订单原因自动带出950/974，业务原因自动带出YW0021/YW0036
         * 8.2是否合同内费用为是且关联的合同条款费用类型为直销费用时，订单原因自动带出960/975，业务原因自动带出YW0032/YW0037
         * 8.3是否合同内费用为否，是否错扣为非错扣，订单原因自动带出960/975，业务原因自动带出YW0032/YW0037
         * 8.4是否合同内费用为否，是否错扣为错扣、暂扣款，订单原因自动带出977/978，业务原因自动带出YW0059
         * 8.5以上两个选项具体怎么带出：发票折扣显示不显示根据客户结算规则流程中维护的发票折扣是否显示判断
         * 订单原因：
         * 960直销卖场费折扣-发票折扣不显示	950促销奖励-发票折扣不显示	977错扣/多扣费用-发票折扣不显示
         * 975直销卖场费折扣-发票折扣显示	974促销奖励-发票折扣显示	978错扣/多扣费用-发票折扣显示
         * 业务原因：
         * YW0032从订单中票折的除返利外的卖场费用-发票折扣不显示   YW0021与返利相关的借贷项-发票折扣不显示   YW0059客户错扣/多扣费用
         * YW0037从订单中票折的除返利外的卖场费用-发票折扣显示     YW0036与返利相关的借贷项-发票折扣显示
         */
        for(DiffFormBillItem billItem : billItemList){
            if (billItem.getContractFeeFlag() == null) {
                continue;
            }
            // 是否合同内费用
            boolean isContractFee = NumberUtil.nullToZero(billItem.getContractFeeFlag()) == 1;
            //费用类型:01-返利费用;02-直销费用;03-营销费用
            String costCategory = StringUtils.isEmpty(billItem.getCostCategory()) ? StringUtils.EMPTY : billItem.getCostCategory();
            //发票折扣是否显示
            boolean displayDiscount = 1 == NumberUtil.nullToZero(displayDiscountFlag);
            //扣款类型(01:错扣；03:暂扣款；99:非错扣)
            String deductionTypeCode = StringUtils.isEmpty(billItem.getDeductionType()) ? StringUtils.EMPTY : billItem.getDeductionType();

            // 根据业务规则确定目标订单原因
            String targetOrderReason = isContractFee
                    ? switch (costCategory) {
                //返利费用
                case "01" -> displayDiscount ? "974" : "950";
                //直销费用
                case "02" -> displayDiscount ? "975" : "960";
                default -> StringUtils.EMPTY;
            }
                    : switch (deductionTypeCode) {
                //非错扣
                case DiscountConstant.DEDUCTION_TYPE_PROPER_DEDUCTION -> displayDiscount ? "975" : "960";
                //错扣、暂扣款
                case DiscountConstant.DEDUCTION_TYPE_INCORRECT_DEDUCTION,
                     DiscountConstant.DEDUCTION_TYPE_WITHHELD -> displayDiscount ? "978" : "977";
                default -> StringUtils.EMPTY;
            };
            billItem.setOrderReason(targetOrderReason);

            // 根据业务规则确定目标订单原因
            String targetBizReason = isContractFee
                    ? switch (costCategory) {
                //返利费用
                case "01" -> displayDiscount ? "YW0036" : "YW0021";
                //直销费用
                case "02" -> displayDiscount ? "YW0037" : "YW0032";
                default -> StringUtils.EMPTY;
            }
                    : switch (deductionTypeCode) {
                //非错扣
                case DiscountConstant.DEDUCTION_TYPE_PROPER_DEDUCTION -> displayDiscount ? "YW0037" : "YW0032";
                //错扣、暂扣款
                case DiscountConstant.DEDUCTION_TYPE_INCORRECT_DEDUCTION,
                     DiscountConstant.DEDUCTION_TYPE_WITHHELD -> "YW0059";
                default -> StringUtils.EMPTY;
            };
            billItem.setBusiReason(targetBizReason);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteSplitItem(Long[] ids) {
        List<Long> idList = Arrays.stream(ids).toList();
        // 判断是否都为拆分行
        List<DiffFormBillItem> checkList = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .select(DiffFormBillItem::getItemIndex)
                .and(wrapper -> ListUtil.partition(idList, 1000)
                        .forEach(subList -> wrapper.or().in(DiffFormBillItem::getId, subList)))
                .isNull(DiffFormBillItem::getSplitOriginalIndex));
        if (CollUtil.isNotEmpty(checkList)) {
            throw new ServiceException(MessageFormat.format("序号：{0}为非拆分行，不允许删除，请重新选择！",
                    String.join(AcrcRuleConstant.DELIMITER_CN, checkList.stream().map(item -> item.getItemIndex().toPlainString()).toList())));
        }

        String businessId = null;
        List<DiffFormBillItem> idItems = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getId, idList.getFirst()));
        if(CollUtil.isNotEmpty(idItems)){
            businessId = idItems.getFirst().getBusinessId();
        }

        // 删除拆分行
        if(diffFormBillItemService.removeByIds(idList)){
            if (StringUtils.isNotEmpty(businessId)) {
                IHandleBillItemService service = (IHandleBillItemService) AopContext.currentProxy();
                service.setBillProcField(businessId, null);
                service.handleDeductRecords(businessId);
            }
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateItemData(String businessId, ValidateList<DiffFormBillItem> items) {
        List<String> diffApproveBidList = items.stream().map(DiffFormBillItem::getDiffApproveBid)
                .filter(StringUtils::isNotEmpty).distinct().toList();
        Map<String, String> diffApproveMap = BatchFormUtils.getProcStatus(diffApproveBidList);
        items.forEach(item -> {
            //保存时，如果存在拆分行，则原始行的差异承担方，错扣类型，处理方式，业务原因，订单原因需要清空
            if(item.isHasSplit()){
                item.setDeductionType(null);
                item.setBear(null);
                item.setBusiReason(null);
                item.setBusiReasonTxt(null);
                item.setOrderReason(null);
                item.setOrderReasonTxt(null);
                item.setRefundType(null);
                item.setContractFeeFlag(null);
                item.setContractTermsId(null);
                item.setContractTermsType(null);
                item.setContractDeductibleAmount(null);
                item.setCostSubType(null);
                item.setMappingFlag(null);
                item.setContractTermsSubId(null);
                item.setOrderId(null);
            }else{
                //如果不是拆分行需要将拆分金额清空
                if (null == item.getSplitOriginalIndex()) {
                    item.setSplitAmount(null);
                }
            }
            String diffApproveStatus = diffApproveMap.getOrDefault(item.getDiffApproveBid(), AcrcConstant.EMPTY_STRING);
            //扣费差异驳回作废后，处理方式未清空
            if(ProcessConstants.Status.CANCELED.getState().equals(diffApproveStatus)){
                item.setRefundType(null);
            }
            BigDecimal splitAmt = NumberUtil.nullToZero(item.getSplitAmount());
            BigDecimal buckleAmt = NumberUtil.nullToZero(item.getBuckleAmount());
            BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
            boolean isResolved = 0 != feeAmt.compareTo(BigDecimal.ZERO) && feeAmt.abs().compareTo(NumberUtil.nullToZero(item.getResolvedAmount()).abs()) <= 0;
            item.setResolvedFlag(isResolved ? 1 : 0);
            item.setResolvedDate(isResolved ? DateUtils.getNowDate() : null);
            if(isResolved){
                item.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
            }

//            //“是否合同内费用”=是，且条款中“费用分类”=01-合约内费用的，处理方式=合同费用（计提）
//            if(1 == NumberUtil.nullToZero(item.getContractFeeFlag())
//                    && StringUtils.equals(DiscountConstant.SIMPLIFY_CONTRACTUAL_COSTS, item.getSimplify())
//                    && StringUtils.isEmpty(item.getRefundType())){
//                item.setRefundType(DiscountConstant.AR05_HANDE_MODE_CONTRACT_FEE);
//            }

//            log.info("保存票折行项目,DiffApproveBid={},diffApproveStatus={},RefundType={}", item.getDiffApproveBid(), diffApproveStatus, item.getRefundType());
            TicketDiscountUtils.judgeOverDeductibleFlag(item);
        });

        diffFormBillItemService.saveOrUpdateBatch(items);
        establishFeeMapping(businessId, items);
        IHandleBillItemService service = (IHandleBillItemService) AopContext.currentProxy();
        service.setBillProcField(businessId, null);
        service.handleDeductRecords(businessId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleItemCancel(ValidateList<DiffFormBillItem> data) {

        /*
            1、修改结算：当前行为拆分行时，找到拆分原始行，赋值拆分原始行的差异承担方，错扣类型，处理方式，业务原因，订单原因 = 操作行的相应字段，数据操作类型变更为：已取消，并删除拆分原始行下的所有拆分行。
            2、整单重出：所有待确认数据的差异承担方，错扣类型，处理方式，业务原因，订单原因 = 操作行的相应字段，数据操作类型变更为：已取消，并删除所有拆分行。
         */
        // 数据处理类型：1-待确认和0-已取消
        String businessId = data.getFirst().getBusinessId();
        log.info("取消票折差异数据行项目，单据号:{}", businessId);
        // 判断是修改结算还是重出结算
        List<DiffFormBillItem> reData = data.stream().filter(
                item -> DiscountConstant.AR05_DIFF_BEARER_CUSTOMER_04.equals(item.getBear())).toList();
        //重出结算数据不为空
        log.info("取消票折差异数据行项目，单据号:{},是否存在重出结算数据：{}", businessId, CollUtil.isNotEmpty(reData));
        if (CollUtil.isNotEmpty(reData)) {
            // 整单重出逻辑
            // 取第一个符合条件的数据
            DiffFormBillItem reItem = reData.getFirst();
            // 删除所有拆分行
            diffFormBillItemService.remove(new LambdaQueryWrapper<DiffFormBillItem>()
                    .eq(DiffFormBillItem::getBusinessId, reItem.getBusinessId())
                    .isNotNull(DiffFormBillItem::getSplitOriginalIndex));

            // 更新数据：差异承担方，扣款类型，处理方式 = 操作行的相应字段，数据操作类型变更为：已取消，是否有拆分行=false
            diffFormBillItemService.update(new LambdaUpdateWrapper<DiffFormBillItem>()
                    .eq(DiffFormBillItem::getBusinessId, reItem.getBusinessId())
                    .set(DiffFormBillItem::getBear, reItem.getBear())
                    .set(DiffFormBillItem::getDeductionType, reItem.getDeductionType())
                    .set(DiffFormBillItem::getRefundType, reItem.getRefundType())
                    .set(DiffFormBillItem::getBusiReason, reItem.getBusiReason())
                    .set(DiffFormBillItem::getBusiReasonTxt, reItem.getOrderReasonTxt())
                    .set(DiffFormBillItem::getOrderReason, reItem.getOrderReason())
                    .set(DiffFormBillItem::getOrderReasonTxt, reItem.getOrderReasonTxt())
                    .set(DiffFormBillItem::getDataHandleType, DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CANCEL)
                    .set(DiffFormBillItem::getCancelStatus, DiscountConstant.BILL_ITEM_CANCEL_STATUS_DELETED)
                    .set(DiffFormBillItem::isHasSplit, false)
            );

            // 当人工选择：重出结算时，是否整单重出结算更新：1，并推送OA
            diffFormBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                    .set(DiffFormBatchHead::isResettlementFlag, true)
                    .eq(DiffFormBatchHead::getBusinessId, businessId));
            // 更新流程公共表头
            processService.updateDraft(
                    headService.searchHeadByBusinessId(businessId), ProcessConstants.Status.IN_PROCESS.getState());

        } else {
            // 修改结算逻辑，按拆分原始行的序号分组
            Map<BigDecimal, DiffFormBillItem> handleMap = data.stream()
                    .filter(item -> DiscountConstant.AR05_DIFF_BEARER_CUSTOMER_03.equals(item.getBear()))
                    .collect(Collectors.toMap(
                            item -> item.getSplitOriginalIndex() == null ? item.getItemIndex() : item.getSplitOriginalIndex(),
                            item -> item, (v1, v2) -> v1));
            handleMap.forEach((key, item) -> {
                // 删除拆分行
                diffFormBillItemService.remove(new LambdaQueryWrapper<DiffFormBillItem>()
                        .eq(DiffFormBillItem::getBusinessId, item.getBusinessId())
                        .eq(DiffFormBillItem::getSplitOriginalIndex, key));

                // 更新数据：差异承担方，扣款类型，处理方式 = 操作行的相应字段，数据操作类型变更为：已取消，是否有拆分行=false
                diffFormBillItemService.update(new LambdaUpdateWrapper<DiffFormBillItem>()
                        .eq(DiffFormBillItem::getBusinessId, item.getBusinessId())
                        .eq(DiffFormBillItem::getItemIndex, key)
                        .set(DiffFormBillItem::getBear, item.getBear())
                        .set(DiffFormBillItem::getDeductionType, item.getDeductionType())
                        .set(DiffFormBillItem::getRefundType, item.getRefundType())
                        .set(DiffFormBillItem::getBusiReason, item.getBusiReason())
                        .set(DiffFormBillItem::getBusiReasonTxt, item.getOrderReasonTxt())
                        .set(DiffFormBillItem::getOrderReason, item.getOrderReason())
                        .set(DiffFormBillItem::getOrderReasonTxt, item.getOrderReasonTxt())
                        .set(DiffFormBillItem::getDataHandleType, DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CANCEL)
                        .set(DiffFormBillItem::getCancelStatus, DiscountConstant.BILL_ITEM_CANCEL_STATUS_PENDING_UPDATE)
                        .set(DiffFormBillItem::isHasSplit, false)
                );
            });
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean restoreItemStatus(Long[] ids) {
        List<Long> idList = Arrays.stream(ids).toList();
        // 数据处理类型：1-待确认和0-已取消，是否有拆分行=false
        // 清空差异承担方，错扣类型，处理方式 ，业务原因，订单原因
        diffFormBillItemService.update(new LambdaUpdateWrapper<DiffFormBillItem>()
                .set(DiffFormBillItem::getDataHandleType, DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM)
                .set(DiffFormBillItem::getCancelStatus, null)
                .set(DiffFormBillItem::isHasSplit, false)
                .set(DiffFormBillItem::getBear, null)
                .set(DiffFormBillItem::getDeductionType, null)
                .set(DiffFormBillItem::getRefundType, null)
                .set(DiffFormBillItem::getBusiReason, null)
                .set(DiffFormBillItem::getBusiReasonTxt, null)
                .set(DiffFormBillItem::getOrderReason, null)
                .set(DiffFormBillItem::getOrderReasonTxt, null)
                .in(DiffFormBillItem::getId, idList));

        //重置重出结算标记2025-2-11 18:02:56-ymr
        List<DiffFormBillItem> list = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .in(DiffFormBillItem::getId, idList));
        if (CollUtil.isNotEmpty(list)) {
            String businessId = list.getFirst().getBusinessId();
            DiffFormBatchHead unMtchHead = diffFormBatchHeadService.searchBatchHead(businessId);
            if(ObjectUtil.isNotNull(unMtchHead) && unMtchHead.isResettlementFlag()){
                // 是否整单重出结算更新：0，并推送OA
                diffFormBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                        .set(DiffFormBatchHead::isResettlementFlag, false)
                        .eq(DiffFormBatchHead::getBusinessId, businessId));
                // 更新流程公共表头
                processService.updateDraft(headService.searchHeadByBusinessId(businessId), ProcessConstants.Status.IN_PROCESS.getState());
            }
        }

        return true;
    }


    @Override
    public List<DiffFormBillItem> getItemList(String businessId, int dataHandleType) {
        // 取字典码：差异承担方
        Map<String, String> bearCodeMap = DictUtil.getDictDataMap(true, DiscountConstant.AR05_DIFF_BEARER).get(StringUtils.toCamelCase(DiscountConstant.AR05_DIFF_BEARER));
        if (dataHandleType == DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CANCEL) {
            List<DiffFormBillItem> output = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                    .eq(DiffFormBillItem::getBusinessId, businessId)
                    .eq(DiffFormBillItem::getDataHandleType, dataHandleType)
                    .orderByAsc(DiffFormBillItem::getItemIndex));
            // 赋值差异承担方描述
            output.forEach(item -> item.setBearTxt(bearCodeMap.get(item.getBear())));
            return output;
        }
        // 待确认数据，按拆分原始行(split_original_index is null)分页查询
        List<DiffFormBillItem> output = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId)
                .eq(DiffFormBillItem::getDataHandleType, dataHandleType)
//                .isNull(DiffFormBillItem::getSplitOriginalIndex)
                .orderByAsc(DiffFormBillItem::getItemIndex));
//        if (CollUtil.isNotEmpty(output)) {
//            // 查询拆分数据
//            List<BigDecimal> itemIndexList = output.stream().map(DiffFormBillItem::getItemIndex).toList();
//            // 分页查询，不会超过1000行
//            output.addAll(diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
//                    .eq(DiffFormBillItem::getBusinessId, businessId)
//                    .eq(DiffFormBillItem::getDataHandleType, dataHandleType)
//                    .in(DiffFormBillItem::getSplitOriginalIndex, itemIndexList)));
//            // 排序
//            output.sort(Comparator.comparing(DiffFormBillItem::getItemIndex));
//        }
        // 票折费用与报销单关联关系表
        if (CollUtil.isNotEmpty(output)) {
            List<Long> idList = output.stream()
                    .filter(Objects::nonNull)
                    .map(DiffFormBillItem::getId)
                    .filter(Objects::nonNull)
                    .toList();
            // 报销数据
            List<DiffFormBillReimbRelation> reimbRelationList = reimbRelationService.list(new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                    .eq(DiffFormBillReimbRelation::getBillBusinessId, businessId)
                    .and(o -> ListUtil.partition(idList, 1000)
                            .forEach(subIdList -> o.or().in(DiffFormBillReimbRelation::getBillItemId, subIdList))));
            if (CollUtil.isNotEmpty(reimbRelationList)) {
                // 根据subIdList分组
                Map<Long, List<DiffFormBillReimbRelation>> idMap = reimbRelationList.stream()
                        .collect(Collectors.groupingBy(DiffFormBillReimbRelation::getBillItemId));
                // 拆分原始行的：行项目序号-对象Map
                Map<BigDecimal, Long> splitOldIdMap = new HashMap<>();
                // 拆分行的：原行项目序号-拆分数据Map
                Map<BigDecimal, List<DiffFormBillItem>> itemSplitMap = new HashMap<>();
                output.forEach(item -> { 
                    if (item != null) {
                        if (item.isHasSplit()) {
                            // 拆分原始行，清空epm报销相关字段
                            item.setEpmBusinessId(null);
                            item.setEpmStatus(null);
                            item.setManualReimbFlag(null);
                            // 拆分原始行的itemIndex - id 关系
                            splitOldIdMap.put(item.getItemIndex(), item.getId());
                        } else if (item.getSplitOriginalIndex() != null){
                            itemSplitMap.computeIfAbsent(item.getSplitOriginalIndex(), k -> new ArrayList<>()).add(item);
                        } else {
                            // 无拆分的拆分行
                            List<DiffFormBillReimbRelation> relationList = idMap.get(item.getId());
                            if (CollUtil.isNotEmpty(relationList)) {
                                item.setEpmBusinessId(relationList.stream().map(DiffFormBillReimbRelation::getReimbBusinessId).distinct().collect(Collectors.joining(", ")));
                            }
                        }
                    }
                });
                
                itemSplitMap.forEach((originalIndex, itemList) -> {
                    for (int i = 0; i < itemList.size(); i++) {
                        DiffFormBillItem splitItem = itemList.get(i);
                        if (splitItem != null) {
                            List<String> epmBusinessIdList = new ArrayList<>();
                            if (i == 0) {
                                // 原始行的报销数据
                                // 原始行的id
                                List<DiffFormBillReimbRelation> relationList = idMap.get(splitOldIdMap.get(originalIndex));
                                if (CollUtil.isNotEmpty(relationList)) {
                                    epmBusinessIdList.addAll(relationList.stream().map(DiffFormBillReimbRelation::getReimbBusinessId).toList());
                                    String tempEpmBusinessId = relationList.stream().map(DiffFormBillReimbRelation::getReimbBusinessId)
                                            .distinct().collect(Collectors.joining(", "));
                                    splitItem.setEpmBusinessId(String.join(", ", tempEpmBusinessId, splitItem.getEpmBusinessId()));
                                }
                            }
                            List<DiffFormBillReimbRelation> tempRelationList = idMap.get(splitItem.getId());
                            if (CollUtil.isNotEmpty(tempRelationList)) {
                                epmBusinessIdList.addAll(tempRelationList.stream().map(DiffFormBillReimbRelation::getReimbBusinessId).toList());
                            }
                            if (CollUtil.isNotEmpty(epmBusinessIdList)) {
                                splitItem.setEpmBusinessId(String.join(", ", epmBusinessIdList.stream().distinct().toList()));
                            }
                        }
                    }
                });
            }
        }
        Map<String, Integer> itemFileMap = TicketDiscountUtils.getItemFileMap(businessId);
        // 赋值差异承担方描述
        output.forEach(item -> {
            item.setBearTxt(bearCodeMap.get(item.getBear()));
            item.setSplitAmount(
                    0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(item.getSplitAmount()))
                            ? null : item.getSplitAmount());
            item.setAttachNum(itemFileMap.get(item.getId().toString()));
        });
        return output;
    }

    @Override
    public void confirmDifferencesItemData(String businessId, boolean checkReSettlement) {
        /*
            1、差异承担方
            1.1、若存在差异承担方选择“客户承担-重出结算”（即，在弹框环节触发提交），则直接提交，无需任何提交校验（必填性、状态等）
            2、所有必填字段均已填写，否则报错：序号x，xx字段未填写
            3、更新状态
            3.1、若已取消页签有数据，则所有行的更新状态不能是“待更新”；否则报错：已取消页签存在待更新数据，请更新处理后再提交流程
            4、拆分
            4.1、原始行的拆分金额=原始行实扣金额，否则报错：序号x，拆分金额不等于原始实扣金额，请核实
            5、冲销金额
            5.1、①冲销金额为空；②或有值时需符合以下逻辑：原始行冲销金额=订单原因为950/974的拆分行（若无拆分则取原始行）的实扣金额
         */
        List<String> errorList = new ArrayList<>();
        if (checkReSettlement && isReSettlement(businessId)) {
            // 若存在差异承担方选择“客户承担-重出结算”（即，在弹框环节触发提交），则直接提交，无需任何提交校验（必填性、状态等）
            return;
        }

        // 2、所有必填字段均已填写，否则报错：序号x，xx字段未填写：扣款类型，差异承担方，业务原因，订单原因
        // 数据处理类型：1-待确认；0-已取消
        // 2.1 无拆分行的原始差异数据必填项字段的数据
        List<DiffFormBillItem> originalData = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId)
                .eq(DiffFormBillItem::getDataHandleType, DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM)
                .eq(DiffFormBillItem::isHasSplit, false));
        // 2.1 拆分行的必填项字段的数据
        List<DiffFormBillItem> splitData = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId)
                .eq(DiffFormBillItem::getDataHandleType, DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM)
                .isNotNull(DiffFormBillItem::getSplitOriginalIndex));
        // 必填项校验
        checkConfirmItemRequiredField(originalData, splitData, errorList);
        // 3.1、若已取消页签有数据，则所有行的更新状态不能是“待更新”；否则报错：已取消页签存在待更新数据，请更新处理后再提交流程
        List<DiffFormBillItem> cancelData = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .select(DiffFormBillItem::getItemIndex, DiffFormBillItem::getCancelStatus)
                .eq(DiffFormBillItem::getBusinessId, businessId)
                .eq(DiffFormBillItem::getDataHandleType, DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CANCEL));
        if (cancelData.stream().anyMatch(item -> item.getCancelStatus() == null
                || item.getCancelStatus() == DiscountConstant.BILL_ITEM_CANCEL_STATUS_PENDING_UPDATE)) {
            errorList.add("已取消页签存在待更新数据，请更新处理后再提交流程");
        }
        // 4、拆分金额校验需要对待确认、已取消的数据一起校验
        List<DiffFormBillItem> list = diffFormBillItemService.list(
                new LambdaQueryWrapper<DiffFormBillItem>().eq(DiffFormBillItem::getBusinessId, businessId));
        String splitErrorIndex = checkSplitAmount(list);
        if (StringUtils.isNotEmpty(splitErrorIndex)) {
            errorList.add(MessageFormat.format("序号：{0}拆分金额不等于原始实扣金额，请核实", splitErrorIndex));
        }

        if (CollUtil.isNotEmpty(errorList)) {
            throw new ServiceException(String.join(AcrcRuleConstant.DELIMITER_CN, errorList));
        }
        // 没有错误时，更新业务表头字段：是否业务原因均已匹配和是否合同条款均已匹配
        // 查询公共表头
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        // 查询对账业务表头信息
        DiffFormBatchHead formBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        formBatchHead.setCompleteBusiReasonFlag(true);
        formBatchHead.setCompleteContractFlag(true);
        diffFormBatchHeadService.updateById(formBatchHead);
        // 更新流程公共表头
        head.setDiffFormBatchHead(formBatchHead);
        processService.updateDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
    }

    @Override
    public void checkConfirmRebate(String businessId) {
        //若存在需人工确认达成坎级的合同条款，在共享（确认有条件返利）节点控制返利达成坎级必选
        List<String> errorList = new ArrayList<>();
        // 2.1 无拆分行的原始差异数据必填项字段的数据
        List<DiffFormBillItem> originalData = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId)
                .eq(DiffFormBillItem::getDataHandleType, DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM)
                .eq(DiffFormBillItem::isHasSplit, false));
        // 2.1 拆分行的必填项字段的数据
        List<DiffFormBillItem> splitData = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId)
                .eq(DiffFormBillItem::getDataHandleType, DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM)
                .isNotNull(DiffFormBillItem::getSplitOriginalIndex));

        //附件信息
        Map<String, List<FileFormInfo>> fileMap = TicketDiscountUtils.getFileInfoMap(businessId);

        if(CollUtil.isNotEmpty(originalData)){
            for(DiffFormBillItem bean : originalData){
                if(StringUtils.equals(CommonConstants.YES_FLAG, bean.getRebateNeedConfirm()) && null == bean.getRebateTier()){
                    errorList.add(MessageFormat.format("序号：{0}返利达成坎级不能为空", bean.getItemIndex()));
                }
                String fileKey = String.join(AcrcConstant.STR_CONNECTOR, businessId, bean.getId().toString());
                if(StringUtils.equals(CommonConstants.YES_FLAG, bean.getRebateNeedConfirm()) && !fileMap.containsKey(fileKey)){
                    errorList.add(MessageFormat.format("序号：{0}返利达成依据不能为空", bean.getItemIndex()));
                }
            }
        }

        if(CollUtil.isNotEmpty(splitData)){
            for(DiffFormBillItem bean : splitData){
                if(StringUtils.equals(CommonConstants.YES_FLAG, bean.getRebateNeedConfirm()) && null == bean.getRebateTier()){
                    errorList.add(MessageFormat.format("序号：{0}返利达成坎级不能为空", bean.getItemIndex()));
                }
                String fileKey = String.join(AcrcConstant.STR_CONNECTOR, businessId, bean.getId().toString());
                if(StringUtils.equals(CommonConstants.YES_FLAG, bean.getRebateNeedConfirm()) && !fileMap.containsKey(fileKey)){
                    errorList.add(MessageFormat.format("序号：{0}返利达成依据不能为空", bean.getItemIndex()));
                }
            }
        }

        if (CollUtil.isNotEmpty(errorList)) {
            throw new ServiceException(String.join(AcrcRuleConstant.DELIMITER_CN, errorList));
        }
    }

    @Override
    public void checkHandleDiffData(String businessId) {
        //需要设置是否新增合同计提
        IHandleBillItemService service = (IHandleBillItemService) AopContext.currentProxy();
        service.setBillProcField(businessId, DiscountConstant.NODE_HANDLE_DIFF);

        //待确认页签仅可存在：①“是否合同内费用”=是，且条款中“费用分类”=01-合约内费用的数据；②手工维护报销单号；③手工维护企业借贷项
        List<DiffFormBillItem> itemList = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId)
                .eq(DiffFormBillItem::getDataHandleType, DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM));
        if(CollUtil.isEmpty(itemList)){
            return;
        }

        if(itemList.stream().anyMatch(item -> StringUtils.isEmpty(item.getEpmBusinessId())
        &&(1 == NumberUtil.nullToZero(item.getManualReimbFlag())
                || 1 == NumberUtil.nullToZero(item.getManualLoanFlag())))){
            List<String> errorList = itemList.stream().filter(item -> StringUtils.isEmpty(item.getEpmBusinessId())
                    &&(1 == NumberUtil.nullToZero(item.getManualReimbFlag())
                    || 1 == NumberUtil.nullToZero(item.getManualLoanFlag()))).map(item ->
                    NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString()).toList();
            throw new ServiceException(MessageFormat.format("序号：{0}，手动维护核销单号或手动维护企业借贷项时，手动维护单号不能为空！",
                    String.join(AcrcRuleConstant.DELIMITER_CN, errorList)));
        }

        if(!itemList.stream().allMatch(this::handleDiffItemDataValid)){
            //抛出异常消息：序号XX、XXX未完成核销
            List<String> errorList = itemList.stream().filter(item ->
                    !handleDiffItemDataValid(item)).map(item ->
                    NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString()).toList();
            log.info("单据{}待确认页签未完成核销：{}", businessId, errorList);
            throw new ServiceException(MessageFormat.format("序号：{0}，未完成核销", String.join(AcrcRuleConstant.DELIMITER_CN, errorList)));
        }
    }

    @Override
    public void checkFsscApprove(String businessId) {
        //提交时校验：处理方式=合同费用（计提）的行，凭证号必填，否则报错：请确认序号XXX是否完成合同费用冲销，并维护冲销凭证号
        //记账范围：费用明细中是否合同内费用为是且对应合同条款费用分类为合约内费用的行;
        List<DiffFormBillItem> itemList = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId));
        if(CollUtil.isEmpty(itemList)){
            return;
        }
        if(itemList.stream().anyMatch(item -> 1 == NumberUtil.nullToZero(item.getContractFeeFlag())
                && StringUtils.isEmpty(item.getContractCxVoucher())
                && StringUtils.equals(item.getSimplify(), DiscountConstant.SIMPLIFY_CONTRACTUAL_COSTS))){
            List<String> errorList = itemList.stream().filter(item ->
                    1 == NumberUtil.nullToZero(item.getContractFeeFlag())
                    && StringUtils.isEmpty(item.getContractCxVoucher())
                    && StringUtils.equals(item.getSimplify(), DiscountConstant.SIMPLIFY_CONTRACTUAL_COSTS))
                    .map(item ->
                    NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString()).toList();
            log.info("单据{}待确认页签未维护冲销凭证号：{}", businessId, errorList);
            throw new ServiceException(MessageFormat.format("请确认序号{0}是否完成合同费用冲销，并维护冲销凭证号",
                    String.join(AcrcRuleConstant.DELIMITER_CN, errorList)));
        }

        //若待确认页签存在处理方式=结算单返还或处理方式为空的行，则报错：序号XXX，用户已删除关联返还的数据，需驳回业务进行差异处理
        if(itemList.stream().anyMatch(item ->
                DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM == NumberUtil.nullToZero(item.getDataHandleType())
                && (StringUtils.isEmpty(item.getRefundType())
                        || StringUtils.equals(item.getRefundType(), DiscountConstant.AR05_HANDE_MODE_REFUND)))){
            List<String> errorList = itemList.stream().filter(
                    item -> DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM == NumberUtil.nullToZero(item.getDataHandleType())
                            && (StringUtils.isEmpty(item.getRefundType())
                            || StringUtils.equals(item.getRefundType(), DiscountConstant.AR05_HANDE_MODE_REFUND)))
                    .map(item ->
                            NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString()).toList();
            log.info("单据{}用户已删除关联返还的数据，需驳回业务进行差异处理：{}", businessId, errorList);
            throw new ServiceException(MessageFormat.format("序号{0}，用户已删除关联返还的数据，需驳回业务进行差异处理",
                    String.join(AcrcRuleConstant.DELIMITER_CN, errorList)));
        }
    }

    private boolean handleDiffItemDataValid(DiffFormBillItem item){
        return (1==NumberUtil.nullToZero(item.getContractFeeFlag())
                && StringUtils.equals(item.getSimplify(), DiscountConstant.SIMPLIFY_CONTRACTUAL_COSTS))
                || 1 == NumberUtil.nullToZero(item.getManualReimbFlag())
                || 1 == NumberUtil.nullToZero(item.getManualLoanFlag());
    }

    /*
     * @Description 业务（确认差异）节点必填项数据校验
     * @param originalData 无拆分行的原始差异数据
     * @param splitData 拆分数据
     * @param errorList 错误消息清单
     * @Author xinpu
     * @Date 2025-02-11 19:15
     */
    private void checkConfirmItemRequiredField(List<DiffFormBillItem> originalData,
                                               List<DiffFormBillItem> splitData,
                                               List<String> errorList) {
        if (CollUtil.isEmpty(originalData) && CollUtil.isEmpty(splitData)) {
            return;
        }
        List<DiffFormBillItem> checkData = new ArrayList<>();
        if (CollUtil.isNotEmpty(originalData)) {
            checkData.addAll(originalData);
        }
        if (CollUtil.isNotEmpty(splitData)) {
            checkData.addAll(splitData);
        }
        Set<String> deductionTypeErrorSet = new HashSet<>();
        Set<String> bearErrorSet = new HashSet<>();
        Set<String> busiReasonErrorSet = new HashSet<>();
        Set<String> orderReasonErrorSet = new HashSet<>();
        Set<String> contractFeeErrorSet = new HashSet<>();
        Set<String> contractTermErrorSet = new HashSet<>();
        // 扣款类型，差异承担方，业务原因，订单原因
        for (DiffFormBillItem item : checkData) {
            handleCheckConfirmItemRequiredFiled(item, deductionTypeErrorSet, bearErrorSet, busiReasonErrorSet, orderReasonErrorSet, contractFeeErrorSet);
            if(!item.isHasSplit() && 1 == NumberUtil.nullToZero(item.getContractFeeFlag())
                    && StringUtils.isEmpty(item.getContractTermsId())){
                contractTermErrorSet.add(item.getItemIndex().stripTrailingZeros().toPlainString());
            }
        }
        // 序号x，xx字段未填写
        if (CollUtil.isNotEmpty(deductionTypeErrorSet)) {
            errorList.add(MessageFormat.format("序号：{0}，扣款类型未填写", String.join(AcrcRuleConstant.DELIMITER_CN, deductionTypeErrorSet)));
        }
        if (CollUtil.isNotEmpty(bearErrorSet)) {
            errorList.add(MessageFormat.format("序号：{0}，差异承担方未填写", String.join(AcrcRuleConstant.DELIMITER_CN, bearErrorSet)));
        }
        if (CollUtil.isNotEmpty(contractFeeErrorSet)) {
            errorList.add(MessageFormat.format("序号：{0}，是否合同费用未填写", String.join(AcrcRuleConstant.DELIMITER_CN, contractFeeErrorSet)));
        }
        if (CollUtil.isNotEmpty(busiReasonErrorSet)) {
            errorList.add(MessageFormat.format("序号：{0}，业务原因未填写", String.join(AcrcRuleConstant.DELIMITER_CN, busiReasonErrorSet)));
        }
        if (CollUtil.isNotEmpty(orderReasonErrorSet)) {
            errorList.add(MessageFormat.format("序号：{0}，订单原因未填写", String.join(AcrcRuleConstant.DELIMITER_CN, orderReasonErrorSet)));
        }
        if (CollUtil.isNotEmpty(contractTermErrorSet)) {
            errorList.add(MessageFormat.format("序号：{0}，是否合同费用为是时，合同条款必填", String.join(AcrcRuleConstant.DELIMITER_CN, contractTermErrorSet)));
        }

    }

    private static void handleCheckConfirmItemRequiredFiled(DiffFormBillItem item, Set<String> deductionTypeErrorSet, Set<String> bearErrorSet,
                                                            Set<String> busiReasonErrorSet, Set<String> orderReasonErrorSet,
                                                            Set<String> contractFeeErrorSet) {
        if (ObjectUtil.isNull(item.getDeductionType())) {
            deductionTypeErrorSet.add(item.getItemIndex().toPlainString());
        }
        if (ObjectUtil.isNull(item.getBear())) {
            bearErrorSet.add(item.getItemIndex().toPlainString());
        }
        //差异承担方是客户承担-不改结算的，不需要校验业务原因、订单原因必输
        if (!DiscountConstant.AR05_DIFF_BEARER_CUSTOMER_02.equals(item.getBear())) {
            if (ObjectUtil.isNull(item.getBusiReason())) {
                busiReasonErrorSet.add(item.getItemIndex().toPlainString());
            }
            if (ObjectUtil.isNull(item.getOrderReason())) {
                orderReasonErrorSet.add(item.getItemIndex().toPlainString());
            }
        }
        if(ObjectUtil.isNull(item.getContractFeeFlag())){
            contractFeeErrorSet.add(item.getItemIndex().toPlainString());
        }
    }

    @Override
    public void exportItemData(HttpServletResponse response, String businessId, int dataHandleType, List<TableColumn> cols) {
        List<DiffFormBillItem> handleData = getItemList(businessId, dataHandleType);
        List<DiffFormBillItemExportDto> exportData = new ArrayList<>();
        if (CollUtil.isNotEmpty(handleData)) {
            // 取字典码：是否错扣，处理方式，是否
            Map<String, Map<String, String>> dictDataMap = DictUtil.getDictDataMap(false,
                    DiscountConstant.DEDUCTION_TYPE,
                    DiscountConstant.AR05_HANDE_MODE,
                    DictConstant.ACRC_YES_NO);
            Map<String, String> deductionTypeMap = dictDataMap.get(StringUtils.toCamelCase(DiscountConstant.DEDUCTION_TYPE));
            Map<String, String> handeModeMap = dictDataMap.get(StringUtils.toCamelCase(DiscountConstant.AR05_HANDE_MODE));
            Map<Integer, String> yesOrNoMap = new HashMap<>();
            yesOrNoMap.put(AcrcConstant.OA_TRANSFER_YES, "是");
            yesOrNoMap.put(AcrcConstant.OA_TRANSFER_NO, "否");
            // 数据处理类型(Tab页签)：0-已取消，1-待确认，2-已确认
            Map<Integer, String> dataHandleTypeMap = new HashMap<>();
            dataHandleTypeMap.put(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CANCEL, "已取消");
            dataHandleTypeMap.put(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM, "待确认");
            dataHandleTypeMap.put(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED, "已确认");
            Map<Integer, String> cancelStatusMap = new HashMap<>();
            // 取消数据状态：0-待更新，1-已更新
            cancelStatusMap.put(0, "取消");
            cancelStatusMap.put(1, "正常");
            // 转换账单明细描述字段
            TicketDiscountUtils.convertBillItemDesc(handleData);
            //费用投入小类
            Map<String, String> littleCostTypeMap = TicketDiscountUtils.getLittleCostTypeMap();

            handleData.forEach(item -> {
                DiffFormBillItemExportDto exportItem = new DiffFormBillItemExportDto();
                BeanUtils.copyProperties(item, exportItem);
                // 费用投入小类
                // 处理多选的CostSubType
                String costSubTypeTxt = TicketDiscountUtils.convertMultiValue(item.getCostSubType(), littleCostTypeMap);
                exportItem.setCostSubType(costSubTypeTxt);
                // 是否错扣
                exportItem.setDeductionType(deductionTypeMap.get(item.getDeductionType()));
                // 差异承担方
                exportItem.setBear(item.getBearTxt());
                // 处理方式
                exportItem.setRefundType(handeModeMap.get(item.getRefundType()));
                // marketOnceDeduction  是否卖场一次性扣除
                exportItem.setMarketOnceDeduction(yesOrNoMap.get(item.getMarketOnceDeduction()));
                // dataHandleType   数据处理类型(Tab页签)：0-已取消，1-待确认，2-已确认
                exportItem.setDataHandleType(dataHandleTypeMap.get(item.getDataHandleType()));
                // cancelStatus 取消数据状态：0-待更新，1-已更新
                exportItem.setCancelStatus(cancelStatusMap.get(item.getCancelStatus()));
                // contractFeeFlag  是否合同内费用
                exportItem.setContractFeeFlag(yesOrNoMap.get(item.getContractFeeFlag()));
                // mappingFlag  是否建立映射
                exportItem.setMappingFlag(yesOrNoMap.get(item.getMappingFlag()));
                // resolvedFlag 是否已解决(0-未解决，1-已解决)
                exportItem.setResolvedFlag(yesOrNoMap.get(item.getResolvedFlag()));

                exportData.add(exportItem);
            });
        }
        
        // 数据处理类型：0-已取消，1-待确认，2-已确认
        String sheetName = "票折差异明细数据";
        switch (dataHandleType) {
            case 0:
                sheetName += "_已取消";
                break;
            case 1:
                sheetName += "_待确认";
                break;
            case 2:
                sheetName += "_已确认";
                break;
            default:
                break;
        }
        EasyExcelUtil<DiffFormBillItemExportDto> excelUtil = new EasyExcelUtil<>(DiffFormBillItemExportDto.class);
        excelUtil.exportEasyExcelWithHeaders(response, exportData, cols,sheetName);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean handleMqBillLoanItem(String businessId) {
        log.info("开始处理单据：{}借贷项数据", businessId);
        // 校验票折物料数据，有错误时，结束流程。
        try {
            autoMrtlService.convertLoandData(businessId);
        } catch (ServiceException e) {
            // 报错时：complete_loan_flag：借贷项是否创建完成 0-false, 1-true
            // 查询公共表头
            CommCcpHead head = headService.searchHeadByBusinessId(businessId);
            // 查询对账业务表头信息
            DiffFormBatchHead formBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
            formBatchHead.setCompleteLoanFlag(false);
            // 结束等待节点
            // 更新业务表头
            diffFormBatchHeadService.updateById(formBatchHead);
            // 结束等待节点
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setFlowInstanceId(head.getFlowInstanceId());
            // 是否进入FOC任务池, Y-是, N-否
            taskVo.setIsFocPool(CommonConstants.NO_FLAG);
            if (processService.autoCompleteWaitTask(taskVo)) {
                log.info("单据号：{}自动完成流程", businessId);
            } else {
                log.error("单据号：{}自动完成流程失败", businessId);
            }
        }
        return true;
    }

    @Override
    public boolean handleMqAutoShareMrtl(@NotBlank String businessId) {
        log.info("开始处理单据：{}自动分摊物料任务", businessId);
        /*
            1、非前置流程
                 1.1、resettlement_flag：是否整单重出结算 0-false, 1-true
                 1.2、complete_mrtl_flag：是否物料均已分摊 0-false, 1-true
             2、前置流程
             2.1、complete_busi_reason_flag：是否业务原因均已匹配 0-false, 1-true
             2.2、complete_contract_flag：是否合同条款均已匹配 0-false, 1-true
             2.3、complete_mrtl_flag：是否物料均已分摊 0-false, 1-true
         */
        // 查询公共表头
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        // 查询对账业务表头信息
        DiffFormBatchHead formBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        // 校验对账批次是否存在未匹配的收退货结算单
        boolean existUnMtchSettlement = TicketDiscountUtils.existUnMtchSettlement(head.getBatchNo());
        if (existUnMtchSettlement) {
            // 修改业务表头：通过job来处理等待节点
            diffFormBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                    .set(DiffFormBatchHead::isJobAutoMrtlFlag, true)
                    .eq(DiffFormBatchHead::getBusinessId, businessId));
            return true;
        }
        // 取消job来处理等待节点
        formBatchHead.setJobAutoMrtlFlag(false);
        // 是否重出结算：默认false
        formBatchHead.setResettlementFlag(false);
        formBatchHead.setCompleteBusiReasonFlag(false);
        formBatchHead.setCompleteContractFlag(false);
        formBatchHead.setCompleteMrtlFlag(false);
        // 校验是否重出结算
        if (isReSettlement(businessId)) {
            // 更新表头：是否重出结算 = 1，并推送业务表
            formBatchHead.setResettlementFlag(true);
        } else {
            // 校验差异数据
            try {
                confirmDifferencesItemData(businessId, false);
                // 检查无误
                formBatchHead.setCompleteBusiReasonFlag(true);
                formBatchHead.setCompleteContractFlag(true);
                // 不报错时处理物料自动分摊
                if (autoMrtlService.resetMrtlShareData(businessId) && autoMrtlService.checkMrtlDataForSubmit(businessId)) {
                    formBatchHead.setCompleteMrtlFlag(true);
                }
            } catch (Exception e) {
                log.error("处理mq物料分摊等待节点，差异数据校验失败，原因：{}", e.getMessage());
            }
        }

        // 更新业务表头
        diffFormBatchHeadService.updateById(formBatchHead);
        // 结束等待节点
        FlowTaskVo taskVo = new FlowTaskVo();
        taskVo.setFlowInstanceId(head.getFlowInstanceId());
        // 是否进入FOC任务池, Y-是, N-否
        taskVo.setIsFocPool(CommonConstants.NO_FLAG);
        if (processService.autoCompleteWaitTask(taskVo)) {
            log.info("单据号：{}自动完成流程", businessId);
        } else {
            log.error("单据号：{}自动完成流程失败", businessId);
        }
        return true;
    }

    @Override
    public void handleNoModifySettlement(List<DiffFormBillItem> items) {
        /* *
         * 用户点击保存或提交时，检查待确认界面是否有“客户承担-不改结算”数据，若有，则标记为已取消，数据进入已取消页签，更新状态为“已删除”
         * 客户重出结算，用户选了这个原因之后，前台是显示“已删除”；
         * 即：转移到已取消页签，更新状态是改为已删除；
         */
        if(CollUtil.isNotEmpty(items)
                && items.stream().anyMatch(
                        item -> DiscountConstant.AR05_DIFF_BEARER_CUSTOMER_02.equals(item.getBear()))){
            items.forEach(item -> {
                if (DiscountConstant.AR05_DIFF_BEARER_CUSTOMER_02.equals(item.getBear())) {
                    //已取消tab页签
                    item.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CANCEL);
                    //更新状态-已删除
                    item.setCancelStatus(DiscountConstant.BILL_ITEM_CANCEL_STATUS_DELETED);
                }
            });
        }
    }

    @Override
    public Fssc2ReturnMessage createContractTermForm(String businessId) {
        Fssc2ReturnMessage resultMsg = new Fssc2ReturnMessage();
        if(StringUtils.isEmpty(businessId)){
            resultMsg.setResult(CommonConstants.FAIL);
            resultMsg.setResultTxt("单据号不能为空！");
            return resultMsg;
        }

        CommCcpHead commCcpHead = headService.searchHeadByBusinessId(businessId);
        DiffFormBatchHead diffBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        if(ObjectUtil.isEmpty(commCcpHead) || ObjectUtil.isEmpty(diffBatchHead)){
            resultMsg.setResult(CommonConstants.FAIL);
            resultMsg.setResultTxt("未查询到单据表头信息！");
            return resultMsg;
        }

        List<DiffFormBillItem> itemList = getItemList(businessId, DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM);
        //判断是否有合同费用数据
        if (CollUtil.isNotEmpty(itemList)
                || itemList.stream().noneMatch(item -> 0 == NumberUtil.nullToZero(item.getContractFeeFlag()))) {
            resultMsg.setResult(CommonConstants.FAIL);
            resultMsg.setResultTxt("不存在合同费用的行项目信息！");
            return resultMsg;
        }

        List<DiffFormBillItem> contractFeeList = itemList.stream()
                .filter(item -> 1 == NumberUtil.nullToZero(item.getContractFeeFlag()))
                .toList();

        TBpmContractTermFormVO formVo = TicketDiscountUtils.convertContractTermFormVo(commCcpHead, diffBatchHead, contractFeeList);
        if(ObjectUtil.isNotNull(formVo)){
            resultMsg = fssc2Service.createContractTermForm(formVo);
            if(ObjectUtil.isNotEmpty(resultMsg) && CommonConstants.SUCCESS.equals(resultMsg.getResult())){
                String ht02BusinessId = resultMsg.getBusinessId();
            }
        }
        return resultMsg;
    }

    @Slave
    @Override
    public List<DiffFormBillItem> queryReductionItem(String businessId) {
        //默认带出待确认页签上所有“是否错扣”=错扣/暂扣款and扣费金额（含税）/拆分金额＜0and关联错扣审批单号字段为空的行
        List<DiffFormBillItem> itemList = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId)
                .eq(DiffFormBillItem::getDataHandleType, DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM)
                .in(DiffFormBillItem::getDeductionType, Arrays.asList(DiscountConstant.DEDUCTION_TYPE_INCORRECT_DEDUCTION,
                        DiscountConstant.DEDUCTION_TYPE_WITHHELD)));
        if (CollUtil.isEmpty(itemList)) {
            return Collections.emptyList();
        }

        List<String> busIdList = itemList.stream().map(DiffFormBillItem::getDiffApproveBid)
                .filter(StringUtils::isNotEmpty).toList();
        Map<String, String> procStatusMap = new HashMap<>();
        if (CollUtil.isNotEmpty(busIdList)) {
            procStatusMap = BatchFormUtils.getProcStatus(busIdList);
        }

        Map<String, String> finalProcStatusMap = procStatusMap;
        return itemList.stream().filter(item -> (StringUtils.isEmpty(item.getDiffApproveBid())
//                || StringUtils.equals(finalProcStatusMap.get(item.getDiffApproveBid()), ProcessConstants.Status.COMPLETED.getState())
//                || StringUtils.equals(finalProcStatusMap.get(item.getDiffApproveBid()), ProcessConstants.Status.CANCELED.getState())
                )
                && (0 > NumberUtil.nullToZero(item.getBuckleAmount()).compareTo(BigDecimal.ZERO)
                || (0 > NumberUtil.nullToZero(item.getSplitAmount()).compareTo(BigDecimal.ZERO)))).toList();
    }

    @Transactional
    @Override
    public boolean startReductionDiffProc(String businessId, HandleReductionDiffVO data) {
        //触发扣费差异审批流程
        boolean rs = true;
        List<DiffFormBillItem> itemList = data.getItemData();
        //校验行项目是否已经触发过扣费差异审批流程
        List<String> busIdList = itemList.stream().map(DiffFormBillItem::getDiffApproveBid)
                .filter(StringUtils::isNotEmpty).toList();
        if (CollUtil.isNotEmpty(busIdList)) {
            Map<String, String> procMap = BatchFormUtils.getProcStatus(busIdList);
            if(CollUtil.isNotEmpty(procMap)){
                // 1. 过滤出值不是 "1" 或 "3" 的单据
                List<String> invalidKeys = procMap.entrySet().stream()
                        .filter(entry -> !ProcessConstants.Status.COMPLETED.getState().equals(entry.getValue())
                                && !ProcessConstants.Status.CANCELED.getState().equals(entry.getValue()))
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toList());

                // 2. 如果存在无效条目则抛出异常
                if (CollUtil.isNotEmpty(invalidKeys)) {
                    throw new ServiceException(StringUtils.format("单据号{}未审批完成!",invalidKeys.toString()));
                }
            }
        }
        //由于弹窗可以填写备注信息，所以需要保存行项目信息
        diffFormBillItemService.saveOrUpdateBatch(itemList);

        CommCcpHead commCcpHead = headService.searchHeadByBusinessId(businessId);

        DiffFormBatchHead diffBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        //转换数据
        DiffFormReductionVO formVo = TicketDiscountUtils.convertDiffReductionFormVo(data.getRemark(), commCcpHead, diffBatchHead, itemList);
        if(ObjectUtil.isEmpty(formVo)){
            throw new ServiceException("扣费差异审批流程表单信息为空！");
        }
        CommFormSaveRespDto result = diffFormReductionService.submitFormByInvoiceDiscount(formVo);
        if(ObjectUtil.isNotEmpty(result) && StringUtils.isNotEmpty(result.getBusinessId())){
            itemList.forEach(item -> {
                item.setDiffApproveBid(result.getBusinessId());
                item.setDiffApprove(true);
                item.setDiffApproveStatus(ProcessConstants.Status.IN_PROCESS.getState());
            });
            diffFormBillItemService.saveOrUpdateBatch(itemList);
            return rs;
        }else{
            throw new ServiceException("扣费差异审批流程提交失败！");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean handleMqBillAccountItem(String businessId) {
        log.info("开始处理票折记账信息：{}", businessId);
        // 校验票折物料数据，有错误时，结束流程。
        try {
            IHandleBillItemService curProxy = (IHandleBillItemService) AopContext.currentProxy();
            curProxy.convertBillAccountData(businessId);
        } catch (ServiceException e) {
            // 报错时：complete_writeoff_flag：合同条款冲销是否完成 0-false, 1-true
            // 查询公共表头
            CommCcpHead head = headService.searchHeadByBusinessId(businessId);
            // 查询对账业务表头信息
            DiffFormBatchHead formBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
            formBatchHead.setCompleteWriteoffFlag(0);
            // 结束等待节点
            // 更新业务表头
            diffFormBatchHeadService.updateById(formBatchHead);
            // 结束等待节点
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setFlowInstanceId(head.getFlowInstanceId());
            // 是否进入FOC任务池, Y-是, N-否
            taskVo.setIsFocPool(CommonConstants.NO_FLAG);
            if (processService.autoCompleteWaitTask(taskVo)) {
                log.info("单据号：{}处理票折记账信息自动完成流程", businessId);
            } else {
                log.error("单据号：{}处理票折记账信息自动完成流程失败", businessId);
            }
        }
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean convertBillAccountData(String businessId) {
        // 已经存在数据的不允许再次转换
        log.info("开始处理票折记账信息：{}", businessId);
        boolean rs = true;
        if(CollUtil.isNotEmpty(diffFormAccountItemService.list(new LambdaQueryWrapper<DiffFormAccountItem>()
                .eq(DiffFormAccountItem::getBusinessId, businessId)))){
            rs = diffFormAccountItemService.remove(new LambdaQueryWrapper<DiffFormAccountItem>()
                    .eq(DiffFormAccountItem::getBusinessId, businessId));
        }

        if (rs) {
            /*
             * 记账范围：费用明细中是否合同内费用为是且对应合同条款费用分类为合约内费用的行;
             * 1、根据费用明细中是否合同内费用为是且对应合同条款费用分类为合约内费用的行序号，找到对应的借贷项明细行，将借贷项明细行添加至记账明细中，
             * 序号取借贷项明细行序号，冲销金额为生成借贷项金额，将物料信息转换为产线、物料大类、物料中类、物料小小类、品牌（查询物料主数据）;
             * 2、根据借贷项明细信息中的序号(前4位）反查对应的费用数据行，将费用数据行中的合同条款带到记账明细中，若未查询到合同条款属于异常情况，人工处理;
             * 3、需发起合同费用冲销的行均获取到记账明细信息后自动生成冲销凭证;
             */
            List<DiffFormBillItem> billItemList = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                    .eq(DiffFormBillItem::getBusinessId, businessId)
                    .eq(DiffFormBillItem::getContractFeeFlag, 1)
                    .eq(DiffFormBillItem::isHasSplit, false)
                    .eq(DiffFormBillItem::getSimplify, DiscountConstant.SIMPLIFY_CONTRACTUAL_COSTS)
            );

            // 分摊数据,排除原始行
            List<DiffFormBillMrtl> mrtlShareList = billMrtlService.list(new LambdaQueryWrapper<DiffFormBillMrtl>()
                    .eq(DiffFormBillMrtl::getBusinessId, businessId)
                    .eq(DiffFormBillMrtl::isHasSplit, false)
            );

            if(CollUtil.isEmpty(billItemList) || CollUtil.isEmpty(mrtlShareList)){
                log.info("没有满足条件的票折记账信息：{}", businessId);
                return false;
            }

            Map<String, DiffFormBillItem> billItemMap = billItemList.stream().collect(
                    Collectors.toMap(
                            obj -> TicketDiscountUtils.numToStr(obj.getItemIndex(), 4),
                            obj -> obj,
                            (existing, replacement) -> existing
                    ));

            // 满足条件的itemIndex
            Set<String> itemIndex = billItemList.stream().map(
                    obj -> TicketDiscountUtils.numToStr(obj.getItemIndex(), 4)
            ).collect(Collectors.toSet());

            // 查询需要转换为记账明细的借贷项数据
            List<DiffFormBillMrtl> result = mrtlShareList.stream().filter(obj ->
                    itemIndex.contains(TicketDiscountUtils.numToStr(obj.getItemIndex(), 4))).toList();

            // 物料信息
            List<String> mrtlList = mrtlShareList.stream().map(DiffFormBillMrtl::getMrtl).distinct().toList();
            Map<String, MdmSapMaterialHead> matHeadMap = BatchFormUtils.getMatHeadMap(mrtlList);

            DiffFormBatchHead unMtchHead = diffFormBatchHeadService.searchBatchHead(businessId);
            String batchNo = unMtchHead.getBatchNo();
            // 根据对账批次查询：物料编码，信贷控制范围，信贷控制范围名称，生产线，生产线名称，币种，厂编编码，厂编描述，送达方
            Map<String, AcrcFormSapData> sapMap = sapDataService.list(new QueryWrapper<AcrcFormSapData>()
                            .select("distinct mrtl, credit_area, credit_area_txt, prod_line, prod_line_txt, crcy, cscode, cstext, send_to")
                            .lambda()
                            .eq(AcrcFormSapData::getBatchNo, batchNo))
                    .stream()
                    .collect(Collectors.toMap(AcrcFormSapData::getMrtl, Function.identity(), (key1, key2) -> key1));

            Map<String, String> productLineMap = TicketDiscountUtils.getAllSapDivision();

            List<DiffFormAccountItem> accountList = new ArrayList<>();
            int index = 1;
            for (DiffFormBillMrtl shareItem : result) {
                DiffFormAccountItem accountItem = new DiffFormAccountItem();
                String mrtl = shareItem.getMrtl();
                AcrcFormSapData sapData = sapMap.getOrDefault(mrtl, new AcrcFormSapData());
                MdmSapMaterialHead matHead = matHeadMap.computeIfAbsent(mrtl, k -> new MdmSapMaterialHead());
                accountItem.setBusinessId(businessId);
                accountItem.setItemIndex(shareItem.getItemIndex());
                accountItem.setProdLine(matHead.getSpart());
                accountItem.setProdLineTxt(productLineMap.get(matHead.getSpart()));
                accountItem.setDalei(matHead.getDalei());
                accountItem.setDatxt(matHead.getDatxt());
                accountItem.setXilei(matHead.getXilei());
                accountItem.setXicht(matHead.getXicht());
                accountItem.setXxlei2(matHead.getXxlei2());
                accountItem.setXxtxt2(matHead.getXxtxt2());
                accountItem.setPinpa(matHead.getPinpa());
                accountItem.setCxAmount(shareItem.getPriceBefDisc());
                accountItem.setSendSapFlag(null);
                accountItem.setSapIntId(String.valueOf(index++));
                DiffFormBillItem billItem = billItemMap.getOrDefault(TicketDiscountUtils.numToStr(accountItem.getItemIndex(), 4), new DiffFormBillItem());
                accountItem.setContractTermsId(billItem.getContractTermsId());
                accountItem.setContractTermsSubId(billItem.getContractTermsSubId());
                accountItem.setOrderId(billItem.getOrderId());
                accountItem.setCostCenter(unMtchHead.getCostCenter());
                accountItem.setContractTermsType(billItem.getContractTermsType());
                accountItem.setCostCategory(billItem.getCostCategory());
                accountItem.setCostSubType(billItem.getCostSubType());
                accountItem.setContractAppYear(billItem.getContractAppYear());
                accountItem.setPeriodCost(BatchFormUtils.linkCodeDesc("-",
                        DateUtil.format(billItem.getContractStartDate(), "yyyy-MM-dd"),
                        DateUtil.format(billItem.getContractEndDate(), "yyyy-MM-dd")));
                accountItem.setKkber(sapData.getCreditArea());
                accountList.add(accountItem);
            }
            if (CollUtil.isNotEmpty(accountList)) {
                if(diffFormAccountItemService.saveOrUpdateBatch(accountList)){
                    IHandleBillItemService service = (IHandleBillItemService) AopContext.currentProxy();
                    return service.handleContractWriteOff(businessId);
                }else{
                    return false;
                }
            }
        }
        log.info("结束处理票折记账信息：{}", businessId);
        return true;
    }

    @Override
    public boolean handleContractWriteOff(String businessId) {
        //对接记账引擎
        BussDataBase input = convertToVoucherInput(businessId);
        if(ObjectUtil.isEmpty(input)){
            log.info("handleContractWriteOff input is null, businessId={}", businessId);
            return false;
        }
        log.info("handleContractWriteOff input {} = {}",businessId, input);
        remoteVoucherService.revBussData(input);
        return true;
    }

    /**
     * @MethodName: convertToVoucherInput
     * @Description: 转换记账引擎入参
     * @Author: yangmingrui
     * @Date: 2025/11/4 15:54
     * @param: businessId
     * @return: cn.wilmar.voucher.api.domain.BussDataBase
     */
    private BussDataBase convertToVoucherInput(String businessId){
        BussDataBase input = new BussDataBase();
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        DiffFormBatchHead unMtchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        List<DiffFormAccountItem> acctItemList = diffFormAccountItemService.list(new LambdaQueryWrapper<DiffFormAccountItem>()
                .eq(DiffFormAccountItem::getBusinessId, businessId));
        if(ObjectUtil.isEmpty(head) || ObjectUtil.isEmpty(unMtchHead) || CollUtil.isEmpty(acctItemList)){
            return null;
        }

        input.setBusinessId(businessId);
        //凭证类型(0-应付、1-实付、2-暂估、6-总账凭证)
        input.setVoucherType(VoucherConstant.VOUCHER_TYPE_GL);
        input.setFormCode(AcrcProcTypeEnum.AR05.getProcType());
        input.setSourceSys(MuleHeaderContants.SYS_CCP);
        input.setAccountingSys(MuleHeaderContants.SYS_SAP);
        input.setBusinessName(AcrcProcTypeEnum.AR05.getProcTypeDesc());
        input.setCreator(null);
        input.setFlowScope(null);
        input.setBusinessApplicationDate(DateUtil.format(head.getCreateTime(), AcrcConstant.DATE_FORMAT_PART1));
        input.setUuid(businessId);

        Map<String, Object> detail = new HashMap<>();
        AcrcVoucherHeadDTO voucherHead = new AcrcVoucherHeadDTO();
        voucherHead.setCompanyCode(head.getBukrs());
        voucherHead.setAuditDate(null);
        voucherHead.setAuditName(null);
        voucherHead.setApplicant(null);
        voucherHead.setApplicantTxt(head.getApplicantTxt());
        voucherHead.setApplicantAd(head.getApplicant());
        voucherHead.setCostCenter(unMtchHead.getCostCenter());
        voucherHead.setBusinessScope(null);
        voucherHead.setCurrency(null);
        voucherHead.setCurrencyTxt(null);
        voucherHead.setDescription(null);
        voucherHead.setCompanyTxt(head.getBukrsTxt());
        voucherHead.setSalesOrg(head.getSalesOrg());
        voucherHead.setPaymentAmount(null);
        voucherHead.setPaymentMethod(null);
        voucherHead.setExpectPayDate(null);
        voucherHead.setDepartmentTxt(head.getDepartmentTxt());
        voucherHead.setCostCenterTxt(unMtchHead.getCostCenterTxt());
        voucherHead.setBusinessType(head.getBusinessType());
        voucherHead.setDepartment(head.getDepartment());
        voucherHead.setBillNo(head.getBusinessId());
        voucherHead.setProcType(head.getProcType());
        voucherHead.setCustomer(head.getCustomer());
        detail.put("head", voucherHead);

        Map<String, Map<String, String>> output = DictUtil.getDictDataMap(false, DiscountConstant.COST_CATEGORY);
        Map<String, String> ccMap = output.get(StringUtils.toCamelCase(DiscountConstant.COST_CATEGORY));
        List<AcrcVoucherExpenseDTO> voucherExpenseList = new ArrayList<>();
        for (DiffFormAccountItem acctItem : acctItemList) {
            AcrcVoucherExpenseDTO expense = new AcrcVoucherExpenseDTO();
            expense.setProductLine(acctItem.getProdLine());
            expense.setAmount(NumberUtil.toStr(NumberUtil.nullToZero(acctItem.getCxAmount()).abs()));
            expense.setExpenseType(ccMap.getOrDefault(acctItem.getCostCategory(), AcrcConstant.EMPTY_STRING));
            expense.setContractTermsSubId(acctItem.getContractTermsSubId());
            expense.setCostCenter(unMtchHead.getCostCenter());
            expense.setContractTermsId(acctItem.getContractTermsId());
            expense.setContractTermsType(acctItem.getContractTermsType());
            expense.setMateriaBigClass(acctItem.getDalei());
            expense.setMaterialMidClass(acctItem.getXilei());
            expense.setPeriodCost(acctItem.getPeriodCost());
            expense.setKkber(acctItem.getKkber());
            voucherExpenseList.add(expense);
        }
        detail.put("arExpense", voucherExpenseList);
        input.setDetail(detail);

        return input;
    }

    private CreateCcostInput convertToCreateCcostInput(String businessId) {
        CreateCcostInput input = new CreateCcostInput();
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        DiffFormBatchHead unMtchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        List<DiffFormAccountItem> acctItemList = diffFormAccountItemService.list(new LambdaQueryWrapper<DiffFormAccountItem>()
                .eq(DiffFormAccountItem::getBusinessId, businessId));
        if(ObjectUtil.isEmpty(head) || ObjectUtil.isEmpty(unMtchHead) || CollUtil.isEmpty(acctItemList)){
            return null;
        }
        Map<String, Map<String, String>> output = DictUtil.getDictDataMap(true,
                DiscountConstant.CAUSE_CATEGORY);
        //获取扣款类型及原因分类key-value map
        Map<String, String> ccMap = output.get(StringUtils.toCamelCase(DiscountConstant.CAUSE_CATEGORY));

        List<CreateCcostInputDetail> details = new ArrayList<>();
        for ( int i = 0; i < acctItemList.size(); i++){
            DiffFormAccountItem acctItem = acctItemList.get(i);
            CreateCcostInputDetail bean = new CreateCcostInputDetail();
            // 公司代码
            bean.setBukrs(head.getBukrs());
            // 新增销售组织
            bean.setVkorg(head.getSalesOrg());
            // 申请单号
            bean.setNum(businessId);
            // 凭证标识号
            bean.setSid(acctItem.getSapIntId());
            // 操作类型 2.0传的businessType
            bean.setAction("冲销");
            // 记账日期
            bean.setBudat(DateUtil.date().toDateStr());
            // 审批单年份
            bean.setGjahr(acctItem.getContractAppYear());
            // 费用期间
            bean.setMonat(acctItem.getPeriodCost());
            // 信贷范围
            bean.setKkber(acctItem.getKkber());
            // 客户
            bean.setKunnr(head.getCustomer());
            // 成本中心
            bean.setKostl(unMtchHead.getCostCenter());
            // 物料大类
            bean.setDalei(acctItem.getDalei());
            // 物料中类
            bean.setXilei(acctItem.getXilei());
            // 中类描述
            bean.setXicht(acctItem.getXicht());
            // 合同条款内容
            bean.setZuonr(acctItem.getContractTermsType());
            // 费用类型编码
            bean.setCtype(acctItem.getCostCategory());
            // 费用类型描述
            bean.setCtypeTxt(ccMap.getOrDefault(acctItem.getCostCategory(), ""));
            // 费用投入小类
            bean.setXxtxt(acctItem.getCostSubType());
            // 产线  yline+contractTermsId
            String yline = StringUtils.isNotEmpty(acctItem.getProdLine()) ? acctItem.getProdLine() : StringUtils.EMPTY;
            String contractTermsId = acctItem.getContractTermsId();
            bean.setVtext(yline+contractTermsId);
            // 金额
            bean.setWrbtr(NumberUtil.toStr(acctItem.getCxAmount()));
            details.add(bean);
        }
        input.setDetails(details);
        return input;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean updateContractWriteOffResult(List<SapIdocStatusData> result) {
        String businessId = result.getFirst().getIntId().split("-")[0];
        if(StringUtils.isEmpty(businessId)){
            return false;
        }
        //获取票折行项目信息
        List<DiffFormAccountItem> itemList = diffFormAccountItemService.list(new LambdaQueryWrapper<DiffFormAccountItem>()
                .eq(DiffFormAccountItem::getBusinessId, businessId));
        if(CollUtil.isEmpty(itemList)){
            return false;
        }

        Map<String, SapIdocStatusData> resultMap = result.stream().collect(Collectors.toMap(SapIdocStatusData::getIntId, obj -> obj));

        for (DiffFormAccountItem item : itemList) {
            String intId = String.join("-", businessId, item.getId().toString());
            SapIdocStatusData cxResult = resultMap.computeIfAbsent(intId, k -> new SapIdocStatusData());
            item.setCxMessage(cxResult.getMessage());
            item.setCxType(cxResult.getStatus());
            item.setCxVoucher(cxResult.getDocNumber());
        }

        //冲销是否成功
        int completeWriteoffFlag = itemList.stream().allMatch(
                item -> StringUtils.equals(item.getCxType(),CommonConstants.YES_FLAG)) ? 1 : 0;
        diffFormBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                .set(DiffFormBatchHead::getCompleteWriteoffFlag, completeWriteoffFlag)
                .eq(DiffFormBatchHead::getBusinessId, businessId));

        return diffFormAccountItemService.saveOrUpdateBatch(itemList);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean receiveContractWriteOffResult(PushBussSysDataDto data) {
        if(ObjectUtil.isEmpty(data) || ObjectUtil.isEmpty(data.getBody())){
            log.error("票折流程接收合同条款冲销记账凭证返回结果为空！");
            return false;
        }
        PushBussSysDataDto.Result result = data.getBody();
        String businessId = result.getBusinessId();
        if(StringUtils.isEmpty(businessId)){
            log.error("票折流程接收合同条款冲销记账凭证结果，业务单号为空！");
            return false;
        }
        //凭证状态
        String voucherStatus = result.getVoucherStatus();

        //如果是NON_PUSH-已生成未推送，需要调用指令接口通知记账引擎可以推送sap
        if(VoucherConstant.VOUCHER_STATUS_NON_PUSH.equals(voucherStatus)){
            remoteVoucherService.revBussOpr(new BussOperatorDto(businessId, businessId,
                    VoucherConstant.VOUCHER_TYPE_GL, VoucherConstant.OPERATE_TYPE_PUSH));
        }else{
            //获取票折记账行项目信息
            List<DiffFormAccountItem> itemList = diffFormAccountItemService.list(new LambdaQueryWrapper<DiffFormAccountItem>()
                    .eq(DiffFormAccountItem::getBusinessId, businessId));
            if(CollUtil.isEmpty(itemList)){
                return false;
            }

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
            //凭证财年
            String voucherYear = result.getVoucherYear();

            //更新计提凭证信息
            diffFormAccountItemService.update(new LambdaUpdateWrapper<DiffFormAccountItem>()
                    .set(DiffFormAccountItem::getCxType, voucherStatus)
                    .set(DiffFormAccountItem::getCxMessage, errMsg)
                    .set(DiffFormAccountItem::getCxVoucher, voucherCode)
                    .set(DiffFormAccountItem::getGjahr, voucherYear)
                    .set(DiffFormAccountItem::getVoucherId, voucherId)
                    .eq(DiffFormAccountItem::getBusinessId, businessId)
            );

            //冲销是否成功  VoucherStatusEnum
            int completeWriteoffFlag = StringUtils.equals(voucherStatus, VoucherConstant.VOUCHER_STATUS_ACCOUNT_SUCCESS) ? 1 : 0;
            formBatchHead.setCompleteWriteoffFlag(completeWriteoffFlag);
            //下一节点是否处理业务差异节点
            formBatchHead.setApproveFlag(completeWriteoffFlag);

            // 更新业务表头
            diffFormBatchHeadService.updateById(formBatchHead);

            //如果冲销成功，还需要更新行项目
            if(1 == completeWriteoffFlag){
                List<DiffFormAccountItem> acctList = diffFormAccountItemService.list(new LambdaQueryWrapper<DiffFormAccountItem>()
                        .eq(DiffFormAccountItem::getBusinessId, businessId));
                List<DiffFormBillItem> billItemList = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                        .eq(DiffFormBillItem::getBusinessId, businessId));
                if(CollUtil.isNotEmpty(acctList) && CollUtil.isNotEmpty(billItemList)){
                    List<DiffFormBillItem> updateItemList = new ArrayList<>();
                    Map<String, DiffFormBillItem> billItemMap = billItemList.stream().collect(
                            Collectors.toMap(
                                    obj -> TicketDiscountUtils.numToStr(obj.getItemIndex(), 4),
                                    obj -> obj,
                                    (existing, replacement) -> existing
                            ));
                    for(DiffFormAccountItem acctItem : acctList){
                        DiffFormBillItem billItem = billItemMap.get(TicketDiscountUtils.numToStr(acctItem.getItemIndex(), 4));
                        if(ObjectUtil.isNotEmpty(billItem)){
                            BigDecimal splitAmt = NumberUtil.nullToZero(billItem.getSplitAmount());
                            BigDecimal buckleAmt = NumberUtil.nullToZero(billItem.getBuckleAmount());
                            BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
                            billItem.setResolvedFlag(1);
                            billItem.setResolvedDate(DateUtils.getNowDate());
                            billItem.setResolvedAmount(feeAmt);
                            billItem.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                            billItem.setContractCxVoucher(acctItem.getCxVoucher());
                            updateItemList.add(billItem);
                        }
                    }
                    if (CollUtil.isNotEmpty(updateItemList)) {
                        diffFormBillItemService.saveOrUpdateBatch(updateItemList);
                    }
                }
            }

            // 结束等待节点
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setFlowInstanceId(head.getFlowInstanceId());
            // 是否进入FOC任务池, Y-是, N-否
            taskVo.setIsFocPool(1 == completeWriteoffFlag ? CommonConstants.NO_FLAG : CommonConstants.YES_FLAG);
            if (processService.autoCompleteWaitTask(taskVo)) {
                log.info("单据号：{}自动完成记账节点", businessId);
            } else {
                log.error("单据号：{}自动完成记账节点失败", businessId);
            }
        }

        return true;
    }

    @Override
    public String checkReimburse(String checkType, List<DiffFormBillItem> itemList) {
        //checkType 校验类型：0-报销,1-手动维护报销单号
        String businessId = itemList.getFirst().getBusinessId();
        if (StringUtils.isEmpty(businessId)) {
            return "业务单号不能为空！";
        }

        //处理费用投入小类描述
        TicketDiscountUtils.convertBillItemDesc(itemList);

        /*
         * 报销校验逻辑：
         * 4.1.1校验：勾选数据中是否存在“是否错扣”≠非错扣，若存在 扣费差异审批流需审批完成方可报销，否则报错：序号XXX、XXX扣费差异审批未完成，不可报销；
         * 4.1.2校验：“是否错扣”=非错扣的行，费用投入小类是否全部有值，否则报错：序号XXX、XXX未选择费用投入小类；
         * 4.2.3校验：“是否错扣”=非错扣的行，费用投入小类是否能提炼出完全一致的值，否则报错：所选费用明细的费用投入小类不完全一致，请重新确认（例：3行数据的费用投入小类分别为①DM②DM/新品费③补差/DM，完全一致的为DM）
         * 4.1.2校验通过，跳出弹框，可以选择其他流程的费用行（需要用同一个活动单报销的），若没有检查出没有符合条件的数据，则不弹出弹框
         *
         * 手工维护报销单号校验逻辑：
         * 6.2、校验：勾选数据中是否存在“是否错扣”≠非错扣，若存在 扣费差异审批流需审批完成方可关联，否则报错：序号XXX、XXX扣费差异审批未完成，不可维护报销单号；
         * 6.3、校验通过后，勾选行的”处理方式“为空的，自动带出”费用报销“，“关联核销单号”字段放开编辑；
         */

        boolean dataExists = itemList.stream().anyMatch(item -> !StringUtils.equals(item.getDeductionType(),DiscountConstant.DEDUCTION_TYPE_PROPER_DEDUCTION));
        if (dataExists) {
            List<Long> itemIds = itemList.stream()
                    .map(DiffFormBillItem::getId)
                    .collect(Collectors.toList());

            List<BigDecimal> itemIndexList = itemList.stream().filter(item -> !StringUtils.equals(item.getDeductionType(),DiscountConstant.DEDUCTION_TYPE_PROPER_DEDUCTION))
                    .map(DiffFormBillItem::getItemIndex).toList();

            // 使用 ListUtil.partition 进行分批
            List<List<Long>> partitions = ListUtil.partition(itemIds, 1000);

            List<String> ar07BizIdList = partitions.stream()
                    .flatMap(batchIds -> {
                        // 先查询每个ParentItemId对应的最大id
                        List<Map<String, Object>> maxIds = diffFormReductionDetailService.listMaps(
                                new QueryWrapper<DiffFormReductionDetail>()
                                        .select("parent_item_id", "MAX(id) as max_id")
                                        .in("parent_item_id", batchIds)
                                        .groupBy("parent_item_id")
                        );

                        // 如果有需要，再根据这些最大id查询完整的记录
                        List<Long> maxIdList = maxIds.stream()
                                .map(map -> ((Number) map.get("max_id")).longValue())
                                .collect(Collectors.toList());

                        if (maxIdList.isEmpty()) {
                            // 如果为空，返回空的Stream
                            return Stream.empty();
                        }

                        return diffFormReductionDetailService.list(
                                        new LambdaQueryWrapper<DiffFormReductionDetail>()
                                                .in(DiffFormReductionDetail::getId, maxIdList)
                                ).stream()
                                .map(DiffFormReductionDetail::getBusinessId);
                    })
                    .distinct()
                    .toList();


            if(CollUtil.isEmpty(ar07BizIdList) || (CollUtil.isNotEmpty(ar07BizIdList) && BatchFormUtils.existsInProc(ar07BizIdList))){
                log.info("存在扣费差异审批未完成：{}", JSONUtil.toJsonStr(ar07BizIdList));
                String messageTemplate = switch (checkType) {
                    case "0" -> "序号为{0}的扣费差异审批未完成，不可报销!";
                    case "1" -> "序号为{0}的扣费差异审批未完成，不可维护报销单号!";
                    default -> throw new IllegalArgumentException("未知的checkType类型: " + checkType);
                };

                return MessageFormat.format(messageTemplate, itemIndexList);
            }
        }

        if (StringUtils.equals(checkType, "0")) {
            //报销需要继续校验： “是否错扣”=非错扣的行，费用投入小类是否全部有值，否则报错：序号XXX、XXX未选择费用投入小类
            List<BigDecimal> itemIds = itemList.stream().filter(item ->
                    StringUtils.equals(item.getDeductionType(),DiscountConstant.DEDUCTION_TYPE_PROPER_DEDUCTION)
                            && StringUtils.isEmpty(item.getCostSubType())).map(DiffFormBillItem::getItemIndex).toList();
            if(CollUtil.isNotEmpty(itemIds)){
                return MessageFormat.format("序号{0}未选择费用投入小类!", itemIds);
            }

            //继续校验：“是否错扣”=非错扣的行，费用投入小类是否能提炼出完全一致的值，否则报错：所选费用明细的费用投入小类不完全一致，请重新确认,为空的不校验
            String costSubTypeTxt= String.join(AcrcConstant.STR_CONNECTOR, itemList.stream().filter(item ->
                            StringUtils.equals(item.getDeductionType(),DiscountConstant.DEDUCTION_TYPE_PROPER_DEDUCTION)
                    && StringUtils.isNotEmpty(item.getCostSubType()))
                    .map(DiffFormBillItem::getCostSubType).distinct().toList());
            if (StringUtils.isNotEmpty(costSubTypeTxt)) {
                List<String> costSubTypeList = TicketDiscountUtils.extractCostSubType(costSubTypeTxt);
                if(CollUtil.isEmpty(costSubTypeList)){
                    return "所选费用明细的费用投入小类不完全一致，请重新确认!";
                }
            }
        }

        return StringUtils.EMPTY;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Fssc2ReturnMessage confirmReimburse(String businessId, ReimburseDataVO data) {
        if(CollUtil.isEmpty(data.getBillItems()) || CollUtil.isEmpty(data.getActData())){
            throw new ServiceException("需要报销的票折数据及活动单信息不能为空！");
        }
        List<String> applyNoList = data.getActData().stream().map(BillDiscountApplyFormInfoDto::getApplyNo)
                .filter(StringUtils::isNotEmpty).distinct().toList();
        if(CollUtil.isNotEmpty(applyNoList) && applyNoList.size()>1){
            throw new ServiceException("只能选择一个活动单报销！");
        }

        //加锁
        List<String> effectBizIdList = data.getBillItems().stream().map(DiffFormBillItem::getBusinessId).filter(StringUtils::isNotEmpty).distinct().toList();
        TicketDiscountUtils.batchAddLock(effectBizIdList);

        String procType = StringUtils.EMPTY;
        Fssc2ReturnMessage result = fssc2Service.createMarketingReimbForm(convertReimburseData(procType, data));
        if(ObjectUtil.isNotEmpty(result) && CommonConstants.SUCCESS.equals(result.getResult())){
            String reimburseBizId = result.getBusinessId();
            //保存关联报销关系
            saveReimbProcInfo(reimburseBizId, procType, applyNoList.getFirst(), data.getBillItems());
            return result;
        }
        return result;
    }

    @Override
    public List<CfgLoanBusinessReason> getOrderTypeDataByBillItem(DiffFormBillItem billItem) {
        if(ObjectUtil.isEmpty(billItem)){
            return Collections.emptyList();
        }

        String deductionType = billItem.getDeductionType();
        List<CfgLoanBusinessReason> list = cfgDiscountTypeModeService.getOrderTypeDataByDeductionType(
                AcrcProcTypeEnum.AR05.getProcType(), deductionType);
        if(CollUtil.isEmpty(list)){
            return Collections.emptyList();
        }

        String businessId = billItem.getBusinessId();
        DiffFormBatchHead head = diffFormBatchHeadService.searchBatchHead(businessId);
        if(ObjectUtil.isEmpty(head)){
            return list;
        }

        String filterValue = 1 == NumberUtil.nullToZero(head.getDisplayDiscount())
                ? DiscountConstant.DISPLAY_INVOICE_DISCOUNT_DESC_YES : DiscountConstant.DISPLAY_INVOICE_DISCOUNT_DESC_NO;

        return list.stream().filter(
                obj -> StringUtils.contains(obj.getOrderTypeTxt(), filterValue)).toList();


    }

    @Override
    public ContractTermDetailDTO showContractTermDetail(DiffFormBillItem billItem) {
        if(ObjectUtil.isEmpty(billItem)){
            return null;
        }
        String businessId = billItem.getBusinessId();
        DiffFormBatchHead head = diffFormBatchHeadService.searchBatchHead(businessId);
        if(ObjectUtil.isEmpty(head)){
            return null;
        }
        String vkorg = head.getSalesOrg();
        String sys = head.getSys();
        ContractTermFilterVO filter = new ContractTermFilterVO();
        filter.setVkorg(vkorg);
        filter.setSys(sys);
        filter.setDeductType(DiscountConstant.DEDUCTION_TYPE_TICKET);
        List<ContractTermDetailDTO> list = fssc2Service.queryContractTermDetail(filter);
        if(CollUtil.isEmpty(list)){
            return null;
        }
        String contractKey = String.join("-", billItem.getContractTermsId(),
                billItem.getContractTermsSubId(), billItem.getOrderId());
        ContractTermDetailDTO result = list.stream().filter(
                obj -> StringUtils.equals(
                        String.join("-", obj.getContractTermsId(), obj.getContractTermsSubId(), obj.getOrderid()),
                        contractKey)).findFirst().orElse(null);
        if(ObjectUtil.isNotEmpty(result)){
            Map<String, Map<String, String>> output = DictUtil.getDictDataMap(true,
                    DictConstant.ACRC_CONTRACT_COST_TYPE);
            Map<String, String> costTypeMap = output.get(StringUtils.toCamelCase(DictConstant.ACRC_CONTRACT_COST_TYPE));
            result.setCostTypeTxt(costTypeMap.get(result.getCostType()));
        }
        return result;
    }

    @Override
    public void setBillProcField(String businessId, String node) {
        // 查询公共表头
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        // 查询对账业务表头信息
        DiffFormBatchHead formBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        // 行项目数据信息
        List<DiffFormBillItem> itemList = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId));

        if (CollUtil.isNotEmpty(itemList)) {
            //是否存在需人工确认的有条件返利
            int contractConfirmFlag = itemList.stream().anyMatch(
                    item -> StringUtils.equals(item.getRebateNeedConfirm(), CommonConstants.YES_FLAG)) ? 1 : 0;
            //是否存在超可扣金额的有条件返利
            int deductionAmtFlag = itemList.stream().anyMatch(
                    item -> 1== TicketDiscountUtils.judgeDeductionAmtFlag(item)) ? 1 : 0;
            //是否存在需冲销的合同费用 费用明细中是否合同内费用为是且对应合同条款费用分类为合约内费用的行
            int writeoffFlag = itemList.stream().anyMatch(
                    item -> 1 == NumberUtil.nullToZero(item.getContractFeeFlag()) &&
                            StringUtils.equals(item.getSimplify(), DiscountConstant.SIMPLIFY_CONTRACTUAL_COSTS)) ? 1 : 0;

            //是否手工关联核销单号
            int manualReimbFlag = itemList.stream().anyMatch(
                    item -> 1 == NumberUtil.nullToZero(item.getManualReimbFlag())
                            || 1 == NumberUtil.nullToZero(item.getManualLoanFlag()) ) ? 1 : 0;
            //是否包含错扣
            int ckFlag = itemList.stream().anyMatch(
                    item -> StringUtils.equals(item.getDeductionType(), DiscountConstant.DEDUCTION_TYPE_INCORRECT_DEDUCTION))
                    ? 1 : 0;
            //所有收退货数据已匹配
            int rrDataMtchFlag = TicketDiscountUtils.isSettlementDataMtched(head.getBatchNo()) ? 1 : 0;
            //是否包含暂扣款
            int zkFlag = itemList.stream().anyMatch(
                    item -> StringUtils.equals(item.getDeductionType(), DiscountConstant.DEDUCTION_TYPE_WITHHELD))
                    ? 1 : 0;
            //修改是否错扣/处理方式
            int modifyCkFlag = 0;
            //是否存在超可扣金额的合同费用
            int excessAmountFlag = itemList.stream().anyMatch(
                    item -> 1 == NumberUtil.nullToZero(item.getOverDeductibleFlag())) ? 1 :0;

            //是否业务原因均已匹配 未被拆分的原始行及有拆分标记的拆分行“订单原因”字段均有值
            boolean completeBusiReasonFlag = true;

            //是否合同条款均已匹配 未被拆分的原始行及有拆分标记的拆分行是否合同内费用为是的，合同条款编号必须有值
            boolean completeContractFlag = true;

            for(DiffFormBillItem item : itemList){
                if(!item.isHasSplit()){
                    if (StringUtils.isEmpty(item.getOrderReason())) {
                        completeBusiReasonFlag = false;
                    }
                    if(1 == NumberUtil.nullToZero(item.getContractFeeFlag()) && StringUtils.isEmpty(item.getContractTermsId())){
                        completeContractFlag = false;
                    }
                }
            }

            formBatchHead.setContractConfirmFlag(contractConfirmFlag);
            formBatchHead.setDeductionAmtFlag(deductionAmtFlag);
            formBatchHead.setWriteoffFlag(writeoffFlag);
            formBatchHead.setManualReimbFlag(manualReimbFlag);

            formBatchHead.setCkFlag(ckFlag);
            formBatchHead.setRrDataMtchFlag(rrDataMtchFlag);
            formBatchHead.setZkFlag(zkFlag);
            formBatchHead.setModifyCkFlag(modifyCkFlag);
            formBatchHead.setExcessAmountFlag(excessAmountFlag);
            formBatchHead.setCompleteBusiReasonFlag(completeBusiReasonFlag);
            formBatchHead.setCompleteContractFlag(completeContractFlag);

            int contractAccrueFlag = 0;
            log.info("设置待确认界面合同费用（计提）标志：{}---{}----{}", businessId, contractAccrueFlag,node);
            if (StringUtils.isNotEmpty(node) && DiscountConstant.NODE_HANDLE_DIFF.equals(node)) {
                //是否新增合同费用（计提）:若差异处理节点提交时，待确认界面存在“是否合同内费用”=是，且条款中“费用分类”=01-合约内费用的数据，则为是；否则为否（1-true；0-false）
                //修改判断逻辑：是否有是否合同内费用”=是，且条款中“费用分类”=01-合约内费用的数据，未生成冲销凭证 2026-2-11 10:13:08-ymr
                contractAccrueFlag = itemList.stream().anyMatch(item ->
                        1 == NumberUtil.nullToZero(item.getContractFeeFlag())
                                && StringUtils.equals(item.getSimplify(), DiscountConstant.SIMPLIFY_CONTRACTUAL_COSTS)
                                && StringUtils.isEmpty(item.getContractCxVoucher()))  ? 1 : 0;
                formBatchHead.setContractAccrueFlag(contractAccrueFlag);
                log.info("设置待确认界面合同费用（计提）标志：{}---{}", businessId, contractAccrueFlag);
            }

            diffFormBatchHeadService.updateById(formBatchHead);
            // 更新流程公共表头
            head.setDiffFormBatchHead(formBatchHead);
            processService.updateDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean handleBillReimburseProc(Fssc2ReimbInfo fssc2ReimbInfo) {
        log.info("处理2.0报销单：{}", fssc2ReimbInfo);

        String status = fssc2ReimbInfo.getStatus();
        String ccp3BusinessId = fssc2ReimbInfo.getCcp3BusinessId();
        String reimbBizId = fssc2ReimbInfo.getBusinessId();
        String paymentMethod = fssc2ReimbInfo.getPaymentMethod();
        String paymentMethodTxt = fssc2ReimbInfo.getPaymentMethodTxt();

        // 参数校验
        if (StringUtils.isEmpty(reimbBizId) || StringUtils.isEmpty(ccp3BusinessId)) {
            throw new ServiceException("2.0报销单号和3.0票折流程单号不能为空！");
        }

        // 构建更新条件,因为拍综合报销会勾选其他单据行项目一起报销，所以更新条件不能加票折单号
        LambdaUpdateWrapper<DiffFormBillReimbRelation> updateWrapper = new LambdaUpdateWrapper<DiffFormBillReimbRelation>()
                .eq(DiffFormBillReimbRelation::getReimbBusinessId, reimbBizId);

        // 删除草稿
        if (StringUtils.isEmpty(status)) {
            if(handleReimbAmt(status, reimbBizId, fssc2ReimbInfo.getLoanDetailList()) && reimbRelationService.remove(updateWrapper)){
                return true;
            }else{
                //设置事务回滚
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return false;
            }
        }

        // 处理不同状态
        switch (status) {
            // 作废
            case "3":
                return reimbRelationService.update(updateWrapper
                        .set(DiffFormBillReimbRelation::getProcStatus, "作废")
                        .set(DiffFormBillReimbRelation::getDeleteFlag, 0)
                        .set(StringUtils.isNotEmpty(paymentMethod), DiffFormBillReimbRelation::getPaymentMethod, paymentMethod)
                        .set(StringUtils.isNotEmpty(paymentMethodTxt), DiffFormBillReimbRelation::getPaymentMethodTxt, paymentMethodTxt));
            // 审批中
            case "0":
                return reimbRelationService.update(updateWrapper
                        .set(DiffFormBillReimbRelation::getProcStatus, "审批中")
                        .set(DiffFormBillReimbRelation::getDeleteFlag, 0)
                        .set(StringUtils.isNotEmpty(paymentMethod), DiffFormBillReimbRelation::getPaymentMethod, paymentMethod)
                        .set(StringUtils.isNotEmpty(paymentMethodTxt), DiffFormBillReimbRelation::getPaymentMethodTxt, paymentMethodTxt));
            // 审批完成
            case "1":
                List<Fssc2OnLoanDetail> loanDetailList = fssc2ReimbInfo.getLoanDetailList();
                if (CollUtil.isEmpty(loanDetailList)) {
                    throw new ServiceException("2.0报销单审批完成时，报销明细不能为空！");
                }
                
                boolean updateResult = reimbRelationService.update(updateWrapper
                        .set(DiffFormBillReimbRelation::getProcStatus, "审批完成")
                        .set(DiffFormBillReimbRelation::getDeleteFlag, 0)
                        .set(StringUtils.isNotEmpty(paymentMethod), DiffFormBillReimbRelation::getPaymentMethod, paymentMethod)
                        .set(StringUtils.isNotEmpty(paymentMethodTxt), DiffFormBillReimbRelation::getPaymentMethodTxt, paymentMethodTxt));
                
                // 处理报销金额
                boolean handleAmountResult = handleReimbAmt(status, reimbBizId, fssc2ReimbInfo.getLoanDetailList());
                
                if(updateResult && handleAmountResult) {
                    return true;
                }else{
                    //设置事务回滚
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    return false;
                }

            default:
                return true;
        }
    }

    /**
     * @MethodName: handleReimbAmt
     * @Description: 处理报销金额
     * @Author: yangmingrui
     * @Date: 2025/12/18 16:13
     * @param: reimbBizId
     * @param: ccp3BusinessId
     * @param: reimbAmount
     * @return: boolean
     */
    private boolean handleReimbAmt(String status, String reimbBizId, List<Fssc2OnLoanDetail> loanDetailList){
        if (StringUtils.isNotEmpty(status)) {
            //把报销金额分摊到行项目中
            if(CollUtil.isEmpty(loanDetailList)){
                throw new ServiceException("报销明细信息为空！");
            }

            List<String> billBizIdList = loanDetailList.stream().map(Fssc2OnLoanDetail::getBrcrid).filter(StringUtils::isNotEmpty).distinct().toList();

            List<DiffFormBillItem> itemList = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                    .in(DiffFormBillItem::getBusinessId, billBizIdList));
            if(CollUtil.isEmpty(itemList)){
                throw new ServiceException("未查询到票折费用行项目信息！");
            }
            //将reimbRelationList中的billBusinessId和billItemId用&连接形成Set<String>
            Map<String, Fssc2OnLoanDetail> loanDetailMap = loanDetailList.stream().collect(Collectors.toMap(
                    loanDetail -> String.join(AcrcConstant.STR_CONNECTOR, loanDetail.getBrcrid(), loanDetail.getBrcritemnum()),
                    loanDetail -> loanDetail));
            //用keySet过滤itemList
            List<DiffFormBillItem> filterItemList = itemList.stream().filter(item ->
                    loanDetailMap.containsKey(String.join(AcrcConstant.STR_CONNECTOR, item.getBusinessId(),
                            String.valueOf(NumberUtil.nullToZero(item.getId()))))).collect(Collectors.toList());
            if(CollUtil.isEmpty(filterItemList)){
                throw new ServiceException("未查询到报销单关联的票折行项目信息！");
            }
            for(DiffFormBillItem item : filterItemList){
                //扣费金额
                BigDecimal splitAmt = NumberUtil.nullToZero(item.getSplitAmount());
                BigDecimal buckleAmt = NumberUtil.nullToZero(item.getBuckleAmount());
                BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
                String itemKey = String.join(AcrcConstant.STR_CONNECTOR, item.getBusinessId(),
                        String.valueOf(NumberUtil.nullToZero(item.getId())));
                Fssc2OnLoanDetail loanDetail = loanDetailMap.get(itemKey);
                if (ObjectUtil.isNotEmpty(loanDetail)) {
                    //报销金额
                    BigDecimal reimbAmt = NumberUtil.nullToZero(loanDetail.getReamount());
                    //已解决金额
                    BigDecimal resolvedAmt = NumberUtil.nullToZero(item.getResolvedAmount());
                    log.info("处理报销金额：feeAmt={},reimbAmt={},resolvedAmt={}", feeAmt,reimbAmt,resolvedAmt);
                    item.setResolvedAmount(NumberUtil.add(resolvedAmt, TicketDiscountUtils.sameSymbol(feeAmt, reimbAmt)));
                    boolean isResolved = feeAmt.abs().compareTo(NumberUtil.nullToZero(item.getResolvedAmount()).abs()) <= 0;
                    item.setResolvedFlag(isResolved ? 1 : 0);
                    item.setResolvedDate(isResolved ? DateUtils.getNowDate() : null);
                    if (isResolved) {
                        item.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                    }
                }
                if(StringUtils.isEmpty(status)){
                    item.setRefundType(null);
                }
            }
            //处理原始行项目是否解决标识
            TicketDiscountUtils.handleOriginalItemResolvedFlag(itemList, filterItemList);
            log.info("保存处理报销金额结果：{}", JSONUtil.toJsonStr(filterItemList));
            return diffFormBillItemService.saveOrUpdateBatch(filterItemList);
        }else{
            List<DiffFormBillReimbRelation> reimbList = reimbRelationService.list(new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                    .eq(DiffFormBillReimbRelation::getReimbBusinessId, reimbBizId));
            if(CollUtil.isNotEmpty(reimbList)){
                List<Long> idList = reimbList.stream().map(DiffFormBillReimbRelation::getBillItemId).toList();
                if(CollUtil.isNotEmpty(idList)){
                    List<DiffFormBillItem> billItemList = new ArrayList<>();
                    // 每1000个ID查询一次
                    List<List<Long>> partitions = ListUtil.partition(idList, 1000);
                    for (List<Long> partition : partitions) {
                        List<DiffFormBillItem> partList = diffFormBillItemService.list(
                                new LambdaQueryWrapper<DiffFormBillItem>()
                                        .in(DiffFormBillItem::getId, partition)
                        );
                        CollUtil.addAll(billItemList, partList);
                    }
                    if(CollUtil.isNotEmpty(billItemList)){
                        for(DiffFormBillItem item : billItemList){
                            item.setManualReimbFlag(null);
                            item.setEpmBusinessId(null);
                            item.setEpmStatus(null);
                            item.setRefundType(null);
                        }
                        return diffFormBillItemService.saveOrUpdateBatch(billItemList);
                    }
                }
            }
            return true;
        }
    }

    @Override
    public RuleResultMsg verifyReductionDiffItem(List<DiffFormBillItem> items) {
        RuleResultMsg resultMsg = new RuleResultMsg();
        List<String> busIdList = items.stream().map(DiffFormBillItem::getDiffApproveBid)
                .filter(StringUtils::isNotEmpty).toList();
        if(CollUtil.isEmpty(busIdList)){
            return resultMsg;
        }
        Map<String, String> procMap = BatchFormUtils.getProcStatus(busIdList);

        if(CollUtil.isNotEmpty(procMap)){
            // 1. 过滤出值不是 "1" 或 "3" 的单据,即审批中的单据
            List<BigDecimal> invalidIndex = items.stream().filter(item -> StringUtils.isNotEmpty(item.getDiffApproveBid())
                            && !ProcessConstants.Status.COMPLETED.getState().equals(procMap.get(item.getDiffApproveBid()))
                            && !ProcessConstants.Status.CANCELED.getState().equals(procMap.get(item.getDiffApproveBid())))
                    .map(DiffFormBillItem::getItemIndex)
                    .collect(Collectors.toList());

            // 2. 如果存在无效条目则抛出异常
            if (CollUtil.isNotEmpty(invalidIndex)) {
                String formattedIndex = invalidIndex.stream()
                        .map(index -> {
                            // 如果是整数，去掉小数点后的0
                            if (index.stripTrailingZeros().scale() <= 0) {
                                return index.toBigInteger().toString();
                            }
                            return index.toString();
                        })
                        .collect(Collectors.joining(", "));
                resultMsg.setEmType(AcrcConstant.MSG_TYPE_ERROR);
                resultMsg.setEmMsg(StringUtils.format("序号{}存在审批中的扣费差异审批流程！",formattedIndex));
                return resultMsg;
            }

            if(items.stream().anyMatch(item -> StringUtils.isNotEmpty(item.getDiffApproveBid())
            && ProcessConstants.Status.COMPLETED.getState().equals(procMap.get(item.getDiffApproveBid())))){
                resultMsg.setEmType(AcrcConstant.MSG_TYPE_WARNING);
                resultMsg.setEmMsg("存在审批完成的扣费差异审批流程，请确认是否需重新发起审批");
                return resultMsg;
            }
        }

        return resultMsg;
    }

    @Override
    public RuleResultMsg verifyRelateReturnItem(List<DiffFormBillItem> items) {
        RuleResultMsg resultMsg = new RuleResultMsg();

        // 1. 过滤出需要校验的负值条目
        List<DiffFormBillItem> negItems = items.stream()
                .filter(item -> !item.isHasSplit()
                        && (NumberUtil.nullToZero(item.getBuckleAmount()).compareTo(BigDecimal.ZERO) < 0
                        || NumberUtil.nullToZero(item.getSplitAmount()).compareTo(BigDecimal.ZERO) < 0))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(negItems)) {
            return resultMsg;
        }

        // 2. 收集有审批ID和无审批ID的条目
        List<DiffFormBillItem> itemsWithBid = new ArrayList<>();
        List<DiffFormBillItem> itemsWithoutBid = new ArrayList<>();

        for (DiffFormBillItem item : negItems) {
            if (StringUtils.isNotEmpty(item.getDiffApproveBid())) {
                itemsWithBid.add(item);
            } else {
                itemsWithoutBid.add(item);
            }
        }

        // 3. 收集所有无效条目序号
        List<BigDecimal> invalidIndexes = itemsWithoutBid.stream()
                .map(DiffFormBillItem::getItemIndex)
                .collect(Collectors.toCollection(ArrayList::new));

        // 4. 检查有审批ID的条目
        if (CollUtil.isNotEmpty(itemsWithBid)) {
            // 获取所有审批ID并去重
            List<String> busIdList = itemsWithBid.stream()
                    .map(DiffFormBillItem::getDiffApproveBid)
                    .distinct()
                    .collect(Collectors.toList());

            // 批量查询审批状态
            Map<String, String> procMap = BatchFormUtils.getProcStatus(busIdList);

            // 找出审批未完成的条目
            itemsWithBid.stream()
                    .filter(item -> {
                        String status = procMap.get(item.getDiffApproveBid());
                        return !ProcessConstants.Status.COMPLETED.getState().equals(status)
                                && !ProcessConstants.Status.CANCELED.getState().equals(status);
                    })
                    .map(DiffFormBillItem::getItemIndex)
                    .forEach(invalidIndexes::add);
        }

        // 5. 如果有无效条目，构造错误信息
        if (CollUtil.isNotEmpty(invalidIndexes)) {
            String formattedIndex = invalidIndexes.stream()
                    .distinct()
                    .sorted()
                    .map(index -> index.stripTrailingZeros().scale() <= 0
                            ? index.toBigInteger().toString()
                            : index.toString())
                    .collect(Collectors.joining(", "));

            resultMsg.setEmType(AcrcConstant.MSG_TYPE_ERROR);
            resultMsg.setEmMsg(StringUtils.format("序号{}扣费差异审批未完成，不可关联返还！", formattedIndex));
        }

        return resultMsg;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean fillContractInfo(DiffFormBillItem item) {
        if(ObjectUtil.isEmpty(item)){
            return false;
        }

        if(StringUtils.equals(CommonConstants.YES_FLAG, item.getRebateNeedConfirm())){
            return false;
        }

        String businessId = item.getBusinessId();
        DiffFormBatchHead head = diffFormBatchHeadService.searchBatchHead(businessId);
        if(ObjectUtil.isEmpty(head)){
            return false;
        }

        //先删除当前行扣费记录，避免重复计算
        deductDetailService.remove(new LambdaQueryWrapper<AcrcFormContractDeductDetail>()
                .eq(AcrcFormContractDeductDetail::getBusinessId, businessId)
                .eq(AcrcFormContractDeductDetail::getItemId, item.getId()));

        //合同条款计提信息
        String vkorg = head.getSalesOrg();
        String cust = head.getCust();
        List<ContractTermItemDTO> accrueList = fssc2Service.queryContractAccrueInfo(vkorg, cust, null);
        Map<String, List<ContractTermItemDTO>> accrueMap = new HashMap<>();
        if(ObjectUtil.isNotEmpty(accrueList)){
            accrueMap = accrueList.stream().collect(
                    Collectors.groupingBy(obj -> String.join(AcrcConstant.STR_CONNECTOR,
                            obj.getContractTermsId(),
                            obj.getContractTermsSubId(),
                            obj.getOrderid())));
        }
        //设置返利信息，可扣金额等
        Map<String, BigDecimal> deductMap = TicketDiscountUtils.getDeductionRecords(head);
        IHandleBillItemService service = (IHandleBillItemService) AopContext.currentProxy();
        ContractTermDetailDTO contractTerm = service.showContractTermDetail(item);
        TicketDiscountUtils.setRebateInfo(item, contractTerm, accrueMap, deductMap);
        diffFormBillItemService.saveOrUpdate(item);
        service.handleDeductRecords(businessId);
        return true;
    }

    @Override
    public void handleDeductRecords(String businessId) {
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        //删除扣费明细
        deductDetailService.remove(new LambdaQueryWrapper<AcrcFormContractDeductDetail>()
                .eq(AcrcFormContractDeductDetail::getBusinessId, businessId));
        //保存最新的扣费记录
        List<DiffFormBillItem> list = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId)
                .eq(DiffFormBillItem::getContractFeeFlag, 1));
        if(CollUtil.isNotEmpty(list)){
            List<AcrcFormContractDeductDetail> recordList = TicketDiscountUtils.convertToDeductRecords(head, list);
            if(CollUtil.isNotEmpty(recordList)){
                if(!deductDetailService.saveOrUpdateBatch(recordList)){
                    log.info("保存扣费记录失败！");
                    throw new ServiceException("保存扣费记录失败！");
                }
            }
        }
    }

    @Override
    public List<MasterData> getLittleCostType(String year, String littleCostTypeTxt) {
        MasterData ccMasterData = new MasterData(DiscountConstant.CXMLL_CODE_CC, DiscountConstant.CXMLL_DESC_CC);
        // 从服务获取数据
        List<MasterData> list = fssc2Service.getLittleCostType(year, littleCostTypeTxt);

        // 创建一个LinkedHashMap，用于根据label去重，并保留插入顺序
        Map<String, MasterData> map = new LinkedHashMap<>();

        // 先放入固定的ccMasterData
        String ccLabel = ccMasterData.getLabel() == null ? "" : ccMasterData.getLabel();
        map.put(ccLabel, ccMasterData);

        // 遍历从服务获取的列表，如果label不在map中，则放入
        if (CollUtil.isNotEmpty(list)) {
            for (MasterData data : list) {
                String label = data.getLabel() == null ? "" : data.getLabel();
                // 如果map中已经存在该label，则跳过，这样保证了先放入的ccMasterData不会被覆盖
                if (!map.containsKey(label)) {
                    map.put(label, data);
                }
            }
        }

        // 返回map中的所有值，即为去重后的列表
        return new ArrayList<>(map.values());
    }

    @Override
    public String getReimbUrl(String reimbBusinessId, String type) {
        if (StringUtils.isEmpty(reimbBusinessId)) {
            return StringUtils.EMPTY;
        }

        try {
            // 获取所有必要参数
            Map<String, String> params = getReimbUrlParams(reimbBusinessId);
            if (ObjectUtil.isEmpty(params)) {
                return StringUtils.EMPTY;
            }

            // 构建并返回URL
            return buildReimbUrl(params, type);

        } catch (Exception e) {
            log.error("获取EPM报销单加密地址失败！", e);
            throw new ServiceException("获取EPM报销单加密地址失败！");
        }
    }

    private Map<String, String> getReimbUrlParams(String reimbBusinessId) throws Exception {
        // 获取配置
        String epmHost = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + AcrcMuleRequestUriConstant.FSSC2_DOMAIN_URL);
        String encryptKey = epmEncryptKey;

        // 确定流程类型和路径
        String path = null;
        String procType = null;

        if (reimbBusinessId.contains(DiscountConstant.FSSC2_PROC_TYPE_E02)) {
            procType = DiscountConstant.FSSC2_PROC_TYPE_E02;
            path = "actv";
        } else if (reimbBusinessId.contains(DiscountConstant.FSSC2_PROC_TYPE_E07)) {
            procType = DiscountConstant.FSSC2_PROC_TYPE_E07;
            path = "prom";
        } else if (reimbBusinessId.contains(DiscountConstant.FSSC2_PROC_TYPE_E11)) {
            procType = DiscountConstant.FSSC2_PROC_TYPE_E11;
            path = "actv";
        } else if (reimbBusinessId.contains(DiscountConstant.FSSC2_PROC_TYPE_E17)) {
            procType = DiscountConstant.FSSC2_PROC_TYPE_E17;
            path = "actv";
        }

        if (StringUtils.isEmpty(procType)) {
            return null;
        }

        // 生成SSO票据
        String userName = SecurityContextHolder.getUserName();
        String dateStr = DateUtils.parseDateToStr("yyyyMMddHHmmss", new Date());
        log.info("生成SSO票据：userName={},dateStr={},encryptKey={}", userName, dateStr, encryptKey);
        String ssoTicket = EncryptUtils.aesEncrypt(
                userName + "@@" + dateStr,
                encryptKey, EncryptUtils.AESCBCPKCS7Padding, EncryptUtils.IV_SPEC_STR
        );

        // 返回所有参数
        Map<String, String> params = new HashMap<>();
        params.put("epmHost", epmHost);
        params.put("businessId", reimbBusinessId);
        params.put("procType", procType);
        params.put("path", path);
        params.put("ssoTicket", ssoTicket);

        log.info("EPM2系统参数：epmHost={},businessId={},procType={},path={},ssoTicket={},encryptKey={}",
                epmHost, reimbBusinessId, procType, path, ssoTicket, encryptKey);

        return params;
    }

    private String buildReimbUrl(Map<String, String> params, String type) {
        if (AcrcConstant.URL_TYPE_HIS.equals(type)) {
            return String.format(
                    "%s/form~me/%s/index.html?businessId=%s&procType=%s&status=6&from=HIS&source=ProcHisRep&ISEXEC=N&saml2=disabled&sso_ticket=%s#/formMain",
                    params.get("epmHost"),
                    params.get("path"),
                    params.get("businessId"),
                    params.get("procType"),
                    params.get("ssoTicket")
            );
        }else if (AcrcConstant.URL_TYPE_TODO.equals(type)){
            return String.format(
                    "%s/form~me/%s/index.html?businessId=%s&procType=%s&status=5&saml2=disabled&sso_ticket=%s#/formMain",
                    params.get("epmHost"),
                    params.get("path"),
                    params.get("businessId"),
                    params.get("procType"),
                    params.get("ssoTicket")
            );
        }
        return StringUtils.EMPTY;
    }

    @Override
    public void sendMsgAdjustContractDeduct(String businessId) {
        //修正受影响的扣费记录信息
        List<String> adjustList = TicketDiscountUtils.getNeedAdjustList(businessId);
        if(CollUtil.isNotEmpty(adjustList)){
            adjustList.forEach(busId -> {
                log.info("发送修正合同扣费消息:{}", busId);
                RabbitmqMessageEntity<String> messageEntity = new RabbitmqMessageEntity<>();
                messageEntity.setMessageId(IdUtil.fastUUID());
                messageEntity.setTimestamp(DateUtil.now());
                messageEntity.setServiceDescription("修正合同扣费");
                messageEntity.setRoutingKey(RabbitmqAdjustContractDeductConfig.ROUTING_KEY_ADJUST_CONTRACT_DEDUCT);
                messageEntity.setData(busId);
                adjustContractDeductProducer.sendMessage(messageEntity);
            });
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean adjustContractDeduct(String businessId) {
        log.info("开始修正合同扣费,adjustContractDeduct:{}", businessId);
        DiffFormBatchHead formBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        List<DiffFormBillItem> items = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId));
        if(ObjectUtil.isEmpty(formBatchHead) || CollUtil.isEmpty(items)){
            log.info("合同扣费数据不存在！{}", businessId);
            return false;
        }

        //先删除当前行扣费记录，避免重复计算
        if(deductDetailService.remove(new LambdaQueryWrapper<AcrcFormContractDeductDetail>()
                .eq(AcrcFormContractDeductDetail::getBusinessId, businessId))){
            String vkorg = formBatchHead.getSalesOrg();
            String kdgrp = formBatchHead.getSys();
            String cust = formBatchHead.getCust();
            String bu = formBatchHead.getBu();

            //合同条款计提信息
            List<ContractTermItemDTO> accrueList = fssc2Service.queryContractAccrueInfo(vkorg, cust, null);
            Map<String, List<ContractTermItemDTO>> accrueMap = new HashMap<>();
            if(ObjectUtil.isNotEmpty(accrueList)){
                accrueMap = accrueList.stream().collect(
                        Collectors.groupingBy(obj -> String.join(AcrcConstant.STR_CONNECTOR,
                                obj.getContractTermsId(),
                                obj.getContractTermsSubId(),
                                obj.getOrderid())));
            }

            //扣费信息
            Map<String, BigDecimal> deductMap = TicketDiscountUtils.getDeductionRecords(formBatchHead);

            //查询2.0合同条款
            ContractTermFilterVO contractFilter = new ContractTermFilterVO();
            contractFilter.setVkorg(vkorg);
            contractFilter.setSys(kdgrp);
            //票折查询合同费用查扣款方式是票扣的
            contractFilter.setDeductType(DiscountConstant.DEDUCTION_TYPE_TICKET);
            List<ContractTermDetailDTO> contractTermList = fssc2Service.queryContractTermDetail(contractFilter);
            Map<String, ContractTermDetailDTO> contractTermMap = new HashMap<>();
            if (CollUtil.isNotEmpty(contractTermList)) {
                contractTermMap = contractTermList.stream().collect(
                        Collectors.toMap(obj -> String.join(AcrcConstant.STR_CONNECTOR,
                                obj.getContractTermsId(),
                                obj.getContractTermsSubId(),
                                obj.getOrderid()), obj -> obj));
            }

            for (DiffFormBillItem item : items) {
                if(1 == NumberUtil.nullToZero(item.getContractFeeFlag()) && !item.isHasSplit()){
                    String itemKey = String.join(AcrcConstant.STR_CONNECTOR,
                            item.getContractTermsId(), item.getContractTermsSubId(), item.getOrderId());
                    ContractTermDetailDTO contractTerm = contractTermMap.get(itemKey);
                    //设置返利信息，可扣金额等
                    TicketDiscountUtils.setRebateInfo(item, contractTerm, accrueMap, deductMap);
                    //每一行都需要加入已扣map
                    String deductKey = String.join(AcrcConstant.STR_CONNECTOR, item.getContractTermsId(),
                            item.getContractTermsSubId(), item.getOrderId());
                    BigDecimal deductAmount = NumberUtil.nullToZero(item.getBuckleAmount()).multiply(new BigDecimal("-1"));
                    if(!deductMap.containsKey(deductKey)){
                        deductMap.put(deductKey, deductAmount);
                    }else{
                        deductMap.put(deductKey, NumberUtil.nullToZero(deductMap.get(deductKey)).add(deductAmount));
                    }
                    TicketDiscountUtils.judgeOverDeductibleFlag(item);
                }
            }

            //是否存在超可扣金额的有条件返利
            int deductionAmtFlag = items.stream().anyMatch(
                    item -> 1== TicketDiscountUtils.judgeDeductionAmtFlag(item)) ? 1 : 0;
            //是否存在超可扣金额的合同费用
            int excessAmountFlag = items.stream().anyMatch(
                    item -> 1 == NumberUtil.nullToZero(item.getOverDeductibleFlag())) ? 1 :0;
            formBatchHead.setDeductionAmtFlag(deductionAmtFlag);
            formBatchHead.setExcessAmountFlag(excessAmountFlag);
            boolean rs1 = diffFormBatchHeadService.saveOrUpdate(formBatchHead);
            boolean rs2 = diffFormBillItemService.saveOrUpdateBatch(items);
            // 更新流程公共表头
            boolean rs3 = processService.updateDraft(
                    headService.searchHeadByBusinessId(businessId), ProcessConstants.Status.IN_PROCESS.getState());

            if(rs1 && rs2 && rs3){
                IHandleBillItemService service = (IHandleBillItemService) AopContext.currentProxy();
                service.handleDeductRecords(businessId);
            }else{
                log.error("修正合同扣费数据保存失败！{}", businessId);
                // 标记事务为回滚
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return false;
            }
        }

        return true;
    }

    @Override
    public List<BrcrCostDetailDTO> findReimbLoanList(String businessId, List<DiffFormBillReimbRelation> relateList) {
        if(StringUtils.isEmpty(businessId) || CollUtil.isEmpty(relateList)){
            return Collections.emptyList();
        }
        //先根据relateList信息获取对应的billItem
        Map<String, List<DiffFormBillReimbRelation>> relateMap = relateList.stream().collect(
                Collectors.groupingBy(x ->
                        String.join(AcrcConstant.STR_CONNECTOR, x.getBillBusinessId(), x.getBillItemId().toString())));
        if(ObjectUtil.isEmpty(relateMap)){
            return Collections.emptyList();
        }

        CommCcpHead commHead = headService.searchHeadByBusinessId(businessId);
        List<DiffFormBillItem> allBillItemList = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId));
        if(ObjectUtil.isEmpty(commHead) || CollUtil.isEmpty(allBillItemList)){
            return Collections.emptyList();
        }

        List<DiffFormBillItem> billItems = allBillItemList.stream().filter(item -> relateMap.containsKey(
                String.join(AcrcConstant.STR_CONNECTOR, item.getBusinessId(), item.getId().toString()))
        ).collect(Collectors.toList());

        List<BrcrCostDetailDTO> result = new ArrayList<>();
        if (CollUtil.isNotEmpty(billItems)) {
            for(DiffFormBillItem billItem : billItems){
                String itemKey = String.join(AcrcConstant.STR_CONNECTOR, billItem.getBusinessId(), billItem.getId().toString());
                List<DiffFormBillReimbRelation> tmpList = relateMap.get(itemKey);
                String actApplyNo=null;
                if(CollUtil.isNotEmpty(tmpList)){
                    actApplyNo = tmpList.getFirst().getActApplyNo();
                }
                BrcrCostDetailDTO loanDetail = TicketDiscountUtils.buildBrcrCostDetail(billItem, commHead, actApplyNo);

                result.add(loanDetail);
            }
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean handleOriginalItemResolvedFlag(String businessId) {
        List<DiffFormBillItem> allItemList = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId));
        if(CollUtil.isEmpty(allItemList)){
            return true;
        }

        //查出拆分行项目
        List<DiffFormBillItem> items = allItemList.stream().filter(item ->
                null != item.getSplitOriginalIndex()).collect(Collectors.toList());
        if (CollUtil.isEmpty(items)) {
            return true;
        }

        // 1. 按 splitOriginalIndex 分组，只处理有值的分组
        Map<String, List<DiffFormBillItem>> groupedByOriginalIndex = items.stream()
                .filter(item -> item.getSplitOriginalIndex() != null)
                .collect(Collectors.groupingBy(x -> x.getSplitOriginalIndex().stripTrailingZeros().toPlainString()));
        log.info("groupedByOriginalIndex: {}", JSONUtil.toJsonStr(groupedByOriginalIndex));
        if (groupedByOriginalIndex.isEmpty()) {
            return true;
        }

        // 2. 找出所有行项目都已解决的原始索引
        Set<String> resolvedOriginalIndexes = groupedByOriginalIndex.entrySet().stream()
                .filter(entry -> entry.getValue().stream()
                        .allMatch(item -> item.getResolvedFlag() != null && item.getResolvedFlag() == 1))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        log.info("resolvedOriginalIndexes: {}", JSONUtil.toJsonStr(resolvedOriginalIndexes));
        if (CollUtil.isEmpty(resolvedOriginalIndexes)) {
            return true;
        }

        // 3. 构建原始ID到项目的映射，提高查找效率
        Map<String, DiffFormBillItem> originItemMap = allItemList.stream()
                .filter(item -> item.getId() != null)
                .collect(Collectors.toMap(
                        item -> NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString(),
                        item -> item,
                        (existing, replacement) -> existing));

        // 4. 处理已解决的原始项目
        List<DiffFormBillItem> originList = new ArrayList<>();
        for (String originalIndex : resolvedOriginalIndexes) {
            DiffFormBillItem originItem = originItemMap.get(originalIndex);
            if (originItem != null) {
                originItem.setResolvedFlag(1);
                originItem.setResolvedDate(DateUtils.getNowDate());
                originItem.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                originList.add(originItem);
            }
        }

        // 5. 更新数据
        log.info("originList: {}", JSONUtil.toJsonStr(originList));
        if (CollUtil.isNotEmpty(originList)) {
            return diffFormBillItemService.saveOrUpdateBatch(originList);
        }
        return true;
    }

    @Override
    public String checkFlowEvent(String businessId, String action) {
//        log.info("票折checkFlowEvent businessId: {}, action: {}", businessId, action);
//        if(StringUtils.isEmpty(businessId) || StringUtils.isEmpty(action)){
//            return  "业务单号及操作类型不能为空！";
//        }
//        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
//        if(ObjectUtil.isEmpty(head)){
//            return "未找到对应的业务单！";
//        }
//        if(ProcessConstants.Action.CANCEL.getState().equals(action)){
//            //记账凭证
//            List<DiffFormAccountItem> acctItemList = diffFormAccountItemService.list(new LambdaQueryWrapper<DiffFormAccountItem>()
//                    .eq(DiffFormAccountItem::getBusinessId, businessId));
//            if(CollUtil.isNotEmpty(acctItemList)){
//                DiffFormAccountItem acctItem = acctItemList.getFirst();
//                String cxVoucher = acctItem.getCxVoucher();
//                if (StringUtils.isNotEmpty(cxVoucher)) {
//                    String voucherKey = String.join(AcrcConstant.STR_CONNECTOR, cxVoucher, acctItem.getGjahr());
//                    //判断凭证是否是未清，根据凭证号+凭证年度
//                    VoucherStatusResponseDTO unClearVoucher = sapWsService.getUnClearVoucher("", head.getBukrs(), head.getCustomer());
//                    if(ObjectUtil.isNotEmpty(unClearVoucher) && CollUtil.isNotEmpty(unClearVoucher.getItNoClear())
//                        && unClearVoucher.getItNoClear().stream().anyMatch(item ->
//                            StringUtils.equals(voucherKey, String.join(AcrcConstant.STR_CONNECTOR, item.getBelnr(), item.getGjahr())))){
//                        return "凭证未清，请先处理凭证！";
//                    }
//                }else{
//                    //调用记账引擎接口，判断是否可作废
//                    R<Boolean> voucherStatusR = remoteVoucherService.isAllowedDelete(businessId);
//                    if(HttpStatus.SUCCESS == voucherStatusR.getCode()){
//                        if(voucherStatusR.getData()){
//                            //通知记账引擎取消记账操作
//                            remoteVoucherService.revBussOpr(new BussOperatorDto(businessId, businessId,
//                                    VoucherConstant.VOUCHER_TYPE_GL, VoucherConstant.OPERATE_TYPE_DEL));
//                        }else{
//                            return "合同条款冲销记账凭证处理中，不能操作！";
//                        }
//                    }else{
//                        return "获取合同条款冲销记账凭证状态失败！";
//                    }
//                }
//            }
//
////            //继续判断借贷项
////            List<DiffFormLoan> loanList = loanService.list(new LambdaQueryWrapper<DiffFormLoan>()
////                    .eq(DiffFormLoan::getBusinessId, businessId));
////            if(CollUtil.isNotEmpty(loanList)){
////                List<String> invoicelist = loanList.stream().map(DiffFormLoan::getVf01Invoice).filter(StringUtils::isNotEmpty).distinct().toList();
////                if(CollUtil.isNotEmpty(invoicelist)){
////                    Map<String, String> invoiceMap = sapWsService.getUnClearStatus(head.getSalesOrg(), invoicelist);
////                    if(ObjectUtil.isNotEmpty(invoiceMap) && invoiceMap.values().stream().anyMatch(item ->!AcrcConstant.UNCLEAR_STATUS_HANDLED.equals(item))){
////                        return "借贷项系统发票未冲销，请先处理！";
////                    }
////                }
////            }
//        }
        return "";
    }

    @Override
    public String checkSplit(String checkType, DiffFormBillItem item) {
        /*
         * 拆分及删除拆分校验：
         * 1、有扣费差异审批流，不允许拆分/删除，否则报错：存在错扣审批单号，不可拆分或删除
         * 2、没有扣费差异审批流且关联核销单号没有值时，允许拆分/删除（当前逻辑不对，场景是点了手工维护报销单或者手工维护企业借贷项，还没有输入文本时，允许拆分），
         * 否则报错：关联核销单号有值，不可拆分或删除
         * 3、没有扣费差异审批流且处理方式=费用报销，且是否手工维护报销单号=否，且存在报销单时，报销单状态全部为审批完成，可以拆分，否则报错：报销未完成，不可拆分
         * 4、处理方式=关联返还且扣费金额（含税）或拆分金额为正，且解决金额有值时，不可拆分/删除，报错：存在关联返还的数据，不可拆分或删除
         */

        //1、有扣费差异审批流，不允许拆分/删除，否则报错：存在错扣审批单号，不可拆分或删除
        String diffApprovalId = item.getDiffApproveBid();
        if(StringUtils.isNotEmpty(diffApprovalId)){
            return "存在错扣审批单号，不可拆分或删除！";
        }

        //3、没有扣费差异审批流且处理方式=费用报销，且是否手工维护报销单号=否，且存在报销单时，报销单状态全部为审批完成，可以拆分，否则报错：报销未完成，不可拆分
        boolean no3Valid = true;
        String refundType = item.getRefundType();
        if (!StringUtils.equals(checkType, AcrcConstant.OP_TYPE_DELE)) {
            if (StringUtils.equals(refundType, DiscountConstant.AR05_HANDE_MODE_EPM_REIMB)) {
                String businessId = item.getBusinessId();
                List<DiffFormBillReimbRelation> reimbList = reimbRelationService.list(new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                        .eq(DiffFormBillReimbRelation::getBillBusinessId, businessId)
                        .eq(DiffFormBillReimbRelation::getBillItemId, item.getId()));

                if(0 == NumberUtil.nullToZero(item.getManualReimbFlag()) && CollUtil.isNotEmpty(reimbList)){
                    if(!reimbList.stream().allMatch(x -> StringUtils.equals("审批完成", x.getProcStatus()))){
                        no3Valid = false;
                        return "报销未完成，不可拆分!";
                    }
                }
            }
        }

        //2、关联核销单号有值，不可拆分或删除,前提是第三点校验不通过，才校验2，如果3通过就不执行2
        if (!no3Valid) {
            String epmBusinessId = item.getEpmBusinessId();
            if(StringUtils.isNotEmpty(epmBusinessId)){
                return "关联核销单号有值，不可拆分或删除！";
            }
        }

        //4、处理方式=关联返还且扣费金额（含税）或拆分金额为正，且解决金额有值时，不可拆分/删除，报错：存在关联返还的数据，不可拆分或删除
        BigDecimal splitAmt = NumberUtil.nullToZero(item.getSplitAmount());
        BigDecimal buckleAmt = NumberUtil.nullToZero(item.getBuckleAmount());
        BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
        BigDecimal resolvedAmount = NumberUtil.nullToZero(item.getResolvedAmount());
        if (StringUtils.equals(refundType, DiscountConstant.AR05_HANDE_MODE_REFUND)
                && feeAmt.compareTo(BigDecimal.ZERO)>0 && resolvedAmount.compareTo(BigDecimal.ZERO)!=0) {
            return "存在关联返还的数据，不可拆分或删除！";
        }

        return StringUtils.EMPTY;
    }

    @Override
    public String checkSplitAmount(DiffFormBillItem item) {
        /*
         * 存在扣费差异审批流程（不管审批状态）或者关联核销单号有值时，拆分金额不允许修改,
         * 4.6、允许拆分或修改的情况
         * 4.6.1、若没有拆分行，原行数据的“EPM单号审批状态”必须均为审批完成，新增的第一行，字段值与原行一致，拆分金额默认带出原行的“已解决金额”，
         * 可以往大修改，最小值为本行“已解决金额”；扣费金额（含税）、扣费金额（不含税）清空值，新增的其余行按正常拆分逻辑填写；原行数据相关字段清空
         * 4.6.2、若已存在拆分行，某行的“EPM单号审批状态”均为审批完成时，对应行的拆分金额允许往小修改，最小值为本行的“已解决金额”
         */
//        // 1. 前置条件检查：存在审批流程或关联核销单号
//        if (StringUtils.isNotEmpty(item.getDiffApproveBid()) ||
//                StringUtils.isNotEmpty(item.getEpmBusinessId())) {
//            return "存在扣费差异审批流程或者关联核销单号，不允许操作！";
//        }
//
//        // 3. 获取相关数据
//        BigDecimal splitAmount = NumberUtil.nullToZero(item.getSplitAmount());
//        BigDecimal resolvedAmount = NumberUtil.nullToZero(item.getResolvedAmount());
//        BigDecimal splitOriginalIndex = NumberUtil.nullToZero(item.getSplitOriginalIndex());
//        String businessId = item.getBusinessId();
//        Long currentId = item.getId();
//
//        // 4. 获取关联数据
//        List<DiffFormBillItem> itemList = diffFormBillItemService.list(
//                new LambdaQueryWrapper<DiffFormBillItem>()
//                        .eq(DiffFormBillItem::getBusinessId, businessId));
//
//        if (CollUtil.isNotEmpty(itemList)) {
//            // 5. 检查是否存在其他拆分行
//            boolean hasOtherSplit = false;
//            for (DiffFormBillItem otherItem : itemList) {
//                if (!Objects.equals(currentId, otherItem.getId()) &&
//                        NumberUtil.nullToZero(otherItem.getSplitOriginalIndex())
//                                .compareTo(splitOriginalIndex) == 0) {
//                    hasOtherSplit = true;
//                    break;
//                }
//            }
//
//            // 6. 根据是否存在其他拆分行进行校验
//            if (hasOtherSplit) {
//                // 6.1 存在其他拆分行：判断是否是第一个拆分行
//                boolean isFirstSplit = NumberUtil.nullToZero(item.getItemIndex())
//                        .stripTrailingZeros()
//                        .toPlainString()
//                        .endsWith("01");
//
//                if (isFirstSplit && splitAmount.compareTo(resolvedAmount) < 0) {
//                    return "拆分金额不能小于已解决金额！";
//                }
//                if (!isFirstSplit && splitAmount.compareTo(resolvedAmount) > 0) {
//                    return "拆分金额不能大于已解决金额！";
//                }
//            } else {
//                // 6.2 不存在其他拆分行
//                if (splitAmount.compareTo(resolvedAmount) < 0) {
//                    return "拆分金额不能小于已解决金额！";
//                }
//            }
//        }

        BigDecimal resolvedAmount = NumberUtil.nullToZero(item.getResolvedAmount());
        BigDecimal splitAmount = NumberUtil.nullToZero(item.getSplitAmount());
        if(resolvedAmount.compareTo(BigDecimal.ZERO) != 0 && splitAmount.abs().compareTo(resolvedAmount.abs()) < 0){
            return "拆分金额绝对值需要大于等于已解决金额绝对值！";
        }
        return "";
    }

    @Override
    public boolean workflowComplete(String businessId) {
        //审批完成处理，手工维护关联核销单号，企业借贷项，或者是合同费用的，要更新为已解决，已确认
        List<DiffFormBillItem> itemList = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId));
        if(CollUtil.isNotEmpty(itemList)){
            for(DiffFormBillItem item : itemList){
                int manualReimbFlag = NumberUtil.nullToZero(item.getManualReimbFlag());
                int manualLoanFlag = NumberUtil.nullToZero(item.getManualLoanFlag());
                String epmBizId = item.getEpmBusinessId();
                int contractFeeFlag = NumberUtil.nullToZero(item.getContractFeeFlag());
                //先处理未拆分行或者拆分行，原始行等待拆分行状态确定
                boolean hasSplit = item.isHasSplit();
                if(!hasSplit){
                    BigDecimal splitAmt = NumberUtil.nullToZero(item.getSplitAmount());
                    BigDecimal buckleAmt = NumberUtil.nullToZero(item.getBuckleAmount());
                    BigDecimal feeAmt = 0 == splitAmt.compareTo(BigDecimal.ZERO) ? buckleAmt : splitAmt;
                    if((StringUtils.isNotEmpty(epmBizId) && (1 == manualReimbFlag || 1 == manualLoanFlag)) || 1==contractFeeFlag){
                        item.setResolvedFlag(1);
                        item.setResolvedDate(DateUtils.getNowDate());
                        item.setResolvedAmount(feeAmt);
                        item.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                    }
                }
            }

            //处理原始行
            List<DiffFormBillItem> splitItems = itemList.stream().filter(item ->
                    null != item.getSplitOriginalIndex()).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(splitItems)) {
                // 1. 按 splitOriginalIndex 分组，只处理有值的分组
                Map<String, List<DiffFormBillItem>> groupedByOriginalIndex = splitItems.stream()
                        .filter(item -> item.getSplitOriginalIndex() != null)
                        .collect(Collectors.groupingBy(x -> x.getSplitOriginalIndex().stripTrailingZeros().toPlainString()));
                if(CollUtil.isNotEmpty(groupedByOriginalIndex)){
                    // 2. 找出所有行项目都已解决的原始索引
                    Set<String> resolvedOriginalIndexes = groupedByOriginalIndex.entrySet().stream()
                            .filter(entry -> entry.getValue().stream()
                                    .allMatch(item -> item.getResolvedFlag() != null && item.getResolvedFlag() == 1))
                            .map(Map.Entry::getKey)
                            .collect(Collectors.toSet());
                    if (CollUtil.isNotEmpty(resolvedOriginalIndexes)) {
                        for(DiffFormBillItem item : itemList){
                            String itemIndex = NumberUtil.nullToZero(item.getItemIndex()).stripTrailingZeros().toPlainString();
                            if(StringUtils.isNotEmpty(itemIndex) && resolvedOriginalIndexes.contains(itemIndex)){
                                item.setResolvedFlag(1);
                                item.setResolvedDate(DateUtils.getNowDate());
                                item.setDataHandleType(DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED);
                            }
                        }
                    }
                }
            }
            return diffFormBillItemService.saveOrUpdateBatch(itemList);
        }
        return true;
    }

    @Slave
    @Override
    public List<DicDataDto> getKkberForAllocOutside(String businessId) {
        //分摊物料时，批次内存在收退货数据，信贷范围默认取批次内首行我司收退货数据的信贷范围；批次内不存在收退货数据，根据销售组织+事业部+客户查询对应信贷范围
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        if(ObjectUtil.isEmpty(head)){
            return Collections.emptyList();
        }
        String batchNo = head.getBatchNo();
        if(StringUtils.isEmpty(batchNo)){
            return Collections.emptyList();
        }
        List<AcrcFormSapData> sapList = sapDataService.list(new LambdaQueryWrapper<AcrcFormSapData>()
                .eq(AcrcFormSapData::getBatchNo, batchNo));
        if(CollUtil.isNotEmpty(sapList)
                && sapList.stream().anyMatch(obj -> StringUtils.isNotEmpty(obj.getCreditArea()))){
            AcrcFormSapData sapData = sapList.stream().filter(
                    obj -> StringUtils.isNotEmpty(obj.getCreditArea())).toList().getFirst();
            DicDataDto dictData = new DicDataDto();
            dictData.setLabel(sapData.getCreditAreaTxt());
            dictData.setValue(sapData.getCreditArea());
            return new ArrayList<>(Collections.singletonList(dictData));
        }

        String salesOrg = head.getSalesOrg();
        String cust = head.getCustomer();
        String bu = head.getBu();
        List<CustomerKkberDTO> kkberList = acrcMdmService.queryCustomerKkber(salesOrg, cust, bu);
        if(CollUtil.isEmpty(kkberList)){
            return Collections.emptyList();
        }

        return new ArrayList<>(kkberList.stream()
                .collect(Collectors.toMap(
                        CustomerKkberDTO::getKkber,                    // key mapper - 用kkber作为key
                        dto -> {                                   // value mapper
                            DicDataDto dictData = new DicDataDto();
                            dictData.setLabel(dto.getKkberTxt());
                            dictData.setValue(dto.getKkber());
                            return dictData;
                        },
                        (existing, replacement) -> existing       // 保留第一个遇到的
                ))
                .values());
    }

    /**
     * @MethodName: convertReimburseData
     * @Description: 根据票折信息转换报销单数据
     * @Author: yangmingrui
     * @Date: 2025/9/1 17:45
     * @param: data
     * @return: cn.wilmar.acrc.domain.vo.Fssc2ProcessFormVO
     */
    private Fssc2ProcessFormVO convertReimburseData(String procType, ReimburseDataVO data) {
        List<DiffFormBillItem> billItems = data.getBillItems();
        String businessId = billItems.getFirst().getBusinessId();
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        DiffFormBatchHead diffHead = diffFormBatchHeadService.searchBatchHead(businessId);
        if(ObjectUtil.isEmpty(head) || ObjectUtil.isEmpty(diffHead)){
            throw new ServiceException("未查询到单据抬头信息！");
        }
        BigDecimal totalAmount = billItems.stream()
                .map(i -> i.getSplitOriginalIndex() != null ? i.getSplitAmount() : i.getBuckleAmount())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BillDiscountApplyFormInfoDto actData = data.getActData().getFirst();

        Fssc2ProcessFormVO formVO = new Fssc2ProcessFormVO();
        formVO.setSourceSystem(SystemIdConstants.CCP3);
        formVO.setOperationType("0");
        formVO.setBusinessId(null);
        //通用单据抬头数据
        Fssc2ProcessFormHead formHead = TicketDiscountUtils.getFssc2ProcessFormHead(businessId, totalAmount, head, diffHead);
        formHead.setPaymentMethod(TicketDiscountUtils.getPaymentMethod(billItems));
        procType = dealProcType(head, actData.getProcType());
        formHead.setProcType(procType);
        formVO.setFormHead(formHead);
        //个性化抬头字段
        Fssc2ProcessFormHeadEx additionalHead = new Fssc2ProcessFormHeadEx();
        Fssc2ProcessMeHead meHead = new Fssc2ProcessMeHead();
        meHead.setApplyNo(actData.getApplyNo());
        additionalHead.setMeHead(meHead);
        formVO.setAdditionalHead(additionalHead);
        //付款明细
        List<Fssc2ProcessPayment> paymentDetail = new ArrayList<>();
        paymentDetail.add(TicketDiscountUtils.getFssc2ProcessPayment(head, totalAmount));
        formVO.setPaymentDetail(paymentDetail);
        //单据明细(动态节点)
        Fssc2ProcessFormDetail formDetail = TicketDiscountUtils.getReimbDetail(businessId, billItems, diffHead, data.getActData());
        formVO.setFormDetail(formDetail);
        return formVO;
    }

    private String dealProcType(CommCcpHead head, String actProcType){
        if(ObjectUtil.isEmpty(head) || StringUtils.isEmpty(actProcType)){
            return StringUtils.EMPTY;
        }
        if(actProcType.length()>4){
            //活动单流程类型是E02E17的情况
            if(StringUtils.equalsIgnoreCase(DiscountConstant.SALES_ORG_KELLOGG, head.getSalesOrg())){
                actProcType = DiscountConstant.FSSC2_PROC_TYPE_E17;
            }
            actProcType = DiscountConstant.FSSC2_PROC_TYPE_E02;
        }
        return actProcType;
    }

    /**
     * @MethodName: saveReimbProcInfo
     * @Description: 保存票折关联报销信息
     * @Author: yangmingrui
     * @Date: 2025/9/2 17:54
     * @param: reimburseBizId
     * @param: procType
     * @param: items
     */
    private void saveReimbProcInfo(String reimburseBizId, String procType, String actApplyNo, List<DiffFormBillItem> items){
        List<DiffFormBillReimbRelation> list = new ArrayList<>();
        for(DiffFormBillItem billItem : items){
            DiffFormBillReimbRelation relation = new DiffFormBillReimbRelation();
            relation.setBillBusinessId(billItem.getBusinessId());
            relation.setBillItemId(billItem.getId());
            relation.setReimbBusinessId(reimburseBizId);
            relation.setReimbProcType(procType);
            relation.setDeleteFlag(0);
            relation.setProcStatus("草稿");
            relation.setActApplyNo(actApplyNo);
            billItem.setManualReimbFlag(0);
            billItem.setEpmBusinessId(reimburseBizId);
            billItem.setEpmStatus("5");
            billItem.setRefundType(DiscountConstant.AR05_HANDE_MODE_EPM_REIMB);
            list.add(relation);
        }
        reimbRelationService.saveOrUpdateBatch(list);
        log.info("报销成功，更新行项目信息{}",items);
        diffFormBillItemService.saveOrUpdateBatch(items);
    }

    /**
     * @MethodName: establishFeeMapping
     * @Description: 建立费用映射关系
     * @Author: yangmingrui
     * @Date: 2025/8/26 14:10
     * @param: businessId
     * @param: items
     * @return: boolean
     */
    private boolean establishFeeMapping(String businessId, List<DiffFormBillItem> items) {
        if (CollUtil.isEmpty(items) || items.stream().noneMatch(item ->
                1 == NumberUtil.nullToZero(item.getMappingFlag()))) {
            return true;
        }

        DiffFormBatchHead head = diffFormBatchHeadService.searchBatchHead(businessId);
        if(ObjectUtil.isNull(head)){
            return false;
        }
        String vkorg = head.getSalesOrg();
        String kdgrp = head.getSys();

        // 获取现有映射的键集合
        Set<String> existingKeys = feeMappingService.list().stream()
                .map(CfgDiscountFeeMapping::toKeyString)
                .collect(Collectors.toSet());

        // 创建需要新增的映射列表
        List<CfgDiscountFeeMapping> mappingsToAdd = items.stream()
                .filter(item -> 1 == NumberUtil.nullToZero(item.getMappingFlag()))
                .map(item -> {
                    CfgDiscountFeeMapping mapping = new CfgDiscountFeeMapping();
                    mapping.setVkorg(vkorg);
                    mapping.setKdgrp(kdgrp);
                    mapping.setDeductionMethod(DiscountConstant.DEDUCTION_METHOD_PZ);
                    mapping.setCscode(item.getCscode());
                    mapping.setExpenseName(item.getExpenseName());
                    mapping.setContractTermsType(item.getContractTermsType());
                    mapping.setInvestSubCategory(item.getCostSubType());
                    return mapping;
                })
                .filter(mapping -> !existingKeys.contains(mapping.toKeyString()))
                .distinct()
                .collect(Collectors.toList());

        // 批量保存新映射
        return CollUtil.isEmpty(mappingsToAdd) || feeMappingService.saveOrUpdateBatch(mappingsToAdd);
    }

    private boolean isReSettlement(String businessId) {
        // 若存在差异承担方选择“客户承担-重出结算”（即，在弹框环节触发提交），则直接提交，无需任何提交校验（必填性、状态等）
        List<DiffFormBillItem> reSettlementData = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .select(DiffFormBillItem::getItemIndex)
                .eq(DiffFormBillItem::getBusinessId, businessId)
                .eq(DiffFormBillItem::getBear, DiscountConstant.AR05_DIFF_BEARER_CUSTOMER_04));
        return CollUtil.isNotEmpty(reSettlementData);
    }

    private static void exportHandlingItemData(HttpServletResponse response, List<DiffFormBillItem> handleDataList, List<TableColumn> cols) {
        // 1-待确认数据
        List<DiffFormBillItemHandling> handlingList = new ArrayList<>();
        if (CollUtil.isNotEmpty(handleDataList)) {
            // 取字典码：扣款类型，差异承担方，是否卖场一次性扣除
            Map<String, Map<String, String>> dictDataMap = DictUtil.getDictDataMap(false,
                    DiscountConstant.DEDUCTION_TYPE,
                    DiscountConstant.AR05_DIFF_BEARER,
                    DictConstant.ACRC_YES_NO);
            for (DiffFormBillItem item : handleDataList) {
                // 获取待确认数据
                DiffFormBillItemHandling handling = new DiffFormBillItemHandling();
                BeanUtils.copyProperties(item, handling);
                // 赋值描述：扣款类型，差异承担方，是否卖场一次性扣除
                handling.setDeductionType(dictDataMap.get(StringUtils.toCamelCase(DiscountConstant.DEDUCTION_TYPE)).get(item.getDeductionType()));
                handling.setBear(dictDataMap.get(StringUtils.toCamelCase(DiscountConstant.AR05_DIFF_BEARER)).get(item.getBear()));
                handling.setMarketOnceDeduction(dictDataMap.get(StringUtils.toCamelCase(DictConstant.ACRC_YES_NO)).get(String.valueOf(item.getMarketOnceDeduction())));

                handlingList.add(handling);
            }
        }
        ExcelUtil<DiffFormBillItemHandling> excelUtil = new ExcelUtil<>(DiffFormBillItemHandling.class);
        //获取不需要导出的列
        List<String> hideColumns = excelUtil.getHideColumns(DiffFormBillItemHandling.class, cols);
        excelUtil.hideColumn(hideColumns.toArray(new String[0]));
        excelUtil.exportExcel(response, handlingList, "差异数据-待确认");
    }

    private static void exportCancelledItemData(HttpServletResponse response, List<DiffFormBillItem> handleDataList, List<TableColumn> cols) {
        // 0-已取消数据
        List<DiffFormBillItemCancelled> cancelledList = new ArrayList<>();
        if (CollUtil.isNotEmpty(handleDataList)) {
            Map<Integer, String> cancelStatusMap = new HashMap<>();
            cancelStatusMap.put(DiscountConstant.BILL_ITEM_CANCEL_STATUS_PENDING_UPDATE, "待更新");
            cancelStatusMap.put(DiscountConstant.BILL_ITEM_CANCEL_STATUS_UPDATED, "已更新");
            cancelStatusMap.put(DiscountConstant.BILL_ITEM_CANCEL_STATUS_DELETED,"已删除");
            for (DiffFormBillItem item : handleDataList) {
                // 获取取消数据
                DiffFormBillItemCancelled cancelled = new DiffFormBillItemCancelled();
                BeanUtils.copyProperties(item, cancelled);
                // 赋值描述：取消数据状态：0-待更新，1-已更新
                if (ObjectUtil.isNotNull(item.getCancelStatus())) {
                    cancelled.setCancelStatus(cancelStatusMap.get(item.getCancelStatus()));
                }
                cancelledList.add(cancelled);
            }
        }
        ExcelUtil<DiffFormBillItemCancelled> excelUtil = new ExcelUtil<>(DiffFormBillItemCancelled.class);
        //获取不需要导出的列
        List<String> hideColumns = excelUtil.getHideColumns(DiffFormBillItemCancelled.class, cols);
        excelUtil.hideColumn(hideColumns.toArray(new String[0]));
        excelUtil.exportExcel(response, cancelledList, "差异数据-已取消");
    }

    /**
     * @MethodName: checkSplitAmount
     * @Description: 拆分金额校验
     * @Author: yangmingrui
     * @Date: 2025/3/6 11:14
     * @param: list
     * @return: java.lang.String
     */
    private String checkSplitAmount(List<DiffFormBillItem> list){
        StringBuilder sbd = new StringBuilder();
        //存在拆分行才校验
        if (CollUtil.isNotEmpty(list) && list.stream().anyMatch(item -> item.getSplitOriginalIndex() != null)) {
            // 存储原始行的 item_index 和对应的 buckle_amount
            Map<BigDecimal, BigDecimal> originalItems = new HashMap<>();
            // 存储拆分行的 split_original_index 对应的 split_amount 总和
            Map<BigDecimal, BigDecimal> splitSumMap = new HashMap<>();

            // 遍历列表，填充 originalItems 和 splitSumMap
            for (DiffFormBillItem item : list) {
                //有拆分行的才做判断
                if (item.getSplitOriginalIndex() == null && item.isHasSplit()) {
                    // 原始行，存入 originalItems
                    originalItems.put(item.getItemIndex(), NumberUtil.nullToZero(item.getBuckleAmount()));
                } else {
                    // 拆分行，累加 split_amount 到 splitSumMap
                    splitSumMap.merge(item.getSplitOriginalIndex(), NumberUtil.nullToZero(item.getSplitAmount()), BigDecimal::add);
                }
            }

            // 遍历原始行数据，并进行比较
            for (Map.Entry<BigDecimal, BigDecimal> entry : originalItems.entrySet()) {
                BigDecimal itemIndex = entry.getKey();
                BigDecimal buckleAmount = NumberUtil.nullToZero(entry.getValue());

                // 获取拆分行的总和，只有存在拆分行时才进行比较
                if (splitSumMap.containsKey(itemIndex)) {
                    BigDecimal sumSplit = NumberUtil.nullToZero(splitSumMap.get(itemIndex));
                    if (sumSplit.compareTo(buckleAmount) != 0) {
                        sbd.append(String.join(AcrcRuleConstant.DELIMITER_CN, itemIndex.toString()));
                    }
                }
            }
        }
        return sbd.toString();
    }

}
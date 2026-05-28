package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.dto.redinvoice.AcrcRedLetterFilterDto;
import cn.wilmar.acrc.domain.dto.redinvoice.BillingResultDto;
import cn.wilmar.acrc.domain.vo.StacFormCreditInvoiceExcelVo;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.invoice.dto.InvoiceCallback;
import cn.wilmar.invoice.dto.RedConfirmOrderReqCallback;
import cn.wilmar.invoice.dto.SalesInvoiceCallback;
import cn.wilmar.invoice.dto.base.Result;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.core.web.page.PageDomain;
import com.ruoyi.common.core.web.page.TableSupport;
import com.ruoyi.common.log.annotation.Log;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description: 红字发票特殊流程业务服务实现类
 * @Author: xinpu
 * @Date: 2025-11-17 4:51
 * @Version: v1.0
 **/
@Service
@Slf4j
public class StacCreditInvoiceServiceImpl implements IStacCreditInvoiceService {
    private final ICommCcpHeadService headService;
    private final IStacFormCreditInvoiceHeadService ciHeadService;
    private final IStacFormCreditInvoiceDeductionService deductionService;
    private final IStacFormCreditInvoiceReversalService reversalService;
    private final IStacFormCreditInvoiceLoanService loanService;
    private final IStacFormCreditInvoiceContractFeeService contractFeeService;
    private final IProcessService processService;
    private final IAcrcFormRuleService ruleService;
    private final IFssc2Service fssc2Service;
    private final IAcrcRedLetterHeadService redLetterHeadService;
    private final IAcrcRedLetterDetailService redLetterDetailService;

    @Autowired
    public StacCreditInvoiceServiceImpl(ICommCcpHeadService headService,
                                        IStacFormCreditInvoiceHeadService ciHeadService,
                                        IStacFormCreditInvoiceDeductionService deductionService,
                                        IStacFormCreditInvoiceReversalService reversalService,
                                        IStacFormCreditInvoiceLoanService loanService,
                                        IStacFormCreditInvoiceContractFeeService contractFeeService,
                                        IProcessService processService,
                                        IAcrcFormRuleService ruleService,
                                        IFssc2Service fssc2Service,
                                        IAcrcRedLetterHeadService redLetterHeadService,
                                        IAcrcRedLetterDetailService redLetterDetailService) {
        this.headService = headService;
        this.ciHeadService = ciHeadService;
        this.deductionService = deductionService;
        this.reversalService = reversalService;
        this.loanService = loanService;
        this.contractFeeService = contractFeeService;
        this.processService = processService;
        this.ruleService = ruleService;
        this.fssc2Service = fssc2Service;
        this.redLetterHeadService = redLetterHeadService;
        this.redLetterDetailService = redLetterDetailService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(StacFormCreditInvoiceDto input) {
        // 发起流程前处理业务数据
        handleBusinessDataForStartProcess(input);
        // 转换业务表头数据
        StacFormCreditInvoiceHead businessHead = convertBusinessHeadForStartProcess(input);
        // 保存公共表头，业务表头和账扣信息数据
        CommCcpHead headData = input.getHeadData();
        boolean isSaveHead = headService.completeAndSaveHead(headData);
        boolean isSaveBusinessHead = ciHeadService.saveOrUpdate(businessHead);
        boolean isSaveDeduction = deductionService.saveBatch(input.getDeductionData(), 100);
        // 如果有红冲信息，保存红冲信息
        boolean isSaveReversal = true;
        if (CollUtil.isNotEmpty(input.getReversalData())) {
            isSaveReversal = reversalService.saveBatch(input.getReversalData(), 100);
        }
        try {
            // 发起流程
            if (isSaveHead && isSaveBusinessHead && isSaveDeduction && isSaveReversal) {
                List<String> approvers = new ArrayList<>();
                approvers.add(headData.getSaleEmployees());
                processService.startProc(headData, approvers);
                return headData.getBusinessId();
            } else {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                throw new ServiceException("保存数据失败");
            }
        } catch (Exception e) {
            log.error("创建特殊红字发票失败", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw new ServiceException(MessageFormat.format("创建特殊红字发票失败：{0}", e.getMessage()));
        }
    }

    @Override
    public List<StacFormCreditInvoiceDeduction> searchDeductionData(String businessId) {
        return deductionService.list(new LambdaQueryWrapper<>(StacFormCreditInvoiceDeduction.class)
                .eq(StacFormCreditInvoiceDeduction::getBusinessId, businessId)
                .orderByAsc(StacFormCreditInvoiceDeduction::getItemNum));
    }

    @Override
    public List<StacFormCreditInvoiceReversal> searchReversalData(String businessId) {
        return reversalService.list(new LambdaQueryWrapper<>(StacFormCreditInvoiceReversal.class)
                .eq(StacFormCreditInvoiceReversal::getBusinessId, businessId)
                .orderByAsc(StacFormCreditInvoiceReversal::getItemNum));
    }

    @Override
    public List<StacFormCreditInvoiceLoan> searchLoanData(String businessId) {
        return loanService.list(new LambdaQueryWrapper<>(StacFormCreditInvoiceLoan.class)
                .eq(StacFormCreditInvoiceLoan::getBusinessId, businessId)
                .orderByAsc(StacFormCreditInvoiceLoan::getItemNum));
    }

    @Override
    public List<StacFormCreditInvoiceContractFee> searchContractFeeData(String businessId) {
        return contractFeeService.list(new LambdaQueryWrapper<>(StacFormCreditInvoiceContractFee.class)
                .eq(StacFormCreditInvoiceContractFee::getBusinessId, businessId)
                .orderByAsc(StacFormCreditInvoiceContractFee::getItemNum));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean update(StacFormCreditInvoiceDto input) {
        CommCcpHead headData = input.getHeadData();
        String businessId = headData.getBusinessId();
        if (StringUtils.isEmpty(businessId)) {
            throw new ServiceException("业务单号不能为空");
        }
        if (headData.getId() == null) {
            // 根据业务单号查询公共表头数据
            CommCcpHead currentHead = headService.searchHeadByBusinessId(businessId);
            if (currentHead == null) {
                throw new ServiceException(MessageFormat.format("业务单号不存在：{0}", businessId));
            }
            headData.setId(currentHead.getId());
        }
        // 更新公共表头数据
        headService.updateById(headData);

        // 处理行项目数据，有则更新，无则新增，不先删除后更改，入库后再更新：item_num
        // 账扣信息
        List<StacFormCreditInvoiceDeduction> deductionData = input.getDeductionData();
        if (CollUtil.isNotEmpty(deductionData)) {
            deductionData.forEach(item -> item.setBusinessId(businessId));
            deductionService.saveOrUpdateBatch(deductionData, 100);
            deductionService.handleItemNum(businessId);
        }
        // 红冲信息
        List<StacFormCreditInvoiceReversal> reversalData = input.getReversalData();
        if (CollUtil.isNotEmpty(reversalData)) {
            reversalData.forEach(item -> item.setBusinessId(businessId));
            reversalService.saveOrUpdateBatch(reversalData, 100);
            reversalService.handleItemNum(businessId);
        }
        // 借贷项明细信息
        List<StacFormCreditInvoiceLoan> loanData = input.getLoanData();
        if (CollUtil.isNotEmpty(loanData)) {
            loanData.forEach(item -> item.setBusinessId(businessId));
            loanService.saveOrUpdateBatch(loanData, 100);
            loanService.handleItemNum(businessId);
        }
        // 合同费用记账明细
        List<StacFormCreditInvoiceContractFee> contractFeeData = input.getContractFeeData();
        if (CollUtil.isNotEmpty(contractFeeData)) {
            contractFeeData.forEach(item -> item.setBusinessId(businessId));
            contractFeeService.saveOrUpdateBatch(contractFeeData, 100);
            contractFeeService.handleItemNum(businessId);
        }
        // 更新业务表头合计金额
        ciHeadService.countBusinessAmount(businessId);
        return true;
    }

    @Override
    public Boolean deleteReversalData(List<Log> idList) {
        if (CollUtil.isNotEmpty(idList)) {
            // 取第一行数据
            StacFormCreditInvoiceReversal firstData = reversalService.getById((Serializable) idList.getFirst());
            if (firstData == null) {
                throw new ServiceException("行项目不存在");
            }
            reversalService.removeByIds(idList);
            // 重新计算行项目序号
            String businessId = firstData.getBusinessId();
            reversalService.handleItemNum(businessId);
            // 更新业务表头合计金额
            ciHeadService.countBusinessAmount(businessId);
        }
        return true;
    }

    @Override
    public Boolean refreshRedStatus(String businessId) {
        // todo true表示红字确认单状态不存在“销方录入待购方确认”
        return true;
    }

    @Override
    public Boolean refreshBillingStatus(String businessId) {
        return true;
    }

    @Override
    public void exportDeductionData(HttpServletResponse response, String businessId, StacFormCreditInvoiceExcelVo input) {
        String sheetName = "勾选账扣信息";
        List<TableColumn> columnList = input.getColumnList();
        List<StacFormCreditInvoiceDeduction> data = input.getDeductionData();
        if (CollUtil.isEmpty(data)) {
            sheetName = "所有账扣信息";
            data = searchDeductionData(businessId);
        }
        if (CollUtil.isEmpty(data)) {
            throw new ServiceException("无账扣信息");
        }
        EasyExcelUtil<StacFormCreditInvoiceDeduction> excelUtil = new EasyExcelUtil<>(StacFormCreditInvoiceDeduction.class);
        excelUtil.exportEasyExcelWithHeaders(response, data, columnList, sheetName);
    }

    @Override
    public void exportReversalData(HttpServletResponse response, String businessId, StacFormCreditInvoiceExcelVo input) {
        String sheetName = "勾选红冲信息";
        List<TableColumn> columnList = input.getColumnList();
        List<StacFormCreditInvoiceReversal> data = input.getReversalData();
        if (CollUtil.isEmpty(data)) {
            sheetName = "所有红冲信息";
            data = searchReversalData(businessId);
        }
        if (CollUtil.isEmpty(data)) {
            throw new ServiceException("无红冲信息");
        }
        EasyExcelUtil<StacFormCreditInvoiceReversal> excelUtil = new EasyExcelUtil<>(StacFormCreditInvoiceReversal.class);
        excelUtil.exportEasyExcelWithHeaders(response, data, columnList, sheetName);
    }

    @Override
    public void exportLoanData(HttpServletResponse response, String businessId, StacFormCreditInvoiceExcelVo input) {
        String sheetName = "勾选借贷项信息";
        List<TableColumn> columnList = input.getColumnList();
        List<StacFormCreditInvoiceLoan> data = input.getLoanData();
        if (CollUtil.isEmpty(data)) {
            sheetName = "所有借贷项信息";
            data = searchLoanData(businessId);
        }
        if (CollUtil.isEmpty(data)) {
            throw new ServiceException("无借贷项信息");
        }
        EasyExcelUtil<StacFormCreditInvoiceLoan> excelUtil = new EasyExcelUtil<>(StacFormCreditInvoiceLoan.class);
        excelUtil.exportEasyExcelWithHeaders(response, data, columnList, sheetName);
    }

    @Override
    public void exportContractFeeData(HttpServletResponse response, String businessId, StacFormCreditInvoiceExcelVo input) {
        String sheetName = "勾选合同费用记账明细";
        List<TableColumn> columnList = input.getColumnList();
        List<StacFormCreditInvoiceContractFee> data = input.getContractFeeData();
        if (CollUtil.isEmpty(data)) {
            sheetName = "所有合同费用记账明细";
            data = searchContractFeeData(businessId);
        }
        if (CollUtil.isEmpty(data)) {
            throw new ServiceException("无合同费用记账明细");
        }
        EasyExcelUtil<StacFormCreditInvoiceContractFee> excelUtil = new EasyExcelUtil<>(StacFormCreditInvoiceContractFee.class);
        excelUtil.exportEasyExcelWithHeaders(response, data, columnList, sheetName);
    }

    @Override
    public StacFormCreditInvoiceHead searchBusinessHeadData(String businessId) {
        return ciHeadService.getOne(new LambdaQueryWrapper<>(StacFormCreditInvoiceHead.class)
                .eq(StacFormCreditInvoiceHead::getBusinessId, businessId)
                .last("limit 1"));
    }

    @Override
    public List<RedCreditNoteItemDto> searchRedCreditNoteData(String businessId,
                                                              AcrcRedLetterFilterDto filter,
                                                              StacFormCreditInvoiceHead stacFormCreditInvoiceHead) {
        // 从接收的红字确认单数据中查询
        if (stacFormCreditInvoiceHead == null) {
            throw new ServiceException("业务表头数据不能为空");
        }
        String buyerTaxNo = stacFormCreditInvoiceHead.getBuyerTaxNo();
        if (StringUtils.isEmpty(buyerTaxNo)) {
            throw new ServiceException("购方税号不能为空");
        }
        String sellerTaxNo = stacFormCreditInvoiceHead.getSellerTaxNo();
        if (StringUtils.isEmpty(sellerTaxNo)) {
            throw new ServiceException("销方税号不能为空");
        }
        if (filter == null) {
            filter = new AcrcRedLetterFilterDto();
        }
        filter.setBuyerTaxNo(buyerTaxNo);
        filter.setSellerTaxNo(sellerTaxNo);
        // 3、状态 = 04-购销双方已确认
        // 4、开票状态=未开具，0-未开票 1-已开票
        filter.setBillingStatus("0");
        // 5、已被其他流程占用的，不展示
        List<AcrcRedLetterHead> redLetterHeadList = redLetterHeadService.searchByFilter(filter);
        if (CollUtil.isEmpty(redLetterHeadList)) {
            return new ArrayList<>();
        }
        // 查询明细，一次查询不会超过1000个
        List<Long> redLetterIdList = redLetterHeadList.stream().map(AcrcRedLetterHead::getId).toList();
        Map<Long, List<AcrcRedLetterDetail>> redLitterDetailMap = redLetterDetailService.list(new LambdaQueryWrapper<>(AcrcRedLetterDetail.class)
                        .in(AcrcRedLetterDetail::getHeadId, redLetterIdList))
                .stream().collect(Collectors.groupingBy(AcrcRedLetterDetail::getHeadId));
        List<RedCreditNoteItemDto> output = new ArrayList<>();
        redLetterHeadList.forEach(item -> {
            RedCreditNoteItemDto redCreditNoteItemDto = new RedCreditNoteItemDto();
            // 红字确认单编号
            redCreditNoteItemDto.setRedCreditNoteNo(item.getRedLetterNumber());
            // 红字确认单状态 
            String status = item.getRedLetterStatus();
            redCreditNoteItemDto.setStatus(status);
            //todo 待确认枚举值 红字确认单状态描述
            redCreditNoteItemDto.setStatusTxt(this.getRedCreditNote(status));
            // 价税合计
            redCreditNoteItemDto.setTotalAmountWithTax(NumberUtil.toBigDecimal(item.getTotalAmountWithTax()));
            // 合计不含税金额
            redCreditNoteItemDto.setTotalAmountExclTax(NumberUtil.toBigDecimal(item.getTotalAmountWithoutTax()));
            // 合计税额
            redCreditNoteItemDto.setTotalTaxAmount(NumberUtil.toBigDecimal(item.getTotalTaxAmount()));
            //todo 红冲原因 编码转描述
            redCreditNoteItemDto.setReason(item.getReversalReason());
            // 蓝票号码
            redCreditNoteItemDto.setBlueInvoiceNo(item.getBlueInvoiceNumber());

            // 业务单明细
            List<AcrcRedLetterDetail> details = redLitterDetailMap.get(item.getId());
            // 红字确认单编号明细数据
            List<RedCreditNoteItemDetailDto> detailDtoList = new ArrayList<>();
            details.forEach(detail -> {
                RedCreditNoteItemDetailDto tempDetailDto = new RedCreditNoteItemDetailDto();
                // 行号
                tempDetailDto.setItemNo(NumberUtil.toBigDecimal(detail.getLineNumber()).intValue());
                // 项目名称
                tempDetailDto.setItemName(detail.getItemName());
                // 规格型号
                tempDetailDto.setSpecification(detail.getSpecifications());
                // 单位
                tempDetailDto.setUnit(detail.getUnit());
                // 数量
                tempDetailDto.setQuantity(NumberUtil.toBigDecimal(detail.getQuantity()));
                // 金额（不含税）
                tempDetailDto.setAmountExclTax(NumberUtil.toBigDecimal(detail.getAmountWithoutTax()));
                // 单价（不含税）
                tempDetailDto.setUnitPriceExclTax(NumberUtil.toBigDecimal(detail.getUnitPriceWithoutTax()));
                // 税率
                tempDetailDto.setTaxRate(NumberUtil.toBigDecimal(detail.getTaxRate()));
                // 税额
                tempDetailDto.setTaxAmount(NumberUtil.toBigDecimal(detail.getTaxAmount()));

                detailDtoList.add(tempDetailDto);
            });
            AtomicInteger itemNo = new AtomicInteger(1);
            detailDtoList.forEach(detailDto -> detailDto.setItemNo(itemNo.getAndIncrement()));
            redCreditNoteItemDto.setRedCreditNoteItemDetailDtos(detailDtoList);
            output.add(redCreditNoteItemDto);
        });
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum();
        Integer pageSize = pageDomain.getPageSize();
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null) {
            pageSize = 10;
        }
        AtomicInteger itemNo = new AtomicInteger(((pageNum-1) * pageSize) + 1);
        output.forEach(item -> item.setItemNo(itemNo.getAndIncrement()));
        return output;
    }

    @Override
    public List<IssuedGoldenTaxDetailDto> searchIssuedGoldenTaxData(String businessId, IssuedGoldenTaxQueryDto queryDto) {
        IssuedGoldenTaxDetailDto issuedGoldenTaxDetailDto = new IssuedGoldenTaxDetailDto();
        return List.of(issuedGoldenTaxDetailDto);
    }

    @Override
    public Boolean updateRedCreditNoteData(String businessId, List<RedCreditNoteItemDto> input) {
        if (CollUtil.isEmpty(input)) {
            throw new ServiceException("红字确认单数据不能为空");
        }
        /*
         数据转换逻辑：
             1、红字确认单转已开金税：红字确认单—>原蓝票，用蓝票+金税行号+金税项目名称，找到SAP的已开金税的行数据，确定物料号+物料描述
             2、形成红冲信息：蓝字发票号+物料号合计含税金额（红字确认单上的“金额（不含税）”+”税额“），含税金额合计带到红冲信息的本次红冲金额字段
         */
        // 转换数据后入库
        List<StacFormCreditInvoiceReversal> tempDeductionData = new ArrayList<>();
        // 1、红字确认单转已开金税
        // 获取蓝票号清单
        List<String> blueInvoiceNoList = input.stream().map(RedCreditNoteItemDto::getBlueInvoiceNo)
                .filter(blueInvoiceNo -> StringUtils.isNotEmpty(blueInvoiceNo))
                .distinct()
                .toList();
        //todo 根据蓝票号清单，查询已开金税数据
        List<IssuedGoldenTaxDetailDto> issuedGoldenTaxData = new ArrayList<>();
        // 用蓝票+金税行号+金税项目名称，找到SAP的已开金税的行数据，确定物料号+物料描述
        Map<String, IssuedGoldenTaxDetailDto> issuedGoldenTaxDetailDtoMap = issuedGoldenTaxData.stream()
                .collect(Collectors.toMap(StacCreditInvoiceServiceImpl::getIssueGoldenTaxMatchKey,
                        Function.identity(), (v1, v2) -> v1));
        input.forEach(item -> {
            List<RedCreditNoteItemDetailDto> itemDetailList = item.getRedCreditNoteItemDetailDtos();
            if (CollUtil.isNotEmpty(itemDetailList)) {
                itemDetailList.forEach(itemDetail -> {
                    StacFormCreditInvoiceReversal tempDeduction = new StacFormCreditInvoiceReversal();
                    // 获取匹配key：蓝票号+金税行号+金税项目名称
                    String matchKey = String.join("#", item.getBlueInvoiceNo(), itemDetail.getItemName(), itemDetail.getItemName());
                    IssuedGoldenTaxDetailDto issuedGoldenTaxDetailDto = issuedGoldenTaxDetailDtoMap.get(matchKey);
                    if (issuedGoldenTaxDetailDto != null) {
                        // 物料编码
                        tempDeduction.setMrtl(issuedGoldenTaxDetailDto.getMrtl());
                        // 物料名称
                        tempDeduction.setMrtlTxt(issuedGoldenTaxDetailDto.getMrtlTxt());
                        // 蓝字发票号
                        tempDeduction.setOriginalInvoice(item.getBlueInvoiceNo());
                        // 红字确认单编号
                        tempDeduction.setConfirmationCode(item.getRedCreditNoteNo());
                        // 本次红冲金额 = 红字确认单上的“金额（不含税）”+”税额“
                        tempDeduction.setCurrAmount(NumberUtil.add(itemDetail.getAmountExclTax(), itemDetail.getTaxAmount()));
                        tempDeductionData.add(tempDeduction);
                    }
                });
            }
        });
        if (CollUtil.isEmpty(tempDeductionData)) {
            // 蓝字发票号+物料号合计含税金额（红字确认单上的“金额（不含税）”+”税额“），含税金额合计带到红冲信息的本次红冲金额字段
            List<StacFormCreditInvoiceReversal> deductionData = new ArrayList<>();
            tempDeductionData.stream()
                    .collect(Collectors.groupingBy(item -> String.join("#", item.getOriginalInvoice(), item.getMrtl())))
                    .forEach((key, value) -> {
                        StacFormCreditInvoiceReversal deduction = new StacFormCreditInvoiceReversal();
                        StacFormCreditInvoiceReversal tempDeduction = value.getFirst();
                        BeanUtil.copyProperties(tempDeduction, deduction);
                        deduction.setBusinessId(businessId);
                        deduction.setCurrAmount(value.stream()
                                .map(StacFormCreditInvoiceReversal::getCurrAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add));
                        deductionData.add(deduction);
                    });
            reversalService.saveOrUpdateBatch(deductionData, 100);
            reversalService.handleItemNum(businessId);
            ciHeadService.countBusinessAmount(businessId);
        }

        return true;
    }

    /**
     * @Description 获取已开金税与红字确认数据的匹配key
     * @param item 已开金税数据
     * @return java.lang.String
     */
    private static String getIssueGoldenTaxMatchKey(IssuedGoldenTaxDetailDto item) {
        // 蓝票(SAP金税票号)+金税行号+金税项目名称
        return String.join("#", item.getSapGoldenTaxInvoiceNo(), item.getSapGoldenTaxInvoiceNo(), item.getMrtlTxt());
    }

    @Override
    public Boolean updateIssuedGoldenTaxData(String businessId, List<IssuedGoldenTaxDetailDto> input) {
        // 已开金税数据转红冲信息数据
        if (CollUtil.isEmpty(input)) {
            throw new ServiceException("已开金税数据不能为空");
        }
        // todo 待确认转换时的唯一key？SAP金税票号 + 物料编码吗？还是系统发票号 + 发票行项目
        List<StacFormCreditInvoiceReversal> reversalData = input.stream().map(item -> {
            StacFormCreditInvoiceReversal reversal = new StacFormCreditInvoiceReversal();
            reversal.setBusinessId(businessId);
            return reversal;
        }).toList();
        // todo 唯一key相同的红冲是累加还是替换？
        reversalService.saveOrUpdateBatch(reversalData, 100);
        // 重新计算行项目编码
        reversalService.handleItemNum(businessId);
        // 更新业务表头合计金额
        ciHeadService.countBusinessAmount(businessId);
        return true;
    }

    @Override
    public Boolean validateCreditInvoiceReversal(String businessId) {
        /*
        01共享（选择红字确认单）提交时校验点：
            1、校验本次红冲金额合计＝账扣金额合计，否则报错：账扣金额合计与本次红冲金额合计不一致，请确认
            2、红冲信息模块，所有行“红字确认单状态”为购销双方已确认/无需确认，否则报错：红字确认单编号XXX状态为XXX，请确认
         */
        // 1、校验本次红冲金额合计＝账扣金额合计，否则报错：账扣金额合计与本次红冲金额合计不一致，请确认
        StacFormCreditInvoiceHead headData = ciHeadService.getBusinessHeadData(businessId);
        if (headData == null) {
            String msg = MessageFormat.format("业务单号：{0}的业务表头数据不存在", businessId);
            log.error(msg);
            throw new ServiceException(msg);
        }
        if (NumberUtil.equals(headData.getDeductionTotalAmount(), headData.getReversalTotalAmount())) {
            String msg = MessageFormat.format("业务单号：{0}的业务表头数据账扣金额合计与红冲金额合计不一致", businessId);
            log.error(msg);
            throw new ServiceException(msg);
        }
        // 2、红冲信息模块，所有行“红字确认单状态”为购销双方已确认/无需确认，否则报错：红字确认单编号XXX状态为XXX，请确认
        Map<String, List<String>> errorMap = reversalService.list(new LambdaQueryWrapper<>(StacFormCreditInvoiceReversal.class)
                        .select(StacFormCreditInvoiceReversal::getConfirmationCode,
                                StacFormCreditInvoiceReversal::getConfirmationStatus)
                        .eq(StacFormCreditInvoiceReversal::getBusinessId, businessId))
                .stream()
                // todo 待确认红字确认单状态编码
                .filter(item -> !StringUtils.equalsAny(item.getConfirmationStatus(), "01", "02"))
                .collect(Collectors.groupingBy(StacFormCreditInvoiceReversal::getConfirmationStatus,
                        Collectors.mapping(StacFormCreditInvoiceReversal::getConfirmationCode, Collectors.toList())));
        if (CollUtil.isNotEmpty(errorMap)) {
            String msg = errorMap.entrySet().stream()
                    .map(entry -> MessageFormat.format("红字确认单编号：{0}状态为{1}，请确认",
                            String.join(", ", entry.getValue()),
                            entry.getKey()))
                    .collect(Collectors.joining("；"));
            log.error(msg);
            throw new ServiceException(msg);
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean handleApplyRedInvoiceResult(Result<RedConfirmOrderReqCallback> resultData) {
        if (resultData == null) {
            return true;
        }
        /*
         通过YL10031-红字确认单申请请求、并通过：YL10032-红字确认单操作结果反馈接收反馈结果
         字段对应逻辑：
            actionType-操作类型，此方法只处理apply-申请的
            accountType-账户类型（AR 或 AP），业务只需要处理：AR
            customerSerialNo-对应业务单号
            redLetterNumber-红字确认单编号
            applyStatus-申请状态 详见：RedInvoiceApplyStatusEnum
         接收字段：redLetterNumber 成功时，此字段为空，需要调用：查询红字确认单(YL10038)：根据业务单号查询
         后续影响字段：applyStatus-申请状态，01-无需确认和04-购销双方已确认，才允许开红票
         注意：
            1、一个蓝字发票号对应一个红字确认单号，一个红字确认单号对应一个红字发票
            2、code：1 = 成功。其他都是失败必须返回错误码
            2、返回成功时，不会传红字确认单号，需要调用：查询红字确认单(YL10038)：根据业务单号查询
         */
        // 转换数据
        String code = resultData.getCode();
        RedConfirmOrderReqCallback result = resultData.getResult();
        if (result == null) {
            log.error("处理申请红字发票结果失败，结果数据为空");
            // 不处理，直接返回true
            return true;
        }
        // accountType-账户类型（AR 或 AP），业务只需要处理：AR
        if (!StringUtils.equals(result.getAccountType(), "AR")) {
            log.error("处理申请红字发票结果失败，账户类型非AR");
            return true;
        }
        // actionType-操作类型，此方法只处理apply-申请的
        if (!StringUtils.equals(result.getActionType(), "apply")) {
            log.error("处理申请红字发票结果失败，操作类型非apply");
            return true;
        }
        // 业务单号
        String businessId = result.getCustomerSerialNo();
        boolean isSuccess = StringUtils.equals(code, "1");
        if (isSuccess) {
            // todo 成功，调用：查询红字确认单(YL10038)：根据业务单号查询
            // 更新红冲明细中的：红字确认单号
            reversalService.update(new LambdaUpdateWrapper<>(StacFormCreditInvoiceReversal.class)
                    .eq(StacFormCreditInvoiceReversal::getBusinessId, businessId)
                    .set(StacFormCreditInvoiceReversal::getConfirmationCode, result.getRedLetterNumber()));
        } else {
            // 失败
            String errorEessage = resultData.getMessage();
            // 处理消息长度
            errorEessage = StringUtils.substring(errorEessage, 0, 200);
            // 更新明细错误消息
            reversalService.update(new LambdaUpdateWrapper<>(StacFormCreditInvoiceReversal.class)
                    .eq(StacFormCreditInvoiceReversal::getBusinessId, businessId)
                    .set(StacFormCreditInvoiceReversal::getConfirmationMsg, errorEessage));
        }

        CommCcpHead commCcpHead = headService.searchHeadByBusinessId(businessId);
        // 更新业务表头：确认红字确认单结果标识 0-false, 1-true，并结束等待节点
        ciHeadService.update(new LambdaUpdateWrapper<>(StacFormCreditInvoiceHead.class)
                .eq(StacFormCreditInvoiceHead::getBusinessId, businessId)
                .set(StacFormCreditInvoiceHead::getConfirmInvoiceResultFlag,
                        isSuccess ? AcrcConstant.OA_TRANSFER_YES : AcrcConstant.OA_TRANSFER_NO));
        // #7685提交流程事务管理逻辑优化 xinpu 20250113
        // 更新流程公共表头
        // processService.updateDraft(commCcpHead, ProcessConstants.Status.IN_PROCESS.getState());
        // 结束等待节点
        FlowTaskVo taskVo = new FlowTaskVo();
        taskVo.setFlowInstanceId(commCcpHead.getFlowInstanceId());
        // 是否进入FOC任务池, Y-是, N-否
        taskVo.setIsFocPool(isSuccess ? CommonConstants.NO_FLAG : CommonConstants.YES_FLAG);
        return processService.autoCompleteWaitTask(taskVo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean handleAutoInvoiceResult(InvoiceCallback resultData) {
        if (resultData == null) {
            return true;
        }
        /*
            开票成功/失败结果（YL10020）处理：YL21030 负数订单和红字确认单建立关联关系并触发开红票的结果
            1、YL10020只接失败就行：code：1 = 成功。其他都是失败
         */
        String code = resultData.getCode();
        boolean isSuccess = StringUtils.equals(code, "1");
        if (isSuccess) {
            // 不需要处理，直接返回 true
            return true;
        }
        // 失败
        String errorEessage = resultData.getMsg();
        // 处理消息长度
        errorEessage = StringUtils.substring(errorEessage, 0, 200);
        // YL10020 取salesBillNos 原始业务单号，多个会用逗号拼接起来 指的系统发票号，需要处理下-，只取前边的数据
        // todo 感觉这个返回的salesBillNos是业务单号，需确认
        // 逻辑上，只会一个单据
        String[] salesBillNos = StringUtils.split(resultData.getSalesBillNos(), ",");
        if (salesBillNos != null && salesBillNos.length > 0) {
            String salesBillNo = salesBillNos[0];
            // 只取-字符前边的数据
            String businessId = handleSalesBillNos(salesBillNo);
            // 更新明细错误消息
            reversalService.update(new LambdaUpdateWrapper<>(StacFormCreditInvoiceReversal.class)
                    .eq(StacFormCreditInvoiceReversal::getBusinessId, businessId)
                    .set(StacFormCreditInvoiceReversal::getInvoiceMsg, errorEessage));
            // 业务表头的开票标识，0-false, 1-true
            ciHeadService.update(new LambdaUpdateWrapper<>(StacFormCreditInvoiceHead.class)
                    .eq(StacFormCreditInvoiceHead::getBusinessId, businessId)
                    .set(StacFormCreditInvoiceHead::getInvoiceResultFlag, AcrcConstant.OA_TRANSFER_NO));
            CommCcpHead commCcpHead = headService.searchHeadByBusinessId(businessId);
            // #7685提交流程事务管理逻辑优化 xinpu 20250113
            // 更新流程公共表头
            // processService.updateDraft(commCcpHead, ProcessConstants.Status.IN_PROCESS.getState());
            // 结束等待节点
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setFlowInstanceId(commCcpHead.getFlowInstanceId());
            // 是否进入FOC任务池, Y-是, N-否
            taskVo.setIsFocPool(CommonConstants.YES_FLAG);
            return processService.autoCompleteWaitTask(taskVo);
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean handleCreditInvoiceResult(SalesInvoiceCallback resultData) {
        if (resultData == null) {
            return true;
        }
        /*
            开票成功/失败结果（YL10019）处理：YL21030 负数订单和红字确认单建立关联关系并触发开红票的具体信息
            1、YL10020只判断是否失败，YL10019是发票具体信息
            2、YL10019 取relationList中salesbillItemNo，业务单明细号和salesbillNo业务单号，都是指的SAP的系统发票号，需要处理-符号
         */
        SalesInvoiceCallback.InvoiceMain invoiceMain = resultData.getInvoiceMain();
        if (invoiceMain == null) {
            log.error("YL10019结果处理，invoiceMain为空");
            return true;
        }
        List<SalesInvoiceCallback.Relation> relationList = resultData.getRelationList();
        if (CollUtil.isEmpty(relationList)) {
            log.error("YL10019结果处理，relationList为空");
            return true;
        }
        // todo 业务单号
        String businessId = invoiceMain.getSalesbillNo();
        // 发票号码
        String invoiceNo = invoiceMain.getInvoiceNo();
        // 处理关联关系：salesbillItemNo，业务单明细号和salesbillNo业务单号，都是指的SAP的系统发票号，需要处理-符号
        List<BillingResultDto> hanleData = new ArrayList<>();
        for (SalesInvoiceCallback.Relation relation : relationList) {
            // SAP系统发票号清单
            String salesbillNo = relation.getSalesbillNo();
            if (StringUtils.isEmpty(salesbillNo)) {
                log.error("YL10019结果处理，salesbillNo为空");
                throw new ServiceException("YL10019结果处理，salesbillNo为空");
            }
            // SAP发票行项目清单
            String salesbillItemNo = relation.getSalesbillItemNo();
            if (StringUtils.isEmpty(salesbillItemNo)) {
                log.error("YL10019结果处理，salesbillItemNo为空");
                throw new ServiceException("YL10019结果处理，salesbillItemNo为空");
            }
            // 根据逗号转数组
            String[] salesbillNos = StringUtils.split(salesbillNo, ",");
            String[] salesbillItemNos = StringUtils.split(salesbillItemNo, ",");
            if (salesbillNos.length != salesbillItemNos.length) {
                log.error("YL10019结果处理，salesbillNo和salesbillItemNo长度不一致");
                throw new ServiceException("YL10019结果处理，salesbillNo和salesbillItemNo长度不一致");
            }
            // 转换数据
            for (int i = 0; i < salesbillNos.length; i++) {
                BillingResultDto billingResultDto = new BillingResultDto();
                String tempSysInvoice = salesbillNos[i];
                // 取-字符前边的数据
                tempSysInvoice = handleSalesBillNos(tempSysInvoice);
                billingResultDto.setSysInvoice(tempSysInvoice);
                billingResultDto.setInvoiceItem(salesbillItemNos[i]);
                billingResultDto.setInvoiceNo(invoiceNo);
                hanleData.add(billingResultDto);
            }
        }
        if (CollUtil.isEmpty(hanleData)) {
            log.error("YL10019结果处理，hanleData为空");
            throw new ServiceException("YL10019结果处理，转换：SAP系统发票和开票平台发票号关系失败");
        }
        boolean isSuccess = reversalService.updateCreditInvoice(hanleData);
        // 更新数据
        if (isSuccess) {
            // 检查单据是否都有了发票号
            List<StacFormCreditInvoiceReversal> noCreditInvoiceList = reversalService.list(
                    new LambdaQueryWrapper<>(StacFormCreditInvoiceReversal.class)
                            .eq(StacFormCreditInvoiceReversal::getBusinessId, businessId)
                            .isNull(StacFormCreditInvoiceReversal::getCreditInvoice));
            if (CollUtil.isNotEmpty(noCreditInvoiceList)) {
                isSuccess = false;
            }
        } else {
            // 更新明细错误消息
            reversalService.update(new LambdaUpdateWrapper<>(StacFormCreditInvoiceReversal.class)
                    .eq(StacFormCreditInvoiceReversal::getBusinessId, businessId)
                    .set(StacFormCreditInvoiceReversal::getInvoiceMsg, "保存开票平台发票号失败"));
        }
        // 结束等待节点
        // 业务表头的开票标识，0-false, 1-true
        ciHeadService.update(new LambdaUpdateWrapper<>(StacFormCreditInvoiceHead.class)
                .eq(StacFormCreditInvoiceHead::getBusinessId, businessId)
                .set(StacFormCreditInvoiceHead::getInvoiceResultFlag,
                        isSuccess ? AcrcConstant.OA_TRANSFER_YES : AcrcConstant.OA_TRANSFER_NO));
        CommCcpHead commCcpHead = headService.searchHeadByBusinessId(businessId);
        // #7685提交流程事务管理逻辑优化 xinpu 20250113
        // 更新流程公共表头
        // processService.updateDraft(commCcpHead, ProcessConstants.Status.IN_PROCESS.getState());
        // 结束等待节点
        FlowTaskVo taskVo = new FlowTaskVo();
        taskVo.setFlowInstanceId(commCcpHead.getFlowInstanceId());
        // 是否进入FOC任务池, Y-是, N-否
        taskVo.setIsFocPool(isSuccess ? CommonConstants.NO_FLAG : CommonConstants.YES_FLAG);
        return processService.autoCompleteWaitTask(taskVo);
    }

    @Override
    public StacFormCreditInvoiceHead searchStacCreditInvoiceHeadData(String businessId) {
        StacFormCreditInvoiceHead head = ciHeadService.getOne(new LambdaQueryWrapper<>(StacFormCreditInvoiceHead.class)
                .eq(StacFormCreditInvoiceHead::getBusinessId, businessId)
                .last("limit 1"));
        if (head == null) {
            throw new ServiceException("未找到对应的业务表头数据");
        }
        return head;
    }

    /**
     * @Description 处理发票号码
     * @param tempSysInvoice 发票号码
     * @return 处理后的发票号码
     */
    private static String handleSalesBillNos(String tempSysInvoice) {
        return StringUtils.substringBefore(tempSysInvoice, "-");
    }

    /**
     * @Description 发起流程前处理业务数据
     * @param input 输入参数
     */
    private void handleBusinessDataForStartProcess(StacFormCreditInvoiceDto input) {
        // ar12-特殊红字发票流程
        CommCcpHead head = input.getHeadData();
        AcrcProcTypeEnum procTypeEnum = AcrcProcTypeEnum.AR12;
        head.setProcType(procTypeEnum.getProcType());
        head.setProcTypeTxt(procTypeEnum.getProcTypeDesc());
        head.setBusinessType(procTypeEnum.getProcType());
        head.setBusinessTypeTxt(procTypeEnum.getProcTypeDesc());
        // 申请人：智能助手 增加校验，如果Applicant为空时才默认赋值
        if (StringUtils.isEmpty(head.getApplicant())) {
            head.setApplicant(UserConstants.CCP_SYS_USER_START_PROC);
            head.setApplicantTxt("智能财务助手");
        }
        // 处理业务员
        String saleEmployees = BatchFormUtils.getSaleEmployees(head.getSalesOrg(), head.getCustomer(), head.getBu());
        if (StringUtils.isEmpty(saleEmployees)) {
            log.error("根据对账规则没有找到业务员");
            throw new ServiceException("根据对账规则没有找到业务员");
        }
        // 根据公司生成业务单号
        final String businessId = processService.generateBusinessId(head);
        if (StringUtils.isEmpty(businessId)) {
            throw new ServiceException("根据公司生成业务单号失败");
        }
        head.setBusinessId(businessId);
        head.setSaleEmployees(saleEmployees);
        // 补齐表头数据：待补齐字段：公司性质（1营销公司），HR组织编码，HR组织描述，集团，系统，客户组3编码，销售区域信息
        headService.completeHead(head);
        // 处理账扣信息
        int itemNum = 1;
        for (StacFormCreditInvoiceDeduction item : input.getDeductionData()) {
            item.setBusinessId(businessId);
            item.setItemNum(itemNum++);
        }
    }

    /**
     * @Description 转换业务表头数据合计
     * @param input 入参
     * @return cn.wilmar.acrc.domain.StacFormCreditInvoiceHead
     */
    private StacFormCreditInvoiceHead convertBusinessHeadForStartProcess(@NotNull StacFormCreditInvoiceDto input) {
        CommCcpHead headData = input.getHeadData();
        if (StringUtils.isEmpty(headData.getBusinessId())) {
            throw new ServiceException("公共表头数据的业务单号不能为空");
        }
        // 查询对账规则中：是否销方申请红字确认单
        AcrcRuleForm acrcRuleForm = ruleService.queryRuleFormByBusKey(headData.getSalesOrg(), headData.getBu(), headData.getCustomer());
        if (acrcRuleForm == null) {
            String msg = MessageFormat.format("根据：销售组织：{0}，事业部：{1}，客户：{2}没有找到对账规则", headData.getSalesOrg(), headData.getBu(), headData.getCustomer());
            log.error(msg);
            throw new ServiceException(msg);
        }
        StacFormCreditInvoiceHead businessHead = new StacFormCreditInvoiceHead();
        businessHead.setBusinessId(headData.getBusinessId());
        // 是否销方申请红字确认单
        Integer sellerApplyCreditInvoice = acrcRuleForm.getSellerApplyCreditInvoice();
        businessHead.setSellerApplyCreditInvoice(sellerApplyCreditInvoice != null ? sellerApplyCreditInvoice : 0);
        // 账扣信息
        List<StacFormCreditInvoiceDeduction> deductionData = input.getDeductionData();
        if (CollUtil.isNotEmpty(deductionData)) {
            // 账扣金额合计
            BigDecimal deductionTotalAmount = deductionData.stream()
                    .map(item -> NumberUtil.nullToZero(item.getDeductionAmountInclTax()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            businessHead.setDeductionTotalAmount(deductionTotalAmount);
        }
        // 红冲信息
        List<StacFormCreditInvoiceReversal> reversalData = input.getReversalData();
        if (CollUtil.isNotEmpty(reversalData)) {
            // 红冲金额合计
            BigDecimal reversalTotalAmount = reversalData.stream()
                    .map(item -> NumberUtil.nullToZero(item.getCurrAmount()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            businessHead.setReversalTotalAmount(reversalTotalAmount);

        }
        // 借贷项明细信息
        List<StacFormCreditInvoiceLoan> loanData = input.getLoanData();
        if (CollUtil.isNotEmpty(loanData)) {
            // 借贷项金额合计
            BigDecimal loanTotalAmount = loanData.stream()
                    .map(item -> NumberUtil.nullToZero(item.getPriceAftDisc()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            businessHead.setLoanTotalAmount(loanTotalAmount);
        }
        // 合同费用记账明细
        List<StacFormCreditInvoiceContractFee> contractFeeData = input.getContractFeeData();
        if (CollUtil.isNotEmpty(contractFeeData)) {
            // 合同费用记账金额合计
            BigDecimal contractFeeTotalAmount = contractFeeData.stream()
                    .map(item -> NumberUtil.nullToZero(item.getCxAmount()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            businessHead.setContractTotalAmount(contractFeeTotalAmount);
        }

        // todo 是否销方申请红字确认单 = 是的，根据：红票物料自动分摊自动转换红冲信息
        if (sellerApplyCreditInvoice != null && sellerApplyCreditInvoice == 1) {
            /*
            一、数据范围：①配置逻辑——①排除近X个月②仅包含近X个月（每次取3个月的时间范围，未完全分摊，继续往前3个月：如维护排除近2个月，当前时间2025-9-5，则系统第一次取时间范围为2025-4-5至2025-7-4，第二次则为2025-1-5至2025-4-4）
                    ②通用逻辑——非三线品牌（人工挑选时，VAT发票日期默认带出，可修改，不做三线品牌的限制）
                    ③配置逻辑——与上传的费用明细的物料一致的物料
                    ④配置逻辑——与维护的产线一致的物料
                    ⑤配置逻辑——与账扣明细中的厂编一致（麦德龙）
            二、数据排序：
                ②可用毛利降序	
                ③发票日期降序	
                ④实际可用金额降序（按配置，最大可红冲金额-已红冲金额VS毛利可用金额熟小）    待确认
            三、挑选出的数据按照蓝字发票号+物料号的维度，形成红冲信息，带入到流程界面中
         */

            // todo 转换数据后，赋值业务单号， 并添加到input中
        }

        return businessHead;
    }

    private String getRedCreditNote(String status) {
        if (StringUtils.isEmpty(status)) {
            return "未知";
        }
        // 红字确认单状态描述：1 正常；2 开票已提交；0 作废；9 删除
        return switch (status) {
            case "1" -> "正常";
            case "2" -> "开票已提交";
            case "0" -> "作废";
            case "9" -> "删除";
            default -> "未知";
        };
    }
}
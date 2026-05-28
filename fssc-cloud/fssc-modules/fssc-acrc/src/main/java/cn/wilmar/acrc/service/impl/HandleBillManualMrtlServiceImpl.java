package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.domain.CfgBillDiscountMrtlShareHead;
import cn.wilmar.acrc.domain.DiffFormBillMrtl;
import cn.wilmar.acrc.domain.dto.BillAutoMrtlDto;
import cn.wilmar.acrc.domain.dto.MaterialGrossProfitDTO;
import cn.wilmar.acrc.domain.dto.MrtlAllocDTO;
import cn.wilmar.acrc.domain.rfc.LoanInvoiceInputDTO;
import cn.wilmar.acrc.domain.rfc.LoanInvoiceOutputDetailDTO;
import cn.wilmar.acrc.domain.vo.MaterialGrossProfitFilterVO;
import cn.wilmar.acrc.domain.vo.MrtlAllocFilterVo;
import cn.wilmar.acrc.service.IAcrcFormSapDataService;
import cn.wilmar.acrc.service.IAcrcMarketGrossProfitService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.ICfgBillDiscountMrtlShareHeadService;
import cn.wilmar.acrc.service.IDiffFormBatchHeadService;
import cn.wilmar.acrc.service.IDiffFormBillMrtlService;
import cn.wilmar.acrc.service.IExternalInterfaceService;
import cn.wilmar.acrc.service.IHandleBillManualMrtlService;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.MultiVauleFilterConstant;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.web.page.PageDomain;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.system.api.domain.MdmCustomerMgtAttr;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * @Description: 票折人工分摊物料接口
 * @Author: zhouming
 * @Date: 2024年12月13日 13:29
 * @Version: v1.0
 **/
@Service
public class HandleBillManualMrtlServiceImpl implements IHandleBillManualMrtlService {

    private final IAcrcFormSapDataService acrcFormSapDataService;
    private final IAcrcMdmService acrcMdmService;
    private final ICfgBillDiscountMrtlShareHeadService cfgMrtlShareHeadService;
    private final IDiffFormBatchHeadService businessHeadService;
    private final IDiffFormBillMrtlService billMrtlService;
    private final IExternalInterfaceService externalInterfaceService;
    private final IAcrcMarketGrossProfitService acrcMarketGrossProfitService;

    @Autowired
    public HandleBillManualMrtlServiceImpl(IAcrcFormSapDataService acrcFormSapDataService,
                                           IAcrcMdmService acrcMdmService,
                                           ICfgBillDiscountMrtlShareHeadService cfgMrtlShareHeadService,
                                           IDiffFormBatchHeadService businessHeadService,
                                           IDiffFormBillMrtlService billMrtlService,
                                           IExternalInterfaceService externalInterfaceService,
                                           IAcrcMarketGrossProfitService acrcMarketGrossProfitService) {
        this.acrcFormSapDataService = acrcFormSapDataService;
        this.acrcMdmService = acrcMdmService;
        this.cfgMrtlShareHeadService = cfgMrtlShareHeadService;
        this.businessHeadService = businessHeadService;
        this.billMrtlService = billMrtlService;
        this.externalInterfaceService = externalInterfaceService;
        this.acrcMarketGrossProfitService = acrcMarketGrossProfitService;
    }

    @Override
    public List<BillAutoMrtlDto> getMrtlAllocBatchInsideByFilter(String businessId, MrtlAllocFilterVo filter) {
        // 根据业务单号取票折分摊配置
        CfgBillDiscountMrtlShareHead cfgAllocHead = getBillDiscountMrtlShare(businessId);
        String batchNo = filter.getBatchNo();
        // 查询对账批次收退货物料信息
        List<BillAutoMrtlDto> sMrtlList = acrcFormSapDataService.queryAutoMrtlList(batchNo, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT);
        if (CollUtil.isEmpty(sMrtlList)) {
            return new ArrayList<>();
        }
        // 查询对账批次非收退货物料信息
        //获取归属项目组
        Map<String, String> projectGrpMap = TicketDiscountUtils.getProjectTeamMap();
        //获取物料组产线
        Map<String, String> mtrlGrpMap = TicketDiscountUtils.getMaterialGroupMap();
        List<BillAutoMrtlDto> zMrtlList = acrcFormSapDataService.queryAutoMrtlList(batchNo, AcrcConstant.CUST_DATA_TYPE_DISCOUNT);
        // 取非收退货物料折后含税金额MAP
        Map<String, BigDecimal> zMrtlMap = new HashMap<>();
        if (CollUtil.isNotEmpty(zMrtlList)) {
            zMrtlMap.putAll(zMrtlList.stream()
                    .collect(Collectors.toMap(BillAutoMrtlDto::getMrtl, BillAutoMrtlDto::getPriceAftDisc, BigDecimal::add)));
        }
        // 收退货物料清单
        List<String> matnrList = sMrtlList.stream().map(BillAutoMrtlDto::getMrtl).distinct().toList();
        //获取物料主数据对应归属项目组、产线
        Map<String, MdmSapMaterialHead> materialMap = acrcMdmService.getSapMaterialByMatnrs(matnrList);

        // 查询毛利表数据
        String bukrs = filter.getBukrs();
        //如果销售组织为空，则重新获取
        if (StringUtils.isEmpty(bukrs)) {
            bukrs = BatchFormUtils.getBukrsByVkorg(filter.getSalesOrg());
        }
        // 毛利数据MAP
        Map<String, BigDecimal> grossProfitMap = queryGrossProfitData(bukrs, matnrList);
        // 当前单据已分摊金额：此物料在票折费用已分摊页签的分摊金额合计，需要取相反数
        Map<String, BigDecimal> billUsedAmountMap = getBillUsedAmountMap(businessId);

        // 费用税率
        BigDecimal feeTax = filter.getFeeTax();
        BigDecimal tax9 = new BigDecimal(9);
        BigDecimal tax13 = new BigDecimal(13);
        // 合并数据
        sMrtlList.forEach(item -> {
            // 赋值：对账批次的对账金额-分摊过程中不可变，所有我司物料汇总金额 = 折后含税金额 + 非收退货物料折后含税金额
            item.setBatchAmount(item.getPriceAftDisc().add(NumberUtil.nullToZero(zMrtlMap.get(item.getMrtl()))));
            // 计算对账批次的待分摊金额，根据分摊配置计算逻辑 = 收退货物料金额 - 下限金额
            handleBillAutoMrtlByCfgHead(item, cfgAllocHead);
            // 票折已分摊金额
            item.setUsedAmount(billUsedAmountMap.getOrDefault(item.getMrtl(), BigDecimal.ZERO));
            // 剩余可分摊金额
            item.setHandleAmount(item.getBatchHandleAmount().subtract(item.getUsedAmount()));
            // 毛利金额
            item.setGrossHandleAmount(grossProfitMap.getOrDefault(item.getMrtl(), BigDecimal.ZERO));
            // 赋值项目组和产线
            MdmSapMaterialHead sapMaterial = materialMap.get(item.getMrtl());
            //归属项目组
            item.setProjectGroup(sapMaterial != null ? sapMaterial.getZgsx() : StringUtils.EMPTY);
            item.setProjectGroupTxt(projectGrpMap.get(item.getProjectGroup()));
            // 税率排序号
            handleAutoMrtlTaxSort(item, feeTax, tax9, tax13);
        });

        return sMrtlList;
    }

    @Override
    public TableDataInfo<MrtlAllocDTO> getMrtlAllocBatchOutsideByFilter(String businessId, MrtlAllocFilterVo filter, PageDomain pageDomain) {
        TableDataInfo<MrtlAllocDTO> output = new TableDataInfo<>();
        output.setTotal(0);
        output.setCode(Constants.SUCCESS);

        if(ObjectUtil.isNotEmpty(filter) && null == filter.getFkdatBegin() && null == filter.getFkdatEnd()){
            throw new ServiceException("系统发票日期不能为空!");
        }

        DiffFormBatchHead head = businessHeadService.searchBatchHead(businessId);
        if(ObjectUtil.isEmpty(head)){
            output.setRows(new ArrayList<>());
            output.setMsg("无物料分摊数据!");
            return output;
        }

        String batchNo = filter.getBatchNo();
        String vkorg = head.getSalesOrg();
        String cust = head.getCust();
        String bu = head.getBu();
        //前端会传入
//        String kkber = BatchFormUtils.getKkberByBatchNo(batchNo);
//        filter.setKkber(kkber);
        MdmCustomerMgtAttr custMgtAttr = acrcMdmService.queryCustMgtAttr(vkorg, bu, cust);
        if(ObjectUtil.isNotEmpty(custMgtAttr)){
            filter.setVtweg(custMgtAttr.getVtweg());
        }

        //手动分摊查询批次外
        List<MrtlAllocDTO> rsList = getAllocOutsideData(businessId, filter);

        if(CollUtil.isEmpty(rsList)){
            output.setRows(new ArrayList<>());
            output.setMsg("无物料分摊数据!");
            return output;
        }

        // 对list做过滤和排序
        List<String> includeInvoiceList = new ArrayList<>();
        List<String> excludeInvoiceList = new ArrayList<>();
        List<String> includeMrtlList = new ArrayList<>();
        List<String> excludeMrtlList = new ArrayList<>();
        MultiVauleFilterVo mrtl = filter.getMrtl();
        MultiVauleFilterVo invoice = filter.getSysInvoice();
        handleFilterDataOutSide(mrtl, excludeMrtlList, includeMrtlList, invoice, excludeInvoiceList, includeInvoiceList);
        // 定义过滤规则
        Predicate<MrtlAllocDTO> condition = item ->
                ((CollUtil.isEmpty(includeMrtlList) || includeMrtlList.contains(item.getMrtl()))
                        && (CollUtil.isEmpty(excludeMrtlList) || !excludeMrtlList.contains(item.getMrtl()))
                        && (CollUtil.isEmpty(includeInvoiceList) || includeInvoiceList.contains(item.getTax().stripTrailingZeros().toPlainString()))
                        && (CollUtil.isEmpty(excludeInvoiceList) || !excludeInvoiceList.contains(item.getTax().stripTrailingZeros().toPlainString()))
                );
        List<MrtlAllocDTO> rows = new ArrayList<>(rsList.stream().filter(condition).toList());
        if (CollUtil.isEmpty(rows)) {
            output.setRows(new ArrayList<>());
            output.setMsg("未找到符合要求的数据!");
            return output;
        }
        /*
         排序逻辑
        （1）先展示与此拆分行对应的费用明细行税率一致的数据（若费用明细行无税率，则按9%、13%、其他）
        （2）同税率内部排序逻辑为：按照剩余可分摊金额从大到小排序
         */
        rows.sort(Comparator
                .comparing(MrtlAllocDTO::getTaxSortNum,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(MrtlAllocDTO::getHandleAmount,
                        Comparator.nullsLast(Comparator.reverseOrder())));

        // 分页
        // 页码从0开始
        int pageNumber = pageDomain.getPageNum() < 1 ? 0 : pageDomain.getPageNum() - 1;
        int pageSize = pageDomain.getPageSize();
        // 计算起始索引（对于第二页应该是10）
        int startIndex = pageNumber * pageSize;
        // 跳过前面的元素直到起始索引位置（对于第二页应该是跳过前10个元素）
        // 限制输出的元素数量为pageSize（对于第二页应该是10个元素）
        List<MrtlAllocDTO> handleData = rows.stream()
                .skip(startIndex)
                .limit(pageSize)
                .toList();
        // 转换数据
        if (CollUtil.isNotEmpty(handleData)) {
            // 处理前端用到的相关字段
            handleData.forEach(item -> {
                // 对账批次号
                item.setBatchNo(batchNo);
                // 税率
                item.setTax(item.getTax() != null ? item.getTax().stripTrailingZeros() : null);
                // 对账批次可分摊总额 = 折后含税金额
                //item.setOrigUsableAmt(item.getPriceAftDisc());
                // 价格组
                item.setPriceGrp(item.getPriceGrp());
                // 行项目编码-批次号&物料编码
                item.setItemId(String.join(AcrcConstant.STR_CONNECTOR, item.getBatchNo(), item.getMrtl()));
            });

            output.setRows(handleData);
            output.setTotal(rows.size());
        } else {
            output.setRows(new ArrayList<>());
        }

        return output;
    }

    /**
     * @MethodName: getAllocOutsideData
     * @Description: 获取手动分摊批次外物料信息
     * @Author: yangmingrui
     * @Date: 2025/3/18 18:04
     * @param: businessId
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.MrtlAllocDTO>
     */
    private List<MrtlAllocDTO> getAllocOutsideData(String businessId, MrtlAllocFilterVo filter){
        List<MrtlAllocDTO> rsList = new ArrayList<>();
        List<LoanInvoiceOutputDetailDTO> loanInvoiceList = getLoanInvoiceInfo(filter);
        if(CollUtil.isNotEmpty(loanInvoiceList)){
            //获取归属项目组
            Map<String, String> projectGrpMap = TicketDiscountUtils.getProjectTeamMap();
            //获取物料组产线
            Map<String, String> mtrlGrpMap = TicketDiscountUtils.getMaterialGroupMap();
            // 收退货物料清单
            List<String> matnrList = loanInvoiceList.stream().map(
                    LoanInvoiceOutputDetailDTO::getMatnr).filter(StringUtils::isNotEmpty).toList();
            //获取物料主数据对应归属项目组、产线
            Map<String, MdmSapMaterialHead> materialMap = acrcMdmService.getSapMaterialByMatnrs(matnrList);
            // 查询毛利表数据
            String bukrs = filter.getBukrs();
            //如果销售组织为空，则重新获取
            if (StringUtils.isEmpty(bukrs)) {
                bukrs = BatchFormUtils.getBukrsByVkorg(filter.getSalesOrg());
            }
            // 毛利数据MAP
            Map<String, BigDecimal> grossProfitMap = queryGrossProfitData(bukrs, matnrList);
            // 当前单据已分摊金额：此物料在票折费用已分摊页签的分摊金额合计，需要取相反数
            Map<String, BigDecimal> billUsedAmountMap = getBillUsedAmountMap(businessId);

            // 费用税率
            BigDecimal feeTax = filter.getFeeTax();
            BigDecimal tax9 = new BigDecimal(9);
            BigDecimal tax13 = new BigDecimal(13);

            //对结果进行处理
            loanInvoiceList.forEach(item->{
                MrtlAllocDTO mrtlAllocDTO = new MrtlAllocDTO();
                mrtlAllocDTO.setBatchAmount(null);
                mrtlAllocDTO.setBatchNo(null);
                mrtlAllocDTO.setCscode(item.getCsCode());
                mrtlAllocDTO.setCsText(item.getCsText());
                mrtlAllocDTO.setCurrency(item.getWaers());
                // #8567 增加折扣率 取绝对值
                mrtlAllocDTO.setDeductPoint(NumberUtil.nullToZero(item.getDiscount()).abs());
                mrtlAllocDTO.setDiscount605(item.getDiscount605());
                mrtlAllocDTO.setGrossHandleAmount(grossProfitMap.getOrDefault(item.getMatnr(), BigDecimal.ZERO));
                mrtlAllocDTO.setHandleAmount(null);
                mrtlAllocDTO.setItemId(null);
                mrtlAllocDTO.setInvoiceDate(item.getBillingDay());
                mrtlAllocDTO.setInvoiceNo(item.getVbelnFp());
                mrtlAllocDTO.setInvoiceNum(item.getPosnr());
                mrtlAllocDTO.setInvoiceNum(item.getFkimg());
                mrtlAllocDTO.setInvoiceType(item.getFkart());
                mrtlAllocDTO.setKkber(item.getKkber());
                mrtlAllocDTO.setKkberTxt(null);
                mrtlAllocDTO.setLoanAmt(null);
                mrtlAllocDTO.setLowerLimitAmount(null);
                mrtlAllocDTO.setMrtl(item.getMatnr());
                mrtlAllocDTO.setMrtlTxt(item.getMaktx());
                mrtlAllocDTO.setMydd(item.getMydd());
                mrtlAllocDTO.setOrigUsableAmt(null);
                mrtlAllocDTO.setPriceGrp(item.getKonda());
                mrtlAllocDTO.setProductLine(null);
                mrtlAllocDTO.setProductLineTxt(null);
                // 赋值项目组和产线
                MdmSapMaterialHead sapMaterial = materialMap.get(item.getMatnr());
                mrtlAllocDTO.setProjectGroup(sapMaterial != null ? sapMaterial.getZgsx() : StringUtils.EMPTY);
                mrtlAllocDTO.setProjectGroupTxt(projectGrpMap.get(mrtlAllocDTO.getProjectGroup()));
                mrtlAllocDTO.setPosnr(null);
                mrtlAllocDTO.setProdLine(item.getSpart());
                mrtlAllocDTO.setProdLineTxt(item.getVtext());
                mrtlAllocDTO.setSendTo(item.getKunnr2());
                mrtlAllocDTO.setTax(null);
                mrtlAllocDTO.setUnit(null);
                mrtlAllocDTO.setUsedAmount(billUsedAmountMap.getOrDefault(item.getMatnr(), BigDecimal.ZERO));
                mrtlAllocDTO.setUpperLimitAmount(null);
                mrtlAllocDTO.setVatNum(item.getVatnum());
                mrtlAllocDTO.setVbeln(null);
                mrtlAllocDTO.setVtweg(item.getVtweg());
                mrtlAllocDTO.setVtwegTxt(null);
                mrtlAllocDTO.setXilei(null);
                mrtlAllocDTO.setXileiTxt(null);
                mrtlAllocDTO.setZno2(item.getZno2());
                mrtlAllocDTO.setZivDate(item.getZivDate());
                // 税率排序号
                handleManualMrtlTaxSort(mrtlAllocDTO, feeTax, tax9, tax13);
                rsList.add(mrtlAllocDTO);
            });
        }
        if (CollUtil.isNotEmpty(rsList)) {
            return new ArrayList<>(rsList.stream()
                    .collect(Collectors.toMap(
                            MrtlAllocDTO::getMrtl,
                            Function.identity(),
                            (oldValue, newValue) -> oldValue
                    ))
                    .values());
        }
        return rsList;
    }

    /**
     * @MethodName: convertLoanInvoiceInput
     * @Description: 转换借贷项系统发票查询接口入参
     * @Author: yangmingrui
     * @Date: 2025/3/7 11:10
     * @param: filter
     * @return: cn.wilmar.acrc.domain.rfc.LoanInvoiceInputDTO
     */
    private LoanInvoiceInputDTO convertLoanInvoiceInput(MrtlAllocFilterVo filter){
        LoanInvoiceInputDTO input = new LoanInvoiceInputDTO();
        input.setImVkorg(filter.getSalesOrg());
        input.setImKunnr(filter.getCust());
//        input.setImMatnr(filter.getMatnr());
        Date fkdatBegin = filter.getFkdatBegin();
        input.setImFkdatF(fkdatBegin != null ? DateUtils.parseDateToStr(AcrcConstant.DATE_FORMAT_PART2, fkdatBegin) : null);
        Date fkdatEnd = filter.getFkdatEnd();
        input.setImFkdatT(fkdatEnd != null ? DateUtils.parseDateToStr(AcrcConstant.DATE_FORMAT_PART2, fkdatEnd) : null);
//        input.setImVbelnfp(filter.getSysInvoice());
        input.setImKkber(filter.getKkber());
        input.setImVtweg(filter.getVtweg());
        //业务原因标记（'X'，‘’）如果‘’不取发票类型20，21
        input.setImFlag(filter.getFlag());
        return input;
    }

    /**
     * @MethodName: getLoanInvoiceInfo
     * @Description: 获取借贷项系统发票信息
     * @Author: yangmingrui
     * @Date: 2025/3/17 22:39
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.rfc.LoanInvoiceOutputDetailDTO>
     */
    private List<LoanInvoiceOutputDetailDTO> getLoanInvoiceInfo(MrtlAllocFilterVo filter) {
//        // 1. 提取并过滤kkber集合（自动处理null和空值）
//        Set<String> kkberSet = acrcMdmService.queryCustomerKkber(
//                        filter.getSalesOrg(),
//                        filter.getCust(),
//                        filter.getBu()
//                ).stream()
//                .map(CustomerKkberDTO::getKkber)
//                .filter(StringUtils::isNotEmpty)
//                .collect(Collectors.toSet());
//
//        // 2. 提前返回空集合（避免无效查询）
//        if (kkberSet.isEmpty()) {
//            return Collections.emptyList();
//        };

        // 3. 查询并过滤数据（使用Set提升contains性能）
        LoanInvoiceInputDTO input = convertLoanInvoiceInput(filter);
        return externalInterfaceService.queryLoanInvoiceData(input);
//        if(CollUtil.isEmpty(list)){
//            return Collections.emptyList();
//        }
//        return list.stream().filter(item -> kkberSet.contains(item.getKkber()))
//                .collect(Collectors.toList());
    }



    private static void handleAutoMrtlTaxSort(BillAutoMrtlDto item, BigDecimal feeTax, BigDecimal tax9, BigDecimal tax13) {
        if (feeTax == null) {
            if (item.getTax().compareTo(tax9) == 0) {
                item.setTaxSortNum(1);
            } else if (item.getTax().compareTo(tax13) == 0) {
                item.setTaxSortNum(2);
            } else {
                item.setTaxSortNum(3);
            }
        } else {
            if (item.getTax().compareTo(feeTax) == 0) {
                item.setTaxSortNum(0);
            } else if (item.getTax().compareTo(tax9) == 0) {
                item.setTaxSortNum(1);
            } else if (item.getTax().compareTo(tax13) == 0) {
                item.setTaxSortNum(2);
            } else {
                item.setTaxSortNum(3);
            }
        }
    }

    private Map<String, BigDecimal> getBillUsedAmountMap(String businessId) {
        List<DiffFormBillMrtl> billUsedData = billMrtlService.list(new LambdaQueryWrapper<DiffFormBillMrtl>()
                .eq(DiffFormBillMrtl::getBusinessId, businessId)
                .isNotNull(DiffFormBillMrtl::getMrtl));
        if (CollUtil.isEmpty(billUsedData)) {
            return new HashMap<>();
        }
        return billUsedData
                .stream()
                .collect(Collectors.toMap(DiffFormBillMrtl::getMrtl,
                        item -> item.isShowSplit() ? NumberUtil.nullToZero(item.getBuckleAmount()).negate() : NumberUtil.nullToZero(item.getSplitAmount().negate()),
                        BigDecimal::add));
    }

    /**
     * @Description 根据配置表头处理物料清单
     * @param autoMrtlDto 待处理物料清单
     * @param shareHead 配置表头
     * @Author xinpu
     * @Date 2025-01-07 16:01
     */
    private static void handleBillAutoMrtlByCfgHead(@NotNull BillAutoMrtlDto autoMrtlDto
            , @NotNull CfgBillDiscountMrtlShareHead shareHead) {
        // 收退货物料金额=折后含税金额
        BigDecimal origUsableAmt = autoMrtlDto.getPriceAftDisc();
        /*
         * 根据票折费用分摊要求配置ID查询：配置表头数据，做为处理的基本要求要求：
         * limit_type-分摊限制类型：lower_limit-预留下限
         * limit_value_type-分摊限制值类型：scale-占比；gross_profit-金额（按毛利）
         * limit_value-分摊限制值
         */
        String limitValueType = shareHead.getLimitValueType();
        BigDecimal limitValue = shareHead.getLimitValue();
        BigDecimal tempCalculateAmt = BigDecimal.ZERO;
        switch (limitValueType) {
            case DiscountConstant.LIMIT_VALUE_TYPE_PERCENTAGE:
                // 分摊限制值类型-占比
                tempCalculateAmt = origUsableAmt.multiply(limitValue).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                break;
            case DiscountConstant.LIMIT_VALUE_TYPE_GROSS_NUMERIC:
                // 分摊限制值类型-金额（按毛利）
                tempCalculateAmt = limitValue;
                break;
            default:
                // 默认不处理
                break;
        }

        //根据分摊限制类型，计算待分摊金额和毛利待分摊金额
        // 赋值预留下限金额
        autoMrtlDto.setLowerLimitAmount(tempCalculateAmt);
        // 计算对账批次的待分摊金额，根据分摊配置计算逻辑 = 收退货物料金额 - 下限金额
        autoMrtlDto.setBatchHandleAmount(origUsableAmt.subtract(tempCalculateAmt));
    }

    @Override
    public TableDataInfo<BillAutoMrtlDto> convertMrtlAllocBatchInside(String businessId,
                                                                      List<BillAutoMrtlDto> handleAutoMrtlData,
                                                                      MrtlAllocFilterVo filter,
                                                                      PageDomain pageDomain) {
        TableDataInfo<BillAutoMrtlDto> output = new TableDataInfo<>();
        output.setTotal(0);
        output.setCode(Constants.SUCCESS);
        if (CollUtil.isEmpty(handleAutoMrtlData)) {
            output.setRows(new ArrayList<>());
            output.setMsg("无物料分摊数据");
            return output;
        }
        handleMrtlAllocBatchInsideFilterAndSort(handleAutoMrtlData, filter, output, pageDomain);
        return output;
    }

    private void handleMrtlAllocBatchInsideFilterAndSort(List<BillAutoMrtlDto> handleAutoMrtlData,
                                                         MrtlAllocFilterVo filter,
                                                         TableDataInfo<BillAutoMrtlDto> output,
                                                         PageDomain pageDomain) {
        if (CollUtil.isEmpty(handleAutoMrtlData) || filter == null) {
            return;
        }
        // 对list做过滤和排序
        List<String> includeTaxList = new ArrayList<>();
        List<String> excludeTaxList = new ArrayList<>();
        List<String> includeMrtlList = new ArrayList<>();
        List<String> excludeMrtlList = new ArrayList<>();
        MultiVauleFilterVo mrtl = filter.getMrtl();
        MultiVauleFilterVo tax = filter.getTax();
        handleFilterData(mrtl, excludeMrtlList, includeMrtlList, tax, excludeTaxList, includeTaxList);
        // 定义过滤规则
        Predicate<BillAutoMrtlDto> condition = item ->
                ((CollUtil.isEmpty(includeMrtlList) || includeMrtlList.contains(item.getMrtl()))
                        && (CollUtil.isEmpty(excludeMrtlList) || !excludeMrtlList.contains(item.getMrtl()))
                        && (CollUtil.isEmpty(includeTaxList) || includeTaxList.contains(item.getTax().stripTrailingZeros().toPlainString()))
                        && (CollUtil.isEmpty(excludeTaxList) || !excludeTaxList.contains(item.getTax().stripTrailingZeros().toPlainString()))
                );
        List<BillAutoMrtlDto> rows = new ArrayList<>(handleAutoMrtlData.stream().filter(condition).toList());
        if (CollUtil.isEmpty(rows)) {
            output.setRows(new ArrayList<>());
            output.setMsg("未找到符合要求的数据");
            return;
        }
        /*
        排序逻辑
        （1）先展示与此拆分行对应的费用明细行税率一致的数据（若费用明细行无税率，则按9%、13%、其他）
        （2）同税率内部排序逻辑为：按照剩余可分摊金额从大到小排序
         */
        rows.sort(Comparator.comparing(BillAutoMrtlDto::getTaxSortNum, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(BillAutoMrtlDto::getHandleAmount, Comparator.nullsLast(Comparator.reverseOrder())));

        // 分页
        handleMrtlInsidePage(filter, output, pageDomain, rows);
    }

    private static void handleMrtlInsidePage(MrtlAllocFilterVo filter,
                                             TableDataInfo<BillAutoMrtlDto> output,
                                             PageDomain pageDomain,
                                             List<BillAutoMrtlDto> rows) {
        // 页码从0开始
        int pageNumber = pageDomain.getPageNum() < 1 ? 0 : pageDomain.getPageNum() - 1;
        int pageSize = pageDomain.getPageSize();
        // 计算起始索引（对于第二页应该是10）
        int startIndex = pageNumber * pageSize;
        // 跳过前面的元素直到起始索引位置（对于第二页应该是跳过前10个元素）
        // 限制输出的元素数量为pageSize（对于第二页应该是10个元素）
        List<BillAutoMrtlDto> handleAutoData = rows.stream()
                .skip(startIndex)
                .limit(pageSize)
                .toList();
        // 转换数据
        String batchNo = filter.getBatchNo();
        if (CollUtil.isNotEmpty(handleAutoData)) {
            // 处理前端用到的相关字段
            handleAutoData.forEach(item -> {
                // 对账批次号
                item.setBatchNo(batchNo);
                // 税率
                item.setTax(item.getTax() != null ? item.getTax().stripTrailingZeros() : null);
                // 对账批次可分摊总额 = 折后含税金额
                item.setOrigUsableAmt(item.getPriceAftDisc());
                // 价格组
                item.setPriceGrp(item.getPriceGrp());
                // 行项目编码-批次号&物料编码
                item.setItemId(String.join(AcrcConstant.STR_CONNECTOR, item.getBatchNo(), item.getMrtl()));
            });

            output.setRows(handleAutoData);
            output.setTotal(rows.size());
        } else {
            output.setRows(new ArrayList<>());
        }
    }

    private static void handleFilterData(MultiVauleFilterVo mrtl,
                                         List<String> excludeMrtlList,
                                         List<String> includeMrtlList,
                                         MultiVauleFilterVo tax,
                                         List<String> excludeTaxList,
                                         List<String> includeTaxList) {
        if (ObjectUtil.isNotNull(mrtl)) {
            List<Object> filterValues = mrtl.getFilterValues();
            // 检查 filterValues 不为 null 且不为空
            if (CollUtil.isNotEmpty(filterValues)) {
                if (MultiVauleFilterConstant.FILTER_TYPE_EXCLUDE.equals(mrtl.getFilterType())) {
                    filterValues.stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludeMrtlList.add(item.toString()));
                } else {
                    filterValues.stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includeMrtlList.add(item.toString()));
                }
            }
        }

        if (ObjectUtil.isNotNull(tax)) {
            List<Object> filterValues = tax.getFilterValues();
            // 检查 filterValues 不为 null 且不为空
            if (CollUtil.isNotEmpty(filterValues)) {
                if (MultiVauleFilterConstant.FILTER_TYPE_EXCLUDE.equals(tax.getFilterType())) {
                    filterValues.stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludeTaxList.add(item.toString()));
                } else {
                    filterValues.stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includeTaxList.add(item.toString()));
                }
            }
        }
    }

    private static void handleFilterDataOutSide(MultiVauleFilterVo mrtl,
                                                List<String> excludeMrtlList,
                                                List<String> includeMrtlList,
                                                MultiVauleFilterVo invoice,
                                                List<String> excludeInvoiceList,
                                                List<String> includeInvoiceList) {
        if (ObjectUtil.isNotNull(mrtl)) {
            List<Object> filterValues = mrtl.getFilterValues();
            if (CollUtil.isNotEmpty(filterValues)) {
                if (MultiVauleFilterConstant.FILTER_TYPE_EXCLUDE.equals(mrtl.getFilterType())) {
                    filterValues.stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludeMrtlList.add(item.toString()));
                } else {
                    filterValues.stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includeMrtlList.add(item.toString()));
                }
            }
        }

        if (ObjectUtil.isNotNull(invoice)) {
            List<Object> filterValues = invoice.getFilterValues();
            if (CollUtil.isNotEmpty(filterValues)) {
                if (MultiVauleFilterConstant.FILTER_TYPE_EXCLUDE.equals(invoice.getFilterType())) {
                    filterValues.stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludeInvoiceList.add(item.toString()));
                } else {
                    filterValues.stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includeInvoiceList.add(item.toString()));
                }
            }
        }
    }

    @Override
    public CfgBillDiscountMrtlShareHead getBillDiscountMrtlShare(String businessId) {
        // 根据配置ID查询配置表头
        DiffFormBatchHead diffFormBatchHead = businessHeadService.searchBatchHead(businessId);
        if (ObjectUtil.isNull(diffFormBatchHead)) {
            throw new ServiceException(MessageFormat.format("未找到单据{0}的业务表头数据", businessId));
        }
        CfgBillDiscountMrtlShareHead cfgAllocHead = cfgMrtlShareHeadService.getById(diffFormBatchHead.getBillDiscountShare());
        if (ObjectUtil.isNull(cfgAllocHead)) {
            throw new ServiceException(MessageFormat.format("单据{0}配置的：票折费用分摊要求配置ID：{1}不存在，不能处理：票折分摊物料", businessId, diffFormBatchHead.getBillDiscountShare()));
        }
        return cfgAllocHead;
    }

    private Map<String, BigDecimal> queryGrossProfitData(String bukrs, List<String> matnrList) {
        //剩余可用毛利：取毛利表中剩余可用毛利；查询毛利表数据
        MaterialGrossProfitFilterVO filter = new MaterialGrossProfitFilterVO();
        filter.setBukrs(bukrs);
        // 物料清单
        filter.setWlList(matnrList);
        List<MaterialGrossProfitDTO> grossProfitData = acrcMarketGrossProfitService.queryMaterialGrossProfit(filter);
        if (CollUtil.isEmpty(grossProfitData)) {
            return new HashMap<>();
        }
        // 按物料编码分组
        return grossProfitData.stream()
                .collect(Collectors.toMap(MaterialGrossProfitDTO::getMatnr, MaterialGrossProfitDTO::getRestAmount, BigDecimal::add));
    }

    /**
     * 剩余可分摊金额, 取计算结果中的最小值
     * min（②对账批次原始可用金额，③占用上限金额）-⑤（注：可能只维护下限未维护上限，则没有③）
     * min（②对账批次原始可用金额-⑤对账批次已占用金额，④预留下限金额）-④预留下限金额
     * @return 剩余可分摊金额
     */
    private BigDecimal calcRemainAllocAmt(MrtlAllocDTO mrtlAlloc) {
        //可用毛利
        BigDecimal grossHandleAmt = NumberUtil.nullToZero(mrtlAlloc.getGrossHandleAmount());
        //对账批次原始可用金额
        BigDecimal origUsableAmt = NumberUtil.nullToZero(mrtlAlloc.getOrigUsableAmt());
        //占用上限金额，若未维护则传入 null
        BigDecimal upperLimitAmount = NumberUtil.nullToZero(mrtlAlloc.getUpperLimitAmount());
        //预留下限金额，若未维护则传入 null
        BigDecimal lowerLimitAmount = NumberUtil.nullToZero(mrtlAlloc.getLowerLimitAmount());
        //对账批次已占用金额
        BigDecimal usedAmount = NumberUtil.nullToZero(mrtlAlloc.getUsedAmount());
        // 计算条件 (1)
        BigDecimal calcResult1;
        if (upperLimitAmount != null) {
            calcResult1 = origUsableAmt.min(upperLimitAmount).subtract(usedAmount);
        } else {
            calcResult1 = origUsableAmt.subtract(usedAmount);
        }

        // 计算条件 (2)
        BigDecimal calcResult2;
        if (lowerLimitAmount != null) {
            calcResult2 = origUsableAmt.subtract(usedAmount).min(lowerLimitAmount).subtract(lowerLimitAmount);
        } else {
            calcResult2 = BigDecimal.valueOf(Double.MAX_VALUE);
        }

        // 取三个条件中的最小值
        return grossHandleAmt.min(calcResult1).min(calcResult2);
    }

    private static void handleManualMrtlTaxSort(MrtlAllocDTO item, BigDecimal feeTax, BigDecimal tax9, BigDecimal tax13) {
        BigDecimal tax = NumberUtil.nullToZero(item.getTax());

        if (feeTax != null && tax.compareTo(feeTax) == 0) {
            item.setTaxSortNum(0);
        } else if (tax.compareTo(tax9) == 0) {
            item.setTaxSortNum(1);
        } else if (tax.compareTo(tax13) == 0) {
            item.setTaxSortNum(2);
        } else {
            item.setTaxSortNum(3);
        }
    }

}

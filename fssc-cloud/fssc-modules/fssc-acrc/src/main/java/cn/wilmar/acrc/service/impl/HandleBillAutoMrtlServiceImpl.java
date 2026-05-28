package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.BillAutoMrtlDto;
import cn.wilmar.acrc.domain.dto.DiffFormBillMrtlExportDto;
import cn.wilmar.acrc.domain.vo.MrtlAllocFilterVo;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.SpreadUtil;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import cn.wilmar.acrc.util.YhsoUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description: 票折自动分摊物料实现类
 * @Author: xinpu
 * @Date: 2025-01-06 18:58
 * @Version: v1.0
 **/
@Service
@Slf4j
public class HandleBillAutoMrtlServiceImpl implements IHandleBillAutoMrtlService {
    private final ICommCcpHeadService headService;
    private final IDiffFormBatchHeadService businessHeadService;
    private final IProcessService processService;
    private final IDiffFormBillMrtlService billMrtlService;
    private final IAcrcFormSapDataService acrcFormSapDataService;
    private final ICfgBillDiscountMrtlShareHeadService cfgMrtlShareHeadService;
    private final ICfgBillDiscountMrtlShareItemService cfgMrtlShareItemService;
    private final IAcrcMdmService mdmService;
    private final IDiffFormLoanService loanService;
    private final IDiffFormBillItemService diffFormBillItemService;
    private final IHandleBillManualMrtlService handleBillManualMrtlService;
    private final IAcrcFormMarketDataService marketDataService;
    private final IAcrcFormMarketDataDeleService marketDataDeleService;

    @Autowired
    public HandleBillAutoMrtlServiceImpl(ICommCcpHeadService headService,
                                         IDiffFormBatchHeadService businessHeadService,
                                         IProcessService processService,
                                         IDiffFormBillMrtlService billMrtlService,
                                         IAcrcFormSapDataService acrcFormSapDataService,
                                         ICfgBillDiscountMrtlShareHeadService cfgMrtlShareHeadService,
                                         ICfgBillDiscountMrtlShareItemService cfgMrtlShareItemService,
                                         IAcrcMdmService mdmService,
                                         IDiffFormLoanService loanService,
                                         IDiffFormBillItemService diffFormBillItemService,
                                         IHandleBillManualMrtlService handleBillManualMrtlService,
                                         IAcrcFormMarketDataService marketDataService,
                                         IAcrcFormMarketDataDeleService marketDataDeleService) {
        this.headService = headService;
        this.businessHeadService = businessHeadService;
        this.processService = processService;
        this.billMrtlService = billMrtlService;
        this.acrcFormSapDataService = acrcFormSapDataService;
        this.cfgMrtlShareHeadService = cfgMrtlShareHeadService;
        this.cfgMrtlShareItemService = cfgMrtlShareItemService;
        this.mdmService = mdmService;
        this.loanService = loanService;
        this.diffFormBillItemService = diffFormBillItemService;
        this.handleBillManualMrtlService = handleBillManualMrtlService;
        this.marketDataService = marketDataService;
        this.marketDataDeleService = marketDataDeleService;
    }

    @Override
    public boolean handleAutoMrtl(String businessId) {
        if (ObjectUtil.isNull(businessId)) {
            throw new ServiceException("业务ID不能为空");
        }

        // 根据业务单号，查询票折费用数据，数据处理类型;1-待确认和0-已取消
        List<DiffFormBillItem> billItemList = diffFormBillItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBusinessId, businessId)
                .eq(DiffFormBillItem::getDataHandleType, DiscountConstant.BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM)
                .orderByAsc(DiffFormBillItem::getItemIndex));
        if (CollUtil.isEmpty(billItemList) || billItemList.stream().noneMatch(item -> DiscountConstant.AR05_DIFF_BEARER_OUR.equals(item.getBear()))) {
            // 没有待确认数据或没有我司承担的票折费用数据时，不需要转换借贷项数据
            log.info("物料毛利自动分摊逻辑- 转换借贷项数据，单据号：{}没有我司承担的待确认票折费用数据，不需要转换借贷项数据", businessId);
            throw new ServiceException(MessageFormat.format("单据：{0}没有我司承担的待确认票折费用数据，不需要转换借贷项数据", businessId));
        }

        // 执行物料分摊
        executeAutoShareMrtl(businessId, billItemList);
        return true;
    }

    /**
     * @Description 执行物料分摊
     * @param businessId 业务单号
     * @param billItemList 我司承担的票折数据
     * @Author xinpu
     * @Date 2025-01-08 10:31
     */
    public void executeAutoShareMrtl(String businessId, List<DiffFormBillItem> billItemList) {
        log.info("物料毛利自动分摊逻辑- 开始执行executeAutoShareMrtl方法，单据号：{}", businessId);
        // 票折行项目数据转换票折物料分摊数据
        List<DiffFormBillMrtl> billMrtlList = new ArrayList<>();
        // 先转换我司承担数据
        handleItemToMrtlData(billItemList, billMrtlList);
        log.info("物料毛利自动分摊逻辑- 换我司承担数据为待分摊数据，单据号：{}，转换结果list是否为空{}", businessId, CollUtil.isEmpty(billMrtlList));
        if (CollUtil.isEmpty(billMrtlList)) {
            return;
        }
        // 获取业务表头数据
        DiffFormBatchHead businessHead = businessHeadService.searchBatchHeadFromMaster(businessId);
        if (ObjectUtil.isNull(businessHead)) {
            log.info("业务单号：{}表头数据不存在，不能处理：票折自动分摊物料", businessId);
            throw new ServiceException(MessageFormat.format("业务单号：{0}表头数据不存在，不能处理：票折自动分摊物料", businessId));
        }
        String batchNo = businessHead.getBatchNo();
        if (StringUtils.isNull(batchNo)) {
            log.info("业务单号：{}表头数据的对账批次号不存在，不能处理：票折自动分摊物料", businessId);
            throw new ServiceException(MessageFormat.format("业务单号：{0}表头数据的对账批次号不存在，不能处理：票折自动分摊物料", businessId));
        }

        //对账批次收退货对账完成：每一行的收退货都是已匹配状态，且不含已取消待更新数据 2025-7-16 21:08:30-ymr
        List<AcrcFormMarketData> mktDataList = marketDataService.queryFormMarketData(batchNo, null);
        List<AcrcFormMarketDataDele> mktDeleDataList = marketDataDeleService.queryData(batchNo, null);
        if ((CollUtil.isNotEmpty(mktDataList) && (mktDataList.stream().anyMatch(item ->
                AcrcConstant.ACCT_DATA_SOURCE_UNMATCH.equals(item.getSourceType())
                        && AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(item.getSlDataType()))
                || mktDataList.stream().anyMatch(item ->
                AcrcConstant.ACCT_DATA_SOURCE_CANCEL.equals(item.getSourceType())))) || (
                CollUtil.isNotEmpty(mktDeleDataList) && mktDeleDataList.stream().anyMatch(item ->
                        AcrcConstant.ACCT_DATA_SOURCE_CANCEL.equals(item.getSourceType())))) {
            log.info("业务单号：{}对账批次收退货对账未完成或存在已取消待更新数据，不能处理：票折自动分摊物料", businessId);
            throw new ServiceException(MessageFormat.format(
                    "业务单号{0}对账批次收退货对账未完成或存在已取消待更新数据，不能处理：票折自动分摊物料", businessId));
        }

        // 根据配置ID查询配置表头
        // 票折费用分摊要求配置ID改为从业务表头获取
        Long billDiscountShare = businessHead.getBillDiscountShare();
        if (ObjectUtil.isNull(billDiscountShare)) {
            log.info("未找到单据{}的票折费用分摊要求配置，不能处理：票折自动分摊物料", businessId);
            throw new ServiceException(MessageFormat.format("未找到单据{0}的票折费用分摊要求配置，不能处理：票折自动分摊物料", businessId));
        }
        //根据id查询物料毛利分摊方案
        CfgBillDiscountMrtlShareHead cfgHead = cfgMrtlShareHeadService.getById(billDiscountShare);
        if (ObjectUtil.isNull(cfgHead)) {
            log.info("对账批次{}配置的：票折费用分摊要求配置ID：{}不存在，不能处理：票折自动分摊物料", batchNo, billDiscountShare);
            throw new ServiceException(MessageFormat.format("对账批次{0}配置的：票折费用分摊要求配置ID：{1}不存在，不能处理：票折自动分摊物料", batchNo, billDiscountShare));
        }
        // 查询配置表项目，按：逻辑序号>id排序
        List<CfgBillDiscountMrtlShareItem> shareItemList = cfgMrtlShareItemService.list(new LambdaQueryWrapper<CfgBillDiscountMrtlShareItem>()
                .eq(CfgBillDiscountMrtlShareItem::getHeadId, cfgHead.getId())
                .orderByAsc(CfgBillDiscountMrtlShareItem::getCfgLogic)
                .orderByAsc(CfgBillDiscountMrtlShareItem::getId));
        if (CollUtil.isEmpty(shareItemList)) {
            log.info("对账批次{}配置的：票折费用分摊要求配置ID：{}没有配置分摊规则，不能处理：票折自动分摊物料", batchNo, billDiscountShare);
            throw new ServiceException(MessageFormat.format("对账批次{0}配置的：票折费用分摊要求配置ID：{1}没有配置分摊规则，不能处理：票折自动分摊物料", batchNo, billDiscountShare));
        }
        // 根据对账批次号，查询物料清单
        MrtlAllocFilterVo filter = new MrtlAllocFilterVo();
        filter.setBatchNo(batchNo);
        filter.setSalesOrg(businessHead.getSalesOrg());
        filter.setBu(businessHead.getBu());
        filter.setCust(businessHead.getCust());
        //对账批次内的物料清单
        List<BillAutoMrtlDto> handleMrtlList = handleBillManualMrtlService.getMrtlAllocBatchInsideByFilter(businessId, filter);
        // 根据配置表头处理物料清单
        handleMrtlListByCfgHead(handleMrtlList, cfgHead);
        if (CollUtil.isNotEmpty(handleMrtlList)) {
            // 取对账批次我司对账数据的首行的分销渠道，分销渠道名称
            AcrcFormSapData sapOneData = acrcFormSapDataService.getOne(new LambdaQueryWrapper<AcrcFormSapData>()
                    .select(AcrcFormSapData::getSaleChannel, AcrcFormSapData::getSaleChannelTxt)
                    .eq(AcrcFormSapData::getBatchNo, batchNo)
                    .orderByAsc(AcrcFormSapData::getId)
                    .last("limit 1"));
            if (sapOneData == null || StringUtils.isEmpty(sapOneData.getSaleChannel())) {
                throw new ServiceException(MessageFormat.format("对账批次号：{0}无数据或分销渠道为空，不能转换借贷项数据！", batchNo));
            }
            // 根据对账批次查询：物料编码，信贷控制范围，信贷控制范围名称，生产线，生产线名称，币种，厂编编码，厂编描述，送达方
            Map<String, AcrcFormSapData> sapLoanDataMap = acrcFormSapDataService.list(new QueryWrapper<AcrcFormSapData>()
                            .select("distinct mrtl, credit_area, credit_area_txt, prod_line, prod_line_txt, crcy, cscode, cstext, send_to")
                            .lambda()
                            .eq(AcrcFormSapData::getBatchNo, batchNo))
                    .stream()
                    .collect(Collectors.toMap(AcrcFormSapData::getMrtl, Function.identity(), (key1, key2) -> key1));
            // 拆分的票折物料数据清单
            List<DiffFormBillMrtl> splitBillMrtlList = new ArrayList<>();
            // 从物料主数据查询待分摊物料和票折物料：项目组和产线
            // 归属项目组：mdm_sap_material_head -zgsx；产线:mdm_sap_material_head- matkl
            Set<String> allMrtlList = new HashSet<>();
            for (DiffFormBillItem item : billItemList) {
                allMrtlList.add(item.getMrtl());
            }
            for (BillAutoMrtlDto item : handleMrtlList) {
                allMrtlList.add(item.getMrtl());
            }
            // 查询项目组、产线数据
            List<MdmSapMaterialHead> mrtlHeadList = mdmService.getMdmSapMaterialHeadByList(new ArrayList<>(allMrtlList));
            // 物料主数据按物料编码分组
            Map<String, MdmSapMaterialHead> mrtlHeadMap = mrtlHeadList.stream()
                    .collect(Collectors.toMap(MdmSapMaterialHead::getMatnr, item -> item, (v1, v2) -> v1));
            //获取归属项目组
            Map<String, String> projectGrpMap = TicketDiscountUtils.getProjectTeamMap();
            //获取物料组产线
            Map<String, String> mtrlGrpMap = TicketDiscountUtils.getAllSapDivision();
            // 分类汇总分摊逻辑：按cfg_logic-配置逻辑分组
            LinkedHashMap<String, List<CfgBillDiscountMrtlShareItem>> cfgLogicMap = shareItemList.stream()
                    .collect(Collectors.groupingBy(CfgBillDiscountMrtlShareItem::getCfgLogic, LinkedHashMap::new, Collectors.toList()));
            // 增加固定逻辑：处理票折无税率场景
            List<CfgBillDiscountMrtlShareItem> noTaxCfgLogicList = new ArrayList<>();
            CfgBillDiscountMrtlShareItem noTaxCfgLogicItem = new CfgBillDiscountMrtlShareItem();
            // 票折无税率
            noTaxCfgLogicItem.setCfgType(DiscountConstant.SHARE_TYPE_GROSS_PROFIT);
            noTaxCfgLogicItem.setId(100L);
            noTaxCfgLogicItem.setCfgDimension(DiscountConstant.MRTL_SHARE_DIMENSION_NO_TAX);
            noTaxCfgLogicList.add(noTaxCfgLogicItem);
            // 毛利大于0
            noTaxCfgLogicItem = new CfgBillDiscountMrtlShareItem();
            noTaxCfgLogicItem.setCfgType(DiscountConstant.SHARE_TYPE_GROSS_PROFIT);
            noTaxCfgLogicItem.setId(100L);
            noTaxCfgLogicItem.setCfgDimension(DiscountConstant.MRTL_SHARE_DIMENSION_GROSS_PROFIT_GT_ZERO);
            noTaxCfgLogicList.add(noTaxCfgLogicItem);
            cfgLogicMap.put("1000000", noTaxCfgLogicList);
            // 订单类型：60开票类型：差异金额负数，贷项；61开票类型：差异金额正数，借项
            // 先处理借项数据，即：金额大于0的票折数据
            cfgLogicMap.forEach((cfgLogic, cfgList) -> autoShareMrtlByCfgLogic61(cfgList, mrtlHeadMap, projectGrpMap, mtrlGrpMap, handleMrtlList, billMrtlList));
            // 再按逻辑分摊贷项数据，即：金额小于0的票折数据
            cfgLogicMap.forEach((cfgLogic, cfgList) -> autoShareMrtlByCfgLogic60(cfgList, mrtlHeadMap, projectGrpMap, mtrlGrpMap, handleMrtlList, billMrtlList, splitBillMrtlList));

            // 处理未分摊完的费用数据单独拆分一行
            handleSplitNoMrtlData(billMrtlList, splitBillMrtlList);
            // 合并票折分摊数据，并处理序号
            mergeSplitBillMrtlData(splitBillMrtlList, billMrtlList);
            // 赋值借贷项相关数据：分销渠道，分销渠道名称，信贷控制范围，信贷控制范围名称，生产线，生产线名称，币种，厂编编码，厂编描述，折前含税金额，折后含税金额
            assignmentLoanData(sapOneData, sapLoanDataMap, billMrtlList);
        }
        // 保存票折分摊数据
        billMrtlService.saveBatch(billMrtlList);
        log.info("物料毛利自动分摊逻辑结束，单据号：{}", businessId);
    }

    private static void assignmentLoanData(AcrcFormSapData sapOneData, Map<String, AcrcFormSapData> sapLoanDataMap, List<DiffFormBillMrtl> billMrtlList) {
        if (CollUtil.isNotEmpty(billMrtlList) && ObjectUtil.isNotNull(sapOneData)) {
            String saleChannel = sapOneData.getSaleChannel();
            String saleChannelTxt = sapOneData.getSaleChannelTxt();
            billMrtlList.forEach(item -> {
                if (StringUtils.isNotEmpty(item.getMrtl())) {
                    // 赋值分销渠道，分销渠道名称，信贷控制范围，信贷控制范围名称，生产线，生产线名称，币种，厂编编码，厂编描述
                    // sale_channel-分销渠道
                    item.setVtweg(saleChannel);
                    // sale_channel_txt-分销渠道名称
                    item.setVtwegTxt(saleChannelTxt);
                    AcrcFormSapData tempSapData = sapLoanDataMap.get(item.getMrtl());
                    // 折后含税金额
                    if (item.isShowSplit()) {
                        // 拆分原始行，取实扣金额
                        item.setPriceAftDisc(item.getBuckleAmount());
                    } else {
                        // 拆分行，取拆分金额
                        item.setPriceAftDisc(item.getSplitAmount());
                    }
                    // 折前含税金额 = 折后含税金额，由于票折无折扣
                    // item.setPriceBefDisc(item.getPriceAftDisc());
                    // #8567 增加折扣率 折前含税=折后含税金额÷（1-折扣率）
                    BigDecimal deductPoint = SpreadUtil.convertTaxAndDiscount(NumberUtil.nullToZero(item.getDeductPoint()));
                    item.setPriceBefDisc(item.getPriceAftDisc().divide(BigDecimal.ONE.subtract(deductPoint), 2, RoundingMode.HALF_UP));
                    if (tempSapData != null) {
                        // 信贷控制范围-事业部（产线）
                        item.setKkber(tempSapData.getCreditArea());
                        // 信贷控制范围名称
                        item.setKkberTxt(tempSapData.getCreditAreaTxt());
                        // 生产线-产品组
                        item.setProdLine(tempSapData.getProdLine());
                        // 生产线名称
                        item.setProdLineTxt(tempSapData.getProdLineTxt());
                        // 币种
                        item.setCurrency(tempSapData.getCrcy());
                        // 厂编编码
                        item.setCsCode(tempSapData.getCscode());
                        // 厂编描述
                        item.setCsText(tempSapData.getCstext());
                        // 送达方
                        item.setSendTo(tempSapData.getSendTo());
                    }
                }
            });
        }
    }

    /**
     * @Description 处理差异数据未分摊完的数据
     * @param billMrtlList 差异数转的基础物料数据
     * @param splitBillMrtlList 票折物料拆分数据清单
     * @Author xinpu
     * @Date 2025-02-26 4:08
     */
    private static void handleSplitNoMrtlData(List<DiffFormBillMrtl> billMrtlList, List<DiffFormBillMrtl> splitBillMrtlList) {
        for (DiffFormBillMrtl diffFormBillMrtl : billMrtlList) {
            // 待处理费用金额
            BigDecimal amountForAutoShare = NumberUtil.nullToZero(diffFormBillMrtl.getAmountForAutoShare());
            if (amountForAutoShare.signum() == 0) {
                // 数据处理类型：0待分摊；1已分摊
                diffFormBillMrtl.setDataHandleType(DiscountConstant.DATA_HANDLE_TYPE_SHARED);
            }
            // 有拆分行的，且待处理金额为0的
            // 是否显示拆分按钮-拆分原始行才显示，且有拆分行的
            if (diffFormBillMrtl.isShowSplit() && diffFormBillMrtl.isHasSplit()) {
                // 只要有拆分行，就赋值拆分原始行的拆分金额 = 实扣金额，
                diffFormBillMrtl.setSplitAmount(diffFormBillMrtl.getBuckleAmount());
                // 未分摊完毕的，新增一个拆分行
                if (amountForAutoShare.signum() < 0) {
                    // 拆分一行无物料的数据
                    DiffFormBillMrtl tempEntry = getBillMrtlSplitEntry(diffFormBillMrtl);
                    // 拆分金额 = 待分摊金额
                    tempEntry.setSplitAmount(amountForAutoShare);
                    // 加入待处理物料数据
                    splitBillMrtlList.add(tempEntry);
                    // 注意：待分摊金额不能归零，因为mergeSplitBillMrtlData方法处理拆分数据时会用到
                }
            }
        }
    }

    /**
     * @Description 合并票折分摊数据，并处理序号
     * @param splitBillMrtlList 分摊数据
     * @Author xinpu
     * @Date 2025-01-22 13:43
     */
    private static void mergeSplitBillMrtlData(List<DiffFormBillMrtl> splitBillMrtlList, List<DiffFormBillMrtl> billMrtlList) {
        // 拆分原始行已经分配物料完毕的行项目序号清单
        List<BigDecimal> finishedItemIndexlist = billMrtlList.stream()
                .filter(item -> NumberUtil.nullToZero(item.getAmountForAutoShare()).signum() == 0)
                .map(DiffFormBillMrtl::getItemIndex).toList();
        // 拆分时序号累加值：0.0000001
        BigDecimal splitIndexAdd = new BigDecimal("0.000001");
        if (CollUtil.isNotEmpty(splitBillMrtlList)) {
            // 按拆分原始行分组
            splitBillMrtlList.stream()
                    .collect(Collectors.groupingBy(DiffFormBillMrtl::getSplitOriginalIndex))
                    .forEach((originalIndex, splitList) -> {
                        for (int i = 0; i < splitList.size(); i++) {
                            DiffFormBillMrtl item = splitList.get(i);
                            // 赋值行项目数据
                            item.setItemIndex(originalIndex.add(splitIndexAdd.multiply(new BigDecimal(i + 1))));
                            // 拆分原始行是否分配物料完毕，赋值：数据处理类型：0待分摊；1已分摊
                            item.setDataHandleType(finishedItemIndexlist.contains(item.getSplitOriginalIndex()) ? DiscountConstant.DATA_HANDLE_TYPE_SHARED : DiscountConstant.DATA_HANDLE_TYPE_WAIT_SHARE);
                            // 加入数据
                            billMrtlList.add(item);
                        }
                    });
        }
    }

    /**
     * @Description 处理票折行项目数据转换票折物料分摊数据
     * @param billItemList 票折行项目数据
     * @param billMrtlList 票折物料分摊数据
     * @Author xinpu
     * @Date 2025-01-22 10:56
     */
    private static void handleItemToMrtlData(List<DiffFormBillItem> billItemList, List<DiffFormBillMrtl> billMrtlList) {
        // 只转换差异承担方为：我司承担的差异数据
        for (DiffFormBillItem item : billItemList) {
            if (DiscountConstant.AR05_DIFF_BEARER_OUR.equals(item.getBear())) {
                billMrtlList.add(convertBillMrtlData(item));
            }
        }
    }

    @Override
    public boolean resetMrtlShareData(String businessId) {
        log.info("物料毛利自动分摊逻辑- 开始，单据号：{}", businessId);
        // 先删除分摊数据
        billMrtlService.remove(new LambdaQueryWrapper<DiffFormBillMrtl>()
                .eq(DiffFormBillMrtl::getBusinessId, businessId));
        log.info("物料毛利自动分摊逻辑- 删除分摊数据(重置)，单据号：{}", businessId);
        // 执行物料分摊
        return handleAutoMrtl(businessId);
    }

    @Override
    public boolean resetMrtlShareItemData(String businessId, ValidateList<DiffFormBillMrtl> data) {
        // 仅把已分摊数据移动到待分摊标签页中
        // 过滤所有待处理数据的序号（拆分行取拆分原始行序号）
        List<BigDecimal> handleIndexList = data.stream()
                .map(HandleBillAutoMrtlServiceImpl::getSplitOriginalIndex).distinct().toList();
        // 前端入参的序号清单不会超过1000个
        return billMrtlService.update(new LambdaUpdateWrapper<DiffFormBillMrtl>()
                .eq(DiffFormBillMrtl::getBusinessId, businessId)
                .and(wrapper -> wrapper.in(DiffFormBillMrtl::getItemIndex, handleIndexList)
                        .or().in(DiffFormBillMrtl::getSplitOriginalIndex, handleIndexList))
                .set(DiffFormBillMrtl::getDataHandleType, DiscountConstant.DATA_HANDLE_TYPE_WAIT_SHARE));
    }

    @Override
    public boolean deleteMrtlSplitDataByIds(Long[] ids) {
        if (ObjectUtil.isNull(ids) || ids.length == 0) {
            return false;
        }
        List<Long> idList = Arrays.stream(ids).toList();
        return billMrtlService.removeByIds(idList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateMrtlShareData(String businessId, List<DiffFormBillMrtl> items) {
        // 如果有手工选择物料信息，则更新借贷项相关字段：分销渠道，信贷控制范围，生产线-产品组，币种，厂编
        if (CollUtil.isNotEmpty(items)) {
            items.forEach(item -> {
                item.setBusinessId(businessId);
                BillAutoMrtlDto handleMrtlData = item.getHandleMrtlData();
                if (ObjectUtil.isNotNull(handleMrtlData)) {
                    setBillMrtlItemLoandDataByMrtlData(item, handleMrtlData);
                    // 计算借贷项相关金额
                    // 折后含税金额
                    if (item.isShowSplit()) {
                        // 拆分原始行，取实扣金额
                        item.setPriceAftDisc(item.getBuckleAmount());
                    } else {
                        // 拆分行，取拆分金额
                        item.setPriceAftDisc(item.getSplitAmount());
                    }
                    // 折前含税金额 = 折后含税金额，由于票折无折扣
                    // item.setPriceBefDisc(item.getPriceAftDisc());
                    // #8567 增加折扣率 折前含税=折后含税金额÷（1-折扣率）
                    BigDecimal deductPoint = SpreadUtil.convertTaxAndDiscount(NumberUtil.nullToZero(item.getDeductPoint()));
                    item.setPriceBefDisc(item.getPriceAftDisc().divide(BigDecimal.ONE.subtract(deductPoint), 2, RoundingMode.HALF_UP));
                }
            });
            // 更新数据
            billMrtlService.saveOrUpdateBatch(items);
        }

        // 处理整单待分摊数据中已分摊完毕的数据，含（已分摊标签页中：取消分摊的数据，因为可能不更改）
        checkAndHnaldeWaitShareMrtlData(businessId);
        return true;
    }

    /**
     * @Description 处理整单待分摊数据中已分摊完毕的数据
     * @param businessId 业务ID
     * @Author xinpu
     * @Date 2025-02-17 9:52
     */
    private void checkAndHnaldeWaitShareMrtlData(String businessId) {
        List<DiffFormBillMrtl> checkData = billMrtlService.list(new LambdaQueryWrapper<DiffFormBillMrtl>()
                .eq(DiffFormBillMrtl::getBusinessId, businessId)
                .eq(DiffFormBillMrtl::getDataHandleType, DiscountConstant.DATA_HANDLE_TYPE_WAIT_SHARE));
        // 按序号（拆分行按拆分原始行序号）分组
        if (CollUtil.isNotEmpty(checkData)) {
            List<BigDecimal> handleItemIndexList = getToSharedData(checkData);
            if (CollUtil.isNotEmpty(handleItemIndexList)) {
                List<List<BigDecimal>> partition = ListUtil.partition(handleItemIndexList, 1000);
                billMrtlService.update(new LambdaUpdateWrapper<DiffFormBillMrtl>()
                        .eq(DiffFormBillMrtl::getBusinessId, businessId)
                        .and(wrapper -> partition.forEach(subList -> wrapper.or().in(DiffFormBillMrtl::getItemIndex, handleItemIndexList)
                                .or().in(DiffFormBillMrtl::getSplitOriginalIndex, handleItemIndexList)))
                        .set(DiffFormBillMrtl::getDataHandleType, DiscountConstant.DATA_HANDLE_TYPE_SHARED));
            }
        }
    }

    /**
     * @Description 获取需要转换已分摊的待分摊数据的拆分原始行的需要清单
     * @param checkData 待处理数据
     * @return java.util.List<java.math.BigDecimal> 需更新数据状态的拆分原始行的需要清单
     * @Author xinpu
     * @Date 2025-02-17 10:33
     */
    private static List<BigDecimal> getToSharedData(List<DiffFormBillMrtl> checkData) {
        List<BigDecimal> handleItemIndexList = new ArrayList<>();
        Map<BigDecimal, List<DiffFormBillMrtl>> groupMap = checkData.stream()
                .collect(Collectors.groupingBy(HandleBillAutoMrtlServiceImpl::getSplitOriginalIndex));
        groupMap.forEach((itemIndex, mrtlList) -> {
            if (mrtlList.size() == 1 && mrtlList.getFirst() != null && StringUtils.isNotEmpty(mrtlList.getFirst().getMrtl())) {
                // 无拆分行时，仅判断是否维护了物料编码
                handleItemIndexList.add(itemIndex);
            } else {
                // 取拆分原始行和拆分行
                BigDecimal splitOriginalRowAmount = mrtlList.stream().filter(DiffFormBillMrtl::isShowSplit)
                        .map(DiffFormBillMrtl::getBuckleAmount).findFirst().orElse(BigDecimal.ZERO);
                List<DiffFormBillMrtl> splitRows = mrtlList.stream().filter(item -> !item.isShowSplit()).toList();
                // 先判断拆分行是否都维护了物料
                if (CollUtil.isNotEmpty(splitRows) && splitRows.stream().allMatch(item -> StringUtils.isNotEmpty(item.getMrtl()))) {
                    // 合计拆分金额
                    BigDecimal splitTotalAmount = splitRows.stream().map(DiffFormBillMrtl::getSplitAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
                    if (splitTotalAmount.compareTo(NumberUtil.nullToZero(splitOriginalRowAmount)) == 0) {
                        // 拆分总金额 = 拆分原始行的实扣金额，说明已经分摊完毕
                        handleItemIndexList.add(itemIndex);
                    }
                }
            }
        });
        return handleItemIndexList;
    }

    /**
     * @Description 获取物料拆分原始行序号
     * @param item 行项目数据
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2025-02-17 10:28
     */
    private static BigDecimal getSplitOriginalIndex(DiffFormBillMrtl item) {
        if (item == null) {
            return null;
        }
        if (item.isShowSplit()) {
            return item.getItemIndex();
        }
        return item.getSplitOriginalIndex();
    }

    @Override
    public List<DiffFormBillMrtl> getMrtlShareList(String businessId, int dataType) {
        // 先按拆分原始行(split_original_index is null)分页，再补拆分行
        List<DiffFormBillMrtl> output = billMrtlService.list(new LambdaQueryWrapper<DiffFormBillMrtl>()
                .eq(DiffFormBillMrtl::getBusinessId, businessId)
                .eq(DiffFormBillMrtl::getDataHandleType, dataType)
                .isNull(DiffFormBillMrtl::getSplitOriginalIndex)
                .orderByAsc(DiffFormBillMrtl::getItemIndex));
        if (CollUtil.isNotEmpty(output)) {
            List<BigDecimal> itemIndexList = output.stream().map(DiffFormBillMrtl::getItemIndex).toList();
            // 分页查询，不会超过1000行
            output.addAll(billMrtlService.list(new LambdaQueryWrapper<DiffFormBillMrtl>()
                    .eq(DiffFormBillMrtl::getBusinessId, businessId)
                    .eq(DiffFormBillMrtl::getDataHandleType, dataType)
                    .in(DiffFormBillMrtl::getSplitOriginalIndex, itemIndexList)));

            // 按序号排序
            output.sort(Comparator.comparing(DiffFormBillMrtl::getItemIndex));

            // 处理借贷项数据
            Map<Long, DiffFormLoan> loanMap = loanService.list(new LambdaQueryWrapper<DiffFormLoan>()
                    .eq(DiffFormLoan::getBusinessId, businessId)
                    .in(DiffFormLoan::getProcId, output.stream().map(DiffFormBillMrtl::getId).toList()))
                    .stream().collect(Collectors.toMap(DiffFormLoan::getProcId, Function.identity()));
            // 补充相关字段数据
            // 虚拟序号：待分摊=行项目序号；已分摊=拆分原始行序号，数据类型，0-待分摊，1-已分摊
            // #8866 物料分摊数据增加：业务原因和订单原因描述
            Map<String, String> orderReasonMap = new HashMap<>();
            Map<String, String> bizReasonMap = new HashMap<>();
            TicketDiscountUtils.fillOrderAndBizReasonMap(orderReasonMap, bizReasonMap);
            output.forEach(item -> {
                if (dataType == 0) {
                    item.setVirtualIndex(item.getItemIndex());
                } else {
                    item.setVirtualIndex(item.getSplitOriginalIndex() == null ? item.getItemIndex() : item.getSplitOriginalIndex());
                }
                // #8866 物料分摊数据增加：业务原因和订单原因描述
                item.setOrderReasonTxt(orderReasonMap.getOrDefault(item.getOrderReason(), AcrcConstant.EMPTY_STRING));
                item.setBusiReasonTxt(bizReasonMap.getOrDefault(item.getBusiReason(), AcrcConstant.EMPTY_STRING));
                DiffFormLoan loanEntry = loanMap.get(item.getId());
                if (loanEntry != null) {
                    // 赋值借贷项数据
                    // 借贷项凭证号
                    item.setYhsoVbeln(loanEntry.getYhsoVbeln());
                    // 借贷项凭证日期
                    item.setVbelnDate(loanEntry.getVbelnDate());
                    // 开票凭证号
                    item.setVf01Invoice(loanEntry.getVf01Invoice());
                    // 开票凭证日期
                    item.setVf01InvoiceDate(loanEntry.getBudat());
                    // 借贷项凭证处理消息
                    item.setYhsoMessage(loanEntry.getYhsoMessage());
                    // 开票凭证处理消息
                    item.setVf01InvoiceMsg(loanEntry.getVf01InvoiceMsg());
                }
            });
        }
        return output;
    }

    @Override
    public void exportMrtlShareData(HttpServletResponse response, String businessId, int dataType, List<TableColumn> cols) {
        List<DiffFormBillMrtl> handleData = getMrtlShareList(businessId, dataType);
        List<DiffFormBillMrtlExportDto> exportData = new ArrayList<>();
        if (CollUtil.isNotEmpty(handleData)) {
            handleData.forEach(item -> {
                DiffFormBillMrtlExportDto exportItem = new DiffFormBillMrtlExportDto();
                BeanUtils.copyProperties(item, exportItem);
                exportData.add(exportItem);
            });
        }
        String sheetName = "票折借贷项明细数据";
        // 数据类型，0-待分摊，1-已分摊
        if (dataType == 0) {
            sheetName += "_待分摊";
        } else if (dataType == 1) {
            sheetName += "_已分摊";
        }
        EasyExcelUtil<DiffFormBillMrtlExportDto> excelUtil = new EasyExcelUtil<>(DiffFormBillMrtlExportDto.class);
        excelUtil.exportEasyExcelWithHeaders(response, exportData, cols, sheetName);
    }

    @Override
    public boolean checkMrtlDataForSubmit(String businessId) {
        if (CollUtil.isEmpty(billMrtlService.list(new LambdaQueryWrapper<DiffFormBillMrtl>()
                .eq(DiffFormBillMrtl::getBusinessId, businessId)))) {
            throw new ServiceException("没有票折物料分摊数据！");
        }
        // data_handle_type	数据处理类型0待分摊和1已分摊
        if (CollUtil.isNotEmpty(billMrtlService.list(new LambdaQueryWrapper<DiffFormBillMrtl>()
                .select(DiffFormBillMrtl::getItemIndex)
                .eq(DiffFormBillMrtl::getBusinessId, businessId)
                .eq(DiffFormBillMrtl::getDataHandleType, DiscountConstant.DATA_HANDLE_TYPE_WAIT_SHARE)))) {
            throw new ServiceException("还有待分摊数据未处理，不能提交！");
        }
        // 校验物料分摊数据,拆分行金额汇总=拆分原始行的金额
        List<String> errorList = new ArrayList<>();
        List<DiffFormBillMrtl> splitData = billMrtlService.list(new LambdaQueryWrapper<DiffFormBillMrtl>()
                .eq(DiffFormBillMrtl::getBusinessId, businessId)
                .eq(DiffFormBillMrtl::isShowSplit, false));
        if (CollUtil.isNotEmpty(splitData)) {
            // 校验物料分摊数据,拆分行金额汇总=拆分原始行的金额
            // 过滤有拆分原始行的数据，并分类汇总
            Map<BigDecimal, BigDecimal> splitAmountMap = splitData.stream()
                    .collect(Collectors.toMap(DiffFormBillMrtl::getSplitOriginalIndex,
                            item -> NumberUtil.nullToZero(item.getSplitAmount()),
                            BigDecimal::add));
            // Original 原始行的金额
            Set<BigDecimal> originalIndexSet = splitAmountMap.keySet();
            List<List<BigDecimal>> originalPartition = ListUtil.partition(new ArrayList<>(originalIndexSet), 1000);
            List<DiffFormBillMrtl> originalData = billMrtlService.list(new LambdaQueryWrapper<DiffFormBillMrtl>()
                    .eq(DiffFormBillMrtl::getBusinessId, businessId)
                    .and(wrapper -> originalPartition.forEach(subList -> wrapper.or().in(DiffFormBillMrtl::getItemIndex, subList))));
            Map<BigDecimal, BigDecimal> originalAmountMap = originalData.stream()
                    .collect(Collectors.toMap(DiffFormBillMrtl::getItemIndex, DiffFormBillMrtl::getBuckleAmount, (v1, v2) -> v1));

            splitAmountMap.forEach((itemIndex, splitAmount) -> {
                BigDecimal originalAmount = originalAmountMap.get(itemIndex);
                if (originalAmount == null || originalAmount.compareTo(splitAmount) != 0) {
                    errorList.add(MessageFormat.format("序号：{0}拆分原始行的金额：{1}，拆分总金额金额：{2}", itemIndex.toPlainString(), originalAmount, splitAmount));
                }
            });
        }

        if (CollUtil.isNotEmpty(errorList)) {
            throw new ServiceException(MessageFormat.format("票折业务单号：{0}转换借贷项数据前校验失败：{1}", businessId, CollUtil.join(errorList, AcrcRuleConstant.SEMICOLON_CN)));
        }

        // 校验无误，更新业务表头OA审批相关字段：是否物料均已分摊
        // 查询公共表头
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        // 查询对账业务表头信息
        DiffFormBatchHead formBatchHead = businessHeadService.searchBatchHead(businessId);
        formBatchHead.setCompleteMrtlFlag(true);
        businessHeadService.updateById(formBatchHead);
        // 更新流程公共表头
        head.setDiffFormBatchHead(formBatchHead);
        processService.updateDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean convertLoandData(String businessId) {
        // 查询业务表头数据
        DiffFormBatchHead formBatchHead = businessHeadService.searchBatchHeadFromMaster(businessId);
        // 检查借贷项数据是否存在，存在时不允许再次转换
        if (CollUtil.isEmpty(loanService.list(new LambdaQueryWrapper<DiffFormLoan>()
                .eq(DiffFormLoan::getBusinessId, businessId)))) {
            AtomicInteger itemNum = new AtomicInteger(1);
            // 校验借贷项数据是否都有物料数据，没有抛出异常
            checkMrtlDataForSubmit(businessId);
            // 转换借贷项数据
            List<DiffFormLoan> output = new ArrayList<>();
            // 赋值当前处理人
            String currUsername = SecurityUtils.getUsername();

            // 查询表头数据：销售组织，对账批次号
            final String batchNo = formBatchHead.getBatchNo();
            final String bu = formBatchHead.getBu();
            final String cust = formBatchHead.getCust();
            final String salesOrg = formBatchHead.getSalesOrg();
            final String subVkorg = salesOrg.substring(0, 2);
            // 60开票类型：差异金额负数，贷项
            final String loan60 = subVkorg + SpreadConstant.LOAN_60;
            // 61开票类型：差异金额正数，借项
            final String loan61 = subVkorg + SpreadConstant.LOAN_61;
            // 国际贸易条款 (部分1)
            final String inco1 = "Z01";
            // 查询票折物料分摊数据
            List<DiffFormBillMrtl> handleMrtlList = billMrtlService.list(new LambdaQueryWrapper<DiffFormBillMrtl>()
                    .eq(DiffFormBillMrtl::getBusinessId, businessId)
                    .isNotNull(DiffFormBillMrtl::getMrtl));
            if (CollUtil.isEmpty(handleMrtlList)) {
                log.error(MessageFormat.format("单据号：{0}没有可做借贷项的数据！", businessId));
                return false;
            }

            Map<String, String> mrtlSendToMap = TicketDiscountUtils.getMrtlSendToMap(batchNo);
            // 取对账批次我司数据的第一条数据做为批次外物料借贷项的参考数据。
            AcrcFormSapData sapItem = acrcFormSapDataService.getOne(new LambdaQueryWrapper<AcrcFormSapData>()
                    .eq(AcrcFormSapData::getBatchNo, batchNo)
                    .last("limit 1"));

            //9063 2026-3-17 17:01:56-ymr 批次下可能不存在我司数据，需要选择批次外物料时，赋值
//            if (sapItem == null) {
//                log.error(MessageFormat.format("对账批次：{0}无数据！", batchNo));
//                return false;
//            }
            AtomicBoolean existEmptyFields = new AtomicBoolean(false);
            // 按费用拆分数据情况推借贷项，即费用拆分行（或费用行）推一个借贷项凭证
            handleMrtlList.forEach(item -> {
                // 按行生成借贷项数据
                // 转换借贷项数据
                DiffFormLoan loanEntry = new DiffFormLoan();
                // 对账批次号
                loanEntry.setBatchNo(batchNo);
                // 销售组织
                loanEntry.setSalesOrg(salesOrg);
                // 事业部
                loanEntry.setBu(bu);
                // 客户编码
                loanEntry.setCust(cust);
                // 折前含税金额
                loanEntry.setPriceBefDisc(item.getPriceBefDisc());
                // 折后含税金额
                loanEntry.setPriceAftDisc(item.getPriceAftDisc());
                // 订单类型：60开票类型：差异金额负数，贷项；61开票类型：差异金额正数，借项
                loanEntry.setOrderType(loanEntry.getPriceBefDisc().signum() == 1 ? loan61 : loan60);
                // 业务单号
                loanEntry.setBusinessId(item.getBusinessId());
                // 差异数据行项目ID
                loanEntry.setProcId(item.getId());
                // 分组号-回写对账平台用
                loanEntry.setGroupNo(item.getGroupNo());
                // 发票金额
                loanEntry.setInvoiceAmount(BigDecimal.ZERO);
                // #8567 增加折扣率
                // SAP扣点
                loanEntry.setDeductPoint(item.getDeductPoint());
                // 折扣金额
                loanEntry.setDiscountAmount(BigDecimal.ZERO);
                // 订单原因
                loanEntry.setOrderReason(item.getOrderReason());
                // 订单原因描述
                loanEntry.setOrderReasonTxt(item.getOrderReasonTxt());
                // 对账差异金额
                loanEntry.setDiffAmount(item.getSplitAmount() != null ? item.getSplitAmount() : item.getBuckleAmount());
                // 物料
                loanEntry.setMrtl(item.getMrtl());
                // 物料描述
                loanEntry.setMrtlTxt(item.getMrtlTxt());
                // 国际贸易条款 (部分1)
                loanEntry.setIncoterms1(inco1);
                // 创建人信息
                loanEntry.setCreateBy(currUsername);
                loanEntry.setUpdateBy(currUsername);
                loanEntry.setItemNum(itemNum.getAndIncrement());
                // 销售单位-可为空

                // 分销渠道 - 取对账批次首行数据
                if (StringUtils.isEmpty(item.getVtweg())) {
                    loanEntry.setVtweg(ObjectUtil.isNotEmpty(sapItem) ? sapItem.getSaleChannel() : null);
                    loanEntry.setVtwegTxt(ObjectUtil.isNotEmpty(sapItem) ? sapItem.getSaleChannelTxt() : null);
                } else {
                    loanEntry.setVtweg(item.getVtweg());
                    loanEntry.setVtwegTxt(item.getVtwegTxt());
                }
                // 信贷控制范围-事业部（产线）
                if (StringUtils.isEmpty(item.getKkber())) {
                    loanEntry.setKkber(ObjectUtil.isNotEmpty(sapItem) ? sapItem.getCreditArea() : null);
                    loanEntry.setKkberTxt(ObjectUtil.isNotEmpty(sapItem) ? sapItem.getCreditAreaTxt() : null);
                } else {
                    loanEntry.setKkber(item.getKkber());
                    loanEntry.setKkberTxt(item.getKkberTxt());
                }
                
                // 生产线-产品组
                if (StringUtils.isEmpty(item.getProdLine())) {
                    loanEntry.setProdLine(ObjectUtil.isNotEmpty(sapItem) ? sapItem.getProdLine() : null);
                    loanEntry.setProdLineTxt(ObjectUtil.isNotEmpty(sapItem) ? sapItem.getProdLineTxt() : null);
                } else {
                    loanEntry.setProdLine(item.getProdLine());
                    loanEntry.setProdLineTxt(item.getProdLineTxt());
                }
                // 币种
                if (StringUtils.isEmpty(item.getCurrency())) {
                    loanEntry.setCurrency(ObjectUtil.isNotEmpty(sapItem) ? sapItem.getCrcy() : null);
                } else {
                    loanEntry.setCurrency(item.getCurrency());
                }
                // 送达方
                String sendTo = item.getSendTo();
                if (StringUtils.isEmpty(sendTo)) {
                    sendTo = mrtlSendToMap.get(item.getMrtl());
                    if (StringUtils.isEmpty(sendTo)) {
                        sendTo = ObjectUtil.isNotEmpty(sapItem) ? sapItem.getSendTo() : null;
                    }
                }
                loanEntry.setSendTo(sendTo);
                // 厂商编码
                if (StringUtils.isEmpty(item.getCsCode())) {
                    loanEntry.setCsCode(ObjectUtil.isNotEmpty(sapItem) ? sapItem.getCscode() : null);
                    loanEntry.setCsText(ObjectUtil.isNotEmpty(sapItem) ? sapItem.getCstext() : null);
                    // 厂编类型
                    String sapMydd = ObjectUtil.isNotEmpty(sapItem) ? sapItem.getMydd() : null;
                    if (SpreadConstant.SAP_STR_TRUE.equals(sapMydd)) {
                        loanEntry.setCsType(SpreadConstant.CS_TYPE_02);
                    } else {
                        loanEntry.setCsType(SpreadConstant.CS_TYPE_01);
                    }
                } else {
                    loanEntry.setCsCode(item.getCsCode());
                    loanEntry.setCsText(item.getCsText());
                    // 厂编类型
                    if (SpreadConstant.SAP_STR_TRUE.equals(item.getMydd())) {
                        loanEntry.setCsType(SpreadConstant.CS_TYPE_02);
                    } else {
                        loanEntry.setCsType(SpreadConstant.CS_TYPE_01);
                    }
                }
                // 价格组(客户)
                if (StringUtils.isEmpty(item.getPriceGrp())) {
                    loanEntry.setPriceGrp(ObjectUtil.isNotEmpty(sapItem) ? sapItem.getPriceGrp() : null);
                } else {
                    loanEntry.setPriceGrp(item.getPriceGrp());
                }

                if(StringUtils.isEmpty(loanEntry.getVtweg()) || StringUtils.isEmpty(loanEntry.getKkber())
                    || StringUtils.isEmpty(loanEntry.getProdLine()) || StringUtils.isEmpty(loanEntry.getCurrency())
                    || StringUtils.isEmpty(loanEntry.getSendTo()) || StringUtils.isEmpty(loanEntry.getCsCode())
                    || StringUtils.isEmpty(loanEntry.getCsType()) || StringUtils.isEmpty(loanEntry.getPriceGrp())){
                    existEmptyFields.set(true);
                }
                
                output.add(loanEntry);
            });

//            //9063 2026-3-17 17:01:56-ymr 批次下可能不存在我司数据，需要选择批次外物料时，赋值
//            if(existEmptyFields.get()){
//                log.error(MessageFormat.format("单据号：{0}的借贷项数据存在空值！", businessId));
//                return false;
//            }

            // 根据发送SAP的规则生成uuid和行项目编码
            // 对借贷项数据按：合并借贷项数据时，按维度：分组号+发票号+产品组+订单原因
            List<List<DiffFormLoan>> handleData = output.stream()
                    .collect(Collectors.groupingBy(YhsoUtil::generateBillHandleKey))
                    .values().stream().toList();
            handleLoanUuid(businessId, handleData, currUsername);
            // 保存借贷项数据
            loanService.saveBatch(output);
        }

        // 有借贷项
        formBatchHead.setLoanFlag(true);
        // 准备推送借贷项标识，0-不推送，1-准备推送
        formBatchHead.setYhsoFlag(1);
        // 保存业务表头数据
        if (businessHeadService.saveOrUpdate(formBatchHead)) {
            // 推送SAP借贷项
            loanService.sentToSap(businessId);
        }
        return true;
    }

    private static void handleLoanUuid(String businessId, List<List<DiffFormLoan>> handleData, String currUsername) {
        for (int i = 0; i < handleData.size(); i++) {
            // INTID 唯一标识，多个借贷项订单时按intid区分，规则：CCP3.0_业务单号_6位序号
            String intId = String.join("_", SapSoInvoiceConstant.INTID_SERVICE_NAME, businessId, YhsoUtil.generateSoIntId(i + 1));
            // 循环赋值行项目编码
            List<DiffFormLoan> diffFormLoans = handleData.get(i);
            int soItemNum = 1;
            for (DiffFormLoan diffFormLoan : diffFormLoans) {
                diffFormLoan.setYhsoIntId(intId);
                diffFormLoan.setCreateBy(currUsername);
                diffFormLoan.setUpdateBy(currUsername);
                // 销售凭证项目 	自己赋值，000010，00000020，00000030
                diffFormLoan.setYhsoItmNumber(YhsoUtil.generateSapItmNumber(SapSoInvoiceConstant.SAP_ITEM_NUMBER_MULTIPLIER * soItemNum++));
            }
        }
    }

    /**
     * @Description 根据配置分摊逻辑自动分摊借项物料
     * @param cfgList 配置列表
     * @param mrtlHeadMap 物料表头主数据Map
     * @param projectGrpMap 项目组编码-描述map
     * @param mtrlGrpMap 物料组产线编码-描述map
     * @param handleMrtlList 待分摊物料清单
     * @param billMrtlList 票折物料分摊原始数据
     * @Author xinpu
     * @Date 2025-01-09 14:03
     */
    private void autoShareMrtlByCfgLogic61(List<CfgBillDiscountMrtlShareItem> cfgList,
                                           Map<String, MdmSapMaterialHead> mrtlHeadMap,
                                           Map<String, String> projectGrpMap,
                                           Map<String, String> mtrlGrpMap,
                                           List<BillAutoMrtlDto> handleMrtlList,
                                           List<DiffFormBillMrtl> billMrtlList) {
        // 配置类型-占比还是毛利金额
        String shareType = cfgList.getFirst().getCfgType();
        // 是否限制毛利大于0
        boolean isGrossProfitGtZero = cfgList.stream().anyMatch(item -> DiscountConstant.MRTL_SHARE_DIMENSION_GROSS_PROFIT_GT_ZERO.equals(item.getCfgDimension()));
        // 根据分摊逻辑配置，查询可分摊物料清单(可分摊金额大于零)并根据配置类型排序
        Map<String, List<BillAutoMrtlDto>> mrtlMap = handleAvailableMrtlListByCfgLogic(cfgList, handleMrtlList, shareType, isGrossProfitGtZero);
        for (DiffFormBillMrtl diffFormBillMrtl : billMrtlList) {
            // 待分摊费用金额
            BigDecimal amountForAutoShare = NumberUtil.nullToZero(diffFormBillMrtl.getAmountForAutoShare());
            // 控制可以做物料分摊：是否可编辑=true，且拆分属性：0-非拆分和-1被拆分，且待处理金额不等于0
            if (diffFormBillMrtl.isShowSplit() && amountForAutoShare.signum() > 0) {
                // 获取当前匹配的物料清单
                List<BillAutoMrtlDto> shareMrtlList = mrtlMap.get(getBillMrtlShareKey(diffFormBillMrtl, cfgList, mrtlHeadMap, projectGrpMap, mtrlGrpMap));
                if (CollUtil.isNotEmpty(shareMrtlList)) {
                    // 分摊借项数据，都是返还金额，按第一个物料 费用金额相反数
                    BillAutoMrtlDto handleMrtl = shareMrtlList.getFirst();
                    handleMrtl.setUsedAmount(handleMrtl.getUsedAmount().add(amountForAutoShare.negate()));
                    // 分配物料：修正费用行待处理金额 = 0
                    diffFormBillMrtl.setAmountForAutoShare(BigDecimal.ZERO);
                    // 赋值票折物料数据行项目的借贷项相关字段
                    setBillMrtlItemLoandDataByMrtlData(diffFormBillMrtl, handleMrtl);
                }
            }
        }
    }

    /**
     * @Description 赋值票折物料数据行项目的借贷项相关字段
     * @param diffFormBillMrtl 票折物料数据
     * @param handleMrtl 物料数据
     * @Author xinpu
     * @Date 2025-02-13 12:50
     */
    private static void setBillMrtlItemLoandDataByMrtlData(DiffFormBillMrtl diffFormBillMrtl, BillAutoMrtlDto handleMrtl) {
        // 物料编码
        diffFormBillMrtl.setMrtl(handleMrtl.getMrtl());
        // 物料名称
        diffFormBillMrtl.setMrtlTxt(handleMrtl.getMrtlTxt());
        // 税率
        diffFormBillMrtl.setMrtlTax(handleMrtl.getTax());
        // #8567 增加折扣率  取绝对值
        diffFormBillMrtl.setDeductPoint(NumberUtil.nullToZero(handleMrtl.getDeductPoint()).abs());
        // 分销渠道
        diffFormBillMrtl.setVtweg(handleMrtl.getVtweg());
        // 分销渠道名称
        diffFormBillMrtl.setVtwegTxt(handleMrtl.getVtwegTxt());
        // 信贷控制范围-事业部（产线）
        diffFormBillMrtl.setKkber(handleMrtl.getKkber());
        // 信贷控制范围名称
        diffFormBillMrtl.setKkberTxt(handleMrtl.getKkberTxt());
        // 生产线-产品组
        diffFormBillMrtl.setProdLine(handleMrtl.getProdLine());
        // 生产线名称
        diffFormBillMrtl.setProdLineTxt(handleMrtl.getProdLineTxt());
        // 价格组
        diffFormBillMrtl.setPriceGrp(handleMrtl.getPriceGrp());
        // 是否贸易订单：X对应：02-贸易厂编；空时：01-正常厂编
        diffFormBillMrtl.setMydd(handleMrtl.getMydd());
        // 币种
        diffFormBillMrtl.setCurrency(handleMrtl.getCurrency());
        // 厂编编码
        diffFormBillMrtl.setCsCode(handleMrtl.getCsCode());
        // 厂编描述
        diffFormBillMrtl.setCsText(handleMrtl.getCsText());
    }

    /**
     * @Description 根据配置分摊逻辑自动分摊贷项物料
     * @param cfgList 配置列表
     * @param mrtlHeadMap 物料表头主数据Map
     * @param projectGrpMap 项目组编码-描述map
     * @param mtrlGrpMap 物料组产线编码-描述map
     * @param handleMrtlList 待分摊物料清单
     * @param billMrtlList 票折物料分摊原始数据
     * @param splitBillMrtlList 拆分物料清单
     * @Author xinpu
     * @Date 2025-01-08 15:01
     */
    private void autoShareMrtlByCfgLogic60(List<CfgBillDiscountMrtlShareItem> cfgList,
                                           Map<String, MdmSapMaterialHead> mrtlHeadMap,
                                           Map<String, String> projectGrpMap,
                                           Map<String, String> mtrlGrpMap,
                                           List<BillAutoMrtlDto> handleMrtlList,
                                           List<DiffFormBillMrtl> billMrtlList,
                                           List<DiffFormBillMrtl> splitBillMrtlList) {
        // 配置类型-占比还是毛利金额
        String shareType = cfgList.getFirst().getCfgType();
        // 是否限制毛利大于0
        boolean isGrossProfitGtZero = cfgList.stream().anyMatch(item -> DiscountConstant.MRTL_SHARE_DIMENSION_GROSS_PROFIT_GT_ZERO.equals(item.getCfgDimension()));
        // 根据分摊逻辑配置，查询可分摊物料清单(可分摊金额大于零)并根据配置类型排序
        Map<String, List<BillAutoMrtlDto>> mrtlMap = handleAvailableMrtlListByCfgLogic(cfgList, handleMrtlList, shareType, isGrossProfitGtZero);
        for (DiffFormBillMrtl diffFormBillMrtl : billMrtlList) {
            // 待处理费用金额
            BigDecimal amountForAutoShare = NumberUtil.nullToZero(diffFormBillMrtl.getAmountForAutoShare());
            // 待处理金额小于0
            if (amountForAutoShare.signum() < 0) {
                // 获取当前能匹配的物料清单
                List<BillAutoMrtlDto> shareMrtlList = mrtlMap.get(getBillMrtlShareKey(diffFormBillMrtl, cfgList, mrtlHeadMap, projectGrpMap, mtrlGrpMap));
                excuteShareBillMrtl60(shareType, diffFormBillMrtl, shareMrtlList, splitBillMrtlList, isGrossProfitGtZero);
            }
        }
    }

    /**
     * @Description 分摊票折物料
     * @param shareType 配置类型-占比还是毛利金额
     * @param diffFormBillMrtl 票折物料数据
     * @param shareMrtlList 可分摊物料清单
     * @param splitBillMrtlList 拆分的票折物料数据清单
     * @Date 2025-01-09 15:14
     */
    private void excuteShareBillMrtl60(String shareType,
                                       DiffFormBillMrtl diffFormBillMrtl,
                                       List<BillAutoMrtlDto> shareMrtlList,
                                       List<DiffFormBillMrtl> splitBillMrtlList,
                                       boolean isGrossProfitGtZero) {
        if (CollUtil.isNotEmpty(shareMrtlList)) {
            // 待处理费用金额
            BigDecimal amountForAutoShare = NumberUtil.nullToZero(diffFormBillMrtl.getAmountForAutoShare());
            // 计算物料清单中的可分摊总金额
            BigDecimal shareAmountSum = shareMrtlList.stream()
                    .map(item -> setMrtlCurrentAmount(shareType, item, isGrossProfitGtZero))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            // 贷项金额负数，所以用add
            BigDecimal subtract = amountForAutoShare.add(shareAmountSum);
            BigDecimal handleMrtlTotalAmount;
            if (subtract.signum() >= 0) {
                // 物料足够分摊，按费用待分摊金额处理物料可用金额
                handleMrtlTotalAmount = amountForAutoShare.abs();
            } else {
                // 物料不足分摊，按物料清单中的可分摊总金额处理物料可用金额
                handleMrtlTotalAmount = shareAmountSum;
            }
            // 处理配置类型-占比可分摊金额
            if (DiscountConstant.SHARE_TYPE_SCALE.equals(shareType)) {
                handleMrtlHandleAmountByScale(shareMrtlList, handleMrtlTotalAmount, shareAmountSum);
            }
            // 按物料可分摊金额分摊物料
            handleShareBillMrtl60(diffFormBillMrtl, shareMrtlList, splitBillMrtlList);
        }
    }

    /**
     * @Description 处理足够分摊的物料
     * @param diffFormBillMrtl 票折物料数据
     * @param shareMrtlList 可分摊物料清单
     * @param splitBillMrtlList 拆分数据清单
     * @Author xinpu
     * @Date 2025-02-26 3:40
     */
    private void handleShareBillMrtl60(DiffFormBillMrtl diffFormBillMrtl,
                                       List<BillAutoMrtlDto> shareMrtlList,
                                       List<DiffFormBillMrtl> splitBillMrtlList) {
        // 待处理费用金额
        BigDecimal amountForAutoShare = NumberUtil.nullToZero(diffFormBillMrtl.getAmountForAutoShare());
        if (!diffFormBillMrtl.isHasSplit() && amountForAutoShare.abs().compareTo(shareMrtlList.getFirst().getHandleAmount()) <= 0) {
            // 无拆分行，且第一个物料够分摊时，直接使用物料可分摊金额，不需要拆分
            BillAutoMrtlDto handleMrtl = shareMrtlList.getFirst();
            // 赋值票折物料数据行项目的借贷项相关字段
            setBillMrtlItemLoandDataByMrtlData(diffFormBillMrtl, handleMrtl);
            // 处理物料已占用金额 = 拆分金额 * -1
            handleMrtl.setUsedAmount(handleMrtl.getUsedAmount().add(diffFormBillMrtl.getBuckleAmount().negate()));
            // 更新待分摊金额
            diffFormBillMrtl.setAmountForAutoShare(BigDecimal.ZERO);
        } else {
            // 按物料拆分
            for (BillAutoMrtlDto handleMrtl : shareMrtlList) {
                DiffFormBillMrtl tempEntry = getBillMrtlSplitEntry(diffFormBillMrtl);
                // 处理分摊数据
                splitBillMrtlData60(splitBillMrtlList, handleMrtl, tempEntry, amountForAutoShare);
                // 计算剩余费用金额
                amountForAutoShare = amountForAutoShare.subtract(tempEntry.getSplitAmount());
                if (amountForAutoShare.signum() == 0) {
                    // 拆分完时，退出循环
                    break;
                }
            }
            // 是否有拆分行=true
            diffFormBillMrtl.setHasSplit(true);
            // 更新待分摊金额
            diffFormBillMrtl.setAmountForAutoShare(amountForAutoShare);
        }

    }

    private static DiffFormBillMrtl getBillMrtlSplitEntry(DiffFormBillMrtl diffFormBillMrtl) {
        DiffFormBillMrtl tempEntry = new DiffFormBillMrtl();
        BeanUtils.copyProperties(diffFormBillMrtl, tempEntry);
        // 清空行项目序号
        tempEntry.setItemIndex(null);
        // 拆分原始行
        tempEntry.setSplitOriginalIndex(diffFormBillMrtl.getItemIndex());
        // 是否有拆分行 = false
        tempEntry.setHasSplit(false);
        // 是否显示是否显示拆分按钮 = false
        tempEntry.setShowSplit(false);
        // 清空费用金额
        tempEntry.setBuckleAmount(null);
        return tempEntry;
    }

    /**
     * @Description 根据分摊类型处理物料可分摊金额
     * @param shareMrtlList 可分摊物料清单
     * @param handleMrtlTotalAmount 待处理费用金额
     * @param shareAmountSum 物料清单总可分摊金额
     * @Author xinpu
     * @Date 2025-01-09 19:13
     */
    private void handleMrtlHandleAmountByScale(List<BillAutoMrtlDto> shareMrtlList,
                                               BigDecimal handleMrtlTotalAmount,
                                               BigDecimal shareAmountSum) {
        // 占比
        /*
            2.1、计算占比：每行可分摊金额/所有可分摊金额
            2.2、计算实际占用金额：剩余待分摊金额*占比
            最后一行倒减可占用的金额
         */
        BigDecimal tempAmount = BigDecimal.ZERO;
        int mrtlSize = shareMrtlList.size();
        for (int i = 0; i < mrtlSize; i++) {
            BillAutoMrtlDto handleMrtl = shareMrtlList.get(i);
            if (i == mrtlSize - 1) {
                // 最后一行，占用金额 = 待分摊金额 - 占用金额
                handleMrtl.setHandleAmount(handleMrtlTotalAmount.subtract(tempAmount));
            } else {
                handleMrtl.setHandleAmount(handleMrtlTotalAmount.multiply(handleMrtl.getHandleAmount())
                        .divide(shareAmountSum, 2, RoundingMode.HALF_UP));
                tempAmount = tempAmount.add(handleMrtl.getHandleAmount());
            }
        }
        // 按待分摊金额从大到小排序
        shareMrtlList.sort(Comparator.comparing(BillAutoMrtlDto::getHandleAmount).reversed());
    }

    /**
     * @Description 拆分票折物料数据
     * @param splitBillMrtlList 拆分的票折物料数据清单
     * @param handleMrtl 物料数据
     * @param tempEntry 拆分数据
     * @param amountForAutoShare 待处理费用金额
     * @Author xinpu
     * @Date 2025-01-09 18:58
     */
    private static void splitBillMrtlData60(List<DiffFormBillMrtl> splitBillMrtlList, BillAutoMrtlDto handleMrtl, DiffFormBillMrtl tempEntry, BigDecimal amountForAutoShare) {
        // 物料可分摊金额
        BigDecimal handleAmount = handleMrtl.getHandleAmount();
        // 计算金额差，费用金额始终为负数
        BigDecimal checkAmount = amountForAutoShare.add(handleAmount);
        if (checkAmount.signum() < 1) {
            // 费用金额绝对值大于等于物料已计算的可分摊金额时，拆分金额 = 物料已计算的可分摊金额 * -1
            tempEntry.setSplitAmount(handleAmount.negate());
        } else {
            // 拆分金额 = 费用金额
            tempEntry.setSplitAmount(amountForAutoShare);
        }

        // 赋值票折物料数据行项目的借贷项相关字段
        setBillMrtlItemLoandDataByMrtlData(tempEntry, handleMrtl);

        // 加入拆分数据清单
        splitBillMrtlList.add(tempEntry);

        // 处理物料已占用金额 = 拆分金额 * -1
        handleMrtl.setUsedAmount(handleMrtl.getUsedAmount().add(tempEntry.getSplitAmount().negate()));
    }

    /**
     * @Description 票折行项目数据转换票折物料分摊数据
     * @param item 票折行项目数据
     * @return cn.wilmar.acrc.domain.DiffFormBillMrtl
     * @Author xinpu
     * @Date 2025-01-09 10:02
     */
    private static DiffFormBillMrtl convertBillMrtlData(DiffFormBillItem item) {
        DiffFormBillMrtl billMrtlData = new DiffFormBillMrtl();
        // 业务单号
        billMrtlData.setBusinessId(item.getBusinessId());
        // 行项目序号;默认费用行项目
        billMrtlData.setItemIndex(item.getItemIndex());
        // 对账批次号
        billMrtlData.setBatchNo(item.getBatchNo());
        // 商联流水号
        billMrtlData.setSlNo(item.getSlNo());
        // 实扣金额，拆分金额为空或0时，取实扣金额
        if (NumberUtil.nullToZero(item.getSplitAmount()).signum() == 0) {
            billMrtlData.setBuckleAmount(item.getBuckleAmount());
        } else {
            billMrtlData.setBuckleAmount(item.getSplitAmount());
        }
        billMrtlData.setSplitAmount(null);
        // 费用物料
        billMrtlData.setFeeMrtl(item.getMrtl());
        // 费用产线
        billMrtlData.setCostProdLine(item.getCostProdLine());
        // 费用税率：优先取修正税率
        if (item.getUpateTax() != null) {
            billMrtlData.setFeeTax(item.getUpateTax());
        } else {
            billMrtlData.setFeeTax(item.getTax());
        }
        // 业务原因
        billMrtlData.setBusiReason(item.getBusiReason());
        billMrtlData.setBusiReasonTxt(item.getBusiReasonTxt());
        // sap订单原因
        billMrtlData.setOrderReason(item.getOrderReason());
        billMrtlData.setOrderReasonTxt(item.getOrderReasonTxt());
        // 是否允许拆分：我司承担
        billMrtlData.setShowSplit(DiscountConstant.AR05_DIFF_BEARER_OUR.equals(item.getBear()));
        // 是否显示拆分按钮-拆分原始行才显示
        billMrtlData.setShowSplit(true);
        // 是否有拆分行
        billMrtlData.setHasSplit(false);
        // 分组号
        billMrtlData.setGroupNo(item.getGroupNo());
        // 待分摊金额 = 物料实扣金额
        billMrtlData.setAmountForAutoShare(billMrtlData.getBuckleAmount());
        // 默认类型为：待分摊，数据处理类型：0待分摊；1已分摊
        billMrtlData.setDataHandleType(DiscountConstant.DATA_HANDLE_TYPE_WAIT_SHARE);
        return billMrtlData;
    }

    /**
     * @Description 根据配置分摊逻辑转换物料清单Map，做物料可分摊金额判断，必须大于0
     * @param cfgList 配置列表
     * @param handleMrtlList 待处理物料清单
     * @param shareType 分摊类型
     * @param isGrossProfitGtZero 是否限制毛利大于0
     * @return java.util.HashMap<java.lang.String, java.util.List < cn.wilmar.acrc.domain.dto.BillAutoMrtlDto>>
     * @Author xinpu
     * @Date 2025-01-08 15:14
     */
    private Map<String, List<BillAutoMrtlDto>> handleAvailableMrtlListByCfgLogic(List<CfgBillDiscountMrtlShareItem> cfgList,
                                                                                 List<BillAutoMrtlDto> handleMrtlList,
                                                                                 String shareType,
                                                                                 boolean isGrossProfitGtZero) {

        // 根据分摊逻辑转换的key分组物料，取待当前可分摊金额大于0的物料
        Map<String, List<BillAutoMrtlDto>> output = handleMrtlList.stream()
                .filter(item -> setMrtlCurrentAmount(shareType, item, isGrossProfitGtZero).signum() > 0)
                .collect(Collectors.groupingBy(item -> getMrtlAutoKey(item, cfgList)));
        // 如果以毛利分摊，按毛利排序
        if (DiscountConstant.SHARE_TYPE_GROSS_PROFIT.equals(shareType)) {
            output.values().forEach(item -> item.sort(Comparator.comparing(BillAutoMrtlDto::getGrossHandleAmount).reversed()));
        } else {
            // 按可分摊金额
            output.values().forEach(item -> item.sort(Comparator.comparing(BillAutoMrtlDto::getHandleAmount).reversed()));
        }
        return output;
    }

    /**
     * @Description 获取物料当前待分摊金额
     * @param shareType 分摊类型
     * @param item 待分摊物料
     * @param grossProfitGtZero 是否限制毛利大于0
     * @return java.math.BigDecimal
     * @Author xinpu
     * @Date 2025-01-09 16:38
     */
    private BigDecimal setMrtlCurrentAmount(String shareType, BillAutoMrtlDto item, boolean grossProfitGtZero) {
        BigDecimal batchHandleAmount = NumberUtil.nullToZero(item.getBatchHandleAmount())
                .subtract(NumberUtil.nullToZero(item.getUsedAmount()));
        BigDecimal grossHandleAmount = NumberUtil.nullToZero(item.getGrossHandleAmount())
                .subtract(NumberUtil.nullToZero(item.getUsedAmount()));
        // 对账批次的待分摊金额
        BigDecimal output = BigDecimal.ZERO;
        // 待分摊金额默认 = 对账批次待分摊金额 > 0 时默认：对账批次待分摊金额
        if (!grossProfitGtZero && batchHandleAmount.signum() > 0) {
            output = batchHandleAmount;
        }
        if (DiscountConstant.SHARE_TYPE_GROSS_PROFIT.equals(shareType) && grossProfitGtZero
                && grossHandleAmount.signum() > 0 && batchHandleAmount.signum() > 0) {
            // 按毛利占用时，限制毛利大于0时，不能超毛利占用
            output = NumberUtil.min(grossHandleAmount, batchHandleAmount);
        }
        item.setHandleAmount(output);
        // 返回待分摊金额
        return output;
    }

    /**
     * @Description 根据分摊逻辑转换物料分摊key
     * @param item 待分摊物料
     * @param cfgList 配置列表
     * @return java.lang.String
     * @Author xinpu
     * @Date 2025-01-08 15:22
     */
    private String getMrtlAutoKey(BillAutoMrtlDto item, List<CfgBillDiscountMrtlShareItem> cfgList) {
        /*
            分摊维度
                same_yline：相同产线
                same_pgroup：相同归属项目组
                same_mrtl：相同物料号
                same_tax：相同税率
                gross_profit_gt_zero：毛利大于0，此时返回：gross_profit_gt_zero
                no_requirement：无要求，此时返回：no_requirement
         */
        // 物料编码
        String mrtl = item.getMrtl();
        // 物料主数据
        StringBuilder key = new StringBuilder("key");
        cfgList.forEach(cfgItem -> {
            // 分摊逻辑
            switch (cfgItem.getCfgDimension()) {
                case DiscountConstant.MRTL_SHARE_DIMENSION_SAME_YLINE:
                    // 相同产线
                    key.append(AcrcConstant.STR_CONNECTOR).append(item.getMrtlLineTxt());
                    break;
                case DiscountConstant.MRTL_SHARE_DIMENSION_SAME_PGROUP:
                    // 相同归属项目组
                    key.append(AcrcConstant.STR_CONNECTOR).append(item.getProjectGroupTxt());
                    break;
                case DiscountConstant.MRTL_SHARE_DIMENSION_SAME_MRTL:
                    // 相同物料号
                    key.append(AcrcConstant.STR_CONNECTOR).append(mrtl);
                    break;
                case DiscountConstant.MRTL_SHARE_DIMENSION_SAME_TAX:
                    // 相同税率
                    key.append(AcrcConstant.STR_CONNECTOR).append(NumberUtil.nullToZero(item.getTax()).stripTrailingZeros());
                    break;
                case DiscountConstant.MRTL_SHARE_DIMENSION_GROSS_PROFIT_GT_ZERO:
                    // 毛利大于0
                    key.append(AcrcConstant.STR_CONNECTOR).append(DiscountConstant.MRTL_SHARE_DIMENSION_GROSS_PROFIT_GT_ZERO);
                    break;
                case DiscountConstant.MRTL_SHARE_DIMENSION_NO_REQUIREMENT:
                    // 无要求
                    key.append(AcrcConstant.STR_CONNECTOR).append(DiscountConstant.MRTL_SHARE_DIMENSION_NO_REQUIREMENT);
                    break;
                case DiscountConstant.MRTL_SHARE_DIMENSION_NO_TAX:
                    // 票折卖场数据无税率
                    key.append(AcrcConstant.STR_CONNECTOR).append(DiscountConstant.MRTL_SHARE_DIMENSION_NO_TAX);
                    break;
                default:
                    break;
            }
        });
        return key.toString();
    }

    /**
     * @Description 获取票折物料分摊数据key
     * @param item 票折物料分摊数据
     * @param cfgList 分摊逻辑清单
     * @param mrtlHeadMap 物料表头主数据清单Map
     * @param projectGrpMap 项目组编码-描述map
     * @param mtrlGrpMap 物料组产线编码-描述map
     * @return java.lang.String
     * @Author xinpu
     * @Date 2025-01-09 13:14
     */
    private String getBillMrtlShareKey(DiffFormBillMrtl item,
                                       List<CfgBillDiscountMrtlShareItem> cfgList,
                                       Map<String, MdmSapMaterialHead> mrtlHeadMap,
                                       Map<String, String> projectGrpMap,
                                       Map<String, String> mtrlGrpMap) {
        /*
            分摊维度
                same_yline：相同产线
                same_pgroup：相同归属项目组
                same_mrtl：相同物料号
                same_tax：相同税率
                gross_profit_gt_zero：毛利大于0，此时返回：gross_profit_gt_zero
                no_requirement：无要求，此时返回：no_requirement
         */
        // 费用物料编码
        String feeMrtl = item.getFeeMrtl();
        // 费用产线
        String costProdLine = item.getCostProdLine();
        // 物料主数据
        MdmSapMaterialHead mrtlHeadData = mrtlHeadMap.getOrDefault(feeMrtl, new MdmSapMaterialHead());
        StringBuilder key = new StringBuilder("key");
        cfgList.forEach(cfgItem -> {
            // 分摊逻辑
            switch (cfgItem.getCfgDimension()) {
                case DiscountConstant.MRTL_SHARE_DIMENSION_SAME_YLINE:
                    // 相同产线，优先取票折费用产线
                    if (StringUtils.isNotEmpty(costProdLine)) {
                        key.append(AcrcConstant.STR_CONNECTOR).append(costProdLine);
                    } else {
                        key.append(AcrcConstant.STR_CONNECTOR).append(mtrlGrpMap.get(mrtlHeadData.getSpart()));
                    }
                    break;
                case DiscountConstant.MRTL_SHARE_DIMENSION_SAME_PGROUP:
                    // 相同归属项目组
                    key.append(AcrcConstant.STR_CONNECTOR).append(projectGrpMap.get(mrtlHeadData.getZgsx()));
                    break;
                case DiscountConstant.MRTL_SHARE_DIMENSION_SAME_MRTL:
                    // 相同物料号
                    key.append(AcrcConstant.STR_CONNECTOR).append(feeMrtl);
                    break;
                case DiscountConstant.MRTL_SHARE_DIMENSION_SAME_TAX:
                    // 相同税率
                    key.append(AcrcConstant.STR_CONNECTOR).append(NumberUtil.nullToZero(item.getFeeTax()).stripTrailingZeros());
                    break;
                case DiscountConstant.MRTL_SHARE_DIMENSION_GROSS_PROFIT_GT_ZERO:
                    // 毛利大于0
                    key.append(AcrcConstant.STR_CONNECTOR).append(DiscountConstant.MRTL_SHARE_DIMENSION_GROSS_PROFIT_GT_ZERO);
                    break;
                case DiscountConstant.MRTL_SHARE_DIMENSION_NO_REQUIREMENT:
                    // 无要求
                    key.append(AcrcConstant.STR_CONNECTOR).append(DiscountConstant.MRTL_SHARE_DIMENSION_NO_REQUIREMENT);
                    break;
                case DiscountConstant.MRTL_SHARE_DIMENSION_NO_TAX:
                    // 票折卖场数据无税率,只有税率原本就是null的，可以跨税率分摊
                    if (item.getFeeTax() == null) {
                        key.append(AcrcConstant.STR_CONNECTOR).append(DiscountConstant.MRTL_SHARE_DIMENSION_NO_TAX);
                    } else {
                        key.append(AcrcConstant.STR_CONNECTOR).append(item.getFeeTax());
                    }
                    break;
                default:
                    break;
            }
        });
        return key.toString();
    }

    /**
     * @Description 根据配置表头处理物料清单
     * @param handleMrtlList 待处理物料清单
     * @param shareHead 配置表头
     * @Author xinpu
     * @Date 2025-01-07 16:01
     */
    private void handleMrtlListByCfgHead(@NotEmpty List<BillAutoMrtlDto> handleMrtlList, @NotNull CfgBillDiscountMrtlShareHead shareHead) {
        /*
            根据票折费用分摊要求配置ID查询：配置表头数据，做为处理的基本要求要求：
                limit_type-分摊限制类型：upper_limit-占用上限；lower_limit-预留下限
                limit_value_type-分摊限制值类型：scale-占比；gross_profit-金额（按毛利）
                limit_value-分摊限制值
         */
        String limitType = shareHead.getLimitType();
        String limitValueType = shareHead.getLimitValueType();
        BigDecimal limitValue = shareHead.getLimitValue();

        handleMrtlList.forEach(item -> countAutoShareMrtlBaseAmount(item, limitType, limitValueType, limitValue));
    }

    /**
     * @Description 计算票折自动分摊物料的分摊基础金额
     * @param item 待处理物料
     * @param limitType 分摊限制类型
     * @param limitValueType 分摊限制值类型
     * @param limitValue 分摊限制值
     * @Author xinpu
     * @Date 2025-01-07 16:19
     */
    private void countAutoShareMrtlBaseAmount(BillAutoMrtlDto item, String limitType, String limitValueType, BigDecimal limitValue) {
        // 获取对账金额 改为按：折后含税金额处理 763 xinpu 20250213
        // 计算：对账批次的待分摊金额 和 毛利待分摊金额，后续物料分摊不再变更该金额
        /*
            根据票折费用分摊要求配置ID查询：配置表头数据，做为处理的基本要求要求：
            limit_type-分摊限制类型：upper_limit-占用上限；lower_limit-预留下限
            limit_value_type-分摊限制值类型：percentage-占比；numeric-金额（按毛利）
            limit_value-分摊限制值
        */
        // 根据分摊限制值类型，计算金额
        // #763改为按：折后含税金额处理-xinpu 20250213
        BigDecimal batchAmount = NumberUtil.nullToZero(item.getPriceAftDisc());
        item.setBatchAmount(batchAmount);
        BigDecimal tempBatchAmount = BigDecimal.ZERO;
        switch (limitValueType) {
            case DiscountConstant.LIMIT_VALUE_TYPE_PERCENTAGE:
                // 分摊限制值类型-占比
                tempBatchAmount = batchAmount.multiply(limitValue).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                break;
            case DiscountConstant.LIMIT_VALUE_TYPE_GROSS_NUMERIC:
                // 分摊限制值类型-金额（按毛利）
                tempBatchAmount = limitValue;
                break;
            default:
                // 默认不处理
                break;
        }

        // 根据分摊限制类型，计算待分摊金额和毛利待分摊金额
        switch (limitType) {
            case DiscountConstant.LIMIT_TYPE_UPPER_LIMIT:
                // 分摊限制类型-占用上限
                item.setBatchHandleAmount(tempBatchAmount);
                break;
            case DiscountConstant.LIMIT_TYPE_LOWER_LIMIT:
                // 分摊限制类型-预留下限
                item.setBatchHandleAmount(batchAmount.subtract(tempBatchAmount));
                break;
            default:
                // 默认:0
                item.setBatchHandleAmount(BigDecimal.ZERO);
                break;
        }
    }
}
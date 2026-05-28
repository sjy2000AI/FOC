package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.dto.AcctGroupNoDto;
import cn.wilmar.acrc.domain.dto.BillAutoMrtlDto;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.dto.MrtlAllocDTO;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.domain.vo.MrtlAllocFilterVo;
import cn.wilmar.acrc.domain.vo.SapDataConvertVO;
import cn.wilmar.acrc.mapper.AcrcFormSapDataMapper;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.IAcrcFormSapDataService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.IDiffFormSapdataSplitService;
import cn.wilmar.acrc.util.BatchFormUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.RemoteMdmSapDelvoService;
import com.ruoyi.system.api.RemoteMdmSapInvoiceService;
import com.ruoyi.system.api.RemoteMdmSapSoService;
import com.ruoyi.system.api.domain.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_sap_data(对账平台_我司数据)】的数据库操作Service实现
 * @createDate 2024-01-03 16:54:03
 */
@Service
@Slf4j
public class AcrcFormSapDataServiceImpl extends ServiceImpl<AcrcFormSapDataMapper, AcrcFormSapData>
        implements IAcrcFormSapDataService {

    private final AcrcFormSapDataMapper acrcFormSapDataMapper;

    private final RemoteMdmSapDelvoService remoteMdmSapDelvoService;

    private final RemoteMdmSapSoService remoteMdmSapSoService;

    private final RemoteMdmSapInvoiceService remoteMdmSapInvoiceService;

    private final IAcrcMdmService acrcMdmService;

    private final IAcrcFormRuleService acrcFormRuleService;

    private final IDiffFormSapdataSplitService splitService;

    private final ThreadPoolTaskExecutor acrcTaskExecutor;

    @Autowired
    public AcrcFormSapDataServiceImpl(AcrcFormSapDataMapper acrcFormSapDataMapper,
                                      RemoteMdmSapDelvoService remoteMdmSapDelvoService,
                                      RemoteMdmSapSoService remoteMdmSapSoService,
                                      RemoteMdmSapInvoiceService remoteMdmSapInvoiceService,
                                      IAcrcMdmService acrcMdmService,
                                      IAcrcFormRuleService acrcFormRuleService,
                                      IDiffFormSapdataSplitService splitService,
                                      @Qualifier("acrcTaskExecutor") ThreadPoolTaskExecutor acrcTaskExecutor) {
        this.acrcFormSapDataMapper = acrcFormSapDataMapper;
        this.remoteMdmSapDelvoService = remoteMdmSapDelvoService;
        this.remoteMdmSapSoService = remoteMdmSapSoService;
        this.remoteMdmSapInvoiceService = remoteMdmSapInvoiceService;
        this.acrcMdmService = acrcMdmService;
        this.acrcFormRuleService = acrcFormRuleService;
        this.splitService = splitService;
        this.acrcTaskExecutor = acrcTaskExecutor;
    }

    @Override
    @Slave
    public List<AcrcFormSapData> queryFormSapData(String batchNo, String sourceType) {
        return acrcFormSapDataMapper.selectList(
                new LambdaQueryWrapper<AcrcFormSapData>()
                        //对账批次号
                        .eq(AcrcFormSapData::getBatchNo, batchNo)
                        //数据来源：U-未匹配；MD-已匹配
                        .eq(StringUtils.isNotEmpty(sourceType), AcrcFormSapData::getSourceType, sourceType)
        );
    }

    @Override
    public List<AcrcFormSapData> queryFormSapDataFromMaster(String batchNo, String sourceType) {
        return acrcFormSapDataMapper.selectList(
                new LambdaQueryWrapper<AcrcFormSapData>()
                        //对账批次号
                        .eq(AcrcFormSapData::getBatchNo, batchNo)
                        //数据来源：U-未匹配；MD-已匹配
                        .eq(StringUtils.isNotEmpty(sourceType), AcrcFormSapData::getSourceType, sourceType)
        );
    }

    @Override
    public List<AcrcFormSapData> getDataByGrpNoFromMaster(String batchNo, String sourceType, List<Integer> groupNoList) {
        List<AcrcFormSapData> result = acrcFormSapDataMapper.selectList(
                new LambdaQueryWrapper<AcrcFormSapData>()
                        //对账批次号
                        .eq(AcrcFormSapData::getBatchNo, batchNo)
                        //数据来源：U-未匹配；MD-已匹配
                        .eq(StringUtils.isNotEmpty(sourceType), AcrcFormSapData::getSourceType, sourceType)
        );

        if(CollUtil.isNotEmpty(result) && CollUtil.isNotEmpty(groupNoList)){
            return result.stream().filter(item -> groupNoList.contains(item.getGroupNo())).collect(Collectors.toList());
        }
        return result;
    }

    @Override
    public int deleteSapDataByBatchNo(String batchNo) {
        return acrcFormSapDataMapper.delete(
                new LambdaQueryWrapper<AcrcFormSapData>()
                        //对账批次号
                        .eq(AcrcFormSapData::getBatchNo, batchNo)
        );
    }

    @Override
    @Slave
    public List<AcrcFormSapData> querySapDataByMtchNo(List<String> matchNoList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(matchNoList, 1000);
        LambdaQueryWrapper<AcrcFormSapData> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> partitionList.forEach(sublist -> o.or().in(AcrcFormSapData::getMatchNo, sublist)));
        // 查询结果
        return acrcFormSapDataMapper.selectList(qw);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public List<AcrcFormSapData> querySapBasisData(BaseBatchVO filter) {
        List<AcrcFormSapData> tmpList = new ArrayList<>();
        try {
            //查询sap idoc数据
            log.info("querySapDataByIdoc new start "+DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss.SSS"));
            List<AcrcFormSapData> list = querySapDataByIdoc(filter);
            log.info("querySapDataByIdoc new end "+DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss.SSS"));

            //处理物料转换,拆分数据之前已处理，不需要再做物料单位转换，所以可以放在查询拆分数据前
            if(CollUtil.isNotEmpty(list)){
                log.info("convertMatUnit start "+DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss.SSS"));
                BatchFormUtils.convertMatUnit(filter, list, false);
                log.info("convertMatUnit end "+DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss.SSS"));
                tmpList.addAll(list);
            }

            //根据销售组织+客户+事业部，查询拆分剩余数据，拆分剩余的不需要对比提单排除已对账的
            boolean excludeSplit = filter.isExcludeSplit();
            if (!excludeSplit) {
                List<AcrcFormSapData> splitList = splitService.searchSplitSapData(
                        filter.getSalesOrg(), filter.getBu(), filter.getCust());
                //处理list
                if(CollUtil.isNotEmpty(splitList)){
                    //拆分数量只转换单位
                    BatchFormUtils.convertMatUnit(filter, splitList, true);
                    tmpList.addAll(splitList);
                }
            }

            if(filter.isExcludeSapZeroAmt()){
                //对账数据排除有系统发票号且金额=0的数据（即系统发票号有值且KZWI1=0）
                tmpList = tmpList.stream().filter(item -> !BatchFormUtils.sapZeroAmount(item)).toList();
            }
            // 判断是否允许直接开票,通威场景过滤最近两个月的数据
            if (StringUtils.equals(CommonConstants.YES_FLAG, filter.getIsAllowDirectInvoice())) {
                // 获取当前时间
                Date now = new Date();
                // 获取当前时间减2个月
                Date ago = DateUtil.offsetMonth(now, -2);
                tmpList = tmpList.stream().filter(item -> {
                    // 获取开票日期
                    Date invoiceDate = item.getInvoiceDate();
                    // 判断是否在当前时间减2个月内
                    return StringUtils.isNotBlank(item.getSysInvoice()) && invoiceDate.after(ago);
                }).toList();
            }
        } catch (Exception e){
            log.error("查询SAP基础信息失败：", e);
            throw e;
        }
        return tmpList;
    }

    @Override
    @Slave
    public List<AcrcFormSapData> querySapDataByIdoc(BaseBatchVO filter) {
        List<AcrcFormSapData> list = new ArrayList<>();
        try {
            String vkorg = filter.getSalesOrg();
            String kunnr = filter.getCust();
            String bu = filter.getBu();
            String bukrs = filter.getBukrs();
            int judgePgiDate = filter.getJudgePgiDate();
            String isAllowDirectInvoice = filter.getIsAllowDirectInvoice();
            //获取公司性质，判断是否退货，是否调整提单用
            int gsType = BatchFormUtils.getGsTypeByVkorg(vkorg);
            //如果销售组织为空，则重新获取
            if(StringUtils.isEmpty(bukrs)){
                bukrs = BatchFormUtils.getBukrsByVkorg(vkorg);
            }

            //根据提单、订单、系统发票idoc拼接sap待对账基础数据
            List<MdmSapDelvoHead> delvoHeadList = new ArrayList<>();
            List<MdmSapDelvoHeadTxt> delvoHeadTxtList = new ArrayList<>();
            List<MdmSapDelvoHeadTxtDetail> delvoHeadTxtDetailList = new ArrayList<>();
            List<MdmSapDelvoItem> delvoItemList = new ArrayList<>();
            List<MdmSapDelvoItemTxt> delvoItemTxtList = new ArrayList<>();
            List<MdmSapDelvoPart> delvoPartList = new ArrayList<>();
            //销售订单信息
            List<MdmSapSoHead> soHeadList = new ArrayList<>();
            List<MdmSapSoItem> soItemList = new ArrayList<>();
            List<MdmSapSoItemCond> soItemCondList = new ArrayList<>();
            //系统发票信息
            List<MdmSapInvoiceHead> invoiceHeadList = new ArrayList<>();
            List<MdmSapInvoiceItem> invoiceItemList = new ArrayList<>();
            // #4968 我司数据从销售订单取值的变为从系统发票取值
            List<MdmSapInvoiceCond> invoiceCondList = new ArrayList<>();
            
            //获取ZDF信息用
            Map<String, List<MdmSapDelvoItem>> zdfToItemMap = new HashMap<>();
            Map<String, List<MdmSapInvoiceItem>> zdfInvoiceItemMap = new HashMap<>();

            //查询对账规则
            AcrcRuleForm ruleForm = Optional.ofNullable(acrcFormRuleService.queryRuleFormByBusKey(vkorg, bu, kunnr))
                    .orElse(new AcrcRuleForm());
            //获取pgi日期
            Date pgiDate = BatchFormUtils.getPgiDate(judgePgiDate, ruleForm.getPgiDay(), filter.getBatchNo());

            // 根据销售组织、客户、事业部查询待对账提单信息，并以此为基础查询提单，订单，发票信息
            R<List<MdmSapDelvoItem>> result = remoteMdmSapDelvoService.queryAcctDelvo(vkorg, kunnr, bukrs, bu, isAllowDirectInvoice, SecurityConstants.INNER);
            if(HttpStatus.SUCCESS == result.getCode()){
                List<MdmSapDelvoItem> acctDelvoList = result.getData();
                if(CollUtil.isNotEmpty(acctDelvoList)){
                    //待对账提单号list
                    List<String> bolNoList = acctDelvoList.stream().map(MdmSapDelvoItem::getVbeln).distinct().toList();
                    //待对账销售订单list
                    List<String> salesOrderList = acctDelvoList.stream().map(MdmSapDelvoItem::getVgbel).distinct().toList();
                    //1 查询提单信息
                    //1.1 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoHead>> delvoHeadFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoHeadByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //1.2 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoHeadTxt>> delvoHeadTxtFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoHeadTxtByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //1.3 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoHeadTxtDetail>> delvoHeadTxtDetailFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoHeadTxtDetailByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                    //1.4 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoItem>> delvoItemFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoItemByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                    //1.5 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoItemTxt>> delvoItemTxtFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoItemTxtByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //1.6 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoPart>> delvoPartFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoPartByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                    //2 查询销售订单信息
                    //2.1 查询销售订单抬头信息
                    CompletableFuture<List<MdmSapSoHead>> soHeadFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapSoService.getSapDelvoHeadByVbelnList(salesOrderList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //2.2 查询销售订单行项目信息
                    CompletableFuture<List<MdmSapSoItem>> soItemFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapSoService.getSapSoItemByList(salesOrderList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //2.3 获取销售订单定价信息
                    CompletableFuture<List<MdmSapSoItemCond>> soItemCondFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapSoService.getSapSoItemCondByVbelnList(salesOrderList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                    //3.0查询系统发票信息
                    R<List<MdmSapInvoiceHead>> ivHeadResult = remoteMdmSapInvoiceService.queryUnAcctInvoice(vkorg, kunnr, SecurityConstants.INNER);
                    if(HttpStatus.SUCCESS == ivHeadResult.getCode()){
                        invoiceHeadList = ivHeadResult.getData();
                        if (CollUtil.isNotEmpty(invoiceHeadList)) {
                            List<MdmSapDelvoItem> finalDelvoItemList = acctDelvoList;
                            //获取冲销的红字系统发票，后面需要排除
                            List<MdmSapInvoiceHead> hzfpList = invoiceHeadList.stream().filter(obj -> StringUtils.isNotEmpty(obj.getSfakn())
                                    && !AcrcConstant.SAP_INVOICE_STATE_UNREVOKE.equals(obj.getSfakn())).toList();
                            List<String> writeOffIvList = new ArrayList<>();
                            if(CollUtil.isNotEmpty(hzfpList)){
                                writeOffIvList = new ArrayList<>(hzfpList.stream().map(MdmSapInvoiceHead::getVbeln).distinct().toList());
                                List<String> writeOffedList = hzfpList.stream().map(MdmSapInvoiceHead::getSfakn).distinct().toList();
                                if(CollUtil.isNotEmpty(writeOffedList)){
                                    writeOffIvList.addAll(writeOffedList);
                                }
                            }
                            //排除冲销的发票
                            List<String> finalWriteOffIvList = writeOffIvList;
                            invoiceHeadList = invoiceHeadList.stream().filter(obj -> !finalWriteOffIvList.contains(obj.getVbeln())).toList();
                            if (CollUtil.isNotEmpty(invoiceHeadList)) {
                                //获取系统发票行项目
                                List<String> vbelnList = invoiceHeadList.stream().map(MdmSapInvoiceHead::getVbeln).toList();
                                R<List<MdmSapInvoiceItem>> ivItemResult = remoteMdmSapInvoiceService.getSapInvoiceItemListByVbelnList(vbelnList, SecurityConstants.INNER);
                                if(HttpStatus.SUCCESS == ivItemResult.getCode()){
                                    invoiceItemList = CollUtil.isNotEmpty(ivItemResult.getData()) ? ivItemResult.getData() : new ArrayList<>();
                                    //ZDF系统发票信息
                                    zdfInvoiceItemMap = invoiceItemList.stream()
                                            .collect(Collectors.groupingBy(
                                                    obj -> obj.getVgbel() + AcrcConstant.STR_CONNECTOR + obj.getVgpos()));

                                    invoiceItemList = invoiceItemList.stream().filter(
                                            invoiceItem -> finalDelvoItemList.stream()
                                                    .map(MdmSapDelvoItem::getVbeln).toList()
                                                    .contains(invoiceItem.getVgbel())
                                                    && finalDelvoItemList.stream()
                                                    .map(MdmSapDelvoItem::getPosnr).toList()
                                                    .contains(invoiceItem.getVgpos())).toList();
                                    if (CollUtil.isNotEmpty(invoiceItemList)) {
                                        List<MdmSapInvoiceItem> finalInvoiceItemList = invoiceItemList;
                                        //获取系统发票行项目文本
                                        invoiceHeadList = invoiceHeadList.stream().filter(
                                                invoiceHead -> finalInvoiceItemList.stream()
                                                        .map(MdmSapInvoiceItem::getInvoice).toList()
                                                        .contains(invoiceHead.getVbeln())
                                        ).toList();
                                    }
                                }
                                // #4968 我司数据从销售订单取值的变为从系统发票取值
                                R<List<MdmSapInvoiceCond>> ivCondResult = remoteMdmSapInvoiceService.getSapInvoiceCondDataByVbelnList(vbelnList, SecurityConstants.INNER);
                                if(HttpStatus.SUCCESS == ivItemResult.getCode()){
                                    invoiceCondList.addAll(ivCondResult.getData());
                                }
                            }
                        }
                    }

                    //查询虚拟销售组织信息
                    CompletableFuture<Map<String, List<MdmSapXkorg>>> xkorgFuture = CompletableFuture.supplyAsync(() ->
                            BatchFormUtils.getALLSapXkorg(), acrcTaskExecutor);

                    //提单信息
                    delvoHeadList = delvoHeadFuture.join();
                    delvoHeadTxtList = delvoHeadTxtFuture.join();
                    delvoHeadTxtDetailList = delvoHeadTxtDetailFuture.join();
                    delvoItemList = delvoItemFuture.join();
                    delvoItemTxtList = delvoItemTxtFuture.join();
                    delvoPartList = delvoPartFuture.join();
                    //销售订单信息
                    soHeadList = soHeadFuture.join();
                    soItemList = soItemFuture.join();
                    soItemCondList = soItemCondFuture.join();
                    //虚拟销售组织信息
                    Map<String, List<MdmSapXkorg>> xkorgMap = xkorgFuture.join();

                    //过滤提单行项目
                    if(CollUtil.isNotEmpty(delvoItemList)){
                        Map<String, MdmSapDelvoItem> bolItemMap = acctDelvoList.stream()
                                .collect(Collectors.toMap(
                                        item -> item.getVbeln() + AcrcConstant.STR_CONNECTOR + item.getPosnr(),
                                        item -> item,
                                        (existing, replacement) -> existing
                                ));
                        delvoItemList = delvoItemList.stream().filter(
                                obj -> bolItemMap.containsKey(obj.getVbeln() + AcrcConstant.STR_CONNECTOR + obj.getPosnr())).toList();
                    }

                    /*
                     * 拼接成AcrcFormSapData,以提单行项目为基准,left join销售订单、系统发票等
                     * 一个提单行项目对应一个销售订单行项目，反之，一个销售订单行项目对应多个提单行项目；
                     * 一个提单行项目对应多个系统发票行项目，反之，一个系统发票行项目对应一个提单行项目；
                     */
                    //折后金额（含税）需要乘-1的发票类型后两位字典码
                    if(CollUtil.isNotEmpty(delvoItemList)){
                        List<MasterData> negFlagList = acrcMdmService.loadDictData(AcrcConstant.NEG_NUM_FLAG);
                        List<String> matnrList = delvoItemList.stream().map(
                                MdmSapDelvoItem::getMatnr).filter(StringUtils::isNotEmpty).distinct().toList();
                        Map<String, String> packUnitMap = BatchFormUtils.getMatnrPackUnit(matnrList);
                        Map<String, List<MdmSapMaterialUnit>> matUnitMap = BatchFormUtils.getMatUnitMap(matnrList);
                        for (MdmSapDelvoItem delvoItem : delvoItemList) {
                            AcrcFormSapData sapData = null;
                            String delvoNo = delvoItem.getVbeln();
                            String delvoItemNo = delvoItem.getPosnr();
                            String soNo = delvoItem.getVgbel();
                            String soItemNo = delvoItem.getVgpos();
                            //获取对应的同发票信息
                            boolean hasInvoice = false;
                            MdmSapInvoiceItem ivItem = new MdmSapInvoiceItem();
                            if (CollUtil.isNotEmpty(invoiceItemList)) {
                                List<MdmSapInvoiceItem> tmpList = invoiceItemList.stream().filter(
                                        obj -> StringUtils.equals(delvoNo, obj.getVgbel())
                                                && StringUtils.equals(delvoItemNo, obj.getVgpos())).toList();
                                if (CollUtil.isNotEmpty(tmpList)) {
                                    hasInvoice = true;
                                    ivItem = tmpList.getFirst();
                                }
                            }
                            SapDataConvertVO sapDataConvertVO = new SapDataConvertVO();
                            sapDataConvertVO.setRuleForm(ruleForm);
                            sapDataConvertVO.setNegFlagList(negFlagList);
                            sapDataConvertVO.setInvoiceHeadList(invoiceHeadList);
                            sapDataConvertVO.setInvoiceItem(ivItem);
                            // #4968 我司数据从销售订单取值的变为从系统发票取值
                            sapDataConvertVO.setInvoiceCondList(invoiceCondList);
                            sapDataConvertVO.setDelvoItem(delvoItem);
                            sapDataConvertVO.setSoHeadList(soHeadList);
                            sapDataConvertVO.setSoItemList(soItemList);
                            sapDataConvertVO.setSoItemCondList(soItemCondList);
                            sapDataConvertVO.setDelvoHeadList(delvoHeadList);
                            sapDataConvertVO.setDelvoHeadTxtList(delvoHeadTxtList);
                            sapDataConvertVO.setDelvoHeadTxtDetailList(delvoHeadTxtDetailList);
                            sapDataConvertVO.setDelvoItemTxtList(delvoItemTxtList);
                            sapDataConvertVO.setDelvoPartList(delvoPartList);
                            sapDataConvertVO.setZdfToItemMap(zdfToItemMap);
                            sapDataConvertVO.setZdfInvoiceItemMap(zdfInvoiceItemMap);
                            sapDataConvertVO.setXkorgMap(xkorgMap);
                            sapDataConvertVO.setGsType(gsType);
                            sapDataConvertVO.setPackUnitMap(packUnitMap);
                            sapDataConvertVO.setMatUnitMap(matUnitMap);
                            BatchFormUtils.setSapData(list, hasInvoice, sapDataConvertVO);
                        }
                    }
                }
            }

            //对PGI日期过滤，批量发起的盘盈亏数据不受PGI日期限制,调整单及参照的退货也不受pgi日期限制
            if(CollUtil.isNotEmpty(list) && 1 == judgePgiDate && ObjectUtil.isNotEmpty(pgiDate)){
                Map<String, String> inventoryMap = BatchFormUtils.getLastMonthInventory();
                list = list.stream().filter(obj -> !obj.getPgiDate().after(pgiDate)
                        || inventoryMap.containsKey(obj.getBolNo()+AcrcConstant.STR_CONNECTOR+obj.getBolItemNo())
                        //调整单不限制pgi日期
                        || BatchFormUtils.isZdfDelvo(obj.getOrderType())
                        //参照退货不限制pgi日期
                        || BatchFormUtils.isSalesReturnSo(obj.getOrderType())).toList();
            }

            //提单有拆分的情况，需要处理，只保留拆分行
            list = BatchFormUtils.handleSapDelvoSplit(list);
        } catch (Exception e){
            log.error("查询SAP基础信息失败,详细信息{}", e.toString());
            throw e;
        }
        return list;
    }

    @Slave
    @Override
    public List<AcrcFormSapData> querySapDataByHead(AcrcFormBatchHead head) {
        return acrcFormSapDataMapper.querySapDataByHead(head);
    }

    @Slave
    @Override
    public List<AcrcFormSapData> querySapBasisDataByBatch(AcrcFormBatchHead batchHead, List<AcrcFormSapData> batchSapList) {
        //查询我司数据对应的最新的基础数据信息，用于更新对账批次我司数据
        List<AcrcFormSapData> list = new ArrayList<>();
        try {
            String vkorg = batchHead.getSalesOrg();
            String kunnr = batchHead.getCust();

            // 获取公司性质，判断是否退货，是否调整提单用
            int gsType = BatchFormUtils.getGsTypeByVkorg(vkorg);
            // 提单号
            List<String> bolList = new ArrayList<>(batchSapList.stream().map(AcrcFormSapData::getBolNo).distinct().toList());
            List<String> zdfBolNoList = batchSapList.stream().map(AcrcFormSapData::getZdfBolNo).filter(StringUtils::isNotEmpty).distinct().toList();
            if(CollUtil.isNotEmpty(zdfBolNoList)){
                bolList.addAll(zdfBolNoList);
            }
            // 获取对账规则
            AcrcRuleForm ruleForm = BatchFormUtils.getBatchRule(batchHead.getBatchNo(), batchHead);
            //根据提单、订单、系统发票idoc拼接sap待对账基础数据
            List<MdmSapDelvoHead> delvoHeadList = new ArrayList<>();
            List<MdmSapDelvoHeadTxt> delvoHeadTxtList = new ArrayList<>();
            List<MdmSapDelvoHeadTxtDetail> delvoHeadTxtDetailList = new ArrayList<>();
            List<MdmSapDelvoItem> delvoItemList = new ArrayList<>();
            List<MdmSapDelvoItemTxt> delvoItemTxtList = new ArrayList<>();
            List<MdmSapDelvoPart> delvoPartList = new ArrayList<>();
            //销售订单信息
            List<MdmSapSoHead> soHeadList = new ArrayList<>();
            List<MdmSapSoItem> soItemList = new ArrayList<>();
            List<MdmSapSoItemCond> soItemCondList = new ArrayList<>();
            //系统发票信息
            List<MdmSapInvoiceHead> invoiceHeadList = new ArrayList<>();
            List<MdmSapInvoiceItem> invoiceItemList = new ArrayList<>();
            // #4968 我司数据从销售订单取值的变为从系统发票取值
            List<MdmSapInvoiceCond> invoiceCondList = new ArrayList<>();
            //获取ZDF信息用
            Map<String, List<MdmSapDelvoItem>> zdfToItemMap = new HashMap<>();
            Map<String, List<MdmSapInvoiceItem>> zdfInvoiceItemMap = new HashMap<>();

            // 根据销售组织、客户、事业部查询待对账提单信息，并以此为基础查询提单，订单，发票信息
            R<List<MdmSapDelvoItem>> result = remoteMdmSapDelvoService.getSapDelvoItemByVbelnList(bolList, SecurityConstants.INNER);
            if(HttpStatus.SUCCESS == result.getCode()){
                List<MdmSapDelvoItem> acctDelvoList = result.getData();
                if(CollUtil.isNotEmpty(acctDelvoList)){
                    //待对账提单号list
                    List<String> bolNoList = acctDelvoList.stream().map(MdmSapDelvoItem::getVbeln).distinct().toList();
                    //待对账销售订单list
                    List<String> salesOrderList = acctDelvoList.stream().map(MdmSapDelvoItem::getVgbel).distinct().toList();
                    //1 查询提单信息
                    //1.1 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoHead>> delvoHeadFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoHeadByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //1.2 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoHeadTxt>> delvoHeadTxtFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoHeadTxtByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //1.3 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoHeadTxtDetail>> delvoHeadTxtDetailFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoHeadTxtDetailByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                    //1.4 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoItem>> delvoItemFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoItemByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                    //1.5 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoItemTxt>> delvoItemTxtFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoItemTxtByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //1.6 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoPart>> delvoPartFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoPartByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                    //2 查询销售订单信息
                    //2.1 查询销售订单抬头信息
                    CompletableFuture<List<MdmSapSoHead>> soHeadFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapSoService.getSapDelvoHeadByVbelnList(salesOrderList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //2.2 查询销售订单行项目信息
                    CompletableFuture<List<MdmSapSoItem>> soItemFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapSoService.getSapSoItemByList(salesOrderList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //2.3 获取销售订单定价信息
                    CompletableFuture<List<MdmSapSoItemCond>> soItemCondFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapSoService.getSapSoItemCondByVbelnList(salesOrderList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                    //3.0查询系统发票信息
                    MdmSapInvoiceHead ivHeadFilter = new MdmSapInvoiceHead();
                    ivHeadFilter.setVkorg(vkorg);
                    ivHeadFilter.setKunag(kunnr);
                    R<List<MdmSapInvoiceHead>> ivHeadResult = remoteMdmSapInvoiceService.getSapInvoiceHead(ivHeadFilter, SecurityConstants.INNER);
                    if(HttpStatus.SUCCESS == ivHeadResult.getCode()){
                        invoiceHeadList = ivHeadResult.getData();
                        if (CollUtil.isNotEmpty(invoiceHeadList)) {
                            List<MdmSapDelvoItem> finalDelvoItemList = acctDelvoList;
                            //获取冲销的红字系统发票，后面需要排除
                            List<MdmSapInvoiceHead> hzfpList = invoiceHeadList.stream().filter(obj -> StringUtils.isNotEmpty(obj.getSfakn())
                                    && !AcrcConstant.SAP_INVOICE_STATE_UNREVOKE.equals(obj.getSfakn())).toList();
                            List<String> writeOffIvList = new ArrayList<>();
                            if(CollUtil.isNotEmpty(hzfpList)){
                                writeOffIvList = new ArrayList<>(hzfpList.stream().map(MdmSapInvoiceHead::getVbeln).distinct().toList());
                                List<String> writeOffedList = hzfpList.stream().map(MdmSapInvoiceHead::getSfakn).distinct().toList();
                                if(CollUtil.isNotEmpty(writeOffedList)){
                                    writeOffIvList.addAll(writeOffedList);
                                }
                            }
                            //排除冲销的发票
                            List<String> finalWriteOffIvList = writeOffIvList;
                            invoiceHeadList = invoiceHeadList.stream().filter(obj -> !finalWriteOffIvList.contains(obj.getVbeln())).toList();
                            if (CollUtil.isNotEmpty(invoiceHeadList)) {
                                //获取系统发票行项目
                                List<String> vbelnList = invoiceHeadList.stream().map(MdmSapInvoiceHead::getVbeln).toList();
                                R<List<MdmSapInvoiceItem>> ivItemResult = remoteMdmSapInvoiceService.getSapInvoiceItemListByVbelnList(vbelnList, SecurityConstants.INNER);
                                if(HttpStatus.SUCCESS == ivItemResult.getCode()){
                                    invoiceItemList = CollUtil.isNotEmpty(ivItemResult.getData()) ? ivItemResult.getData() : new ArrayList<>();
                                    zdfInvoiceItemMap = invoiceItemList.stream()
                                            .collect(Collectors.groupingBy(
                                                    obj -> obj.getVgbel() + AcrcConstant.STR_CONNECTOR + obj.getVgpos()));

                                    invoiceItemList = invoiceItemList.stream().filter(
                                            invoiceItem -> finalDelvoItemList.stream()
                                                    .map(MdmSapDelvoItem::getVbeln).toList()
                                                    .contains(invoiceItem.getVgbel())
                                                    && finalDelvoItemList.stream()
                                                    .map(MdmSapDelvoItem::getPosnr).toList()
                                                    .contains(invoiceItem.getVgpos())).toList();
                                    if (CollUtil.isNotEmpty(invoiceItemList)) {
                                        List<MdmSapInvoiceItem> finalInvoiceItemList = invoiceItemList;
                                        //获取系统发票行项目文本
                                        invoiceHeadList = invoiceHeadList.stream().filter(
                                                invoiceHead -> finalInvoiceItemList.stream()
                                                        .map(MdmSapInvoiceItem::getInvoice).toList()
                                                        .contains(invoiceHead.getVbeln())
                                        ).toList();
                                    }
                                }
                            }
                        }
                    }

                    //查询虚拟销售组织信息
                    CompletableFuture<Map<String, List<MdmSapXkorg>>> xkorgFuture = CompletableFuture.supplyAsync(BatchFormUtils::getALLSapXkorg, acrcTaskExecutor);

                    //提单信息
                    delvoHeadList = delvoHeadFuture.join();
                    delvoHeadTxtList = delvoHeadTxtFuture.join();
                    delvoHeadTxtDetailList = delvoHeadTxtDetailFuture.join();
                    delvoItemList = delvoItemFuture.join();
                    delvoItemTxtList = delvoItemTxtFuture.join();
                    delvoPartList = delvoPartFuture.join();
                    //销售订单信息
                    soHeadList = soHeadFuture.join();
                    soItemList = soItemFuture.join();
                    soItemCondList = soItemCondFuture.join();
                    //虚拟销售组织信息
                    Map<String, List<MdmSapXkorg>> xkorgMap = xkorgFuture.join();

                    //过滤提单行项目
                    if(CollUtil.isNotEmpty(delvoItemList)){
                        Map<String, MdmSapDelvoItem> bolItemMap = acctDelvoList.stream()
                                .collect(Collectors.toMap(
                                        item -> item.getVbeln() + AcrcConstant.STR_CONNECTOR + item.getPosnr(),
                                        item -> item,
                                        (existing, replacement) -> existing
                                ));
                        delvoItemList = delvoItemList.stream().filter(
                                obj -> bolItemMap.containsKey(obj.getVbeln() + AcrcConstant.STR_CONNECTOR + obj.getPosnr())).toList();
                    }

                    /*
                     * 拼接成AcrcFormSapData,以提单行项目为基准,left join销售订单、系统发票等
                     * 一个提单行项目对应一个销售订单行项目，反之，一个销售订单行项目对应多个提单行项目；
                     * 一个提单行项目对应多个系统发票行项目，反之，一个系统发票行项目对应一个提单行项目；
                     */
                    //折后金额（含税）需要乘-1的发票类型后两位字典码
                    if (CollUtil.isNotEmpty(delvoItemList)) {
                        List<MasterData> negFlagList = acrcMdmService.loadDictData(AcrcConstant.NEG_NUM_FLAG);
                        List<String> matnrList = delvoItemList.stream().map(
                                MdmSapDelvoItem::getMatnr).filter(StringUtils::isNotEmpty).distinct().toList();
                        Map<String, String> packUnitMap = BatchFormUtils.getMatnrPackUnit(matnrList);
                        Map<String, List<MdmSapMaterialUnit>> matUnitMap = BatchFormUtils.getMatUnitMap(matnrList);
                        for (MdmSapDelvoItem delvoItem : delvoItemList) {
                            AcrcFormSapData sapData = null;
                            String delvoNo = delvoItem.getVbeln();
                            String delvoItemNo = delvoItem.getPosnr();
                            String soNo = delvoItem.getVgbel();
                            String soItemNo = delvoItem.getVgpos();
                            //获取对应的同发票信息
                            boolean hasInvoice = false;
                            MdmSapInvoiceItem ivItem = new MdmSapInvoiceItem();
                            if (CollUtil.isNotEmpty(invoiceItemList)) {
                                List<MdmSapInvoiceItem> tmpList = invoiceItemList.stream().filter(
                                        obj -> StringUtils.equals(delvoNo, obj.getVgbel())
                                                && StringUtils.equals(delvoItemNo, obj.getVgpos())).toList();
                                if (CollUtil.isNotEmpty(tmpList)) {
                                    hasInvoice = true;
                                    ivItem = tmpList.getFirst();
                                }
                            }
                            SapDataConvertVO sapDataConvertVO = new SapDataConvertVO();
                            sapDataConvertVO.setRuleForm(ruleForm);
                            sapDataConvertVO.setNegFlagList(negFlagList);
                            sapDataConvertVO.setInvoiceHeadList(invoiceHeadList);
                            sapDataConvertVO.setInvoiceItem(ivItem);
                            // #4968 我司数据从销售订单取值的变为从系统发票取值
                            sapDataConvertVO.setInvoiceCondList(invoiceCondList);
                            sapDataConvertVO.setDelvoItem(delvoItem);
                            sapDataConvertVO.setSoHeadList(soHeadList);
                            sapDataConvertVO.setSoItemList(soItemList);
                            sapDataConvertVO.setSoItemCondList(soItemCondList);
                            sapDataConvertVO.setDelvoHeadList(delvoHeadList);
                            sapDataConvertVO.setDelvoHeadTxtList(delvoHeadTxtList);
                            sapDataConvertVO.setDelvoHeadTxtDetailList(delvoHeadTxtDetailList);
                            sapDataConvertVO.setDelvoItemTxtList(delvoItemTxtList);
                            sapDataConvertVO.setDelvoPartList(delvoPartList);
                            sapDataConvertVO.setZdfToItemMap(zdfToItemMap);
                            sapDataConvertVO.setZdfInvoiceItemMap(zdfInvoiceItemMap);
                            sapDataConvertVO.setXkorgMap(xkorgMap);
                            sapDataConvertVO.setGsType(gsType);
                            sapDataConvertVO.setPackUnitMap(packUnitMap);
                            sapDataConvertVO.setMatUnitMap(matUnitMap);
                            BatchFormUtils.setSapData(list, hasInvoice, sapDataConvertVO);
                        }
                    }
                }
            }

            //提单有拆分的情况，需要处理，只保留拆分行
            list = BatchFormUtils.handleSapDelvoSplit(list);

            if(CollUtil.isNotEmpty(list)){
                BaseBatchVO filter = new BaseBatchVO();
                filter.setBatchNo(batchHead.getBatchNo());
                filter.setSalesOrg(batchHead.getSalesOrg());
                filter.setCust(batchHead.getCust());
                filter.setBu(batchHead.getBu());
                list = BatchFormUtils.convertMatUnit(filter, list, false);
            }

        } catch (Exception e){
            log.error("查询对账批次SAP基础信息失败,详细信息{}", e.toString());
            throw e;
        }
        return list;
    }

    @Override
    public int deleteSingleSapData(String batchNo) {
        return acrcFormSapDataMapper.deleteSingleSapData(batchNo);
    }

    @Override
    public List<AcrcFormSapData> querySingleSapData(String batchNo) {
        return acrcFormSapDataMapper.querySingleSapData(batchNo);
    }

    @Override
    public int coverSapData(List<AcrcFormSapData> list) {
        return acrcFormSapDataMapper.coverSapData(list);
    }

    @Override
    public List<AcrcFormSapData> querySapBasisDataByDelvoInfo(String batchNo, String salesOrg, String cust, String bu, List<String> bolList) {
        //查询我司数据对应的最新的基础数据信息，用于更新对账批次我司数据
        List<AcrcFormSapData> list = new ArrayList<>();
        try {
            // 获取公司性质，判断是否退货，是否调整提单用
            int gsType = BatchFormUtils.getGsTypeByVkorg(salesOrg);

            // 获取对账规则
            AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(salesOrg, bu, cust);
            //根据提单、订单、系统发票idoc拼接sap待对账基础数据
            List<MdmSapDelvoHead> delvoHeadList = new ArrayList<>();
            List<MdmSapDelvoHeadTxt> delvoHeadTxtList = new ArrayList<>();
            List<MdmSapDelvoHeadTxtDetail> delvoHeadTxtDetailList = new ArrayList<>();
            List<MdmSapDelvoItem> delvoItemList = new ArrayList<>();
            List<MdmSapDelvoItemTxt> delvoItemTxtList = new ArrayList<>();
            List<MdmSapDelvoPart> delvoPartList = new ArrayList<>();
            //销售订单信息
            List<MdmSapSoHead> soHeadList = new ArrayList<>();
            List<MdmSapSoItem> soItemList = new ArrayList<>();
            List<MdmSapSoItemCond> soItemCondList = new ArrayList<>();
            //系统发票信息
            List<MdmSapInvoiceHead> invoiceHeadList = new ArrayList<>();
            List<MdmSapInvoiceItem> invoiceItemList = new ArrayList<>();
            // #4968 我司数据从销售订单取值的变为从系统发票取值
            List<MdmSapInvoiceCond> invoiceCondList = new ArrayList<>();
            //获取ZDF信息用
            Map<String, List<MdmSapDelvoItem>> zdfToItemMap = new HashMap<>();
            Map<String, List<MdmSapInvoiceItem>> zdfInvoiceItemMap = new HashMap<>();

            // 根据销售组织、客户、事业部查询待对账提单信息，并以此为基础查询提单，订单，发票信息
            R<List<MdmSapDelvoItem>> result = remoteMdmSapDelvoService.getSapDelvoItemByVbelnList(bolList, SecurityConstants.INNER);
            if(HttpStatus.SUCCESS == result.getCode()){
                List<MdmSapDelvoItem> acctDelvoList = result.getData();
                if(CollUtil.isNotEmpty(acctDelvoList)){
                    //待对账提单号list
                    List<String> bolNoList = acctDelvoList.stream().map(MdmSapDelvoItem::getVbeln).distinct().toList();
                    //待对账销售订单list
                    List<String> salesOrderList = acctDelvoList.stream().map(MdmSapDelvoItem::getVgbel).distinct().toList();
                    //1 查询提单信息
                    //1.1 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoHead>> delvoHeadFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoHeadByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //1.2 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoHeadTxt>> delvoHeadTxtFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoHeadTxtByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //1.3 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoHeadTxtDetail>> delvoHeadTxtDetailFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoHeadTxtDetailByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                    //1.4 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoItem>> delvoItemFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoItemByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                    //1.5 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoItemTxt>> delvoItemTxtFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoItemTxtByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //1.6 根据提单号查询提单抬头信息
                    CompletableFuture<List<MdmSapDelvoPart>> delvoPartFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapDelvoService.getSapDelvoPartByVbelnList(bolNoList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                    //2 查询销售订单信息
                    //2.1 查询销售订单抬头信息
                    CompletableFuture<List<MdmSapSoHead>> soHeadFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapSoService.getSapDelvoHeadByVbelnList(salesOrderList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //2.2 查询销售订单行项目信息
                    CompletableFuture<List<MdmSapSoItem>> soItemFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapSoService.getSapSoItemByList(salesOrderList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                    //2.3 获取销售订单定价信息
                    CompletableFuture<List<MdmSapSoItemCond>> soItemCondFuture = CompletableFuture.supplyAsync(() ->
                            Optional.ofNullable(
                                            remoteMdmSapSoService.getSapSoItemCondByVbelnList(salesOrderList, SecurityConstants.INNER))
                                    .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                    //3.0查询系统发票信息
                    MdmSapInvoiceHead ivHeadFilter = new MdmSapInvoiceHead();
                    ivHeadFilter.setVkorg(salesOrg);
                    ivHeadFilter.setKunag(cust);
                    R<List<MdmSapInvoiceHead>> ivHeadResult = remoteMdmSapInvoiceService.getSapInvoiceHead(ivHeadFilter, SecurityConstants.INNER);
                    if(HttpStatus.SUCCESS == ivHeadResult.getCode()){
                        invoiceHeadList = ivHeadResult.getData();
                        if (CollUtil.isNotEmpty(invoiceHeadList)) {
                            List<MdmSapDelvoItem> finalDelvoItemList = acctDelvoList;
                            //获取冲销的红字系统发票，后面需要排除
                            List<MdmSapInvoiceHead> hzfpList = invoiceHeadList.stream().filter(obj -> StringUtils.isNotEmpty(obj.getSfakn())
                                    && !AcrcConstant.SAP_INVOICE_STATE_UNREVOKE.equals(obj.getSfakn())).toList();
                            List<String> writeOffIvList = new ArrayList<>();
                            if(CollUtil.isNotEmpty(hzfpList)){
                                writeOffIvList = new ArrayList<>(hzfpList.stream().map(MdmSapInvoiceHead::getVbeln).distinct().toList());
                                List<String> writeOffedList = hzfpList.stream().map(MdmSapInvoiceHead::getSfakn).distinct().toList();
                                if(CollUtil.isNotEmpty(writeOffedList)){
                                    writeOffIvList.addAll(writeOffedList);
                                }
                            }
                            //排除冲销的发票
                            List<String> finalWriteOffIvList = writeOffIvList;
                            invoiceHeadList = invoiceHeadList.stream().filter(obj -> !finalWriteOffIvList.contains(obj.getVbeln())).toList();
                            if (CollUtil.isNotEmpty(invoiceHeadList)) {
                                //获取系统发票行项目
                                List<String> vbelnList = invoiceHeadList.stream().map(MdmSapInvoiceHead::getVbeln).toList();
                                R<List<MdmSapInvoiceItem>> ivItemResult = remoteMdmSapInvoiceService.getSapInvoiceItemListByVbelnList(vbelnList, SecurityConstants.INNER);
                                if(HttpStatus.SUCCESS == ivItemResult.getCode()){
                                    invoiceItemList = CollUtil.isNotEmpty(ivItemResult.getData()) ? ivItemResult.getData() : new ArrayList<>();
                                    //ZDF系统发票信息
                                    zdfInvoiceItemMap = invoiceItemList.stream()
                                            .collect(Collectors.groupingBy(
                                                    obj -> obj.getVgbel() + AcrcConstant.STR_CONNECTOR + obj.getVgpos()));

                                    invoiceItemList = invoiceItemList.stream().filter(
                                            invoiceItem -> finalDelvoItemList.stream()
                                                    .map(MdmSapDelvoItem::getVbeln).toList()
                                                    .contains(invoiceItem.getVgbel())
                                                    && finalDelvoItemList.stream()
                                                    .map(MdmSapDelvoItem::getPosnr).toList()
                                                    .contains(invoiceItem.getVgpos())).toList();
                                    if (CollUtil.isNotEmpty(invoiceItemList)) {
                                        List<MdmSapInvoiceItem> finalInvoiceItemList = invoiceItemList;
                                        //获取系统发票行项目文本
                                        invoiceHeadList = invoiceHeadList.stream().filter(
                                                invoiceHead -> finalInvoiceItemList.stream()
                                                        .map(MdmSapInvoiceItem::getInvoice).toList()
                                                        .contains(invoiceHead.getVbeln())
                                        ).toList();
                                    }
                                }
                                // #4968 我司数据从销售订单取值的变为从系统发票取值
                                R<List<MdmSapInvoiceCond>> ivCondResult = remoteMdmSapInvoiceService.getSapInvoiceCondDataByVbelnList(vbelnList, SecurityConstants.INNER);
                                if(HttpStatus.SUCCESS == ivItemResult.getCode()){
                                    invoiceCondList.addAll(ivCondResult.getData());
                                }
                            }
                        }
                    }

                    //查询虚拟销售组织信息
                    CompletableFuture<Map<String, List<MdmSapXkorg>>> xkorgFuture = CompletableFuture.supplyAsync(BatchFormUtils::getALLSapXkorg, acrcTaskExecutor);

                    //提单信息
                    delvoHeadList = delvoHeadFuture.join();
                    delvoHeadTxtList = delvoHeadTxtFuture.join();
                    delvoHeadTxtDetailList = delvoHeadTxtDetailFuture.join();
                    delvoItemList = delvoItemFuture.join();
                    delvoItemTxtList = delvoItemTxtFuture.join();
                    delvoPartList = delvoPartFuture.join();
                    //销售订单信息
                    soHeadList = soHeadFuture.join();
                    soItemList = soItemFuture.join();
                    soItemCondList = soItemCondFuture.join();
                    //虚拟销售组织信息
                    Map<String, List<MdmSapXkorg>> xkorgMap = xkorgFuture.join();

                    //过滤提单行项目
                    if(CollUtil.isNotEmpty(delvoItemList)){
                        Map<String, MdmSapDelvoItem> bolItemMap = acctDelvoList.stream()
                                .collect(Collectors.toMap(
                                        item -> item.getVbeln() + AcrcConstant.STR_CONNECTOR + item.getPosnr(),
                                        item -> item,
                                        (existing, replacement) -> existing
                                ));
                        delvoItemList = delvoItemList.stream().filter(
                                obj -> bolItemMap.containsKey(obj.getVbeln() + AcrcConstant.STR_CONNECTOR + obj.getPosnr())).toList();
                    }

                    /*
                     * 拼接成AcrcFormSapData,以提单行项目为基准,left join销售订单、系统发票等
                     * 一个提单行项目对应一个销售订单行项目，反之，一个销售订单行项目对应多个提单行项目；
                     * 一个提单行项目对应多个系统发票行项目，反之，一个系统发票行项目对应一个提单行项目；
                     */
                    //折后金额（含税）需要乘-1的发票类型后两位字典码
                    if (CollUtil.isNotEmpty(delvoItemList)) {
                        List<MasterData> negFlagList = acrcMdmService.loadDictData(AcrcConstant.NEG_NUM_FLAG);
                        List<String> matnrList = delvoItemList.stream().map(
                                MdmSapDelvoItem::getMatnr).filter(StringUtils::isNotEmpty).distinct().toList();
                        Map<String, String> packUnitMap = BatchFormUtils.getMatnrPackUnit(matnrList);
                        Map<String, List<MdmSapMaterialUnit>> matUnitMap = BatchFormUtils.getMatUnitMap(matnrList);
                        for (MdmSapDelvoItem delvoItem : delvoItemList) {
                            AcrcFormSapData sapData = null;
                            String delvoNo = delvoItem.getVbeln();
                            String delvoItemNo = delvoItem.getPosnr();
                            String soNo = delvoItem.getVgbel();
                            String soItemNo = delvoItem.getVgpos();
                            //获取对应的同发票信息
                            boolean hasInvoice = false;
                            MdmSapInvoiceItem ivItem = new MdmSapInvoiceItem();
                            if (CollUtil.isNotEmpty(invoiceItemList)) {
                                List<MdmSapInvoiceItem> tmpList = invoiceItemList.stream().filter(
                                        obj -> StringUtils.equals(delvoNo, obj.getVgbel())
                                                && StringUtils.equals(delvoItemNo, obj.getVgpos())).toList();
                                if (CollUtil.isNotEmpty(tmpList)) {
                                    hasInvoice = true;
                                    ivItem = tmpList.getFirst();
                                }
                            }
                            SapDataConvertVO sapDataConvertVO = new SapDataConvertVO();
                            sapDataConvertVO.setRuleForm(ruleForm);
                            sapDataConvertVO.setNegFlagList(negFlagList);
                            sapDataConvertVO.setInvoiceHeadList(invoiceHeadList);
                            sapDataConvertVO.setInvoiceItem(ivItem);
                            // #4968 我司数据从销售订单取值的变为从系统发票取值
                            sapDataConvertVO.setInvoiceCondList(invoiceCondList);
                            sapDataConvertVO.setDelvoItem(delvoItem);
                            sapDataConvertVO.setSoHeadList(soHeadList);
                            sapDataConvertVO.setSoItemList(soItemList);
                            sapDataConvertVO.setSoItemCondList(soItemCondList);
                            sapDataConvertVO.setDelvoHeadList(delvoHeadList);
                            sapDataConvertVO.setDelvoHeadTxtList(delvoHeadTxtList);
                            sapDataConvertVO.setDelvoHeadTxtDetailList(delvoHeadTxtDetailList);
                            sapDataConvertVO.setDelvoItemTxtList(delvoItemTxtList);
                            sapDataConvertVO.setDelvoPartList(delvoPartList);
                            sapDataConvertVO.setZdfToItemMap(zdfToItemMap);
                            sapDataConvertVO.setZdfInvoiceItemMap(zdfInvoiceItemMap);
                            sapDataConvertVO.setXkorgMap(xkorgMap);
                            sapDataConvertVO.setGsType(gsType);
                            sapDataConvertVO.setPackUnitMap(packUnitMap);
                            sapDataConvertVO.setMatUnitMap(matUnitMap);
                            BatchFormUtils.setSapData(list, hasInvoice, sapDataConvertVO);
                        }
                    }
                }
            }

            //提单有拆分的情况，需要处理，只保留拆分行
            list = BatchFormUtils.handleSapDelvoSplit(list);

            if(CollUtil.isNotEmpty(list)){
                BaseBatchVO filter = new BaseBatchVO();
                filter.setBatchNo(batchNo);
                filter.setSalesOrg(salesOrg);
                filter.setCust(cust);
                filter.setBu(bu);
                list = BatchFormUtils.convertMatUnit(filter, list, false);
            }

        } catch (Exception e){
            log.error("查询提单对应SAP基础信息失败,详细信息{}", e.toString());
            throw e;
        }
        return list;
    }

    @Slave
    @Override
    public List<MdmSapDelvoItem> queryAcctDelvoInfo(BaseBatchVO filter) {
        // 根据销售组织、客户、事业部查询待对账提单信息，并以此为基础查询提单，订单，发票信息
        String vkorg = filter.getSalesOrg();
        String kunnr = filter.getCust();
        String bu = filter.getBu();
        String bukrs = filter.getBukrs();
        String isAllowDirectInvoice = filter.getIsAllowDirectInvoice();
        R<List<MdmSapDelvoItem>> result = remoteMdmSapDelvoService.queryAcctDelvo(vkorg, kunnr, bukrs, bu, isAllowDirectInvoice, SecurityConstants.INNER);
        if(HttpStatus.SUCCESS == result.getCode()){
            return result.getData();
        }
        return null;
    }

    @Override
    public List<AcrcFormSapData> querySapDataByLot(BaseBatchVO filter, List<MdmSapDelvoItem> acctDelvoList) throws Exception {
        List<AcrcFormSapData> list = new ArrayList<>();
        try {
            String vkorg = filter.getSalesOrg();
            String kunnr = filter.getCust();
            String bu = filter.getBu();
            String bukrs = filter.getBukrs();
            int judgePgiDate = filter.getJudgePgiDate();
            //获取公司性质，判断是否退货，是否调整提单用
            int gsType = BatchFormUtils.getGsTypeByVkorg(vkorg);
            //如果销售组织为空，则重新获取
            if(StringUtils.isEmpty(bukrs)){
                bukrs = BatchFormUtils.getBukrsByVkorg(vkorg);
            }

            //根据提单、订单、系统发票idoc拼接sap待对账基础数据
            List<MdmSapDelvoHead> delvoHeadList = new ArrayList<>();
            List<MdmSapDelvoHeadTxt> delvoHeadTxtList = new ArrayList<>();
            List<MdmSapDelvoHeadTxtDetail> delvoHeadTxtDetailList = new ArrayList<>();
            List<MdmSapDelvoItem> delvoItemList = new ArrayList<>();
            List<MdmSapDelvoItemTxt> delvoItemTxtList = new ArrayList<>();
            List<MdmSapDelvoPart> delvoPartList = new ArrayList<>();
            //销售订单信息
            List<MdmSapSoHead> soHeadList = new ArrayList<>();
            List<MdmSapSoItem> soItemList = new ArrayList<>();
            List<MdmSapSoItemCond> soItemCondList = new ArrayList<>();
            //系统发票信息
            List<MdmSapInvoiceHead> invoiceHeadList = new ArrayList<>();
            List<MdmSapInvoiceItem> invoiceItemList = new ArrayList<>();
            // #4968 我司数据从销售订单取值的变为从系统发票取值
            List<MdmSapInvoiceCond> invoiceCondList = new ArrayList<>();
            //获取ZDF信息用
            Map<String, List<MdmSapDelvoItem>> zdfToItemMap = new HashMap<>();
            Map<String, List<MdmSapInvoiceItem>> zdfInvoiceItemMap = new HashMap<>();

            //查询对账规则
            AcrcRuleForm ruleForm = Optional.ofNullable(acrcFormRuleService.queryRuleFormByBusKey(vkorg, bu, kunnr))
                    .orElse(new AcrcRuleForm());
            //获取pgi日期
            Date pgiDate = BatchFormUtils.getPgiDate(judgePgiDate, ruleForm.getPgiDay(), filter.getBatchNo());

            // 根据销售组织、客户、事业部查询待对账提单信息，并以此为基础查询提单，订单，发票信息
            if(CollUtil.isNotEmpty(acctDelvoList)){
                //待对账提单号list
                List<String> bolNoList = acctDelvoList.stream().map(MdmSapDelvoItem::getVbeln).distinct().toList();
                //待对账销售订单list
                List<String> salesOrderList = acctDelvoList.stream().map(MdmSapDelvoItem::getVgbel).distinct().toList();
                //1 查询提单信息
                //1.1 根据提单号查询提单抬头信息
                CompletableFuture<List<MdmSapDelvoHead>> delvoHeadFuture = CompletableFuture.supplyAsync(() ->
                        Optional.ofNullable(
                                        remoteMdmSapDelvoService.getSapDelvoHeadByVbelnList(bolNoList, SecurityConstants.INNER))
                                .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                //1.2 根据提单号查询提单抬头信息
                CompletableFuture<List<MdmSapDelvoHeadTxt>> delvoHeadTxtFuture = CompletableFuture.supplyAsync(() ->
                        Optional.ofNullable(
                                        remoteMdmSapDelvoService.getSapDelvoHeadTxtByVbelnList(bolNoList, SecurityConstants.INNER))
                                .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                //1.3 根据提单号查询提单抬头信息
                CompletableFuture<List<MdmSapDelvoHeadTxtDetail>> delvoHeadTxtDetailFuture = CompletableFuture.supplyAsync(() ->
                        Optional.ofNullable(
                                        remoteMdmSapDelvoService.getSapDelvoHeadTxtDetailByVbelnList(bolNoList, SecurityConstants.INNER))
                                .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                //1.4 根据提单号查询提单抬头信息
                CompletableFuture<List<MdmSapDelvoItem>> delvoItemFuture = CompletableFuture.supplyAsync(() ->
                        Optional.ofNullable(
                                        remoteMdmSapDelvoService.getSapDelvoItemByVbelnList(bolNoList, SecurityConstants.INNER))
                                .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                //1.5 根据提单号查询提单抬头信息
                CompletableFuture<List<MdmSapDelvoItemTxt>> delvoItemTxtFuture = CompletableFuture.supplyAsync(() ->
                        Optional.ofNullable(
                                        remoteMdmSapDelvoService.getSapDelvoItemTxtByVbelnList(bolNoList, SecurityConstants.INNER))
                                .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                //1.6 根据提单号查询提单抬头信息
                CompletableFuture<List<MdmSapDelvoPart>> delvoPartFuture = CompletableFuture.supplyAsync(() ->
                        Optional.ofNullable(
                                        remoteMdmSapDelvoService.getSapDelvoPartByVbelnList(bolNoList, SecurityConstants.INNER))
                                .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                //2 查询销售订单信息
                //2.1 查询销售订单抬头信息
                CompletableFuture<List<MdmSapSoHead>> soHeadFuture = CompletableFuture.supplyAsync(() ->
                        Optional.ofNullable(
                                        remoteMdmSapSoService.getSapDelvoHeadByVbelnList(salesOrderList, SecurityConstants.INNER))
                                .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                //2.2 查询销售订单行项目信息
                CompletableFuture<List<MdmSapSoItem>> soItemFuture = CompletableFuture.supplyAsync(() ->
                        Optional.ofNullable(
                                        remoteMdmSapSoService.getSapSoItemByList(salesOrderList, SecurityConstants.INNER))
                                .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);
                //2.3 获取销售订单定价信息
                CompletableFuture<List<MdmSapSoItemCond>> soItemCondFuture = CompletableFuture.supplyAsync(() ->
                        Optional.ofNullable(
                                        remoteMdmSapSoService.getSapSoItemCondByVbelnList(salesOrderList, SecurityConstants.INNER))
                                .map(R::getData).orElseGet(Collections::emptyList), acrcTaskExecutor);

                //3.0查询系统发票信息
                R<List<MdmSapInvoiceHead>> ivHeadResult = remoteMdmSapInvoiceService.queryUnAcctInvoice(vkorg, kunnr, SecurityConstants.INNER);
                if(HttpStatus.SUCCESS == ivHeadResult.getCode()){
                    invoiceHeadList = ivHeadResult.getData();
                    if (CollUtil.isNotEmpty(invoiceHeadList)) {
                        List<MdmSapDelvoItem> finalDelvoItemList = acctDelvoList;
                        //获取冲销的红字系统发票，后面需要排除
                        List<MdmSapInvoiceHead> hzfpList = invoiceHeadList.stream().filter(obj -> StringUtils.isNotEmpty(obj.getSfakn())
                                && !AcrcConstant.SAP_INVOICE_STATE_UNREVOKE.equals(obj.getSfakn())).toList();
                        List<String> writeOffIvList = new ArrayList<>();
                        if(CollUtil.isNotEmpty(hzfpList)){
                            writeOffIvList = new ArrayList<>(hzfpList.stream().map(MdmSapInvoiceHead::getVbeln).distinct().toList());
                            List<String> writeOffedList = hzfpList.stream().map(MdmSapInvoiceHead::getSfakn).distinct().toList();
                            if(CollUtil.isNotEmpty(writeOffedList)){
                                writeOffIvList.addAll(writeOffedList);
                            }
                        }
                        //排除冲销的发票
                        List<String> finalWriteOffIvList = writeOffIvList;
                        invoiceHeadList = invoiceHeadList.stream().filter(obj -> !finalWriteOffIvList.contains(obj.getVbeln())).toList();
                        if (CollUtil.isNotEmpty(invoiceHeadList)) {
                            //获取系统发票行项目
                            List<String> vbelnList = invoiceHeadList.stream().map(MdmSapInvoiceHead::getVbeln).toList();
                            R<List<MdmSapInvoiceItem>> ivItemResult = remoteMdmSapInvoiceService.getSapInvoiceItemListByVbelnList(vbelnList, SecurityConstants.INNER);
                            if(HttpStatus.SUCCESS == ivItemResult.getCode()){
                                invoiceItemList = CollUtil.isNotEmpty(ivItemResult.getData()) ? ivItemResult.getData() : new ArrayList<>();
                                //ZDF系统发票信息
                                zdfInvoiceItemMap = invoiceItemList.stream()
                                        .collect(Collectors.groupingBy(
                                                obj -> obj.getVgbel() + AcrcConstant.STR_CONNECTOR + obj.getVgpos()));

                                invoiceItemList = invoiceItemList.stream().filter(
                                        invoiceItem -> finalDelvoItemList.stream()
                                                .map(MdmSapDelvoItem::getVbeln).toList()
                                                .contains(invoiceItem.getVgbel())
                                                && finalDelvoItemList.stream()
                                                .map(MdmSapDelvoItem::getPosnr).toList()
                                                .contains(invoiceItem.getVgpos())).toList();
                                if (CollUtil.isNotEmpty(invoiceItemList)) {
                                    List<MdmSapInvoiceItem> finalInvoiceItemList = invoiceItemList;
                                    //获取系统发票行项目文本
                                    invoiceHeadList = invoiceHeadList.stream().filter(
                                            invoiceHead -> finalInvoiceItemList.stream()
                                                    .map(MdmSapInvoiceItem::getInvoice).toList()
                                                    .contains(invoiceHead.getVbeln())
                                    ).toList();
                                }
                            }
                            // #4968 我司数据从销售订单取值的变为从系统发票取值
                            R<List<MdmSapInvoiceCond>> ivCondResult = remoteMdmSapInvoiceService.getSapInvoiceCondDataByVbelnList(vbelnList, SecurityConstants.INNER);
                            if(HttpStatus.SUCCESS == ivItemResult.getCode()){
                                invoiceCondList.addAll(ivCondResult.getData());
                            }
                        }
                    }
                }

                //查询虚拟销售组织信息
                CompletableFuture<Map<String, List<MdmSapXkorg>>> xkorgFuture = CompletableFuture.supplyAsync(
                        BatchFormUtils::getALLSapXkorg, acrcTaskExecutor);

                //提单信息
                delvoHeadList = delvoHeadFuture.join();
                delvoHeadTxtList = delvoHeadTxtFuture.join();
                delvoHeadTxtDetailList = delvoHeadTxtDetailFuture.join();
                delvoItemList = delvoItemFuture.join();
                delvoItemTxtList = delvoItemTxtFuture.join();
                delvoPartList = delvoPartFuture.join();
                //销售订单信息
                soHeadList = soHeadFuture.join();
                soItemList = soItemFuture.join();
                soItemCondList = soItemCondFuture.join();
                //虚拟销售组织信息
                Map<String, List<MdmSapXkorg>> xkorgMap = xkorgFuture.join();

                //过滤提单行项目
                if(CollUtil.isNotEmpty(delvoItemList)){
                    Map<String, MdmSapDelvoItem> bolItemMap = acctDelvoList.stream()
                            .collect(Collectors.toMap(
                                    item -> item.getVbeln() + AcrcConstant.STR_CONNECTOR + item.getPosnr(),
                                    item -> item,
                                    (existing, replacement) -> existing
                            ));
                    delvoItemList = delvoItemList.stream().filter(
                            obj -> bolItemMap.containsKey(obj.getVbeln() + AcrcConstant.STR_CONNECTOR + obj.getPosnr())).toList();
                }

                /*
                 * 拼接成AcrcFormSapData,以提单行项目为基准,left join销售订单、系统发票等
                 * 一个提单行项目对应一个销售订单行项目，反之，一个销售订单行项目对应多个提单行项目；
                 * 一个提单行项目对应多个系统发票行项目，反之，一个系统发票行项目对应一个提单行项目；
                 */
                //折后金额（含税）需要乘-1的发票类型后两位字典码
                if(CollUtil.isNotEmpty(delvoItemList)){
                    List<MasterData> negFlagList = acrcMdmService.loadDictData(AcrcConstant.NEG_NUM_FLAG);
                    List<String> matnrList = delvoItemList.stream().map(
                            MdmSapDelvoItem::getMatnr).filter(StringUtils::isNotEmpty).distinct().toList();
                    Map<String, String> packUnitMap = BatchFormUtils.getMatnrPackUnit(matnrList);
                    Map<String, List<MdmSapMaterialUnit>> matUnitMap = BatchFormUtils.getMatUnitMap(matnrList);
                    for (MdmSapDelvoItem delvoItem : delvoItemList) {
                        AcrcFormSapData sapData = null;
                        String delvoNo = delvoItem.getVbeln();
                        String delvoItemNo = delvoItem.getPosnr();
                        String soNo = delvoItem.getVgbel();
                        String soItemNo = delvoItem.getVgpos();
                        //获取对应的同发票信息
                        boolean hasInvoice = false;
                        MdmSapInvoiceItem ivItem = new MdmSapInvoiceItem();
                        if (CollUtil.isNotEmpty(invoiceItemList)) {
                            List<MdmSapInvoiceItem> tmpList = invoiceItemList.stream().filter(
                                    obj -> StringUtils.equals(delvoNo, obj.getVgbel())
                                            && StringUtils.equals(delvoItemNo, obj.getVgpos())).toList();
                            if (CollUtil.isNotEmpty(tmpList)) {
                                hasInvoice = true;
                                ivItem = tmpList.getFirst();
                            }
                        }
                        SapDataConvertVO sapDataConvertVO = new SapDataConvertVO();
                        sapDataConvertVO.setRuleForm(ruleForm);
                        sapDataConvertVO.setNegFlagList(negFlagList);
                        sapDataConvertVO.setInvoiceHeadList(invoiceHeadList);
                        sapDataConvertVO.setInvoiceItem(ivItem);
                        // #4968 我司数据从销售订单取值的变为从系统发票取值
                        sapDataConvertVO.setInvoiceCondList(invoiceCondList);
                        sapDataConvertVO.setDelvoItem(delvoItem);
                        sapDataConvertVO.setSoHeadList(soHeadList);
                        sapDataConvertVO.setSoItemList(soItemList);
                        sapDataConvertVO.setSoItemCondList(soItemCondList);
                        sapDataConvertVO.setDelvoHeadList(delvoHeadList);
                        sapDataConvertVO.setDelvoHeadTxtList(delvoHeadTxtList);
                        sapDataConvertVO.setDelvoHeadTxtDetailList(delvoHeadTxtDetailList);
                        sapDataConvertVO.setDelvoItemTxtList(delvoItemTxtList);
                        sapDataConvertVO.setDelvoPartList(delvoPartList);
                        sapDataConvertVO.setZdfToItemMap(zdfToItemMap);
                        sapDataConvertVO.setZdfInvoiceItemMap(zdfInvoiceItemMap);
                        sapDataConvertVO.setXkorgMap(xkorgMap);
                        sapDataConvertVO.setGsType(gsType);
                        sapDataConvertVO.setPackUnitMap(packUnitMap);
                        sapDataConvertVO.setMatUnitMap(matUnitMap);
                        BatchFormUtils.setSapData(list, hasInvoice, sapDataConvertVO);
                    }
                }


            }

            //对PGI日期过滤，批量发起的盘盈亏数据不受PGI日期限制,调整单及参照的退货也不受pgi日期限制
            if(CollUtil.isNotEmpty(list) && 1 == judgePgiDate && ObjectUtil.isNotEmpty(pgiDate)){
                Map<String, String> inventoryMap = BatchFormUtils.getLastMonthInventory();
                list = list.stream().filter(obj -> !obj.getPgiDate().after(pgiDate)
                        || inventoryMap.containsKey(obj.getBolNo()+AcrcConstant.STR_CONNECTOR+obj.getBolItemNo())
                        //调整单不限制pgi日期
                        || BatchFormUtils.isZdfDelvo(obj.getOrderType())
                        //参照退货不限制pgi日期
                        || BatchFormUtils.isSalesReturnSo(obj.getOrderType())).toList();
            }

            //提单有拆分的情况，需要处理，只保留拆分行
            list = BatchFormUtils.handleSapDelvoSplit(list);
        } catch (Exception e){
            log.error("查询SAP基础信息失败,详细信息{}", e.toString());
            throw e;
        }
        return list;
    }

    @Override
    public List<BillAutoMrtlDto> queryAutoMrtlList(String batchNo, String slDataType) {
        return this.baseMapper.queryAutoMrtlList(batchNo, slDataType);
    }

    /**
     * @Description 根据查询条件查询分摊物料清单
     * @param filter 查询条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.MrtlAllocDTO>
     * @Author zhouming
     * @Date 2025-01-07 11:05
     */
    @Override
    public List<MrtlAllocDTO> queryManualMrtlList(MrtlAllocFilterVo filter) {
        return this.baseMapper.queryManualMrtlList(filter);
    }

    @Override
    public void updateNewGrpNo(String batchNo, List<AcctGroupNoDto> tempHandleGroupNoData) {
        this.baseMapper.updateNewGrpNo(batchNo, tempHandleGroupNoData);
    }

}





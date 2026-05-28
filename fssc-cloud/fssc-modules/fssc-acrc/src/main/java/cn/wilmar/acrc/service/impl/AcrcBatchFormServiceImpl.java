package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.AcrcBatchForm;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele;
import cn.wilmar.acrc.api.domain.AcrcFormMatchedData;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.api.domain.BillMergeDataDTO;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.MatchConstant;
import cn.wilmar.acrc.domain.AcrcFormSapDataDele;
import cn.wilmar.acrc.domain.AcrcFormTaxBillingInfo;
import cn.wilmar.acrc.domain.DiffFormBillMergeDetail;
import cn.wilmar.acrc.domain.DiffFormLoan;
import cn.wilmar.acrc.domain.SapInvoiceStatusResponseDetail;
import cn.wilmar.acrc.domain.vo.TaxBillingInfoVo;
import cn.wilmar.acrc.service.IAcrcBatchFormService;
import cn.wilmar.acrc.service.IAcrcCustDataService;
import cn.wilmar.acrc.service.IAcrcFormBatchHeadService;
import cn.wilmar.acrc.service.IAcrcFormItemProcessService;
import cn.wilmar.acrc.service.IAcrcFormMarketDataDeleService;
import cn.wilmar.acrc.service.IAcrcFormMarketDataService;
import cn.wilmar.acrc.service.IAcrcFormMatchedDataService;
import cn.wilmar.acrc.service.IAcrcFormSapDataDeleService;
import cn.wilmar.acrc.service.IAcrcFormSapDataService;
import cn.wilmar.acrc.service.IAcrcFormTaxBillingInfoService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.IAcrcSapWsService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IDiffFormBillMergeDetailService;
import cn.wilmar.acrc.service.IDiffFormInventoryItemService;
import cn.wilmar.acrc.service.IDiffFormLoanService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.MatchUtil;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: AcrcBatchFormServiceImpl
 * @Description: 对账平台对账批次数据服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2024-01-04 9:28
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-04 9:28
 * @Comments: 提供针对对账批次数据的服务具体实现
 * @version: V1.0
 */
@Service
@Slf4j
public class AcrcBatchFormServiceImpl implements IAcrcBatchFormService {

    private final IAcrcFormBatchHeadService acrcFormBatchHeadService;
    private final IAcrcFormSapDataService acrcFormSapDataService;
    private final IAcrcFormMarketDataService acrcFormMarketDataService;
    private final IAcrcFormMatchedDataService acrcFormMatchedDataService;
    private final IAcrcCustDataService acrcCustDataService;
    private final IAcrcFormItemProcessService itemProcessService;
    private final IAcrcMdmService acrcMdmService;
    private final ICommCcpHeadService commCcpHeadService;
    private final IDiffFormInventoryItemService inventoryItemService;
    private final IAcrcSapWsService sapWsService;
    private final IProcessService processService;
    private final IDiffFormLoanService diffFormLoanService;
    private final IAcrcFormMarketDataDeleService acrcFormMarketDataDeleService;
    private final IAcrcFormTaxBillingInfoService taxBillingInfoService;
    private final IDiffFormBillMergeDetailService diffFormBillMergeDetailService;
    private final IAcrcFormSapDataDeleService acrcFormSapDataDeleService;

    @Autowired
    public AcrcBatchFormServiceImpl(IAcrcFormBatchHeadService acrcFormBatchHeadService,
                                    IAcrcFormSapDataService acrcFormSapDataService,
                                    IAcrcFormMarketDataService acrcFormMarketDataService,
                                    IAcrcFormMatchedDataService acrcFormMatchedDataService,
                                    IAcrcCustDataService acrcCustDataService,
                                    IAcrcFormItemProcessService itemProcessService,
                                    IAcrcMdmService acrcMdmService,
                                    ICommCcpHeadService commCcpHeadService,
                                    IDiffFormInventoryItemService inventoryItemService,
                                    IAcrcSapWsService sapWsService,
                                    IProcessService processService,
                                    IDiffFormLoanService diffFormLoanService,
                                    IAcrcFormMarketDataDeleService acrcFormMarketDataDeleService,
                                    IAcrcFormTaxBillingInfoService taxBillingInfoService,
                                    IDiffFormBillMergeDetailService diffFormBillMergeDetailService,
                                    IAcrcFormSapDataDeleService acrcFormSapDataDeleService) {
        this.acrcFormBatchHeadService = acrcFormBatchHeadService;
        this.acrcFormSapDataService = acrcFormSapDataService;
        this.acrcFormMarketDataService = acrcFormMarketDataService;
        this.acrcFormMatchedDataService = acrcFormMatchedDataService;
        this.acrcCustDataService = acrcCustDataService;
        this.itemProcessService = itemProcessService;
        this.acrcMdmService = acrcMdmService;
        this.commCcpHeadService = commCcpHeadService;
        this.inventoryItemService = inventoryItemService;
        this.sapWsService = sapWsService;
        this.processService = processService;
        this.diffFormLoanService = diffFormLoanService;
        this.acrcFormMarketDataDeleService = acrcFormMarketDataDeleService;
        this.taxBillingInfoService = taxBillingInfoService;
        this.diffFormBillMergeDetailService = diffFormBillMergeDetailService;
        this.acrcFormSapDataDeleService = acrcFormSapDataDeleService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveBatchForm(AcrcBatchForm acrcBatchForm) throws Exception {
        boolean rs = false;
        try {
            String batchNo = BatchFormUtils.getBatchNo(acrcBatchForm);
            AcrcFormBatchHead head = acrcBatchForm.getHead();
            AcrcFormBatchHead specHead = head;
            if (ObjectUtil.isEmpty(specHead)) {
                specHead = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
            }
            List<AcrcFormSapData> sapList = acrcBatchForm.getSapList();
            List<AcrcFormMarketData> mktList = acrcBatchForm.getMktList();
            List<AcrcFormMatchedData> mtchList = acrcBatchForm.getMtchList();
            List<AcrcFormMarketDataDele> mktDeleList = acrcBatchForm.getMktDeleList();
            List<BillMergeDataDTO> mergeDataList = acrcBatchForm.getBillMergeData();
            //需要更新对账标记的客户数据
            List<AcrcFormMarketData> acctFlagList = new ArrayList<>();

            if (ObjectUtil.isNotEmpty(head)) {
                acrcFormBatchHeadService.save(head);
            }
            if (CollUtil.isNotEmpty(sapList)) {
                List<AcrcFormSapData> splitList = sapList.stream().filter(
                        obj -> null == obj.getId() && 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                acrcFormSapDataService.saveBatch(sapList);
                //同步处理对账记录
                BatchFormUtils batchFormUtils = new BatchFormUtils();
                if (!acrcBatchForm.isNoNeedHandle()) {
                    batchFormUtils.disposeAcctAndSplitRecord(true, specHead, sapList, splitList);
                } else {
                    batchFormUtils.disposeAcctRecord(true, specHead, sapList);
                }
            }
            if (CollUtil.isNotEmpty(mktList)) {
                acrcFormMarketDataService.saveBatch(mktList);
                //如果是新增，需要更新客户数据基础表是否对账标记
                CollUtil.addAll(acctFlagList, mktList);
            }
            if (CollUtil.isNotEmpty(mtchList)) {
                acrcFormMatchedDataService.saveBatch(mtchList);
            }

            if (CollUtil.isNotEmpty(mktDeleList)) {
                acrcFormMarketDataDeleService.coverMarketDataDele(mktDeleList);
            }

            //获取票折合并明细数据
            if(CollUtil.isNotEmpty(mergeDataList)){
                CollUtil.addAll(acctFlagList, BatchFormUtils.getMergeDetail(mergeDataList));
            }
            //更新是否对账标记
            if(CollUtil.isNotEmpty(acctFlagList)){
                acrcCustDataService.updateCustDataAcctFlag(false, acctFlagList);
            }

            rs = true;
        } catch (Exception e) {
            log.error("保存对账批次数据异常：{}", e.toString());
            throw e;
        }
        return rs;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateBatchForm(AcrcBatchForm acrcBatchForm) throws Exception {
        boolean rs = false;
        try {
            AcrcFormBatchHead head = acrcBatchForm.getHead();
            AcrcFormBatchHead specHead = head;
            if (ObjectUtil.isEmpty(specHead)) {
                String batchNo = BatchFormUtils.getBatchNo(acrcBatchForm);
                specHead = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
            }
            List<AcrcFormSapData> sapList = acrcBatchForm.getSapList();
            List<AcrcFormMarketData> mktList = acrcBatchForm.getMktList();
            List<AcrcFormMatchedData> mtchList = acrcBatchForm.getMtchList();
            List<AcrcFormMarketDataDele> mktDeleList = acrcBatchForm.getMktDeleList();

            if (ObjectUtil.isNotEmpty(head)) {
                List<AcrcFormBatchHead> headList = new ArrayList<>();
                headList.add(head);
                acrcFormBatchHeadService.coverBatchHeadData(headList);
            }
            if (CollUtil.isNotEmpty(sapList)) {
                handleDeleSapData(sapList);
                List<AcrcFormSapData> splitList = sapList.stream().filter(
                        obj -> null == obj.getId() && 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                acrcFormSapDataService.coverSapData(sapList);
                //同步处理对账记录,saveOrUpdateBatch会把原来为空的id赋值，影响disposeAcctAndSplitRecord拆分记录判断，要先处理再执行保存
                BatchFormUtils batchFormUtils = new BatchFormUtils();
                if (!acrcBatchForm.isNoNeedHandle()) {
                    batchFormUtils.disposeAcctAndSplitRecord(true, specHead, sapList, splitList);
                } else {
                    batchFormUtils.disposeAcctRecord(true, specHead, sapList);
                }
            }
            if (CollUtil.isNotEmpty(mktList)) {
                acrcFormMarketDataService.coverMarketData(mktList);
                //如果是新增，需要更新客户数据基础表是否对账标记
                acrcCustDataService.updateCustDataAcctFlag(false, mktList);
            }
            if (CollUtil.isNotEmpty(mtchList)) {
                acrcFormMatchedDataService.saveOrUpdateBatch(mtchList);
            }
            if (CollUtil.isNotEmpty(mktDeleList)) {
                acrcFormMarketDataDeleService.coverMarketDataDele(mktDeleList);
            }
            rs = true;
        } catch (Exception e) {
            log.error("更新或保存对账批次数据异常：{}", e.toString());
            throw e;
        }
        return rs;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteBatchForm(AcrcBatchForm acrcBatchForm) throws Exception {
        boolean rs = true;
        try {
            String batchNo = BatchFormUtils.getBatchNo(acrcBatchForm);
            AcrcFormBatchHead head = acrcBatchForm.getHead();
            AcrcFormBatchHead specHead = head;
            if (ObjectUtil.isEmpty(specHead)) {
                specHead = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
            }
            List<AcrcFormSapData> sapList = acrcBatchForm.getSapList();
            List<AcrcFormMarketData> mktList = acrcBatchForm.getMktList();
            List<AcrcFormMatchedData> mtchList = acrcBatchForm.getMtchList();
            List<AcrcFormMarketDataDele> mktDeleList = acrcBatchForm.getMktDeleList();
            //获取商联uuid为处理票折合并数据做准备
            Set<String> slNoSet = Stream.concat(
                            Optional.ofNullable(mktList).orElse(Collections.emptyList()).stream()
                                    .map(AcrcFormMarketData::getSlNo),
                            Optional.ofNullable(mktDeleList).orElse(Collections.emptyList()).stream()
                                    .map(AcrcFormMarketDataDele::getSlNo)
                    )
                    .collect(Collectors.toSet());
            //处理票折明细数据，查询票折合并数据明细
            List<AcrcFormMarketData> flagList = new ArrayList<>();
//            List<DiffFormBillMergeDetail> billMergeList = diffFormBillMergeDetailService.searchByBatchNoFromMaster(batchNo);

            if (ObjectUtil.isNotEmpty(head)) {
                rs = acrcFormBatchHeadService.removeById(head);
            }
            if (CollUtil.isNotEmpty(sapList)) {
                List<AcrcFormSapData> splitList = sapList.stream().filter(
                        obj -> 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                rs = acrcFormSapDataService.removeBatchByIds(sapList);
                //同步处理对账记录
                BatchFormUtils batchFormUtils = new BatchFormUtils();
                batchFormUtils.disposeAcctAndSplitRecord(false, specHead, sapList, splitList);
            }
            if (CollUtil.isNotEmpty(mktList)) {
                rs = acrcFormMarketDataService.removeBatchByIds(mktList);
                //如果是新增，需要更新客户数据基础表是否对账标记
                acrcCustDataService.updateCustDataAcctFlag(true, mktList);
            }
            if (CollUtil.isNotEmpty(mtchList)) {
                rs = acrcFormMatchedDataService.removeBatchByIds(mtchList);
            }
            if (CollUtil.isNotEmpty(mktDeleList)) {
                rs = acrcFormMarketDataDeleService.removeBatchByIds(mktDeleList);
            }
//            //处理票折合并数据
//            if(CollUtil.isNotEmpty(billMergeList)){
//                //过滤出票折合并数据
//                List<DiffFormBillMergeDetail> mergeList = billMergeList.stream().filter(
//                        item -> slNoSet.contains(item.getSlNo())).toList();
//                if(CollUtil.isNotEmpty(mergeList)){
//                    CollUtil.addAll(flagList, BatchFormUtils.convertMergeDataToCust(mergeList));
//                    //删除合并数据
//                    diffFormBillMergeDetailService.removeBatchByIds(mergeList);
//                    //更新对账标记
//                    acrcCustDataService.updateCustDataAcctFlag(true, flagList);
//                }
//            }
        } catch (Exception e) {
            log.error("删除对账批次数据异常：{}", e.toString());
            throw e;
        }
        return rs;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteFormByBatchNo(String batchNo) throws Exception {
        boolean rs = true;
        try {
            //查询票折合并数据明细
//            List<DiffFormBillMergeDetail> billMergeList = diffFormBillMergeDetailService.searchByBatchNoFromMaster(batchNo);
            //删除前，先查出所有的卖场数据，用来更新客户基础数据表对账标记字段
            List<AcrcFormMarketData> mktList = acrcFormMarketDataService.queryFormMarketData(batchNo, null);
            //如果有拆分记录的，还需要删除拆分记录
            List<AcrcFormSapData> sapList = acrcFormSapDataService.queryFormSapData(batchNo, null);
            if (CollUtil.isNotEmpty(sapList)) {
                List<AcrcFormSapData> splitList = sapList.stream().filter(
                        obj -> 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                //同步处理对账记录
                AcrcFormBatchHead head = new AcrcFormBatchHead();
                AcrcFormSapData firstSap = sapList.getFirst();
                head.setSalesOrg(firstSap.getSalesOrg());
                head.setCust(firstSap.getSaleTo());
                head.setBu(firstSap.getBu());
                head.setBatchNo(batchNo);
                BatchFormUtils batchFormUtils = new BatchFormUtils();
                batchFormUtils.disposeAcctAndSplitRecord(false, head, sapList, splitList);
            }
            acrcFormBatchHeadService.deleteBatchHeadByBatchNo(batchNo);
            acrcFormSapDataService.deleteSapDataByBatchNo(batchNo);
            acrcFormMarketDataService.deleteMarketDataByBatchNo(batchNo);
            acrcFormMatchedDataService.deleteMatchedDataByBatchNo(batchNo);
            itemProcessService.delteItemProc(batchNo, null);
            if (CollUtil.isNotEmpty(mktList)) {
                acrcCustDataService.updateCustDataAcctFlag(true, mktList);
            }
//            //票折合并数据处理
//            if (CollUtil.isNotEmpty(billMergeList)) {
//                //删除票折合并数据
//                diffFormBillMergeDetailService.remove(new LambdaQueryWrapper<DiffFormBillMergeDetail>()
//                        .eq(DiffFormBillMergeDetail::getBatchNo, batchNo));
//                //处理对账标记
//                List<AcrcFormMarketData> flagList = billMergeList.stream().map(
//                        mergeData -> {
//                            AcrcFormMarketData bean = new AcrcFormMarketData();
//                            bean.setSlNo(mergeData.getUuid());
//                            bean.setSlDataType(AcrcConstant.CUST_DATA_TYPE_DISCOUNT);
//                            return bean;
//                        }).toList();
//                acrcCustDataService.updateCustDataAcctFlag(true, flagList);
//            }

            //记录日志
            BatchFormUtils.saveAcctLog(
                    batchNo, null,
                    AcrcConstant.LOG_OP_TYPE_DELE_BATCH,
                    "删除对账批次成功！", AcrcConstant.MSG_TYPE_INFO);
        } catch (Exception e) {
            log.error("删除对账批次数据异常：{}", e.toString());
            BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_DELE_BATCH,
                    "删除对账批次数据异常！", AcrcConstant.MSG_TYPE_ERROR);
            throw e;
        }
        return rs;
    }

    @Override
    public boolean deleteBatchMarkDeleMkt(String batchNo) throws Exception {
        boolean rs = true;
        try {
            //查询票折合并数据明细
//            List<DiffFormBillMergeDetail> billMergeList = diffFormBillMergeDetailService.searchByBatchNoFromMaster(batchNo);
            //删除前，先查出所有的卖场数据，用来更新客户基础数据表对账标记字段
            List<AcrcFormMarketData> mktList = acrcFormMarketDataService.queryFormMarketData(batchNo, null);
            //如果有拆分记录的，还需要删除拆分记录
            List<AcrcFormSapData> sapList = acrcFormSapDataService.queryFormSapData(batchNo, null);
            if (CollUtil.isNotEmpty(sapList)) {
                List<AcrcFormSapData> splitList = sapList.stream().filter(
                        obj -> 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                //同步处理对账记录
                AcrcFormBatchHead head = new AcrcFormBatchHead();
                AcrcFormSapData firstSap = sapList.getFirst();
                head.setSalesOrg(firstSap.getSalesOrg());
                head.setCust(firstSap.getSaleTo());
                head.setBu(firstSap.getBu());
                head.setBatchNo(batchNo);
                BatchFormUtils batchFormUtils = new BatchFormUtils();
                batchFormUtils.disposeAcctAndSplitRecord(false, head, sapList, splitList);
            }
            acrcFormBatchHeadService.deleteBatchHeadByBatchNo(batchNo);
            acrcFormSapDataService.deleteSapDataByBatchNo(batchNo);
            acrcFormMarketDataService.deleteMarketDataByBatchNo(batchNo);
            acrcFormMatchedDataService.deleteMatchedDataByBatchNo(batchNo);
            itemProcessService.delteItemProc(batchNo, null);
            if (CollUtil.isNotEmpty(mktList)) {
                //8092 卖场数据需要标记删除 2026-3-26 15:29:12-ymr
                //不再取消对账标记，标记删除也算对账，不能再次查出来
//                acrcCustDataService.updateCustDataAcctFlag(true, mktList);

                //获取当前用户
                String username = UserConstants.SYS_USER;
                SysUser sysUser = acrcMdmService.queryCurrentUser();
                if (ObjectUtil.isNotNull(sysUser)) {
                    username = sysUser.getUserName();
                }
                Date pageLoadingTime = MatchUtil.getPageLoadingTime(batchNo);
                Date nowDate = DateUtils.getNowDate();
                // 数据转换
                List<AcrcFormMarketDataDele> marketDataDeleList = new ArrayList<>();
                for(AcrcFormMarketData item : mktList){
                    AcrcFormMarketDataDele tempData = new AcrcFormMarketDataDele();
                    BeanUtils.copyProperties(item, tempData);
                    tempData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_DELETED);
                    tempData.setDeleteBy(username);
                    tempData.setDeleteReason("对账批次已删除");
                    tempData.setDeleteTime(DateUtils.getTime());
                    tempData.setIsDelete(1);
                    tempData.setUpdateBy(username);
                    tempData.setUpdateTime(nowDate);
                    tempData.setPageLoadingTime(pageLoadingTime);
                    tempData.setMtchMode(MatchConstant.MTCH_MODE_USER);
                    marketDataDeleList.add(tempData);
                }
                // 保存删除数据
                acrcFormMarketDataDeleService.saveBatch(marketDataDeleList, 1000);
            }
//            //票折合并数据处理
//            if (CollUtil.isNotEmpty(billMergeList)) {
//                //删除票折合并数据
//                diffFormBillMergeDetailService.remove(new LambdaQueryWrapper<DiffFormBillMergeDetail>()
//                        .eq(DiffFormBillMergeDetail::getBatchNo, batchNo));
//                //处理对账标记
//                List<AcrcFormMarketData> flagList = billMergeList.stream().map(
//                        mergeData -> {
//                            AcrcFormMarketData bean = new AcrcFormMarketData();
//                            bean.setSlNo(mergeData.getUuid());
//                            bean.setSlDataType(AcrcConstant.CUST_DATA_TYPE_DISCOUNT);
//                            return bean;
//                        }).toList();
//                acrcCustDataService.updateCustDataAcctFlag(true, flagList);
//            }

            //记录日志
            BatchFormUtils.saveAcctLog(
                    batchNo, null,
                    AcrcConstant.LOG_OP_TYPE_DELE_BATCH,
                    "删除对账批次成功！", AcrcConstant.MSG_TYPE_INFO);
        } catch (Exception e) {
            log.error("删除对账批次数据异常：{}", e.toString());
            BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_DELE_BATCH,
                    "删除对账批次数据异常！", AcrcConstant.MSG_TYPE_ERROR);
            throw e;
        }
        return rs;
    }

    @Override
    @Slave
    public AcrcBatchForm queryBatchForm(String batchNo, String sourceType) throws Exception {
        AcrcBatchForm batchForm = new AcrcBatchForm();
        try {
            AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
            List<AcrcFormSapData> sapList = acrcFormSapDataService.queryFormSapData(batchNo, sourceType);
            List<AcrcFormMarketData> mktList = acrcFormMarketDataService.queryFormMarketData(batchNo, sourceType);
            List<AcrcFormMatchedData> mtchList = acrcFormMatchedDataService.queryFormMatchedData(batchNo);
            List<AcrcFormMarketDataDele> mkrDeleList = acrcFormMarketDataDeleService.queryData(batchNo, sourceType);
            batchForm.setBatchNo(batchNo);
            batchForm.setHead(head);
            batchForm.setSapList(sapList);
            batchForm.setMktList(mktList);
            batchForm.setMtchList(mtchList);
            batchForm.setMktDeleList(mkrDeleList);
        } catch (Exception e) {
            log.error("查询对账批次数据异常：{}", e.toString());
            throw e;
        }
        return batchForm;
    }

    @Override
    public String checkForOps(String batchNo) {
        //删除批次前校验流程已删除(只要是完成或作废即可)
        StringBuilder sbd = new StringBuilder();
        List<String> checkList = new ArrayList<>();
        List<String> checkLoanList = new ArrayList<>();
        //查询对账批次号是否存在
        AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
        if (ObjectUtil.isEmpty(head)) {
            sbd.append("未查询到对应批次！");
        } else {
            //先要调用更新开票状态ws，实时更新是否分配流水号，是否开金税状态
            sapWsService.invokeInvoiceStatusWs(head);
            //判断是否是已经分配流水号或者已开金税的，如果是，则不允许删除
            int isDist = NumberUtil.nullToZero(head.getIsDistserNo());
            if (1 == isDist) {
                sbd.append("对账批次已分配流水号！");
            } else {
                //判断是否有审批中的子流程，包含草稿
                List<CommCcpHead> commHeadList = commCcpHeadService.searchCommByBatchNo(batchNo);
                if (CollUtil.isNotEmpty(commHeadList)) {
                    //根据单据号获取流程信息
                    List<String> busidList = commHeadList.stream().map(CommCcpHead::getBusinessId).distinct().toList();
                    if (CollUtil.isNotEmpty(busidList)) {
                        List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(busidList);
                        if (CollUtil.isNotEmpty(procList)) {
                            //逐一判断单据状态
                            for (FlowInstance proc : procList) {
                                String businessId = proc.getBusinessId();
                                String status = proc.getStatus();
                                if (!ProcessConstants.Status.COMPLETED.getState().equals(status)
                                        && !ProcessConstants.Status.CANCELED.getState().equals(status)) {
                                    checkList.add(businessId);
                                }
                            }
                        }
                    }
                }

                //新增单独方法校验借贷项信息，借贷项不强控，给出弹窗让用户确认
//                //判断是否有未冲销的借贷项
//                List<AcrcFormSapData> sapList = acrcFormSapDataService.queryFormSapData(batchNo, null);
//                if (CollUtil.isNotEmpty(sapList)) {
//                    String vkorg = head.getSalesOrg();
//                    //获取借贷项发票信息
//                    List<String> invoiceList = sapList.stream()
//                            .filter(obj -> BatchFormUtils.isLoan(obj.getInvoiceType()))
//                            .map(AcrcFormSapData::getSysInvoice).distinct().toList();
//                    if (CollUtil.isNotEmpty(invoiceList)) {
//                        Map<String, String> statusMap = sapWsService.getUnClearStatus(vkorg, invoiceList);
//                        for (String sysInvoice : invoiceList) {
//                            if (statusMap.containsKey(sysInvoice) && !AcrcConstant.UNCLEAR_STATUS_HANDLED.equals(statusMap.get(sysInvoice))) {
//                                checkLoanList.add(sysInvoice);
//                            }
//                        }
//                    }
//                }
            }
        }

        if (CollUtil.isNotEmpty(checkList)) {
            sbd.append(checkList).append("仍处于草稿或审批中状态，不能删除！");
        }
//        if (CollUtil.isNotEmpty(checkLoanList)) {
//            String msgTxt = MessageFormat.format("该批次已创建借贷项，系统发票号{0}，如需删除批次，请先冲销！", checkLoanList.toString());
//            sbd.append(msgTxt);
//        }
        return sbd.toString();
    }

    @Override
    public String checkLoanValid(String batchNo) {
        //删除批次前校验流程已删除(只要是完成或作废即可)
        List<String> checkLoanList = new ArrayList<>();
        if (StringUtils.isNotEmpty(batchNo)) {
            //查询对账批次号是否存在
            AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
            if (ObjectUtil.isNotEmpty(head)) {
                //判断是否有未冲销的借贷项
                List<AcrcFormSapData> sapList = acrcFormSapDataService.queryFormSapData(batchNo, null);
                if (CollUtil.isNotEmpty(sapList)) {
                    String vkorg = head.getSalesOrg();
                    //获取借贷项发票信息
                    List<String> invoiceList = sapList.stream()
                            .filter(obj -> BatchFormUtils.isLoan(obj.getInvoiceType()))
                            .map(AcrcFormSapData::getSysInvoice).distinct().toList();
                    if (CollUtil.isNotEmpty(invoiceList)) {
                        Map<String, String> statusMap = sapWsService.getUnClearStatus(vkorg, invoiceList);
                        for (String sysInvoice : invoiceList) {
                            if (statusMap.containsKey(sysInvoice) && !AcrcConstant.UNCLEAR_STATUS_HANDLED.equals(statusMap.get(sysInvoice))) {
                                checkLoanList.add(sysInvoice);
                            }
                        }
                    }
                }
            }

            if (CollUtil.isNotEmpty(checkLoanList)) {
                return MessageFormat.format("该批次已创建借贷项，系统发票号{0}，请确认无需冲销后再删除！", checkLoanList.toString());
            }
        }
        return StringUtils.EMPTY;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteQuanDiffDraftById(List<String> busIdList) {
        log.error("deleteQuanDiffDraftById   {}", JSONUtil.toJsonStr(busIdList));
        //目前量差流程只有盘盈亏有草稿
        for (String businessId : busIdList) {
            CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(businessId);
            if (ObjectUtil.isNotEmpty(head)) {
                String batchNo = head.getBatchNo();
                //对于盘盈亏流程，需要对触发盘盈亏的对账数据取消匹配
                List<String> filterList = new ArrayList<>();
                filterList.add(businessId);
                List<Integer> inventoryGrpNoList = inventoryItemService.searchNoWriteBackGroupNo(filterList);
                log.error("deleteQuanDiffDraftById inventoryGrpNoList {}= {} ={}", batchNo,businessId, JSONUtil.toJsonStr(inventoryGrpNoList));
                if (CollUtil.isNotEmpty(inventoryGrpNoList)) {
                    IAcrcBatchFormService batchFormService = (IAcrcBatchFormService) AopContext.currentProxy();
                    boolean rs = batchFormService.cancelMatch(businessId, batchNo, inventoryGrpNoList);
                    log.info("deleteQuanDiffDraftById 盘盈亏删除草稿取消对账批次配结果  {}-{}-{}", businessId,batchNo,rs);
                    if (!rs) {
                        //如果取消失败，则需要回滚
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        BatchFormUtils.saveAcctLog(batchNo, businessId, AcrcConstant.LOG_OP_TYPE_DELE_DRAFT,
                                "删除盘盈亏草稿时，针对对账批次数据取消匹配失败", AcrcConstant.MSG_TYPE_ERROR);
                    }else{
                        //删除表头
                        commCcpHeadService.delHeadByBusinessId(businessId);
                        //删除行项目子流程信息
                        itemProcessService.delteItemProc(batchNo, businessId);
                        //删除盘盈亏行项目
                        inventoryItemService.deleteByBusinessId(businessId);
                    }

                }
            }
        }

    }

    @Override
    public String checkForOpsProc(String businessId) {
        //运维页面，撤回并作废流程校验
        StringBuilder sbd = new StringBuilder();
        List<String> checkLoanList = new ArrayList<>();
        String vkorg;
        if (StringUtils.isEmpty(businessId)) {
            sbd.append("撤回并作废流程失败，业务单号为空！");
        } else {
            CommCcpHead commHead = commCcpHeadService.searchHeadByBusinessId(businessId);
            if (ObjectUtil.isEmpty(commHead)) {
                sbd.append("未查询到对应单据号！");
            } else {
                String batchNo = commHead.getBatchNo();
                vkorg = commHead.getSalesOrg();
                AcrcFormBatchHead head = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
                if (ObjectUtil.isEmpty(head)) {
                    sbd.append("未查询到对应批次！");
                } else {
                    //先要调用更新开票状态ws，实时更新是否分配流水号，是否开金税状态
                    sapWsService.invokeInvoiceStatusWs(head);
                    //判断是否是已经分配流水号或者已开金税的，如果是，则不允许删除
                    int isDist = NumberUtil.nullToZero(head.getIsDistserNo());
                    if (1 == isDist) {
                        sbd.append("对账批次已分配流水号！");
                    } else {
                        //判断是否有未冲销的借贷项，不用判断是否是借贷项单据，直接查询即可
                        List<DiffFormLoan> loanItemList = diffFormLoanService.list(
                                new LambdaQueryWrapper<DiffFormLoan>().eq(DiffFormLoan::getBusinessId, businessId));
                        if (CollUtil.isNotEmpty(loanItemList)) {
                            //获取借贷项发票信息
                            List<String> invoiceList = loanItemList.stream()
                                    .map(DiffFormLoan::getVf01Invoice).filter(StringUtils::isNotEmpty).toList();
                            if (CollUtil.isNotEmpty(invoiceList)) {
                                Map<String, String> statusMap = sapWsService.getUnClearStatus(vkorg, invoiceList);
                                for (String sysInvoice : invoiceList) {
                                    if (statusMap.containsKey(sysInvoice) && !AcrcConstant.UNCLEAR_STATUS_HANDLED.equals(statusMap.get(sysInvoice))) {
                                        checkLoanList.add(sysInvoice);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (CollUtil.isNotEmpty(checkLoanList)) {
            String msgTxt = MessageFormat.format("该单据已创建借贷项，系统发票号{0}，如删除单据，请先冲销！", checkLoanList.toString());
            sbd.append(msgTxt);
        }

        return sbd.toString();
    }

    @Override
    public R<Boolean> cancelProcessHandle(String businessId) {
        log.info("撤回并作废流程处理开始，业务单号：{}", businessId);
        //判断是否是草稿
        if (BatchFormUtils.isDraft(businessId)) {
            List<String> busIdList = new ArrayList<>();
            busIdList.add(businessId);
            IAcrcBatchFormService batchFormService = (IAcrcBatchFormService)AopContext.currentProxy();
            batchFormService.deleteQuanDiffDraftById(busIdList);
            return R.ok(null, "草稿删除成功！");
        } else {
            //获取当前用户
            String username = UserConstants.SYS_USER;
            String userFullName = UserConstants.SYS_USER;
            SysUser sysUser = acrcMdmService.queryCurrentUser();
            if (ObjectUtil.isNotNull(sysUser)) {
                username = sysUser.getUserName();
                userFullName = sysUser.getUserFullName();
            }
            CommCcpHead ccpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setCompletedBy(username);
            taskVo.setCompletedByTxt(userFullName);
            taskVo.setFlowInstanceId(ccpHead.getFlowInstanceId());
            //撤回并作废流程
            boolean rs = processService.cancelProcessByTask(taskVo);
            log.info("撤回并作废流程处理结束，业务单号：{}，处理结果-{}", businessId, rs);
            if (rs) {
                return R.ok(null, "撤回并作废流程成功！");
            } else {
                return R.fail("撤回并作废流程失败！");
            }
        }

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelMatch(String businessId, String batchNo, List<Integer> groupNoList) {
        // 查询批次表头信息
        AcrcFormBatchHead batchHead = acrcFormBatchHeadService.queryFormBatchHead(batchNo);
        if (ObjectUtil.isNotEmpty(batchHead)) {
            // 是否按箱对账
            boolean isBox = MatchUtil.isBoxBatch(batchHead.getBalanceCompareNumberType());
            // 根据对账批次号查询卖场数据中当前最大分组号
            Integer maxGroupNo = getNewGroupNo(batchNo);
            // 查询待处理数据
            List<AcrcFormMarketData> marketData = getMarketDataByGroupNo(batchNo, groupNoList);
            List<AcrcFormSapData> sapData = getSapDataByGroupNo(batchNo, groupNoList);
            // 删除卖场数据中4个对账金额都为0的行-我司为准生成的虚拟卖场对账数据
            List<Long> delMarketIds = new ArrayList<>();
            List<AcrcFormMarketData> delMarketData = marketData.stream()
                    .filter(item -> NumberUtil.nullToZero(item.getPriceBefDisc()).signum() == 0
                            && NumberUtil.nullToZero(item.getPriceAftDisc()).signum() == 0
                            && NumberUtil.nullToZero(item.getPriceBefDiscExtax()).signum() == 0
                            && NumberUtil.nullToZero(item.getPriceAftDiscExtax()).signum() == 0).toList();
            if (CollUtil.isNotEmpty(delMarketData)) {
                delMarketIds.addAll(delMarketData.stream().map(AcrcFormMarketData::getId).toList());
            }
            // 待更新的卖场数据
            List<AcrcFormMarketData> updateMarketData = marketData.stream()
                    .filter(item -> !delMarketIds.contains(item.getId())).toList();
            // 更新卖场数据
            for (AcrcFormMarketData item : updateMarketData) {
                // 更新分组号， 清空虚拟单号
                item.setGroupNo(maxGroupNo++);
                item.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
                item.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                item.setMtchReason(null);
                item.setMtchReasonTxt(null);
                // 取消匹配时，清空虚拟单号
                item.setVirtualNo(null);
                // 卖场差异数量=卖场对账数量，如果对账比较单位=箱，则赋值差异最小单位数量
                item.setDiffAmt(item.getAmtInbox());
                if (isBox) {
                    item.setDiffMinAmt(NumberUtil.nullToZero(item.getMinUnitNum()));
                }
            }
            // 更新和删除数据
            try {
                IAcrcBatchFormService currentProxy = (IAcrcBatchFormService) AopContext.currentProxy();
                AcrcBatchForm updateData = new AcrcBatchForm();
                updateData.setMktList(updateMarketData);
                updateData.setBatchNo(batchNo);
                // 仅更新卖场数据，不需要处理拆分及对账记录
                updateData.setNoNeedHandle(true);
                currentProxy.saveOrUpdateBatchForm(updateData);

                // 删除我方对账数据和卖场4个金额为0的卖场数据
                AcrcBatchForm delData = new AcrcBatchForm();
                delData.setSapList(sapData);
                delData.setMktList(delMarketData);
                delData.setBatchNo(batchNo);
                currentProxy.deleteBatchForm(delData);
                // 保存日志
                BatchFormUtils.saveAcctLog(
                        batchNo, businessId,
                        "取消匹配",
                        MessageFormat.format("取消匹配Id清单：{0}", updateMarketData.stream().map(AcrcFormMarketData::getId).toList()),
                        AcrcConstant.MSG_TYPE_INFO
                );
            } catch (Exception e) {
                throw new ServiceException("更新卖场数据失败，取消匹配失败操作");
            }
            return true;
        }
        return false;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveTaxBillingInfo(TaxBillingInfoVo taxBillingInfoVo) {
        // 保存金税开票信息
        if (ObjectUtil.isNotEmpty(taxBillingInfoVo)) {
            AcrcFormBatchHead head = taxBillingInfoVo.getBatchHead();
            List<SapInvoiceStatusResponseDetail> list = taxBillingInfoVo.getStatusList();
            if (ObjectUtil.isNotEmpty(head) && CollUtil.isNotEmpty(list)) {
                String batchNo = head.getBatchNo();
                String cust = head.getCust();
                String custTxt = head.getCustTxt();
                String cpy = head.getCpyToSo();
                List<AcrcFormTaxBillingInfo> infoList = new ArrayList<>();
                for (SapInvoiceStatusResponseDetail detail : list) {
                    AcrcFormTaxBillingInfo bean = new AcrcFormTaxBillingInfo();
                    BeanUtil.copyProperties(detail, bean, true);
                    bean.setBatchNo(batchNo);
                    bean.setKunag(cust);
                    bean.setName1(custTxt);
                    bean.setZbukrs(cpy);
                    infoList.add(bean);
                }
                if (CollUtil.isNotEmpty(infoList)) {
                    //要做覆盖,先删除再保存
                    taxBillingInfoService.remove(
                            new LambdaQueryWrapper<AcrcFormTaxBillingInfo>()
                                    .eq(AcrcFormTaxBillingInfo::getBatchNo, batchNo));
                    taxBillingInfoService.saveOrUpdateBatch(infoList);
                }
            }
        }
        return true;
    }

    @Override
    public void resettlementByBatchNo(String batchNo) {
        //获取当前用户
        SysUser sysUser = acrcMdmService.queryCurrentUser();
        if (ObjectUtil.isNull(sysUser)) {
            throw new ServiceException("获取用户信息失败！");
        }
        String username = sysUser.getUserName();
        Date nowDate = DateUtils.getNowDate();
        try {
            //删除前，先查出所有的卖场数据，用来更新客户基础数据表对账标记字段
            List<AcrcFormMarketData> mktList = acrcFormMarketDataService.queryFormMarketData(batchNo, null);
            //如果有拆分记录的，还需要删除拆分记录
            List<AcrcFormSapData> sapList = acrcFormSapDataService.queryFormSapData(batchNo, null);
            if (CollUtil.isNotEmpty(sapList)) {
                List<AcrcFormSapData> splitList = sapList.stream().filter(
                        obj -> 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                //同步处理对账记录
                AcrcFormBatchHead head = new AcrcFormBatchHead();
                AcrcFormSapData firstSap = sapList.getFirst();
                head.setSalesOrg(firstSap.getSalesOrg());
                head.setCust(firstSap.getSaleTo());
                head.setBu(firstSap.getBu());
                head.setBatchNo(batchNo);
                BatchFormUtils batchFormUtils = new BatchFormUtils();
                batchFormUtils.disposeAcctAndSplitRecord(false, head, sapList, splitList);
            }

            acrcFormSapDataService.deleteSapDataByBatchNo(batchNo);
            acrcFormMarketDataService.deleteMarketDataByBatchNo(batchNo);
            acrcFormMatchedDataService.deleteMatchedDataByBatchNo(batchNo);
            if (CollUtil.isNotEmpty(mktList)) {
                // 在卖场对账数据删除表中存在标记删除的卖场数据
                Date pageLoadingTime = MatchUtil.getPageLoadingTime(batchNo);
                // 数据转换
                List<AcrcFormMarketDataDele> marketDataDeleList = new ArrayList<>();
                mktList.forEach(item -> {
                    AcrcFormMarketDataDele tempData = new AcrcFormMarketDataDele();
                    BeanUtils.copyProperties(item, tempData);
                    tempData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_DELETED);
                    tempData.setMtchReason(MatchConstant.MATCHING_REASON_13);
                    tempData.setMtchReasonTxt(MatchConstant.DESC_MATCHING_REASON_13);
                    tempData.setIsDelete(1);
                    tempData.setUpdateBy(username);
                    tempData.setUpdateTime(nowDate);
                    tempData.setPageLoadingTime(pageLoadingTime);
                    tempData.setMtchMode(MatchConstant.MTCH_MODE_USER);
                    marketDataDeleList.add(tempData);
                });
                // 保存删除数据
                acrcFormMarketDataDeleService.saveBatch(marketDataDeleList, 1000);
                // 卖场删除数据表，根据对账批次号批量更新：标记删除
                acrcFormMarketDataDeleService.update(new LambdaUpdateWrapper<AcrcFormMarketDataDele>()
                        .set(AcrcFormMarketDataDele::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_DELETED)
                        .set(AcrcFormMarketDataDele::getMtchReason, MatchConstant.MATCHING_REASON_13)
                        .set(AcrcFormMarketDataDele::getMtchReasonTxt, MatchConstant.DESC_MATCHING_REASON_13)
                        .set(AcrcFormMarketDataDele::getIsDelete, 1)
                        .eq(AcrcFormMarketDataDele::getBatchNo, batchNo));
            }

            //记录日志
            BatchFormUtils.saveAcctLog(
                    batchNo, null,
                    AcrcConstant.LOG_OP_TYPE_DELE_BATCH,
                    "对账批次重出结算成功！", AcrcConstant.MSG_TYPE_INFO);
        } catch (Exception e) {
            log.error("对账批次重出结算异常：{}", e.toString());
            BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_DELE_BATCH,
                    "对账批次重出结算异常！", AcrcConstant.MSG_TYPE_ERROR);
            throw new ServiceException(MessageFormat.format("删除对账批次数据异常：{0}", e.toString()));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void resettlementByBatchNo(String batchNo, String businessId, String mtchReason, String mtchReasonTxt) {
        log.info("对账批次：{}，单据号{}，重出结算处理开始！", batchNo, businessId);
        //获取当前用户
        String username = UserConstants.SYS_USER;
        SysUser sysUser = acrcMdmService.queryCurrentUser();
        if (ObjectUtil.isNotNull(sysUser)) {
            username = sysUser.getUserName();
        }

        Date nowDate = DateUtils.getNowDate();
        try {
            //删除前，先查出所有的卖场数据，用来更新客户基础数据表对账标记字段
            List<AcrcFormMarketData> mktList = acrcFormMarketDataService.queryFormMarketData(batchNo, null);
            //如果有拆分记录的，还需要删除拆分记录
            List<AcrcFormSapData> sapList = acrcFormSapDataService.queryFormSapData(batchNo, null);
            if (CollUtil.isNotEmpty(sapList)) {
                List<AcrcFormSapData> splitList = sapList.stream().filter(
                        obj -> 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                //同步处理对账记录
                AcrcFormBatchHead head = new AcrcFormBatchHead();
                AcrcFormSapData firstSap = sapList.getFirst();
                head.setSalesOrg(firstSap.getSalesOrg());
                head.setCust(firstSap.getSaleTo());
                head.setBu(firstSap.getBu());
                head.setBatchNo(batchNo);
                BatchFormUtils batchFormUtils = new BatchFormUtils();
                batchFormUtils.disposeAcctAndSplitRecord(false, head, sapList, splitList);
            }
            acrcFormBatchHeadService.deleteBatchHeadByBatchNo(batchNo);
            acrcFormSapDataService.deleteSapDataByBatchNo(batchNo);
            acrcFormMarketDataService.deleteMarketDataByBatchNo(batchNo);
            acrcFormMatchedDataService.deleteMatchedDataByBatchNo(batchNo);
            if (CollUtil.isNotEmpty(mktList)) {
                // 在卖场对账数据删除表中存在标记删除的卖场数据
                Date pageLoadingTime = MatchUtil.getPageLoadingTime(batchNo);
                // 数据转换
                List<AcrcFormMarketDataDele> marketDataDeleList = new ArrayList<>();
                for(AcrcFormMarketData item : mktList){
                    AcrcFormMarketDataDele tempData = new AcrcFormMarketDataDele();
                    BeanUtils.copyProperties(item, tempData);
                    tempData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_DELETED);
                    tempData.setMtchReason(mtchReason);
                    tempData.setMtchReasonTxt(mtchReasonTxt);
                    tempData.setIsDelete(1);
                    tempData.setUpdateBy(username);
                    tempData.setUpdateTime(nowDate);
                    tempData.setPageLoadingTime(pageLoadingTime);
                    tempData.setMtchMode(MatchConstant.MTCH_MODE_USER);
                    marketDataDeleList.add(tempData);
                }
                // 保存删除数据
                acrcFormMarketDataDeleService.saveBatch(marketDataDeleList, 1000);
                // 卖场删除数据表，根据对账批次号批量更新：标记删除
                acrcFormMarketDataDeleService.update(new LambdaUpdateWrapper<AcrcFormMarketDataDele>()
                        .set(AcrcFormMarketDataDele::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_DELETED)
                        .set(AcrcFormMarketDataDele::getMtchReason, mtchReason)
                        .set(AcrcFormMarketDataDele::getMtchReasonTxt, mtchReasonTxt)
                        .set(AcrcFormMarketDataDele::getIsDelete, 1)
                        .eq(AcrcFormMarketDataDele::getBatchNo, batchNo));
            }

            //记录日志
            BatchFormUtils.saveAcctLog(
                    batchNo, businessId,
                    AcrcConstant.LOG_OP_TYPE_DELE_BATCH,
                    "对账批次重出结算成功！", AcrcConstant.MSG_TYPE_INFO);
            log.info("对账批次：{}，单据号{}，重出结算处理结束！", batchNo, businessId);
        } catch (Exception e) {
            log.error("对账批次：{}，单据号{}，重出结算异常：{}", batchNo, businessId, e.toString());
            BatchFormUtils.saveAcctLog(batchNo, businessId, AcrcConstant.LOG_OP_TYPE_DELE_BATCH,
                    "对账批次重出结算异常！", AcrcConstant.MSG_TYPE_ERROR);
            throw new ServiceException(MessageFormat.format("删除对账批次数据异常：{0}", e.toString()));
        }
    }

    @Override
    public boolean saveBillMergeData(String batchNo, List<BillMergeDataDTO> result) {
        if(org.apache.commons.lang3.StringUtils.isNotEmpty(batchNo) && CollUtil.isNotEmpty(result)){
            List<DiffFormBillMergeDetail> list = new ArrayList<>();
            for (BillMergeDataDTO dto : result) {
                String mergeKey = dto.getMergeKey();
                for (AcrcFormMarketData data : dto.getList()) {
                    DiffFormBillMergeDetail detail = new DiffFormBillMergeDetail();
                    detail.setBatchNo(batchNo);
                    //卖场数据表商联流水号,即合并后的数据的slNo
                    detail.setSlNo(mergeKey);
                    //合并前，原始数据的uuid
                    detail.setUuid(data.getSlNo());
                    list.add(detail);
                }
            }
            IDiffFormBillMergeDetailService billMergeDetailService = SpringUtils.getBean(IDiffFormBillMergeDetailService.class);
            billMergeDetailService.saveOrUpdateBatch(list);
        }
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void markDeleBatch(String batchNo, String deleBy, String markDeleReason) {
        log.info("对账批次：{}，整单标记删除处理开始！", batchNo);
        //获取当前用户
        String username = UserConstants.SYS_USER;
        SysUser sysUser = acrcMdmService.queryCurrentUser();
        if (ObjectUtil.isNotNull(sysUser)) {
            username = sysUser.getUserName();
        }

        Date nowDate = DateUtils.getNowDate();
        try {
            //删除前，先查出所有的卖场数据，用来更新客户基础数据表对账标记字段
            List<AcrcFormMarketData> mktList = acrcFormMarketDataService.queryFormMarketData(batchNo, null);
            //如果有拆分记录的，还需要删除拆分记录
            List<AcrcFormSapData> sapList = acrcFormSapDataService.queryFormSapData(batchNo, null);
            if (CollUtil.isNotEmpty(sapList)) {
                List<AcrcFormSapData> splitList = sapList.stream().filter(
                        obj -> 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
                //同步处理对账记录
                AcrcFormBatchHead head = new AcrcFormBatchHead();
                AcrcFormSapData firstSap = sapList.getFirst();
                head.setSalesOrg(firstSap.getSalesOrg());
                head.setCust(firstSap.getSaleTo());
                head.setBu(firstSap.getBu());
                head.setBatchNo(batchNo);
                BatchFormUtils batchFormUtils = new BatchFormUtils();
                batchFormUtils.disposeAcctAndSplitRecord(false, head, sapList, splitList);
            }
            acrcFormBatchHeadService.deleteBatchHeadByBatchNo(batchNo);
            acrcFormSapDataService.deleteSapDataByBatchNo(batchNo);
            acrcFormMarketDataService.deleteMarketDataByBatchNo(batchNo);
            acrcFormMatchedDataService.deleteMatchedDataByBatchNo(batchNo);
            // 卖场删除数据表，根据对账批次号批量更新：标记删除
            acrcFormMarketDataDeleService.update(new LambdaUpdateWrapper<AcrcFormMarketDataDele>()
                    .set(AcrcFormMarketDataDele::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_DELETED)
                    .set(AcrcFormMarketDataDele::getDeleteReason, markDeleReason)
                    .set(AcrcFormMarketDataDele::getDeleteBy, deleBy)
                    .set(AcrcFormMarketDataDele::getDeleteTime, DateUtils.getTime())
                    .set(AcrcFormMarketDataDele::getIsDelete, 1)
                    .eq(AcrcFormMarketDataDele::getBatchNo, batchNo));
            if (CollUtil.isNotEmpty(mktList)) {
                // 在卖场对账数据删除表中存在标记删除的卖场数据
                Date pageLoadingTime = MatchUtil.getPageLoadingTime(batchNo);
                // 数据转换
                List<AcrcFormMarketDataDele> marketDataDeleList = new ArrayList<>();
                for(AcrcFormMarketData item : mktList){
                    AcrcFormMarketDataDele tempData = new AcrcFormMarketDataDele();
                    BeanUtils.copyProperties(item, tempData);
                    tempData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_DELETED);
                    tempData.setDeleteBy(deleBy);
                    tempData.setDeleteReason(markDeleReason);
                    tempData.setDeleteTime(DateUtils.getTime());
                    tempData.setIsDelete(1);
                    tempData.setUpdateBy(username);
                    tempData.setUpdateTime(nowDate);
                    tempData.setPageLoadingTime(pageLoadingTime);
                    tempData.setMtchMode(MatchConstant.MTCH_MODE_USER);
                    marketDataDeleList.add(tempData);
                }
                // 保存删除数据
                acrcFormMarketDataDeleService.saveBatch(marketDataDeleList, 1000);
            }

            //记录日志
            BatchFormUtils.saveAcctLog(
                    batchNo, null,
                    AcrcConstant.LOG_OP_TYPE_DELE_BATCH,
                    "对账批次整单标记删除成功！", AcrcConstant.MSG_TYPE_INFO);
            log.info("对账批次：{}，整单标记删除处理结束！", batchNo);
        } catch (Exception e) {
            log.error("对账批次：{}，整单标记删除异常", batchNo, e);
            BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_DELE_BATCH,
                    "对账批次整单标记删除异常！", AcrcConstant.MSG_TYPE_ERROR);
            throw new ServiceException(MessageFormat.format("删除对账批次数据异常：{0}", e.toString()));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void replaceBatchForm(String batchNo, String mergeBatchNo) {
        //合并对账需要删除被合并的批次抬头，我司数据，客户数据需要更新对账批次号
        log.info("对账批次：{}，整单替换为{}处理开始！", mergeBatchNo, batchNo);

        //客户数据
        List<AcrcFormMarketData> mktList = acrcFormMarketDataService.queryFormMarketDataFromMaster(mergeBatchNo, null);
        if(CollUtil.isNotEmpty(mktList)){
            mktList.forEach(item  -> item.setBatchNo(batchNo));
        }
        //我司数据
        List<AcrcFormSapData> sapList = acrcFormSapDataService.queryFormSapDataFromMaster(mergeBatchNo, null);
        if(CollUtil.isNotEmpty(sapList)){
            sapList.forEach(item  -> item.setBatchNo(batchNo));
        }
        //标记删除数据
        List<AcrcFormMarketDataDele> marketDataDeleList = acrcFormMarketDataDeleService.queryDataFromMaster(mergeBatchNo, null);
        if(CollUtil.isNotEmpty(marketDataDeleList)){
            marketDataDeleList.forEach(item  -> item.setBatchNo(batchNo));
        }

        /*
         * 处理被合并批次的分组号,要区分已匹配和未匹配:
         * 如果是已匹配的，只要保证分组号和要加入的批次分组号不重复即可；
         * 如果是未匹配的，需要根据要加入批次的对账规则，重新分组；
         */

        //如果合并后我司数据按新的对账规则匹配不上，是需要删除数据的
        List<AcrcFormSapData> deleSapList = new ArrayList<>();
        handleMergedBatchGrpNo(batchNo, mergeBatchNo, mktList, sapList, deleSapList);

        //数据库处理
        acrcFormBatchHeadService.deleteBatchHeadByBatchNo(mergeBatchNo);

        if (CollUtil.isNotEmpty(sapList)) {
            acrcFormSapDataService.coverSapData(sapList);
        }
        if (CollUtil.isNotEmpty(mktList)) {
            acrcFormMarketDataService.coverMarketData(mktList);
        }
        if (CollUtil.isNotEmpty(marketDataDeleList)) {
            acrcFormMarketDataDeleService.coverMarketDataDele(marketDataDeleList);
        }
        if(CollUtil.isNotEmpty(deleSapList)){
            acrcFormSapDataService.removeBatchByIds(deleSapList);
        }
        log.info("对账批次：{}，整单替换为{}处理结束！", mergeBatchNo, batchNo);
    }

    /**
     * @MethodName: handleMergedBatchGrpNo
     * @Description: 处理被合并批次数据的分组号
     * @Author: yangmingrui
     * @Date: 2025/5/20 10:03
     * @param: joinBatchNo 要加入的批次
     * @param: mergeMktList
     * @param: mergeSapList
     */
    private void handleMergedBatchGrpNo(String joinBatchNo, String mergedBatchNo, List<AcrcFormMarketData> mergeMktList,
                                        List<AcrcFormSapData> mergeSapList, List<AcrcFormSapData> deleSapList) {
        /*
         * 处理被合并批次的分组号,要区分已匹配和未匹配:
         * 如果是已匹配的，只要保证分组号和要加入的批次分组号不重复即可；
         * 如果是未匹配的，需要根据要加入批次的对账规则，重新分组；
         */
        AcrcFormBatchHead joinBatchHead = acrcFormBatchHeadService.queryFormBatchHeadFromMaster(joinBatchNo);
        if (ObjectUtil.isNotEmpty(joinBatchHead)) {
            //分别获取要加入的批次和被合并的批次中分组号的已匹配状态
            Map<Integer, Boolean> joinBtchGrpStatusMap = getGrpStatus(joinBatchNo);
            Map<Integer, Boolean> mergeBtchGrpStatusMap = getGrpStatus(mergedBatchNo);

            String batchNo = joinBatchHead.getBatchNo();
            String saleOrg = joinBatchHead.getSalesOrg();
            String cust = joinBatchHead.getCust();
            String bu = joinBatchHead.getBu();

            //查询物料扩展映射表
            Map<String, Integer> mrtlMap = BatchFormUtils.getMrtlMap(saleOrg, cust, bu);
            //查询已有的mtchKey对应grpNo关系
            Map<String, Integer> grpNoMap = BatchFormUtils.getGrpNoMap(batchNo, true);
            //记录已匹配的数据，分组号替换成了什么，A-B
            Map<Integer, Integer> replaceMap = new HashMap<>();

            //处理卖场数据
            for (AcrcFormMarketData bean : mergeMktList) {
                String sourceType = bean.getSourceType();
                Integer grpNo = NumberUtil.nullToZero(bean.getGroupNo());
                if (AcrcConstant.ACCT_DATA_SOURCE_UNMATCH.equals(sourceType)) {
                    //未匹配数据处理
                    //1、先判断原来的分组是不是量差已匹配
                    if (mergeBtchGrpStatusMap.containsKey(grpNo) && mergeBtchGrpStatusMap.get(grpNo)) {
                        //是已匹配,那为了保持原有的匹配关系，需要生成一个新的分组号
                        Integer newGrpNo = null;
                        if (replaceMap.containsKey(grpNo)) {
                            newGrpNo = replaceMap.get(grpNo);
                        } else {
                            //如果是已匹配数据，需要保证原来的匹配关系，那一定是生成一个新的分组号,genNew=true
                            String acctKey = bean.getMtchKey();
                            newGrpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, true);
                            replaceMap.put(grpNo, newGrpNo);
                        }
                        bean.setMtchKey(newGrpNo + "");
                        bean.setVirtualNo(newGrpNo + "");
                        bean.setGroupNo(newGrpNo);
                    } else {
                        //原分组不是量差已匹配
                        //根据要加入的批次的对账规则，生成新的对账key，按照对账acctKey获取在新的批次中的分组号
                        String acctKey = BatchFormUtils.getAcctKey(joinBatchHead, AcrcConstant.ACCT_DATA_TYPE_MARKET, bean, mrtlMap, true);
                        Integer newGrpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, false);
                        //判断要加入的分组号是不是已匹配的，如果是已匹配的，那不能加入相同分组，需要保证原来已匹配数据完整性关系
                        if (joinBtchGrpStatusMap.containsKey(newGrpNo) && joinBtchGrpStatusMap.get(newGrpNo)) {
                            if (replaceMap.containsKey(grpNo)) {
                                newGrpNo = replaceMap.get(grpNo);
                            } else {
                                //如果是已匹配数据，需要保证原来的匹配关系，那一定是生成一个新的分组号,genNew=true
                                newGrpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, true);
                                replaceMap.put(grpNo, newGrpNo);
                            }
                            bean.setMtchKey(newGrpNo + "");
                            bean.setVirtualNo(newGrpNo + "");
                            bean.setGroupNo(newGrpNo);
                        } else {
                            //原分组不是量差已匹配,要加入的分组也不是已匹配
                            bean.setMtchKey(acctKey);
                            bean.setVirtualNo(null);
                            bean.setGroupNo(newGrpNo);
                        }
                    }
                } else if (AcrcConstant.ACCT_DATA_SOURCE_MATCHED.equals(sourceType)) {
                    //已匹配数据处理，需要保持原有的匹配关系
                    Integer newGrpNo = null;
                    if (replaceMap.containsKey(grpNo)) {
                        newGrpNo = replaceMap.get(grpNo);
                    } else {
                        //如果是已匹配数据，需要保证原来的匹配关系，那一定是生成一个新的分组号,genNew=true
                        String acctKey = bean.getMtchKey();
                        newGrpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, true);
                        replaceMap.put(grpNo, newGrpNo);
                    }
                    bean.setMtchKey(newGrpNo + "");
                    bean.setVirtualNo(newGrpNo + "");
                    bean.setGroupNo(newGrpNo);
                }
            }

            //处理我司数据
            for (int i = mergeSapList.size() - 1; i >= 0; i--) {
                AcrcFormSapData bean = mergeSapList.get(i);
                String sourceType = bean.getSourceType();
                Integer grpNo = NumberUtil.nullToZero(bean.getGroupNo());
                if (AcrcConstant.ACCT_DATA_SOURCE_UNMATCH.equals(sourceType)) {
                    //未匹配数据处理
                    //1、先判断原来的分组是不是量差已匹配
                    if (mergeBtchGrpStatusMap.containsKey(grpNo) && mergeBtchGrpStatusMap.get(grpNo)) {
                        //是已匹配,那为了保持原有的匹配关系，需要生成一个新的分组号
                        Integer newGrpNo = null;
                        if (replaceMap.containsKey(grpNo)) {
                            newGrpNo = replaceMap.get(grpNo);
                        } else {
                            //如果是已匹配数据，需要保证原来的匹配关系，那一定是生成一个新的分组号,genNew=true
                            String acctKey = bean.getMtchKey();
                            newGrpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, true);
                            replaceMap.put(grpNo, newGrpNo);
                        }
                        bean.setMtchKey(newGrpNo + "");
                        bean.setVirtualNo(newGrpNo + "");
                        bean.setGroupNo(newGrpNo);
                    }else{
                        String acctKey = BatchFormUtils.getAcctKey(joinBatchHead, AcrcConstant.ACCT_DATA_TYPE_SAP, bean, mrtlMap, true);
                        ////根据要加入的批次的对账规则，生成新的对账key，然后判断acctkey是否存在
                        if(grpNoMap.containsKey(acctKey)){
                            Integer newGrpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, false);
                            //判断要加入的分组号是不是已匹配的，如果是已匹配的，那不能加入相同分组，需要保证原来已匹配数据完整性关系
                            if (joinBtchGrpStatusMap.containsKey(newGrpNo) && joinBtchGrpStatusMap.get(newGrpNo)) {
                                if (replaceMap.containsKey(grpNo)) {
                                    newGrpNo = replaceMap.get(grpNo);
                                } else {
                                    //如果是已匹配数据，需要保证原来的匹配关系，那一定是生成一个新的分组号,genNew=true
                                    newGrpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, true);
                                    replaceMap.put(grpNo, newGrpNo);
                                }
                                bean.setMtchKey(newGrpNo + "");
                                bean.setVirtualNo(newGrpNo + "");
                                bean.setGroupNo(newGrpNo);
                            } else {
                                //原分组不是量差已匹配,要加入的分组也不是已匹配
                                bean.setMtchKey(acctKey);
                                bean.setVirtualNo(null);
                                bean.setGroupNo(newGrpNo);
                            }
                        }else{
                            //如果acctKey不存在，说明是我司单边数据，需要删除
                            mergeSapList.remove(bean);
                            deleSapList.add(bean);
                        }
                    }
                } else if (AcrcConstant.ACCT_DATA_SOURCE_MATCHED.equals(sourceType)) {
                    //我司数据的分组号一定是和卖场数据一样的
                    Integer newGrpNo = replaceMap.get(grpNo);
                    bean.setMtchKey(newGrpNo + "");
                    bean.setVirtualNo(newGrpNo + "");
                    bean.setGroupNo(newGrpNo);
                }
            }
        }
    }

    /* *
     * @MethodName: getGrpStatus
     * @Description: 获取批次分组已匹配状态
     * @Author: yangmingrui
     * @Date: 2025/8/13 9:41
     * @param: batchNo
     * @return: java.util.Map<java.lang.Integer,java.lang.Boolean>
     */
    private Map<Integer, Boolean> getGrpStatus(String batchNo){
        //合并对账时，如果原批次分组是已匹配的（包括真正已匹配和量差已匹配），则匹配关系保持原样，即使加入的合并批次数据对账关键字一样，也要生成新的分组号
        if(StringUtils.isEmpty(batchNo)){
            return new HashMap<>();
        }
        //分组号对应的已匹配状态，key-分组号；value-是否已匹配
        Map<Integer, Boolean> grpStatus = new HashMap<>();

        AcrcFormBatchHead batchHead = acrcFormBatchHeadService.queryFormBatchHeadFromMaster(batchNo);
        if(ObjectUtil.isEmpty(batchHead)){
            return new HashMap<>();
        }

        //客户数据
        List<AcrcFormMarketData> mktList = acrcFormMarketDataService.queryFormMarketDataFromMaster(batchNo, null);
        Map<Integer, List<AcrcFormMarketData>> mktMap = new HashMap<>();
        if(CollUtil.isNotEmpty(mktList)){
            mktMap = mktList.stream().collect(Collectors.groupingBy(AcrcFormMarketData::getGroupNo));
        }
        //我司数据
        List<AcrcFormSapData> sapList = acrcFormSapDataService.queryFormSapDataFromMaster(batchNo, null);
        Map<Integer, List<AcrcFormSapData>> sapMap = new HashMap<>();
        if(CollUtil.isNotEmpty(sapList)){
            sapMap = sapList.stream().collect(Collectors.groupingBy(AcrcFormSapData::getGroupNo));
        }

        for (Map.Entry<Integer, List<AcrcFormMarketData>> entry : mktMap.entrySet()) {
            Integer grpNo = entry.getKey();
            List<AcrcFormMarketData> mktGrpList = entry.getValue();
            if(CollUtil.isNotEmpty(mktGrpList)){
                if(mktGrpList.stream().anyMatch(obj -> StringUtils.equals(AcrcConstant.ACCT_DATA_SOURCE_MATCHED, obj.getSourceType()))){
                    grpStatus.put(grpNo, true);
                }else{
                    List<AcrcFormSapData> sapGrpList = sapMap.get(grpNo);
                    if(CollUtil.isNotEmpty(sapGrpList)){
                        //判断是否存在量差
                        if(BatchFormUtils.hasQuanDiff(batchHead.getBalanceCompareNumberType(), sapGrpList, mktGrpList)){
                            //存在量差
                            grpStatus.put(grpNo, false);
                        }else{
                            //不存在量差
                            grpStatus.put(grpNo, true);
                        }
                    }else{
                        //分组号下不存在我司数据，客户单边
                        grpStatus.put(grpNo, false);
                    }
                }
            }
        }
        return grpStatus;
    }

    public static Integer getMtchedDataGrpNo(Map<String, Integer> map, String acctKey, Integer oldGrpNo) {
        Integer grpNo = oldGrpNo;
        if (ObjectUtil.isNotEmpty(map)) {
            if (map.containsValue(grpNo)) {
                // 使用Stream API找到最大值
                Optional<Integer> maxValueOptional = map.values().stream()
                        .max(Integer::compareTo);

                if (maxValueOptional.isPresent()) {
                    int maxValue = maxValueOptional.get();
                    grpNo = maxValue + 1;
                }

                //重新生成的分组编号放入map
                map.put(acctKey, grpNo);
            }else{
                map.put(acctKey, grpNo);
            }
        } else {
            //如果Map为空，则生成一个，并将数据放入map
            map = new HashMap<>();
            map.put(acctKey, grpNo);
        }
        return grpNo;
    }

    /**
     * @Description 获取最新分组号
     * @param batchNo 对账批次号
     * @return java.lang.Integer
     * @Author xinpu
     * @Date 2024-09-23 16:18
     */
    private Integer getNewGroupNo(String batchNo) {
        List<AcrcFormMarketData> marketData = acrcFormMarketDataService.list(new LambdaQueryWrapper<AcrcFormMarketData>()
                .select(AcrcFormMarketData::getGroupNo)
                .eq(AcrcFormMarketData::getBatchNo, batchNo)
                .orderByDesc(AcrcFormMarketData::getGroupNo)
                .last("limit 1"));
        int maxGroupNo = 1;
        if (CollUtil.isNotEmpty(marketData)) {
            maxGroupNo = marketData.getFirst().getGroupNo() + 1;
        }
        return maxGroupNo;
    }

    /**
     * @Description 查询对账平台卖场数据
     * @param batchNo 对账批次号
     * @param groupNoList 分组号清单
     * @return java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     * @Author xinpu
     * @Date 2024-05-10 10:16
     */
    private List<AcrcFormMarketData> getMarketDataByGroupNo(String batchNo, List<Integer> groupNoList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        return acrcFormMarketDataService.list(new LambdaQueryWrapper<AcrcFormMarketData>()
                .eq(AcrcFormMarketData::getBatchNo, batchNo)
                .and(wrapper -> ListUtil.partition(groupNoList, 1000)
                        .forEach(list -> wrapper.or().in(AcrcFormMarketData::getGroupNo, list))));
    }

    /**
     * @Description 查询对账平台我司数据
     * @param batchNo 对账批次号
     * @param groupNoList 分组号清单
     * @return java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     * @Author xinpu
     * @Date 2024-05-10 10:15
     */
    private List<AcrcFormSapData> getSapDataByGroupNo(String batchNo, List<Integer> groupNoList) {
        return acrcFormSapDataService.list(new LambdaQueryWrapper<AcrcFormSapData>()
                .eq(AcrcFormSapData::getBatchNo, batchNo)
                .and(wrapper -> ListUtil.partition(groupNoList, 1000)
                        .forEach(list -> wrapper.or().in(AcrcFormSapData::getGroupNo, list))));
    }

    private void handleDeleSapData(List<AcrcFormSapData> sapList){
        //对账我司数据保存时，如果之前前端删除过，则重新加入需要删除记录
        if(CollUtil.isEmpty(sapList)){
            return;
        }
        String vkorg = sapList.getFirst().getSalesOrg();
        String cust = sapList.getFirst().getSaleTo();
        String bu = sapList.getFirst().getBu();
        List<AcrcFormSapDataDele> deleList = acrcFormSapDataDeleService.getDeleSapData(vkorg, cust, bu, null);
        if(CollUtil.isEmpty(deleList)){
            return;
        }
        Set<String> sapKeys = sapList.stream()
                .map(x ->String.join(AcrcConstant.STR_CONNECTOR, x.getBolNo(), x.getBolItemNo(),
                        x.getZdfBolNo(), x.getZdfBolItemNo()))
                .collect(Collectors.toSet());

        List<AcrcFormSapDataDele> result = deleList.stream().filter(x -> sapKeys.contains(String.join(
                AcrcConstant.STR_CONNECTOR, x.getBolNo(), x.getBolItemNo(), x.getZdfBolNo(), x.getZdfBolItemNo()))).toList();

        if(CollUtil.isNotEmpty(result)){
            acrcFormSapDataDeleService.removeBatchByIds(result);
        }
    }
}

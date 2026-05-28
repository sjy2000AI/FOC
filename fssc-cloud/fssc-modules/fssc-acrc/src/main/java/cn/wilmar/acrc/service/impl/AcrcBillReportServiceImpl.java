package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.service.IAcrcBillReportService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.bean.BeanUtils;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.system.api.domain.SysUser;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description: 开票跟踪报表
 * @Author: liuliwen
 * @Date: 2024-10-29 14:30
 * @Version: v1.0
 **/
@Service
public class AcrcBillReportServiceImpl implements IAcrcBillReportService {

    private final IAcrcMdmService acrcMdmService;

    private final AcrcBillReportService acrcBillReportService;

    public AcrcBillReportServiceImpl(IAcrcMdmService acrcMdmService, AcrcBillReportService acrcBillReportService) {
        this.acrcMdmService = acrcMdmService;
        this.acrcBillReportService = acrcBillReportService;
    }

    /**
     * @param param 对账批次号
     * @return boolean 处理结果
     * @Description 查询我司未开票明细表
     * @Author liuliwen
     * @Date 2024-10-29 14:35
     */
    @Deprecated
    @Override
    public TableDataInfo<AcrcInvReport> getInvcngOurcmpny(AcrcInvReportFilter param) {
        TableDataInfo<AcrcInvReport> res = new TableDataInfo<>();
        //设置入参
        AcrcInvcngOurcmpnyReq filter = new AcrcInvcngOurcmpnyReq();
        BeanUtils.copyProperties(param, filter);
        //默认第一页
        int pageNo = filter.getPageNo() == null ? 1 : filter.getPageNo();
        filter.setPageNo(pageNo);
        if (pageNo == 1) {
            filter.setShowTotal(true);
        }
        //设置域账号
        SysUser sysUser = acrcMdmService.queryCurrentUser();
        if (ObjectUtil.isNotEmpty(sysUser)) {
            //获取域账号
            filter.setAd(sysUser.getUserName());
        }
        //设置查询条件
        filter.setCustomerPurchaseOrderNo(param.getCstmrPrchseOrdnum());
        filter.setReconciliationBatchNo(param.getAcctrecnclBatchnum());
        //应对账日期：日期格式yyyy-MM-dd_yyyy-MM-dd或者yyyy-MM-dd HH:mm:ss_yyyy-MM-dd HH:mm:ss
        List<String> responseReconciliationDateList = param.getResponseReconciliationDate();
        if (CollectionUtil.isNotEmpty(responseReconciliationDateList)) {
            filter.setResponseReconciliationDate(MessageUtil.getMessage(AcrcConstant.DELIMITER_UNDERLINE,
                    responseReconciliationDateList.get(0), responseReconciliationDateList.get(1)));
        }
        //固定交票日：日期格式yyyy-MM-dd_yyyy-MM-dd或者yyyy-MM-dd HH:mm:ss_yyyy-MM-dd HH:mm:ss
        List<String> invoiceDateList = param.getInvoiceDate();
        if (CollectionUtil.isNotEmpty(invoiceDateList)) {
            filter.setInvoiceDate(MessageUtil.getMessage(AcrcConstant.DELIMITER_UNDERLINE,
                    invoiceDateList.get(0), invoiceDateList.get(1)));
        }
        //查询
        AcrcInvcngOurcmpny dbInfo = acrcBillReportService.getInvcngOurcmpny(filter);
        if (dbInfo != null && CollectionUtil.isNotEmpty(dbInfo.getData())) {
            res.setTotal(dbInfo.getTotal());
            res.setPageNo(pageNo);
            res.setPageSize(filter.getPageSize());
            List<AcrcInvcngOurcmpnyItem> dataList = dbInfo.getData();
            List<AcrcInvReport> resList = new ArrayList<>();
            dataList.forEach(item -> {
                AcrcInvReport resDto = new AcrcInvReport();
                BeanUtils.copyProperties(item, resDto);
                resList.add(resDto);
            });
            res.setRows(resList);
        }
        return res;
    }

    @Override
    public AcrcInvcngOurcmpny getOurCompanyUnInvoice(AcrcInvReportFilter param) {
        //设置入参
        AcrcInvcngOurcmpnyReq filter = new AcrcInvcngOurcmpnyReq();
        buildOurCompanyUnInvoiceFilter(param, filter);
        //默认第一页
        int pageNo = filter.getPageNo() == null ? 1 : filter.getPageNo();
        filter.setPageNo(pageNo);
        if (pageNo == 1) {
            filter.setShowTotal(true);
        }
        //查询
        return acrcBillReportService.getInvcngOurcmpny(filter);
    }

    /**
     * @param param 查询条件
     * @return 查询结果
     * @Description 查询我司所有未开票明细表
     * @Author liuliwen
     * @Date 2024-10-29 14:35
     */
    @Override
    public List<AcrcInvcngOurcmpnyItem> getInvcngOurcmpnyAll(AcrcInvReportFilter param) {
        List<AcrcInvcngOurcmpnyItem> resList = new ArrayList<>();
        //设置入参
        AcrcInvcngOurcmpnyReq filter = new AcrcInvcngOurcmpnyReq();
        buildOurCompanyUnInvoiceFilter(param, filter);
        //默认第一页
        filter.setPageNo(1);
        filter.setPageSize(1000);
        filter.setShowTotal(false);
        AcrcInvcngOurcmpny dbInfo = acrcBillReportService.getInvcngOurcmpny(filter);
        if (dbInfo == null || CollectionUtil.isEmpty(dbInfo.getData())) {
            return resList;
        }
        List<AcrcInvcngOurcmpnyItem> dataList = dbInfo.getData();
        resList.addAll(dataList);
        while (dataList.size() == filter.getPageSize()) {
            filter.setPageNo(filter.getPageNo() + 1);
            dbInfo = acrcBillReportService.getInvcngOurcmpny(filter);
            if (dbInfo == null) {
                break;
            }
            dataList = dbInfo.getData();
            if (CollectionUtil.isEmpty(dataList)) {
                break;
            }
            resList.addAll(dataList);
        }
        return resList;
    }

    /**
     * 我司为开票明细查询条件转换
     *
     * @param param  前端传入的查询条件
     * @param filter 调用MULE接口的查询条件
     * @return: void
     * @author: zhanliangliang
     * @time: 2025/6/11 13:46
     */
    private void buildOurCompanyUnInvoiceFilter(AcrcInvReportFilter param, AcrcInvcngOurcmpnyReq filter) {
        BeanUtils.copyProperties(param, filter);
        //设置查询条件
        filter.setCustomerPurchaseOrderNo(param.getCstmrPrchseOrdnum());
        filter.setReconciliationBatchNo(param.getAcctrecnclBatchnum());
        //应对账日期：日期格式yyyy-MM-dd_yyyy-MM-dd或者yyyy-MM-dd HH:mm:ss_yyyy-MM-dd HH:mm:ss
        List<String> responseReconciliationDateList = param.getResponseReconciliationDate();
        if (CollUtil.isNotEmpty(responseReconciliationDateList)) {
            filter.setResponseReconciliationDate(MessageUtil.getMessage(AcrcConstant.DELIMITER_UNDERLINE,
                    responseReconciliationDateList.get(0), responseReconciliationDateList.get(1)));
        }
        //固定交票日：日期格式yyyy-MM-dd_yyyy-MM-dd或者yyyy-MM-dd HH:mm:ss_yyyy-MM-dd HH:mm:ss
        List<String> invoiceDateList = param.getInvoiceDate();
        if (CollUtil.isNotEmpty(invoiceDateList)) {
            filter.setInvoiceDate(MessageUtil.getMessage(AcrcConstant.DELIMITER_UNDERLINE,
                    invoiceDateList.get(0), invoiceDateList.get(1)));
        }
    }

    /**
     * @param param 对账批次号
     * @return boolean 处理结果
     * @Description 查询我司未开票明细表汇总
     * @Author liuliwen
     * @Date 2024-10-29 14:35
     */
    @Deprecated
    @Override
    public TableDataInfo<AcrcInvReport> getInvcngOurcmpnySum(AcrcInvReportFilter param) {
        TableDataInfo<AcrcInvReport> res = new TableDataInfo<>();
        //设置入参
        AcrcInvcngOurcmpnySumReq filter = new AcrcInvcngOurcmpnySumReq();
        BeanUtils.copyProperties(param, filter);
        //默认第一页
        int pageNo = filter.getPageNo() == null ? 1 : filter.getPageNo();
        filter.setPageNo(pageNo);
        if (pageNo == 1) {
            filter.setShowTotal(true);
        }
        //设置查询条件
        filter.setArrivalRegularInvoicingDateNumDays(param.getDaysToFixedInvoiceDate());
        filter.setOrderSalesOrganizationCode(param.getSalesOrgCode());
        filter.setOrderSalesOrganizationDescription(param.getSalesOrgDescription());
        filter.setManagementBusinessUnitCode(param.getBusinessUnitCode());
        filter.setManagementBusinessUnitDescription(param.getBusinessUnitDescription());
        filter.setMainCustomerBillingGroupDescription(param.getGroupName());
        filter.setOrderBillingSystemCode(param.getSystemCode());
        filter.setOrderBillingSystemDescription(param.getSystemDescription());
        filter.setDeliverySoldToCode(param.getCustomerCode());
        filter.setDeliverySoldToName(param.getCustomerName());
        filter.setInvoicingPreset(param.getIsInvoicePreIssued());
        filter.setAccountReconciliationBatchNumber(param.getAcctrecnclBatchnum());
        //应对账日期：日期格式yyyy-MM-dd_yyyy-MM-dd或者yyyy-MM-dd HH:mm:ss_yyyy-MM-dd HH:mm:ss
        List<String> responseReconciliationDateList = param.getResponseReconciliationDate();
        if (CollectionUtil.isNotEmpty(responseReconciliationDateList)) {
            filter.setResponseAccountReconciliationDate(MessageUtil.getMessage(AcrcConstant.DELIMITER_UNDERLINE,
                    responseReconciliationDateList.get(0), responseReconciliationDateList.get(1)));
        }
        //固定交票日：日期格式yyyy-MM-dd_yyyy-MM-dd或者yyyy-MM-dd HH:mm:ss_yyyy-MM-dd HH:mm:ss
        List<String> invoiceDateList = param.getInvoiceDate();
        if (CollectionUtil.isNotEmpty(invoiceDateList)) {
            filter.setInvoicingDate(MessageUtil.getMessage(AcrcConstant.DELIMITER_UNDERLINE,
                    invoiceDateList.get(0), invoiceDateList.get(1)));
        }
        //查询
        AcrcInvcngOurcmpnySum dbInfo = acrcBillReportService.getInvcngOurcmpnySum(filter);
        if (dbInfo != null && CollectionUtil.isNotEmpty(dbInfo.getData())) {
            res.setTotal(dbInfo.getTotal());
            res.setPageNo(pageNo);
            res.setPageSize(filter.getPageSize());
            List<AcrcInvcngOurcmpnySumItem> dataList = dbInfo.getData();
            List<AcrcInvReport> resList = new ArrayList<>();
            dataList.forEach(item -> {
                AcrcInvReport resDto = new AcrcInvReport();
                BeanUtils.copyProperties(item, resDto);
                resList.add(resDto);
            });
            res.setRows(resList);
        }
        return res;
    }

    @Override
    public AcrcInvcngOurcmpnySum getOurCompanyUnInvoiceSum(AcrcInvReportFilter param) {
        //设置入参
        AcrcInvcngOurcmpnySumReq filter = new AcrcInvcngOurcmpnySumReq();
        buildOurCompanyUnInvoiceSum(param, filter);
        //默认第一页
        int pageNo = filter.getPageNo() == null ? 1 : filter.getPageNo();
        filter.setPageNo(pageNo);
        if (pageNo == 1) {
            filter.setShowTotal(true);
        }
        //查询
        return acrcBillReportService.getInvcngOurcmpnySum(filter);
    }

    /**
     * @param param 查询条件
     * @return 查询结果
     * @Description 查询我司所有未开票明细表汇总
     * @Author liuliwen
     * @Date 2024-10-29 14:35
     */
    @Override
    public List<AcrcInvcngOurcmpnySumItem> getInvcngOurcmpnySumAll(AcrcInvReportFilter param) {
        List<AcrcInvcngOurcmpnySumItem> resList = new ArrayList<>();
        //设置入参
        AcrcInvcngOurcmpnySumReq filter = new AcrcInvcngOurcmpnySumReq();
        buildOurCompanyUnInvoiceSum(param, filter);
        //默认第一页
        filter.setPageNo(1);
        filter.setPageSize(1000);
        filter.setShowTotal(false);
        //查询
        AcrcInvcngOurcmpnySum dbInfo = acrcBillReportService.getInvcngOurcmpnySum(filter);
        if (dbInfo == null || CollUtil.isEmpty(dbInfo.getData())) {
            return resList;
        }
        List<AcrcInvcngOurcmpnySumItem> dataList = dbInfo.getData();
        resList.addAll(dataList);
        while (dataList.size() == filter.getPageSize()) {
            filter.setPageNo(filter.getPageNo() + 1);
            dbInfo = acrcBillReportService.getInvcngOurcmpnySum(filter);
            if (dbInfo == null) {
                break;
            }
            dataList = dbInfo.getData();
            if (CollUtil.isEmpty(dataList)) {
                break;
            }
            resList.addAll(dataList);
        }
        return resList;
    }

    private void buildOurCompanyUnInvoiceSum(AcrcInvReportFilter param, AcrcInvcngOurcmpnySumReq filter) {
        BeanUtils.copyProperties(param, filter);
        //设置查询条件
        filter.setArrivalRegularInvoicingDateNumDays(param.getDaysToFixedInvoiceDate());
        filter.setOrderSalesOrganizationCode(param.getSalesOrgCode());
        filter.setOrderSalesOrganizationDescription(param.getSalesOrgDescription());
        filter.setManagementBusinessUnitCode(param.getBusinessUnitCode());
        filter.setManagementBusinessUnitDescription(param.getBusinessUnitDescription());
        filter.setMainCustomerBillingGroupDescription(param.getGroupName());
        filter.setOrderBillingSystemCode(param.getSystemCode());
        filter.setOrderBillingSystemDescription(param.getSystemDescription());
        filter.setDeliverySoldToCode(param.getCustomerCode());
        filter.setDeliverySoldToName(param.getCustomerName());
        filter.setInvoicingPreset(param.getIsInvoicePreIssued());
        filter.setAccountReconciliationBatchNumber(param.getAcctrecnclBatchnum());
        //应对账日期：日期格式yyyy-MM-dd_yyyy-MM-dd或者yyyy-MM-dd HH:mm:ss_yyyy-MM-dd HH:mm:ss
        List<String> responseReconciliationDateList = param.getResponseReconciliationDate();
        if (CollUtil.isNotEmpty(responseReconciliationDateList)) {
            filter.setResponseAccountReconciliationDate(MessageUtil.getMessage(AcrcConstant.DELIMITER_UNDERLINE,
                    responseReconciliationDateList.get(0), responseReconciliationDateList.get(1)));
        }
        //固定交票日：日期格式yyyy-MM-dd_yyyy-MM-dd或者yyyy-MM-dd HH:mm:ss_yyyy-MM-dd HH:mm:ss
        List<String> invoiceDateList = param.getInvoiceDate();
        if (CollUtil.isNotEmpty(invoiceDateList)) {
            filter.setInvoicingDate(MessageUtil.getMessage(AcrcConstant.DELIMITER_UNDERLINE,
                    invoiceDateList.get(0), invoiceDateList.get(1)));
        }
    }

    @Deprecated
    @Override
    public TableDataInfo<AcrcInvReport> getInvAcctrecnclCstmr(AcrcInvReportFilter param) {
        TableDataInfo<AcrcInvReport> res = new TableDataInfo<>();
        //设置入参
        AcrcInvAcctrecnclCstmrReq filter = new AcrcInvAcctrecnclCstmrReq();
        buildCustomerUnAcctFileter(param, filter);
        //查询
        AcrcInvAcctrecnclCstmr dbInfo = acrcBillReportService.getInvAcctrecnclCstmr(filter);
        if (dbInfo != null && CollectionUtil.isNotEmpty(dbInfo.getData())) {
            res.setTotal(dbInfo.getTotal());
            res.setPageNo(filter.getPageNo());
            res.setPageSize(filter.getPageSize());
            List<AcrcInvAcctrecnclCstmrItem> dataList = dbInfo.getData();
            List<AcrcInvReport> resList = new ArrayList<>();
            dataList.forEach(item -> {
                AcrcInvReport resDto = new AcrcInvReport();
                BeanUtils.copyProperties(item, resDto);
                resList.add(resDto);
            });
            res.setRows(resList);
        }
        return res;
    }

    /**
     * 构建客户未对账查询条件
     *
     * @param param  前端传入的查询条件
     * @param filter 转换为调用mule接口的查询条件
     * @return: void
     * @author: zhanliangliang
     * @time: 2025/6/11 13:31
     */
    private void buildCustomerUnAcctFileter(AcrcInvReportFilter param, AcrcInvAcctrecnclCstmrReq filter) {
        BeanUtils.copyProperties(param, filter);
        //设置查询条件
        filter.setSalesOrganizationCode(param.getSalesOrgCode());
        filter.setSalesOrganizationDescription(param.getSalesOrgDescription());
        filter.setManagementBusinessUnitCode(param.getBusinessUnitCode());
        filter.setManagementBusinessUnitDescription(param.getBusinessUnitDescription());
        filter.setSettlementOrderNum(param.getSettlementOrderNumber());
        filter.setPurchaseOrderNum(param.getCstmrPrchseOrdnum());
        filter.setSalesOrderNum(param.getSalesOrderNo());
        filter.setSalesDeliveryNum(param.getDeliveryNoteNo());
        filter.setAccountReconcileBatchNum(param.getAcctrecnclBatchnum());
        filter.setBillingGroup(param.getGroupName());
    }

    @Override
    public AcrcInvAcctrecnclCstmr getCustomerUnAcct(AcrcInvReportFilter param) {
        //设置入参
        AcrcInvAcctrecnclCstmrReq filter = new AcrcInvAcctrecnclCstmrReq();
        buildCustomerUnAcctFileter(param, filter);
        int pageNo = filter.getPageNo() == null ? 1 : filter.getPageNo();
        filter.setPageNo(pageNo);
        if (pageNo == 1) {
            filter.setShowTotal(true);
        }
        //查询
        return acrcBillReportService.getInvAcctrecnclCstmr(filter);
    }

    /**
     * @param param 筛选条件
     * @return 筛选结果
     * @Description 获取客户所有未对账
     * @Author liuliwen
     * @Date 2024-10-29 14:35
     */
    @Override
    public List<AcrcInvAcctrecnclCstmrItem> getInvAcctrecnclCstmrAll(AcrcInvReportFilter param) {
        List<AcrcInvAcctrecnclCstmrItem> resList = new ArrayList<>();
        //设置入参
        AcrcInvAcctrecnclCstmrReq filter = new AcrcInvAcctrecnclCstmrReq();

        buildCustomerUnAcctFileter(param, filter);
        //默认第一页
        filter.setPageNo(1);
        filter.setPageSize(1000);
        filter.setShowTotal(false);
        //查询
        AcrcInvAcctrecnclCstmr dbInfo = acrcBillReportService.getInvAcctrecnclCstmr(filter);
        if (dbInfo == null) {
            return resList;
        }
        List<AcrcInvAcctrecnclCstmrItem> dataList = dbInfo.getData();
        if (CollectionUtil.isEmpty(dataList)) {
            return resList;
        }
        resList.addAll(dataList);
        while (dataList.size() == filter.getPageSize()) {
            filter.setPageNo(filter.getPageNo() + 1);
            dbInfo = acrcBillReportService.getInvAcctrecnclCstmr(filter);
            if (dbInfo == null) {
                break;
            }
            dataList = dbInfo.getData();
            if (CollectionUtil.isEmpty(dataList)) {
                break;
            }
            resList.addAll(dataList);
        }
        return resList;
    }

}

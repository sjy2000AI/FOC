package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.*;
import com.ruoyi.common.core.web.page.TableDataInfo;

import java.util.List;

/**
 * @Description: 开票跟踪报表
 * @Author: liuliwen
 * @Date: 2024-10-29 14:30
 * @Version: v1.0
 **/
public interface IAcrcBillReportService {

    /**
     * @param param 查询条件
     * @return 查询结果
     * @Description 查询我司未开票明细表
     * @Author liuliwen
     * @Date 2024-10-29 14:35
     */
    @Deprecated
    TableDataInfo<AcrcInvReport> getInvcngOurcmpny(AcrcInvReportFilter param);

    /**
     * @param param 查询条件
     * @return 查询结果
     * @Description 查询我司未开票明细表
     * @Author liuliwen
     * @Date 2024-10-29 14:35
     */
    AcrcInvcngOurcmpny getOurCompanyUnInvoice(AcrcInvReportFilter param);

    /**
     * @param param 查询条件
     * @return 查询结果
     * @Description 查询我司所有未开票明细表
     * @Author liuliwen
     * @Date 2024-10-29 14:35
     */
    List<AcrcInvcngOurcmpnyItem> getInvcngOurcmpnyAll(AcrcInvReportFilter param);

    /**
     * @param param 查询条件
     * @return 查询结果
     * @Description 查询我司未开票明细表汇总
     * @Author liuliwen
     * @Date 2024-10-29 14:35
     */
    @Deprecated
    TableDataInfo<AcrcInvReport> getInvcngOurcmpnySum(AcrcInvReportFilter param);

    /**
     * @param param 查询条件
     * @return 查询结果
     * @Description 查询我司未开票明细表汇总
     * @Author liuliwen
     * @Date 2024-10-29 14:35
     */
    AcrcInvcngOurcmpnySum getOurCompanyUnInvoiceSum(AcrcInvReportFilter param);

    /**
     * @param param 查询条件
     * @return 查询结果
     * @Description 查询我司所有未开票明细表汇总
     * @Author liuliwen
     * @Date 2024-10-29 14:35
     */
    List<AcrcInvcngOurcmpnySumItem> getInvcngOurcmpnySumAll(AcrcInvReportFilter param);

    /**
     * @param param 查询条件
     * @return 查询结果
     * @Description 查询客户未对账
     * @Author liuliwen
     * @Date 2024-10-29 14:35
     */
    @Deprecated
    TableDataInfo<AcrcInvReport> getInvAcctrecnclCstmr(AcrcInvReportFilter param);

    /**
     * 查询客户未对账明细
     *
     * @param param 查询条件
     * @return: cn.wilmar.acrc.domain.AcrcInvAcctrecnclCstmr
     * @author: zhanliangliang
     * @time: 2025/6/6 16:07
     */
    AcrcInvAcctrecnclCstmr getCustomerUnAcct(AcrcInvReportFilter param);

    /**
     * @param param 筛选条件
     * @return 筛选结果
     * @Description 获取客户所有未对账
     * @Author liuliwen
     * @Date 2024-10-29 14:35
     */
    List<AcrcInvAcctrecnclCstmrItem> getInvAcctrecnclCstmrAll(AcrcInvReportFilter param);

}

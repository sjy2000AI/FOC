package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.IssuedGoldenTaxDetailDto;
import cn.wilmar.acrc.domain.dto.IssuedGoldenTaxQueryDto;
import cn.wilmar.acrc.domain.dto.RedCreditNoteItemDto;
import cn.wilmar.acrc.domain.dto.StacFormCreditInvoiceDto;
import cn.wilmar.acrc.domain.dto.redinvoice.AcrcRedLetterFilterDto;
import cn.wilmar.acrc.domain.vo.StacFormCreditInvoiceExcelVo;
import cn.wilmar.invoice.dto.InvoiceCallback;
import cn.wilmar.invoice.dto.RedConfirmOrderReqCallback;
import cn.wilmar.invoice.dto.SalesInvoiceCallback;
import cn.wilmar.invoice.dto.base.Result;
import com.ruoyi.common.log.annotation.Log;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Description: 红字发票特殊流程业务服务类
 * @Author: xinpu
 * @Date: 2025-11-17 4:49
 * @Version: v1.0
 **/
public interface IStacCreditInvoiceService {
    /**
     * @Description 创建红字发票特殊流程单据
     * @param input 入参
     * @return java.lang.String 业务单号
     */
    String create(StacFormCreditInvoiceDto input);

    /**
     * @Description 根据业务单号查询账扣信息-分页
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.acrc.domain.dto.StacFormCreditInvoiceDto>
     */
    List<StacFormCreditInvoiceDeduction> searchDeductionData(String businessId);

    /**
     * @Description 根据业务单号查询红冲信息-分页
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.acrc.domain.StacFormCreditInvoiceReversal>
     */
    List<StacFormCreditInvoiceReversal> searchReversalData(String businessId);

    /**
     * @Description 根据业务单号查询借贷项明细信息-分页
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.acrc.domain.StacFormCreditInvoiceLoan>
     */
    List<StacFormCreditInvoiceLoan> searchLoanData(String businessId);

    /**
     * @Description 根据业务单号查询合同费用记账明细-分页
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.acrc.domain.StacFormCreditInvoiceContractFee>
     */
    List<StacFormCreditInvoiceContractFee> searchContractFeeData(String businessId);

    /**
     * @Description 更新红字发票特殊流程数据
     * @param input 入参
     * @return java.lang.String
     */
    Boolean update(StacFormCreditInvoiceDto input);

    /**
     * @Description 删除红冲信息
     * @param idList id列表
     * @return java.lang.Boolean
     */
    Boolean deleteReversalData(List<Log> idList);

    /**
     * @Description 刷新红字状态
     * @param businessId 业务单号
     * @return java.lang.Boolean
     */
    Boolean refreshRedStatus(String businessId);

    /**
     * @Description 刷新开票状态
     * @param businessId 业务单号
     * @return java.lang.Boolean
     */
    Boolean refreshBillingStatus(String businessId);

    /**
     * @Description 导出账扣信息
     * @param response 响应
     * @param businessId 业务单号
     * @param input 导出参数
     */
    void exportDeductionData(HttpServletResponse response, String businessId, StacFormCreditInvoiceExcelVo input);

    /**
     * @Description 导出红冲信息
     * @param response 响应
     * @param businessId 业务单号
     * @param input 导出参数
     */
    void exportReversalData(HttpServletResponse response, String businessId, StacFormCreditInvoiceExcelVo input);

    /**
     * @Description 导出借贷项明细信息
     * @param response 响应
     * @param businessId 业务单号
     * @param input 导出参数
     */
    void exportLoanData(HttpServletResponse response, String businessId, StacFormCreditInvoiceExcelVo input);

    /**
     * @Description 导出合同费用记账明细
     * @param response 响应
     * @param businessId 业务单号
     * @param input 导出参数
     */
    void exportContractFeeData(HttpServletResponse response, String businessId, StacFormCreditInvoiceExcelVo input);

    /**
     * @Description 根据业务单号查询业务抬头数据
     * @param businessId 业务单号
     * @return cn.wilmar.acrc.domain.StacFormCreditInvoiceHead
     */
    StacFormCreditInvoiceHead searchBusinessHeadData(String businessId);

    /**
     * @Description 根据业务单号查询红字发票信息
     * @param businessId 业务单号
     * @param filter 查询参数
     * @param stacFormCreditInvoiceHead 业务表头数据
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RedCreditNoteItemDto>
     */
    List<RedCreditNoteItemDto> searchRedCreditNoteData(String businessId,
                                                       AcrcRedLetterFilterDto filter,
                                                       StacFormCreditInvoiceHead stacFormCreditInvoiceHead);

    /**
     * @Description 根据业务单号查询 GoldenTax信息
     * @param businessId 业务单号
     * @param queryDto 查询参数
     * @return java.util.List<cn.wilmar.acrc.domain.dto.IssuedGoldenTaxDetailDto>
     */
    List<IssuedGoldenTaxDetailDto> searchIssuedGoldenTaxData(String businessId, IssuedGoldenTaxQueryDto queryDto);

    /**
     * @Description 确认勾选的红字确认单清单
     * @param businessId 业务单号
     * @param input 红字确认单清单
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RedCreditNoteItemDetailDto>
     */
    Boolean updateRedCreditNoteData(String businessId, List<RedCreditNoteItemDto> input);

    /**
     * @Description 确认勾选的已开金税清单
     * @param businessId 业务单号
     * @param input GoldenTax清单
     * @return java.util.List<cn.wilmar.acrc.domain.dto.IssuedGoldenTaxDetailDto>
     */
    Boolean updateIssuedGoldenTaxData(String businessId, List<IssuedGoldenTaxDetailDto> input);

    /**
     * @Description 01共享（选择红字确认单）节点提交校验
     * @param businessId 业务单号
     * @return java.lang.Boolean
     */
    Boolean validateCreditInvoiceReversal(String businessId);


    /**
     * @Description 处理红字确认单申请结果，对应异步接收接口：YL10032-红字确认单操作结果反馈
     * @param resultData 结果数据
     * @return java.lang.Boolean
     */
    Boolean handleApplyRedInvoiceResult(Result<RedConfirmOrderReqCallback> resultData);


    /**
     * @Description 处理实时开票返回结果，对应异步接收接口：YL10020-4.0自动开具发票反馈
     * @param resultData 结果数据
     * @return java.lang.Boolean
     */
    Boolean handleAutoInvoiceResult(InvoiceCallback resultData);

    /**
     * @Description 接收开票数据结果，对应异步接收接口：YL10019-4.0销项发票反馈
     * @param resultData 结果数据
     * @return java.lang.Boolean
     */
    Boolean handleCreditInvoiceResult(SalesInvoiceCallback resultData);

    /**
     * @Description 根据业务单号查询红字发票信息
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.acrc.domain.dto.RedCreditNoteItemDto>
     */
    StacFormCreditInvoiceHead searchStacCreditInvoiceHeadData(String businessId);
}
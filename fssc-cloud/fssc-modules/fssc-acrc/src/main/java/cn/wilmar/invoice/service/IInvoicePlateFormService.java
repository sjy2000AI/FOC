package cn.wilmar.invoice.service;

import cn.wilmar.invoice.dto.*;
import cn.wilmar.invoice.dto.base.BatchQueryReq;
import cn.wilmar.invoice.dto.base.BatchQueryRes;

import java.util.List;

/**
 * 贴源单服务
 */
public interface IInvoicePlateFormService {
    /**
     * YL21042-贴源单批量主信息查询
     *
     * @param request 请求参数
     * @return 贴源单信息
     */
    BatchQueryRes<PostSourceOrderRes> batchQueryPostSourceOrder(BatchQueryReq request);

    /**
     * YL21041-贴源单单张查询
     *
     * @param request 请求参数
     * @return 贴源单信息
     */
    PostSourceOrderRes queryPostSourceOrder(PostSourceOrderReq request);

    /**
     * YL21048-贴源单批量查询
     *
     * @param request 请求参数
     * @return 贴源单信息
     */
    List<PostSourceOrderRes> batchQueryPostSourceOrderDetail(PostSourceOrderReq request);

    /**
     * YL21040-贴源单上传（异步）
     *
     * @param request 上传参数
     * @return 结果
     */
    PostSourceOrderUploadRes uploadPostSourceOrder(PostSourceOrderUploadReq request);

    /**
     * YL21045-贴源单主信息修改
     *
     * @param request 上传参数
     * @return 结果
     */
    void updatePostSourceOrder(PostSourceOrderUpdateReq request, String businessId);

    /**
     * YL21019-业务单批量主信息查询
     *
     * @param request 请求参数
     * @return 业务单信息
     */
    BatchQueryRes<BizOrderRes> batchQueryBizOrder(BatchQueryReq request);

    /**
     * YL21004-业务单主信息修改
     *
     * @param request 修改参数
     * @return 结果
     */
    BizOrderUpdateRes updateBizOrder(BizOrderUpdateReq request, String businessId);

    /**
     * YL21001-业务单上传
     *
     * @param request 上传参数
     * @return 结果
     */
    Object uploadBizOrder(BizOrderUploadReq request);

    /**
     * YL21030-业务单关联红字确认单
     *
     * @param request 请求参数
     * @return 结果
     */
    BizOrderRelRedConfirmOrderRes bizOrderRelRedConfirmOrder(BizOrderRelRedConfirmOrderReq request);

    /**
     * YL21005-业务单单张查询
     *
     * @param request 请求参数
     * @return 业务单信息
     */
    BizOrderRes queryBizOrder(BizOrderReq request);

    /**
     * YL22004-获取人员token-sso（单点登录)
     *
     * @param request 请求参数
     * @return token
     */
    InvoiceTokenRes getInvoiceToken(InvoiceTokenReq request);

    /**
     * YL10031-红字确认单申请
     *
     * @param request 请求参数
     * @return 结果
     */
    RedConfirmOrderApplyRes redConfirmOrderApply(RedConfirmOrderApplyReq request);

    /**
     * YL10034-红字确认单操作
     *
     * @param request 请求参数
     * @return 结果
     */
    RedConfirmOrderRes redConfirmOrderOpr(RedConfirmOrderReq request);
    /**
     * YL10038-红字确认单批量查询
     *
     * @param request 请求参数
     * @return 结果
     */
    BatchQueryRes batchQueryConfirmOrder(BatchQueryReq request);

    /**
     * YL21043-开票指令申请
     *
     * @param request 请求参数
     * @return 结果
     */
    InvoicingInstructionApplyRes invoiceInstructionApply(InvoicingInstructionApplyReq request);

    /**
     * JC0013-集成开票指令申请
     *
     * @param request 请求参数
     * @return 结果
     */
    InvoicingInstructionApplyRes integrationInvoiceInstructionApply(InvoicingInstructionApplyReq request, String businessId);

    /**
     * YL10037-红字信息表生成PDF
     *
     * @param request 请求参数
     * @return 结果
     */
    RedLetterPdfRes getRedLetterPdf(RedLetterPdfReq request);

    /**
     * JC00010-开票规则新增
     *
     * @param request 请求参数
     */
    void createInvoiceRule(InvoiceRuleReq request);

    /**
     * YL21003-业务单作废
     *
     * @param request 请求参数
     */
    Object cancelBizOrder(BizOrderCancelReq request);

    /**
     * 5.43-销项统一规则查询
     *
     * @param request 请求参数
     * @return 销项统一规则信息
     */
    InvoiceRuleQueryRes querySellerUnifiedRule(InvoiceRuleQueryReq request);

    /**
     * 5.44-销项统一规则启用/停用变更
     *
     * @param request 请求参数
     * @return 是否变更成功
     */
    boolean changeSellerUnifiedRuleStatus(InvoiceRuleStatusChangeReq request);

    /**
     * YL10006-发票红冲(异步)
     *
     * @param request 请求参数
     */
    boolean invoiceRedReversal(RedReverseApplyReq request);

    /**
     * YL21057-贴源单明细开票状态修改
     *
     * @param request 请求参数
     */
    boolean updateInvoiceStatus(InvoiceStatusReq request);
}

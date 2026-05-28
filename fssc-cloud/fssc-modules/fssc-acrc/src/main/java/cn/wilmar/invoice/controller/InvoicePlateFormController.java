package cn.wilmar.invoice.controller;

import cn.wilmar.invoice.dto.*;
import cn.wilmar.invoice.dto.base.BatchQueryReq;
import cn.wilmar.invoice.dto.base.BatchQueryRes;
import cn.wilmar.invoice.service.IInvoicePlateFormService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "开票平台控制器")
@RestController
@RequestMapping("invoicePlateForm")
public class InvoicePlateFormController {
    /**
     * 贴源单服务
     */
    private final IInvoicePlateFormService invoicePlateFormService;

    @Autowired
    public InvoicePlateFormController(IInvoicePlateFormService invoicePlateFormService) {
        this.invoicePlateFormService = invoicePlateFormService;
    }

    @ApiOperation(value = "YL21041-贴源单单张查询")
    @PostMapping("/queryPostSourceOrder")
    public R<PostSourceOrderRes> queryPostSourceOrder(@RequestBody PostSourceOrderReq request) {
        return R.ok(invoicePlateFormService.queryPostSourceOrder(request));
    }

    @ApiOperation(value = "YL21042-贴源单批量主信息查询")
    @PostMapping("/batchQueryPostSourceOrder")
    public R<BatchQueryRes<PostSourceOrderRes>> batchQueryPostSourceOrder(@RequestBody BatchQueryReq request) {
        return R.ok(invoicePlateFormService.batchQueryPostSourceOrder(request));
    }

    @ApiOperation(value = "YL21040-贴源单上传（异步）")
    @PostMapping("/uploadPostSourceOrder")
    public R<PostSourceOrderUploadRes> uploadPostSourceOrder(@RequestBody PostSourceOrderUploadReq request) {
        return R.ok(invoicePlateFormService.uploadPostSourceOrder(request));
    }

    @ApiOperation(value = "YL21005-业务单单张查询")
    @PostMapping("/queryBizOrder")
    public R<BizOrderRes> queryBizOrder(@RequestBody BizOrderReq request) {
        return R.ok(invoicePlateFormService.queryBizOrder(request));
    }

    @ApiOperation(value = "YL21019-业务单批量主信息查询")
    @PostMapping("/batchQueryBizOrder")
    public R<BatchQueryRes<BizOrderRes>> batchQueryBizOrder(@RequestBody BatchQueryReq request) {
        return R.ok(invoicePlateFormService.batchQueryBizOrder(request));
    }

    @ApiOperation(value = "YL21004-业务单主信息修改")
    @PostMapping("/updateBizOrder")
    public R<BizOrderUpdateRes> updateBizOrder(@RequestBody BizOrderUpdateReq request) {
        return R.ok(invoicePlateFormService.updateBizOrder(request, null));
    }

    @ApiOperation(value = "YL21030-业务单关联红字确认单")
    @PostMapping("/bizOrderRelRedConfirmOrder")
    public R<BizOrderRelRedConfirmOrderRes> bizOrderRelRedConfirmOrder(@RequestBody BizOrderRelRedConfirmOrderReq request) {
        return R.ok(invoicePlateFormService.bizOrderRelRedConfirmOrder(request));
    }

    @ApiOperation(value = "YL22004-获取人员token-sso（单点登录)")
    @PostMapping("/getInvoiceToken")
    public R<InvoiceTokenRes> getInvoiceToken(@RequestBody InvoiceTokenReq request) {
        return R.ok(invoicePlateFormService.getInvoiceToken(request));
    }

    @ApiOperation(value = "YL10031-红字确认单申请")
    @PostMapping("/redConfirmOrderApply")
    public R<RedConfirmOrderApplyRes> redConfirmOrderApply(@RequestBody RedConfirmOrderApplyReq request) {
        return R.ok(invoicePlateFormService.redConfirmOrderApply(request));
    }

    @ApiOperation(value = "YL10034-红字确认单操作")
    @PostMapping("/redConfirmOrderOpr")
    public R<RedConfirmOrderRes> redConfirmOrderOpr(@RequestBody RedConfirmOrderReq request) {
        return R.ok(invoicePlateFormService.redConfirmOrderOpr(request));
    }

    @ApiOperation(value = "YL10038-红字确认单批量查询")
    @PostMapping("/batchQueryConfirmOrder")
    public R<BatchQueryRes> batchQueryConfirmOrder(@RequestBody BatchQueryReq request) {
        return R.ok(invoicePlateFormService.batchQueryConfirmOrder(request));
    }

    @ApiOperation(value = "YL21043-开票指令申请")
    @PostMapping("/invoiceInstructionApply")
    public R<InvoicingInstructionApplyRes> invoiceInstructionApply(@RequestBody InvoicingInstructionApplyReq request) {
        return R.ok(invoicePlateFormService.invoiceInstructionApply(request));
    }

    @ApiOperation(value = "YL10037-红字信息表生成PDF")
    @PostMapping("/getRedLetterPdf")
    public R<RedLetterPdfRes> getRedLetterPdf(@RequestBody RedLetterPdfReq request) {
        return R.ok(invoicePlateFormService.getRedLetterPdf(request));
    }

    @Log(title = "5.43-销项统一规则查询", businessType = BusinessType.OTHER)
    @ApiOperation(value = "销项统一规则查询")
    @PostMapping("/querySellerUnifiedRule")
    public R<InvoiceRuleQueryRes> querySellerUnifiedRule(@RequestBody InvoiceRuleQueryReq request) {
        return R.ok(invoicePlateFormService.querySellerUnifiedRule(request));
    }

    @Log(title = "5.44-销项统一规则启用/停用变更", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "销项统一规则状态变更")
    @PostMapping("/changeSellerUnifiedRuleStatus")
    public R<Boolean> changeSellerUnifiedRuleStatus(@RequestBody InvoiceRuleStatusChangeReq request) {
        return R.ok(invoicePlateFormService.changeSellerUnifiedRuleStatus(request));
    }
}

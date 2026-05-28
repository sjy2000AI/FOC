package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.domain.AcrcFormNotifyInvoice;
import cn.wilmar.acrc.domain.dto.NotifyInvoiceDTO;
import cn.wilmar.acrc.service.IAcrcFormNotifyInvoiceService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.controller
 * @className: NotifyInvoiceController
 * @description: 通知开票流程
 * @author: guofeng5
 * @createAt: 2024-04-29 10:35
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-29 10:35
 * @comments: 通知开票流程
 * @version: V1.0
 */
@RestController
@RequestMapping("/notifyInvoice")
@Slf4j
@Api(tags = "通知开票流程")
public class NotifyInvoiceController extends BaseController {
    //通知开票流程操作服务
    private final IAcrcFormNotifyInvoiceService notifyInvoiceService;
    @Autowired
    public NotifyInvoiceController(IAcrcFormNotifyInvoiceService notifyInvoiceService){
        this.notifyInvoiceService = notifyInvoiceService;
    }

    @ApiOperation(value = "按业务单号查询赊销客户应收清账单据信息", notes = "按业务单号查询赊销客户应收清账单据信息", httpMethod = "GET")
    @GetMapping("/id/{businessId}")
    public R<AcrcFormNotifyInvoice> id(@ApiParam(name = "businessId", value = "业务单号", required = true)
                              @PathVariable(value = "businessId") String businessId) {
        return R.ok(notifyInvoiceService.queryNotifyInvoiceFormById(businessId));
    }

    @Log(title = "通知开票同意校验", businessType = BusinessType.OTHER)
    @ApiOperation(value = "按对账批次号检查是否已开金税", notes = "按对账批次号检查是否已开金税", httpMethod = "POST")
    @PostMapping("/checkBatchNoStatus/")
    public R<Boolean> checkBatchNoStatus(@ApiParam(name = "notifyInvoice", value = "对账批次号", required = true)
                                             @RequestBody NotifyInvoiceDTO notifyInvoice) {
        log.info("通知开票同意校验：入参{}", notifyInvoice);
        boolean checkFlag = notifyInvoiceService.checkBatchNoStatus(notifyInvoice.getBatchNo());
        if(checkFlag){
            log.info("通知开票同意校验：结果{}", checkFlag);
            notifyInvoiceService.updateRemarks(notifyInvoice);
            return R.ok(checkFlag);
        }
        //对账批次号未开具金税发票
        log.info("通知开票同意校验：对账批次号未开具金税发票");
        return R.fail(MessageUtil.getMessageParam(MessageConstant.CHECK_BATCHNO_STATUS, notifyInvoice.getBatchNo()));
    }

    @ApiOperation(value = "按对账批次号触发通知开票流程", notes = "按对账批次号触发通知开票流程", httpMethod = "POST")
    @PostMapping
    public R<String> create(@ApiParam(name = "notifyInvoice", value = "通知开票", required = true)
                                              @RequestBody AcrcFormNotifyInvoice notifyInvoice){
        return R.ok(notifyInvoiceService.triggerNotifyInvoice(notifyInvoice));
    }
}
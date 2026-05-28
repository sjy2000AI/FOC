package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.domain.vo.AcrcNonProcessManualInvoiceHeadVO;
import cn.wilmar.acrc.service.IAcrcNonBizProcessManualInvoiceService;
import cn.wilmar.invoice.dto.ManualInvoiceCallback;
import com.ruoyi.common.core.domain.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "无流程人工开票controller")
@RestController
@RequestMapping("/non-biz-invoice")
public class AcrcNonProcessManualInvoiceController {
    /**
     * 勾选开票Service
     */
    private final IAcrcNonBizProcessManualInvoiceService acrcNonBizProcessManualInvoiceService;

    @Autowired
    public AcrcNonProcessManualInvoiceController(IAcrcNonBizProcessManualInvoiceService acrcNonBizProcessManualInvoiceService) {
        this.acrcNonBizProcessManualInvoiceService = acrcNonBizProcessManualInvoiceService;
    }

    @ApiOperation(value = "根据单据号查询开票表单数据")
    @GetMapping("/info/{businessId}")
    public R<AcrcNonProcessManualInvoiceHeadVO> getFormData(@PathVariable("businessId") String businessId) {
        return R.ok(acrcNonBizProcessManualInvoiceService.getFormData(businessId));
    }

    @Deprecated
    @PostMapping("/createInvoiceProcess")
    public R<Boolean> createInvoiceProcess(@RequestBody ManualInvoiceCallback callback) {
        return R.ok(acrcNonBizProcessManualInvoiceService.createInvoiceProcess(callback));
    }
}

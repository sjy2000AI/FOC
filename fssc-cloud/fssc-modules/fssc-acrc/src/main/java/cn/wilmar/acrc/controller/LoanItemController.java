package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.service.IDiffFormLoanService;
import cn.wilmar.acrc.service.IWriteBackLoanVoucherService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.system.api.domain.SapIdocStatusData;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description: SAP借贷项接口类
 * @Author: xinpu
 * @Date: 2024-03-05 23:01
 * @Version: v1.0
 **/
@Api(tags = "SAP借贷项接口类")
@RestController
@RequestMapping("/loanItem")
public class LoanItemController extends BaseController {
    private final IDiffFormLoanService loanService;
    private final IWriteBackLoanVoucherService writeBackService;

    @Autowired
    public LoanItemController(IDiffFormLoanService loanService,
                              IWriteBackLoanVoucherService writeBackService) {
        this.loanService = loanService;
        this.writeBackService = writeBackService;
    }

    @ApiOperation(value = "根据业务单号生成借贷项和VF01发票", httpMethod = "GET")
    @GetMapping("/{businessId}")
    public R createYhso(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                 @PathVariable("businessId") String businessId) {
        return loanService.sentToSap(businessId);
    }

    @ApiOperation(value = "回写借贷项创建结果", httpMethod = "PUT")
    @PutMapping("/yhso")
    public R writeBackLoanData(@ApiParam(name = "data", value = "SAP通过IDOC方式推送的消息")
                                        @RequestBody @Validated List<SapIdocStatusData> data) {
        return writeBackService.writeBackLoanData(data);
    }

    @ApiOperation(value = "回写系统发票创建结果", httpMethod = "PUT")
    @PutMapping("/invoice")
    public R writeBackInvoiceData(@ApiParam(name = "data", value = "SAP通过IDOC方式推送的消息")
                                           @RequestBody @Validated List<SapIdocStatusData> data) {
        return writeBackService.writeBackInvoiceData(data);
    }

    @ApiOperation(value = "回写对账平台", httpMethod = "PUT")
    @PutMapping("/batch/{businessId}")
    public R writeBackBatch(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                     @PathVariable("businessId") String businessId) {
        return writeBackService.handleWriteBackBatch(businessId);
    }
}
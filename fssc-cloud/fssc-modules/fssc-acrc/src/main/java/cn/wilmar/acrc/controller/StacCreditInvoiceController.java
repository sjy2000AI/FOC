package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.IssuedGoldenTaxDetailDto;
import cn.wilmar.acrc.domain.dto.IssuedGoldenTaxQueryDto;
import cn.wilmar.acrc.domain.dto.RedCreditNoteItemDto;
import cn.wilmar.acrc.domain.dto.StacFormCreditInvoiceDto;
import cn.wilmar.acrc.domain.dto.redinvoice.AcrcRedLetterFilterDto;
import cn.wilmar.acrc.domain.vo.StacFormCreditInvoiceExcelVo;
import cn.wilmar.acrc.service.IStacCreditInvoiceService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * @Description: 红字发票特殊流程接口类
 * @Author: xinpu
 * @Date: 2025-11-17 4:33
 * @Version: v1.0
 **/
@Api(tags = "红字发票特殊流程接口类")
@Slf4j
@RestController
@RequestMapping("/stacCreditInvoice")
public class StacCreditInvoiceController extends BaseController {
    private final IStacCreditInvoiceService stacCreditInvoiceService;

    @Autowired
    public StacCreditInvoiceController(IStacCreditInvoiceService stacCreditInvoiceService) {
        this.stacCreditInvoiceService = stacCreditInvoiceService;
    }

    @ApiOperation(value = "创建红字发票特殊流程单据", httpMethod = "POST")
    @PostMapping()
    @Log(title = "创建红字发票特殊流程单据", businessType = BusinessType.INSERT)
    public R<String> create(@ApiParam(name = "input", value = "表单数据，包含表头和账扣行项目", required = true)
                            @RequestBody @Valid StacFormCreditInvoiceDto input) {
        return R.ok(stacCreditInvoiceService.create(input));
    }

    @ApiOperation(value = "更新红字发票特殊流程数据", httpMethod = "PUT")
    @PutMapping()
    @Log(title = "更新红字发票特殊流程数据", businessType = BusinessType.UPDATE)
    public R<Boolean> update(@ApiParam(name = "input", value = "表单数据，包含表头和账扣行项目", required = true)
                             @RequestBody StacFormCreditInvoiceDto input) {
        return R.ok(stacCreditInvoiceService.update(input));
    }

    @ApiOperation(value = "根据业务单号查询业务抬头数据", httpMethod = "get")
    @GetMapping("/businessHeadData/{businessId}")
    public R<StacFormCreditInvoiceHead> searchBusinessHeadData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                               @PathVariable("businessId") String businessId) {
        return R.ok(stacCreditInvoiceService.searchBusinessHeadData(businessId));
    }

    @ApiOperation(value = "根据业务单号查询账扣信息-分页", httpMethod = "POST")
    @PostMapping("/deductionData/{businessId}")
    public TableDataInfo<StacFormCreditInvoiceDeduction> searchDeductionData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                                             @PathVariable("businessId") String businessId) {
        // 分页查询
        startPage();
        return getDataTable(stacCreditInvoiceService.searchDeductionData(businessId));
    }

    @ApiOperation(value = "导出账扣信息", httpMethod = "POST")
    @PostMapping("/deductionData/export/{businessId}")
    public void exportDeductionData(HttpServletResponse response,
                                    @ApiParam(name = "businessId", value = "业务单号", required = true)
                                    @PathVariable String businessId,
                                    @ApiParam(name = "input", value = "导出数据（勾选数据和列信息）", required = true)
                                    @RequestBody @Valid StacFormCreditInvoiceExcelVo input) {
        stacCreditInvoiceService.exportDeductionData(response, businessId, input);
    }

    @ApiOperation(value = "根据业务单号查询红冲信息-分页", httpMethod = "POST")
    @PostMapping("/reversalData/{businessId}")
    public TableDataInfo<StacFormCreditInvoiceReversal> searchReversalData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                                           @PathVariable("businessId") String businessId) {
        // 分页查询
        startPage();
        return getDataTable(stacCreditInvoiceService.searchReversalData(businessId));
    }

    @ApiOperation(value = "导出红冲信息", httpMethod = "POST")
    @PostMapping("/reversalData/export/{businessId}")
    public void exportReversalData(HttpServletResponse response,
                                   @ApiParam(name = "businessId", value = "业务单号", required = true)
                                   @PathVariable String businessId,
                                   @ApiParam(name = "input", value = "导出数据（勾选数据和列信息）", required = true)
                                   @RequestBody @Valid StacFormCreditInvoiceExcelVo input) {
        stacCreditInvoiceService.exportReversalData(response, businessId, input);
    }

    @ApiOperation(value = "删除红冲信息", httpMethod = "DELETE")
    @DeleteMapping("/reversalData")
    @Log(title = "删除未理货单据", businessType = BusinessType.DELETE)
    public R<Boolean> deleteDeductionData(@ApiParam(name = "idList", value = "id清单", required = true)
                                          @RequestBody List<Log> idList) {
        return R.ok(stacCreditInvoiceService.deleteReversalData(idList));
    }

    @ApiOperation(value = "刷新红字状态：true表示允许提交", httpMethod = "get")
    @GetMapping("/refreshRedStatus/{businessId}")
    public R<Boolean> refreshRedStatus(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                       @PathVariable("businessId") String businessId) {
        return R.ok(stacCreditInvoiceService.refreshRedStatus(businessId));
    }

    @ApiOperation(value = "刷新开票状态", httpMethod = "get")
    @GetMapping("refreshBillingStatus/{businessId}")
    public R<Boolean> refreshBillingStatus(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                           @PathVariable("businessId") String businessId) {
        return R.ok(stacCreditInvoiceService.refreshBillingStatus(businessId));
    }

    @ApiOperation(value = "根据业务单号查询借贷项明细信息-分页", httpMethod = "POST")
    @PostMapping("/loanData/{businessId}")
    public TableDataInfo<StacFormCreditInvoiceLoan> searchLoanData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                                   @PathVariable("businessId") String businessId) {
        // 分页查询
        startPage();
        return getDataTable(stacCreditInvoiceService.searchLoanData(businessId));
    }

    @ApiOperation(value = "导出借贷项明细信息", httpMethod = "POST")
    @PostMapping("/loanData/export/{businessId}")
    public void exportLoanData(HttpServletResponse response,
                               @ApiParam(name = "businessId", value = "业务单号", required = true)
                               @PathVariable String businessId,
                               @ApiParam(name = "input", value = "导出数据（勾选数据和列信息）", required = true)
                               @RequestBody @Valid StacFormCreditInvoiceExcelVo input) {
        stacCreditInvoiceService.exportLoanData(response, businessId, input);
    }

    @ApiOperation(value = "根据业务单号查询合同费用记账明细-分页", httpMethod = "POST")
    @PostMapping("/contractFeeData/{businessId}")
    public TableDataInfo<StacFormCreditInvoiceContractFee> searchContractFeeData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                                                 @PathVariable("businessId") String businessId) {
        // 分页查询
        startPage();
        return getDataTable(stacCreditInvoiceService.searchContractFeeData(businessId));
    }

    @ApiOperation(value = "导出合同费用记账明细", httpMethod = "POST")
    @PostMapping("/contractFeeData/export/{businessId}")
    public void exportContractFeeData(HttpServletResponse response,
                                      @ApiParam(name = "businessId", value = "业务单号", required = true)
                                      @PathVariable String businessId,
                                      @ApiParam(name = "input", value = "导出数据（勾选数据和列信息）", required = true)
                                      @RequestBody @Valid StacFormCreditInvoiceExcelVo input) {
        stacCreditInvoiceService.exportContractFeeData(response, businessId, input);
    }

    @ApiOperation(value = "根据特殊红字发票流程业务单号查询红字确认单清单(含明细数据)-分页", httpMethod = "POST")
    @PostMapping("/redCreditNoteData/{businessId}")
    public TableDataInfo<RedCreditNoteItemDto> searchRedCreditNoteData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                                       @PathVariable("businessId") String businessId,
                                                                       @ApiParam(name = "filter", value = "查询条件", required = true)
                                                                       @RequestBody AcrcRedLetterFilterDto filter) {
        // 查询业务表头数据
        StacFormCreditInvoiceHead stacFormCreditInvoiceHead = stacCreditInvoiceService.searchStacCreditInvoiceHeadData(businessId);
        startPage();
        return getDataTable((stacCreditInvoiceService.searchRedCreditNoteData(businessId, filter, stacFormCreditInvoiceHead)));
    }

    @ApiOperation(value = "确认勾选的红字确认单清单", httpMethod = "POST")
    @PostMapping("/redCreditNote/{businessId}")
    public R<Boolean> updateRedCreditNoteData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                              @PathVariable("businessId") String businessId,
                                              @RequestBody List<RedCreditNoteItemDto> redCreditNoteItemDtoList) {
        return R.ok(stacCreditInvoiceService.updateRedCreditNoteData(businessId, redCreditNoteItemDtoList));
    }

    @ApiOperation(value = "根据业务单号和查询条件查询已开金税", httpMethod = "POST")
    @PostMapping("/issuedGoldenTaxData/{businessId}")
    public R<List<IssuedGoldenTaxDetailDto>> searchIssuedGoldenTaxData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                                       @PathVariable("businessId") String businessId,
                                                                       @RequestBody IssuedGoldenTaxQueryDto queryDto) {
        return R.ok(stacCreditInvoiceService.searchIssuedGoldenTaxData(businessId, queryDto));
    }

    @ApiOperation(value = "确认勾选的已开金税", httpMethod = "POST")
    @PostMapping("/issuedGoldenTax/{businessId}")
    public R<Boolean> updateIssuedGoldenTaxData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                @PathVariable("businessId") String businessId,
                                                @RequestBody List<IssuedGoldenTaxDetailDto> issuedGoldenTaxDetailDtoList) {
        return R.ok(stacCreditInvoiceService.updateIssuedGoldenTaxData(businessId, issuedGoldenTaxDetailDtoList));
    }

    @ApiOperation(value = "01共享（选择红字确认单）节点提交校验接口", httpMethod = "POST")
    @PostMapping("/validate-creditInvoiceReversal/{businessId}")
    public R<Boolean> validateCreditInvoiceReversal(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                    @PathVariable("businessId") String businessId) {
        return R.ok(stacCreditInvoiceService.validateCreditInvoiceReversal(businessId));
    }
}
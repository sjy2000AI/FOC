package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.service.IAcrcBillReportService;
import cn.wilmar.acrc.util.DictUtil;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description: 前端锁接口
 * @Author: liuliwen
 * @Date: 2025/5/15 10:02
 * @Version: v1.0
 **/
@Api(tags = "开票跟踪报表查询接口")
@RestController
@Slf4j
@RequestMapping("/acrcBillReport")
public class AcrcBillReportController extends BaseController {

    private final IAcrcBillReportService acrcBillReportService;

    @Autowired
    public AcrcBillReportController(IAcrcBillReportService acrcBillReportService) {
        this.acrcBillReportService = acrcBillReportService;
    }

    @ApiOperation(value = "获取页面初始化数据", httpMethod = "GET")
    @GetMapping("/pageInitData")
    public R<Map<String, List<DicDataDto>>> getPageInitData() {
        Map<String, List<DicDataDto>> output = DictUtil.getDicData(
                // 是否
                DictConstant.ARCR_YES_NO,
                // 是否超期
                DictConstant.ACRC_BILL_RPT_OVERDUE,
                // 状态
                DictConstant.ACRC_BILL_RPT_STATUS,
                // 对账信息来源
                DictConstant.BALANCE_ACCOUNT_SOURCE);
        return R.ok(output);
    }

    @ApiOperation(value = "根据查询条件查询开票跟踪报表", httpMethod = "POST")
    @PostMapping("/queryData/{dataType}")
    public TableDataInfo<AcrcInvReport> getRuleForm(
            @ApiParam(name = "dataType", value = "tab页编码：invcng-我司未开票明细表， acctrecncl-客户未对账，invcngsum-我司未开票明细表汇总", required = true)
            @PathVariable("dataType") String dataType,
            @ApiParam(name = "filter", value = "查询条件")
            @RequestBody AcrcInvReportFilter filter) {
        //设置参数类型
        return switch (dataType) {
            case AcrcConstant.ACRC_BILL_REPORT_TYPE_INVCNG -> acrcBillReportService.getInvcngOurcmpny(filter);
            case AcrcConstant.ACRC_BILL_REPORT_TYPE_INVCNG_SUM -> acrcBillReportService.getInvcngOurcmpnySum(filter);
            case AcrcConstant.ACRC_BILL_REPORT_TYPE_ACCT_RECNCL -> acrcBillReportService.getInvAcctrecnclCstmr(filter);
            default -> getDataTable(new ArrayList<>());
        };
    }

    @ApiOperation(value = "分页查询我司未开票明细表", httpMethod = "POST")
    @PostMapping("/ourCompanyUnInvoice/pageList")
    public TableDataInfo<AcrcInvcngOurcmpnyItem> getOurCompanyUnInvoice(@RequestBody AcrcInvReportFilter filter) {
        TableDataInfo<AcrcInvcngOurcmpnyItem> res = new TableDataInfo<>();
        AcrcInvcngOurcmpny result = acrcBillReportService.getOurCompanyUnInvoice(filter);
        if (result != null && CollUtil.isNotEmpty(result.getData())) {
            res.setTotal(result.getTotal());
            res.setPageNo(filter.getPageNo());
            res.setPageSize(filter.getPageSize());
            List<AcrcInvcngOurcmpnyItem> dataList = result.getData();
            res.setRows(dataList);
        }
        return res;
    }

    @ApiOperation(value = "分页查询我司未开票明细-对账批次汇总表", httpMethod = "POST")
    @PostMapping("/ourCompanyUnInvoiceSum/pageList")
    public TableDataInfo<AcrcInvcngOurcmpnySumItem> getOurCompanyUnInvoiceSum(@RequestBody AcrcInvReportFilter filter) {
        TableDataInfo<AcrcInvcngOurcmpnySumItem> res = new TableDataInfo<>();
        res.setPageNo(filter.getPageNo());
        res.setPageSize(filter.getPageSize());
        AcrcInvcngOurcmpnySum result = acrcBillReportService.getOurCompanyUnInvoiceSum(filter);
        if (result != null && CollUtil.isNotEmpty(result.getData())) {
            res.setTotal(result.getTotal());
            List<AcrcInvcngOurcmpnySumItem> dataList = result.getData();
            res.setRows(dataList);
        }
        return res;
    }

    @ApiOperation(value = "分页查询客户未对账明细表", httpMethod = "POST")
    @PostMapping("/customerUnAcct/pageList")
    public TableDataInfo<AcrcInvAcctrecnclCstmrItem> getCustomerUnAcct(@RequestBody AcrcInvReportFilter filter) {
        TableDataInfo<AcrcInvAcctrecnclCstmrItem> res = new TableDataInfo<>();
        res.setPageNo(filter.getPageNo());
        res.setPageSize(filter.getPageSize());
        AcrcInvAcctrecnclCstmr result = acrcBillReportService.getCustomerUnAcct(filter);
        if (result != null && CollUtil.isNotEmpty(result.getData())) {
            res.setTotal(result.getTotal());
            List<AcrcInvAcctrecnclCstmrItem> dataList = result.getData();
            res.setRows(dataList);
        }
        return res;
    }

    @Deprecated
    @ApiOperation(value = "导出数据", notes = "导出数据", httpMethod = "POST")
    @PostMapping("/export/{dataType}")
    public void export(HttpServletResponse response,
                       @ApiParam(name = "dataType", value = "tab页编码：invcng-我司未开票明细表， acctrecncl-客户未对账，invcngsum-我司未开票明细表汇总", required = true)
                       @PathVariable("dataType") String dataType,
                       @ApiParam(name = "filter", value = "查询条件")
                       @RequestBody AcrcInvReportFilter filter) {
        switch (dataType) {
            case AcrcConstant.ACRC_BILL_REPORT_TYPE_INVCNG:
                ExcelUtil<AcrcInvcngOurcmpnyItem> utilInvcng = new ExcelUtil<>(AcrcInvcngOurcmpnyItem.class);
                List<AcrcInvcngOurcmpnyItem> excelDataInvcng = acrcBillReportService.getInvcngOurcmpnyAll(filter);
                utilInvcng.exportEasyExcel(response, excelDataInvcng, "我司未开票明细表");
                break;
            case AcrcConstant.ACRC_BILL_REPORT_TYPE_INVCNG_SUM:
                ExcelUtil<AcrcInvcngOurcmpnySumItem> utilInvcngSum = new ExcelUtil<>(AcrcInvcngOurcmpnySumItem.class);
                List<AcrcInvcngOurcmpnySumItem> excelDataInvcngSum = acrcBillReportService.getInvcngOurcmpnySumAll(filter);
                utilInvcngSum.exportEasyExcel(response, excelDataInvcngSum, "我司未开票明细表汇总");
                break;
            case AcrcConstant.ACRC_BILL_REPORT_TYPE_ACCT_RECNCL:
                ExcelUtil<AcrcInvAcctrecnclCstmrItem> utilCstmr = new ExcelUtil<>(AcrcInvAcctrecnclCstmrItem.class);
                List<AcrcInvAcctrecnclCstmrItem> excelDataCstmr = acrcBillReportService.getInvAcctrecnclCstmrAll(filter);
                utilCstmr.exportEasyExcel(response, excelDataCstmr, "客户未对账明细表");
                break;
            default:
                log.error("未取到导出数据！");
        }
    }

    @ApiOperation(value = "我司未开票明细表导出", httpMethod = "POST")
    @PostMapping("/ourCompanyUnInvoice/export")
    public void exportOurCompanyUnInvoice(HttpServletResponse response, @RequestBody AcrcInvReportFilter filter) {
        ExcelUtil<AcrcInvcngOurcmpnyItem> utilInvcng = new ExcelUtil<>(AcrcInvcngOurcmpnyItem.class);
        List<AcrcInvcngOurcmpnyItem> excelDataInvcng = acrcBillReportService.getInvcngOurcmpnyAll(filter);
        utilInvcng.exportEasyExcel(response, excelDataInvcng, "我司未开票明细表");
    }

    @ApiOperation(value = "我司未开票明细表-对账批次汇总导出", httpMethod = "POST")
    @PostMapping("/ourCompanyUnInvoiceSum/export")
    public void exportOurCompanyUnInvoiceSum(HttpServletResponse response, @RequestBody AcrcInvReportFilter filter) {
        ExcelUtil<AcrcInvcngOurcmpnySumItem> utilInvcngSum = new ExcelUtil<>(AcrcInvcngOurcmpnySumItem.class);
        List<AcrcInvcngOurcmpnySumItem> excelDataInvcngSum = acrcBillReportService.getInvcngOurcmpnySumAll(filter);
        utilInvcngSum.exportEasyExcel(response, excelDataInvcngSum, "我司未开票明细表-对账批次汇总");
    }

    @ApiOperation(value = "客户未对账明细表导出", httpMethod = "POST")
    @PostMapping("/customerUnAcct/export")
    public void exportCustomerUnAcct(HttpServletResponse response, @RequestBody AcrcInvReportFilter filter) {
        ExcelUtil<AcrcInvAcctrecnclCstmrItem> utilCstmr = new ExcelUtil<>(AcrcInvAcctrecnclCstmrItem.class);
        List<AcrcInvAcctrecnclCstmrItem> excelDataCstmr = acrcBillReportService.getInvAcctrecnclCstmrAll(filter);
        utilCstmr.exportEasyExcel(response, excelDataCstmr, "客户未对账明细表");
    }

}

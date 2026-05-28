package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.domain.marketing.MarketingCallbackMuleResponseDTO;
import cn.wilmar.acrc.domain.marketing.MarketingCallbackQueryDTO;
import cn.wilmar.acrc.domain.marketing.MarketingCallbackRecordDTO;
import cn.wilmar.acrc.service.IMarketingCallbackReportService;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * @author codex
 * @date 2026/03/31
 */
@Api(tags = "营销回调报表")
@RestController
@RequestMapping("/marketingCallbackReport")
public class MarketingCallbackReportController extends BaseController {

    private final IMarketingCallbackReportService marketingCallbackReportService;

    public MarketingCallbackReportController(IMarketingCallbackReportService marketingCallbackReportService) {
        this.marketingCallbackReportService = marketingCallbackReportService;
    }

    @ApiOperation(value = "分页查询营销回调报表", httpMethod = "POST")
    @PostMapping("/pageList")
    public TableDataInfo<MarketingCallbackRecordDTO> pageList(
            @ApiParam(name = "query", value = "查询条件") @RequestBody MarketingCallbackQueryDTO query) {
        MarketingCallbackMuleResponseDTO response = marketingCallbackReportService.queryPage(query);
        TableDataInfo<MarketingCallbackRecordDTO> tableDataInfo = new TableDataInfo<>();
        tableDataInfo.setPageNo(response.getPageNo());
        tableDataInfo.setPageSize(response.getPageSize());
        tableDataInfo.setTotal(response.getTotal() == null ? 0L : response.getTotal());
        tableDataInfo.setRows(response.getData() == null ? new ArrayList<>() : response.getData());
        return tableDataInfo;
    }

    @ApiOperation(value = "导出营销回调报表", httpMethod = "POST")
    @PostMapping("/export")
    public void export(HttpServletResponse response,
                       @ApiParam(name = "query", value = "查询条件") @RequestBody MarketingCallbackQueryDTO query) {
        List<MarketingCallbackRecordDTO> dataList = marketingCallbackReportService.queryAllForExport(query);
        ExcelUtil<MarketingCallbackRecordDTO> excelUtil = new ExcelUtil<>(MarketingCallbackRecordDTO.class);
        excelUtil.exportEasyExcel(response, dataList, "营销回调报表");
    }
}


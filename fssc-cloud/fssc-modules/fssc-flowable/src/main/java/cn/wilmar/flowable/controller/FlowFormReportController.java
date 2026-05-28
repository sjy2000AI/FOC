package cn.wilmar.flowable.controller;

import cn.hutool.core.date.DateUtil;
import cn.wilmar.flowable.domain.dto.FlowFormReportDto;
import cn.wilmar.flowable.domain.vo.FlowFormReportVo;
import cn.wilmar.flowable.service.IFlowFormReportService;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程审批详情查询报表控制器
 * @date 2024/6/26 13:33
 */
@Api(tags = "流程审批详情查询报表")
@RestController
@RequestMapping("/flow-form-report")
public class FlowFormReportController extends BaseController {

    private final IFlowFormReportService flowFormReportService;


    @Autowired
    public FlowFormReportController(IFlowFormReportService flowFormReportService) {
        this.flowFormReportService = flowFormReportService;
    }

    /**
     * 流程实例查询
     *
     * @param flowFormReportVo 查询条件
     * @return: com.ruoyi.common.core.web.page.TableDataInfo
     * @author: zhanliangliang
     * @time: 2024/6/27 9:54
     */
    @ApiOperation(value = "分页查询流程审批详情报表")
    @RequiresPermissions("flowable:formreport:list")
    @PostMapping("/list")
    public TableDataInfo<FlowFormReportDto> list(@RequestBody FlowFormReportVo flowFormReportVo) {
        startPage();
        transferDate(flowFormReportVo);
        List<FlowFormReportDto> list = flowFormReportService.getFlowFormReportInfo(flowFormReportVo);
        return getDataTable(list);
    }

    /**
     * 导出流程审批详情报表
     *
     * @param response
     * @param flowFormReportVo 查询条件
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/6/28 17:25
     */
    @ApiOperation(value = "导出流程审批详情报表")
    @RequiresPermissions("flowable:formreport:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody FlowFormReportVo flowFormReportVo) {
        transferDate(flowFormReportVo);
        int count = flowFormReportService.countFlowFormReportInfo(flowFormReportVo);
        if (count == 0) {
            throw new ServiceException("数据为空，无需导出！");
        }
        if (count > CommonConstants.MAX_REPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", CommonConstants.MAX_REPORT_ROW_COUNT));
        }
        List<FlowFormReportDto> list = flowFormReportService.getFlowFormReportInfo(flowFormReportVo);
        ExcelUtil<FlowFormReportDto> util = new ExcelUtil<>(FlowFormReportDto.class);
        util.exportExcel(response, list, "流程审批详情查询报表");
    }

    private static void transferDate(FlowFormReportVo flowFormReportVo) {
        //ApplyDate日期范围查询从00:00:00开始，结束日期查询到23:59:59结束
        if (null != flowFormReportVo.getApplyDateFrom()) {
            flowFormReportVo.setApplyDateFrom(DateUtil.beginOfDay(flowFormReportVo.getApplyDateFrom()));
        }
        if (null != flowFormReportVo.getApplyDateTo()) {
            flowFormReportVo.setApplyDateTo(DateUtil.endOfDay(flowFormReportVo.getApplyDateTo()));
        }
        //completeDate日期范围查询从00:00:00开始，结束日期查询到23:59:59结束
        if (null != flowFormReportVo.getCompleteDateFrom()) {
            flowFormReportVo.setCompleteDateFrom(DateUtil.beginOfDay(flowFormReportVo.getCompleteDateFrom()));
        }
        if (null != flowFormReportVo.getCompleteDateTo()) {
            flowFormReportVo.setCompleteDateTo(DateUtil.endOfDay(flowFormReportVo.getCompleteDateTo()));
        }
    }

}

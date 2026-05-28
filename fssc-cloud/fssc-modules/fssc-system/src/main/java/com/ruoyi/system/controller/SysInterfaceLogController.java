package com.ruoyi.system.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.InnerAuth;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.domain.SysInterfaceLog;
import com.ruoyi.system.domain.dto.InterfaceLogReportInitDataDto;
import com.ruoyi.system.domain.vo.InterfaceLogReportFilterVo;
import com.ruoyi.system.service.ISysInterfaceLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 外部系统调用的接口日志
 * @date 2024/4/21 14:44
 */
@Api(tags = "外部系统调用的接口日志")
@RestController
@RequestMapping("/exiLog")
public class SysInterfaceLogController extends BaseController {

    private final ISysInterfaceLogService sysInterfaceLogService;

    @Autowired
    public SysInterfaceLogController(ISysInterfaceLogService sysInterfaceLogService) {
        this.sysInterfaceLogService = sysInterfaceLogService;
    }

    @InnerAuth
    @PostMapping
    public R<Boolean> save(@RequestBody SysInterfaceLog interfaceLog) {
        return R.ok(sysInterfaceLogService.save(interfaceLog));
    }

    @ApiOperation(value = "接口类型清单", httpMethod = "GET")
    @GetMapping("/initData")
    public R<InterfaceLogReportInitDataDto> getRptInitData() {
        return R.ok(sysInterfaceLogService.getRptInitData());
    }

    @ApiOperation(value = "分页查询接口数据", httpMethod = "POST")
    @PostMapping("/interfaceLogs")
    public TableDataInfo<SysInterfaceLog> searchInterfaceLogs(@ApiParam(name = "filter", value = "查询条件", required = true)
                                                              @RequestBody @Validated InterfaceLogReportFilterVo input) {
        startPage();
        return getDataTable(sysInterfaceLogService.searchInterfaceLogs(input));
    }

    @ApiOperation(value = "重新推送", httpMethod = "POST")
    @PostMapping("/resend/{id}")
    public R resend(@ApiParam(name = "id", value = "日志id", required = true)
                    @PathVariable("id") long id) {
        return R.ok(null, sysInterfaceLogService.resend(id));
    }

    @ApiOperation(value = "导出查询数据接口", httpMethod = "POST")
    @PostMapping("/excel")
    @RequiresPermissions("system:interfacelog:export")
    public void excelInterfaceLogs(HttpServletResponse response,
                                   @ApiParam(name = "filter", value = "查询条件", required = true)
                                   @RequestBody @Validated InterfaceLogReportFilterVo input) {
        ExcelUtil<SysInterfaceLog> util = new ExcelUtil<>(SysInterfaceLog.class);
        util.exportEasyExcel(response, getDataTable(sysInterfaceLogService.searchInterfaceLogs(input)).getRows(), "接口日志");
    }

    @ApiOperation(value = "按日期归档日志", notes = "删除指定日期前的日志数据")
    @RequiresPermissions("system:interfacelog:archive")
    @PostMapping("/archive")
    public R<Integer> archiveLogs(
            @ApiParam(name = "beforeDate", value = "归档截止日期(YYYY-MM-DD)", required = true)
            @NotEmpty(message = "归档日期不能为空") @RequestParam String beforeDate) {

        try {
            int archivedCount = sysInterfaceLogService.archiveByDate(beforeDate);
            return R.ok(archivedCount);
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }
}

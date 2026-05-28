package com.ruoyi.system.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.InnerAuth;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.domain.SysRptAuth;
import com.ruoyi.system.domain.MasterData;
import com.ruoyi.system.domain.dto.CheckDuplicateDTO;
import com.ruoyi.system.domain.dto.GroupedRptAuthDTO;
import com.ruoyi.system.service.ISysRptAuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 报表数据权限controller
 * @date 2024/10/8 17:01
 */
@Api(tags = "报表数据权限接口")
@RestController
@RequestMapping("/rpt-auth")
public class SysRptAuthController extends BaseController {

    private final ISysRptAuthService sysRptAuthService;

    @Autowired
    public SysRptAuthController(ISysRptAuthService sysRptAuthService) {
        this.sysRptAuthService = sysRptAuthService;
    }

    @ApiOperation(value = "查询所有的数据")
    @GetMapping("/list")
    @RequiresPermissions("system:rptAuth:list")
    public TableDataInfo<SysRptAuth> listAll() {
        startPage();
        List<SysRptAuth> list = sysRptAuthService.listAll();
        return getDataTable(list);
    }

    /**
     * 根据报表ID和域账号查询报表权限
     *
     * @param userName 域账号
     * @param reportId 报表ID
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.SysRptAuth>>
     * @author: zhanliangliang
     * @time: 2024/10/8 17:16
     */
    @ApiOperation(value = "根据报表ID和域账号查询报表权限")
    @InnerAuth
    @GetMapping("/getByReportId/{userName}/{reportId}")
    public R<List<SysRptAuth>> getByReportId(@ApiParam("域账号") @PathVariable("userName") String userName,
                                             @ApiParam("报表ID") @PathVariable("reportId") String reportId
    ) {
        return R.ok(sysRptAuthService.getByReportId(userName, reportId));
    }

    @ApiOperation(value = "新增报表权限配置", notes = "新增一条配置记录", httpMethod = "POST")
    @RequiresPermissions("system:rptAuth:create")
    @PostMapping("/create")
    public R<Boolean> add(@RequestBody SysRptAuth sysRptAuth) {
        try {
            return R.ok(sysRptAuthService.insertSysRptAuth(sysRptAuth));
        } catch (ServiceException e) {
            return R.fail(e.getMessage());
        }
    }

    @ApiOperation(value = "获取报表列表", notes = "获取所有报表列表", httpMethod = "GET")
    @GetMapping("/reportList")
    public R<List<MasterData>> getReprotList() {
        return R.ok(sysRptAuthService.getReportList());
    }

    @Log(title = "批量删除报表权限配置", businessType = BusinessType.DELETE)
    @ApiOperation(value = "根据域账号和报表ID批量删除权限记录")
    @RequiresPermissions("system:rptAuth:delete")
    @DeleteMapping("/deleteByUserAndReport")
    public R<Integer> deleteByUserAndReport(
            @ApiParam("域账号") @RequestParam String userName,
            @ApiParam("报表ID") @RequestParam String reportId) {
        return R.ok(sysRptAuthService.deleteByUserAndReport(userName, reportId));
    }

    @ApiOperation(value = "批量检查公司代码重复", notes = "根据域账号、报表ID和公司代码列表检查重复", httpMethod = "POST")
    @PostMapping("/checkDuplicate")
    public R<List<String>> checkDuplicate(@Valid @RequestBody CheckDuplicateDTO dto) {
        return R.ok(sysRptAuthService.checkBukrsDuplicate(
                dto.getUserName(),
                dto.getReportId(),
                dto.getBukrsList()
        ));
    }

    @ApiOperation(value = "获取分组报表权限列表", notes = "根据条件查询分组后的报表权限列表，支持按域账号、报表ID和公司代码筛选", httpMethod = "GET")
    @RequiresPermissions("system:rptAuth:list")
    @GetMapping("/groupedList")
    public TableDataInfo<GroupedRptAuthDTO> getGroupedList(
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String reportId,
            @RequestParam(required = false) String bukrs
    ) {
        List<GroupedRptAuthDTO> list = sysRptAuthService.selectGroupedList(userName, reportId, bukrs);
        return getDataTable(list);
    }

    // 导出Excel
    @Log(title = "报表权限导出", businessType = BusinessType.EXPORT)
    @RequiresPermissions("system:rptAuth:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysRptAuth rptAuth) {
        List<SysRptAuth> list = sysRptAuthService.selectRptAuthList(rptAuth);
        EasyExcelUtil<SysRptAuth> util = new EasyExcelUtil<>(SysRptAuth.class);
        // 排除不需要的字段
        util.hideColumn("id", "createBy", "createTime", "updateBy", "updateTime", "remark", "params", "searchValue");
        util.exportEasyExcel(response, list, "报表权限数据");
    }

    // 导入Excel
    @Log(title = "报表权限导入", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:rptAuth:import")
    @PostMapping("/importData")
    public R<String> importData(MultipartFile file, boolean updateSupport) throws Exception {
        EasyExcelUtil<SysRptAuth> util = new EasyExcelUtil<>(SysRptAuth.class);
        List<SysRptAuth> list = util.importEasyExcel(file.getInputStream());
        String message = sysRptAuthService.importRptAuth(list, updateSupport);
        return R.ok(message);
    }

    // 下载导入模板
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException {
        EasyExcelUtil<SysRptAuth> util = new EasyExcelUtil<>(SysRptAuth.class);
        util.hideColumn("id", "createBy", "createTime", "updateBy", "updateTime", "remark", "params", "searchValue");
        util.importTemplateEasyExcel(response, "报表权限导入模板");
    }
}

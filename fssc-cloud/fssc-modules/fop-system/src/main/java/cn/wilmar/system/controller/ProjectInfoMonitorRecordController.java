package cn.wilmar.system.controller;

import cn.wilmar.system.domain.ProjectInfoMonitorRecord;
import cn.wilmar.system.service.IProjectInfoMonitorRecordService;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 项目监控日志Controller
 * 
 * @author shijunyi
 * @date 2024-09-13
 */
@Api("项目监控日志")
@RestController
@RequestMapping("/monitorRecord")
public class ProjectInfoMonitorRecordController extends BaseController
{
    @Autowired
    private IProjectInfoMonitorRecordService projectInfoMonitorRecordService;

    @ApiOperation("查询列表")
    @RequiresPermissions("system:monitorRecord:list")
    @GetMapping("/list")
    public TableDataInfo list(ProjectInfoMonitorRecord projectInfoMonitorRecord)
    {
        startPage();
        List<ProjectInfoMonitorRecord> list = projectInfoMonitorRecordService.selectProjectInfoMonitorRecordList(projectInfoMonitorRecord);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:monitorRecord:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(projectInfoMonitorRecordService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:monitorRecord:export")
    @Log(title = "项目监控日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ProjectInfoMonitorRecord projectInfoMonitorRecord)
    {
        List<ProjectInfoMonitorRecord> list = projectInfoMonitorRecordService.selectProjectInfoMonitorRecordList(projectInfoMonitorRecord);
        ExcelUtil<ProjectInfoMonitorRecord> util = new ExcelUtil<ProjectInfoMonitorRecord>(ProjectInfoMonitorRecord.class);
        util.exportExcel(response, list, "项目监控日志数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:monitorRecord:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(projectInfoMonitorRecordService.selectProjectInfoMonitorRecordById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("system:monitorRecord:add")
    @Log(title = "项目监控日志", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ProjectInfoMonitorRecord projectInfoMonitorRecord)
    {
        return toAjax(projectInfoMonitorRecordService.insertProjectInfoMonitorRecord(projectInfoMonitorRecord));
    }

    @ApiOperation("修改")
    @RequiresPermissions("system:monitorRecord:edit")
    @Log(title = "项目监控日志", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ProjectInfoMonitorRecord projectInfoMonitorRecord)
    {
        try{
            boolean b = projectInfoMonitorRecordService.updateById(projectInfoMonitorRecord);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:monitorRecord:remove")
    @Log(title = "项目监控日志", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(projectInfoMonitorRecordService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<ProjectInfoMonitorRecord> util = new ExcelUtil<>(ProjectInfoMonitorRecord.class);
        util.importTemplateExcel(response, "项目监控日志数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "项目监控日志", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:monitorRecord:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<ProjectInfoMonitorRecord> util = new ExcelUtil<>(ProjectInfoMonitorRecord.class);
        List<ProjectInfoMonitorRecord> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = projectInfoMonitorRecordService.importProjectInfoMonitorRecord(dataList, updateSupport, operName);
        return success(message);
    }
}

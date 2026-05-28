package cn.wilmar.system.controller;

import cn.wilmar.system.domain.ProjectInfoMonitor;
import cn.wilmar.system.service.IProjectInfoMonitorService;
import com.ruoyi.common.core.domain.R;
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
import java.util.List;

/**
 * 日检查项清单Controller
 * 
 * @author shijunyi
 * @date 2024-09-10
 */
@Api("日检查项清单")
@RestController
@RequestMapping("/dailyMonitor")
public class ProjectInfoMonitorController extends BaseController
{
    @Autowired
    private IProjectInfoMonitorService projectInfoMonitorService;

    @ApiOperation("查询列表")
    @RequiresPermissions("system:dailyMonitor:list")
    @GetMapping("/list")
    public TableDataInfo list(ProjectInfoMonitor projectInfoMonitor)
    {
        startPage();
        List<ProjectInfoMonitor> list = projectInfoMonitorService.selectProjectInfoMonitorList(projectInfoMonitor);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:dailyMonitor:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(projectInfoMonitorService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:dailyMonitor:export")
    @Log(title = "日检查项清单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ProjectInfoMonitor projectInfoMonitor)
    {
        List<ProjectInfoMonitor> list = projectInfoMonitorService.selectProjectInfoMonitorList(projectInfoMonitor);
        ExcelUtil<ProjectInfoMonitor> util = new ExcelUtil<ProjectInfoMonitor>(ProjectInfoMonitor.class);
        util.exportExcel(response, list, "日检查项清单数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:dailyMonitor:query")
    @GetMapping(value = "/{projectId}")
    public AjaxResult getInfo(@PathVariable("projectId") Long projectId)
    {
        return success(projectInfoMonitorService.selectProjectInfoMonitorByProjectId(projectId));
    }

    @ApiOperation("新增")
    @RequiresPermissions("system:dailyMonitor:add")
    @Log(title = "日检查项清单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ProjectInfoMonitor projectInfoMonitor)
    {
        return toAjax(projectInfoMonitorService.insertProjectInfoMonitor(projectInfoMonitor));
    }

    //这是主表的修改方法
    @ApiOperation("修改")
    @RequiresPermissions("system:dailyMonitor:edit")
    @Log(title = "日检查项清单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ProjectInfoMonitor projectInfoMonitor)
    {
       return toAjax(projectInfoMonitorService.updateProjectInfoMonitor(projectInfoMonitor));
    }

    public R StatusJob(){
        List<ProjectInfoMonitor> projectInfoMonitorList = projectInfoMonitorService.getAllList();
        for (ProjectInfoMonitor projectInfoMonitor : projectInfoMonitorList){
            projectInfoMonitor.setIsBussinessFileModifyCurrent(null);
            projectInfoMonitor.setIsCheckMailCurrent(null);
            projectInfoMonitor.setIsDispatchRunCurrent(null);
            projectInfoMonitor.setIsServiceLogCurrent(null);
            projectInfoMonitor.setStatus(null);
            projectInfoMonitorService.updateProjectInfoMonitor(projectInfoMonitor);
        }
        return R.ok("更新完成" );
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:dailyMonitor:remove")
    @Log(title = "日检查项清单", businessType = BusinessType.DELETE)
	@DeleteMapping("/{projectIds}")
    public AjaxResult remove(@PathVariable String[] projectIds)
    {
        return toAjax(projectInfoMonitorService.deleteProjectInfoMonitorByProjectIds(projectIds));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<ProjectInfoMonitor> util = new ExcelUtil<>(ProjectInfoMonitor.class);
        util.importTemplateExcel(response, "日检查项清单数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "日检查项清单", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:dailyMonitor:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<ProjectInfoMonitor> util = new ExcelUtil<>(ProjectInfoMonitor.class);
        List<ProjectInfoMonitor> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = projectInfoMonitorService.importProjectInfoMonitor(dataList, updateSupport, operName);
        return success(message);
    }


}

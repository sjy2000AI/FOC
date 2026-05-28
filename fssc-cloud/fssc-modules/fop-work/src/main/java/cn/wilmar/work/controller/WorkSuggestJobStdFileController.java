package cn.wilmar.work.controller;

import cn.wilmar.work.domain.WorkSuggestJobStdFile;
import cn.wilmar.work.service.IWorkSuggestJobStdFileService;
import com.ruoyi.common.core.exception.ServiceException;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@Api("改善建议-作业标准文件名称主数据")
@RestController
@RequestMapping("/suggestJobStdFile")
public class WorkSuggestJobStdFileController extends BaseController {

    private final IWorkSuggestJobStdFileService jobStdFileService;

    public WorkSuggestJobStdFileController(IWorkSuggestJobStdFileService jobStdFileService) {
        this.jobStdFileService = jobStdFileService;
    }

    @ApiOperation("查询列表")
    @RequiresPermissions("work:suggestJobStdFile:list")
    @GetMapping("/list")
    public TableDataInfo list(WorkSuggestJobStdFile query) {
        startPage();
        List<WorkSuggestJobStdFile> list = jobStdFileService.selectWorkSuggestJobStdFileList(query);
        return getDataTable(list);
    }

    @ApiOperation("导出")
    @RequiresPermissions("work:suggestJobStdFile:export")
    @Log(title = "作业标准文件名称主数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WorkSuggestJobStdFile query) throws IOException {
        List<WorkSuggestJobStdFile> list = jobStdFileService.selectWorkSuggestJobStdFileList(query);
        ExcelUtil<WorkSuggestJobStdFile> util = new ExcelUtil<>(WorkSuggestJobStdFile.class);
        util.exportExcel(response, list, "作业标准文件名称");
    }

    @ApiOperation("详情")
    @RequiresPermissions("work:suggestJobStdFile:query")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(jobStdFileService.selectWorkSuggestJobStdFileById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:suggestJobStdFile:add")
    @Log(title = "作业标准文件名称主数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WorkSuggestJobStdFile entity) {
        try {
            return toAjax(jobStdFileService.insertWorkSuggestJobStdFile(entity));
        } catch (ServiceException e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:suggestJobStdFile:edit")
    @Log(title = "作业标准文件名称主数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WorkSuggestJobStdFile entity) {
        try {
            return toAjax(jobStdFileService.updateWorkSuggestJobStdFile(entity));
        } catch (ServiceException e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:suggestJobStdFile:remove")
    @Log(title = "作业标准文件名称主数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(jobStdFileService.deleteWorkSuggestJobStdFileByIds(ids));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException {
        ExcelUtil<WorkSuggestJobStdFile> util = new ExcelUtil<>(WorkSuggestJobStdFile.class);
        util.importTemplateExcel(response, "作业标准文件名称导入模板");
    }

    @ApiOperation("导入")
    @RequiresPermissions("work:suggestJobStdFile:import")
    @Log(title = "作业标准文件名称主数据", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        try {
            ExcelUtil<WorkSuggestJobStdFile> util = new ExcelUtil<>(WorkSuggestJobStdFile.class);
            List<WorkSuggestJobStdFile> dataList = util.importExcel(file.getInputStream());
            String operName = FopSecurityUtils.getUsername();
            String message = jobStdFileService.importWorkSuggestJobStdFile(dataList, updateSupport, operName);
            return success(message);
        } catch (ServiceException e) {
            return AjaxResult.error(e.getMessage());
        }
    }
}

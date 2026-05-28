package cn.wilmar.work.controller;

import cn.wilmar.work.domain.WorkSuggestCourseware;
import cn.wilmar.work.service.IWorkSuggestCoursewareService;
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

@Api("改善建议-培训课件名称主数据")
@RestController
@RequestMapping("/suggestCourseware")
public class WorkSuggestCoursewareController extends BaseController {

    private final IWorkSuggestCoursewareService coursewareService;

    public WorkSuggestCoursewareController(IWorkSuggestCoursewareService coursewareService) {
        this.coursewareService = coursewareService;
    }

    @ApiOperation("查询列表")
    @RequiresPermissions("work:suggestCourseware:list")
    @GetMapping("/list")
    public TableDataInfo list(WorkSuggestCourseware query) {
        startPage();
        List<WorkSuggestCourseware> list = coursewareService.selectWorkSuggestCoursewareList(query);
        return getDataTable(list);
    }

    @ApiOperation("导出")
    @RequiresPermissions("work:suggestCourseware:export")
    @Log(title = "培训课件名称主数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WorkSuggestCourseware query) throws IOException {
        List<WorkSuggestCourseware> list = coursewareService.selectWorkSuggestCoursewareList(query);
        ExcelUtil<WorkSuggestCourseware> util = new ExcelUtil<>(WorkSuggestCourseware.class);
        util.exportExcel(response, list, "培训课件名称");
    }

    @ApiOperation("详情")
    @RequiresPermissions("work:suggestCourseware:query")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(coursewareService.selectWorkSuggestCoursewareById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:suggestCourseware:add")
    @Log(title = "培训课件名称主数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WorkSuggestCourseware entity) {
        try {
            return toAjax(coursewareService.insertWorkSuggestCourseware(entity));
        } catch (ServiceException e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:suggestCourseware:edit")
    @Log(title = "培训课件名称主数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WorkSuggestCourseware entity) {
        try {
            return toAjax(coursewareService.updateWorkSuggestCourseware(entity));
        } catch (ServiceException e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:suggestCourseware:remove")
    @Log(title = "培训课件名称主数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(coursewareService.deleteWorkSuggestCoursewareByIds(ids));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException {
        ExcelUtil<WorkSuggestCourseware> util = new ExcelUtil<>(WorkSuggestCourseware.class);
        util.importTemplateExcel(response, "培训课件名称导入模板");
    }

    @ApiOperation("导入")
    @RequiresPermissions("work:suggestCourseware:import")
    @Log(title = "培训课件名称主数据", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        try {
            ExcelUtil<WorkSuggestCourseware> util = new ExcelUtil<>(WorkSuggestCourseware.class);
            List<WorkSuggestCourseware> dataList = util.importExcel(file.getInputStream());
            String operName = FopSecurityUtils.getUsername();
            String message = coursewareService.importWorkSuggestCourseware(dataList, updateSupport, operName);
            return success(message);
        } catch (ServiceException e) {
            return AjaxResult.error(e.getMessage());
        }
    }
}

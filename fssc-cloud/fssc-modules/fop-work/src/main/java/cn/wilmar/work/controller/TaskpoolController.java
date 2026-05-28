package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.core.exception.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.Taskpool;
import cn.wilmar.work.service.ITaskpoolService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * taskPoolViewController
 * 
 * @author lujunda
 * @date 2025-02-08
 */
@Api("taskPoolView")
@RestController
@RequestMapping("/taskpoolview")
public class TaskpoolController extends BaseController
{
    @Autowired
    private ITaskpoolService taskpoolService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:taskpoolview:list")
    @GetMapping("/list")
    public TableDataInfo list(Taskpool taskpool)
    {
        startPage();
        List<Taskpool> list = taskpoolService.selectTaskpoolList(taskpool);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:taskpoolview:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(taskpoolService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:taskpoolview:export")
    @Log(title = "taskPoolView", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Taskpool taskpool)
    {
        List<Taskpool> list = taskpoolService.selectTaskpoolList(taskpool);
        ExcelUtil<Taskpool> util = new ExcelUtil<Taskpool>(Taskpool.class);
        util.exportExcel(response, list, "taskPoolView数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:taskpoolview:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(taskpoolService.selectTaskpoolById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:taskpoolview:add")
    @Log(title = "taskPoolView", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Taskpool taskpool)
    {
        return toAjax(taskpoolService.saveOrUpdate(taskpool));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:taskpoolview:edit")
    @Log(title = "taskPoolView", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Taskpool taskpool)
    {
        try{
            boolean b = taskpoolService.updateById(taskpool);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:taskpoolview:remove")
    @Log(title = "taskPoolView", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(taskpoolService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<Taskpool> util = new ExcelUtil<>(Taskpool.class);
        util.importTemplateExcel(response, "taskPoolView数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "taskPoolView", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:taskpoolview:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<Taskpool> util = new ExcelUtil<>(Taskpool.class);
        List<Taskpool> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = taskpoolService.importTaskpool(dataList, updateSupport, operName);
        return success(message);
    }
}

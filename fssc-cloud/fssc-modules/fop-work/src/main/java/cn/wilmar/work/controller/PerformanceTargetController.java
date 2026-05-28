package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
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
import cn.wilmar.work.domain.PerformanceTarget;
import cn.wilmar.work.service.IPerformanceTargetService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 绩效目标管理Controller
 * 
 * @author lujunda
 * @date 2026-04-16
 */
@Api("绩效目标管理")
@RestController
@RequestMapping("/performanceTarget")
public class PerformanceTargetController extends BaseController
{
    @Autowired
    private IPerformanceTargetService performanceTargetService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:performanceTarget:list")
    @GetMapping("/list")
    public TableDataInfo list(PerformanceTarget performanceTarget)
    {
        startPage();
        List<PerformanceTarget> list = performanceTargetService.selectPerformanceTargetList(performanceTarget);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:performanceTarget:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(performanceTargetService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:performanceTarget:export")
    @Log(title = "绩效目标管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PerformanceTarget performanceTarget)
    {
        List<PerformanceTarget> list = performanceTargetService.selectPerformanceTargetList(performanceTarget);
        ExcelUtil<PerformanceTarget> util = new ExcelUtil<PerformanceTarget>(PerformanceTarget.class);
        util.exportExcel(response, list, "绩效目标管理数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:performanceTarget:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(performanceTargetService.selectPerformanceTargetById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:performanceTarget:add")
    @Log(title = "绩效目标管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PerformanceTarget performanceTarget)
    {
        return toAjax(performanceTargetService.saveOrUpdate(performanceTarget));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:performanceTarget:edit")
    @Log(title = "绩效目标管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PerformanceTarget performanceTarget)
    {
        try{
            boolean b = performanceTargetService.updateById(performanceTarget);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:performanceTarget:remove")
    @Log(title = "绩效目标管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(performanceTargetService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<PerformanceTarget> util = new ExcelUtil<>(PerformanceTarget.class);
        util.importTemplateExcel(response, "绩效目标管理数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "绩效目标管理", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:performanceTarget:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<PerformanceTarget> util = new ExcelUtil<>(PerformanceTarget.class);
        List<PerformanceTarget> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = performanceTargetService.importPerformanceTarget(dataList, updateSupport, operName);
        return success(message);
    }
}

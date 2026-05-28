package cn.wilmar.system.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.security.annotation.Logical;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.system.domain.RpaJiralist;
import cn.wilmar.system.service.IRpaJiralistService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 问题分析Controller
 *
 * @author kongjie
 * @date 2024-12-17
 */
@Api("问题分析")
@RestController
@RequestMapping("/jiralist")
public class RpaJiralistController extends BaseController
{
    @Autowired
    private IRpaJiralistService rpaJiralistService;

    @ApiOperation("查询列表")
    @RequiresPermissions("system:jiralist:list")
    @GetMapping("/list")
    public TableDataInfo list(RpaJiralist rpaJiralist)
    {
        startPage();
        List<RpaJiralist> list = rpaJiralistService.selectRpaJiralistList(rpaJiralist);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:jiralist:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(rpaJiralistService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:jiralist:export")
    @Log(title = "问题分析", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, RpaJiralist rpaJiralist)
    {
        List<RpaJiralist> list = rpaJiralistService.selectRpaJiralistList(rpaJiralist);
        ExcelUtil<RpaJiralist> util = new ExcelUtil<RpaJiralist>(RpaJiralist.class);
        util.exportExcel(response, list, "问题分析数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:jiralist:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(rpaJiralistService.selectRpaJiralistById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("system:jiralist:add")
    @Log(title = "问题分析", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody RpaJiralist rpaJiralist)
    {
        return toAjax(rpaJiralistService.saveOrUpdate(rpaJiralist));
    }

    @ApiOperation("修改")
    @RequiresPermissions(value = {"system:jiralist:edit", "system:jiralist:editBusiness"}, logical = Logical.OR)
    @Log(title = "问题分析", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody RpaJiralist rpaJiralist)
    {
        try{
            boolean b = rpaJiralistService.updateById(rpaJiralist);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:jiralist:remove")
    @Log(title = "问题分析", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
//        return toAjax(rpaJiralistService.removeBatchByIds(Arrays.asList(ids)));
        return toAjax(rpaJiralistService.deleteRpaJiralistByIds(ids));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<RpaJiralist> util = new ExcelUtil<>(RpaJiralist.class);
        util.importTemplateExcel(response, "问题分析数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "问题分析", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:jiralist:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<RpaJiralist> util = new ExcelUtil<>(RpaJiralist.class);
        List<RpaJiralist> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = rpaJiralistService.importRpaJiralist(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("归档")
    @RequiresPermissions("system:jiralist:pigeonhole")
    @Log(title = "归档", businessType = BusinessType.UPDATE)
    @PutMapping("/{ids}")
    public AjaxResult pigeonhole(@PathVariable String[] ids)
    {
        return toAjax(rpaJiralistService.pigeonholeRpaJiralistByIds(ids));
    }

    @ApiOperation("同步Jira数据")
    @Log(title = "同步Jira数据", businessType = BusinessType.OTHER)
    @PostMapping("/pullData")
    public AjaxResult syncJiraIssues(@RequestParam("jql") String jql)
    {
        try {
            rpaJiralistService.syncJiraIssues(jql);
            return AjaxResult.success("同步Jira数据成功");
        } catch (Exception e) {
            return AjaxResult.error("同步Jira数据失败: " + e.getMessage());
        }
    }

}

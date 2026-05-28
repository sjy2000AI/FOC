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
import cn.wilmar.work.domain.GettasklistConfig;
import cn.wilmar.work.service.IGettasklistConfigService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 多部门用户配置Controller
 * 
 * @author lujunda
 * @date 2026-04-01
 */
@Api("多部门用户配置")
@RestController
@RequestMapping("/GettasklistConfig")
public class GettasklistConfigController extends BaseController
{
    @Autowired
    private IGettasklistConfigService gettasklistConfigService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:GettasklistConfig:list")
    @GetMapping("/list")
    public TableDataInfo list(GettasklistConfig gettasklistConfig)
    {
        startPage();
        List<GettasklistConfig> list = gettasklistConfigService.selectGettasklistConfigList(gettasklistConfig);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:GettasklistConfig:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(gettasklistConfigService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:GettasklistConfig:export")
    @Log(title = "多部门用户配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, GettasklistConfig gettasklistConfig)
    {
        List<GettasklistConfig> list = gettasklistConfigService.selectGettasklistConfigList(gettasklistConfig);
        ExcelUtil<GettasklistConfig> util = new ExcelUtil<GettasklistConfig>(GettasklistConfig.class);
        util.exportExcel(response, list, "多部门用户配置数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:GettasklistConfig:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(gettasklistConfigService.selectGettasklistConfigById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:GettasklistConfig:add")
    @Log(title = "多部门用户配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody GettasklistConfig gettasklistConfig)
    {
        return toAjax(gettasklistConfigService.saveOrUpdate(gettasklistConfig));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:GettasklistConfig:edit")
    @Log(title = "多部门用户配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody GettasklistConfig gettasklistConfig)
    {
        try{
            boolean b = gettasklistConfigService.updateById(gettasklistConfig);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:GettasklistConfig:remove")
    @Log(title = "多部门用户配置", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(gettasklistConfigService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<GettasklistConfig> util = new ExcelUtil<>(GettasklistConfig.class);
        util.importTemplateExcel(response, "多部门用户配置数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "多部门用户配置", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:GettasklistConfig:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<GettasklistConfig> util = new ExcelUtil<>(GettasklistConfig.class);
        List<GettasklistConfig> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = gettasklistConfigService.importGettasklistConfig(dataList, updateSupport, operName);
        return success(message);
    }
}

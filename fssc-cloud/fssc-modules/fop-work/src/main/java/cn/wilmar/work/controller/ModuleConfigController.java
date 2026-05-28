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
import cn.wilmar.work.domain.ModuleConfig;
import cn.wilmar.work.service.IModuleConfigService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 模块上线时间配置Controller
 * 
 * @author lujunda
 * @date 2025-05-16
 */
@Api("模块上线时间配置")
@RestController
@RequestMapping("/moduleconfig")
public class ModuleConfigController extends BaseController
{
    @Autowired
    private IModuleConfigService moduleConfigService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:moduleconfig:list")
    @GetMapping("/list")
    public TableDataInfo list(ModuleConfig moduleConfig)
    {
        startPage();
        List<ModuleConfig> list = moduleConfigService.selectModuleConfigList(moduleConfig);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:moduleconfig:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(moduleConfigService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:moduleconfig:export")
    @Log(title = "模块上线时间配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ModuleConfig moduleConfig)
    {
        List<ModuleConfig> list = moduleConfigService.selectModuleConfigList(moduleConfig);
        ExcelUtil<ModuleConfig> util = new ExcelUtil<ModuleConfig>(ModuleConfig.class);
        util.exportExcel(response, list, "模块上线时间配置数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:moduleconfig:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(moduleConfigService.selectModuleConfigById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:moduleconfig:add")
    @Log(title = "模块上线时间配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ModuleConfig moduleConfig)
    {
        return toAjax(moduleConfigService.saveOrUpdate(moduleConfig));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:moduleconfig:edit")
    @Log(title = "模块上线时间配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ModuleConfig moduleConfig)
    {
        try{
            boolean b = moduleConfigService.updateById(moduleConfig);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:moduleconfig:remove")
    @Log(title = "模块上线时间配置", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(moduleConfigService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<ModuleConfig> util = new ExcelUtil<>(ModuleConfig.class);
        util.importTemplateExcel(response, "模块上线时间配置数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "模块上线时间配置", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:moduleconfig:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<ModuleConfig> util = new ExcelUtil<>(ModuleConfig.class);
        List<ModuleConfig> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = moduleConfigService.importModuleConfig(dataList, updateSupport, operName);
        return success(message);
    }
}

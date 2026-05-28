package cn.wilmar.system.controller;

import cn.wilmar.system.domain.RpaConfig;
import cn.wilmar.system.service.IRpaConfigService;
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
 * RPA配置Controller
 * 
 * @author shijunyi
 * @date 2024-07-26
 */
@Api("RPA配置")
@RestController
@RequestMapping("/rpaconfig")
public class RpaConfigController extends BaseController
{
    @Autowired
    private IRpaConfigService rpaConfigService;

    @ApiOperation("查询列表")
    @RequiresPermissions("system:rpaconfig:list")
    @GetMapping("/list")
    public TableDataInfo list(RpaConfig rpaConfig)
    {
        startPage();
        List<RpaConfig> list = rpaConfigService.selectRpaConfigList(rpaConfig);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:rpaconfig:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(rpaConfigService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:rpaconfig:export")
    @Log(title = "RPA配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, RpaConfig rpaConfig)
    {
        List<RpaConfig> list = rpaConfigService.selectRpaConfigList(rpaConfig);
        ExcelUtil<RpaConfig> util = new ExcelUtil<RpaConfig>(RpaConfig.class);
        util.exportExcel(response, list, "RPA配置数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:rpaconfig:query")
    @GetMapping(value = "/{configId}")
    public AjaxResult getInfo(@PathVariable("configId") String configId)
    {
        return success(rpaConfigService.selectRpaConfigByConfigId(configId));
    }

    @ApiOperation("新增")
    @RequiresPermissions("system:rpaconfig:add")
    @Log(title = "RPA配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody RpaConfig rpaConfig)
    {
        rpaConfig.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getUserName());
        return toAjax(rpaConfigService.insertRpaConfig(rpaConfig));
    }

    @ApiOperation("修改")
    @RequiresPermissions("system:rpaconfig:edit")
    @Log(title = "RPA配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody RpaConfig rpaConfig)
    {
       rpaConfig.setUpdateBy(FopSecurityUtils.getLoginUser().getSysUser().getUserName());
       return  toAjax(rpaConfigService.updateRpaConfig(rpaConfig));
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:rpaconfig:remove")
    @Log(title = "RPA配置", businessType = BusinessType.DELETE)
	@DeleteMapping("/{configIds}")
    public AjaxResult remove(@PathVariable String[] configIds)
    {
        return toAjax(rpaConfigService.deleteRpaConfigByConfigIds(configIds));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<RpaConfig> util = new ExcelUtil<>(RpaConfig.class);
        util.importTemplateExcel(response, "RPA配置数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "RPA配置", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:rpaconfig:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<RpaConfig> util = new ExcelUtil<>(RpaConfig.class);
        List<RpaConfig> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = rpaConfigService.importRpaConfig(dataList, updateSupport, operName);
        return success(message);
    }
}

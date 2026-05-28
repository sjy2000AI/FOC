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
import cn.wilmar.work.domain.ModuleConfigVisible;
import cn.wilmar.work.service.IModuleConfigVisibleService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 瑕疵模块显隐配置
Controller
 * 
 * @author lujunda
 * @date 2025-06-25
 */
@Api("瑕疵模块显隐配置")
@RestController
@RequestMapping("/flawModuleVisible")
public class ModuleConfigVisibleController extends BaseController
{
    @Autowired
    private IModuleConfigVisibleService moduleConfigVisibleService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(ModuleConfigVisible moduleConfigVisible)
    {
        startPage();
        List<ModuleConfigVisible> list = moduleConfigVisibleService.selectModuleConfigVisibleList(moduleConfigVisible);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(moduleConfigVisibleService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "瑕疵模块显隐配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ModuleConfigVisible moduleConfigVisible)
    {
        List<ModuleConfigVisible> list = moduleConfigVisibleService.selectModuleConfigVisibleList(moduleConfigVisible);
        ExcelUtil<ModuleConfigVisible> util = new ExcelUtil<ModuleConfigVisible>(ModuleConfigVisible.class);
        util.exportExcel(response, list, "瑕疵模块显隐配置数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(moduleConfigVisibleService.selectModuleConfigVisibleById(id));
    }

    @ApiOperation("新增")
    @Log(title = "瑕疵模块显隐配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ModuleConfigVisible moduleConfigVisible)
    {
        return toAjax(moduleConfigVisibleService.saveOrUpdate(moduleConfigVisible));
    }

    @ApiOperation("修改")
    @Log(title = "瑕疵模块显隐配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ModuleConfigVisible moduleConfigVisible)
    {
        try{
            boolean b = moduleConfigVisibleService.updateById(moduleConfigVisible);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "瑕疵模块显隐配置", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(moduleConfigVisibleService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<ModuleConfigVisible> util = new ExcelUtil<>(ModuleConfigVisible.class);
        util.importTemplateExcel(response, "瑕疵模块显隐配置数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "瑕疵模块显隐配置", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<ModuleConfigVisible> util = new ExcelUtil<>(ModuleConfigVisible.class);
        List<ModuleConfigVisible> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = moduleConfigVisibleService.importModuleConfigVisible(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("根据参数获取唯一匹配的瑕疵模块显隐配置")
    @PostMapping("/getVisable")
    public AjaxResult getFlawModuleVisibleByParams(@RequestBody ModuleConfigVisible moduleConfigVisible) {
        ModuleConfigVisible result = moduleConfigVisibleService.getFlawModuleVisibleByParams(moduleConfigVisible);
        if (result != null) {
            return success(result);
        } else {
            return error("单据状态有误，请联系开发人员");
        }
    }

}

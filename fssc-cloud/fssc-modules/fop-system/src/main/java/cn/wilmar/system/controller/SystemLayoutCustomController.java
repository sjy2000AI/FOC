package cn.wilmar.system.controller;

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
import cn.wilmar.system.domain.SystemLayoutCustom;
import cn.wilmar.system.service.ISystemLayoutCustomService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 自定义布局Controller
 * 
 * @author kongjie
 * @date 2024-04-12
 */
@Api("自定义布局")
@RestController
@RequestMapping("/layout-custom")
public class SystemLayoutCustomController extends BaseController
{
    @Autowired
    private ISystemLayoutCustomService systemLayoutCustomService;

    @ApiOperation("查询列表")
    @RequiresPermissions("system:layout:list")
    @GetMapping("/list")
    public TableDataInfo list(SystemLayoutCustom systemLayoutCustom)
    {
        startPage();
        List<SystemLayoutCustom> list = systemLayoutCustomService.selectSystemLayoutCustomList(systemLayoutCustom);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("system:layout:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(systemLayoutCustomService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("system:layout:export")
    @Log(title = "自定义布局", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SystemLayoutCustom systemLayoutCustom)
    {
        List<SystemLayoutCustom> list = systemLayoutCustomService.selectSystemLayoutCustomList(systemLayoutCustom);
        ExcelUtil<SystemLayoutCustom> util = new ExcelUtil<SystemLayoutCustom>(SystemLayoutCustom.class);
        util.exportExcel(response, list, "自定义布局数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("system:layout:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(systemLayoutCustomService.selectSystemLayoutCustomById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("system:layout:add")
    @Log(title = "自定义布局", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SystemLayoutCustom systemLayoutCustom)
    {
        return toAjax(systemLayoutCustomService.saveOrUpdate(systemLayoutCustom));
    }

    @ApiOperation("修改")
    @RequiresPermissions("system:layout:edit")
    @Log(title = "自定义布局", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SystemLayoutCustom systemLayoutCustom)
    {
        try{
            boolean b = systemLayoutCustomService.updateById(systemLayoutCustom);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("system:layout:remove")
    @Log(title = "自定义布局", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(systemLayoutCustomService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<SystemLayoutCustom> util = new ExcelUtil<>(SystemLayoutCustom.class);
        util.importTemplateExcel(response, "自定义布局数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "自定义布局", businessType = BusinessType.IMPORT)
    @RequiresPermissions("system:layout:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<SystemLayoutCustom> util = new ExcelUtil<>(SystemLayoutCustom.class);
        List<SystemLayoutCustom> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = systemLayoutCustomService.importSystemLayoutCustom(dataList, updateSupport, operName);
        return success(message);
    }
}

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
import cn.wilmar.work.domain.SpilitDataConfig;
import cn.wilmar.work.service.ISpilitDataConfigService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 拆分配置Controller
 * 
 * @author shijunyi
 * @date 2025-01-13
 */
@Api("拆分配置")
@RestController
@RequestMapping("/SpilitDataConfig")
public class SpilitDataConfigController extends BaseController
{
    @Autowired
    private ISpilitDataConfigService spilitDataConfigService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:SpilitDataConfig:list")
    @GetMapping("/list")
    public TableDataInfo list(SpilitDataConfig spilitDataConfig)
    {
        startPage();
        List<SpilitDataConfig> list = spilitDataConfigService.selectSpilitDataConfigList(spilitDataConfig);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:SpilitDataConfig:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(spilitDataConfigService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:SpilitDataConfig:export")
    @Log(title = "拆分配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SpilitDataConfig spilitDataConfig)
    {
        List<SpilitDataConfig> list = spilitDataConfigService.selectSpilitDataConfigList(spilitDataConfig);
        ExcelUtil<SpilitDataConfig> util = new ExcelUtil<SpilitDataConfig>(SpilitDataConfig.class);
        util.exportExcel(response, list, "拆分配置数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:SpilitDataConfig:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(spilitDataConfigService.selectSpilitDataConfigById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:SpilitDataConfig:add")
    @Log(title = "拆分配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SpilitDataConfig spilitDataConfig)
    {
        return toAjax(spilitDataConfigService.saveOrUpdate(spilitDataConfig));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:SpilitDataConfig:edit")
    @Log(title = "拆分配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SpilitDataConfig spilitDataConfig)
    {
        try{
            boolean b = spilitDataConfigService.updateById(spilitDataConfig);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:SpilitDataConfig:remove")
    @Log(title = "拆分配置", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(spilitDataConfigService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<SpilitDataConfig> util = new ExcelUtil<>(SpilitDataConfig.class);
        util.importTemplateExcel(response, "拆分配置数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "拆分配置", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:SpilitDataConfig:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<SpilitDataConfig> util = new ExcelUtil<>(SpilitDataConfig.class);
        List<SpilitDataConfig> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = spilitDataConfigService.importSpilitDataConfig(dataList, updateSupport, operName);
        return success(message);
    }
}

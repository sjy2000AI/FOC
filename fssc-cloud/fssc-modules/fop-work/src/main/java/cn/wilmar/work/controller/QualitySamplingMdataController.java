package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import java.util.Map;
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
import cn.wilmar.work.domain.QualitySamplingMdata;
import cn.wilmar.work.service.IQualitySamplingMdataService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 质量抽检主数据维护Controller
 *
 * @author lujunda
 * @date 2026-02-24
 */
@Api("质量抽检主数据维护")
@RestController
@RequestMapping("/qualitySamplingMdata")
public class QualitySamplingMdataController extends BaseController
{
    @Autowired
    private IQualitySamplingMdataService qualitySamplingMdataService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:qualitySamplingMdata:list")
    @GetMapping("/list")
    public TableDataInfo list(QualitySamplingMdata qualitySamplingMdata)
    {
        startPage();
        List<QualitySamplingMdata> list = qualitySamplingMdataService.selectQualitySamplingMdataList(qualitySamplingMdata);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:qualitySamplingMdata:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(qualitySamplingMdataService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:qualitySamplingMdata:export")
    @Log(title = "质量抽检主数据维护", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, QualitySamplingMdata qualitySamplingMdata)
    {
        List<QualitySamplingMdata> list = qualitySamplingMdataService.selectQualitySamplingMdataList(qualitySamplingMdata);
        ExcelUtil<QualitySamplingMdata> util = new ExcelUtil<QualitySamplingMdata>(QualitySamplingMdata.class);
        util.exportExcel(response, list, "质量抽检主数据维护数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:qualitySamplingMdata:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(qualitySamplingMdataService.selectQualitySamplingMdataById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:qualitySamplingMdata:add")
    @Log(title = "质量抽检主数据维护", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody QualitySamplingMdata qualitySamplingMdata)
    {
        return toAjax(qualitySamplingMdataService.saveOrUpdate(qualitySamplingMdata));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:qualitySamplingMdata:edit")
    @Log(title = "质量抽检主数据维护", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody QualitySamplingMdata qualitySamplingMdata)
    {
        try{
            boolean b = qualitySamplingMdataService.updateById(qualitySamplingMdata);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:qualitySamplingMdata:remove")
    @Log(title = "质量抽检主数据维护", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(qualitySamplingMdataService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<QualitySamplingMdata> util = new ExcelUtil<>(QualitySamplingMdata.class);
        util.importTemplateExcel(response, "质量抽检主数据维护数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "质量抽检主数据维护", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:qualitySamplingMdata:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<QualitySamplingMdata> util = new ExcelUtil<>(QualitySamplingMdata.class);
        List<QualitySamplingMdata> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = qualitySamplingMdataService.importQualitySamplingMdata(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * 查询质量抽检项目分类主数据
     */
    @ApiOperation("查询质量抽检项目分类主数据")
    @GetMapping("/Category")
    public AjaxResult listQualitySamplingMdataCategory() {
        List<Map<String, Object>> result = qualitySamplingMdataService.listQualitySamplingMdataCategory();
        return AjaxResult.success(result);
    }
}

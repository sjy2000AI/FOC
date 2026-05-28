package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.QualitySamplingFlaw;
import cn.wilmar.work.service.IQualitySamplingFlawService;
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
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 抽检瑕疵生成Controller
 * 
 * @author ruoyi
 * @date 2026-02-04
 */
@Api("抽检瑕疵生成")
@RestController
@RequestMapping("/qualitySamplingFlaw")
public class QualitySamplingFlawController extends BaseController
{
    @Autowired
    private IQualitySamplingFlawService workQualitySamplingFlawService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(QualitySamplingFlaw qualitySamplingFlaw)
    {
        startPage();
        List<QualitySamplingFlaw> list = workQualitySamplingFlawService.selectWorkQualitySamplingFlawList(qualitySamplingFlaw);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(workQualitySamplingFlawService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "抽检瑕疵生成", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, QualitySamplingFlaw qualitySamplingFlaw)
    {
        List<QualitySamplingFlaw> list = workQualitySamplingFlawService.selectWorkQualitySamplingFlawList(qualitySamplingFlaw);
        ExcelUtil<QualitySamplingFlaw> util = new ExcelUtil<QualitySamplingFlaw>(QualitySamplingFlaw.class);
        util.exportExcel(response, list, "抽检瑕疵生成数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(workQualitySamplingFlawService.selectWorkQualitySamplingFlawById(id));
    }

    @ApiOperation("新增")
    @Log(title = "抽检瑕疵生成", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody QualitySamplingFlaw qualitySamplingFlaw)
    {
        return toAjax(workQualitySamplingFlawService.saveOrUpdate(qualitySamplingFlaw));
    }

    @ApiOperation("修改")
    @Log(title = "抽检瑕疵生成", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody QualitySamplingFlaw qualitySamplingFlaw)
    {
        try{
            boolean b = workQualitySamplingFlawService.updateById(qualitySamplingFlaw);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "抽检瑕疵生成", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(workQualitySamplingFlawService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<QualitySamplingFlaw> util = new ExcelUtil<QualitySamplingFlaw>(QualitySamplingFlaw.class);
        util.importTemplateExcel(response, "抽检瑕疵生成数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "抽检瑕疵生成", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<QualitySamplingFlaw> util = new ExcelUtil<QualitySamplingFlaw>(QualitySamplingFlaw.class);
        List<QualitySamplingFlaw> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = workQualitySamplingFlawService.importWorkQualitySamplingFlaw(dataList, updateSupport, operName);
        return success(message);
    }
}

package cn.wilmar.train.controller;

import cn.wilmar.train.domain.RegionalResultsSummary;
import cn.wilmar.train.service.IRegionalResultsSummaryService;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 结果区域汇总Controller
 * 
 * @author kongjie
 * @date 2024-05-09
 */
@Api("结果区域汇总")
@RestController
@RequestMapping("/summary")
public class RegionalResultsSummaryController extends BaseController
{
    @Autowired
    private IRegionalResultsSummaryService regionalResultsSummaryService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(RegionalResultsSummary regionalResultsSummary)
    {
        startPage();
        List<RegionalResultsSummary> list = regionalResultsSummaryService.selectRegionalResultsSummaryList(regionalResultsSummary);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(regionalResultsSummaryService.list());
    }


    @ApiOperation("导出列表")
    @FopLog(title = "结果区域汇总", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, RegionalResultsSummary regionalResultsSummary)
    {
        List<RegionalResultsSummary> list = regionalResultsSummaryService.selectRegionalResultsSummaryList(regionalResultsSummary);
        ExcelUtil<RegionalResultsSummary> util = new ExcelUtil<RegionalResultsSummary>(RegionalResultsSummary.class);
        util.exportExcel(response, list, "结果区域汇总数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(regionalResultsSummaryService.selectRegionalResultsSummaryById(id));
    }

    @ApiOperation("新增")
    @FopLog(title = "结果区域汇总", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody RegionalResultsSummary regionalResultsSummary)
    {
        return toAjax(regionalResultsSummaryService.saveOrUpdate(regionalResultsSummary));
    }

    @ApiOperation("修改")
    @FopLog(title = "结果区域汇总", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody RegionalResultsSummary regionalResultsSummary)
    {
        try{
            boolean b = regionalResultsSummaryService.updateById(regionalResultsSummary);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @FopLog(title = "结果区域汇总", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(regionalResultsSummaryService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<RegionalResultsSummary> util = new ExcelUtil<>(RegionalResultsSummary.class);
        util.importTemplateExcel(response, "结果区域汇总数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "结果区域汇总", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<RegionalResultsSummary> util = new ExcelUtil<>(RegionalResultsSummary.class);
        List<RegionalResultsSummary> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = regionalResultsSummaryService.importRegionalResultsSummary(dataList, updateSupport, operName);
        return success(message);
    }
}

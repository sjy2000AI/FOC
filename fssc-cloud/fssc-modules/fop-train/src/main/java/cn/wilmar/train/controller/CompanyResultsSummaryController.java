package cn.wilmar.train.controller;

import cn.wilmar.train.domain.CompanyResultsSummary;
import cn.wilmar.train.service.ICompanyResultsSummaryService;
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
 * 公司结果汇总Controller
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
@Api("公司结果汇总")
@RestController
@RequestMapping("/company")
public class CompanyResultsSummaryController extends BaseController
{
    @Autowired
    private ICompanyResultsSummaryService companyResultsSummaryService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(CompanyResultsSummary companyResultsSummary)
    {
        startPage();
        List<CompanyResultsSummary> list = companyResultsSummaryService.selectCompanyResultsSummaryList(companyResultsSummary);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(companyResultsSummaryService.list());
    }


    @ApiOperation("导出列表")
    @FopLog(title = "公司结果汇总", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CompanyResultsSummary companyResultsSummary)
    {
        List<CompanyResultsSummary> list = companyResultsSummaryService.selectCompanyResultsSummaryList(companyResultsSummary);
        ExcelUtil<CompanyResultsSummary> util = new ExcelUtil<CompanyResultsSummary>(CompanyResultsSummary.class);
        util.exportExcel(response, list, "公司结果汇总数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(companyResultsSummaryService.selectCompanyResultsSummaryById(id));
    }

    @ApiOperation("新增")
    @FopLog(title = "公司结果汇总", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CompanyResultsSummary companyResultsSummary)
    {
        return toAjax(companyResultsSummaryService.saveOrUpdate(companyResultsSummary));
    }

    @ApiOperation("修改")
    @FopLog(title = "公司结果汇总", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CompanyResultsSummary companyResultsSummary)
    {
        try{
            boolean b = companyResultsSummaryService.updateById(companyResultsSummary);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @FopLog(title = "公司结果汇总", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(companyResultsSummaryService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<CompanyResultsSummary> util = new ExcelUtil<>(CompanyResultsSummary.class);
        util.importTemplateExcel(response, "公司结果汇总数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "公司结果汇总", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<CompanyResultsSummary> util = new ExcelUtil<>(CompanyResultsSummary.class);
        List<CompanyResultsSummary> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = companyResultsSummaryService.importCompanyResultsSummary(dataList, updateSupport, operName);
        return success(message);
    }
}

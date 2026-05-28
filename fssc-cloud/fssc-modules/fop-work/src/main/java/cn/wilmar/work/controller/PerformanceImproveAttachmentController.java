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
import cn.wilmar.work.domain.PerformanceImproveAttachment;
import cn.wilmar.work.service.IPerformanceImproveAttachmentService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 绩效改进附件Controller
 * 
 * @author lujunda
 * @date 2025-12-30
 */
@Api("绩效改进附件")
@RestController
@RequestMapping("/attachment")
public class PerformanceImproveAttachmentController extends BaseController
{
    @Autowired
    private IPerformanceImproveAttachmentService performanceImproveAttachmentService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(PerformanceImproveAttachment performanceImproveAttachment)
    {
        startPage();
        List<PerformanceImproveAttachment> list = performanceImproveAttachmentService.selectPerformanceImproveAttachmentList(performanceImproveAttachment);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(performanceImproveAttachmentService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "绩效改进附件", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PerformanceImproveAttachment performanceImproveAttachment)
    {
        List<PerformanceImproveAttachment> list = performanceImproveAttachmentService.selectPerformanceImproveAttachmentList(performanceImproveAttachment);
        ExcelUtil<PerformanceImproveAttachment> util = new ExcelUtil<PerformanceImproveAttachment>(PerformanceImproveAttachment.class);
        util.exportExcel(response, list, "绩效改进附件数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(performanceImproveAttachmentService.selectPerformanceImproveAttachmentById(id));
    }

    @ApiOperation("新增")
    @Log(title = "绩效改进附件", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PerformanceImproveAttachment performanceImproveAttachment)
    {
        return toAjax(performanceImproveAttachmentService.saveOrUpdate(performanceImproveAttachment));
    }

    @ApiOperation("修改")
    @Log(title = "绩效改进附件", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PerformanceImproveAttachment performanceImproveAttachment)
    {
        try{
            boolean b = performanceImproveAttachmentService.updateById(performanceImproveAttachment);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "绩效改进附件", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(performanceImproveAttachmentService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<PerformanceImproveAttachment> util = new ExcelUtil<>(PerformanceImproveAttachment.class);
        util.importTemplateExcel(response, "绩效改进附件数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "绩效改进附件", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<PerformanceImproveAttachment> util = new ExcelUtil<>(PerformanceImproveAttachment.class);
        List<PerformanceImproveAttachment> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = performanceImproveAttachmentService.importPerformanceImproveAttachment(dataList, updateSupport, operName);
        return success(message);
    }
}

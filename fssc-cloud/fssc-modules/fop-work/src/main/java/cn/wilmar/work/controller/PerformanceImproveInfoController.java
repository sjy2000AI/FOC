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
import cn.wilmar.work.domain.PerformanceImproveInfo;
import cn.wilmar.work.service.IPerformanceImproveInfoService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 绩效改进子表-阶段考核指标Controller
 * 
 * @author lujunda
 * @date 2025-11-05
 */
@Api("绩效改进子表-阶段考核指标")
@RestController
@RequestMapping("/PerformanceImproveInfo")
public class PerformanceImproveInfoController extends BaseController
{
    @Autowired
    private IPerformanceImproveInfoService performanceImproveInfoService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(PerformanceImproveInfo performanceImproveInfo)
    {
        startPage();
        logger.info("查询列表de参数{}",performanceImproveInfo);
        List<PerformanceImproveInfo> list = performanceImproveInfoService.selectPerformanceImproveInfoList(performanceImproveInfo);
        logger.info("获取的数据{}",list);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(performanceImproveInfoService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "绩效改进子表-阶段考核指标", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PerformanceImproveInfo performanceImproveInfo)
    {
        List<PerformanceImproveInfo> list = performanceImproveInfoService.selectPerformanceImproveInfoList(performanceImproveInfo);
        ExcelUtil<PerformanceImproveInfo> util = new ExcelUtil<PerformanceImproveInfo>(PerformanceImproveInfo.class);
        util.exportExcel(response, list, "绩效改进子表-阶段考核指标数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(performanceImproveInfoService.selectPerformanceImproveInfoById(id));
    }

    @ApiOperation("新增")
    @Log(title = "绩效改进子表-阶段考核指标", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PerformanceImproveInfo performanceImproveInfo)
    {
        return toAjax(performanceImproveInfoService.saveOrUpdate(performanceImproveInfo));
    }

    @ApiOperation("修改")
    @Log(title = "绩效改进子表-阶段考核指标", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PerformanceImproveInfo performanceImproveInfo)
    {
        try{
            boolean b = performanceImproveInfoService.updateById(performanceImproveInfo);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "绩效改进子表-阶段考核指标", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(performanceImproveInfoService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<PerformanceImproveInfo> util = new ExcelUtil<>(PerformanceImproveInfo.class);
        util.importTemplateExcel(response, "绩效改进子表-阶段考核指标数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "绩效改进子表-阶段考核指标", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<PerformanceImproveInfo> util = new ExcelUtil<>(PerformanceImproveInfo.class);
        List<PerformanceImproveInfo> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = performanceImproveInfoService.importPerformanceImproveInfo(dataList, updateSupport, operName);
        return success(message);
    }
}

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
import cn.wilmar.work.domain.PerformanceBonus;
import cn.wilmar.work.service.IPerformanceBonusService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 绩效奖金Controller
 * 
 * @author lujunda
 * @date 2025-07-31
 */
@Api("绩效奖金")
@RestController
@RequestMapping("/PerformanceBonus")
public class PerformanceBonusController extends BaseController
{
    @Autowired
    private IPerformanceBonusService performanceBonusService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(PerformanceBonus performanceBonus)
    {
        startPage();
        List<PerformanceBonus> list = performanceBonusService.selectPerformanceBonusList(performanceBonus);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(performanceBonusService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "绩效奖金", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PerformanceBonus performanceBonus)
    {
        List<PerformanceBonus> list = performanceBonusService.selectPerformanceBonusList(performanceBonus);
        ExcelUtil<PerformanceBonus> util = new ExcelUtil<PerformanceBonus>(PerformanceBonus.class);
        util.exportExcel(response, list, "绩效奖金数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(performanceBonusService.selectPerformanceBonusById(id));
    }

    @ApiOperation("新增")
    @Log(title = "绩效奖金", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PerformanceBonus performanceBonus)
    {
        return toAjax(performanceBonusService.saveOrUpdate(performanceBonus));
    }

    @ApiOperation("修改")
    @Log(title = "绩效奖金", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PerformanceBonus performanceBonus)
    {
        try{
            boolean b = performanceBonusService.updateById(performanceBonus);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "绩效奖金", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(performanceBonusService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<PerformanceBonus> util = new ExcelUtil<>(PerformanceBonus.class);
        util.importTemplateExcel(response, "绩效奖金数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "绩效奖金", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<PerformanceBonus> util = new ExcelUtil<>(PerformanceBonus.class);
        List<PerformanceBonus> dataList = util.importExcel(file.getInputStream(),1);
        String operName = FopSecurityUtils.getUsername();
        String message = performanceBonusService.importPerformanceBonus(dataList, updateSupport, operName);
        return success(message);
    }


    @ApiOperation("提交绩效奖金数据")
    @Log(title = "绩效奖金", businessType = BusinessType.UPDATE)
    @PostMapping("/submit")
    public AjaxResult submitPerformanceBonus(@RequestBody List<PerformanceBonus> dataList) {
        try {
            // 调用服务层进行数据校验和处理
            String result = performanceBonusService.submitPerformanceBonus(dataList);
            return AjaxResult.success(result);
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    @ApiOperation("驳回(作废)绩效奖金数据")
    @Log(title = "绩效奖金", businessType = BusinessType.UPDATE)
    @PostMapping("/reject")
    public AjaxResult rejectPerformanceBonus(@RequestBody List<PerformanceBonus> dataList) {
        try {
            // 设置billFlag为'4'（作废状态）
            dataList.forEach(data -> data.setBillFlag("4"));
            // 批量更新数据
            boolean result = performanceBonusService.updateBatchById(dataList);
            return result ? AjaxResult.success("驳回成功") : AjaxResult.error("驳回失败");
        } catch (Exception e) {
            return AjaxResult.error("驳回失败：" + e.getMessage());
        }
    }

    @ApiOperation("同意（发布）绩效奖金数据")
    @Log(title = "绩效奖金", businessType = BusinessType.UPDATE)
    @PostMapping("/approve")
    public AjaxResult approvePerformanceBonus(@RequestBody List<PerformanceBonus> dataList) {
        try {
            // 设置billFlag为'3'（同意状态）
            dataList.forEach(data -> data.setBillFlag("3"));
            // 批量更新数据
            boolean result = performanceBonusService.updateBatchById(dataList);
            return result ? AjaxResult.success("发布成功") : AjaxResult.error("发布失败");
        } catch (Exception e) {
            return AjaxResult.error("发布失败：" + e.getMessage());
        }
    }
    @ApiOperation("取消发布绩效奖金数据")
    @Log(title = "绩效奖金", businessType = BusinessType.UPDATE)
    @PostMapping("/cancelPublish")
    public AjaxResult cancelPublishPerformanceBonus(@RequestBody List<PerformanceBonus> dataList) {
        try {
            // 设置billFlag为'5'（取消发布状态）
            dataList.forEach(data -> data.setBillFlag("5"));
            // 批量更新数据
            boolean result = performanceBonusService.updateBatchById(dataList);
            return result ? AjaxResult.success("取消发布成功") : AjaxResult.error("取消发布失败");
        } catch (Exception e) {
            return AjaxResult.error("取消发布失败：" + e.getMessage());
        }
    }
}

package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.io.IOException;
import java.util.Set;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.Flawpending;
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
import cn.wilmar.work.domain.FlawpendingImprove;
import cn.wilmar.work.service.IFlawpendingImproveService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 改善措施Controller
 * 
 * @author lujunda
 * @date 2025-06-03
 */
@Api("改善措施")
@RestController
@RequestMapping("/flawImproveMeasure")
public class FlawpendingImproveController extends BaseController
{
    @Autowired
    private IFlawpendingImproveService flawpendingImproveService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(FlawpendingImprove flawpendingImprove)
    {
        startPage();
        List<FlawpendingImprove> list = flawpendingImproveService.selectFlawpendingImproveList(flawpendingImprove);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(flawpendingImproveService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "改善措施", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, FlawpendingImprove flawpendingImprove)
    {
        List<FlawpendingImprove> list = flawpendingImproveService.selectFlawpendingImproveList(flawpendingImprove);
        ExcelUtil<FlawpendingImprove> util = new ExcelUtil<FlawpendingImprove>(FlawpendingImprove.class);
        util.exportExcel(response, list, "改善措施数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(flawpendingImproveService.selectFlawpendingImproveById(id));
    }

    @ApiOperation("新增")
    @Log(title = "改善措施", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FlawpendingImprove flawpendingImprove)
    {
        return toAjax(flawpendingImproveService.saveOrUpdate(flawpendingImprove));
    }

    @ApiOperation("修改")
    @Log(title = "改善措施", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FlawpendingImprove flawpendingImprove)
    {
        try{
            boolean b = flawpendingImproveService.updateById(flawpendingImprove);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "改善措施", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(flawpendingImproveService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<FlawpendingImprove> util = new ExcelUtil<>(FlawpendingImprove.class);
        util.importTemplateExcel(response, "改善措施数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "改善措施", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<FlawpendingImprove> util = new ExcelUtil<>(FlawpendingImprove.class);
        List<FlawpendingImprove> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = flawpendingImproveService.importFlawpendingImprove(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("根据流程编号查询改善措施")
    @GetMapping("/processNumber/{processNumber}")
    public AjaxResult getByProcessNumber(@PathVariable String processNumber) {
        try {
            // 构造查询条件
            FlawpendingImprove query = new FlawpendingImprove();
            query.setProcessNumber(processNumber);

            // 调用 service 查询
            List<FlawpendingImprove> result = flawpendingImproveService.selectFlawpendingImproveList(query);

            return success(result);
        } catch (Exception e) {
            return AjaxResult.error("查询失败: " + e.getMessage());
        }
    }

    @ApiOperation("根据流程编号列表获取改善措施并拼接字段")
    @PostMapping("/getImproveList")
    public AjaxResult getImproveList(@RequestBody List<Flawpending> flawpendingList) {
        try {
            // 遍历传入的列表
            for (Flawpending flawpending : flawpendingList) {
                // 根据processNumber查询数据库中的改善措施记录
                FlawpendingImprove queryImprove = new FlawpendingImprove();
                queryImprove.setProcessNumber(flawpending.getProcessNumber());
                List<FlawpendingImprove> improveList = flawpendingImproveService.selectFlawpendingImproveList(queryImprove);

                // 如果查询到数据，则处理字段拼接
                if (improveList != null && !improveList.isEmpty()) {
                    // 使用LinkedHashSet来去重并保持顺序
                    Set<String> isMitigationNeededSet = new LinkedHashSet<>();
                    Set<String> impactElimMeasuresSet = new LinkedHashSet<>();
                    Set<String> improveTypeSet = new LinkedHashSet<>();

                    // 遍历所有子表记录
                    for (FlawpendingImprove improve : improveList) {
                        // 收集 is_mitigation_needed 字段值
                        if (improve.getIsMitigationNeeded() != null && !improve.getIsMitigationNeeded().isEmpty()) {
                            isMitigationNeededSet.add(improve.getIsMitigationNeeded());
                        }

                        // 收集 impact_elim_measures 字段值
                        if (improve.getImpactElimMeasures() != null && !improve.getImpactElimMeasures().isEmpty()) {
                            impactElimMeasuresSet.add(improve.getImpactElimMeasures());
                        }

                        // 收集 amelioration_resp 字段值
                        if (improve.getAmeliorationResp() != null && !improve.getAmeliorationResp().isEmpty()) {
                            improveTypeSet.add(improve.getAmeliorationResp());
                        }
                    }

                    // 将去重后的值用分号拼接
                    String isMitigationNeededConcat = String.join(";", isMitigationNeededSet);
                    String impactElimMeasuresConcat = String.join(";", impactElimMeasuresSet);
                    String improveTypeConcat = String.join(";", improveTypeSet);

                    // 将拼接结果赋值给主表的对应字段
                    flawpending.setIsMitigationNeeded(isMitigationNeededConcat);
                    flawpending.setImpactElimMeasures(impactElimMeasuresConcat);
                    flawpending.setAmeliorationResp(improveTypeConcat);
                }
            }

            return success(flawpendingList);
        } catch (Exception e) {
            return AjaxResult.error("查询失败: " + e.getMessage());
        }
    }

}

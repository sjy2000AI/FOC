package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.io.IOException;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.vo.QualitySamplingInfoVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.QualitySamplingInfo;
import cn.wilmar.work.service.IQualitySamplingInfoService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;
import com.github.pagehelper.PageInfo;

/**
 * 质量抽检子表Controller
 * 
 * @author lujunda
 * @date 2026-01-05
 */
@Api("质量抽检子表")
@RestController
@RequestMapping("/qualitySamplingInfo")
public class QualitySamplingInfoController extends BaseController {
    @Autowired
    private IQualitySamplingInfoService qualitySamplingInfoService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(QualitySamplingInfo qualitySamplingInfo) {
        startPage();
        List<QualitySamplingInfo> list = qualitySamplingInfoService.selectQualitySamplingInfoList(qualitySamplingInfo);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll() {
        return getDataTable(qualitySamplingInfoService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "质量抽检子表", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, QualitySamplingInfo qualitySamplingInfo) {
        List<QualitySamplingInfo> list = qualitySamplingInfoService.selectQualitySamplingInfoList(qualitySamplingInfo);
        ExcelUtil<QualitySamplingInfo> util = new ExcelUtil<QualitySamplingInfo>(QualitySamplingInfo.class);
        util.exportExcel(response, list, "质量抽检子表数据");
    }

    @ApiOperation("导出质量抽检待办")
    @Log(title = "质量抽检待办", businessType = BusinessType.EXPORT)
    @PostMapping("/quaSamApproveExport")
    public void quaSamApproveExport(HttpServletResponse response, QualitySamplingInfo qualitySamplingInfo) {
        List<QualitySamplingInfoVo> list = qualitySamplingInfoService.selectPendingQualitySamplingList(qualitySamplingInfo);
        ExcelUtil<QualitySamplingInfoVo> util = new ExcelUtil<QualitySamplingInfoVo>(QualitySamplingInfoVo.class);
        util.exportExcel(response, list, "质量抽检待办");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(qualitySamplingInfoService.selectQualitySamplingInfoById(id));
    }

    @ApiOperation("新增")
    @Log(title = "质量抽检子表", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody QualitySamplingInfo qualitySamplingInfo) {
        return toAjax(qualitySamplingInfoService.saveOrUpdate(qualitySamplingInfo));
    }

    @ApiOperation("修改")
    @Log(title = "质量抽检子表", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody QualitySamplingInfo qualitySamplingInfo) {
        try {
            boolean b = qualitySamplingInfoService.updateById(qualitySamplingInfo);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "质量抽检子表", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(qualitySamplingInfoService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException {
        ExcelUtil<QualitySamplingInfo> util = new ExcelUtil<>(QualitySamplingInfo.class);
        util.importTemplateExcel(response, "质量抽检子表数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "质量抽检管理导入", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<QualitySamplingInfo> util = new ExcelUtil<>(QualitySamplingInfo.class);
        List<QualitySamplingInfo> dataList = util.importExcel(file.getInputStream(), 1);
        String operName = FopSecurityUtils.getUsername();
        String message = qualitySamplingInfoService.importQualitySamplingInfo(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("查询质量抽检待办列表")
    @GetMapping("/qualitySamplingPending")
    public TableDataInfo listQualitySamplingPendingInfo(QualitySamplingInfo qualitySamplingInfo) {
        startPage();
        List<QualitySamplingInfo> pendingList = qualitySamplingInfoService.selectQuaSampInfoList(qualitySamplingInfo);
        // 必须在 VO 转换前取 total，否则 getDataTable 会把当前页条数当作总数
        long total = new PageInfo<>(pendingList).getTotal();
        List<QualitySamplingInfoVo> list = qualitySamplingInfoService.buildPendingQualitySamplingVoList(pendingList);
        TableDataInfo dataTable = getDataTable(list);
        dataTable.setTotal(total);
        return dataTable;
    }

    /**
     * 暂存质量抽检草稿
     *
     * @param draftData 包含主表和子表数据的对象
     * @return AjaxResult
     */
    @ApiOperation("暂存质量抽检草稿")
    @PostMapping("/draft")
    public AjaxResult saveQuaSamFlawDraft(@RequestBody Map<String, Object> draftData) {
        try {
            // 调用服务层处理暂存逻辑
            String result = qualitySamplingInfoService.saveQuaSamFlawDraft(draftData);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("暂存质量抽检草稿失败", e);
            return AjaxResult.error("暂存质量抽检草稿失败：" + e.getMessage());
        }
    }

    /**
     * 审批提交质量抽检
     *
     * @param submitData 包含主表和子表数据的对象
     * @return AjaxResult
     */
    @ApiOperation("审批提交质量抽检")
    @PostMapping("/appealSubmit")
    public AjaxResult submitQuaSamFlaw(@RequestBody Map<String, Object> submitData) {
        try {
            // 调用服务层处理审批提交逻辑
            String result = qualitySamplingInfoService.submitQuaSamFlaw(submitData);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("审批提交质量抽检失败", e);
            logger.error("审批提交质量抽检失败", e);
            return AjaxResult.error("审批提交质量抽检失败：" + e.getMessage());
        }
    }

    @ApiOperation("动态获取批次列表")
    @GetMapping("/flawPushTimes")
    public AjaxResult getFlawPushTimes(@RequestParam String documentNumber) {
        try {
            // 调用服务层方法获取批次列表
            List<Integer> flawPushTimes = qualitySamplingInfoService.getFlawPushTimesByDocumentNumber(documentNumber);

            // 构造返回数据格式
            List<Map<String, Object>> result = flawPushTimes.stream()
                    .map(time -> {
                        Map<String, Object> item = new HashMap<>();
                        item.put("value", time);
                        item.put("label", time);
                        return item;
                    })
                    .collect(Collectors.toList());

            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("获取批次列表失败", e);
            return AjaxResult.error("获取批次列表失败：" + e.getMessage());
        }
    }

    @ApiOperation("获取稽核岗页面下拉数据")
    @GetMapping("/dropdownData")
    public AjaxResult getDropdownData(@RequestParam String documentNumber) {
        try {
            // 调用服务层方法获取费用小类数据
            List<Map<String, Object>> costTypeList = qualitySamplingInfoService.getDropdownData(documentNumber);

            // 调用服务层方法获取校验点列表
            List<Map<String, Object>> checkpointList = qualitySamplingInfoService.getCheckpointList(documentNumber);

            // 构造返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("costTypeList", costTypeList);
            result.put("checkpointList", checkpointList);

            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("获取费用小类下拉数据失败", e);
            return AjaxResult.error("获取费用小类下拉数据失败：" + e.getMessage());
        }
    }

    @ApiOperation("我的抽检")
    @GetMapping("/MyQuaSamInfo")
    public AjaxResult listMyQuaSamInfo(QualitySamplingInfo query) {
        startPage(); // 分页处理
        List<QualitySamplingInfo> list = qualitySamplingInfoService.selectMyQuaSamInfoList(query);
        // 计算统计数据
        Map<String, Object> stats = qualitySamplingInfoService.calculateStatistics(list);

        int pageNo = query.getPageNum();
        int pageSize = query.getPageSize();
        int start = (pageNo - 1) * pageSize;
        int end = Math.min(start + pageSize, list.size());
        // 获取分页数据
        List<QualitySamplingInfo> pageList = list.subList(start, end);
        // 构造返回结果，平铺结构
        Map<String, Object> result = new HashMap<>();
        result.put("totalDocuments", stats.get("totalDocuments"));
        result.put("defectRate", stats.get("defectRate"));
        result.put("confirmedDefectRate", stats.get("confirmedDefectRate"));
        result.put("completionRate", stats.get("completionRate"));
        result.put("samplerDefectRate", stats.get("samplerDefectRate"));
        result.put("pageNo", pageNo);
        result.put("pageSize", pageSize);
        result.put("rows", pageList);
        result.put("total", list.size());
        // 返回封装后的结果
        return AjaxResult.success(result);
    }

    @ApiOperation("导出列表")
    @Log(title = "我的抽检导出", businessType = BusinessType.EXPORT)
    @PostMapping("/myQuaSamInfoExport")
    public void exportMyQualitySampling(HttpServletResponse response, QualitySamplingInfo qualitySamplingInfo) {
        List<QualitySamplingInfo> list = qualitySamplingInfoService.selectMyQuaSamInfoList(qualitySamplingInfo);
        // 调用Service层的字段转换方法
        qualitySamplingInfoService.convertFieldValues(list);
        ExcelUtil<QualitySamplingInfo> util = new ExcelUtil<QualitySamplingInfo>(QualitySamplingInfo.class);
        util.exportExcel(response, list, "我的抽检");
    }

    @ApiOperation("获取瑕疵责任节点下拉选项")
    @GetMapping("/flawNodeOptions")
    public AjaxResult getFlawNodeOptions(@RequestParam String flawPushTimes, @RequestParam String documentNumber) {
        try {
            // 调用服务层方法获取瑕疵责任节点列表
            List<Map<String, Object>> result = qualitySamplingInfoService.getFlawNodeOptions(flawPushTimes, documentNumber);
            return AjaxResult.success(result);
        } catch (Exception e) {
            return AjaxResult.error("获取瑕疵责任节点下拉选项失败：" + e.getMessage());
        }
    }

    /**
     * 更新质量抽检备注
     *
     * @param qualitySamplingInfo 更新备注参数对象
     * @return AjaxResult
     */
    @ApiOperation("更新质量抽检备注")
    @PutMapping("/remark")
    public AjaxResult updateRemark(@RequestBody QualitySamplingInfo qualitySamplingInfo) {
        try {
            // 参数校验
            if (qualitySamplingInfo.getId() == null || qualitySamplingInfo.getId().isEmpty()) {
                return AjaxResult.error("ID不能为空");
            }
            // 调用服务层处理
            boolean result = qualitySamplingInfoService.updateRemark(qualitySamplingInfo);
            if (result) {
                return AjaxResult.success("备注更新成功");
            } else {
                return AjaxResult.error("备注更新失败，记录不存在或已被删除");
            }
        } catch (Exception e) {
            logger.error("更新质量抽检备注失败", e);
            return AjaxResult.error("更新备注失败：" + e.getMessage());
        }
    }
}

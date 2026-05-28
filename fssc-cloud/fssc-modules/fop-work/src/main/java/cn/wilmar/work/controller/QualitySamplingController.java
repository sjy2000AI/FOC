package cn.wilmar.work.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.io.IOException;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.QualitySamplingInfo;
import cn.wilmar.work.service.user.FocUserService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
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
import cn.wilmar.work.domain.QualitySampling;
import cn.wilmar.work.service.IQualitySamplingService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 质量抽检管理Controller
 * 
 * @author lujunda
 * @date 2025-12-24
 */
@Api("质量抽检管理")
@RestController
@RequestMapping("/qualitySampling")
public class QualitySamplingController extends BaseController
{
    @Autowired
    private IQualitySamplingService qualitySamplingService;

    @Autowired
    private FocUserService focUserService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(QualitySampling qualitySampling)
    {
        startPage();
        List<QualitySampling> list = qualitySamplingService.selectQualitySamplingList(qualitySampling);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(qualitySamplingService.list());
    }


    @ApiOperation("导出列表")
    @Log(title = "质量抽检管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, QualitySampling qualitySampling)
    {
        List<QualitySampling> list = qualitySamplingService.exportHistorySamplingList(qualitySampling);
        ExcelUtil<QualitySampling> util = new ExcelUtil<QualitySampling>(QualitySampling.class);
        util.exportExcel(response, list, "历史抽检数据");
    }


    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(qualitySamplingService.selectQualitySamplingById(id));
    }

    /**
     * 获取我的质量抽检草稿
     *
     */
    @GetMapping("/draft")
    public AjaxResult getMyQuaSamDraft() {
        try {
            // 获取当前用户信息
            String currentUsrCode = focUserService.getCurrentUsrCode();
            FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(currentUsrCode, SecurityConstants.INNER).getData();

            if (sysUser == null) {
                return AjaxResult.error("获取用户信息失败");
            }

            // 构建查询条件
            QualitySampling queryCondition = new QualitySampling();
            queryCondition.setBillFlag("0"); // 设置billFlag为0
            queryCondition.setCreateBy(sysUser.getUserName()); // 设置创建人为当前用户名

            // 查询符合条件的质量抽检草稿
            List<QualitySampling> draftList = qualitySamplingService.selectQualitySamplingList(queryCondition);

            // 检查草稿数量
            if (draftList.size() > 1) {
                // 按照 create_time 排序，保留最新的记录
                draftList.sort((o1, o2) -> o2.getCreateTime().compareTo(o1.getCreateTime()));

                // 保留最新的草稿记录
                QualitySampling latestDraft = draftList.getFirst();

                // 删除其余的草稿记录
                List<String> idsToDelete = draftList.stream()
                        .skip(1) // 跳过第一个（最新的）
                        .map(QualitySampling::getId)
                        .collect(Collectors.toList());

                if (!idsToDelete.isEmpty()) {
                    qualitySamplingService.removeBatchByIds(idsToDelete);
                }

                return AjaxResult.success(latestDraft); // 返回最新的草稿对象
            } else if (draftList.size() == 1) {
                return AjaxResult.success(draftList.getFirst()); // 返回单个草稿对象
            } else {
                return AjaxResult.success(null); // 没有草稿时返回null
            }
        } catch (Exception e) {
            return AjaxResult.error("获取质量抽检草稿失败：" + e.getMessage());
        }
    }

    @ApiOperation("新增")
    @Log(title = "质量抽检管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody QualitySampling qualitySampling)
    {
        return toAjax(qualitySamplingService.saveOrUpdate(qualitySampling));
    }

    @ApiOperation("修改")
    @Log(title = "质量抽检管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody QualitySampling qualitySampling)
    {
        try{
            boolean b = qualitySamplingService.updateById(qualitySampling);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "质量抽检管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(qualitySamplingService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<QualitySampling> util = new ExcelUtil<>(QualitySampling.class);
        util.importTemplateExcel(response, "质量抽检管理数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "质量抽检管理", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<QualitySampling> util = new ExcelUtil<>(QualitySampling.class);
        List<QualitySampling> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = qualitySamplingService.importQualitySampling(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * 保存质量抽检草稿
     *
     * @param qualitySampling 主表数据
     * @return AjaxResult
     */
    @ApiOperation("保存质量抽检草稿")
    @RequiresPermissions("work:qualitySampling:saveDraft")
    @Log(title = "质量抽检管理", businessType = BusinessType.UPDATE)
    @PostMapping("/draft")
    public AjaxResult saveQualitySamplingDraft(@RequestBody QualitySampling qualitySampling) {
        try {
            QualitySampling savedQualitySampling = qualitySamplingService.saveQualitySamplingDraft(qualitySampling);
            return AjaxResult.success(savedQualitySampling);
        } catch (Exception e) {
            logger.error("保存质量抽检草稿失败", e);
            return AjaxResult.error("保存质量抽检草稿失败：" + e.getMessage());
        }
    }

    /**
     * 发布质量抽检任务
     *
     * @param taskData 包含主表和子表数据的对象
     * @return AjaxResult
     */
    @ApiOperation("发布质量抽检任务")
    @RequiresPermissions("work:qualitySampling:publishTask")
    @Log(title = "质量抽检管理", businessType = BusinessType.UPDATE)
    @PostMapping("/publish")
    public AjaxResult publishQualitySamplingTask(@RequestBody Map<String, Object> taskData) {
        try {
            // 从 taskData 中提取主表数据
            QualitySampling qualitySampling = new ObjectMapper().convertValue(
                    taskData.get("main"), QualitySampling.class);

            // 从 taskData 中提取子表数据列表
            List<QualitySamplingInfo> qualitySamplingInfoList = new ObjectMapper().convertValue(
                    taskData.get("detail"), new TypeReference<List<QualitySamplingInfo>>() {});

            // 调用服务层处理发布逻辑
            String result = qualitySamplingService.publishQualitySamplingTask(qualitySampling, qualitySamplingInfoList);

            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("发布质量抽检任务失败", e);
            return AjaxResult.error("发布质量抽检任务失败：" + e.getMessage());
        }
    }

    @ApiOperation("获取历史抽检数据")
    @GetMapping("/historySampling")
    public AjaxResult listHistorySampling(QualitySampling query) {
        // 启动分页
        startPage();

        // 调用 Service 层方法获取数据
        List<QualitySampling> list = qualitySamplingService.selectHistorySamplingList(query);

        // 计算虚拟字段
        list.forEach(qualitySamplingService::calculateVirtualFields);

        // 计算总抽检项目（抽检项目名称去重计数）
        long totalProjects = list.stream()
                .map(QualitySampling::getSamplingProjectName) // 获取抽检项目名称
                .filter(java.util.Objects::nonNull) // 过滤掉空值
                .distinct() // 去重
                .count(); // 计数

        // 计算总抽检单据（抽检业务单据总量）
        long totalDocuments = list.stream()
                .mapToLong(qs -> {
                    try {
                        return Long.parseLong(qs.getDocumentCount()); // 将 documentCount 转为数字
                    } catch (NumberFormatException e) {
                        return 0L; // 如果转换失败，默认为0
                    }
                })
                .sum(); // 求和

        // 计算平均完成率（avgCompletionRate）
        double avgCompletionRate = list.stream()
                .map(QualitySampling::getSamplingCompletionRate) // 获取完成率字段
                .filter(rate -> rate != null && rate.endsWith("%")) // 过滤非空且以 % 结尾的数据
                .mapToDouble(rate -> {
                    try {
                        return Double.parseDouble(rate.replace("%", "")); // 去掉 % 并转为数值
                    } catch (NumberFormatException e) {
                        return 0.0; // 转换失败默认为 0
                    }
                })
                .average() // 计算平均值
                .orElse(0.0); // 如果无有效数据，默认为 0

        // 计算平均发现瑕疵率（avgDefectRate）
        double avgDefectRate = list.stream()
                .map(QualitySampling::getSamplingDetectedDefectRate) // 获取发现瑕疵率字段
                .filter(rate -> rate != null && rate.endsWith("%")) // 过滤非空且以 % 结尾的数据
                .mapToDouble(rate -> {
                    try {
                        return Double.parseDouble(rate.replace("%", "")); // 去掉 % 并转为数值
                    } catch (NumberFormatException e) {
                        return 0.0; // 转换失败默认为 0
                    }
                })
                .average() // 计算平均值
                .orElse(0.0); // 如果无有效数据，默认为 0

        // 计算平均抽检人瑕疵率（avgSamplerDefectRate）
        double avgSamplerDefectRate = list.stream()
                .map(QualitySampling::getSamplerDefectRate) // 获取抽检人瑕疵率字段
                .filter(rate -> rate != null && rate.endsWith("%")) // 过滤非空且以 % 结尾的数据
                .mapToDouble(rate -> {
                    try {
                        return Double.parseDouble(rate.replace("%", "")); // 去掉 % 并转为数值
                    } catch (NumberFormatException e) {
                        return 0.0; // 转换失败默认为 0
                    }
                })
                .average() // 计算平均值
                .orElse(0.0); // 如果无有效数据，默认为 0

        // 获取分页数据
        TableDataInfo tableData = getDataTable(list);

        // 构造返回结果，平铺结构
        Map<String, Object> result = new HashMap<>();
        result.put("totalProjects", totalProjects);
        result.put("totalDocuments", totalDocuments);
        result.put("avgCompletionRate", String.format("%.2f%%", avgCompletionRate));
        result.put("avgDefectRate", String.format("%.2f%%", avgDefectRate));
        result.put("avgSamplerDefectRate", String.format("%.2f%%", avgSamplerDefectRate));
        result.put("pageNo", tableData.getPageNo());
        result.put("pageSize", tableData.getPageSize());
        result.put("rows", tableData.getRows());
        result.put("total", tableData.getTotal());

        // 返回封装后的结果
        return AjaxResult.success(result);
    }

    /**
     * 终止任务
     *
     * @param taskData 包含主表和子表数据的对象
     * @return AjaxResult
     */
    @ApiOperation("终止任务")
    @RequiresPermissions("work:qualitySampling:endTask")
    @Log(title = "质量抽检管理", businessType = BusinessType.UPDATE)
    @PostMapping("/endTask")
    public AjaxResult endQualitySamplingTask(@RequestBody Map<String, Object> taskData) {
        try {
            // 调用 Service 层处理终止任务逻辑
            String result = qualitySamplingService.endQualitySamplingTask(taskData);
            return AjaxResult.success(result);
        } catch (Exception e) {
            logger.error("终止任务失败", e);
            return AjaxResult.error("终止任务失败：" + e.getMessage());
        }
    }

    // 处理超期抽检单据
    @GetMapping("/QualitySamplingJob")
    public R overdueQualitySamplingJob() {
        try {
            int count = qualitySamplingService.overdueQualitySamplingJob();
            if (count > 0) {
                return R.ok("共处理 " + count + " 条超期抽检单");
            } else {
                return R.fail("暂无符合条件的单据");
            }
        } catch (Exception e) {
            logger.error("处理超期抽检单据异常", e);
            return R.fail("系统异常，请联系管理员");
        }
    }
}

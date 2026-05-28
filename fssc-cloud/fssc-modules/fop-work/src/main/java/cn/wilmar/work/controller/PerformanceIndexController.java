package cn.wilmar.work.controller;

import java.text.SimpleDateFormat;
import java.util.*;
import java.io.IOException;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.PerformanceIndexInfo;
import cn.wilmar.work.mapper.PerformanceIndexMapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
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
import cn.wilmar.work.domain.PerformanceIndex;
import cn.wilmar.work.service.IPerformanceIndexService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 绩效指标配置Controller
 * 
 * @author shijunyi
 * @date 2025-08-11
 */
@Api("绩效指标配置")
@RestController
@RequestMapping("/performanceMark")
public class PerformanceIndexController extends BaseController
{
    @Autowired
    private IPerformanceIndexService performanceIndexService;
    @Resource
    private RemoteFopSystemService remoteFopUserService;
    @Autowired
    private PerformanceIndexMapper performanceIndexMapper;

    @ApiOperation("查询列表(发布)")
    @RequiresPermissions("work:performanceMark:list")
    @GetMapping("/list")
    public TableDataInfo list(PerformanceIndex performanceIndex)
    {
        List<PerformanceIndex> list = performanceIndexService.selectPerformanceIndexList(performanceIndex);
        return getDataTable(list);
    }

    @ApiOperation("查询列表(未发布)")
    @GetMapping("/listNo")
    @RequiresPermissions("work:performanceMark:listNo")
    public TableDataInfo listNo(PerformanceIndex performanceIndex)
    {
        List<PerformanceIndex> list = performanceIndexService.selectPerformanceIndexListNo(performanceIndex);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:performanceMark:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(performanceIndexService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:performanceMark:export")
    @Log(title = "绩效指标配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PerformanceIndex performanceIndex) {
        // 1. 原有逻辑：查询主表+子表数据（保持不变）
        List<PerformanceIndex> originalList;
        if (performanceIndex != null && StringUtils.isNotBlank(performanceIndex.getId())) {
            // 单条查询：查主表 + 绑定子表
            PerformanceIndex single = performanceIndexService.getById(performanceIndex.getId());
            if (single != null) {
                List<PerformanceIndexInfo> subList = performanceIndexMapper.selectSubListByMainId(single.getId())
                        .stream()
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
                single.setPerformanceIndexInfoList(subList); // 主表绑定子表集合
                originalList = Collections.singletonList(single);
            } else {
                originalList = new ArrayList<>();
            }
        } else {
            // 批量查询：复用现有方法（需确保返回的主表已绑定子表集合）
            originalList = performanceIndexService.selectPerformanceIndexListEx(performanceIndex);
        }

        // 2. 新增核心逻辑：数据拆行（1条主表+N条子表 → N条主表）
        List<PerformanceIndex> exportList = new ArrayList<>();
        for (PerformanceIndex mainData : originalList) {
            List<PerformanceIndexInfo> subList = mainData.getPerformanceIndexInfoList();
            // 情况1：无子表数据 → 直接添加主表（子表字段留空）
            if (subList == null || subList.isEmpty()) {
                exportList.add(mainData);
                continue;
            }
            // 情况2：有子表数据 → 按子表数量拆行，每条主表绑定1条子表
            for (int i = 0; i < subList.size(); i++) {
                // 深拷贝主表（避免修改原主表数据，确保每条导出数据独立）
                PerformanceIndex mainCopy = new PerformanceIndex();
                BeanUtils.copyProperties(mainData, mainCopy); // 拷贝主表所有属性

                // 关键：给拷贝后的主表，只保留当前索引的1条子表（其他子表剔除）
                List<PerformanceIndexInfo> singleSubList = Collections.singletonList(subList.get(i));
                mainCopy.setPerformanceIndexInfoList(singleSubList);

                // 添加到最终导出列表
                exportList.add(mainCopy);
            }
        }

        // 3. 原有导出逻辑：用拆行后的列表导出
        ExcelUtil<PerformanceIndex> util = new ExcelUtil<>(PerformanceIndex.class);
        util.exportExcel(response, exportList, "绩效指标配置数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:performanceMark:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(performanceIndexService.selectPerformanceIndexById(id));
    }

    @ApiOperation("刷新绩效")
    @PostMapping("/refresh")
    public R refresh() {
        return performanceIndexService.refreshPerformanceIndex();
    }

    @ApiOperation("暂存")
    @RequiresPermissions("work:performanceMark:addNow")
    @Log(title = "绩效指标配置暂存", businessType = BusinessType.INSERT)
    @PostMapping("/now")
    public AjaxResult addNow(@RequestBody PerformanceIndex performanceIndex)
    {
        return toAjax(performanceIndexService.insertPerformanceIndexNow(performanceIndex));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:performanceMark:add")
    @Log(title = "绩效指标配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PerformanceIndex performanceIndex)
    {
        return toAjax(performanceIndexService.insertPerformanceIndex(performanceIndex));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:performanceMark:edit")
    @Log(title = "绩效指标配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PerformanceIndex performanceIndex)
    {
        try{
            boolean b = performanceIndexService.updateById(performanceIndex);
            if (!b) {
                throw new RuntimeException("修改失败");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("取消配置")
    @RequiresPermissions("work:performanceMark:cancel")
    @Log(title = "绩效指标配置", businessType = BusinessType.UPDATE)
    @PutMapping("/cancel")
    public AjaxResult cancel(@RequestBody PerformanceIndex performanceIndex)
    {
        try{
            Date cancelDate = performanceIndex.getEvaluationStartDate();
            // 1. 获取当前日期
            Date currentDate = new Date();
            // 2. 计算cancelDate所在月份的最后一天
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(cancelDate);
            // 设置为当月最后一天（月份从0开始，此处无需+1）
            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
            // 将时间设为当天23:59:59，确保覆盖当天所有时间
            calendar.set(Calendar.HOUR_OF_DAY, 23);
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
            Date lastDayOfCancelMonth = calendar.getTime();

            // 3. 比较当前日期是否晚于当月最后一天
            if (currentDate.after(lastDayOfCancelMonth)) {
                throw new RuntimeException("当前日期已超过取消日期，无法取消");
            }
            performanceIndex.setBillFlag("2");
            boolean b = performanceIndexService.updateById(performanceIndex);
            if (!b) {
                throw new RuntimeException("取消失败");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }


    @ApiOperation("删除")
    @RequiresPermissions("work:performanceMark:remove")
    @Log(title = "绩效指标配置", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(performanceIndexService.removeBatchByIds(Arrays.asList(ids)));
    }
}

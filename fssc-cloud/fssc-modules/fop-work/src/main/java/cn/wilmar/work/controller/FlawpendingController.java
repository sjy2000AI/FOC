package cn.wilmar.work.controller;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.time.DayOfWeek;
import java.io.IOException;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.flowable.api.RemoteFlowTaskService;
import cn.wilmar.work.domain.*;
import cn.wilmar.flowable.api.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.api.domain.vo.FlowTodoVo;
import cn.wilmar.work.domain.vo.FlawpendingAppealLeaderVo;
import cn.wilmar.work.domain.vo.FlawpendingAppealVo;
import cn.wilmar.work.domain.vo.FlawpendingVo;
import cn.wilmar.work.domain.vo.ProInfoVo;
import cn.wilmar.work.mapper.FlawpendingMapper;
import cn.wilmar.work.service.*;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.page.PageDomain;
import com.ruoyi.common.core.web.page.TableSupport;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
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
import com.ruoyi.system.api.RemoteFopSystemService;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 瑕疵代办Controller
 *
 * @author lujunda
 * @date 2025-05-13
 */
@Api("瑕疵代办")
@RestController
@Slf4j
@RequestMapping("/flawpending")
public class FlawpendingController extends BaseController
{
    @Autowired
    private IFlawpendingService flawpendingService;

    @Autowired
    private IFlawpendingInfoService flawpendingInfoService;

    @Autowired
    private FlawpendingMapper flawpendingMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private RemoteFlowTaskService remoteFlowTaskService;

    @Autowired
    private IEpmpendingTurnoverService epmpendingTurnoverService;

    @ApiOperation("查询列表")
    @RequiresPermissions("work:flawpending:list")
    @GetMapping("/list")
    public TableDataInfo list(Flawpending flawpending)
    {
        startPage();
        List<Flawpending> list = flawpendingService.selectFlawpendingList(flawpending);
        return getDataTable(list);
    }

    @ApiOperation("查询列表（通过流程编号集合）")
    @RequiresPermissions("work:flawpending:list")
    @PostMapping("/listByProcessNumbers")
    public TableDataInfo listByProcessNumbers(@RequestBody Flawpending flawpending)
    {
        startPage();
        List<Flawpending> list = flawpendingService.selectFlawpendingList(flawpending);
        return getDataTable(list);
    }

    @ApiOperation("查询质量循环登记列表")
    @GetMapping("/listQua")
    public TableDataInfo listQua(Flawpending flawpending,
                                 @RequestParam(required = false) String startDate,
                                 @RequestParam(required = false) String endDate) {
        startPage();
        List<Flawpending> list = flawpendingService.selectQuaFlawpendingList(flawpending, startDate, endDate);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:flawpending:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(flawpendingService.list());
    }

    @ApiOperation("导出列表")
    @RequiresPermissions("work:flawpending:export")
    @Log(title = "瑕疵待办审批记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Flawpending flawpending)
    {
        List<Flawpending> list = flawpendingService.selectFlawpendingList(flawpending);
        ExcelUtil<Flawpending> util = new ExcelUtil<Flawpending>(Flawpending.class);
        util.exportExcel(response, list, "瑕疵待办审批记录数据");
    }

    @ApiOperation("瑕疵待办导出列表")
    @Log(title = "瑕疵申诉", businessType = BusinessType.EXPORT)
    @PostMapping("/flawExport")
    public void flawExport(HttpServletResponse response, Flawpending flawpending) {
        List<FlawpendingAppealVo> list = new ArrayList<>();
        if("0".equals(flawpending.getBillFlag())) {
            // 获取当前登录用户 userCode
            String currentUserCode = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode();
            // 设置查询条件：owner_id = currentUserCode
            flawpending.setOwnerId(currentUserCode);
            list = flawpendingService.selectFlawpendingAppealVoList(flawpending);
        } else if ("1".equals(flawpending.getBillFlag())) {
            // 调用deptlist方法获取部门瑕疵待办数据
            TableDataInfo<Flawpending> tableDataInfo = deptlist(flawpending);
            List<Flawpending> deptList = tableDataInfo.getRows();

            // 将Flawpending转换为FlawpendingAppealVo
            if (CollectionUtils.isNotEmpty(deptList)) {
                list = deptList.stream().map(flaw -> {
                    FlawpendingAppealVo vo = new FlawpendingAppealVo();
                    BeanUtils.copyProperties(flaw, vo);
                    vo.setIsQualityAccident(flaw.getIsQualityAccident());
                    return vo;
                }).collect(Collectors.toList());
            }
        }

        // 处理 isQualityAccident
        list.forEach(item -> {
            if ("1".equals(item.getIsQualityAccident())) {
                item.setIsQualityAccident("是");
            } else if ("0".equals(item.getIsQualityAccident())) {
                item.setIsQualityAccident("否");
            }

            // 处理 backComm 和 issueDesc 字段
            String backComm = item.getBackComm();
            String issueDesc = item.getIssueDesc();

            if (backComm != null && !backComm.isEmpty() && issueDesc != null && !issueDesc.isEmpty()) {
                // 如果两个字段都不为空，则显示 "backComm/issueDesc" 格式
                String combinedValue = backComm + "/" + issueDesc;
                item.setBackComm(combinedValue);
                item.setIssueDesc(combinedValue);
            } else if (backComm != null && !backComm.isEmpty()) {
                // 如果只有 backComm 不为空，则两个字段都设置为 backComm 的值
                item.setBackComm(backComm);
                item.setIssueDesc(backComm);
            } else if (issueDesc != null && !issueDesc.isEmpty()) {
                // 如果只有 issueDesc 不为空，则两个字段都设置为 issueDesc 的值
                item.setBackComm(issueDesc);
                item.setIssueDesc(issueDesc);
            } else {
                // 如果两个字段都为空，则保持为空
                item.setBackComm("");
                item.setIssueDesc("");
            }
        });

        ExcelUtil<FlawpendingAppealVo> util = new ExcelUtil<>(FlawpendingAppealVo.class);
        util.exportExcel(response, list, "个人瑕疵待办数据");
    }

    @ApiOperation("主任经理瑕疵待办导出列表")
    @Log(title = "主任经理瑕疵申诉", businessType = BusinessType.EXPORT)
    @PostMapping("/flawLeaderExport")
    public void flawLeaderExport(HttpServletResponse response, Flawpending flawpending) {
        List<FlawpendingAppealLeaderVo> list = new ArrayList<>();

        // 调用deptlist方法获取部门瑕疵待办数据
        TableDataInfo<Flawpending> tableDataInfo = deptlist(flawpending);
        List<Flawpending> deptList = tableDataInfo.getRows();

        // 将Flawpending转换为FlawpendingAppealLeaderVo
        if (CollectionUtils.isNotEmpty(deptList)) {
            list = deptList.stream().map(flaw -> {
                FlawpendingAppealLeaderVo vo = new FlawpendingAppealLeaderVo();
                BeanUtils.copyProperties(flaw, vo);
                vo.setIsQualityAccident(flaw.getIsQualityAccident());
                return vo;
            }).collect(Collectors.toList());
        }

        // 处理 isQualityAccident
        list.forEach(item -> {
            if ("1".equals(item.getIsQualityAccident())) {
                item.setIsQualityAccident("是");
            } else if ("0".equals(item.getIsQualityAccident())) {
                item.setIsQualityAccident("否");
            }

            // 处理 backComm 和 issueDesc 字段
            String backComm = item.getBackComm();
            String issueDesc = item.getIssueDesc();

            if (backComm != null && !backComm.isEmpty() && issueDesc != null && !issueDesc.isEmpty()) {
                // 如果两个字段都不为空，则显示 "backComm/issueDesc" 格式
                String combinedValue = backComm + "/" + issueDesc;
                item.setBackComm(combinedValue);
                item.setIssueDesc(combinedValue);
            } else if (backComm != null && !backComm.isEmpty()) {
                // 如果只有 backComm 不为空，则两个字段都设置为 backComm 的值
                item.setBackComm(backComm);
                item.setIssueDesc(backComm);
            } else if (issueDesc != null && !issueDesc.isEmpty()) {
                // 如果只有 issueDesc 不为空，则两个字段都设置为 issueDesc 的值
                item.setBackComm(issueDesc);
                item.setIssueDesc(issueDesc);
            } else {
                // 如果两个字段都为空，则保持为空
                item.setBackComm("");
                item.setIssueDesc("");
            }
        });

        ExcelUtil<FlawpendingAppealLeaderVo> util = new ExcelUtil<>(FlawpendingAppealLeaderVo.class);
        util.exportExcel(response, list, "主任经理瑕疵待办数据");
    }

    @ApiOperation("质量循环页面导出列表")
    @Log(title = "质量循环", businessType = BusinessType.EXPORT)
    @PostMapping("/quaExport")
    public void quaExport(HttpServletResponse response, Flawpending flawpending)
    {
        List<FlawpendingVo> list = flawpendingService.selectFlawpendingVoList(flawpending);
        list.forEach(item -> {
            // 处理 billFlag
            if ("0".equals(item.getBillFlag())) {
                item.setBillFlag("未开始");
            } else if ("1".equals(item.getBillFlag())) {
                item.setBillFlag("进行中");
            } else if ("9".equals(item.getBillFlag())) {
                item.setBillFlag("已完成");
            }

            // 处理 isQualityAccident
            if ("1".equals(item.getIsQualityAccident())) {
                item.setIsQualityAccident("是");
            } else if ("0".equals(item.getIsQualityAccident())) {
                item.setIsQualityAccident("否");
            }
        });
        ExcelUtil<FlawpendingVo> util = new ExcelUtil<FlawpendingVo>(FlawpendingVo.class);
        util.exportExcel(response, list, "瑕疵代办数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:flawpending:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(flawpendingService.selectFlawpendingById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:flawpending:add")
    @Log(title = "瑕疵代办", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Flawpending flawpending)
    {
        return toAjax(flawpendingService.saveOrUpdate(flawpending));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:flawpending:edit")
    @Log(title = "瑕疵代办", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Flawpending flawpending)
    {
        try{
            boolean b = flawpendingService.updateFlawpending(flawpending);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:flawpending:remove")
    @Log(title = "瑕疵代办", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(flawpendingService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<Flawpending> util = new ExcelUtil<>(Flawpending.class);
        util.importTemplateExcel(response, "瑕疵代办数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "瑕疵代办", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:flawpending:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<Flawpending> util = new ExcelUtil<>(Flawpending.class);
        List<Flawpending> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = flawpendingService.importFlawpending(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * 获取图表数据
     */
    @GetMapping("/chartData")
    public AjaxResult getChartData(String documentRisk, String startDate, String endDate) {
        Map<String, Object> result = new HashMap<>();

        // 风险等级分布：来自 FlawpendingController 对应的数据源
        List<Map<String, Object>> chart1Data = flawpendingService.getRiskLevelDistribution(documentRisk, startDate, endDate);
        // 高频瑕疵TOP10：来自 FlawpendingInfoServiceImpl
        List<Map<String, Object>> chart2Data = flawpendingInfoService.getHighFrequencyFlawsTop10(startDate, endDate);

        result.put("chart1", buildChart1(chart1Data, startDate, endDate));
        result.put("chart2", buildChart2(chart2Data,  startDate, endDate));

        return AjaxResult.success(result);
    }

    // 构建风险等级分布图（chart1）
    private  Map<String, Object> buildChart1(List<Map<String, Object>> data, String startDate, String endDate) {
        Map<String, Object> chart = new HashMap<>();
        chart.put("title", "风险等级分布");

        // 提取所有 documentType 作为 x 轴
        List<String> xAxisData = data.stream()
                .map(map -> (String) map.get("documentType"))
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        // 提取所有 documentRisk 类型作为图例（legend）
        List<String> legendData = data.stream()
                .map(map -> (String) map.get("documentRisk"))
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        // 提取所有 businessType 类型用于进一步细分
        List<String> businessTypes = data.stream()
                .map(map -> (String) map.get("businessType"))
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        // 构建细分的 series 数据
        Map<String, List<Map<String, Object>>> seriesMap = new LinkedHashMap<>();
        for (String risk : legendData) {
            List<Map<String, Object>> seriesItem = xAxisData.stream().map(type -> {
                Map<String, Object> detail = new HashMap<>();
                detail.put("total", countByTypeAndRisk(data, type, risk));

                // 细分 businessType
                Map<String, Integer> businessTypeDetail = new HashMap<>();
                for (String businessType : businessTypes) {
                    int count = countByTypeRiskAndBusinessType(data, type, risk, businessType);
                    if (count > 0) {
                        businessTypeDetail.put(businessType, count);
                    }
                }
                detail.put("businessTypes", businessTypeDetail);
                return detail;
            }).collect(Collectors.toList());
            seriesMap.put(risk, seriesItem);
        }

        // 获取上期数据并计算环比增长率
        String prevStartDate = calculatePrevStartDate(startDate, endDate);
        String prevEndDate = calculatePrevEndDate(startDate);

        List<Map<String, Object>> previousData = flawpendingService.getRiskLevelDistribution(null, prevStartDate, prevEndDate);

        List<Double> growthRateData = xAxisData.stream().map(type -> {
            long currentTotal = legendData.stream()
                    .mapToLong(risk -> countByTypeAndRisk(data, type, risk)).sum();

            long previousTotal = legendData.stream()
                    .mapToLong(risk -> countByTypeAndRisk(previousData, type, risk)).sum();

            return previousTotal == 0 ? 0.0 : ((double) (currentTotal - previousTotal) / previousTotal) * 100;
        }).collect(Collectors.toList());

        chart.put("xAxisData", xAxisData);
        chart.put("legendData", legendData);
        chart.put("businessTypes", businessTypes);
        chart.put("seriesData", seriesMap);
        chart.put("growthRateData", growthRateData); // 新增环比字段

        return chart;
    }


    // 构建高频瑕疵图（chart2）
    private Map<String, Object> buildChart2(List<Map<String, Object>> data,String startDate, String endDate) {
        Map<String, Object> chart = new HashMap<>();
        chart.put("title", "高频瑕疵（TOP10）");

        // 提取 loopIssueMajorType 作为 x 轴
        List<String> xAxisData = data.stream()
                .map(map -> map.get("loopIssueMajorType"))
                .filter(Objects::nonNull)
                .map(Object::toString)
                .distinct()
                .collect(Collectors.toList());

        // 构建细分的 series 数据
        Map<String, List<Map<String, Object>>> seriesMap = new LinkedHashMap<>();
        for (String majorType : xAxisData) {
            // 先按 documentType 分组
            Map<String, List<Map<String, Object>>> groupedByDocType = data.stream()
                    .filter(map -> Objects.equals(map.get("loopIssueMajorType"), majorType))
                    .filter(map -> map.get("documentType") != null)
                    .collect(Collectors.groupingBy(map -> map.get("documentType").toString()));

            // 处理每个 documentType
            List<Map<String, Object>> seriesItem = new ArrayList<>();
            for (Map.Entry<String, List<Map<String, Object>>> entry : groupedByDocType.entrySet()) {
                String documentType = entry.getKey();
                List<Map<String, Object>> items = entry.getValue();

                Map<String, Object> detail = new HashMap<>();
                detail.put("documentType", documentType);

                // 计算该 documentType 的总数
                int total = items.stream()
                        .mapToInt(map -> ((Number) map.get("count")).intValue())
                        .sum();
                detail.put("total", total);

                // 细分 businessType
                Map<String, Integer> businessTypeDetail = new HashMap<>();
                for (Map<String, Object> item : items) {
                    String businessType = (String) item.get("businessType");
                    if (businessType != null) {
                        int count = ((Number) item.get("count")).intValue();
                        businessTypeDetail.merge(businessType, count, Integer::sum);
                    }
                }
                detail.put("businessTypes", businessTypeDetail);
                seriesItem.add(detail);
            }
            seriesMap.put(majorType, seriesItem);
        }

        // 获取上期数据并计算环比增长率
        String prevStartDate = calculatePrevStartDate(startDate, endDate);
        String prevEndDate = calculatePrevEndDate(startDate);

        List<Map<String, Object>> previousData = flawpendingInfoService.getHighFrequencyFlawsTop10(prevStartDate, prevEndDate);

        Map<String, Double> growthRateData = new LinkedHashMap<>();
        for (String type : xAxisData) {
            long currentCount = data.stream()
                    .filter(map -> {
                        Object loopIssueMajorType = map.get("loopIssueMajorType");
                        return loopIssueMajorType != null && loopIssueMajorType.equals(type);
                    })
                    .mapToLong(map -> ((Number) map.get("count")).longValue())
                    .sum();

            long previousCount = previousData.stream()
                    .filter(map -> {
                        Object loopIssueMajorType = map.get("loopIssueMajorType");
                        return loopIssueMajorType != null && loopIssueMajorType.equals(type);
                    })
                    .mapToLong(map -> ((Number) map.get("count")).longValue())
                    .sum();

            double growthRate = previousCount == 0 ? 0 : ((double) (currentCount - previousCount) / previousCount) * 100;
            growthRateData.put(type, growthRate);
        }

        // 计算 TOP10 总数 和 占比
        long topTotal = data.stream()
                .mapToLong(map -> ((Number) map.get("count")).longValue())
                .sum();

        // 查询当前周期内所有瑕疵总数
        long totalFlaws = flawpendingInfoService.getTotalFlawsCount(startDate, endDate);

        double percentage = totalFlaws == 0 ? 0.0 : ((double) topTotal / totalFlaws) * 100;

        // 时间区间描述
        String currentPeriod = getPeriodLabel(startDate, endDate);

        // 添加描述信息到 chart
        Map<String, Object> description = new HashMap<>();
        description.put("currentPeriod", currentPeriod); // 时间区间
        description.put("topTotal", topTotal);           // TOP10总数
        description.put("totalFlaws", totalFlaws);       // 总瑕疵数
        description.put("percentage", Math.round(percentage * 100.0) / 100.0); // 百分比保留两位小数


        chart.put("xAxisData", xAxisData);
        chart.put("seriesData", seriesMap);
        chart.put("growthRateData", growthRateData);
        chart.put("description", description);

        return chart;
    }

    /**
     * 获取风险等级分布图表描述（本月、上月高风险单据日均）
     */
    @GetMapping("/chartDescription")
    public AjaxResult getChartDescription() {
        return success(flawpendingService.getHighRiskAvgDescription());
    }


    // 工具方法：根据类型和风险等级统计数量
    private int countByTypeAndRisk(List<Map<String, Object>> data, String type, String risk) {
        return data.stream()
                .filter(map -> Objects.equals(map.get("documentType"), type) && Objects.equals(map.get("documentRisk"), risk))
                .mapToInt(map -> ((Number) map.get("count")).intValue())
                .sum();
    }

    // 根据当前周期计算上期开始日期
    public static String calculatePrevStartDate(String currentStart, String currentEnd) {
        LocalDate start = LocalDate.parse(currentStart);
        LocalDate end = LocalDate.parse(currentEnd);
        long daysBetween = ChronoUnit.DAYS.between(start, end);
        return start.minusDays(daysBetween + 1).toString(); // 上一周期起始日
    }

    // 计算上期结束日期
    public static String calculatePrevEndDate(String currentStart) {
        return LocalDate.parse(currentStart).minusDays(1).toString(); // 当前周期开始日前一天为上期结束日
    }

    /**
     * 根据开始和结束日期判断是否是今日、昨日、本周、上周、本月、上月
     */
    public static String getPeriodLabel(String startDateStr, String endDateStr) {
        LocalDate today = LocalDate.now();
        LocalDate startDate = LocalDate.parse(startDateStr);
        LocalDate endDate = LocalDate.parse(endDateStr);

        if (startDate.isEqual(today) && endDate.isEqual(today)) {
            return "本日";
        } else if (startDate.isEqual(today.minusDays(1)) && endDate.isEqual(today.minusDays(1))) {
            return "昨日";
        } else if (isCurrentWeek(startDate, endDate)) {
            return "本周";
        } else if (isLastWeek(startDate, endDate)) {
            return "上周";
        } else if (isCurrentMonth(startDate, endDate)) {
            return "本月";
        } else if (isLastMonth(startDate, endDate)) {
            return "上月";
        } else {
            return startDateStr + " 至 " + endDateStr;
        }
    }

    /**
     * 判断是否为本周
     */
    private static boolean isCurrentWeek(LocalDate start, LocalDate end) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = today.with(DayOfWeek.SUNDAY);
        return start.isEqual(weekStart) && end.isEqual(weekEnd);
    }

    /**
     * 判断是否为上周
     */
    private static boolean isLastWeek(LocalDate start, LocalDate end) {
        LocalDate lastWeek = LocalDate.now().minusWeeks(1);
        LocalDate weekStart = lastWeek.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = lastWeek.with(DayOfWeek.SUNDAY);
        return start.isEqual(weekStart) && end.isEqual(weekEnd);
    }

    /**
     * 判断是否为本月
     */
    private static boolean isCurrentMonth(LocalDate start, LocalDate end) {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());
        return start.isEqual(monthStart) && end.isEqual(monthEnd);
    }

    /**
     * 判断是否为上月
     */
    private static boolean isLastMonth(LocalDate start, LocalDate end) {
        LocalDate lastMonth = LocalDate.now().minusMonths(1);
        LocalDate monthStart = lastMonth.withDayOfMonth(1);
        LocalDate monthEnd = lastMonth.withDayOfMonth(lastMonth.lengthOfMonth());
        return start.isEqual(monthStart) && end.isEqual(monthEnd);
    }

    @ApiOperation("查询我的瑕疵待办列表")
    @GetMapping("/mylist")
    public TableDataInfo mylist(Flawpending flawpending) {
        // 获取当前登录用户 userCode
        String currentUserCode = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode();

        // 设置查询条件：owner_id = currentUserCode
        flawpending.setOwnerId(currentUserCode);

        startPage();
        List<Flawpending> list = flawpendingService.selectMyFlawpendingList(flawpending);
        return getDataTable(list);
    }

    @ApiOperation("查询主任经理待办列表")
    @GetMapping("/deptlist")
    public TableDataInfo deptlist(Flawpending flawpending) {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum();
        Integer pageSize = pageDomain.getPageSize();
        FlowQueryVo flowQueryVo =new FlowQueryVo();
        flowQueryVo.setPageNum(pageNum);
        flowQueryVo.setPageSize(500);
        TableDataInfo<FlowTodoVo> getTodoList =remoteFlowTaskService.getTodoList(String.valueOf(pageDomain.getPageNum()), String.valueOf(500),flowQueryVo,SecurityConstants.INNER);
        log.info("getTodoList: {}", getTodoList);
        List<String> businessIds = new ArrayList<>();
        Map<String,FlowTodoVo> businessIdMap  = new HashMap<>();
        if(getTodoList !=null){
            List<FlowTodoVo> flowTodoVoList = getTodoList.getRows();
            if(CollectionUtils.isNotEmpty(flowTodoVoList)){
                for(FlowTodoVo item : flowTodoVoList){
                    if(item.getBusinessId() !=null){
                        businessIds.add(item.getBusinessId());
                        businessIdMap.put(item.getBusinessId(), item);
                    }
                }
            }
        }

        // 4. 如果无有效业务ID，直接返回空列表
        if (businessIds.isEmpty()) {
            return new TableDataInfo();
        }

        // 5. 设置业务ID到查询条件
        flawpending.setBusinessIds(businessIds);
        flawpending.setPageNum((pageNum - 1) * pageSize);
        flawpending.setPageSize(pageSize);
        int total = flawpendingMapper.selectDeptFlawpendingCount(flawpending);
        List<Flawpending> list = flawpendingService.selectDeptFlawpendingList(flawpending);

        if(CollectionUtils.isNotEmpty(list)){
            for(Flawpending item :list){
                String businessId =item.getProcessNumber();
                if(businessId != null && businessIdMap.containsKey(businessId)){
                    FlowTodoVo nodeVo = businessIdMap.get(businessId);
                    item.setNextNodeName(nodeVo.getNodeName());
                    item.setTaskId(nodeVo.getTaskId());
                    item.setTaskNodeId(nodeVo.getNodeId());
                    item.setCreateByOa(nodeVo.getCreateBy());
                    item.setCreateByTxt(nodeVo.getCreateByTxt());
                    item.setCreateTimeOa(nodeVo.getCreateTime());
                }
                // 新增：根据 ownerId 查询 loopOwnerName
                String ownerId = item.getOwnerId();
                if (StringUtils.isNotEmpty(ownerId)) {
                    // 调用远程接口获取用户信息
                    R<FopSysUser> userResult = remoteFopSystemService.getUserByUserCode(ownerId, SecurityConstants.INNER);

                    // 修复点1：校验远程调用结果是否为空
                    if (userResult == null) {
                        String errorMsg = String.format("根据ownerId[%s]调用远程接口查询用户失败，接口返回结果为null", ownerId);
                        log.error(errorMsg);
                        throw new RuntimeException(errorMsg);
                    }


                    // 修复点3：校验返回的用户数据是否为空
                    FopSysUser user = userResult.getData();
                    if (user == null) {
                        String errorMsg = String.format("未根据ownerId[%s]查询到对应的用户信息", ownerId);
                        log.error(errorMsg);
                        throw new RuntimeException(errorMsg);
                    }

                    // 原有逻辑：设置用户名
                    item.setLoopOwnerName(user.getNickName());
                }
            }
        }
        return getDataTableDept(list,total);
    }

    protected <T> TableDataInfo<T> getDataTableDept(List<T> list, int total) {
        TableDataInfo<T> rspData = new TableDataInfo<>();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setRows(list);
        rspData.setMsg("查询成功");
        rspData.setTotal(total);
        return rspData;
    }

    @Transactional(rollbackFor = Exception.class)
    @ApiOperation("审核提交并更新瑕疵分析信息")
    @Log(title = "瑕疵代办", businessType = BusinessType.UPDATE)
    @PutMapping("/updateAuditFlawpending/{currentDept}")
    public AjaxResult updateAuditFlawpending(@RequestBody Flawpending flawpending,@PathVariable("currentDept") String currentDept) {
        return flawpendingService.updateAuditFlawpending(flawpending, currentDept);
    }

    @ApiOperation("审核岗暂存方法")
    @Log(title = "瑕疵代办", businessType = BusinessType.UPDATE)
    @PutMapping("/updateAuditFlawpendingTemp")
    public AjaxResult updateAuditFlawpendingTemp(@RequestBody Flawpending flawpending) {
        return flawpendingService.updateAuditFlawpendingTemp(flawpending);
    }

    @ApiOperation("主任经理提交并更新瑕疵分析信息")
    @Log(title = "瑕疵代办", businessType = BusinessType.UPDATE)
    @PutMapping("/updateLeaderFlawpending/{identity}")
    public AjaxResult updateLeaderFlawpending(@RequestBody Flawpending flawpending, @PathVariable("identity") String identity) {
        return flawpendingService.updateLeaderFlawpending(flawpending, identity);
    }


    @ApiOperation("主任经理暂存并更新瑕疵分析信息")
    @Log(title = "瑕疵代办", businessType = BusinessType.UPDATE)
    @PutMapping("/updateLeaderFlawpendingTemp")
    public AjaxResult updateLeaderFlawpendingTemp(@RequestBody Flawpending flawpending) {
        return flawpendingService.updateLeaderFlawpendingTemp(flawpending);
    }

    /**
     * 批量更新质量周期注册信息
     */
    @PostMapping("/batchUpdate")
    public ResponseEntity<String> batchUpdateQualityCycleRegistration(@RequestBody Map<String, List<Flawpending>> payload) {
        List<Flawpending> dataList = payload.get("list");
        try {
            flawpendingService.batchUpdate(dataList);
            return ResponseEntity.ok("批量更新成功");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("批量更新失败: " + e.getMessage());
        }
    }

    @PostMapping("/focStatus")
    public R<Boolean> changeFocStatus (@RequestBody String flowInstanceId){
        return R.ok(flawpendingService.changeFocStatus(flowInstanceId));
    }

    public static String replaceFirstSuffixAfterXC(String original, Function<String, Integer> maxSuffixFinder) {
        // 检查输入是否为空
        if (original == null || original.isEmpty()) {
            return original;
        }

        // 找到 XC 的位置，并移动到其后面
        int xcIndex = original.indexOf("XC") + 2;

        // 如果没有找到XC，返回原字符串
        if (xcIndex < 2) {
            return original;
        }

        // 提取 XC 前面和后面的部分
        String prefix = original.substring(0, xcIndex);
        String suffix = original.substring(xcIndex);

        // 使用正则表达式匹配 T*-*-*
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(T\\d+)-(\\d+)-(\\d+)$");
        java.util.regex.Matcher matcher = pattern.matcher(suffix);

        if (matcher.find()) {
            String tPart = matcher.group(1);  // T1
            String secondPart = matcher.group(2); // 中间的数字

            // 构造查询前缀 SG2511C030000005XC-T1-1- 用于数据库查询
            String queryPrefix = prefix + tPart + "-" + secondPart + "-";

            try {
                // 使用传入的函数查询数据库中最大序号
                Integer maxSuffix = maxSuffixFinder.apply(queryPrefix);

                // 新序号为最大序号+1
                int newNumber = (maxSuffix == null) ? 1 : maxSuffix + 1;

                // 替换最后一个数字部分
                return prefix + suffix.replaceAll("(T\\d+)-(\\d+)-(\\d+)$", "$1-$2-" + newNumber);
            } catch (Exception e) {
                // 如果查询过程出现异常，使用原始逻辑
                log.warn("数据库查询失败，使用默认处理逻辑: {}", e.getMessage());
                return prefix + suffix.replaceAll("(T\\d+)-(\\d+)-(\\d+)$", "$1-$2-1");
            }
        }

        return original; // 如果不匹配模式，返回原字符串
    }



    @GetMapping("/XcCount")
    @ApiOperation("获取瑕疵单统计信息")
    public AjaxResult getDocumentXcCount() {
        try {
            String usercode = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode();
            Map<String, Object> result = flawpendingService.getDocumentXcCount(usercode);
            return AjaxResult.success(result);
        } catch (Exception e) {
            log.error("获取瑕疵单统计信息失败: ", e);
            return AjaxResult.error("系统异常，请稍后再试");
        }
    }

    @GetMapping("/QuaCount")
    @ApiOperation("获取质量事故统计信息")
    public AjaxResult getDocumentAccidentCount() {
        try {
            String usercode = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode();
            Map<String, Object> result = flawpendingService.getDocumentAccidentCount(usercode);
            return AjaxResult.success(result);
        } catch (Exception e) {
            log.error("获取质量事故统计信息失败: ", e);
            return AjaxResult.error("系统异常，请稍后再试");
        }
    }

    /**
     * 获取我的瑕疵图表数据
     */
    @GetMapping("/myChartData")
    public AjaxResult getMyChartData(String startDate, String endDate) {
        Map<String, Object> result = new HashMap<>();
        String ownerId = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode();

        // 单据类型分析：来自 FlawpendingController 对应的数据源
        result.put("chart1", flawpendingService.buildMyChart1(ownerId, startDate, endDate));
        logger.info("获取我的瑕疵图表数据: {}", result);
        // 我的高频瑕疵TOP5：来自 FlawpendingInfoServiceImpl
        List<Map<String, Object>> chart2Data = flawpendingInfoService.getMyHighFrequencyFlaws(ownerId, startDate, endDate);

//        result.put("chart1", buildChart1(chart1Data, startDate, endDate));
        result.put("chart2", flawpendingInfoService.buildMyChart2(chart2Data, ownerId, startDate, endDate));

        return AjaxResult.success(result);
    }

    /**
     * 获取部门公告
     */
    @GetMapping("/getMyDeptNotice")
    public AjaxResult getMyDeptNotice(@RequestParam String myDept) {
        //跨模块，获取我的部门公告
        return remoteFopSystemService.getDeptNotice(myDept);
    }

    /**
     * 获取我的瑕疵今年事故数量
     */
    @GetMapping("/getMyQuaCount")
    public Map<String, Object> getMyQualityAccidentCount() {
        String userCode = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode();
        return flawpendingService.getMyQualityAccidentCount(userCode);
    }

    /**
     * 调用存储过程获取对应单子的申诉倒计天数
     * @param processNumber 流程编号
     * @return AjaxResult 包含可用天数或错误信息
     */
    @GetMapping("/getAppealLeftDays")
    public AjaxResult getAppealLeftDays(@RequestParam String processNumber) {
        return flawpendingService.getLeftDays(processNumber);
    }

    /**
     * 调用存储过程获取对应瑕疵责任节点列表
     * @param processNumber 流程编号
     * @return AjaxResult 包含瑕疵责任节点选项列表
     */
    @GetMapping("/getXcNodeOptions")
    @ApiOperation("获取瑕疵责任节点列表")
    public AjaxResult getXcNodeOptions(@RequestParam String processNumber) {
        return flawpendingService.getXcNodeOptions(processNumber);
    }

    @ApiOperation("获取关联单据")
    @GetMapping("/tip/{documentNumber}/{processNumber}")
    public R getTip(@PathVariable("documentNumber") String documentNumber,@PathVariable("processNumber") String processNumber){
        String[] processNumbers  =flawpendingMapper.getTip(documentNumber,processNumber);
        return  R.ok(processNumbers);
    }

    @ApiOperation("获取是否跳转说明")
    @GetMapping("/num/{num}")
    public R getNum(@PathVariable("num") String num) {
        String status = flawpendingService.getJumpStatus(num);
        return R.ok(status);
    }
    @ApiOperation("返回跳转值")
    @GetMapping("/info/{num}")
    public R getInfoNum(@PathVariable("num") String num) {
        ProInfoVo proInfoVo=flawpendingService.getNumInfo(num);
        return R.ok(proInfoVo);
    }

    // 统计特定单据类型、风险等级和业务类型的数量
    private int countByTypeRiskAndBusinessType(List<Map<String, Object>> data, String type, String risk, String businessType) {
        return data.stream()
                .filter(map ->
                        Objects.equals(map.get("documentType"), type) &&
                                Objects.equals(map.get("documentRisk"), risk) &&
                                Objects.equals(map.get("businessType"), businessType))
                .mapToInt(map -> ((Number) map.get("count")).intValue())
                .sum();
    }

    @ApiOperation("获取质量瑕疵数量")
    @GetMapping("/count")
    public AjaxResult getFlawpendingCount() {
        LambdaQueryWrapper<Flawpending> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Flawpending::getBillFlag, "9")
                .and(wrapper -> wrapper.isNull(Flawpending::getImproveMeasures)
                        .or()
                        .eq(Flawpending::getImproveMeasures, ""))
                .and(wrapper -> wrapper.isNull(Flawpending::getEstFinishDate));

        long count = flawpendingService.count(queryWrapper);
        return AjaxResult.success("total", count);
    }
}

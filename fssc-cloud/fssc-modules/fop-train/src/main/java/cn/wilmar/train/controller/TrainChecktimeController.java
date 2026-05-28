package cn.wilmar.train.controller;

import cn.wilmar.train.domain.TrainChecktime;
import cn.wilmar.train.service.ITrainChecktimeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@Slf4j
@Api("checktime")
@RestController
@RequestMapping("/trainChecktime")
public class TrainChecktimeController extends BaseController {

    @Autowired
    private ITrainChecktimeService ITrainChecktimeService;

    @Value("${spring.sqlserver.url}")
    private String url;

    @Value("${spring.sqlserver.user}")
    private String user;

    @Value("${spring.sqlserver.pwd}")
    private String pwd;

    /**
     * 打卡时间 定时任务
     * shijunyi 2024/6/14
     */
    @GetMapping("getData")
    public void getData() {
        System.out.println("checktime开始执行");
        int pageSize = 200;
        int totalPages = getTotalPages(pageSize);
        for (int currentPage = 1; currentPage <= totalPages; currentPage++) {
            try {
                int offset = (currentPage - 1) * pageSize;
                List<TrainChecktime> records = getRecords(offset, pageSize);
//                for (TrainChecktime record : records) {
//                    log.info("插入数据：{}",record);
//                }
//                ITrainChecktimeService.saveBatch(records);
                // 记录关键信息
                log.info("第{}页查询结果: 共{}条记录", currentPage, records.size());
                records.forEach(record ->
                        log.debug("内存记录 - Name: {}, DateTime: {}",
                                record.getName(),
                                record.getDateTime())
                );

                // 2. 提取所有记录的name和datetime组合作为唯一标识
                Map<String, TrainChecktime> recordMap = new HashMap<>();
                for (TrainChecktime record : records) {
                    // 使用name#datetime作为组合键
                    String key = generateCompositeKey(record.getName(), record.getDateTime());
                    recordMap.put(key, record);
                }

                LocalDate yesterday = LocalDate.now().minusDays(1);
                Date sqlYesterday = java.sql.Date.valueOf(yesterday);

                // 3. 查询数据库中已存在的记录
                List<String> compositeKeys = new ArrayList<>(recordMap.keySet());
                List<TrainChecktime> existingRecords = ITrainChecktimeService.lambdaQuery()
                        .in(TrainChecktime::getName, extractNames(compositeKeys))
                        .in(TrainChecktime::getDateTime, extractDatetimes(compositeKeys))
                        .eq(TrainChecktime::getDate,sqlYesterday)  // 增加大于等于 startDate
                        .list();

                // 4. 构建已存在记录的组合键集合
                Set<String> existingCompositeKeys = existingRecords.stream()
                        .map(r -> generateCompositeKey(r.getName(), r.getDateTime()))
                        .collect(Collectors.toSet());

                // 5. 仅保留需要插入的新记录
                List<TrainChecktime> toInsert = new ArrayList<>();

                for (Map.Entry<String, TrainChecktime> entry : recordMap.entrySet()) {
                    String compositeKey = entry.getKey();
                    TrainChecktime record = entry.getValue();

                    if (!existingCompositeKeys.contains(compositeKey)) {
                        toInsert.add(record);
                        log.debug("分类结果 - 插入: Name={}, DateTime={}",
                                record.getName(),
                                record.getDateTime());
                    } else {
                        log.debug("分类结果 - 已存在(跳过): Name={}, DateTime={}",
                                record.getName(),
                                record.getDateTime());
                    }
                }

                // 6. 仅执行插入操作
                if (!toInsert.isEmpty()) {
                    ITrainChecktimeService.saveBatch(toInsert);
                    log.info("第{}页: 成功插入{}条新记录", currentPage, toInsert.size());
                } else {
                    log.info("第{}页: 没有需要插入的新记录", currentPage);
                }

            } catch (Exception e) {
                log.error("TrainChecktimeController数据有误:", e);
                throw new CustomException("TrainChecktimeController数据有误:", e);
            }
        }
    }

    /**
     * 打卡时间 前端接口
     * shijunyi 2024/6/14
     */
    @GetMapping("getDateData")
    public AjaxResult getDateData(String startDate, String endDate) {
        new Thread(() -> {
            int pageSize = 200;
            int totalPages = getTotalDatePages(pageSize, startDate, endDate);
            ExecutorService executorService = Executors.newFixedThreadPool(10);
            List<Future<?>> futures = new ArrayList<>();

            for (int currentPage = 1; currentPage <= totalPages; currentPage++) {
                final int page = currentPage;
                Future<?> future = executorService.submit(() -> {
                    int offset = (page - 1) * pageSize;
                    try {
                        // 1. 查询当前页数据
                        List<TrainChecktime> records = getRecordsDate(offset, pageSize, startDate, endDate);

                        // 记录关键信息
                        log.info("第{}页查询结果: 共{}条记录", page, records.size());
                        records.forEach(record ->
                                log.debug("内存记录 - Name: {}, DateTime: {}",
                                        record.getName(),
                                        record.getDateTime())
                        );

                        // 2. 提取所有记录的name和datetime组合作为唯一标识
                        Map<String, TrainChecktime> recordMap = new HashMap<>();
                        for (TrainChecktime record : records) {
                            // 使用name#datetime作为组合键
                            String key = generateCompositeKey(record.getName(), record.getDateTime());
                            recordMap.put(key, record);
                        }

                        // 3. 查询数据库中已存在的记录
                        List<String> compositeKeys = new ArrayList<>(recordMap.keySet());
                        List<TrainChecktime> existingRecords = ITrainChecktimeService.lambdaQuery()
                                .in(TrainChecktime::getName, extractNames(compositeKeys))
                                .in(TrainChecktime::getDateTime, extractDatetimes(compositeKeys))
                                .ge(TrainChecktime::getDate, startDate)  // 增加大于等于 startDate
                                .le(TrainChecktime::getDate, endDate)    // 增加小于等于 endDate
                                .list();

                        // 4. 构建已存在记录的组合键集合
                        Set<String> existingCompositeKeys = existingRecords.stream()
                                .map(r -> generateCompositeKey(r.getName(), r.getDateTime()))
                                .collect(Collectors.toSet());

                        // 5. 仅保留需要插入的新记录
                        List<TrainChecktime> toInsert = new ArrayList<>();

                        for (Map.Entry<String, TrainChecktime> entry : recordMap.entrySet()) {
                            String compositeKey = entry.getKey();
                            TrainChecktime record = entry.getValue();

                            if (!existingCompositeKeys.contains(compositeKey)) {
                                toInsert.add(record);
                                log.debug("分类结果 - 插入: Name={}, DateTime={}",
                                        record.getName(),
                                        record.getDateTime());
                            } else {
                                log.debug("分类结果 - 已存在(跳过): Name={}, DateTime={}",
                                        record.getName(),
                                        record.getDateTime());
                            }
                        }

                        // 6. 仅执行插入操作
                        if (!toInsert.isEmpty()) {
                            ITrainChecktimeService.saveBatch(toInsert);
                            log.info("第{}页: 成功插入{}条新记录", page, toInsert.size());
                        } else {
                            log.info("第{}页: 没有需要插入的新记录", page);
                        }
                    } catch (Exception e) {
                        log.error("第{}页数据处理失败: {}", page, e.getMessage(), e);
                    }
                });

                futures.add(future);
            }

            // 等待所有任务完成
            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (Exception e) {
                    log.error("任务执行异常: {}", e.getMessage(), e);
                }
            }

            executorService.shutdown();
        }).start();

        return success("操作成功");
    }


    private String generateCompositeKey(String name, java.util.Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return name + "#" + sdf.format(date);
    }

    private List<String> extractNames(List<String> compositeKeys) {
        return compositeKeys.stream()
                .map(key -> key.split("#")[0])
                .distinct()
                .collect(Collectors.toList());
    }

    private List<java.util.Date> extractDatetimes(List<String> compositeKeys) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return compositeKeys.stream()
                .map(key -> {
                    try {
                        return sdf.parse(key.split("#")[1]);
                    } catch (ParseException e) {
                        throw new IllegalArgumentException("日期解析失败: " + key, e);
                    }
                })
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 打卡时间 定时任务获取record
     * shijunyi 2024/6/14
     */
    private List<TrainChecktime> getRecords(int offset, int pageSize) {
        List<TrainChecktime> records = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, user, pwd)) {
            String query = "SELECT [No], Name, DeviceName, DeviceSN, Card, Direction, DateTime, Date, Time " +
                    "FROM zktime.dbo.CHECKTIME " +
                    "WHERE CONVERT (DATE, DateTime ) = CONVERT(DATE, GETDATE() - 1) " +
                    "ORDER BY DateTime " +
                    "OFFSET ? ROWS " +
                    "FETCH NEXT ? ROWS ONLY";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, offset);
                stmt.setInt(2, pageSize);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        String no = rs.getString("No");
                        String name = rs.getString("Name");
                        String deviceName = rs.getString("DeviceName");
                        String deviceSN = rs.getString("DeviceSN");
                        String card = rs.getString("Card");
                        String direction = rs.getString("Direction");
                        Timestamp dateTime = rs.getTimestamp("DateTime");
                        Date date = rs.getDate("Date");
                        Time time = rs.getTime("Time");
                        TrainChecktime record = new TrainChecktime();
                        record.setNo(no);
                        record.setName(name);
                        record.setDeviceName(deviceName);
                        record.setDeviceSN(deviceSN);
                        record.setCard(card);
                        record.setDirection(direction);
                        record.setDateTime(dateTime);
                        record.setDate(date);
                        record.setTime(time);
                        records.add(record);
                    }
                }
            }
        } catch (SQLException e) {
            log.error("错误：",e);
        }
        return records;
    }

    /**
     * 打卡时间 前端接口获取record
     * shijunyi 2024/6/14
     */
    private List<TrainChecktime> getRecordsDate(int offset, int pageSize,String startDate,String endDate) {
        List<TrainChecktime> records = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, user, pwd)) {
            String query = "SELECT [No], Name, DeviceName, DeviceSN, Card, Direction, DateTime, Date, Time " +
                    "FROM zktime.dbo.CHECKTIME " +
                    "WHERE CONVERT (DATE, DateTime ) BETWEEN ? AND ? " +
                    "ORDER BY DateTime " +
                    "OFFSET ? ROWS " +
                    "FETCH NEXT ? ROWS ONLY";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, startDate);
                stmt.setString(2, endDate);
                stmt.setInt(3, offset);
                stmt.setInt(4, pageSize);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        String no = rs.getString("No");
                        String name = rs.getString("Name");
                        String deviceName = rs.getString("DeviceName");
                        String deviceSN = rs.getString("DeviceSN");
                        String card = rs.getString("Card");
                        String direction = rs.getString("Direction");
                        Timestamp dateTime = rs.getTimestamp("DateTime");
                        Date date = rs.getDate("Date");
                        Time time = rs.getTime("Time");
                        TrainChecktime record = new TrainChecktime();
                        record.setNo(no);
                        record.setName(name);
                        record.setDeviceName(deviceName);
                        record.setDeviceSN(deviceSN);
                        record.setCard(card);
                        record.setDirection(direction);
                        record.setDateTime(dateTime);
                        record.setDate(date);
                        record.setTime(time);
                        records.add(record);
                    }
                }
            }
        } catch (SQLException e) {
            log.error("错误：",e);
        }
        return records;
    }

    /**
     * 打卡时间 定时任务接口获取page
     * shijunyi 2024/6/14
     */
    private int getTotalPages(int pageSize) {
        int totalRecords = getTotalRecords();
        return (int) Math.ceil((double) totalRecords / pageSize);
    }

    /**
     * 打卡时间 前端接口获取page
     * shijunyi 2024/6/14
     */
    private int getTotalDatePages(int pageSize,String startDate,String endDate) {
        int totalRecords = getTotalRecordsDate(startDate,endDate);
        log.info("总条数：{}",totalRecords);
        return (int) Math.ceil((double) totalRecords / pageSize);
    }

    /**
     * 打卡时间 前端任务接口获取total
     * shijunyi 2024/6/14
     */
    private int getTotalRecordsDate(String startDate,String endDate) {
        int totalRecords = 0;
        try (Connection conn = DriverManager.getConnection(url, user, pwd)) {
            String query = "SELECT COUNT(*) AS TotalRecords FROM zktime.dbo.CHECKTIME where CONVERT (DATE, DateTime ) between ? and  ? ";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                // 先设置参数值
                stmt.setString(1, startDate);
                stmt.setString(2, endDate);
                // 然后执行查询
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        totalRecords = rs.getInt("TotalRecords");
                    }
                }
            }
        } catch (SQLException e) {
            log.error("错误：",e);
        }
        return totalRecords;
    }

    /**
     * 打卡时间 定时接口获取total
     * shijunyi 2024/6/14
     */
    private int getTotalRecords() {
        int totalRecords = 0;
        try (Connection conn = DriverManager.getConnection(url, user, pwd)) {
            String query = "SELECT COUNT(*) AS TotalRecords FROM zktime.dbo.CHECKTIME where CONVERT (DATE, DateTime ) = CONVERT(DATE, GETDATE() - 1)";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                // 然后执行查询
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        totalRecords = rs.getInt("TotalRecords");
                    }
                }
            }
        } catch (SQLException e) {
            log.error("错误：",e);
        }
        return totalRecords;
    }

    @ApiOperation("查询列表")
    @RequiresPermissions("train:checktime:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainChecktime trainChecktime)
    {
        startPage();
        List<TrainChecktime> list = ITrainChecktimeService.selectTrainChecktimeList(trainChecktime);
        return getDataTable(list);
    }

    @ApiOperation("查询我的checktime列表")
    @RequiresPermissions("train:checktime:mylist")
    @GetMapping("/mylist")
    public TableDataInfo listMyChecktime(TrainChecktime trainChecktime) {
        startPage();
        String nickName = FopSecurityUtils.getLoginUser().getSysUser().getNickName();

        List<TrainChecktime> list = ITrainChecktimeService.selectMyTrainChecktimeList(trainChecktime, nickName);
        return getDataTable(list);
    }


    @ApiOperation("获取全量数据")
    @RequiresPermissions("train:checktime:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(ITrainChecktimeService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("train:checktime:export")
    @FopLog(title = "checktime", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainChecktime trainChecktime)
    {
        List<TrainChecktime> list = ITrainChecktimeService.selectTrainChecktimeList(trainChecktime);
        ExcelUtil<TrainChecktime> util = new ExcelUtil<TrainChecktime>(TrainChecktime.class);
        util.exportExcel(response, list, "checktime数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("train:checktime:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(ITrainChecktimeService.selectTrainChecktimeById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:checktime:add")
    @FopLog(title = "checktime", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainChecktime trainChecktime)
    {
        return toAjax(ITrainChecktimeService.saveOrUpdate(trainChecktime));
    }

    @ApiOperation("修改")
    @RequiresPermissions("train:checktime:edit")
    @FopLog(title = "checktime", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrainChecktime trainChecktime)
    {
        try{
            boolean b = ITrainChecktimeService.updateById(trainChecktime);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("train:checktime:remove")
    @FopLog(title = "checktime", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(ITrainChecktimeService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<TrainChecktime> util = new ExcelUtil<>(TrainChecktime.class);
        util.importTemplateExcel(response, "checktime数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "checktime", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:checktime:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<TrainChecktime> util = new ExcelUtil<>(TrainChecktime.class);
        List<TrainChecktime> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = ITrainChecktimeService.importTrainChecktime(dataList, updateSupport, operName);
        return success(message);
    }
}

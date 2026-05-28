package cn.wilmar.train.controller;

import cn.hutool.core.date.DateUtil;
import cn.wilmar.train.domain.*;
import cn.wilmar.train.mapper.TrainOaCheckMapper;
import cn.wilmar.train.service.ITrainChecktimeService;
import cn.wilmar.train.service.ITrainOaCheckService;
import cn.wilmar.train.service.IWorkCalendarService;
import cn.wilmar.train.service.TrainUserinfoService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 考勤记录Controller
 *
 * @author shijunyi
 * @date 2024-06-20
 */
@Api("考勤记录")
@RestController
@RequestMapping("/check")
public class TrainOaCheckController extends BaseController {
    @Autowired
    private ITrainOaCheckService trainOaCheckService;
    @Autowired
    private TrainUserinfoService trainUserinfoService;
    @Autowired
    private IWorkCalendarService workCalendarService;
    @Resource
    private RemoteFopSystemService remoteFopSystemService;
    @Autowired
    private ITrainChecktimeService trainChecktimeService;

    @Autowired
    private TrainOaCheckMapper trainOaCheckMapper;

    /**
     * 文件上传
     */
    @PostMapping("fileSave")
    public R<?> fileSave (@RequestBody List<TrainOaCheckInfo> trainOaCheckInfos) {
        trainOaCheckService.addFile(trainOaCheckInfos);
        return R.ok();
    }

    /**
     * 文件删除
     */
    @GetMapping("delFile/{id}")
    public R<?> delFile(@PathVariable String id) {
        trainOaCheckService.delFile(id);
        return R.ok();
    }

    @ApiOperation("查询列表")
    @RequiresPermissions("train:check:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainOaCheck trainOaCheck) {
        startPage();
        List<TrainOaCheck> list = trainOaCheckService.selectTrainOaCheckList(trainOaCheck);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("train:check:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll() {
        return getDataTable(trainOaCheckService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("train:check:export")
    @FopLog(title = "考勤记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainOaCheck trainOaCheck) {
        List<TrainOaCheck> list = trainOaCheckService.selectTrainOaCheckList(trainOaCheck);
        ExcelUtil<TrainOaCheck> util = new ExcelUtil<TrainOaCheck>(TrainOaCheck.class);
        util.exportExcel(response, list, "考勤记录数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("train:check:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(trainOaCheckService.selectTrainOaCheckById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:check:add")
    @FopLog(title = "考勤记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainOaCheck trainOaCheck) {
        return toAjax(trainOaCheckService.insertTrainOaCheck(trainOaCheck));
    }

    @ApiOperation("修改")
    @RequiresPermissions("train:check:edit")
    @FopLog(title = "考勤记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrainOaCheck trainOaCheck) {
      return toAjax(trainOaCheckService.updateTrainOaCheck(trainOaCheck));
    }

    @ApiOperation("删除")
    @RequiresPermissions("train:check:remove")
    @FopLog(title = "考勤记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(trainOaCheckService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException {
        ExcelUtil<TrainOaCheck> util = new ExcelUtil<>(TrainOaCheck.class);
        util.importTemplateExcel(response, "考勤记录数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "考勤记录", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:check:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<TrainOaCheck> util = new ExcelUtil<>(TrainOaCheck.class);
        List<TrainOaCheck> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = trainOaCheckService.importTrainOaCheck(dataList, updateSupport, operName);
        return success(message);
    }

    public boolean flag = true;

    @GetMapping("getUserTime")
    public void getUserTime(String startDate, String endDate) {
        if (!flag) {
            throw new CustomException("正在生成考勤数据中请勿更新");
        }
        flag = false;
        new Thread(()-> {
            ExecutorService executorService = Executors.newFixedThreadPool(10);
            List<CompletableFuture<Void>> futures = new ArrayList<>();
            try {
                List<TrainUserinfo> list = trainUserinfoService.lambdaQuery().eq(TrainUserinfo::getIsDeleted, "0").list();
                List<WorkCalendar> list1 = workCalendarService.lambdaQuery().
                        eq(WorkCalendar::getIsWeekday, "1")
                        .between(WorkCalendar::getDate, startDate, endDate)
                        .list();
                for (WorkCalendar workCalendar : list1) {
                    for (TrainUserinfo trainUserinfo : list) {
                        CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                            String name = trainUserinfo.getName();
                            Date dateWithTime = workCalendar.getDate();
                            ZonedDateTime zonedDateTime = dateWithTime.toInstant().atZone(ZoneId.systemDefault());
                            LocalDate localDate = zonedDateTime.toLocalDate();
//                            TrainChecktime trainChecktime = trainChecktimeService.getUserTime(name, dateWithTime);
                            TrainOaCheck trainOaCheck = new TrainOaCheck();
                            trainOaCheck.setUserName(trainUserinfo.getName());
                            try {
                                R<FopSysUser> wuxSysUser = remoteFopSystemService.findByNickName(trainUserinfo.getName(), SecurityConstants.INNER);
                                trainOaCheck.setUserId(wuxSysUser.getData().getUserId());
                                trainOaCheck.setDeptId(wuxSysUser.getData().getDeptId());
                                trainOaCheck.setDeptName(wuxSysUser.getData().getMyDept());
                                trainOaCheck.setUserPost(wuxSysUser.getData().getMyPost());
                                trainOaCheck.setSystemName(wuxSysUser.getData().getUserName());
                            } catch (Exception e) {
                                throw new CustomException("无法找到昵称 " + name + " 的 FopSysUser，跳过并继续...");
                            }
                            trainOaCheck.setOaDate(Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant()));
                            String userName = trainOaCheck.getUserName();
                            Date oaDate = trainOaCheck.getOaDate();
                            List<TrainOaCheck> list2 = trainOaCheckService.lambdaQuery()
                                    .eq(TrainOaCheck::getUserName, userName)
                                    .eq(TrainOaCheck::getOaDate, oaDate)
                                    .eq(TrainOaCheck::getIsDeleted, "0")
                                    .list();
                            if (list2.size() == 0) {
                                trainOaCheckService.save(trainOaCheck);
                            }
                        },executorService);
                        futures.add(future);
                    }
                }
                CompletableFuture<Void> allFutures = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
                allFutures.join();
            } catch (Exception e) {
                flag = true;
                logger.error("异常：",e);
            } finally {
                flag = true;
            }
        }).start();
    }

    @GetMapping("getProc")
    public AjaxResult getProc(String  startDate,String endDate,String userName) {
        Long size = 0L;
        List<LinkedHashMap<String, Object>> list;
        if(userName != null) {
            list = trainOaCheckService.getList(startDate, endDate, userName);
        }
        else{
            list = trainOaCheckService.getList(startDate, endDate);
        }
        for (LinkedHashMap<String, Object> map : list) {
            String oaSystemName = (String) map.get("oa_system_name");
            // 获取 oa_date
            Date oaDate = (Date) map.get("oa_date");
            String format = DateUtil.format(oaDate, "yyyy-MM-dd");
            // 获取 oa_time_flag
            String oaTimeFlag = (String) map.get("oa_time_flag");
            // 获取 id
            Long id = (Long) map.get("id");
            //获取userName对应的nickName
//            String nickName = remoteFopSystemService.getUserByUsername(userName, SecurityConstants.INNER).getData().getNickName();
            String nickName = (String) map.get("user_name");
            String zid = String.valueOf(id);
            //getProc多增加nickName字段，nickName用户作为过程存储参数
            Long datas = trainOaCheckService.getProc(oaSystemName,format,oaTimeFlag,zid,nickName);
            if (datas == null) {
                datas = 0L;
            }
            size += datas;
        }
        logger.info("成功条数",size);
        return success(size);
    }

    @GetMapping("getFlag")
    public R getFlag() {
        return R.ok(flag);
    }

    @RequiresPermissions("train:check:interfile")
    @GetMapping("getinterfile")
    public R getinterfile(String  startDate,String endDate) {
        return trainOaCheckService.getinterfile(startDate,endDate);
    }

    @RequiresPermissions("train:check:unfile")
    @GetMapping("getunfile")
    public R getunfile(String  startDate,String endDate) {
        return trainOaCheckService.getunfile(startDate,endDate);
    }

    @ApiOperation("查询我的考勤记录")
    @RequiresPermissions("train:check:mylist")
    @GetMapping("mylist")
    public TableDataInfo listMyCheck(TrainOaCheck trainOaCheck) {
        Long userId = FopSecurityUtils.getUserId(); // 获取当前登录用户id
        trainOaCheck.setUserId(userId); // 设置只查当前用户的考勤记录

        startPage();
        List<TrainOaCheck> list = trainOaCheckService.selectMyCheckList(trainOaCheck);
        return getDataTable(list);
    }

    @GetMapping("generateMyCheckData")
    public R<?> generateMyCheckData(String startDate, String endDate) {
        Long userId = FopSecurityUtils.getUserId();
        if (!flag) {
            return R.fail("正在生成考勤数据中，请勿重复操作");
        }
        flag = false;

        new Thread(() -> {
            ExecutorService executorService = Executors.newFixedThreadPool(10);
            List<CompletableFuture<Void>> futures = new ArrayList<>();

            try {
                // 获取当前用户信息
                TrainUserinfo trainUserinfo = trainUserinfoService.lambdaQuery()
                        .eq(TrainUserinfo::getUserid, userId)
                        .last("LIMIT 1")
                        .one();

                if (trainUserinfo == null || "1".equals(trainUserinfo.getIsDeleted())) {
                    throw new RuntimeException("用户不存在或已删除");
                }


                // 获取指定日期范围内的工作日
                List<WorkCalendar> workCalendars = workCalendarService.lambdaQuery()
                        .eq(WorkCalendar::getIsWeekday, "1")
                        .between(WorkCalendar::getDate, startDate, endDate)
                        .list();

                for (WorkCalendar workCalendar : workCalendars) {
                    CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                        String name = trainUserinfo.getName();
                        Date dateWithTime = workCalendar.getDate();
                        ZonedDateTime zonedDateTime = dateWithTime.toInstant().atZone(ZoneId.systemDefault());
                        LocalDate localDate = zonedDateTime.toLocalDate();

                        // 查询打卡记录
//                        TrainChecktime trainChecktime = trainChecktimeService.getUserTime(name, dateWithTime);

                        TrainOaCheck trainOaCheck = new TrainOaCheck();
                        trainOaCheck.setUserName(name);

                        try {
                            // 获取用户系统信息
                            R<FopSysUser> userResult = remoteFopSystemService.findByNickName(name, SecurityConstants.INNER);
                            FopSysUser fopSysUser = userResult.getData();
                            if (fopSysUser != null) {
                                trainOaCheck.setUserId(fopSysUser.getUserId());
                                trainOaCheck.setDeptId(fopSysUser.getDeptId());
                                trainOaCheck.setDeptName(fopSysUser.getMyDept());
                                trainOaCheck.setUserPost(fopSysUser.getMyPost());
                                trainOaCheck.setSystemName(fopSysUser.getUserName());
                            } else {
                                System.err.println("无法找到昵称 " + name + " 的 FopSysUser");
                            }
                        } catch (Exception e) {
                            System.err.println("获取用户信息失败：" + e.getMessage());
                        }

                        // 设置考勤日期和打卡时间
                        trainOaCheck.setOaDate(Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant()));
//                        trainOaCheck.setMorningTime(ObjectUtils.isEmpty(trainChecktime) ? null : trainChecktime.getStartTime());
//                        trainOaCheck.setAfternoonTime(ObjectUtils.isEmpty(trainChecktime) ? null : trainChecktime.getEndTime());
//
//                        // 判断上午打卡状态
//                        if (trainOaCheck.getMorningTime() == null) {
//                            trainOaCheck.setIsMorning("2"); // 未打卡
//                        } else {
//                            LocalTime morningTime = LocalTime.parse(trainOaCheck.getMorningTime());
//                            if (morningTime.isAfter(LocalTime.of(5, 0)) && morningTime.isBefore(LocalTime.of(8, 31))) {
//                                trainOaCheck.setIsMorning("1"); // 正常
//                            } else if (morningTime.isAfter(LocalTime.of(8, 31)) && morningTime.isBefore(LocalTime.of(12, 0))) {
//                                trainOaCheck.setIsMorning("4"); // 迟到
//                            } else {
//                                trainOaCheck.setIsMorning("3"); // 其他异常
//                            }
//                        }
//
//                        // 判断下午打卡状态
//                        if (trainOaCheck.getAfternoonTime() == null) {
//                            trainOaCheck.setIsAfternoon("2"); // 未打卡
//                        } else {
//                            LocalTime afternoonTime = LocalTime.parse(trainOaCheck.getAfternoonTime());
//                            LocalTime morningTime = trainOaCheck.getMorningTime() == null ? null : LocalTime.parse(trainOaCheck.getMorningTime());
//
//                            if (afternoonTime.isBefore(LocalTime.of(17, 30))) {
//                                trainOaCheck.setIsAfternoon("5"); // 早退
//                            } else if (morningTime != null && morningTime.isAfter(LocalTime.of(13, 1)) && morningTime.isBefore(LocalTime.of(17, 30)) && afternoonTime.isAfter(LocalTime.of(17, 30))) {
//                                trainOaCheck.setIsAfternoon("7"); // 补卡（下班晚）
//                            } else {
//                                trainOaCheck.setIsAfternoon("1"); // 正常
//                            }
//                        }

                        // 检查是否已有该日期的记录
                        String userName = trainOaCheck.getUserName();
                        Date oaDate = trainOaCheck.getOaDate();
                        List<TrainOaCheck> existingList = trainOaCheckService.lambdaQuery()
                                .eq(TrainOaCheck::getUserName, userName)
                                .eq(TrainOaCheck::getOaDate, oaDate)
                                .list();

                        if (existingList.isEmpty()) {
                            // 插入新记录
                            trainOaCheckService.save(trainOaCheck);
//                        } else {
//                            TrainOaCheck existing = existingList.get(0);
//                            if (!"1".equals(existing.getIsAfternoon()) || !"1".equals(existing.getIsMorning()) || existing.getUserId() == null) {
//                                trainOaCheck.setId(existing.getId());
//                                trainOaCheck.setUpdateTime(DateUtils.getNowDate());
//                                trainOaCheck.setUpdateBy(FopSecurityUtils.getLoginUser().getUsername());
//                                trainOaCheckMapper.updateTrainOaCheckById(trainOaCheck);
//                            }
                        }
                    }, executorService);

                    futures.add(future);
                }

                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
            } catch (Exception e) {
                logger.error("生成考勤数据异常", e);
            } finally {
                flag = true;
            }
        }).start();

        return R.ok("开始生成考勤数据...");
    }

    @GetMapping("getMyProc")
    public AjaxResult getMyProc(String  startDate,String endDate) {
//        String userName = FopSecurityUtils.getLoginUser().getSysUser().getNickName();
        String userName = FopSecurityUtils.getLoginUser().getUsername();
        logger.info("开始获取用户数据.."+userName);
        Long size = 0L;
        List<LinkedHashMap<String,Object>> list = trainOaCheckService.getList(startDate,endDate,userName);
        for (LinkedHashMap<String, Object> map : list) {
            String oaSystemName = (String) map.get("oa_system_name");
            // 获取 oa_date
            Date oaDate = (Date) map.get("oa_date");
            String format = DateUtil.format(oaDate, "yyyy-MM-dd");
            // 获取 oa_time_flag
            String oaTimeFlag = (String) map.get("oa_time_flag");
            // 获取 id
            Long id = (Long) map.get("id");
            String zid = String.valueOf(id);
            Long datas = trainOaCheckService.getMyProc(oaSystemName,format,oaTimeFlag,zid);
            if (datas == null) {
                datas = 0L;
            }
            size += datas;
        }
        logger.info("成功条数",size);
        return success(size);
    }
}

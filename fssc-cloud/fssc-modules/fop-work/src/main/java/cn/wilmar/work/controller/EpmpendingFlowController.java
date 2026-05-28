package cn.wilmar.work.controller;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.io.IOException;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.work.constant.WorkCommonConstants;
import cn.wilmar.work.domain.Epmpending;
import cn.wilmar.work.domain.EpmpendingTurnover;
import cn.wilmar.work.domain.vo.UpdateRemarkVO;
import cn.wilmar.work.service.IEpmpendingService;
import cn.wilmar.work.service.IEpmpendingTurnoverService;
import cn.wilmar.work.service.IWorkCalendarService;
import cn.wilmar.work.service.user.FocUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.domain.EpmpendingFlow;
import cn.wilmar.work.service.IEpmpendingFlowService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import java.math.RoundingMode;



import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * EPM作业待办业务流转Controller
 *
 * @author kongjie
 * @date 2024-01-10
 */
@Api("作业待办")
@RestController
@RequestMapping("/EpmpendingFlow")
public class EpmpendingFlowController extends BaseController
{
    @Autowired
    private IEpmpendingFlowService epmpendingFlowService;

    @Autowired
    private IEpmpendingService epmpendingService;

    @Autowired
    private IWorkCalendarService calendarService;

    @Autowired
    private FocUserService focUserService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private IEpmpendingTurnoverService epmpendingTurnoverService;

    @Autowired
    private DataSource dataSource;

    /**
     * 查询EPM作业待办业务流转列表（数据源已排除流程类型为 S02 的单据，见 EpmpendingFlowMapper.xml）
     */
    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(EpmpendingFlow epmpendingFlow)
    {
        startPage();
        List<EpmpendingFlow> list = epmpendingFlowService.selectEpmpendingFlowList(epmpendingFlow);
        // 仅有记录时才组装
        if (CollUtil.isNotEmpty(list)) {
            // 组装申请人描述
            List<String> documentIds = Arrays.stream(list.toArray(new EpmpendingFlow[0]))
                    .map(EpmpendingFlow::getDocumentId)
                    .collect(Collectors.toList());
            List<Epmpending> epmpendingList = epmpendingService.listByDocumentIds(documentIds);
            Map<String, List<Epmpending>> epmpendingMap =
                    epmpendingList.stream().collect(Collectors.groupingBy(Epmpending::getId));
            // 组装提交人
            for (EpmpendingFlow item : list) {
                // 优先级为null的置为0
                if(item.getDocumentLevel() == null || item.getDocumentLevel() < 0){
                    item.setDocumentLevel(0);
                }
                // 优先级超过5的也置为5
                else if (item.getDocumentLevel() > 5){
                    item.setDocumentLevel(5);
                }
                List<Epmpending> epmpendingList1 = epmpendingMap.get(item.getDocumentId());
                if (CollUtil.isNotEmpty(epmpendingList1)) {
                    item.setApplicantDesc(epmpendingList1.get(0).getApplicantDesc());
                    item.setSubmitterDesc(epmpendingList1.get(0).getSubmitterDesc());
//                    // 有值才赋值，无值不改变原有remark
//                    String invoiceRequire = epmpendingList1.get(0).getInvoiceRequire();
//                    if (invoiceRequire != null && !invoiceRequire.trim().isEmpty()) {
//                        item.setRemark(invoiceRequire);
//                    }
                }
                // 计算超期天数
                item.setOverdueDay(checkPendingDay(item.getPendingDay()));
                // 赋值代办天数天数
                item.setPendingDay(getWorkingDays(item.getTaskDate()));
                //开票流程复制remark
            }
        }
        return getDataTable(list);
    }

    /**
     * 计算超期天数
     */
    private BigDecimal getWorkingDays(Date taskDate) {
        try (Connection connection = dataSource.getConnection();
             CallableStatement callableStatement = connection.prepareCall("{? = call get_working_days(?, ?)}")) {

            // 注册返回值参数
            callableStatement.registerOutParameter(1, java.sql.Types.DECIMAL);

            // 设置输入参数
            callableStatement.setDate(2, new java.sql.Date(taskDate.getTime()));
            callableStatement.setDate(3, new java.sql.Date(DateUtils.getNowDate().getTime()));

            // 执行存储过程
            callableStatement.execute();

            // 获取返回值
            BigDecimal workingDays = callableStatement.getBigDecimal(1);

            // 减一处理
            workingDays = workingDays.subtract(BigDecimal.ONE);

            // 如果结果小于1则返回0
            if (workingDays.compareTo(BigDecimal.ZERO) < 0) {
                workingDays = BigDecimal.ZERO;
            }

            workingDays = workingDays.setScale(1, RoundingMode.HALF_UP);

            return workingDays;
        } catch (SQLException e) {
            logger.error("调用存储过程 get_working_days 失败，任务日期: {}", taskDate, e);
            throw new CustomException("调用存储过程失败", e);
        }
    }

    /**
     * 检查 pendingDay 的值，如果小于 1 则返回 0，否则返回原值
     */
    private BigDecimal checkPendingDay(BigDecimal pendingDay) {
        if (pendingDay == null || pendingDay.compareTo(BigDecimal.ONE) < 0) {
            return BigDecimal.ZERO;
        }
        // 减一并保留一位小数
        return pendingDay.subtract(BigDecimal.ONE)
                .setScale(1, RoundingMode.HALF_UP);
    }


    @ApiOperation("获取全量数据")
//    @RequiresPermissions("work:EpmpendingFlow:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(epmpendingFlowService.list());
    }

    /**
     * 导出EPM作业待办业务流转列表（与列表相同，已排除流程类型 S02）
     */
    @ApiOperation("导出列表")
    @RequiresPermissions("work:EpmpendingFlow:export")
    @FopLog(title = "作业待办业务流转", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EpmpendingFlow epmpendingFlow)
    {
        long count = epmpendingFlowService.selectEpmpendingFlowCount(epmpendingFlow);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<EpmpendingFlow> list = epmpendingFlowService.selectEpmpendingFlowList(epmpendingFlow);
        ExcelUtil<EpmpendingFlow> util = new ExcelUtil<EpmpendingFlow>(EpmpendingFlow.class);
        util.exportExcel(response, list, "EPM作业待办业务流转数据");
    }

    /**
     * 获取EPM作业待办业务流转详细信息
     */
    @ApiOperation("获取详细信息")
//    @RequiresPermissions("work:EpmpendingFlow:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(epmpendingFlowService.selectEpmpendingFlowById(id));
    }

    /**
     * 新增EPM作业待办业务流转
     */
    @ApiOperation("新增")
    @RequiresPermissions("work:EpmpendingFlow:add")
    @FopLog(title = "作业待办业务流转", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EpmpendingFlow epmpendingFlow)
    {
        return toAjax(epmpendingFlowService.save(epmpendingFlow));
    }

    /**
     * 修改EPM作业待办业务流转
     */
    @ApiOperation("修改")
    @RequiresPermissions("work:EpmpendingFlow:edit")
    @FopLog(title = "作业待办业务流转", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EpmpendingFlow epmpendingFlow)
    {
        try{
            boolean b = epmpendingFlowService.updateById(epmpendingFlow);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    /**
     * 删除EPM作业待办业务流转
     */
    @ApiOperation("删除")
    @RequiresPermissions("work:EpmpendingFlow:remove")
    @FopLog(title = "作业待办业务流转", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(epmpendingFlowService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 下载导入模板
     */
    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<EpmpendingFlow> util = new ExcelUtil<>(EpmpendingFlow.class);
        util.importTemplateExcel(response, "EPM作业待办业务流转数据模板");
    }

    /**
     * 导入EPM作业待办业务流转
     */
    @ApiOperation("导入excel")
    @FopLog(title = "作业待办业务流转", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:EpmpendingFlow:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<EpmpendingFlow> util = new ExcelUtil<>(EpmpendingFlow.class);
        List<EpmpendingFlow> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = epmpendingFlowService.importEpmpendingFlow(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("认领单据")
    @FopLog(title = "认领单据", businessType = BusinessType.UPDATE)
    @GetMapping("/claim")
    public AjaxResult fetchDocu(@RequestParam("process_type") String processType){
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("user_code", focUserService.getCurrentUsrCode());
            FopSysUser sysUser =remoteFopSystemService.getUserByUserCode(focUserService.getCurrentUsrCode(), SecurityConstants.INNER).getData();
            String ownerName = sysUser.getNickName();
            params.put("owner_name", ownerName);
            params.put("process_type", processType);
            params.put("claim_flag", null);
            params.put("error_msg", null);
            epmpendingFlowService.fetchDocu(params);
            String claimFlag = (String) params.get("claim_flag");
            String errorMsg = (String) params.get("error_msg");
            if ("1".equals(claimFlag)) {
                return AjaxResult.success("认领单据成功");
            } else {
                return AjaxResult.error("认领单据失败，原因：" + errorMsg);
            }
        }catch (Exception e){
            return AjaxResult.error(e.getMessage());
        }
    }

    @ApiOperation("单据打开时间")
    @FopLog(title = "单据打开时间", businessType = BusinessType.UPDATE)
    @PostMapping("/starttime/{documentNumber}/{pushTimes}")
    public R handleDocumentStartTimes(@PathVariable("documentNumber") String documentNumber,
                                      @PathVariable("pushTimes") Integer pushTimes){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        EpmpendingFlow epmpendingFlow = epmpendingFlowService.getByDocumentNumber(documentNumber, pushTimes);
        Epmpending epmpending = epmpendingService.getByDocumentNumber(documentNumber, pushTimes);
        String currentUsrCode = focUserService.getCurrentUsrCode();
        // 只有 epmpending flag=4 && 处理人=认领人 时，才允许修改打开时间
        if (("4".equals(epmpending.getBillFlag()) || "8".equals(epmpending.getBillFlag())) && Objects.equals(currentUsrCode, epmpending.getOwnerId())) {
            if (epmpendingFlow != null) {
                // 如果start_time == "-"，就插入时间，否则就表示已插入过，不再插入
                if ((StringUtils.isEmpty(epmpendingFlow.getStartTime())) || ("-".equals(epmpendingFlow.getStartTime()))) {
                    LambdaUpdateWrapper<EpmpendingFlow> flowLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                    flowLambdaUpdateWrapper.eq(EpmpendingFlow::getId, epmpendingFlow.getId())
                            .set(EpmpendingFlow::getStartTime, sdf.format(DateUtils.getNowDate()));
                    epmpendingFlowService.update(null, flowLambdaUpdateWrapper);
                }
            }
        }else{
            // 打开时间保存失败也不往前端报错
            return R.ok();
        }
        return R.ok();
    }

    /**
     * 批量更新作业待办表的待办天数
     */
    @PutMapping("/pendingday")
    public R updatePendingDayBatch() {
        // 查出billFlag为0/8的单子
        List<String> billFlagList = new ArrayList<>();
        billFlagList.add("0");
        billFlagList.add("1");
        billFlagList.add("2");
        billFlagList.add("3");
        billFlagList.add("4");
        billFlagList.add("8");
        List<EpmpendingFlow> epmpendingFlowList = epmpendingFlowService.listByBillFlag(billFlagList);
        for (EpmpendingFlow item : epmpendingFlowList) {
            BigDecimal pendingDay = calendarService.getDateSubHoliday(item.getTaskDate(), DateUtils.getNowDate(), 1);

            LambdaUpdateWrapper<EpmpendingFlow> flowLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            flowLambdaUpdateWrapper.eq(EpmpendingFlow::getId, item.getId())
                    .set(EpmpendingFlow::getPendingDay, pendingDay);
            epmpendingFlowService.update(flowLambdaUpdateWrapper);
        }

        return R.ok("批量更新成功");
    }

    @ApiOperation("作业待办界面修改备注")
    @PutMapping("/remark")
    @Transactional(rollbackFor = Exception.class)
    public R updateRemark(@RequestBody UpdateRemarkVO updateRemarkVO){
        try {
            String documentNumber = updateRemarkVO.getDocumentNumber();
            Integer pushTimes = updateRemarkVO.getPushTimes();
            String remark = updateRemarkVO.getRemark();

            logger.info("收到更新备注请求 - documentNumber: {}, pushTimes: {}, remark: {}",
                    documentNumber, pushTimes, remark);

            if (StringUtils.isEmpty(documentNumber) || pushTimes == null) {
                return R.fail("参数不能为空");
            }

            LambdaUpdateWrapper<EpmpendingFlow> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(EpmpendingFlow::getDocumentNumber, documentNumber)
                    .eq(EpmpendingFlow::getPushTimes, pushTimes)
                    .set(EpmpendingFlow::getRemark, remark);

            boolean success = epmpendingFlowService.update(updateWrapper);

            logger.info("更新备注结果 - documentNumber: {}, success: {}", documentNumber, success);

            if (!success) {
                return R.fail("更新备注失败");
            }

            return R.ok("备注更新成功");

        } catch (Exception e) {
            logger.error("更新备注异常", e);
            return R.fail("系统异常：" + e.getMessage());
        }
    }


    @ApiOperation("作业待办界面修改标志9")
    @PostMapping("/action9")
    public R updateAction9(@RequestParam(value = "documentNumber", required = true) String documentNumber){
        LambdaUpdateWrapper<EpmpendingFlow> epmpendingFlowLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        epmpendingFlowLambdaUpdateWrapper.eq(EpmpendingFlow::getDocumentNumber, documentNumber)
                .eq(EpmpendingFlow::getPushTimes, 0)
                .set(EpmpendingFlow::getBillFlag, 9);
        epmpendingFlowService.update(null, epmpendingFlowLambdaUpdateWrapper);
        LambdaUpdateWrapper<Epmpending> epmpendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        epmpendingLambdaUpdateWrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                .eq(Epmpending::getPushTimes, 0)
                .set(Epmpending::getBillFlag, 9);
        epmpendingService.update(null, epmpendingLambdaUpdateWrapper);
        return R.ok();
    }

    @ApiOperation("作业待办界面修改标志8")
    @PostMapping("/action8")
    public R updateAction8(@RequestParam(value = "documentNumber", required = true) String documentNumber){
        LambdaUpdateWrapper<EpmpendingFlow> epmpendingFlowLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        epmpendingFlowLambdaUpdateWrapper.eq(EpmpendingFlow::getDocumentNumber, documentNumber)
                .eq(EpmpendingFlow::getPushTimes, 0)
                .set(EpmpendingFlow::getBillFlag, 8);
        epmpendingFlowService.update(null, epmpendingFlowLambdaUpdateWrapper);
        return R.ok();
    }


    @ApiOperation("查询")
    @GetMapping("/documentNumber/{documentNumber}")
    public AjaxResult getEpmpendingFlowByDocumentNumber(@PathVariable("documentNumber") String documentNumber,
                                                        @RequestParam(name = "pushTimes", required = false) Integer pushTimes) {
        LambdaQueryWrapper<EpmpendingFlow> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EpmpendingFlow::getDocumentNumber, documentNumber)
                .eq(EpmpendingFlow::getIsDeleted, 0)
                .eq(EpmpendingFlow::getPushTimes, pushTimes);
        EpmpendingFlow epmpendingFlow = epmpendingFlowService.getOne(queryWrapper);
        return AjaxResult.success(epmpendingFlow);
    }


    @ApiOperation("获取单量信息")
    @GetMapping("/getCount")
    public AjaxResult getCount() {
        String userCode = focUserService.getCurrentUsrCode();
        Map<String, Object> result = new HashMap<>();

        try (Connection connection = dataSource.getConnection();
             CallableStatement callableStatement = connection.prepareCall("{call getDocument_count(?)}")) {

            callableStatement.setString(1, userCode);
            callableStatement.execute();

            try (ResultSet resultSet = callableStatement.getResultSet()) {
                if (resultSet.next()) {
                    double m = resultSet.getDouble(1); // 已处理多少单
                    int i = resultSet.getInt(2); // 可认领多少单
                    int j = resultSet.getInt(3); // 可认领多少急单
                    int x = resultSet.getInt(4);//待办任务池X单
                    int y = resultSet.getInt(5);//超期X单

                    result.put("processedCount", m);
                    result.put("claimableCount", i);
                    result.put("urgentClaimableCount", j);
                    result.put("poolCount", x);
                    result.put("overdueCount", y);
                }
            }
        } catch (SQLException e) {
            return AjaxResult.error("获取单量信息失败，原因：" + e.getMessage());
        }
        return AjaxResult.success(result);
    }

    //瑕疵生成流程
    @GetMapping("/getDocumentXc")
    public R processDocumentXc() {
        try {
            int count = epmpendingFlowService.processDocumentXc();
            if (count > 0) {
                return R.ok("共生成 " + count + " 条瑕疵单");
            } else {
                return R.fail("暂无符合条件的单据");
            }
        } catch (Exception e) {
            logger.error("瑕疵流程生成异常", e);
            return R.fail("系统异常，请联系管理员");
        }
    }

}

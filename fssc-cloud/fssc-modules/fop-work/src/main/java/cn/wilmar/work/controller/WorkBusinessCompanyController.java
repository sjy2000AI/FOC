package cn.wilmar.work.controller;

import java.util.*;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.work.domain.*;
import cn.wilmar.work.service.IWorkBussinessInfoService;
import cn.wilmar.work.service.log.WorkLogService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.EncryptUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.work.service.IWorkBusinessCompanyService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 上线企业Controller
 *
 * @author shijunyi
 * @date 2026-01-16
 */
@Api("上线企业")
@RestController
@RequestMapping("/company")
public class WorkBusinessCompanyController extends BaseController
{
    @Autowired
    private IWorkBusinessCompanyService workBusinessCompanyService;

    @Autowired
    private IWorkBussinessInfoService workBussinessInfoService;
    @Autowired
    private WorkLogService workLogService;
    @Resource
    private RemoteFopSystemService remoteFopUserService;

    private final RedissonClient redissonClient;

    @Value("${epm.secret.epmEncryptKey}")
    private String epmEncryptKey;

    @Value("${epm.url.documentSso}")
    private String documentSsoUrl;

    public WorkBusinessCompanyController(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    @ApiOperation("查询列表")
    @RequiresPermissions("work:company:list")
    @GetMapping("/list")
    public TableDataInfo list(WorkBusinessCompany workBusinessCompany)
    {
        extracted(workBusinessCompany);
        startPage();
        List<WorkBusinessCompany> list = workBusinessCompanyService.selectWorkBusinessCompanyList(workBusinessCompany);
        return getDataTable(list);
    }

    public void extracted(WorkBusinessCompany workBusinessCompany){
        String userName= SecurityUtils.getUsername();
        FopSysUser user=new FopSysUser();
        if (userName!=null){
            user=remoteFopUserService.getUserByUsername(userName, SecurityConstants.INNER).getData();
        }
        if (!"admin".equals(userName)){
            workBusinessCompany.setApprovers(user.getUserCode());
            return;
        }
    }
    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:company:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(workBusinessCompanyService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:company:export")
    @Log(title = "上线企业", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WorkBusinessCompany workBusinessCompany)
    {
        List<WorkBusinessCompany> list = workBusinessCompanyService.selectWorkBusinessCompanyList(workBusinessCompany);
        ExcelUtil<WorkBusinessCompany> util = new ExcelUtil<WorkBusinessCompany>(WorkBusinessCompany.class);
        util.exportExcel(response, list, "上线企业数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:company:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(workBusinessCompanyService.selectWorkBusinessCompanyById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:company:add")
    @Log(title = "上线企业", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WorkBusinessCompany workBusinessCompany)
    {
        return toAjax(workBusinessCompanyService.saveOrUpdate(workBusinessCompany));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:company:edit")
    @Log(title = "上线企业", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WorkBusinessCompany workBusinessCompany)
    {
        try{
            String[] xcNodeNames = workBusinessCompany.getXcNodeNameDb();
            if (xcNodeNames != null && xcNodeNames.length > 0) {
                // 数组转逗号分隔字符串，空数组/空值不处理
                String xcNodeNameStr = String.join(",", xcNodeNames);
                workBusinessCompany.setXcNodeName(xcNodeNameStr);
            }
            boolean b = workBusinessCompanyService.updateWorkBusinessCompany(workBusinessCompany);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @PutMapping("/dic")
    @Log(title = "上线企业直接发起", businessType = BusinessType.INSERT)
    public AjaxResult editDic(@RequestBody WorkBusinessCompany workBusinessCompany) {
        String businessId = workBusinessCompany.getBusinessId();
        if (businessId == null || businessId.isBlank()) {
            return AjaxResult.error("单据号不能为空");
        }

        String lockKey = "lock:business:company:" + businessId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // 立即获取锁，不等待，10秒自动释放
            boolean acquired = lock.tryLock(5, 15, TimeUnit.SECONDS);
            if (!acquired) {
                return AjaxResult.error("当前单据【" + businessId + "】正在处理中，请稍后再试");
            }

            // 业务逻辑
            String[] xcNodeNames = workBusinessCompany.getXcNodeNameDb();
            if (xcNodeNames != null && xcNodeNames.length > 0) {
                workBusinessCompany.setXcNodeName(String.join(",", xcNodeNames));
            }
            boolean success = workBusinessCompanyService.updateWorkBusinessCompanyDic(workBusinessCompany);
            if (!success) {
                throw new RuntimeException("修改失败，原因：并发限制");
            }
            return AjaxResult.success();

        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:company:remove")
    @Log(title = "上线企业", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(workBusinessCompanyService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<WorkBusinessCompany> util = new ExcelUtil<>(WorkBusinessCompany.class);
        util.importTemplateExcel(response, "上线企业数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "上线企业", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:company:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<WorkBusinessCompany> util = new ExcelUtil<>(WorkBusinessCompany.class);
        List<WorkBusinessCompany> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = workBusinessCompanyService.importWorkBusinessCompany(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * EPM传输单据给FOC (接口20，外部epm2.0 http调用 流程异常待办 ）
     * @author shijunyi
     */
    @Transactional
    @FopLog(title = "上线企业待办-单据流入FOC", businessType = BusinessType.UPDATE)
    @PostMapping("/epm")
    public AjaxResult invokeByEpm(@RequestBody JSONArray jsonArray) {
        // 初始化接口日志对象，记录入参
        WorkJsonLog focLog = new WorkJsonLog();
        focLog.setJsonType("21");
        focLog.setJsonInText(JSON.toJSONString(jsonArray));
        String documentNumber = null;

        try {
            List<WorkBusinessCompany> workBusinessCompanyList = new ArrayList<>();
            // 入参数组非空判断，避免无效循环
            if (jsonArray != null && !jsonArray.isEmpty()) {
                for (int i = 0; i < jsonArray.size(); i++) {
                    JSONObject res = jsonArray.getJSONObject(i);
                    if (res == null) {
                        logger.warn("入参数组第{}个元素为null，跳过处理", i + 1);
                        continue;
                    }

                    // 1. 单据号提取 + 重复/空单据号前置校验（直接跳过，不处理后续逻辑）
                    if (!StringUtils.isEmpty(res.getString("businessId"))) {
                        documentNumber = res.getString("businessId");
                        focLog.setDocumentNumber(documentNumber);
                    }
                    if (StringUtils.isEmpty(documentNumber) || workBusinessCompanyService.isDocumentExists(documentNumber)) {
                        logger.info("检测到重复单据或单据号为空，单号：{}，跳过处理", documentNumber);
                        continue;
                    }

                    // 2. 提取基础公共字段（同单据号所有审批人数据共用，避免重复赋值）
                    Date createAt = res.getDate("createAt");
                    String appealBusinessId = res.getString("appealBusinessId");
                    String rejectByTxt = res.getString("rejectByTxt");
                    String rejectTypeTxt = res.getString("rejectTypeTxt");
                    String rejectSubTypeTxt = res.getString("rejectSubTypeTxt");
                    String approveComments = res.getString("approveComments");
                    String companyTxt = res.getString("companyTxt");
                    String applicantTxt = res.getString("applicantTxt");
                    String createByContact = res.getString("createByContact");
                    String appealTypeTxt = res.getString("appealTypeTxt");
                    String appealReason = res.getString("appealReason");

                    // 3. 核心逻辑：解析procTask，单个审批人直接生成一条主表数据
                    JSONArray procTaskList = res.getJSONArray("procTask");
                    if (procTaskList == null || procTaskList.isEmpty()) {
                        // 无审批任务时，创建一条空审批人数据，保证主数据完整性
                        logger.info("procTask审批任务列表为空，单据号：{}，跳过当前单据处理", documentNumber);
                    } else {
                        // 遍历procTask数组，每个对象生成一条主表数据
                        for (int j = 0; j < procTaskList.size(); j++) {
                            JSONObject procTask = procTaskList.getJSONObject(j);
                            if (procTask == null) {
                                String errorMsg = String.format("procTask审批任务列表为null或空，单据号：%s，接口处理中断", documentNumber);
                                logger.error(errorMsg);
                                throw new RuntimeException(errorMsg);
                            }
                            // 单个审批人员工号 + 对应任务实例ID
                            String singleApprover = procTask.getString("approvers");
                            String taskInstanceId = procTask.getString("taskInstanceId");

                            // 非空校验：审批人+任务ID都不为空才处理，过滤无效数据
                            if (StringUtils.isNotEmpty(singleApprover) && StringUtils.isNotEmpty(taskInstanceId)) {
                                WorkBusinessCompany company = new WorkBusinessCompany();
                                // 赋值公共基础字段
                                setCommonField(company, documentNumber, createAt, appealBusinessId, rejectByTxt, rejectTypeTxt,
                                        rejectSubTypeTxt, approveComments, companyTxt, applicantTxt, createByContact,
                                        appealTypeTxt, appealReason);
                                // 赋值审批人专属字段（核心：一人一条）
                                company.setApprovers(singleApprover);
                                company.setTaskInstanceId(taskInstanceId);
                                // 加入保存集合
                                workBusinessCompanyList.add(company);
                            }
                        }
                    }

                    // 4. 附件信息解析（保留原逻辑，修复单据号关联+日期格式化异常处理）
                    JSONArray attachInfoList = res.getJSONArray("attachInfo");
                    if (attachInfoList != null && !attachInfoList.isEmpty()) {
                        List<WorkBussinessInfo> workBussinessInfoList = new ArrayList<>();
                        for (int j = 0; j < attachInfoList.size(); j++) {
                            JSONObject attachInfo = attachInfoList.getJSONObject(j);
                            if (attachInfo == null) {
                                continue;
                            }
                            WorkBussinessInfo workBussinessInfo = new WorkBussinessInfo();
                            workBussinessInfo.setDocumentNumber(documentNumber);

                            // 附件字段赋值，逐个非空校验
                            if (!StringUtils.isEmpty(attachInfo.getString("originAttachmentUrl"))) {
                                workBussinessInfo.setOriginAttachmentUrl(attachInfo.getString("originAttachmentUrl"));
                            }
                            if (!StringUtils.isEmpty(attachInfo.getString("originAttachmentName"))) {
                                workBussinessInfo.setOriginAttachmentName(attachInfo.getString("originAttachmentName"));
                            }
                            // 日期格式化增加内层异常，单个附件错误不影响整体
                            if ((attachInfo.getDate("originAttachmentCreateAt"))!=null) {
                                workBussinessInfo.setOriginAttachmentCreateAt(attachInfo.getDate("originAttachmentCreateAt"));
                            }
                            if (!StringUtils.isEmpty(attachInfo.getString("originAttachmentCreateBy"))) {
                                workBussinessInfo.setOriginAttachmentCreateBy(attachInfo.getString("originAttachmentCreateBy"));
                            }
                            // 优先使用createByName，兼容createByTxt
                            if (!StringUtils.isEmpty(attachInfo.getString("originAttachmentCreateByName"))) {
                                workBussinessInfo.setOriginAttachmentCreateByTxt(attachInfo.getString("originAttachmentCreateByName"));
                            }
                            if (!StringUtils.isEmpty(attachInfo.getString("originAttachmentCreateByTxt"))) {
                                workBussinessInfo.setOriginAttachmentCreateByTxt(attachInfo.getString("originAttachmentCreateByTxt"));
                            }
                            workBussinessInfoList.add(workBussinessInfo);
                        }
                        // 批量保存附件，非空才执行
                        if (!workBussinessInfoList.isEmpty()) {
                            workBussinessInfoService.saveBatch(workBussinessInfoList);
                        }
                    }
                }
            }

            // 5. 批量保存主表数据（一人一条，非空才执行，提升数据库效率）
            if (!workBusinessCompanyList.isEmpty()) {
                workBusinessCompanyService.saveBatch(workBusinessCompanyList);
            }

            // 6. 记录接口成功日志，返回成功结果
            AjaxResult successResult = new AjaxResult(HttpStatus.SUCCESS, "接收成功", null, true);
            focLog.setJsonOutText(JSON.toJSONString(successResult));
            focLog.setIsSuccess(true);
            focLog.setJsonResultText("接收成功");
            workLogService.saveJsonLog(focLog);
            return successResult;

        } catch (Exception e) {
            // 日志记录完整异常栈，替换e.printStackTrace()，便于线上排查
            logger.error("EPM接口数据接收处理失败，单据号：{}", documentNumber, e);
            // 手动回滚事务，保证主数据+附件数据一致性
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            // 记录接口失败日志，返回失败结果
            AjaxResult errorResult = new AjaxResult(HttpStatus.ERROR, String.format("接收失败,原因：%s", e.getMessage()), null, false);
            focLog.setJsonOutText(JSON.toJSONString(errorResult));
            focLog.setIsSuccess(false);
            focLog.setJsonResultText(String.format("接收失败,原因：%s", e.getMessage()));
            workLogService.saveJsonLog(focLog);
            return errorResult;
        }
    }

    /**
     * 工具方法：为WorkBusinessCompany设置公共基础字段，避免代码冗余
     */
    private void setCommonField(WorkBusinessCompany company, String businessId, Date createAt,
                                String appealBusinessId, String rejectByTxt, String rejectTypeTxt,
                                String rejectSubTypeTxt, String approveComments, String companyTxt,
                                String applicantTxt, String createByContact, String appealTypeTxt,
                                String appealReason) {
        company.setBusinessId(businessId);
        if (createAt != null) {
            company.setCreateAt(createAt);
        }
        if (StringUtils.isNotEmpty(appealBusinessId)) {
            company.setAppealBusinessId(appealBusinessId);
        }
        if (StringUtils.isNotEmpty(rejectByTxt)) {
            company.setRejectByTxt(rejectByTxt);
        }
        if (StringUtils.isNotEmpty(rejectTypeTxt)) {
            company.setRejectTypeTxt(rejectTypeTxt);
        }
        if (StringUtils.isNotEmpty(rejectSubTypeTxt)) {
            company.setRejectSubTypeTxt(rejectSubTypeTxt);
        }
        if (StringUtils.isNotEmpty(approveComments)) {
            company.setApproveComments(approveComments);
        }
        if (StringUtils.isNotEmpty(companyTxt)) {
            company.setCompanyTxt(companyTxt);
        }
        if (StringUtils.isNotEmpty(applicantTxt)) {
            company.setApplicantTxt(applicantTxt);
        }
        if (StringUtils.isNotEmpty(createByContact)) {
            company.setCreateByContact(createByContact);
        }
        if (StringUtils.isNotEmpty(appealTypeTxt)) {
            company.setAppealTypeTxt(appealTypeTxt);
        }
        if (StringUtils.isNotEmpty(appealReason)) {
            company.setAppealReason(appealReason);
        }
    }

    /**
     * 查询本月申诉审批通过率
     * @return 包含已处理数、通过数、通过率的统计结果
     */
    @ApiOperation("查询本月申诉审批通过率")
    @GetMapping("/monthlyPassRate")
    public AjaxResult getMonthlyPassRate() {
        try {
            // 调用Service层统计方法，获取本月通过率数据
            String passRateVO = workBusinessCompanyService.calcMonthlyPassRate();
            return AjaxResult.success("本月通过率统计成功", passRateVO);
        } catch (Exception e) {
            logger.error("查询本月申诉审批通过率失败", e);
            return AjaxResult.error("统计失败：" + e.getMessage());
        }
    }

    @GetMapping("delFile/{id}")
    public R<?> delFile(@PathVariable String id) {
         workBusinessCompanyService.delFile(id);
         return R.ok();
    }

    /**
     * 单据内打开
     */
    @GetMapping("/companyEpmUrl/{businessId}")
    public R<String> getEpmUrl(@PathVariable("businessId") String businessId){
        String sso_ticket;
        if(StringUtils.isNotEmpty(businessId)) {
            // aes128生成sso_ticket
            // 域账号 + 时间戳
            String ticketContent = SecurityContextHolder.getUserName() + "@@" + DateUtils.parseDateToStr("yyyyMMddHHmmss", new Date());
            String encryptKey = epmEncryptKey;
            try {
                sso_ticket = EncryptUtils.aesEncryptToBytes(ticketContent, encryptKey);
                String ssoUrl = String.format("%s?sso_ticket=%s&businessId=%s&procType=S01&isApprove=N",
                        documentSsoUrl, sso_ticket, businessId);
                // 拼接url并返回
                return R.ok(ssoUrl);
            } catch (Exception e) {
                // 拼接url并返回
                return R.fail("aes128生成失败");
            }
        }else{
            return R.fail("单据"+businessId+"不存在");
        }
    }


    /**
     * 单据内打开
     */
    @GetMapping("/companyEpmReUrl/{businessId}")
    public R<String> getEpmUrlRe(@PathVariable("businessId") String businessId){
        LambdaQueryWrapper<WorkBusinessCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkBusinessCompany::getBusinessId,businessId)
                .eq(WorkBusinessCompany::getIsDeleted,0);
        WorkBusinessCompany workBusinessCompany= workBusinessCompanyService.getOne(wrapper);
        String sso_ticket;
        if(StringUtils.isNotEmpty(businessId)) {
            // aes128生成sso_ticket
            // 域账号 + 时间戳
            String ticketContent = SecurityContextHolder.getUserName() + "@@" + DateUtils.parseDateToStr("yyyyMMddHHmmss", new Date());
            String encryptKey = epmEncryptKey;
            try {
                sso_ticket = EncryptUtils.aesEncryptToBytes(ticketContent, encryptKey);
                String ssoUrl = String.format("%s?sso_ticket=%s&businessId=%s&procType=S01&isApprove=N",
                        documentSsoUrl, sso_ticket, workBusinessCompany.getAppealBusinessId());
                // 拼接url并返回
                return R.ok(ssoUrl);
            } catch (Exception e) {
                // 拼接url并返回
                return R.fail("aes128生成失败");
            }
        }else{
            return R.fail("单据"+businessId+"不存在");
        }
    }

    @ApiOperation("动态获取批次列表")
    @GetMapping("/flawPushTimes")
    public AjaxResult getFlawPushTimes(@RequestParam String documentNumber) {
        try {
            // 调用服务层方法获取批次列表
            List<Integer> flawPushTimes = workBusinessCompanyService.getFlawPushTimesByDocumentNumber(documentNumber);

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

    @ApiOperation("获取瑕疵责任节点下拉选项")
    @GetMapping("/flawNodeOptions")
    public AjaxResult getFlawNodeOptions(@RequestParam String flawPushTimes, @RequestParam String documentNumber) {
        try {
            // 调用服务层方法获取瑕疵责任节点列表
            List<Map<String, Object>> result = workBusinessCompanyService.getFlawNodeOptions(flawPushTimes, documentNumber);
            return AjaxResult.success(result);
        } catch (Exception e) {
            return AjaxResult.error("获取瑕疵责任节点下拉选项失败：" + e.getMessage());
        }
    }
}

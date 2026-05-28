package cn.wilmar.work.controller;

import java.text.SimpleDateFormat;
import java.util.*;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqWorkEpmCompleteConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.work.domain.*;
import cn.wilmar.work.domain.vo.DocumentTransVO;
import cn.wilmar.work.domain.vo.EpmDataRequest;
import cn.wilmar.work.domain.vo.ProcessTransVO;
import cn.wilmar.work.rabbitmq.EpmCompleteProsucer;
import cn.wilmar.work.service.IDocumenFetchService;
import cn.wilmar.work.service.impl.EpmpendingServiceImpl;
import cn.wilmar.work.service.log.WorkLogService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.EncryptUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.validation.annotation.Validated;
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
import cn.wilmar.work.service.IProcessExceptionPendingService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 流程异常待办Controller
 * 
 * @author shijunyi
 * @date 2025-07-07
 */
@Api("流程异常待办")
@RestController
@RequestMapping("/processPending")
public class ProcessExceptionPendingController extends BaseController
{
    @Autowired
    private IProcessExceptionPendingService processExceptionPendingService;

    @Autowired
    private IDocumenFetchService documenFetchService;

    @Autowired
    private EpmpendingServiceImpl epmpendingService;

    @Autowired
    private WorkLogService workLogService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Value("${epm.secret.epmEncryptKey}")
    private String epmEncryptKey;

    @Value("${epm.url.VoucherDealComp}")
    private String VoucherDealCompUrl;

    @Value("${epm.url.loanorder}")
    private String loanorderUrl;

    @Value("${epm.url.documentSso}")
    private String documentSsoUrl;

    private final EpmCompleteProsucer epmCompleteProsucer;

    public ProcessExceptionPendingController(EpmCompleteProsucer epmCompleteProsucer) {
        this.epmCompleteProsucer = epmCompleteProsucer;
    }


    @ApiOperation("查询列表")
    @RequiresPermissions("work:processPending:list")
    @GetMapping("/list")
    public TableDataInfo list(ProcessExceptionPending processExceptionPending)
    {
        extracted(processExceptionPending);
        startPage();
        List<ProcessExceptionPending> list = processExceptionPendingService.selectProcessExceptionPendingList(processExceptionPending);
        return getDataTable(list);
    }

    public void extracted(ProcessExceptionPending processExceptionPending){
        String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
        if (!"admin".equals(userName)){
            String usercode = remoteFopSystemService.getUserByUsername(userName, SecurityConstants.INNER).getData().getUserCode();
            processExceptionPending.setOwnerId(usercode);
        }
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("work:processPending:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(processExceptionPendingService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("work:processPending:export")
    @Log(title = "流程异常待办", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ProcessExceptionPending processExceptionPending)
    {
        List<ProcessExceptionPending> list = processExceptionPendingService.selectProcessExceptionPendingList(processExceptionPending);
        ExcelUtil<ProcessExceptionPending> util = new ExcelUtil<ProcessExceptionPending>(ProcessExceptionPending.class);
        util.exportExcel(response, list, "流程异常待办数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("work:processPending:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(processExceptionPendingService.selectProcessExceptionPendingById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("work:processPending:add")
    @Log(title = "流程异常待办", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ProcessExceptionPending processExceptionPending)
    {
        return toAjax(processExceptionPendingService.saveOrUpdate(processExceptionPending));
    }

    @ApiOperation("修改")
    @RequiresPermissions("work:processPending:edit")
    @Log(title = "流程异常待办", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ProcessExceptionPending processExceptionPending)
    {
        try{
            boolean b = processExceptionPendingService.updateById(processExceptionPending);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("work:processPending:remove")
    @Log(title = "流程异常待办", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(processExceptionPendingService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<ProcessExceptionPending> util = new ExcelUtil<>(ProcessExceptionPending.class);
        util.importTemplateExcel(response, "流程异常待办数据模板");
    }

    @ApiOperation("导入excel")
    @Log(title = "流程异常待办", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:processPending:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<ProcessExceptionPending> util = new ExcelUtil<>(ProcessExceptionPending.class);
        List<ProcessExceptionPending> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = processExceptionPendingService.importProcessExceptionPending(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * EPM传输单据给FOC (接口20，外部epm2.0 http调用 流程异常待办 ）
     * @author shijunyi
     */
    @Transactional
    @FopLog(title = "流程异常待办-单据流入FOC", businessType = BusinessType.UPDATE)
    @PostMapping("/epm")
    public AjaxResult invokeByEpm(@RequestBody JSONArray jsonArray) {
        // 保存接口10的json日志
        WorkJsonLog focLog = new WorkJsonLog();
        focLog.setJsonType("20");
        focLog.setJsonInText(JSON.toJSONString(jsonArray));
        String documentNumber = null;
        try {
            List<ProcessExceptionPending> processExceptionPendingList = new ArrayList<>();
            //解析json
            if (jsonArray != null) {
                ProcessExceptionPending processExceptionPending =new ProcessExceptionPending();
                for (int i = 0; i < jsonArray.size(); i++) {
                    //每个jsonObject
                    JSONObject res = jsonArray.getJSONObject(i);
                    processExceptionPending = new ProcessExceptionPending();
                    if (!StringUtils.isEmpty(res.getString("processExceptionType"))) {
                        processExceptionPending.setProcessExceptionType(res.getString("processExceptionType"));
                    }
                    if (!StringUtils.isEmpty(res.getString("documentNumber"))) {
                        processExceptionPending.setDocumentNumber(res.getString("documentNumber"));
                        documentNumber = res.getString("documentNumber");
                        focLog.setDocumentNumber(documentNumber);
                    }
                    // 如果有重复的单据，则跳出循环
                    if(processExceptionPendingService.isDocumentExists(documentNumber)){
                        logger.info("检测到重复单据，单号：{}", documentNumber);
                    }
                    if (res.getDate("applyDate") != null) {
                        processExceptionPending.setApplyDate(res.getDate("applyDate"));
                    }
                    if (!StringUtils.isEmpty(res.getString("applyNumber"))) {
                        processExceptionPending.setApplyNumber(res.getString("applyNumber"));
                    }
                    if (!StringUtils.isEmpty(res.getString("companyCode"))) {
                        processExceptionPending.setCompanyCode(res.getString("companyCode"));
                    }
                    if (!StringUtils.isEmpty(res.getString("failureReason"))) {
                        processExceptionPending.setFailureReason(res.getString("failureReason"));
                    }
                    if (!StringUtils.isEmpty(res.getString("creditOrderLine"))) {
                        processExceptionPending.setCreditOrderLine(res.getString("creditOrderLine"));
                    }
                    if (!StringUtils.isEmpty(res.getString("loanItemOrderno"))) {
                        processExceptionPending.setLoanItemOrderno(res.getString("loanItemOrderno"));
                    }
                    if (!StringUtils.isEmpty(res.getString("materialNumber"))) {
                        processExceptionPending.setMaterialNumber(res.getString("materialNumber"));
                    }
                    if (!StringUtils.isEmpty(res.getString("materialDesc"))) {
                        processExceptionPending.setMaterialDesc(res.getString("materialDesc"));
                    }
                    if (!StringUtils.isEmpty(res.getString("client"))) {
                        processExceptionPending.setClient(res.getString("client"));
                    }
                    if (!StringUtils.isEmpty(res.getString("clientName"))) {
                        processExceptionPending.setClientName(res.getString("clientName"));
                    }
                    if (!StringUtils.isEmpty(res.getString("ownerId"))) {
                        String originalOwnerId = res.getString("ownerId").trim();
                        if (!originalOwnerId.contains(";")) {
                            processExceptionPending.setOwnerId(originalOwnerId);
                            logger.info("ownerId无分号，直接赋值：{}", originalOwnerId);
                        }
                        else {
                            List<String> validOwnerIds = new ArrayList<>();
                            // 过滤空值和纯空格，保留有效员工号
                            String[] ownerIdArr = originalOwnerId.split(";");
                            for (String id : ownerIdArr) {
                                String trimId = id.trim();
                                if (!StringUtils.isEmpty(trimId)) {
                                    validOwnerIds.add(trimId);
                                }
                            }
                            // 确保有有效员工号才赋值
                            if (!validOwnerIds.isEmpty()) {
                                String selectedOwnerId = validOwnerIds.get(0);
                                processExceptionPending.setOwnerId(selectedOwnerId);
                                if (validOwnerIds.size() > 1) {
                                    List<String> otherOwnerIds = new ArrayList<>(validOwnerIds);
                                    otherOwnerIds.remove(selectedOwnerId);
                                    String remark = String.join(";", otherOwnerIds);
                                    processExceptionPending.setRemark(remark);
                                    logger.info("ownerId有分号，选中：{}，remark存剩余：{}", selectedOwnerId, remark);
                                } else {
                                    logger.info("ownerId有分号但仅一个有效员工号：{}，不设remark", selectedOwnerId);
                                }
                            } else {
                                logger.error("ownerId有分号但无有效员工号：{}", originalOwnerId);
                            }
                        }
                    }
                    //装入List
                    processExceptionPendingList.add(processExceptionPending);
                }
            }
            // 若不存在该单据，则执行保存
            processExceptionPendingService.saveBatch(processExceptionPendingList);
            AjaxResult result = new AjaxResult(HttpStatus.SUCCESS, "接收成功", null, true);
            focLog.setJsonOutText(JSON.toJSONString(result));
            focLog.setIsSuccess(true);
            focLog.setJsonResultText("接收成功");
            workLogService.saveJsonLog(focLog);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            //catch中手动回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            AjaxResult result = new AjaxResult(HttpStatus.ERROR, String.format("接受失败,原因：%s", e.getMessage()), null, false);
            focLog.setJsonOutText(JSON.toJSONString(result));
            focLog.setIsSuccess(false);
            focLog.setJsonResultText(String.format("接受失败,原因：%s", e.getMessage()));
            workLogService.saveJsonLog(focLog);
            return result;
        }
    }

    @FopLog(title = "流程异常待办状态回退FOC", businessType = BusinessType.UPDATE)
    @ApiOperation(value = "EPM审批结果回传接口")
    @PostMapping("/completeWork")
    public R<Void> approvalResult(@RequestBody EpmDataRequest epmDataRequest) {
        logger.info("接收到流程异常待办报文: {}", JSON.toJSONString(epmDataRequest));
        RabbitmqMessageEntity<String> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceDescription("EPM推送流程异常待办状态结束");
        messageEntity.setData(epmDataRequest.getDocumentNumber());
        messageEntity.setRoutingKey(RabbitmqWorkEpmCompleteConfig.ROUTING_KEY_COMPLETE);
        epmCompleteProsucer.sendStatus(messageEntity);
        return R.ok();
    }

    /**
     * 获取单点登录到EPM
     * @author shijunyi
     */
    @GetMapping("/EpmUrl/{ownerId}/{applyNumber}/{processExceptionType}")
    public R<String> EpmUrl(
            @PathVariable("ownerId") String ownerId,
            @PathVariable("applyNumber") String applyNumber,
            @PathVariable("processExceptionType") String processExceptionType) {

        // 声明ssoUrl变量（修复错误1）
        String ssoUrl;
        String sso_ticket;
        String sourceSystem="FOC";
        if (StringUtils.isNotEmpty(applyNumber)) {
            // aes128生成sso_ticket：域账号 + 时间戳
            String ticketContent = SecurityContextHolder.getUserName() + "@@" +
                    DateUtils.parseDateToStr("yyyyMMddHHmmss", new Date());
            // 确保epmEncryptKey已定义（如@Value注入）
            String encryptKey = epmEncryptKey;

            try {
                // 生成加密的sso_ticket
                sso_ticket = EncryptUtils.aesEncryptToBytes(ticketContent, encryptKey);

                // 根据异常类型选择基础URL
                if ("借贷项订单异常".equals(processExceptionType)) {
                    // 确保loanorderUrl已定义（如@Value("${url.loanorder}")）
                    ssoUrl = String.format(
                            "%s?sourceSystem=%s&businessId=%s&sso_ticket=%s",
                            loanorderUrl,
                            sourceSystem,
                            applyNumber,
                            sso_ticket
                    );
                } else if ("凭证处理异常".equals(processExceptionType)) {
                    // 确保VoucherDealCompUrl已定义（如@Value("${url.voucher.deal}")）
                    ssoUrl = String.format(
                            "%s?sourceSystem=%s&businessId=%s&sso_ticket=%s",
                            VoucherDealCompUrl,
                            sourceSystem,
                            applyNumber,
                            sso_ticket
                    );
                } else {
                    // 不支持的异常类型，抛异常
                    throw new IllegalArgumentException(
                            "不支持的异常类型：" + processExceptionType +
                                    "，仅支持【借贷项订单异常】和【凭证处理异常】"
                    );
                }

                // 返回拼接好的URL
                return R.ok(ssoUrl);

            } catch (Exception e) {
                // 捕获加密过程中的异常（如密钥错误、加密失败）
                return R.fail("aes128生成失败：" + e.getMessage());
            }
        } else {
            // 单据号为空时返回失败
            return R.fail("单据号不存在：" + applyNumber);
        }
    }

    @GetMapping("/documentEpmUrl/{documentNumber}")
    public R<String> getdocumentEpmUrl(@PathVariable("documentNumber") String documentNumber){
        String sso_ticket;
        // 根据documentNumber查询单据对应的流程类型
        Epmpending epmpending = epmpendingService.getProcessType(documentNumber);
        if(epmpending!=null) {
            String procType = epmpending.getProcessType();
            // aes128生成sso_ticket
            // 域账号 + 时间戳
            String ticketContent = SecurityContextHolder.getUserName() + "@@" + DateUtils.parseDateToStr("yyyyMMddHHmmss", new Date());
            String encryptKey = epmEncryptKey;
            try {
                sso_ticket = EncryptUtils.aesEncryptToBytes(ticketContent, encryptKey);
                String ssoUrl = String.format("%s?sso_ticket=%s&businessId=%s&procType=%s&isApprove=%s",
                        documentSsoUrl, sso_ticket, documentNumber, procType, "N");
                // 拼接url并返回
                return R.ok(ssoUrl);
            } catch (Exception e) {
                // 拼接url并返回
                return R.fail("aes128生成失败");
            }
        }else{
            return R.fail("单据"+documentNumber+"不存在");
        }
    }

    /**
     * 根据指定的岗位类别查询有权限的员工
     */
    @PostMapping("/filter/user")
    public R filterUser(@RequestBody String userCode){
        String Mydept = remoteFopSystemService.getUserByUserCode(userCode, SecurityConstants.INNER).getData().getMyDept();
        List<String> usercodes = remoteFopSystemService.getUserByMydept(Mydept).getData();
        List<FopSysUser> fopSysUsers = remoteFopSystemService.listBatchByUsercode(usercodes).getData();
        return R.ok(fopSysUsers);
    }

    /**
     * 直接执行转单逻辑（无需锁、无需状态校验）
     */
    @Transactional(rollbackFor = Exception.class)
    @RequiresPermissions("work:processPending:trans")
    @PostMapping("/trans/direct")
    public R handleDirectTransDocument(@RequestBody ProcessTransVO processTransVO) {
        // 1. 入参提取（与原方法一致）
        List<ProcessExceptionPending> transDocumentList = processTransVO.getTransDocumentList();
        String targetUserCode = processTransVO.getUserCode();
        StringBuffer returnMsg = new StringBuffer();
        StringBuffer successOrderNos = new StringBuffer();

        // 3. 批量处理每条单据（无锁、无状态校验，直接转单）
        for (ProcessExceptionPending item : transDocumentList) {
            String documentNumber = item.getDocumentNumber();
            try {
                // 7. 执行核心转单逻辑（与原方法复用同一Service方法，确保业务一致性）
                processExceptionPendingService.handleTransDocument(documentNumber,targetUserCode);
                successOrderNos.append(documentNumber).append("、");
            } catch (Exception e) {
                // 异常处理：记录异常，继续处理下一条单据
                logger.error("直接转单异常 - 单据号：{}", documentNumber,e);
                returnMsg.append(documentNumber + ": 转单异常，原因：" + e.getMessage() + "\n");
            }
        }

        if (returnMsg.isEmpty()) {
            // 全部成功：去除最后一个多余的“、”，列出所有成功单号
            String successNos = successOrderNos.substring(0, successOrderNos.length() - 1);
            return R.ok("转单成功：共" + transDocumentList.size() + "条单据，成功单号：" + successNos);
        }else{
            String failMsg = returnMsg.toString().trim();
            return R.ok(failMsg);
        }
    }

}

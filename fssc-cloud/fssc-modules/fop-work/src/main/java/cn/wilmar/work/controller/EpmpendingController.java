package cn.wilmar.work.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.crypto.SecureUtil;
import cn.wilmar.api.fop.work.domain.FormData;
import cn.wilmar.api.fop.work.domain.vo.DocumentCommitVO;
import cn.wilmar.api.fop.work.domain.vo.EpmDocumentVO;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.RemoteFlowTaskService;
import cn.wilmar.flowable.api.domain.FocResultRequest;
import cn.wilmar.work.constant.BillFlagConstants;
import cn.wilmar.work.constant.TurnoverConstants;
import cn.wilmar.work.constant.WorkCommonConstants;
import cn.wilmar.work.domain.*;
import cn.wilmar.work.domain.vo.*;
import cn.wilmar.work.mapper.*;
import cn.wilmar.work.rabbitmq.RepushEpmProducer;
import cn.wilmar.work.service.*;
import cn.wilmar.work.service.impl.*;
import cn.wilmar.work.service.log.WorkLogService;
import cn.wilmar.work.service.user.FocUserService;
import cn.wilmar.work.util.AesUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.SystemIdConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.EncryptUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.http.HttpMuleUtil;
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
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 任务池Controller
 *
 * @author kongjie
 * @date 2023-12-26
 */
@Slf4j
@RestController
@RequestMapping("/epmpending")
public class EpmpendingController extends BaseController
{
    @Autowired
    private EpmpendingServiceImpl epmpendingService;

    @Autowired
    private IEpmpendingService iEpmpendingService;

    @Autowired
    private EpmpendingMapper epmpendingMapper;

    @Autowired
    private EpmpendingFlowServiceImpl epmpendingFlowService;

    @Autowired
    private IEpmpendingTurnoverService epmpendingTurnoverService;

    @Autowired
    private IEpmpendingEpmFileService epmpendingEpmFileService;

    @Autowired
    private IEpmpendingContractInfoService epmpendingContractInfoService;

    @Autowired
    private DocumentAuditResultExpenselineCheckpointServiceImpl checkpointService;

    @Autowired
    private DocumentAuditResultCheckpointTurnoverServiceImpl checkpointTurnoverService;

    @Autowired
    private WorkLogService workLogService;

    @Autowired
    private DocumenSpilitServiceImpl documenSpilitService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private ApprovalScoreServiceImpl approvalScoreService;

    @Autowired
    private IWorkDocumenMdataService mdataService;

    @Autowired
    private RemoteFlowTaskService remoteFlowTaskService;

    @Autowired
    private IPositionDescService positionDescService;

    @Autowired
    private IWorkCalendarService calendarService;

    @Autowired
    private RepushEpmProducer repushEpmProducer;

    @Autowired
    private FocUserService focUserService;

    @Autowired
    private AuditConfirmService auditConfirmService;

    @Autowired
    private FlawpendingMapper flawpendingMapper;

    @Autowired
    private FlawpendingCopyMapper flawpendingCopyMapper;

    @Autowired
    private FlawpendingFirstattachmentsMapper flawpendingFirstattachmentsMapper;

    @Autowired
    private FlawpendingFirstattachmentsCopyMapper flawpendingFirstattachmentsCopyMapper;

    @Autowired
    private FlawpendingImproveMapper flawpendingImproveMapper;

    @Autowired
    private FlawpendingImproveCopyMapper flawpendingImproveCopyMapper;

    @Autowired
    private FlawpendingInfoMapper flawpendingInfoMapper;

    @Autowired
    private FlawpendingInfoCopyMapper flawpendingInfoCopyMapper;

    @Autowired
    private FlawpendingSecondattachmentsMapper flawpendingSecondattachmentsMapper;

    @Autowired
    private FlawpendingSecondattachmentsCopyMapper flawpendingSecondattachmentsCopyMapper;

    @Autowired
    private WorkJsonLogService workJsonLogService;

    @Value("${mule.url.auditEpm}")
    private String auditEpmUrl;

    @Value("${epm.url.documentSso}")
    private String documentSsoUrl;

    @Value("${epm.url.ereSso}")
    private String ereSsoUrl;

    @Value("${epm.url.voucherSso}")
    private String voucherSsoUrl;

    @Value("${epm.secret.epmEncryptKey}")
    private String epmEncryptKey;

    @Value("${cvm.url.cvm1Result}")
    private String cvm1ResultUrl;

    @Value("${cvm.secret.cvm1Secret}")
    private String cvm1Secret;

    @Value("${epm.basicAuth.username}")
    private String epmAuthUsername;

    @Value("${epm.basicAuth.password}")
    private String epmAuthPassword;

    @Value("${epm.url.reReceivedUrl}")
    private String reReceivedUrl;

    @Value("${epm.url.powerbiSso}")
    private String powerbiSsoUrl;


    /**
     * 重推数据-最大推送个数
     */
    @Value("${epm.url.reReceIvedMaxSize}")
    private Long MAX_PUSH_NUMBER;


    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 1;

    private final RedissonClient redissonClient;

    // 超时施放时间
    private static final long LOCK_KEY_TIME = 15L;
    // 等待时间
    private static final long LOCK_WAIT_TIME = 5L;


    @Autowired
    public EpmpendingController(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }


    /**
     * 根据userCode取出username
     * 返回: 如果能查到用户，则返回姓名；否则返回员工号
     * @author kongjie
     */
    public String getNameByCode(String userCode){
        if (StringUtils.isNotEmpty(userCode)) {
            try {
                // 添加超时控制，防止远程调用阻塞
                FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(userCode, SecurityConstants.INNER).getData();
                if (sysUser != null) {
                    return sysUser.getNickName();
                } else {
                    return userCode;
                }
            } catch (Exception e) {
                // 记录异常但不阻塞整个流程
                logger.warn("获取用户信息失败，userCode: {}", userCode, e);
                return userCode; // 返回原始code避免阻塞
            }
        } else {
            return null;
        }
    }

    /**
     * 根据usercode查询出用户实体
     * @author kongjie
     */
    public FopSysUser getUserByCode(String userCode){
        return remoteFopSystemService.getUserByUserCode(userCode, SecurityConstants.INNER).getData();
    }

    /**
     * 查询任务池列表
     */
//    @RequiresPermissions("work:epmpending:list")
    @GetMapping("/list")
    public TableDataInfo list(Epmpending epmpending) {
        startPage();
        System.out.println("查询任务池");
        log.info("chaxunrenwuchi");
        if (CollectionUtil.isNotEmpty(epmpending.getTaskDateRange())) {
            epmpending.setTaskDateStart(epmpending.getTaskDateRange().getFirst());
            epmpending.setTaskDateEnd(epmpending.getTaskDateRange().getLast());
        }
        List<Epmpending> list = epmpendingService.selectEpmpendingList(epmpending);
        for (Epmpending item : list) {
            // 1.处理优先级
            // 优先级为null的置为0
            if(item.getDocumentLevel() == null || item.getDocumentLevel() < 0){
                item.setDocumentLevel(0);
            }
            // 优先级超过5的也置为5
            else if (item.getDocumentLevel() > 5){
                item.setDocumentLevel(5);
            }
        }
        return getDataTable(list);
    }



    /**
     * 跳转监控平台
     * @author shijunyi
     */
    @GetMapping("getDatas")
    public TableDataInfo getDAtas(String param1,String param2,String param3,String param4,String param5,String param6) {
//        startPage();
        List<Epmpending> list = epmpendingService.getDAtas(param1,param2,param3,param4,param5,param6);
        return getDataTable(convertEpmList(list));
    }

    /**
     * 单据信息转化
     * @author kongjie
     */
    private List<Epmpending> convertEpmList(List<Epmpending> list){
        if (CollUtil.isNotEmpty(list)) {
            // 找到这些epmpending相关的turnover，为了获取一审、二审、退单处理人（为了减少数据库IO）
            List<String> documentNumbers = Arrays.stream(list.toArray(new Epmpending[0]))
                    .map(Epmpending::getDocumentNumber)
                    .collect(Collectors.toList());
            List<EpmpendingTurnover> epmpendingTurnovers = epmpendingTurnoverService.listByDocumentNumbers(documentNumbers);
            // 以documentNumber为键，turnoverList为值的Map
            Map<String, List<EpmpendingTurnover>> turnoverMap =
                    epmpendingTurnovers.stream().collect(Collectors.groupingBy(EpmpendingTurnover::getDocumentNumber));

            // 单据类型主数据
            List<String> documentTypeCodes = Arrays.stream(list.toArray(new Epmpending[0]))
                    .map(Epmpending::getDocumentTypeCode)
                    .collect(Collectors.toList());
            List<WorkDocumenMdata> documenMdatas = mdataService.listByDocumentTypeCodes(documentTypeCodes);
            Map<String, List<WorkDocumenMdata>> documenMdataMap =
                    documenMdatas.stream().collect(Collectors.groupingBy(WorkDocumenMdata::getDocumentTypeCode));

            // 岗位描述
            // 用hashset去重
            Set<String> postCodeSet = new HashSet<>();
            for (Epmpending item : list) {
                postCodeSet.add(item.getInstanceFirst());
                postCodeSet.add(item.getInstanceSecond());
                postCodeSet.add(item.getInstanceReject());
            }
            List<String> postCodeList = postCodeSet.stream().toList();
            List<PositionDesc> positionDescList = positionDescService.listByPostCodes(postCodeList);
            Map<String, List<PositionDesc>> positionDescMap =
                    positionDescList.stream().collect(Collectors.groupingBy(PositionDesc::getPostDesc));
            // 装配查出来的list
            for (Epmpending item : list) {
                // 设置认领者姓名
                item.setOwnerName(getNameByCode(item.getOwnerId()));
                // 查出单据类型描述
                List<WorkDocumenMdata> mdataList = documenMdataMap.get(item.getDocumentTypeCode());
                if (CollUtil.isNotEmpty(mdataList)) {
                    item.setDocumentType(mdataList.isEmpty() ? "" : mdataList.getFirst().getDocumentTypeDesc());
                }
                // 设置一审、二审、退单岗位描述
                List<PositionDesc> positionDescList1 = positionDescMap.get(item.getInstanceFirst());
                if (CollUtil.isNotEmpty(positionDescList1)){
                    item.setInstanceFirstDesc(positionDescList1.get(0).getPostName());
                }
                List<PositionDesc> positionDescList2 = positionDescMap.get(item.getInstanceSecond());
                if (CollUtil.isNotEmpty(positionDescList2)){
                    item.setInstanceSecondDesc(positionDescList2.get(0).getPostName());
                }
                List<PositionDesc> positionDescList3 = positionDescMap.get(item.getInstanceReject());
                if (CollUtil.isNotEmpty(positionDescList3)){
                    item.setInstanceRejectDesc(positionDescList3.get(0).getPostName());
                }
                List<PositionDesc> positionDescList4 = positionDescMap.get(item.getCurrentNode());
                if (CollUtil.isNotEmpty(positionDescList4)){
                    item.setCurrentNodeDesc(positionDescList4.get(0).getPostName());
                }
                // 一审、二审、退单处理人
                List<EpmpendingTurnover> currentList = turnoverMap.get(item.getDocumentNumber());
                if (currentList != null) {
                    for (EpmpendingTurnover turnover : currentList) {
                        if (turnover.getIsFoc() && item.getPushTimes().equals(turnover.getPushTimes()) && StringUtils.isNotEmpty(turnover.getBussNodeId())) {
                            switch (turnover.getBussNodeId()) {
                                case "1":
                                    item.setInstanceFirstApprover(getNameByCode(turnover.getApprover()));
                                    break;
                                case "2":
                                    item.setInstanceSecondApprover(getNameByCode(turnover.getApprover()));
                                    break;
                                case "3":
                                    item.setInstanceBackApprover(getNameByCode(turnover.getApprover()));
                                    break;
                            }
                        }
                    }
                }
            }
            return list;
        }
        else{
            return ListUtil.empty();
        }
    }

    @ApiOperation("根据单据号和推送伦次获取单据")
    @GetMapping("/{documentNumber}/{pushTimes}")
    public R getByDocumentNumberPushTimes(@PathVariable("documentNumber") String documentNumber, @PathVariable("pushTimes") Integer pushTimes)
    {
        return R.ok(epmpendingService.getByDocumentNumber(documentNumber, pushTimes));
    }

    @ApiOperation("根据单据号获取瑕疵单据")
    @GetMapping("/flaw/{documentNumber}")
    public R getByDocumentNumberFlaw(@PathVariable("documentNumber") String documentNumber)
    {
        return R.ok(epmpendingService.getByDocumentNumberFlaw(documentNumber));
    }

    @ApiOperation("获取单据生成时间")
    @GetMapping("/time/{documentNumber}/{pushTimes}")
    public R getTime(@PathVariable("documentNumber") String documentNumber,@PathVariable("pushTimes") Integer pushTimes){
        String time =epmpendingMapper.getTime(documentNumber,pushTimes);
        return  R.ok(time);
    }

    @ApiOperation("获取原始附件下载链接")
    @GetMapping("/origin/{documentNumber}/{pushTimes}")
    public R getOriginFileByDocumentNumber(@PathVariable("documentNumber") String documentNumber, @PathVariable("pushTimes") Integer pushTimes)
    {
        return R.ok(epmpendingService.getOriginFileByDocumentNumber(documentNumber, pushTimes));
    }


    @RequiresPermissions("work:epmpending:export")
    @FopLog(title = "作业任务池", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Epmpending epmpending)
    {
        long count = epmpendingService.selectEpmpendingCount(epmpending);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        List<Epmpending> list = epmpendingService.selectEpmpendingList(epmpending);
        ExcelUtil<Epmpending> util = new ExcelUtil<Epmpending>(Epmpending.class);
        util.exportExcel(response, list, "任务池数据");
    }
    /**
     * 查询任务池列表(不分轮次）
     */
    @GetMapping("/listturnover")
    public TableDataInfo listturnover(EpmpendingTurn epmpendingTurn) {
        //废弃分页功能
//        startPage();
        if (CollectionUtil.isNotEmpty(epmpendingTurn.getTaskDateRange())) {
            epmpendingTurn.setTaskDateStart(epmpendingTurn.getTaskDateRange().getFirst());
            epmpendingTurn.setTaskDateEnd(epmpendingTurn.getTaskDateRange().getLast());
        }
        List<EpmpendingTurn> list = epmpendingService.selectEpmpendingListTurn(epmpendingTurn);
        return getDataTable(list);
    }
    @RequiresPermissions("work:epmpendingturn:export")
    @PostMapping("/exportTurn")
    public void exportTurn(HttpServletResponse response,@ModelAttribute EpmpendingTurn epmpendingTurn)
    {
        long count = epmpendingService.selectEpmpendingListTurnoverCount(epmpendingTurn);
        if (count > WorkCommonConstants.MAX_EXPORT_ROW_COUNT) {
            throw new ServiceException(StringUtils.format("导出数据不能超过{}条，请缩小查询范围！", WorkCommonConstants.MAX_EXPORT_ROW_COUNT));
        }
        if (CollectionUtil.isNotEmpty(epmpendingTurn.getTaskDateRange())) {
            epmpendingTurn.setTaskDateStart(epmpendingTurn.getTaskDateRange().getFirst());
            epmpendingTurn.setTaskDateEnd(epmpendingTurn.getTaskDateRange().getLast());
        }
        List<EpmpendingTurn> list = epmpendingService.selectEpmpendingListTurn(epmpendingTurn);
        ExcelUtil<EpmpendingTurn> util = new ExcelUtil<EpmpendingTurn>(EpmpendingTurn.class);
        util.exportExcel(response, list, "任务池数据");
    }

    /**
     * 跳转监控平台导出
     * @author kongjie
     */
    @FopLog(title = "作业监控任务池", businessType = BusinessType.EXPORT)
    @PostMapping("/exportWork")
    public void exportWork(HttpServletResponse response, String param1,String param2,String param3,String param4,String param5,String param6)
    {
        List<Epmpending> list =  convertEpmList(epmpendingService.getDAtas(param1,param2,param3,param4,param5,param6));
        ExcelUtil<Epmpending> util = new ExcelUtil<Epmpending>(Epmpending.class);
        util.exportExcel(response, list, "作业监控任务池数据");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(epmpendingService.selectEpmpendingById(id));
    }

    @ApiOperation("新增一条记录")
    @RequiresPermissions("work:epmpending:add")
    @FopLog(title = "作业任务池", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Epmpending epmpending)
    {
        return toAjax(epmpendingService.insertEpmpending(epmpending));
    }

    @ApiOperation("修改一条记录")
    @RequiresPermissions("work:epmpending:edit")
    @FopLog(title = "作业任务池", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Epmpending epmpending) {
        boolean b = false;
        String msg = null;
        try {
            b = epmpendingService.updateEpmpending(epmpending);
            if (b) {
                msg = "修改成功";
            } else {
                msg = "修改失败, 原因：并发限制";
            }
            return toAjax(b, msg);
        } catch (Exception e) {
            b = false;
            msg = e.getMessage();
            return toAjax(b, msg);
        }
    }

    /**
     * 删除任务池
     */
    @RequiresPermissions("work:epmpending:remove")
    @FopLog(title = "作业任务池", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(epmpendingService.deleteEpmpendingByIds(ids));
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<Epmpending> util = new ExcelUtil<>(Epmpending.class);
        util.importTemplateExcel(response, "任务池数据模板");
    }

    /**
     * 导入任务池
     */
    @FopLog(title = "作业任务池", businessType = BusinessType.IMPORT)
    @RequiresPermissions("work:epmpending:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<Epmpending> util = new ExcelUtil<>(Epmpending.class);
        List<Epmpending> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = epmpendingService.importEpmpending(dataList, updateSupport, operName);
        return success(message);
    }

    /**
     * 处理通知审核逻辑（可能推CVM2，也可能不推）
     * @param epmpendingList
     * @return
     */
    private String auditConfirm(List<Epmpending> epmpendingList) {
        log.info("### 进入方法：auditConfirm");
        WorkJsonLog focLog;
        String documentNumber = null;
        Integer pushTimes = null;
        String epmId=null;
        try {
            for (Epmpending epmpending : epmpendingList) {
                documentNumber = epmpending.getDocumentNumber();
                pushTimes = epmpending.getPushTimes();
                epmId=epmpending.getId();
                // 该单据走cvm2 调用异步推送
                if ((epmpending.getIsCvm2() != null) && epmpending.getIsCvm2().equals(1L)) {
                    return auditConfirmService.auditCvm2(epmpending);
                }
                // 该单据不走cvm2 转人工处理
                else {
                    // 对于没有走智能审核的，把其flag强制置为“2”
                    LambdaUpdateWrapper<Epmpending> epmpendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                    epmpendingLambdaUpdateWrapper
                            .eq(Epmpending::getDocumentNumber, documentNumber)
                            .eq(Epmpending::getPushTimes, pushTimes)
                            .set(Epmpending::getBillFlag, "2");
                    boolean b = epmpendingService.update(null, epmpendingLambdaUpdateWrapper);

                    if (b) {
                        log.info(String.format("[%s,%s]更新成功：不走智能审核，将其flag强制置为2", documentNumber, pushTimes));
                    } else {
                        log.error(String.format("[%s,%s]更新失败：不走智能审核，将其flag强制置为2", documentNumber, pushTimes));
                    }
                    // 保存接口4的json日志
                    focLog = new WorkJsonLog();
                    focLog.setJsonType("4");
                    focLog.setDocumentNumber(documentNumber);
                    focLog.setPushTimes(pushTimes);
                    focLog.setIsSuccess(true);
                    focLog.setJsonResultText("单据不走CVM2智能审核，自动转人工处理");
                    workLogService.saveJsonLog(focLog);
                    //立马执行分单
                    try {
                        String splitResult = documenSpilitService.doSplit(epmId);
                        log.info("### 分单执行完成，分单结果：\n" + splitResult);
                    } catch (Exception e) {
                        log.error("### 分单执行失败，异常原因：", e);
                    }
                    return "通知审核成功";
                }
            }
            return null;
        } catch (Exception e) {
            String erorMsg = String.format("单据[%s]通知审核出现异常，%s", documentNumber, e.getMessage());
            log.error(erorMsg);
            // 保存接口4的json日志
            focLog = new WorkJsonLog();
            focLog.setJsonType("4");
            focLog.setDocumentNumber(documentNumber);
            focLog.setPushTimes(pushTimes);
            focLog.setIsSuccess(false);
            focLog.setJsonResultText(erorMsg);
            workLogService.saveJsonLog(focLog);
            return erorMsg;
        }
    }

    /**
     * 手动通知智能审核（批量）
     * @author kongjie
     */
    @FopLog(title = "作业任务池-手动通知智能审核（批量）", businessType = BusinessType.UPDATE)
    @PostMapping("/auditConfirm")
    public R doAudit(){
        try {
            // 查询bill_flag为0、1的单据，批量通知审核
            List<Epmpending> auditList = epmpendingService.getAuditList();
            for (Epmpending epmpending : auditList) {
                List<Epmpending> dataList = new ArrayList<>();
                dataList.add(epmpending);
                this.auditConfirm(dataList);
            }
            return R.ok(null,"所有单据通知审核成功");
        }catch (Exception e){
            return R.fail(e.getMessage());
        }
    }

    /**
     * 手动通知智能审核 （单个）
     * @author kongjie
     */
    @FopLog(title = "作业任务池-手动通知智能审核（单个）", businessType = BusinessType.UPDATE)
    @PostMapping("/auditConfirmSingle/{epmpendingId}")
    public R doAuditSingle(@PathVariable("epmpendingId") String epmpendingId){
        try {
            // 查询出被通知的单子
            Epmpending epmpending = epmpendingService.selectEpmpendingById(epmpendingId);
            List<Epmpending> epmpendingList = new ArrayList<>();
            epmpendingList.add(epmpending);
            this.auditConfirm(epmpendingList);
            return R.ok("单据"+epmpending.getDocumentNumber()+"通知审核成功");
        }catch (Exception e){
            return R.fail(e.getMessage());
        }
    }

    /**
     * EPM传输单据给FOC (接口10，外部epm2.0 http调用）
     * @author KongJie
     */
    @Transactional
    @FopLog(title = "作业任务池-单据流入FOC", businessType = BusinessType.UPDATE)
    @PostMapping("/epm")
    public AjaxResult invokeByEpm(@RequestBody JSONArray jsonArray) {
        // 保存接口10的json日志
        WorkJsonLog focLog = new WorkJsonLog();
        focLog.setJsonType("10");
        focLog.setJsonInText(JSON.toJSONString(jsonArray));
        List<String> documentNumberList = new ArrayList<>();
        String documentNumber = null;
        Integer pushTimes = null;
        boolean isExists = false;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
            List<Epmpending> epmpendingList = new ArrayList<>();
            //解析json
            if (jsonArray != null) {
                Epmpending epmpending = new Epmpending();
                for (int i = 0; i < jsonArray.size(); i++) {
                    //每个jsonObject
                    JSONObject res = jsonArray.getJSONObject(i);
                    epmpending = new Epmpending();
                    if (!StringUtils.isEmpty(res.getString("source"))) {
                        epmpending.setSource(res.getString("source"));
                    }
                    if (!StringUtils.isEmpty(res.getString("documentNumber"))) {
                        epmpending.setDocumentNumber(res.getString("documentNumber"));
                        documentNumberList.add(res.getString("documentNumber"));
                        documentNumber = res.getString("documentNumber");
                        focLog.setDocumentNumber(documentNumber);
                    }
                    if (!StringUtils.isEmpty(res.getString("preFormNo"))) {
                        epmpending.setPreFormNo(res.getString("preFormNo"));
                    }
                    if (!StringUtils.isEmpty(res.getString("level"))) {
                        epmpending.setDocumentLevel(Integer.valueOf(res.getString("level")));
                    }
                    if (!StringUtils.isEmpty(res.getString("document_risk"))) {
                        epmpending.setDocumentRisk(res.getString("document_risk"));
                    }
                    if (res.getString("pushTimes") != null) {
                        epmpending.setPushTimes(res.getInteger("pushTimes"));
                        pushTimes = res.getInteger("pushTimes");
                        focLog.setPushTimes(pushTimes);
                    }
                    // 如果有重复的单据，则跳出循环
                    if(epmpendingService.isDocumentExists(documentNumber, pushTimes)){
                        isExists = true;
                        break;
                    }
                    if (!StringUtils.isEmpty(res.getString("processType"))) {
                        epmpending.setProcessType(res.getString("processType"));
                    }
                    if (!StringUtils.isEmpty(res.getString("processType_desc"))) {
                        epmpending.setPeocessTypeDesc(res.getString("processType_desc"));
                    }
                    if (!StringUtils.isEmpty(res.getString("businesstype"))) {
                        epmpending.setBusinessType(res.getString("businesstype"));
                    }
                    if (!StringUtils.isEmpty(res.getString("businesstype_desc"))) {
                        epmpending.setBusinessTypeDesc(res.getString("businesstype_desc"));
                    }
                    if (!StringUtils.isEmpty(res.getString("compayid"))) {
                        epmpending.setCompanyCode(res.getString("compayid"));
                    }
                    if (!StringUtils.isEmpty(res.getString("compayDesc"))) {
                        epmpending.setCompanyDesc(res.getString("compayDesc"));
                    }
                    if (!StringUtils.isEmpty(res.getString("groupname"))) {
                        epmpending.setGroupName(res.getString("groupname"));
                    }
                    if (!StringUtils.isEmpty(res.getString("cost_Type"))) {
                        epmpending.setCostType(res.getString("cost_Type"));
                    }
                    if (!StringUtils.isEmpty(res.getString("cost_type_desc"))) {
                        epmpending.setCostTypeDesc(res.getString("cost_type_desc"));
                    }
                    if (!StringUtils.isEmpty(res.getString("reason"))) {
                        epmpending.setReason(res.getString("reason"));
                    }
                    if (!StringUtils.isEmpty(res.getString("applicant"))) {
                        epmpending.setApplicant(res.getString("applicant"));
                    }
                    if (!StringUtils.isEmpty(res.getString("applicantDesc"))) {
                        epmpending.setApplicantDesc(res.getString("applicantDesc"));
                    }
                    if (!StringUtils.isEmpty(res.getString("submitter"))) {
                        epmpending.setSubmitter(res.getString("submitter"));
                    }
                    if (!StringUtils.isEmpty(res.getString("submitterDesc"))) {
                        epmpending.setSubmitterDesc(res.getString("submitterDesc"));
                    }
                    if (!StringUtils.isEmpty(res.getString("applicant_level"))) {
                        Long applicantLevel = Long.valueOf(res.getString("applicant_level"));
                        epmpending.setApplicantLevel(applicantLevel);
                    }
                    if (res.getBoolean("is_cvm1") != null) {
                        if (res.getBoolean("is_cvm1")) {
                            epmpending.setIsCvm1(1L);
                        } else {
                            epmpending.setIsCvm1(0L);
                        }
                    }
                    if (res.getBoolean("is_cvm2") != null) {
                        if (res.getBoolean("is_cvm2")) {
                            epmpending.setIsCvm2(1L);
                        } else {
                            epmpending.setIsCvm2(0L);
                        }
                    }
                    if (!StringUtils.isEmpty(res.getString("result_cvm1"))) {
                        String resultCvm1 = null;
                        if("1001".equals(res.getString("result_cvm1"))){
                            resultCvm1 = "通过";
                        } else if ("1002".equals(res.getString("result_cvm1"))) {
                            resultCvm1 = "不通过";
                        } else{
                            resultCvm1 = res.getString("result_cvm1");
                        }
                        epmpending.setResultCvm1(resultCvm1);
                    }
                    if (res.getDate("applydate") != null) {
                        epmpending.setApplyDate(res.getDate("applydate"));
                    }
                    if (!StringUtils.isEmpty(res.getString("taskname"))) {
                        epmpending.setTaskName(res.getString("taskname"));
                    }
                    if (!StringUtils.isEmpty(res.getString("payee"))) {
                        epmpending.setPayee(res.getString("payee"));
                    }
                    if (!StringUtils.isEmpty(res.getString("totalamout"))) {
                        epmpending.setTotalAmout(new BigDecimal(res.getString("totalamout")));
                    }
                    if (!StringUtils.isEmpty(res.getString("clientname"))) {
                        epmpending.setClientName(res.getString("clientname"));
                    }
                    if (!StringUtils.isEmpty(res.getString("businessdept"))) {
                        epmpending.setBusinessDept(res.getString("businessdept"));
                    }
                    if (res.getBoolean("isResubmit")!=null) {
                        epmpending.setIsResubmit(res.getBoolean("isResubmit"));
                    }
                    if (res.getBoolean("isEpmTaskPool")!=null) {
                        epmpending.setIsEpmTaskPool(res.getBoolean("isEpmTaskPool"));
                    }
                    if (!StringUtils.isEmpty(res.getString("levelActualScore"))) {
                        epmpending.setLevelActualScore(new BigDecimal(res.getString("levelActualScore")));
                    }
                    JSONArray  attachInfoList =res.getJSONArray("attachInfo");
                    if(attachInfoList !=null){
                        List<EpmpendingEpmInfo> epmpendingEpmInfoList =new ArrayList<>();
                        for (int j=0; j< attachInfoList.size();j++ ){
                            JSONObject attachInfo =attachInfoList.getJSONObject(j);
                            EpmpendingEpmInfo epmpendingEpmInfo =new EpmpendingEpmInfo();
                            if (!StringUtils.isEmpty(res.getString("documentNumber"))) {
                                epmpendingEpmInfo.setDocumentNumber(res.getString("documentNumber"));
                            }
                            if (!StringUtils.isEmpty(attachInfo.getString("originAttachmentUrl"))) {
                                epmpendingEpmInfo.setOriginAttachmentUrl(attachInfo.getString("originAttachmentUrl"));
                            }
                            if (!StringUtils.isEmpty(attachInfo.getString("originAttachmentName"))) {
                                epmpendingEpmInfo.setOriginAttachmentName(attachInfo.getString("originAttachmentName"));
                            }
                            if (!StringUtils.isEmpty(attachInfo.getString("originAttachmentCreateAt"))) {
                                epmpendingEpmInfo.setOriginAttachmentCreateAt(sdf.parse(attachInfo.getString("originAttachmentCreateAt")));
                            }
                            if (!StringUtils.isEmpty(attachInfo.getString("originAttachmentCreateBy"))) {
                                epmpendingEpmInfo.setOriginAttachmentCreateBy(attachInfo.getString("originAttachmentCreateBy"));
                            }
                            if (!StringUtils.isEmpty(attachInfo.getString("originAttachmentCreateByTxt"))) {
                                epmpendingEpmInfo.setOriginAttachmentCreateByTxt(attachInfo.getString("originAttachmentCreateByTxt"));
                            }
                            epmpendingEpmInfo.setPushTimes(pushTimes);
                            epmpendingEpmInfoList.add(epmpendingEpmInfo);
                        }
                        epmpendingEpmFileService.saveBatch(epmpendingEpmInfoList);
                    }
                    //存储合同信息
                    JSONArray  contractInfoList =res.getJSONArray("contractInfo");
                    if(contractInfoList !=null){
                        List<EpmpendingContractInfo> epmpendingContractInfoList =new ArrayList<>();
                        for (int j=0; j< contractInfoList.size();j++ ){
                            JSONObject contractInfo =contractInfoList.getJSONObject(j);
                            EpmpendingContractInfo epmpendingContractInfo =new EpmpendingContractInfo();
                            if (!StringUtils.isEmpty(res.getString("documentNumber"))) {
                                epmpendingContractInfo.setDocumentNumber(res.getString("documentNumber"));
                            }
                            if (!StringUtils.isEmpty(contractInfo.getString("originContractCode"))) {
                                epmpendingContractInfo.setOriginContractCode(contractInfo.getString("originContractCode"));
                            }
                            if (!StringUtils.isEmpty(contractInfo.getString("originContractUrl"))) {
                                epmpendingContractInfo.setOriginContractUrl(contractInfo.getString("originContractUrl"));
                            }
                            epmpendingContractInfo.setPushTimes(Long.valueOf(pushTimes));
                            // 检查数据库中是否已经存在相同的数据
                            boolean exists = epmpendingContractInfoService.isContractInfoExists(epmpendingContractInfo);
                            if (!exists) {
                                epmpendingContractInfoList.add(epmpendingContractInfo);
                            }
                        }
                        epmpendingContractInfoService.saveBatch(epmpendingContractInfoList);
                    }

                    // 原始附件下载地址列表
                    JSONArray originImageUrlList = res.getJSONArray("originImageUrl");
                    if (originImageUrlList != null) {
                        // 避免[null]情况出现
                        JSONArray imageUrlList = new JSONArray();
                        for (Object item : originImageUrlList) {
                            if (item!=null){
                                imageUrlList.add(item);
                            }
                        }
//                        if (!imageUrlList.isEmpty()) {
                        epmpending.setOriginImageUrl(imageUrlList.toString());
//                        }
                    }

                    //规则ID(与量相关)
                    if (!StringUtils.isEmpty(res.getString("activity_rule_id"))) {
                        epmpending.setActivityRuleId(res.getString("activity_rule_id"));
                    }

                    //营销活动主题编码(与量相关)
                    if (!StringUtils.isEmpty(res.getString("activity_plan_code"))) {
                        epmpending.setActivityPlanCode(res.getString("activity_plan_code"));
                    }

                    //规则状态(与量相关)
                    if (!StringUtils.isEmpty(res.getString("activity_status"))) {
                        epmpending.setActivityStatus(res.getString("activity_status"));
                    }

                    //规则类型(与量相关)
                    if (!StringUtils.isEmpty(res.getString("activity_type"))) {
                        epmpending.setActivityType(res.getString("activity_type"));
                    }

                    //规则类型(与量相关)
                    if (!StringUtils.isEmpty(res.getString("activity_source"))) {
                        epmpending.setActivitySource(res.getString("activity_source"));
                    }

                    //到达任务池时间
//                    epmpending.setTaskDate(new Date());
                    //装入List
                    epmpendingList.add(epmpending);
                    //处理turnover列表（批量保存epmpending_turnover表中）
                    JSONArray turnoverList = res.getJSONArray("turnover");
                    if (turnoverList != null) {
                        List<EpmpendingTurnover> epmpendingTurnoverList = new ArrayList<>();
                        for (int j = 0; j < turnoverList.size(); j++) {
                            JSONObject turnover = turnoverList.getJSONObject(j);
                            EpmpendingTurnover epmpendingTurnover = new EpmpendingTurnover();
                            if (!StringUtils.isEmpty(res.getString("documentNumber"))) {
                                epmpendingTurnover.setDocumentNumber(res.getString("documentNumber"));
                            }
                            if (!StringUtils.isEmpty(turnover.getString("bussNodeName"))) {
                                epmpendingTurnover.setBussNodeName(turnover.getString("bussNodeName"));
                            }
                            if (!StringUtils.isEmpty(turnover.getString("approver"))) {
                                epmpendingTurnover.setApprover(turnover.getString("approver"));
                            }
                            if (!StringUtils.isEmpty(turnover.getString("approver_desc"))) {
                                epmpendingTurnover.setApproverDesc(turnover.getString("approver_desc"));
                            }
                            if (!StringUtils.isEmpty(turnover.getString("authorizer"))) {
                                epmpendingTurnover.setAuthorizer(turnover.getString("authorizer"));
                            }
                            if (!StringUtils.isEmpty(turnover.getString("approveRes"))) {
                                epmpendingTurnover.setApproveRes(turnover.getString("approveRes"));
                            }
                            if (!StringUtils.isEmpty(turnover.getString("approveComment"))) {
                                epmpendingTurnover.setApproveComment(turnover.getString("approveComment"));
                            }
                            // 任务创建时间
                            if (!StringUtils.isEmpty(turnover.getString("tasktime"))) {
                                epmpendingTurnover.setTaskDate(sdf.parse(turnover.getString("tasktime")));
                            }
                            if (!StringUtils.isEmpty(turnover.getString("approvetime"))) {
                                epmpendingTurnover.setApproveTime(sdf.parse(turnover.getString("approvetime")));
                            }
                            epmpendingTurnover.setSourceSystem("EPM");
                            epmpendingTurnover.setPushTimes(pushTimes);
                            epmpendingTurnoverList.add(epmpendingTurnover);
                        }
                        //批量保存turnover
                        epmpendingTurnoverService.saveBatch(epmpendingTurnoverList);
                    }
                }
            }

            if (!isExists){
                // 若不存在该单据，则执行保存
                epmpendingService.saveBatch(epmpendingList);
                // turnover表中插入"共享任务池"记录（开始）
                String currentUsrCode = focUserService.getCurrentUsrCode();
                String crrentUsrCodeStr = StringUtils.isNotEmpty(currentUsrCode) ? currentUsrCode : TurnoverConstants.FOC_SYSTEM;
                FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(currentUsrCode, SecurityConstants.INNER).getData();
                String currentUserName=null;
                if(sysUser!=null){
                    String currentUser=sysUser.getNickName();
                    currentUserName= StringUtils.isNotEmpty(currentUser) ? currentUser:TurnoverConstants.FOC_SYSTEM;
                }else{
                    currentUserName= TurnoverConstants.FOC_SYSTEM;
                }
                epmpendingTurnoverService.saveOrUpdateTurnoverNode(
                        epmpendingList.getFirst() != null ? epmpendingList.getFirst().getId() : null,
                        documentNumber,
                        pushTimes,
                        TurnoverConstants.NODE_EPMPENDING,
                        null,
                        null,
                        crrentUsrCodeStr,
                        crrentUsrCodeStr,
                        crrentUsrCodeStr,
                        crrentUsrCodeStr,
                        currentUserName,
                        null,
                        new Date(),
                        null,
                        crrentUsrCodeStr,
                        crrentUsrCodeStr,
                        null,
                        null,
                        true,
                        epmpendingList.getFirst() != null ? epmpendingList.getFirst().getSource() : null,
                        true
                );
                // 通知cvm审核(接口4)
                this.auditConfirm(epmpendingList);
            }
            AjaxResult result = new AjaxResult(HttpStatus.SUCCESS, "接收成功", null, true);
            focLog.setJsonOutText(JSON.toJSONString(result));
            focLog.setIsSuccess(true);
            if (!isExists) {
                focLog.setJsonResultText("接收成功");
            } else{
                focLog.setJsonResultText("epm重复推送单据");
            }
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

    /**
     * EPM调用接口 (接口10, 内部feign调用)
     * @author KongJie
     */
    @Transactional
    @FopLog(title = "作业任务池-单据流入FOC(feign)", businessType = BusinessType.UPDATE)
    @PostMapping("/epm30")
    public AjaxResult invokeByEpmFeign(@RequestBody @Validated List<FormData> epmFormList) {
        // 保存接口10的json日志
        WorkJsonLog focLog = new WorkJsonLog();
        focLog.setJsonType("10");
        focLog.setJsonInText(JSON.toJSONString(epmFormList));
        List<String> documentNumberList = new ArrayList<>();
        String documentNumber = null;
        Integer pushTimes = null;
        boolean isExists = false;
        try {
            List<Epmpending> epmpendingList = new ArrayList<>();
            //解析json
            if (epmFormList != null) {
                for (FormData epmForm : epmFormList) {
                    Epmpending epmpending = new Epmpending();
                    epmpending.setSource(epmForm.getSource());
                    epmpending.setDocumentNumber(epmForm.getDocumentNumber());
                    documentNumberList.add(epmForm.getDocumentNumber());
                    documentNumber = epmForm.getDocumentNumber();
                    focLog.setDocumentNumber(documentNumber);
                    if (!StringUtils.isEmpty(epmForm.getLevel())) {
                        epmpending.setDocumentLevel(Integer.valueOf(epmForm.getLevel()));
                    }
                    epmpending.setDocumentRisk(epmForm.getDocumentRisk());
                    epmpending.setPushTimes(epmForm.getPushTimes());
                    pushTimes = epmForm.getPushTimes();
                    focLog.setPushTimes(pushTimes);
                    // 如果有重复的单据，则跳出循环
                    if (Boolean.TRUE.equals(epmpendingService.isDocumentExists(documentNumber, pushTimes))) {
                        isExists = true;
                        break;
                    }
                    epmpending.setProcessType(epmForm.getProcessType());
                    epmpending.setPeocessTypeDesc(epmForm.getProcesstypeDesc());
                    epmpending.setBusinessType(epmForm.getBusinessType());
                    epmpending.setBusinessTypeDesc(epmForm.getBusinessTypeDesc());
                    epmpending.setCompanyCode(epmForm.getCompanyId());
                    epmpending.setCompanyDesc(epmForm.getCompanyDesc());
                    epmpending.setClient(epmForm.getClient());
                    epmpending.setClientName(epmForm.getClientName());
                    epmpending.setGroupName(epmForm.getGroupName());
                    epmpending.setSellOrg(epmForm.getSellOrg());
                    epmpending.setSellOrgName(epmForm.getSellOrgName());
                    epmpending.setSystemCode(epmForm.getSystemCode());
                    epmpending.setSystemName(epmForm.getSystemName());
                    epmpending.setBusinessDept(epmForm.getBusinessDept());
                    epmpending.setBusinessDeptName(epmForm.getBusinessDeptName());
                    epmpending.setInvoiceMethod(epmForm.getInvoiceMethod());
                    epmpending.setInvoiceMethodTxt(epmForm.getInvoiceMethodTxt());
                    epmpending.setSerLineCode(epmForm.getSerLineCode());
                    epmpending.setCostType(epmForm.getCostType());
                    epmpending.setCostTypeDesc(epmForm.getCostTypeDesc());
                    epmpending.setReason(epmForm.getReason());
                    epmpending.setApplicant(epmForm.getApplicant());
                    epmpending.setApplicantDesc(epmForm.getApplicantDesc());
                    epmpending.setSubmitter(epmForm.getSubmitter());
                    epmpending.setSubmitterDesc(epmForm.getSubmitterDesc());
                    if (!StringUtils.isEmpty(epmForm.getApplicantLevel())) {
                        Long applicantLevel = Long.valueOf(epmForm.getApplicantLevel());
                        epmpending.setApplicantLevel(applicantLevel);
                    }
                    if ("Y".equals(epmForm.getIsCvm1())) {
                        epmpending.setIsCvm1(1L);
                    } else if("N".equals(epmForm.getIsCvm1())){
                        epmpending.setIsCvm1(0L);
                    } else {
                        epmpending.setIsCvm1(null);
                    }
                    if ("Y".equals(epmForm.getIsCvm2())) {
                        epmpending.setIsCvm2(1L);
                    } else if("N".equals(epmForm.getIsCvm2())){
                        epmpending.setIsCvm2(0L);
                    } else {
                        epmpending.setIsCvm2(null);
                    }
                    String resultCvm1 = null;
                    if("1001".equals(epmForm.getResultCvm1())){
                        resultCvm1 = "通过";
                    } else if ("1002".equals(epmForm.getResultCvm1())) {
                        resultCvm1 = "不通过";
                    } else{
                        resultCvm1 = "";
                    }
                    epmpending.setResultCvm1(resultCvm1);
                    epmpending.setApplyDate(epmForm.getApplyDate());
                    epmpending.setTaskName(epmForm.getTaskName());
                    epmpending.setPayee(epmForm.getPayee());
                    epmpending.setTotalAmout(epmForm.getTotalAmount());
                    epmpending.setClientName(epmForm.getClientName());
                    epmpending.setBusinessDept(epmForm.getBusinessDept());
                    if (epmForm.getIsResubmit()!=null) {
                        epmpending.setIsResubmit(epmForm.getIsResubmit());
                    }
                    if (epmForm.getIsEpmTaskPool()!=null) {
                        epmpending.setIsEpmTaskPool(epmForm.getIsEpmTaskPool());
                    }
                    if (epmForm.getDocumentBatchNo()!=null) {
                        epmpending.setDocumentBatchNo(epmForm.getDocumentBatchNo());
                    }
                    // 原始附件下载地址列表
                    List<String> originAttachmentUrlList = epmForm.getOriginAttachmentUrl();
                    if (originAttachmentUrlList != null) {
                        // 避免[null]情况出现
                        List<String> attachmentUrlList = new ArrayList<>();
                        for (String item : originAttachmentUrlList) {
                            if (item!=null){
                                attachmentUrlList.add(item);
                            }
                        }
                        epmpending.setOriginAttachmentUrl(originAttachmentUrlList.toString());
                    }
                    // 原始附件下载地址列表
                    List<String> originImageUrlList = epmForm.getOriginImageUrl();
                    if (originImageUrlList != null) {
                        // 避免[null]情况出现
                        List<String> imageUrlList = new ArrayList<>();
                        for (String item : originImageUrlList) {
                            if (item!=null){
                                imageUrlList.add(item);
                            }
                        }
                        epmpending.setOriginImageUrl(imageUrlList.toString());
                    }
                    //到达任务池时间
//                    epmpending.setTaskDate(new Date());
                    // fssc3新增字段
                    epmpending.setFormId(epmForm.getFormId());
                    epmpending.setTaskNodeId(epmForm.getTaskNodeId());
                    //fssc3新增开票字段
                    if (epmForm.getInvoiceRequire()!=null) {
                        epmpending.setInvoiceRequire(epmForm.getInvoiceRequire());
                    }
                    if (epmForm.getInvoiceProcParam()!=null) {
                        epmpending.setInvoiceProcParam(epmForm.getInvoiceProcParam());
                    }
                    if (epmForm.getCustomerBizOrderCategory()!=null) {
                        epmpending.setCustomerBizOrderCategory(epmForm.getCustomerBizOrderCategory());
                    }
                        //装入List
                    epmpendingList.add(epmpending);
                    //处理turnover列表
                    List<FormData.TurnoverDTO> turnoverList = epmForm.getTurnOver();
                    if (turnoverList != null) {
                        List<EpmpendingTurnover> epmpendingTurnoverList = new ArrayList<>();
                        for (FormData.TurnoverDTO turnover : turnoverList) {
                            EpmpendingTurnover epmpendingTurnover = new EpmpendingTurnover();
                            epmpendingTurnover.setDocumentNumber(documentNumber);
                            epmpendingTurnover.setBussNodeName(turnover.getBussNodeName());
                            epmpendingTurnover.setApprover(turnover.getApprover());
                            epmpendingTurnover.setApproverDesc(turnover.getApproverDesc());
                            epmpendingTurnover.setAuthorizer(turnover.getAuthorizer());
                            epmpendingTurnover.setApproveRes(turnover.getApproveRes());
                            epmpendingTurnover.setApproveComment(turnover.getApproveComment());
                            // 任务创建时间
                            epmpendingTurnover.setTaskDate(turnover.getTaskTime());
                            epmpendingTurnover.setApproveTime(turnover.getApproveTime());
                            epmpendingTurnover.setSourceSystem("EPM");
                            epmpendingTurnover.setPushTimes(pushTimes);
                            epmpendingTurnoverList.add(epmpendingTurnover);
                        }
                        //批量保存turnover
                        epmpendingTurnoverService.saveBatch(epmpendingTurnoverList);
                    }
                }
            }
            // 单据正常插入
            if (!isExists){
                // 若不存在该单据，则执行保存
                epmpendingService.saveBatch(epmpendingList);
                // turnover表中插入"共享任务池"记录（开始）
                String currentUsrCode = focUserService.getCurrentUsrCode();
                String currentUsrCodeStr = StringUtils.isNotEmpty(currentUsrCode) ? currentUsrCode : TurnoverConstants.FOC_SYSTEM;
                FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(currentUsrCode, SecurityConstants.INNER).getData();
                String currentUserName=null;
                if(sysUser!=null){
                    String currentUser=sysUser.getNickName();
                    currentUserName= StringUtils.isNotEmpty(currentUser) ? currentUser:TurnoverConstants.FOC_SYSTEM;
                }else{
                    currentUserName= TurnoverConstants.FOC_SYSTEM;
                }
                epmpendingTurnoverService.saveOrUpdateTurnoverNode(
                        epmpendingList.getFirst() != null ? epmpendingList.getFirst().getId() : null,
                        documentNumber,
                        pushTimes,
                        TurnoverConstants.NODE_EPMPENDING,
                        null,
                        null,
                        currentUsrCodeStr,
                        currentUsrCodeStr,
                        currentUsrCodeStr,
                        currentUsrCodeStr,
                        currentUserName,
                        null,
                        new Date(),
                        null,
                        currentUsrCodeStr,
                        currentUsrCodeStr,
                        null,
                        null,
                        true,
                        epmpendingList.getFirst() != null ? epmpendingList.getFirst().getSource() : null,
                        true
                );
                // 通知cvm审核(接口4)
                this.auditConfirm(epmpendingList);
            }
            focLog.setJsonOutText(JSON.toJSONString(new AjaxResult(HttpStatus.SUCCESS, "接收成功", null, true)));
            focLog.setIsSuccess(true);
            if (!isExists) {
                focLog.setJsonResultText("接收成功");
            } else{
                focLog.setJsonResultText("epm重复推送单据");
            }
            workLogService.saveJsonLog(focLog);
            return new AjaxResult(HttpStatus.SUCCESS, "接收成功", null, true);
        } catch (Exception e) {
            e.printStackTrace();
            //catch中手动回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            AjaxResult result = new AjaxResult(HttpStatus.ERROR, String.format("接受失败,原因：%s", e.getMessage()), null, false);
            focLog.setJsonOutText(result.toString());
            focLog.setIsSuccess(false);
            focLog.setJsonResultText(String.format("接受失败,原因：%s", e.getMessage()));
            workLogService.saveJsonLog(focLog);
            return result;
        }
    }

    /**
     * 获取单点登录到epm查看单据详情的url
     * @author kongjie
     */
    @GetMapping("/documentEpmUrl/{documentNumber}/{pushTimes}/{isApproval}")
    public R<String> getdocumentEpmUrl(@PathVariable("documentNumber") String documentNumber,
                                       @PathVariable("pushTimes") Integer pushTimes,
                                       @PathVariable("isApproval") String isApproval){
        String sso_ticket;
        // 根据documentNumber查询单据对应的流程类型
        Epmpending epmpending = epmpendingService.getByDocumentNumber(documentNumber, pushTimes);
        if(epmpending!=null) {
            String procType = epmpending.getProcessType();
            // aes128生成sso_ticket
            // 域账号 + 时间戳
            String ticketContent = SecurityContextHolder.getUserName() + "@@" + DateUtils.parseDateToStr("yyyyMMddHHmmss", new Date());
            String encryptKey = epmEncryptKey;
            try {
                sso_ticket = EncryptUtils.aesEncryptToBytes(ticketContent, encryptKey);
                String ssoUrl = String.format("%s?sso_ticket=%s&businessId=%s&procType=%s&isApprove=%s", documentSsoUrl, sso_ticket, documentNumber, procType, isApproval);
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
     * 获取单点登录到与量规则平台
     * @author shijunyi
     */
    @GetMapping("/documentEreUrl/{documentNumber}/{pushTimes}/{isApproval}")
    public R<String> getdocumentEreUrl(@PathVariable("documentNumber") String documentNumber,
                                       @PathVariable("pushTimes") Integer pushTimes,
                                       @PathVariable("isApproval") String isApproval){
        // 根据documentNumber查询单据对应的流程类型
        Epmpending epmpending = epmpendingService.getByDocumentNumber(documentNumber, pushTimes);
        if(epmpending!=null) {
            String ruleId=epmpending.getActivityRuleId();
            String activityPlanCode=epmpending.getActivityPlanCode();
            String systemName=SecurityContextHolder.getUserName();
            FopSysUser user = remoteFopSystemService.getUserByUsername(systemName, SecurityConstants.INNER).getData();
            String nickName=user.getNickName();
            try {
                String userCode= AesUtil.encrypt(systemName);
                String encodedDataCode = URLEncoder.encode(userCode, "UTF-8");
                encodedDataCode = encodedDataCode.replace("+", "%2B");
                String userName =AesUtil.encrypt(nickName);
                String encodedDataName = URLEncoder.encode(userName, "UTF-8");
                encodedDataName = encodedDataName.replace("+", "%2B");
                String ssoUrl = String.format("%s?epmTrackingNumber=%s&ruleId=%s&activityPlanCode=%s&userCode=%s&userName=%s&type=%s", ereSsoUrl, documentNumber, ruleId, activityPlanCode,encodedDataCode,encodedDataName, isApproval);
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
     * 获取单点登录到EPM查看会计凭证的url
     * @author kongjie
     */
    @GetMapping("/accTreatEpmUrl/{documentNumber}")
    public R<String> getAccTreatEpmUrl(@PathVariable("documentNumber") String documentNumber){
        String sso_ticket;
        if(StringUtils.isNotEmpty(documentNumber)) {
            // aes128生成sso_ticket
            // 域账号 + 时间戳
            String ticketContent = SecurityContextHolder.getUserName() + "@@" + DateUtils.parseDateToStr("yyyyMMddHHmmss", new Date());
            String encryptKey = epmEncryptKey;
            try {
                sso_ticket = EncryptUtils.aesEncryptToBytes(ticketContent, encryptKey);
                String ssoUrl = String.format("%s?entry=Y&vuid=%s&sso_ticket=%s", voucherSsoUrl, documentNumber, sso_ticket);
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
     * 获取单点登录到cvm1的url
     * @author kongjie
     */
    @GetMapping("/cvm1ResultUrl/{documentNumber}/{pushTimes}")
    public R<String> getCvm1ResultUrl(@PathVariable("documentNumber") String documentNumber,
                                      @PathVariable("pushTimes") Integer pushTimes) {
        if (StringUtils.isNotEmpty(documentNumber)) {
            // 根据documentNumber获取其source
            Epmpending epmpending = epmpendingService.getByDocumentNumber(documentNumber,pushTimes);
            if (epmpending == null){
                return R.fail("此单据不存在");
            } else if (StringUtils.isEmpty(epmpending.getSource())) {
                return R.fail("此单据来源系统字段为空");
            }
            String source = epmpending.getSource();
            String adAccount = SecurityContextHolder.getUserName();
            String isEdit = "1";
            String tmpSignStr = String.format("adAccount=%s&documentNumber=%s&isEdit=%s&source=%s&secret=%s", adAccount, documentNumber, isEdit, source, cvm1Secret);
            String signStr = SecureUtil.md5(tmpSignStr).toUpperCase();
            return R.ok(String.format("%s?adAccount=%s&documentNumber=%s&isEdit=%s&source=%s&sign=%s", cvm1ResultUrl, adAccount, documentNumber, isEdit, source, signStr));
        }else{
            return R.fail("请传输正确的单据号");
        }
    }

    //获取合同url
    @GetMapping("/ContractUrl")
    public R<String> getContactUrl(@RequestParam("url") String url) {
        String sso_ticket;
        if (StringUtils.isNotEmpty(url)) {
            String ticketContent = SecurityContextHolder.getUserName() + "@@" + DateUtils.parseDateToStr("yyyyMMddHHmmss", new Date());
            String encryptKey = epmEncryptKey;
            try {
                sso_ticket = EncryptUtils.aesEncryptToBytes(ticketContent, encryptKey);
                String contactUrl = String.format("%s&sso_ticket=%s", url, sso_ticket);
                // 拼接url并返回
                return R.ok(contactUrl);
            } catch (Exception e) {
                // 拼接url并返回
                return R.fail("aes128生成失败");
            }
        } else {
            return R.fail("合同未拿到url");
        }
    }
    /**
     * 获取单点登录到EPM查看报表挂载的url
     * @author kongjie
     */
    @GetMapping("/getPowebiUrl/{reportNo}")
    public R<String> getPowebiUrl(@PathVariable("reportNo") String reportNo){
        String sso_ticket;
        // aes128生成sso_ticket
        // 域账号 + 时间戳
        String ticketContent = SecurityContextHolder.getUserName() + "@@" + DateUtils.parseDateToStr("yyyyMMddHHmmss", new Date());
        String encryptKey = epmEncryptKey;
        try {
            sso_ticket = EncryptUtils.aesEncryptToBytes(ticketContent, encryptKey);
            String ssoUrl;
            if(reportNo.equals("FSSC-OM-034") || reportNo.equals("FSSC-OM-035")){
                 ssoUrl = String.format("%s?reportNo=%s&filterPaneEnabled=N&sso_ticket=%s", powerbiSsoUrl,reportNo,sso_ticket);
            }else{
                 ssoUrl = String.format("%s?reportNo=%s&sso_ticket=%s", powerbiSsoUrl,reportNo,sso_ticket);
            }
            // 拼接url并返回
            return R.ok(ssoUrl);
        } catch (Exception e) {
            // 拼接url并返回
            return R.fail("aes128生成失败");
        }
    }

    /**
     * cvm2审核界面校验点检查逻辑
     */
    private void isCheckpointAllPass(List<DocumentAuditResultExpenselineCheckpoint> checkpointList) throws Exception{
        boolean passFlag = true;
        DocumentAuditResultExpenselineCheckpoint errorItem = null;
        for (DocumentAuditResultExpenselineCheckpoint item : checkpointList) {
            if (item.getCheckResult() == null || item.getIsPass() == null){
                throw new RuntimeException("校验点状态异常，请联系管理员");
            }
            // 如果校验结果为通过 && isPass为通过，则不用检查
            if (Objects.equals(item.getCheckResult(), 1L) && Objects.equals(item.getIsPass(), 1L)){
                continue;
            }
            // 状态为驳回，退单大类、小类、意见必填
            if (Objects.equals(item.getIsPass(), 0L) &&
                    ( StringUtils.isEmpty(item.getBackBigType()) || StringUtils.isEmpty(item.getBackSmallType()) || StringUtils.isEmpty(item.getBackComm()) )
            ){
                passFlag = false;
                errorItem = item;
                break;
            }
            // 状态为通过，过单意见、业务规范意见二者必填其一
            else if(Objects.equals(item.getIsPass(), 1L) &&
                    StringUtils.isEmpty(item.getPassComm()) && StringUtils.isEmpty(item.getBusStanComm())
            ){
                passFlag = false;
                errorItem = item;
                break;
            }
        }
        if (!passFlag){
            throw new RuntimeException(String.format("校验点《%s》未通过检查，请重新填写", errorItem.getCheckPoint()));
        }
    }

    /**
     * 提交操作（走cvm2的）
     */
    @FopLog(title = "作业任务池-单据提交(自有审核界面)", businessType = BusinessType.UPDATE)
    @PostMapping("/commit/{documentNumber}/{pushTimes}")
    public AjaxResult commitCheckPoint(@RequestBody List<DocumentAuditResultExpenselineCheckpoint> checkpointList,
                                       @PathVariable("documentNumber") String documentNumber,
                                       @PathVariable("pushTimes") Integer pushTimes){
        // 分布式锁 根据单据号+轮次加锁（在数据库也是uk）
        String lockKey = documentNumber + "-" + pushTimes;
        RLock lock = redissonClient.getLock(lockKey);
        try{
            boolean acquired = lock.tryLock(LOCK_WAIT_TIME, LOCK_KEY_TIME, TimeUnit.SECONDS);

            // 获取到锁了
            if (acquired) {
                // 将校验点记录存到checkpoint turnover表中
                checkpointTurnoverService.saveCheckpointTurnover(checkpointList, documentNumber, pushTimes);
                checkpointService.updateBatchById(checkpointList);
                // 接下来使用的是全量校验点列表（从数据库再查一遍）
                checkpointList = checkpointService.listByDocumetNumber(documentNumber, pushTimes);
                // 检查校验点是否符合规范, 若不符合规范，直接throw exception
                isCheckpointAllPass(checkpointList);
                // 查询epmpending
                Epmpending epmpending = epmpendingService.getByDocumentNumber(documentNumber, pushTimes);
                // 查询epmpendingFlow
                EpmpendingFlow epmpendingFlow = epmpendingFlowService.getByDocumentNumber(documentNumber, pushTimes);
                // 判断当前用户是否是提交人
                boolean isCurrentUser = false;
                String currentUsrCode = focUserService.getCurrentUsrCode();
                if (StringUtils.isNotEmpty(currentUsrCode) && currentUsrCode.equals(epmpendingFlow.getOwnerId())){
                    isCurrentUser = true;
                }else if (StringUtils.isEmpty(currentUsrCode)){         // feign远程提交的场景，不校验
                    isCurrentUser = true;
                }

                // 此处判断为epmpending的bill_flag为4时才允许提交，防止短时间内重复提交多次
                if (isCurrentUser && ("4".equals(epmpending.getBillFlag()) || "8".equals(epmpending.getBillFlag()))) {
                    // 2.调用存储过程 GetAllProducts,处理提交逻辑
                    Map<String, Object> paramMap = new HashMap<>();
                    paramMap.put("documentNumber", documentNumber);
                    paramMap.put("pushTimes", pushTimes);
                    paramMap.put("ownerFlag", null);
                    paramMap.put("billFlag", null);
                    paramMap.put("remark", null);
                    // 调用提交存储过程+更新turnover
                    epmpendingService.doCommitProcedureV2(paramMap, checkpointList, epmpending, epmpendingFlow);
                    String returnBillFlag = (String) paramMap.get("billFlag");

                    // 单据流转结束，推送epm
                    if ("8".equals(returnBillFlag)) {
                        // 执行推送epm逻辑
                        R r = commitInterface(documentNumber, pushTimes, checkpointList, epmpending, epmpendingFlow, focUserService.getCurrentUsrCode());
                        if (r.getCode() == 500) {
                            throw new RuntimeException(r.getMsg());
                        }
                        // 推送成功，重置单据对应flow的备注和打开时间
                        resetFlowRemarkStartTime(documentNumber, pushTimes);
                    }
                    // 单据没有结束
                    else{
                        // 重置单据对应flow的备注和打开时间
                        resetFlowRemarkStartTime(documentNumber, pushTimes);
                        checkpointService.resetCheckpointComments(documentNumber, pushTimes);
                    }
                    return AjaxResult.success("提交成功");
                }
                else {
                    if (!isCurrentUser){
                        return AjaxResult.error("单据已被转办，不可提交");
                    }
                    else {
                        return AjaxResult.error("单据已提交，请勿重复提交");
                    }
                }
            }
            else{
//                log.info(userName+"没有获取到锁:"+lockKey+","+System.currentTimeMillis());
                String errorMsg = String.format("分布式锁报错：\"%s\"单据正在被其他业务操作占用，请稍后重试", documentNumber);
                log.error(errorMsg);
                throw new RuntimeException(String.format("系统繁忙，请稍后重试[%s]", documentNumber));
            }
        }catch(Exception e){
            return AjaxResult.error(e.getMessage());
        }
        finally {
            //释放锁
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 提交审批结果（嵌入式界面）
     * @author kongjie
     */
    @FopLog(title = "作业任务池-单据提交(内嵌审核界面)", businessType = BusinessType.UPDATE)
    @PostMapping("/commit/v1/{documentNumber}/{pushTimes}")
    public AjaxResult commitCheckPoint(@RequestBody CommitVO commitVO,
                                       @PathVariable("documentNumber") String documentNumber,
                                       @PathVariable("pushTimes") Integer pushTimes) {
        String userName = SecurityContextHolder.getUserName();
        // 根据documentNumber查询单据对应的source
        EpmpendingFlow epmpendingFlow = epmpendingFlowService.getByDocumentNumber(documentNumber, pushTimes);
        Epmpending epmpending = epmpendingService.getByDocumentNumber(documentNumber, pushTimes);
        // 分布式锁 根据单据号+轮次加锁（在数据库也是uk）
        String lockKey = documentNumber + "-" + pushTimes;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean acquired = lock.tryLock(LOCK_WAIT_TIME, LOCK_KEY_TIME, TimeUnit.SECONDS);
            // 获取到锁了
            if (acquired) {
                // 判断当前用户是否是提交人
                boolean isCurrentUser = false;
                // 获取当前用户的usercode
                String currentUsrCode = focUserService.getCurrentUsrCode();
                if (StringUtils.isNotEmpty(currentUsrCode) && currentUsrCode.equals(epmpendingFlow.getOwnerId())){
                    isCurrentUser = true;
                }else if (StringUtils.isEmpty(currentUsrCode)){     // feign远程提交的场景，不校验
                    isCurrentUser = true;
                }
                // 此处判断为epmpending的bill_flag为4时才允许提交，防止短时间内重复提交多次
                if (isCurrentUser && ("4".equals(epmpending.getBillFlag()) || "8".equals(epmpending.getBillFlag()))) {
                    // 是否通过
                    Boolean resultFlag = commitVO.getIsPass();
                    // 审批意见
                    String approveComment = commitVO.getOpinion();
                    // 扣分项列表
                    List<ApprovalScore> scoreList = commitVO.getScoreList();
                    // approveResult
                    String approveResult = resultFlag ? "Y" : "N";

                    // v1版本：造一条checkpoint记录插入表中（先删除历史记录，防止重复checkpoint）
                    LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointWrapper = new LambdaQueryWrapper<>();
                    checkpointWrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                            .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes);
                    checkpointService.remove(checkpointWrapper);
                    List<DocumentAuditResultExpenselineCheckpoint> checkpointV1List = new ArrayList<>();
                    // 驳回
                    if ("N".equals(approveResult)) {
                        // 驳回时扣分列表不得为空，为空时返回错误
                        if (CollUtil.isEmpty(scoreList)){
                            throw new RuntimeException("问题项不可为空");
                        }
                        for (ApprovalScore score : scoreList) {
                            DocumentAuditResultExpenselineCheckpoint checkpointV1 = new DocumentAuditResultExpenselineCheckpoint();
                            checkpointV1.setDocumentId(documentNumber);
                            checkpointV1.setPushTimes(epmpending.getPushTimes());
                            checkpointV1.setIsPass(0L);
                            checkpointV1.setApprovalOpinionCode(score.getApprovalOpinionCode());
                            checkpointV1.setBackBigType(score.getApprovalOpinionClass());
                            checkpointV1.setBackSmallType(score.getApprovalOpinionSubclass());
                            checkpointV1.setBackComm(approveComment);
                            checkpointV1.setButtonStatus(1L);
                            checkpointV1List.add(checkpointV1);
                        }
                    }
                    // 通过
                    else {
                        DocumentAuditResultExpenselineCheckpoint checkpointV1 = new DocumentAuditResultExpenselineCheckpoint();
                        checkpointV1.setDocumentId(documentNumber);
                        checkpointV1.setPushTimes(epmpending.getPushTimes());
                        checkpointV1.setIsPass(1L);
                        checkpointV1.setPassComm(approveComment);
                        checkpointV1.setButtonStatus(1L);
                        checkpointV1List.add(checkpointV1);
                    }
                    // 将checkpointV1List插入checkpoint表中
                    checkpointService.saveBatch(checkpointV1List);
                    // 将记录存到checkpoint turnover表中
                    checkpointTurnoverService.saveCheckpointTurnover(checkpointV1List, documentNumber, pushTimes);

                    // 执行提交操作的存储过程
                    Map<String, Object> paramMap = new HashMap<>();
                    paramMap.put("documentNumber", documentNumber);
                    paramMap.put("pushTimes", epmpending.getPushTimes());
                    paramMap.put("ownerFlag", null);
                    paramMap.put("billFlag", null);
                    paramMap.put("remark", null);
                    // 调用提交存储过程+更新turnover
                    epmpendingService.doCommitProcedureV1(paramMap, epmpending, epmpendingFlow, approveResult, approveComment);
                    String returnBillFlag = (String) paramMap.get("billFlag");

                    // 当commit存储过程返回结果为8时，推送epm
                    if ("8".equals(returnBillFlag)) {
                        // 执行推送epm逻辑
                        R r = commitInterface(documentNumber, pushTimes, null, epmpending, epmpendingFlow, focUserService.getCurrentUsrCode());
                        if (r.getCode() == 500) {
                            throw new RuntimeException(r.getMsg());
                        }
                        // 推送成功，重置单据对应flow的备注和打开时间
                        resetFlowRemarkStartTime(documentNumber, pushTimes);
                    }
                    // 单据流转未结束，不推送EPM
                    else{
                        // 重置单据对应flow的备注和打开时间
                        resetFlowRemarkStartTime(documentNumber, pushTimes);
                    }
                    return AjaxResult.success("提交成功");
                }
                else {
                    if (!isCurrentUser){
                        return AjaxResult.error("单据已被转办，不可提交");
                    }
                    else {
                        return AjaxResult.error("单据已提交，请勿重复提交");
                    }
                }
            }
            else{
//                log.info(userName+"没有获取到锁:"+lockKey+","+System.currentTimeMillis());
                String errorMsg = String.format("分布式锁提示：\"%s\"单据正在被其他业务操作占用，请稍后重试", documentNumber);
                log.error(errorMsg);
                throw new RuntimeException(String.format("系统繁忙，请稍后重试[%s]", documentNumber));
            }
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
        finally {
            //释放锁
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 提交审批结果（嵌入式界面）
     * @author kongjie
     */
    @FopLog(title = "作业任务池-单据提交(内嵌审核界面)，3.0新流程", businessType = BusinessType.UPDATE)
    @PostMapping("/commitNew/v1/{documentNumber}/{pushTimes}")
    public AjaxResult commitCheckPointNew(@RequestBody CommitVO commitVO,
                                       @PathVariable("documentNumber") String documentNumber,
                                       @PathVariable("pushTimes") Integer pushTimes) {
        String userName = SecurityContextHolder.getUserName();
        // 根据documentNumber查询单据对应的source
        EpmpendingFlow epmpendingFlow = epmpendingFlowService.getByDocumentNumber(documentNumber, pushTimes);
        Epmpending epmpending = epmpendingService.getByDocumentNumber(documentNumber, pushTimes);
        // 分布式锁 根据单据号+轮次加锁（在数据库也是uk）
        String lockKey = documentNumber + "-" + pushTimes;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean acquired = lock.tryLock(LOCK_WAIT_TIME, LOCK_KEY_TIME, TimeUnit.SECONDS);
            // 获取到锁了
            if (acquired) {
                // 判断当前用户是否是提交人
                boolean isCurrentUser = false;
                // 获取当前用户的usercode
                String currentUsrCode = focUserService.getCurrentUsrCode();
                if (StringUtils.isNotEmpty(currentUsrCode) && currentUsrCode.equals(epmpendingFlow.getOwnerId())){
                    isCurrentUser = true;
                }else if (StringUtils.isEmpty(currentUsrCode)){     // feign远程提交的场景，不校验
                    isCurrentUser = true;
                }
                // 此处判断为epmpending的bill_flag为4时才允许提交，防止短时间内重复提交多次
                if (isCurrentUser && ("4".equals(epmpending.getBillFlag()) || "8".equals(epmpending.getBillFlag()))) {
                    // 是否通过
                    Boolean resultFlag = commitVO.getIsPass();
                    // 审批意见
                    String approveComment = commitVO.getOpinion();
                    // 扣分项列表
                    List<ApprovalScore> scoreList = commitVO.getScoreList();
                    // approveResult
                    String approveResult = resultFlag ? "Y" : "N";

                    // v1版本：造一条checkpoint记录插入表中（先删除历史记录，防止重复checkpoint）
                    LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointWrapper = new LambdaQueryWrapper<>();
                    checkpointWrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                            .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes);
                    checkpointService.remove(checkpointWrapper);
                    List<DocumentAuditResultExpenselineCheckpoint> checkpointV1List = new ArrayList<>();
                    // 驳回
                    if ("N".equals(approveResult)) {
                            DocumentAuditResultExpenselineCheckpoint checkpointV1 = new DocumentAuditResultExpenselineCheckpoint();
                            checkpointV1.setDocumentId(documentNumber);
                            checkpointV1.setPushTimes(epmpending.getPushTimes());
                            checkpointV1.setIsPass(0L);
                            checkpointV1.setBackComm(approveComment);
                            checkpointV1.setButtonStatus(1L);
                            checkpointV1List.add(checkpointV1);
                    }
                    // 通过
                    else {
                        DocumentAuditResultExpenselineCheckpoint checkpointV1 = new DocumentAuditResultExpenselineCheckpoint();
                        checkpointV1.setDocumentId(documentNumber);
                        checkpointV1.setPushTimes(epmpending.getPushTimes());
                        checkpointV1.setIsPass(1L);
                        checkpointV1.setPassComm(approveComment);
                        checkpointV1.setButtonStatus(1L);
                        checkpointV1List.add(checkpointV1);
                    }
                    // 将checkpointV1List插入checkpoint表中
                    checkpointService.saveBatch(checkpointV1List);
                    // 将记录存到checkpoint turnover表中
                    checkpointTurnoverService.saveCheckpointTurnover(checkpointV1List, documentNumber, pushTimes);

                    // 执行提交操作的存储过程
                    Map<String, Object> paramMap = new HashMap<>();
                    paramMap.put("documentNumber", documentNumber);
                    paramMap.put("pushTimes", epmpending.getPushTimes());
                    paramMap.put("ownerFlag", null);
                    paramMap.put("billFlag", null);
                    paramMap.put("remark", null);
                    // 调用提交存储过程+更新turnover
                    epmpendingService.doCommitProcedureV1(paramMap, epmpending, epmpendingFlow, approveResult, approveComment);
                    String returnBillFlag = (String) paramMap.get("billFlag");

                    // 当commit存储过程返回结果为8时，推送epm
                    if ("8".equals(returnBillFlag)) {
                        // 执行推送epm逻辑
                        R r = commitInterface(documentNumber, pushTimes, null, epmpending, epmpendingFlow, focUserService.getCurrentUsrCode());
                        if (r.getCode() == 500) {
                            throw new RuntimeException(r.getMsg());
                        }
                        // 推送成功，重置单据对应flow的备注和打开时间
                        resetFlowRemarkStartTime(documentNumber, pushTimes);
                    }
                    // 单据流转未结束，不推送EPM
                    else{
                        // 重置单据对应flow的备注和打开时间
                        resetFlowRemarkStartTime(documentNumber, pushTimes);
                    }
                    return AjaxResult.success("提交成功");
                }
                else {
                    if (!isCurrentUser){
                        return AjaxResult.error("单据已被转办，不可提交");
                    }
                    else {
                        return AjaxResult.error("单据已提交，请勿重复提交");
                    }
                }
            }
            else{
//                log.info(userName+"没有获取到锁:"+lockKey+","+System.currentTimeMillis());
                String errorMsg = String.format("分布式锁提示：\"%s\"单据正在被其他业务操作占用，请稍后重试", documentNumber);
                log.error(errorMsg);
                throw new RuntimeException(String.format("系统繁忙，请稍后重试[%s]", documentNumber));
            }
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
        finally {
            //释放锁
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * FOC审核结果传给EPM(接口11)
     * @author kongjie
     */
    public R commitInterface(String documentNumber, Integer pushTimes, List<DocumentAuditResultExpenselineCheckpoint> checkpoints, Epmpending epmpendingRaw, EpmpendingFlow epmpendingFlowRaw, String userCodeRaw) {
        log.info("### 进入方法：commitInterface，单据号：{}，轮次：{}", documentNumber, pushTimes);
        // 补充1：前置幂等性校验（无锁阶段，快速阻断）
        boolean isSuccess = workJsonLogService.isSuccess(documentNumber, pushTimes);
        if (isSuccess) {
            log.warn("单据{}轮次{}推送EPM跳过：已推送成功，无需重复操作", documentNumber, pushTimes);
            return R.ok("审核结果已提交");
        }

        // 1. 构建全局唯一锁Key（单据号+轮次，覆盖接口和定时任务）
        String lockKey = documentNumber + "-" + pushTimes;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean acquired = lock.tryLock(5, 15, TimeUnit.SECONDS);
            if (!acquired) {
                log.error("单据{}轮次{}推送EPM失败：系统繁忙，当前单据正在处理", documentNumber, pushTimes);
                return R.fail("系统繁忙，请稍后重试");
            }

            // 3. 重复校验单据状态（防止锁等待期间状态变更）
            Epmpending epmpending;
            if (epmpendingRaw != null) {
                epmpending = epmpendingRaw;
            } else {
                epmpending = epmpendingService.getByDocumentNumber(documentNumber, pushTimes);
            }
            if (epmpending == null) {
                return R.fail("单据不存在");
            }
            // 定时任务场景：再次校验重试次数（防止并发更新后已达上限）
            if (epmpending.getCommitepmTryTimes() >= BillFlagConstants.MAX_TRY_TIMES_COMMIT_EPM) {
                log.warn("单据{}轮次{}推送EPM失败：已达最大重试次数", documentNumber, pushTimes);
                return R.fail("已达最大重试次数");
            }

            // 4. 执行原有推送逻辑
            List<DocumentAuditResultExpenselineCheckpoint> checkpointList = checkpoints != null ? checkpoints : checkpointService.listByDocumetNumber(documentNumber, pushTimes);
            commitFocResultToEpm(checkpointList, epmpending, userCodeRaw);
            log.info("单据{}轮次{}推送EPM成功", documentNumber, pushTimes);
            return R.ok("审核结果提交成功");

        } catch (Exception e) {
            log.error("单据{}轮次{}推送EPM失败：{}", documentNumber, pushTimes, e.getMessage(), e);
            return R.fail("提交失败 \n" + e.getMessage());
        } finally {
            // 5. 释放锁（确保锁最终释放）
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * FOC审核结果传给EPM(接口11)单个
     * @author kongjie
     */
    public R commitInterfaceSingle(String documentNumber, Integer pushTimes, List<DocumentAuditResultExpenselineCheckpoint> checkpoints, Epmpending epmpendingRaw, EpmpendingFlow epmpendingFlowRaw, String userCodeRaw) {
        log.info("### 进入方法：commitInterface，单据号：{}，轮次：{}", documentNumber, pushTimes);
        // 补充1：前置幂等性校验（无锁阶段，快速阻断）
        boolean isSuccess = workJsonLogService.isSuccess(documentNumber, pushTimes);
        if (isSuccess) {
            log.warn("单据{}轮次{}推送EPM跳过：已推送成功，无需重复操作", documentNumber, pushTimes);
            return R.ok("审核结果已提交");
        }

        // 1. 构建全局唯一锁Key（单据号+轮次，覆盖接口和定时任务）
        String lockKey = documentNumber + "-" + pushTimes;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean acquired = lock.tryLock(5, 15, TimeUnit.SECONDS);
            if (!acquired) {
                log.error("单据{}轮次{}推送EPM失败：系统繁忙，当前单据正在处理", documentNumber, pushTimes);
                return R.fail("系统繁忙，请稍后重试");
            }

            // 3. 重复校验单据状态（防止锁等待期间状态变更）
            Epmpending epmpending;
            if (epmpendingRaw != null) {
                epmpending = epmpendingRaw;
            } else {
                epmpending = epmpendingService.getByDocumentNumber(documentNumber, pushTimes);
            }
            if (epmpending == null) {
                return R.fail("单据不存在");
            }

            // 4. 执行原有推送逻辑
            List<DocumentAuditResultExpenselineCheckpoint> checkpointList = checkpoints != null ? checkpoints : checkpointService.listByDocumetNumber(documentNumber, pushTimes);
            commitFocResultToEpm(checkpointList, epmpending, userCodeRaw);
            log.info("单据{}轮次{}推送EPM成功", documentNumber, pushTimes);
            return R.ok("审核结果提交成功");

        } catch (Exception e) {
            log.error("单据{}轮次{}推送EPM失败：{}", documentNumber, pushTimes, e.getMessage(), e);
            return R.fail("提交失败 \n" + e.getMessage());
        } finally {
            // 5. 释放锁（确保锁最终释放）
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
    /**
     * 组合推送报文，并将报文推送EPM
     * @param commitList
     * @param epmpending
     * @param userCodeRaw
     * @throws Exception
     */
    public void commitFocResultToEpm(List<DocumentAuditResultExpenselineCheckpoint> commitList, Epmpending epmpending, String userCodeRaw) throws Exception{
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        String documentNumber = epmpending.getDocumentNumber();
        Integer pushTimes = epmpending.getPushTimes();
        log.info(String.format("### 进入 commitFocResultToEpm[单据号:%s,操作人:%s]", documentNumber, userCodeRaw));
        // 保存接口11的json日志
        WorkJsonLog focLog = new WorkJsonLog();
        focLog.setJsonType("11");
        // documentNumber从commitList任选一获取即可
        if (epmpending == null){
            throw new RuntimeException("FOC任务池不存在该单据!");
        }

        focLog.setDocumentNumber(documentNumber);
        focLog.setPushTimes(pushTimes);

        AuditResultCommitVO auditResultCommitVO = parseAuditResult(epmpending, commitList, userCodeRaw);
        String auditResultCommitVOString = JSON.toJSONString(auditResultCommitVO);
        // fssc3.0内部调用 source==FSSC3
        if (SystemIdConstants.FSSC3.equals(epmpending.getSource())){
            FocResultRequest focResultRequest = new FocResultRequest();
            focResultRequest.setDocumentNumber(documentNumber);
            focResultRequest.setPushTimes(pushTimes);
            focResultRequest.setSource(auditResultCommitVO.getSource());
            focResultRequest.setApproveResult(auditResultCommitVO.getApproveResult());
            focResultRequest.setOperator(auditResultCommitVO.getOperator());
            focResultRequest.setAction(auditResultCommitVO.getAction());
            focResultRequest.setComments(auditResultCommitVO.getComments());
            focResultRequest.setReAppr(auditResultCommitVO.getReAppr());
            focResultRequest.setIsPreviewVoucher(auditResultCommitVO.getIsPreviewVoucher());
            // 审批历史记录
            List<FocResultRequest.FocTaskRecord> taskRecordList = new ArrayList<>();
            for (TurnoverFoc turnoverFoc : auditResultCommitVO.getApprovers()) {
                FocResultRequest.FocTaskRecord taskRecord = new FocResultRequest.FocTaskRecord();
                if (StringUtils.isNotEmpty(turnoverFoc.getCreatedAt())){
                    taskRecord.setCreatedAt(sdf.parse(turnoverFoc.getCreatedAt()));
                }
                taskRecord.setCreatedBy(turnoverFoc.getCreatedBy());
                taskRecord.setCreatedByTxt(turnoverFoc.getCreatedByTxt());
                if (StringUtils.isNotEmpty(turnoverFoc.getCompletedAt())){
                    taskRecord.setCompletedAt(sdf.parse(turnoverFoc.getCompletedAt()));
                }
                taskRecord.setCompletedBy(turnoverFoc.getCompletedBy());
                taskRecord.setCompletedTxt(turnoverFoc.getCompletedTxt());
                taskRecord.setAction(turnoverFoc.getAction());
                taskRecord.setApproveResult(turnoverFoc.getApproveResult());
                taskRecord.setApproveComments(turnoverFoc.getApproveComments());
                taskRecord.setTaskType(turnoverFoc.getTaskType());
                taskRecord.setFsscType(turnoverFoc.getFsscType());
                // 用户的岗位
                taskRecord.setPostId("");
                taskRecordList.add(taskRecord);
            }
            focResultRequest.setApprovers(taskRecordList);
            R<Boolean> r = remoteFlowTaskService.notifyOaOuterNode(focResultRequest, SecurityConstants.INNER);
            focLog.setJsonOutText(JSON.toJSONString(focResultRequest));
            if (r != null && r.getData() != null) {
                if (Boolean.TRUE.equals(r.getData())) {
                    focLog.setJsonInText(JSON.toJSONString(r));
                    focLog.setIsSuccess(true);
                    focLog.setJsonResultText("推送EPM3.0成功");
                    // 推送epm成功，将单据状态置9
                    epmpendingService.updateFlagPendingFlow(documentNumber, epmpending.getPushTimes(), "9");
                    workLogService.saveJsonLog(focLog);
                    // 设置流出任务池时间
                    epmpendingService.updateApproveTime(documentNumber, pushTimes);

                    // turnover表中插入"共享任务池"记录（结束）
                    String currentUsrCode = focUserService.getCurrentUsrCode();
                    String currentUsrStr = StringUtils.isNotEmpty(currentUsrCode) ? currentUsrCode : TurnoverConstants.FOC_SYSTEM;
                    FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(currentUsrCode, SecurityConstants.INNER).getData();
                    String currentUserName=null;
                    if(sysUser!=null){
                        String currentUser=sysUser.getNickName();
                        currentUserName= StringUtils.isNotEmpty(currentUser) ? currentUser:TurnoverConstants.FOC_SYSTEM;
                    }else{
                        currentUserName= TurnoverConstants.FOC_SYSTEM;
                    }
                    epmpendingTurnoverService.saveOrUpdateTurnoverNode(
                            epmpending.getId(),
                            documentNumber,
                            pushTimes,
                            TurnoverConstants.NODE_EPMPENDING,
                            null,
                            null,
                            null,
                            null,
                            null,
                            currentUsrStr,
                            currentUserName,
                            null,
                            null,
                            new Date(),
                            null,
                            currentUsrStr,
                            null,
                            TurnoverConstants.TEXT_COMMIT_EPM,
                            true,
                            epmpending.getSource(),
                            true
                    );
                    //调用mq生成瑕疵
                    iEpmpendingService.asyncCreateFlawData(documentNumber, pushTimes,currentUsrStr,currentUserName);
                }
                else {
//                    boolean isSuccess = workJsonLogService.isSuccess(documentNumber, pushTimes);
//                    if (!isSuccess) {
//                        epmpendingTurnoverService.UpdateApproveTime(documentNumber, pushTimes);
//                    }
                    focLog.setJsonInText(JSON.toJSONString(r));
                    focLog.setIsSuccess(false);
                    focLog.setJsonResultText("推送EPM3.0失败，原因：R.getData()为false");
                    workLogService.saveJsonLog(focLog);
                    throw new RuntimeException("审核结果推送FSSC3.0失败");
                }
            } else {
//                boolean isSuccess = workJsonLogService.isSuccess(documentNumber, pushTimes);
//                if (!isSuccess) {
//                    epmpendingTurnoverService.UpdateApproveTime(documentNumber, pushTimes);
//                }
                focLog.setJsonInText(JSON.toJSONString(r));
                focLog.setIsSuccess(false);
                focLog.setJsonResultText("推送EPM3.0失败,原因：feign返回的R为null / R.getData()为null");
                workLogService.saveJsonLog(focLog);
                throw new RuntimeException("审核结果推送FSSC3.0失败");
            }
        }
        // epm2走http调用
        else {
            // epm的basic authorize
            String encodedPassword = EncryptUtils.byte2Base64((epmAuthUsername + ":" + epmAuthPassword).getBytes());
            Map header = new HashMap<>();
            header.put("Content-Type", "application/json;charset=UTF-8");
            header.put("Authorization", "Basic " + encodedPassword);
            String body = auditResultCommitVOString;
            focLog.setJsonOutText(body);
            // 发送接口11
            String resultStr = HttpMuleUtil.doPost(auditEpmUrl, body, header);
            focLog.setJsonInText(resultStr);
            // response
            JSONObject resultJson = JSONObject.parseObject(resultStr);
            Boolean isSucess = resultJson.getBoolean("isSucess");
            String msg = resultJson.getString("msg");
            Integer code = resultJson.getInteger("code");
            if (code.equals(200)) {
                if (isSucess) {
                    focLog.setIsSuccess(true);
                    focLog.setJsonResultText("推送FSSC2.0成功");
                    workLogService.saveJsonLog(focLog);
                    // 推送epm成功，将单据状态置9
                    epmpendingService.updateFlagPendingFlow(documentNumber, epmpending.getPushTimes(), "9");
                    // 设置流出任务池时间
                    epmpendingService.updateApproveTime(documentNumber, pushTimes);
                    // turnover表中插入"共享任务池"记录（结束）
                    String currentUsrCode = focUserService.getCurrentUsrCode();
                    String currentUsrStr = StringUtils.isNotEmpty(currentUsrCode) ? currentUsrCode : TurnoverConstants.FOC_SYSTEM;
                    FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(currentUsrCode, SecurityConstants.INNER).getData();
                    String currentUserName=null;
                    if(sysUser!=null){
                        String currentUser=sysUser.getNickName();
                        currentUserName= StringUtils.isNotEmpty(currentUser) ? currentUser:TurnoverConstants.FOC_SYSTEM;
                    }else{
                        currentUserName= TurnoverConstants.FOC_SYSTEM;
                    }
                    epmpendingTurnoverService.saveOrUpdateTurnoverNode(
                            epmpending.getId(),
                            documentNumber,
                            pushTimes,
                            TurnoverConstants.NODE_EPMPENDING,
                            null,
                            null,
                            null,
                            null,
                            null,
                            currentUsrStr,
                            currentUserName,
                            null,
                            null,
                            new Date(),
                            null,
                            currentUsrStr,
                            null,
                            TurnoverConstants.TEXT_COMMIT_EPM,
                            true,
                            epmpending.getSource(),
                            true
                    );
                    log.info("commitInterface："+"接口11发送成功");
                    //调用mq生成瑕疵
                    iEpmpendingService.asyncCreateFlawData(documentNumber, pushTimes,currentUsrStr,currentUserName);
                    return;
                } else {
//                    boolean isSuccess = workJsonLogService.isSuccess(documentNumber, pushTimes);
//                    if (!isSuccess) {
//                        epmpendingTurnoverService.UpdateApproveTime(documentNumber, pushTimes);
//                    }
                    focLog.setIsSuccess(false);
                    focLog.setJsonResultText("推送FSSC2.0失败，" + msg);
                    workLogService.saveJsonLog(focLog);
                    throw new RuntimeException("EPM接收失败，" + msg);
                }
            }
            else {
                //要去清空最后一个节点的approvetime
//                boolean isSuccess = workJsonLogService.isSuccess(documentNumber, pushTimes);
//                if (!isSuccess) {
//                    epmpendingTurnoverService.UpdateApproveTime(documentNumber, pushTimes);
//                }
                focLog.setIsSuccess(false);
                focLog.setJsonResultText("推送FSSC2.0失败，接口调用异常");
                workLogService.saveJsonLog(focLog);
                throw new RuntimeException("接口调用异常");
            }
        }
    }



    @Transactional
    @FopLog(title = "作业任务池-修改单据FLAG", businessType = BusinessType.UPDATE)
    @PostMapping("/bill-flag")
    public R configBillFlag(@RequestBody CommitBillVO commitBillVO){
        String pendingId = commitBillVO.getPendingId();
        String flowId = commitBillVO.getFlowId();
        String documentNumber = commitBillVO.getDocumentNumber();
        Integer pushTimes = commitBillVO.getPushTimes();
        String flowBillFlag = commitBillVO.getFlowBillFlag();
        String flowOwnerFlag = commitBillVO.getFlowOwnerFlag();
        String flowBussNodeId = commitBillVO.getFlowBussNodeId();
        String flowBussNodeName = commitBillVO.getFlowBussNodeName();
        String flowOwnerId = commitBillVO.getFlowOwnerId();
        String flowBillXcFlag = commitBillVO.getFlowBillXcFlag();
        String pendingBillFlag = commitBillVO.getPendingBillFlag();
        String pendingOwnerFlag = commitBillVO.getPendingOwnerFlag();
        String pendingBussNodeId = commitBillVO.getPendingBussNodeId();
        String pendingBussNodeName = commitBillVO.getPendingBussNodeName();
        String pendingOwnerId = commitBillVO.getPendingOwnerId();
        Integer pendingIsDeleted = commitBillVO.getPendingIsDeleted();
        Integer flowIsDeleted = commitBillVO.getFlowIsDeleted();

        // 处理pendingFlow
        if (StringUtils.isNotEmpty(flowId)){
            if(flowIsDeleted == 1){
                epmpendingFlowService.removeById(flowId);
            }
            else {
                EpmpendingFlow epmpendingFlow = new EpmpendingFlow();
                epmpendingFlow.setId(flowId);
                epmpendingFlow.setBillFlag(flowBillFlag);
                epmpendingFlow.setOwnerFlag(flowOwnerFlag);
                epmpendingFlow.setCurrentNodeId(flowBussNodeId);
                epmpendingFlow.setCurrentNode(flowBussNodeName);
                epmpendingFlow.setOwnerId(flowOwnerId);
                epmpendingFlow.setOwnerFlag(flowOwnerFlag);
                epmpendingFlow.setOwnerFlag(flowOwnerFlag);
                epmpendingFlow.setIsDeleted(flowIsDeleted);
                epmpendingFlow.setBillXcFlag(flowBillXcFlag);
                // 这里允许updateById
                epmpendingFlowService.updateById(epmpendingFlow);
            }
        }
        // 处理epmpending
        if (StringUtils.isNotEmpty(pendingId)){
            if (pendingIsDeleted == 1){
                epmpendingService.removeById(pendingId);
            }else {
                Epmpending epmpending = new Epmpending();
                epmpending.setId(pendingId);
                epmpending.setBillFlag(pendingBillFlag);
                epmpending.setOwnerFlag(pendingOwnerFlag);
                epmpending.setCurrentNodeId(pendingBussNodeId);
                epmpending.setCurrentNode(pendingBussNodeName);
                epmpending.setOwnerId(pendingOwnerId);
                epmpending.setIsDeleted(pendingIsDeleted);
                // 这里允许updateById
                epmpendingService.updateById(epmpending);
            }
        }
        return R.ok();
    }

    /**
     * 对指定单据执行一次分单（documentNumber，pushTimes）
     */
    public R splitDocumentNumber(String documentNumber, Integer pushTimes){
        try{
            documenSpilitService.doSplitByDocumentNumber(documentNumber, pushTimes);
            return R.ok("ok");
        }catch (Exception e){
            return R.fail(e);
        }
    }

    /**
     * 定时任务：处理需要被提交的单据
     * @author kongjie
     */
    public R handleCommitEpmJob() {
        try {
            StringBuffer stringBuffer = null;
            // bill_flag为8、且不需要人工审核的单据，才用定时任务
            List<Epmpending> epmpendingList = epmpendingService.getWaitCommitList();
            stringBuffer = new StringBuffer();
            for (Epmpending epmpending : epmpendingList) {
                // 如果不超过最大尝试次数，才可以进行下面逻辑
                if (epmpending.getCommitepmTryTimes() < BillFlagConstants.MAX_TRY_TIMES_COMMIT_EPM){
                    R r = commitInterface(epmpending.getDocumentNumber(), epmpending.getPushTimes(), null, null, null, null);
                    stringBuffer.append("[" + epmpending.getDocumentNumber() + "," + epmpending.getPushTimes() + "]被推送；\n");
                    LambdaUpdateWrapper<Epmpending> epmpendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                    epmpendingLambdaUpdateWrapper.eq(Epmpending::getId, epmpending.getId())
                            // CommitepmTryTimes加一并保存
                            .set(Epmpending::getCommitepmTryTimes, epmpending.getCommitepmTryTimes() + 1)
                            // 补充完成时间
                            .set(Epmpending::getApproveTime, new Date());
                    epmpendingService.update(null, epmpendingLambdaUpdateWrapper);
                }
            }
            return R.ok("本次被推送的单据列表：\n" + stringBuffer);
        }catch (Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return R.fail("handleCommitEpmJob 推送失败");
        }

    }

    /**
     * 手动触发定时任务：处理需要被提交的单据（不校验最大推送次数）
     * @author kongjie
     */
    @FopLog(title = "作业任务池-手动提交EPM", businessType = BusinessType.UPDATE)
    @GetMapping("/commitEpmJob")
    public R handleCommitEpmJobByHand() {
        StringBuffer stringBuffer = null;
        // bill_flag为8、且不需要人工审核的单据，才用定时任务
        List<Epmpending> epmpendingList = epmpendingService.getWaitCommitList();
        stringBuffer = new StringBuffer();
        for (Epmpending epmpending : epmpendingList) {
            R r = commitInterfaceSingle(epmpending.getDocumentNumber(), epmpending.getPushTimes(), null, null, null,
null);
            stringBuffer.append("[" + epmpending.getDocumentNumber() + "," + epmpending.getPushTimes() + "]被推送；\n");
        }
        return R.ok("本次被推送的单据列表：\n" + stringBuffer);
    }

    /**
     * 手动提交EPM （单个）
     * @author kongjie
     */
    @FopLog(title = "作业任务池-手动提交EPM（单个）", businessType = BusinessType.UPDATE)
    @PostMapping("/commitEpmSingle/{epmpendingId}")
    public R commitEpmSingle(@PathVariable("epmpendingId") String epmpendingId){
        try {
            StringBuffer stringBuffer = null;
            // 查询出被通知的单子
            Epmpending epmpending = epmpendingService.selectEpmpendingById(epmpendingId);
            List<Epmpending> epmpendingList = new ArrayList<>();
            epmpendingList.add(epmpending);
            stringBuffer = new StringBuffer();
            for (Epmpending epmpendingFor : epmpendingList) {
                R r = commitInterfaceSingle(epmpendingFor.getDocumentNumber(), epmpendingFor.getPushTimes(), null, null,
                 null, null);
                stringBuffer.append("[" + epmpendingFor.getDocumentNumber() + "," + epmpendingFor.getPushTimes() + "]被推送；\n");
            }
            return R.ok("本次被推送的单据列表：\n" + stringBuffer);
        }catch (Exception e){
            return R.fail(e.getMessage());
        }
    }

    /**
     * 定时任务：对单据池中bill_flag为2的单子执行分单操作
     * @author kongjie
     */
//    @FopLog(title = "作业任务池-手动分单", businessType = BusinessType.UPDATE)
    @GetMapping("/documentSplitJob")
    public R handleDocumentSplitJob() {
        StringBuffer stringBuffer = null;
        // 查询bill_flag为2的单据（表示待分单）
        LambdaQueryWrapper<Epmpending> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Epmpending::getBillFlag, 2);
        List<Epmpending> epmpendingList = epmpendingService.list(wrapper);
        stringBuffer = new StringBuffer();
        for (Epmpending epmpending : epmpendingList) {
            // 对该单执行分单
            R r = splitDocumentNumber(epmpending.getDocumentNumber(), epmpending.getPushTimes());
            stringBuffer.append("[" + epmpending.getDocumentNumber() + "," + epmpending.getPushTimes() + "]被执行分单；结果:"+r.getData()+"\n");
        }
        return R.ok("##1.全部分单成功，本次被分单的列表：\n" + stringBuffer);
    }

    /**
     * 处理通知审核失败(bill_flag==0/1)，重通知job
     * @author kongjie
     */
    public void handleAuditFailedDocumentsJob(){
        List<String> billFlagList = new ArrayList<>();
        billFlagList.add("0");
        billFlagList.add("1");
        // 找出状态为0的单子
        List<Epmpending> epmpendingList = epmpendingService.getDocumentsByFlagList(billFlagList);
        for (Epmpending epmpending : epmpendingList) {
            this.doAuditSingle(epmpending.getId());
        }
    }

    /**
     * 批量更新epmpending表的待办天数Job
     */
    public R updatePendingDayBatch() {
        // 查出billFlag为3、4、8的单子
        List<String> billFlagList = new ArrayList<>();
        billFlagList.add("3");
        billFlagList.add("4");
        billFlagList.add("8");
        List<Epmpending> epmpendingList = epmpendingService.getDocumentsByFlagList(billFlagList);
        for (Epmpending item : epmpendingList) {
            BigDecimal pendingDay = calendarService.getDateSubHoliday(item.getTaskDate(), DateUtils.getNowDate(), 1);

            LambdaUpdateWrapper<Epmpending> pendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            pendingLambdaUpdateWrapper.eq(Epmpending::getId, item.getId())
                    .set(Epmpending::getPendingDay, pendingDay);
            epmpendingService.update(pendingLambdaUpdateWrapper);
        }
        return R.ok("批量更新成功");
    }

    /**
     * 执行转单逻辑（批量转单）
     */
    @Transactional
    @FopLog(title = "作业任务池-转单", businessType = BusinessType.UPDATE)
    @PostMapping("/trans")
    public R handleTransDocument(@RequestBody DocumentTransVO documentTransVO){
        String userName = SecurityContextHolder.getUserName();
        List<Epmpending> transDocumentList = documentTransVO.getTransDocumentList();
        String userCode = documentTransVO.getUserCode();
        StringBuffer returnMsg = new StringBuffer();
        for (Epmpending item : transDocumentList) {
            String documentNumber = item.getDocumentNumber();
            Integer pushTimes = item.getPushTimes();
            // 分布式锁 根据单据号+轮次加锁（在数据库也是uk）
            String lockKey = documentNumber + "-" + pushTimes;
            RLock lock = redissonClient.getLock(lockKey);
            try {
                boolean acquired = lock.tryLock(LOCK_WAIT_TIME, LOCK_KEY_TIME, TimeUnit.SECONDS);
                // 获取到锁了
                if (acquired) {
                    Epmpending epmpending = epmpendingService.getByDocumentNumber(documentNumber, pushTimes);
                    String currentNodeId = epmpending.getCurrentNodeId();
                    // bill_flag==4，允许转单
                    if ("4".equals(epmpending.getBillFlag())) {
                        Map<String, Object> params = new HashMap<>();
                        params.put("documentNumber", documentNumber);
                        params.put("pushTimes", pushTimes);
                        params.put("userCode", userCode);
                        FopSysUser sysUser =remoteFopSystemService.getUserByUserCode(userCode,SecurityConstants.INNER).getData();
                        String ownerName = sysUser.getNickName();
                        params.put("owner_name", ownerName);
                        params.put("oper_name", focUserService.getCurrentUsrCode());
                        params.put("dispatchFlag", null);
                        params.put("errorMsg", null);
                        epmpendingService.handleTransDocument(params);
                        if ("1".equals(params.get("dispatchFlag"))) {
                            // 重置单据对应flow的备注和打开时间
                            resetFlowRemarkStartTime(documentNumber, pushTimes);
                            // 清空对应节点的所有校验点流转记录
                            checkpointTurnoverService.clearCheckpoitTurnoverNodeId(documentNumber, pushTimes, currentNodeId);
                            // 重置审批意见（实际操作：删除）
                            checkpointService.resetCheckpointComments(documentNumber, pushTimes);
                            returnMsg.append(epmpending.getDocumentNumber() + ": 转单成功\n");
                        } else {
                            returnMsg.append(epmpending.getDocumentNumber() + ": 转单失败，原因：" + (String) params.get("errorMsg") + "\n");
                        }
                    }
                    // bill_flag!=4，不允许转单
                    else {
                        returnMsg.append(epmpending.getDocumentNumber() + ": 转单失败，原因：该单据状态不为4，不可转单\n");
                    }
                }
                else {
//                    log.info(userName+"没有获取到锁:"+lockKey+","+System.currentTimeMillis());
                    String errorMsg = String.format("分布式锁提示：\"%s\"单据正在被其他业务操作占用，请稍后重试", documentNumber);
                    log.error(errorMsg);
                    returnMsg.append(documentNumber + ": 系统繁忙，请稍后重试");
                }
            }catch (Exception e){
                return R.fail(e.getMessage());
            }finally {
                //释放锁
                if (lock != null && lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        }
        return R.ok(returnMsg);
    }

    @Transactional
    @FopLog(title = "作业任务池-单据转人工", businessType = BusinessType.UPDATE)
    @PostMapping("/documentToManual/{epmpendingId}")
    public R documentToManual(@PathVariable("epmpendingId") String epmpendingId){
        Epmpending epmpending = epmpendingService.selectEpmpendingById(epmpendingId);
        LambdaUpdateWrapper<Epmpending> epmpendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        epmpendingLambdaUpdateWrapper.eq(Epmpending::getId, epmpendingId)
                .set(Epmpending::getBillFlag, "2")
                .set(Epmpending::getResultCvm2, "不通过");
        boolean b = epmpendingService.update(null, epmpendingLambdaUpdateWrapper);
        if (b) {
            return R.ok("操作成功：强制将单据转人工审核模式");
        }else{
            return R.fail("操作失败：强制将单据转人工审核模式，请重试");
        }
    }

    @ApiOperation("FSSC3.0远程提交单据")
    @FopLog(title = "作业任务池-FSSC3.0远程提交单据", businessType = BusinessType.UPDATE)
    @PostMapping("/remoteCommit")
    public AjaxResult remoteCommit(@RequestBody DocumentCommitVO documentCommitVO){
        String documentNumber = documentCommitVO.getDocumentNumber();
        Integer pushTimes = documentCommitVO.getPushTimes();
        Boolean isPass = documentCommitVO.getIsPass();
        String opinion = documentCommitVO.getOpinion();
        CommitVO commitVO = new CommitVO();
        commitVO.setIsPass(isPass);
        commitVO.setOpinion(opinion);
        return commitCheckPoint(commitVO, documentNumber, pushTimes);
    }


    @ApiOperation("EPM补数据推送（补数据MQ的生产者）")
    @FopLog(title = "EPM补数据推送（补数据MQ的生产者）", businessType = BusinessType.UPDATE)
    @PostMapping("/repush")
    public R repushDocumentResult(@RequestBody RepushDocumentVO repushDocumentVO){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date startDate = repushDocumentVO.getStartDate();
        Date endDate = repushDocumentVO.getEndDate();
        // 根据时间范围查询单据（限定billFlag是9的，已推送过EPM的）
        List<Epmpending> epmpendingList = epmpendingService.getEpmpendingListByTimeRange(startDate, endDate);
        List<Epmpending> pushList = new ArrayList<>();
        for (Epmpending item : epmpendingList) {
            // 一次推送列表大小限制 MAX_PUSH_NUMBER
            if (pushList.size() <= MAX_PUSH_NUMBER){
                pushList.add(item);
            }
            // 执行推送逻辑
            else {
                RabbitmqMessageEntity<List<Epmpending>> messageEntity = new RabbitmqMessageEntity<>();
                messageEntity.setMessageId(IdUtil.fastUUID());
                messageEntity.setTimestamp(DateUtil.now());
                messageEntity.setServiceName("EPM补数据推送");
                messageEntity.setServiceUri("/work/epmpending/repush");
                messageEntity.setSource(SystemIdConstants.FOC);
                // 推送单据列表
                messageEntity.setData(pushList);
                repushEpmProducer.sendRepushMq(messageEntity);
                pushList = new ArrayList<>();
                pushList.add(item);
                // 重试间隔
                try {
                    Thread.sleep(RETRY_INTERVAL * 1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException("重试间隔sleep出现异常，"+e);
                }
            }
        }
        // 最后剩余的pushList
        if (pushList.size() > 0){
            RabbitmqMessageEntity<List<Epmpending>> messageEntity = new RabbitmqMessageEntity<>();
            messageEntity.setMessageId(IdUtil.fastUUID());
            messageEntity.setTimestamp(DateUtil.now());
            messageEntity.setServiceName("EPM补数据推送");
            messageEntity.setServiceUri("/work/epmpending/repush");
            messageEntity.setSource(SystemIdConstants.FOC);
            // 推送单据列表
            messageEntity.setData(pushList);
            repushEpmProducer.sendRepushMq(messageEntity);
        }
        if (startDate!=null && endDate!=null) {
            return R.ok(sdf.format(startDate) + "-" + sdf.format(endDate) + "的单据审批结果重推EPM成功,影响单据数量:"+epmpendingList.size());
        }else{
            return R.ok("单据审批结果重推EPM成功");
        }
    }


    /**
     * EPM补数据推送（补数据MQ的消费者）
     * @author kongjie
     */
    public boolean repushFocResultToEpm(List<Epmpending> epmpendingList){
        try {
            log.info("### 进入方法：repushFocResultToEpm");
            // 保存接口11的json日志
            WorkJsonLog focLog = new WorkJsonLog();
            focLog.setJsonType("11-1");
            focLog.setDocumentNumber("单据批量推送");

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            List<AuditResultCommitVO> auditResultCommitVOList = new ArrayList<>();
            for (Epmpending epmpending : epmpendingList) {

                String documentNumber = epmpending.getDocumentNumber();
                Integer pushTimes = epmpending.getPushTimes();
                String userCodeRaw = epmpending.getOwnerId();
                // 根据单据号+轮次取出所有校验点
                List<DocumentAuditResultExpenselineCheckpoint> commitList = checkpointService.listByDocumetNumber(documentNumber, pushTimes);
                AuditResultCommitVO auditResultCommitVO = parseAuditResult(epmpending, commitList, userCodeRaw);
                auditResultCommitVOList.add(auditResultCommitVO);
            }
            String auditResultCommitVOString = JSON.toJSONString(auditResultCommitVOList);
            focLog.setJsonOutText(auditResultCommitVOString);

            // epm的basic authorize
            String encodedPassword = EncryptUtils.byte2Base64((epmAuthUsername + ":" + epmAuthPassword).getBytes());
            Map header = new HashMap<>();
            header.put("Content-Type", "application/json;charset=UTF-8");
            header.put("Authorization", "Basic " + encodedPassword);
            String body = auditResultCommitVOString;

            // 发送接口
            String resultStr = HttpMuleUtil.doPost(reReceivedUrl, body, header);
            // response
            JSONObject resultJson = JSONObject.parseObject(resultStr);
            Boolean isSucess = resultJson.getBoolean("isSucess");
            String msg = resultJson.getString("msg");
            Integer code = resultJson.getInteger("code");
            focLog.setJsonInText(JSON.toJSONString(resultJson));
            if (code.equals(200)) {
                if (isSucess) {
                    focLog.setIsSuccess(true);
                    focLog.setJsonResultText("补单接口推送成功");
                    workLogService.saveJsonLog(focLog);
                    log.info("### 方法执行成功[repushFocResultToEpm]");
                    return true;
                } else {
                    focLog.setIsSuccess(false);
                    focLog.setJsonResultText("补单接口推送存在失败");
                    workLogService.saveJsonLog(focLog);
                    log.error("### 方法执行失败[repushFocResultToEpm]：" + "补单接口推送存在失败");
                    return false;
                }
            } else {
                focLog.setIsSuccess(false);
                focLog.setJsonResultText("补单接口调用异常");
                workLogService.saveJsonLog(focLog);
                log.error("### 方法执行失败[repushFocResultToEpm]：" + "接口调用异常");
                return false;
            }
        }catch (Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * 申请人加急接口，一次增加2星
     */
    @Transactional
    @ApiOperation("申请人加急接口，一次增加2星")
    @PostMapping("/addLevel")
    public AjaxResult addDocumentLevel(@RequestBody EpmDocumentVO epmDocumentVO){
        WorkJsonLog focLog = new WorkJsonLog();
        try {
            log.info("### 进入方法：addDocumentLevel");
            focLog.setDocumentNumber(epmDocumentVO.getDocumentNumber());
            focLog.setPushTimes(epmDocumentVO.getPushTimes());
            focLog.setJsonType("12");
            focLog.setJsonInText(JSON.toJSONString(epmDocumentVO));

            // 更新pending表的level+2
            Epmpending epmpending = epmpendingService.getByDocumentNumber(epmDocumentVO.getDocumentNumber(), epmDocumentVO.getPushTimes());
            if(ObjectUtil.isNotNull(epmpending)){
                // level+2
                LambdaUpdateWrapper<Epmpending> epmpendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                epmpendingLambdaUpdateWrapper.eq(Epmpending::getDocumentNumber, epmDocumentVO.getDocumentNumber())
                                .eq(Epmpending::getPushTimes, epmDocumentVO.getPushTimes())
                                        .set(Epmpending::getDocumentLevel, epmpending.getDocumentLevel() + 2);
                epmpendingService.update(null, epmpendingLambdaUpdateWrapper);
            }

            // 更新flow表的level+2
            EpmpendingFlow epmpendingFlow = epmpendingFlowService.getByDocumentNumber(epmDocumentVO.getDocumentNumber(), epmDocumentVO.getPushTimes());
            if(ObjectUtil.isNotNull(epmpendingFlow)){

                LambdaUpdateWrapper<EpmpendingFlow> flowLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                flowLambdaUpdateWrapper.eq(EpmpendingFlow::getDocumentNumber, epmDocumentVO.getDocumentNumber())
                        .eq(EpmpendingFlow::getPushTimes, epmDocumentVO.getPushTimes())
                        .set(EpmpendingFlow::getDocumentLevel, epmpendingFlow.getDocumentLevel() + 2);
                epmpendingFlowService.update(null, flowLambdaUpdateWrapper);
            }

            focLog.setJsonOutText(JSON.toJSONString(new AjaxResult(HttpStatus.SUCCESS, "加急成功", null, true)));
            focLog.setJsonResultText("加急成功");
            focLog.setIsSuccess(true);
            workLogService.saveJsonLog(focLog);
            return new AjaxResult(HttpStatus.SUCCESS, "加急成功", null, true);
        }catch(Exception e){
            focLog.setJsonOutText(JSON.toJSONString(new AjaxResult(HttpStatus.SUCCESS, "加急失败,请稍后重试加急", null, false)));
            focLog.setJsonResultText("加急失败，原因："+e.getMessage());
            focLog.setIsSuccess(false);
            workLogService.saveJsonLog(focLog);
            return new AjaxResult(HttpStatus.SUCCESS, "加急失败,请稍后重试加急", null, false);
        }
    }

    /**
     * 查询epmpending & flow两表状态不一致的数据，并同步
     */
    @FopLog(title = "作业任务池-异常状态单据同步", businessType = BusinessType.UPDATE)
    @PostMapping("/reUpdateFlag")
    public AjaxResult reUpdateFlagJob() {
        List<Epmpending> unSyncDocumentList = null;
        try {
            // 获取不同步的单据信息
            unSyncDocumentList = epmpendingService.getUnSyncDocuments();
            for (Epmpending item : unSyncDocumentList) {
                if (item != null) {
                    epmpendingService.reUpdateFlagCommit(item.getDocumentNumber(), item.getPushTimes());
                }
            }
            String jsonString = JSON.toJSONString(unSyncDocumentList);
            return success("同步成功，受影响单据：" + jsonString);
        } catch (Exception e) {
            String jsonString = JSON.toJSONString(unSyncDocumentList);
            return error("同步出现异常，未成功，捞取到的异常单据：" + jsonString);
        }

    }

    /**
     * 重置单据对应flow表的开始时间&备注
     * @param documentNumber
     * @param pushTimes
     */
    private void resetFlowRemarkStartTime(String documentNumber, Integer pushTimes){
        // 提交成功，将对应epmpendingFlow的start_time置为“-”，清空本单flow的备注
        LambdaUpdateWrapper<EpmpendingFlow> flowLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        flowLambdaUpdateWrapper.eq(EpmpendingFlow::getDocumentNumber, documentNumber)
                .eq(EpmpendingFlow::getPushTimes, pushTimes)
                .set(EpmpendingFlow::getRemark, "")
                .set(EpmpendingFlow::getStartTime, "-");
        epmpendingFlowService.update(null, flowLambdaUpdateWrapper);
    }

    /**
     * 组装生成提交EPM的结果对象
     */
    private AuditResultCommitVO parseAuditResult(Epmpending epmpending, List<DocumentAuditResultExpenselineCheckpoint> commitList, String userCodeRaw) throws Exception{
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        String documentNumber = epmpending.getDocumentNumber();
        Integer pushTimes = epmpending.getPushTimes();

        // 根据commitList处理出审核意见，该审批意见用于报文外围审批意见 and 最后一个节点的意见（防止意外情况发生）
        boolean resultFlag = true;
        Set<String> backSet = new HashSet<>();
        Set<String> passSet = new HashSet<>();
        for (DocumentAuditResultExpenselineCheckpoint item : commitList){
            // 有一笔驳回，即审核结果为驳回
            if(item.getIsPass()!=null && item.getIsPass().equals(0L)){
                resultFlag = false;
                // 退单意见
                if (item.getBackComm()!=null && StringUtils.isNotEmpty(item.getBackComm().trim())){
                    backSet.add(item.getBackComm().trim());
                }
                // 业务规范意见
                if (item.getBusStanComm()!=null && StringUtils.isNotEmpty(item.getBusStanComm().trim())){
                    backSet.add(item.getBusStanComm().trim());
                }
            }
            else{
                // 业务规范意见
                if (item.getBusStanComm()!=null && StringUtils.isNotEmpty(item.getBusStanComm().trim())){
                    passSet.add(item.getBusStanComm().trim());
                }
            }
        }
        // 退单：退单意见
        String backStr = String.join(";", backSet);
        // 过单：业务规范意见
        String passStr = String.join(";", passSet);
        String source = epmpending.getSource();
        // 审核结果（通过/驳回）
        String approveResult = resultFlag?"Y":"N";
        // 审批意见（该审批意见用于报文外围审批意见 and 最后一个节点的意见（防止意外情况发生））
        String comments = backStr + ((StringUtils.isNotEmpty(backStr) && StringUtils.isNotEmpty(passStr))?";":"") + passStr;

        // 操作人员
        String operator = null;
        if (StringUtils.isNotEmpty(userCodeRaw)){
            operator = userCodeRaw;
        }else{
            operator = "FOC_SYSTEM";
        }

        // foc内部审批记录
        List<EpmpendingTurnover> focTurnoverList = epmpendingTurnoverService.listFocByDocumentNumber(epmpending.getDocumentNumber(), epmpending.getPushTimes());
        List<TurnoverFoc> turnoverFocList = new ArrayList<>();
        for (EpmpendingTurnover item : focTurnoverList){
            TurnoverFoc turnoverFoc = new TurnoverFoc();
            turnoverFoc.setCreatedBy(item.getApprover());
            turnoverFoc.setCreatedByTxt(getNameByCode(item.getApprover()));
            if (item.getTaskDate() != null) {
                turnoverFoc.setCreatedAt(sdf.format(item.getTaskDate()));
            }else{
                turnoverFoc.setCreatedAt("");
            }
            if (item.getStartTime() != null) {
                turnoverFoc.setOpenedAt(sdf.format(item.getStartTime()));
            }else{
                turnoverFoc.setOpenedAt("");
            }
            turnoverFoc.setCompletedBy(item.getApprover());
            turnoverFoc.setCompletedTxt(getNameByCode(item.getApprover()));
            if (item.getApproveTime() != null) {
                turnoverFoc.setCompletedAt(sdf.format(item.getApproveTime()));
            }else{
                turnoverFoc.setCompletedAt("");
            }
            turnoverFoc.setApproveResult(item.getApproveRes());
            turnoverFoc.setApproveComments(item.getApproveComment());
            String taskType = null;
            if (StringUtils.isNotEmpty(item.getBussNodeId())) {
                switch (item.getBussNodeId()) {
                    // 无需人工审核
                    case "0":
                        taskType = "T5";
                        break;
                    case "1":
                        taskType = "T0_1";
                        break;
                    case "2":
                        taskType = "T0_2";
                        break;
                    case "3":
                        taskType = "T0_3";
                        break;
                    default:
                        taskType = null;
                        break;
                }
            }
            turnoverFoc.setTaskType(taskType);
            turnoverFoc.setFsscType(StringUtils.isNotNull(item.getFsscType()) ? item.getFsscType() : StringUtils.EMPTY);
            // 设置扣分项列表,使用hashset根据退单大类+退单小类+扣分项编码去重
            Set<CreditLog> creditLogs = new HashSet<>();
            // 根据 documentNumber+pushTimes+currentNodeId 查找出checkpoint turnover列表
            List<DocumentAuditResultCheckpointTurnover> checkpointTurnoverList = checkpointTurnoverService.listByDocumentCurrentNode(documentNumber,pushTimes,item.getBussNodeId());
            if (CollUtil.isNotEmpty(checkpointTurnoverList)){
                for (DocumentAuditResultCheckpointTurnover checkpointTurnover : checkpointTurnoverList) {
                    if(checkpointTurnover.getApprovalOpinionCode()!=null && !checkpointTurnover.getApprovalOpinionCode().isEmpty()){
                        LambdaQueryWrapper<ApprovalScore> approvalScoreWrapper = new LambdaQueryWrapper<>();
                        approvalScoreWrapper.eq(ApprovalScore::getApprovalOpinionCode, checkpointTurnover.getApprovalOpinionCode())
                                .eq(ApprovalScore::getIsDeleted,0)
                                .last("limit 1");
                        ApprovalScore approvalScore = approvalScoreService.getOne(approvalScoreWrapper);
                        if (approvalScore != null) {
                            CreditLog creditLog = new CreditLog(
                                    // 扣分记录的code使用epm原始单据编码
                                    checkpointTurnover.getApprovalOpinionCode(),
                                    approvalScore.getApprovalOpinion(),
                                    checkpointTurnover.getBackBigType(),
                                    checkpointTurnover.getBackSmallType(),
                                    approvalScore.getOpinionScore(),
                                    ((Integer.valueOf(1)).equals(approvalScore.getIsAgainApproval()) ? "Y" : "N"),
                                    approvalScore.getOpinionScoreValid(),
                                    ((Integer.valueOf(1)).equals(approvalScore.getIsAgainValid()) ? "Y" : "N"),
                                    approvalScore.getCreateBy(),
                                    approvalScore.getCreateBy(),
                                    sdf.format(approvalScore.getCreateTime())
                            );
                            // 根据foc单据编码查询epm单据编码
                            creditLogs.add(creditLog);
                    }
                    }else{
                        LambdaQueryWrapper<ApprovalScore>approvalScoreLambdaQueryWrapper=new LambdaQueryWrapper<>();
                        approvalScoreLambdaQueryWrapper.eq(ApprovalScore::getApprovalOpinionClass,checkpointTurnover.getBackBigType())
                                .eq(ApprovalScore::getApprovalOpinionSubclass,checkpointTurnover.getBackSmallType())
                                .eq(ApprovalScore::getIsDeleted,0)
                                .last("limit 1");
                        ApprovalScore approvalScoreNew =approvalScoreService.getOne(approvalScoreLambdaQueryWrapper);
                        if(approvalScoreNew!=null){
                            CreditLog creditLog=new CreditLog(
                                    approvalScoreNew.getApprovalOpinionCode(),
                                    approvalScoreNew.getApprovalOpinion(),
                                    checkpointTurnover.getBackBigType(),
                                    checkpointTurnover.getBackSmallType(),
                                    approvalScoreNew.getOpinionScore(),
                                    ((Integer.valueOf(1)).equals(approvalScoreNew.getIsAgainApproval()) ? "Y" : "N"),
                                    approvalScoreNew.getOpinionScoreValid(),
                                    ((Integer.valueOf(1)).equals(approvalScoreNew.getIsAgainValid()) ? "Y" : "N"),
                                    approvalScoreNew.getCreateBy(),
                                    approvalScoreNew.getCreateBy(),
                                    sdf.format(approvalScoreNew.getCreateTime())
                                    );
                            creditLogs.add(creditLog);
                        }
                     }

                }
            }
            turnoverFoc.setCreditLogs(creditLogs.stream().toList());
            // approvers的action根据creditLogs的reAppr来判断(只要有一个重走审批，就将action置为3)
            String isReAppr = null;
            if("Y".equals(item.getApproveRes())){
                isReAppr = "2";
            }
            else{
                isReAppr = "8";
                for (CreditLog creditLog : turnoverFoc.getCreditLogs()) {
                    if ("Y".equals(creditLog.getReAppr())){
                        isReAppr = "3";
                        break;
                    }
                }
            }
            turnoverFoc.setAction(isReAppr);
            turnoverFocList.add(turnoverFoc);
        }

        // 是否强制预览凭证
        String isPreviewVoucher = Boolean.TRUE.equals(epmpending.getAuditIsPerson())? "Y" : "N";

        // 根据最后一个节点获取：reAppr、action、taskTypeFinal、扣分分值、扣分有效期
        String reAppr = "";
        String action = "";
        String taskTypeFinal = "";
        BigDecimal creditScore = null;
        BigDecimal creditValidity = null;
        if (CollUtil.isNotEmpty(turnoverFocList)){
            TurnoverFoc lastTurnover = turnoverFocList.getLast();
            // reAppr和action
            if ("Y".equals(approveResult)){
                if ("3".equals(lastTurnover.getAction())){
                    // 是否强制重新审批
                    reAppr = "Y";
                    // action
                    action = "2";
                }else if("8".equals(lastTurnover.getAction())){
                    // 是否强制重新审批
                    reAppr = "N";
                    // action
                    action = "2";
                }
            }
            else{
                if ("3".equals(lastTurnover.getAction())){
                    // 是否强制重新审批
                    reAppr = "Y";
                    // action
                    action = "3";
                }else if("8".equals(lastTurnover.getAction())){
                    // 是否强制重新审批
                    reAppr = "N";
                    // action
                    action = "8";
                }
            }
            // taskTypeFinal
            taskTypeFinal = lastTurnover.getTaskType();
            // 扣分分值和扣分有效期
            List<CreditLog> creditLogs = lastTurnover.getCreditLogs();
            if(CollUtil.isNotEmpty(creditLogs)){
                creditScore = BigDecimal.ZERO;
                for (CreditLog item : creditLogs) {
                    // 找出当前节点中最高的分值
                    if(creditScore.compareTo(item.getScore()) < 0){
                        creditScore = item.getScore();
                        creditValidity = item.getOpinionScoreValid();
                    }
                }
            }
        }

        AuditResultCommitVO auditResultCommitVO = new AuditResultCommitVO();
        auditResultCommitVO.setDocumentNumber(documentNumber);
        auditResultCommitVO.setPushTimes(pushTimes);
        auditResultCommitVO.setSource(source);
        auditResultCommitVO.setApproveResult(approveResult);
        auditResultCommitVO.setOperator(operator);
        auditResultCommitVO.setAction(action);
        auditResultCommitVO.setReAppr(reAppr);
        auditResultCommitVO.setTaskType(taskTypeFinal);
        auditResultCommitVO.setCreditScore(creditScore);
        auditResultCommitVO.setCreditValidity(creditValidity);
        // EPM原单据类型编码
        auditResultCommitVO.setDocumentType(mdataService.getEpmRawCode(epmpending.getDocumentTypeCode()));
        // json外层的审批意见取最后一个节点的意见
        auditResultCommitVO.setComments(comments);
        auditResultCommitVO.setApprovers(turnoverFocList);
        auditResultCommitVO.setIsPreviewVoucher(isPreviewVoucher);

        return auditResultCommitVO;
    }

    /**
     * 生成瑕疵：有选中行时按 id 走原 Cschma 流程；无选中时按审批完成时间范围筛选后走 Cschma_repair。
     * 请求体 Map：ids（字符串主键列表，可选）、startTime / endTime（yyyy-MM-dd HH:mm:ss 字符串或 Date，无选中时必填）
     */
    @PostMapping("/generateFlaw")
    public AjaxResult generateFlaw(@RequestBody Map<String, Object> body) {
        try {
            if (body == null) {
                return AjaxResult.error("请求参数不能为空");
            }

            List<String> ids = parseGenerateFlawIds(body.get("ids"));
            if (CollUtil.isNotEmpty(ids)) {
                log.info("开始生成瑕疵单据（按选中），ids数量: {}", ids.size());
                int[] summary = epmpendingService.generateFlawBySelectedIds(ids);
                log.info("生成瑕疵（按选中）匹配: {}, 成功: {}", summary[0], summary[1]);
                if (summary[0] == 0) {
                    return AjaxResult.success("未找到符合条件的记录", summary[1]);
                }
                return AjaxResult.success("处理完成，成功生成" + summary[1] + "条瑕疵单据", summary[1]);
            }
            Date startTime = parseGenerateFlawDateTime(body.get("startTime"));
            Date endTime = parseGenerateFlawDateTime(body.get("endTime"));
            if (startTime == null || endTime == null) {
                return AjaxResult.error("未选中数据时，请填写开始与结束时间（yyyy-MM-dd HH:mm:ss）");
            }
            if (startTime.after(endTime)) {
                return AjaxResult.error("开始时间不能晚于结束时间");
            }
            log.info("开始生成瑕疵单据（按审批时间范围）: {} ~ {}", startTime, endTime);
            int[] summary = epmpendingService.generateFlawByApproveTimeRangeRepair(startTime, endTime);
            log.info("生成瑕疵（按时间）匹配: {}, 成功: {}", summary[0], summary[1]);
            if (summary[0] == 0) {
                return AjaxResult.success("未找到符合条件的记录", summary[1]);
            }
            return AjaxResult.success("处理完成，成功生成" + summary[1] + "条瑕疵单据", summary[1]);
        } catch (Exception e) {
            log.error("生成瑕疵单据失败", e);
            return AjaxResult.error("生成瑕疵单据失败: " + e.getMessage());
        }
    }

    private static List<String> parseGenerateFlawIds(Object raw) {
        if (!(raw instanceof List<?> list)) {
            return null;
        }
        List<String> ids = new ArrayList<>();
        for (Object o : list) {
            if (o != null) {
                ids.add(String.valueOf(o));
            }
        }
        return ids.isEmpty() ? null : ids;
    }

    private static Date parseGenerateFlawDateTime(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Date) {
            return (Date) raw;
        }
        return DateUtil.parse(String.valueOf(raw));
    }


    /**
     * 3.0开票记账查询发票信息接口
     */
    @PostMapping("/getBatchMasterOrder")
    public AjaxResult getBatchMasterOrder(@RequestParam("documentNumber") String documentNumber) {
        Map<String, Object> orderInfo = epmpendingService.getOrderInfoByDocNo(documentNumber);
        String summary = orderInfo.get("issuedStatusSummary") != null
                ? String.valueOf(orderInfo.get("issuedStatusSummary"))
                : "";
        Object bizOrderNos = orderInfo.get("bizOrderNos");
        return AjaxResult.success(summary, bizOrderNos);
    }

    /**
     * 3.0开票记账查询发票信息接口
     */
    @PostMapping("/getBatchMasterOrderByBatchNo")
    public AjaxResult getBatchMasterOrderByBatchNo(
            @RequestParam("salesbillNoBatch") String salesbillNoBatch,
            @RequestParam("documentNumber") String documentNumber
    ) {
        return AjaxResult.success(epmpendingService.getBatchMasterOrderByBatchNo(salesbillNoBatch, documentNumber));
    }


    /**
     * 3.0开票单点登录
     */
    @PostMapping("/sso/getToken")
    public AjaxResult getSsoToken() {
        String username = FopSecurityUtils.getUsername();
        FopSysUser user = remoteFopSystemService
                .getUserByUsername(username, SecurityConstants.INNER)
                .getData();
        String userLoginName = user != null ? user.getEmail() : null;
        if (StringUtils.isEmpty(userLoginName)) {
            throw new ServiceException("邮箱为空，禁止获取SSO token");
        }
        return AjaxResult.success(epmpendingService.getSsoToken(userLoginName));
    }

    /**
     * 票易通 SaaS 跳转完整 URL（后端拼接）；mode 默认 sellerBill，preinvoice 为预制发票页
     */
    @GetMapping("/piaoyitong/jumpUrl/{documentNumber}/{pushTimes}")
    public AjaxResult getPiaoyitongJumpUrl(
            @PathVariable("documentNumber") String documentNumber,
            @PathVariable("pushTimes") Integer pushTimes,
            @RequestParam(value = "mode", defaultValue = "sellerBill") String mode) {
        String username = FopSecurityUtils.getUsername();
        FopSysUser user = remoteFopSystemService
                .getUserByUsername(username, SecurityConstants.INNER)
                .getData();
        String userLoginName = user != null ? user.getEmail() : null;
        if (StringUtils.isEmpty(userLoginName)) {
            throw new ServiceException("邮箱为空，禁止跳转票易通");
        }
        String url = epmpendingService.buildPiaoyitongJumpUrl(documentNumber, pushTimes, userLoginName, mode);
        Map<String, String> body = new HashMap<>(1);
        body.put("url", url);
        return AjaxResult.success(body);
    }

    /**
     * 业务单作废（批量）业务单号列表账期类型
     * @return 作废结果
     */
    @PostMapping("/bizOrderCancel")
    public AjaxResult bizOrderCancel(
            @RequestBody Map<String, Object> map
    ) {
        List<String> bizOrderNos = (List<String>) map.get("bizOrderNos");
        String documentNumber = (String) map.get("documentNumber");
        return AjaxResult.success(epmpendingService.bizOrderCancel(bizOrderNos, documentNumber));
    }
}

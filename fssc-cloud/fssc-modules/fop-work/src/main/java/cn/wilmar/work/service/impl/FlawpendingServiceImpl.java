package cn.wilmar.work.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Savepoint;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.api.RemoteFlowFormDataService;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.RemoteFlowTaskService;
import cn.wilmar.flowable.api.RemoteSysFormService;
import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.api.domain.vo.FlowCfgOAFieldsVo;
import cn.wilmar.flowable.api.domain.vo.FlowQueryVo;
import cn.wilmar.flowable.api.domain.vo.FlowStartVo;
import cn.wilmar.flowable.api.domain.vo.FlowTodoVo;
import cn.wilmar.work.domain.*;
import cn.wilmar.work.domain.vo.FlawpendingAppealVo;
import cn.wilmar.work.domain.vo.ProInfoVo;
import cn.wilmar.work.service.*;
import cn.wilmar.work.domain.vo.FlawpendingVo;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.FlawpendingMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;

import java.util.concurrent.*;
import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import static cn.wilmar.work.controller.FlawpendingController.*;

/**
 * 瑕疵代办Service业务层处理
 * 
 * @author lujunda
 * @date 2025-05-13
 */
@Service
public class FlawpendingServiceImpl extends ServiceImpl<FlawpendingMapper, Flawpending> implements IFlawpendingService
{
    public static final String ERROR_MSG = "单据号：%s：【OA报错描述：%s】";

    @Value("${flaw.formId}")
    private  String formId;

    @Autowired
    private FlawpendingMapper flawpendingMapper;

    @Autowired
    private IFlawpendingInfoService flawpendingInfoService;

    @Autowired
    private IFlawpendingImproveService flawpendingImproveService;

    @Autowired
    private IEpmpendingTurnoverService epmpendingTurnoverService;

    @Autowired
    private RemoteFlowTaskService remoteFlowTaskService;

    @Autowired
    private IQualitySamplingService qualitySamplingService;

    @Autowired
    private IFlawpendingCopyService flawpendingCopyService;

    @Autowired
    private IFlawpendingInfoCopyService flawpendingInfoCopyService;

    @Autowired
    private IFlawpendingImproveCopyService flawpendingImproveCopyService;

    @Autowired
    private IQualitySamplingInfoService qualitySamplingInfoService;

    @Autowired
    private EpmpendingServiceImpl epmpendingService;

    private static final Logger log = LoggerFactory.getLogger(FlawpendingServiceImpl.class);

    private final RemoteFopSystemService remoteFopSystemService;

    private final RemoteSysFormService sysFormService;

    private final JdbcTemplate jdbcTemplate;

    private final RemoteFlowInstanceService flowInstanceService;

    private final RemoteFlowFormDataService flowFormDataService;

    private final ThreadPoolTaskExecutor oaTaskExecutor;

    public FlawpendingServiceImpl(RemoteFopSystemService remoteFopSystemService, RemoteSysFormService sysFormService, JdbcTemplate jdbcTemplate, RemoteFlowInstanceService flowInstanceService, RemoteFlowFormDataService flowFormDataService, ThreadPoolTaskExecutor oaTaskExecutor) {
        this.remoteFopSystemService = remoteFopSystemService;
        this.sysFormService = sysFormService;
        this.jdbcTemplate = jdbcTemplate;
        this.flowInstanceService = flowInstanceService;
        this.flowFormDataService = flowFormDataService;
        this.oaTaskExecutor = oaTaskExecutor;
    }

    /**
     * 根据id查询
     * 
     * @param id 瑕疵代办主键
     * @return 瑕疵代办
     */
    @Slave
    @Override
    public Flawpending selectFlawpendingById(String id) {
        LambdaQueryWrapper<Flawpending> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Flawpending::getId, id)
            .orderByDesc(Flawpending::getCreateTime)
            .last("limit 1");
        return flawpendingMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param flawpending 瑕疵代办
     * @return 瑕疵代办
     */
    @Slave
    @Override
    public List<Flawpending> selectFlawpendingList(Flawpending flawpending) {
        List<Flawpending> list = flawpendingMapper.selectFlawpendingList(flawpending);

        for (Flawpending item : list) {
            String processNumber = item.getProcessNumber();
            if (processNumber != null && !processNumber.isEmpty()) {
                List<String> checkPoints = flawpendingInfoService.selectCheckPointsByProcessNumber(processNumber);
                if (checkPoints != null && !checkPoints.isEmpty()) {
                    String joinedCheckPoints = String.join(";", checkPoints);
                    item.setCheakPoint(joinedCheckPoints);
                }
            }

            // 处理 isAppeal 字段
            String isOperationPostAppeal = item.getIsOperationPostAppeal();
            String isSecondAppeal = item.getIsSecondAppeal();
            if (("1".equals(isOperationPostAppeal)) || ("1".equals(isSecondAppeal))) {
                item.setIsAppeal("是");
            } else {
                item.setIsAppeal("否");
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
        }
        return list;
    }


    /**
     * 新增
     * 
     * @param flawpending 瑕疵代办
     * @return 结果
     */
    @Override
    public boolean insertFlawpending(Flawpending flawpending) {
        flawpending.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpending);
    }

    /**
     * 修改
     * 
     * @param flawpending 瑕疵代办
     * @return 结果
     */
    @Override
    public boolean updateFlawpending(Flawpending flawpending)
    {
        // 截断 loop_reason 字段长度，防止数据截断异常
        if (flawpending.getLoopReason() != null && flawpending.getLoopReason().length() > 500) {
            flawpending.setLoopReason(flawpending.getLoopReason().substring(0, 500));
        }

        // 处理空字段逻辑
        if ("".equals(flawpending.getIsDirectorApproveAppeal())) {
            flawpending.setIsDirectorApproveAppeal(null);
        }

        if ("".equals(flawpending.getIsOperationPostAppeal())) {
            flawpending.setIsOperationPostAppeal(null);
        }
        if ("".equals(flawpending.getIsSecondAppeal())) {
            flawpending.setIsSecondAppeal(null);
        }
        if ("".equals(flawpending.getIsFinalApproveAppeal())) {
            flawpending.setIsFinalApproveAppeal(null);
        }
        if ("".equals(flawpending.getIsXcFlag())) {
            flawpending.setIsXcFlag(null);
        }
        if ("".equals(flawpending.getBillFlag())) {
            flawpending.setBillFlag(null);
        }
        if ("".equals(flawpending.getIsQualityAccident())) {
            flawpending.setIsQualityAccident(null);
        }
        //子表逻辑
        flawpending.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpending);
    }



    /**
     * 批量删除
     * 
     * @param ids 需要删除的瑕疵代办主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 瑕疵代办主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingById(String id)
    {
        return super.removeById(id);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importFlawpending(List<Flawpending> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public List<Map<String, Object>> getRiskLevelDistribution(String documentRisk, String startDate, String endDate) {
        return flawpendingMapper.selectRiskLevelDistribution(documentRisk, startDate, endDate);
    }

    @Override
    public Map<String, Object> getHighRiskAvgDescription() {
        LocalDate now = LocalDate.now();

        String currentMonth = now.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String lastMonth = now.minusMonths(1).format(DateTimeFormatter.ofPattern("yyyy-MM"));

        Map<String, Object> counts = flawpendingMapper.countHighRiskByApproveTime(currentMonth, lastMonth);

        // 检查 counts 是否为 null
        if (counts == null) {
            counts = new HashMap<>();
        }

        // 转换为 int
        int currentHighCount = ((Number) counts.getOrDefault("currentMonthCount", 0)).intValue();
        int lastMonthHighCount = ((Number) counts.getOrDefault("lastMonthCount", 0)).intValue();

        int currentMonthDays = now.getDayOfMonth(); // 当前已过天数
        int lastMonthDays = now.minusMonths(1)
                .withDayOfMonth(1)
                .plusMonths(1)
                .minusDays(1)
                .getDayOfMonth();

        double currentAvg = currentMonthDays == 0 ? 0 : (double) currentHighCount / currentMonthDays;
        double lastMonthAvg = lastMonthDays == 0 ? 0 : (double) lastMonthHighCount / lastMonthDays;

        double growthRate = 0;
        if (lastMonthAvg != 0) {
            growthRate = ((currentAvg - lastMonthAvg) / lastMonthAvg) * 100;
        } else if (currentAvg > 0) {
            growthRate = 100; // 上月为0但本月有数据时视为增长100%
        }

        Map<String, Object> result = new HashMap<>();

        Map<String, Object> current = new HashMap<>();
        current.put("month", currentMonth);
        current.put("highRiskAvgPerDay", round(currentAvg, 2));

        Map<String, Object> lastMonthMap = new HashMap<>();
        lastMonthMap.put("highRiskAvgPerDay", round(lastMonthAvg, 2));

        result.put("current", current);
        result.put("lastMonth", lastMonthMap);
        result.put("growthRate", Math.round(growthRate));

        return result;
    }

    @Override
    public List<Flawpending> selectMyFlawpendingList(Flawpending flawpending) {
        return flawpendingMapper.selectMyFlawpendingList(flawpending);
    }


    @Override
    public void batchUpdate(List<Flawpending> dataList) {
        for (Flawpending dto : dataList) {
            // 使用 flawpendingMapper 查询现有记录
            Flawpending existing = flawpendingMapper.selectById(dto.getId());

            if (existing == null) {
                throw new ServiceException("未找到ID为 " + dto.getId() + " 的记录，无法更新");
            }

            // 仅更新需要的字段
            existing.setQualityAccidentReportNo(dto.getQualityAccidentReportNo());
            existing.setImproveMeasures(dto.getImproveMeasures());
            existing.setEstFinishDate(dto.getEstFinishDate());
            existing.setIsCreateNotice(dto.getIsCreateNotice());

            // 调用 update 方法更新数据库
            flawpendingMapper.updateById(existing);
        }
    }


    // 辅助方法：保留小数
    private double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }


    /**
     * 审核提交并更新瑕疵分析信息
     *
     * @param flawpending 包含审核信息的 Flawpending 对象
     * @param currentDept 当前部门标识
     * @return 操作结果（true 成功，false 失败）
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public AjaxResult updateAuditFlawpending(Flawpending flawpending, String currentDept) {
        String processNumber = flawpending.getProcessNumber();

        try {
            // 2. 前置参数设置
            flawpending.setFormId(Integer.valueOf(formId));
            flawpending.setCurrentDept(currentDept);
            // 审核状态标记（复用原有逻辑）
            if ("2".equals(flawpending.getAppealTime())) {
                flawpending.setIsXcFlag("1".equals(flawpending.getIsSecondAppeal()) ? "0" : "1");
                flawpending.setBillFlag("1");
            } else if ("3".equals(flawpending.getAppealTime())) {
                flawpending.setBillFlag("1");
            } else {
                flawpending.setIsXcFlag("1".equals(flawpending.getIsOperationPostAppeal()) ? "0" : "1");
                flawpending.setBillFlag("1");
            }

            // 3. 更新主表、副本表、详情表（核心数据）
            boolean mainUpdated = updateFlawpending(flawpending);
            if (!mainUpdated) {
                throw new ServiceException("更新主表草稿失败，原因：并发限制");
            }
            // 更新副本表
            FlawpendingCopy flawpendingCopy = new FlawpendingCopy();
            BeanUtils.copyProperties(flawpending, flawpendingCopy, "version");
            boolean copyUpdated = flawpendingCopyService.updateFlawpendingCopy(flawpendingCopy);
            if (!copyUpdated) {
                throw new ServiceException("更新主表失败，原因：并发限制");
            }
            // 更新详情表及副本
            if (flawpending.getFlawAnalysisList() != null && !flawpending.getFlawAnalysisList().isEmpty()) {
                for (FlawpendingInfo info : flawpending.getFlawAnalysisList()) {
                    if (!flawpendingInfoService.updateFlawpendingInfo(info)) {
                        throw new ServiceException("更新瑕疵分析信息失败，ID：" + info.getId());
                    }
                    FlawpendingInfoCopy infoCopy = new FlawpendingInfoCopy();
                    BeanUtils.copyProperties(info, infoCopy, "version");
                    if (!flawpendingInfoCopyService.updateFlawpendingInfoCopy(infoCopy)) {
                        throw new ServiceException("更新瑕疵分析草稿信息失败，ID：" + info.getId());
                    }
                }
            }

            // 6. 调用OA流程
            boolean oaSuccess;
            String nodeType = StringUtils.equalsAny(flawpending.getAppealTime(), "1", "0") ? "0" : null;
            if (OaNodeType.CREATE.getCode().equals(nodeType)) {
                oaSuccess = startProc(flawpending);
            } else {
                oaSuccess = resubmit(flawpending);
            }
            if (!oaSuccess) {
                throw new ServiceException("创建流程失败");
            }

            return AjaxResult.success();

        } catch (Exception e) {
            log.error("审核提交失败，业务单号：{}", processNumber, e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw new ServiceException("创建流程失败：" + e.getMessage());
        }
    }

    public boolean startProc(Flawpending flawpending) {
        boolean saveDraftFlag = this.saveDraft(flawpending, ProcessConstants.Status.IN_PROCESS.getState());
        if (!saveDraftFlag) {
            String msg = MessageFormat.format("保存流程表单的公共数据和流程参数失败，业务单号：{0}", flawpending.getProcessNumber());
            log.error(msg);
            throw new ServiceException(msg);
        }
        FlowStartVo flowVo = new FlowStartVo();
        flowVo.setFormId(flawpending.getFormId());
        flowVo.setProcType("NP01");
        flowVo.setBusinessType("NP0101");
        flowVo.setBusinessTypeTxt("瑕疵待办-审批");
        flowVo.setBukrs("WX");
        flowVo.setOrgId("-");
        flowVo.setBusinessId(flawpending.getProcessNumber());
        FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(flawpending.getOwnerId(), SecurityConstants.INNER).getData();
        flowVo.setCreateBy(sysUser.getUserName());
        flowVo.setCreateByTxt(sysUser.getNickName());
        flowVo.setApplicant(sysUser.getUserName());
        flowVo.setApplicantTxt(sysUser.getNickName());
        R<String> resultR;
        try {
            // 用CompletableFuture实现超时控制：30秒内未返回则抛出TimeoutException
            resultR = CompletableFuture.supplyAsync(() -> {
                        return flowInstanceService.startProc(flowVo, SecurityConstants.INNER);
                    }, oaTaskExecutor)
                    .get(40, TimeUnit.SECONDS);
        } catch (java.util.concurrent.TimeoutException e) {
            // OA超时，判定为失败，抛异常触发主事务回滚
            String msg = MessageFormat.format("OA流程超时（超过40秒），业务单号：{0}", flawpending.getProcessNumber());
            log.error(msg, e);
            throw new ServiceException(msg);
        } catch (Exception e) {
            // 其他异常（如网络错误、接口调用失败），同样触发回滚
            String msg = MessageFormat.format("OA流程调用异常，业务单号：{0}，原因：{1}",
                    flawpending.getProcessNumber(), e.getMessage());
            log.error(msg, e);
            throw new ServiceException(msg);
        }

        // 5. 校验OA返回结果
        if (HttpStatus.SUCCESS == resultR.getCode() && StringUtils.isNotEmpty(resultR.getData())) {
            // OA成功：更新flowInstanceId（继承主事务，无新事务！避免锁竞争）
            updateFlowInstanceId(flawpending.getProcessNumber(), resultR.getData());
            return true;
        } else {
            // OA返回失败，抛异常触发主事务回滚
            String msg = String.format(ERROR_MSG,  flawpending.getProcessNumber(), resultR.getMsg());
            log.error(msg);
            throw new ServiceException(msg);
        }
    }


    @Transactional(rollbackFor = Exception.class)
    public void updateFlowInstanceId(String processNumber, String flowInstanceId) {
        boolean updateSuccess = update(new LambdaUpdateWrapper<Flawpending>()
                .set(Flawpending::getFlowInstanceId, flowInstanceId)
                .eq(Flawpending::getProcessNumber, processNumber)
                .eq(Flawpending::getIsDeleted, 0));
        if (!updateSuccess) {
            String msg = MessageFormat.format("更新流程实例ID失败，业务单号：{0}，flowInstanceId：{1}",
                    processNumber, flowInstanceId);
            log.error(msg);
            throw new ServiceException(msg);
        }
    }



    /**
     * 二次发起OA流程（同步执行，保留40秒超时）
     * @param flawpending 流程单据对象
     * @return 发起结果
     */
    @Override
    public boolean resubmit(Flawpending flawpending) {
        // 1. 更新流程表单公共数据
        boolean updateDraftFlag = this.updateDraft(flawpending, ProcessConstants.Status.IN_PROCESS.getState());
        if (!updateDraftFlag) {
            String msg = MessageFormat.format("保存流程表单的公共数据和流程参数失败，业务单号：{0}", flawpending.getProcessNumber());
            log.error(msg);
            throw new ServiceException(msg);
        }

        R<String> resultR;
        try {
            // 2. 纯同步调用OA接口（无异步、无超时控制）
            resultR = flowInstanceService.submitProcById(flawpending.getFlowInstanceId(), SecurityConstants.INNER);
        } catch (Exception e) {
            String msg = MessageFormat.format("OA二次发起流程调用异常，业务单号：{0}，原因：{1}",
                    flawpending.getProcessNumber(), e.getMessage());
            log.error(msg, e);
            throw new ServiceException(msg);
        }

        // 3. 校验返回结果
        if (HttpStatus.SUCCESS == resultR.getCode()) {
            return true;
        } else {
            log.error("二次发起流程失败，业务单号：{}", flawpending.getProcessNumber());
            throw new ServiceException(MessageFormat.format("单据{0}二次发起流程失败，原因：{1}",
                    flawpending.getProcessNumber(), resultR.getMsg()));
        }
    }

    public boolean saveDraft(Flawpending flawpending, String procStatus) {
        flawpending.setFormId(Integer.valueOf(formId));
        FlowFormData flowFormData = this.convertFlowFormData(flawpending, procStatus);
        R<Boolean> booleanR = flowFormDataService.saveOrUpdate(flowFormData, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS != booleanR.getCode()) {
            log.info("formData数据初始化成功");
        }
        return HttpStatus.SUCCESS == booleanR.getCode();
    }


    @Override
    public boolean updateDraft(Flawpending flawpending, String procStatus) {
        flawpending.setFormId(Integer.valueOf(formId));
        FlowFormData flowFormData = this.convertFlowFormData(flawpending, procStatus);
        R<Boolean> booleanR = flowFormDataService.updateByBId(flowFormData, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == booleanR.getCode()) {
            log.info("formData数据更新成功");
            return booleanR.getData();
        }
        return false;
    }

    @Override
    public List<Flawpending> selectQuaFlawpendingList(Flawpending flawpending, String startDate, String endDate) {
        LambdaQueryWrapper<Flawpending> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.isNotBlank(flawpending.getOwnerId())) {
            queryWrapper.like(Flawpending::getOwnerId, flawpending.getOwnerId());
        }
        if (StringUtils.isNotBlank(flawpending.getLoopName())) {
            queryWrapper.like(Flawpending::getLoopName, flawpending.getLoopName());
        }
        if (StringUtils.isNotBlank(flawpending.getProcessNumber())) {
            queryWrapper.eq(Flawpending::getProcessNumber, flawpending.getProcessNumber());
        }
        if (flawpending.getQualityAccidentReportNo() != null) {
            queryWrapper.eq(Flawpending::getQualityAccidentReportNo, flawpending.getQualityAccidentReportNo());
        }
        if (StringUtils.isNotBlank(flawpending.getIssueDesc())) {
            queryWrapper.like(Flawpending::getIssueDesc, flawpending.getIssueDesc());
        }
        if (StringUtils.isNotBlank(flawpending.getDocumentType())) {
            queryWrapper.eq(Flawpending::getDocumentType, flawpending.getDocumentType());
        }
        if (StringUtils.isNotBlank(flawpending.getBusinessType())) {
            queryWrapper.eq(Flawpending::getBusinessType, flawpending.getBusinessType());
        }
        if (StringUtils.isNotBlank(flawpending.getCostClass())) {
            queryWrapper.eq(Flawpending::getCostClass, flawpending.getCostClass());
        }
        if (StringUtils.isNotBlank(flawpending.getBillFlag())) {
            queryWrapper.eq(Flawpending::getBillFlag, flawpending.getBillFlag());
        }
        if (StringUtils.isNotBlank(flawpending.getImproveMeasures())) {
            queryWrapper.like(Flawpending::getImproveMeasures, flawpending.getImproveMeasures());
        }
        if (flawpending.getEstFinishDate() != null) {
            queryWrapper.eq(Flawpending::getEstFinishDate, flawpending.getEstFinishDate());
        }

        // 时间范围处理
        if (StringUtils.isNotBlank(flawpending.getDocumentRisk())) {
            queryWrapper.eq(Flawpending::getDocumentRisk, flawpending.getDocumentRisk());
        }
        if (StringUtils.isNotBlank(startDate) && StringUtils.isNotBlank(endDate)) {
            String formattedStartDate = startDate + " 00:00:00";
            String formattedEndDate = endDate + " 23:59:59";
            queryWrapper.between(Flawpending::getCreateTime, formattedStartDate, formattedEndDate);
        }

        // 查询原始数据
        List<Flawpending> resultList = baseMapper.selectList(queryWrapper);

        // 处理虚拟字段
        for (Flawpending item : resultList) {
            // 设置"是否申诉"字段
            String isOperationPostAppeal = item.getIsOperationPostAppeal();
            String isSecondAppeal = item.getIsSecondAppeal();
            if ("1".equals(isOperationPostAppeal) || "1".equals(isSecondAppeal)) {
                item.setIsAppeal("是");
            } else {
                item.setIsAppeal("否");
            }

            // 设置"申诉结果"字段
            String isXcFlag = item.getIsXcFlag();
            String billFlag = item.getBillFlag();
            if ("9".equals(billFlag)) {
                if ("1".equals(isXcFlag)) {
                    item.setAppealResult("驳回");
                } else if ("0".equals(isXcFlag)) {
                    item.setAppealResult("通过");
                }
            } else {
                item.setAppealResult("未完结");
            }
        }

        return resultList;
    }

    @Override


    public Map<String, Object> getDocumentXcCount(String userCode) {
        // 调用存储过程
        Map<String, Object> params = flawpendingMapper.callGetDocumentXCCount(userCode);

        // 获取结果参数
        Long overdueCount = (Long) params.get("@b");
        Double monthFlawStandard = ((BigDecimal) params.get("@mi")).doubleValue();
        Double monthTaskCount = ((BigDecimal) params.get("@my")).doubleValue();
        Double todayFlawStandard = ((BigDecimal) params.get("@x")).doubleValue();

        // 计算瑕疵率（保留一位小数）
        double defectRate = 0.0;
        if (monthTaskCount != null && monthTaskCount > 0) {
            defectRate = Math.round((monthFlawStandard / monthTaskCount) * 10) / 10.0;
        }

        // 构建返回结构
        Map<String, Object> result = new HashMap<>();
        result.put("overdueCount", overdueCount);
        result.put("monthFlawStandard", Math.round(monthFlawStandard * 10) / 10.0);
        result.put("monthTaskCount", Math.round(monthTaskCount * 10) / 10.0);
        result.put("todayFlawStandard", Math.round(todayFlawStandard * 10) / 10.0);
        result.put("defectRate", defectRate);

        return result;
    }

    @Override
    public Map<String, Object> getDocumentAccidentCount(String usercode) {
        // 调用存储过程并获取结果
        Map<String, Object> params = flawpendingMapper.callGetDocumentAccidentCount(usercode);

        // 获取结果参数
        Integer accidentCount = ((Number) params.get("@x")).intValue();
        String issueDescStr = (String) params.get("@issue_desc");

        // 按#分割字符串为数组
        String[] issueDescArray;
        if (issueDescStr != null && !issueDescStr.isEmpty()) {
            issueDescArray = issueDescStr.split("#");
        } else {
            issueDescArray = new String[0]; // 空数组
        }

        // 构建返回结构
        Map<String, Object> result = new HashMap<>();
        result.put("accidentCount", Math.round(accidentCount * 10) / 10.0);
        result.put("issueDesc", issueDescArray);

        return result;
    }

    @Override
    public List<FlawpendingVo> selectFlawpendingVoList(Flawpending flawpending) {
        List<FlawpendingVo> list = flawpendingMapper.selectFlawpendingVoList(flawpending);

        for (FlawpendingVo item : list) {
            String processNumber = item.getProcessNumber();
            if (processNumber != null && !processNumber.isEmpty()) {
                List<String> checkPoints = flawpendingInfoService.selectCheckPointsByProcessNumber(processNumber);
                if (checkPoints != null && !checkPoints.isEmpty()) {
                    String joinedCheckPoints = String.join(";", checkPoints);
                    item.setCheakPoint(joinedCheckPoints);
                }
            }

            // 设置"是否申诉"字段
            String isOperationPostAppeal = item.getIsOperationPostAppeal();
            String isSecondAppeal = item.getIsSecondAppeal();
            if ("1".equals(isOperationPostAppeal) || "1".equals(isSecondAppeal)) {
                item.setIsAppeal("是");
            } else {
                item.setIsAppeal("否");
            }

            // 设置"申诉结果"字段
            String isXcFlag = item.getIsXcFlag();
            String billFlag = item.getBillFlag();
            if ("9".equals(billFlag)) {
                if ("1".equals(isXcFlag)) {
                    item.setAppealResult("驳回");
                } else if ("0".equals(isXcFlag)) {
                    item.setAppealResult("通过");
                }
            } else {
                item.setAppealResult("未完结");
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
        }
        return list;
    }

    @Override
    public List<FlawpendingAppealVo> selectFlawpendingAppealVoList(Flawpending flawpending) {
        return flawpendingMapper.selectFlawpendingAppealVoList(flawpending);
    }



    /**
     * 主任经理提交并更新瑕疵分析信息
     *
     * @param flawpending 包含审核信息的 Flawpending 对象
     * @param identity    当前节点身份标识
     * @return 操作结果（AjaxResult）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult updateLeaderFlawpending(Flawpending flawpending, String identity) {
        try {
            // 提取 isXcFlag
            Flawpending flawpendingXc = selectFlawpendingById(flawpending.getId());
            String isXcFlag = flawpendingXc.getIsXcFlag();

            // 赋值上一节点
            flawpending.setPreNodeName(identity);

            // if 判断逻辑
            if("1".equals(flawpending.getAppealTime())){
                if("审核岗".equals(flawpending.getCurrentNodeName()))
                {
                    if  ("1".equals(flawpending.getIsOperationPostAppeal()))
                    {   //申述
                        if("1".equals(flawpending.getIsDirectorApproveAppeal())){
                            // 场景 A: 审核岗需要申诉，并且主任同意
                            flawpending.setIsXcFlag("0");
                            if(flawpending.getIsFinalApproveAppeal()!=null){
                                if("1".equals(flawpending.getIsFinalApproveAppeal())){
                                    // 先将flawpending.getXcNodeDesc()从由;分隔开的字符串 然后循环生成单据
                                    String xcNodeDesc = flawpending.getXcNodeDesc();
                                    if (xcNodeDesc != null && !xcNodeDesc.isEmpty()) {
                                        String[] nodeDescArray = xcNodeDesc.split(";");
                                        for (String nodeDesc : nodeDescArray) {
                                            nodeDesc = nodeDesc.trim();

                                            if ("一审".equals(nodeDesc)) {
                                                generateAndSaveFlawpending(flawpending, "-1", "1", "审核岗", "一审瑕疵");
                                            } else if ("二审".equals(nodeDesc)) {
                                                generateAndSaveFlawpending(flawpending, "-2", "2", "审核岗", "二审瑕疵");
                                            } else if ("退单".equals(nodeDesc)) {
                                                generateAndSaveFlawpending(flawpending, "-3", "3", "稽核岗", "退单瑕疵");
                                            } else if("客服".equals(nodeDesc)){
                                                sendEmail(flawpending.getDocumentNumber());
                                            } else if("抽检".equals(nodeDesc)){
                                                updateQuaSamTask(flawpending);
                                            }
                                        }
                                    }
                                }
                                else{
                                    //稽核主任不同意的情况下 申诉不成功是瑕疵 回代办基于二次申诉机会
                                    flawpending.setIsXcFlag("1");
                                    flawpending.setBillFlag("0");
                                    flawpending.setAppealTime("2");
                                }
                            }
                        }
                        else{
                            // 场景 B: 审核岗需要申诉，并且主任不同意
                            //1.将瑕疵标记为瑕疵1，billFlag改成9归档
                            flawpending.setIsXcFlag("1");
                            flawpending.setBillFlag("0");
//                            不同意发起第二轮
                            flawpending.setAppealTime("2");
                        }
                    }
                    else if ("0".equals(flawpending.getIsOperationPostAppeal())) {
                        flawpending.setIsDirectorApproveAppeal("1");
                        flawpending.setIsXcFlag("1");
                        flawpending.setDirectorOpinion("审核岗不申诉，系统默认同意");
                        // 场景 B: 是瑕疵
                    }
                }
                if("稽核岗".equals(flawpending.getCurrentNodeName())&& "FOC_SYSTEM".equals(flawpending.getCreateBy()))
                {
                    {
                        if  ("1".equals(flawpending.getIsOperationPostAppeal())) {   //申述
                            if("1".equals(flawpending.getAppealReconResult())){
                                //部门经理同意
                                flawpending.setIsXcFlag("0");
                                flawpending.setBillFlag("1");
                            }
                            else{
                                //部门经理不同意
                                flawpending.setIsXcFlag("1");
                                flawpending.setBillFlag("0");
                                flawpending.setAppealTime("2");
                            }
                        }
                        else if ("0".equals(flawpending.getIsOperationPostAppeal())) {
                            flawpending.setIsXcFlag("1");
                        }
                    }
                }
                if("稽核岗".equals(flawpending.getCurrentNodeName())&& !"FOC_SYSTEM".equals(flawpending.getCreateBy()))
                {
                    {
                        //申述
                        if  ("1".equals(flawpending.getIsOperationPostAppeal()))
                        {
                            if("1".equals(flawpending.getIsFinalApproveAppeal())){
                                // 场景 A: 审核岗需要申诉，并且主任同意
                                //1.将瑕疵标记为非瑕疵0，billFlag 1
                                flawpending.setIsXcFlag("0");
                                flawpending.setBillFlag("1");
                                // 先将flawpending.getXcNodeDesc()从由;分隔开的字符串 然后循环生成单据
                                String xcNodeDesc = flawpending.getXcNodeDesc();
                                if (xcNodeDesc != null && !xcNodeDesc.isEmpty()) {
                                    String[] nodeDescArray = xcNodeDesc.split(";");
                                    for (String nodeDesc : nodeDescArray) {
                                        nodeDesc = nodeDesc.trim();
                                        if ("抽检".equals(nodeDesc)) {
                                            updateQuaSamTask(flawpending);
                                        }
                                    }
                                }
                            }
                            else{
                                flawpending.setIsXcFlag("1");
                                flawpending.setBillFlag("0");
                                //不同意发起第二轮
                                flawpending.setAppealTime("2");
                            }
                        }
                        //不申诉
                        else if ("0".equals(flawpending.getIsOperationPostAppeal())) {
                            flawpending.setIsFinalApproveAppeal("1");
                            flawpending.setIsXcFlag("1");
                            flawpending.setFinalOpinion("稽核岗不申诉,系统默认同意");
                        }
                    }
                }
            }
            else if("2".equals(flawpending.getAppealTime())){
                //二次申述主任补填意见
                String appealReconResult = flawpending.getAppealReconResult();
                if (appealReconResult != null && !appealReconResult.isEmpty()){
                    if("1".equals(flawpending.getAppealReconResult())){
                        //二次申诉成功
                        flawpending.setIsXcFlag("0");
                    }
                    else{
                        //二次申诉失败 //检验是否`填写改善意见
                        flawpending.setIsXcFlag("1");
                        flawpending.setBillFlag("0");
                        flawpending.setAppealTime("3");
                    }
                }
            }
            // 更新主表数据
            boolean mainUpdated = updateFlawpending(flawpending);
            if (!mainUpdated) {
                throw new ServiceException("更新主表失败，原因：并发限制");
            }

            //更新主表数据
            FlawpendingCopy flawpendingCopy = new FlawpendingCopy();
            BeanUtils.copyProperties(flawpending, flawpendingCopy ,"version");
            boolean mainUpdatedZhu = flawpendingCopyService.updateFlawpendingCopy(flawpendingCopy);
            if (!mainUpdatedZhu) {
                throw new ServiceException("更新主表失败，原因：并发限制");
            }

            // 如果存在 improvementMeasuresList，则遍历并更新 FlawpendingImprove 表
            List<FlawpendingImprove> improvementMeasuresList = flawpending.getImprovementMeasuresList();
            if (improvementMeasuresList != null && !improvementMeasuresList.isEmpty()) {
                for (FlawpendingImprove flawpendingImprove : improvementMeasuresList) {
                    boolean infoUpdated = flawpendingImproveService.updateFlawpendingImprove(flawpendingImprove);
                    if (!infoUpdated) {
                        throw new ServiceException("更新改善措施草稿失败，ID：" + flawpendingImprove.getId());
                    }
                    FlawpendingImproveCopy flawpendingImproveCopy=new FlawpendingImproveCopy();
                    BeanUtils.copyProperties(flawpendingImprove, flawpendingImproveCopy ,"version");
                    //更新主表
                    boolean infoCopyUpdated = flawpendingImproveCopyService.updateFlawpendingImproveCopy(flawpendingImproveCopy);
                    if (!infoCopyUpdated) {
                        throw new ServiceException("更新瑕疵分析信息失败，ID：" + flawpendingImproveCopy.getId());
                    }
                }
            }

            String isXcFlagNew = flawpending.getIsXcFlag();

            // 判断 isXcFlagNew 和 isXcFlag 是否不同，若不同则更新 OA 公共表
            if (!isXcFlagNew.equals(isXcFlag)) {
                boolean oaUpdated = updateDraft(flawpending, ProcessConstants.Status.IN_PROCESS.getState());
                if (!oaUpdated) {
                    throw new ServiceException("更新 OA 公共表信息失败");
                }
            }

            return AjaxResult.success();

        } catch (Exception e) {
            log.error("主任经理提交瑕疵分析失败", e);
            throw new ServiceException("审核提交失败: " + e.getMessage());
        }
    }

    /**
     * 审核岗暂存方法
     *
     * @param flawpending 需要更新的瑕疵单对象
     * @return 操作结果（AjaxResult）
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public AjaxResult updateAuditFlawpendingTemp(Flawpending flawpending) {
        try {
            // 更新主表数据
            boolean mainUpdated = updateFlawpending(flawpending);
            if (!mainUpdated) {
                throw new ServiceException("更新主表失败，原因：并发限制");
            }

            // 如果存在 flawAnalysisList，则遍历并更新 FlawpendingInfo 表
            List<FlawpendingInfo> flawAnalysisList = flawpending.getFlawAnalysisList();
            if (flawAnalysisList != null && !flawAnalysisList.isEmpty()) {
                for (FlawpendingInfo flawpendingInfo : flawAnalysisList) {
                    boolean infoUpdated = flawpendingInfoService.updateFlawpendingInfo(flawpendingInfo);
                    if (!infoUpdated) {
                        throw new ServiceException("更新瑕疵分析信息失败，ID：" + flawpendingInfo.getId());
                    }
                }
            }

            return AjaxResult.success("审核提交成功");

        } catch (Exception e) {
            log.error("审核岗暂存失败", e);
            throw new ServiceException("审核提交失败: " + e.getMessage());
        }
    }

    /**
     * 主任经理暂存并更新瑕疵分析信息
     *
     * @param flawpending 需要更新的瑕疵单对象
     * @return 操作结果（AjaxResult）
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public AjaxResult updateLeaderFlawpendingTemp(Flawpending flawpending) {
        try {
            // 更新主表数据
            boolean mainUpdated = updateFlawpending(flawpending);
            if (!mainUpdated) {
                throw new ServiceException("更新主表失败，原因：并发限制");
            }

            // 如果存在 flawAnalysisList，则遍历并更新 FlawpendingInfo 表
            List<FlawpendingInfo> flawAnalysisList = flawpending.getFlawAnalysisList();
            if (flawAnalysisList != null && !flawAnalysisList.isEmpty()) {
                for (FlawpendingInfo flawpendingInfo : flawAnalysisList) {
                    boolean infoUpdated = flawpendingInfoService.updateFlawpendingInfo(flawpendingInfo);
                    if (!infoUpdated) {
                        throw new ServiceException("更新瑕疵分析信息失败，ID：" + flawpendingInfo.getId());
                    }
                }
            }

            // 如果存在 improvementMeasuresList，则遍历并更新 FlawpendingImprove 表
            List<FlawpendingImprove> improvementMeasuresList = flawpending.getImprovementMeasuresList();
            if (improvementMeasuresList != null && !improvementMeasuresList.isEmpty()) {
                for (FlawpendingImprove flawpendingImprove : improvementMeasuresList) {
                    boolean infoUpdated = flawpendingImproveService.updateFlawpendingImprove(flawpendingImprove);
                    if (!infoUpdated) {
                        throw new ServiceException("更新改善措施信息失败，ID：" + flawpendingImprove.getId());
                    }
                }
            }

            return AjaxResult.success("审核提交成功");

        } catch (Exception e) {
            log.error("主任经理暂存失败", e);
            throw new ServiceException("审核提交失败: " + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> getMyDocumentAnalysis(String ownerId, String startDate, String endDate) {
        return flawpendingMapper.getMyDocumentAnalysis(ownerId, startDate, endDate);
    }

    /**
     * 获取我的瑕疵风险等级分布数据（chart1）
     *
     * @param ownerId    用户ID
     * @param startDate  开始时间
     * @param endDate    结束时间
     * @return 构建好的图表数据 Map
     */
    @Override
    public Map<String, Object> buildMyChart1(String ownerId, String startDate, String endDate) {
        Map<String, Object> chart = new HashMap<>();
        chart.put("title", "单据类型-瑕疵率");

        // 获取当前周期数据
        List<Map<String, Object>> data = getMyDocumentAnalysis(ownerId, startDate, endDate);
        log.info("data: {}", data);
        // 提取 document_type_desc 作为 x 轴
        List<String> xAxisData = data.stream()
                .map(map -> (String) map.get("document_type_desc"))
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        // 构建 series 数据
        Map<String, Integer> myDocumentCoutMap = new LinkedHashMap<>(); // 当前周期瑕疵标准单数量
        Map<String, Integer> myDocumentXcCoutMap = new LinkedHashMap<>(); // 当前周期瑕疵单数量

        for (Map<String, Object> item : data) {
            String type = (String) item.get("document_type_desc");

            Object standardObj = item.get("my_document_cout");
            Integer standardCount = 0;
            if (standardObj instanceof Number) {
                standardCount = ((Number) standardObj).intValue();
            }

            Object xcObj = item.get("my_document_xc_cout");
            Integer xcCount = 0;
            if (xcObj instanceof Number) {
                xcCount = ((Number) xcObj).intValue();
            }

            myDocumentCoutMap.put(type, standardCount);
            myDocumentXcCoutMap.put(type, xcCount);
        }

        // 构建每个类型对应的标准单和瑕疵单数量列表
        List<Map<String, Object>> seriesDetailList = new ArrayList<>();
        for (String type : xAxisData) {
            Map<String, Object> detail = new HashMap<>();
            detail.put("type", type);
            detail.put("standardCount", myDocumentCoutMap.getOrDefault(type, 0));
            detail.put("xcCount", myDocumentXcCoutMap.getOrDefault(type, 0));
            seriesDetailList.add(detail);
        }

        // 计算每个类型的瑕疵率（xcCount / standardCount）
        List<Double> defectRateList = new ArrayList<>();
        for (String type : xAxisData) {
            Integer standard = myDocumentCoutMap.getOrDefault(type, 0);
            Integer xc = myDocumentXcCoutMap.getOrDefault(type, 0);
            double rate = standard == 0 ? 0.0 : ((double) xc / standard) * 100;
            defectRateList.add(Math.round(rate * 100.0) / 100.0); // 保留两位小数
        }

        // 获取上一周期数据并计算环比增长率
        String prevStartDate = calculatePrevStartDate(startDate, endDate);
        String prevEndDate = calculatePrevEndDate(startDate);

        List<Map<String, Object>> previousData = getMyDocumentAnalysis(ownerId, prevStartDate, prevEndDate);

        List<Double> growthRateList = new ArrayList<>();
        for (String type : xAxisData) {
            int currentXc = myDocumentXcCoutMap.getOrDefault(type, 0);
            int prevXc = 0;

            if (previousData != null) {
                for (Map<String, Object> prevItem : previousData) {
                    if (type.equals(prevItem.get("document_type_desc"))) {
                        prevXc = ((Number) prevItem.get("my_document_xc_cout")).intValue();
                        break;
                    }
                }
            }

            double growthRate = prevXc == 0 ? 0.0 : ((double) (currentXc - prevXc) / prevXc) * 100;
            growthRateList.add(Math.round(growthRate * 100.0) / 100.0); // 保留两位小数
        }

        // 计算总瑕疵率和总环比增长率
        int totalStandardCurrent = myDocumentCoutMap.values().stream().mapToInt(Integer::intValue).sum();
        int totalXcCurrent = myDocumentXcCoutMap.values().stream().mapToInt(Integer::intValue).sum();
        double totalDefectRate = totalStandardCurrent == 0 ? 0.0 : ((double) totalXcCurrent / totalStandardCurrent) * 100;
        totalDefectRate = Math.round(totalDefectRate * 100.0) / 100.0; // 保留两位小数

        // 查询上一周期所有类型的瑕疵单总数
        int totalXcPrevious = 0;
        if (previousData != null && !previousData.isEmpty()) {
            totalXcPrevious = previousData.stream()
                    .mapToInt(item -> ((Number) item.get("my_document_xc_cout")).intValue())
                    .sum();
        }

        double totalGrowthRate = totalXcPrevious == 0 ? 0.0 : ((double) (totalXcCurrent - totalXcPrevious) / totalXcPrevious) * 100;
        totalGrowthRate = Math.round(totalGrowthRate * 100.0) / 100.0; // 保留两位小数

        // 返回结构构建
        chart.put("xAxisData", xAxisData);
        chart.put("seriesData", defectRateList); // 柱状图数据（瑕疵率）
        chart.put("seriesDetail", seriesDetailList);
        chart.put("growthRateData", growthRateList); // 折线图数据（环比）

        // 描述信息：总瑕疵率 + 总环比增长率
        Map<String, Object> description = new HashMap<>();
        description.put("totalCount",totalStandardCurrent ); // 当前周期标准单总数
        description.put("totalXcCount", totalXcCurrent);     // 当前周期瑕疵单总数
        description.put("totalDefectRate", totalDefectRate);
        description.put("totalGrowthRate", totalGrowthRate);
        description.put("currentPeriod", getPeriodLabel(startDate, endDate));
        chart.put("description", description);

        return chart;
    }

    /**
     * 调用存储过程获取质量事故数据
     *
     * @param userCode 用户编码
     * @return 存储过程返回的数据（包含数量和金额）
     */
    @Override
    public Map<String, Object> getMyQualityAccidentCount(String userCode) {
        Map<String, Object> result =flawpendingMapper.callGetMyDocAccidentCount(userCode);

        Map<String, Object> formattedResult = new HashMap<>();
        formattedResult.put("quaYearCount", result.get("@x"));
        formattedResult.put("totalInvolvedAmount", result.get("@involved_amount"));

        return formattedResult;
    }

    /**
     * 调用存储过程获取可用天数
     * @param processNumber 流程编号
     * @return AjaxResult 包含可用天数或错误信息
     */
    @Override
    public AjaxResult getLeftDays(String processNumber) {
        try {
            // 调用 Mapper 层的存储过程调用方法
            Map<String, Object> result = flawpendingMapper.callGetDocumentXCDays(processNumber);

            // 从结果中提取天数
            Object daysObj = result.get("@days_difference");

            Double days = null;
            if (daysObj != null) {
                if (daysObj instanceof BigDecimal) {
                    // 如果是 BigDecimal，安全地转换为 double
                    days = ((BigDecimal) daysObj).doubleValue();
                } else if (daysObj instanceof Number) {
                    // 如果是其他数值类型（如 Integer、Long 等）
                    days = ((Number) daysObj).doubleValue();
                } else {
                    // 如果是字符串等其他类型
                    days = Double.parseDouble(daysObj.toString());
                }
            }

            // 返回成功结果
            return AjaxResult.success(days != null ? days : 0);
        } catch (Exception e) {
            // 捕获异常并返回错误信息
            throw new ServiceException("配置有效期超出本年，请联系管理员" + e.getMessage());
        }
    }

    @Override
    public AjaxResult getXcNodeOptions(String processNumber) {
        try {
            // 调用 Mapper 层的存储过程调用方法
            Map<String, Object> params = flawpendingMapper.callGetDocumentXCNodeList(processNumber);

            // 提取 @remark 字段
            Object remarkObj = params.get("@remark");

            if (remarkObj != null) {
                String remark = remarkObj.toString();

                // 将连续的分号替换为单个分号
                remark = remark.replaceAll(";+", ";");

                // 去除前后的分号
                remark = remark.replaceAll("^;+|;+$", "");

                // 按分号分割字符串，并过滤掉空字符串
                String[] nodes = remark.split(";");
                List<String> filteredNodes = new ArrayList<>();
                for (String node : nodes) {
                    if (!node.trim().isEmpty() || !node.trim().isBlank()) {
                        filteredNodes.add(node.trim());
                    }
                }

                log.info("获取瑕疵责任节点：{}", Arrays.asList(nodes));
                // 返回处理后的节点列表
                return AjaxResult.success(Arrays.asList(nodes));
            } else {
                // 如果 @remark 不存在，返回空列表
                return AjaxResult.success(Collections.emptyList());
            }
        } catch (Exception e) {
            log.error("获取瑕疵责任节点失败: ", e);
            return AjaxResult.error("系统异常，请稍后再试");
        }
    }


    public FlowFormData convertFlowFormData(Flawpending flawpending, String procStatus){
        flawpending.setFlowParams(handleOaProcessFields(flawpending.getProcessNumber(),flawpending.getFormId()));
        FlowFormData flowFormData = new FlowFormData();
        flowFormData.setBusinessId(flawpending.getProcessNumber());
        flowFormData.setBukrs("WX");
        flowFormData.setFormId(flawpending.getFormId());
        flowFormData.setFormCode("NP01");
        flowFormData.setBusinessType("NP0101");
        flowFormData.setStatus(Integer.parseInt(procStatus));
        flowFormData.setFlowParams(JSONUtil.toJsonStr(flawpending.getFlowParams()));
        return flowFormData;
    }

    public Map<String, Object> handleOaProcessFields(String businessId, Integer formId) {
        Map<String, Object> output = new HashMap<>();
        if (formId == null) {
            return output;
        }
        R<List<FlowCfgOAFieldsVo>> outputR = sysFormService.extractOaField(formId, SecurityConstants.INNER);
        if (Constants.SUCCESS == outputR.getCode()) {
            List<FlowCfgOAFieldsVo> handleOaFileds = outputR.getData();
            if (CollUtil.isNotEmpty(handleOaFileds)) {
                // 按tableRef分组，拼sql语句，需要排除掉：tableRef和columnRef为空的配置
                Map<String, List<FlowCfgOAFieldsVo>> handleMap = handleOaFileds.stream()
                        .filter(item -> StringUtils.isNotEmpty(item.getTableRef()) && StringUtils.isNotEmpty(item.getColumnRef()))
                        .collect(Collectors.groupingBy(FlowCfgOAFieldsVo::getTableRef));
                handleMap.forEach((tableRef, fieldsVoList) -> {
                    List<String> columns = new ArrayList<>();
                    fieldsVoList.forEach(fieldVo -> columns.add(String.join(" as ", fieldVo.getColumnRef(), fieldVo.getFiledId())));
                    String sql = String.format("select %s from %s where process_number = ? and is_deleted = 0 limit 1 ", String.join(",", columns), tableRef);
                    output.putAll(jdbcTemplate.queryForMap(sql, businessId));
                });
            }
        } else {
            throw new ServiceException(MessageFormat.format("根据formId获取OA流程相关数据服务失败：{0}", outputR.getMsg()));
        }
        return output;
    }

    @Override
    public List<Flawpending> selectDeptFlawpendingList(Flawpending flawpending) {
        return flawpendingMapper.selectDeptFlawpendingList(flawpending);
    }

    @Override
    public Optional<Flawpending> queryFlowInstanceId(String flowInstanceId){
        if(StringUtils.isEmpty(flowInstanceId)){
            return Optional.empty();
        }
        try{
            Flawpending flawpending =getOne(new LambdaQueryWrapper<Flawpending>()
                    .eq(Flawpending::getFlowInstanceId,flowInstanceId)
                    .eq(Flawpending::getIsDeleted,0)
                    .last("limit 1"));
            return Optional.ofNullable(flawpending);
        }catch (Exception e){
            return Optional.empty();
        }
    }

    @Override
    public boolean changeFocStatus(String flowInstanceId){
        LambdaQueryWrapper<Flawpending> queryWrapper =new LambdaQueryWrapper<>();
        queryWrapper.eq(Flawpending::getFlowInstanceId,flowInstanceId).eq(Flawpending::getIsDeleted,0);
        Flawpending flawpending = flawpendingMapper.selectOne(queryWrapper);
        if (flawpending == null || (flawpending.getBillFlag() != null && "9".equals(flawpending.getBillFlag()))) {
            log.info("没有需要更新的值，或标记为已处理（getBillFlag=9）");
            return true;
        }else{
            flawpending.setBillFlag("9");
            int result = flawpendingMapper.updateById(flawpending);
            if (result > 0) {
                log.info("成功更新瑕疵记录，flowInstanceId: {}", flowInstanceId);

                // 调用QualitySamplingService更新瑕疵确认状态
                String samplingTaskNo = flawpending.getSamplingTaskNo();
                String isXcFlag = flawpending.getIsXcFlag();
                if (StringUtils.isNotEmpty(samplingTaskNo) && StringUtils.isNotEmpty(isXcFlag)) {
                    try {
                        boolean updateResult = qualitySamplingService.updateDefectConfirmation(samplingTaskNo, isXcFlag);
                        if (!updateResult) {
                            log.warn("更新QualitySamplingInfo瑕疵确认状态失败，但不影响主要流程，samplingTaskNo: {}", samplingTaskNo);
                        }
                    } catch (Exception e) {
                        log.error("调用QualitySamplingService更新瑕疵确认状态时发生异常，samplingTaskNo: {}", samplingTaskNo, e);
                    }
                }

                return true;
            } else {
                log.warn("更新瑕疵记录失败，flowInstanceId: {}", flowInstanceId);
                return false;
            }
        }
    }

    /**
     * 生成并保存新的 Flawpending 对象
     *
     * @param flawpending 原始对象
     * @param suffix      新单据的后缀（如 -1, -2, -3）
     * @param nodeId      新节点 ID  数据库中的currentNodeId
     * @param nodeName    新节点名称  数据库中的currentNodeName
     * @param remark      备注信息
     */
    private void generateAndSaveFlawpending(Flawpending flawpending, String suffix,
                                            String nodeId, String nodeName, String remark) {
        String originalProcessNumber = flawpending.getProcessNumber();
        String newProcessNumber = "";
        // 生成新单据的单据号
        if (originalProcessNumber != null && originalProcessNumber.contains("XC")) {
            newProcessNumber = replaceFirstSuffixAfterXC(originalProcessNumber, this::findMaxSuffixByPrefix);
        }

        Flawpending newFlawpending = new Flawpending();
        BeanUtils.copyProperties(flawpending,newFlawpending);

        newFlawpending.setId(null);
        newFlawpending.setPreNodeName(null);
        newFlawpending.setAppealReason(null);
        newFlawpending.setAppealType(null);
        newFlawpending.setFlowInstanceId(null);
        newFlawpending.setXcNodeDesc(null);
        newFlawpending.setProcessNumber(newProcessNumber);
        newFlawpending.setCreateBy("FOC_SYSTEM");
        newFlawpending.setRemark(remark);
        newFlawpending.setCurrentNodeId(nodeId);
        newFlawpending.setCurrentNodeName(nodeName);
        newFlawpending.setIsOperationPostAppeal(null);
        newFlawpending.setIsSecondAppeal(null);
        newFlawpending.setIsFinalApproveAppeal(null);
        newFlawpending.setIsDirectorApproveAppeal(null);
        newFlawpending.setDirectorOpinion(null);
        newFlawpending.setFinalOpinion(null);
        newFlawpending.setIsXcFlag("1");
        newFlawpending.setBillFlag("0");
        newFlawpending.setIsQualityAccident("0");

        LambdaQueryWrapper<Flawpending> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Flawpending::getProcessNumber, newProcessNumber)
                .eq(Flawpending::getIsDeleted, 0);
        Flawpending existing = getOne(queryWrapper);

        if (existing == null) {
            String approver = epmpendingTurnoverService.findApproverByDocumentNumberAndBussNodeId(newFlawpending.getDocumentNumber(), nodeId);
            // 将生成的单据丢入目标人的瑕疵代办中
            newFlawpending.setOwnerId(approver);
            // 获取owner_name, document_dept, document_team, my_dept,my_team
            FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(approver, SecurityConstants.INNER).getData();
            newFlawpending.setOwnerName(sysUser.getNickName());
            newFlawpending.setMyDept(sysUser.getMyDept());
            newFlawpending.setMyTeam(sysUser.getMyTeam());
            // 对my_team_xc进行判断赋值
            if ("审核部".equals(newFlawpending.getMyDept())) {
                String myPost = sysUser.getMyPost();
                if ("实习生".equals(myPost)) {
                    newFlawpending.setMyTeamXc("实习生");
                } else if (myPost != null && !myPost.endsWith("经理")) {
                    newFlawpending.setMyTeamXc("审核员");
                } else {
                    newFlawpending.setMyTeamXc("总账");
                }
            } else {
                newFlawpending.setMyTeamXc("总账");
            }

//            insertFlawpending(newFlawpending);

            // 根据documentNumber获取document_type_code
            String documentTypeCode = getDocumentTypeCodeByDocumentNumber(flawpending.getDocumentNumber());

            // 根据document_type_code获取DocumentDept和DocumentTeam
            if (documentTypeCode != null) {
                Map<String, String> deptAndTeam = getDocumentDeptAndTeamByTypeCode(documentTypeCode);
                newFlawpending.setDocumentDept(deptAndTeam.get("documentDept"));
                newFlawpending.setDocumentTeam(deptAndTeam.get("documentTeam"));
            }
            // 使用 MyBatis Plus 的 save 方法直接插入数据
            boolean result = super.save(newFlawpending);
            if (!result) {
                throw new ServiceException("插入新瑕疵单失败，单据号：" + newFlawpending.getProcessNumber());
            }

            // 查询原始流程号对应的子表数据
            LambdaQueryWrapper<FlawpendingInfo> infoQueryWrapper = new LambdaQueryWrapper<>();
            infoQueryWrapper.eq(FlawpendingInfo::getProcessNumber, originalProcessNumber)
                    .eq(FlawpendingInfo::getIsDeleted, "0");
            List<FlawpendingInfo> originalInfos = flawpendingInfoService.list(infoQueryWrapper);

            // 复制并插入新的子表数据
            for (FlawpendingInfo originalInfo : originalInfos) {
                // 检查是否已存在相同ProcessNumber、OwnerId、cheakPoint且isDeleted为0的数据
                LambdaQueryWrapper<FlawpendingInfo> existingInfoQueryWrapper = new LambdaQueryWrapper<>();
                existingInfoQueryWrapper.eq(FlawpendingInfo::getProcessNumber, newProcessNumber)
                        .eq(FlawpendingInfo::getOwnerId, approver)
                        .eq(FlawpendingInfo::getCheakPoint, originalInfo.getCheakPoint())
                        .eq(FlawpendingInfo::getIsDeleted, "0");
                FlawpendingInfo existingInfo = flawpendingInfoService.getOne(existingInfoQueryWrapper);

                if (existingInfo == null) {
                    FlawpendingInfo newInfo = new FlawpendingInfo();
                    BeanUtils.copyProperties(originalInfo, newInfo);
                    newInfo.setId(null);
                    newInfo.setProcessNumber(newProcessNumber);
                    newInfo.setOwnerId(approver);
                    newInfo.setLoopIssueMajorType(null);
                    newInfo.setLoopIssueMidType(null);
                    newInfo.setLoopIssueMinorType(null);
                    newInfo.setLoopReason(null);
                    newInfo.setVersion(0L);
                    flawpendingInfoService.save(newInfo);
                } else {
                    log.warn("流程号为 {}，负责人为 {}，校验点为 {} 的瑕疵分析信息已存在，跳过插入操作",
                            newProcessNumber, approver, originalInfo.getCheakPoint());
                }
            }
        }
    }

    private Integer findMaxSuffixByPrefix(String prefix) {
        List<Flawpending> list = this.baseMapper.selectList(new LambdaQueryWrapper<Flawpending>()
                .likeRight(Flawpending::getProcessNumber, prefix)
                .eq(Flawpending::getIsDeleted, 0));  // 添加逻辑删除条件

        return list.stream()
                .map(Flawpending::getProcessNumber)
                .filter(Objects::nonNull)
                .map(processNum -> {
                    if (processNum.startsWith(prefix)) {
                        String suffixStr = processNum.substring(prefix.length());
                        try {
                            return Integer.parseInt(suffixStr);
                        } catch (NumberFormatException e) {
                            return 0;
                        }
                    }
                    return 0;
                })
                .max(Integer::compareTo)
                .orElse(0);
    }


    /**
     * 用来发送客服邮件
     *
     */
    private void sendEmail(String documentNumber){
        String Name =epmpendingService.getName(documentNumber);
        remoteFopSystemService.sendEmail(documentNumber,Name,SecurityConstants.INNER);
    }

    public String getJumpStatus(String num) {
        // 1. 查询缺陷待办记录
        LambdaQueryWrapper<Flawpending> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Flawpending::getProcessNumber, num)
                .eq(Flawpending::getIsDeleted, 0);

        Flawpending flawpending = getOne(queryWrapper);

        // 2. 先判断缺陷单状态是否为0（优先级最高）
        if (flawpending != null && "0".equals(flawpending.getBillFlag())) {
            return "不可跳转";
        }

        // 3. 查询流程待办任务
        FlowQueryVo flowQueryVo = new FlowQueryVo();
        flowQueryVo.setPageNum(1);
        flowQueryVo.setPageSize(500);

        TableDataInfo<FlowTodoVo> getTodoList = remoteFlowTaskService.getTodoList(
                String.valueOf(1),
                String.valueOf(500),
                flowQueryVo,
                SecurityConstants.INNER
        );

        // 4. 提取业务ID列表
        List<String> businessIds = new ArrayList<>();
        if (getTodoList != null) {
            List<FlowTodoVo> flowTodoVoList = getTodoList.getRows();
            if (CollectionUtils.isNotEmpty(flowTodoVoList)) {
                for (FlowTodoVo item : flowTodoVoList) {
                    if (item.getBusinessId() != null) {
                        businessIds.add(item.getBusinessId());
                    }
                }
            }
        }

        // 5. 判断跳转状态
        return businessIds.contains(num) ? "跳转主任待办" : "仅查看";
    }

    @Override
    public ProInfoVo getNumInfo(String num) {
        // 业务逻辑，返回ProInfoVo对象
        ProInfoVo proInfoVo = new ProInfoVo();

        //获取id
        LambdaQueryWrapper<Flawpending> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Flawpending::getProcessNumber, num)
                .eq(Flawpending::getIsDeleted, 0);
        Flawpending flawpending = getOne(queryWrapper);
        proInfoVo.setId(flawpending.getId());


        //获取其他信息
        FlowQueryVo flowQueryVo = new FlowQueryVo();
        flowQueryVo.setPageNum(1);
        flowQueryVo.setPageSize(500);

        TableDataInfo<FlowTodoVo> getTodoList = remoteFlowTaskService.getTodoList(
                String.valueOf(1),
                String.valueOf(500),
                flowQueryVo,
                SecurityConstants.INNER
        );

        if(getTodoList !=null){
            List<FlowTodoVo> flowTodoVoList = getTodoList.getRows();
            if(CollectionUtils.isNotEmpty(flowTodoVoList)){
                for(FlowTodoVo item : flowTodoVoList){
                    if(num.equals(item.getBusinessId())){
                        proInfoVo.setNextNodeName(item.getNodeName());
                        proInfoVo.setTaskId(item.getTaskId());
                        proInfoVo.setTaskNodeId(item.getNodeId());
                        proInfoVo.setCreateByOa(item.getCreateBy());
                        proInfoVo.setCreateByTxt(item.getCreateByTxt());
                        proInfoVo.setCreateTimeOa(item.getCreateTime());
                        break;
                    }
                }
            }
        }

        // 设置属性值
        return proInfoVo;
    }

    /**
     * 根据documentNumber获取document_type_code
     * @param documentNumber 单据编号
     * @return document_type_code
     */
    private String getDocumentTypeCodeByDocumentNumber(String documentNumber) {
        try {
            String sql = "SELECT document_type_code FROM work_epmpending_flow WHERE document_number = ? AND is_deleted = 0 LIMIT 1";
            return jdbcTemplate.queryForObject(sql, String.class, documentNumber);
        } catch (Exception e) {
            log.warn("根据documentNumber获取document_type_code失败: {}", documentNumber, e);
            return null;
        }
    }

    /**
     * 根据document_type_code获取DocumentDept和DocumentTeam
     * @param documentTypeCode 单据类型编码
     * @return 包含documentDept和documentTeam的Map
     */
    private Map<String, String> getDocumentDeptAndTeamByTypeCode(String documentTypeCode) {
        Map<String, String> result = new HashMap<>();
        try {
            String sql = "SELECT document_dept, document_team FROM work_documen_mdata WHERE document_type_code = ? AND is_deleted = 0 LIMIT 1";
            Map<String, Object> map = jdbcTemplate.queryForMap(sql, documentTypeCode);

            result.put("documentDept", map.get("document_dept") != null ? map.get("document_dept").toString() : null);
            result.put("documentTeam", map.get("document_team") != null ? map.get("document_team").toString() : null);
        } catch (Exception e) {
            log.warn("根据document_type_code获取DocumentDept和DocumentTeam失败: {}", documentTypeCode, e);
        }
        return result;
    }

    /**
     * 处理抽检任务逻辑
     *
     * @param flawpending 瑕疵代办对象
     */
    private void updateQuaSamTask(Flawpending flawpending) {
        // 检查sampling_task_no是否为空
        String samplingTaskNo = flawpending.getSamplingTaskNo();
        if (StringUtils.isEmpty(samplingTaskNo)) {
            log.info("抽检任务单号为空，无需处理");
            return;
        }

        try {
            // 使用sampling_task_no在QualitySamplingInfo表中查找唯一记录
            LambdaQueryWrapper<QualitySamplingInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(QualitySamplingInfo::getSamplingTaskNo, samplingTaskNo);
            queryWrapper.eq(QualitySamplingInfo::getIsDeleted, '0');
            List<QualitySamplingInfo> samplingInfoList = qualitySamplingInfoService.list(queryWrapper);

            if (CollUtil.isEmpty(samplingInfoList)) {
                log.warn("未找到对应的抽检任务信息，任务单号：{}", samplingTaskNo);
                return;
            }

            if (samplingInfoList.size() > 1) {
                log.warn("找到多个抽检任务信息，任务单号：{}", samplingTaskNo);
                return;
            }

            // 获取唯一的抽检信息记录
            QualitySamplingInfo qualitySamplingInfo = samplingInfoList.getFirst();

            // 将是否抽检人瑕疵设置为1
            qualitySamplingInfo.setIsSamplerDefect("1");
            qualitySamplingInfo.setUpdateTime(DateUtils.getNowDate());

            // 使用MyBatis Plus更新记录
            boolean updated = qualitySamplingInfoService.updateById(qualitySamplingInfo);

            if (updated) {
                log.info("抽检任务处理成功，任务单号：{}，记录ID：{}", samplingTaskNo, qualitySamplingInfo.getId());
            } else {
                log.error("抽检任务更新失败，任务单号：{}", samplingTaskNo);
                throw new ServiceException("抽检任务更新失败");
            }

        } catch (Exception e) {
            log.error("处理抽检任务时发生异常，任务单号：{}", samplingTaskNo, e);
            throw new ServiceException("处理抽检任务失败: " + e.getMessage());
        }
    }
}

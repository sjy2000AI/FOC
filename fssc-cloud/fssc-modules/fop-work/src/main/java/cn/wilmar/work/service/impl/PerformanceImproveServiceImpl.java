package cn.wilmar.work.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.*;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.api.RemoteFlowFormDataService;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.RemoteSysFormService;
import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.api.domain.vo.FlowCfgOAFieldsVo;
import cn.wilmar.flowable.api.domain.vo.FlowStartVo;
import cn.wilmar.work.domain.*;
import cn.wilmar.work.domain.vo.TaskTotalVo;
import cn.wilmar.work.mapper.FlawpendingMapper;
import cn.wilmar.work.mapper.PerformanceImproveInfoMapper;
import cn.wilmar.work.service.*;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.PerformanceImproveMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.aop.framework.AopContext;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;


/**
 * 绩效改进Service业务层处理
 * 
 * @author lujunda
 * @date 2025-10-29
 */
@Service
public class PerformanceImproveServiceImpl extends ServiceImpl<PerformanceImproveMapper, PerformanceImprove> implements IPerformanceImproveService
{
    @Value("${performance.formId}")
    private  String formId;

    public static final String ERROR_MSG = "单据号：%s：【OA报错描述：%s】";

    @Autowired
    private PerformanceImproveMapper performanceImproveMapper;

    @Autowired
    private PerformanceImproveInfoMapper performanceImproveInfoMapper;

    @Autowired
    private FlawpendingMapper flawpendingMapper;

    @Autowired
    private IPerformanceCheckpointService performanceCheckpointService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private RemoteSysFormService sysFormService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private RemoteFlowFormDataService flowFormDataService;

    @Autowired
    private RemoteFlowInstanceService flowInstanceService;

    @Autowired
    private IWorkDocumenMdataService workDocumentMdataService;

    @Autowired
    private TaskTotalService taskTotalService;

    @Autowired
    private IPerformanceIndexService performanceIndexService;
    private static final Logger log = LoggerFactory.getLogger(PerformanceImproveServiceImpl.class);

    // 添加缓存字段
    private volatile Set<String> cachedValidCombinations = null;
    private volatile long lastCacheUpdate = 0;
    private static final long CACHE_TTL = 5 * 60 * 1000; // 5分钟缓存时间

    /**
     * 获取有效的考核指标组合（带缓存）
     * @return 有效的考核指标组合列表
     */
    private Set<String> getValidCombinationsWithCache() {
        long currentTime = System.currentTimeMillis();

        // 检查缓存是否过期或为空
        if (cachedValidCombinations == null || (currentTime - lastCacheUpdate) > CACHE_TTL) {
            synchronized (this) {
                // 双重检查锁定
                if (cachedValidCombinations == null || (currentTime - lastCacheUpdate) > CACHE_TTL) {
                    try {
                        // 获取所有有效的考核指标编码
                        List<String> allIndexSns = performanceIndexService.getAllEvaluationIndexId();
                        log.info("获取所有有效的考核指标编码，{}", allIndexSns);

                        // 根据指标编码获取有效的考核指标描述组合
                        cachedValidCombinations = performanceIndexService.getValidEvaluationIndexCombinations(allIndexSns)
                                .stream()
                                .filter(StringUtils::isNotEmpty)
                                .collect(Collectors.toSet());

                        lastCacheUpdate = currentTime;
                        log.info("更新考核指标组合缓存,{}", cachedValidCombinations);
                    } catch (Exception e) {
                        log.error("获取考核指标组合失败", e);
                        return Collections.emptySet();
                    }
                }
            }
        }

        return cachedValidCombinations;
    }

    /**
     * 根据id查询
     * 
     * @param id 绩效改进主键
     * @return 绩效改进
     */
    @Slave
    @Override
    public PerformanceImprove selectPerformanceImproveById(String id) {
        LambdaQueryWrapper<PerformanceImprove> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceImprove::getId, id)
            .orderByDesc(PerformanceImprove::getCreateTime)
            .last("limit 1");
        return performanceImproveMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param performanceImprove 绩效改进
     * @return 绩效改进
     */
    @Slave
    @Override
    public List<PerformanceImprove> selectPerformanceImproveList(PerformanceImprove performanceImprove) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<PerformanceImprove> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(performanceImprove.getXxx()), PerformanceImprove::getXxx, performanceImprove.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return performanceImproveMapper.selectPerformanceImproveList(performanceImprove);
    }

    /**
     * 新增
     * 
     * @param performanceImprove 绩效改进
     * @return 结果
     */
    @Override
    public boolean insertPerformanceImprove(PerformanceImprove performanceImprove) {
        performanceImprove.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceImprove);
    }

    /**
     * 修改
     * 
     * @param performanceImprove 绩效改进
     * @return 结果
     */
    @Override
    public boolean updatePerformanceImprove(PerformanceImprove performanceImprove)
    {
        performanceImprove.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceImprove);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效改进主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceImproveByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 绩效改进主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceImproveById(String id)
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
    @Override
    @Transactional
    public String importPerformanceImprove(List<PerformanceImprove> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //去除两行示例行
        dataList.removeFirst();
        dataList.removeFirst();

        // 1.对数据进行预处理，清理空格换行等字符
        preprocessPerformanceImproveData(dataList);

        // 2.获取对应校验规则列表
        PerformanceCheckpoint queryParam = new PerformanceCheckpoint();
        queryParam.setPageCode("performanceImprove");
        List<PerformanceCheckpoint> checkpointList = performanceCheckpointService.selectPerformancecheckpointList(queryParam);

        // 过滤出已禁用的规则(isDisabled为1的规则)
        List<PerformanceCheckpoint> disabledCheckpoints = checkpointList.stream()
                .filter(checkpoint -> "1".equals(checkpoint.getIsDisabled()))
                .toList();

        // 3.对数据进行校验
        // 先过滤出需要校验的规则(isDisabled为0的规则)
        List<PerformanceCheckpoint> activeCheckpoints = checkpointList.stream()
                .filter(checkpoint -> "0".equals(checkpoint.getIsDisabled()))
                .toList();

        boolean hasStrongControlError = false; // 是否存在强控错误

        // 对每个校验规则进行处理
        for (int i = 0; i < activeCheckpoints.size(); i++) {
            PerformanceCheckpoint checkpoint = activeCheckpoints.get(i);
            String columnName = checkpoint.getColumnName();
            Map<String, List<Integer>> errorMap = new HashMap<>(); // 错误信息 -> 行号列表

            // 对所有数据行进行校验
            for (int j = 0; j < dataList.size(); j++) {
                PerformanceImprove data = dataList.get(j);
                String result = "";

                // 对"员工ID"字段进行校验
                 if ("员工ID".equals(columnName)) {
                     result = validateOwnerId(data);
                 }
                 // 对"姓名"字段进行校验
                 else if ("姓名".equals(columnName)) {
                     result = validateUserNameConsistency(data);
                 }
                 // 对"考核周期"字段进行校验
                 else if ("考核周期".equals(columnName)) {
                     result = validateEvaluationCycle(data);
                 }
                 // 对"日均标准单处理量（绩效目标）"字段进行校验
                 else if ("日均标准单处理量（绩效目标）".equals(columnName)) {
                     result = validateNumericField(data,"日均标准单处理量（绩效目标）");
                 }
                 // 对"日均标准单处理量（绩效目标）"字段进行校验
                 else if ("日均标准单处理量（绩效完成）".equals(columnName)) {
                     result = validateNumericField(data,"日均标准单处理量（绩效完成）");
                 }
                 // 对"单据类型"字段进行校验
                 else if ("单据类型".equals(columnName)) {
                     result = validateDocumentType(data);
                 }
                 // 对"目标错误率"字段进行校验
                 else if ("目标错误率".equals(columnName)) {
                     result = validatePercentageField(data,"目标错误率");
                 }
                 // 对"实际错误率"字段进行校验
                 else if ("实际错误率".equals(columnName)) {
                     result = validatePercentageField(data,"实际错误率");
                 }
                 // 对"不达标项目"字段进行校验
                 else if ("不达标项目".equals(columnName)) {
                     result = validateNonCompliantItem(data);
                 }
                 // 对"连续不达标月数"字段进行校验
                 else if ("连续不达标月数".equals(columnName)) {
                     result = validateNumericField(data,"连续不达标月数");
                 }
                 // 对"绩效表现不达标描述"字段进行校验
                 else if ("绩效表现不达标描述".equals(columnName)) {
                     String nonCompliantDesc = data.getNonCompliantDesc();
                     if (StringUtils.isEmpty(nonCompliantDesc)) {
                         result = "绩效表现不达标描述不能为空";
                     }
                 }

                // 如果有校验错误，记录行号和错误信息
                if (StringUtils.isNotEmpty(result)) {
                    // 将行号添加到对应错误信息的列表中
                    errorMap.computeIfAbsent(result, k -> new ArrayList<>()).add(j + 4); // +4因为去除了2行示例数据，且序号从1开始
                }
            }

            // 构建校验结果字符串
            StringBuilder checkOutcome = new StringBuilder();
            for (Map.Entry<String, List<Integer>> entry : errorMap.entrySet()) {
                String errorMsg = entry.getKey();
                List<Integer> rowNumbers = entry.getValue();

                // 合并连续的行号
                String rowRange = mergeRowNumbers(rowNumbers);

                // 所有项都作为强控项处理
                checkOutcome.append("!序号").append(rowRange).append(" ").append(errorMsg).append(";");
                if (!rowNumbers.isEmpty()) {
                    hasStrongControlError = false;
                }
            }

            // 去掉末尾的分号
            if (!checkOutcome.isEmpty()) {
                checkOutcome.deleteCharAt(checkOutcome.length() - 1);
            }

            // 将校验结果赋值给对应规则的checkOutcome字段
            checkpoint.setCheckOutcome(checkOutcome.toString());
        }

        // 更新校验规则列表到数据库
        for (PerformanceCheckpoint checkpoint : activeCheckpoints) {
            log.info("更新校验规则：{}", checkpoint);
            performanceCheckpointService.updatePerformancecheckpoint(checkpoint);
        }

        // 清空已禁用规则的校验结果
        for (PerformanceCheckpoint checkpoint : disabledCheckpoints) {
            checkpoint.setCheckOutcome("");
            performanceCheckpointService.updatePerformancecheckpoint(checkpoint);
        }

        // 如果存在强控错误，则不允许继续导入
        if (hasStrongControlError) {
            throw new ServiceException("存在强控项校验不通过，请修正后重新导入！");
        }

        //为每条数据设置唯一的改进计划单号
        try {
            for (PerformanceImprove data : dataList) {
                String improveNumber = remoteFopSystemService.getCodeFromNotice("performanceImprove", SecurityConstants.INNER).getData();
                data.setImproveNumber(improveNumber);
            }
        } catch (Exception e) {
            log.error("生成改进计划单号失败", e);
            throw new ServiceException("生成改进计划单号失败: " + e.getMessage());
        }

        //mp批量插入，使用事务
        try{
            // 先对数据按 evaluationCycle 去重，避免重复删除操作
            Set<Date> uniqueEvaluationCycles = dataList.stream()
                    .map(PerformanceImprove::getEvaluationCycle)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            // 删除相同考核周期且billFlag为1的数据
            for (Date evaluationCycle : uniqueEvaluationCycles) {
                LambdaQueryWrapper<PerformanceImprove> deleteWrapper = new LambdaQueryWrapper<>();
                deleteWrapper.eq(PerformanceImprove::getEvaluationCycle, evaluationCycle)
                        .eq(PerformanceImprove::getBillFlag, 0);
                super.remove(deleteWrapper);
            }


            // 为每条数据查找最近的历史改进记录
            Date currentDate = new Date();
            for (PerformanceImprove data : dataList) {
                LambdaQueryWrapper<PerformanceImprove> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(PerformanceImprove::getOwnerId, data.getOwnerId())
                        .eq(PerformanceImprove::getDocumentTypeDesc, data.getDocumentTypeDesc()) // 单据类型相同
                        .lt(PerformanceImprove::getEvaluationCycle, currentDate) // 小于当前日期的历史数据
                        .orderByDesc(PerformanceImprove::getEvaluationCycle)   // 按日期倒序排列
                        .last("LIMIT 1"); // 只取最近的一个

                PerformanceImprove histImprovement = this.getOne(queryWrapper);
                if (histImprovement != null) {
                    // 修复：只取需要的字段信息，而不是整个对象的toString()
                    if (histImprovement.getEvaluationCycle() != null) {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
                        data.setHistImprovement(sdf.format(histImprovement.getEvaluationCycle()));
                    } else {
                        data.setHistImprovement("无");
                    }
                } else {
                    data.setHistImprovement("无");
                }
            }
            // 更新主表数据
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    /**
     * 提交绩效改进数据
     * @param dataList 绩效改进数据列表
     * @return 处理结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submitPerformanceImprove(List<PerformanceImprove> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return "没有数据需要处理";
        }

        // 2.获取对应校验规则列表
        PerformanceCheckpoint queryParam = new PerformanceCheckpoint();
        queryParam.setPageCode("performanceImprove");
        List<PerformanceCheckpoint> checkpointList = performanceCheckpointService.selectPerformancecheckpointList(queryParam);

        // 过滤出已禁用的规则(isDisabled为1的规则)
        List<PerformanceCheckpoint> disabledCheckpoints = checkpointList.stream()
                .filter(checkpoint -> "1".equals(checkpoint.getIsDisabled()))
                .toList();

        // 3.对数据进行校验
        // 先过滤出需要校验的规则(isDisabled为0的规则)
        List<PerformanceCheckpoint> activeCheckpoints = checkpointList.stream()
                .filter(checkpoint -> "0".equals(checkpoint.getIsDisabled()))
                .toList();

        boolean hasStrongControlError = false; // 是否存在强控错误

        // 对每个校验规则进行校验
        for (int i = 0; i < activeCheckpoints.size(); i++) {
            PerformanceCheckpoint checkpoint = activeCheckpoints.get(i);
            String columnName = checkpoint.getColumnName();
            Map<String, List<Integer>> errorMap = new HashMap<>(); // 错误信息 -> 行号列表

            // 对所有数据行进行校验
            for (int j = 0; j < dataList.size(); j++) {
                PerformanceImprove data = dataList.get(j);
                String result = "";

                // 添加空值检查
                if (data == null) {
                    result = "数据行为空";
                } else {
                    // 对"员工ID"字段进行校验
                    if ("员工ID".equals(columnName)) {
                        result = validateOwnerId(data);
                    }
                    // 对"姓名"字段进行校验
                    else if ("姓名".equals(columnName)) {
                        result = validateUserNameConsistency(data);
                    }
                    // 对"考核周期"字段进行校验
                    else if ("考核周期".equals(columnName)) {
                        result = validateEvaluationCycle(data);
                    }
                    // 对"日均标准单处理量（绩效目标）"字段进行校验
                    else if ("日均标准单处理量（绩效目标）".equals(columnName)) {
                        result = validateNumericField(data, "日均标准单处理量（绩效目标）");
                    }
                    // 对"日均标准单处理量（绩效完成）"字段进行校验
                    else if ("日均标准单处理量（绩效完成）".equals(columnName)) {
                        result = validateNumericField(data, "日均标准单处理量（绩效完成）");
                    }
                    // 对"单据类型"字段进行校验
                    else if ("单据类型".equals(columnName)) {
                        result = validateDocumentType(data);
                    }
                    // 对"目标错误率"字段进行校验
                    else if ("目标错误率".equals(columnName)) {
                        result = validatePercentageField(data, "目标错误率");
                    }
                    // 对"实际错误率"字段进行校验
                    else if ("实际错误率".equals(columnName)) {
                        result = validatePercentageField(data, "实际错误率");
                    }
                    // 对"不达标项目"字段进行校验
                    else if ("不达标项目".equals(columnName)) {
                        result = validateNonCompliantItem(data);
                    }
                    // 对"连续不达标月数"字段进行校验
                    else if ("连续不达标月数".equals(columnName)) {
                        result = validateNumericField(data, "连续不达标月数");
                    }
                    // 对"绩效表现不达标描述"字段进行校验
                    else if ("绩效表现不达标描述".equals(columnName)) {
                        String nonCompliantDesc = data.getNonCompliantDesc();
                        if (StringUtils.isEmpty(nonCompliantDesc)) {
                            result = "绩效表现不达标描述不能为空";
                        }
                    }
                }

                // 如果有校验错误，记录行号和错误信息
                if (StringUtils.isNotEmpty(result)) {
                    // 将行号添加到对应错误信息的列表中
                    errorMap.computeIfAbsent(result, k -> new ArrayList<>()).add(j + 1); // 序号从1开始
                }
            }

            // 构建校验结果字符串
            StringBuilder checkOutcome = new StringBuilder();
            for (Map.Entry<String, List<Integer>> entry : errorMap.entrySet()) {
                String errorMsg = entry.getKey();
                List<Integer> rowNumbers = entry.getValue();

                // 合并连续的行号
                String rowRange = mergeRowNumbers(rowNumbers);

                // 所有项都作为强控项处理
                checkOutcome.append("!序号").append(rowRange).append(" ").append(errorMsg).append(";");
                if (!rowNumbers.isEmpty()) {
                    hasStrongControlError = true;
                }
            }

            // 去掉末尾的分号
            if (!checkOutcome.isEmpty()) {
                checkOutcome.deleteCharAt(checkOutcome.length() - 1);
            }

            // 将校验结果赋值给对应规则的checkOutcome字段
            checkpoint.setCheckOutcome(checkOutcome.toString());
        }

        // 如果存在强控错误，则不允许继续提交
        if (hasStrongControlError) {
            // 即使有强控错误，也需要更新校验点表
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            // 开启新事务更新校验点表
            // 通过AopContext获取当前代理对象，确保REQUIRES_NEW事务生效
            IPerformanceImproveService proxy = (IPerformanceImproveService) AopContext.currentProxy();
            proxy.updateCheckpointTable(activeCheckpoints, disabledCheckpoints);

            throw new ServiceException("存在强控项校验不通过，请修正后重新提交！");
        }

        // 没有强控错误，将所有数据的billFlag设置为'1'  转到综合组
        for (PerformanceImprove data : dataList) {
            data.setBillFlag("1");

            // 设置OA表单ID
            data.setFormId(Integer.valueOf(formId));

            // 设置OA矩阵组别编码及相关用户信息
            try {
                FopSysUser ownerUser = remoteFopSystemService.getUserByUserCode(data.getOwnerId(), SecurityConstants.INNER).getData();
                if (ownerUser != null) {
                    String myDept = ownerUser.getMyDept();
                    String myTeam = ownerUser.getMyTeam();
                    String myPost = ownerUser.getMyPost();

                    data.setMyDept(myDept);
                    data.setMyTeam(myTeam);

                    if (StringUtils.isNotEmpty(myPost) && myPost.equals("实习生")) {
                        data.setEvaluationTeam("103345660000000002");
                    } else if (StringUtils.isNotEmpty(myTeam) && myTeam.equals("稽核组")) {
                        data.setEvaluationTeam("1203652868195778561");
                    } else if (StringUtils.isNotEmpty(myPost) && myPost.contains("经理")) {
                        data.setEvaluationTeam("1203655243178475526");
                    } else {
                        data.setEvaluationTeam("103345660000000001");
                    }
                }
            } catch (Exception e) {
                log.warn("获取用户信息失败，员工号：{}，错误：{}", data.getOwnerId(), e.getMessage());
            }
        }

        // 批量更新数据和校验点表
        try {
            // 更新校验规则列表到数据库（无论主表是否成功都要更新）
            for (PerformanceCheckpoint checkpoint : activeCheckpoints) {
                performanceCheckpointService.updatePerformancecheckpoint(checkpoint);
            }

            // 清空已禁用规则的校验结果
            for (PerformanceCheckpoint checkpoint : disabledCheckpoints) {
                checkpoint.setCheckOutcome("");
                performanceCheckpointService.updatePerformancecheckpoint(checkpoint);
            }

            // 更新主表数据
            this.updateBatchById(dataList);
        } catch (Exception e) {
            // 即使主表更新失败，也要确保校验点表已更新
            log.error("更新主表数据失败，但校验点表已更新", e);
            throw new ServiceException("提交失败: " + e.getMessage());
        }

        return "提交成功";
    }


    /**
     * 数据预处理：清理字符串字段中的空格、换行等字符
     * @param dataList 所有导入的数据
     */
    private void preprocessPerformanceImproveData(List<PerformanceImprove> dataList) {
        for (PerformanceImprove data : dataList) {
            // 清理所有字符串字段
            data.setImproveNumber(cleanData(data.getImproveNumber()));
            data.setOwnerId(cleanData(data.getOwnerId()));
            data.setUserName(cleanData(data.getUserName()));
            data.setEvaluationTeam(cleanData(data.getEvaluationTeam()));
            data.setDocumentTypeDesc(cleanData(data.getDocumentTypeDesc()));
            data.setNonCompliantDesc(cleanData(data.getNonCompliantDesc()));
            data.setCauseAnalysisDesc(cleanData(data.getCauseAnalysisDesc()));
            data.setNoCauseAnalysisDesc(cleanData(data.getNoCauseAnalysisDesc()));
            data.setImproveMethods(cleanData(data.getImproveMethods()));
            data.setBillFlag(cleanData(data.getBillFlag()));
        }
    }

    /**
     * 清理数据中的空格、换行等字符
     * @param input 输入字符串
     * @return 清理后的字符串
     */
    public String cleanData(String input) {
        if (input == null) return null;
        return input.replace("\t", "")
                .replace("\r", "")
                .replace("\n", "")
                .trim();
    }

    /**
     * 合并行号列表为连续区间表示
     * @param rowNumbers 行号列表
     * @return 合并后的行号表示字符串
     */
    private String mergeRowNumbers(List<Integer> rowNumbers) {
        if (rowNumbers == null || rowNumbers.isEmpty()) {
            return "";
        }

        // 排序行号
        Collections.sort(rowNumbers);

        List<String> ranges = new ArrayList<>();
        int start = rowNumbers.getFirst();
        int end = start;

        for (int i = 1; i < rowNumbers.size(); i++) {
            int current = rowNumbers.get(i);
            if (current == end + 1) {
                // 连续的行号
                end = current;
            } else {
                // 不连续，保存当前区间
                if (start == end) {
                    ranges.add(String.valueOf(start));
                } else {
                    ranges.add(start + "-" + end);
                }
                // 开始新区间
                start = current;
                end = current;
            }
        }

        // 添加最后一个区间
        if (start == end) {
            ranges.add(String.valueOf(start));
        } else {
            ranges.add(start + "-" + end);
        }

        return String.join("、", ranges);
    }

    /**
     * 校验姓名与系统内员工号对应名称的一致性（强控项）
     * @param data 绩效数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateUserNameConsistency(PerformanceImprove data) {
        String ownerId = data.getOwnerId();
        String dataUserName = data.getUserName();

        // 检查必要字段是否存在
        if (StringUtils.isEmpty(ownerId)) {
            return "员工号不能为空";
        }

        if (StringUtils.isEmpty(dataUserName)) {
            return "姓名不能为空";
        }

        try {
            // 通过员工号获取系统用户信息
            FopSysUser user = remoteFopSystemService.getUserByUserCode(ownerId, SecurityConstants.INNER).getData();
            if (user == null) {
                return "系统中未找到员工号为" + ownerId + "的用户信息";
            }

            String systemUserName = user.getNickName(); // 假设FopSysUser中有userName字段
            if (StringUtils.isEmpty(systemUserName)) {
                return "系统中员工号为" + ownerId + "的用户未配置姓名信息";
            }

            // 比较姓名信息是否一致（强控项）
            if (!dataUserName.equals(systemUserName)) {
                return "员工号" + ownerId + "对应的系统姓名(" + systemUserName + ")与填写的姓名(" + dataUserName + ")不一致";
            }
        } catch (Exception e) {
            log.warn("获取用户信息失败，员工号：{}，错误：{}", ownerId, e.getMessage());
            return "系统异常，无法验证员工号与姓名的一致性";
        }

        return "";
    }

    /**
     * 校验员工ID字段
     * @param data 绩效改进数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateOwnerId(PerformanceImprove data) {
        String ownerId = data.getOwnerId();

        // 检查必要字段是否存在
        if (StringUtils.isEmpty(ownerId)) {
            return "员工ID不能为空";
        }

        try {
            // 通过员工号获取系统用户信息
            FopSysUser user = remoteFopSystemService.getUserByUserCode(ownerId, SecurityConstants.INNER).getData();
            if (user == null) {
                return "系统中未找到员工号为" + ownerId + "的用户信息";
            }

            // 设置员工所属小组信息
            if (StringUtils.isNotEmpty(user.getMyTeam())) {
                data.setEvaluationTeam(user.getMyTeam());
            } else {
                return "员工号为" + ownerId + "的用户未配置小组信息";
            }
        } catch (Exception e) {
            log.warn("获取用户信息失败，员工号：{}，错误：{}", ownerId, e.getMessage());
            return "系统异常，无法验证员工ID的有效性";
        }

        return "";
    }

    /**
     * 校验考核周期字段
     * @param data 绩效改进数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateEvaluationCycle(PerformanceImprove data) {
        Date evaluationCycle = data.getEvaluationCycle();

        // 检查必要字段是否存在
        if (evaluationCycle == null) {
            return "考核周期不能为空";
        }

        // 校验日期格式是否符合 yyyy-MM 格式
        try {
            // 使用 SimpleDateFormat 校验日期格式
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM");
            sdf.setLenient(false);
            String dateStr = sdf.format(evaluationCycle);

            // 验证是否能正确解析回日期对象
            Date parsedDate = sdf.parse(dateStr);
            if (!parsedDate.equals(evaluationCycle)) {
                return "考核周期格式不正确，应为yyyy-MM格式";
            }
        } catch (Exception e) {
            return "考核周期格式不正确，应为yyyy-MM格式";
        }

        return "";
    }

    /**
     * 校验数字字段
     * @param data 绩效改进数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateNumericField(PerformanceImprove data, String fieldName) {
        BigDecimal fieldValue = null;

        // 根据字段名称获取对应字段的值
        switch (fieldName) {
            case "日均标准单处理量（绩效目标）":
                fieldValue = data.getDayDocumentStandCountTarget();
                break;
            case "日均标准单处理量（绩效完成）":
                fieldValue = data.getDayDocumentStandCountFinished();
            case "连续不达标月数":
                fieldValue = data.getNonCompliantMonth();
                break;
            default:
                return ""; // 不支持的字段
        }

        // 检查必要字段是否存在
        if (fieldValue == null) {
            return fieldName + "不能为空";
        }

        // 校验是否为负数
        if (fieldValue.signum() < 0) {
            return fieldName + "不能为负数";
        }

        return "";
    }

    /**
     * 校验百分比字段
     * @param data 绩效改进数据
     * @param fieldName 字段名称
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validatePercentageField(PerformanceImprove data, String fieldName) {
        BigDecimal fieldValue = null;
        String fieldValueStr = null;

        // 根据字段名称获取对应字段的值
        switch (fieldName) {
            case "目标错误率":
                fieldValue = data.getErrorPercentTarget(); // 此处原代码错误地试图赋给String
                if (fieldValue != null) {
                    fieldValueStr = fieldValue.toString();
                }
                break;
            case "实际错误率":
                fieldValue = data.getErrorPercentFinished(); // 同上
                if (fieldValue != null) {
                    fieldValueStr = fieldValue.toString();
                }
                break;
            default:
                return ""; // 不支持的字段
        }

        // 检查必要字段是否存在
        if (StringUtils.isEmpty(fieldValueStr)) {
            return fieldName + "不能为空";
        }

        try {
            // 处理带百分号的数据
            if (fieldValueStr.endsWith("%")) {
                // 移除百分号并转换为小数
                String numericPart = fieldValueStr.substring(0, fieldValueStr.length() - 1);
                fieldValue = new BigDecimal(numericPart).divide(new BigDecimal("100"), 6, BigDecimal.ROUND_HALF_UP);
            } else {
                // 直接转换为BigDecimal
                fieldValue = new BigDecimal(fieldValueStr);
                // 如果值大于1，可能是百分比形式输入但未加百分号
                if (fieldValue.compareTo(BigDecimal.ONE) > 0) {
                    fieldValue = fieldValue.divide(new BigDecimal("100"), 6, BigDecimal.ROUND_HALF_UP);
                }
            }

            // 根据字段名称设置处理后的值
            switch (fieldName) {
                case "目标错误率":
                    data.setErrorPercentTarget(fieldValue);
                    break;
                case "实际错误率":
                    data.setErrorPercentFinished(fieldValue);
                    break;
            }

            // 校验是否为负数
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }

            // 校验小数位数是否超过4位
            if (fieldValue.scale() > 4) {
                return fieldName + "小数点后最多保留4位";
            }

            // 校验是否超过100%
            if (fieldValue.compareTo(new BigDecimal("1")) > 0) {
                return fieldName + "不能超过100%";
            }

        } catch (NumberFormatException e) {
            return fieldName + "必须为有效数字格式";
        } catch (Exception e) {
            return fieldName + "格式不正确";
        }

        return "";
    }

    /**
     * 校验单据类型字段
     *
     * @param data 绩效改进数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateDocumentType(PerformanceImprove data) {
        String documentTypeDesc = data.getDocumentTypeDesc();

        // 检查必要字段是否存在
        if (StringUtils.isEmpty(documentTypeDesc)) {
            return "单据类型不能为空";
        }

        try {
            // 调用 IWorkDocumentMdataService 获取所有 document_type_desc 并去重
            Set<String> validDocumentTypes = workDocumentMdataService.getAllDocumentTypes()
                    .stream()
                    .filter(StringUtils::isNotEmpty)
                    .collect(Collectors.toSet());

            // 判断当前数据中的 documentTypeDesc 是否在有效范围内
            if (!validDocumentTypes.contains(documentTypeDesc)) {
                return "无效的单据类型: " + documentTypeDesc;
            }
        } catch (Exception e) {
            log.warn("获取单据类型列表失败，错误：{}", e.getMessage());
            return "系统异常，无法验证单据类型的合法性";
        }

        return "";
    }

    /**
     * 校验不达标项目字段
     *
     * @param data 绩效改进数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateNonCompliantItem(PerformanceImprove data) {
        String nonCompliantItem = data.getNonCompliantItem();

        // 检查必要字段是否存在
        if (StringUtils.isEmpty(nonCompliantItem)) {
            return "不达标项目不能为空";
        }

        try {
            // 按换行符分割多个不达标项目（处理多种换行符）
            String[] items = nonCompliantItem.split("[\\r\\n]+");
            List<String> itemLines = Arrays.stream(items)
                    .map(String::trim)
                    .filter(StringUtils::isNotEmpty)
                    .toList();

            if (itemLines.isEmpty()) {
                return "不达标项目不能为空";
            }

            // 获取缓存的有效考核指标组合
            Set<String> validCombinations = getValidCombinationsWithCache();

            if (validCombinations.isEmpty()) {
                log.warn("有效考核指标组合为空，请检查数据源");
                return "系统异常，无法获取有效的考核指标组合";
            }

            log.info("有效考核指标组合：{}", validCombinations);
            // 检查每个不达标项目是否在有效范围内
            for (String item : itemLines) {
                if (!validCombinations.contains(item)) {
                    return "无效的不达标项目: " + item;
                }
            }
        } catch (Exception e) {
            log.warn("获取考核指标列表失败，错误：{}", e.getMessage());
            return "系统异常，无法验证不达标项目的合法性";
        }

        return "";
    }


    /**
     * 更新校验点表（独立事务）
     * @param activeCheckpoints 激活的校验点
     * @param disabledCheckpoints 禁用的校验点
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    @Override
    public void updateCheckpointTable(List<PerformanceCheckpoint> activeCheckpoints, List<PerformanceCheckpoint> disabledCheckpoints) {
        // 更新激活的校验点
        for (PerformanceCheckpoint checkpoint : activeCheckpoints) {
            performanceCheckpointService.updatePerformancecheckpoint(checkpoint);
        }

        // 清空禁用校验点的校验结果
        for (PerformanceCheckpoint checkpoint : disabledCheckpoints) {
            checkpoint.setCheckOutcome("");
            performanceCheckpointService.updatePerformancecheckpoint(checkpoint);
        }
    }

    /**
     * 综合岗提交绩效改进数据
     * @param performanceImprove 绩效改进数据列表
     * @return 处理结果
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public String genSubmitPerformanceImprove(PerformanceImprove performanceImprove) {
        // 1. 定义保存点：用于OA失败时回滚主表更新
        String improveNumber = performanceImprove.getImproveNumber();

        try {
            // 设置OA表单ID
            performanceImprove.setFormId(Integer.valueOf(formId));
            // 设置OA矩阵组别编码
            FopSysUser ownerUser = remoteFopSystemService.getUserByUserCode(performanceImprove.getOwnerId(),
                    SecurityConstants.INNER).getData();
            if (ownerUser != null) {
                String myDept = ownerUser.getMyDept();
                String myTeam = ownerUser.getMyTeam();
                String myPost = ownerUser.getMyPost();

                performanceImprove.setMyDept(myDept);
                performanceImprove.setMyTeam(myTeam);
                if (StringUtils.isNotEmpty(myPost) && myPost.equals("实习生")) {
                    performanceImprove.setEvaluationTeam("103345660000000002");
                } else if (StringUtils.isNotEmpty(myTeam) && myTeam.equals("稽核组")) {
                    performanceImprove.setEvaluationTeam("1203652868195778561");
                } else if (StringUtils.isNotEmpty(myPost) && myPost.contains("经理")) {
                    performanceImprove.setEvaluationTeam("1203655243178475526");
                } else {
                    performanceImprove.setEvaluationTeam("103345660000000001");
                }
            }

            // 先保存 performanceImprove 到数据库
            boolean saved = this.updateById(performanceImprove);
            if (!saved) {
                log.warn("更新绩效改进数据失败，ID：{}", performanceImprove.getId());
                throw new ServiceException("数据更新失败");
            }

            // 4. 调用OA流程
            boolean oaSuccess;
            // billflag为草稿状态 即为0 就创建OA流程
            String nodeType = StringUtils.equalsAny(performanceImprove.getBillFlag(),"1") ? "0" : null;
            if (OaNodeType.CREATE.getCode().equals(nodeType)) {
                // 如果是初次的话就发起流程
                oaSuccess = startProc(performanceImprove);
            } else {
                // 不然就重提
                oaSuccess = resubmit(performanceImprove);
            }
            if (!oaSuccess) {
                throw new ServiceException("创建流程失败");
            }

            // 5. OA流程创建成功后，流转到主任审核保存
            boolean updated = update(new LambdaUpdateWrapper<PerformanceImprove>()
                    .set(PerformanceImprove::getBillFlag, "2")
                    .eq(PerformanceImprove::getId, performanceImprove.getId()));

            if (!updated) {
                log.warn("更新绩效改进数据失败，ID：{}", performanceImprove.getId());
                throw new ServiceException("数据更新失败");
            }

            return "";

        } catch (Exception e) {
            log.error("审核提交失败，业务单号：{}", improveNumber, e);
            // 6. OA失败/其他异常：回滚到保存点（主表数据恢复）
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw new ServiceException("创建流程失败：" + e.getMessage());
        }
    }

    /**
     * 释放主表行锁：通过"无意义更新"触发InnoDB锁检查，主动释放无用锁
     * @param improveNumber 业务单号（确保操作当前业务的主表行，触发锁检查）
     */
    private void releaseMainTableRowLock(String improveNumber) {
        // 执行"空更新"：更新一个无关字段（如last_modify_time），不影响业务逻辑
        // 目的是让InnoDB检测到"当前事务已无未完成的行修改需求"，释放行锁
        this.update(new LambdaUpdateWrapper<PerformanceImprove>()
                .set(PerformanceImprove::getUpdateTime, new Date()) // 冗余字段，仅用于触发锁检查
                .eq(PerformanceImprove::getImproveNumber, improveNumber)
                .eq(PerformanceImprove::getIsDeleted, 0)); // 必加逻辑删除条件，避免误操作
    }

    @Override
    public List<PerformanceImprove> selectDeptPerformanceImproveList(PerformanceImprove performanceImprove) {
        return performanceImproveMapper.selectDeptPerformanceImproveList(performanceImprove);
    }

    @Override
    @Transactional
    public void refreshAchievements(List<PerformanceImprove> performanceImproves) {
        // 初筛：只处理billFlag为5的记录，减少操作量
        List<PerformanceImprove> filteredRecords = performanceImproves.stream()
                .filter(record -> "5".equals(record.getBillFlag()))
                .toList();

        for (PerformanceImprove mainRecord : filteredRecords) {
            // 根据improveNumber查询所有子表记录
            List<PerformanceImproveInfo> subRecords = performanceImproveInfoMapper.selectByImproveNumber(mainRecord.getImproveNumber());

            log.info("处理业务单号{},获取到的子表记录：{}", mainRecord.getImproveNumber(), subRecords);

            // 准备主表信息供子表使用
            String documentTypeDesc = mainRecord.getDocumentTypeDesc();
            String userName = mainRecord.getUserName();

            // 存储各阶段信息用于主表拼接
            List<String> phaseList = new ArrayList<>();
            List<String> completionList = new ArrayList<>();
            List<String> resultList = new ArrayList<>();

            // 循环处理每个子表记录
            for (PerformanceImproveInfo subRecord : subRecords) {
                // 构造TaskTotalVo查询条件
                TaskTotalVo taskTotalVo = new TaskTotalVo();
                taskTotalVo.setName(userName);
                taskTotalVo.setDocumentTypeDesc(documentTypeDesc);
                taskTotalVo.setStartDate(formatDate(subRecord.getStageStartTime()));
                taskTotalVo.setEndDate(formatDate(subRecord.getStageEndTime()));

                // 调用getTotal方法获取审单数量
                List<LinkedHashMap<String, Object>> totalData = null;
                try {
                    totalData = taskTotalService.getTotal(taskTotalVo);
                } catch (Exception e) {
                    log.error("获取审单数量异常，用户昵称：{}", userName, e);
                    continue;
                }

                if (totalData != null && !totalData.isEmpty()) {
                    Map<String, Object> data = totalData.getFirst();
                    Object toalObj = data.get("toal");

                    if (toalObj != null) {
                        BigDecimal currentCount = new BigDecimal(toalObj.toString());

                        // 根据改进维度处理 - 分别处理不同维度
                        String improveDimension = subRecord.getImproveDimension();

                        if ("高效运营-处理量".equals(improveDimension)) {
                            // 处理量维度：使用实际获取的数量
                            subRecord.setPhaseDocumentStandCountFinished(currentCount);

                            // 拼接达成情况字符串
                            BigDecimal targetCount = subRecord.getPhaseDocumentStandCountTarget();
                            String completionStr = "当前值" + currentCount + "/目标值" + targetCount;
                            subRecord.setPhaseGoalCompletion(completionStr);

                            // 设置结果
                            if (targetCount != null && currentCount.compareTo(targetCount) >= 0) {
                                subRecord.setPhaseResult("达成目标");
                            } else {
                                subRecord.setPhaseResult("未达成目标");
                            }

                            // 设置绩效改进阶段
                            String phaseStr = formatDate(subRecord.getStageStartTime()) + "-" +
                                    formatDate(subRecord.getStageEndTime());
                            subRecord.setPerformanceImprovePhase(phaseStr);

                        } else if ("高效运营-错误率".equals(improveDimension)) {
                            // 错误率维度：重新计算错误率
                            // 查询瑕疵表获取错误数据 - 使用时间段限制
                            LambdaQueryWrapper<Flawpending> flawWrapper = new LambdaQueryWrapper<>();
                            flawWrapper.eq(Flawpending::getOwnerName, mainRecord.getUserName())
                                    .ge(Flawpending::getApproveTime, combineDateTime(subRecord.getStageStartTime(), "00:00:00"))  // approveTime >= 阶段开始时间(00:00:00)
                                    .le(Flawpending::getApproveTime, combineDateTime(subRecord.getStageEndTime(), "23:59:59"))    // approveTime <= 阶段结束时间(23:59:59)
                                    // 核心新增：billFlag 不等于 "9"  或  billFlag等于"9"且isXcFlag等于"1"
                                    .and(wrapper -> wrapper.ne(Flawpending::getBillFlag, "9")
                                            .or(wrapper2 -> wrapper2.eq(Flawpending::getBillFlag, "9")
                                                    .eq(Flawpending::getIsXcFlag, "1")));

                            // 统计满足条件的瑕疵记录数量
                            long errorCount = flawpendingMapper.selectCount(flawWrapper);

                            BigDecimal totalCount = new BigDecimal(toalObj.toString()); // 总处理量

                            // 计算错误率
                            BigDecimal errorRate;
                            if (totalCount.compareTo(BigDecimal.ZERO) > 0) {
                                errorRate = new BigDecimal(errorCount).divide(totalCount, 6, RoundingMode.HALF_UP);
                            } else {
                                errorRate = BigDecimal.ZERO;
                            }

                            // 设置当前值 - 这是错误率，不是处理量
                            subRecord.setPhaseDocumentStandCountFinished(errorRate);

                            // 拼接达成情况字符串
                            BigDecimal targetRate = subRecord.getPhaseDocumentStandCountTarget();
                            String formattedErrorRate = String.format("%.4f", errorRate); // 使用4位小数以保持精度
                            String formattedTargetRate = targetRate != null ? String.format("%.4f", targetRate) : "0.0000";
                            String completionStr = "当前值" + formattedErrorRate + "/目标值" + formattedTargetRate;
                            subRecord.setPhaseGoalCompletion(completionStr);

                            // 设置结果 - 错误率低于等于目标值时达成目标
                            if (targetRate != null && errorRate.compareTo(targetRate) <= 0) {
                                subRecord.setPhaseResult("达成目标");
                            } else {
                                subRecord.setPhaseResult("未达成目标");
                            }

                            // 设置绩效改进阶段
                            String phaseStr = formatDate(subRecord.getStageStartTime()) + "-" +
                                    formatDate(subRecord.getStageEndTime());
                            subRecord.setPerformanceImprovePhase(phaseStr);
                        }
                    }
                } else {
                    // 当获取的数据为空时，记录日志并跳过当前记录的处理
                    log.warn("获取审单数量为空，跳过当前记录处理，用户昵称：{}", userName);
                    continue; // 跳过当前子记录的处理，继续处理下一个子记录
                }

                // 保存子表更新 - 每个子记录处理完后单独更新
                performanceImproveInfoMapper.updatePerformanceImproveInfo(subRecord);

                // 收集阶段信息用于主表拼接
                String stagePeriod = formatDate(subRecord.getStageStartTime()) + "-" +
                        formatDate(subRecord.getStageEndTime());
                phaseList.add("阶段" + (phaseList.size() + 1) + "：" + stagePeriod);

                if (subRecord.getPhaseGoalCompletion() != null) {
                    completionList.add("阶段" + (completionList.size() + 1) + "：" + subRecord.getPhaseGoalCompletion());
                }

                if (subRecord.getPhaseResult() != null) {
                    resultList.add("阶段" + (resultList.size() + 1) + "：" + subRecord.getPhaseResult());
                }
            }

            // 拼接主表字段
            if (!phaseList.isEmpty()) {
                mainRecord.setPerformanceImprovementPhase(String.join("\n", phaseList));
            }

            if (!completionList.isEmpty()) {
                mainRecord.setPhaseGoalCompletion(String.join("\n", completionList));
            }

            if (!resultList.isEmpty()) {
                mainRecord.setImprovementOutcome(String.join("\n", resultList));
            }

            // 更新主表
            boolean updateResult = this.updateById(mainRecord);
            if (!updateResult) {
                log.warn("主表更新失败，improveNumber: {}", mainRecord.getImproveNumber());
            }
        }
    }

    private String formatDate(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        return sdf.format(date);
    }


    /**
     * OA发起事务
     * @param performanceImprove 绩效改进数据列表
     * @return 处理结果
     */
    public boolean startProc(PerformanceImprove performanceImprove) {
        boolean saveDraftFlag = this.saveDraft(performanceImprove, ProcessConstants.Status.IN_PROCESS.getState());
        if (!saveDraftFlag) {
            String msg = MessageFormat.format("保存流程表单的公共数据和流程参数失败，业务单号：{0}", performanceImprove.getImproveNumber());
            log.error(msg);
            throw new ServiceException(msg);
        }
        FlowStartVo flowVo = new FlowStartVo();
        // 在综合岗初次提交的时候 FormId一定是空的
        flowVo.setFormId(performanceImprove.getFormId());
        flowVo.setProcType("NP03");
        flowVo.setBusinessType("NP0301");
        flowVo.setBusinessTypeTxt("绩效改进流程");
        flowVo.setBukrs("WX");
        flowVo.setOrgId("-");
        flowVo.setBusinessId(performanceImprove.getImproveNumber());
        FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(performanceImprove.getOwnerId(), SecurityConstants.INNER).getData();
        flowVo.setCreateBy(sysUser.getUserName());
        flowVo.setCreateByTxt(sysUser.getNickName());
        flowVo.setApplicant(sysUser.getUserName());
        flowVo.setApplicantTxt(sysUser.getNickName());
        R<String> resultR = flowInstanceService.startProc(flowVo, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == resultR.getCode()) {
            // 用新事务更新，避免长期持有锁  更新OA传回来的数据
            updateFlowInstanceId(performanceImprove.getImproveNumber(), resultR.getData());
            return true;
        } else {
            log.error(String.format(ERROR_MSG, performanceImprove.getImproveNumber(), resultR.getMsg()));
            throw new ServiceException(String.format(ERROR_MSG, performanceImprove.getImproveNumber(), resultR.getMsg()));
        }
    }

    /**
     * OA重提事务
     * @param performanceImprove 绩效改进数据列表
     * @return 处理结果
     */
    public boolean resubmit(PerformanceImprove performanceImprove) {
        // 更新：流程表单的公共数据和流程参数
        boolean updateDraftFlag = this.updateDraft(performanceImprove, ProcessConstants.Status.IN_PROCESS.getState());
        if (!updateDraftFlag) {
            String msg = MessageFormat.format("保存流程表单的公共数据和流程参数失败，业务单号：{0}", performanceImprove.getImproveNumber());
            log.error(msg);
            throw new ServiceException(msg);
        }
        R<String> resultR = flowInstanceService.submitProcById(performanceImprove.getFlowInstanceId(), SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == resultR.getCode()) {
            //重新发起流程，不需要再更新公共表字段
            return true;
        } else {
            log.error("二次发起流程失败，业务单号：{}", performanceImprove.getImproveNumber());
            throw new ServiceException(MessageFormat.format("单据{0}二次发起流程失败，原因：{1}", performanceImprove.getImproveNumber(),
                    resultR.getMsg()));
        }
    }

    // 关键：设置传播级别为REQUIRES_NEW，确保开启独立事务
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void updateFlowInstanceId(String improveNumber, String flowInstanceId) {
        update(new LambdaUpdateWrapper<PerformanceImprove>()
                .set(PerformanceImprove::getFlowInstanceId, flowInstanceId)
                .eq(PerformanceImprove::getImproveNumber, improveNumber)
                .eq(PerformanceImprove::getIsDeleted, 0));
    }

    /*
    保存草稿
     */
    public boolean saveDraft(PerformanceImprove performanceImprove, String procStatus) {
        performanceImprove.setFormId(Integer.valueOf(formId));
        FlowFormData flowFormData = this.convertFlowFormData(performanceImprove, procStatus);
        R<Boolean> booleanR = flowFormDataService.saveOrUpdate(flowFormData, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS != booleanR.getCode()) {
            log.info("formData数据初始化成功");
        }
        return HttpStatus.SUCCESS == booleanR.getCode();
    }

    /*
        更新保存草稿
     */
    public boolean updateDraft(PerformanceImprove performanceImprove, String procStatus) {
        try{
            performanceImprove.setFormId(Integer.valueOf(formId));
            FlowFormData flowFormData = this.convertFlowFormData(performanceImprove, procStatus);
            R<Boolean> booleanR = flowFormDataService.updateByBId(flowFormData, SecurityConstants.INNER);

            if (HttpStatus.SUCCESS == booleanR.getCode()) {
                log.info("formData数据更新成功，业务单号：{}", performanceImprove.getImproveNumber());
                return Boolean.TRUE.equals(booleanR.getData());
            } else {
                log.error("formData数据更新失败，业务单号：{}，错误信息：{}",
                        performanceImprove.getImproveNumber(), booleanR.getMsg());
                return false;
            }
        } catch (Exception e) {
            log.error("更新草稿时发生异常，业务单号：{}", performanceImprove.getImproveNumber(), e);
            throw new ServiceException("保存流程表单的公共数据和流程参数失败，业务单号：" + performanceImprove.getImproveNumber() + "，原因：" + e.getMessage());
        }
    }

    /*
    保存草稿到数据库
     */
    public FlowFormData convertFlowFormData(PerformanceImprove performanceImprove, String procStatus){
        performanceImprove.setFlowParams(handleOaProcessFields(performanceImprove.getImproveNumber(),
                performanceImprove.getFormId(),performanceImprove.getEvaluationTeam()));
        FlowFormData flowFormData = new FlowFormData();
        flowFormData.setBusinessId(performanceImprove.getImproveNumber());
        flowFormData.setBukrs("WX");
        flowFormData.setFormId(performanceImprove.getFormId());
        flowFormData.setFormCode("NP03");
        flowFormData.setBusinessType("NP0323");
        flowFormData.setCommData(JSONUtil.toJsonStr(performanceImprove));
        flowFormData.setStatus(Integer.parseInt(procStatus));
        flowFormData.setFlowParams(JSONUtil.toJsonStr(performanceImprove.getFlowParams()));
        log.info("保存流程表单的公共数据：{}", flowFormData);
        return flowFormData;
    }

    /*
        从OA 根据formId 从远程服务获取OA字段配置信息
    */
    public Map<String, Object> handleOaProcessFields(String businessId, Integer formId, String evaluationTeam) {
        Map<String, Object> output = new HashMap<>();
        // 1. 优先放入传入的evaluationTeam（确保覆盖数据库值）
        if (StringUtils.isNotEmpty(evaluationTeam)) {
            output.put("evaluation_team", evaluationTeam); // 注意key要和OA期望的字段名一致
        }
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
                    fieldsVoList.forEach(fieldVo -> {
                        // 过滤掉evaluation_team字段（避免从数据库查，防止覆盖传入值）
                        if (!"evaluation_team".equals(fieldVo.getColumnRef())) {
                            columns.add(String.join(" as ", fieldVo.getColumnRef(), fieldVo.getFiledId()));
                        }
                    });
                    // 避免空列导致SQL语法错误
                    if (CollUtil.isEmpty(columns)) {
                        return;
                    }
                    // 保留FOR UPDATE触发当前读（确保其他字段是最新值）
                    String sql = String.format("select %s from %s where improve_number = ? and is_deleted = 0 limit 1 for update",
                            String.join(",", columns), tableRef);
                    Map<String, Object> dbData = jdbcTemplate.queryForMap(sql, businessId);
                    // 合并数据库数据（仅添加output中没有的键，确保evaluation_team不被覆盖）
                    dbData.forEach((key, value) -> {
                        if (!output.containsKey(key)) {
                            output.put(key, value);
                        }
                    });
                });
            }
        } else {
            throw new ServiceException(MessageFormat.format("根据formId获取OA流程相关数据服务失败：{0}", outputR.getMsg()));
        }
        return output;
    }

    /**
     * 合并日期和时间字符串
     * @param date 日期
     * @param time 时间字符串 格式: HH:mm:ss
     * @return 合并后的日期时间
     */
    private Date combineDateTime(Date date, String time) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String dateStr = sdf.format(date);
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(dateStr + " " + time);
        } catch (Exception e) {
            log.error("合并日期时间失败", e);
            return date; // 如果合并失败，返回原始日期
        }
    }

}

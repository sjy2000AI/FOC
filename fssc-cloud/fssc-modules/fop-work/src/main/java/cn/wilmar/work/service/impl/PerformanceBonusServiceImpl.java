package cn.wilmar.work.service.impl;

import java.math.RoundingMode;
import java.util.*;

import java.math.BigDecimal;
import cn.wilmar.work.domain.PerformanceCheckpoint;
import cn.wilmar.work.domain.PerformanceData;
import cn.wilmar.work.mapper.PerformanceDataMapper;
import cn.wilmar.work.service.IPerformanceCheckpointService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.PerformanceBonusMapper;
import cn.wilmar.work.domain.PerformanceBonus;
import cn.wilmar.work.service.IPerformanceBonusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.aop.framework.AopContext;

import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 绩效奖金Service业务层处理
 * 
 * @author lujunda
 * @date 2025-07-31
 */
@Service
public class PerformanceBonusServiceImpl extends ServiceImpl<PerformanceBonusMapper, PerformanceBonus> implements IPerformanceBonusService
{
    @Autowired
    private PerformanceBonusMapper performanceBonusMapper;

    @Autowired
    private IPerformanceCheckpointService performanceCheckpointService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private PerformanceDataMapper performanceDataMapper;
    private static final Logger log = LoggerFactory.getLogger(PerformanceBonusServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 绩效奖金主键
     * @return 绩效奖金
     */
    @Slave
    @Override
    public PerformanceBonus selectPerformanceBonusById(String id) {
        LambdaQueryWrapper<PerformanceBonus> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceBonus::getId, id)
            .orderByDesc(PerformanceBonus::getCreateTime)
            .last("limit 1");
        return performanceBonusMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param performanceBonus 绩效奖金
     * @return 绩效奖金
     */
    @Slave
    @Override
    public List<PerformanceBonus> selectPerformanceBonusList(PerformanceBonus performanceBonus) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<PerformanceBonus> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(performanceBonus.getXxx()), PerformanceBonus::getXxx, performanceBonus.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return performanceBonusMapper.selectPerformanceBonusList(performanceBonus);
    }

    /**
     * 新增
     * 
     * @param performanceBonus 绩效奖金
     * @return 结果
     */
    @Override
    public boolean insertPerformanceBonus(PerformanceBonus performanceBonus) {
        performanceBonus.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceBonus);
    }

    /**
     * 修改
     * 
     * @param performanceBonus 绩效奖金
     * @return 结果
     */
    @Override
    public boolean updatePerformanceBonus(PerformanceBonus performanceBonus)
    {
        performanceBonus.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceBonus);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效奖金主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceBonusByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 绩效奖金主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceBonusById(String id)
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
    public String importPerformanceBonus(List<PerformanceBonus> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //去除两行示例行
        dataList.removeFirst();
        dataList.removeFirst();
        // 2.获取对应校验规则列表
        PerformanceCheckpoint queryParam = new PerformanceCheckpoint();
        queryParam.setPageCode("performanceBonus");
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

        // 用于标记是否存在强控错误
        boolean hasStrongControlError = false;


        // 对每个校验规则进行处理
        for (int i = 0; i < activeCheckpoints.size(); i++) {
            PerformanceCheckpoint checkpoint = activeCheckpoints.get(i);
            String columnName = checkpoint.getColumnName();
            Map<String, List<Integer>> errorMap = new HashMap<>(); // 错误信息 -> 行号列表

            // 对所有数据行进行校验
            for (int j = 0; j < dataList.size(); j++) {
                PerformanceBonus data = dataList.get(j);
                String result = "";

                // 对"绩效奖金期间"字段进行校验
                if ("绩效奖金期间".equals(columnName)) {
                    result = validateBonusCycle(data, dataList);
                }
                // 对"部门"字段进行校验
                else if ("部门".equals(columnName)) {
                    result = validateDeptConsistency(data);
                }
                // 对"小组"字段进行校验
                else if ("小组".equals(columnName)) {
                    result = validateTeamConsistency(data);
                }
                // 对"用工性质"字段进行校验
                else if ("用工性质".equals(columnName)) {
                    result = validateEmploymentNature(data);
                }
                // 对"员工号"字段进行校验
                else if ("员工号".equals(columnName)) {
                    result = validateOwnerId(data, dataList);
                }
                // 对"姓名"字段进行校验
                else if ("姓名".equals(columnName)) {
                    result = validateUserName(data);
                }
                // 对"质量事故发生期间"字段进行校验
                else if ("质量事故发生期间".equals(columnName)) {
                    result = validateQualityAccidentDate(data);
                }
                // 对数字格式字段进行校验（2位小数）
                else if ("月审单错误标准单量（扣非审单）".equals(columnName) ||
                        "月度绩效考评奖金".equals(columnName) ||
                        "实习审单金额".equals(columnName) ||
                        "实习日补贴标准".equals(columnName) ||
                        "实习非审单补贴".equals(columnName) ||
                        "质量事故发生期间的月基本绩效奖金".equals(columnName) ||
                        "标准单单价".equals(columnName) ||
                        "月度审核核减金额".equals(columnName) ||
                        "质量瑕疵对应的核减金额".equals(columnName) ||
                        "月度考评绩效系数".equals(columnName)){
                    result = validateNumericField(data, columnName);
                }
                // 对"实习月度补贴总额"字段进行校验
                else if ("实习月度补贴总额".equals(columnName)) {
                    result = validateMonthInternshipSubsidyAmount(data);
                }
                // 对"月度核减绩效奖金"字段进行校验
                else if ("月度核减绩效奖金".equals(columnName)) {
                    result = validateMonthDeductionAmount(data);
                }
                // 对"月基本绩效奖金-审邮件"字段进行校验
                else if ("月基本绩效奖金-审邮件".equals(columnName)) {
                    result = validateMonthBonusStandMail(data);
                }
                // 对"月绩效奖金合计-审邮件"字段进行校验
                else if ("月绩效奖金合计-审邮件".equals(columnName)) {
                    result = validateMonthBonusTotalMail(data);
                }
                // 对"质量事故绩效扣款"字段进行校验
                else if ("质量事故绩效扣款".equals(columnName)) {
                    result = validateQualityAccidentBonus(data);
                }
                // 对"月处理有效标准单量"字段进行校验
                else if ("月处理有效标准单量".equals(columnName)) {
                    result = validateMonthDocumentAvaibleCount(data);
                }
                // 对"月基本绩效奖金-审单"字段进行校验
                else if ("月基本绩效奖金-审单".equals(columnName)) {
                    result = validateMonthBonus(data);
                }
                // 对"月绩效奖金合计-审单"字段进行校验
                else if ("月绩效奖金合计-审单".equals(columnName)) {
                    result = validateMonthBonusTotal(data);
                }
                // 对"月处理标准单量（扣非审单）"字段进行校验
                else if ("月处理标准单量（扣非审单）".equals(columnName)) {
                    result = validateMonthDocumentStandCount(data);
                }
                // 对"月标准工作日"字段进行校验
                else if ("月标准工作日".equals(columnName)) {
                    result = validateMonthWorkDays(data);
                }
                // 对"非审单天数"和"邮件处理的标准工作日"字段进行校验
                else if ("非审单天数".equals(columnName) || "邮件处理的标准工作日".equals(columnName)) {
                    result = validateWorkDaysField(data, columnName);
                }
                // 对"错误率"字段进行校验
                else if ("错误率".equals(columnName)) {
                    result = validateErrorPercentField(data);
                }
                // 对"错误率系数"字段进行校验
                else if ("错误率系数".equals(columnName)) {
                    result = validateErrorPercentParamField(data);
                }
                // 对"月度考评绩效系数"范围进行校验（弱控项）
                else if ("月度考评绩效系数".equals(columnName)) {
                    result = validateMonthEvaluationParamRange(data);
                }
                // 对"质量事故发生次数"和"邮件处理量"字段进行校验（正整数）
                else if ("质量事故发生次数".equals(columnName) || "邮件处理量".equals(columnName)) {
                    result = validatePositiveIntegerField(data, columnName);
                }
                // 对"质量事故扣款系数"字段进行校验
                else if ("质量事故扣款系数".equals(columnName)) {
                    result = validateQualityAccidentParamField(data);
                }
                // 对"参与考评岗位"字段进行校验
                else if ("参与考评岗位".equals(columnName)) {
                    result = validateEvaluationPosition(data);
                }
                // 对"绩效考评等级"字段进行校验
                else if ("绩效考评等级".equals(columnName)) {
                    result = validateEvaluationLevel(data);
                }
                // 可以在这里添加对其他字段的校验逻辑

                // 如果有校验错误，记录行号和错误信息
                if (StringUtils.isNotEmpty(result)) {
                    // 将行号添加到对应错误信息的列表中
                    errorMap.computeIfAbsent(result, k -> new ArrayList<>()).add(j + 5); // +3因为去除了2行示例数据，且序号从1开始
                }
            }

            // 构建校验结果字符串
            StringBuilder checkOutcome = new StringBuilder();
            for (Map.Entry<String, List<Integer>> entry : errorMap.entrySet()) {
                String errorMsg = entry.getKey();
                List<Integer> rowNumbers = entry.getValue();

                // 合并连续的行号
                String rowRange = mergeRowNumbers(rowNumbers);

                // 根据字段名判断是强控项还是弱控项
                boolean isStrongControl = "绩效奖金期间".equals(columnName) ||
                        "用工性质".equals(columnName) ||
                        "员工号".equals(columnName) ||
                        "姓名".equals(columnName)||
                        "月绩效奖金合计-审单".equals(columnName) ||
                        "月基本绩效奖金-审单".equals(columnName) ||
                        "月处理标准单量（扣非审单）".equals(columnName) ||
                        "月审单错误标准单量（扣非审单）".equals(columnName) ||
                        "月处理有效标准单量".equals(columnName) ||
                        "质量事故绩效扣款".equals(columnName) ||
                        "月绩效奖金合计-审邮件".equals(columnName) ||
                        "月基本绩效奖金-审邮件".equals(columnName) ||
                        "月度核减绩效奖金".equals(columnName) ||
                        "月度绩效考评奖金".equals(columnName) ||
                        "实习审单金额".equals(columnName) ||
                        "实习日补贴标准".equals(columnName) ||
                        "实习非审单补贴".equals(columnName) ||
                        "实习月度补贴总额".equals(columnName) ||
                        "月标准工作日".equals(columnName)||
                        "非审单天数".equals(columnName) ||
                        "邮件处理的标准工作日".equals(columnName)||
                        "错误率".equals(columnName)||
                        "标准单单价".equals(columnName) ||
                        "月度审核核减金额".equals(columnName) ||
                        "质量瑕疵对应的核减金额".equals(columnName) ||
                        "错误率系数".equals(columnName) ||
                        "质量事故发生次数".equals(columnName) ||
                        "邮件处理量".equals(columnName) ||
                        "质量事故发生期间".equals(columnName) ||
                        "质量事故扣款系数".equals(columnName) ||
                        "参与考评岗位".equals(columnName) ||
                        "绩效考评等级".equals(columnName) ||
                        ("月度考评绩效系数".equals(columnName) && !errorMsg.contains("不能大于2.00") && !errorMsg.contains("不能为负数"));
                if (isStrongControl) {
                    // 强控项，添加感叹号前缀
                    checkOutcome.append("!序号").append(rowRange).append(" ").append(errorMsg).append(";");
                    if (rowNumbers.size() > 0) { // 只有具体行的错误才算强控错误
                        hasStrongControlError = true;
                    }
                } else {
                    // 弱控项，添加问号前缀
                    checkOutcome.append("?序号").append(rowRange).append(" ").append(errorMsg).append(";");
                }
            }

            // 去掉末尾的分号
            if (checkOutcome.length() > 0) {
                checkOutcome.deleteCharAt(checkOutcome.length() - 1);
            }

            // 将校验结果赋值给对应规则的checkOutcome字段
            checkpoint.setCheckOutcome(checkOutcome.toString());
        }

        // 更新校验规则列表到数据库
        for (PerformanceCheckpoint checkpoint : activeCheckpoints) {
            performanceCheckpointService.updatePerformancecheckpoint(checkpoint);
        }

        // 清空已禁用规则的校验结果
        for (PerformanceCheckpoint checkpoint : disabledCheckpoints) {
            checkpoint.setCheckOutcome("");
            performanceCheckpointService.updatePerformancecheckpoint(checkpoint);
        }

        // 如果存在强控错误，则不允许继续导入
//        if (hasStrongControlError) {
//            throw new ServiceException("存在强控项校验不通过，请修正后重新导入！");
//        }

        //为所有数据设置同一批次号
        try {
            String batchId = remoteFopSystemService.getCodeFromNotice("performanceBonus", SecurityConstants.INNER).getData();
            for (PerformanceBonus data : dataList) {
                data.setBatchId(batchId);
            }
        } catch (Exception e) {
            log.error("生成批次号失败", e);
            throw new ServiceException("生成批次号失败: " + e.getMessage());
        }

        //mp批量插入，使用事务
        try{
            // 检查是否已存在同批次草稿数据
            if (!dataList.isEmpty()) {
                String batchId = dataList.getFirst().getBatchId();
                if (StringUtils.isNotEmpty(batchId) && batchId.length() >= 8) {
                    // 提取批次前缀，如PB202508
                    String batchPrefix = batchId.substring(0, 8);

                    try {
                        // 检查是否存在同批次草稿数据(billFlag=1)
                        List<PerformanceBonus> draftDataList = performanceBonusMapper.selectDraftDataByBatchPrefix(batchPrefix);

                        if (!draftDataList.isEmpty()) {
                            // 存在草稿数据，删除后插入新数据
                            performanceBonusMapper.deleteDraftDataByBatchPrefix(batchPrefix);
                        } else {
                            // 检查是否存在已提交或已发布的数据
                            List<PerformanceBonus> existingDataList = performanceBonusMapper.selectSubmittedOrPublishedDataByBatchPrefix(batchPrefix);

                            boolean hasSubmittedOrPublished = existingDataList.stream()
                                    .anyMatch(data -> "2".equals(data.getBillFlag()) || "3".equals(data.getBillFlag()));

                            if (hasSubmittedOrPublished) {
                                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                                return "请联系主任经理作废本月记录后重试";
                            }
                        }
                    } catch (Exception e) {
                        log.error("检查同批次数据时发生异常", e);
                        // 继续执行导入，不中断流程
                    }
                }
            }else {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return "请联系主任经理作废本月记录后重试";
            }

            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    /**
     * 提交绩效奖金数据
     * @param dataList 绩效奖金数据列表
     * @return 处理结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submitPerformanceBonus(List<PerformanceBonus> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return "没有数据需要处理";
        }

        // 2.获取对应校验规则列表
        PerformanceCheckpoint queryParam = new PerformanceCheckpoint();
        queryParam.setPageCode("performanceBonus");
        List<PerformanceCheckpoint> checkpointList = performanceCheckpointService.selectPerformancecheckpointList(queryParam);

        // 过滤出已禁用的规则(isDisabled为1的规则)
        List<PerformanceCheckpoint> disabledCheckpoints = checkpointList.stream()
                .filter(checkpoint -> "1".equals(checkpoint.getIsDisabled()))
                .collect(Collectors.toList());

        // 3.对数据进行校验
        // 先过滤出需要校验的规则(isDisabled为0的规则)
        List<PerformanceCheckpoint> activeCheckpoints = checkpointList.stream()
                .filter(checkpoint -> "0".equals(checkpoint.getIsDisabled()))
                .collect(Collectors.toList());

        boolean hasStrongControlError = false; // 是否存在强控错误

        // 对每个校验规则进行校验
        for (int i = 0; i < activeCheckpoints.size(); i++) {
            PerformanceCheckpoint checkpoint = activeCheckpoints.get(i);
            String columnName = checkpoint.getColumnName();
            Map<String, List<Integer>> errorMap = new HashMap<>(); // 错误信息 -> 行号列表

            // 对所有数据行进行校验
            for (int j = 0; j < dataList.size(); j++) {
                PerformanceBonus data = dataList.get(j);
                String result = "";

                // 添加空值检查
                if (data == null) {
                    result = "数据行为空";
                } else {
                    // 对"绩效奖金期间"字段进行校验
                    if ("绩效奖金期间".equals(columnName)) {
                        result = validateBonusCycle(data, dataList);
                    }
                    // 对"部门"字段进行校验
                    else if ("部门".equals(columnName)) {
                        result = validateDeptConsistency(data);
                    }
                    // 对"小组"字段进行校验
                    else if ("小组".equals(columnName)) {
                        result = validateTeamConsistency(data);
                    }
                    // 对"用工性质"字段进行校验
                    else if ("用工性质".equals(columnName)) {
                        result = validateEmploymentNature(data);
                    }
                    // 对"员工号"字段进行校验
                    else if ("员工号".equals(columnName)) {
                        result = validateOwnerId(data, dataList);
                    }
                    // 对"姓名"字段进行校验
                    else if ("姓名".equals(columnName)) {
                        result = validateUserName(data);
                    }
                    // 对"质量事故发生期间"字段进行校验
                    else if ("质量事故发生期间".equals(columnName)) {
                        result = validateQualityAccidentDate(data);
                    }
                    // 对数字格式字段进行校验（2位小数）
                    else if ("月审单错误标准单量（扣非审单）".equals(columnName) ||
                            "月度绩效考评奖金".equals(columnName) ||
                            "实习审单金额".equals(columnName) ||
                            "实习日补贴标准".equals(columnName) ||
                            "实习非审单补贴".equals(columnName) ||
                            "质量事故发生期间的月基本绩效奖金".equals(columnName) ||
                            "标准单单价".equals(columnName) ||
                            "月度审核核减金额".equals(columnName) ||
                            "质量瑕疵对应的核减金额".equals(columnName) ||
                            "月度考评绩效系数".equals(columnName)){
                        result = validateNumericField(data, columnName);
                    }
                    // 对"实习月度补贴总额"字段进行校验
                    else if ("实习月度补贴总额".equals(columnName)) {
                        result = validateMonthInternshipSubsidyAmount(data);
                    }
                    // 对"月度核减绩效奖金"字段进行校验
                    else if ("月度核减绩效奖金".equals(columnName)) {
                        result = validateMonthDeductionAmount(data);
                    }
                    // 对"月基本绩效奖金-审邮件"字段进行校验
                    else if ("月基本绩效奖金-审邮件".equals(columnName)) {
                        result = validateMonthBonusStandMail(data);
                    }
                    // 对"月绩效奖金合计-审邮件"字段进行校验
                    else if ("月绩效奖金合计-审邮件".equals(columnName)) {
                        result = validateMonthBonusTotalMail(data);
                    }
                    // 对"质量事故绩效扣款"字段进行校验
                    else if ("质量事故绩效扣款".equals(columnName)) {
                        result = validateQualityAccidentBonus(data);
                    }
                    // 对"月处理有效标准单量"字段进行校验
                    else if ("月处理有效标准单量".equals(columnName)) {
                        result = validateMonthDocumentAvaibleCount(data);
                    }
                    // 对"月基本绩效奖金-审单"字段进行校验
                    else if ("月基本绩效奖金-审单".equals(columnName)) {
                        result = validateMonthBonus(data);
                    }
                    // 对"月绩效奖金合计-审单"字段进行校验
                    else if ("月绩效奖金合计-审单".equals(columnName)) {
                        result = validateMonthBonusTotal(data);
                    }
                    // 对"月处理标准单量（扣非审单）"字段进行校验
                    else if ("月处理标准单量（扣非审单）".equals(columnName)) {
                        result = validateMonthDocumentStandCount(data);
                    }
                    // 对"月标准工作日"字段进行校验
                    else if ("月标准工作日".equals(columnName)) {
                        result = validateMonthWorkDays(data);
                    }
                    // 对"非审单天数"和"邮件处理的标准工作日"字段进行校验
                    else if ("非审单天数".equals(columnName) || "邮件处理的标准工作日".equals(columnName)) {
                        result = validateWorkDaysField(data, columnName);
                    }
                    // 对"错误率"字段进行校验
                    else if ("错误率".equals(columnName)) {
                        result = validateErrorPercentField(data);
                    }
                    // 对"错误率系数"字段进行校验
                    else if ("错误率系数".equals(columnName)) {
                        result = validateErrorPercentParamField(data);
                    }
                    // 对"月度考评绩效系数"范围进行校验（弱控项）
                    else if ("月度考评绩效系数".equals(columnName)) {
                        result = validateMonthEvaluationParamRange(data);
                    }
                    // 对"质量事故发生次数"和"邮件处理量"字段进行校验（正整数）
                    else if ("质量事故发生次数".equals(columnName) || "邮件处理量".equals(columnName)) {
                        result = validatePositiveIntegerField(data, columnName);
                    }
                    // 对"质量事故扣款系数"字段进行校验
                    else if ("质量事故扣款系数".equals(columnName)) {
                        result = validateQualityAccidentParamField(data);
                    }
                    // 对"参与考评岗位"字段进行校验
                    else if ("参与考评岗位".equals(columnName)) {
                        result = validateEvaluationPosition(data);
                    }
                    // 对"绩效考评等级"字段进行校验
                    else if ("绩效考评等级".equals(columnName)) {
                        result = validateEvaluationLevel(data);
                    }
                }

                // 如果有校验错误，记录行号和错误信息
                if (StringUtils.isNotEmpty(result)) {
                    // 将行号添加到对应错误信息的列表中
                    errorMap.computeIfAbsent(result, k -> new ArrayList<>()).add(j + 2); // +2因为序号从1开始，且没有示例数据
                }
            }

            // 构建校验结果字符串
            StringBuilder checkOutcome = new StringBuilder();
            for (Map.Entry<String, List<Integer>> entry : errorMap.entrySet()) {
                String errorMsg = entry.getKey();
                List<Integer> rowNumbers = entry.getValue();

                // 合并连续的行号
                String rowRange = mergeRowNumbers(rowNumbers);

                // 根据字段名判断是强控项还是弱控项
                boolean isStrongControl = "绩效奖金期间".equals(columnName) ||
                        "用工性质".equals(columnName) ||
                        "员工号".equals(columnName) ||
                        "姓名".equals(columnName)||
                        "月绩效奖金合计-审单".equals(columnName) ||
                        "月基本绩效奖金-审单".equals(columnName) ||
                        "月处理标准单量（扣非审单）".equals(columnName) ||
                        "月审单错误标准单量（扣非审单）".equals(columnName) ||
                        "月处理有效标准单量".equals(columnName) ||
                        "质量事故绩效扣款".equals(columnName) ||
                        "月绩效奖金合计-审邮件".equals(columnName) ||
                        "月基本绩效奖金-审邮件".equals(columnName) ||
                        "月度核减绩效奖金".equals(columnName) ||
                        "月度绩效考评奖金".equals(columnName) ||
                        "实习审单金额".equals(columnName) ||
                        "实习日补贴标准".equals(columnName) ||
                        "实习非审单补贴".equals(columnName) ||
                        "实习月度补贴总额".equals(columnName) ||
                        "月标准工作日".equals(columnName)||
                        "非审单天数".equals(columnName) ||
                        "邮件处理的标准工作日".equals(columnName)||
                        "错误率".equals(columnName)||
                        "标准单单价".equals(columnName) ||
                        "月度审核核减金额".equals(columnName) ||
                        "质量瑕疵对应的核减金额".equals(columnName) ||
                        "错误率系数".equals(columnName) ||
                        "质量事故发生次数".equals(columnName) ||
                        "邮件处理量".equals(columnName) ||
                        "质量事故发生期间".equals(columnName) ||
                        "质量事故扣款系数".equals(columnName) ||
                        "参与考评岗位".equals(columnName) ||
                        "绩效考评等级".equals(columnName) ||
                        ("月度考评绩效系数".equals(columnName) && !errorMsg.contains("不能大于2.00") && !errorMsg.contains("不能为负数"));
                if (isStrongControl) {
                    // 强控项，添加感叹号前缀
                    checkOutcome.append("!序号").append(rowRange).append(" ").append(errorMsg).append(";");
                    if (rowNumbers.size() > 0) { // 只有具体行的错误才算强控错误
                        hasStrongControlError = true;
                    }
                } else {
                    // 弱控项，添加问号前缀
                    checkOutcome.append("?序号").append(rowRange).append(" ").append(errorMsg).append(";");
                }
            }

            // 去掉末尾的分号
            if (checkOutcome.length() > 0) {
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
            IPerformanceBonusService proxy = (IPerformanceBonusService) AopContext.currentProxy();
            proxy.updateCheckpointTable(activeCheckpoints, disabledCheckpoints);

            throw new ServiceException("存在强控项校验不通过，请修正后重新提交！");
        }

        // 没有强控错误，将所有数据的billFlag设置为'2'
        for (PerformanceBonus data : dataList) {
            data.setBillFlag("2");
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
     * 校验绩效奖金期间字段
     * @param data 绩效奖金数据
     * @param dataList 数据列表
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateBonusCycle(PerformanceBonus data, List<PerformanceBonus> dataList) {
        String bonusCycle = data.getBonusCycle();

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(bonusCycle)) {
            return "绩效奖金期间不能为空";
        }

        // 格式控制，如"2025.04"
        if (!bonusCycle.matches("\\d{4}\\.\\d{2}")) {
            return "绩效奖金期间格式不正确，应为\"yyyy.MM\"格式，如\"2025.04\"";
        }

        return "";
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
        int start = rowNumbers.get(0);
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
     * 校验员工号对应的部门与数据中的部门是否一致
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateDeptConsistency(PerformanceBonus data) {
        String ownerId = data.getOwnerId();
        String dataDept = data.getDept();

        // 检查必要字段是否存在
        if (StringUtils.isEmpty(ownerId)) {
            return "员工号不能为空";
        }

        if (StringUtils.isEmpty(dataDept)) {
            return "部门不能为空";
        }

        try {
            // 通过员工号获取系统用户信息
            FopSysUser user = remoteFopSystemService.getUserByUserCode(ownerId, SecurityConstants.INNER).getData();
            if (user == null) {
                return "系统中未找到员工号为" + ownerId + "的用户信息";
            }

            String userDept = user.getMyDept();
            if (StringUtils.isEmpty(userDept)) {
                return "系统中员工号为" + ownerId + "的用户未配置部门信息";
            }

            // 比较部门信息是否一致
            if (!dataDept.equals(userDept)) {
                return "员工号" + ownerId + "所属部门(" + userDept + ")与填写的部门(" + dataDept + ")不一致";
            }
        } catch (Exception e) {
            return "系统异常，无法验证员工号与部门的一致性";
        }

        return "";
    }

    /**
     * 校验员工号对应的小组与数据中的小组是否一致
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateTeamConsistency(PerformanceBonus data) {
        String ownerId = data.getOwnerId();
        String dataTeam = data.getEvaluationTeam();

        // 检查必要字段是否存在
        if (StringUtils.isEmpty(ownerId)) {
            return "员工号不能为空";
        }

        if (StringUtils.isEmpty(dataTeam)) {
            return "小组不能为空";
        }

        try {
            // 通过员工号获取系统用户信息
            FopSysUser user = remoteFopSystemService.getUserByUserCode(ownerId, SecurityConstants.INNER).getData();
            if (user == null) {
                return "系统中未找到员工号为" + ownerId + "的用户信息";
            }

            String userTeam = user.getMyTeam();
            if (StringUtils.isEmpty(userTeam)) {
                return "系统中员工号为" + ownerId + "的用户未配置小组信息";
            }

            // 比较小组信息是否一致
            if (!dataTeam.equals(userTeam)) {
                return "员工号" + ownerId + "所属小组(" + userTeam + ")与填写的小组(" + dataTeam + ")不一致";
            }
        } catch (Exception e) {
            return "系统异常，无法验证员工号与小组的一致性";
        }

        return "";
    }

    /**
     * 校验用工性质字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateEmploymentNature(PerformanceBonus data) {
        String employmentNature = data.getEmploymentNature();

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(employmentNature)) {
            return "用工性质不能为空";
        }

        // 文本值范围校验（强控项）
        List<String> validValues = Arrays.asList("正式员工", "试用期", "实习生");
        if (!validValues.contains(employmentNature)) {
            return "用工性质必须为\"正式员工\"、\"试用期\"或\"实习生\"";
        }

        return "";
    }

    /**
     * 校验员工号字段
     * @param data 绩效奖金数据
     * @param dataList 数据列表
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateOwnerId(PerformanceBonus data, List<PerformanceBonus> dataList) {
        String ownerId = data.getOwnerId();
        String bonusCycle = data.getBonusCycle();
        String evaluationPosition = data.getEvaluationPosition();

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(ownerId)) {
            return "员工号不能为空";
        }

        // 校验员工号在系统中是否存在
        try {
            FopSysUser user = remoteFopSystemService.getUserByUserCode(ownerId, SecurityConstants.INNER).getData();
            if (user == null) {
                return "系统中未找到员工号为" + ownerId + "的用户信息";
            }
        } catch (Exception e) {
            log.warn("获取用户信息失败，员工号：{}，错误：{}", ownerId, e.getMessage());
            return "系统异常，无法验证员工号是否存在";
        }

        // 校验同一奖金周期+参与考评岗位只能有一个员工号
        if (StringUtils.isNotEmpty(bonusCycle) && StringUtils.isNotEmpty(evaluationPosition)) {
            long count = dataList.stream()
                    .filter(item -> ownerId.equals(item.getOwnerId()) &&
                            bonusCycle.equals(item.getBonusCycle()) &&
                            evaluationPosition.equals(item.getEvaluationPosition()))
                    .count();

            // 如果在导入数据中出现多次，则给出错误（强控项）
            if (count > 1) {
                return "员工号" + ownerId + "在同一奖金周期(" + bonusCycle + ")和参与考评岗位(" + evaluationPosition + ")下重复出现";
            }
        }

        return "";
    }

    /**
     * 校验姓名字段与系统内员工号对应名称的一致性
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateUserName(PerformanceBonus data) {
        String ownerId = data.getOwnerId();
        String dataUserName = data.getUserName();

        // 不得有空值（强控项）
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

            String systemUserName = user.getNickName();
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
     * 通用数字字段校验方法（2位小数）
     * @param data 绩效奖金数据
     * @param fieldName 字段名称
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateNumericField(PerformanceBonus data, String fieldName) {
        String fieldValueStr = null;
        BigDecimal fieldValue = null;

        // 根据字段名称获取对应字段的值
        switch (fieldName) {
            case "月绩效奖金合计-审单":
                fieldValue = data.getMonthBonusTotal();
                break;
            case "月基本绩效奖金-审单":
                fieldValue = data.getMonthBonus();
                break;
            case "月处理标准单量（扣非审单）":
                fieldValue = data.getMonthDocumentStandCount();
                break;
            case "月审单错误标准单量（扣非审单）":
                fieldValue = data.getMonthDocumentErrorCount();
                break;
            case "月处理有效标准单量":
                fieldValue = data.getMonthDocumentAvaibleCount();
                break;
            case "质量事故绩效扣款":
                fieldValue = data.getQualityAccidentBonus();
                break;
            case "月绩效奖金合计-审邮件":
                fieldValue = data.getMonthBonusTotalMail();
                break;
            case "月基本绩效奖金-审邮件":
                fieldValue = data.getMonthBonusStandMail();
                break;
            case "月度核减绩效奖金":
                fieldValue = data.getMonthDeductionAmount();
                break;
            case "月度绩效考评奖金":
                fieldValue = data.getMonthEvaluationBonus();
                break;
            case "实习审单金额":
                fieldValue = data.getMonthInternshipWorkAmount();
                break;
            case "实习日补贴标准":
                fieldValue = data.getDayInternshipSubsidyAmount();
                break;
            case "实习非审单补贴":
                fieldValue = data.getDayInternshipSubsidyNonAmount();
                break;
            case "实习月度补贴总额":
                fieldValue = data.getMonthInternshipSubsidyAmount();
                break;
            case "质量事故发生期间的月基本绩效奖金":
                fieldValue = data.getQualityAccidentDateBonus();
                break;
            case "标准单单价":
                fieldValue = data.getTaskpoolDocumentPrice();
                break;
            case "月度审核核减金额":
                fieldValue = data.getMonthAuditDeductionAmount();
                break;
            case "质量瑕疵对应的核减金额":
                fieldValue = data.getMonthAccidentDeductionAmount();
                break;
            case "月度考评绩效系数":
                fieldValue = data.getMonthEvaluationParam();
                break;
            case "质量事故发生次数":
                fieldValue = data.getQualityAccidentTimes();
                break;
            case "邮件处理量":
                fieldValue = data.getWorkCountMail();
                break;
            default:
                return ""; // 不支持的字段
        }

        fieldValueStr = fieldValue != null ? fieldValue.toString() : null;

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(fieldValueStr)) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue.scale() > 2) {
                return fieldName + "必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }
        } catch (Exception e) {
            return fieldName + "必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验月处理有效标准单量字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateMonthDocumentAvaibleCount(PerformanceBonus data) {
        BigDecimal fieldValue = data.getMonthDocumentAvaibleCount();
        String fieldName = "月处理有效标准单量";

        // 不得有空值（强控项）
        if (fieldValue == null) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue.scale() > 2) {
                return fieldName + "必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }

            // 校验计算公式：月处理有效标准单量 = 月处理标准单量（扣非审单）- 月审单错误标准单量（扣非审单）
            BigDecimal documentStandCount = data.getMonthDocumentStandCount(); // 月处理标准单量（扣非审单）
            BigDecimal documentErrorCount = data.getMonthDocumentErrorCount(); // 月审单错误标准单量（扣非审单）

            // 检查参与计算的字段是否为空
            if (documentStandCount == null) {
                return "计算" + fieldName + "时，月处理标准单量（扣非审单）不能为空";
            }
            if (documentErrorCount == null) {
                return "计算" + fieldName + "时，月审单错误标准单量（扣非审单）不能为空";
            }

            // 计算期望值：月处理标准单量（扣非审单）- 月审单错误标准单量（扣非审单）
            BigDecimal expectedValue = documentStandCount.subtract(documentErrorCount);

            // 校验不能为负数（强控项）
            if (expectedValue.signum() < 0) {
                return fieldName + "计算结果不能为负数，请检查月处理标准单量（扣非审单）和月审单错误标准单量（扣非审单）数据";
            }

            // 使用compareTo比较实际值与期望值是否一致（考虑精度问题）
            if (fieldValue.compareTo(expectedValue) != 0) {
                return fieldName + "(" + fieldValue + ")不等于月处理标准单量（扣非审单）(" + documentStandCount +
                        ")-月审单错误标准单量（扣非审单）(" + documentErrorCount +
                        ")的计算结果(" + expectedValue + ")";
            }
        } catch (Exception e) {
            return fieldName + "必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验质量事故绩效扣款字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateQualityAccidentBonus(PerformanceBonus data) {
        BigDecimal fieldValue = data.getQualityAccidentBonus();
        String fieldName = "质量事故绩效扣款";

        // 不得有空值（强控项）
        if (fieldValue == null) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue.scale() > 2) {
                return fieldName + "必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }

            // 校验计算公式：质量事故绩效扣款 = 质量事故发生期间的月基本绩效奖金 * 质量事故扣款系数
            BigDecimal qualityAccidentDateBonus = data.getQualityAccidentDateBonus(); // 质量事故发生期间的月基本绩效奖金
            BigDecimal qualityAccidentParam = data.getQualityAccidentParam(); // 质量事故扣款系数

            // 检查参与计算的字段是否为空
            if (qualityAccidentDateBonus == null) {
                return "计算" + fieldName + "时，质量事故发生期间的月基本绩效奖金不能为空";
            }
            if (qualityAccidentParam == null) {
                return "计算" + fieldName + "时，质量事故扣款系数不能为空";
            }

            // 计算期望值：质量事故发生期间的月基本绩效奖金 * 质量事故扣款系数
            BigDecimal expectedValue = qualityAccidentDateBonus.multiply(qualityAccidentParam);

            // 使用compareTo比较实际值与期望值是否一致（考虑精度问题）
            if (fieldValue.compareTo(expectedValue) != 0) {
                return fieldName + "(" + fieldValue + ")不等于质量事故发生期间的月基本绩效奖金(" + qualityAccidentDateBonus +
                        ")*质量事故扣款系数(" + qualityAccidentParam +
                        ")的计算结果(" + expectedValue + ")";
            }
        } catch (Exception e) {
            return fieldName + "必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验月绩效奖金合计-审邮件字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateMonthBonusTotalMail(PerformanceBonus data) {
        BigDecimal fieldValue = data.getMonthBonusTotalMail();
        String fieldName = "月绩效奖金合计-审邮件";

        // 不得有空值（强控项）
        if (fieldValue == null) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue.scale() > 2) {
                return fieldName + "必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }

            // 校验计算公式：月绩效奖金合计-审邮件 = 月基本绩效奖金-审邮件 + 月度核减绩效奖金 + 月度绩效考评奖金
            BigDecimal monthBonusStandMail = data.getMonthBonusStandMail(); // 月基本绩效奖金-审邮件
            BigDecimal monthDeductionAmount = data.getMonthDeductionAmount(); // 月度核减绩效奖金
            BigDecimal monthEvaluationBonus = data.getMonthEvaluationBonus(); // 月度绩效考评奖金

            // 检查参与计算的字段是否为空
            if (monthBonusStandMail == null) {
                return "计算" + fieldName + "时，月基本绩效奖金-审邮件不能为空";
            }
            if (monthDeductionAmount == null) {
                return "计算" + fieldName + "时，月度核减绩效奖金不能为空";
            }
            if (monthEvaluationBonus == null) {
                return "计算" + fieldName + "时，月度绩效考评奖金不能为空";
            }

            // 计算期望值：月基本绩效奖金-审邮件 + 月度核减绩效奖金 + 月度绩效考评奖金
            BigDecimal expectedValue = monthBonusStandMail.add(monthDeductionAmount).add(monthEvaluationBonus);

            // 使用compareTo比较实际值与期望值是否一致（考虑精度问题）
            if (fieldValue.compareTo(expectedValue) != 0) {
                return fieldName + "(" + fieldValue + ")不等于月基本绩效奖金-审邮件(" + monthBonusStandMail +
                        ")+月度核减绩效奖金(" + monthDeductionAmount + ")+月度绩效考评奖金(" + monthEvaluationBonus +
                        ")的计算结果(" + expectedValue + ")";
            }
        } catch (Exception e) {
            return fieldName + "必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验月基本绩效奖金-审邮件字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateMonthBonusStandMail(PerformanceBonus data) {
        BigDecimal fieldValue = data.getMonthBonusStandMail();
        String fieldName = "月基本绩效奖金-审邮件";

        // 不得有空值（强控项）
        if (fieldValue == null) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue.scale() > 2) {
                return fieldName + "必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }

//            // 校验计算公式：月基本绩效奖金-审邮件 = 邮件处理的标准工作日 * 日均绩效资金
//            BigDecimal workDaysMail = data.getWorkDaysMail(); // 邮件处理的标准工作日
//            BigDecimal dayInternshipSubsidyAmount = data.getDayInternshipSubsidyAmount(); // 日均绩效资金
//
//            // 检查参与计算的字段是否为空
//            if (workDaysMail == null) {
//                return "计算" + fieldName + "时，邮件处理的标准工作日不能为空";
//            }
//            if (dayInternshipSubsidyAmount == null) {
//                return "计算" + fieldName + "时，日均绩效资金不能为空";
//            }
//
//            // 计算期望值：邮件处理的标准工作日 * 日均绩效资金
//            BigDecimal expectedValue = workDaysMail.multiply(dayInternshipSubsidyAmount);
//
//            // 使用compareTo比较实际值与期望值是否一致（考虑精度问题）
//            if (fieldValue.compareTo(expectedValue) != 0) {
//                return fieldName + "(" + fieldValue + ")不等于邮件处理的标准工作日(" + workDaysMail +
//                        ")*日均绩效资金(" + dayInternshipSubsidyAmount +
//                        ")的计算结果(" + expectedValue + ")";
//            }
        } catch (Exception e) {
            return fieldName + "必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验月度核减绩效奖金字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateMonthDeductionAmount(PerformanceBonus data) {
        BigDecimal fieldValue = data.getMonthDeductionAmount();
        String fieldName = "月度核减绩效奖金";

        // 不得有空值（强控项）
        if (fieldValue == null) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue.scale() > 2) {
                return fieldName + "必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }

            // 校验计算公式：月度核减绩效奖金 = (月度审核核减金额 - 质量瑕疵对应的核减金额) * 1%
            BigDecimal monthAuditDeductionAmount = data.getMonthAuditDeductionAmount(); // 月度审核核减金额
            BigDecimal monthAccidentDeductionAmount = data.getMonthAccidentDeductionAmount(); // 质量瑕疵对应的核减金额

            // 检查参与计算的字段是否为空
            if (monthAuditDeductionAmount == null) {
                return "计算" + fieldName + "时，月度审核核减金额不能为空";
            }
            if (monthAccidentDeductionAmount == null) {
                return "计算" + fieldName + "时，质量瑕疵对应的核减金额不能为空";
            }

            // 计算期望值：(月度审核核减金额 - 质量瑕疵对应的核减金额) * 1%
            BigDecimal difference = monthAuditDeductionAmount.subtract(monthAccidentDeductionAmount);
            BigDecimal expectedValue = difference.multiply(new BigDecimal("0.01"));

            // 使用compareTo比较实际值与期望值是否一致（考虑精度问题）
            if (fieldValue.compareTo(expectedValue) != 0) {
                return fieldName + "(" + fieldValue + ")不等于(月度审核核减金额(" + monthAuditDeductionAmount +
                        ")-质量瑕疵对应的核减金额(" + monthAccidentDeductionAmount + "))*1%的计算结果(" + expectedValue + ")";
            }
        } catch (Exception e) {
            return fieldName + "必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验实习月度补贴总额字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateMonthInternshipSubsidyAmount(PerformanceBonus data) {
        BigDecimal fieldValue = data.getMonthInternshipSubsidyAmount();
        String fieldName = "实习月度补贴总额";

        // 不得有空值（强控项）
        if (fieldValue == null) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue.scale() > 2) {
                return fieldName + "必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }

            // 校验计算公式：实习月度补贴总额 = 实习审单金额 + 实习非审单补贴
            BigDecimal internshipWorkAmount = data.getMonthInternshipWorkAmount(); // 实习审单金额
            BigDecimal internshipSubsidyNonAmount = data.getDayInternshipSubsidyNonAmount(); // 实习非审单补贴

            // 检查参与计算的字段是否为空
            if (internshipWorkAmount == null) {
                return "计算" + fieldName + "时，实习审单金额不能为空";
            }
            if (internshipSubsidyNonAmount == null) {
                return "计算" + fieldName + "时，实习非审单补贴不能为空";
            }

            // 计算期望值：实习审单金额 + 实习非审单补贴
            BigDecimal expectedValue = internshipWorkAmount.add(internshipSubsidyNonAmount);

            // 使用compareTo比较实际值与期望值是否一致（考虑精度问题）
            if (fieldValue.compareTo(expectedValue) != 0) {
                return fieldName + "(" + fieldValue + ")不等于实习审单金额(" + internshipWorkAmount +
                        ")+实习非审单补贴(" + internshipSubsidyNonAmount +
                        ")的计算结果(" + expectedValue + ")";
            }
        } catch (Exception e) {
            return fieldName + "必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验月绩效奖金合计-审单字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateMonthBonusTotal(PerformanceBonus data) {
        BigDecimal fieldValue = data.getMonthBonusTotal();
        String fieldValueStr = fieldValue != null ? fieldValue.toString() : null;
        String fieldName = "月绩效奖金合计-审单";

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(fieldValueStr)) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue.scale() > 2) {
                return fieldName + "必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }

            // 校验计算公式：月绩效奖金合计-审单 = 月基本绩效奖金-审单 - 质量事故绩效扣款 + 月度绩效考评奖金
            BigDecimal monthBonus = data.getMonthBonus(); // 月基本绩效奖金-审单
            BigDecimal qualityAccidentBonus = data.getQualityAccidentBonus(); // 质量事故绩效扣款
            BigDecimal evaluationBonus = data.getMonthEvaluationBonus(); // 月度绩效考评奖金

            // 检查参与计算的字段是否为空
            if (monthBonus == null) {
                return "计算" + fieldName + "时，月基本绩效奖金-审单不能为空";
            }
            if (qualityAccidentBonus == null) {
                return "计算" + fieldName + "时，质量事故绩效扣款不能为空";
            }
            if (evaluationBonus == null) {
                return "计算" + fieldName + "时，月度绩效考评奖金不能为空";
            }

            // 计算期望值：月基本绩效奖金-审单 - 质量事故绩效扣款 + 月度绩效考评奖金
            BigDecimal expectedValue = monthBonus.subtract(qualityAccidentBonus).add(evaluationBonus);

            // 比较实际值与期望值是否一致（考虑精度问题）
            if (fieldValue.compareTo(expectedValue) != 0) {
                return fieldName + "(" + fieldValue + ")不等于月基本绩效奖金-审单(" + monthBonus +
                        ")-质量事故绩效扣款(" + qualityAccidentBonus + ")+月度绩效考评奖金(" + evaluationBonus +
                        ")的计算结果(" + expectedValue + ")";
            }
        } catch (Exception e) {
            return fieldName + "必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验月基本绩效奖金-审单字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateMonthBonus(PerformanceBonus data) {
        BigDecimal fieldValue = data.getMonthBonus();
        String fieldName = "月基本绩效奖金-审单";

        // 不得有空值（强控项）
        if (fieldValue == null) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue.scale() > 2) {
                return fieldName + "必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }

            // 校验计算公式：月基本绩效奖金-审单 = 月处理有效标准单量（扣非审单）* 标准单单价 * 错误率系数
            BigDecimal documentAvailableCount = data.getMonthDocumentAvaibleCount(); // 月处理有效标准单量（扣非审单）
            BigDecimal documentPrice = data.getTaskpoolDocumentPrice(); // 标准单单价
            BigDecimal errorPercentParam = data.getErrorPercentParam(); // 错误率系数

            // 检查参与计算的字段是否为空
            if (documentAvailableCount == null) {
                return "计算" + fieldName + "时，月处理有效标准单量（扣非审单）不能为空";
            }
            if (documentPrice == null) {
                return "计算" + fieldName + "时，标准单单价不能为空";
            }
            if (errorPercentParam == null) {
                return "计算" + fieldName + "时，错误率系数不能为空";
            }

            // 计算期望值：月处理有效标准单量（扣非审单）* 标准单单价 * 错误率系数
            BigDecimal expectedValue = documentAvailableCount.multiply(documentPrice).multiply(errorPercentParam);

            // 使用compareTo比较实际值与期望值是否一致（考虑精度问题）
            if (fieldValue.compareTo(expectedValue) != 0) {
                return fieldName + "(" + fieldValue + ")不等于月处理有效标准单量（扣非审单）(" + documentAvailableCount +
                        ")*标准单单价(" + documentPrice + ")*错误率系数(" + errorPercentParam +
                        ")的计算结果(" + expectedValue + ")";
            }
        } catch (Exception e) {
            return fieldName + "必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验月处理标准单量（扣非审单）字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateMonthDocumentStandCount(PerformanceBonus data) {
        BigDecimal fieldValue = data.getMonthDocumentStandCount();
        String fieldValueStr = fieldValue != null ? fieldValue.toString() : null;
        String fieldName = "月处理标准单量（扣非审单）";

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(fieldValueStr)) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue.scale() > 2) {
                return fieldName + "必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }

            // 与PerformanceData中的任务池处理标准单量进行一致性校验
            PerformanceData performanceData = getCorrespondingPerformanceData(data);
            if (performanceData == null) {
                return "未找到对应的绩效数据，请核实";
            }

            BigDecimal performanceDocumentCount = performanceData.getTaskpoolDocumentNormalCount();
            if (performanceDocumentCount == null) {
                return "对应的绩效数据中任务池处理标准单量为空";
            }

            // 校验奖金数据中的值应小于等于绩效数据中的值
            if (fieldValue.compareTo(performanceDocumentCount) > 0) {
                return fieldName + "(" + fieldValue + ")不能大于绩效数据中的任务池处理标准单量(" + performanceDocumentCount + ")";
            }
        } catch (Exception e) {
            return fieldName + "必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验月标准工作日字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateMonthWorkDays(PerformanceBonus data) {
        String monthWorkDaysStr = data.getMonthWorkDays() != null ? data.getMonthWorkDays().toString() : null;
        String bonusCycle = data.getBonusCycle();

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(monthWorkDaysStr)) {
            return "月标准工作日不能为空";
        }

        try {
            java.math.BigDecimal monthWorkDays = data.getMonthWorkDays();

            // 校验小数位数是否超过2位（强控项）
            if (monthWorkDays.scale() > 2) {
                return "月标准工作日必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (monthWorkDays.signum() < 0) {
                return "月标准工作日不能为负数";
            }

            // 校验不超过自然月天数
            if (StringUtils.isNotEmpty(bonusCycle)) {
                try {
                    // 解析bonusCycle，格式为yyyy.MM
                    String[] parts = bonusCycle.split("\\.");
                    if (parts.length == 2) {
                        int year = Integer.parseInt(parts[0]);
                        int month = Integer.parseInt(parts[1]);

                        // 获取该月的天数
                        Calendar cal = Calendar.getInstance();
                        cal.set(Calendar.YEAR, year);
                        cal.set(Calendar.MONTH, month - 1); // Calendar.MONTH是从0开始的
                        int maxDaysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

                        java.math.BigDecimal maxDays = new java.math.BigDecimal(maxDaysInMonth);
                        if (monthWorkDays.compareTo(maxDays) > 0) {
                            return "月标准工作日不能超过自然月天数(" + maxDaysInMonth + "天)";
                        }
                    }
                } catch (Exception e) {
                    log.warn("计算自然月天数失败，奖金周期值：{}，错误：{}", bonusCycle, e.getMessage());
                    return "月标准工作日解析错误";
                }
            }
        } catch (Exception e) {
            return "月标准工作日必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验非审单天数和邮件处理的标准工作日字段
     * @param data 绩效奖金数据
     * @param fieldName 字段名称
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateWorkDaysField(PerformanceBonus data, String fieldName) {
        BigDecimal fieldValue = null;

        // 根据字段名称获取对应字段的值
        if ("非审单天数".equals(fieldName)) {
            fieldValue = data.getDocumentExamNoDays();
        } else if ("邮件处理的标准工作日".equals(fieldName)) {
            fieldValue = data.getWorkDaysMail();
        }

        String fieldValueStr = fieldValue != null ? fieldValue.toString() : null;

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(fieldValueStr)) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue != null && fieldValue.stripTrailingZeros().scale() > 2) {
                return fieldName + "必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }

            // 校验不能大于月标准工作日（强控项）
            String bonusCycle = data.getBonusCycle();
            if (StringUtils.isNotEmpty(bonusCycle)) {
                try {
                    // 解析bonusCycle，格式为yyyy.MM
                    String[] parts = bonusCycle.split("\\.");
                    if (parts.length == 2) {
                        int year = Integer.parseInt(parts[0]);
                        int month = Integer.parseInt(parts[1]);

                        // 构造月初和月末日期
                        Calendar cal = Calendar.getInstance();
                        cal.set(Calendar.YEAR, year);
                        cal.set(Calendar.MONTH, month - 1);
                        cal.set(Calendar.DAY_OF_MONTH, 1);
                        Date startDate = cal.getTime();

                        int maxDaysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
                        cal.set(Calendar.DAY_OF_MONTH, maxDaysInMonth);
                        Date endDate = cal.getTime();

                        // 调用存储函数获取月标准工作日
                        BigDecimal workDays = performanceDataMapper.getWorkingDays(startDate, endDate);
                        if (workDays != null) {
                            if (fieldValue.compareTo(workDays) > 0) {
                                return fieldName + "不能大于月标准工作日(" + workDays + "天)";
                            }
                        }
                    }
                } catch (Exception e) {
                    log.warn("计算月标准工作日失败，奖金周期值：{}，错误：{}", bonusCycle, e.getMessage());
                    return fieldName + "校验错误";
                }
            }
        } catch (Exception e) {
            return fieldName + "必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验错误率字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateErrorPercentField(PerformanceBonus data) {
        BigDecimal errorPercent = data.getErrorPercent();
        String errorPercentStr = errorPercent != null ? errorPercent.toString() : null;

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(errorPercentStr)) {
            return "错误率不能为空";
        }

        try {
            // 处理百分比格式字符串（如"98%"）
            if (errorPercentStr != null && errorPercentStr.endsWith("%")) {
                String numericPart = errorPercentStr.substring(0, errorPercentStr.length() - 1);
                BigDecimal percentValue = new BigDecimal(numericPart);
                // 转换为小数格式（如98% => 0.98）
                errorPercent = percentValue.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
            }

            // 校验小数位数是否超过4位（强控项）百分比制度下的两位，小数下的四位
            if (errorPercent.scale() > 4) {
                return "错误率必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (errorPercent.signum() < 0) {
                return "错误率不能为负数";
            }

            // 校验不超过100.00%（强控项）
            // 数据库中100%存储为1.0，所以直接比较
            BigDecimal maxPercent = new BigDecimal("1.00");
            if (errorPercent.subtract(maxPercent).signum() > 0) {
                return "错误率不能超过100.00%";
            }

            // 与PerformanceData中的错误率进行一致性校验
            PerformanceData performanceData = getCorrespondingPerformanceData(data);
            if (performanceData == null) {
                return "未找到对应的绩效数据，请核实";
            }

            BigDecimal performanceErrorPercent = performanceData.getTaskpoolErrorPercent();
            if (performanceErrorPercent == null) {
                return "对应的绩效数据中错误率为空";
            }

            // 比较两个错误率是否一致（使用equals比较，同时考虑数值和精度）
            if (!errorPercent.equals(performanceErrorPercent)) {
                // 如果equals为false，再用compareTo确认是否数值相等但精度不同
                if (errorPercent.compareTo(performanceErrorPercent) != 0) {
                    // 格式化为百分比显示
                    BigDecimal bonusPercentDisplay = errorPercent.multiply(new BigDecimal("100")).setScale(4, RoundingMode.HALF_UP);
                    BigDecimal performancePercentDisplay = performanceErrorPercent.multiply(new BigDecimal("100")).setScale(4, RoundingMode.HALF_UP);
                    return "错误率(" + bonusPercentDisplay + "%)与绩效数据中的错误率(" + performancePercentDisplay + "%)不一致";
                }
                // 数值相等但精度不同，这种情况下我们认为是一致的，不返回错误
            }
        } catch (Exception e) {
            return "错误率必须为有效数字格式";
        }

        return "";
    }

    /**
     * 根据绩效奖金数据获取对应的绩效数据
     * @param bonusData 绩效奖金数据
     * @return 对应的绩效数据，如果未找到或找到多条则返回null
     */
    private PerformanceData getCorrespondingPerformanceData(PerformanceBonus bonusData) {
        try {
            // 构造查询条件
            PerformanceData queryData = new PerformanceData();
            queryData.setEvaluationCyclePre(bonusData.getBonusCycle()); // 绩效奖金期间对应绩效数据的考核周期预处理字段
            queryData.setDept(bonusData.getDept()); // 部门
            queryData.setEvaluationTeam(bonusData.getEvaluationTeam()); // 小组
            queryData.setOwnerId(bonusData.getOwnerId()); // 员工号
            queryData.setUserName(bonusData.getUserName()); // 姓名
            queryData.setBillFlag("3");//  已发布数据

            // 查询对应的绩效数据
            List<PerformanceData> performanceDataList = performanceDataMapper.selectPerformanceDataList(queryData);

            if (performanceDataList == null || performanceDataList.isEmpty()) {
                log.warn("未找到对应的绩效数据，查询条件：奖金期间={}, 部门={}, 小组={}, 员工号={}, 姓名={}",
                        bonusData.getBonusCycle(), bonusData.getDept(), bonusData.getEvaluationTeam(),
                        bonusData.getOwnerId(), bonusData.getUserName());
                return null;
            }

            if (performanceDataList.size() > 1) {
                log.warn("找到多条对应的绩效数据，查询条件：奖金期间={}, 部门={}, 小组={}, 员工号={}, 姓名={}",
                        bonusData.getBonusCycle(), bonusData.getDept(), bonusData.getEvaluationTeam(),
                        bonusData.getOwnerId(), bonusData.getUserName());
                return null;
            }

            return performanceDataList.getFirst();
        } catch (Exception e) {
            log.warn("获取对应的绩效数据时发生异常", e);
            return null;
        }
    }

    /**
     * 校验错误率系数字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateErrorPercentParamField(PerformanceBonus data) {
        BigDecimal errorPercentParam = data.getErrorPercentParam();
        String errorPercentParamStr = errorPercentParam != null ? errorPercentParam.toString() : null;

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(errorPercentParamStr)) {
            return "错误率系数不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (errorPercentParam.scale() > 2) {
                return "错误率系数必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (errorPercentParam.signum() < 0) {
                return "错误率系数不能为负数";
            }

            // 校验不能大于2（强控项）
            BigDecimal maxParam = new BigDecimal("2.00");
            if (errorPercentParam.subtract(maxParam).signum() > 0) {
                return "错误率系数不能大于2.00";
            }
        } catch (Exception e) {
            return "错误率系数必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验月度考评绩效系数范围（弱控项）
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateMonthEvaluationParamRange(PerformanceBonus data) {
        BigDecimal monthEvaluationParam = data.getMonthEvaluationParam();
        String monthEvaluationParamStr = monthEvaluationParam != null ? monthEvaluationParam.toString() : null;

        // 可以为空
        if (StringUtils.isEmpty(monthEvaluationParamStr)) {
            return ""; // 空值不校验
        }

        try {
            // 校验不能小于0（弱控项）
            if (monthEvaluationParam.signum() < 0) {
                return "月度考评绩效系数不能为负数";
            }

            // 校验不能大于2（弱控项）
            BigDecimal maxParam = new BigDecimal("2.00");
            if (monthEvaluationParam.subtract(maxParam).signum() > 0) {
                return "月度考评绩效系数不能大于2.00";
            }
        } catch (Exception e) {
            return "月度考评绩效系数必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验正整数字段
     * @param data 绩效奖金数据
     * @param fieldName 字段名称
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validatePositiveIntegerField(PerformanceBonus data, String fieldName) {
        BigDecimal fieldValue = null;

        // 根据字段名称获取对应字段的值
        if ("质量事故发生次数".equals(fieldName)) {
            fieldValue = data.getQualityAccidentTimes();
        } else if ("邮件处理量".equals(fieldName)) {
            fieldValue = data.getWorkCountMail();
        }

        String fieldValueStr = fieldValue != null ? fieldValue.toString() : null;

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(fieldValueStr)) {
            return fieldName + "不能为空";
        }

        try {
            // 校验必须为整数（强控项）
            if (fieldValue.scale() > 0) {
                return fieldName + "必须为整数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }

            // 校验不能为0（强控项，如果是正整数则不能为0） 11
//            if (fieldValue.signum() == 0) {
//                return fieldName + "必须为正整数";
//            }
        } catch (Exception e) {
            return fieldName + "必须为有效整数格式";
        }

        return "";
    }

    /**
     * 校验质量事故发生期间字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateQualityAccidentDate(PerformanceBonus data) {
        // 注意：qualityAccidentDate字段在实体类中是BigDecimal类型，但根据需求描述，
        // 它应该表示类似"2025.04"的格式，所以我们需要将其转换为字符串进行校验
        BigDecimal qualityAccidentDateValue = data.getQualityAccidentDate();
        String qualityAccidentDate = qualityAccidentDateValue != null ? qualityAccidentDateValue.toString() : null;

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(qualityAccidentDate)) {
            return "质量事故发生期间不能为空";
        }

        // 格式控制，如"2025.04"
        // 需要特别处理，因为数据库中可能存储为数值形式，如2025.04
        try {
            // 将数值转换为标准格式字符串进行校验
            if (qualityAccidentDateValue != null) {
                // 使用字符串形式进行格式校验
                String formattedDate = qualityAccidentDateValue.toString();
                if (!formattedDate.matches("\\d{4}\\.\\d{2}")) {
                    return "质量事故发生期间格式不正确，应为\"yyyy.MM\"格式，如\"2025.04\"";
                }
            } else {
                return "质量事故发生期间格式不正确，应为\"yyyy.MM\"格式，如\"2025.04\"";
            }
        } catch (Exception e) {
            return "质量事故发生期间格式不正确，应为\"yyyy.MM\"格式，如\"2025.04\"";
        }

        return "";
    }

    /**
     * 校验质量事故扣款系数字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateQualityAccidentParamField(PerformanceBonus data) {
        BigDecimal qualityAccidentParam = data.getQualityAccidentParam();
        String qualityAccidentParamStr = qualityAccidentParam != null ? qualityAccidentParam.toString() : null;

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(qualityAccidentParamStr)) {
            return "质量事故扣款系数不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (qualityAccidentParam.scale() > 2) {
                return "质量事故扣款系数必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (qualityAccidentParam.signum() < 0) {
                return "质量事故扣款系数不能为负数";
            }

            // 校验不能大于1（强控项）
            BigDecimal maxParam = new BigDecimal("1.00");
            if (qualityAccidentParam.subtract(maxParam).signum() > 0) {
                return "质量事故扣款系数不能大于1.00";
            }
        } catch (Exception e) {
            return "质量事故扣款系数必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验参与考评岗位字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateEvaluationPosition(PerformanceBonus data) {
        String dept = data.getDept();
        String evaluationPosition = data.getEvaluationPosition();

        // 当部门为"审核部"时进行校验
        if ("审核部".equals(dept)) {
            // 不得有空值（强控项）
            if (StringUtils.isEmpty(evaluationPosition)) {
                return "参与考评岗位不能为空";
            }

            // 文本值范围校验（强控项）
            List<String> validValues = Arrays.asList("单据审核岗", "邮件审核岗", "单证审核岗");
            if (!validValues.contains(evaluationPosition)) {
                return "参与考评岗位必须为\"单据审核岗\"、\"邮件审核岗\"或\"单证审核岗\"";
            }
        }

        return "";
    }

    /**
     * 校验绩效考评等级字段
     * @param data 绩效奖金数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateEvaluationLevel(PerformanceBonus data) {
        String evaluationLevel = data.getEvaluationLevelMonth();

        // 不得有空值（强控项）
        if (StringUtils.isEmpty(evaluationLevel)) {
            return "绩效考评等级不能为空";
        }

        // 文本值范围校验（强控项）
        List<String> validValues = Arrays.asList("卓越", "优秀", "良好", "胜任", "不胜任", "不参评");
        if (!validValues.contains(evaluationLevel)) {
            return "绩效考评等级必须为\"卓越\"、\"优秀\"、\"良好\"、\"胜任\"、\"不胜任\"或\"不参评\"";
        }

        // 校验与绩效数据中的考评等级是否一致
        PerformanceData performanceData = getCorrespondingPerformanceData(data);
        if (performanceData != null) {
            String performanceEvaluationLevel = performanceData.getEvaluationLevelMonth();
            if (StringUtils.isNotEmpty(performanceEvaluationLevel) &&
                    !evaluationLevel.equals(performanceEvaluationLevel)) {
                return "绩效奖金的考评等级与对应绩效数据的考评等级不一致，请保持统一";
            }
        }

        return "";
    }
}

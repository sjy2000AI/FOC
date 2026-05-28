package cn.wilmar.work.service.impl;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import cn.wilmar.work.domain.PerformanceCheckpoint;
import cn.wilmar.work.domain.vo.TaskTotalVo;
import cn.wilmar.work.service.IPerformanceCheckpointService;
import cn.wilmar.work.service.TaskTotalService;
import com.alibaba.fastjson.JSON;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.logging.LoggersEndpoint;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.PerformanceDataMapper;
import cn.wilmar.work.domain.PerformanceData;
import cn.wilmar.work.service.IPerformanceDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.system.api.RemoteFopSystemService;

/**
 * 绩效数据Service业务层处理
 * 
 * @author lujunda
 * @date 2025-07-30
 */
@Service
public class PerformanceDataServiceImpl extends ServiceImpl<PerformanceDataMapper, PerformanceData> implements IPerformanceDataService
{
    @Autowired
    private PerformanceDataMapper performanceDataMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private IPerformanceCheckpointService performanceCheckpointService;

    @Autowired
    private TaskTotalService taskTotalService;

    private static final Logger log = LoggerFactory.getLogger(PerformanceDataServiceImpl.class);
    private LoggersEndpoint loggersEndpoint;

    /**
     * 根据id查询
     * 
     * @param id 绩效数据主键
     * @return 绩效数据
     */
    @Slave
    @Override
    public PerformanceData selectPerformanceDataById(String id) {
        LambdaQueryWrapper<PerformanceData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PerformanceData::getId, id)
            .orderByDesc(PerformanceData::getCreateTime)
            .last("limit 1");
        return performanceDataMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param performanceData 绩效数据
     * @return 绩效数据
     */
    @Slave
    @Override
    public List<PerformanceData> selectPerformanceDataList(PerformanceData performanceData) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<PerformanceData> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(performanceData.getXxx()), PerformanceData::getXxx, performanceData.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return performanceDataMapper.selectPerformanceDataList(performanceData);
    }

    /**
     * 新增
     * 
     * @param performanceData 绩效数据
     * @return 结果
     */
    @Override
    public boolean insertPerformanceData(PerformanceData performanceData) {
        performanceData.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceData);
    }

    /**
     * 修改
     * 
     * @param performanceData 绩效数据
     * @return 结果
     */
    @Override
    public boolean updatePerformanceData(PerformanceData performanceData)
    {
        performanceData.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(performanceData);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效数据主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceDataByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 绩效数据主键
     * @return 结果
     */
    @Override
    public boolean deletePerformanceDataById(String id)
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
    public String importPerformanceData(List<PerformanceData> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //去除三行示例行
        dataList.removeFirst();
        dataList.removeFirst();
        dataList.removeFirst();

        // 1.对数据evaluationCycle进行预处理
        preprocessEvaluationCycleData(dataList);

        // 2.获取对应校验规则列表
        PerformanceCheckpoint queryParam = new PerformanceCheckpoint();
        queryParam.setPageCode("performanceDate");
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
                PerformanceData data = dataList.get(j);
                String result = "";

                // 对"考核周期"字段进行校验
                if ("考核周期".equals(columnName)) {
                    result = validateEvaluationCycle(data, dataList);
                }
                // 对"部门"字段进行校验
                else if ("部门".equals(columnName)) {
                    result = validateOwnerDeptConsistency(data);
                }
                // 对"小组"字段进行校验
                else if ("小组".equals(columnName)) {
                    result = validateOwnerTeamConsistency(data);
                }
                // 对"用工性质"字段进行校验
                else if ("用工性质".equals(columnName)) {
                    result = validateEmploymentNature(data);
                }
                // 对"员工号"字段进行校验
                else if ("员工号".equals(columnName)) {
                    result = validateOwnerIdUniqueness(data,dataList);
                }
                // 对"姓名"字段进行校验
                else if ("姓名".equals(columnName)) {
                    result = validateUserNameConsistency(data);
                }
                // 对"参与考评岗位"字段进行校验（特定条件下）
                else if ("参与考评岗位".equals(columnName) && "审核部".equals(data.getDept())) {
                    result = validateEvaluationPosition(data);
                }
                // 对绩效考评等级进行校验
                else if ("绩效考评等级".equals(columnName)) {
                    // 文本值范围校验（强控项）
                    result = validateEvaluationLevelMonth(data, dataList);
                }
                // 对参与考评岗位排名进行校验
                else if ("参与考评岗位排名".equals(columnName)) {
                    result = validateEvaluationTeamRanking(data, dataList);
                }
                // 对综合得分进行校验
                else if ("综合得分".equals(columnName)) {
                    result = validateCompreScore(data);
                }
                // 对任务池处理标准单量进行校验
                else if ("任务池处理标准单量".equals(columnName)) {
                    result = validateTaskpoolDocumentNormalCount(data);
                }
                // 对线下处理量进行校验
                else if ("线下处理量".equals(columnName)) {
                    result = validateNumericField(data, "线下处理量");
                }
                // 对非审单天数进行校验
                else if ("非审单天数".equals(columnName)) {
                    result = validateDocumentExamNoDays(data);
                }
                // 对月标准工作日进行校验
                else if ("月标准工作日".equals(columnName)) {
                    result = validateMonthWorkDays(data);
                }
                // 对非审单时长占比进行校验
                else if ("非审单时长占比".equals(columnName)) {
                    result = validatePercentageWithLimitField(data, "非审单时长占比");
                }
                // 对折合考核标准单量进行校验
                else if ("折合考核标准单量".equals(columnName)) {
                    result = validateNumericField(data, "折合考核标准单量");
                }
                // 对折合考核标准单错误率进行校验
                else if ("折合考核标准单错误率".equals(columnName)) {
                    result = validatePercentageField(data, "折合考核标准单错误率");
                }
                // 对处理量得分进行校验
                else if ("处理量得分".equals(columnName)) {
                    result = validateNumericField(data, "处理量得分");
                }
                // 对任务池错误标准单进行校验
                else if ("任务池错误标准单".equals(columnName)) {
                    result = validateNumericField(data, "任务池错误标准单");
                }
                // 对任务池错误率进行校验
                else if ("任务池错误率".equals(columnName)) {
                    result = validatePercentageField(data, "任务池错误率");
                }
                // 对线下错误单量进行校验
                else if ("线下错误单量".equals(columnName)) {
                    result = validateNumericField(data, "线下错误单量");
                }
                // 对质量得分进行校验
                else if ("质量得分".equals(columnName)) {
                    result = validateNumericField(data, "质量得分");
                }
                // 对质量抽检完成率进行校验
                else if ("质量抽检完成率".equals(columnName)) {
                    result = validatePercentageWithLimitField(data, "质量抽检完成率");
                }
                // 对质量抽检得分进行校验
                else if ("质量抽检得分".equals(columnName)) {
                    result = validateNumericField(data, "质量抽检得分");
                }
                // 对岗位资质得分进行校验
                else if ("岗位资质得分".equals(columnName)) {
                    result = validateNumericField(data, "岗位资质得分");
                }
                // 对带教时长进行校验
                else if ("带教时长".equals(columnName)) {
                    result = validateNumericField(data, "带教时长");
                }
                // 对带教时长得分进行校验
                else if ("带教时长得分".equals(columnName)) {
                    result = validateNumericField(data, "带教时长得分");
                }
                // 对授课时长进行校验
                else if ("授课时长".equals(columnName)) {
                    result = validateNumericField(data, "授课时长");
                }
                // 对授课时长得分进行校验
                else if ("授课时长得分".equals(columnName)) {
                    result = validateNumericField(data, "授课时长得分");
                }
                // 对课程开发得分进行校验
                else if ("课程开发得分".equals(columnName)) {
                    result = validateNumericField(data, "课程开发得分");
                }
                // 对学习计划表达成得分进行校验
                else if ("学习计划表达成得分".equals(columnName)) {
                    result = validateNumericField(data, "学习计划表达成得分");
                }
                // 对日周月复盘达成得分进行校验
                else if ("日周月复盘达成得分".equals(columnName)) {
                    result = validateNumericField(data, "日周月复盘达成得分");
                }
                // 对协同得分进行校验
                else if ("协同得分".equals(columnName)) {
                    result = validateNumericField(data, "协同得分");
                }
                // 对标准优化得分进行校验
                else if ("标准优化得分".equals(columnName)) {
                    result = validateNumericField(data, "标准优化得分");
                }
                // 对系统优化得分进行校验
                else if ("系统优化得分".equals(columnName)) {
                    result = validateNumericField(data, "系统优化得分");
                }
                // 对管理建议等其他优化得分进行校验
                else if ("管理建议等其他优化得分".equals(columnName)) {
                    result = validateNumericField(data, "管理建议等其他优化得分");
                }
                // 对虚假发现得分进行校验
                else if ("虚假发现得分".equals(columnName)) {
                    result = validateNumericField(data, "虚假发现得分");
                }
                // 对重大项目参与得分进行校验
                else if ("重大项目参与得分".equals(columnName)) {
                    result = validateNumericField(data, "重大项目参与得分");
                }
                // 对标杆员工得分进行校验
                else if ("标杆员工得分".equals(columnName)) {
                    result = validateNumericField(data, "标杆员工得分");
                }
                // 对优秀指导人得分进行校验
                else if ("优秀指导人得分".equals(columnName)) {
                    result = validateNumericField(data, "优秀指导人得分");
                }
                // 对质量事故扣分进行校验
                else if ("质量事故扣分".equals(columnName)) {
                    result = validateNumericField(data, "质量事故扣分");
                }
                // 对考勤迟到扣分进行校验
                else if ("考勤迟到扣分".equals(columnName)) {
                    result = validateNumericField(data, "考勤迟到扣分");
                }
                // 对5S扣分进行校验
                else if ("5S扣分".equals(columnName)) {
                    result = validateNumericField(data, "5S扣分");
                }
                // 对其他事项扣分进行校验
                else if ("其他事项扣分".equals(columnName)) {
                    result = validateNumericField(data, "其他事项扣分");
                }
                // 对岗位资质数量进行校验
                else if ("岗位资质数量".equals(columnName)) {
                    result = validateIntegerField(data, "岗位资质数量");
                }
                // 对课程开发数量进行校验
                else if ("课程开发数量".equals(columnName)) {
                    result = validateIntegerField(data, "课程开发数量");
                }
                // 对标准优化数量进行校验
                else if ("标准优化数量".equals(columnName)) {
                    result = validateIntegerField(data, "标准优化数量");
                }
                // 对系统优化数量进行校验
                else if ("系统优化数量".equals(columnName)) {
                    result = validateIntegerField(data, "系统优化数量");
                }
                // 对管理建议等其他优化数量进行校验
                else if ("管理建议等其他优化数量".equals(columnName)) {
                    result = validateIntegerField(data, "管理建议等其他优化数量");
                }
                // 对虚假发现数量进行校验
                else if ("虚假发现数量".equals(columnName)) {
                    result = validateIntegerField(data, "虚假发现数量");
                }
                // 对标杆员工次数进行校验
                else if ("标杆员工次数".equals(columnName)) {
                    result = validateIntegerField(data, "标杆员工次数");
                }
                // 对优秀指导人次数进行校验
                else if ("优秀指导人次数".equals(columnName)) {
                    result = validateIntegerField(data, "优秀指导人次数");
                }
                // 对质量事故次数进行校验
                else if ("质量事故次数".equals(columnName)) {
                    result = validateIntegerField(data, "质量事故次数");
                }
                // 对考勤迟到次数进行校验
                else if ("考勤迟到次数".equals(columnName)) {
                    result = validateIntegerField(data, "考勤迟到次数");
                }
                // 对5S扣分次数进行校验
                else if ("5S扣分次数".equals(columnName)) {
                    result = validateIntegerField(data, "5S扣分次数");
                }
                // 可以在这里添加对其他字段的校验逻辑

                // 如果有校验错误，记录行号和错误信息
                if (StringUtils.isNotEmpty(result)) {
                    // 将行号添加到对应错误信息的列表中
                    errorMap.computeIfAbsent(result, k -> new ArrayList<>()).add(j + 6); // +6因为去除了3行示例数据，且序号从1开始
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
                boolean isStrongControl = "考核周期".equals(columnName) ||
                        "用工性质".equals(columnName) ||
                        ("参与考评岗位".equals(columnName) && rowNumbers.size() > 0) ||
                        "姓名".equals(columnName) ||
                        ("绩效考评等级".equals(columnName) && rowNumbers.size() > 0 && !isProportionWarning(errorMsg)) ||
                        ("参与考评岗位排名".equals(columnName) && rowNumbers.size() > 0) ||
                        ("综合得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("线下处理量".equals(columnName) && rowNumbers.size() > 0) ||
                        ("非审单天数".equals(columnName) && rowNumbers.size() > 0) ||
                        ("月标准工作日".equals(columnName) && rowNumbers.size() > 0) ||
                        ("非审单时长占比".equals(columnName) && rowNumbers.size() > 0) ||
                        ("折合考核标准单量".equals(columnName) && rowNumbers.size() > 0) ||
                        ("折合考核标准单错误率".equals(columnName) && rowNumbers.size() > 0) ||
                        ("处理量得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("任务池错误标准单".equals(columnName) && rowNumbers.size() > 0) ||
                        ("任务池错误率".equals(columnName) && rowNumbers.size() > 0) ||
                        ("线下错误单量".equals(columnName) && rowNumbers.size() > 0) ||
                        ("质量得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("质量抽检完成率".equals(columnName) && rowNumbers.size() > 0) ||
                        ("质量抽检得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("岗位资质得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("带教时长".equals(columnName) && rowNumbers.size() > 0) ||
                        ("带教时长得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("授课时长".equals(columnName) && rowNumbers.size() > 0) ||
                        ("授课时长得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("课程开发得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("学习计划表达成得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("日周月复盘达成得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("协同得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("标准优化得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("系统优化得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("管理建议等其他优化得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("虚假发现得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("重大项目参与得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("标杆员工得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("优秀指导人得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("质量事故扣分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("考勤迟到扣分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("5S扣分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("其他事项扣分".equals(columnName) && rowNumbers.size() > 0);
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
            String batchId = remoteFopSystemService.getCodeFromNotice("flawpending", SecurityConstants.INNER).getData();
            for (PerformanceData data : dataList) {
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
                    // 提取批次前缀，如PD202508
                    String batchPrefix = batchId.substring(0, 8);

                    try {
                        // 检查是否存在同批次草稿数据(billFlag=1)
                        List<PerformanceData> draftDataList = performanceDataMapper.selectDraftDataByBatchPrefix(batchPrefix);

                        if (!draftDataList.isEmpty()) {
                            // 存在草稿数据，删除后插入新数据
                            performanceDataMapper.deleteDraftDataByBatchPrefix(batchPrefix);
                        } else {
                            // 检查是否存在已提交或已发布的数据
                            List<PerformanceData> existingDataList = performanceDataMapper.selectSubmittedOrPublishedDataByBatchPrefix(batchPrefix);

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
     * 数据预处理：解析考核周期并确定考核周期类型
     * @param dataList 所有导入的数据
     */
    private void preprocessEvaluationCycleData(List<PerformanceData> dataList) {
        for (PerformanceData data : dataList) {
            String evaluationCycle = data.getEvaluationCycle();
            if (StringUtils.isEmpty(evaluationCycle)) {
                continue;
            }

            try {
                // 解析考核周期，格式如：2024.11.01-2025.10.30
                String[] parts = evaluationCycle.split("-");
                if (parts.length != 2) {
                    continue;
                }

                String startDateStr = parts[0].trim();
                String endDateStr = parts[1].trim();

                // 解析起始和结束日期
                String[] startDateParts = startDateStr.split("\\.");
                String[] endDateParts = endDateStr.split("\\.");

                if (startDateParts.length != 3 || endDateParts.length != 3) {
                    continue;
                }

                int startYear = Integer.parseInt(startDateParts[0]);
                int startMonth = Integer.parseInt(startDateParts[1]);
                int startDay = Integer.parseInt(startDateParts[2]);

                int endYear = Integer.parseInt(endDateParts[0]);
                int endMonth = Integer.parseInt(endDateParts[1]);
                int endDay = Integer.parseInt(endDateParts[2]);

                // 计算月份差
                int monthDiff = (endYear - startYear) * 12 + (endMonth - startMonth);
                // 如果结束日期的天数小于起始日期的天数，则月份差减1
                if (endDay < startDay) {
                    monthDiff--;
                }

                // 根据月份差确定考核周期类型
                String evaluationCycleType;
                if (monthDiff < 2) {
                    evaluationCycleType = "月";
                } else if (monthDiff < 5) {
                    evaluationCycleType = "季";
                } else if (monthDiff < 10) {
                    evaluationCycleType = "半年";
                } else {
                    evaluationCycleType = "年";
                }

                // 设置考核周期类型
                data.setEvaluationCycleType(evaluationCycleType);

                // 设置考核周期预处理字段
                if ("月".equals(evaluationCycleType)) {
                    // 月度数据，格式为年份.月份，如2025.07
                    data.setEvaluationCyclePre(endYear + "." + String.format("%02d", endMonth));
                } else {
                    // 其他类型数据，只保留年份，如2025
                    data.setEvaluationCyclePre(String.valueOf(endYear));
                }
            } catch (Exception e) {
                log.warn("解析考核周期失败，考核周期：{}，错误：{}", evaluationCycle, e.getMessage());
            }
        }
    }

    /**
     * 校验考核周期字段
     * @param data 当前数据
     * @param dataList 所有导入的数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateEvaluationCycle(PerformanceData data, List<PerformanceData> dataList) {
        StringBuilder result = new StringBuilder();
        String evaluationCycle = data.getEvaluationCycle();
        String dept = data.getDept();

        if (StringUtils.isEmpty(evaluationCycle) || StringUtils.isEmpty(dept)) {
            return "考核周期不能为空";
        }

        // 1. 校验是否存在已发布同一部门同一考核周期数据
        // 这里需要查询数据库中是否已存在相同部门、相同考核周期且状态为已发布的数据
        // 由于我们还没有实现这个查询方法，暂时留空

        // 2. 格式控制校验
        String formatError = validateEvaluationCycleFormat(evaluationCycle);
        if (StringUtils.isNotEmpty(formatError)) {
            result.append(formatError);
        }

        return result.toString();
    }


    // 缓存用工性质的字典值
    private volatile List<String> cachedEmploymentNatures = null;
    // 缓存参与考评岗位的字典值
    private volatile List<String> cachedEvaluationPositions = null;
    // 缓存更新时间
    private volatile long lastCacheUpdate = 0;
    // 缓存用工性质更新时间
    private volatile long lastEmploymentNatureCacheUpdate = 0;
    // 缓存过期时间(毫秒)，设置为5分钟
    private static final long CACHE_EXPIRE_TIME = 5 * 60 * 1000;

    /**
     * 校验用工性质字段
     * @param data 绩效数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateEmploymentNature(PerformanceData data) {
        String employmentNature = data.getEmploymentNature();

        // 不得有空值
        if (StringUtils.isEmpty(employmentNature)) {
            return "用工性质不能为空";
        }

        // 文本值范围校验
        List<String> validValues = getEmploymentNatureDict();

        if (!validValues.contains(employmentNature)) {
            return "用工性质必须为\"" + String.join("\"、\"", validValues) + "\"";
        }

        return "";
    }

    /**
     * 获取用工性质字典值（带缓存）
     * @return 字典值列表
     */
    private List<String> getEmploymentNatureDict() {
        // 检查缓存是否过期或未初始化
        if (cachedEmploymentNatures == null || System.currentTimeMillis() - lastEmploymentNatureCacheUpdate > CACHE_EXPIRE_TIME) {
            synchronized (this) {
                // 双重检查锁定
                if (cachedEmploymentNatures == null || System.currentTimeMillis() - lastEmploymentNatureCacheUpdate > CACHE_EXPIRE_TIME) {
                    try {
                        AjaxResult result = remoteFopSystemService.dictType("ev_nature");
                        if (result != null && result.get("data") instanceof List) {
                            List<String> newValidValues = new ArrayList<>();
                            List<?> dictList = (List<?>) result.get("data");
                            for (Object item : dictList) {
                                if (item instanceof Map) {
                                    Map<String, Object> dict = (Map<String, Object>) item;
                                    if (dict.get("dictLabel") != null) {
                                        newValidValues.add(dict.get("dictLabel").toString());
                                    }
                                }
                            }
                            cachedEmploymentNatures = newValidValues;
                            lastEmploymentNatureCacheUpdate = System.currentTimeMillis();
                        }
                        log.error("获取用工性质字典值：{}", cachedEmploymentNatures);
                    } catch (Exception e) {
                        log.error("获取用工性质字典值失败", e);
                        // 如果获取远程字典失败，使用默认值保证功能可用
                        cachedEmploymentNatures = Arrays.asList("正式员工", "实习生", "试用期");
                        lastEmploymentNatureCacheUpdate = System.currentTimeMillis();
                    }
                }
            }
        }
        return cachedEmploymentNatures;
    }

    /**
     * 校验参与考评岗位字段（审核部条件下）
     * @param data 绩效数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateEvaluationPosition(PerformanceData data) {
        String evaluationPosition = data.getEvaluationPosition();
        String dept = data.getDept();

        // 只有当部门为"审核部"时才进行校验（这个条件在调用前已判断）
        // 不得有空值
        if (StringUtils.isEmpty(evaluationPosition)) {
            return "参与考评岗位不能为空";
        }

        // 文本值范围校验
        List<String> validValues = getEvaluationPositionDict();

        if (!validValues.contains(evaluationPosition)) {
            return "参与考评岗位必须为\"" + String.join("\"、\"", validValues) + "\"";
        }

        return "";
    }

    /**
     * 获取参与考评岗位字典值（带缓存）
     * @return 字典值列表
     */
    private List<String> getEvaluationPositionDict() {
        // 检查缓存是否过期或未初始化
        if (cachedEvaluationPositions == null || System.currentTimeMillis() - lastCacheUpdate > CACHE_EXPIRE_TIME) {
            synchronized (this) {
                // 双重检查锁定
                if (cachedEvaluationPositions == null || System.currentTimeMillis() - lastCacheUpdate > CACHE_EXPIRE_TIME) {
                    try {
                        AjaxResult result = remoteFopSystemService.dictType("ev_position");
                        if (result != null && result.get("data") instanceof List) {
                            List<String> newValidValues = new ArrayList<>();
                            List<?> dictList = (List<?>) result.get("data");
                            for (Object item : dictList) {
                                if (item instanceof Map) {
                                    Map<String, Object> dict = (Map<String, Object>) item;
                                    if (dict.get("dictLabel") != null) {
                                        newValidValues.add(dict.get("dictLabel").toString());
                                    }
                                }
                            }
                            cachedEvaluationPositions = newValidValues;
                            lastCacheUpdate = System.currentTimeMillis();
                        }
                        log.error("获取考评岗位字典值：{}", cachedEvaluationPositions);
                    } catch (Exception e) {
                        log.error("获取考评岗位字典值失败", e);
                        // 如果获取远程字典失败，使用默认值保证功能可用
                        cachedEvaluationPositions = Arrays.asList("单据审核岗", "邮件审核岗", "单证审核岗");
                        lastCacheUpdate = System.currentTimeMillis();
                    }
                }
            }
        }
        return cachedEvaluationPositions;
    }

    /**
     * 校验考核周期格式
     * @param evaluationCycle 考核周期字符串
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateEvaluationCycleFormat(String evaluationCycle) {
        // 校验格式，必须是YYYY.MM.DD-YYYY.MM.DD的形式
        if (StringUtils.isEmpty(evaluationCycle)) {
            return "考核周期不能为空";
        }

        // 检查是否包含且仅包含一个"-"分隔符
        if (!evaluationCycle.contains("-") || evaluationCycle.indexOf("-") != evaluationCycle.lastIndexOf("-")) {
            return "考核周期格式错误，应为起始日期-结束日期格式，如：2024.11.01-2025.10.30";
        }

        String[] parts = evaluationCycle.split("-");
        if (parts.length != 2) {
            return "考核周期格式错误，应为起始日期-结束日期格式，如：2024.11.01-2025.10.30";
        }

        String startDateStr = parts[0].trim();
        String endDateStr = parts[1].trim();

        // 校验起始日期和结束日期的格式是否为YYYY.MM.DD
        if (!startDateStr.matches("\\d{4}\\.\\d{2}\\.\\d{2}")) {
            return "考核周期起始日期格式错误，应为YYYY.MM.DD格式，如：2024.11.01";
        }

        if (!endDateStr.matches("\\d{4}\\.\\d{2}\\.\\d{2}")) {
            return "考核周期结束日期格式错误，应为YYYY.MM.DD格式，如：2025.10.30";
        }

        // 进一步验证日期的有效性
        try {
            String[] startDateParts = startDateStr.split("\\.");
            String[] endDateParts = endDateStr.split("\\.");

            int startYear = Integer.parseInt(startDateParts[0]);
            int startMonth = Integer.parseInt(startDateParts[1]);
            int startDay = Integer.parseInt(startDateParts[2]);

            int endYear = Integer.parseInt(endDateParts[0]);
            int endMonth = Integer.parseInt(endDateParts[1]);
            int endDay = Integer.parseInt(endDateParts[2]);

            // 校验月份范围
            if (startMonth < 1 || startMonth > 12) {
                return "考核周期起始日期月份应在01-12之间";
            }

            if (endMonth < 1 || endMonth > 12) {
                return "考核周期结束日期月份应在01-12之间";
            }

            // 校验日期范围
            if (startDay < 1 || startDay > 31) {
                return "考核周期起始日期应在01-31之间";
            }

            if (endDay < 1 || endDay > 31) {
                return "考核周期结束日期应在01-31之间";
            }

            // 简单的日期有效性检查（不考虑闰年等复杂情况）
            int[] daysInMonth = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
            if (startMonth != 2 && startDay > daysInMonth[startMonth - 1]) {
                return "考核周期起始日期无效";
            }

            if (endMonth != 2 && endDay > daysInMonth[endMonth - 1]) {
                return "考核周期结束日期无效";
            }

        } catch (Exception e) {
            return "考核周期日期解析错误";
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
     * @param data 绩效数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateOwnerDeptConsistency(PerformanceData data) {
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
     * @param data 绩效数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateOwnerTeamConsistency(PerformanceData data) {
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

            String userTeam = user.getMyTeam(); // 假设FopSysUser中有team字段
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
     * 校验员工号是否存在以及同一考核周期+参与考评岗位只能有一个员工号
     * @param data 绩效数据
     * @param dataList 所有导入的数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateOwnerIdUniqueness(PerformanceData data, List<PerformanceData> dataList) {
        String ownerId = data.getOwnerId();
        String evaluationCycle = data.getEvaluationCycle();
        String evaluationPosition = data.getEvaluationPosition();

        // 检查必要字段是否存在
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

        // 校验同一考核周期+参与考评岗位只能有一个员工号
        if (StringUtils.isNotEmpty(evaluationCycle) && StringUtils.isNotEmpty(evaluationPosition)) {
            int count = 0;
            for (PerformanceData item : dataList) {
                if (ownerId.equals(item.getOwnerId()) &&
                        evaluationCycle.equals(item.getEvaluationCycle()) &&
                        evaluationPosition.equals(item.getEvaluationPosition())) {
                    count++;
                }
            }

            // 如果在导入数据中出现多次，则给出警告（弱控项）
            if (count > 1) {
                return "员工号" + ownerId + "在同一考核周期(" + evaluationCycle + ")和参与考评岗位(" + evaluationPosition + ")下重复出现";
            }
        }

        return "";
    }

    /**
     * 校验姓名与系统内员工号对应名称的一致性（强控项）
     * @param data 绩效数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateUserNameConsistency(PerformanceData data) {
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
     * 校验绩效考评等级的文本值范围和比例控制
     * @param data 绩效数据
     * @param dataList 所有导入的数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateEvaluationLevelMonth(PerformanceData data, List<PerformanceData> dataList) {
        String evaluationLevel = data.getEvaluationLevelMonth();

        // 1. 不得有空值，文本值范围校验（强控项）
        if (StringUtils.isEmpty(evaluationLevel)) {
            return "绩效考评等级不能为空";
        }

        // 文本值范围校验
        List<String> validValues = Arrays.asList("卓越", "优秀", "良好", "胜任", "不胜任", "不参评");
        if (!validValues.contains(evaluationLevel)) {
            return "绩效考评等级必须为\"卓越\"、\"优秀\"、\"良好\"、\"胜任\"、\"不胜任\"或\"不参评\"";
        }

        // 2. 比例区间控制预警（弱控项）
        String warningMessage = validateEvaluationLevelProportion(evaluationLevel, dataList);

        return warningMessage;
    }

    /**
     * 校验绩效考评等级比例区间控制（弱控项）
     * @param evaluationLevel 绩效考评等级
     * @param dataList 所有导入的数据
     * @return 预警信息，如果没有问题则返回空字符串
     */
    private String validateEvaluationLevelProportion(String evaluationLevel, List<PerformanceData> dataList) {
        // 只对需要比例控制的等级进行校验
        List<String> proportionControlLevels = Arrays.asList("卓越", "优秀", "良好", "胜任", "不胜任");
        if (!proportionControlLevels.contains(evaluationLevel)) {
            return "";
        }

        // 计算当前等级在总数据中的比例
        long totalCount = dataList.size();
        if (totalCount == 0) {
            return "";
        }

        long levelCount = dataList.stream()
                .map(PerformanceData::getEvaluationLevelMonth)
                .filter(level -> evaluationLevel.equals(level))
                .count();

        double proportion = (double) levelCount / totalCount * 100;

        // 根据等级判断比例是否在合理区间内
        boolean isProportionValid = true;
        String expectedRange = "";

        switch (evaluationLevel) {
            case "卓越":
                isProportionValid = proportion >= 0 && proportion <= 10;
                expectedRange = "0-10%";
                break;
            case "优秀":
                isProportionValid = proportion >= 10 && proportion <= 40;
                expectedRange = "10-40%";
                break;
            case "良好":
                isProportionValid = proportion >= 40 && proportion <= 70;
                expectedRange = "40-70%";
                break;
            case "胜任":
                isProportionValid = proportion >= 70 && proportion <= 100;
                expectedRange = "70-100%";
                break;
            case "不胜任":
                isProportionValid = proportion >= 90 && proportion <= 100;
                expectedRange = "90-100%";
                break;
            default:
                return "";
        }

        // 如果比例不在合理区间内，返回预警信息（弱控项）
        if (!isProportionValid) {
            return "绩效考评等级\"" + evaluationLevel + "\"占比为" + String.format("%.2f", proportion) +
                    "%，建议控制在" + expectedRange + "范围内";
        }

        return "";
    }

    /**
     * 校验参与考评岗位排名
     * @param data 绩效数据
     * @param dataList 所有导入的数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateEvaluationTeamRanking(PerformanceData data, List<PerformanceData> dataList) {
        String evaluationTeamRanking = data.getEvaluationTeamRanking();
        String evaluationCycleType = data.getEvaluationCycleType();

        // 1. 考核周期非单月时，不启用规则校验，可为空值
        if (!"月".equals(evaluationCycleType)) {
            return ""; // 不进行校验
        }

        // 2. 考核周期为单月时，规则校验：整数，不得超过参与考评岗位总人数，强控项
        // 检查是否为空
        if (StringUtils.isEmpty(evaluationTeamRanking)) {
            return "参与考评岗位排名不能为空";
        }

        try {
            // 校验是否为整数
            int ranking = Integer.parseInt(evaluationTeamRanking);

            if (ranking <= 0) {
                return "参与考评岗位排名必须为正整数";
            }

            // 校验是否超过参与考评岗位总人数
            // 统计同一参与考评岗位的总人数
            String evaluationPosition = data.getEvaluationPosition();
            if (StringUtils.isNotEmpty(evaluationPosition)) {
                long totalCount = dataList.stream()
                        .filter(item -> evaluationPosition.equals(item.getEvaluationPosition()))
                        .count();

                if (ranking > totalCount) {
                    return "参与考评岗位排名不得超过参与考评岗位总人数(" + totalCount + ")";
                }
            }
        } catch (NumberFormatException e) {
            return "参与考评岗位排名必须为整数";
        }

        return "";
    }

    /**
     * 校验综合得分
     * @param data 绩效数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateCompreScore(PerformanceData data) {
        String compreScoreStr = data.getCompreScore() != null ? data.getCompreScore().toString() : null;
        String evaluationCycleType = data.getEvaluationCycleType();

        // 1. 考核周期非单月时，不启用规则校验，可为空值
        if (!"月".equals(evaluationCycleType)) {
            return ""; // 不进行校验
        }

        // 2. 考核周期为单月时，规则校验：数字格式，2位小数，超过100分或小于0分，预警提示
        // 检查是否为空
        if (StringUtils.isEmpty(compreScoreStr)) {
            return "综合得分不能为空";
        }

        try {
            BigDecimal compreScore = data.getCompreScore();

            // 校验小数位数是否超过2位
            if (compreScore.scale() > 2) {
                return "综合得分必须为数字格式，且最多保留2位小数";
            }

            // 校验分数范围
            if (compreScore.signum() < 0) {
                return "综合得分不能小于0分";
            }

            if (compreScore.subtract(new BigDecimal("100")).signum() > 0) {
                return "综合得分不能超过100分";
            }
        } catch (Exception e) {
            return "综合得分必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验任务池处理标准单量
     * @param data 绩效数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateTaskpoolDocumentNormalCount(PerformanceData data) {
        String taskpoolDocumentNormalCountStr = data.getTaskpoolDocumentNormalCount() != null ? data.getTaskpoolDocumentNormalCount().toString() : null;
        String evaluationCycleType = data.getEvaluationCycleType();

        log.info("校验任务池处理标准单量开始");
        // 1. 考核周期非单月时，不启用规则校验，可为空值
        if (!"月".equals(evaluationCycleType)) {
            return ""; // 不进行校验
        }

        // 2. 考核周期为单月时，规则校验：数字格式，2位小数
        // 检查是否为空
        if (StringUtils.isEmpty(taskpoolDocumentNormalCountStr)) {
            return "任务池处理标准单量不能为空";
        }

        try {
            BigDecimal taskpoolDocumentNormalCount = data.getTaskpoolDocumentNormalCount();

            log.info("校验任务池处理标准单量开始{}", taskpoolDocumentNormalCount);
            // 校验小数位数是否超过2位
            if (taskpoolDocumentNormalCount.scale() > 2) {
                return "任务池处理标准单量必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数
            if (taskpoolDocumentNormalCount.signum() < 0) {
                return "任务池处理标准单量不能为负数";
            }

            // 3. 弱控校验：与报表"共享本日处理表"数据对比
            String warningMessage = validateTaskpoolDocumentWithReport(data, taskpoolDocumentNormalCount);

            return warningMessage;
        } catch (Exception e) {
            return "任务池处理标准单量必须为有效数字格式";
        }
    }


    /**
     * 校验任务池处理标准单量与报表数据的一致性（弱控项）
     * @param data 绩效数据
     * @param taskpoolCount 任务池处理标准单量
     * @return 预警信息，如果没有问题则返回空字符串
     */
    private String validateTaskpoolDocumentWithReport(PerformanceData data, BigDecimal taskpoolCount) {
        try {
            // 构造查询条件
            TaskTotalVo taskTotalVo = new TaskTotalVo();
            taskTotalVo.setName(data.getUserName());

            // 单月情况下startDate和endDate取data.evaluationCycle的值
            String evaluationCycle = data.getEvaluationCycle();
            if (StringUtils.isNotEmpty(evaluationCycle)) {
                String[] parts = evaluationCycle.split("-");
                if (parts.length == 2) {
                    taskTotalVo.setStartDate(parts[0].trim());
                    taskTotalVo.setEndDate(parts[1].trim());
                }
            }

            // 获取用户部门信息
            FopSysUser sysUser = remoteFopSystemService.getUserByUsername(data.getUserName(), SecurityConstants.INNER).getData();
            List<String> deptList = new ArrayList<>();
            if (sysUser != null && sysUser.getDeptId() != null) {
                deptList.add(sysUser.getDeptId().toString());
            }
            taskTotalVo.setDeptList(deptList);

            // 调用TaskTotalService获取报表数据 (修改为使用Map接口)
            List<LinkedHashMap<String, Object>> reportDataList = taskTotalService.getTotal(taskTotalVo);

            // 如果获取到报表数据，进行对比
            if (reportDataList != null && !reportDataList.isEmpty()) {
                // 查找报表中document_type_desc为"合计"的记录
                BigDecimal reportTotal = null;
                for (Map<String, Object> reportData : reportDataList) { // 修改为Map类型
                    Object documentTypeDescObj = reportData.get("document_type_desc");
                    log.info("document_type_descObj: {}", documentTypeDescObj);
                    if (documentTypeDescObj != null && "合计".equals(documentTypeDescObj.toString())) {
                        Object suanObj = reportData.get("suan");
                        if (suanObj != null) {
                            if (suanObj instanceof BigDecimal) {
                                reportTotal = (BigDecimal) suanObj;
                            } else if (suanObj instanceof Number) {
                                reportTotal = new BigDecimal(suanObj.toString());
                            } else {
                                reportTotal = new BigDecimal(suanObj.toString());
                            }
                            break;
                        }
                    }
                }

                // 如果未找到合计数据，返回提示信息
                if (reportTotal == null) {
                    return "未在报表\"共享本日处理表\"中找到合计数据，请核实";
                }

                // 对比数据，如果存在差异则返回预警信息
                if (taskpoolCount != null && reportTotal.compareTo(taskpoolCount) != 0) {
                    return "任务池处理标准单量(" + taskpoolCount + ")与报表\"共享本日处理表\"数据(" + reportTotal + ")不一致，请核实";
                }
            } else {
                // 如果未获取到报表数据，返回提示信息
                return "未能从报表\"共享本日处理表\"获取数据，请核实";
            }
        } catch (Exception e) {
            log.warn("校验任务池处理标准单量与报表数据时发生异常", e);
            // 发生异常时不阻止流程继续，仅记录日志
        }

        return "";
    }

    /**
     * 校验非审单天数
     * @param data 绩效数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateDocumentExamNoDays(PerformanceData data) {
        String documentExamNoDaysStr = data.getDocumentExamNoDays() != null ? data.getDocumentExamNoDays().toString() : null;
        String evaluationCycleType = data.getEvaluationCycleType();
        String evaluationCycle = data.getEvaluationCycle();

        // 1. 考核周期非单月时，不启用规则校验，可为空值
        if (!"月".equals(evaluationCycleType)) {
            return ""; // 不进行校验
        }

        // 2. 考核周期为单月时，规则校验：数字格式，2位小数，不超过月标准工作日，强控项
        // 检查是否为空
        if (StringUtils.isEmpty(documentExamNoDaysStr)) {
            return "非审单天数不能为空";
        }

        try {
            BigDecimal documentExamNoDays = data.getDocumentExamNoDays();

            // 校验小数位数是否超过2位（强控项）
            if (documentExamNoDays.scale() > 2) {
                return "非审单天数必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (documentExamNoDays.signum() < 0) {
                return "非审单天数不能为负数";
            }

            // 校验不超过月标准工作日
            if (StringUtils.isNotEmpty(evaluationCycle)) {
                try {
// 解析考核周期
                    String[] parts = evaluationCycle.split("-");
                    if (parts.length == 2) {
                        String startDateStr = parts[0].trim();
                        String endDateStr = parts[1].trim();

                        // 解析日期字符串为Date对象
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd");
                        Date startDate = sdf.parse(startDateStr);
                        Date endDate = sdf.parse(endDateStr);

                        // 调用存储函数获取月标准工作日
                        BigDecimal workDays = performanceDataMapper.getWorkingDays(startDate, endDate);
                        if (workDays != null) {
                            if (documentExamNoDays.subtract(workDays).signum() > 0) {
                                return "非审单天数不能超过月标准工作日(" + workDays + "天)";
                            }
                        }
                    }
                } catch (ParseException e) {
                    return "考核周期日期格式解析错误";
                }
            }
        } catch (Exception e) {
            return "非审单天数必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验月标准工作日
     * @param data 绩效数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateMonthWorkDays(PerformanceData data) {
        String monthWorkDaysStr = data.getMonthWorkDays() != null ? data.getMonthWorkDays().toString() : null;
        String evaluationCycleType = data.getEvaluationCycleType();
        String evaluationCyclePre = data.getEvaluationCyclePre();

        // 1. 考核周期非单月时，不启用规则校验，可为空值
        if (!"月".equals(evaluationCycleType)) {
            return ""; // 不进行校验
        }

        // 2. 考核周期为单月时，规则校验：数字格式，2位小数，不超过自然月天数，强控项
        // 检查是否为空
        if (StringUtils.isEmpty(monthWorkDaysStr)) {
            return "月标准工作日不能为空";
        }

        try {
            BigDecimal monthWorkDays = data.getMonthWorkDays();

            // 校验小数位数是否超过2位（强控项）
            if (monthWorkDays.scale() > 2) {
                return "月标准工作日必须为数字格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (monthWorkDays.signum() < 0) {
                return "月标准工作日不能为负数";
            }

            // 校验不超过自然月天数
            if (StringUtils.isNotEmpty(evaluationCyclePre)) {
                try {
                    // 解析evaluationCyclePre，格式为yyyy.MM
                    String[] parts = evaluationCyclePre.split("\\.");
                    if (parts.length == 2) {
                        int year = Integer.parseInt(parts[0]);
                        int month = Integer.parseInt(parts[1]);

                        // 获取该月的天数
                        Calendar cal = Calendar.getInstance();
                        cal.set(Calendar.YEAR, year);
                        cal.set(Calendar.MONTH, month - 1); // Calendar.MONTH是从0开始的
                        int maxDaysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

                        BigDecimal maxDays = new BigDecimal(maxDaysInMonth);
                        if (monthWorkDays.subtract(maxDays).signum() > 0) {
                            return "月标准工作日不能超过自然月天数(" + maxDaysInMonth + "天)";
                        }
                    }
                } catch (Exception e) {
                    log.warn("计算自然月天数失败，考核周期预处理值：{}，错误：{}", evaluationCyclePre, e.getMessage());
                    return "月标准工作日解析错误";
                }
            }
        } catch (Exception e) {
            return "月标准工作日必须为有效数字格式";
        }

        return "";
    }

    /**
     * 校验非审单时长占比
     * @param data 绩效数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateDocumentExamNoPercent(PerformanceData data) {
        String documentExamNoPercentStr = data.getDocumentExamNoPercent() != null ? data.getDocumentExamNoPercent().toString() : null;
        String evaluationCycleType = data.getEvaluationCycleType();

        // 1. 考核周期非单月时，不启用规则校验，可为空值
        if (!"月".equals(evaluationCycleType)) {
            return ""; // 不进行校验
        }

        // 2. 考核周期为单月时，百分比（保留2位小数），不超过100.00%，强控项
        // 检查是否为空
        if (StringUtils.isEmpty(documentExamNoPercentStr)) {
            return "非审单时长占比不能为空";
        }

        try {
            BigDecimal documentExamNoPercent = data.getDocumentExamNoPercent();

            // 校验小数位数是否超过2位（强控项）
            if (documentExamNoPercent.scale() > 4) {
                return "非审单时长占比必须为百分比格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (documentExamNoPercent.signum() < 0) {
                return "非审单时长占比不能为负数";
            }

            // 校验不超过100.00%（强控项）
            BigDecimal maxPercent = new BigDecimal("100.00");
            if (documentExamNoPercent.subtract(maxPercent).signum() > 0) {
                return "非审单时长占比不能超过100.00%";
            }
        } catch (Exception e) {
            return "非审单时长占比必须为有效数字格式";
        }

        return "";
    }

    /**
     * 通用数字字段校验方法  校验   1.考核周期为单月，规则校验：数字格式，2位小数，强控项
     *                          2.考核周期非单月时，不启用规则校验，可为空值
     * @param data 绩效数据
     * @param fieldName 字段名称
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateNumericField(PerformanceData data, String fieldName) {
        String fieldValueStr = null;
        BigDecimal fieldValue = null;
        String evaluationCycleType = data.getEvaluationCycleType();

        // 根据字段名称获取对应字段的值
        switch (fieldName) {
            case "折合考核标准单量":
                fieldValue = data.getEvaluationNormalCount();
                break;
            case "处理量得分":
                fieldValue = data.getProcessingCountScore();
                break;
            case "任务池错误标准单":
                fieldValue = data.getTaskpoolDocumentErrorCount();
                break;
            case "质量得分":
                fieldValue = data.getQualityScore();
                break;
            case "质量抽检得分":
                fieldValue = data.getQualityCheckScore();
                break;
            case "岗位资质得分":
                fieldValue = data.getPositionCertificateScore();
                break;
            case "带教时长":
                fieldValue = data.getTeachingTimes();
                break;
            case "带教时长得分":
                fieldValue = data.getTeachingTimesScore();
                break;
            case "授课时长":
                fieldValue = data.getCourseTimes();
                break;
            case "授课时长得分":
                fieldValue = data.getCourseTimesScore();
                break;
            case "课程开发得分":
                fieldValue = data.getCourseDevelopScore();
                break;
            case "学习计划表达成得分":
                fieldValue = data.getLearningPlanAchievementScore();
                break;
            case "日周月复盘达成得分":
                fieldValue = data.getDailyWeeklyMonthlyReviewAchievementScore();
                break;
            case "协同得分":
                fieldValue = data.getCooperateWithScore();
                break;
            case "标准优化得分":
                fieldValue = data.getNormalOptimizeScore();
                break;
            case "系统优化得分":
                fieldValue = data.getSystemOptimizeScore();
                break;
            case "管理建议等其他优化得分":
                fieldValue = data.getManagementOptimizeScore();
                break;
            case "虚假发现得分":
                fieldValue = data.getFalseDiscoveryScore();
                break;
            case "重大项目参与得分":
                fieldValue = data.getProjectPartScore();
                break;
            case "标杆员工得分":
                fieldValue = data.getBenchmarkEmployeeScore();
                break;
            case "优秀指导人得分":
                fieldValue = data.getExcellentMentorScore();
                break;
            case "质量事故扣分":
                fieldValue = data.getQualityAccidentScore();
                break;
            case "考勤迟到扣分":
                fieldValue = data.getLateAttendanceScore();
                break;
            case "5S扣分":
                fieldValue = data.getFiveSScore();
                break;
            case "其他事项扣分":
                fieldValue = data.getOtherScore();
                break;
            case "线下处理量":
                fieldValue = data.getOutlineNormalCount();
                break;
            case "线下错误单量":
                fieldValue = data.getOutlineErrorCount();
                break;
            default:
                return ""; // 不支持的字段
        }

        fieldValueStr = fieldValue != null ? fieldValue.toString() : null;

        // 1. 考核周期非单月时，不启用规则校验，可为空值
        if (!"月".equals(evaluationCycleType)) {
            return ""; // 不进行校验
        }

        // 2. 考核周期为单月时，规则校验：数字格式，2位小数，强控项
        // 检查是否为空
        if (StringUtils.isEmpty(fieldValueStr)) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue != null && fieldValue.stripTrailingZeros().scale() > 4) {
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
     * 通用百分比字段校验方法   1.考核周期为单月，百分比（保留2位小数），强控项
     *                      2.考核周期非单月时，不启用规则校验，可为空值
     * @param data 绩效数据
     * @param fieldName 字段名称
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validatePercentageField(PerformanceData data, String fieldName) {
        String fieldValueStr = null;
        BigDecimal fieldValue = null;
        String evaluationCycleType = data.getEvaluationCycleType();

        // 根据字段名称获取对应字段的值
        switch (fieldName) {
            case "折合考核标准单错误率":
                fieldValue = data.getEvaluationNormalPercent();
                break;
            case "任务池错误率":
                fieldValue = data.getTaskpoolErrorPercent();
                break;
            default:
                return ""; // 不支持的字段
        }

        fieldValueStr = fieldValue != null ? fieldValue.toString() : null;

        // 1. 考核周期非单月时，不启用规则校验，可为空值
        if (!"月".equals(evaluationCycleType)) {
            return ""; // 不进行校验
        }

        // 2. 考核周期为单月时，百分比（保留2位小数），强控项
        // 检查是否为空
        if (StringUtils.isEmpty(fieldValueStr)) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue != null && fieldValue.stripTrailingZeros().scale() > 4) {
                log.info("fieldValue:{}", fieldValue);
                return fieldName + "必须为百分比格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue != null && fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }
        } catch (Exception e) {
            return fieldName + "必须为有效数字格式";
        }

        return "";
    }

    /**
     * 通用百分比字段校验方法（带上限100%）   1.考核周期为单月，百分比（保留2位小数），不超过100.00%，强控项
     *                                  2.考核周期非单月时，不启用规则校验，可为空值
     * @param data 绩效数据
     * @param fieldName 字段名称
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validatePercentageWithLimitField(PerformanceData data, String fieldName) {
        String fieldValueStr = null;
        BigDecimal fieldValue = null;
        String evaluationCycleType = data.getEvaluationCycleType();

        // 根据字段名称获取对应字段的值
        switch (fieldName) {
            case "非审单时长占比":
                fieldValue = data.getDocumentExamNoPercent();
                break;
            case "质量抽检完成率":
                fieldValue = data.getQualityCheckPercent();
                break;
            default:
                return ""; // 不支持的字段
        }

        fieldValueStr = fieldValue != null ? fieldValue.toString() : null;

        // 1. 考核周期非单月时，不启用规则校验，可为空值
        if (!"月".equals(evaluationCycleType)) {
            return ""; // 不进行校验
        }

        // 2. 考核周期为单月时，百分比（保留2位小数），不超过100.00%，强控项
        // 检查是否为空
        if (StringUtils.isEmpty(fieldValueStr)) {
            return fieldName + "不能为空";
        }

        try {
            // 校验小数位数是否超过2位（强控项）
            if (fieldValue != null && fieldValue.scale() > 4) {
                return fieldName + "必须为百分比格式，且最多保留2位小数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue != null && fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }

            // 校验不超过100.00%（强控项）
            // 数据库中100%存储为1.0，所以直接比较
            BigDecimal maxPercent = new BigDecimal("1.00");
            if (fieldValue.subtract(maxPercent).signum() > 0) {
                return fieldName + "不能超过100.00%";
            }
        } catch (Exception e) {
            return fieldName + "必须为有效数字格式";
        }

        return "";
    }

    /**
     * 通用整数字段校验方法
     * @param data 绩效数据
     * @param fieldName 字段名称
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateIntegerField(PerformanceData data, String fieldName) {
        String fieldValueStr = null;
        BigDecimal fieldValue = null;
        String evaluationCycleType = data.getEvaluationCycleType();

        // 根据字段名称获取对应字段的值
        switch (fieldName) {
            case "岗位资质数量":
                fieldValue = data.getPositionCertificateCount();
                break;
            case "课程开发数量":
                fieldValue = data.getCourseDevelopCount();
                break;
            case "标准优化数量":
                fieldValue = data.getNormalOptimizeCount();
                break;
            case "系统优化数量":
                fieldValue = data.getSystemOptimizeCount();
                break;
            case "管理建议等其他优化数量":
                fieldValue = data.getManagementOptimizeCount();
                break;
            case "虚假发现数量":
                fieldValue = data.getFalseDiscoveryCount();
                break;
            case "标杆员工次数":
                fieldValue = data.getBenchmarkEmployeeTimes();
                break;
            case "优秀指导人次数":
                fieldValue = data.getExcellentMentorTimes();
                break;
            case "质量事故次数":
                fieldValue = data.getQualityAccidentTimes();
                break;
            case "考勤迟到次数":
                fieldValue = data.getLateAttendanceTimes();
                break;
            case "5S扣分次数":
                fieldValue = data.getFiveSTimes();
                break;
            default:
                return ""; // 不支持的字段
        }

        fieldValueStr = fieldValue != null ? fieldValue.toString() : null;

        // 1. 考核周期非单月时，不启用规则校验，可为空值
        if (!"月".equals(evaluationCycleType)) {
            return ""; // 不进行校验
        }

        // 2. 考核周期为单月时，规则校验：数字格式，整数，强控项
        // 检查是否为空
        if (StringUtils.isEmpty(fieldValueStr)) {
            return fieldName + "不能为空";
        }

        try {
            // 校验是否为整数（强控项）
            if (fieldValue.scale() > 0) {
                return fieldName + "必须为整数";
            }

            // 校验不能为负数（强控项）
            if (fieldValue.signum() < 0) {
                return fieldName + "不能为负数";
            }
        } catch (Exception e) {
            return fieldName + "必须为有效整数格式";
        }

        return "";
    }

    /**
     * 提交绩效数据
     *
     * @param dataList 绩效数据列表
     * @return 处理结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submitPerformanceData(List<PerformanceData> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return "没有数据需要处理";
        }

        // 2.获取对应校验规则列表
        PerformanceCheckpoint queryParam = new PerformanceCheckpoint();
        queryParam.setPageCode("performanceDate");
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
                PerformanceData data = dataList.get(j);
                String result = "";

                // 对"考核周期"字段进行校验
                if ("考核周期".equals(columnName)) {
                    result = validateEvaluationCycle(data, dataList);
                }
                // 对"部门"字段进行校验
                else if ("部门".equals(columnName)) {
                    result = validateOwnerDeptConsistency(data);
                }
                // 对"小组"字段进行校验
                else if ("小组".equals(columnName)) {
                    result = validateOwnerTeamConsistency(data);
                }
                // 对"用工性质"字段进行校验
                else if ("用工性质".equals(columnName)) {
                    result = validateEmploymentNature(data);
                }
                // 对"员工号"字段进行校验
                else if ("员工号".equals(columnName)) {
                    result = validateOwnerIdUniqueness(data,dataList);
                }
                // 对"姓名"字段进行校验
                else if ("姓名".equals(columnName)) {
                    result = validateUserNameConsistency(data);
                }
                // 对"参与考评岗位"字段进行校验（特定条件下）
                else if ("参与考评岗位".equals(columnName) && "审核部".equals(data.getDept())) {
                    result = validateEvaluationPosition(data);
                }
                // 对绩效考评等级进行校验
                else if ("绩效考评等级".equals(columnName)) {
                    // 文本值范围校验（强控项）
                    result = validateEvaluationLevelMonth(data, dataList);
                }
                // 对参与考评岗位排名进行校验
                else if ("参与考评岗位排名".equals(columnName)) {
                    result = validateEvaluationTeamRanking(data, dataList);
                }
                // 对综合得分进行校验
                else if ("综合得分".equals(columnName)) {
                    result = validateCompreScore(data);
                }
                // 对任务池处理标准单量进行校验
                else if ("任务池处理标准单量".equals(columnName)) {
                    result = validateTaskpoolDocumentNormalCount(data);
                }
                // 对线下处理量进行校验
                else if ("线下处理量".equals(columnName)) {
                    result = validateNumericField(data, "线下处理量");
                }
                // 对非审单天数进行校验
                else if ("非审单天数".equals(columnName)) {
                    result = validateDocumentExamNoDays(data);
                }
                // 对月标准工作日进行校验
                else if ("月标准工作日".equals(columnName)) {
                    result = validateMonthWorkDays(data);
                }
                // 对非审单时长占比进行校验
                else if ("非审单时长占比".equals(columnName)) {
                    result = validatePercentageWithLimitField(data, "非审单时长占比");
                }
                // 对折合考核标准单量进行校验
                else if ("折合考核标准单量".equals(columnName)) {
                    result = validateNumericField(data, "折合考核标准单量");
                }
                // 对折合考核标准单错误率进行校验
                else if ("折合考核标准单错误率".equals(columnName)) {
                    result = validatePercentageField(data, "折合考核标准单错误率");
                }
                // 对处理量得分进行校验
                else if ("处理量得分".equals(columnName)) {
                    result = validateNumericField(data, "处理量得分");
                }
                // 对任务池错误标准单进行校验
                else if ("任务池错误标准单".equals(columnName)) {
                    result = validateNumericField(data, "任务池错误标准单");
                }
                // 对任务池错误率进行校验
                else if ("任务池错误率".equals(columnName)) {
                    result = validatePercentageField(data, "任务池错误率");
                }
                // 对线下错误单量进行校验
                else if ("线下错误单量".equals(columnName)) {
                    result = validateNumericField(data, "线下错误单量");
                }
                // 对质量得分进行校验
                else if ("质量得分".equals(columnName)) {
                    result = validateNumericField(data, "质量得分");
                }
                // 对质量抽检完成率进行校验
                else if ("质量抽检完成率".equals(columnName)) {
                    result = validatePercentageWithLimitField(data, "质量抽检完成率");
                }
                // 对质量抽检得分进行校验
                else if ("质量抽检得分".equals(columnName)) {
                    result = validateNumericField(data, "质量抽检得分");
                }
                // 对岗位资质得分进行校验
                else if ("岗位资质得分".equals(columnName)) {
                    result = validateNumericField(data, "岗位资质得分");
                }
                // 对带教时长进行校验
                else if ("带教时长".equals(columnName)) {
                    result = validateNumericField(data, "带教时长");
                }
                // 对带教时长得分进行校验
                else if ("带教时长得分".equals(columnName)) {
                    result = validateNumericField(data, "带教时长得分");
                }
                // 对授课时长进行校验
                else if ("授课时长".equals(columnName)) {
                    result = validateNumericField(data, "授课时长");
                }
                // 对授课时长得分进行校验
                else if ("授课时长得分".equals(columnName)) {
                    result = validateNumericField(data, "授课时长得分");
                }
                // 对课程开发得分进行校验
                else if ("课程开发得分".equals(columnName)) {
                    result = validateNumericField(data, "课程开发得分");
                }
                // 对学习计划表达成得分进行校验
                else if ("学习计划表达成得分".equals(columnName)) {
                    result = validateNumericField(data, "学习计划表达成得分");
                }
                // 对日周月复盘达成得分进行校验
                else if ("日周月复盘达成得分".equals(columnName)) {
                    result = validateNumericField(data, "日周月复盘达成得分");
                }
                // 对协同得分进行校验
                else if ("协同得分".equals(columnName)) {
                    result = validateNumericField(data, "协同得分");
                }
                // 对标准优化得分进行校验
                else if ("标准优化得分".equals(columnName)) {
                    result = validateNumericField(data, "标准优化得分");
                }
                // 对系统优化得分进行校验
                else if ("系统优化得分".equals(columnName)) {
                    result = validateNumericField(data, "系统优化得分");
                }
                // 对管理建议等其他优化得分进行校验
                else if ("管理建议等其他优化得分".equals(columnName)) {
                    result = validateNumericField(data, "管理建议等其他优化得分");
                }
                // 对虚假发现得分进行校验
                else if ("虚假发现得分".equals(columnName)) {
                    result = validateNumericField(data, "虚假发现得分");
                }
                // 对重大项目参与得分进行校验
                else if ("重大项目参与得分".equals(columnName)) {
                    result = validateNumericField(data, "重大项目参与得分");
                }
                // 对标杆员工得分进行校验
                else if ("标杆员工得分".equals(columnName)) {
                    result = validateNumericField(data, "标杆员工得分");
                }
                // 对优秀指导人得分进行校验
                else if ("优秀指导人得分".equals(columnName)) {
                    result = validateNumericField(data, "优秀指导人得分");
                }
                // 对质量事故扣分进行校验
                else if ("质量事故扣分".equals(columnName)) {
                    result = validateNumericField(data, "质量事故扣分");
                }
                // 对考勤迟到扣分进行校验
                else if ("考勤迟到扣分".equals(columnName)) {
                    result = validateNumericField(data, "考勤迟到扣分");
                }
                // 对5S扣分进行校验
                else if ("5S扣分".equals(columnName)) {
                    result = validateNumericField(data, "5S扣分");
                }
                // 对其他事项扣分进行校验
                else if ("其他事项扣分".equals(columnName)) {
                    result = validateNumericField(data, "其他事项扣分");
                }
                // 对岗位资质数量进行校验
                else if ("岗位资质数量".equals(columnName)) {
                    result = validateIntegerField(data, "岗位资质数量");
                }
                // 对课程开发数量进行校验
                else if ("课程开发数量".equals(columnName)) {
                    result = validateIntegerField(data, "课程开发数量");
                }
                // 对标准优化数量进行校验
                else if ("标准优化数量".equals(columnName)) {
                    result = validateIntegerField(data, "标准优化数量");
                }
                // 对系统优化数量进行校验
                else if ("系统优化数量".equals(columnName)) {
                    result = validateIntegerField(data, "系统优化数量");
                }
                // 对管理建议等其他优化数量进行校验
                else if ("管理建议等其他优化数量".equals(columnName)) {
                    result = validateIntegerField(data, "管理建议等其他优化数量");
                }
                // 对虚假发现数量进行校验
                else if ("虚假发现数量".equals(columnName)) {
                    result = validateIntegerField(data, "虚假发现数量");
                }
                // 对标杆员工次数进行校验
                else if ("标杆员工次数".equals(columnName)) {
                    result = validateIntegerField(data, "标杆员工次数");
                }
                // 对优秀指导人次数进行校验
                else if ("优秀指导人次数".equals(columnName)) {
                    result = validateIntegerField(data, "优秀指导人次数");
                }
                // 对质量事故次数进行校验
                else if ("质量事故次数".equals(columnName)) {
                    result = validateIntegerField(data, "质量事故次数");
                }
                // 对考勤迟到次数进行校验
                else if ("考勤迟到次数".equals(columnName)) {
                    result = validateIntegerField(data, "考勤迟到次数");
                }
                // 对5S扣分次数进行校验
                else if ("5S扣分次数".equals(columnName)) {
                    result = validateIntegerField(data, "5S扣分次数");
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
                boolean isStrongControl = "考核周期".equals(columnName) ||
                        "用工性质".equals(columnName) ||
                        ("参与考评岗位".equals(columnName) && rowNumbers.size() > 0) ||
                        "姓名".equals(columnName) ||
                        ("绩效考评等级".equals(columnName) && rowNumbers.size() > 0 && !isProportionWarning(errorMsg)) ||
                        ("参与考评岗位排名".equals(columnName) && rowNumbers.size() > 0) ||
                        ("综合得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("线下处理量".equals(columnName) && rowNumbers.size() > 0) ||
                        ("非审单天数".equals(columnName) && rowNumbers.size() > 0) ||
                        ("月标准工作日".equals(columnName) && rowNumbers.size() > 0) ||
                        ("非审单时长占比".equals(columnName) && rowNumbers.size() > 0) ||
                        ("折合考核标准单量".equals(columnName) && rowNumbers.size() > 0) ||
                        ("折合考核标准单错误率".equals(columnName) && rowNumbers.size() > 0) ||
                        ("处理量得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("任务池错误标准单".equals(columnName) && rowNumbers.size() > 0) ||
                        ("任务池错误率".equals(columnName) && rowNumbers.size() > 0) ||
                        ("线下错误单量".equals(columnName) && rowNumbers.size() > 0) ||
                        ("质量得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("质量抽检完成率".equals(columnName) && rowNumbers.size() > 0) ||
                        ("质量抽检得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("岗位资质得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("带教时长".equals(columnName) && rowNumbers.size() > 0) ||
                        ("带教时长得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("授课时长".equals(columnName) && rowNumbers.size() > 0) ||
                        ("授课时长得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("课程开发得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("学习计划表达成得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("日周月复盘达成得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("协同得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("标准优化得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("系统优化得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("管理建议等其他优化得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("虚假发现得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("重大项目参与得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("标杆员工得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("优秀指导人得分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("质量事故扣分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("考勤迟到扣分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("5S扣分".equals(columnName) && rowNumbers.size() > 0) ||
                        ("其他事项扣分".equals(columnName) && rowNumbers.size() > 0);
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
            IPerformanceDataService proxy = (IPerformanceDataService) AopContext.currentProxy();
            proxy.updateCheckpointTable(activeCheckpoints, disabledCheckpoints);

            throw new ServiceException("存在强控项校验不通过，请修正后重新提交！");
        }

        // 没有强控错误，将所有数据的billFlag设置为'2'
        for (PerformanceData data : dataList) {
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

    // 辅助方法判断是否为比例预警
    private boolean isProportionWarning(String errorMsg) {
        return errorMsg != null && errorMsg.contains("占比为") && errorMsg.contains("建议控制在");
    }
}



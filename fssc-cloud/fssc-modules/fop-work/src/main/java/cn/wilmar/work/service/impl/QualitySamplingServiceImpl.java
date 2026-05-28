package cn.wilmar.work.service.impl;

import java.util.*;

import cn.wilmar.work.domain.PerformanceCheckpoint;
import cn.wilmar.work.domain.QualitySamplingInfo;
import cn.wilmar.work.mapper.SuggestionMapper;
import cn.wilmar.work.service.IPerformanceCheckpointService;
import cn.wilmar.work.service.IQualitySamplingInfoService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.QualitySamplingMapper;
import cn.wilmar.work.domain.QualitySampling;
import cn.wilmar.work.service.IQualitySamplingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import static com.ruoyi.common.core.utils.PageUtils.startPage;

/**
 * 质量抽检管理Service业务层处理
 * 
 * @author lujunda
 * @date 2025-12-24
 */
@Service
public class QualitySamplingServiceImpl extends ServiceImpl<QualitySamplingMapper, QualitySampling> implements IQualitySamplingService
{
    @Autowired
    private QualitySamplingMapper qualitySamplingMapper;

    @Autowired
    private SuggestionMapper suggestionMapper;
    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private IQualitySamplingInfoService qualitySamplingInfoService;

    @Autowired
    private IPerformanceCheckpointService performanceCheckpointService;

    @Autowired
    private QualitySamplingInfoServiceImpl qualitySamplingInfoServiceImpl;

    private static final Logger log = LoggerFactory.getLogger(QualitySamplingServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 质量抽检管理主键
     * @return 质量抽检管理
     */
    @Slave
    @Override
    public QualitySampling selectQualitySamplingById(String id) {
        LambdaQueryWrapper<QualitySampling> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QualitySampling::getId, id)
            .orderByDesc(QualitySampling::getCreateTime)
            .last("limit 1");
        return qualitySamplingMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param qualitySampling 质量抽检管理
     * @return 质量抽检管理
     */
    @Slave
    @Override
    public List<QualitySampling> selectQualitySamplingList(QualitySampling qualitySampling) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<QualitySampling> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(qualitySampling.getXxx()), QualitySampling::getXxx, qualitySampling.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return qualitySamplingMapper.selectQualitySamplingList(qualitySampling);
    }

    /**
     * 新增
     * 
     * @param qualitySampling 质量抽检管理
     * @return 结果
     */
    @Override
    public boolean insertQualitySampling(QualitySampling qualitySampling) {
        qualitySampling.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(qualitySampling);
    }

    /**
     * 修改
     * 
     * @param qualitySampling 质量抽检管理
     * @return 结果
     */
    @Override
    public boolean updateQualitySampling(QualitySampling qualitySampling)
    {
        qualitySampling.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(qualitySampling);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的质量抽检管理主键
     * @return 结果
     */
    @Override
    public boolean deleteQualitySamplingByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 质量抽检管理主键
     * @return 结果
     */
    @Override
    public boolean deleteQualitySamplingById(String id)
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
    public String importQualitySampling(List<QualitySampling> dataList, boolean updateSupport, String operName)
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

    /**
     * 保存质量抽检草稿
     *
     * @param qualitySampling 质量抽检主表数据
     * @return QualitySampling 保存后的数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public QualitySampling saveQualitySamplingDraft(QualitySampling qualitySampling) {
        // 检查是否为新增还是更新
        if (qualitySampling.getId() == null || qualitySampling.getId().isEmpty()) {
            // 新增流程，生成流水号
            try {
                String taskNo = remoteFopSystemService.getCodeFromNotice("qualitySampling", SecurityConstants.INNER).getData();
                qualitySampling.setTaskNo(taskNo);

                // 设置创建时间和创建人
                qualitySampling.setCreateTime(DateUtils.getNowDate());
                qualitySampling.setCreateBy(FopSecurityUtils.getUsername());

                // 保存新记录
                this.save(qualitySampling);
            } catch (Exception e) {
                log.error("生成质量抽检任务单号失败", e);
                throw new ServiceException("生成任务单号失败：" + e.getMessage());
            }
        } else {
            // 更新流程，直接更新记录
            qualitySampling.setUpdateTime(DateUtils.getNowDate());
            qualitySampling.setUpdateBy(FopSecurityUtils.getUsername());

            // 检查记录是否存在
            QualitySampling existingRecord = this.getById(qualitySampling.getId());
            if (existingRecord == null) {
                throw new ServiceException("要更新的记录不存在");
            }

            // 更新记录
            this.updateById(qualitySampling);
        }

        return qualitySampling;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String publishQualitySamplingTask(QualitySampling qualitySampling, List<QualitySamplingInfo> qualitySamplingInfoList) {
        try {
            // 1. 主表处理：发布草稿并设置 billFlag 为 "4"进入到待办的状态
            qualitySampling.setBillFlag("4");
            QualitySampling savedMainData = saveQualitySamplingDraft(qualitySampling);

            // 2. 获取需要校验的字段列表
            PerformanceCheckpoint queryParam = new PerformanceCheckpoint();
            queryParam.setPageCode("samplingTaskRelease");
            List<PerformanceCheckpoint> checkpointList = performanceCheckpointService.selectPerformancecheckpointList(queryParam);

            // 过滤出启用的规则（isDisabled = 0）
            List<PerformanceCheckpoint> activeCheckpoints = checkpointList.stream()
                    .filter(checkpoint -> "0".equals(checkpoint.getIsDisabled()))
                    .toList();

            // 提取需要校验的字段名
            Set<String> requiredFields = activeCheckpoints.stream()
                    .map(PerformanceCheckpoint::getColumnName)
                    .collect(Collectors.toSet());

            // 3. 子表处理：动态校验强控项
            boolean hasStrongControlError = false;

            for (QualitySamplingInfo info : qualitySamplingInfoList) {
                // 校验业务单号（如果在规则列表中）
                if (requiredFields.contains("业务单号")) {
                    String documentNumberResult = qualitySamplingInfoServiceImpl.validateDocumentNumber(info);
                    if (StringUtils.isNotEmpty(documentNumberResult)) {
                        hasStrongControlError = true;
                        break;
                    }
                }

                // 校验抽检人员ID（如果在规则列表中）
                if (requiredFields.contains("抽检人员ID")) {
                    String userCodeResult = qualitySamplingInfoServiceImpl.validateUserCode(info);
                    if (StringUtils.isNotEmpty(userCodeResult)) {
                        hasStrongControlError = true;
                        break;
                    }
                }

                // 校验抽检人员姓名一致性（如果在规则列表中）
                if (requiredFields.contains("抽检人员姓名")) {
                    String userNameResult = qualitySamplingInfoServiceImpl.validateUserNameConsistency(info);
                    if (StringUtils.isNotEmpty(userNameResult)) {
                        hasStrongControlError = true;
                        break;
                    }
                }
            }

            // 如果存在强控错误，抛出异常
            if (hasStrongControlError) {
                throw new ServiceException("存在强控项校验不通过，请修正后重新发布！");
            }

            // 4. 校验通过后，清空所有启用规则的 checkOutcome 字段
            for (PerformanceCheckpoint checkpoint : activeCheckpoints) {
                checkpoint.setCheckOutcome("");
                performanceCheckpointService.updatePerformancecheckpoint(checkpoint);
            }

            // 设置子表的 taskNo 和 billFlag
            for (int i = 0; i < qualitySamplingInfoList.size(); i++) {
                QualitySamplingInfo info = qualitySamplingInfoList.get(i);

                // 主表 taskNo 赋值给子表
                info.setTaskNo(savedMainData.getTaskNo());
                // 因为现在EXCEL直接分配到人，所以赋值为4（认领到待办状态）
                info.setBillFlag("4");
                // 生成四位流水号（从0001开始）
                String sequenceNumber = String.format("%04d", i + 1);
                // 拼接 samplingTaskNo：taskNo-四位流水号
                info.setSamplingTaskNo(savedMainData.getTaskNo() + "-" + sequenceNumber);
            }

            // 批量更新子表数据
            boolean detailUpdated = qualitySamplingInfoService.updateBatchById(qualitySamplingInfoList);
            if (!detailUpdated) {
                throw new RuntimeException("更新子表数据失败");
            }

            return "任务发布成功";
        } catch (Exception e) {
            throw new RuntimeException("任务发布失败：" + e.getMessage());
        }
    }

    @Slave
    @Override
    public List<QualitySampling> selectHistorySamplingList(QualitySampling query) {
        if ((query.getUserTeam() != null && !query.getUserTeam().isEmpty())
                || (query.getUserCode() != null && !query.getUserCode().isEmpty())) {
            List<String> userCodeList = new ArrayList<>();

            if (query.getUserCode() != null && !query.getUserCode().isEmpty()) {
                userCodeList.add(query.getUserCode());
            }

            if (query.getUserTeam() != null && !query.getUserTeam().isEmpty()) {
                try {
                    LambdaQueryWrapper<QualitySamplingInfo> infoQueryWrapper = new LambdaQueryWrapper<>();
                    infoQueryWrapper.select(QualitySamplingInfo::getUserCode)
                            .eq(QualitySamplingInfo::getIsDeleted, "0")
                            .isNotNull(QualitySamplingInfo::getUserCode);

                    List<QualitySamplingInfo> allInfoList = qualitySamplingInfoService.list(infoQueryWrapper);

                    if (!allInfoList.isEmpty()) {
                        List<String> allUserCodes = allInfoList.stream()
                                .map(QualitySamplingInfo::getUserCode)
                                .filter(code -> code != null && !code.isEmpty())
                                .distinct()
                                .collect(Collectors.toList());

                        if (!allUserCodes.isEmpty()) {
                            R<List<FopSysUser>> userListR = remoteFopSystemService.listBatchByUsercode(allUserCodes);
                            if (userListR != null && userListR.getData() != null) {
                                List<String> teamUserCodes = userListR.getData().stream()
                                        .filter(user -> query.getUserTeam().equals(user.getMyTeam()))
                                        .map(FopSysUser::getUserCode)
                                        .collect(Collectors.toList());

                                if (query.getUserCode() != null && !query.getUserCode().isEmpty()) {
                                    userCodeList.retainAll(teamUserCodes);
                                } else {
                                    userCodeList.addAll(teamUserCodes);
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    log.warn("根据组别查询用户列表失败，userTeam: {}", query.getUserTeam(), e);
                }
            }

            if (userCodeList.isEmpty()) {
                return new ArrayList<>();
            }

            query.setUserCodeList(userCodeList);
        }

        return qualitySamplingMapper.selectHistorySamplingList(query);
    }

    @Override
    public void calculateVirtualFields(QualitySampling qualitySampling) {
        String taskNo = qualitySampling.getTaskNo();

        // 查询子表数据
        List<QualitySamplingInfo> detailList = qualitySamplingInfoService.lambdaQuery()
                .eq(QualitySamplingInfo::getTaskNo, taskNo)
                .eq(QualitySamplingInfo::getIsDeleted, "0")
                .list();

        // 单据量：子表中与 taskNo 相同的数据项数量
        int documentCount = detailList.size();
        qualitySampling.setDocumentCount(String.valueOf(documentCount));

        // 已完成抽检量：子表中 billFlag 为 "9" 的数据项数量
        long completedSamplingCount = detailList.stream()
                .map(QualitySamplingInfo::getBillFlag)
                .filter("9"::equals)
                .count();
        qualitySampling.setCompletedSamplingCount(String.valueOf(completedSamplingCount));

        // 完成率：已完成抽检量 / 单据量，保留两位小数并加上 %
        String completionRate = documentCount > 0
                ? String.format("%.2f%%", (double) completedSamplingCount / documentCount * 100)
                : "0.00%";
        qualitySampling.setSamplingCompletionRate(completionRate);

        // 发现瑕疵率：子任务中 is_defect_found = 1 的条数 / 子任务总数（与 calculateStatistics 口径一致）
        long defectFoundCount = detailList.stream()
                .filter(info -> "1".equals(info.getIsDefectFound()))
                .count();
        String samplingDetectedDefectRate = documentCount > 0
                ? String.format("%.2f%%", (double) defectFoundCount / documentCount * 100)
                : "0.00%";
        qualitySampling.setSamplingDetectedDefectRate(samplingDetectedDefectRate);

        // 抽检人瑕疵率：子任务中 is_sampler_defect = 1 的条数 / 子任务总数
        long samplerDefectCount = detailList.stream()
                .filter(info -> "1".equals(info.getIsSamplerDefect()))
                .count();
        String samplerDefectRate = documentCount > 0
                ? String.format("%.2f%%", (double) samplerDefectCount / documentCount * 100)
                : "0.00%";
        qualitySampling.setSamplerDefectRate(samplerDefectRate);
    }

    /**
     * 终止质量抽检任务
     *
     * @param taskData 包含主表和子表数据的对象
     * @return 操作结果信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String endQualitySamplingTask(Map<String, Object> taskData) {
        // 1. 从 taskData 中提取主表数据
        QualitySampling qualitySampling = new ObjectMapper().convertValue(
                taskData.get("main"), QualitySampling.class);

        // 2. 从 taskData 中提取子表数据列表
        List<QualitySamplingInfo> qualitySamplingInfoList = new ObjectMapper().convertValue(
                taskData.get("detail"), new TypeReference<List<QualitySamplingInfo>>() {});

        // 3. 处理主表数据
        String originalBillFlag = qualitySampling.getBillFlag();
        if (!"9".equals(originalBillFlag)) {
            qualitySampling.setBillFlag("6");
            qualitySampling.setRemark("人为终止任务 源节点：" + originalBillFlag);
            updateById(qualitySampling); // 更新主表
        }

        // 4. 处理子表数据
        if (qualitySamplingInfoList != null && !qualitySamplingInfoList.isEmpty()) {
            for (QualitySamplingInfo info : qualitySamplingInfoList) {
                String originalSubBillFlag = info.getBillFlag();
                if (!"9".equals(originalSubBillFlag)) {
                    info.setBillFlag("6");
                    info.setRemark("人为终止任务 源节点：" + originalSubBillFlag);
                }
            }
            qualitySamplingInfoService.updateBatchById(qualitySamplingInfoList); // 批量更新子表
        }

        return "任务终止成功";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int overdueQualitySamplingJob() {
        // 获取当前日期
        Date currentDate = new Date();

        // 构建查询条件：未删除、billFlag 不为 6、9、0、7
        LambdaQueryWrapper<QualitySampling> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(QualitySampling::getIsDeleted, "0")
                .notIn(QualitySampling::getBillFlag, Arrays.asList("6", "9", "0", "7"));

        // 查询符合条件的数据
        List<QualitySampling> overdueList = this.list(queryWrapper);

        // 过滤出超期的数据并更新
        List<QualitySampling> toUpdateList = overdueList.stream()
                .filter(item -> item.getSamplingCompletionDeadline() != null &&
                        item.getSamplingCompletionDeadline().before(currentDate))
                .peek(item -> {
                    // 更新 billFlag 为 7
                    item.setBillFlag("7");
                    // 设置 remark 字段
                    item.setRemark("超期，系统自动更改，原节点（" + item.getBillFlag() + "）");
                })
                .collect(Collectors.toList());

        // 批量更新主表
        if (!toUpdateList.isEmpty()) {
            this.updateBatchById(toUpdateList);
        }

        // 提取超期主表数据的 taskNo 列表
        List<String> taskNos = toUpdateList.stream()
                .map(QualitySampling::getTaskNo)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 处理子表超期数据
        if (!taskNos.isEmpty()) {
            // 构建子表查询条件：未删除、billFlag 不为 6、9、0、7，且 taskNo 在主表超期数据中
            LambdaQueryWrapper<QualitySamplingInfo> detailQueryWrapper = new LambdaQueryWrapper<>();
            detailQueryWrapper.in(QualitySamplingInfo::getTaskNo, taskNos)
                    .eq(QualitySamplingInfo::getIsDeleted, "0")
                    .notIn(QualitySamplingInfo::getBillFlag, Arrays.asList("6", "9", "0", "7"));

            // 查询符合条件的子表数据
            List<QualitySamplingInfo> overdueDetailList = qualitySamplingInfoService.list(detailQueryWrapper);

            // 过滤出超期的子表数据并更新
            List<QualitySamplingInfo> toUpdateDetailList = overdueDetailList.stream()
                    .peek(item -> {
                        // 更新子表 billFlag 为 7
                        item.setBillFlag("7");
                        // 设置 remark 字段
                        item.setRemark("超期，系统自动更改，原节点（" + item.getBillFlag() + "）");
                    })
                    .collect(Collectors.toList());

            // 批量更新子表
            if (!toUpdateDetailList.isEmpty()) {
                qualitySamplingInfoService.updateBatchById(toUpdateDetailList);
            }

            // 删除 work_suggestion 表中符合条件的数据
            for (QualitySamplingInfo info : overdueDetailList) {
                String samplingTaskNo = info.getSamplingTaskNo();
                if (StringUtils.isNotEmpty(samplingTaskNo)) {
                    try {
                        // 构建删除条件：sampling_task_no 相等、evaluator_result 为 0、is_deleted 为 0
                        LambdaQueryWrapper<cn.wilmar.work.domain.Suggestion> suggestionQueryWrapper = new LambdaQueryWrapper<>();
                        suggestionQueryWrapper.eq(cn.wilmar.work.domain.Suggestion::getSamplingTaskNo, samplingTaskNo)
                                .eq(cn.wilmar.work.domain.Suggestion::getEvaluatorResult, "0")
                                .eq(cn.wilmar.work.domain.Suggestion::getIsDeleted, "0");

                        // 执行删除操作
                        int deletedCount = suggestionMapper.delete(suggestionQueryWrapper);
                        if (deletedCount > 0) {
                            log.info("删除 work_suggestion 数据成功，samplingTaskNo: {}, 删除条数：{}",
                                    samplingTaskNo, deletedCount);
                        }
                    } catch (Exception e) {
                        log.info("删除 work_suggestion 数据失败，samplingTaskNo: {}", samplingTaskNo, e);
                    }
                }
            }
        }

        // 返回处理的总条数（主表 + 子表）
        return toUpdateList.size() + taskNos.size();
    }

    @Override
    @Slave
    public List<QualitySampling> exportHistorySamplingList(QualitySampling query) {
        log.info("开始执行历史抽检数据导出{}", query);
        // 1. 获取原始的历史抽检数据
        List<QualitySampling> mainList = selectHistorySamplingList(query);

        // 2. 创建结果列表
        List<QualitySampling> exportList = new ArrayList<>();

        // 3. 遍历每条主表记录
        for (QualitySampling mainRecord : mainList) {
            String taskNo = mainRecord.getTaskNo();

            // 4. 根据taskNo查询对应的子表记录
            List<QualitySamplingInfo> detailList = qualitySamplingInfoService.lambdaQuery()
                    .eq(QualitySamplingInfo::getTaskNo, taskNo)
                    .eq(QualitySamplingInfo::getIsDeleted, "0")
                    .list();

            // 5. 根据子表数量拆分主表记录
            if (detailList.isEmpty()) {
                // 如果没有子表记录，直接添加主表记录
                exportList.add(mainRecord);
            } else {
                // 有子表记录，按子表数量拆分
                for (int i = 0; i < detailList.size(); i++) {
                    QualitySampling exportRecord = new QualitySampling();
                    // 使用Spring的BeanUtils进行浅拷贝
                    BeanUtils.copyProperties(mainRecord, exportRecord,"id");

                    // 设置拆分序号（用于标识这是第几条拆分记录）
                    exportRecord.setSamplingTaskNo(taskNo + "-" + String.format("%04d", i + 1));

                    // 获取对应的子表记录
                    QualitySamplingInfo detailRecord = detailList.get(i);

                    // 将子表的关键信息补充到导出记录中
                    exportRecord.setUserName(detailRecord.getUserName());
                    if (StringUtils.isNotEmpty(detailRecord.getUserCode())) {
                        try {
                            FopSysUser userInfo = remoteFopSystemService.getUserByUserCode(detailRecord.getUserCode(), SecurityConstants.INNER).getData();
                            if (userInfo != null) {
                                exportRecord.setUserTeam(userInfo.getMyTeam());
                                exportRecord.setUserCode(userInfo.getUserCode());
                            } else {
                                exportRecord.setUserTeam("");
                                exportRecord.setUserCode(detailRecord.getUserCode());
                            }
                        } catch (Exception e) {
                            log.warn("根据用户代码获取用户信息失败，userCode: {}", detailRecord.getUserCode(), e);
                            exportRecord.setUserTeam("");
                            exportRecord.setUserCode(detailRecord.getUserCode());
                        }
                    } else {
                        exportRecord.setUserTeam("");
                        exportRecord.setUserCode("");
                    }
                    String originalBillFlag = detailRecord.getBillFlag();
                    String convertedBillFlag = switch (originalBillFlag) {
                        case "4" -> "进行中";
                        case "6" -> "终止任务";
                        case "7" -> "已关闭";
                        case "9" -> "已完成";
                        default -> originalBillFlag; // 其他情况保持原样
                    };
                    exportRecord.setBillFlag(convertedBillFlag);
                    exportRecord.setIsCompleted(detailRecord.getBillFlag().equals("9")?"是":"否");
                    if(detailRecord.getIsDefectFound() != null){
                        exportRecord.setIsDefectFound(detailRecord.getIsDefectFound().equals("1")?"是":"否");
                    }
                    if(detailRecord.getIsSamplerDefect() != null){
                        exportRecord.setIsSamplerDefect(detailRecord.getIsSamplerDefect().equals("1")?"是":"否");
                    }
                    exportList.add(exportRecord);
                }
            }
        }

        // 根据查询条件中的userCode进行最终筛选
        if (StringUtils.isNotEmpty(query.getUserCode())) {
            exportList = exportList.stream()
                    .filter(record -> query.getUserCode().equals(record.getUserCode()))
                    .filter(record -> query.getUserTeam().equals(record.getUserTeam()))
                    .collect(Collectors.toList());
        }

        return exportList;
    }

    /**
    * 根据抽样任务单号更新瑕疵确认状态
    *
    * @param samplingTaskNo 抽样任务单号
    * @param isXcFlag 瑕疵标记状态 (0:非瑕疵, 1:是瑕疵)
    * @return boolean 更新结果
    */
    @Override
    public boolean updateDefectConfirmation(String samplingTaskNo, String isXcFlag) {
        if (StringUtils.isEmpty(samplingTaskNo)) {
            log.info("samplingTaskNo为空，无需更新QualitySamplingInfo");
            return true;
        }

        try {
            // 根据sampling_task_no查询QualitySamplingInfo记录
            LambdaQueryWrapper<QualitySamplingInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(QualitySamplingInfo::getSamplingTaskNo, samplingTaskNo)
                    .eq(QualitySamplingInfo::getIsDeleted, "0");
            QualitySamplingInfo qualitySamplingInfo = qualitySamplingInfoService.getOne(queryWrapper);
            if (qualitySamplingInfo != null) {
                // 根据isXcFlag设置isDefectComfirmed
                qualitySamplingInfo.setIsDefectComfirmed(isXcFlag);
                // 更新QualitySamplingInfo记录
                boolean updateResult = qualitySamplingInfoService.updateById(qualitySamplingInfo);
                if (updateResult) {
                    log.info("成功更新QualitySamplingInfo记录，samplingTaskNo: {}",
                            samplingTaskNo);
                    return true;
                } else {
                    log.warn("更新QualitySamplingInfo记录失败，samplingTaskNo: {}", samplingTaskNo);
                    return false;
                }
            } else {
                log.info("未找到对应的QualitySamplingInfo记录，samplingTaskNo: {}", samplingTaskNo);
                return true;
            }
        } catch (Exception e) {
            log.error("更新QualitySamplingInfo表时发生异常，samplingTaskNo: {}", samplingTaskNo, e);
            return false;
        }
    }
}

package cn.wilmar.work.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import cn.wilmar.work.domain.*;
import cn.wilmar.work.domain.vo.QualitySamplingInfoVo;
import cn.wilmar.work.factory.impl.ChangeFocStatusHandler;
import cn.wilmar.work.mapper.*;
import cn.wilmar.work.service.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.context.SecurityContextHolder;
import cn.wilmar.work.domain.QualitySamplingFlaw;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 质量抽检子表Service业务层处理
 * 
 * @author lujunda
 * @date 2026-01-05
 */
@Service
public class QualitySamplingInfoServiceImpl extends ServiceImpl<QualitySamplingInfoMapper, QualitySamplingInfo> implements IQualitySamplingInfoService
{
    @Autowired
    private QualitySamplingInfoMapper qualitySamplingInfoMapper;

    @Autowired
    private DocumenSpilitMapper documenSpilitMapper;

    @Autowired
    private IPerformanceCheckpointService performanceCheckpointService;

    @Autowired
    private EpmpendingTurnoverMapper epmpendingTurnoverMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private EpmpendingMapper epmpendingMapper;

    @Autowired
    private FlawpendingMapper flawpendingMapper;

    @Autowired
    private QualitySamplingMapper qualitySamplingMapper;

    @Autowired
    private IQualitySamplingFlawService qualitySamplingFlawService;

    @Autowired
    @Lazy
    private IQualitySamplingService qualitySamplingService;

    @Autowired
    private IWorkDocumenMdataService workDocumenMdataService;

    @Autowired
    private IDocumentAuditResultExpenselineCheckpointService documentAuditResultExpenselineCheckpointService;

    @Autowired
    private EpmpendingServiceImpl epmpendingService;

    @Autowired
    private SuggestionMapper suggestionMapper;

    private static final Logger log = LoggerFactory.getLogger(QualitySamplingInfoServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 质量抽检子表主键
     * @return 质量抽检子表
     */
    @Slave
    @Override
    public QualitySamplingInfo selectQualitySamplingInfoById(String id) {
        LambdaQueryWrapper<QualitySamplingInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QualitySamplingInfo::getId, id)
            .orderByDesc(QualitySamplingInfo::getCreateTime)
            .last("limit 1");
        return qualitySamplingInfoMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param qualitySamplingInfo 质量抽检子表
     * @return 质量抽检子表
     */
    @Slave
    @Override
    public List<QualitySamplingInfo> selectQualitySamplingInfoList(QualitySamplingInfo qualitySamplingInfo) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<QualitySamplingInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(qualitySamplingInfo.getXxx()), QualitySamplingInfo::getXxx, qualitySamplingInfo.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return qualitySamplingInfoMapper.selectQualitySamplingInfoList(qualitySamplingInfo);
    }

    /**
     * 新增
     * 
     * @param qualitySamplingInfo 质量抽检子表
     * @return 结果
     */
    @Override
    public boolean insertQualitySamplingInfo(QualitySamplingInfo qualitySamplingInfo) {
        qualitySamplingInfo.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(qualitySamplingInfo);
    }

    /**
     * 修改
     * 
     * @param qualitySamplingInfo 质量抽检子表
     * @return 结果
     */
    @Override
    public boolean updateQualitySamplingInfo(QualitySamplingInfo qualitySamplingInfo)
    {
        qualitySamplingInfo.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(qualitySamplingInfo);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的质量抽检子表主键
     * @return 结果
     */
    @Override
    public boolean deleteQualitySamplingInfoByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 质量抽检子表主键
     * @return 结果
     */
    @Override
    public boolean deleteQualitySamplingInfoById(String id)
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
    public String importQualitySamplingInfo(List<QualitySamplingInfo> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }

        //去除两行示例行
        dataList.removeFirst();
        dataList.removeFirst();

        // 删除当前用户的草稿数据（createBy为当前用户，billFlag为0，isDeleted为0）
        LambdaQueryWrapper<QualitySamplingInfo> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(QualitySamplingInfo::getCreateBy, operName)
                .eq(QualitySamplingInfo::getBillFlag, "0")
                .eq(QualitySamplingInfo::getIsDeleted, 0);
        this.remove(deleteWrapper);

        // 检查导入数据中业务单据号重复次数（最高优先级检查）
        Map<String, List<Integer>> docNumFileDuplicates = checkDocumentNumberDuplicatesInFile(dataList);
        if (!docNumFileDuplicates.isEmpty()) {
            // 构建重复单据号的错误信息
            StringBuilder errorMsg = new StringBuilder("文件中存在重复的业务单据号：\n");
            for (Map.Entry<String, List<Integer>> entry : docNumFileDuplicates.entrySet()) {
                String docNum = entry.getKey();
                List<Integer> rows = entry.getValue();
                errorMsg.append("业务单据号: ").append(docNum).append(" 在第 ");
                for (int i = 0; i < rows.size(); i++) {
                    if (i > 0) errorMsg.append(", ");
                    errorMsg.append(rows.get(i));
                }
                errorMsg.append(" 行重复\n");
            }
            // 这里会抛出异常，终止导入
            throw new ServiceException(errorMsg.toString());
        }

        // 检查导入数据中业务单据号与数据库中已有数据的重复情况
        Map<String, List<Integer>> docNumDbDuplicates = checkDocumentNumberDuplicatesInDatabase(dataList);

        // 1.对数据进行预处理，清理空格换行等字符
        preprocessQualitySamplingInfoData(dataList);

        // 2.获取对应校验规则列表
        PerformanceCheckpoint queryParam = new PerformanceCheckpoint();
        queryParam.setPageCode("samplingTaskRelease");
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
                QualitySamplingInfo data = dataList.get(j);
                String result = "";

                // 对"抽检人员ID"字段进行校验（强控）
                if ("抽检人员ID".equals(columnName)) {
                    result = validateUserCode(data);
                    if (StringUtils.isNotEmpty(result)) {
                        // 记录强控错误
                        errorMap.computeIfAbsent(result, k -> new ArrayList<>()).add(j + 5); // +4因为去除了2行示例数据，且序号从1开始
                        hasStrongControlError = true; // 标记存在强控错误
                    }
                }
                // 对"抽检人员姓名"字段进行校验（强控）
                else if ("抽检人员姓名".equals(columnName)) {
                    result = validateUserNameConsistency(data);
                    if (StringUtils.isNotEmpty(result)) {
                        // 记录强控错误
                        errorMap.computeIfAbsent(result, k -> new ArrayList<>()).add(j + 5); // +4因为去除了2行示例数据，且序号从1开始
                        hasStrongControlError = true; // 标记存在强控错误
                    }
                }
                // 对"业务单号"字段进行校验
                else if ("业务单号".equals(columnName)) {
                    // 强控校验：业务单号的存在性
                    String strongResult = validateDocumentNumber(data);
                    if (StringUtils.isNotEmpty(strongResult)) {
                        // 记录强控错误
                        errorMap.computeIfAbsent(strongResult, k -> new ArrayList<>()).add(j + 5); // +4因为去除了2行示例数据，且序号从1开始
                        hasStrongControlError = true; // 标记存在强控错误
                    }

                    // 弱控校验：业务单号在瑕疵表中的状态
                    String weakResult = validateFlawPendingStatus(data);
                    if (StringUtils.isNotEmpty(weakResult)) {
                        // 记录弱控提示
                        errorMap.computeIfAbsent(weakResult, k -> new ArrayList<>()).add(j + 5); // +4因为去除了2行示例数据，且序号从1开始
                    }
                }

            }

            // 构建校验结果字符串
            StringBuilder checkOutcome = new StringBuilder();
            for (Map.Entry<String, List<Integer>> entry : errorMap.entrySet()) {
                String errorMsg = entry.getKey();
                List<Integer> rowNumbers = entry.getValue();

                // 合并连续的行号
                String rowRange = mergeRowNumbers(rowNumbers);

                // 判断是强控还是弱控错误
                boolean isStrongControl = isIsStrongControl(columnName, errorMsg);

                if (isStrongControl) {
                    // 强控错误
                    checkOutcome.append("!序号").append(rowRange).append(" ").append(errorMsg).append(";");
                } else {
                    // 弱控提示
                    checkOutcome.append("?序号").append(rowRange).append(" ").append(errorMsg).append(";");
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

        // 如果存在强控错误，则允许继续导入,但不允许提交
//        if (hasStrongControlError) {
//            throw new ServiceException("存在强控项校验不通过，请修正后重新导入！");
//        }

        // 在所有验证完成后，根据 documentNumber 从 Epmpending 表中查找数据并赋值
        for (QualitySamplingInfo data : dataList) {
            String documentNumber = data.getDocumentNumber();

            // 查询 Epmpending 表中是否存在相同的 documentNumber
            LambdaQueryWrapper<Epmpending> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                    .eq(Epmpending::getIsDeleted, 0); // 确保未删除的数据

            List<Epmpending> epmpendingList = epmpendingMapper.selectList(queryWrapper);

            if (!epmpendingList.isEmpty()) {
                // 取出第一条记录
                Epmpending epmpending = epmpendingList.stream()
                        .max(Comparator.comparingInt(Epmpending::getPushTimes))
                        .orElse(epmpendingList.getFirst());

                String documentRisk = "低";
                if (StringUtils.isNotEmpty(epmpending.getDocumentSpilitId())) {
                    DocumenSpilit documenSpilit = documenSpilitMapper.selectDocumenSpilitById(epmpending.getDocumentSpilitId());
                    if (documenSpilit != null && StringUtils.isNotEmpty(documenSpilit.getDocumentRisk())) {
                        String riskLevel = documenSpilit.getDocumentRisk();
                        if ("高".equals(riskLevel)) {
                            documentRisk = "高";
                        } else if ("中".equals(riskLevel)) {
                            documentRisk = "中";
                        } else {
                            documentRisk = "低";
                        }
                    }
                }

                data.setDocumentRisk(documentRisk);
                // 将 Epmpending 中的字段赋值到 QualitySamplingInfo 对象中
                data.setApproveTime(epmpending.getApproveTime());
                data.setBusinessTypeDesc(epmpending.getPeocessTypeDesc());
                data.setCostTypeDesc(epmpending.getCostTypeDesc());
                data.setTotalAmount(epmpending.getTotalAmout());
                data.setOwnerFlag(epmpending.getBillFlag());
                data.setFocArrTime(epmpending.getTaskDate());
                data.setBusinessDocumentStatus(epmpending.getBillFlag());

                // 根据 documentTypeCode 从 work_documen_mdata 表中查询 document_type_desc
                if (StringUtils.isNotEmpty(epmpending.getDocumentTypeCode())) {
                    WorkDocumenMdata documenMdata = workDocumenMdataService.selectWorkDocumenMdataByCode(
                            epmpending.getDocumentTypeCode());
                    if (documenMdata != null && StringUtils.isNotEmpty(documenMdata.getDocumentTypeDesc())) {
                        data.setDocumentType(documenMdata.getDocumentTypeDesc());
                    }
                }
            } else {
                // 如果没有找到对应的记录，可以记录日志或抛出异常（根据业务需求决定）
                log.warn("质量抽检未找到 documentNumber 为 {} 的 Epmpending 记录", documentNumber);
            }
        }

        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);

            // 如果存在与数据库中重复的单据号，返回提示信息
            if (!docNumDbDuplicates.isEmpty()) {
                StringBuilder warningMsg = new StringBuilder();
                warningMsg.append("excel导入成功！但存在以下已导入存在重复的业务单据号：\n");
                for (Map.Entry<String, List<Integer>> entry : docNumDbDuplicates.entrySet()) {
                    String docNum = entry.getKey();
                    List<Integer> rows = entry.getValue();
                    warningMsg.append("业务单据号: ").append(docNum).append(" 在导入文件的第 ");
                    for (int i = 0; i < rows.size(); i++) {
                        if (i > 0) warningMsg.append(", ");
                        warningMsg.append(rows.get(i));
                    }
                    warningMsg.append(" 行已存在于数据库中\n");
                }
                return warningMsg.toString();
            }

            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public List<QualitySamplingInfoVo> selectPendingQualitySamplingList(QualitySamplingInfo qualitySamplingInfo) {
        List<QualitySamplingInfo> pendingList = this.selectQuaSampInfoList(qualitySamplingInfo);
        return buildPendingQualitySamplingVoList(pendingList);
    }

    @Override
    public List<QualitySamplingInfo> selectQuaSampInfoList(QualitySamplingInfo qualitySamplingInfo) {
        QueryWrapper<QualitySamplingInfo> wrapper = new QueryWrapper<>(qualitySamplingInfo);
        // 获取当前登录用户的 userCode
        String currentUserCode = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode();
        // 添加 userCode 查询条件
        wrapper.eq("user_code", currentUserCode);
        // billFlag 为 "4" 的数据项
        wrapper.eq("bill_flag", "4");
        // approveTime 时间段查询条件
        if (qualitySamplingInfo.getApproveTimeStartTime() != null && qualitySamplingInfo.getApproveTimeEndTime() != null) {
            wrapper.between("approve_time", qualitySamplingInfo.getApproveTimeStartTime(), qualitySamplingInfo.getApproveTimeEndTime());
        } else if (qualitySamplingInfo.getApproveTimeStartTime() != null) {
            wrapper.ge("approve_time", qualitySamplingInfo.getApproveTimeStartTime());
        } else if (qualitySamplingInfo.getApproveTimeEndTime() != null) {
            wrapper.le("approve_time", qualitySamplingInfo.getApproveTimeEndTime());
        }
        // createTime 时间段查询条件
        if (qualitySamplingInfo.getCreateTimeStartTime() != null && qualitySamplingInfo.getCreateTimeEndTime() != null) {
            wrapper.between("create_time", qualitySamplingInfo.getCreateTimeStartTime(),
                    qualitySamplingInfo.getCreateTimeEndTime());
        } else if (qualitySamplingInfo.getCreateTimeStartTime() != null) {
            wrapper.ge("create_time", qualitySamplingInfo.getCreateTimeStartTime());
        } else if (qualitySamplingInfo.getCreateTimeEndTime() != null) {
            wrapper.le("create_time", qualitySamplingInfo.getCreateTimeEndTime());
        }
        return qualitySamplingInfoMapper.selectList(wrapper);
    }

    @Override
    public List<QualitySamplingInfoVo> buildPendingQualitySamplingVoList(List<QualitySamplingInfo> pendingList) {
        List<QualitySamplingInfoVo> voList = new ArrayList<>();
        for (QualitySamplingInfo info : pendingList) {
            QualitySamplingInfoVo vo = new QualitySamplingInfoVo();
            BeanUtils.copyProperties(info, vo);

            LambdaQueryWrapper<QualitySampling> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(QualitySampling::getTaskNo, info.getTaskNo());
            QualitySampling mainData = qualitySamplingMapper.selectOne(queryWrapper);

            if (mainData != null) {
                vo.setSamplingProjectName(mainData.getSamplingProjectName());
                vo.setTaskKeyCheckitem(mainData.getTaskKeyCheckitem());
                if (mainData.getSamplingCompletionDeadline() != null) {
                    LocalDateTime originalDeadline = mainData.getSamplingCompletionDeadline()
                            .toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
                    vo.setSamplingCompletionDeadline(
                            originalDeadline.withHour(23).withMinute(59).withSecond(59));
                } else {
                    vo.setSamplingCompletionDeadline(null);
                }
            }

            voList.add(vo);
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveQuaSamFlawDraft(Map<String, Object> draftData) {
        try {
            // 1. 从 draftData 中提取主表数据
            QualitySamplingInfo qualitySamplingInfo = new ObjectMapper().convertValue(
                    draftData.get("qualitySamplingInfo"), QualitySamplingInfo.class);

            // 2. 从 draftData 中提取子表数据列表
            List<QualitySamplingFlaw> qualitySamplingFlawList = new ObjectMapper().convertValue(
                    draftData.get("qualitySamplingFlawList"), new TypeReference<List<QualitySamplingFlaw>>() {});

            // 3. 更新或新增主表数据
            if (qualitySamplingInfo.getId() != null) {
                log.info("更新主表数据{}", qualitySamplingInfo.getInvolvedAmount());
                if ("0".equals(qualitySamplingInfo.getInvolvedAmount()) || "0.00".equals(qualitySamplingInfo.getInvolvedAmount()) || "0.0000".equals(qualitySamplingInfo.getInvolvedAmount())) {
                    // 使用 UpdateWrapper 强制将 involved_amount 设置为 NULL
                    UpdateWrapper<QualitySamplingInfo> updateWrapper = new UpdateWrapper<>();
                    updateWrapper.eq("id", qualitySamplingInfo.getId())
                            .set("involved_amount", null);
                    boolean updateSuccess = this.update(updateWrapper);
                    if (!updateSuccess) {
                        throw new RuntimeException("更新主表失败");
                    }
                    qualitySamplingInfo.setInvolvedAmount(null);
                }
                boolean updateSuccess = this.updateById(qualitySamplingInfo);
                if (!updateSuccess) {
                    throw new RuntimeException("更新主表失败");
                }
            } else {
                boolean saveSuccess = this.save(qualitySamplingInfo);
                if (!saveSuccess) {
                    throw new RuntimeException("新增主表失败");
                }
            }

            // 4. 处理子表数据
            String samplingTaskNo = qualitySamplingInfo.getSamplingTaskNo();
            String documentNumber = qualitySamplingInfo.getDocumentNumber();


            // 4.1 查询数据库中已存在的子表数据
            LambdaQueryWrapper<QualitySamplingFlaw> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(QualitySamplingFlaw::getSamplingTaskNo, samplingTaskNo)
                    .eq(QualitySamplingFlaw::getIsDeleted, 0);
            List<QualitySamplingFlaw> existingFlawList = qualitySamplingFlawService.list(queryWrapper);

            // 4.2 收集传入数据中的 ID 列表
            Set<String> incomingIds = qualitySamplingFlawList.stream()
                    .map(QualitySamplingFlaw::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            // 4.3 找出需要删除的记录（数据库中有但传入数据中没有）
            List<String> idsToDelete = existingFlawList.stream()
                    .map(QualitySamplingFlaw::getId)
                    .filter(id -> !incomingIds.contains(id))
                    .collect(Collectors.toList());

            // 4.4 执行删除操作
            if (!idsToDelete.isEmpty()) {
                boolean deleteSuccess = qualitySamplingFlawService.removeBatchByIds(idsToDelete);
                if (!deleteSuccess) {
                    throw new RuntimeException("删除子表失败，IDs: " + idsToDelete);
                }
            }

            // 4.5 处理新增和更新
            for (QualitySamplingFlaw flaw : qualitySamplingFlawList) {
                // 为主表字段赋值到子表
                flaw.setSamplingTaskNo(samplingTaskNo);
                flaw.setDocumentNumber(documentNumber);

                // 判断是新增还是更新
                if (flaw.getId() != null) {
                    boolean updateSuccess = qualitySamplingFlawService.updateById(flaw);
                    if (!updateSuccess) {
                        throw new RuntimeException("更新子表失败，ID: " + flaw.getId());
                    }
                } else {
                    boolean saveSuccess = qualitySamplingFlawService.save(flaw);
                    if (!saveSuccess) {
                        throw new RuntimeException("新增子表失败");
                    }
                }
            }

            return "草稿保存成功";
        } catch (Exception e) {
            throw new RuntimeException("保存草稿过程中发生异常：" + e.getMessage(), e);
        }
    }

    @Override
    public List<Integer> getFlawPushTimesByDocumentNumber(String documentNumber) {
        // 查询 Epmpending 表中符合条件的数据项列表（isDeleted = 0）
        List<Epmpending> list = epmpendingMapper.selectList(
                new LambdaQueryWrapper<Epmpending>()
                        .eq(Epmpending::getDocumentNumber, documentNumber)
                        .eq(Epmpending::getIsDeleted, 0)
        );

        // 提取不重复的 pushTimes 并转换为整数
        Set<Integer> uniquePushTimes = list.stream()
                .map(Epmpending::getFlawPushTimes)
                .filter(Objects::nonNull) // 过滤掉 null 值
                .collect(Collectors.toSet());

        // 返回排序后的结果
        return uniquePushTimes.stream()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getDropdownData(String documentNumber) {
        // 1. 查询 epmpending 表中符合条件的数据项（isDeleted = 0）
        List<Epmpending> epmpendingList = epmpendingMapper.selectList(
                new LambdaQueryWrapper<Epmpending>()
                        .eq(Epmpending::getDocumentNumber, documentNumber)
                        .eq(Epmpending::getIsDeleted, 0)
                        .orderByDesc(Epmpending::getPushTimes) // 按 pushTimes 降序排列
                        .last("LIMIT 1") // 取第一条数据
        );

        // 校验是否唯一
        if (epmpendingList.isEmpty()) {
            throw new RuntimeException("未找到符合条件的 epmpending 数据项");
        }

        Epmpending epmpending = epmpendingList.getFirst();

        // 2. 获取 cost_type_desc 字段
        String costTypeDesc = epmpending.getCostTypeDesc();
        if (StringUtils.isEmpty(costTypeDesc)) {
            costTypeDesc = "暂无";
        }

        // 3. 按 ; 拆分 cost_type_desc 并构造成 value 和 label 相同的格式
        return Arrays.stream(costTypeDesc.split(","))
                .map(desc -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("value", desc.trim());
                    item.put("label", desc.trim());
                    return item;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<QualitySamplingInfo> selectMyQuaSamInfoList(QualitySamplingInfo query) {
        // 构造查询条件
        QueryWrapper<QualitySamplingInfo> wrapper = new QueryWrapper<>(query);
        wrapper.eq("is_deleted", "0");// 只查询未删除的数据
        wrapper.ne("bill_flag","0");
        wrapper.eq("user_code", remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode());

        // approveTime 时间段查询条件
        if (query.getApproveTimeStartTime() != null && query.getApproveTimeEndTime() != null) {
            wrapper.between("approve_time", query.getApproveTimeStartTime(), query.getApproveTimeEndTime());
        } else if (query.getApproveTimeStartTime() != null) {
            wrapper.ge("approve_time", query.getApproveTimeStartTime()); // 大于等于起始时间
        } else if (query.getApproveTimeEndTime() != null) {
            wrapper.le("approve_time", query.getApproveTimeEndTime()); // 小于等于结束时间
        }
        // createTime 时间段查询条件
        if (query.getCreateTimeStartTime() != null && query.getCreateTimeEndTime() != null) {
            wrapper.between("create_time", query.getCreateTimeStartTime(),
                    query.getCreateTimeEndTime());
        } else if (query.getCreateTimeStartTime() != null) {
            wrapper.ge("create_time", query.getCreateTimeStartTime()); // 大于等于起始时间
        } else if (query.getCreateTimeEndTime() != null) {
            wrapper.le("create_time", query.getCreateTimeEndTime()); // 小于等于结束时间
        }
        // createTime 时间段查询条件
        if (query.getTaskCompletionDateStartTime() != null && query.getTaskCompletionDateEndTime() != null) {
            wrapper.between("task_completion_date", query.getTaskCompletionDateStartTime(),
                    query.getTaskCompletionDateEndTime());
        } else if (query.getTaskCompletionDateStartTime() != null) {
            wrapper.ge("task_completion_date", query.getTaskCompletionDateStartTime()); // 大于等于起始时间
        } else if (query.getTaskCompletionDateEndTime() != null) {
            wrapper.le("task_completion_date", query.getTaskCompletionDateEndTime()); // 小于等于结束时间
        }
        // 查询子表数据
        PageHelper.clearPage();
        List<QualitySamplingInfo> resultList = this.list(wrapper);
        log.info("数据库查询结果总数：{}", resultList.size());

        // 遍历子表数据，关联主表获取 samplingProjectName 和 taskKeyCheckitem
        for (QualitySamplingInfo info : resultList) {
            String taskNo = info.getTaskNo();
            if (StringUtils.isNotEmpty(taskNo)) {
                // 查询主表数据
                QualitySampling mainData = qualitySamplingMapper.selectOne(
                        new QueryWrapper<QualitySampling>().eq("task_no", taskNo)
                                .eq("is_deleted", 0)
                );

                // 设置 samplingProjectName 和 taskKeyCheckitem
                if (mainData != null) {
                    info.setSamplingProjectName(mainData.getSamplingProjectName());
                    info.setTaskKeyCheckitem(mainData.getTaskKeyCheckitem());
                    info.setProjectCategory(mainData.getProjectCategory());
                    info.setBusinessSegment(mainData.getBusinessSegment());
                    info.setSamplingCompletionDeadline(mainData.getSamplingCompletionDeadline());
                }
            }
        }

        log.info("查询结果：{}", resultList);
        // 对拼接后的字段进行二次筛选
        resultList = filterResultList(resultList, query);

        return resultList;
    }

    /**
     * 计算统计数据
     *
     * @param list 查询结果列表
     * @return 包含统计数据的 Map
     */
    public Map<String, Object> calculateStatistics(List<QualitySamplingInfo> list) {
        Map<String, Object> stats = new HashMap<>();

        if (list == null || list.isEmpty()) {
            // 如果列表为空，初始化默认值
            stats.put("totalDocuments", 0);
            stats.put("defectRate", "0.00%");
            stats.put("confirmedDefectRate", "0.00%");
            stats.put("completionRate", "0.00%");
            stats.put("samplerDefectRate", "0.00%");
            return stats;
        }

        int totalDocuments = list.size(); // 总抽检单据数量
        long defectCount = list.stream()
                .mapToInt(info -> "1".equals(info.getIsDefectFound()) ? 1 : 0)
                .sum(); // 发现瑕疵数量（is_defect_found = 1）
        long confirmedDefectCount = list.stream()
                .mapToInt(info -> "1".equals(info.getIsDefectComfirmed()) ? 1 : 0)
                .sum(); // 确认瑕疵数量（is_defect_comfirmed = 1）
        long completedCount = list.stream()
                .mapToInt(info -> "9".equals(info.getBillFlag()) ? 1 : 0)
                .sum(); // 完成任务数量
        long samplerDefectCount = list.stream()
                .mapToInt(info -> "1".equals(info.getIsSamplerDefect()) ? 1 : 0)
                .sum(); // 抽检人瑕疵数量（is_sampler_defect = 1）

        // 计算比例并格式化为百分比字符串
        String defectRate = String.format("%.2f%%", (double) defectCount / totalDocuments * 100);
        String confirmedDefectRate = String.format("%.2f%%", (double) confirmedDefectCount / totalDocuments * 100);
        String completionRate = String.format("%.2f%%", (double) completedCount / totalDocuments * 100);
        String samplerDefectRate = String.format("%.2f%%", (double) samplerDefectCount / totalDocuments * 100);

        // 封装统计数据
        stats.put("totalDocuments", totalDocuments);
        stats.put("defectRate", defectRate);
        stats.put("confirmedDefectRate", confirmedDefectRate);
        stats.put("completionRate", completionRate);
        stats.put("samplerDefectRate", samplerDefectRate);

        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submitQuaSamFlaw(Map<String, Object> submitData) {
        try {
            // 1. 从 submitData 中提取主表数据
            QualitySamplingInfo qualitySamplingInfo = new ObjectMapper().convertValue(
                            submitData.get("qualitySamplingInfo"), QualitySamplingInfo.class);

            // 2. 从 submitData 中提取子表数据列表
            List<QualitySamplingFlaw> qualitySamplingFlawList = new ObjectMapper().convertValue(
                            submitData.get("qualitySamplingFlawList"), new TypeReference<List<QualitySamplingFlaw>>() {});

            // 3. 业务逻辑：检查子表中是否有包含"执行问题"的问题类型
            boolean hasExecutionIssue = qualitySamplingFlawList.stream()
                    .map(QualitySamplingFlaw::getIssueType)
                    .filter(Objects::nonNull)
                    .anyMatch(issueType -> issueType.contains("执行问题"));

            // 4. 根据检查结果设置主表的isDefectFound字段   并更新主表的状态
            if (hasExecutionIssue) {
                qualitySamplingInfo.setIsDefectFound("1");
            } else {
                qualitySamplingInfo.setIsDefectFound("0");
            }
            // 流程完结
            qualitySamplingInfo.setBillFlag("9");
            qualitySamplingInfo.setTaskCompletionDate(new Date());
            // 5. 更新或新增主表数据（与草稿保存相同的逻辑）
            if (qualitySamplingInfo.getId() != null) {
                boolean updateSuccess = this.updateById(qualitySamplingInfo);
                if (!updateSuccess) {
                    throw new RuntimeException("更新主表失败");
                }
            } else {
                boolean saveSuccess = this.save(qualitySamplingInfo);
                if (!saveSuccess) {
                    throw new RuntimeException("新增主表失败");
                }
            }

            // 检查是否需要触发总任务状态更新
            String taskNo = qualitySamplingInfo.getTaskNo();
            if (triggerMainTaskUpdate(taskNo, qualitySamplingInfo.getId())) {
                // 异步触发总任务状态检查
//                CompletableFuture.runAsync(() -> updateMainTaskStatus(taskNo, qualitySamplingInfo.getId()));
                // 同步触发总任务状态检查（确保主事务失败时可以回滚）
                updateMainTaskStatus(taskNo, qualitySamplingInfo.getId());
            }

            // 6. 处理子表数据
            String samplingTaskNo = qualitySamplingInfo.getSamplingTaskNo();
            String documentNumber = qualitySamplingInfo.getDocumentNumber();

            // 6.1 查询数据库中已存在的子表数据
            LambdaQueryWrapper<QualitySamplingFlaw> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(QualitySamplingFlaw::getSamplingTaskNo, samplingTaskNo)
                    .eq(QualitySamplingFlaw::getIsDeleted, 0);
            List<QualitySamplingFlaw> existingFlawList = qualitySamplingFlawService.list(queryWrapper);

            // 6.2 收集传入数据中的 ID 列表
            Set<String> incomingIds = qualitySamplingFlawList.stream()
                    .map(QualitySamplingFlaw::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            // 6.3 找出需要删除的记录（数据库中有但传入数据中没有）
            List<String> idsToDelete = existingFlawList.stream()
                    .map(QualitySamplingFlaw::getId)
                    .filter(id -> !incomingIds.contains(id))
                    .collect(Collectors.toList());

            // 6.4 执行删除操作
            if (!idsToDelete.isEmpty()) {
                    boolean deleteSuccess = qualitySamplingFlawService.removeBatchByIds(idsToDelete);
                    if (!deleteSuccess) {
                            throw new RuntimeException("删除子表失败，IDs: " + idsToDelete);
                        }
                }

            // 6.5 处理新增和更新（暂时留空，后续根据issue_type执行其他操作）
            for (QualitySamplingFlaw flaw : qualitySamplingFlawList) {
                    // 为主表字段赋值到子表
                    flaw.setSamplingTaskNo(samplingTaskNo);
                    flaw.setDocumentNumber(documentNumber);

                    // 检查问题类型和瑕疵责任节点  执行生成瑕疵，通知客服等操作
                    if (flaw.getIssueType() != null ) {
                        if (flaw.getXcNodeDesc() != null && flaw.getXcNodeDesc().contains("客服")) {
                            // 直接使用documentNumber发送邮件
                            sendEmail(documentNumber);
                        }

                        // 调用存储过程生成瑕疵
                        handleExecutionIssueFlawGeneration(flaw, qualitySamplingInfo, documentNumber);
                    }
                    // 判断是新增还是更新
                    if (flaw.getId() != null) {
                            boolean updateSuccess = qualitySamplingFlawService.updateById(flaw);
                            if (!updateSuccess) {
                                    throw new RuntimeException("更新子表失败，ID: " + flaw.getId());
                                }
                        } else {
                            boolean saveSuccess = qualitySamplingFlawService.save(flaw);
                            if (!saveSuccess) {
                                    throw new RuntimeException("新增子表失败");
                                }
                        }
                }

            return "审批提交成功";
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }finally {
            // 注册事务同步器，在主事务提交后触发改善建议发起流程
            org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
                    new org.springframework.transaction.support.TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            // 主事务提交后异步执行
                            triggerImprovementProposalAsync(submitData);
                        }
                    }
            );
        }
    }


    /**
     * 异步触发改善建议发起流程（在主事务提交后执行）
     */
    private void triggerImprovementProposalAsync(Map<String, Object> submitData) {
        try {
            QualitySamplingInfo qualitySamplingInfo = new ObjectMapper().convertValue(
                    submitData.get("qualitySamplingInfo"), QualitySamplingInfo.class);
            String samplingTaskNo = qualitySamplingInfo.getSamplingTaskNo();

            if (StringUtils.isEmpty(samplingTaskNo)) {
                log.warn("抽检任务单号为空，无法触发改善建议流程");
                return;
            }

            triggerImprovementProposal(samplingTaskNo);
        } catch (Exception e) {
            log.error("异步触发改善建议发起流程失败", e);
            // 不抛出异常，避免影响主流程
        }
    }

    /**
     * 触发改善建议发起流程
     *
     * @param samplingTaskNo 抽检任务单号
     */
    private void triggerImprovementProposal(String samplingTaskNo) {
        try {
            LambdaQueryWrapper<Suggestion> queryWrapperSu =new LambdaQueryWrapper<>();
            queryWrapperSu.eq(Suggestion::getSamplingTaskNo,samplingTaskNo).eq(Suggestion::getIsDeleted,0).eq(Suggestion::getEvaluatorResult,0);

            List<Suggestion> suggestionList = suggestionMapper.selectList(queryWrapperSu);

            if (!suggestionList.isEmpty()) {
                ISuggestionService suggestionService = SpringUtils.getBean(ISuggestionService.class);

                // 遍历所有建议记录，逐个发起改善建议
                for (Suggestion suggestion : suggestionList) {
                    // 核心逻辑：发起改善建议
                    boolean proposalInitiateFlag = suggestionService.updateSuggestionDic(suggestion);

                    if (!proposalInitiateFlag) {
                        log.warn("改善建议发起失败，samplingTaskNo: {}, suggestionId: {}", samplingTaskNo, suggestion.getId());
                    } else {
                        log.info("改善建议发起成功，samplingTaskNo: {}, suggestionId: {}", samplingTaskNo, suggestion.getId());
                    }
                }
            } else {
                log.info("不存在符合条件的建议记录，samplingTaskNo: {}", samplingTaskNo);
            }
            log.info("质量抽检触发改善建议发起流程触发成功，samplingTaskNo: {}", samplingTaskNo);
        } catch (Exception e) {
            log.error("质量抽检触发改善建议发起流程失败，samplingTaskNo: {}", samplingTaskNo, e);
            // 注意：这里不抛出异常，避免影响主流程
        }
    }

    /**
    * 获取校验点列表
    *
    * @param documentNumber 单据号
    * @return List<Map<String, Object>> 校验点下拉列表
    */
    @Override
    public List<Map<String, Object>> getCheckpointList(String documentNumber) {
        // 1. 查询 work_document_audit_result_expenseline_checkpoint 表中符合条件的数据项
        LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                .eq(DocumentAuditResultExpenselineCheckpoint::getIsDeleted, "0")
                .orderByDesc(DocumentAuditResultExpenselineCheckpoint::getPushTimes)
                .last("LIMIT 1");
        DocumentAuditResultExpenselineCheckpoint checkpoint = documentAuditResultExpenselineCheckpointService.getOne(queryWrapper);
        // 校验是否存在数据
        if (checkpoint == null) {
            throw new RuntimeException("未找到符合条件的校验点数据项");
        }

        Integer maxPushTimes = checkpoint.getPushTimes();

        // 2. 查询push_times最大的那部分数据
        LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> listQueryWrapper = new LambdaQueryWrapper<>();
        listQueryWrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                       .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, maxPushTimes)
                       .eq(DocumentAuditResultExpenselineCheckpoint::getIsDeleted, "0");

        List<DocumentAuditResultExpenselineCheckpoint> checkpointList = documentAuditResultExpenselineCheckpointService.list(listQueryWrapper);

        // 3. 提取check_project字段并去重，构造成value和label相同的格式
        return checkpointList.stream()
                .map(DocumentAuditResultExpenselineCheckpoint::getCheckProject)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(project -> !project.isEmpty())
                .distinct() // 去重
                .map(project -> {
                    Map<String, Object> resultMap = new HashMap<>();
                    resultMap.put("value", project);
                    resultMap.put("label", project);
                    return resultMap;
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取瑕疵责任节点下拉选项
     *
     * @param flawPushTimes 瑕疵推送轮次
     * @param documentNumber 单据号
     * @return List<Map<String, Object>> 节点下拉列表
     */
    @Override
    public List<Map<String, Object>> getFlawNodeOptions(String flawPushTimes, String documentNumber) {
        // 1. 调用Mapper层方法执行存储过程
        String nodeListResult = qualitySamplingInfoMapper.getDocumentXCNodeList(documentNumber, flawPushTimes);
        // 2. 按分号分割字符串
        String[] nodeArray = nodeListResult.split(";");
        // 3. 过滤空白项并构造下拉列表格式
        return Arrays.stream(nodeArray)
                .map(String::trim)
                .filter(node -> !node.isEmpty())
                .map(node -> {
                    Map<String, Object> resultMap = new HashMap<>();
                    // 特殊处理：为一审、二审、退单设置对应的value值
                    String value = switch (node) {
                        case "一审" -> "1";
                        case "二审" -> "2";
                        case "退单" -> "3";
                        default -> node;
                    };
                    resultMap.put("value", node);
                    resultMap.put("label", node);
                    return resultMap;
                })
                .collect(Collectors.toList());
    }

    @Override
    public void convertFieldValues(List<QualitySamplingInfo> list) {
        for (QualitySamplingInfo info : list) {
            // 转换"发现瑕疵"字段 (isDefectFound)
            if ("1".equals(info.getIsDefectFound())) {
                info.setIsDefectFound("是");
            } else if ("0".equals(info.getIsDefectFound())) {
                info.setIsDefectFound("否");
            }

            // 转换"瑕疵确认结果"字段 (isDefectComfirmed)
            if ("1".equals(info.getIsDefectComfirmed())) {
                info.setIsDefectComfirmed("是");
            } else if ("0".equals(info.getIsDefectComfirmed())) {
                info.setIsDefectComfirmed("否");
            }

            // 转换"是否抽检人瑕疵"字段 (isSamplerDefect)
            if ("1".equals(info.getIsSamplerDefect())) {
                info.setIsSamplerDefect("是");
            } else if ("0".equals(info.getIsSamplerDefect())) {
                info.setIsSamplerDefect("否");
            }

            // 转换"抽检单据状态"字段 (billFlag)
            if ("4".equals(info.getBillFlag())) {
                info.setBillFlag("执行中");
            } else if ("6".equals(info.getBillFlag())) {
                info.setBillFlag("终止任务");
            } else if ("7".equals(info.getBillFlag())) {
                info.setBillFlag("已关闭");
            } else if ("9".equals(info.getBillFlag())) {
                info.setBillFlag("已完成");
            }

            // 转换"业务单据状态"字段 (businessDocumentStatus)
            if ("0".equals(info.getBusinessDocumentStatus())) {
                info.setBusinessDocumentStatus("通知智能审核失败");
            } else if ("1".equals(info.getBusinessDocumentStatus())) {
                info.setBusinessDocumentStatus("已通知智能审核，待接收");
            } else if ("2".equals(info.getBusinessDocumentStatus())) {
                info.setBusinessDocumentStatus("已接收审核结果，待分单");
            } else if ("3".equals(info.getBusinessDocumentStatus())) {
                info.setBusinessDocumentStatus("已匹配分单规则");
            } else if ("4".equals(info.getBusinessDocumentStatus())) {
                info.setBusinessDocumentStatus("已被认领至待办");
            } else if ("8".equals(info.getBusinessDocumentStatus())) {
                info.setBusinessDocumentStatus("待推送EPM");
            } else if ("9".equals(info.getBusinessDocumentStatus())) {
                info.setBusinessDocumentStatus("审批结果已推送EPM");
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRemark(QualitySamplingInfo qualitySamplingInfo) {
        String id = qualitySamplingInfo.getId();
        String businessRemark = qualitySamplingInfo.getBusinessRemark();

        // 构建更新条件
        LambdaUpdateWrapper<QualitySamplingInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(QualitySamplingInfo::getId, id)
                .set(QualitySamplingInfo::getBusinessRemark, businessRemark)
                .set(QualitySamplingInfo::getUpdateBy, FopSecurityUtils.getUsername())
                .set(QualitySamplingInfo::getUpdateTime, new Date());

        // 执行更新
        return this.update(null, updateWrapper);
    }

    /**
     * 判断是否需要触发总任务状态更新
     * 传入当前记录ID用于精确判断
     */
    private boolean triggerMainTaskUpdate(String taskNo, String currentRecordId) {
        try {
            // 查询除当前记录外，是否还有未完结的任务
            LambdaQueryWrapper<QualitySamplingInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(QualitySamplingInfo::getTaskNo, taskNo)
                    .ne(QualitySamplingInfo::getBillFlag, "6")
                    .ne(QualitySamplingInfo::getBillFlag, "9");

            // 如果传入了当前记录ID，则排除这条记录
            if (currentRecordId != null) {
                queryWrapper.ne(QualitySamplingInfo::getId, currentRecordId);
            }

            queryWrapper.last("LIMIT 1");

            return this.getOne(queryWrapper) == null; // 如果没有其他未完结的任务，则需要更新
        } catch (Exception e) {
            log.error("检查总任务更新条件失败，taskNo: {}", taskNo, e);
            return false;
        }
    }

    /**
     * 更新总任务状态
     *
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateMainTaskStatus(String taskNo, String currentRecordId) {
        try {
            // 所有其他子任务都已完结，更新总任务状态
            LambdaUpdateWrapper<QualitySampling> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(QualitySampling::getTaskNo, taskNo)
                    .set(QualitySampling::getBillFlag, "9");

            qualitySamplingService.update(updateWrapper);
        }catch (Exception e) {
            log.error("更新总任务状态失败，taskNo: {}", taskNo, e);
        }
    }

    /**
     * 发送客服邮件
     *
     */
    private void sendEmail(String documentNumber){
        String Name =epmpendingService.getName(documentNumber);
        remoteFopSystemService.sendEmail(documentNumber,Name,SecurityConstants.INNER);
    }

    private static boolean isIsStrongControl(String columnName, String errorMsg) {
        boolean isStrongControl = false;

        if (columnName.equals("业务单号")) {
            // 根据错误信息内容判断是否为强控
            if (errorMsg.contains("在系统中不存在") || errorMsg.contains("存在多条记录")) {
                isStrongControl = true; // 强控错误
            } else if (errorMsg.contains("在瑕疵表中不存在")) {
                isStrongControl = false; // 弱控提示
            }
        } else if (columnName.equals("抽检人员ID") || columnName.equals("抽检人员姓名")) {
            isStrongControl = true; // 默认为强控
        }
        return isStrongControl;
    }

    /**
     * 数据预处理：清理字符串字段中的空格、换行等字符
     * @param dataList 所有导入的数据
     */
    private void preprocessQualitySamplingInfoData(List<QualitySamplingInfo> dataList) {
        for (QualitySamplingInfo data : dataList) {
            // 清理所有字符串字段
            data.setUserCode(cleanData(data.getUserCode()));
            data.setUserName(cleanData(data.getUserName()));
            data.setDocumentNumber(cleanData(data.getDocumentNumber()));
        }
    }

    /**
     * 清理数据中的空格、换行等字符
     * @param input 输入字符串
     * @return 清理后的字符串
     */
    private String cleanData(String input) {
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
     * 校验抽检人员ID字段
     * @param data 质量抽检数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    String validateUserCode(QualitySamplingInfo data) {
        String userCode = data.getUserCode();
        String documentNumber = data.getDocumentNumber();

        // 检查必要字段是否存在
        if (StringUtils.isEmpty(userCode)) {
            return "抽检人员ID不能为空";
        }

        try {

            // 查询turnover表中document_number相等的记录列表
            LambdaQueryWrapper<EpmpendingTurnover> turnoverQueryWrapper = new LambdaQueryWrapper<>();
            turnoverQueryWrapper.eq(EpmpendingTurnover::getDocumentNumber, documentNumber)
                    .eq(EpmpendingTurnover::getIsDeleted, 0);

            List<EpmpendingTurnover> turnoverList = epmpendingTurnoverMapper.selectList(turnoverQueryWrapper);

            // 如果turnover表中存在记录，检查是否有approver等于userCode
            if (turnoverList != null && !turnoverList.isEmpty()) {
                boolean hasMatchingApprover = turnoverList.stream()
                        .anyMatch(turnover -> userCode.equals(turnover.getApprover()));

                if (hasMatchingApprover) {
                    return documentNumber + " 审单人员与抽检人员重复";
                }
            }

            // 通过员工号获取系统用户信息
            FopSysUser user = remoteFopSystemService.getUserByUserCode(userCode, SecurityConstants.INNER).getData();
            if (user == null) {
                return "系统中未找到抽检人员ID为" + userCode + "的用户信息";
            }

            // 设置员工所属小组信息
            if (StringUtils.isNotEmpty(user.getMyTeam())) {
                // 如果需要可以设置相关信息
            } else {
                return "抽检人员ID为" + userCode + "的用户未配置小组信息";
            }
        } catch (Exception e) {
            log.warn("获取用户信息失败，抽检人员ID：{}，错误：{}", userCode, e.getMessage());
            return "系统异常，无法验证抽检人员ID的有效性";
        }

        return "";
    }

    /**
     * 校验抽检人员姓名与系统内员工号对应名称的一致性（强控项）
     * @param data 质量抽检数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    String validateUserNameConsistency(QualitySamplingInfo data) {
        String userCode = data.getUserCode();
        String dataUserName = data.getUserName();

        // 检查必要字段是否存在
        if (StringUtils.isEmpty(userCode)) {
            return "抽检人员ID不能为空";
        }

        if (StringUtils.isEmpty(dataUserName)) {
            return "抽检人员姓名不能为空";
        }

        try {
            // 通过员工号获取系统用户信息
            FopSysUser user = remoteFopSystemService.getUserByUserCode(userCode, SecurityConstants.INNER).getData();
            if (user == null) {
                return "系统中未找到抽检人员ID为" + userCode + "的用户信息";
            }

            String systemUserName = user.getNickName(); // 假设FopSysUser中有userName字段
            if (StringUtils.isEmpty(systemUserName)) {
                return "系统中抽检人员ID为" + userCode + "的用户未配置姓名信息";
            }

            // 比较姓名信息是否一致（强控项）
            if (!dataUserName.equals(systemUserName)) {
                return "抽检人员ID" + userCode + "对应的系统姓名(" + systemUserName + ")与填写的姓名(" + dataUserName + ")不一致";
            }
        } catch (Exception e) {
            log.warn("获取用户信息失败，抽检人员ID：{}，错误：{}", userCode, e.getMessage());
            return "系统异常，无法验证抽检人员ID与姓名的一致性";
        }

        return "";
    }

    /**
     * 校验业务单号字段（强控部分，存在性检验）
     * @param data 质量抽检数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
     String validateDocumentNumber(QualitySamplingInfo data) {
        String documentNumber = data.getDocumentNumber();

        // 检查必要字段是否存在
        if (StringUtils.isEmpty(documentNumber)) {
            return "业务单号不能为空";
        }

        // 查询Epmpending表中是否存在相同的documentNumber
        LambdaQueryWrapper<Epmpending> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                .eq(Epmpending::getIsDeleted, 0)
                .eq(Epmpending::getFlawPushTimes, '1');

        // 使用selectList获取所有匹配的记录
        List<Epmpending> epmpendingList = epmpendingMapper.selectList(queryWrapper);

        if (epmpendingList != null && !epmpendingList.isEmpty()) {
            if (epmpendingList.size() > 1) {
                // 如果有多条记录，返回错误信息
                return "业务单号为 " + documentNumber + " 在系统中存在多条记录，请确认单号的唯一性";
            } else {
                // 只有一条记录，正常处理
                Epmpending epmpending = epmpendingList.getFirst();
                // 如果找到了匹配的记录，则自动填充QualitySamplingInfo中的相关字段
                data.setDocumentType(epmpending.getDocumentType());           // 单据类型
                data.setBusinessTypeDesc(epmpending.getBusinessTypeDesc());   // 流程类型
                data.setCostTypeDesc(epmpending.getCostTypeDesc());          // 费用小类
                data.setTotalAmount(epmpending.getTotalAmout());             // 单据金额
//                data.setOwnerFlag(epmpending.getBillFlag());                // 单据状态  billFlag或是ownerFlag 看需求
//                data.setDocumentRisk(epmpending.getDocumentRisk());          // 单据风险等级
//                data.setApproveTime(epmpending.getApproveTime());            // 单据审批日期
//                data.setFocArrTime(epmpending.getCreateTime());              // 到达FOC时间
            }
            return ""; // 验证通过
        } else {
            // 如果没有找到对应的业务单号，返回错误信息供用户查看
            return "业务单号为 " + documentNumber + " 的记录在系统中不存在";
        }
    }

    /**
     * 校验业务单号在瑕疵pending表中的状态（弱控项）
     * 检查在work_flawpending表中是否存在对应documentNumber和userCode的数据，
     * 并验证是否存在billFlag=9且isXcFlag=1的记录
     * @param data 质量抽检数据
     * @return 校验结果描述，如果没有问题则返回空字符串
     */
    private String validateFlawPendingStatus(QualitySamplingInfo data) {
        String documentNumber = data.getDocumentNumber();
        String userCode = data.getUserCode();

        // 检查必要字段是否存在
        if (StringUtils.isEmpty(documentNumber)) {
            return "业务单号不能为空";
        }

        if (StringUtils.isEmpty(userCode)) {
            return "抽检人员ID不能为空";
        }

        try {
            // 查询work_flawpending表中是否存在对应的documentNumber和ownerId
            LambdaQueryWrapper<Flawpending> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Flawpending::getDocumentNumber, documentNumber)
                    .eq(Flawpending::getOwnerId, userCode) // 假设Flawpending表中ownerId字段名为ownerCode
                    .eq(Flawpending::getIsDeleted, 0);

            List<Flawpending> flawpendingList = flawpendingMapper.selectList(queryWrapper);

            if (flawpendingList != null && !flawpendingList.isEmpty()) {
                // 检查是否存在billFlag=9且isXcFlag=0的记录
                boolean hasRequiredRecord = flawpendingList.stream()
                        .anyMatch(flaw -> "9".equals(flaw.getBillFlag()) && "1".equals(flaw.getIsXcFlag()));

                if (!hasRequiredRecord) {
                    // 弱控提示：没有找到符合条件的记录
                    return "业务单号为 " + documentNumber + " 且抽检人员ID为 " + userCode +
                            " 的记录在瑕疵表中不存在申诉失败的数据";
                }
            } else {
                // 如果没有找到对应的业务单号和用户ID，返回弱控提示
                return "业务单号为 " + documentNumber + " 且抽检人员ID为 " + userCode +
                        " 的记录在瑕疵表中不存在";
            }
        } catch (Exception e) {
            log.warn("查询瑕疵表数据失败，业务单号：{}，抽检人员ID：{}，错误：{}",
                    documentNumber, userCode, e.getMessage());
            return "系统异常，无法验证瑕疵表中的数据状态";
        }

        return "";
    }

    /**
     * 检查导入数据中业务单据号在文件内的重复情况（超过2次则视为错误）
     * @param dataList 导入的数据列表
     * @return 包含重复单据号及其行号的映射，如果无重复则返回空map
     */
    private Map<String, List<Integer>> checkDocumentNumberDuplicatesInFile(List<QualitySamplingInfo> dataList) {
        Map<String, List<Integer>> docNumMap = new HashMap<>();
        Map<String, List<Integer>> duplicates = new HashMap<>();

        for (int i = 0; i < dataList.size(); i++) {
            QualitySamplingInfo data = dataList.get(i);
            String documentNumber = data.getDocumentNumber();

            if (StringUtils.isNotEmpty(documentNumber)) {
                String originalDocumentNumber = documentNumber.trim();
                if (StringUtils.isNotEmpty(originalDocumentNumber)) {
                    List<Integer> rowNumbers = docNumMap.computeIfAbsent(originalDocumentNumber, k -> new ArrayList<>());
                    rowNumbers.add(i + 3); // +3因为去除了2行示例数据，且序号从1开始

                    // 一旦发现重复超过2次，立即记录
                    if (rowNumbers.size() >= 2) {
                        duplicates.put(originalDocumentNumber, rowNumbers);
                    }
                }
            }
        }

        return duplicates;
    }

    /**
     * 检查导入数据中业务单据号与数据库中的重复情况
     * @param dataList 导入的数据列表
     * @return 包含与数据库重复的单据号及其行号的映射
     */
    @Slave
    private Map<String, List<Integer>> checkDocumentNumberDuplicatesInDatabase(List<QualitySamplingInfo> dataList) {
        Set<String> documentNumbers = new HashSet<>();
        Map<String, List<Integer>> fileDocNumMap = new HashMap<>();

        // 收集所有导入的单据号及其行号
        for (int i = 0; i < dataList.size(); i++) {
            QualitySamplingInfo data = dataList.get(i);
            String documentNumber = data.getDocumentNumber();

            if (StringUtils.isNotEmpty(documentNumber)) {
                documentNumbers.add(documentNumber);
                List<Integer> rowNumbers = fileDocNumMap.computeIfAbsent(documentNumber, k -> new ArrayList<>());
                rowNumbers.add(i + 3); // +3因为去除了2行示例数据，且序号从1开始
            }
        }

        // 查询数据库中是否存在这些单据号
        Map<String, List<Integer>> duplicates = new HashMap<>();
        if (!documentNumbers.isEmpty()) {
            LambdaQueryWrapper<QualitySamplingInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(QualitySamplingInfo::getDocumentNumber, documentNumbers)
                                .eq(QualitySamplingInfo::getIsDeleted, 0);
            List<QualitySamplingInfo> existingRecords = this.list(wrapper);

            for (QualitySamplingInfo record : existingRecords) {
                String existingDocNum = record.getDocumentNumber();
                if (fileDocNumMap.containsKey(existingDocNum)) {
                    duplicates.put(existingDocNum, fileDocNumMap.get(existingDocNum));
                }
            }
        }

        return duplicates;
    }

    /**
     * 处理执行问题的瑕疵生成
     *
     * @param flaw 瑕疵对象
     * @param qualitySamplingInfo 质量抽检信息对象
     * @param documentNumber 单据号
     */
    private void handleExecutionIssueFlawGeneration(QualitySamplingFlaw flaw, QualitySamplingInfo qualitySamplingInfo, String documentNumber) {
        String xcNodeDesc = flaw.getXcNodeDesc();
        if (xcNodeDesc == null || xcNodeDesc.trim().isEmpty()) {
            log.warn("瑕疵责任节点描述为空，跳过存储过程调用");
            return;
        }

        // 按分号分割节点
        String[] nodes = xcNodeDesc.split(";");

        // 保留的节点类型
        Set<String> validNodeTypes = Set.of("一审", "二审", "退单");

        // 过滤出有效的节点
        List<String> validNodes = new ArrayList<>();
        for (String node : nodes) {
            String trimmedNode = node.trim();
            // 检查是否包含有效的节点类型
            for (String validType : validNodeTypes) {
                if (trimmedNode.contains(validType)) {
                    // 直接在此处转换为节点 ID
                    if ("一审".equals(validType)) {
                        validNodes.add("1");
                    } else if ("二审".equals(validType)) {
                        validNodes.add("2");
                    } else if ("退单".equals(validType)) {
                        validNodes.add("3");
                    }
                    break;
                }
            }
        }

        // 为每个节点调用存储过程
        for (String node : validNodes) {
            String trimmedNode = node.trim();
            if (!trimmedNode.isEmpty()) {
                try {
                    // 通过Mapper调用存储过程（参数绑定避免SQL注入）
                    Map<String, Object> result = qualitySamplingInfoMapper.generateFlaw(
                            "1",                                    // flag
                            documentNumber,                        // documentNumber
                            qualitySamplingInfo.getUserName(),     // userName
                            trimmedNode,                           // xcNodeDesc
                            String.valueOf(flaw.getFlawPushTimes()), // flawPushTimes
                            qualitySamplingInfo.getIsQualityAccident(), // isQualityAccident
                            qualitySamplingInfo.getInvolvedAmount(),   // involvedAmount
                            flaw.getCostClass(),                   // costClass
                            flaw.getCheckPoint(),                  // checkPoint
                            flaw.getIssueType(),                   // issueType
                            flaw.getIssueDesc(),                   // issueDesc
                            "",                                    // param1
                            "",                                    // param2
                            "",                                    // param3
                            qualitySamplingInfo.getSamplingTaskNo() // samplingTaskNo
                    );

                    // 判断是否失败：返回Map中有数据表示失败
                    if (result != null && !result.isEmpty()) {
                        String returnedFlawPushTimes = result.get("@flaw_push_times") != null ?
                                result.get("@flaw_push_times").toString() : null;
                        String returnedDocumentNodeId = result.get("@document_node_id") != null ?
                                result.get("@document_node_id").toString() : null;




                        if (returnedFlawPushTimes != null && returnedDocumentNodeId != null) {
                            throw new RuntimeException("该业务单已存在相同瑕疵责任节点且流程未完成的瑕疵单据" + documentNumber);
                        }
                    }

                    log.info("调用存储过程生成瑕疵成功，节点: {}", trimmedNode);
                } catch (Exception e) {
                    log.error("调用存储过程生成瑕疵失败，节点: {}", trimmedNode, e);
                    throw new RuntimeException(e.getMessage(), e);
                }
            }
        }
    }

    /**
     * 对结果列表进行二次筛选
     *
     * @param resultList 结果列表
     * @param query 查询条件
     * @return 筛选后的结果列表
     */
    private List<QualitySamplingInfo> filterResultList(List<QualitySamplingInfo> resultList, QualitySamplingInfo query) {
        log.info("开始进行二次筛选,{}",query);
        return resultList.stream()
                .filter(info -> {
                    log.info("开始筛选,{}",info);
                    // 对samplingProjectName进行筛选
                    if (StringUtils.isNotEmpty(query.getSamplingProjectName())) {
                        if (StringUtils.isEmpty(info.getSamplingProjectName()) ||
                                !info.getSamplingProjectName().contains(query.getSamplingProjectName())) {
                            return false;
                        }
                    }

                    // 对projectCategory进行筛选
                    if (StringUtils.isNotEmpty(query.getProjectCategory())) {
                        if (StringUtils.isEmpty(info.getProjectCategory()) ||
                                !info.getProjectCategory().contains(query.getProjectCategory())) {
                            return false;
                        }
                    }

                    // 对businessSegment进行筛选
                    if (StringUtils.isNotEmpty(query.getBusinessSegment())) {
                        if (StringUtils.isEmpty(info.getBusinessSegment()) ||
                                !info.getBusinessSegment().contains(query.getBusinessSegment())) {
                            return false;
                        }
                    }

                    // 对samplingCompletionDeadline进行范围筛选
                    if (query.getSamplingCompletionDeadlineStartTime() != null && query.getSamplingCompletionDeadlineEndTime() != null) {
                        Date startDate = query.getSamplingCompletionDeadlineStartTime();
                        Date endDate = query.getSamplingCompletionDeadlineEndTime();

                        // 只有当开始和结束时间都不为null时才进行筛选
                        if (info.getSamplingCompletionDeadline() != null) {
                            try {
                                // 调整结束时间为当天23:59:59
                                Calendar calendar = Calendar.getInstance();
                                calendar.setTime(endDate);
                                calendar.set(Calendar.HOUR_OF_DAY, 23);
                                calendar.set(Calendar.MINUTE, 59);
                                calendar.set(Calendar.SECOND, 59);
                                calendar.set(Calendar.MILLISECOND, 999);
                                Date adjustedEndDate = calendar.getTime();

                                if (info.getSamplingCompletionDeadline().before(startDate) ||
                                        info.getSamplingCompletionDeadline().after(adjustedEndDate)) {
                                    return false;
                                }
                            } catch (Exception e) {
                                log.warn("处理抽检完成截止时间范围筛选时发生异常，跳过此筛选条件", e);
                                // 发生异常时跳过时间筛选
                            }
                        } else {
                            // 如果记录没有截止时间，但查询条件有时间范围，则不匹配
                            return false;
                        }
                        // 如果开始或结束时间为null，则跳过时间筛选
                    }

                    return true;
                })
                .collect(Collectors.toList());
    }
}

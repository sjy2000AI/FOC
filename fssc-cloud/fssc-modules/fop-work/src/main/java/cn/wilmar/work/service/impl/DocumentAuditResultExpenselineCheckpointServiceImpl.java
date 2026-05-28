package cn.wilmar.work.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.work.domain.*;
import cn.wilmar.work.mapper.EpmpendingFlowMapper;
import cn.wilmar.work.service.IEpmpendingService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.DocumentAuditResultExpenselineCheckpointMapper;
import cn.wilmar.work.service.IDocumentAuditResultExpenselineCheckpointService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 审核结果2.1-校验点Service业务层处理
 *
 * @author kongjie
 * @date 2024-01-14
 */
@Service
public class DocumentAuditResultExpenselineCheckpointServiceImpl extends ServiceImpl<DocumentAuditResultExpenselineCheckpointMapper, DocumentAuditResultExpenselineCheckpoint> implements IDocumentAuditResultExpenselineCheckpointService
{
    @Autowired
    private DocumentAuditResultExpenselineCheckpointMapper checkpointMapper;

    @Autowired
    private EpmpendingFlowMapper epmpendingFlowMapper;

    @Autowired
    private DocumentAuditResultCheckpointTurnoverServiceImpl checkpointTurnoverService;

    @Autowired
    private IEpmpendingService epmpendingService;

    private static final Logger log = LoggerFactory.getLogger(DocumentAuditResultExpenselineCheckpointServiceImpl.class);

//    @Slave
    @Override
    public List<DocumentAuditResultExpenselineCheckpoint> listByDocumetNumber(String documentNumber, Integer pushTimes) {
        LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointWrapper = new LambdaQueryWrapper<>();
        checkpointWrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes);
        return super.list(checkpointWrapper);
    }

    /**
     * 查询审核结果2.1-校验点
     *
     * @param id 审核结果2.1-校验点主键
     * @return 审核结果2.1-校验点
     */
    @Slave
    @Override
    public DocumentAuditResultExpenselineCheckpoint selectDocumentAuditResultExpenselineCheckpointById(String id) {
        return checkpointMapper.selectDocumentAuditResultExpenselineCheckpointById(id);
    }

    /**
     * 查询审核结果2.1-校验点列表
     *
     * @param documentAuditResultExpenselineCheckpoint 审核结果2.1-校验点
     * @param isAll 是否全量查询
     * @return 审核结果2.1-校验点
     */
    @Slave
    @Override
    public List<DocumentAuditResultExpenselineCheckpoint> selectDocumentAuditResultExpenselineCheckpointList(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint, Boolean isAll) {
        List<DocumentAuditResultExpenselineCheckpoint> checkpointList;
        String documentNumber = documentAuditResultExpenselineCheckpoint.getDocumentId();
        Integer pushTimes = documentAuditResultExpenselineCheckpoint.getPushTimes();
        // 全量查询
        if (isAll!=null && isAll){
            checkpointList = checkpointMapper.selectDocumentAuditResultExpenselineCheckpointList(documentAuditResultExpenselineCheckpoint);
        }
        // 规则条件查询
        else{
            // 查询该documentNumber在flow表中的数据
            LambdaQueryWrapper<EpmpendingFlow> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(EpmpendingFlow::getDocumentNumber,documentNumber)
                    .eq(EpmpendingFlow::getPushTimes, pushTimes)
                    .orderByDesc(EpmpendingFlow::getCreateTime)
                    .last("limit 1");
            EpmpendingFlow epmpendingFlow = epmpendingFlowMapper.selectOne(wrapper);
            // 一审、二审，checkResult=0
            if ("1".equals(epmpendingFlow.getCurrentNodeId()) || "2".equals(epmpendingFlow.getCurrentNodeId())){
                LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointWrapper = new LambdaQueryWrapper<>();
                checkpointWrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                        .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes)
                        .and(i -> i.eq(DocumentAuditResultExpenselineCheckpoint::getCheckResult, 0).or().eq(DocumentAuditResultExpenselineCheckpoint::getIsPass, 0))
                        .last("order by check_result asc, is_pass asc, sort_key_one asc, expense_sort_key asc, sort_key_two asc");
                return super.list(checkpointWrapper);
            }
            /*
                退单节点，
                  若有一审+二审，checkResult=0 || isPass=0
                  若只有一审，isPass=0
             */
            else if ("3".equals(epmpendingFlow.getCurrentNodeId()) && !epmpendingFlow.getInstanceFirst().isEmpty() && !epmpendingFlow.getInstanceSecond().isEmpty()) {
                LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointWrapper = new LambdaQueryWrapper<>();
                checkpointWrapper
                        .eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                        .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes)
                        .and(i -> i.eq(DocumentAuditResultExpenselineCheckpoint::getCheckResult, 0).or().eq(DocumentAuditResultExpenselineCheckpoint::getIsPass, 0))
                        .last("order by check_result asc, is_pass asc, sort_key_one asc, expense_sort_key asc, sort_key_two asc");
                return super.list(checkpointWrapper);
            }
            else if ("3".equals(epmpendingFlow.getCurrentNodeId()) && !epmpendingFlow.getInstanceFirst().isEmpty() && epmpendingFlow.getInstanceSecond().isEmpty()) {
                LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointWrapper = new LambdaQueryWrapper<>();
                checkpointWrapper
                        .eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                        .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes)
                        .eq(DocumentAuditResultExpenselineCheckpoint::getIsPass, 0)
                        .last("order by check_result asc, is_pass asc, sort_key_one asc, expense_sort_key asc, sort_key_two asc");
                return super.list(checkpointWrapper);
            }
            // 都不在上面情况的（异常情况）,就直接全量查询吧
            else{
                checkpointList = checkpointMapper.selectDocumentAuditResultExpenselineCheckpointList(documentAuditResultExpenselineCheckpoint);
            }
        }
        // 当前单据处于哪个节点
        return checkpointList;
    }

    /**
     * 获取折叠的校验点数量
     * @return
     */
    @Override
    public long selectCheckpointListFoldCount(String documentNumber, Integer pushTimes) {
        DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint = new DocumentAuditResultExpenselineCheckpoint();
        documentAuditResultExpenselineCheckpoint.setDocumentId(documentNumber);
        documentAuditResultExpenselineCheckpoint.setPushTimes(pushTimes);

        // 查询该documentNumber在flow表中的数据
        LambdaQueryWrapper<EpmpendingFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EpmpendingFlow::getDocumentNumber,documentNumber)
                .eq(EpmpendingFlow::getPushTimes, pushTimes)
                .orderByDesc(EpmpendingFlow::getCreateTime)
                .last("limit 1");
        EpmpendingFlow epmpendingFlow = epmpendingFlowMapper.selectOne(wrapper);
        // 一审、二审，checkResult=0
        if ("1".equals(epmpendingFlow.getCurrentNodeId()) || "2".equals(epmpendingFlow.getCurrentNodeId())){
            LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointWrapper = new LambdaQueryWrapper<>();
            checkpointWrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                    .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes)
                    .and(i -> i.eq(DocumentAuditResultExpenselineCheckpoint::getCheckResult, 0).or().eq(DocumentAuditResultExpenselineCheckpoint::getIsPass, 0))
                    .last("order by check_result asc, is_pass asc, sort_key_one asc, expense_sort_key asc, sort_key_two asc");
            return super.count(checkpointWrapper);
        }
        /*
            退单节点，
              若有一审+二审，checkResult=0 || isPass=0
              若只有一审，isPass=0
         */
        else if ("3".equals(epmpendingFlow.getCurrentNodeId()) && !epmpendingFlow.getInstanceFirst().isEmpty() && !epmpendingFlow.getInstanceSecond().isEmpty()) {
            LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointWrapper = new LambdaQueryWrapper<>();
            checkpointWrapper
                    .eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                    .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes)
                    .and(i -> i.eq(DocumentAuditResultExpenselineCheckpoint::getCheckResult, 0).or().eq(DocumentAuditResultExpenselineCheckpoint::getIsPass, 0))
                    .last("order by check_result asc, is_pass asc, sort_key_one asc, expense_sort_key asc, sort_key_two asc");
            return super.count(checkpointWrapper);
        }
        else if ("3".equals(epmpendingFlow.getCurrentNodeId()) && !epmpendingFlow.getInstanceFirst().isEmpty() && epmpendingFlow.getInstanceSecond().isEmpty()) {
            LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointWrapper = new LambdaQueryWrapper<>();
            checkpointWrapper
                    .eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                    .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes)
                    .eq(DocumentAuditResultExpenselineCheckpoint::getIsPass, 0)
                    .last("order by check_result asc, is_pass asc, sort_key_one asc, expense_sort_key asc, sort_key_two asc");
            return super.count(checkpointWrapper);
        }
        // 都不在上面情况的（异常情况）,就直接全量查询吧
        else{
            return checkpointMapper.selectDocumentAuditResultExpenselineCheckpointList(documentAuditResultExpenselineCheckpoint).size();
        }
    }

    /**
     * 获取展开的校验点数量
     * @return
     */
    @Override
    public long selectCheckpointListUnFoldCount(String documentNumber, Integer pushTimes) {
        DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint = new DocumentAuditResultExpenselineCheckpoint();
        documentAuditResultExpenselineCheckpoint.setDocumentId(documentNumber);
        documentAuditResultExpenselineCheckpoint.setPushTimes(pushTimes);
        return checkpointMapper.selectDocumentAuditResultExpenselineCheckpointList(documentAuditResultExpenselineCheckpoint).size();
    }

    @Slave
    @Override
    public long selectCheckpointListAllTurnoverCount(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint) {
        return checkpointMapper.selectDocumentAuditResultExpenselineCheckpointListAllCount(documentAuditResultExpenselineCheckpoint);
    }

    /**
     * 查询审核结果2.1-校验点列表
     *
     * @param documentAuditResultExpenselineCheckpoint 审核结果2.1-校验点
     * @return 审核结果2.1-校验点
     */
    @Slave
    @Override
    public List<DocumentAuditResultExpenselineCheckpoint> selectCheckpointListAllTurnover(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint) {
        // 当前单据处于哪个节点
        return checkpointMapper.selectDocumentAuditResultExpenselineCheckpointListAll(documentAuditResultExpenselineCheckpoint);
    }

    /**
     * 从List中获取指定id的子数组
     * @author kongjie
     */
    List<DocumentAuditResultCheckpointTurnover> getCheckpointTurnoverListById(List<DocumentAuditResultCheckpointTurnover> checkpointTurnoverList, String id){
        List<DocumentAuditResultCheckpointTurnover> tmpList = new ArrayList<>();
        for (DocumentAuditResultCheckpointTurnover item : checkpointTurnoverList) {
            if (id.equals(item.getId())) {
                tmpList.add(item);
            }
        }
        return tmpList;
    }

    /**
     * 新增审核结果2.1-校验点
     *
     * @param documentAuditResultExpenselineCheckpoint 审核结果2.1-校验点
     * @return 结果
     */
    @Override
    public int insertDocumentAuditResultExpenselineCheckpoint(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint) {
        documentAuditResultExpenselineCheckpoint.setCreateTime(DateUtils.getNowDate());
        return checkpointMapper.insertDocumentAuditResultExpenselineCheckpoint(documentAuditResultExpenselineCheckpoint);
    }

    /**
     * 修改审核结果2.1-校验点
     *
     * @param documentAuditResultExpenselineCheckpoint 审核结果2.1-校验点
     * @return 结果
     */
    @Override
    public int updateDocumentAuditResultExpenselineCheckpoint(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint)
    {
        documentAuditResultExpenselineCheckpoint.setUpdateTime(DateUtils.getNowDate());
        return checkpointMapper.updateDocumentAuditResultExpenselineCheckpoint(documentAuditResultExpenselineCheckpoint);
    }

    /**
     * 批量删除审核结果2.1-校验点
     *
     * @param ids 需要删除的审核结果2.1-校验点主键
     * @return 结果
     */
    @Override
    public int deleteDocumentAuditResultExpenselineCheckpointByIds(String[] ids)
    {
        return checkpointMapper.deleteDocumentAuditResultExpenselineCheckpointByIds(ids);
    }

    /**
     * 删除审核结果2.1-校验点信息
     *
     * @param id 审核结果2.1-校验点主键
     * @return 结果
     */
    @Override
    public int deleteDocumentAuditResultExpenselineCheckpointById(String id)
    {
        return checkpointMapper.deleteDocumentAuditResultExpenselineCheckpointById(id);
    }

    /**
     * 导入审核结果2.1-校验点数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importDocumentAuditResultExpenselineCheckpoint(List<DocumentAuditResultExpenselineCheckpoint> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public int updateProjectByExpenseLine(String documentId, String itemNo, String project) {
        LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId,documentId)
                .eq(DocumentAuditResultExpenselineCheckpoint::getItemNo, itemNo);
        DocumentAuditResultExpenselineCheckpoint updateItem = new DocumentAuditResultExpenselineCheckpoint();
        // 批量修改校验点project
        updateItem.setCheckProject(project);
        return checkpointMapper.update(updateItem, wrapper);
    }

    /**
     * 查询 is_pass为null的数据
     * @return
     */
    @Override
    public List<DocumentAuditResultExpenselineCheckpoint> selectNoPassList(String documnetNumber) {
        return checkpointMapper.selectNoPassList(documnetNumber);
    }

    @Override
    public boolean isAlreadyExists(String documentNumber, Integer pushTimes) {
        LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes);
        List<DocumentAuditResultExpenselineCheckpoint> dataList = checkpointMapper.selectList(wrapper);
        return (dataList!=null && !dataList.isEmpty());
    }

    /**
     * 重置校验点审批状态（转单重置）
     * 逻辑是：将checkpoint_turnover 中与 这个单子+当前节点 相关的记录删除
     */
    @Override
    public void resetCheckPointComm(String documentNumber, Integer pushTimes, String bussNodeId) {
        // 将审批意见重置 一审:置空，二审:置空，退单：一二审结合
        LambdaQueryWrapper<DocumentAuditResultCheckpointTurnover> checkpointTurnoverLambdaQueryWrapper = new LambdaQueryWrapper<>();
        checkpointTurnoverLambdaQueryWrapper.eq(DocumentAuditResultCheckpointTurnover::getDocumentNumber, documentNumber)
                .eq(DocumentAuditResultCheckpointTurnover::getPushTimes, pushTimes)
                .eq(DocumentAuditResultCheckpointTurnover::getCurrentNodeId, bussNodeId);
        checkpointTurnoverService.remove(checkpointTurnoverLambdaQueryWrapper);
    }

    /**
     * 重置校验点审批意见(根据节点)(异步方法)
     * @param documentNumber 单据号
     * @param pushTimes 轮次
     * @return 是否成功
     */
    @Override
    @Async
    public Boolean resetCheckpointComments(String documentNumber, Integer pushTimes){
        try {
            long startTime = System.currentTimeMillis();
            String currentNodeId = null;
            Epmpending epmpending = epmpendingService.getByDocumentNumber(documentNumber, pushTimes);
            if (epmpending != null){
                currentNodeId = epmpending.getCurrentNodeId();
            }else{
                throw new ServiceException("异常情况：任务池表中不存在该单据");
            }
            // 一审/二审
            if ("1".equals(currentNodeId) || "2".equals(currentNodeId)) {
                checkpointMapper.resetCommNodeOneTwo(documentNumber, pushTimes);
                long endTime = System.currentTimeMillis();
                log.info(String.format("### 重置校验点审批意见[%s, %s],运行耗时:%s", documentNumber, currentNodeId, (endTime-startTime)/1000.0));
                return true;
            }
            // 退单
            else if ("3".equals(currentNodeId)) {
                // 补充场景：退单重提 -> 退单岗，转单的时候直接置空意见 场景判断方式：单据一审、二审节点在checkpoint_turnover中不存在记录
                LambdaQueryWrapper<DocumentAuditResultCheckpointTurnover> cptoWrapper = new LambdaQueryWrapper<>();
                cptoWrapper.eq(DocumentAuditResultCheckpointTurnover::getDocumentNumber, documentNumber)
                        .eq(DocumentAuditResultCheckpointTurnover::getPushTimes, pushTimes)
                        .in(DocumentAuditResultCheckpointTurnover::getCurrentNodeId, new String[]{"1", "2"});
                List<DocumentAuditResultCheckpointTurnover> cptoList = checkpointTurnoverService.list(cptoWrapper);
                // 如果1、2节点记录均为空，则清空意见处理
                if(CollUtil.isEmpty(cptoList)){
                    checkpointMapper.resetCommNodeOneTwo(documentNumber, pushTimes);
                    long endTime = System.currentTimeMillis();
                    log.info(String.format("### 重置校验点审批意见[%s, %s],运行耗时:%s", documentNumber, currentNodeId, (endTime-startTime)/1000.0));
                    return true;
                }
                // 取出所有校验点
                LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointLambdaQueryWrapper = new LambdaQueryWrapper<>();
                checkpointLambdaQueryWrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                        .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes);
                List<DocumentAuditResultExpenselineCheckpoint> checkpointList = super.list(checkpointLambdaQueryWrapper);
                for (DocumentAuditResultExpenselineCheckpoint item : checkpointList) {
                    // 找出该校验点的一审、二审记录
                    LambdaQueryWrapper<DocumentAuditResultCheckpointTurnover> checkpointTurnoverWrapper = new LambdaQueryWrapper<>();
                    checkpointTurnoverWrapper.eq(DocumentAuditResultCheckpointTurnover::getDocumentNumber, documentNumber)
                            .eq(DocumentAuditResultCheckpointTurnover::getPushTimes, pushTimes)
                            .eq(DocumentAuditResultCheckpointTurnover::getCheckpointId, item.getId())
                            .in(DocumentAuditResultCheckpointTurnover::getCurrentNodeId, new String[]{"1", "2"});
                    List<DocumentAuditResultCheckpointTurnover> checkpointTurnoverList = checkpointTurnoverService.list(checkpointTurnoverWrapper);
                    // 一审、二审存在：按规则重置意见
                    if (CollUtil.isNotEmpty(checkpointTurnoverList)){
                        // 逻辑一审
                        DocumentAuditResultCheckpointTurnover firstCheckpointTurnover = checkpointTurnoverList.getFirst();
                        // 逻辑二审
                        DocumentAuditResultCheckpointTurnover lastCheckpointTurnover = checkpointTurnoverList.getLast();

                        // isPass 取上一节点的
                        item.setIsPass(lastCheckpointTurnover.getIsPass());

                        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<>();
                        // 过单意见（去重拼接）
                        String firstPassComm = StringUtils.isNotEmpty(firstCheckpointTurnover.getPassComm())? firstCheckpointTurnover.getPassComm().trim() : null;
                        if(firstPassComm != null){
                            linkedHashSet.add(firstPassComm);
                        }
                        String lastPassComm = StringUtils.isNotEmpty(lastCheckpointTurnover.getPassComm())? lastCheckpointTurnover.getPassComm().trim() : null;
                        if(lastPassComm != null) {
                            linkedHashSet.add(lastPassComm);
                        }
//                        log.info("过单意见：" + StringUtils.join(linkedHashSet.stream().toList(), ";"));
                        item.setPassComm(StringUtils.join(linkedHashSet.stream().toList(), ";"));
                        // 业务规范意见
                        linkedHashSet = new LinkedHashSet<>();
                        String firstBussStanComm = StringUtils.isNotEmpty(firstCheckpointTurnover.getBusStanComm())? firstCheckpointTurnover.getBusStanComm().trim() : null;
                        if (firstBussStanComm != null) {
                            linkedHashSet.add(firstBussStanComm);
                        }
                        String lastBussStanComm = StringUtils.isNotEmpty(lastCheckpointTurnover.getBusStanComm())? lastCheckpointTurnover.getBusStanComm().trim() : null;
                        if (lastBussStanComm != null) {
                            linkedHashSet.add(lastBussStanComm);
                        }
//                        log.info("业务规范意见：" + StringUtils.join(linkedHashSet.stream().toList(), ";"));
                        item.setBusStanComm(StringUtils.join(linkedHashSet.stream().toList(), ";"));
                        // 退单大类、退单小类、退单意见
                        if (Objects.equals(item.getIsPass(), 0L)) {
                            item.setBackBigType(lastCheckpointTurnover.getBackBigType());
//                            log.info("退单大类：" + item.getBackBigType());
                            item.setBackSmallType(lastCheckpointTurnover.getBackSmallType());
//                            log.info("退单小类：" + item.getBackSmallType());
                            item.setBackComm(lastCheckpointTurnover.getBackComm());
//                            log.info("退单意见：" + item.getBackComm());
                        }
                    }
                }
                long endTime = System.currentTimeMillis();
                log.info(String.format("### 重置校验点审批意见[%s, %s],运行耗时:%s", documentNumber, currentNodeId, (endTime-startTime)/1000.0));
                // 批量更新（这里允许使用updateBatchById）
                return super.updateBatchById(checkpointList);
            }
            // 异常情况
            else{
                long endTime = System.currentTimeMillis();
                log.info(String.format("### 重置校验点审批意见[%s, %s],运行耗时:%s", documentNumber, currentNodeId, (endTime-startTime)/1000.0));
                return false;
            }
        }catch (Exception e){
            log.error("resetCheckpointComments出现异常，"+e.getMessage());
            return false;
        }
    }


}

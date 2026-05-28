package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.DocumentAuditResultCheckpointTurnover;
import cn.wilmar.work.domain.DocumentAuditResultExpenselineCheckpoint;
import cn.wilmar.work.domain.EpmpendingFlow;
import cn.wilmar.work.mapper.DocumentAuditResultCheckpointTurnoverMapper;
import cn.wilmar.work.service.IDocumentAuditResultCheckpointTurnoverService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 审核结果2.2-校验点记录Service业务层处理
 * 
 * @author kongjie
 * @date 2024-02-27
 */
@Service
public class DocumentAuditResultCheckpointTurnoverServiceImpl extends ServiceImpl<DocumentAuditResultCheckpointTurnoverMapper, DocumentAuditResultCheckpointTurnover> implements IDocumentAuditResultCheckpointTurnoverService
{
    @Autowired
    private DocumentAuditResultCheckpointTurnoverMapper documentAuditResultCheckpointTurnoverMapper;

    @Autowired
    private EpmpendingFlowServiceImpl epmpendingFlowService;

    private static final Logger log = LoggerFactory.getLogger(DocumentAuditResultCheckpointTurnoverServiceImpl.class);

//    @Slave
    @Override
    public List<DocumentAuditResultCheckpointTurnover> listByDocumentCurrentNode(String documentNumber, Integer pushTimes, String bussNodeId) {
        LambdaQueryWrapper<DocumentAuditResultCheckpointTurnover> checkpointTurnoverWrapper = new LambdaQueryWrapper<>();
        checkpointTurnoverWrapper.eq(DocumentAuditResultCheckpointTurnover::getDocumentNumber, documentNumber)
                .eq(DocumentAuditResultCheckpointTurnover::getPushTimes, pushTimes)
                .eq(DocumentAuditResultCheckpointTurnover::getCurrentNodeId, bussNodeId);
        return super.list(checkpointTurnoverWrapper);
    }

    /**
     * 根据id查询
     * 
     * @param id 审核结果2.2-校验点记录主键
     * @return 审核结果2.2-校验点记录
     */
    @Slave
    @Override
    public DocumentAuditResultCheckpointTurnover selectDocumentAuditResultCheckpointTurnoverById(String id) {
        return documentAuditResultCheckpointTurnoverMapper.selectById(id);
    }

    @Slave
    @Override
    public long selectDocumentAuditResultCheckpointTurnoverCount(DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover) {
        return documentAuditResultCheckpointTurnoverMapper.selectDocumentAuditResultCheckpointTurnoverCount(documentAuditResultCheckpointTurnover);
    }

    /**
     * 查询列表
     * 
     * @param documentAuditResultCheckpointTurnover 审核结果2.2-校验点记录
     * @return 审核结果2.2-校验点记录
     */
    @Slave
    @Override
    public List<DocumentAuditResultCheckpointTurnover> selectDocumentAuditResultCheckpointTurnoverList(DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<DocumentAuditResultCheckpointTurnover> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(documentAuditResultCheckpointTurnover.getXxx()), DocumentAuditResultCheckpointTurnover::getXxx, documentAuditResultCheckpointTurnover.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return documentAuditResultCheckpointTurnoverMapper.selectDocumentAuditResultCheckpointTurnoverList(documentAuditResultCheckpointTurnover);
    }

    /**
     * 新增
     * 
     * @param documentAuditResultCheckpointTurnover 审核结果2.2-校验点记录
     * @return 结果
     */
    @Override
    public boolean insertDocumentAuditResultCheckpointTurnover(DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover) {
        documentAuditResultCheckpointTurnover.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(documentAuditResultCheckpointTurnover);
    }

    /**
     * 修改
     * 
     * @param documentAuditResultCheckpointTurnover 审核结果2.2-校验点记录
     * @return 结果
     */
    @Override
    public boolean updateDocumentAuditResultCheckpointTurnover(DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover)
    {
        documentAuditResultCheckpointTurnover.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(documentAuditResultCheckpointTurnover);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的审核结果2.2-校验点记录主键
     * @return 结果
     */
    @Override
    public boolean deleteDocumentAuditResultCheckpointTurnoverByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 审核结果2.2-校验点记录主键
     * @return 结果
     */
    @Override
    public boolean deleteDocumentAuditResultCheckpointTurnoverById(String id)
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
    public String importDocumentAuditResultCheckpointTurnover(List<DocumentAuditResultCheckpointTurnover> dataList, boolean updateSupport, String operName)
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
     * commit记录存到checkpoint子表中
     * @author kongjie
     */
    public void saveCheckpointTurnover(List<DocumentAuditResultExpenselineCheckpoint> commitList, String documentNumber, Integer pushTimes) {
        // 获取当前节点
        EpmpendingFlow epmpendingFlow = epmpendingFlowService.getByDocumentNumber(documentNumber,pushTimes);
        String currentNode = epmpendingFlow.getCurrentNode();
        String currentNodeId = epmpendingFlow.getCurrentNodeId();
        String ownerId = epmpendingFlow.getOwnerId();
        Date startTime = null;
        if (StringUtils.isNotEmpty(epmpendingFlow.getStartTime()) && !"-".equals(epmpendingFlow.getStartTime())){
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            try {
                startTime = sdf.parse(epmpendingFlow.getStartTime());
            } catch (ParseException e) {
                log.error("saveCheckpointTurnover：转化打开时间出错");
            }
        }

        // 针对每条校验点，若在checkpoint turnover表中存在，则更新，若不存在，则插入（根据documentNumber+pushTimes+checkPointId+currentNodeId）
        List<DocumentAuditResultCheckpointTurnover> checkpointTurnoverList = new ArrayList<>();
        for(DocumentAuditResultExpenselineCheckpoint item : commitList){
            // 查询是否已存在记录
            LambdaQueryWrapper<DocumentAuditResultCheckpointTurnover> checkpointTurnoverWrapper = new LambdaQueryWrapper<>();
            checkpointTurnoverWrapper.eq(DocumentAuditResultCheckpointTurnover::getDocumentNumber, documentNumber)
                .eq(DocumentAuditResultCheckpointTurnover::getPushTimes, pushTimes)
                .eq(DocumentAuditResultCheckpointTurnover::getCheckpointId, item.getId())
                .eq(DocumentAuditResultCheckpointTurnover::getCurrentNodeId, currentNodeId)
                    .last("limit 1");
            DocumentAuditResultCheckpointTurnover currentCheckpointTurnover = super.getOne(checkpointTurnoverWrapper);
            // 存在
            if (currentCheckpointTurnover != null){
                currentCheckpointTurnover.setIsPass(item.getIsPass());
                currentCheckpointTurnover.setPassComm(item.getPassComm());
                currentCheckpointTurnover.setApprovalOpinionCode(item.getApprovalOpinionCode());
                currentCheckpointTurnover.setBackBigType(item.getBackBigType());
                currentCheckpointTurnover.setBackSmallType(item.getBackSmallType());
                currentCheckpointTurnover.setBackComm(item.getBackComm());
                currentCheckpointTurnover.setBusStanComm(item.getBusStanComm());
                currentCheckpointTurnover.setTaskStartTime(startTime);
                currentCheckpointTurnover.setTaskEndTime(new Date());
                // 更新(这里允许updateById)
                super.updateById(currentCheckpointTurnover);
            }
            // 不存在
            else{
                DocumentAuditResultCheckpointTurnover newCheckpointTurnover = new DocumentAuditResultCheckpointTurnover();
                newCheckpointTurnover.setDocumentNumber(documentNumber);
                newCheckpointTurnover.setPushTimes(pushTimes);
                newCheckpointTurnover.setCheckpointId(item.getId());
                newCheckpointTurnover.setCurrentNode(currentNode);
                newCheckpointTurnover.setCurrentNodeId(currentNodeId);
                newCheckpointTurnover.setOwnerId(ownerId);
                newCheckpointTurnover.setIsPass(item.getIsPass());
                newCheckpointTurnover.setPassComm(item.getPassComm());
                newCheckpointTurnover.setApprovalOpinionCode(item.getApprovalOpinionCode());
                newCheckpointTurnover.setBackBigType(item.getBackBigType());
                newCheckpointTurnover.setBackSmallType(item.getBackSmallType());
                newCheckpointTurnover.setBackComm(item.getBackComm());
                newCheckpointTurnover.setBusStanComm(item.getBusStanComm());
                newCheckpointTurnover.setTaskStartTime(startTime);
                newCheckpointTurnover.setTaskEndTime(new Date());
                super.save(newCheckpointTurnover);
            }
        }
    }

    /**
     * 根据 单据号+轮次+节点 清理校验点流转记录
     * @param documentNumber
     * @param pushTimes
     * @param currentNodeId
     */
    @Override
    public void clearCheckpoitTurnoverNodeId(String documentNumber, Integer pushTimes, String currentNodeId) {
        LambdaQueryWrapper<DocumentAuditResultCheckpointTurnover> checkpointTurnoverLambdaQueryWrapper = new LambdaQueryWrapper<>();
        checkpointTurnoverLambdaQueryWrapper.eq(DocumentAuditResultCheckpointTurnover::getDocumentNumber, documentNumber)
                .eq(DocumentAuditResultCheckpointTurnover::getPushTimes, pushTimes)
                .eq(DocumentAuditResultCheckpointTurnover::getCurrentNodeId, currentNodeId);
        super.remove(checkpointTurnoverLambdaQueryWrapper);
    }

    /**
     * 根据单据号+轮次查询epmpending
     * @author kongjie
     */
    @Override
    public List<DocumentAuditResultCheckpointTurnover> getBack(String documentNumber, Integer pushTimes) {
        LambdaQueryWrapper<DocumentAuditResultCheckpointTurnover> epmpendingWrapper = new LambdaQueryWrapper<>();
        epmpendingWrapper.eq(DocumentAuditResultCheckpointTurnover::getDocumentNumber, documentNumber)
                .eq(DocumentAuditResultCheckpointTurnover::getPushTimes, pushTimes)
                .eq(DocumentAuditResultCheckpointTurnover::getIsPass, 0);
        return super.list(epmpendingWrapper);
    }
}

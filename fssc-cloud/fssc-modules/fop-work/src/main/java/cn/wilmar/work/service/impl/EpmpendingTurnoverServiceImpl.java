package cn.wilmar.work.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.work.domain.EpmpendingFlow;
import cn.wilmar.work.domain.EpmpendingTurnover;
import cn.wilmar.work.mapper.EpmpendingTurnoverMapper;
import cn.wilmar.work.service.IEpmpendingTurnoverService;
import cn.wilmar.work.service.user.FocUserService;
import cn.wilmar.work.util.EmptyUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * EPM作业代办审批记录Service业务层处理
 *
 * @author kongjie
 * @date 2024-01-10
 */
@Service
public class EpmpendingTurnoverServiceImpl extends ServiceImpl<EpmpendingTurnoverMapper, EpmpendingTurnover> implements IEpmpendingTurnoverService
{
    @Autowired
    private EpmpendingTurnoverMapper epmpendingTurnoverMapper;

    @Autowired
    private EpmpendingFlowServiceImpl epmpendingFlowService;

    @Autowired
    private FocUserService focUserService;

    /**
     * 根据documentId查询turnover
     * @return
     */
    @Slave
    @Override
    public List<EpmpendingTurnover> listFocByDocumentId(String epmpendingId) {
        List<String> nodeIdList = new ArrayList<>();
        nodeIdList.add("0");
        nodeIdList.add("1");
        nodeIdList.add("2");
        nodeIdList.add("3");
        LambdaQueryWrapper<EpmpendingTurnover> epmpendingTurnoverWrapper = new LambdaQueryWrapper<>();
        epmpendingTurnoverWrapper
                .eq(EpmpendingTurnover::getEpmpendingId, epmpendingId)
                .eq(EpmpendingTurnover::getIsFoc, true)
                .in(EpmpendingTurnover::getBussNodeId, nodeIdList)
                // 增加条件：approve_res不为空，去除异常数据
                .isNotNull(EpmpendingTurnover::getApproveRes)
                .orderByAsc(BaseEntity::getCreateTime);
        return super.list(epmpendingTurnoverWrapper);
    }

    /**
     * 根据单据号+轮次查询turnover
     * @param documentNumber
     * @param pushTimes
     * @return
     */
//    @Slave
    @Override
    public List<EpmpendingTurnover> listFocByDocumentNumber(String documentNumber, Integer pushTimes) {
        List<String> nodeIdList = new ArrayList<>();
        nodeIdList.add("0");
        nodeIdList.add("1");
        nodeIdList.add("2");
        nodeIdList.add("3");
        LambdaQueryWrapper<EpmpendingTurnover> epmpendingTurnoverWrapper = new LambdaQueryWrapper<>();
        epmpendingTurnoverWrapper
                .eq(EpmpendingTurnover::getDocumentNumber, documentNumber)
                .eq(EpmpendingTurnover::getPushTimes, pushTimes)
                .eq(EpmpendingTurnover::getIsFoc, true)
                .in(EpmpendingTurnover::getBussNodeId, nodeIdList)
                // 增加条件：approve_res不为空，去除异常数据
                .isNotNull(EpmpendingTurnover::getApproveRes)
                .orderByAsc(BaseEntity::getCreateTime);
        return super.list(epmpendingTurnoverWrapper);
    }

    /**
     * 根据单据号列表查询
     * @author kongjie
     */
    @Slave
    @Override
    public List<EpmpendingTurnover> listByDocumentNumbers(List<String> documentNumbers) {
        // list为空时，不允许in查询，直接返回空List
        if(CollUtil.isNotEmpty(documentNumbers)) {
            LambdaQueryWrapper<EpmpendingTurnover> epmpendingFlowWrapper = new LambdaQueryWrapper<EpmpendingTurnover>()
                    .in(EpmpendingTurnover::getDocumentNumber, documentNumbers);
            return super.list(epmpendingFlowWrapper);
        } else {
            return new ArrayList<>();
        }
    }

    /**
     * 查询EPM作业代办审批记录
     *
     * @param id EPM作业代办审批记录主键
     * @return EPM作业代办审批记录
     */
    @Slave
    @Override
    public EpmpendingTurnover selectEpmpendingTurnoverById(String id) {
        return epmpendingTurnoverMapper.selectById(id);
    }

    @Slave
    @Override
    public long selectEpmpendingTurnoverCount(EpmpendingTurnover epmpendingTurnover) {
        List<String> bussNodeList = epmpendingTurnover.getBussNodeList();
        LambdaQueryWrapper<EpmpendingTurnover> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getDocumentNumber()),EpmpendingTurnover::getDocumentNumber,epmpendingTurnover.getDocumentNumber())
                // 下面两个只会选择一个作为条件
                .in(EmptyUtil.isNotEmpty(epmpendingTurnover.getBussNodeList()),EpmpendingTurnover::getBussNodeName,epmpendingTurnover.getBussNodeList())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getBussNodeName()),EpmpendingTurnover::getBussNodeName,epmpendingTurnover.getBussNodeName())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getApprover()),EpmpendingTurnover::getApprover,epmpendingTurnover.getApprover())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getAuthorizer()),EpmpendingTurnover::getAuthorizer,epmpendingTurnover.getAuthorizer())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getApproveRes()),EpmpendingTurnover::getApproveRes,epmpendingTurnover.getApproveRes())
                .between(EmptyUtil.isNotEmpty(epmpendingTurnover.getTaskDate()), EpmpendingTurnover::getTaskDate,
                        epmpendingTurnover.getTaskDate()==null?null:DateUtil.beginOfDay(epmpendingTurnover.getTaskDate()),
                        epmpendingTurnover.getTaskDate()==null?null:DateUtil.endOfDay(epmpendingTurnover.getTaskDate()))
                .between(EmptyUtil.isNotEmpty(epmpendingTurnover.getApproveTime()), EpmpendingTurnover::getApproveTime,
                        epmpendingTurnover.getApproveTime()==null?null:DateUtil.beginOfDay(epmpendingTurnover.getApproveTime()),
                        epmpendingTurnover.getApproveTime()==null?null:DateUtil.endOfDay(epmpendingTurnover.getApproveTime()))
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getSourceSystem()),EpmpendingTurnover::getSourceSystem,epmpendingTurnover.getSourceSystem())
                // 必须是foc内部审批记录
                .eq(EpmpendingTurnover::getIsFoc,true)
                .orderByDesc(BaseEntity::getCreateTime)
        ;
        // 我的已办，追加条件：approver=当前用户员工号；buss_node_id in (1,2,3)
        if (epmpendingTurnover.getIsCurrentUser() != null && epmpendingTurnover.getIsCurrentUser()){
            String currentUsrCode = focUserService.getCurrentUsrCode();
            if (StringUtils.isNotEmpty(currentUsrCode)) {
                wrapper.eq(EpmpendingTurnover::getApprover, currentUsrCode);
            }
            List<String> nodeIdList = new ArrayList<>();
            nodeIdList.add("1");
            nodeIdList.add("2");
            nodeIdList.add("3");
            wrapper.in(EpmpendingTurnover::getBussNodeId, nodeIdList);
        }
        return epmpendingTurnoverMapper.selectCount(wrapper);
    }

    /**
     * 查询EPM作业代办审批记录列表
     *
     * @param epmpendingTurnover EPM作业代办审批记录
     * @return EPM作业代办审批记录
     */
    @Slave
    @Override
    public List<EpmpendingTurnover> selectEpmpendingTurnoverList(EpmpendingTurnover epmpendingTurnover) {
        LambdaQueryWrapper<EpmpendingTurnover> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getDocumentNumber()),EpmpendingTurnover::getDocumentNumber,epmpendingTurnover.getDocumentNumber())
                // 下面两个只会选择一个作为条件
                .in(EmptyUtil.isNotEmpty(epmpendingTurnover.getBussNodeList()),EpmpendingTurnover::getBussNodeName,epmpendingTurnover.getBussNodeList())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getBussNodeName()),EpmpendingTurnover::getBussNodeName,epmpendingTurnover.getBussNodeName())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getApprover()),EpmpendingTurnover::getApprover,epmpendingTurnover.getApprover())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getAuthorizer()),EpmpendingTurnover::getAuthorizer,epmpendingTurnover.getAuthorizer())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getApproveRes()),EpmpendingTurnover::getApproveRes,epmpendingTurnover.getApproveRes())
                .between(EmptyUtil.isNotEmpty(epmpendingTurnover.getTaskDate()), EpmpendingTurnover::getTaskDate,
                        epmpendingTurnover.getTaskDate()==null?null:DateUtil.beginOfDay(epmpendingTurnover.getTaskDate()),
                        epmpendingTurnover.getTaskDate()==null?null:DateUtil.endOfDay(epmpendingTurnover.getTaskDate()))
                .between(EmptyUtil.isNotEmpty(epmpendingTurnover.getApproveTime()), EpmpendingTurnover::getApproveTime,
                        epmpendingTurnover.getApproveTime()==null?null:DateUtil.beginOfDay(epmpendingTurnover.getApproveTime()),
                        epmpendingTurnover.getApproveTime()==null?null:DateUtil.endOfDay(epmpendingTurnover.getApproveTime()))
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getSourceSystem()),EpmpendingTurnover::getSourceSystem,epmpendingTurnover.getSourceSystem())
                // 必须是foc内部审批记录
                .eq(EpmpendingTurnover::getIsFoc,true)
                .orderByDesc(BaseEntity::getCreateTime);
        return epmpendingTurnoverMapper.selectList(wrapper);
    }



    @Slave
    @Override
    public List<EpmpendingTurnover> selectEpmpendingTurnoverListNu(EpmpendingTurnover epmpendingTurnover) {
        LambdaQueryWrapper<EpmpendingTurnover> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(epmpendingTurnover.getDocumentNumber()),EpmpendingTurnover::getDocumentNumber,epmpendingTurnover.getDocumentNumber())
                // 必须是foc内部审批记录
                .eq(EpmpendingTurnover::getIsFoc,true)
                .orderByDesc(BaseEntity::getCreateTime);
        return epmpendingTurnoverMapper.selectList(wrapper);
    }

    /**
     * 查询EPM作业代办审批记录列表
     *
     * @param epmpendingTurnover EPM作业代办审批记录
     * @return EPM作业代办审批记录
     */
    @Slave
    @Override
    public List<EpmpendingTurnover> selectEpmpendingTurnoverListMy(EpmpendingTurnover epmpendingTurnover) {
        String currentUsrCode = focUserService.getCurrentUsrCode();
        LambdaQueryWrapper<EpmpendingTurnover> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getDocumentNumber()), EpmpendingTurnover::getDocumentNumber, epmpendingTurnover.getDocumentNumber())
                // 下面两个只会选择一个作为条件
                .in(EmptyUtil.isNotEmpty(epmpendingTurnover.getBussNodeList()),EpmpendingTurnover::getBussNodeName,epmpendingTurnover.getBussNodeList())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getBussNodeName()),EpmpendingTurnover::getBussNodeName,epmpendingTurnover.getBussNodeName())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getApprover()),EpmpendingTurnover::getApprover,epmpendingTurnover.getApprover())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getAuthorizer()),EpmpendingTurnover::getAuthorizer,epmpendingTurnover.getAuthorizer())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getApproveRes()),EpmpendingTurnover::getApproveRes,epmpendingTurnover.getApproveRes())
                .between(EmptyUtil.isNotEmpty(epmpendingTurnover.getTaskDate()), EpmpendingTurnover::getTaskDate,
                        epmpendingTurnover.getTaskDate()==null?null:DateUtil.beginOfDay(epmpendingTurnover.getTaskDate()),
                        epmpendingTurnover.getTaskDate()==null?null:DateUtil.endOfDay(epmpendingTurnover.getTaskDate()))
                .between(EmptyUtil.isNotEmpty(epmpendingTurnover.getApproveTimeStart()) && EmptyUtil.isNotEmpty(epmpendingTurnover.getApproveTimeEnd()),
                        EpmpendingTurnover::getApproveTime,
                        epmpendingTurnover.getApproveTimeStart(),
                        epmpendingTurnover.getApproveTimeEnd())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getSourceSystem()),EpmpendingTurnover::getSourceSystem,epmpendingTurnover.getSourceSystem())
                .eq(EpmpendingTurnover::getIsFoc,true)
                .eq(EpmpendingTurnover::getApprover, currentUsrCode)
                .in(EpmpendingTurnover::getBussNodeId, "1", "2", "3")
                // 我的审批记录页不展示单号以 IPA 开头的单据
                .apply("document_number NOT LIKE CONCAT('IPA', '%')")
                .orderByDesc(BaseEntity::getCreateTime);
        return epmpendingTurnoverMapper.selectList(wrapper);
    }

    /**
     * 新增EPM作业代办审批记录
     *
     * @param epmpendingTurnover EPM作业代办审批记录
     * @return 结果
     */
    @Override
    public int insertEpmpendingTurnover(EpmpendingTurnover epmpendingTurnover) {
        return epmpendingTurnoverMapper.insert(epmpendingTurnover);
    }

    /**
     * 修改EPM作业代办审批记录
     *
     * @param epmpendingTurnover EPM作业代办审批记录
     * @return 结果
     */
    @Override
    public int updateEpmpendingTurnover(EpmpendingTurnover epmpendingTurnover)
    {
        return epmpendingTurnoverMapper.updateById(epmpendingTurnover);
    }

    /**
     * 批量删除EPM作业代办审批记录
     *
     * @param ids 需要删除的EPM作业代办审批记录主键
     * @return 结果
     */
    @Override
    public int deleteEpmpendingTurnoverByIds(String[] ids)
    {
        return epmpendingTurnoverMapper.deleteBatchIds(Arrays.asList(ids));
    }

    /**
     * 删除EPM作业代办审批记录信息
     *
     * @param id EPM作业代办审批记录主键
     * @return 结果
     */
    @Override
    public int deleteEpmpendingTurnoverById(String id)
    {
        return epmpendingTurnoverMapper.deleteById(id);
    }

    /**
     * 导入EPM作业代办审批记录数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importEpmpendingTurnover(List<EpmpendingTurnover> dataList, boolean updateSupport, String operName)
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
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Slave
    @Override
    public List<EpmpendingTurnover> selectListByDocumentNumber(String documentNumber, Integer pushTimes, String isFromPool) throws Exception{
        // 从任务池进入，不用规则限制
        if ("1".equals(isFromPool)){
            return epmpendingTurnoverMapper.selectListPoolAll(documentNumber, pushTimes);
        }
        else {
            // 查找对应的epmpendingflow
            LambdaQueryWrapper<EpmpendingFlow> flowLambdaQueryWrapper = new LambdaQueryWrapper<>();
            flowLambdaQueryWrapper.eq(EpmpendingFlow::getDocumentNumber, documentNumber)
                    .eq(EpmpendingFlow::getPushTimes, pushTimes)
                    .orderByDesc(BaseEntity::getCreateTime)
                    .last("limit 1");
            EpmpendingFlow epmpendingFlow = epmpendingFlowService.getOne(flowLambdaQueryWrapper);
            if (epmpendingFlow == null) {
                throw new RuntimeException(String.format("该单据[%s,%s]在待办表中不存在", documentNumber, pushTimes));
            }
            String currentNodeId = epmpendingFlow.getCurrentNodeId();
            // 在一、二审节点，只能看epm的流转记录
            if ("1".equals(currentNodeId) || "2".equals(currentNodeId)) {
                LambdaQueryWrapper<EpmpendingTurnover> wrapper12 = new LambdaQueryWrapper<>();
                wrapper12.eq(EpmpendingTurnover::getDocumentNumber, documentNumber)
                        .eq(EpmpendingTurnover::getIsFoc, false)
                        .orderByAsc(EpmpendingTurnover::getApproveTime);
                List<EpmpendingTurnover> turnoverListEpm = epmpendingTurnoverMapper.selectList(wrapper12);
                return turnoverListEpm;
            }
            // 在退单节点，所有流转记录都可以看
            else {
                // 查询退单节点看到的turnover列表
                return epmpendingTurnoverMapper.selectListBack(documentNumber, pushTimes);
            }
        }
    }

    /**
     *
     * @param documentNumber 单据号
     * @param pushTimes 推送轮次
     * @param bussNodeName 节点名称
     * @param bussNodeDesc 岗位名称
     * @param authorizer 授权人
     * @param operator 原审批人
     * @param userCode 新审批人
     * @param approver 审批人
     * @param startTimeStr 单据打开时间(字符串)
     * @param taskDate 到达时间
     * @param approveTime 完成时间
     * @param createBy 创建者
     * @param updateBy 更新者
     * @param approveResult 审批结果
     * @param approveComment 审批意见
     * @param isFoc 是否foc
     * @param sourceSystem 来源系统
     * @param isAllowedInsert 是否允许插入
     * @return
     */
    @Override
    public boolean saveOrUpdateTurnoverNode(String epmpendingId, String documentNumber, Integer pushTimes, String bussNodeName, String bussNodeDesc, String bussNodeId,
                                            String authorizer, String operator, String userCode, String approver,String approverDesc,
                                            String startTimeStr, Date taskDate, Date approveTime, String createBy, String updateBy,
                                            String approveResult, String approveComment, Boolean isFoc, String sourceSystem,
                                            boolean isAllowedInsert)
    {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            // 查询该节点在turnover中是否存在 (documentNumber + pushTimes + bussNodeName)
            LambdaQueryWrapper<EpmpendingTurnover> turnoverLambdaQueryWrapper = new LambdaQueryWrapper<>();
            turnoverLambdaQueryWrapper.eq(EpmpendingTurnover::getDocumentNumber, documentNumber)
                    .eq(EpmpendingTurnover::getPushTimes, pushTimes)
                    .eq(EpmpendingTurnover::getBussNodeName, bussNodeName)
                    .orderByDesc(BaseEntity::getCreateTime)
                    .last("limit 1");
            EpmpendingTurnover rawTurnover = super.getOne(turnoverLambdaQueryWrapper);
            // 已存在，则修改
            if (ObjectUtil.isNotNull(rawTurnover)) {
                EpmpendingTurnover newTurnover = new EpmpendingTurnover();
                BeanUtil.copyProperties(rawTurnover, newTurnover);
                newTurnover.setId(rawTurnover.getId());
                // 存在的时候，不处理documentId
                if (StringUtils.isNotEmpty(bussNodeDesc)) {
                    newTurnover.setBussNodeDesc(bussNodeDesc);
                }
                if (StringUtils.isNotEmpty(bussNodeId)) {
                    newTurnover.setBussNodeId(bussNodeId);
                }
                if (StringUtils.isNotEmpty(authorizer)) {
                    newTurnover.setAuthorizer(authorizer);
                }
                if (StringUtils.isNotEmpty(operator)) {
                    newTurnover.setOperator(operator);
                }
                if (StringUtils.isNotEmpty(userCode)) {
                    newTurnover.setUserCode(userCode);
                }
                if (StringUtils.isNotEmpty(approver)) {
                    newTurnover.setApprover(approver);
                }
                if (StringUtils.isNotEmpty(approverDesc)) {
                    newTurnover.setApproverDesc(approverDesc);
                }
                // 首次打开时间
                if (StringUtils.isNotEmpty(startTimeStr) && !("-".equals(startTimeStr))) {
                    newTurnover.setStartTime(sdf.parse(startTimeStr));
                }
                if (ObjectUtil.isNotNull(taskDate)) {
                    newTurnover.setTaskDate(taskDate);
                }
                if (ObjectUtil.isNotNull(approveTime) && ObjectUtil.isNull(rawTurnover.getApproveTime())) {
                    newTurnover.setApproveTime(approveTime);
                }

                if (StringUtils.isNotEmpty(createBy)) {
                    newTurnover.setCreateBy(createBy);
                }
                if (StringUtils.isNotEmpty(updateBy)) {
                    newTurnover.setUpdateBy(updateBy);
                }
                if (StringUtils.isNotEmpty(approveResult)) {
                    newTurnover.setApproveRes(approveResult);
                }
                if (ObjectUtil.isNotNull(approveComment)) {
                    newTurnover.setApproveComment(approveComment);
                }
                if (ObjectUtil.isNotNull(isFoc)) {
                    newTurnover.setIsFoc(isFoc);
                }
                if (StringUtils.isNotEmpty(sourceSystem)) {
                    newTurnover.setSourceSystem(sourceSystem);
                }
                // 这里是按需update字段 可以使用updateById
                return super.updateById(newTurnover);
            }
            // 不存在
            else {
                // 不存在 且 允许插入
                if (isAllowedInsert) {
                    EpmpendingTurnover turnover = new EpmpendingTurnover();
                    // 不存在的时候，插入documentId
                    if (StringUtils.isNotEmpty(epmpendingId)) {
                        turnover.setEpmpendingId(epmpendingId);
                    }
                    if (StringUtils.isNotEmpty(documentNumber)) {
                        turnover.setDocumentNumber(documentNumber);
                    }
                    if (ObjectUtil.isNotNull(pushTimes)) {
                        turnover.setPushTimes(pushTimes);
                    }
                    if (StringUtils.isNotEmpty(bussNodeName)) {
                        turnover.setBussNodeName(bussNodeName);
                    }
                    if (StringUtils.isNotEmpty(bussNodeDesc)) {
                        turnover.setBussNodeDesc(bussNodeDesc);
                    }
                    if (StringUtils.isNotEmpty(bussNodeId)) {
                        turnover.setBussNodeId(bussNodeId);
                    }
                    if (StringUtils.isNotEmpty(authorizer)) {
                        turnover.setAuthorizer(authorizer);
                    }
                    if (StringUtils.isNotEmpty(operator)) {
                        turnover.setOperator(operator);
                    }
                    if (StringUtils.isNotEmpty(userCode)) {
                        turnover.setUserCode(userCode);
                    }
                    if (StringUtils.isNotEmpty(approver)) {
                        turnover.setApprover(approver);
                    }
                    if (StringUtils.isNotEmpty(approverDesc)) {
                        turnover.setApproverDesc(approverDesc);
                    }
                    // 首次打开时间
                    if (StringUtils.isNotEmpty(startTimeStr) && !("-".equals(startTimeStr))) {
                        turnover.setStartTime(sdf.parse(startTimeStr));
                    }
                    if (ObjectUtil.isNotNull(taskDate)) {
                        turnover.setTaskDate(taskDate);
                    }
                    if (ObjectUtil.isNotNull(approveTime)) {
                        turnover.setApproveTime(approveTime);
                    }
                    if (StringUtils.isNotEmpty(createBy)) {
                        turnover.setCreateBy(createBy);
                    }
                    if (StringUtils.isNotEmpty(updateBy)) {
                        turnover.setUpdateBy(updateBy);
                    }
                    if (StringUtils.isNotEmpty(approveResult)) {
                        turnover.setApproveRes(approveResult);
                    }
                    if (ObjectUtil.isNotNull(approveComment)) {
                        turnover.setApproveComment(approveComment);
                    }
                    if (ObjectUtil.isNotNull(isFoc)) {
                        turnover.setIsFoc(isFoc);
                    }
                    if (StringUtils.isNotEmpty(sourceSystem)) {
                        turnover.setSourceSystem(sourceSystem);
                    }
                    return super.save(turnover);
                }
                // 不存在 且 不允许插入：异常情况，抛出异常，中断进程
                else{
                    throw new RuntimeException("单据"+documentNumber+"不存在"+bussNodeName+"节点");
                }
            }
        }catch (Exception e) {
            log.error("更新流转记录节点出现异常，"+e+",请联系管理员");
            throw new RuntimeException("更新流转记录节点出现异常，"+e+",请联系管理员");
        }
    }


    @Slave
    @Override
    public List<EpmpendingTurnover> selectTurnoverListByDocumentNumber(String documentNumber) {
        LambdaQueryWrapper<EpmpendingTurnover> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EpmpendingTurnover::getDocumentNumber, documentNumber)
                .eq(EpmpendingTurnover::getIsFoc,true)
                .eq(EpmpendingTurnover::getIsDeleted, 0)
                .orderByDesc(EpmpendingTurnover::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public String findApproverByDocumentNumberAndBussNodeId(String documentNumber, String bussNodeId) {
        EpmpendingTurnover query = new EpmpendingTurnover();
        query.setDocumentNumber(documentNumber);
        query.setBussNodeId(bussNodeId);

        List<EpmpendingTurnover> list = selectEpmpendingTurnoverListOne(query);

        if (list == null || list.isEmpty()) {
            return null;
        }
        if (list.size() > 1) {
            throw new IllegalStateException("预期只有一条记录，但返回了 " + list.size() + " 条数据");
        }
        return list.get(0).getApprover();
    }

    @Slave
    @Override
    public List<EpmpendingTurnover> selectEpmpendingTurnoverListOne(EpmpendingTurnover epmpendingTurnover) {
        LambdaQueryWrapper<EpmpendingTurnover> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getDocumentNumber()), EpmpendingTurnover::getDocumentNumber, epmpendingTurnover.getDocumentNumber())
                .eq(EmptyUtil.isNotEmpty(epmpendingTurnover.getBussNodeId()), EpmpendingTurnover::getBussNodeId, epmpendingTurnover.getBussNodeId())
                // 必须是foc内部审批记录
                .eq(EpmpendingTurnover::getIsFoc, true)
                .eq(EpmpendingTurnover::getIsDeleted, 0)
                .last("LIMIT 1");
        return epmpendingTurnoverMapper.selectList(wrapper);
    }

    @Override
    public void UpdateApproveTime(String documentNumber, Integer pushTimes) {
        LambdaQueryWrapper<EpmpendingTurnover> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EpmpendingTurnover::getDocumentNumber, documentNumber)
                .eq(EpmpendingTurnover::getPushTimes, pushTimes)
                .eq(EpmpendingTurnover::getIsFoc, true)
                .eq(EpmpendingTurnover::getIsDeleted, 0)
                .between(EpmpendingTurnover::getBussNodeId, 0, 10)
                .orderByDesc(EpmpendingTurnover::getBussNodeId)
                .last("LIMIT 1");
        // 假设需要更新这条数据的审批时间，示例：
        EpmpendingTurnover turnover = new EpmpendingTurnover();
        turnover.setApproveTime(null);

        // 执行更新操作（根据实际业务需求调整）
        epmpendingTurnoverMapper.update(turnover, wrapper);
    }
}

package cn.wilmar.work.service.impl;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.work.domain.Flawpending;
import cn.wilmar.work.domain.dto.FlawpendingInputDTO;
import cn.wilmar.work.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import cn.wilmar.work.domain.FlawpendingInput;
import cn.wilmar.work.service.IFlawpendingInputService;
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
 * 瑕疵导入Service业务层处理
 * 
 * @author lujunda
 * @date 2025-05-28
 */
@Service
public class FlawpendingInputServiceImpl extends ServiceImpl<FlawpendingInputMapper, FlawpendingInput> implements IFlawpendingInputService {
    @Autowired
    private FlawpendingInputMapper flawpendingInputMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private EpmpendingMapper epmpendingMapper;

    @Autowired
    private EpmpendingFlowMapper epmpendingFlowMapper;

    @Autowired
    private EpmpendingTurnoverMapper epmpendingTurnoverMapper;

    @Autowired
    private FlawpendingMapper flawpendingMapper;

    private static final Logger log = LoggerFactory.getLogger(FlawpendingInputServiceImpl.class);

    /**
     * 根据id查询
     *
     * @param id 瑕疵导入主键
     * @return 瑕疵导入
     */
    @Slave
    @Override
    public FlawpendingInput selectFlawpendingInputById(String id) {
        LambdaQueryWrapper<FlawpendingInput> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlawpendingInput::getId, id)
                .orderByDesc(FlawpendingInput::getCreateTime)
                .last("limit 1");
        return flawpendingInputMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     *
     * @param flawpendingInput 瑕疵导入
     * @return 瑕疵导入
     */
    @Slave
    @Override
    public List<FlawpendingInput> selectFlawpendingInputList(FlawpendingInput flawpendingInput) {
        return flawpendingInputMapper.selectFlawpendingInputList(flawpendingInput);
    }

    /**
     * 查询列表
     *
     * @param flawpendingInput 瑕疵导出
     * @return 瑕疵导入
     */
    @Slave
    @Override
    public List<FlawpendingInput> selectFlawpendingInputListEx(FlawpendingInput flawpendingInput) {
        return flawpendingInputMapper.selectFlawpendingInputListEx(flawpendingInput);
    }

    /**
     * 新增
     *
     * @param flawpendingInput 瑕疵导入
     * @return 结果
     */
    @Override
    public boolean insertFlawpendingInput(FlawpendingInput flawpendingInput) {
        flawpendingInput.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingInput);
    }

    /**
     * 修改
     *
     * @param flawpendingInput 瑕疵导入
     * @return 结果
     */
    @Override
    public boolean updateFlawpendingInput(FlawpendingInput flawpendingInput) {
        flawpendingInput.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingInput);
    }

    /**
     * 批量删除
     *
     * @param ids 需要删除的瑕疵导入主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingInputByIds(String[] ids) {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     *
     * @param id 瑕疵导入主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingInputById(String id) {
        return super.removeById(id);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName      操作用户
     * @return 结果
     */
    @Override
    @Transactional
    public String importFlawpendingInput(List<FlawpendingInput> dataList, boolean updateSupport, String operName) {
        if (StringUtils.isNull(dataList) || dataList.isEmpty()|| CollUtil.size(dataList) <= 2) {
            throw new ServiceException("导入数据不能为空！");
        }
        //去除两行示例行
        dataList.removeFirst();
        dataList.removeFirst();
        //mp批量插入，使用事务
        try {
            // 用于存储处理后的对象
            List<FlawpendingInput> processedList = new ArrayList<>();
            // 节点映射关系
            Map<String, String> nodeMapping = new HashMap<>();
            nodeMapping.put("一审", "1");
            nodeMapping.put("二审", "2");
            nodeMapping.put("退单", "3");
            // 用于跟踪已处理的单据号
            Set<String> documentNumbers = new HashSet<>();
            // 逐行处理数据
            for (int i = 0; i < dataList.size(); i++) {
                FlawpendingInput input = dataList.get(i);
                input.setCreateBy(operName);

                Date estFinishDate=input.getEstFinishDate();
                if (estFinishDate != null) {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(estFinishDate);
                    calendar.set(Calendar.HOUR_OF_DAY, 23);
                    calendar.set(Calendar.MINUTE, 59);
                    calendar.set(Calendar.SECOND, 59);
                    Date adjustedDate = calendar.getTime();
                    input.setEstFinishDate(adjustedDate);
                }

                Date approveTime =input.getApproveTime();
                Calendar calendarAp = Calendar.getInstance();
                calendarAp.setTime(approveTime);
                calendarAp.set(Calendar.HOUR_OF_DAY, 23);
                calendarAp.set(Calendar.MINUTE, 59);
                calendarAp.set(Calendar.SECOND, 59);
                Date Approve = calendarAp.getTime();
                input.setApproveTime(Approve);

                // 校验业务单据号
                if (StringUtils.isBlank(input.getDocumentNumber())) {
                    throw new IllegalArgumentException("业务单据号不能为空");
                }

                // 校验瑕疵轮次
                if (StringUtils.isBlank(input.getFlawPushTimes())) {
                    throw new IllegalArgumentException("瑕疵轮次不能为空");
                }

                // 检查重复单据号
                if (documentNumbers.contains(input.getDocumentNumber())) {
                    throw new IllegalArgumentException("发现重复的业务单据号[" + input.getDocumentNumber() + "]");
                }
                documentNumbers.add(input.getDocumentNumber());
                //检测数据库是否有相同单据号
                int result =flawpendingInputMapper.checkDocumentNumber(input.getDocumentNumber());
                if(result>0){
                    throw new RuntimeException("已保存的业务单据号，禁止导入");
                }

                //校验循环名称循环明细
                int resultName =flawpendingInputMapper.checkName(input.getLoopName());
                if(resultName<1){
                    throw new RuntimeException("循环名称有误");
                }
                int resultDetail =flawpendingInputMapper.checkDetail(input.getLoopDetail());
                if(resultDetail<1){
                    throw new RuntimeException("循环明细有误");
                }
                // 校验当前节点
                String rawNode = input.getCurrentNodeId();
                if (StringUtils.isBlank(rawNode)) {
                    rawNode = "一审;二审;退单";
                }
                // 解析节点并转换
                String[] nodes = rawNode.split(";");
                Set<String> validNodeCodes = new HashSet<>();
                for (String node : nodes) {
                    String trimmedNode = node.trim();
                    if (!nodeMapping.containsKey(trimmedNode)) {
                        throw new IllegalArgumentException("瑕疵责任节点不符合填写规范");
                    }
                    validNodeCodes.add(nodeMapping.get(trimmedNode));
                }
                // 处理lossAmount字段，将空字符串转换为null
                if (StringUtils.isBlank(input.getLossAmount())) {
                    input.setLossAmount(null);
                }
                // 为每个有效节点创建新对象
                for (String code : validNodeCodes) {
                    FlawpendingInput copy = new FlawpendingInput();
                    BeanUtils.copyProperties(input, copy);
                    copy.setCurrentNodeId(code);
                    processedList.add(copy);
                }
            }
            // 批量插入处理后的数据
            if (!processedList.isEmpty()) {
                flawpendingInputMapper.batchInsert(processedList);
            }
            return "Excel导入成功!";
        } catch (Exception e) {
            log.error("问题",e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            String errorMsg=e.getMessage();
            return "excel导入失败！异常信息："+errorMsg;
        }
    }

    @Override
    public int countByDocumentNumbers(List<String> excelDocNumbers) {
        return flawpendingInputMapper.countByDocumentNumbers(excelDocNumbers);
    }

    @Transactional
    @Override
    public boolean submitFlaw(List<FlawpendingInput> list) {
        if (list == null || list.isEmpty()) {
            return false;
        }

        String currentUserCode = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode();
        for (FlawpendingInput input : list) {
            // 1. 根据 id 查询 document_number 和 current_node_id
            FlawpendingInput dbRecord = flawpendingInputMapper.selectById(input.getId());
            if (dbRecord == null) {
                log.warn("未找到 ID 为 {} 的记录", input.getId());
                continue;
            }

            String documentNumber = dbRecord.getDocumentNumber();
            String currentNodeId = dbRecord.getCurrentNodeId();

            // 2. 调用存储过程 CALL getDocument_XC_commit(document_number, current_node_id)
            try {
                flawpendingInputMapper.callGetDocumentXCCommit(documentNumber, currentUserCode, currentNodeId);
            } catch (Exception e) {
                log.error("调用存储过程 getDocument_XC_commit 失败: {}, {}", documentNumber, currentNodeId, e);
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return false;
            }
        }

        return true;
    }

    @Transactional
    @Override
    public int batchUpdateFlawpendingInputsFromDTO(List<FlawpendingInputDTO> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) {
            return 0;
        }

        log.info("开始批量更新瑕疵数据{}", dtoList);
        int count = 0;

        for (FlawpendingInputDTO dto : dtoList) {
            List<String> currentNodeIds = new ArrayList<>();
            List<String> idsFromDto = dto.getCurrentNodeId();

            if (idsFromDto == null || idsFromDto.isEmpty()) {
                continue;
            }

            currentNodeIds.addAll(idsFromDto);

            String documentNumber = dto.getDocumentNumber();
            if (StringUtils.isBlank(documentNumber)) {
                log.warn("document_number 为空，跳过该条数据");
                continue;
            }

            //判断单据号是否修改
            FlawpendingInput flawpendingInput  = flawpendingInputMapper.selectFlawpendingInputById(dto.getId());
            String OldNum =flawpendingInput.getDocumentNumber();
            String NewNum =dto.getDocumentNumber();
            if (OldNum != null && OldNum.equals(NewNum))
            {
                //先判断一下是否有节点删除
                List<String> oldcurrentNodeList = flawpendingInputMapper.getNode(dto.getDocumentNumber());
                //减少的
                List<String> removed = new ArrayList<>(oldcurrentNodeList);
                removed.removeAll(currentNodeIds);
                //其他的
                List<String> retained = new ArrayList<>(oldcurrentNodeList);
                retained.retainAll(currentNodeIds);
                List<String> added = new ArrayList<>(currentNodeIds);
                added.removeAll(oldcurrentNodeList);
                List<String> allUpdatedNodes = new ArrayList<>(retained);
                allUpdatedNodes.addAll(added);
                //处理一下被删除的
                for (String nodeId :removed){
                    String username =SecurityContextHolder.getUserName();
                    flawpendingInputMapper.deleteFlawpendingInputDo(NewNum,nodeId,username);
                }
                //处理一下没被删除的
                for (String nodeId : allUpdatedNodes) {
                    FlawpendingInput newItem = new FlawpendingInput();
                    //拷贝数据
                    BeanUtils.copyProperties(dto,newItem);
                    newItem.setCurrentNodeId(nodeId);
                    LambdaQueryWrapper<FlawpendingInput> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.eq(FlawpendingInput::getDocumentNumber, documentNumber)
                            .eq(FlawpendingInput::getCurrentNodeId, nodeId)
                            .eq(FlawpendingInput::getIsDeleted, 0);

                    FlawpendingInput existing = getOne(queryWrapper);
                    if (existing != null) {
                        newItem.setId(existing.getId());
                        boolean updated = updateById(newItem);
                        if (updated) {
                            count++;
                        }
                    } else {
                        newItem.setId(null);
                        boolean inserted = save(newItem);
                        if (inserted) {
                            count++;
                        }
                    }
                    try {
                        flawpendingInputMapper.callGetDocumentXC(newItem.getDocumentNumber(), nodeId,newItem.getFlawPushTimes());
                    } catch (Exception e) {
                        if (!(e instanceof EmptyResultDataAccessException)) {
                            log.error("调用存储过程 getDocument_XC_save 失败: {}, {}", newItem.getDocumentNumber(), nodeId, e);
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                            throw e;
                        }
                    }
                }
            }
            else
            {
                flawpendingInputMapper.deleteFlawpendingInputByDo(OldNum);
                for (String nodeId : currentNodeIds) {
                    FlawpendingInput newItem = new FlawpendingInput();
                    //拷贝数据
                    BeanUtils.copyProperties(dto,newItem);
                    newItem.setCurrentNodeId(nodeId);
                    newItem.setId(null);
                    boolean inserted = save(newItem);
                    if (inserted) {
                        count++;
                    }
                    try {
                        flawpendingInputMapper.callGetDocumentXC(newItem.getDocumentNumber(), nodeId,newItem.getFlawPushTimes());
                    } catch (Exception e) {
                        if (!(e instanceof EmptyResultDataAccessException)) {
                            log.error("调用存储过程 getDocument_XC_save 失败: {}, {}", newItem.getDocumentNumber(), nodeId, e);
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                            throw e;
                        }
                    }
                }
            }
        }

        return count;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeByDocumentNumbers(List<String> documentNumbers) {
        // 构建查询条件
        LambdaQueryWrapper<FlawpendingInput> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(FlawpendingInput::getDocumentNumber, documentNumbers);
        return remove(wrapper);
    }

    @Override
    public void validateFlawpendingInputData(List<FlawpendingInput> dataList) {
        for (FlawpendingInput data : dataList) {
            String documentNumber = data.getDocumentNumber();
            String documentNumberPush = data.getCurrentNodeId();
// 使用复用的Mapper方法进行查询
            LambdaQueryWrapper<cn.wilmar.work.domain.Epmpending> epmpendingWrapper = new LambdaQueryWrapper<>();
            epmpendingWrapper.eq(cn.wilmar.work.domain.Epmpending::getDocumentNumber, documentNumber)
                    .eq(cn.wilmar.work.domain.Epmpending::getIsDeleted, "0");
            Long y = epmpendingMapper.selectCount(epmpendingWrapper);

            LambdaQueryWrapper<cn.wilmar.work.domain.EpmpendingFlow> flowWrapper = new LambdaQueryWrapper<>();
            flowWrapper.eq(cn.wilmar.work.domain.EpmpendingFlow::getDocumentNumber, documentNumber)
                    .eq(cn.wilmar.work.domain.EpmpendingFlow::getIsDeleted, "0");
            Long x = epmpendingFlowMapper.selectCount(flowWrapper);

            LambdaQueryWrapper<cn.wilmar.work.domain.EpmpendingFlow> flowWithBillFlagWrapper = new LambdaQueryWrapper<>();
            flowWithBillFlagWrapper.eq(cn.wilmar.work.domain.EpmpendingFlow::getDocumentNumber, documentNumber)
                    .eq(cn.wilmar.work.domain.EpmpendingFlow::getBillFlag, 9)
                    .eq(cn.wilmar.work.domain.EpmpendingFlow::getIsDeleted, "0");
            Long z = epmpendingFlowMapper.selectCount(flowWithBillFlagWrapper);

            LambdaQueryWrapper<cn.wilmar.work.domain.EpmpendingTurnover> turnoverWrapper = new LambdaQueryWrapper<>();
            turnoverWrapper.eq(cn.wilmar.work.domain.EpmpendingTurnover::getDocumentNumber, documentNumber)
                    .eq(cn.wilmar.work.domain.EpmpendingTurnover::getBussNodeId, documentNumberPush)
                    .eq(cn.wilmar.work.domain.EpmpendingTurnover::getIsDeleted, "0");
            Long w = epmpendingTurnoverMapper.selectCount(turnoverWrapper);

            String message;

            if (y == 0) {
                message = "业务单据号不存在";
                throw new ServiceException(documentNumber + ": " + message);
            } else if (y > 0 && z == 0) {
                message = "业务单据号未审批完成";
                throw new ServiceException(documentNumber + ": " + message);
            } else if (y > 0 && z > 0 && w == 0) {
                message = "业务单据节点错误";
                throw new ServiceException(documentNumber + ": " + message);
            }
            // 如果验证通过，不抛出异常，继续处理下一条记录
        }
    }

    @Override
    public boolean checkFinishedFlaw(String documentNumber, String currentNodeId, String flawPushTimes) {
        LambdaQueryWrapper<Flawpending> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Flawpending::getDocumentNumber, documentNumber)
                .eq(Flawpending::getCurrentNodeId, currentNodeId)
                .eq(Flawpending::getFlawPushTimes, flawPushTimes)
                .eq(Flawpending::getIsDeleted, "0");

        // 先查询是否有未删除的记录
        List<Flawpending> flawpendingList = flawpendingMapper.selectList(queryWrapper);

        // 如果有未删除的记录，再判断是否满足特定状态
        if (!flawpendingList.isEmpty()) {
            // 检查是否所有记录都满足特定状态条件（getIsXcFlag="0" AND getBillFlag="9"）
            boolean allMatchingStatus = flawpendingList.stream()
                    .allMatch(flaw -> "0".equals(flaw.getIsXcFlag()) && "9".equals(flaw.getBillFlag()));

            // 如果不是所有记录都满足特定状态条件，则抛出异常
            if (!allMatchingStatus) {
                Flawpending flaw = flawpendingList.get(0);
                String nodeName = flaw.getCurrentNodeName() != null ? flaw.getCurrentNodeName() : flaw.getCurrentNodeId();
                throw new ServiceException(documentNumber + "的" + nodeName + "节点已存在对应瑕疵");
            }
        }

        // 原有逻辑：检查是否存在满足所有条件的记录
        LambdaQueryWrapper<Flawpending> originalQueryWrapper = new LambdaQueryWrapper<>();
        originalQueryWrapper.eq(Flawpending::getDocumentNumber, documentNumber)
                .eq(Flawpending::getCurrentNodeId, currentNodeId)
                .eq(Flawpending::getFlawPushTimes, flawPushTimes)
                .eq(Flawpending::getIsXcFlag, "0")
                .eq(Flawpending::getBillFlag, "9")
                .eq(Flawpending::getIsDeleted, "0");

        return flawpendingMapper.selectCount(originalQueryWrapper) > 0;
    }

    @Transactional
    @Override
    public boolean submitFlawNew(List<FlawpendingInput> list) {
        if (list == null || list.isEmpty()) {
            return false;
        }

        String currentUserCode = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode();
        for (FlawpendingInput input : list) {
            // 1. 根据 id 查询 document_number 和 current_node_id
            FlawpendingInput dbRecord = flawpendingInputMapper.selectById(input.getId());
            if (dbRecord == null) {
                log.warn("未找到 ID 为 {} 的记录", input.getId());
                continue;
            }

            String documentNumber = dbRecord.getDocumentNumber();
            String currentNodeId = dbRecord.getCurrentNodeId();
            String flawPushTimes = dbRecord.getFlawPushTimes();
            // 添加非空校验
            if (StringUtils.isBlank(flawPushTimes)) {
                throw new ServiceException("flawPushTimes 参数不能为空");
            }

            // 2. 调用存储过程 CALL getDocument_XC_commit_Cschma(document_number, current_node_id)
            try {
                flawpendingInputMapper.callGetDocumentXCCommitCschma(documentNumber, currentUserCode, currentNodeId, flawPushTimes);
            } catch (Exception e) {
                log.error("调用存储过程 getDocument_XC_commit_Cschma 失败: {}, {}", documentNumber, currentNodeId, e);
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return false;
            }
        }

        return true;
    }
}

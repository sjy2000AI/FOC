package cn.wilmar.work.service.impl;

import java.util.List;

import cn.wilmar.work.domain.Flawpending;
import cn.wilmar.work.service.IFlawpendingService;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.SpringUtils;
import org.apache.tomcat.jni.Proc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.ProcessExceptionPendingMapper;
import cn.wilmar.work.domain.ProcessExceptionPending;
import cn.wilmar.work.service.IProcessExceptionPendingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 流程异常待办Service业务层处理
 * 
 * @author shijunyi
 * @date 2025-07-07
 */
@Service
public class ProcessExceptionPendingServiceImpl extends ServiceImpl<ProcessExceptionPendingMapper, ProcessExceptionPending> implements IProcessExceptionPendingService
{
    @Autowired
    private ProcessExceptionPendingMapper processExceptionPendingMapper;

    private static final Logger log = LoggerFactory.getLogger(ProcessExceptionPendingServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 流程异常待办主键
     * @return 流程异常待办
     */
    @Slave
    @Override
    public ProcessExceptionPending selectProcessExceptionPendingById(String id) {
        LambdaQueryWrapper<ProcessExceptionPending> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcessExceptionPending::getId, id)
            .orderByDesc(ProcessExceptionPending::getCreateTime)
            .last("limit 1");
        return processExceptionPendingMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param processExceptionPending 流程异常待办
     * @return 流程异常待办
     */
    @Slave
    @Override
    public List<ProcessExceptionPending> selectProcessExceptionPendingList(ProcessExceptionPending processExceptionPending) {
        return processExceptionPendingMapper.selectProcessExceptionPendingList(processExceptionPending);
    }

    /**
     * 新增
     * 
     * @param processExceptionPending 流程异常待办
     * @return 结果
     */
    @Override
    public boolean insertProcessExceptionPending(ProcessExceptionPending processExceptionPending) {
        processExceptionPending.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(processExceptionPending);
    }

    /**
     * 修改
     * 
     * @param processExceptionPending 流程异常待办
     * @return 结果
     */
    @Override
    public boolean updateProcessExceptionPending(ProcessExceptionPending processExceptionPending)
    {
        processExceptionPending.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(processExceptionPending);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的流程异常待办主键
     * @return 结果
     */
    @Override
    public boolean deleteProcessExceptionPendingByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 流程异常待办主键
     * @return 结果
     */
    @Override
    public boolean deleteProcessExceptionPendingById(String id)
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
    public String importProcessExceptionPending(List<ProcessExceptionPending> dataList, boolean updateSupport, String operName)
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
    public boolean saveEpmStatus(String documentNumber) {
        log.info("### 进入方法："+"修改单据状态["+documentNumber+"]");
        if(StringUtils.isEmpty(documentNumber)){
            return false;
        }
        try{
            boolean flag= changeProcessStatus(documentNumber);
            if (flag) {
                log.info("流程异常待办状态修改成功，documentNumber: {}", documentNumber);
                return true;
            }
            //状态更改回传失败，抛出异常
            throw new RuntimeException(String.format("流程异常待办状态修改失败，可能原因：数据不存在或更新未生效，documentNumber: %s", documentNumber));
        }catch (Exception e){
            log.error(e.getMessage());
            return false;
        }
    }

    public boolean changeProcessStatus(String documentNumber){
        LambdaQueryWrapper<ProcessExceptionPending> queryWrapper =new LambdaQueryWrapper<>();
        queryWrapper
                .eq(ProcessExceptionPending::getDocumentNumber, documentNumber)
                .eq(ProcessExceptionPending::getIsDeleted, 0)
                .eq(ProcessExceptionPending::getBillFlag,"1");
        ProcessExceptionPending processExceptionPending=processExceptionPendingMapper.selectOne(queryWrapper);
        if (processExceptionPending == null || (processExceptionPending.getBillFlag() != null && "9".equals(processExceptionPending.getBillFlag()))) {
            log.info("没有需要更新的值，或标记为已处理");
            return false;
        }else{
            processExceptionPending.setBillFlag("9");
            int result = processExceptionPendingMapper.updateById(processExceptionPending);
            if (result > 0) {
                log.info("成功更新流程异常待办记录，documentNumber: {}", documentNumber);
                return true;
            } else {
                log.warn("更新流程异常记录失败，documentNumber: {}", documentNumber);
                return false;
            }
        }
    }

    @Override
    public boolean isDocumentExists(String documentNumber) {
        LambdaQueryWrapper<ProcessExceptionPending> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcessExceptionPending::getDocumentNumber,documentNumber)
                .eq(ProcessExceptionPending::getIsDeleted,0);
        // 1. 查询是否存在重复的未删除单据
        List<ProcessExceptionPending> oldPendingList = processExceptionPendingMapper.selectList(wrapper);
        if (oldPendingList == null || oldPendingList.isEmpty()) {
            return false;
        }

        // 2. 存在重复单据：将所有旧单的BillFlag置为3（作废）
        for (ProcessExceptionPending oldPending : oldPendingList) {
            oldPending.setBillFlag("3");
            processExceptionPendingMapper.updateById(oldPending);
        }
        return true;
    }

    @Override
    public void handleTransDocument(String documentNumber, String targetUserCode) {
        LambdaQueryWrapper<ProcessExceptionPending> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcessExceptionPending::getDocumentNumber,documentNumber)
                .eq(ProcessExceptionPending::getIsDeleted,0);

        // 1. 查询是否存在重复的未删除单据
        List<ProcessExceptionPending> processExceptionPendings = processExceptionPendingMapper.selectList(wrapper);
        if (processExceptionPendings == null || processExceptionPendings.isEmpty()) {
            log.error("转单失败：未查询到单据号【{}】对应的未删除记录，无法执行转单操作", documentNumber);
            return;
        }

        for (ProcessExceptionPending oldPending : processExceptionPendings) {
            oldPending.setOwnerId(targetUserCode);
            processExceptionPendingMapper.updateById(oldPending);
        }
    }
}

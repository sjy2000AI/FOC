package cn.wilmar.work.service;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.ProcessExceptionPending;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 流程异常待办Service接口
 * 
 * @author shijunyi
 * @date 2025-07-07
 */
public interface IProcessExceptionPendingService extends IService<ProcessExceptionPending>
{
    /**
     * 查询
     * 
     * @param id 流程异常待办主键
     * @return 流程异常待办
     */
    public ProcessExceptionPending selectProcessExceptionPendingById(String id);

    /**
     * 查询列表
     * 
     * @param processExceptionPending 流程异常待办
     * @return 流程异常待办集合
     */
    public List<ProcessExceptionPending> selectProcessExceptionPendingList(ProcessExceptionPending processExceptionPending);

    /**
     * 新增
     * 
     * @param processExceptionPending 流程异常待办
     * @return 结果
     */
    public boolean insertProcessExceptionPending(ProcessExceptionPending processExceptionPending);

    /**
     * 修改
     * 
     * @param processExceptionPending 流程异常待办
     * @return 结果
     */
    public boolean updateProcessExceptionPending(ProcessExceptionPending processExceptionPending);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的流程异常待办主键集合
     * @return 结果
     */
    public boolean deleteProcessExceptionPendingByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 流程异常待办主键
     * @return 结果
     */
    public boolean deleteProcessExceptionPendingById(String id);

    /**
     * 导入
     *
     */
    public String importProcessExceptionPending(List<ProcessExceptionPending> dataList, boolean updateSupport, String operName);

    boolean saveEpmStatus(String documentNumber);

    boolean isDocumentExists(String documentNumber);


    void handleTransDocument(String documentNumber, String targetUserCode);
}

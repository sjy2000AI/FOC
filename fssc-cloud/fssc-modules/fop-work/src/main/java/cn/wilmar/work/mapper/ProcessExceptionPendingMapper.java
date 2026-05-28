package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.ProcessExceptionPending;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 流程异常待办Mapper接口
 * 
 * @author shijunyi
 * @date 2025-07-07
 */
public interface ProcessExceptionPendingMapper extends BaseMapper<ProcessExceptionPending>
{
    /**
     * 查询流程异常待办
     * 
     * @param id 流程异常待办主键
     * @return 流程异常待办
     */
    public ProcessExceptionPending selectProcessExceptionPendingById(String id);

    /**
     * 查询流程异常待办列表
     * 
     * @param processExceptionPending 流程异常待办
     * @return 流程异常待办集合
     */
    public List<ProcessExceptionPending> selectProcessExceptionPendingList(ProcessExceptionPending processExceptionPending);

    /**
     * 新增流程异常待办
     * 
     * @param processExceptionPending 流程异常待办
     * @return 结果
     */
    public int insertProcessExceptionPending(ProcessExceptionPending processExceptionPending);

    /**
     * 修改流程异常待办
     * 
     * @param processExceptionPending 流程异常待办
     * @return 结果
     */
    public int updateProcessExceptionPending(ProcessExceptionPending processExceptionPending);

    /**
     * 删除流程异常待办
     * 
     * @param id 流程异常待办主键
     * @return 结果
     */
    public int deleteProcessExceptionPendingById(String id);

    /**
     * 批量删除流程异常待办
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteProcessExceptionPendingByIds(String[] ids);
}

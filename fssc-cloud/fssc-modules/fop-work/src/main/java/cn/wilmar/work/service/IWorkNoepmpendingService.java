package cn.wilmar.work.service;

import cn.wilmar.work.domain.WorkNoepmpending;

import java.util.List;

/**
 * 非作业代办Service接口
 * 
 * @author KongJie
 * @date 2023-09-12
 */
public interface IWorkNoepmpendingService 
{
    /**
     * 查询非作业代办
     * 
     * @param id 非作业代办主键
     * @return 非作业代办
     */
    public WorkNoepmpending selectWorkNoepmpendingById(Long id);

    /**
     * 查询非作业代办列表
     * 
     * @param workNoepmpending 非作业代办
     * @return 非作业代办集合
     */
    public List<WorkNoepmpending> selectWorkNoepmpendingList(WorkNoepmpending workNoepmpending);

    /**
     * 新增非作业代办
     * 
     * @param workNoepmpending 非作业代办
     * @return 结果
     */
    public int insertWorkNoepmpending(WorkNoepmpending workNoepmpending);

    /**
     * 修改非作业代办
     * 
     * @param workNoepmpending 非作业代办
     * @return 结果
     */
    public int updateWorkNoepmpending(WorkNoepmpending workNoepmpending);

    /**
     * 批量删除非作业代办
     * 
     * @param ids 需要删除的非作业代办主键集合
     * @return 结果
     */
    public int deleteWorkNoepmpendingByIds(Long[] ids);

    /**
     * 删除非作业代办信息
     * 
     * @param id 非作业代办主键
     * @return 结果
     */
    public int deleteWorkNoepmpendingById(Long id);
}

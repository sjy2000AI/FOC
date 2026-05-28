package cn.wilmar.work.service;

import cn.wilmar.work.domain.WorkNpending;

import java.util.List;

/**
 * 其他作业代办Service接口
 * 
 * @author KongJie
 * @date 2023-09-11
 */
public interface IWorkNpendingService 
{
    /**
     * 查询其他作业代办
     * 
     * @param id 其他作业代办主键
     * @return 其他作业代办
     */
    public WorkNpending selectWorkNpendingById(Long id);

    /**
     * 查询其他作业代办列表
     * 
     * @param workNpending 其他作业代办
     * @return 其他作业代办集合
     */
    public List<WorkNpending> selectWorkNpendingList(WorkNpending workNpending);

    /**
     * 新增其他作业代办
     * 
     * @param workNpending 其他作业代办
     * @return 结果
     */
    public int insertWorkNpending(WorkNpending workNpending);

    /**
     * 修改其他作业代办
     * 
     * @param workNpending 其他作业代办
     * @return 结果
     */
    public int updateWorkNpending(WorkNpending workNpending);

    /**
     * 批量删除其他作业代办
     * 
     * @param ids 需要删除的其他作业代办主键集合
     * @return 结果
     */
    public int deleteWorkNpendingByIds(Long[] ids);

    /**
     * 删除其他作业代办信息
     * 
     * @param id 其他作业代办主键
     * @return 结果
     */
    public int deleteWorkNpendingById(Long id);

}

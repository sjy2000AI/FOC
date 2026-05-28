package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.WorkNpending;

import java.util.List;

/**
 * 其他作业代办Mapper接口
 * 
 * @author KongJie
 * @date 2023-09-11
 */
public interface WorkNpendingMapper 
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
     * 删除其他作业代办
     * 
     * @param id 其他作业代办主键
     * @return 结果
     */
    public int deleteWorkNpendingById(Long id);

    /**
     * 批量删除其他作业代办
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWorkNpendingByIds(Long[] ids);
}

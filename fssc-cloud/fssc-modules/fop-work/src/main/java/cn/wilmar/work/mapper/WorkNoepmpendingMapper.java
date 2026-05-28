package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.WorkNoepmpending;

import java.util.List;

/**
 * 非作业代办Mapper接口
 * 
 * @author KongJie
 * @date 2023-09-12
 */
public interface WorkNoepmpendingMapper 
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
     * 删除非作业代办
     * 
     * @param id 非作业代办主键
     * @return 结果
     */
    public int deleteWorkNoepmpendingById(Long id);

    /**
     * 批量删除非作业代办
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWorkNoepmpendingByIds(Long[] ids);
}

package cn.wilmar.work.service.impl;

import cn.wilmar.work.mapper.WorkNoepmpendingMapper;
import com.ruoyi.common.core.utils.DateUtils;
import cn.wilmar.work.domain.WorkNoepmpending;
import cn.wilmar.work.service.IWorkNoepmpendingService;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 非作业代办Service业务层处理
 * 
 * @author KongJie
 * @date 2023-09-12
 */
@Service
public class WorkNoepmpendingServiceImpl implements IWorkNoepmpendingService 
{
    @Autowired
    private WorkNoepmpendingMapper workNoepmpendingMapper;

    /**
     * 查询非作业代办
     * 
     * @param id 非作业代办主键
     * @return 非作业代办
     */
    @Slave
    @Override
    public WorkNoepmpending selectWorkNoepmpendingById(Long id)
    {
        return workNoepmpendingMapper.selectWorkNoepmpendingById(id);
    }

    /**
     * 查询非作业代办列表
     * 
     * @param workNoepmpending 非作业代办
     * @return 非作业代办
     */
    @Slave
    @Override
    public List<WorkNoepmpending> selectWorkNoepmpendingList(WorkNoepmpending workNoepmpending)
    {
        return workNoepmpendingMapper.selectWorkNoepmpendingList(workNoepmpending);
    }

    /**
     * 新增非作业代办
     * 
     * @param workNoepmpending 非作业代办
     * @return 结果
     */
    @Override
    public int insertWorkNoepmpending(WorkNoepmpending workNoepmpending)
    {
        workNoepmpending.setCreateTime(DateUtils.getNowDate());
        return workNoepmpendingMapper.insertWorkNoepmpending(workNoepmpending);
    }

    /**
     * 修改非作业代办
     * 
     * @param workNoepmpending 非作业代办
     * @return 结果
     */
    @Override
    public int updateWorkNoepmpending(WorkNoepmpending workNoepmpending)
    {
        workNoepmpending.setUpdateTime(DateUtils.getNowDate());
        return workNoepmpendingMapper.updateWorkNoepmpending(workNoepmpending);
    }

    /**
     * 批量删除非作业代办
     * 
     * @param ids 需要删除的非作业代办主键
     * @return 结果
     */
    @Override
    public int deleteWorkNoepmpendingByIds(Long[] ids)
    {
        return workNoepmpendingMapper.deleteWorkNoepmpendingByIds(ids);
    }

    /**
     * 删除非作业代办信息
     * 
     * @param id 非作业代办主键
     * @return 结果
     */
    @Override
    public int deleteWorkNoepmpendingById(Long id)
    {
        return workNoepmpendingMapper.deleteWorkNoepmpendingById(id);
    }
}

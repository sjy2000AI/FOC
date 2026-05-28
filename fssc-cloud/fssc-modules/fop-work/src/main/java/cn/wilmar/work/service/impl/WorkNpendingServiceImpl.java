package cn.wilmar.work.service.impl;

import cn.wilmar.work.mapper.WorkNpendingMapper;
import com.ruoyi.common.core.utils.DateUtils;
import cn.wilmar.work.domain.WorkNpending;
import cn.wilmar.work.service.IWorkNpendingService;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 其他作业代办Service业务层处理
 * 
 * @author KongJie
 * @date 2023-09-11
 */
@Service
public class WorkNpendingServiceImpl implements IWorkNpendingService 
{
    @Autowired
    private WorkNpendingMapper workNpendingMapper;

    /**
     * 查询其他作业代办
     * 
     * @param id 其他作业代办主键
     * @return 其他作业代办
     */
    @Slave
    @Override
    public WorkNpending selectWorkNpendingById(Long id)
    {
        return workNpendingMapper.selectWorkNpendingById(id);
    }

    /**
     * 查询其他作业代办列表
     * 
     * @param workNpending 其他作业代办
     * @return 其他作业代办
     */
    @Slave
    @Override
    public List<WorkNpending> selectWorkNpendingList(WorkNpending workNpending)
    {
        return workNpendingMapper.selectWorkNpendingList(workNpending);
    }

    /**
     * 新增其他作业代办
     * 
     * @param workNpending 其他作业代办
     * @return 结果
     */
    @Override
    public int insertWorkNpending(WorkNpending workNpending)
    {
        workNpending.setCreateTime(DateUtils.getNowDate());
        return workNpendingMapper.insertWorkNpending(workNpending);
    }

    /**
     * 修改其他作业代办
     * 
     * @param workNpending 其他作业代办
     * @return 结果
     */
    @Override
    public int updateWorkNpending(WorkNpending workNpending)
    {
        workNpending.setUpdateTime(DateUtils.getNowDate());
        return workNpendingMapper.updateWorkNpending(workNpending);
    }

    /**
     * 批量删除其他作业代办
     * 
     * @param ids 需要删除的其他作业代办主键
     * @return 结果
     */
    @Override
    public int deleteWorkNpendingByIds(Long[] ids)
    {
        return workNpendingMapper.deleteWorkNpendingByIds(ids);
    }

    /**
     * 删除其他作业代办信息
     * 
     * @param id 其他作业代办主键
     * @return 结果
     */
    @Override
    public int deleteWorkNpendingById(Long id)
    {
        return workNpendingMapper.deleteWorkNpendingById(id);
    }
}

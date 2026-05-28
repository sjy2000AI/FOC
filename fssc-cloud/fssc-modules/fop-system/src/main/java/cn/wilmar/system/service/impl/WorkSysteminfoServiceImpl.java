package cn.wilmar.system.service.impl;

import cn.wilmar.system.domain.SystemLink;
import cn.wilmar.system.domain.WorkSysteminfo;
import cn.wilmar.system.mapper.WorkSysteminfoMapper;
import cn.wilmar.system.service.IWorkSysteminfoService;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 外联系统信息维护Service业务层处理
 * 
 * @author KongJie
 * @date 2023-09-07
 */
@Service
public class WorkSysteminfoServiceImpl implements IWorkSysteminfoService
{
    @Autowired
    private WorkSysteminfoMapper workSysteminfoMapper;

    /**
     * 查询外联系统信息维护
     * 
     * @param id 外联系统信息维护主键
     * @return 外联系统信息维护
     */
    @Slave
    @Override
    public WorkSysteminfo selectWorkSysteminfoById(Long id)
    {
        WorkSysteminfo workSysteminfo = workSysteminfoMapper.selectWorkSysteminfoById(id);
        //将查出来的postIds绑到workSystemInfo上
        List<Long> postIds = workSysteminfoMapper.getPostIdsBySystemId(workSysteminfo.getId());
        workSysteminfo.setPostIds(postIds);
        return workSysteminfo;
    }

    /**
     * 查询外联系统信息维护列表
     * 
     * @param workSysteminfo 外联系统信息维护
     * @return 外联系统信息维护
     */
    @Slave
    @Override
    public List<WorkSysteminfo> selectWorkSysteminfoList(WorkSysteminfo workSysteminfo)
    {
        List<WorkSysteminfo> systeminfoList = workSysteminfoMapper.selectWorkSysteminfoList(workSysteminfo);
        //对每个systeminfo绑定postIds
        List<Long> postIds;
        for (WorkSysteminfo system : systeminfoList){
            postIds = workSysteminfoMapper.getPostIdsBySystemId(system.getId());
            system.setPostIds(postIds);
        }
        return systeminfoList;
    }

    /**
     * 新增外联系统信息维护
     * 
     * @param workSysteminfo 外联系统信息维护
     * @return 结果
     */
    @Override
    public int insertWorkSysteminfo(WorkSysteminfo workSysteminfo)
    {
        workSysteminfo.setCreateTime(DateUtils.getNowDate());
        int i = workSysteminfoMapper.insertWorkSysteminfo(workSysteminfo);
        List<Long> postIds = workSysteminfo.getPostIds();
        //建立关联关系
        BindPost(workSysteminfo.getId(),postIds);
        return i;
    }

    /**
     * 修改外联系统信息维护
     * 
     * @param workSysteminfo 外联系统信息维护
     * @return 结果
     */
    @Override
    public int updateWorkSysteminfo(WorkSysteminfo workSysteminfo)
    {
        //修改系统信息
        workSysteminfo.setUpdateTime(DateUtils.getNowDate());
        int i = workSysteminfoMapper.updateWorkSysteminfo(workSysteminfo);
        //重新绑定关联关系
        BindPost(workSysteminfo.getId(), workSysteminfo.getPostIds());
        return i;
    }

    /**
     * 批量删除外联系统信息维护
     * 
     * @param ids 需要删除的外联系统信息维护主键
     * @return 结果
     */
    @Override
    public int deleteWorkSysteminfoByIds(Long[] ids)
    {
        int i = workSysteminfoMapper.deleteWorkSysteminfoByIds(ids);
        //删除所有关联关系
        for (Long id : ids) {
            unBindPost(id);
        }
        return i;
    }

    /**
     * 删除外联系统信息维护信息
     * 
     * @param id 外联系统信息维护主键
     * @return 结果
     */
    @Override
    public int deleteWorkSysteminfoById(Long id)
    {
        int i = workSysteminfoMapper.deleteWorkSysteminfoById(id);
        //删除关联关系
        unBindPost(id);
        return i;
    }

    @Override
    public int BindPost(Long systemId, List<Long> postIdList) {
        //重新建立关联之前先删除之前的数据
        workSysteminfoMapper.deleteBindPost(systemId);
        //重新建立关联
        return workSysteminfoMapper.BindPost(systemId,postIdList);
    }

    /**
     * 删除绑定关系
     * @param systemId
     * @return
     */
    @Override
    public int unBindPost(Long systemId) {
        workSysteminfoMapper.deleteBindPost(systemId);
        return 0;
    }

    /**
     * 提交用户绑定的外链系统
     * @author KongJie
     */
    @Override
    public int commitOutSystem(String username, List<WorkSysteminfo> systeminfoList) throws Exception{
        //删除此username的所有关联数据
        workSysteminfoMapper.deleteOutSystemByUsername(username);
        if (systeminfoList.size() > 0){
            return workSysteminfoMapper.commitOutSystem(username, systeminfoList);
        }else {
            return 0;
        }
    }

    @Override
    public List<SystemLink> getOutSystem(String username) throws Exception{
        return workSysteminfoMapper.getOutSystemByUserName(username);
    }


}

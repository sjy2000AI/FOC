package cn.wilmar.system.service;


import cn.wilmar.system.domain.SystemLink;
import cn.wilmar.system.domain.WorkSysteminfo;

import java.util.List;

/**
 * 外联系统信息维护Service接口
 * 
 * @author KongJie
 * @date 2023-09-07
 */
public interface IWorkSysteminfoService
{
    /**
     * 查询外联系统信息维护
     * 
     * @param id 外联系统信息维护主键
     * @return 外联系统信息维护
     */
    public WorkSysteminfo selectWorkSysteminfoById(Long id);

    /**
     * 查询外联系统信息维护列表
     * 
     * @param workSysteminfo 外联系统信息维护
     * @return 外联系统信息维护集合
     */
    public List<WorkSysteminfo> selectWorkSysteminfoList(WorkSysteminfo workSysteminfo);

    /**
     * 新增外联系统信息维护
     * 
     * @param workSysteminfo 外联系统信息维护
     * @return 结果
     */
    public int insertWorkSysteminfo(WorkSysteminfo workSysteminfo);

    /**
     * 修改外联系统信息维护
     * 
     * @param workSysteminfo 外联系统信息维护
     * @return 结果
     */
    public int updateWorkSysteminfo(WorkSysteminfo workSysteminfo);

    /**
     * 批量删除外联系统信息维护
     * 
     * @param ids 需要删除的外联系统信息维护主键集合
     * @return 结果
     */
    public int deleteWorkSysteminfoByIds(Long[] ids);

    /**
     * 删除外联系统信息维护信息
     * 
     * @param id 外联系统信息维护主键
     * @return 结果
     */
    public int deleteWorkSysteminfoById(Long id);


    int BindPost(Long systemId, List<Long> postIdList);

    int unBindPost(Long systemId);

    int commitOutSystem(String username, List<WorkSysteminfo> systeminfoList) throws Exception;

    List<SystemLink> getOutSystem(String username) throws Exception;

}

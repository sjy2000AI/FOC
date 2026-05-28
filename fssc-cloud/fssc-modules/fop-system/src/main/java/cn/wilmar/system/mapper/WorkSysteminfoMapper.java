package cn.wilmar.system.mapper;

import cn.wilmar.system.domain.SystemLink;
import cn.wilmar.system.domain.WorkSysteminfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 外联系统信息维护Mapper接口
 * 
 * @author KongJie
 * @date 2023-09-07
 */
@Mapper
public interface WorkSysteminfoMapper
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
     * 删除外联系统信息维护
     * 
     * @param id 外联系统信息维护主键
     * @return 结果
     */
    public int deleteWorkSysteminfoById(Long id);

    /**
     * 批量删除外联系统信息维护
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWorkSysteminfoByIds(Long[] ids);

    int BindPost(@Param("systemId") Long systemId, @Param("postIdList") List<Long> postIdList);

    int deleteBindPost(Long syetemId);

    List<Long> getPostIdsBySystemId(Long systemId);


    int commitOutSystem(@Param("username") String username, @Param("systeminfoList") List<WorkSysteminfo> systeminfoList);

    int deleteOutSystemByUsername(String username);

    List<SystemLink> getOutSystemByUserName(String username);
}

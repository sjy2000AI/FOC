package cn.wilmar.system.mapper;

import java.util.List;
import cn.wilmar.system.domain.SysHrPostRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 岗位角色映射Mapper接口
 * 
 * @author lujunda
 * @date 2025-01-23
 */
public interface SysHrPostRoleMapper extends BaseMapper<SysHrPostRole>
{
    /**
     * 查询岗位角色映射
     * 
     * @param id 岗位角色映射主键
     * @return 岗位角色映射
     */
    public SysHrPostRole selectSysHrPostRoleById(Long id);

    /**
     * 查询岗位角色映射列表
     * 
     * @param sysHrPostRole 岗位角色映射
     * @return 岗位角色映射集合
     */
    public List<SysHrPostRole> selectSysHrPostRoleList(SysHrPostRole sysHrPostRole);

    /**
     * 新增岗位角色映射
     * 
     * @param sysHrPostRole 岗位角色映射
     * @return 结果
     */
    public int insertSysHrPostRole(SysHrPostRole sysHrPostRole);

    /**
     * 修改岗位角色映射
     * 
     * @param sysHrPostRole 岗位角色映射
     * @return 结果
     */
    public int updateSysHrPostRole(SysHrPostRole sysHrPostRole);

    /**
     * 删除岗位角色映射
     * 
     * @param id 岗位角色映射主键
     * @return 结果
     */
    public int deleteSysHrPostRoleById(Long id);

    /**
     * 批量删除岗位角色映射
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysHrPostRoleByIds(Long[] ids);
}

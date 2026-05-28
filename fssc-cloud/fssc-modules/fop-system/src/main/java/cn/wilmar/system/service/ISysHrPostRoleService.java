package cn.wilmar.system.service;

import java.util.List;
import cn.wilmar.system.domain.SysHrPostRole;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 岗位角色映射Service接口
 * 
 * @author lujunda
 * @date 2025-01-23
 */
public interface ISysHrPostRoleService extends IService<SysHrPostRole>
{
    /**
     * 查询
     * 
     * @param id 岗位角色映射主键
     * @return 岗位角色映射
     */
    public SysHrPostRole selectSysHrPostRoleById(String id);

    /**
     * 查询列表
     * 
     * @param sysHrPostRole 岗位角色映射
     * @return 岗位角色映射集合
     */
    public List<SysHrPostRole> selectSysHrPostRoleList(SysHrPostRole sysHrPostRole);

    /**
     * 新增
     * 
     * @param sysHrPostRole 岗位角色映射
     * @return 结果
     */
    public boolean insertSysHrPostRole(SysHrPostRole sysHrPostRole);

    /**
     * 修改
     * 
     * @param sysHrPostRole 岗位角色映射
     * @return 结果
     */
    public boolean updateSysHrPostRole(SysHrPostRole sysHrPostRole);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的岗位角色映射主键集合
     * @return 结果
     */
    public boolean deleteSysHrPostRoleByIds(Long[] ids);

    /**
     * 删除信息
     * 
     * @param id 岗位角色映射主键
     * @return 结果
     */
    public boolean deleteSysHrPostRoleById(Long id);

    /**
     * 导入
     *
     */
    public String importSysHrPostRole(List<SysHrPostRole> dataList, boolean updateSupport, String operName);
}

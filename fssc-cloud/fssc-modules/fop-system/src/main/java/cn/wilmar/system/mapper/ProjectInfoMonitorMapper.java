package cn.wilmar.system.mapper;

import cn.wilmar.system.domain.ProjectInfoMonitor;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 日检查项清单Mapper接口
 * 
 * @author shijunyi
 * @date 2024-09-10
 */
public interface ProjectInfoMonitorMapper extends BaseMapper<ProjectInfoMonitor>
{
    /**
     * 查询日检查项清单
     * 
     * @param projectId 日检查项清单主键
     * @return 日检查项清单
     */
    public ProjectInfoMonitor selectProjectInfoMonitorByProjectId(Long projectId);

    /**
     * 查询日检查项清单列表
     * 
     * @param projectInfoMonitor 日检查项清单
     * @return 日检查项清单集合
     */
    public List<ProjectInfoMonitor> selectProjectInfoMonitorList(ProjectInfoMonitor projectInfoMonitor);

    /**
     * 新增日检查项清单
     * 
     * @param projectInfoMonitor 日检查项清单
     * @return 结果
     */
    public int insertProjectInfoMonitor(ProjectInfoMonitor projectInfoMonitor);

    /**
     * 修改日检查项清单
     * 
     * @param projectInfoMonitor 日检查项清单
     * @return 结果
     */
    public int updateProjectInfoMonitor(ProjectInfoMonitor projectInfoMonitor);

    /**
     * 删除日检查项清单
     * 
     * @param projectId 日检查项清单主键
     * @return 结果
     */
    public int deleteProjectInfoMonitorByProjectId(String[] projectId);

    /**
     * 批量删除日检查项清单
     * 
     * @param projectIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteProjectInfoMonitorByProjectIds(String[] projectIds);

    void updateStatus();
}

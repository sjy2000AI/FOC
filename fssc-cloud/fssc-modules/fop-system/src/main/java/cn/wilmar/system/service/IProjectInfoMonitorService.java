package cn.wilmar.system.service;

import cn.wilmar.system.domain.ProjectInfoMonitor;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 日检查项清单Service接口
 * 
 * @author shijunyi
 * @date 2024-09-10
 */
public interface IProjectInfoMonitorService extends IService<ProjectInfoMonitor>
{
    /**
     * 查询
     * 
     * @param projectId 日检查项清单主键
     * @return 日检查项清单
     */
    public ProjectInfoMonitor selectProjectInfoMonitorByProjectId(Long projectId);

    /**
     * 查询列表
     * 
     * @param projectInfoMonitor 日检查项清单
     * @return 日检查项清单集合
     */
    public List<ProjectInfoMonitor> selectProjectInfoMonitorList(ProjectInfoMonitor projectInfoMonitor);

    /**
     * 新增
     *
     * @param projectInfoMonitor 日检查项清单
     * @return 结果
     */
    public int insertProjectInfoMonitor(ProjectInfoMonitor projectInfoMonitor);

    /**
     * 修改
     *
     * @param projectInfoMonitor 日检查项清单
     * @return 结果
     */
    public int updateProjectInfoMonitor(ProjectInfoMonitor projectInfoMonitor);

    /**
     * 批量删除
     * 
     * @param projectIds 需要删除的日检查项清单主键集合
     * @return 结果
     */
    public int deleteProjectInfoMonitorByProjectIds(String[] projectIds);

    /**
     * 删除信息
     * 
     * @param projectId 日检查项清单主键
     * @return 结果
     */
    public boolean deleteProjectInfoMonitorByProjectId(Long projectId);

    /**
     * 导入
     *
     */
    public String importProjectInfoMonitor(List<ProjectInfoMonitor> dataList, boolean updateSupport, String operName);

    List<ProjectInfoMonitor> getAllList();
}

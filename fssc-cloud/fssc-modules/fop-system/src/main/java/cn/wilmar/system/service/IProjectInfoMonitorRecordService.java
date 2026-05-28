package cn.wilmar.system.service;

import cn.wilmar.system.domain.ProjectInfoMonitorRecord;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 项目监控日志Service接口
 * 
 * @author shijunyi
 * @date 2024-09-13
 */
public interface IProjectInfoMonitorRecordService extends IService<ProjectInfoMonitorRecord>
{
    /**
     * 查询
     * 
     * @param id 项目监控日志主键
     * @return 项目监控日志
     */
    public ProjectInfoMonitorRecord selectProjectInfoMonitorRecordById(String id);

    /**
     * 查询列表
     * 
     * @param projectInfoMonitorRecord 项目监控日志
     * @return 项目监控日志集合
     */
    public List<ProjectInfoMonitorRecord> selectProjectInfoMonitorRecordList(ProjectInfoMonitorRecord projectInfoMonitorRecord);

    /**
     * 新增
     * 
     * @param projectInfoMonitorRecord 项目监控日志
     * @return 结果
     */
    public int insertProjectInfoMonitorRecord(ProjectInfoMonitorRecord projectInfoMonitorRecord);

    /**
     * 修改
     * 
     * @param projectInfoMonitorRecord 项目监控日志
     * @return 结果
     */
    public boolean updateProjectInfoMonitorRecord(ProjectInfoMonitorRecord projectInfoMonitorRecord);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的项目监控日志主键集合
     * @return 结果
     */
    public boolean deleteProjectInfoMonitorRecordByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 项目监控日志主键
     * @return 结果
     */
    public boolean deleteProjectInfoMonitorRecordById(String id);

    /**
     * 导入
     *
     */
    public String importProjectInfoMonitorRecord(List<ProjectInfoMonitorRecord> dataList, boolean updateSupport, String operName);

    void sendDatas(Long projectId);
}

package cn.wilmar.system.mapper;

import cn.wilmar.system.domain.ProjectInfoMonitorRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 项目监控日志Mapper接口
 * 
 * @author shijunyi
 * @date 2024-09-13
 */
public interface ProjectInfoMonitorRecordMapper extends BaseMapper<ProjectInfoMonitorRecord>
{
    /**
     * 查询项目监控日志
     * 
     * @param id 项目监控日志主键
     * @return 项目监控日志
     */
    public ProjectInfoMonitorRecord selectProjectInfoMonitorRecordById(String id);

    /**
     * 查询项目监控日志列表
     * 
     * @param projectInfoMonitorRecord 项目监控日志
     * @return 项目监控日志集合
     */
    public List<ProjectInfoMonitorRecord> selectProjectInfoMonitorRecordList(ProjectInfoMonitorRecord projectInfoMonitorRecord);

    /**
     * 新增项目监控日志
     * 
     * @param projectInfoMonitorRecord 项目监控日志
     * @return 结果
     */
    public int insertProjectInfoMonitorRecord(ProjectInfoMonitorRecord projectInfoMonitorRecord);

    /**
     * 修改项目监控日志
     * 
     * @param projectInfoMonitorRecord 项目监控日志
     * @return 结果
     */
    public int updateProjectInfoMonitorRecord(ProjectInfoMonitorRecord projectInfoMonitorRecord);

    /**
     * 删除项目监控日志
     * 
     * @param id 项目监控日志主键
     * @return 结果
     */
    public int deleteProjectInfoMonitorRecordById(String id);

    /**
     * 批量删除项目监控日志
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteProjectInfoMonitorRecordByIds(String[] ids);
}

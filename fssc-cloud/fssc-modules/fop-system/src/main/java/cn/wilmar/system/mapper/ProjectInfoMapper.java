package cn.wilmar.system.mapper;

import cn.wilmar.system.domain.ProjectInfo;
import cn.wilmar.system.domain.ProjectRecord;
import cn.wilmar.system.domain.vo.UploadFileVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * RPA机器人监控平台Mapper接口
 * 
 * @author KongJie
 * @date 2023-09-15
 */
public interface ProjectInfoMapper
{
    /**
     * RPA机器人监控平台子页面增添文件
     *
     * @param projectInfo
     * @return RPA机器人监控平台
     */

    /**
     * 查询RPA机器人监控平台
     * 
     * @param projectId RPA机器人监控平台主键
     * @return RPA机器人监控平台
     */
    public ProjectInfo selectProjectInfoByProjectId(Long projectId);

    /**
     * 查询RPA机器人监控平台列表
     * 
     * @param projectInfo RPA机器人监控平台
     * @return RPA机器人监控平台集合
     */
    public List<ProjectInfo> selectProjectInfoList(ProjectInfo projectInfo);

    /**
     * 新增RPA机器人监控平台
     * 
     * @param projectInfo RPA机器人监控平台
     * @return 结果
     */
    public int insertProjectInfo(ProjectInfo projectInfo);

    /**
     * 修改RPA机器人监控平台
     * 
     * @param projectInfo RPA机器人监控平台
     * @return 结果
     */
    public int updateProjectInfo(ProjectInfo projectInfo);

    /**
     * 删除RPA机器人监控平台
     * 
     * @param projectId RPA机器人监控平台主键
     * @return 结果
     */
    public int deleteProjectInfoByProjectId(Long projectId);

    /**
     * 批量删除RPA机器人监控平台
     * 
     * @param projectIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteProjectInfoByProjectIds(String[] projectIds);

    /**
     * 批量删除项目运行记录
     * 
     * @param projectIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteProjectRecordByProjectIds(Long[] projectIds);
    
    /**
     * 批量新增项目运行记录
     * 
     * @param projectRecordList 项目运行记录列表
     * @return 结果
     */
    public int batchProjectRecord(List<ProjectRecord> projectRecordList);
    

    /**
     * 通过RPA机器人监控平台主键删除项目运行记录信息
     * 
     * @param projectId RPA机器人监控平台ID
     * @return 结果
     */
    public int deleteProjectRecordByProjectId(Long projectId);

    int updateFileUrl(@Param("id") Long id, @Param("url") String url);

    List<UploadFileVo> selectFileUrlsById(@Param("projectId") Long projectId);

    int deleteFileRecordsByProjectId(Long projectId);

    int insertFileRecordsBatch(List<UploadFileVo> uploadFileVoList);

    int deleteFileById(Long id);
}

package cn.wilmar.system.service;

import cn.wilmar.system.domain.ProjectInfo;
import cn.wilmar.system.domain.vo.UploadFileVo;
import com.ruoyi.common.datasource.annotation.RPA;

import java.util.List;

/**
 * RPA机器人监控平台Service接口
 *
 * @author KongJie
 * @date 2023-09-15
 */
@RPA
public interface IProjectInfoService
{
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
     * 批量删除RPA机器人监控平台
     *
     * @param projectIds 需要删除的RPA机器人监控平台主键集合
     * @return 结果
     */
    public int deleteProjectInfoByProjectIds(String[] projectIds);

    /**
     * 删除RPA机器人监控平台信息
     *
     * @param projectId RPA机器人监控平台主键
     * @return 结果
     */
    public int deleteProjectInfoByProjectId(Long projectId);

    int updateFileUrl(List<UploadFileVo> uploadFileVoList);

    int deleteFileById(Long id);

    int transForm(ProjectInfo projectInfo, String idList);

    /**
     * RPA需求管理生成项目正式页面方法
     *
     * @param projectInfo idList
     * @return int结果
     */
    int transFormDemand(ProjectInfo projectInfo, String idList);
}


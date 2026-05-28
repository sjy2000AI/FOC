package cn.wilmar.system.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.wilmar.system.domain.ProjectInfo;
import cn.wilmar.system.domain.ProjectRecord;
import cn.wilmar.system.domain.SysUserInfo;
import cn.wilmar.system.domain.vo.UploadFileVo;
import cn.wilmar.system.mapper.ProjectInfoMapper;
import cn.wilmar.system.service.IDemandService;
import cn.wilmar.system.service.IProjectInfoService;
import cn.wilmar.system.service.IproDemandService;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * RPA机器人监控平台Service业务层处理
 *
 * @author KongJie
 * @date 2023-09-15
 */
@Service
public class ProjectInfoServiceImpl implements IProjectInfoService
{
    @Autowired
    private ProjectInfoMapper projectInfoMapper;

    @Autowired
    private IDemandService demandService;


    @Autowired
    private IproDemandService IproDemandService;

    /**
     * 查询RPA机器人监控平台
     *
     * @param projectId RPA机器人监控平台主键
     * @return RPA机器人监控平台
     */
    @Override
    public ProjectInfo selectProjectInfoByProjectId(Long projectId)
    {
        return projectInfoMapper.selectProjectInfoByProjectId(projectId);
    }

    /**
     * 查询RPA机器人监控平台列表
     *
     * @param projectInfo RPA机器人监控平台
     * @return RPA机器人监控平台
     */
    @Override
    public List<ProjectInfo> selectProjectInfoList(ProjectInfo projectInfo) {
        List<ProjectInfo> projectInfoList = projectInfoMapper.selectProjectInfoList(projectInfo);
        //逐条处理
        for (ProjectInfo project : projectInfoList) {
            /*
             * step1：判断运行状态
             * */
            ProjectInfo projectDetail = selectProjectInfoByProjectId(project.getProjectId());
            List<ProjectRecord> recordList = projectDetail.getProjectRecordList();
            // 1.不存在record，status -> null
            if (recordList.size() == 0) {
                project.setStatus(0);
            } else {   //存在record
                boolean flag = true;
                for (ProjectRecord record : projectDetail.getProjectRecordList()) {
                    if (record.getEndTime() == null) {  //存在一条的endtime为空
                        flag = false;
                        break;
                    }
                }
                if (flag) {   //2.当前rpa运行完成
                    project.setStatus(1);
                } else {   //3.当前rpa正在运行
                    project.setStatus(2);
                }
            }
            /*
             * step2：装配关联文档信息
             * */
            project.setFileVoList(projectInfoMapper.selectFileUrlsById(project.getProjectId()));
        }
        return projectInfoList;

    }

    /**
     * 新增RPA机器人监控平台
     *
     * @param projectInfo RPA机器人监控平台
     * @return 结果
     */
    @Transactional
    @Override
    public int insertProjectInfo(ProjectInfo projectInfo)
    {
        projectInfo.setCreateTime(DateUtils.getNowDate());
        projectInfo.setCreateBy(SecurityUtils.getUsername());
        Snowflake snowflake = new Snowflake();
        String code = "P"+snowflake.nextIdStr();    //用雪花算法生成唯一code
        projectInfo.setProjectCode(code);
        int rows = projectInfoMapper.insertProjectInfo(projectInfo);
        insertProjectRecord(projectInfo);
        return rows;
    }

    /**
     * 修改RPA机器人监控平台
     *
     * @param projectInfo RPA机器人监控平台
     * @return 结果
     */
    @Transactional
    @Override
    public int updateProjectInfo(ProjectInfo projectInfo)
    {
        projectInfo.setUpdateTime(DateUtils.getNowDate());
        projectInfoMapper.deleteProjectRecordByProjectId(projectInfo.getProjectId());
        insertProjectRecord(projectInfo);
        return projectInfoMapper.updateProjectInfo(projectInfo);
    }

    /**
     * 批量删除RPA机器人监控平台
     *
     * @param projectIds 需要删除的RPA机器人监控平台主键
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteProjectInfoByProjectIds(String[] projectIds)
    {
        return projectInfoMapper.deleteProjectInfoByProjectIds(projectIds);
    }

    /**
     * 删除RPA机器人监控平台信息
     *
     * @param projectId RPA机器人监控平台主键
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteProjectInfoByProjectId(Long projectId)
    {
        projectInfoMapper.deleteProjectRecordByProjectId(projectId);
        return projectInfoMapper.deleteProjectInfoByProjectId(projectId);
    }

    /**
     * 新增项目运行记录信息
     *
     * @param projectInfo RPA机器人监控平台对象
     */
    public void insertProjectRecord(ProjectInfo projectInfo)
    {
        List<ProjectRecord> projectRecordList = projectInfo.getProjectRecordList();
        Long projectId = projectInfo.getProjectId();
        if (StringUtils.isNotNull(projectRecordList))
        {
            List<ProjectRecord> list = new ArrayList<ProjectRecord>();
            for (ProjectRecord projectRecord : projectRecordList)
            {
                projectRecord.setProjectId(projectId.toString());
                list.add(projectRecord);
            }
            if (list.size() > 0)
            {
                projectInfoMapper.batchProjectRecord(list);
            }
        }
    }

    public int updateFileUrl(List<UploadFileVo> uploadFileVoList) {
        Long projectId = uploadFileVoList.get(0).getId();
        //清除该projectId之前的所有记录
        //这里不应该删除
//        projectInfoMapper.deleteFileRecordsByProjectId(projectId);
        //新记录批量插入
        return projectInfoMapper.insertFileRecordsBatch(uploadFileVoList);
    }

    @Override
    public int deleteFileById(Long id) {
        return projectInfoMapper.deleteFileById(id);
    }

    /**
     * 需求转化为项目
     * @author KongJie
     */
    @Override
    public int transForm(ProjectInfo projectInfo, String idList) {
        //1.新增项目
        projectInfo.setCreateTime(DateUtils.getNowDate());
        projectInfo.setCreateBy(SecurityUtils.getUsername());
        Snowflake snowflake = new Snowflake();
        String code = "P"+snowflake.nextIdStr();    //用雪花算法生成唯一code
        projectInfo.setProjectCode(code);
        int rows = projectInfoMapper.insertProjectInfo(projectInfo);

        //2.更新需求的项目code
        demandService.updateProjectCode(idList,code);
        return rows;
    }



    @Override
    public int transFormDemand(ProjectInfo projectInfo, String idList) {
        //1.新增项目
        projectInfo.setCreateTime(DateUtils.getNowDate());
        projectInfo.setCreateBy(SecurityUtils.getUsername());
        Snowflake snowflake = new Snowflake();
        String code = "P"+snowflake.nextIdStr();    //用雪花算法生成唯一code
        projectInfo.setProjectCode(code);
        int rows = projectInfoMapper.insertProjectInfo(projectInfo);

        //2.更新需求的项目code
        IproDemandService.updateProjectCode(idList,code);
        return rows;
    }

}

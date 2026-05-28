package cn.wilmar.system.service.impl;

import cn.wilmar.system.domain.ProjectInfoMonitor;
import cn.wilmar.system.domain.ProjectInfoMonitorRecord;
import cn.wilmar.system.mapper.ProjectInfoMonitorMapper;
import cn.wilmar.system.mapper.ProjectInfoMonitorRecordMapper;
import cn.wilmar.system.service.IProjectInfoMonitorRecordService;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.Arrays;
import java.util.List;

/**
 * 项目监控日志Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-09-13
 */
@Service
@DS("rpa")
public class ProjectInfoMonitorRecordServiceImpl extends ServiceImpl<ProjectInfoMonitorRecordMapper, ProjectInfoMonitorRecord> implements IProjectInfoMonitorRecordService
{
    @Autowired
    private ProjectInfoMonitorRecordMapper projectInfoMonitorRecordMapper;

    @Autowired
    private ProjectInfoMonitorMapper projectInfoMonitorMapper;
    private static final Logger log = LoggerFactory.getLogger(ProjectInfoMonitorRecordServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 项目监控日志主键
     * @return 项目监控日志
     */
    @Override
    public ProjectInfoMonitorRecord selectProjectInfoMonitorRecordById(String id) {
        LambdaQueryWrapper<ProjectInfoMonitorRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectInfoMonitorRecord::getId, id)
            .orderByDesc(ProjectInfoMonitorRecord::getCreateTime)
            .last("limit 1");
        return projectInfoMonitorRecordMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param projectInfoMonitorRecord 项目监控日志
     * @return 项目监控日志
     */
    @Override
    public List<ProjectInfoMonitorRecord> selectProjectInfoMonitorRecordList(ProjectInfoMonitorRecord projectInfoMonitorRecord) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<ProjectInfoMonitorRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(projectInfoMonitorRecord.getXxx()), ProjectInfoMonitorRecord::getXxx, projectInfoMonitorRecord.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return projectInfoMonitorRecordMapper.selectProjectInfoMonitorRecordList(projectInfoMonitorRecord);
    }

    /**
     * 新增
     * 
     * @param projectInfoMonitorRecord 项目监控日志
     * @return 结果
     */
    @Override
    public int insertProjectInfoMonitorRecord(ProjectInfoMonitorRecord projectInfoMonitorRecord) {
        projectInfoMonitorRecord.setCreateTime(DateUtils.getNowDate());
        return projectInfoMonitorRecordMapper.insertProjectInfoMonitorRecord(projectInfoMonitorRecord);
    }

    /**
     * 修改
     * 
     * @param projectInfoMonitorRecord 项目监控日志
     * @return 结果
     */
    @Override
    public boolean updateProjectInfoMonitorRecord(ProjectInfoMonitorRecord projectInfoMonitorRecord)
    {
        projectInfoMonitorRecord.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(projectInfoMonitorRecord);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的项目监控日志主键
     * @return 结果
     */
    @Override
    public boolean deleteProjectInfoMonitorRecordByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 项目监控日志主键
     * @return 结果
     */
    @Override
    public boolean deleteProjectInfoMonitorRecordById(String id)
    {
        return super.removeById(id);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importProjectInfoMonitorRecord(List<ProjectInfoMonitorRecord> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public void sendDatas(Long projectId){
        ProjectInfoMonitorRecord projectInfoMonitorRecord =new ProjectInfoMonitorRecord();
        ProjectInfoMonitor projectInfoMonitor = projectInfoMonitorMapper.selectProjectInfoMonitorByProjectId(projectId);
        String ProjectName =projectInfoMonitor.getProjectName();
        projectInfoMonitorRecord.setProjectName(ProjectName);
        String OwnerId =projectInfoMonitor.getOwnerId();
        projectInfoMonitorRecord.setOwnerId(OwnerId);
        String CheckList= projectInfoMonitor.getCheckList();
        projectInfoMonitorRecord.setCheckList(CheckList);
        Integer isCheckMail =projectInfoMonitor.getIsCheckMail();
        projectInfoMonitorRecord.setIsCheckMail(isCheckMail);
        Integer isServiceLog =projectInfoMonitor.getIsServiceLog();
        projectInfoMonitorRecord.setIsServiceLog(isServiceLog);
        Integer isBussinessFileModify =projectInfoMonitor.getIsBussinessFileModify();
        projectInfoMonitorRecord.setIsBussinessFileModify(isBussinessFileModify);
        Integer isCheckMailCurrent =projectInfoMonitor.getIsCheckMailCurrent();
        projectInfoMonitorRecord.setIsCheckMailCurrent(isCheckMailCurrent);
        Integer isServiceLogCurrent =projectInfoMonitor.getIsServiceLogCurrent();
        projectInfoMonitorRecord.setIsServiceLogCurrent(isServiceLogCurrent);
        Integer isDispatchRunCurrent =projectInfoMonitor.getIsDispatchRunCurrent();
        projectInfoMonitorRecord.setIsDispatchRunCurrent(isDispatchRunCurrent);
        Integer isBussinessFileModifyCurrent =projectInfoMonitor.getIsBussinessFileModifyCurrent();
        projectInfoMonitorRecord.setIsBussinessFileModifyCurrent(isBussinessFileModifyCurrent);
        String status = projectInfoMonitor.getStatus();
        projectInfoMonitorRecord.setStatus(status);
        projectInfoMonitorRecord.setCreateBy(FopSecurityUtils.getLoginUser().getUsername());
        projectInfoMonitorRecord.setCreateTime(DateUtils.getNowDate());
        insertProjectInfoMonitorRecord(projectInfoMonitorRecord);
    }
}

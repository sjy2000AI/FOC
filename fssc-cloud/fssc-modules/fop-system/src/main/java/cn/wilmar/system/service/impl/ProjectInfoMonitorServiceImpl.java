package cn.wilmar.system.service.impl;

import cn.wilmar.system.domain.ProjectInfoMonitor;
import cn.wilmar.system.mapper.ProjectInfoMonitorMapper;
import cn.wilmar.system.service.IProjectInfoMonitorRecordService;
import cn.wilmar.system.service.IProjectInfoMonitorService;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.List;

/**
 * 日检查项清单Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-09-10
 */
@Service
@DS("rpa")
public class ProjectInfoMonitorServiceImpl extends ServiceImpl<ProjectInfoMonitorMapper, ProjectInfoMonitor> implements IProjectInfoMonitorService
{
    @Autowired
    private ProjectInfoMonitorMapper projectInfoMonitorMapper;

    @Autowired
    private IProjectInfoMonitorRecordService projectInfoMonitorRecordService;

    private static final Logger log = LoggerFactory.getLogger(ProjectInfoMonitorServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param projectId 日检查项清单主键
     * @return 日检查项清单
     */
    @Override
    public ProjectInfoMonitor selectProjectInfoMonitorByProjectId(Long projectId) {
        LambdaQueryWrapper<ProjectInfoMonitor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectInfoMonitor::getProjectId, projectId)
            .orderByDesc(ProjectInfoMonitor::getCreateTime)
            .last("limit 1");
        return projectInfoMonitorMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param projectInfoMonitor 日检查项清单
     * @return 日检查项清单
     */
    @Override
    public List<ProjectInfoMonitor> selectProjectInfoMonitorList(ProjectInfoMonitor projectInfoMonitor) {
        List<ProjectInfoMonitor> projectInfoMonitorList = projectInfoMonitorMapper.selectProjectInfoMonitorList(projectInfoMonitor);
        processProjectInfoMonitorList(projectInfoMonitorList);
        return projectInfoMonitorList;
    }

    /**
     * 判断status状态
     *
     */
    public void processProjectInfoMonitorList(List<ProjectInfoMonitor> projectInfoMonitorList) {
        for (ProjectInfoMonitor item : projectInfoMonitorList) {
            boolean condition1 = item.getIsCheckMail()!= null && item.getIsCheckMail().equals(1);
            boolean condition2 = item.getIsServiceLog()!= null && item.getIsServiceLog().equals(1);
            boolean condition3 = item.getIsBussinessFileModify()!= null && item.getIsBussinessFileModify().equals(1);
            boolean condition4 = item.getIsCheckMailCurrent()!= null && item.getIsCheckMailCurrent().equals(1);
            boolean condition5 = item.getIsServiceLogCurrent()!= null && item.getIsServiceLogCurrent().equals(1);
            boolean condition6 = item.getIsDispatchRunCurrent()!= null && item.getIsDispatchRunCurrent().equals(1);
            boolean condition7 = item.getIsBussinessFileModifyCurrent()!= null && item.getIsBussinessFileModifyCurrent().equals(1);
            boolean setAtoCorrect = false;
            if ((condition1 &&!condition2 &&!condition3 && condition4 && condition6 )
                    || (!condition1 && condition2 &&!condition3 &&condition5 && condition6)
                    || (!condition1 &&!condition2 && condition3 &&  condition6 && condition7)
                    || (condition1 && condition2 &&!condition3 && condition4 && condition6 && condition5)
                    || (!condition1 && condition2 && condition3 && condition5 && condition6 && condition7)
                    || (condition1 &&!condition2 && condition3 && condition4 && condition7 && condition6)
                    || (condition1 && condition2 && condition3 && condition4 && condition5 && condition6 && condition7)
                    || (!condition1 &&!condition2 &&!condition3 && condition6)) {
                setAtoCorrect = true;
            }
            if(setAtoCorrect){
                item.setStatus("1");
                updateProjectInfoMonitor(item);
            }else {
                item.setStatus("0");
                updateProjectInfoMonitor(item);
            }
    }
  }

    /**
     * 新增
     *
     * @param projectInfoMonitor 日检查项清单
     * @return 结果
     */
    @Override
    public int insertProjectInfoMonitor(ProjectInfoMonitor projectInfoMonitor) {
        projectInfoMonitor.setCreateTime(DateUtils.getNowDate());
        return projectInfoMonitorMapper.insertProjectInfoMonitor(projectInfoMonitor);
    }

    /**
     * 修改
     *
     * @param projectInfoMonitor 日检查项清单
     * @return 结果
     */
    @Override
    public int updateProjectInfoMonitor(ProjectInfoMonitor projectInfoMonitor) {
        Long projectId = projectInfoMonitor.getProjectId();
        ProjectInfoMonitor monitor = projectInfoMonitorMapper.selectProjectInfoMonitorByProjectId(projectId);

        // 设置默认值
        setDefaultValue(monitor);
        setDefaultValue(projectInfoMonitor);

        boolean isChanged =!monitor.getIsCheckMailCurrent().equals(projectInfoMonitor.getIsCheckMailCurrent()) ||
                !monitor.getIsServiceLogCurrent().equals(projectInfoMonitor.getIsServiceLogCurrent()) ||
                !monitor.getIsDispatchRunCurrent().equals(projectInfoMonitor.getIsDispatchRunCurrent()) ||
                !monitor.getIsBussinessFileModifyCurrent().equals(projectInfoMonitor.getIsBussinessFileModifyCurrent());

        int result = projectInfoMonitorMapper.updateProjectInfoMonitor(projectInfoMonitor);
        if (isChanged && result > 0) {
            projectInfoMonitorRecordService.sendDatas(projectInfoMonitor.getProjectId());
        }
        return result;
    }

    private void setDefaultValue(ProjectInfoMonitor monitor) {
        Integer isCheckMailCurrent = monitor.getIsCheckMailCurrent();
        if (isCheckMailCurrent == null) {
            monitor.setIsCheckMailCurrent(2);
        }
        Integer isServiceLogCurrent = monitor.getIsServiceLogCurrent();
        if (isServiceLogCurrent == null) {
            monitor.setIsServiceLogCurrent(2);
        }
        Integer isDispatchRunCurrent = monitor.getIsDispatchRunCurrent();
        if (isDispatchRunCurrent == null) {
            monitor.setIsDispatchRunCurrent(2);
        }
        Integer isBussinessFileModifyCurrent = monitor.getIsBussinessFileModifyCurrent();
        if (isBussinessFileModifyCurrent == null) {
            monitor.setIsBussinessFileModifyCurrent(2);
        }
    }

    /**
     * 批量删除
     * 
     * @param projectIds 需要删除的日检查项清单主键
     * @return 结果
     */
    @Override
    public int deleteProjectInfoMonitorByProjectIds(String[] projectIds)
    {
        return projectInfoMonitorMapper.deleteProjectInfoMonitorByProjectIds(projectIds);
    }

    /**
     * 删除单个
     * 
     * @param projectId 日检查项清单主键
     * @return 结果
     */
    @Override
    public boolean deleteProjectInfoMonitorByProjectId(Long projectId)
    {
        return super.removeById(projectId);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importProjectInfoMonitor(List<ProjectInfoMonitor> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            for(ProjectInfoMonitor projectInfoMonitor : dataList){
             projectInfoMonitorMapper.insertProjectInfoMonitor(projectInfoMonitor);
            }
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    public List<ProjectInfoMonitor> getAllList() {
        LambdaQueryWrapper<ProjectInfoMonitor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectInfoMonitor::getIsDeleted, 0);
        return super.list(wrapper);
    }

}

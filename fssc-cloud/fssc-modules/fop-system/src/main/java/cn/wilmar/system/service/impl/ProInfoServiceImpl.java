package cn.wilmar.system.service.impl;

import java.util.*;

import cn.hutool.core.lang.Snowflake;
import cn.wilmar.system.domain.*;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.RPA;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.system.mapper.ProInfoMapper;
import cn.wilmar.system.service.IProInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 机器人监控平台Service业务层处理
 *
 * @author lujunda
 * @date 2024-12-02
 */
@Service
public class ProInfoServiceImpl extends ServiceImpl<ProInfoMapper, ProInfo> implements IProInfoService
{
    @Autowired
    private ProInfoMapper proInfoMapper;

    private static final Logger log = LoggerFactory.getLogger(ProInfoServiceImpl.class);

    /**
     * 根据id查询
     *
     * @param projectId 机器人监控平台主键
     * @return 机器人监控平台
     */
    @Override
    public ProInfo selectProInfoByProjectId(String projectId) {
        ProInfo proInfo=proInfoMapper.selectProInfoByProjectId(projectId);
        String projectId1=proInfo.getProjectId();
        proInfo.setProInfos(proInfoMapper.getFileDatas(projectId1));
        return proInfo;
    }

    /**
     * 查询列表
     *
     * @param proInfo 机器人监控平台
     * @return 机器人监控平台
     */
    @Override
    public List<ProInfo> selectProInfoList(ProInfo proInfo) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<ProInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(proInfo.getXxx()), ProInfo::getXxx, proInfo.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return proInfoMapper.selectProInfoList(proInfo);
    }

    /**
     * 新增
     *
     * @param proInfo 机器人监控平台
     * @return 结果
     */
    @Transactional
    @Override
    public int insertProInfo(ProInfo proInfo) {
        proInfo.setCreateTime(DateUtils.getNowDate());
        proInfo.setCreateBy(SecurityUtils.getUsername());
        Snowflake snowflake = new Snowflake();
        String code = "P"+snowflake.nextIdStr();    //用雪花算法生成唯一code
        proInfo.setProjectCode(code);
        //把数据插到数据库内（projctId已经生成）
        int rows = proInfoMapper.insertProInfo(proInfo);
        insertProjectRecord(proInfo);
        //根据查找到的projectCode再去取出已经插入project_info表格的project_id
        String projectId = proInfoMapper.selectProInfoByProjectCode(proInfo.getProjectCode());
        List<ProjectInfoFile> ProInfos = proInfo.getProInfos();
        for (ProjectInfoFile ProjectInfo : ProInfos) {
            ProjectInfo.setProjectId(projectId);
            ProjectInfo.setProjectId(ProjectInfo.getProjectId());
            proInfoMapper.addFile(ProjectInfo);
        }
        return rows;
    }

    /**
     * 修改
     *
     * @param proInfo 机器人监控平台
     * @return 结果
     */
    @Override
    public int updateProInfo(ProInfo proInfo)
    {
        proInfo.setUpdateTime(DateUtils.getNowDate());
        return proInfoMapper.updateProInfo(proInfo);
    }

    /**
     * 批量删除
     *
     * @param projectIds 需要删除的机器人监控平台主键
     * @return 结果
     */
    @Override
    public int deleteProInfoByProjectIds(String[] projectIds)
    {
        return proInfoMapper.deleteProInfoByProjectIds(projectIds);
    }

    /**
     * 删除单个
     *
     * @param projectId 机器人监控平台主键
     * @return 结果
     */
    @Override
    public boolean deleteProInfoByProjectId(Long projectId)
    {
        return super.removeById(projectId);
    }

    /**
     * 新增项目运行记录信息
     *
     * @param proInfo RPA机器人监控平台对象
     */
    public void insertProjectRecord(ProInfo proInfo)
    {
        List<ProjectRecord> projectRecordList = proInfo.getProjectRecordList();
        String projectId = proInfo.getProjectId();
        if (StringUtils.isNotNull(projectRecordList))
        {
            List<ProjectRecord> list = new ArrayList<ProjectRecord>();
            for (ProjectRecord projectRecord : projectRecordList)
            {
                projectRecord.setProjectId(projectId);
                list.add(projectRecord);
            }
            if (list.size() > 0)
            {
                proInfoMapper.batchProjectRecord(list);
            }
        }
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importProInfo(List<ProInfo> dataList, boolean updateSupport, String operName)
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

    /**
     * 文件上传
     *
     * @param projectInfoFiles projectInfoFiles列表
     * @return 空值
     */
    @Override
    public void addFile(List<ProjectInfoFile> projectInfoFiles) {
        for (ProjectInfoFile proInfoFile : projectInfoFiles) {
//            proInfoFile.setCreateTime(DateUtils.getNowDate());
//            proInfoFile.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
            //String id = proInfo.getProjectId();
            proInfoMapper.addFile(proInfoFile);
        }
    }


    /**
     * 文件删除
     *
     * @param id 主表的projectId
     * @return 空值
     */
    @Override
    public void delFile(String id) {
        proInfoMapper.delFile(id);
    }

    /**
     * 动态筛选值
     *
     * @return 满足条件的值
     */
    @Override
    public List<Map<String, Object>> listSelectProInfo(String transactionDtName, String transactionIdName, String transactionNumber) {
        return proInfoMapper.listSelectProInfo(transactionDtName, transactionIdName, transactionNumber);
    }

    /**
     * 提交
     *
     * @return 提交表单值
     */
    @Override
    @Transactional
    public boolean submitUserMaintain(String transactionDtName, String transactionIdName, String transactionNumber, List<Map<String, Object>> nodeData) {
        if (nodeData == null || nodeData.isEmpty()) {
            log.error("nodeData is null or empty");
            return false;
        }

        for (Map<String, Object> node : nodeData) {
            if (node == null || node.isEmpty()) {
                log.error("node is null or empty");
                continue;
            }

            String columnName = (String) node.keySet().iterator().next();
            Object columnValue = node.get(columnName);

            // 执行动态更新操作
            int updatedRows = proInfoMapper.dynamicUpdate(transactionDtName, transactionIdName, transactionNumber, columnName, columnValue);
            if (updatedRows == 0) {
                log.error("No rows updated for column: {}, value: {}", columnName, columnValue);
                return false; // 如果没有更新到任何行，返回失败
            }
        }
        return true;
    }

    /**
     * 动态获取列名
     *
     * @return 对应列名的数据对象
     */
    @Override
    public List<Map<String, Object>> listSelectNodeDetail(String projectName) {
        List<Map<String, Object>> resultList = proInfoMapper.listSelectNodeDetail(projectName);

        // 整合结果
        Map<String, Object> resultMap = new HashMap<>();
        for (Map<String, Object> row : resultList) {
            String nodeColName = (String) row.get("node_col_name");
            Object nodeDetail = row.get("node_detail");
            if (nodeColName != null && nodeDetail != null) {
                resultMap.put(nodeColName, nodeDetail);
            }
        }

        // 将结果转换为列表
        List<Map<String, Object>> finalResult = new ArrayList<>();
        finalResult.add(resultMap);
        return finalResult;
    }

}

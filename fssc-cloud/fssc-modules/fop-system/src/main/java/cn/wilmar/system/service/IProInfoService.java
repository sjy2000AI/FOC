package cn.wilmar.system.service;

import java.util.List;
import java.util.Map;

import cn.wilmar.system.domain.ProInfo;
import cn.wilmar.system.domain.ProjectInfoFile;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.datasource.annotation.RPA;

/**
 * 机器人监控平台Service接口
 * 
 * @author lujunda
 * @date 2024-12-02
 */
@RPA
public interface IProInfoService extends IService<ProInfo>
{
    /**
     * 查询
     * 
     * @param projectId 机器人监控平台主键
     * @return 机器人监控平台
     */
    public ProInfo selectProInfoByProjectId(String projectId);

    /**
     * 查询列表
     * 
     * @param proInfo 机器人监控平台
     * @return 机器人监控平台集合
     */
    public List<ProInfo> selectProInfoList(ProInfo proInfo);

    /**
     * 新增
     * 
     * @param proInfo 机器人监控平台
     * @return 结果
     */
    public int insertProInfo(ProInfo proInfo);

    /**
     * 修改
     * 
     * @param proInfo 机器人监控平台
     * @return 结果
     */
    public int updateProInfo(ProInfo proInfo);

    /**
     * 批量删除
     * 
     * @param projectIds 需要删除的机器人监控平台主键集合
     * @return 结果
     */
    public int deleteProInfoByProjectIds(String[] projectIds);

    /**
     * 删除信息
     * 
     * @param projectId 机器人监控平台主键
     * @return 结果
     */
    public boolean deleteProInfoByProjectId(Long projectId);

    /**
     * 导入
     *
     */
    public String importProInfo(List<ProInfo> dataList, boolean updateSupport, String operName);

    /**
     * 文件上传（修改用）
     *
     * @param projectInfoFile ProjectInfoFile列表
     * @return 空值
     */
    void addFile(List<ProjectInfoFile> projectInfoFile);


    /**
     * 文件删除
     *
     * @param id 主表的projectId
     * @return 空值
     */
    void delFile(String id);

    /**
     * 动态执行sql语句
     *
     * @param transactionDtName 目标表名
     * @param transactionIdName 目标表主键名
     * @param transactionNumber 目标表主键值
     * @return sql执行结果
     */
    List<Map<String, Object>> listSelectProInfo(String transactionDtName, String transactionIdName, String transactionNumber);

    boolean submitUserMaintain(String transactionDtName, String transactionIdName, String transactionNumber, List<Map<String, Object>> nodeData);

    List<Map<String, Object>> listSelectNodeDetail(String projectName);
}

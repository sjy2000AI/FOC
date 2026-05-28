package cn.wilmar.system.mapper;

import java.util.List;
import java.util.Map;

import cn.wilmar.system.domain.ProInfo;
import cn.wilmar.system.domain.ProjectInfo;
import cn.wilmar.system.domain.ProjectInfoFile;
import cn.wilmar.system.domain.ProjectRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 机器人监控平台Mapper接口
 * 
 * @author lujunda
 * @date 2024-12-02
 */
public interface ProInfoMapper extends BaseMapper<ProInfo>
{
    /**
     * 查询机器人监控平台
     * 
     * @param projectId 机器人监控平台主键
     * @return 机器人监控平台
     */
    public ProInfo selectProInfoByProjectId(String projectId);

    /**
     * 查询机器人监控平台列表
     * 
     * @param proInfo 机器人监控平台
     * @return 机器人监控平台集合
     */
    public List<ProInfo> selectProInfoList(ProInfo proInfo);

    /**
     * 新增机器人监控平台
     * 
     * @param proInfo 机器人监控平台
     * @return 结果
     */
    public int insertProInfo(ProInfo proInfo);

    /**
     * 修改机器人监控平台
     * 
     * @param proInfo 机器人监控平台
     * @return 结果
     */
    public int updateProInfo(ProInfo proInfo);

    /**
     * 删除机器人监控平台
     * 
     * @param projectId 机器人监控平台主键
     * @return 结果
     */
    public int deleteProInfoByProjectId(Long projectId);

    /**
     * 批量删除机器人监控平台
     * 
     * @param projectIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteProInfoByProjectIds(String[] projectIds);

    /**
     * 批量新增项目运行记录
     *
     * @param list<ProjectRecord> 项目运行记录列表
     * @return 结果
     */
    public int batchProjectRecord(List<ProjectRecord> list);


    /**
     * 文件删除
     *
     * @param id 主表的projectId
     * @return 空值
     */
    void delFile(String id);


    /**
     * 连表查询返回上传保存的相关文件信息
     *
     * @param projectId
     * @return 结果
     */
    List<ProjectInfoFile> getFileDatas(String projectId);

    /**
     * 添加文件方法
     *
     * @param projectInfoFile
     * @return 结果
     */
    void addFile(ProjectInfoFile projectInfoFile);

    /**
     * 根据projectCode查询projectId
     *
     * @param projectCode
     * @return 结果
     */
    String selectProInfoByProjectCode(String projectCode);

    /**
     * 根据条件查询项目信息列表
     *
     * @param transactionDtName    表名
     * @param transactionIdName    列名
     * @param transactionNumber    列值
     * @return 结果
     */
    /**
     * 根据条件查询项目信息列表
     *
     * @param transactionDtName    交易日期名称
     * @param transactionIdName    交易ID名称
     * @param transactionNumber    交易编号
     * @return 结果
     */
    List<Map<String, Object>> listSelectProInfo(@Param("transactionDtName") String transactionDtName,
                                                @Param("transactionIdName") String transactionIdName,
                                                @Param("transactionNumber") String transactionNumber);



    /**
     * 动态更新项目信息
     *
     * @param transactionDtName    表名
     * @param transactionIdName    列名
     * @param transactionNumber    列值
     * @param columnName           要更新的列名
     * @param columnValue          要更新的列值
     * @return 更新结果
     */
    int dynamicUpdate(@Param("transactionDtName") String transactionDtName,
                      @Param("transactionIdName") String transactionIdName,
                      @Param("transactionNumber") String transactionNumber,
                      @Param("columnName") String columnName,
                      @Param("columnValue") Object columnValue);


    @Select("SELECT ni.project_name, ni.node_col_name, ni.node_detail " +
            "FROM node_info ni " +
            "WHERE ni.project_name = #{projectName}")
    List<Map<String, Object>> listSelectNodeDetail(@Param("projectName") String projectName);
}

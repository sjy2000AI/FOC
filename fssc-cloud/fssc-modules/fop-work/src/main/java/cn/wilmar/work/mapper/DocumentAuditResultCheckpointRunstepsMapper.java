package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultCheckpointRunsteps;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 校验点运行步骤Mapper接口
 * 
 * @author kongjie
 * @date 2024-02-23
 */
public interface DocumentAuditResultCheckpointRunstepsMapper extends BaseMapper<DocumentAuditResultCheckpointRunsteps>
{

    void insertsaveBatch(@Param("runstepsList")List<DocumentAuditResultCheckpointRunsteps> runstepsList,@Param("name") String name);

    /**
     * 查询校验点运行步骤
     * 
     * @param id 校验点运行步骤主键
     * @return 校验点运行步骤
     */
    public DocumentAuditResultCheckpointRunsteps selectDocumentAuditResultCheckpointRunstepsById(String id);

    /**
     * 查询校验点运行步骤列表
     * 
     * @param documentAuditResultCheckpointRunsteps 校验点运行步骤
     * @return 校验点运行步骤集合
     */
    public List<DocumentAuditResultCheckpointRunsteps> selectDocumentAuditResultCheckpointRunstepsList(DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps);

    /**
     * 新增校验点运行步骤
     * 
     * @param documentAuditResultCheckpointRunsteps 校验点运行步骤
     * @return 结果
     */
    public int insertDocumentAuditResultCheckpointRunsteps(DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps);

    /**
     * 修改校验点运行步骤
     * 
     * @param documentAuditResultCheckpointRunsteps 校验点运行步骤
     * @return 结果
     */
    public int updateDocumentAuditResultCheckpointRunsteps(DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps);

    /**
     * 删除校验点运行步骤
     * 
     * @param id 校验点运行步骤主键
     * @return 结果
     */
    public int deleteDocumentAuditResultCheckpointRunstepsById(String id);

    /**
     * 批量删除校验点运行步骤
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumentAuditResultCheckpointRunstepsByIds(String[] ids);

    long selectDocumentAuditResultCheckpointRunstepsCount(DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps);

    void removeBatch(@Param("documentNumber")String documentNumber,@Param("pushTimes") Integer pushTimes,@Param("newNameStep") String newNameStep);

    DocumentAuditResultCheckpointRunsteps selectLatestRunstep(@Param("documentNumber")String documentNumber,@Param("pushTimes") Integer pushTimes,@Param("checkpointId") String checkpointId,@Param("runStep") String runStep,@Param("newName") String newName);

    DocumentAuditResultCheckpointRunsteps selectIdRunste(@Param("documentNumber")String documentNumber,@Param("pushTimes") Integer pushTimes,@Param("checkpointId")  String checkpointId,@Param("newName")  String newName);
}

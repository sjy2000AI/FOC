package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultCheckpointRunsteps;
import cn.wilmar.work.domain.DocumentAuditResultExpenselineCheckpoint;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 校验点运行步骤Service接口
 * 
 * @author kongjie
 * @date 2024-02-23
 */
public interface IDocumentAuditResultCheckpointRunstepsService extends IService<DocumentAuditResultCheckpointRunsteps>
{
    /**
     * 查询
     * 
     * @param id 校验点运行步骤主键
     * @return 校验点运行步骤
     */
    public DocumentAuditResultCheckpointRunsteps selectDocumentAuditResultCheckpointRunstepsById(String id);

    /**
     * 查询列表
     * 
     * @param documentAuditResultCheckpointRunsteps 校验点运行步骤
     * @return 校验点运行步骤集合
     */
    public long selectDocumentAuditResultCheckpointRunstepsCount(DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps);
    public List<DocumentAuditResultCheckpointRunsteps> selectDocumentAuditResultCheckpointRunstepsList(DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps);

    /**
     * 新增
     * 
     * @param documentAuditResultCheckpointRunsteps 校验点运行步骤
     * @return 结果
     */
    public boolean insertDocumentAuditResultCheckpointRunsteps(DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps);

    /**
     * 修改
     * 
     * @param documentAuditResultCheckpointRunsteps 校验点运行步骤
     * @return 结果
     */
    public boolean updateDocumentAuditResultCheckpointRunsteps(DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的校验点运行步骤主键集合
     * @return 结果
     */
    public boolean deleteDocumentAuditResultCheckpointRunstepsByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 校验点运行步骤主键
     * @return 结果
     */
    public boolean deleteDocumentAuditResultCheckpointRunstepsById(String id);

    /**
     * 导入
     *
     */
    public String importDocumentAuditResultCheckpointRunsteps(List<DocumentAuditResultCheckpointRunsteps> dataList, boolean updateSupport, String operName);

    boolean isAlreadyExists(String documentNumber, Integer pushTimes);

    void insertsaveBatch(List<DocumentAuditResultCheckpointRunsteps> runstepsList, String newName);
}

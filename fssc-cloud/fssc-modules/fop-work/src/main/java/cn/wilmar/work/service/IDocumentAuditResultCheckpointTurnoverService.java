package cn.wilmar.work.service;

import cn.wilmar.work.domain.DocumentAuditResultCheckpointTurnover;
import cn.wilmar.work.domain.DocumentAuditResultExpenselineCheckpoint;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 审核结果2.2-校验点记录Service接口
 * 
 * @author kongjie
 * @date 2024-02-27
 */
public interface IDocumentAuditResultCheckpointTurnoverService extends IService<DocumentAuditResultCheckpointTurnover>
{
    public List<DocumentAuditResultCheckpointTurnover> listByDocumentCurrentNode(String documentNumber, Integer pushTimes, String bussNodeId);
    /**
     * 查询
     * 
     * @param id 审核结果2.2-校验点记录主键
     * @return 审核结果2.2-校验点记录
     */
    public DocumentAuditResultCheckpointTurnover selectDocumentAuditResultCheckpointTurnoverById(String id);

    /**
     * 查询列表
     * 
     * @param documentAuditResultCheckpointTurnover 审核结果2.2-校验点记录
     * @return 审核结果2.2-校验点记录集合
     */
    public long selectDocumentAuditResultCheckpointTurnoverCount(DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover);
    public List<DocumentAuditResultCheckpointTurnover> selectDocumentAuditResultCheckpointTurnoverList(DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover);

    /**
     * 新增
     * 
     * @param documentAuditResultCheckpointTurnover 审核结果2.2-校验点记录
     * @return 结果
     */
    public boolean insertDocumentAuditResultCheckpointTurnover(DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover);

    /**
     * 修改
     * 
     * @param documentAuditResultCheckpointTurnover 审核结果2.2-校验点记录
     * @return 结果
     */
    public boolean updateDocumentAuditResultCheckpointTurnover(DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的审核结果2.2-校验点记录主键集合
     * @return 结果
     */
    public boolean deleteDocumentAuditResultCheckpointTurnoverByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 审核结果2.2-校验点记录主键
     * @return 结果
     */
    public boolean deleteDocumentAuditResultCheckpointTurnoverById(String id);

    /**
     * 导入
     *
     */
    public String importDocumentAuditResultCheckpointTurnover(List<DocumentAuditResultCheckpointTurnover> dataList, boolean updateSupport, String operName);

    /**
     * commit记录存到checkpoint子表中
     * @author kongjie
     */
    public void saveCheckpointTurnover(List<DocumentAuditResultExpenselineCheckpoint> commitList, String documentNumber, Integer pushTimes);

    /**
     * 根据 单据号+轮次+节点 清理校验点流转记录
     * @param documentNumber
     * @param pushTimes
     * @param currentNodeId
     */
    public void clearCheckpoitTurnoverNodeId(String documentNumber, Integer pushTimes, String currentNodeId);


    List<DocumentAuditResultCheckpointTurnover> getBack(String documentNumber, Integer pushTimes);
}

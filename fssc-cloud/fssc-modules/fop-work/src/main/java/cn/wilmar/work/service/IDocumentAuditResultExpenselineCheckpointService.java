package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultExpenselineCheckpoint;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 审核结果2.1-校验点Service接口
 *
 * @author kongjie
 * @date 2024-01-14
 */
public interface IDocumentAuditResultExpenselineCheckpointService extends IService<DocumentAuditResultExpenselineCheckpoint>
{
    public List<DocumentAuditResultExpenselineCheckpoint> listByDocumetNumber(String documentNumber, Integer pushTimes);

    /**
     * 查询审核结果2.1-校验点
     *
     * @param id 审核结果2.1-校验点主键
     * @return 审核结果2.1-校验点
     */
    public DocumentAuditResultExpenselineCheckpoint selectDocumentAuditResultExpenselineCheckpointById(String id);

    /**
     * 查询审核结果2.1-校验点列表
     *
     * @param documentAuditResultExpenselineCheckpoint 审核结果2.1-校验点
     * @return 审核结果2.1-校验点集合
     */
    // 审核界面用
    public List<DocumentAuditResultExpenselineCheckpoint> selectDocumentAuditResultExpenselineCheckpointList(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint, Boolean isAll);
    // 校验点列表用
    public long selectCheckpointListAllTurnoverCount(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint);
    public List<DocumentAuditResultExpenselineCheckpoint> selectCheckpointListAllTurnover(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint);

    /**
     * 新增审核结果2.1-校验点
     *
     * @param documentAuditResultExpenselineCheckpoint 审核结果2.1-校验点
     * @return 结果
     */
    public int insertDocumentAuditResultExpenselineCheckpoint(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint);

    /**
     * 修改审核结果2.1-校验点
     *
     * @param documentAuditResultExpenselineCheckpoint 审核结果2.1-校验点
     * @return 结果
     */
    public int updateDocumentAuditResultExpenselineCheckpoint(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint);

    /**
     * 批量删除审核结果2.1-校验点
     *
     * @param ids 需要删除的审核结果2.1-校验点主键集合
     * @return 结果
     */
    public int deleteDocumentAuditResultExpenselineCheckpointByIds(String[] ids);

    /**
     * 删除审核结果2.1-校验点信息
     *
     * @param id 审核结果2.1-校验点主键
     * @return 结果
     */
    public int deleteDocumentAuditResultExpenselineCheckpointById(String id);

    /**
     * 导入审核结果2.1-校验点
     *
     */
    public String importDocumentAuditResultExpenselineCheckpoint(List<DocumentAuditResultExpenselineCheckpoint> dataList, boolean updateSupport, String operName);

    /**
     * 根据 documentId和itemNo修改校验点的项目字段
     */
    int updateProjectByExpenseLine(String documentId, String itemNo, String project);

    /**
     * 查询 is_pass为null的数据
     * @return
     */
    List<DocumentAuditResultExpenselineCheckpoint> selectNoPassList(String documnetNumber);

    boolean isAlreadyExists(String documentNumber, Integer pushTimes);

    /**
     * 重置校验点审批状态（转单重置）
     */
    void resetCheckPointComm(String documentNumber, Integer pushTimes, String bussNodeId);

    /**
     * 重置校验点审批意见(根据节点)(异步方法)
     * @param documentNumber 单据号
     * @param pushTimes 轮次
     * @return 是否成功
     */
    public Boolean resetCheckpointComments(String documentNumber, Integer pushTimes);

    /**
     * 获取折叠的校验点数量
     * @return
     */
    long selectCheckpointListFoldCount(String documentNumber, Integer pushTimes);

    /**
     * 获取展开的校验点数量
     * @return
     */
    long selectCheckpointListUnFoldCount(String documentNumber, Integer pushTimes);
}

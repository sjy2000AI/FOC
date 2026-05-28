package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultExpenselineCheckpoint;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 审核结果2.1-校验点Mapper接口
 * 
 * @author kongjie
 * @date 2024-01-14
 */
public interface DocumentAuditResultExpenselineCheckpointMapper extends BaseMapper<DocumentAuditResultExpenselineCheckpoint>
{
    /**
     * 查询审核结果2.1-校验点
     * 
     * @param id 审核结果2.1-校验点主键
     * @return 审核结果2.1-校验点
     */
    public DocumentAuditResultExpenselineCheckpoint selectDocumentAuditResultExpenselineCheckpointById(String id);

    /**
     * 查询审核结果2.1-校验点列表(审核界面使用)
     * 
     * @param documentAuditResultExpenselineCheckpoint 审核结果2.1-校验点
     * @return 审核结果2.1-校验点集合
     */
    public List<DocumentAuditResultExpenselineCheckpoint> selectDocumentAuditResultExpenselineCheckpointList(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint);

    /**
     * 我的已办界面使用
     * @param documentAuditResultExpenselineCheckpoint
     * @return
     */
    public List<DocumentAuditResultExpenselineCheckpoint> selectDocumentAuditResultExpenselineCheckpointListAll(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint);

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
     * 删除审核结果2.1-校验点
     * 
     * @param id 审核结果2.1-校验点主键
     * @return 结果
     */
    public int deleteDocumentAuditResultExpenselineCheckpointById(String id);

    /**
     * 批量删除审核结果2.1-校验点
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumentAuditResultExpenselineCheckpointByIds(String[] ids);

    List<DocumentAuditResultExpenselineCheckpoint> selectNoPassList(String documnetNumber);

    /**
     * 一审、二审节点重置校验点意见
     * @return
     */
    int resetCommNodeOneTwo(@Param("documentNumber") String documentNumber, @Param("pushTimes") Integer pushTimes);

    long selectDocumentAuditResultExpenselineCheckpointListAllCount(DocumentAuditResultExpenselineCheckpoint documentAuditResultExpenselineCheckpoint);
}

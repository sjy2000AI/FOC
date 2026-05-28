package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultCheckpointTurnover;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 审核结果2.2-校验点记录Mapper接口
 * 
 * @author kongjie
 * @date 2024-02-27
 */
public interface DocumentAuditResultCheckpointTurnoverMapper extends BaseMapper<DocumentAuditResultCheckpointTurnover>
{
    /**
     * 查询审核结果2.2-校验点记录
     * 
     * @param id 审核结果2.2-校验点记录主键
     * @return 审核结果2.2-校验点记录
     */
    public DocumentAuditResultCheckpointTurnover selectDocumentAuditResultCheckpointTurnoverById(String id);

    /**
     * 查询审核结果2.2-校验点记录列表
     * 
     * @param documentAuditResultCheckpointTurnover 审核结果2.2-校验点记录
     * @return 审核结果2.2-校验点记录集合
     */
    public List<DocumentAuditResultCheckpointTurnover> selectDocumentAuditResultCheckpointTurnoverList(DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover);

    /**
     * 新增审核结果2.2-校验点记录
     * 
     * @param documentAuditResultCheckpointTurnover 审核结果2.2-校验点记录
     * @return 结果
     */
    public int insertDocumentAuditResultCheckpointTurnover(DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover);

    /**
     * 修改审核结果2.2-校验点记录
     * 
     * @param documentAuditResultCheckpointTurnover 审核结果2.2-校验点记录
     * @return 结果
     */
    public int updateDocumentAuditResultCheckpointTurnover(DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover);

    /**
     * 删除审核结果2.2-校验点记录
     * 
     * @param id 审核结果2.2-校验点记录主键
     * @return 结果
     */
    public int deleteDocumentAuditResultCheckpointTurnoverById(String id);

    /**
     * 批量删除审核结果2.2-校验点记录
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumentAuditResultCheckpointTurnoverByIds(String[] ids);

    long selectDocumentAuditResultCheckpointTurnoverCount(DocumentAuditResultCheckpointTurnover documentAuditResultCheckpointTurnover);
}

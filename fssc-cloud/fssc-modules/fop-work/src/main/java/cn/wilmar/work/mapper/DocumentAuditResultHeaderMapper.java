package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultHeader;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 审核结果-单据头信息Mapper接口
 * 
 * @author kongjie
 * @date 2023-12-28
 */
public interface DocumentAuditResultHeaderMapper extends BaseMapper<DocumentAuditResultHeader>
{
    /**
     * 查询审核结果-单据头信息
     * 
     * @param id 审核结果-单据头信息主键
     * @return 审核结果-单据头信息
     */
    public DocumentAuditResultHeader selectDocumentAuditResultHeaderById(String id);

    /**
     * 查询审核结果-单据头信息列表
     * 
     * @param documentAuditResultHeader 审核结果-单据头信息
     * @return 审核结果-单据头信息集合
     */
    public List<DocumentAuditResultHeader> selectDocumentAuditResultHeaderList(DocumentAuditResultHeader documentAuditResultHeader);

    /**
     * 新增审核结果-单据头信息
     * 
     * @param documentAuditResultHeader 审核结果-单据头信息
     * @return 结果
     */
    public int insertDocumentAuditResultHeader(DocumentAuditResultHeader documentAuditResultHeader);

    /**
     * 修改审核结果-单据头信息
     * 
     * @param documentAuditResultHeader 审核结果-单据头信息
     * @return 结果
     */
    public int updateDocumentAuditResultHeader(DocumentAuditResultHeader documentAuditResultHeader);

    /**
     * 删除审核结果-单据头信息
     * 
     * @param id 审核结果-单据头信息主键
     * @return 结果
     */
    public int deleteDocumentAuditResultHeaderById(String id);

    /**
     * 批量删除审核结果-单据头信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumentAuditResultHeaderByIds(String[] ids);

    long selectDocumentAuditResultHeaderCount(DocumentAuditResultHeader documentAuditResultHeader);
}

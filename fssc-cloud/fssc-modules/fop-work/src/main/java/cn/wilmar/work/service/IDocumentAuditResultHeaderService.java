package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultHeader;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 审核结果-单据头信息Service接口
 * 
 * @author kongjie
 * @date 2023-12-28
 */
public interface IDocumentAuditResultHeaderService extends IService<DocumentAuditResultHeader>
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
    public long selectDocumentAuditResultHeaderCount(DocumentAuditResultHeader documentAuditResultHeader);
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
     * 批量删除审核结果-单据头信息
     * 
     * @param ids 需要删除的审核结果-单据头信息主键集合
     * @return 结果
     */
    public int deleteDocumentAuditResultHeaderByIds(String[] ids);

    /**
     * 删除审核结果-单据头信息信息
     * 
     * @param id 审核结果-单据头信息主键
     * @return 结果
     */
    public int deleteDocumentAuditResultHeaderById(String id);

    /**
     * 导入审核结果-单据头信息
     *
     */
    public String importDocumentAuditResultHeader(List<DocumentAuditResultHeader> dataList, boolean updateSupport, String operName);

    DocumentAuditResultHeader selectByDocumentId(String documentNumber, Integer pushTimes);

    Boolean setBillFlag(String documentId, Integer pushTimes, String billFlag);

    boolean isAlreadyExists(String documentNumber, Integer pushTimes);
}

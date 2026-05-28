package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultExpenselineOcrLink;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 审核结果-交易行与ocr的关系维护Mapper接口
 * 
 * @author kongjie
 * @date 2024-01-02
 */
public interface DocumentAuditResultExpenselineOcrLinkMapper extends BaseMapper<DocumentAuditResultExpenselineOcrLink>
{
    /**
     * 查询审核结果-交易行与ocr的关系维护
     * 
     * @param id 审核结果-交易行与ocr的关系维护主键
     * @return 审核结果-交易行与ocr的关系维护
     */
    public DocumentAuditResultExpenselineOcrLink selectDocumentAuditResultExpenselineOcrLinkById(String id);

    /**
     * 查询审核结果-交易行与ocr的关系维护列表
     * 
     * @param documentAuditResultExpenselineOcrLink 审核结果-交易行与ocr的关系维护
     * @return 审核结果-交易行与ocr的关系维护集合
     */
    public List<DocumentAuditResultExpenselineOcrLink> selectDocumentAuditResultExpenselineOcrLinkList(DocumentAuditResultExpenselineOcrLink documentAuditResultExpenselineOcrLink);

    /**
     * 新增审核结果-交易行与ocr的关系维护
     * 
     * @param documentAuditResultExpenselineOcrLink 审核结果-交易行与ocr的关系维护
     * @return 结果
     */
    public int insertDocumentAuditResultExpenselineOcrLink(DocumentAuditResultExpenselineOcrLink documentAuditResultExpenselineOcrLink);

    /**
     * 修改审核结果-交易行与ocr的关系维护
     * 
     * @param documentAuditResultExpenselineOcrLink 审核结果-交易行与ocr的关系维护
     * @return 结果
     */
    public int updateDocumentAuditResultExpenselineOcrLink(DocumentAuditResultExpenselineOcrLink documentAuditResultExpenselineOcrLink);

    /**
     * 删除审核结果-交易行与ocr的关系维护
     * 
     * @param id 审核结果-交易行与ocr的关系维护主键
     * @return 结果
     */
    public int deleteDocumentAuditResultExpenselineOcrLinkById(String id);

    /**
     * 批量删除审核结果-交易行与ocr的关系维护
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumentAuditResultExpenselineOcrLinkByIds(String[] ids);

    long selectDocumentAuditResultExpenselineOcrLinkCount(DocumentAuditResultExpenselineOcrLink documentAuditResultExpenselineOcrLink);
}

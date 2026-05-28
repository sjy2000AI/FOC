package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultExpenselineOcrLink;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 审核结果-交易行与ocr的关系维护Service接口
 * 
 * @author kongjie
 * @date 2024-01-02
 */
public interface IDocumentAuditResultExpenselineOcrLinkService extends IService<DocumentAuditResultExpenselineOcrLink>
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
    public long selectDocumentAuditResultExpenselineOcrLinkCount(DocumentAuditResultExpenselineOcrLink documentAuditResultExpenselineOcrLink);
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
     * 批量删除审核结果-交易行与ocr的关系维护
     * 
     * @param ids 需要删除的审核结果-交易行与ocr的关系维护主键集合
     * @return 结果
     */
    public int deleteDocumentAuditResultExpenselineOcrLinkByIds(String[] ids);

    /**
     * 删除审核结果-交易行与ocr的关系维护信息
     * 
     * @param id 审核结果-交易行与ocr的关系维护主键
     * @return 结果
     */
    public int deleteDocumentAuditResultExpenselineOcrLinkById(String id);

    /**
     * 导入审核结果-交易行与ocr的关系维护
     *
     */
    public String importDocumentAuditResultExpenselineOcrLink(List<DocumentAuditResultExpenselineOcrLink> dataList, boolean updateSupport, String operName);

    boolean isAlreadyExists(String documentNumber, Integer pushTimes);
}

package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultExpenseline;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 审核结果2-交易明细行Service接口
 * 
 * @author kongjie
 * @date 2023-12-29
 */
public interface IDocumentAuditResultExpenselineService extends IService<DocumentAuditResultExpenseline>
{
    /**
     * 查询审核结果2-交易明细行
     * 
     * @param id 审核结果2-交易明细行主键
     * @return 审核结果2-交易明细行
     */
    public DocumentAuditResultExpenseline selectDocumentAuditResultExpenselineById(String id);

    DocumentAuditResultExpenseline selectDocumentAuditResultExpenselineByItemNo(String documentNumber, String itemNo, Integer pushTimes);


    /**
     * 查询审核结果2-交易明细行列表
     * 
     * @param documentAuditResultExpenseline 审核结果2-交易明细行
     * @return 审核结果2-交易明细行集合
     */
    public long selectDocumentAuditResultExpenselineCount(DocumentAuditResultExpenseline documentAuditResultExpenseline);
    public List<DocumentAuditResultExpenseline> selectDocumentAuditResultExpenselineList(DocumentAuditResultExpenseline documentAuditResultExpenseline);

    /**
     * 导入审核结果2-交易明细行
     *
     */
    public String importDocumentAuditResultExpenseline(List<DocumentAuditResultExpenseline> dataList, boolean updateSupport, String operName);

    boolean isAlreadyExists(String documentNumber, Integer pushTimes);

    void insertsaveBatch(List<DocumentAuditResultExpenseline> expenselineList, String newNameExpense);
}

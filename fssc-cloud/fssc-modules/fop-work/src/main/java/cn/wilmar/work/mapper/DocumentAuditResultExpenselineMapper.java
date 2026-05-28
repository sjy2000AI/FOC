package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultExpenseline;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 审核结果2-交易明细行Mapper接口
 * 
 * @author kongjie
 * @date 2023-12-29
 */
public interface DocumentAuditResultExpenselineMapper extends BaseMapper<DocumentAuditResultExpenseline>
{
    /**
     * 查询审核结果2-交易明细行
     * 
     * @param id 审核结果2-交易明细行主键
     * @return 审核结果2-交易明细行
     */
    public DocumentAuditResultExpenseline selectDocumentAuditResultExpenselineById(String id);

    /**
     * 查询审核结果2-交易明细行列表
     * 
     * @param documentAuditResultExpenseline 审核结果2-交易明细行
     * @return 审核结果2-交易明细行集合
     */
    public List<DocumentAuditResultExpenseline> selectDocumentAuditResultExpenselineList(DocumentAuditResultExpenseline documentAuditResultExpenseline);

    /**
     * 新增审核结果2-交易明细行
     * 
     * @param documentAuditResultExpenseline 审核结果2-交易明细行
     * @return 结果
     */
    public int insertDocumentAuditResultExpenseline(DocumentAuditResultExpenseline documentAuditResultExpenseline);

    /**
     * 修改审核结果2-交易明细行
     * 
     * @param documentAuditResultExpenseline 审核结果2-交易明细行
     * @return 结果
     */
    public int updateDocumentAuditResultExpenseline(DocumentAuditResultExpenseline documentAuditResultExpenseline);

    /**
     * 删除审核结果2-交易明细行
     * 
     * @param id 审核结果2-交易明细行主键
     * @return 结果
     */
    public int deleteDocumentAuditResultExpenselineById(String id);

    /**
     * 批量删除审核结果2-交易明细行
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumentAuditResultExpenselineByIds(String[] ids);

    long selectDocumentAuditResultExpenselineCount(DocumentAuditResultExpenseline documentAuditResultExpenseline);

    void insertsaveBatch(@Param("expenselineList")List<DocumentAuditResultExpenseline> expenselineList,@Param("newNameExpense") String newNameExpense);

    DocumentAuditResultExpenseline selectExpense(@Param("documentNumber")String documentNumber,@Param("pushTimes") Integer pushTimes,@Param("itemNo") String itemNo,@Param("newNameExpense") String newNameExpense);

    void removeBatch(@Param("documentNumber")String documentNumber, @Param("pushTimes")Integer pushTimes,@Param("newNameExpense") String newNameExpense);
}

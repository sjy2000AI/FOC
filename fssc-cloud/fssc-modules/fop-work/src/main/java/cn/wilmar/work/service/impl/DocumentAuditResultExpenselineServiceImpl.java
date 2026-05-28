package cn.wilmar.work.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.DocumentAuditResultExpenselineMapper;
import cn.wilmar.work.domain.DocumentAuditResultExpenseline;
import cn.wilmar.work.service.IDocumentAuditResultExpenselineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 审核结果2-交易明细行Service业务层处理
 * 
 * @author kongjie
 * @date 2023-12-29
 */
@Service
public class DocumentAuditResultExpenselineServiceImpl extends ServiceImpl<DocumentAuditResultExpenselineMapper, DocumentAuditResultExpenseline> implements IDocumentAuditResultExpenselineService
{
    @Autowired
    private DocumentAuditResultExpenselineMapper documentAuditResultExpenselineMapper;

    private static final Logger log = LoggerFactory.getLogger(DocumentAuditResultExpenselineServiceImpl.class);

    /**
     * 查询审核结果2-交易明细行
     * 
     * @param id 审核结果2-交易明细行主键
     * @return 审核结果2-交易明细行
     */
    @Slave
    @Override
    public DocumentAuditResultExpenseline selectDocumentAuditResultExpenselineById(String id) {
        return documentAuditResultExpenselineMapper.selectDocumentAuditResultExpenselineById(id);
    }

    @Slave
    @Override
    public DocumentAuditResultExpenseline selectDocumentAuditResultExpenselineByItemNo(String documentNumber, String itemNo, Integer pushTimes) {
        LambdaQueryWrapper<DocumentAuditResultExpenseline> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentAuditResultExpenseline::getItemNo, itemNo)
                .eq(DocumentAuditResultExpenseline::getDocumentId, documentNumber)
                .eq(DocumentAuditResultExpenseline::getPushTimes, pushTimes)
                .orderByDesc(DocumentAuditResultExpenseline::getCreateTime)
                .last("limit 1");
        DocumentAuditResultExpenseline documentAuditResultExpenseline = documentAuditResultExpenselineMapper.selectOne(wrapper);
        return documentAuditResultExpenseline;
    }

    @Slave
    @Override
    public long selectDocumentAuditResultExpenselineCount(DocumentAuditResultExpenseline documentAuditResultExpenseline) {
        return documentAuditResultExpenselineMapper.selectDocumentAuditResultExpenselineCount(documentAuditResultExpenseline);
    }

    /**
     * 查询审核结果2-交易明细行列表
     * 
     * @param documentAuditResultExpenseline 审核结果2-交易明细行
     * @return 审核结果2-交易明细行
     */
    @Slave
    @Override
    public List<DocumentAuditResultExpenseline> selectDocumentAuditResultExpenselineList(DocumentAuditResultExpenseline documentAuditResultExpenseline) {
        return documentAuditResultExpenselineMapper.selectDocumentAuditResultExpenselineList(documentAuditResultExpenseline);
    }

    /**
     * 导入审核结果2-交易明细行数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importDocumentAuditResultExpenseline(List<DocumentAuditResultExpenseline> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public boolean isAlreadyExists(String documentNumber, Integer pushTimes) {
        LambdaQueryWrapper<DocumentAuditResultExpenseline> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentAuditResultExpenseline::getDocumentId, documentNumber)
                .eq(DocumentAuditResultExpenseline::getPushTimes, pushTimes);
        List<DocumentAuditResultExpenseline> dataList = documentAuditResultExpenselineMapper.selectList(wrapper);
        return (dataList!=null && !dataList.isEmpty());
    }

    @Override
    public void insertsaveBatch(List<DocumentAuditResultExpenseline> expenselineList, String newNameExpense) {
        documentAuditResultExpenselineMapper.insertsaveBatch(expenselineList,newNameExpense);
    }


    public DocumentAuditResultExpenseline getExpense(String documentNumber, Integer pushTimes, String itemNo, String newNameExpense) {
        return documentAuditResultExpenselineMapper.selectExpense(documentNumber,pushTimes,itemNo,newNameExpense);
    }

    public void removeBatch(String documentNumber, Integer pushTimes, String newNameExpense) {
        documentAuditResultExpenselineMapper.removeBatch(documentNumber,pushTimes,newNameExpense);
    }
}

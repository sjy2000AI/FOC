package cn.wilmar.work.service.impl;

import java.util.List;

import cn.wilmar.work.domain.DocumentAuditResultCheckpointRunsteps;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.DocumentAuditResultExpenselineOcrLinkMapper;
import cn.wilmar.work.domain.DocumentAuditResultExpenselineOcrLink;
import cn.wilmar.work.service.IDocumentAuditResultExpenselineOcrLinkService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 审核结果-交易行与ocr的关系维护Service业务层处理
 * 
 * @author kongjie
 * @date 2024-01-02
 */
@Service
public class DocumentAuditResultExpenselineOcrLinkServiceImpl extends ServiceImpl<DocumentAuditResultExpenselineOcrLinkMapper, DocumentAuditResultExpenselineOcrLink> implements IDocumentAuditResultExpenselineOcrLinkService
{
    @Autowired
    private DocumentAuditResultExpenselineOcrLinkMapper documentAuditResultExpenselineOcrLinkMapper;


    /**
     * 查询审核结果-交易行与ocr的关系维护
     * 
     * @param id 审核结果-交易行与ocr的关系维护主键
     * @return 审核结果-交易行与ocr的关系维护
     */
    @Slave
    @Override
    public DocumentAuditResultExpenselineOcrLink selectDocumentAuditResultExpenselineOcrLinkById(String id) {
        return documentAuditResultExpenselineOcrLinkMapper.selectDocumentAuditResultExpenselineOcrLinkById(id);
    }

    @Slave
    @Override
    public long selectDocumentAuditResultExpenselineOcrLinkCount(DocumentAuditResultExpenselineOcrLink documentAuditResultExpenselineOcrLink) {
        return documentAuditResultExpenselineOcrLinkMapper.selectDocumentAuditResultExpenselineOcrLinkCount(documentAuditResultExpenselineOcrLink);
    }

    /**
     * 查询审核结果-交易行与ocr的关系维护列表
     * 
     * @param documentAuditResultExpenselineOcrLink 审核结果-交易行与ocr的关系维护
     * @return 审核结果-交易行与ocr的关系维护
     */
    @Slave
    @Override
    public List<DocumentAuditResultExpenselineOcrLink> selectDocumentAuditResultExpenselineOcrLinkList(DocumentAuditResultExpenselineOcrLink documentAuditResultExpenselineOcrLink) {
        return documentAuditResultExpenselineOcrLinkMapper.selectDocumentAuditResultExpenselineOcrLinkList(documentAuditResultExpenselineOcrLink);
    }

    /**
     * 新增审核结果-交易行与ocr的关系维护
     * 
     * @param documentAuditResultExpenselineOcrLink 审核结果-交易行与ocr的关系维护
     * @return 结果
     */
    @Override
    public int insertDocumentAuditResultExpenselineOcrLink(DocumentAuditResultExpenselineOcrLink documentAuditResultExpenselineOcrLink) {
        documentAuditResultExpenselineOcrLink.setCreateTime(DateUtils.getNowDate());
        return documentAuditResultExpenselineOcrLinkMapper.insertDocumentAuditResultExpenselineOcrLink(documentAuditResultExpenselineOcrLink);
    }

    /**
     * 修改审核结果-交易行与ocr的关系维护
     * 
     * @param documentAuditResultExpenselineOcrLink 审核结果-交易行与ocr的关系维护
     * @return 结果
     */
    @Override
    public int updateDocumentAuditResultExpenselineOcrLink(DocumentAuditResultExpenselineOcrLink documentAuditResultExpenselineOcrLink)
    {
        documentAuditResultExpenselineOcrLink.setUpdateTime(DateUtils.getNowDate());
        return documentAuditResultExpenselineOcrLinkMapper.updateDocumentAuditResultExpenselineOcrLink(documentAuditResultExpenselineOcrLink);
    }

    /**
     * 批量删除审核结果-交易行与ocr的关系维护
     * 
     * @param ids 需要删除的审核结果-交易行与ocr的关系维护主键
     * @return 结果
     */
    @Override
    public int deleteDocumentAuditResultExpenselineOcrLinkByIds(String[] ids)
    {
        return documentAuditResultExpenselineOcrLinkMapper.deleteDocumentAuditResultExpenselineOcrLinkByIds(ids);
    }

    /**
     * 删除审核结果-交易行与ocr的关系维护信息
     * 
     * @param id 审核结果-交易行与ocr的关系维护主键
     * @return 结果
     */
    @Override
    public int deleteDocumentAuditResultExpenselineOcrLinkById(String id)
    {
        return documentAuditResultExpenselineOcrLinkMapper.deleteDocumentAuditResultExpenselineOcrLinkById(id);
    }

    /**
     * 导入审核结果-交易行与ocr的关系维护数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importDocumentAuditResultExpenselineOcrLink(List<DocumentAuditResultExpenselineOcrLink> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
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
        LambdaQueryWrapper<DocumentAuditResultExpenselineOcrLink> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentAuditResultExpenselineOcrLink::getDocumentId, documentNumber)
                .eq(DocumentAuditResultExpenselineOcrLink::getPushTimes, pushTimes);
        List<DocumentAuditResultExpenselineOcrLink> dataList = documentAuditResultExpenselineOcrLinkMapper.selectList(wrapper);
        return (dataList!=null && !dataList.isEmpty());
    }


}

package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultOcrdetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 审核结果-ocr详细数据Mapper接口
 * 
 * @author kongjie
 * @date 2023-12-28
 */
public interface DocumentAuditResultOcrdetailMapper extends BaseMapper<DocumentAuditResultOcrdetail>
{
    /**
     * 查询审核结果-ocr详细数据
     * 
     * @param id 审核结果-ocr详细数据主键
     * @return 审核结果-ocr详细数据
     */
    public DocumentAuditResultOcrdetail selectDocumentAuditResultOcrdetailById(String id);

    /**
     * 查询审核结果-ocr详细数据列表
     * 
     * @param documentAuditResultOcrdetail 审核结果-ocr详细数据
     * @return 审核结果-ocr详细数据集合
     */
    public List<DocumentAuditResultOcrdetail> selectDocumentAuditResultOcrdetailList(DocumentAuditResultOcrdetail documentAuditResultOcrdetail);

    /**
     * 新增审核结果-ocr详细数据
     * 
     * @param documentAuditResultOcrdetail 审核结果-ocr详细数据
     * @return 结果
     */
    public int insertDocumentAuditResultOcrdetail(DocumentAuditResultOcrdetail documentAuditResultOcrdetail);

    /**
     * 修改审核结果-ocr详细数据
     * 
     * @param documentAuditResultOcrdetail 审核结果-ocr详细数据
     * @return 结果
     */
    public int updateDocumentAuditResultOcrdetail(DocumentAuditResultOcrdetail documentAuditResultOcrdetail);

    /**
     * 删除审核结果-ocr详细数据
     * 
     * @param id 审核结果-ocr详细数据主键
     * @return 结果
     */
    public int deleteDocumentAuditResultOcrdetailById(String id);

    /**
     * 批量删除审核结果-ocr详细数据
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumentAuditResultOcrdetailByIds(String[] ids);

    long selectDocumentAuditResultOcrdetailCount(DocumentAuditResultOcrdetail documentAuditResultOcrdetail);
}

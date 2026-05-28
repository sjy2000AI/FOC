package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultOcr;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 审核结果3.1-ocr主数据Mapper接口
 * 
 * @author kongjie
 * @date 2023-12-28
 */
public interface DocumentAuditResultOcrMapper extends BaseMapper<DocumentAuditResultOcr>
{
    /**
     * 查询审核结果3.1-ocr主数据
     * 
     * @param id 审核结果3.1-ocr主数据主键
     * @return 审核结果3.1-ocr主数据
     */
    public DocumentAuditResultOcr selectDocumentAuditResultOcrById(String id);

    /**
     * 查询审核结果3.1-ocr主数据列表
     * 
     * @param documentAuditResultOcr 审核结果3.1-ocr主数据
     * @return 审核结果3.1-ocr主数据集合
     */
    public List<DocumentAuditResultOcr> selectDocumentAuditResultOcrList(DocumentAuditResultOcr documentAuditResultOcr);

    /**
     * 新增审核结果3.1-ocr主数据
     * 
     * @param documentAuditResultOcr 审核结果3.1-ocr主数据
     * @return 结果
     */
    public int insertDocumentAuditResultOcr(DocumentAuditResultOcr documentAuditResultOcr);

    /**
     * 修改审核结果3.1-ocr主数据
     * 
     * @param documentAuditResultOcr 审核结果3.1-ocr主数据
     * @return 结果
     */
    public int updateDocumentAuditResultOcr(DocumentAuditResultOcr documentAuditResultOcr);

    /**
     * 删除审核结果3.1-ocr主数据
     * 
     * @param id 审核结果3.1-ocr主数据主键
     * @return 结果
     */
    public int deleteDocumentAuditResultOcrById(String id);

    /**
     * 批量删除审核结果3.1-ocr主数据
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDocumentAuditResultOcrByIds(String[] ids);
}

package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.DocumentAuditResultOcr;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 审核结果3.1-ocr主数据Service接口
 * 
 * @author kongjie
 * @date 2023-12-28
 */
public interface IDocumentAuditResultOcrService extends IService<DocumentAuditResultOcr>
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
    public long selectDocumentAuditResultOcrCount(DocumentAuditResultOcr documentAuditResultOcr);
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
     * 批量删除审核结果3.1-ocr主数据
     * 
     * @param ids 需要删除的审核结果3.1-ocr主数据主键集合
     * @return 结果
     */
    public int deleteDocumentAuditResultOcrByIds(String[] ids);

    /**
     * 删除审核结果3.1-ocr主数据信息
     * 
     * @param id 审核结果3.1-ocr主数据主键
     * @return 结果
     */
    public int deleteDocumentAuditResultOcrById(String id);

    /**
     * 导入审核结果3.1-ocr主数据
     *
     */
    public String importDocumentAuditResultOcr(List<DocumentAuditResultOcr> dataList, boolean updateSupport, String operName);

    boolean isAlreadyExists(String documentNumber, Integer pushTimes);
}

package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.DocumentRisk;

/**
 * 单据风险等级Service接口
 * 
 * @author kongjie
 * @date 2023-11-20
 */
public interface IDocumentRiskService 
{
    /**
     * 查询单据风险等级
     * 
     * @param id 单据风险等级主键
     * @return 单据风险等级
     */
    public DocumentRisk selectDocumentRiskById(String id);

    /**
     * 查询单据风险等级列表
     * 
     * @param documentRisk 单据风险等级
     * @return 单据风险等级集合
     */
    public List<DocumentRisk> selectDocumentRiskList(DocumentRisk documentRisk);

    /**
     * 新增单据风险等级
     * 
     * @param documentRisk 单据风险等级
     * @return 结果
     */
    public int insertDocumentRisk(DocumentRisk documentRisk);

    /**
     * 修改单据风险等级
     * 
     * @param documentRisk 单据风险等级
     * @return 结果
     */
    public int updateDocumentRisk(DocumentRisk documentRisk);

    /**
     * 批量删除单据风险等级
     * 
     * @param ids 需要删除的单据风险等级主键集合
     * @return 结果
     */
    public int deleteDocumentRiskByIds(String[] ids);

    /**
     * 删除单据风险等级信息
     * 
     * @param id 单据风险等级主键
     * @return 结果
     */
    public int deleteDocumentRiskById(String id);
}

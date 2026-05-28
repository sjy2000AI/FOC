package cn.wilmar.work.service.impl;

import java.util.List;

import cn.wilmar.work.mapper.DocumentRiskMapper;
import cn.wilmar.work.service.IDocumentRiskService;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.domain.DocumentRisk;

/**
 * 单据风险等级Service业务层处理
 * 
 * @author kongjie
 * @date 2023-11-20
 */
@Service
public class DocumentRiskServiceImpl implements IDocumentRiskService
{
    @Autowired
    private DocumentRiskMapper documentRiskMapper;

    /**
     * 查询单据风险等级
     * 
     * @param id 单据风险等级主键
     * @return 单据风险等级
     */
    @Slave
    @Override
    public DocumentRisk selectDocumentRiskById(String id)
    {
        return documentRiskMapper.selectDocumentRiskById(id);
    }

    /**
     * 查询单据风险等级列表
     * 
     * @param documentRisk 单据风险等级
     * @return 单据风险等级
     */
    @Slave
    @Override
    public List<DocumentRisk> selectDocumentRiskList(DocumentRisk documentRisk)
    {
        return documentRiskMapper.selectDocumentRiskList(documentRisk);
    }

    /**
     * 新增单据风险等级
     * 
     * @param documentRisk 单据风险等级
     * @return 结果
     */
    @Override
    public int insertDocumentRisk(DocumentRisk documentRisk)
    {
        documentRisk.setCreateTime(DateUtils.getNowDate());
        return documentRiskMapper.insertDocumentRisk(documentRisk);
    }

    /**
     * 修改单据风险等级
     * 
     * @param documentRisk 单据风险等级
     * @return 结果
     */
    @Override
    public int updateDocumentRisk(DocumentRisk documentRisk)
    {
        documentRisk.setUpdateTime(DateUtils.getNowDate());
        return documentRiskMapper.updateDocumentRisk(documentRisk);
    }

    /**
     * 批量删除单据风险等级
     * 
     * @param ids 需要删除的单据风险等级主键
     * @return 结果
     */
    @Override
    public int deleteDocumentRiskByIds(String[] ids)
    {
        return documentRiskMapper.deleteDocumentRiskByIds(ids);
    }

    /**
     * 删除单据风险等级信息
     * 
     * @param id 单据风险等级主键
     * @return 结果
     */
    @Override
    public int deleteDocumentRiskById(String id)
    {
        return documentRiskMapper.deleteDocumentRiskById(id);
    }
}

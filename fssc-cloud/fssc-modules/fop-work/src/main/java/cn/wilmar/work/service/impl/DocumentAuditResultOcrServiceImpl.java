package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.DocumentAuditResultOcr;
import cn.wilmar.work.mapper.DocumentAuditResultOcrMapper;
import cn.wilmar.work.service.IDocumentAuditResultOcrService;
import cn.wilmar.work.util.EmptyUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 审核结果3.1-ocr主数据Service业务层处理
 * 
 * @author kongjie
 * @date 2023-12-28
 */
@Service
public class DocumentAuditResultOcrServiceImpl extends ServiceImpl<DocumentAuditResultOcrMapper, DocumentAuditResultOcr> implements IDocumentAuditResultOcrService
{
    @Autowired
    private DocumentAuditResultOcrMapper documentAuditResultOcrMapper;

    private static final Logger log = LoggerFactory.getLogger(DocumentAuditResultOcrServiceImpl.class);

    /**
     * 查询审核结果3.1-ocr主数据
     * 
     * @param id 审核结果3.1-ocr主数据主键
     * @return 审核结果3.1-ocr主数据
     */
    @Slave
    @Override
    public DocumentAuditResultOcr selectDocumentAuditResultOcrById(String id) {
        return documentAuditResultOcrMapper.selectDocumentAuditResultOcrById(id);
    }

    @Slave
    @Override
    public long selectDocumentAuditResultOcrCount(DocumentAuditResultOcr documentAuditResultOcr) {
        LambdaQueryWrapper<DocumentAuditResultOcr> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EmptyUtil.isNotEmpty(documentAuditResultOcr.getBusinessId()), DocumentAuditResultOcr::getBusinessId, documentAuditResultOcr.getBusinessId())
                .eq(EmptyUtil.isNotEmpty(documentAuditResultOcr.getPushTimes()), DocumentAuditResultOcr::getPushTimes, documentAuditResultOcr.getPushTimes())
                .eq(EmptyUtil.isNotEmpty(documentAuditResultOcr.getCheckpointId()), DocumentAuditResultOcr::getCheckpointId, documentAuditResultOcr.getCheckpointId());
        return super.count(wrapper);
    }

    /**
     * 查询审核结果3.1-ocr主数据列表
     * 
     * @param documentAuditResultOcr 审核结果3.1-ocr主数据
     * @return 审核结果3.1-ocr主数据
     */
    @Slave
    @Override
    public List<DocumentAuditResultOcr> selectDocumentAuditResultOcrList(DocumentAuditResultOcr documentAuditResultOcr) {
//        return documentAuditResultOcrMapper.selectDocumentAuditResultOcrList(documentAuditResultOcr);
        LambdaQueryWrapper<DocumentAuditResultOcr> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EmptyUtil.isNotEmpty(documentAuditResultOcr.getBusinessId()), DocumentAuditResultOcr::getBusinessId, documentAuditResultOcr.getBusinessId())
                .eq(EmptyUtil.isNotEmpty(documentAuditResultOcr.getPushTimes()), DocumentAuditResultOcr::getPushTimes, documentAuditResultOcr.getPushTimes())
                .eq(EmptyUtil.isNotEmpty(documentAuditResultOcr.getCheckpointId()), DocumentAuditResultOcr::getCheckpointId, documentAuditResultOcr.getCheckpointId());
        return super.list(wrapper);
    }

    /**
     * 新增审核结果3.1-ocr主数据
     * 
     * @param documentAuditResultOcr 审核结果3.1-ocr主数据
     * @return 结果
     */
    @Override
    public int insertDocumentAuditResultOcr(DocumentAuditResultOcr documentAuditResultOcr) {
        documentAuditResultOcr.setCreateTime(DateUtils.getNowDate());
        return documentAuditResultOcrMapper.insertDocumentAuditResultOcr(documentAuditResultOcr);
    }

    /**
     * 修改审核结果3.1-ocr主数据
     * 
     * @param documentAuditResultOcr 审核结果3.1-ocr主数据
     * @return 结果
     */
    @Override
    public int updateDocumentAuditResultOcr(DocumentAuditResultOcr documentAuditResultOcr)
    {
        documentAuditResultOcr.setUpdateTime(DateUtils.getNowDate());
        return documentAuditResultOcrMapper.updateDocumentAuditResultOcr(documentAuditResultOcr);
    }

    /**
     * 批量删除审核结果3.1-ocr主数据
     * 
     * @param ids 需要删除的审核结果3.1-ocr主数据主键
     * @return 结果
     */
    @Override
    public int deleteDocumentAuditResultOcrByIds(String[] ids)
    {
        return documentAuditResultOcrMapper.deleteDocumentAuditResultOcrByIds(ids);
    }

    /**
     * 删除审核结果3.1-ocr主数据信息
     * 
     * @param id 审核结果3.1-ocr主数据主键
     * @return 结果
     */
    @Override
    public int deleteDocumentAuditResultOcrById(String id)
    {
        return documentAuditResultOcrMapper.deleteDocumentAuditResultOcrById(id);
    }

    /**
     * 导入审核结果3.1-ocr主数据数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importDocumentAuditResultOcr(List<DocumentAuditResultOcr> dataList, boolean updateSupport, String operName)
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
        LambdaQueryWrapper<DocumentAuditResultOcr> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentAuditResultOcr::getBusinessId, documentNumber)
                .eq(DocumentAuditResultOcr::getPushTimes, pushTimes);
        List<DocumentAuditResultOcr> dataList = documentAuditResultOcrMapper.selectList(wrapper);
        return (dataList!=null && !dataList.isEmpty());
    }


}

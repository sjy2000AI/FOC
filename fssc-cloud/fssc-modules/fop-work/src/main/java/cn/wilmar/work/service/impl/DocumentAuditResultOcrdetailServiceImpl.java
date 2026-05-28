package cn.wilmar.work.service.impl;

import java.util.List;

import cn.wilmar.work.domain.DocumentAuditResultOcr;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.DocumentAuditResultOcrdetailMapper;
import cn.wilmar.work.domain.DocumentAuditResultOcrdetail;
import cn.wilmar.work.service.IDocumentAuditResultOcrdetailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 审核结果-ocr详细数据Service业务层处理
 * 
 * @author kongjie
 * @date 2023-12-28
 */
@Service
public class DocumentAuditResultOcrdetailServiceImpl extends ServiceImpl<DocumentAuditResultOcrdetailMapper, DocumentAuditResultOcrdetail> implements IDocumentAuditResultOcrdetailService
{
    @Autowired
    private DocumentAuditResultOcrdetailMapper documentAuditResultOcrdetailMapper;

    private static final Logger log = LoggerFactory.getLogger(DocumentAuditResultOcrdetailServiceImpl.class);

    /**
     * 查询审核结果-ocr详细数据
     * 
     * @param id 审核结果-ocr详细数据主键
     * @return 审核结果-ocr详细数据
     */
    @Slave
    @Override
    public DocumentAuditResultOcrdetail selectDocumentAuditResultOcrdetailById(String id) {
        return documentAuditResultOcrdetailMapper.selectDocumentAuditResultOcrdetailById(id);
    }

    @Slave
    @Override
    public long selectDocumentAuditResultOcrdetailCount(DocumentAuditResultOcrdetail documentAuditResultOcrdetail) {
        return documentAuditResultOcrdetailMapper.selectDocumentAuditResultOcrdetailCount(documentAuditResultOcrdetail);
    }

    /**
     * 查询审核结果-ocr详细数据列表
     * 
     * @param documentAuditResultOcrdetail 审核结果-ocr详细数据
     * @return 审核结果-ocr详细数据
     */
    @Slave
    @Override
    public List<DocumentAuditResultOcrdetail> selectDocumentAuditResultOcrdetailList(DocumentAuditResultOcrdetail documentAuditResultOcrdetail) {
        return documentAuditResultOcrdetailMapper.selectDocumentAuditResultOcrdetailList(documentAuditResultOcrdetail);
    }

    /**
     * 新增审核结果-ocr详细数据
     * 
     * @param documentAuditResultOcrdetail 审核结果-ocr详细数据
     * @return 结果
     */
    @Override
    public int insertDocumentAuditResultOcrdetail(DocumentAuditResultOcrdetail documentAuditResultOcrdetail) {
        documentAuditResultOcrdetail.setCreateTime(DateUtils.getNowDate());
        return documentAuditResultOcrdetailMapper.insertDocumentAuditResultOcrdetail(documentAuditResultOcrdetail);
    }

    /**
     * 修改审核结果-ocr详细数据
     * 
     * @param documentAuditResultOcrdetail 审核结果-ocr详细数据
     * @return 结果
     */
    @Override
    public int updateDocumentAuditResultOcrdetail(DocumentAuditResultOcrdetail documentAuditResultOcrdetail)
    {
        documentAuditResultOcrdetail.setUpdateTime(DateUtils.getNowDate());
        return documentAuditResultOcrdetailMapper.updateDocumentAuditResultOcrdetail(documentAuditResultOcrdetail);
    }

    /**
     * 批量删除审核结果-ocr详细数据
     * 
     * @param ids 需要删除的审核结果-ocr详细数据主键
     * @return 结果
     */
    @Override
    public int deleteDocumentAuditResultOcrdetailByIds(String[] ids)
    {
        return documentAuditResultOcrdetailMapper.deleteDocumentAuditResultOcrdetailByIds(ids);
    }

    /**
     * 删除审核结果-ocr详细数据信息
     * 
     * @param id 审核结果-ocr详细数据主键
     * @return 结果
     */
    @Override
    public int deleteDocumentAuditResultOcrdetailById(String id)
    {
        return documentAuditResultOcrdetailMapper.deleteDocumentAuditResultOcrdetailById(id);
    }

    /**
     * 导入审核结果-ocr详细数据数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importDocumentAuditResultOcrdetail(List<DocumentAuditResultOcrdetail> dataList, boolean updateSupport, String operName)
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
        LambdaQueryWrapper<DocumentAuditResultOcrdetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentAuditResultOcrdetail::getDocumentNumber, documentNumber)
                .eq(DocumentAuditResultOcrdetail::getPushTimes, pushTimes);
        List<DocumentAuditResultOcrdetail> dataList = documentAuditResultOcrdetailMapper.selectList(wrapper);
        return (dataList!=null && !dataList.isEmpty());
    }


}

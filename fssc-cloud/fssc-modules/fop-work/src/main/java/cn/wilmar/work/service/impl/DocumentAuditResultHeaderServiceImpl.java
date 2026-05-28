package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.DocumentAuditResultHeader;
import cn.wilmar.work.domain.Epmpending;
import cn.wilmar.work.mapper.DocumentAuditResultHeaderMapper;
import cn.wilmar.work.mapper.EpmpendingMapper;
import cn.wilmar.work.service.IDocumentAuditResultHeaderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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
 * 审核结果-单据头信息Service业务层处理
 * 
 * @author kongjie
 * @date 2023-12-28
 */
@Service
public class DocumentAuditResultHeaderServiceImpl extends ServiceImpl<DocumentAuditResultHeaderMapper, DocumentAuditResultHeader> implements IDocumentAuditResultHeaderService
{
    @Autowired
    private DocumentAuditResultHeaderMapper documentAuditResultHeaderMapper;

    @Autowired
    private EpmpendingServiceImpl epmpendingService;

    @Autowired
    private EpmpendingMapper epmpendingMapper;

    private static final Logger log = LoggerFactory.getLogger(DocumentAuditResultHeaderServiceImpl.class);

    /**
     * 查询审核结果-单据头信息
     * 
     * @param id 审核结果-单据头信息主键
     * @return 审核结果-单据头信息
     */
    @Slave
    @Override
    public DocumentAuditResultHeader selectDocumentAuditResultHeaderById(String id) {
        return documentAuditResultHeaderMapper.selectDocumentAuditResultHeaderById(id);
    }

    @Slave
    @Override
    public long selectDocumentAuditResultHeaderCount(DocumentAuditResultHeader documentAuditResultHeader) {
        return documentAuditResultHeaderMapper.selectDocumentAuditResultHeaderCount(documentAuditResultHeader);
    }

    /**
     * 查询审核结果-单据头信息列表
     * 
     * @param documentAuditResultHeader 审核结果-单据头信息
     * @return 审核结果-单据头信息
     */
    @Slave
    @Override
    public List<DocumentAuditResultHeader> selectDocumentAuditResultHeaderList(DocumentAuditResultHeader documentAuditResultHeader) {
        return documentAuditResultHeaderMapper.selectDocumentAuditResultHeaderList(documentAuditResultHeader);
    }

    /**
     * 新增审核结果-单据头信息
     * 
     * @param documentAuditResultHeader 审核结果-单据头信息
     * @return 结果
     */
    @Override
    public int insertDocumentAuditResultHeader(DocumentAuditResultHeader documentAuditResultHeader) {
        documentAuditResultHeader.setCreateTime(DateUtils.getNowDate());
        return documentAuditResultHeaderMapper.insertDocumentAuditResultHeader(documentAuditResultHeader);
    }

    /**
     * 修改审核结果-单据头信息
     * 
     * @param documentAuditResultHeader 审核结果-单据头信息
     * @return 结果
     */
    @Override
    public int updateDocumentAuditResultHeader(DocumentAuditResultHeader documentAuditResultHeader)
    {
        documentAuditResultHeader.setUpdateTime(DateUtils.getNowDate());
        return documentAuditResultHeaderMapper.updateDocumentAuditResultHeader(documentAuditResultHeader);
    }

    /**
     * 批量删除审核结果-单据头信息
     * 
     * @param ids 需要删除的审核结果-单据头信息主键
     * @return 结果
     */
    @Override
    public int deleteDocumentAuditResultHeaderByIds(String[] ids)
    {
        return documentAuditResultHeaderMapper.deleteDocumentAuditResultHeaderByIds(ids);
    }

    /**
     * 删除审核结果-单据头信息信息
     * 
     * @param id 审核结果-单据头信息主键
     * @return 结果
     */
    @Override
    public int deleteDocumentAuditResultHeaderById(String id)
    {
        return documentAuditResultHeaderMapper.deleteDocumentAuditResultHeaderById(id);
    }

    /**
     * 导入审核结果-单据头信息数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importDocumentAuditResultHeader(List<DocumentAuditResultHeader> dataList, boolean updateSupport, String operName)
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
    public DocumentAuditResultHeader selectByDocumentId(String documentNumber, Integer pushTimes) {
        LambdaQueryWrapper<DocumentAuditResultHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentAuditResultHeader::getDocumentId, documentNumber)
                .eq(DocumentAuditResultHeader::getPushTimes, pushTimes)   // 增加epmpendingId相等的条件
                .orderByDesc(DocumentAuditResultHeader::getCreateTime)
                .last("limit 1");
        List<DocumentAuditResultHeader> resultHeaderList = documentAuditResultHeaderMapper.selectList(wrapper);
        DocumentAuditResultHeader resultHeader = new DocumentAuditResultHeader();
        if (resultHeaderList != null && resultHeaderList.size() > 0) {
            resultHeader = resultHeaderList.get(0);
        }else{
            resultHeader.setDocumentId(documentNumber);
        }
        if (resultHeader != null) {
            LambdaQueryWrapper<Epmpending> epmpendingWrapper = new LambdaQueryWrapper<>();
            epmpendingWrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                    .orderByDesc(Epmpending::getCreateTime);
            List<Epmpending> epmpendingList = epmpendingMapper.selectList(epmpendingWrapper);
            if (epmpendingList != null && !epmpendingList.isEmpty()) {
                Epmpending e2 = epmpendingList.get(0);
                // 公司字段及描述从epmpending表中取
                resultHeader.setCompanyCode(
                        (e2.getCompanyCode()==null?"":e2.getCompanyCode())
                        + (e2.getCompanyDesc()==null?"":" - ")
                        + (e2.getCompanyDesc()==null?"":e2.getCompanyDesc())
                );
                // 设置 涉及费用（投入）小类
                resultHeader.setTotalCostType(
                        (e2.getCostType()==null?"":e2.getCostType())
                        + (e2.getCostTypeDesc()==null?"":" - ")
                        + (e2.getCostTypeDesc()==null?"":e2.getCostTypeDesc())
                );
                // 事由
                resultHeader.setDocumentDesc(
                        e2.getReason()
                );
                resultHeader.setSubmitterDesc(e2.getSubmitterDesc());
                resultHeader.setApplicantDesc(e2.getApplicantDesc());
            }
        }
        return resultHeader;
    }

    @Override
    public Boolean setBillFlag(String documentId, Integer pushTimes, String billFlag) {
        LambdaUpdateWrapper<Epmpending> epmpendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        epmpendingLambdaUpdateWrapper.eq(Epmpending::getDocumentNumber, documentId)
                .eq(Epmpending::getPushTimes, pushTimes)
                .lt(Epmpending::getBillFlag,"4")
                .set(Epmpending::getBillFlag, billFlag);
        return epmpendingService.update(null, epmpendingLambdaUpdateWrapper);
    }

    /**
     * 是否存在 documentNumber + pushTimes 相同的记录
     * @author kongjie
     */
    @Override
    public boolean isAlreadyExists(String documentNumber, Integer pushTimes) {
        LambdaQueryWrapper<DocumentAuditResultHeader> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentAuditResultHeader::getDocumentId, documentNumber)
                .eq(DocumentAuditResultHeader::getPushTimes, pushTimes);
        List<DocumentAuditResultHeader> resultHeaderList = documentAuditResultHeaderMapper.selectList(wrapper);
        return (resultHeaderList!=null && !resultHeaderList.isEmpty());
    }


}

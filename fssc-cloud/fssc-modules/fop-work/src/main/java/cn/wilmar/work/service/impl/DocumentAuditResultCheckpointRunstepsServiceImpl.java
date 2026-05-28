package cn.wilmar.work.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.DocumentAuditResultCheckpointRunstepsMapper;
import cn.wilmar.work.domain.DocumentAuditResultCheckpointRunsteps;
import cn.wilmar.work.service.IDocumentAuditResultCheckpointRunstepsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

/**
 * 校验点运行步骤Service业务层处理
 * 
 * @author kongjie
 * @date 2024-02-23
 */
@Service
public class DocumentAuditResultCheckpointRunstepsServiceImpl extends ServiceImpl<DocumentAuditResultCheckpointRunstepsMapper, DocumentAuditResultCheckpointRunsteps> implements IDocumentAuditResultCheckpointRunstepsService
{
    @Autowired
    private DocumentAuditResultCheckpointRunstepsMapper documentAuditResultCheckpointRunstepsMapper;

    private static final Logger log = LoggerFactory.getLogger(DocumentAuditResultCheckpointRunstepsServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 校验点运行步骤主键
     * @return 校验点运行步骤
     */
    @Slave
    @Override
    public DocumentAuditResultCheckpointRunsteps selectDocumentAuditResultCheckpointRunstepsById(String id) {
        return documentAuditResultCheckpointRunstepsMapper.selectById(id);
    }

    @Slave
    @Override
    public long selectDocumentAuditResultCheckpointRunstepsCount(DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps) {
        return documentAuditResultCheckpointRunstepsMapper.selectDocumentAuditResultCheckpointRunstepsCount(documentAuditResultCheckpointRunsteps);
    }

    /**
     * 查询列表
     * 
     * @param documentAuditResultCheckpointRunsteps 校验点运行步骤
     * @return 校验点运行步骤
     */
    @Slave
    @Override
    public List<DocumentAuditResultCheckpointRunsteps> selectDocumentAuditResultCheckpointRunstepsList(DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<DocumentAuditResultCheckpointRunsteps> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(documentAuditResultCheckpointRunsteps.getXxx()), DocumentAuditResultCheckpointRunsteps::getXxx, documentAuditResultCheckpointRunsteps.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return documentAuditResultCheckpointRunstepsMapper.selectDocumentAuditResultCheckpointRunstepsList(documentAuditResultCheckpointRunsteps);
    }

    /**
     * 新增
     * 
     * @param documentAuditResultCheckpointRunsteps 校验点运行步骤
     * @return 结果
     */
    @Override
    public boolean insertDocumentAuditResultCheckpointRunsteps(DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps) {
        documentAuditResultCheckpointRunsteps.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(documentAuditResultCheckpointRunsteps);
    }

    /**
     * 修改
     * 
     * @param documentAuditResultCheckpointRunsteps 校验点运行步骤
     * @return 结果
     */
    @Override
    public boolean updateDocumentAuditResultCheckpointRunsteps(DocumentAuditResultCheckpointRunsteps documentAuditResultCheckpointRunsteps)
    {
        documentAuditResultCheckpointRunsteps.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(documentAuditResultCheckpointRunsteps);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的校验点运行步骤主键
     * @return 结果
     */
    @Override
    public boolean deleteDocumentAuditResultCheckpointRunstepsByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 校验点运行步骤主键
     * @return 结果
     */
    @Override
    public boolean deleteDocumentAuditResultCheckpointRunstepsById(String id)
    {
        return super.removeById(id);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importDocumentAuditResultCheckpointRunsteps(List<DocumentAuditResultCheckpointRunsteps> dataList, boolean updateSupport, String operName)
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
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public boolean isAlreadyExists(String documentNumber, Integer pushTimes) {
        LambdaQueryWrapper<DocumentAuditResultCheckpointRunsteps> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentAuditResultCheckpointRunsteps::getDocumentNumber, documentNumber)
                .eq(DocumentAuditResultCheckpointRunsteps::getPushTimes, pushTimes);
        List<DocumentAuditResultCheckpointRunsteps> dataList = documentAuditResultCheckpointRunstepsMapper.selectList(wrapper);
        return (dataList!=null && !dataList.isEmpty());
    }

    @Override
    public void insertsaveBatch(List<DocumentAuditResultCheckpointRunsteps> runstepsList, String name) {
        documentAuditResultCheckpointRunstepsMapper.insertsaveBatch(runstepsList,name);
    }

    public void removeBatch(String documentNumber, Integer pushTimes, String newNameStep) {
        documentAuditResultCheckpointRunstepsMapper.removeBatch(documentNumber,pushTimes,newNameStep);
    }


    public DocumentAuditResultCheckpointRunsteps getLatestRunste(String documentNumber, Integer pushTimes, String checkpointId, String runStep, String newName) {
        return documentAuditResultCheckpointRunstepsMapper.selectLatestRunstep(documentNumber, pushTimes, checkpointId, runStep,newName);
    }

    public DocumentAuditResultCheckpointRunsteps getIdRunste(String documentNumber, Integer pushTimes, String checkpointId, String newName) {
        return documentAuditResultCheckpointRunstepsMapper.selectIdRunste(documentNumber, pushTimes, checkpointId, newName);
    }
}

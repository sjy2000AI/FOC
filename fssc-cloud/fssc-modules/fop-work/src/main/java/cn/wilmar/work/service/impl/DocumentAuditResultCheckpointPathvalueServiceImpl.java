package cn.wilmar.work.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.work.domain.DocumentAuditResultCheckpointPathvalue;
import cn.wilmar.work.service.IDocumentAuditResultCheckpointPathvalueService;
import cn.wilmar.work.mapper.DocumentAuditResultCheckpointPathvalueMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
* @author kongjie
* @description 针对表【work_document_audit_result_checkpoint_pathvalue(审核结果2.1.3-校验点pathvalue)】的数据库操作Service实现
* @createDate 2024-03-11 10:27:36
*/
@Service
public class DocumentAuditResultCheckpointPathvalueServiceImpl extends ServiceImpl<DocumentAuditResultCheckpointPathvalueMapper, DocumentAuditResultCheckpointPathvalue>
    implements IDocumentAuditResultCheckpointPathvalueService {

    @Autowired
    private DocumentAuditResultCheckpointPathvalueMapper pathvalueMapper;

    /**
     * 清理path_value历史无用数据
     * 范围：is_marked=0 && 不在映射表中
     */
    @Override
    public int clearDataByDateRange(Date startDate, Date endDate) {
        if (startDate==null || endDate==null){
            throw new RuntimeException("开始时间和结束时间不可为空");
        }
        return pathvalueMapper.clearDataByDateRange(startDate, endDate);
    }

    @Override
    public void insertsaveBatch(List<DocumentAuditResultCheckpointPathvalue> pathValueList, String name) {
        pathvalueMapper.insertsaveBatch(pathValueList,name);
    }

    @Override
    public void removeBatch(String documentNumber, Integer pushTimes,String newName) {
        pathvalueMapper.removeBatch(documentNumber,pushTimes,newName);
    }
}





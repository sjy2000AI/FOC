package cn.wilmar.work.service;

import cn.wilmar.work.domain.DocumentAuditResultCheckpointPathvalue;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Date;
import java.util.List;

/**
* @author kongjie
* @description 针对表【work_document_audit_result_checkpoint_pathvalue(审核结果2.1.3-校验点pathvalue)】的数据库操作Service
* @createDate 2024-03-11 10:27:36
*/
public interface IDocumentAuditResultCheckpointPathvalueService extends IService<DocumentAuditResultCheckpointPathvalue> {

    /**
     * 清理path_value历史无用数据
     * 范围：is_marked=0 && 不在映射表中
     */
    int clearDataByDateRange(Date startDate, Date endDate);

    void insertsaveBatch(List<DocumentAuditResultCheckpointPathvalue> pathValueList, String name);

    void removeBatch(String documentNumber, Integer pushTimes, String newName);
}

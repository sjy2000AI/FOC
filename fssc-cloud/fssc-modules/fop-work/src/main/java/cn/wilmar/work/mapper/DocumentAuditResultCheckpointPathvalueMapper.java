package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.DocumentAuditResultCheckpointPathvalue;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
* @author kongjie
* @description 针对表【work_document_audit_result_checkpoint_pathvalue(审核结果2.1.3-校验点pathvalue)】的数据库操作Mapper
* @createDate 2024-03-11 10:27:36
* @Entity cn.wilmar.work.domain.DocumentAuditResultCheckpointPathvalue
*/
public interface DocumentAuditResultCheckpointPathvalueMapper extends BaseMapper<DocumentAuditResultCheckpointPathvalue> {

    int clearDataByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    void insertsaveBatch(@Param("pathValueList")List<DocumentAuditResultCheckpointPathvalue> pathValueList,@Param("name") String name);

    void removeBatch(@Param("documentNumber")String documentNumber,@Param("pushTimes") Integer pushTimes,@Param("newName") String newName);

    List<DocumentAuditResultCheckpointPathvalue> getPathvalueListByCheckpointId(@Param("checkpointId")String checkpointId, @Param("newName")String newName);
}





package cn.wilmar.work.mapper;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.EpmpendingDispatch;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * EPM作业代办派单记录Mapper接口
 * 
 * @author kongjie
 * @date 2024-01-10
 */
public interface EpmpendingDispatchMapper extends BaseMapper<EpmpendingDispatch>
{
    /**
     * 查询EPM作业代办派单记录
     * 
     * @param id EPM作业代办派单记录主键
     * @return EPM作业代办派单记录
     */
    public EpmpendingDispatch selectEpmpendingDispatchById(String id);

    /**
     * 查询EPM作业代办派单记录列表
     * 
     * @param epmpendingDispatch EPM作业代办派单记录
     * @return EPM作业代办派单记录集合
     */
    public List<EpmpendingDispatch> selectEpmpendingDispatchList(EpmpendingDispatch epmpendingDispatch);

    /**
     * 新增EPM作业代办派单记录
     * 
     * @param epmpendingDispatch EPM作业代办派单记录
     * @return 结果
     */
    public int insertEpmpendingDispatch(EpmpendingDispatch epmpendingDispatch);

    /**
     * 修改EPM作业代办派单记录
     * 
     * @param epmpendingDispatch EPM作业代办派单记录
     * @return 结果
     */
    public int updateEpmpendingDispatch(EpmpendingDispatch epmpendingDispatch);

    /**
     * 删除EPM作业代办派单记录
     * 
     * @param id EPM作业代办派单记录主键
     * @return 结果
     */
    public int deleteEpmpendingDispatchById(String id);

    /**
     * 批量删除EPM作业代办派单记录
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteEpmpendingDispatchByIds(String[] ids);

    void dispatchFlow(Map paramMap);

    void dispatchRemovePool(String docuMentListStr);

    int poolToFlow(@Param("documentNumber") String documentNumber, @Param("userCode") String userCode);

    int updateBillFlag(@Param("documentNumber") String documentNumber, @Param("userCode") String userCode);

    int dispatchFlowDocumentNumber(Map<String, Object> paramMap);

    long selectEpmpendingDispatchCount(EpmpendingDispatch epmpendingDispatch);
}

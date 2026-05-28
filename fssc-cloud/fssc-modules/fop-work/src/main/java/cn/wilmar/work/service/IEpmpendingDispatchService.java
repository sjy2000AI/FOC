package cn.wilmar.work.service;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.EpmpendingDispatch;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * EPM作业代办派单记录Service接口
 * 
 * @author kongjie
 * @date 2024-01-10
 */
public interface IEpmpendingDispatchService extends IService<EpmpendingDispatch>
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
    public long selectEpmpendingDispatchCount(EpmpendingDispatch epmpendingDispatch);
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
     * 批量删除EPM作业代办派单记录
     * 
     * @param ids 需要删除的EPM作业代办派单记录主键集合
     * @return 结果
     */
    public int deleteEpmpendingDispatchByIds(String[] ids);

    /**
     * 删除EPM作业代办派单记录信息
     * 
     * @param id EPM作业代办派单记录主键
     * @return 结果
     */
    public int deleteEpmpendingDispatchById(String id);

    /**
     * 导入EPM作业代办派单记录
     *
     */
    public String importEpmpendingDispatch(List<EpmpendingDispatch> dataList, boolean updateSupport, String operName);

    /**
     * 调用存储过程，将需要的单据记录插入flow表中(弃用)
     * @author kongjie
     */
    void  dispatchFlow(Map paramMap);

    /**
     * 派单存储过程
     * @param paramMap
     * @return
     */
    int dispatchFlowDocumentNumber(Map<String, Object> paramMap);

    void dispatchRemovePool(String docuMentListStr);

    Boolean checkIfExistsInFlow(String documentNumber);

    int updateBillFlag(String documentNumber, String userCode);


}

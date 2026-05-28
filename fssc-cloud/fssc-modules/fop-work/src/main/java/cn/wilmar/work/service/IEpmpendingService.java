package cn.wilmar.work.service;

import cn.wilmar.work.domain.*;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.datasource.annotation.Slave;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 任务池派单Service接口
 * 
 * @author kongjie
 * @date 2023-12-26
 */
public interface IEpmpendingService extends IService<Epmpending>
{
    public List<Epmpending> getWaitCommitList();

    public Epmpending getByDocumentNumber(String documentNumber, Integer pushTimes);

    public Epmpending getByDocumentNumber(String documentNumber);

    //    @Slave
    Epmpending getBillFalg(String documentNumber, Integer pushTimes);

    /**
     * 查询任务池派单
     * 
     * @param id 任务池派单主键
     * @return 任务池派单
     */
    public Epmpending selectEpmpendingById(String id);

    /**
     * 查询任务池派单列表
     * 
     * @param epmpending 任务池派单
     * @return 任务池派单集合
     */
    public long selectEpmpendingCount(Epmpending epmpending);

    @Slave
    long selectEpmpendingListTurnoverCount(EpmpendingTurn epmpendingTurn);

    public List<Epmpending> selectEpmpendingList(Epmpending epmpending);

    @Slave
    List<Epmpending> selectEpmpendingListTurnover(Epmpending epmpending);

    @Slave
    List<EpmpendingTurn> selectEpmpendingListTurn(EpmpendingTurn epmpendingTurn);

    /**
     * 新增任务池派单
     * 
     * @param epmpending 任务池派单
     * @return 结果
     */
    public boolean insertEpmpending(Epmpending epmpending);

    /**
     * 修改任务池派单
     * 
     * @param epmpending 任务池派单
     * @return 结果
     */
    public boolean updateEpmpending(Epmpending epmpending);

    /**
     * 批量删除任务池派单
     * 
     * @param ids 需要删除的任务池派单主键集合
     * @return 结果
     */
    public boolean deleteEpmpendingByIds(String[] ids);

    /**
     * 删除任务池派单信息
     * 
     * @param id 任务池派单主键
     * @return 结果
     */
    public boolean deleteEpmpendingById(String id);

    /**
     * 导入任务池派单
     *
     */
    public String importEpmpending(List<Epmpending> dataList, boolean updateSupport, String operName);

    Set<String> selectDistinctDocumentNumber();

    /**
     * 指定单据号的单据 优先级+1
     * @author kongjie
     */
    int documentLevelPlus(String documentNumber);

    Epmpending selectEpmpendingByDocumentNumber(String documentId);

    int setBillFlagBatch(List<String> documentNumberList, int flag);

    Boolean isDocumentExists(String documentNumber, Integer pushTimes);

    Boolean setResultCvm2(String documentId, Integer pushTimes, Boolean allPass);

    /**
     * 调用提交存储过程+更新turnover（CVM2版本）
     * @param paramMap
     */
    void doCommitProcedureV2(Map<String,Object> paramMap, List<DocumentAuditResultExpenselineCheckpoint> checkpointList, Epmpending epmpending, EpmpendingFlow epmpendingFlow);

    /**
     * 调用提交存储过程+更新turnover（CVM1版本）
     * @param paramMap
     */
    void doCommitProcedureV1(Map<String,Object> paramMap, Epmpending epmpending, EpmpendingFlow epmpendingFlow,
                                String approveResult, String approveComment);

    void updateFlagPendingFlow(String documentNumber, Integer pushTimes, String number);

    /**
     * 转单
     */
    void handleTransDocument(Map<String,Object> paramMap);

    List<Epmpending> getDAtas(String param1, String param2, String param3, String param4,String param5,String param6);

    /**
     * 根据id使用in查询
     * @author kongjie
     */
    public List<Epmpending> listByDocumentIds(List<String> documentIds);

    /**
     * 根据bill_flag捞单子
     * @author kongjie
     */
    List<Epmpending> getDocumentsByFlag(String billFlag);

    /**
     * 根据bill_flag列表捞单子
     * @author kongjie
     */
    List<Epmpending> getDocumentsByFlagList(List<String> billFlagList);

    /**
     * 根据create_time范围查询单据,且billFlag=9
     * @author kongjie
     */
    List<Epmpending> getEpmpendingListByTimeRange(Date startDate, Date endDate);

    /**
     * 更新流出任务池时间
     */
    boolean updateApproveTime(String documentNumber, Integer pushTimes);


    Epmpending getByDocumentNumberFlaw(String documentNumber);

    /**
     * 根据ID列表获取 document_number 和 push_times（生成瑕疵用筛选条件）
     *
     * @param ids ID列表
     * @return 符合条件的记录列表
     */
    List<Map<String, Object>> getDocumentPushTimesByIds(List<String> ids);

    /**
     * 选中行生成瑕疵（原有 getDocument_XC_create_Cschma 流程）
     *
     * @return int[0]=匹配条数，int[1]=存储过程成功调用次数
     */
    int[] generateFlawBySelectedIds(List<String> ids);

    /**
     * 按审批完成时间范围生成瑕疵（getDocument_XC_create_Cschma_repair）
     *
     * @return int[0]=匹配条数，int[1]=存储过程成功调用次数
     */
    int[] generateFlawByApproveTimeRangeRepair(java.util.Date startTime, java.util.Date endTime);

    /**
     * 调用存储过程getDocument_XC_create
     *
     * @param documentNumber 单据号
     * @param pushTimes 推送轮次
     */
    void callGetDocumentXCCreate(String documentNumber, Integer pushTimes);


    Epmpending getProcessType(String documentNumber);

    void asyncCreateFlawData(String documentNumber, Integer pushTimes, String currentUsrStr, String currentUserName);

}

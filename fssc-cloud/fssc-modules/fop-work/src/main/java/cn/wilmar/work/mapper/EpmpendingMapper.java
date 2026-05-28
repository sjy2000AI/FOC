package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.Epmpending;
import cn.wilmar.work.domain.EpmpendingTurn;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 任务池派单Mapper接口
 * 
 * @author kongjie
 * @date 2023-12-26
 */
public interface EpmpendingMapper extends BaseMapper<Epmpending>
{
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
     * @return 任务池派单集合
     */
    public List<Epmpending> selectEpmpendingListNoQuery();
    public List<Epmpending> selectEpmpendingList(Epmpending epmpending);

    /**
     * 查询任务池派单列表(去重）
     *
     * @return 任务池派单集合
     */
    public List<Epmpending> selectEpmpendingListTurnover(Epmpending epmpending);

    /**
     * 查询任务池派单列表(去重）
     *
     * @return 任务池派单集合
     */
    public List<EpmpendingTurn> selectEpmpendingListTurn(EpmpendingTurn epmpendingTurn);


    /**
     * 新增任务池派单
     * 
     * @param epmpending 任务池派单
     * @return 结果
     */
    public int insertEpmpending(Epmpending epmpending);

    /**
     * 修改任务池派单
     * 
     * @param epmpending 任务池派单
     * @return 结果
     */
    public int updateEpmpending(Epmpending epmpending);

    /**
     * 删除任务池派单
     * 
     * @param id 任务池派单主键
     * @return 结果
     */
    public int deleteEpmpendingById(String id);

    /**
     * 批量删除任务池派单
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteEpmpendingByIds(String[] ids);

    int updateLevelByDocumentNumber(String documentNumber);

    int setBillFlagBatch(@Param("documentNumberListStr") String documentNumberListStr, @Param("flag") int flag);

    void doCommitProcedure(Map<String,Object> paramMap);

    void handleTransDocument(Map<String, Object> paramMap);

    List<Epmpending> getDatast(@Param("documentTypeCode")String documentTypeCode,
                               @Param("param3")String param3,
                               @Param("param4")String param4,
                               @Param("param5")String param5);

    List<Epmpending> getDatasp(@Param("documentTypeCode")String documentTypeCode,
                               @Param("param3")String param3,
                               @Param("param4")String param4,
                               @Param("param5")String param5);
    List<Epmpending> getDatastt(@Param("codes")List<String> codes, @Param("param3")String param3,@Param("param4")String param4);

    List<Epmpending> getDataspt(@Param("codes")List<String> codes, @Param("param3")String param3,@Param("param4")String param4);

    List<Epmpending> getData(@Param("param3")String param3, @Param("param4")String param4);

    List<Epmpending> getDatah(@Param("param4")String param4);

    List<Epmpending> getUnSyncDocuments();

    List<Epmpending> getDatastn(@Param("codes")List<String> codes, @Param("param3")String param3,@Param("param4")String param4);


    List<Epmpending> getDataspn(@Param("codes")List<String> codes, @Param("param3")String param3,@Param("param4")String param4);

    List<Epmpending> getDatasta(@Param("codes")List<String> codes,@Param("param4")String param4);

    List<Epmpending> getDataspb(@Param("codes")List<String> codes, @Param("param4")String param4);

    long selectEpmpendingCountNoQuery();

    long selectEpmpendingCount(Epmpending epmpending);

    long selectEpmpendingListTurnoverCount(EpmpendingTurn epmpendingTurn);

    String getTime(@Param("documentNumber")String documentNumber,@Param("pushTimes") Integer pushTimes);

    List<Map<String, Object>> getDocumentPushTimesByIds(@Param("ids") List<String> ids);

    /**
     * 按审批完成时间范围筛选待生成瑕疵Repair流程的单据（bill_flag=9、bill_xc_flag=0 等）
     */
    List<Map<String, Object>> getDocumentPushTimesForFlawRepairByTimeRange(@Param("startTime") java.util.Date startTime,
                                                                           @Param("endTime") java.util.Date endTime);

    /**
     * 调用存储过程getDocument_XC_create_Cschma
     *
     * @param documentNumber 单据编号
     * @param pushTimes 推送次数
     * @param param3 第三个参数（为空字符串）
     * @param param4 第四个参数（为空字符串）
     * @param param5 第五个参数（为空字符串）
     */
    void callGetDocumentXCCreate(@Param("documentNumber") String documentNumber,
                                 @Param("pushTimes") Integer pushTimes,
                                 @Param("param3") String param3,
                                 @Param("param4") String param4,
                                 @Param("param5") String param5);

    /**
     * 调用存储过程 getDocument_XC_create_Cschma_repair（瑕疵生成 repair）
     */
    void callGetDocumentXCCreateRepair(@Param("documentNumber") String documentNumber,
                                       @Param("pushTimes") Integer pushTimes);

//    int calculateClaimableCount(@Param("userCode") String userCode);
//
//    int calculateUrgentCount(@Param("userCode") String userCode);
//
//    int calculateClaimableCountByDept(@Param("userCode")String userCode, @Param("dept")String dept);
}

package cn.wilmar.work.service;

import cn.wilmar.work.domain.EpmpendingTurnover;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.datasource.annotation.Slave;

import java.util.Date;
import java.util.List;

/**
 * EPM作业代办审批记录Service接口
 *
 * @author kongjie
 * @date 2024-01-10
 */
public interface IEpmpendingTurnoverService extends IService<EpmpendingTurnover>
{
    /**
     * 根据documentId查询turnover
     * @return
     */
    public List<EpmpendingTurnover> listFocByDocumentId(String epmpendingId);

    /**
     * 根据单据号+轮次查询turnover
     * @param documentNumber
     * @param pushTimes
     * @return
     */
    public List<EpmpendingTurnover> listFocByDocumentNumber(String documentNumber, Integer pushTimes);

    public List<EpmpendingTurnover> listByDocumentNumbers(List<String> documentNumbers);

    /**
     * 查询EPM作业代办审批记录
     *
     * @param id EPM作业代办审批记录主键
     * @return EPM作业代办审批记录
     */
    public EpmpendingTurnover selectEpmpendingTurnoverById(String id);

    /**
     * 查询EPM作业代办审批记录列表
     *
     * @param epmpendingTurnover EPM作业代办审批记录
     * @return EPM作业代办审批记录集合
     */
    public long selectEpmpendingTurnoverCount(EpmpendingTurnover epmpendingTurnover);

    public List<EpmpendingTurnover> selectEpmpendingTurnoverList(EpmpendingTurnover epmpendingTurnover);

    public List<EpmpendingTurnover> selectEpmpendingTurnoverListNu(EpmpendingTurnover epmpendingTurnover);

    @Slave
    List<EpmpendingTurnover> selectEpmpendingTurnoverListMy(EpmpendingTurnover epmpendingTurnover);

    /**
     * 新增EPM作业代办审批记录
     *
     * @param epmpendingTurnover EPM作业代办审批记录
     * @return 结果
     */
    public int insertEpmpendingTurnover(EpmpendingTurnover epmpendingTurnover);

    /**
     * 修改EPM作业代办审批记录
     *
     * @param epmpendingTurnover EPM作业代办审批记录
     * @return 结果
     */
    public int updateEpmpendingTurnover(EpmpendingTurnover epmpendingTurnover);

    /**
     * 批量删除EPM作业代办审批记录
     *
     * @param ids 需要删除的EPM作业代办审批记录主键集合
     * @return 结果
     */
    public int deleteEpmpendingTurnoverByIds(String[] ids);

    /**
     * 删除EPM作业代办审批记录信息
     *
     * @param id EPM作业代办审批记录主键
     * @return 结果
     */
    public int deleteEpmpendingTurnoverById(String id);

    /**
     * 导入EPM作业代办审批记录
     *
     */
    public String importEpmpendingTurnover(List<EpmpendingTurnover> dataList, boolean updateSupport, String operName);

    List<EpmpendingTurnover> selectListByDocumentNumber(String documentNumber, Integer pushTimes, String isFromPool) throws Exception;

    /**
     *
     * @param documentNumber 单据号
     * @param pushTimes 推送轮次
     * @param bussNodeName 节点名称
     * @param bussNodeDesc 岗位名称
     * @param authorizer 授权人
     * @param operator 原审批人
     * @param userCode 新审批人
     * @param approver 审批人
     * @param startTimeStr 单据打开时间(字符串)
     * @param taskDate 到达时间
     * @param approveTime 完成时间
     * @param createBy 创建者
     * @param updateBy 更新者
     * @param approveResult 审批结果
     * @param approveComment 审批意见
     * @param isFoc 是否foc
     * @param sourceSystem 来源系统
     * @param isAllowedInsert 是否禁止插入
     * @return
     */
    boolean saveOrUpdateTurnoverNode(String epmpendingId, String documentNumber, Integer pushTimes, String bussNodeName, String bussNodeDesc, String bussNodeId,
                                     String authorizer, String operator, String userCode, String approver, String approverDesc,
                                     String startTimeStr, Date taskDate, Date approveTime, String createBy, String updateBy,
                                     String approveResult, String approveComment, Boolean isFoc, String sourceSystem,
                                     boolean isAllowedInsert);


    List<EpmpendingTurnover> selectTurnoverListByDocumentNumber(String documentNumber);

    String findApproverByDocumentNumberAndBussNodeId(String documentNumber, String number);

    @Slave
    List<EpmpendingTurnover> selectEpmpendingTurnoverListOne(EpmpendingTurnover epmpendingTurnover);

    void UpdateApproveTime(String documentNumber, Integer pushTimes);
}

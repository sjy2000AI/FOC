package cn.wilmar.work.service;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.EpmpendingFlow;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.R;

/**
 * EPM作业待办业务流转Service接口
 * 
 * @author kongjie
 * @date 2024-01-10
 */
public interface IEpmpendingFlowService extends IService<EpmpendingFlow>
{

    /**
     * 根据单据号+推送轮次查询
     * @param documentNumber
     * @param pushTimes
     * @return
     */
    public EpmpendingFlow getByDocumentNumber(String documentNumber, Integer pushTimes);

    /**
     * 根据epmpending_id查询
     */
    public EpmpendingFlow getByEpmpendingId(String epmpendingId);

    /**
     * 根据单据状态查询
     */
    public List<EpmpendingFlow> listByBillFlag(List<String> billFlagList);

    /**
     * 查询EPM作业待办业务流转
     * 
     * @param id EPM作业待办业务流转主键
     * @return EPM作业待办业务流转
     */
    public EpmpendingFlow selectEpmpendingFlowById(String id);

    /**
     * 查询EPM作业待办业务流转列表
     * 
     * @param epmpendingFlow EPM作业待办业务流转
     * @return EPM作业待办业务流转集合
     */
    public long selectEpmpendingFlowCount(EpmpendingFlow epmpendingFlow);

    public List<EpmpendingFlow> selectEpmpendingFlowList(EpmpendingFlow epmpendingFlow);

    /**
     * 新增EPM作业待办业务流转
     * 
     * @param epmpendingFlow EPM作业待办业务流转
     * @return 结果
     */
    public int insertEpmpendingFlow(EpmpendingFlow epmpendingFlow);

    /**
     * 修改EPM作业待办业务流转
     * 
     * @param epmpendingFlow EPM作业待办业务流转
     * @return 结果
     */
    public int updateEpmpendingFlow(EpmpendingFlow epmpendingFlow);

    /**
     * 批量删除EPM作业待办业务流转
     * 
     * @param ids 需要删除的EPM作业待办业务流转主键集合
     * @return 结果
     */
    public int deleteEpmpendingFlowByIds(String[] ids);

    /**
     * 删除EPM作业待办业务流转信息
     * 
     * @param id EPM作业待办业务流转主键
     * @return 结果
     */
    public int deleteEpmpendingFlowById(String id);

    /**
     * 导入EPM作业待办业务流转
     *
     */
    public String importEpmpendingFlow(List<EpmpendingFlow> dataList, boolean updateSupport, String operName);

    public void fetchDocu(Map<String, Object> params);

    public int processDocumentXc();
}

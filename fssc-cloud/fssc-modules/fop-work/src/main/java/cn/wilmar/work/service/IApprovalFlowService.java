package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.ApprovalFlow;
import cn.wilmar.work.domain.ApprovalScore;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.R;

/**
 * 审批意见-流程配置Service接口
 * 
 * @author kongjie
 * @date 2024-01-11
 */
public interface IApprovalFlowService extends IService<ApprovalFlow>
{
    /**
     * 查询审批意见-流程配置
     * 
     * @param id 审批意见-流程配置主键
     * @return 审批意见-流程配置
     */
    public ApprovalFlow selectApprovalFlowById(String id);

    /**
     * 查询审批意见-流程配置列表
     * 
     * @param approvalFlow 审批意见-流程配置
     * @return 审批意见-流程配置集合
     */
    public long selectApprovalFlowCount(ApprovalFlow approvalFlow);
    public List<ApprovalFlow> selectApprovalFlowList(ApprovalFlow approvalFlow);

    /**
     * 新增审批意见-流程配置
     * 
     * @param approvalFlow 审批意见-流程配置
     * @return 结果
     */
    public int insertApprovalFlow(ApprovalFlow approvalFlow);

    /**
     * 修改审批意见-流程配置
     * 
     * @param approvalFlow 审批意见-流程配置
     * @return 结果
     */
    public int updateApprovalFlow(ApprovalFlow approvalFlow);

    /**
     * 批量删除审批意见-流程配置
     * 
     * @param ids 需要删除的审批意见-流程配置主键集合
     * @return 结果
     */
    public int deleteApprovalFlowByIds(String[] ids);

    /**
     * 删除审批意见-流程配置信息
     * 
     * @param id 审批意见-流程配置主键
     * @return 结果
     */
    public int deleteApprovalFlowById(String id);

    /**
     * 导入审批意见-流程配置
     *
     */
    public String importApprovalFlow(List<ApprovalFlow> dataList, boolean updateSupport, String operName);

    List<ApprovalFlow> getPassBackDrop(String documentNumber, Integer pushTimes);

    List<ApprovalScore> getPassBack(String documentNumber, Integer pushTimes,String approvalOpinionType);

    void removeApprovalFlow(String[] approvalOpinionCodes);
}

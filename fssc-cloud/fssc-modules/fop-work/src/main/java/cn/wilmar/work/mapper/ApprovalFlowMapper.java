package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.ApprovalFlow;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 审批意见-流程配置Mapper接口
 * 
 * @author kongjie
 * @date 2024-01-11
 */
public interface ApprovalFlowMapper extends BaseMapper<ApprovalFlow>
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
     * 删除审批意见-流程配置
     * 
     * @param id 审批意见-流程配置主键
     * @return 结果
     */
    public int deleteApprovalFlowById(String id);

    /**
     * 批量删除审批意见-流程配置
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteApprovalFlowByIds(String[] ids);

    public int removeApprovalFlow( @Param("approvalOpinionCode") String approvalOpinionCode);
}

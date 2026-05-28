package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.ApprovalScore;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 审批意见-扣分配置Service接口
 * 
 * @author kongjie
 * @date 2024-01-11
 */
public interface IApprovalScoreService extends IService<ApprovalScore>
{
    /**
     * 查询审批意见-扣分配置
     * 
     * @param id 审批意见-扣分配置主键
     * @return 审批意见-扣分配置
     */
    public ApprovalScore selectApprovalScoreById(String id);

    /**
     * 查询审批意见-扣分配置列表
     * 
     * @param approvalScore 审批意见-扣分配置
     * @return 审批意见-扣分配置集合
     */
    public long selectApprovalScoreCount(ApprovalScore approvalScore);
    public List<ApprovalScore> selectApprovalScoreList(ApprovalScore approvalScore);

    /**
     * 新增审批意见-扣分配置
     * 
     * @param approvalScore 审批意见-扣分配置
     * @return 结果
     */
    public int insertApprovalScore(ApprovalScore approvalScore);

    /**
     * 修改审批意见-扣分配置
     * 
     * @param approvalScore 审批意见-扣分配置
     * @return 结果
     */
    public int updateApprovalScore(ApprovalScore approvalScore);

    /**
     * 批量删除审批意见-扣分配置
     * 
     * @param ids 需要删除的审批意见-扣分配置主键集合
     * @return 结果
     */
    public int deleteApprovalScoreByIds(String[] ids);

    /**
     * 删除审批意见-扣分配置信息
     * 
     * @param id 审批意见-扣分配置主键
     * @return 结果
     */
    public int deleteApprovalScoreById(String id);

    /**
     * 导入审批意见-扣分配置
     *
     */
    public String importApprovalScore(List<ApprovalScore> dataList, boolean updateSupport, String operName);

    public ApprovalScore getBackBigType(String backBigType, String backSmallType);
}

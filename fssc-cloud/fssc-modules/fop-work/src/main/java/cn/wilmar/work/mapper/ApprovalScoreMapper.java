package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.ApprovalScore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 审批意见-扣分配置Mapper接口
 * 
 * @author kongjie
 * @date 2024-01-11
 */
public interface ApprovalScoreMapper extends BaseMapper<ApprovalScore>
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
     * 删除审批意见-扣分配置
     * 
     * @param id 审批意见-扣分配置主键
     * @return 结果
     */
    public int deleteApprovalScoreById(String id);

    /**
     * 批量删除审批意见-扣分配置
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteApprovalScoreByIds(String[] ids);



//    List<ApprovalScore> getPassBackDrop(String documentNumber);
}

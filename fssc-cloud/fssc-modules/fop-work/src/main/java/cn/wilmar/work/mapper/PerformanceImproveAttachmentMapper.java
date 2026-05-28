package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.PerformanceImproveAttachment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 绩效改进附件Mapper接口
 * 
 * @author lujunda
 * @date 2025-12-30
 */
public interface PerformanceImproveAttachmentMapper extends BaseMapper<PerformanceImproveAttachment>
{
    /**
     * 查询绩效改进附件
     * 
     * @param id 绩效改进附件主键
     * @return 绩效改进附件
     */
    public PerformanceImproveAttachment selectPerformanceImproveAttachmentById(String id);

    /**
     * 查询绩效改进附件列表
     * 
     * @param performanceImproveAttachment 绩效改进附件
     * @return 绩效改进附件集合
     */
    public List<PerformanceImproveAttachment> selectPerformanceImproveAttachmentList(PerformanceImproveAttachment performanceImproveAttachment);

    /**
     * 新增绩效改进附件
     * 
     * @param performanceImproveAttachment 绩效改进附件
     * @return 结果
     */
    public int insertPerformanceImproveAttachment(PerformanceImproveAttachment performanceImproveAttachment);

    /**
     * 修改绩效改进附件
     * 
     * @param performanceImproveAttachment 绩效改进附件
     * @return 结果
     */
    public int updatePerformanceImproveAttachment(PerformanceImproveAttachment performanceImproveAttachment);

    /**
     * 删除绩效改进附件
     * 
     * @param id 绩效改进附件主键
     * @return 结果
     */
    public int deletePerformanceImproveAttachmentById(String id);

    /**
     * 批量删除绩效改进附件
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePerformanceImproveAttachmentByIds(String[] ids);
}

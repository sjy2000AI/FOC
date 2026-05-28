package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.PerformanceImproveAttachment;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 绩效改进附件Service接口
 * 
 * @author lujunda
 * @date 2025-12-30
 */
public interface IPerformanceImproveAttachmentService extends IService<PerformanceImproveAttachment>
{
    /**
     * 查询
     * 
     * @param id 绩效改进附件主键
     * @return 绩效改进附件
     */
    public PerformanceImproveAttachment selectPerformanceImproveAttachmentById(String id);

    /**
     * 查询列表
     * 
     * @param performanceImproveAttachment 绩效改进附件
     * @return 绩效改进附件集合
     */
    public List<PerformanceImproveAttachment> selectPerformanceImproveAttachmentList(PerformanceImproveAttachment performanceImproveAttachment);

    /**
     * 新增
     * 
     * @param performanceImproveAttachment 绩效改进附件
     * @return 结果
     */
    public boolean insertPerformanceImproveAttachment(PerformanceImproveAttachment performanceImproveAttachment);

    /**
     * 修改
     * 
     * @param performanceImproveAttachment 绩效改进附件
     * @return 结果
     */
    public boolean updatePerformanceImproveAttachment(PerformanceImproveAttachment performanceImproveAttachment);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效改进附件主键集合
     * @return 结果
     */
    public boolean deletePerformanceImproveAttachmentByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 绩效改进附件主键
     * @return 结果
     */
    public boolean deletePerformanceImproveAttachmentById(String id);

    /**
     * 导入
     *
     */
    public String importPerformanceImproveAttachment(List<PerformanceImproveAttachment> dataList, boolean updateSupport, String operName);
}

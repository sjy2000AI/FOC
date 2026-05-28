package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingFirstattachments;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 审核岗第一次申诉附件Service接口
 * 
 * @author lujunda
 * @date 2025-06-04
 */
public interface IFlawpendingFirstattachmentsService extends IService<FlawpendingFirstattachments>
{
    /**
     * 查询
     * 
     * @param id 审核岗第一次申诉附件主键
     * @return 审核岗第一次申诉附件
     */
    public FlawpendingFirstattachments selectFlawpendingFirstattachmentsById(String id);

    /**
     * 查询列表
     * 
     * @param flawpendingFirstattachments 审核岗第一次申诉附件
     * @return 审核岗第一次申诉附件集合
     */
    public List<FlawpendingFirstattachments> selectFlawpendingFirstattachmentsList(FlawpendingFirstattachments flawpendingFirstattachments);

    /**
     * 新增
     * 
     * @param flawpendingFirstattachments 审核岗第一次申诉附件
     * @return 结果
     */
    public boolean insertFlawpendingFirstattachments(FlawpendingFirstattachments flawpendingFirstattachments);

    /**
     * 修改
     * 
     * @param flawpendingFirstattachments 审核岗第一次申诉附件
     * @return 结果
     */
    public boolean updateFlawpendingFirstattachments(FlawpendingFirstattachments flawpendingFirstattachments);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的审核岗第一次申诉附件主键集合
     * @return 结果
     */
    public boolean deleteFlawpendingFirstattachmentsByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 审核岗第一次申诉附件主键
     * @return 结果
     */
    public boolean deleteFlawpendingFirstattachmentsById(String id);

    /**
     * 导入
     *
     */
    public String importFlawpendingFirstattachments(List<FlawpendingFirstattachments> dataList, boolean updateSupport, String operName);

    void batchSaveAttachments(List<FlawpendingFirstattachments> attachmentsList);
}

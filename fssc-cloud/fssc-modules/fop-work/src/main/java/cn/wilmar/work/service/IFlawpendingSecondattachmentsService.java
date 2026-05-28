package cn.wilmar.work.service;

import java.util.List;

import cn.wilmar.work.domain.FlawpendingFirstattachments;
import cn.wilmar.work.domain.FlawpendingSecondattachments;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 审核岗二次申诉附件Service接口
 * 
 * @author lujunda
 * @date 2025-06-04
 */
public interface IFlawpendingSecondattachmentsService extends IService<FlawpendingSecondattachments>
{
    /**
     * 查询
     * 
     * @param id 审核岗二次申诉附件主键
     * @return 审核岗二次申诉附件
     */
    public FlawpendingSecondattachments selectFlawpendingSecondattachmentsById(String id);

    /**
     * 查询列表
     * 
     * @param flawpendingSecondattachments 审核岗二次申诉附件
     * @return 审核岗二次申诉附件集合
     */
    public List<FlawpendingSecondattachments> selectFlawpendingSecondattachmentsList(FlawpendingSecondattachments flawpendingSecondattachments);

    /**
     * 新增
     * 
     * @param flawpendingSecondattachments 审核岗二次申诉附件
     * @return 结果
     */
    public boolean insertFlawpendingSecondattachments(FlawpendingSecondattachments flawpendingSecondattachments);

    /**
     * 修改
     * 
     * @param flawpendingSecondattachments 审核岗二次申诉附件
     * @return 结果
     */
    public boolean updateFlawpendingSecondattachments(FlawpendingSecondattachments flawpendingSecondattachments);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的审核岗二次申诉附件主键集合
     * @return 结果
     */
    public boolean deleteFlawpendingSecondattachmentsByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 审核岗二次申诉附件主键
     * @return 结果
     */
    public boolean deleteFlawpendingSecondattachmentsById(String id);

    /**
     * 导入
     *
     */
    public String importFlawpendingSecondattachments(List<FlawpendingSecondattachments> dataList, boolean updateSupport, String operName);

    void batchSaveAttachments(List<FlawpendingSecondattachments> attachmentsList);
}

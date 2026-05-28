package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingFirstattachments;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 审核岗第一次申诉附件Mapper接口
 * 
 * @author lujunda
 * @date 2025-06-04
 */
public interface FlawpendingFirstattachmentsMapper extends BaseMapper<FlawpendingFirstattachments>
{
    /**
     * 查询审核岗第一次申诉附件
     * 
     * @param id 审核岗第一次申诉附件主键
     * @return 审核岗第一次申诉附件
     */
    public FlawpendingFirstattachments selectFlawpendingFirstattachmentsById(String id);

    /**
     * 查询审核岗第一次申诉附件列表
     * 
     * @param flawpendingFirstattachments 审核岗第一次申诉附件
     * @return 审核岗第一次申诉附件集合
     */
    public List<FlawpendingFirstattachments> selectFlawpendingFirstattachmentsList(FlawpendingFirstattachments flawpendingFirstattachments);

    /**
     * 新增审核岗第一次申诉附件
     * 
     * @param flawpendingFirstattachments 审核岗第一次申诉附件
     * @return 结果
     */
    public int insertFlawpendingFirstattachments(FlawpendingFirstattachments flawpendingFirstattachments);

    /**
     * 修改审核岗第一次申诉附件
     * 
     * @param flawpendingFirstattachments 审核岗第一次申诉附件
     * @return 结果
     */
    public int updateFlawpendingFirstattachments(FlawpendingFirstattachments flawpendingFirstattachments);

    /**
     * 删除审核岗第一次申诉附件
     * 
     * @param id 审核岗第一次申诉附件主键
     * @return 结果
     */
    public int deleteFlawpendingFirstattachmentsById(String id);

    /**
     * 批量删除审核岗第一次申诉附件
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFlawpendingFirstattachmentsByIds(String[] ids);
}

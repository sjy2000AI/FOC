package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingSecondattachments;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 审核岗二次申诉附件Mapper接口
 * 
 * @author lujunda
 * @date 2025-06-04
 */
public interface FlawpendingSecondattachmentsMapper extends BaseMapper<FlawpendingSecondattachments>
{
    /**
     * 查询审核岗二次申诉附件
     * 
     * @param id 审核岗二次申诉附件主键
     * @return 审核岗二次申诉附件
     */
    public FlawpendingSecondattachments selectFlawpendingSecondattachmentsById(String id);

    /**
     * 查询审核岗二次申诉附件列表
     * 
     * @param flawpendingSecondattachments 审核岗二次申诉附件
     * @return 审核岗二次申诉附件集合
     */
    public List<FlawpendingSecondattachments> selectFlawpendingSecondattachmentsList(FlawpendingSecondattachments flawpendingSecondattachments);

    /**
     * 新增审核岗二次申诉附件
     * 
     * @param flawpendingSecondattachments 审核岗二次申诉附件
     * @return 结果
     */
    public int insertFlawpendingSecondattachments(FlawpendingSecondattachments flawpendingSecondattachments);

    /**
     * 修改审核岗二次申诉附件
     * 
     * @param flawpendingSecondattachments 审核岗二次申诉附件
     * @return 结果
     */
    public int updateFlawpendingSecondattachments(FlawpendingSecondattachments flawpendingSecondattachments);

    /**
     * 删除审核岗二次申诉附件
     * 
     * @param id 审核岗二次申诉附件主键
     * @return 结果
     */
    public int deleteFlawpendingSecondattachmentsById(String id);

    /**
     * 批量删除审核岗二次申诉附件
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFlawpendingSecondattachmentsByIds(String[] ids);
}

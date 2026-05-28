package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingSecondattachmentsCopy;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 审核岗二次实体Mapper接口
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
public interface FlawpendingSecondattachmentsCopyMapper extends BaseMapper<FlawpendingSecondattachmentsCopy>
{
    /**
     * 查询审核岗二次实体
     * 
     * @param id 审核岗二次实体主键
     * @return 审核岗二次实体
     */
    public FlawpendingSecondattachmentsCopy selectFlawpendingSecondattachmentsCopyById(String id);

    /**
     * 查询审核岗二次实体列表
     * 
     * @param flawpendingSecondattachmentsCopy 审核岗二次实体
     * @return 审核岗二次实体集合
     */
    public List<FlawpendingSecondattachmentsCopy> selectFlawpendingSecondattachmentsCopyList(FlawpendingSecondattachmentsCopy flawpendingSecondattachmentsCopy);

    /**
     * 新增审核岗二次实体
     * 
     * @param flawpendingSecondattachmentsCopy 审核岗二次实体
     * @return 结果
     */
    public int insertFlawpendingSecondattachmentsCopy(FlawpendingSecondattachmentsCopy flawpendingSecondattachmentsCopy);

    /**
     * 修改审核岗二次实体
     * 
     * @param flawpendingSecondattachmentsCopy 审核岗二次实体
     * @return 结果
     */
    public int updateFlawpendingSecondattachmentsCopy(FlawpendingSecondattachmentsCopy flawpendingSecondattachmentsCopy);

    /**
     * 删除审核岗二次实体
     * 
     * @param id 审核岗二次实体主键
     * @return 结果
     */
    public int deleteFlawpendingSecondattachmentsCopyById(String id);

    /**
     * 批量删除审核岗二次实体
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFlawpendingSecondattachmentsCopyByIds(String[] ids);
}

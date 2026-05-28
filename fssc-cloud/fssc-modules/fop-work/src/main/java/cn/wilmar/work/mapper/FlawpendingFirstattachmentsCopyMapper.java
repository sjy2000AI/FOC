package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingFirstattachmentsCopy;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 审核岗第一次实体Mapper接口
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
public interface FlawpendingFirstattachmentsCopyMapper extends BaseMapper<FlawpendingFirstattachmentsCopy>
{
    /**
     * 查询审核岗第一次实体
     * 
     * @param id 审核岗第一次实体主键
     * @return 审核岗第一次实体
     */
    public FlawpendingFirstattachmentsCopy selectFlawpendingFirstattachmentsCopyById(String id);

    /**
     * 查询审核岗第一次实体列表
     * 
     * @param flawpendingFirstattachmentsCopy 审核岗第一次实体
     * @return 审核岗第一次实体集合
     */
    public List<FlawpendingFirstattachmentsCopy> selectFlawpendingFirstattachmentsCopyList(FlawpendingFirstattachmentsCopy flawpendingFirstattachmentsCopy);

    /**
     * 新增审核岗第一次实体
     * 
     * @param flawpendingFirstattachmentsCopy 审核岗第一次实体
     * @return 结果
     */
    public int insertFlawpendingFirstattachmentsCopy(FlawpendingFirstattachmentsCopy flawpendingFirstattachmentsCopy);

    /**
     * 修改审核岗第一次实体
     * 
     * @param flawpendingFirstattachmentsCopy 审核岗第一次实体
     * @return 结果
     */
    public int updateFlawpendingFirstattachmentsCopy(FlawpendingFirstattachmentsCopy flawpendingFirstattachmentsCopy);

    /**
     * 删除审核岗第一次实体
     * 
     * @param id 审核岗第一次实体主键
     * @return 结果
     */
    public int deleteFlawpendingFirstattachmentsCopyById(String id);

    /**
     * 批量删除审核岗第一次实体
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFlawpendingFirstattachmentsCopyByIds(String[] ids);
}

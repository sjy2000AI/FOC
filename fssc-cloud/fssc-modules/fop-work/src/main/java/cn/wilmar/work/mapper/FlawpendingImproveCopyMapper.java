package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingImproveCopy;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 改善措施实体Mapper接口
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
public interface FlawpendingImproveCopyMapper extends BaseMapper<FlawpendingImproveCopy>
{
    /**
     * 查询改善措施实体
     * 
     * @param id 改善措施实体主键
     * @return 改善措施实体
     */
    public FlawpendingImproveCopy selectFlawpendingImproveCopyById(String id);

    /**
     * 查询改善措施实体列表
     * 
     * @param flawpendingImproveCopy 改善措施实体
     * @return 改善措施实体集合
     */
    public List<FlawpendingImproveCopy> selectFlawpendingImproveCopyList(FlawpendingImproveCopy flawpendingImproveCopy);

    /**
     * 新增改善措施实体
     * 
     * @param flawpendingImproveCopy 改善措施实体
     * @return 结果
     */
    public int insertFlawpendingImproveCopy(FlawpendingImproveCopy flawpendingImproveCopy);

    /**
     * 修改改善措施实体
     * 
     * @param flawpendingImproveCopy 改善措施实体
     * @return 结果
     */
    public int updateFlawpendingImproveCopy(FlawpendingImproveCopy flawpendingImproveCopy);

    /**
     * 删除改善措施实体
     * 
     * @param id 改善措施实体主键
     * @return 结果
     */
    public int deleteFlawpendingImproveCopyById(String id);

    /**
     * 批量删除改善措施实体
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFlawpendingImproveCopyByIds(String[] ids);
}

package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingImprove;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 改善措施Mapper接口
 * 
 * @author lujunda
 * @date 2025-06-03
 */
public interface FlawpendingImproveMapper extends BaseMapper<FlawpendingImprove>
{
    /**
     * 查询改善措施
     * 
     * @param id 改善措施主键
     * @return 改善措施
     */
    public FlawpendingImprove selectFlawpendingImproveById(String id);

    /**
     * 查询改善措施列表
     * 
     * @param flawpendingImprove 改善措施
     * @return 改善措施集合
     */
    public List<FlawpendingImprove> selectFlawpendingImproveList(FlawpendingImprove flawpendingImprove);

    /**
     * 新增改善措施
     * 
     * @param flawpendingImprove 改善措施
     * @return 结果
     */
    public int insertFlawpendingImprove(FlawpendingImprove flawpendingImprove);

    /**
     * 修改改善措施
     * 
     * @param flawpendingImprove 改善措施
     * @return 结果
     */
    public int updateFlawpendingImprove(FlawpendingImprove flawpendingImprove);

    /**
     * 删除改善措施
     * 
     * @param id 改善措施主键
     * @return 结果
     */
    public int deleteFlawpendingImproveById(String id);

    /**
     * 批量删除改善措施
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFlawpendingImproveByIds(String[] ids);
}

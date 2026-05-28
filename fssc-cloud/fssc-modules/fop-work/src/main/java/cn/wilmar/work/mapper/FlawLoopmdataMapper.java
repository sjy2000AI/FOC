package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.FlawLoopmdata;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 质量循环管理-循环明细主数据Mapper接口
 * 
 * @author lujunda
 * @date 2025-06-09
 */
public interface FlawLoopmdataMapper extends BaseMapper<FlawLoopmdata>
{
    /**
     * 查询质量循环管理-循环明细主数据
     * 
     * @param id 质量循环管理-循环明细主数据主键
     * @return 质量循环管理-循环明细主数据
     */
    public FlawLoopmdata selectFlawLoopmdataById(String id);

    /**
     * 查询质量循环管理-循环明细主数据列表
     * 
     * @param flawLoopmdata 质量循环管理-循环明细主数据
     * @return 质量循环管理-循环明细主数据集合
     */
    public List<FlawLoopmdata> selectFlawLoopmdataList(FlawLoopmdata flawLoopmdata);

    /**
     * 新增质量循环管理-循环明细主数据
     * 
     * @param flawLoopmdata 质量循环管理-循环明细主数据
     * @return 结果
     */
    public int insertFlawLoopmdata(FlawLoopmdata flawLoopmdata);

    /**
     * 修改质量循环管理-循环明细主数据
     * 
     * @param flawLoopmdata 质量循环管理-循环明细主数据
     * @return 结果
     */
    public int updateFlawLoopmdata(FlawLoopmdata flawLoopmdata);

    /**
     * 删除质量循环管理-循环明细主数据
     * 
     * @param id 质量循环管理-循环明细主数据主键
     * @return 结果
     */
    public int deleteFlawLoopmdataById(String id);

    /**
     * 批量删除质量循环管理-循环明细主数据
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFlawLoopmdataByIds(String[] ids);
}

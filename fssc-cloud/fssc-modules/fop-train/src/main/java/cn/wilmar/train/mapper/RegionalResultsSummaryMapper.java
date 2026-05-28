package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.RegionalResultsSummary;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 结果区域汇总Mapper接口
 * 
 * @author kongjie
 * @date 2024-05-09
 */
public interface RegionalResultsSummaryMapper extends BaseMapper<RegionalResultsSummary>
{
    /**
     * 查询结果区域汇总
     * 
     * @param id 结果区域汇总主键
     * @return 结果区域汇总
     */
//    public RegionalResultsSummary selectRegionalResultsSummaryById(String id);

    /**
     * 查询结果区域汇总列表
     * 
     * @param regionalResultsSummary 结果区域汇总
     * @return 结果区域汇总集合
     */
    public List<RegionalResultsSummary> selectRegionalResultsSummaryList(RegionalResultsSummary regionalResultsSummary,@Param("fopPublishSchema") String fopPublishSchema);

    /**
     * 新增结果区域汇总
     * 
     * @param regionalResultsSummary 结果区域汇总
     * @return 结果
     */
    public int insertRegionalResultsSummary(@Param("item") RegionalResultsSummary regionalResultsSummary,@Param("fopPublishSchema") String fopPublishSchema);


    /**
     * 批量删除结果区域汇总
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRegionalResultsSummaryByIds(String[] ids);

    List<RegionalResultsSummary> getDataByRegion(@Param("Region")String Region, @Param("FiscalMonth")String FiscalMonth ,@Param("fopPublishSchema") String fopPublishSchema);

    void updateDelete(@Param("id")String id, @Param("fopPublishSchema")String fopPublishSchema);
}

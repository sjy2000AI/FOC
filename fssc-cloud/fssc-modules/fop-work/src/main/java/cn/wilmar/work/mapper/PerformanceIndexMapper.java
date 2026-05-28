package cn.wilmar.work.mapper;

import java.util.Date;
import java.util.List;

import cn.wilmar.work.domain.PendingWorklist;
import cn.wilmar.work.domain.PerformanceIndex;
import cn.wilmar.work.domain.PerformanceIndexInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 绩效指标配置Mapper接口
 * 
 * @author shijunyi
 * @date 2025-08-11
 */
public interface PerformanceIndexMapper extends BaseMapper<PerformanceIndex>
{
    /**
     * 查询绩效指标配置
     * 
     * @param id 绩效指标配置主键
     * @return 绩效指标配置
     */
    public PerformanceIndex selectPerformanceIndexById(String id);

    /**
     * 查询绩效指标配置列表
     * 
     * @param performanceIndex 绩效指标配置
     * @return 绩效指标配置集合
     */
    public List<PerformanceIndex> selectPerformanceIndexList(@Param("performanceIndex")PerformanceIndex performanceIndex, @Param("fopSystemSchema") String fopSystemSchema);

    /**
     * 查询绩效指标配置列表（导出）
     *
     * @param performanceIndex 绩效指标配置
     * @return 绩效指标配置集合
     */
    public List<PerformanceIndex> selectPerformanceIndexListEx(@Param("performanceIndex")PerformanceIndex performanceIndex, @Param("fopSystemSchema") String fopSystemSchema);
    /**
     * 查询绩效指标配置列表
     *
     * @param performanceIndex 绩效指标配置
     * @return 绩效指标配置集合
     */
    public List<PerformanceIndex> selectPerformanceIndexListNo(@Param("performanceIndex")PerformanceIndex performanceIndex,@Param("fopSystemSchema") String fopSystemSchema);

    /**
     * 新增绩效指标配置
     * 
     * @param performanceIndex 绩效指标配置
     * @return 结果
     */
    public int insertPerformanceIndex(PerformanceIndex performanceIndex);

    /**
     * 修改绩效指标配置
     * 
     * @param performanceIndex 绩效指标配置
     * @return 结果
     */
    public int updatePerformanceIndex(PerformanceIndex performanceIndex);

    /**
     * 删除绩效指标配置
     * 
     * @param id 绩效指标配置主键
     * @return 结果
     */
    public int deletePerformanceIndexById(String id);

    /**
     * 批量删除绩效指标配置
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePerformanceIndexByIds(String[] ids);

    /**
     * 批量新增子表数据
     *
     * @return 结果
     */
    public int batchPerformanceIndexInfo(@Param("list") List<PerformanceIndexInfo> performanceIndexInfoList);

    int countByBillFlagAndIndexDesc(@Param("billFlag") String billFlag, @Param("indexDesc") String indexDesc);

    public int deletePerformanceIndexInfoById(String id);

    /**
     * 查询所有失效日期≤当前日期的数据
     * @param currentDate 当前日期
     * @return 符合条件的绩效指标列表
     */
    List<PerformanceIndex> selectExpiredData(@Param("currentYearMonth") String  currentYearMonth);

    /**
     * 批量更新billFlag
     * @param ids 要更新的id列表
     * @param billFlag 目标状态（3）
     * @return 影响的行数
     */
    int batchUpdateBillFlag(@Param("ids") List<String> ids, @Param("billFlag") String billFlag);

    // 新增：根据主表ID查询子表数据
    List<PerformanceIndexInfo> selectSubListByMainId(@Param("mainId") String mainId);

    /**
     * 根据指标编码列表获取有效的考核指标描述组合
     *
     * @param indexSns 指标编码列表
     * @return 考核指标描述组合列表 (格式: evaluation_type_desc-evaluation_index_desc)
     */
    List<String> selectValidEvaluationIndexCombinations(@Param("indexSns") List<String> indexSns);

}

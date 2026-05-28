package cn.wilmar.work.mapper;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import cn.wilmar.work.domain.PerformanceData;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 绩效数据Mapper接口
 * 
 * @author lujunda
 * @date 2025-07-30
 */
public interface PerformanceDataMapper extends BaseMapper<PerformanceData>
{
    /**
     * 查询绩效数据
     * 
     * @param id 绩效数据主键
     * @return 绩效数据
     */
    public PerformanceData selectPerformanceDataById(String id);

    /**
     * 查询绩效数据列表
     * 
     * @param performanceData 绩效数据
     * @return 绩效数据集合
     */
    public List<PerformanceData> selectPerformanceDataList(PerformanceData performanceData);

    /**
     * 新增绩效数据
     * 
     * @param performanceData 绩效数据
     * @return 结果
     */
    public int insertPerformanceData(PerformanceData performanceData);

    /**
     * 修改绩效数据
     * 
     * @param performanceData 绩效数据
     * @return 结果
     */
    public int updatePerformanceData(PerformanceData performanceData);

    /**
     * 删除绩效数据
     * 
     * @param id 绩效数据主键
     * @return 结果
     */
    public int deletePerformanceDataById(String id);

    /**
     * 批量删除绩效数据
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePerformanceDataByIds(String[] ids);


    /**
     * 调用存储函数计算工作日
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 工作日天数
     */
    @Select("SELECT get_working_days(#{startDate}, #{endDate})")
    public BigDecimal getWorkingDays(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    /**
     * 检查同批次数据是否存在
     *
     * @param batchPrefix 批次ID
     * @return 绩效数据列表
     */
    @Select("SELECT * FROM work_performance_data WHERE batch_id LIKE CONCAT(#{batchPrefix}, '%') AND bill_flag = '1'")
    public List<PerformanceData> selectDraftDataByBatchPrefix(@Param("batchPrefix") String batchPrefix);

    /**
     * 逻辑删除同批次草稿数据
     *
     * @param batchPrefix 批次前缀
     * @return 删除记录数
     */
    @Select("UPDATE work_performance_data SET is_deleted = '1' WHERE batch_id LIKE CONCAT(#{batchPrefix}, '%') AND bill_flag = '1' AND is_deleted = '0'")
    public Integer deleteDraftDataByBatchPrefix(@Param("batchPrefix") String batchPrefix);

    /**
     * 检查同批次已提交或已发布的数据是否存在
     *
     * @param batchPrefix 批次前缀
     * @return 绩效数据列表
     */
    @Select("SELECT * FROM work_performance_data WHERE batch_id LIKE CONCAT(#{batchPrefix}, '%') AND (bill_flag = '2' OR bill_flag = '3') AND is_deleted = '0'")
    public List<PerformanceData> selectSubmittedOrPublishedDataByBatchPrefix(@Param("batchPrefix") String batchPrefix);

}

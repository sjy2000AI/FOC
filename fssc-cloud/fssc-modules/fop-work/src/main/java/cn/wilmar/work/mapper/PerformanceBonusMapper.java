package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.PerformanceBonus;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 绩效奖金Mapper接口
 * 
 * @author lujunda
 * @date 2025-07-31
 */
public interface PerformanceBonusMapper extends BaseMapper<PerformanceBonus>
{
    /**
     * 查询绩效奖金
     * 
     * @param id 绩效奖金主键
     * @return 绩效奖金
     */
    public PerformanceBonus selectPerformanceBonusById(String id);

    /**
     * 查询绩效奖金列表
     * 
     * @param performanceBonus 绩效奖金
     * @return 绩效奖金集合
     */
    public List<PerformanceBonus> selectPerformanceBonusList(PerformanceBonus performanceBonus);

    /**
     * 新增绩效奖金
     * 
     * @param performanceBonus 绩效奖金
     * @return 结果
     */
    public int insertPerformanceBonus(PerformanceBonus performanceBonus);

    /**
     * 修改绩效奖金
     * 
     * @param performanceBonus 绩效奖金
     * @return 结果
     */
    public int updatePerformanceBonus(PerformanceBonus performanceBonus);

    /**
     * 删除绩效奖金
     * 
     * @param id 绩效奖金主键
     * @return 结果
     */
    public int deletePerformanceBonusById(String id);

    /**
     * 批量删除绩效奖金
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePerformanceBonusByIds(String[] ids);

    /**
     * 检查同批次草稿数据
     *
     * @param batchPrefix 批次前缀
     * @return 绩效奖金列表
     */
    @Select("SELECT * FROM work_performance_bonus WHERE batch_id LIKE CONCAT(#{batchPrefix}, '%') AND bill_flag = '1' AND is_deleted = '0'")
    public List<PerformanceBonus> selectDraftDataByBatchPrefix(@Param("batchPrefix") String batchPrefix);

    /**
     * 逻辑删除同批次草稿数据
     *
     * @param batchPrefix 批次前缀
     * @return 删除记录数
     */
    @Update("UPDATE work_performance_bonus SET is_deleted = '1' WHERE batch_id LIKE CONCAT(#{batchPrefix}, '%') AND bill_flag = '1' AND is_deleted = '0'")
    public Integer deleteDraftDataByBatchPrefix(@Param("batchPrefix") String batchPrefix);

    /**
     * 检查同批次已提交或已发布的数据
     *
     * @param batchPrefix 批次前缀
     * @return 绩效奖金列表
     */
    @Select("SELECT * FROM work_performance_bonus WHERE batch_id LIKE CONCAT(#{batchPrefix}, '%') AND (bill_flag = '2' OR bill_flag = '3') AND is_deleted = '0'")
    public List<PerformanceBonus> selectSubmittedOrPublishedDataByBatchPrefix(@Param("batchPrefix") String batchPrefix);

}

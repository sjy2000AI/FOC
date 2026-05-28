package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.PerformanceImproveInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 绩效改进子表-阶段考核指标Mapper接口
 * 
 * @author lujunda
 * @date 2025-11-05
 */
public interface PerformanceImproveInfoMapper extends BaseMapper<PerformanceImproveInfo>
{
    /**
     * 查询绩效改进子表-阶段考核指标
     * 
     * @param id 绩效改进子表-阶段考核指标主键
     * @return 绩效改进子表-阶段考核指标
     */
    public PerformanceImproveInfo selectPerformanceImproveInfoById(String id);

    /**
     * 查询绩效改进子表-阶段考核指标列表
     * 
     * @param performanceImproveInfo 绩效改进子表-阶段考核指标
     * @return 绩效改进子表-阶段考核指标集合
     */
    public List<PerformanceImproveInfo> selectPerformanceImproveInfoList(PerformanceImproveInfo performanceImproveInfo);

    /**
     * 新增绩效改进子表-阶段考核指标
     * 
     * @param performanceImproveInfo 绩效改进子表-阶段考核指标
     * @return 结果
     */
    public int insertPerformanceImproveInfo(PerformanceImproveInfo performanceImproveInfo);

    /**
     * 修改绩效改进子表-阶段考核指标
     * 
     * @param performanceImproveInfo 绩效改进子表-阶段考核指标
     * @return 结果
     */
    public int updatePerformanceImproveInfo(PerformanceImproveInfo performanceImproveInfo);

    /**
     * 删除绩效改进子表-阶段考核指标
     * 
     * @param id 绩效改进子表-阶段考核指标主键
     * @return 结果
     */
    public int deletePerformanceImproveInfoById(String id);

    /**
     * 批量删除绩效改进子表-阶段考核指标
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePerformanceImproveInfoByIds(String[] ids);

    /**
     * 根据改进计划单号查询子表记录
     * @param improveNumber 改进计划单号
     * @return 子表记录列表
     */
    List<PerformanceImproveInfo> selectByImproveNumber(@Param("improveNumber") String improveNumber);
}

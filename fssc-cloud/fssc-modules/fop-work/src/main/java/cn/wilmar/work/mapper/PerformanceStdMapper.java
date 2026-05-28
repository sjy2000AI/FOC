package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.PerformanceStd;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 标准单设置Mapper接口
 * 
 * @author lujunda
 * @date 2026-04-16
 */
public interface PerformanceStdMapper extends BaseMapper<PerformanceStd>
{
    /**
     * 查询标准单设置
     * 
     * @param id 标准单设置主键
     * @return 标准单设置
     */
    public PerformanceStd selectPerformanceStdById(String id);

    /**
     * 查询标准单设置列表
     * 
     * @param performanceStd 标准单设置
     * @return 标准单设置集合
     */
    public List<PerformanceStd> selectPerformanceStdList(PerformanceStd performanceStd);

    /**
     * 新增标准单设置
     * 
     * @param performanceStd 标准单设置
     * @return 结果
     */
    public int insertPerformanceStd(PerformanceStd performanceStd);

    /**
     * 修改标准单设置
     * 
     * @param performanceStd 标准单设置
     * @return 结果
     */
    public int updatePerformanceStd(PerformanceStd performanceStd);

    /**
     * 删除标准单设置
     * 
     * @param id 标准单设置主键
     * @return 结果
     */
    public int deletePerformanceStdById(String id);

    /**
     * 批量删除标准单设置
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePerformanceStdByIds(String[] ids);
}

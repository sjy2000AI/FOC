package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.PerformanceIndex;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.R;

/**
 * 绩效指标配置Service接口
 * 
 * @author shijunyi
 * @date 2025-08-11
 */
public interface IPerformanceIndexService extends IService<PerformanceIndex>
{
    /**
     * 查询
     * 
     * @param id 绩效指标配置主键
     * @return 绩效指标配置
     */
    public PerformanceIndex selectPerformanceIndexById(String id);

    /**
     * 查询列表
     * 
     * @param performanceIndex 绩效指标配置
     * @return 绩效指标配置集合
     */
    public List<PerformanceIndex> selectPerformanceIndexList(PerformanceIndex performanceIndex);

    /**
     * 查询列表（导出）
     *
     * @param performanceIndex 绩效指标配置
     * @return 绩效指标配置集合
     */
    public List<PerformanceIndex> selectPerformanceIndexListEx(PerformanceIndex performanceIndex);

    /**
     * 查询列表(未发布）
     *
     * @param performanceIndex 绩效指标配置
     * @return 绩效指标配置集合
     */
    public List<PerformanceIndex> selectPerformanceIndexListNo(PerformanceIndex performanceIndex);

    /**
     * 新增
     * 
     * @param performanceIndex 绩效指标配置
     * @return 结果
     */
    public boolean insertPerformanceIndex(PerformanceIndex performanceIndex);

    /**
     * 暂存
     *
     * @param performanceIndex 绩效指标配置
     * @return 结果
     */
    public boolean insertPerformanceIndexNow(PerformanceIndex performanceIndex);

    /**
     * 修改
     * 
     * @param performanceIndex 绩效指标配置
     * @return 结果
     */
    public boolean updatePerformanceIndex(PerformanceIndex performanceIndex);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效指标配置主键集合
     * @return 结果
     */
    public boolean deletePerformanceIndexByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 绩效指标配置主键
     * @return 结果
     */
    public boolean deletePerformanceIndexById(String id);


    /**
     * 刷新
     *
     */
    public R refreshPerformanceIndex();

    /**
     * 获取所有有效的考核指标描述列表
     *
     * @return 考核指标描述列表
     */
    public List<String> getAllEvaluationIndexDesc();

    /**
     * 获取所有有效的考核指标编码列表
     *
     * @return 考核指标编码列表
     */
    List<String> getAllEvaluationIndexId();

    /**
     * 根据指标编码列表获取有效的考核指标描述组合
     *
     * @return 考核指标描述组合列表 (格式: evaluation_type_desc-evaluation_index_desc)
     */
    public List<String> getValidEvaluationIndexCombinations(List<String> indexSns);

}

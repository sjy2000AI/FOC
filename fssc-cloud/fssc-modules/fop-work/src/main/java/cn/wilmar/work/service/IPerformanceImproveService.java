package cn.wilmar.work.service;

import java.util.List;

import cn.wilmar.work.domain.PerformanceCheckpoint;
import cn.wilmar.work.domain.PerformanceImprove;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 绩效改进Service接口
 * 
 * @author lujunda
 * @date 2025-10-29
 */
public interface IPerformanceImproveService extends IService<PerformanceImprove>
{
    /**
     * 查询
     * 
     * @param id 绩效改进主键
     * @return 绩效改进
     */
    public PerformanceImprove selectPerformanceImproveById(String id);

    /**
     * 查询列表
     * 
     * @param performanceImprove 绩效改进
     * @return 绩效改进集合
     */
    public List<PerformanceImprove> selectPerformanceImproveList(PerformanceImprove performanceImprove);

    /**
     * 新增
     * 
     * @param performanceImprove 绩效改进
     * @return 结果
     */
    public boolean insertPerformanceImprove(PerformanceImprove performanceImprove);

    /**
     * 修改
     * 
     * @param performanceImprove 绩效改进
     * @return 结果
     */
    public boolean updatePerformanceImprove(PerformanceImprove performanceImprove);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效改进主键集合
     * @return 结果
     */
    public boolean deletePerformanceImproveByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 绩效改进主键
     * @return 结果
     */
    public boolean deletePerformanceImproveById(String id);

    /**
     * 导入
     *
     */
    public String importPerformanceImprove(List<PerformanceImprove> dataList, boolean updateSupport, String operName);

    /**
     * 提交绩效改进数据
     * @param dataList 绩效改进数据列表
     * @return 处理结果
     */
    public String submitPerformanceImprove(List<PerformanceImprove> dataList);

    /**
     * 更新校验点列表
     * @param activeCheckpoints，disabledCheckpoints
     * @return void
     */
    void updateCheckpointTable(List<PerformanceCheckpoint> activeCheckpoints, List<PerformanceCheckpoint> disabledCheckpoints);

    /**
     * 综合岗提交绩效改进数据
     * @param performanceImprove 绩效改进数据列表
     * @return 处理结果
     */
    String genSubmitPerformanceImprove(PerformanceImprove performanceImprove);

    /**
     * 主任和经理的getlist OA审批绩效改进数据
     * @param performanceImprove 绩效改进数据列表
     * @return 处理结果
     */
    List<PerformanceImprove> selectDeptPerformanceImproveList(PerformanceImprove performanceImprove);

    /**
     * 刷新业绩数据
     * @param performanceImproves 绩效改进数据列表
     * @return 处理结果
     */
    void refreshAchievements(List<PerformanceImprove> performanceImproves);

    /**
     * 更新OA公共表数据
     * @param performanceImprove 绩效改进数据对象
     * @param procStatus 流程状态
     * @return 更新结果 true-成功 false-失败
     */
    boolean updateDraft(PerformanceImprove performanceImprove, String state);
}

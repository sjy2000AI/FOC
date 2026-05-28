package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.PendingPlan;
import cn.wilmar.work.domain.PendingRate;
import cn.wilmar.work.domain.PendingWorklist;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 我的工单Mapper接口
 *
 * @author shijunyi
 * @date 2023-11-28
 */
public interface PendingWorklistMapper
{

    List<PendingPlan> selectPendingPlanById(long id);

    /**
     *
     * 查询待办评分
     * @return
     */
    List<PendingRate> selectPendingRateById(Long id);

    /**
     * 查询我的工单
     *
     * @param id 我的工单主键
     * @return 我的工单
     */
    public PendingWorklist selectPendingWorklistById(Long id);

    /**
     * 查询我的工单列表
     *
     * @param pendingWorklist 我的工单
     * @return 我的工单集合
     */
    public List<PendingWorklist> selectPendingWorklistList(@Param("pendingWorklist") PendingWorklist pendingWorklist, @Param("fopSystemSchema") String fopSystemSchema);

    /**
     * 查询我的工单列表（不加数据权限）
     *
     * @param pendingWorklist 我的工单
     * @return 我的工单集合
     */
    public List<PendingWorklist> selectPendingWorklistListNormal(@Param("pendingWorklist") PendingWorklist pendingWorklist);

    /**
     * 查询我的工单工单总个数
     *
     * @param pendingWorklist 我的工单
     * @return 我的工单集合
     */
    public List<PendingWorklist> selectPendingWorklistListNew(@Param("pendingWorklist") PendingWorklist pendingWorklist);
    /**
     * 新增我的工单
     *
     * @param pendingWorklist 我的工单
     * @return 结果
     */
    public int insertPendingWorklist(PendingWorklist pendingWorklist);

    /**
     * 修改我的工单
     *
     * @param pendingWorklist 我的工单
     * @return 结果
     */
    public int updatePendingWorklist(PendingWorklist pendingWorklist);

    /**
     * 删除我的工单
     *
     * @param id 我的工单主键
     * @return 结果
     */
    public int deletePendingWorklistById(Long id);

    /**
     * 批量删除我的工单
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePendingWorklistByIds(Long[] ids);

    /**
     * 获取id
     * @param year
     * @param month
     * @return
     */
    public int getIndex(@Param("year") String year, @Param("month") String month);

    /**
     * 批量删除推进计划子
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePendingPlanByWorkIds(Long[] ids);

    /**
     * 批量新增推进计划子
     *
     * @param pendingPlanList 推进计划子列表
     * @return 结果
     */
    public int batchPendingPlan(List<PendingPlan> pendingPlanList);


    /**
     * 通过我的工单主键删除推进计划子信息
     *
     * @param id 我的工单ID
     * @return 结果
     */
    public int deletePendingPlanByWorkId(Long id);

    /**
     * 批量删除待办评分
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePendingRateByWorkIds(Long[] ids);

    /**
     * 批量新增待办评分
     *
     * @param pendingRate 待办评分
     * @return 结果
     */
    public int addPendingRate(PendingRate pendingRate);

    /**
     * 更新工单列表的上报时间
     * 先全部设置为 汇报时间=更新时间，然后单独把135状态设置为昨天
     *
     * @param
     * @return
     */
    int updateWorkListReportTimeByIds();


}

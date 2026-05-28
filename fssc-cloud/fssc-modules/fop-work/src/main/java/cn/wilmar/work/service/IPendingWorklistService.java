package cn.wilmar.work.service;

import cn.wilmar.work.domain.PendingRate;
import cn.wilmar.work.domain.PendingWorklist;

import java.util.List;

/**
 * 我的工单Service接口
 *
 * @author shijunyi
 * @date 2023-11-28
 */
public interface IPendingWorklistService
{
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
    public List<PendingWorklist> selectPendingWorklistList(PendingWorklist pendingWorklist);

    /**
     * 查询我的工单列表（不加权限）
     *
     * @param pendingWorklist 我的工单
     * @return 我的工单集合
     */
    public List<PendingWorklist> selectPendingWorklistListNormal(PendingWorklist pendingWorklist);

    /**
     * 查询我的工单待办数量
     *
     * @param pendingWorklist 我的工单
     * @return 我的工单集合
     */
    public List<PendingWorklist> selectPendingWorklistListNew(PendingWorklist pendingWorklist);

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
     * 批量删除我的工单
     *
     * @param ids 需要删除的我的工单主键集合
     * @return 结果
     */
    public int deletePendingWorklistByIds(Long[] ids);

    /**
     * 删除我的工单信息
     *
     * @param id 我的工单主键
     * @return 结果
     */
    public int deletePendingWorklistById(Long id);


    /**
     * 会议待办生成工单号
     */
    public int getIndex(String year,String month);

    /**
     * 更新上报时间
     */
    public int updatePendingWorklistByIds();

    /**
     * 查询工单评分列表
     */
    public List<PendingRate> selectPendingRateList(Long workId);

    /**
     * 新增工单评分
     */
    public int addPendingRate(Long workId, Integer score, String judge);

    /**
     * 批量删除工单评分
     */
    public int deletePendingRateList(Long[] ids);


    /**
     * 导入
     *
     */
    public String importPendingWorklist(List<PendingWorklist> dataList, boolean updateSupport, String operName);
}

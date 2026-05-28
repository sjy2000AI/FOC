package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.*;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 线下培训发布查询Mapper接口
 *
 * @author ruoyi
 * @date 2023-12-26
 */
public interface TrainOfflineIssueMapper extends BaseMapper<TrainOfflineIssue>
{
    /**
     * 查询线下培训发布查询
     *
     * @param id 线下培训发布查询主键
     * @return 线下培训发布查询
     */
    public TrainOfflineIssue selectTrainOfflineIssueById(String id);

    TrainOfflineIssue selectTrainOfflineIssueByTrainId(String id);

    /**
     * 查询线下培训发布查询列表
     *
     * @param trainOfflineIssue 线下培训发布查询
     * @return 线下培训发布查询集合
     */
    public List<TrainOfflineIssue> selectTrainOfflineIssueList(TrainOfflineIssue trainOfflineIssue);

    /**
     * 新增线下培训发布查询
     *
     * @param trainOfflineIssue 线下培训发布查询
     * @return 结果
     */
    public int insertTrainOfflineIssue(TrainOfflineIssue trainOfflineIssue);

    /**
     * 修改线下培训发布查询
     *
     * @param trainOfflineIssue 线下培训发布查询
     * @return 结果
     */
    public int updateTrainOfflineIssue(TrainOfflineIssue trainOfflineIssue);

    /**
     * 删除线下培训发布查询
     *
     * @param id 线下培训发布查询主键
     * @return 结果
     */
    public int deleteTrainOfflineIssueById(Long id);

    /**
     * 批量删除线下培训发布查询
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainOfflineIssueByIds(Long[] ids);

    void addFile(TrainOfflineIssueInfo trainOfflineIssue);

    void delFile(String id);

    List<TrainOfflineIssueInfo> getFileDatas(String id1);


    void batchInsertIssueTime(@Param("list")List<TrainOfflineIssueTime> trainSessionList);

    void batchInsertIssueUser(@Param("list")List<TrainOfflineIssueUser> userRelList);

    List<String> selectIssueTimeIdsByRealtedId(@Param("realtedId") String realtedId);

    /**
     * 根据场次ID列表删除用户关联数据（核心修正）
     */
    int deleteIssueUserByIssueTimeIds(@Param("issueTimeIds") List<String> issueTimeIds);

    int deleteIssueTimeByRealtedId(@Param("realtedId") String realtedId);

    List<TrainOfflineIssueTime> selectIssueTimeByRealtedId(@Param("realtedId") String realtedId);


    List<TrainParticipant> selectParticipantBySessionIdAndType(
            @Param("sessionId") String sessionId,
            @Param("courseLabel") String courseLabel
    );

    void batchInsertNoticeTask(@Param("list") List<TrainNoticeTask> taskList);

    List<TrainNoticeTask> selectPendingNoticeTask(@Param("remindType") String remindType,
                                                  @Param("now") Date now,
                                                  @Param("limit") int limit);

    /**
     * 按时间窗口拉取待发送任务（避免每分钟扫描大量历史数据）。
     */
    List<TrainNoticeTask> selectPendingNoticeTaskInWindow(@Param("remindType") String remindType,
                                                          @Param("startTime") Date startTime,
                                                          @Param("endTime") Date endTime,
                                                          @Param("limit") int limit);

    int updateNoticeTaskSendStatus(@Param("ids") List<String> ids,
                                   @Param("sendStatus") String sendStatus);
}

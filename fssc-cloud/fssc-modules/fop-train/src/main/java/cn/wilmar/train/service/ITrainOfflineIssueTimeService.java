package cn.wilmar.train.service;

import java.util.List;
import cn.wilmar.train.domain.TrainOfflineIssueTime;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 培训场次信息Service接口
 * 
 * @author shijunyi
 * @date 2026-03-25
 */
public interface ITrainOfflineIssueTimeService extends IService<TrainOfflineIssueTime>
{
    /**
     * 查询
     * 
     * @param id 培训场次信息主键
     * @return 培训场次信息
     */
    public TrainOfflineIssueTime selectTrainOfflineIssueTimeById(String id);

    /**
     * 查询列表
     * 
     * @param trainOfflineIssueTime 培训场次信息
     * @return 培训场次信息集合
     */
    public List<TrainOfflineIssueTime> selectTrainOfflineIssueTimeList(TrainOfflineIssueTime trainOfflineIssueTime);

    /**
     * 新增
     * 
     * @param trainOfflineIssueTime 培训场次信息
     * @return 结果
     */
    public boolean insertTrainOfflineIssueTime(TrainOfflineIssueTime trainOfflineIssueTime);

    /**
     * 修改
     * 
     * @param trainOfflineIssueTime 培训场次信息
     * @return 结果
     */
    public boolean updateTrainOfflineIssueTime(TrainOfflineIssueTime trainOfflineIssueTime);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的培训场次信息主键集合
     * @return 结果
     */
    public boolean deleteTrainOfflineIssueTimeByIds(String[] ids);


    boolean deleteTrainOfflineIssueTimeById(String id);

    void delFileLes(String id);

    void delFilePhoto(String id);

    void updateDataList();

    TrainOfflineIssueTime getTimeByRelatedId(String relatedId);
}

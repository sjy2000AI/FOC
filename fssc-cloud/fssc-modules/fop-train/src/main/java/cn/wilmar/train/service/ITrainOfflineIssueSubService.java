package cn.wilmar.train.service;

import cn.wilmar.train.domain.SendDate;
import cn.wilmar.train.domain.TrainOfflineIssueSub;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 我的培训通知Service接口
 *
 * @author shijunyi
 * @date 2024-07-15
 */
public interface ITrainOfflineIssueSubService extends IService<TrainOfflineIssueSub>
{
    /**
     * 查询
     *
     * @param id 我的培训通知主键
     * @return 我的培训通知
     */
    public TrainOfflineIssueSub selectTrainOfflineIssueSubById(String id);

    /**
     * 查询列表
     *
     * @param trainOfflineIssueSub 我的培训通知
     * @return 我的培训通知集合
     */
    public List<TrainOfflineIssueSub> selectTrainOfflineIssueSubList(TrainOfflineIssueSub trainOfflineIssueSub);

    /**
     * 新增
     *
     * @param trainOfflineIssueSub 我的培训通知
     * @return 结果
     */
    public boolean insertTrainOfflineIssueSub(TrainOfflineIssueSub trainOfflineIssueSub);

    /**
     * 修改
     *
     * @param trainOfflineIssueSub 我的培训通知
     * @return 结果
     */
    public boolean updateTrainOfflineIssueSub(TrainOfflineIssueSub trainOfflineIssueSub);

    /**
     * 批量删除
     *
     * @param ids 需要删除的我的培训通知主键集合
     * @return 结果
     */
    public boolean deleteTrainOfflineIssueSubByIds(Long[] ids);

    /**
     * 删除信息
     *
     * @param id 我的培训通知主键
     * @return 结果
     */
    public boolean deleteTrainOfflineIssueSubById(Long id);

    /**
     * 导入
     *
     */
    public String importTrainOfflineIssueSub(List<TrainOfflineIssueSub> dataList, boolean updateSupport, String operName);


    /**
     * 培训发布
     *
     */
    void sendDatas(String trainId, String lecturer, String jsonString);

    /**
     * 参与培训
     *
     */
    void sendDate(SendDate sendDate);
}

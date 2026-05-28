package cn.wilmar.train.service;

import cn.wilmar.train.domain.TrainOfflineIssueInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import cn.wilmar.train.domain.SendData;
import cn.wilmar.train.domain.TrainOfflineIssue;

import java.util.List;

/**
 * 线下培训发布查询Service接口
 *
 * @author ruoyi
 * @date 2023-12-26
 */
public interface ITrainOfflineIssueService extends IService<TrainOfflineIssue>
{
    /**
     * 查询线下培训发布查询
     *
     * @param id 线下培训发布查询主键
     * @return 线下培训发布查询
     */
    public TrainOfflineIssue selectTrainOfflineIssueById(String id);

    public TrainOfflineIssue selectTrainOfflineIssueByTrainId(String id);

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
     * 批量删除线下培训发布查询
     *
     * @param ids 需要删除的线下培训发布查询主键集合
     * @return 结果
     */
    public boolean deleteTrainOfflineIssueByIds(String[] ids);



    /**
     * 删除线下培训发布查询信息
     *
     * @param id 线下培训发布查询主键
     * @return 结果
     */
    public int deleteTrainOfflineIssueById(Long id);

    /**
     * 导入线下培训发布查询
     *
     */
    public String importTrainOfflineIssue(List<TrainOfflineIssue> dataList, boolean updateSupport, String operName);

    void sendAddr(SendData sendData);

    void addFile(List<TrainOfflineIssueInfo> issueInfos);

    void delFile(String id);

    boolean insertTrainOfflineIssueNow(TrainOfflineIssue trainOfflineIssue);

    void updateDataList();

    boolean insertTrainOfflineIssueAndNotice(TrainOfflineIssue trainOfflineIssue);
}

package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.TrainOfflineIssueSub;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 我的培训通知Mapper接口
 *
 * @author shijunyi
 * @date 2024-07-15
 */
public interface TrainOfflineIssueSubMapper extends BaseMapper<TrainOfflineIssueSub>
{
    /**
     * 查询我的培训通知
     *
     * @param id 我的培训通知主键
     * @return 我的培训通知
     */
    public TrainOfflineIssueSub selectTrainOfflineIssueSubById(String id);

    /**
     * 查询我的培训通知列表
     *
     * @param trainOfflineIssueSub 我的培训通知
     * @return 我的培训通知集合
     */
    public List<TrainOfflineIssueSub> selectTrainOfflineIssueSubList(TrainOfflineIssueSub trainOfflineIssueSub);

    /**
     * 新增我的培训通知
     *
     * @param trainOfflineIssueSub 我的培训通知
     * @return 结果
     */
    public int insertTrainOfflineIssueSub(TrainOfflineIssueSub trainOfflineIssueSub);

    /**
     * 修改我的培训通知
     *
     * @param trainOfflineIssueSub 我的培训通知
     * @return 结果
     */
    public int updateTrainOfflineIssueSub(TrainOfflineIssueSub trainOfflineIssueSub);

    /**
     * 删除我的培训通知
     *
     * @param id 我的培训通知主键
     * @return 结果
     */
    public int deleteTrainOfflineIssueSubById(Long id);

    /**
     * 批量删除我的培训通知
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainOfflineIssueSubByIds(Long[] ids);

    /**
     * 数据权限查询每个人的培训
     * @return 结果
     */
    List<TrainOfflineIssueSub> selectNoticeListByUser(TrainOfflineIssueSub trainOfflineIssueSub);
}

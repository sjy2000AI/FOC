package cn.wilmar.train.service;

import java.util.List;
import cn.wilmar.train.domain.TrainOfflineAttendUserScore;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 培训测试成绩Service接口
 * 
 * @author shijunyi
 * @date 2026-03-30
 */
public interface ITrainOfflineAttendUserScoreService extends IService<TrainOfflineAttendUserScore>
{
    /**
     * 查询
     * 
     * @param id 培训测试成绩主键
     * @return 培训测试成绩
     */
    public TrainOfflineAttendUserScore selectTrainOfflineAttendUserScoreById(Long id);

    /**
     * 查询列表
     * 
     * @param trainOfflineAttendUserScore 培训测试成绩
     * @return 培训测试成绩集合
     */
    public List<TrainOfflineAttendUserScore> selectTrainOfflineAttendUserScoreList(TrainOfflineAttendUserScore trainOfflineAttendUserScore);

    /**
     * 新增
     * 
     * @param trainOfflineAttendUserScore 培训测试成绩
     * @return 结果
     */
    public boolean insertTrainOfflineAttendUserScore(TrainOfflineAttendUserScore trainOfflineAttendUserScore);

    /**
     * 修改
     * 
     * @param trainOfflineAttendUserScore 培训测试成绩
     * @return 结果
     */
    public boolean updateTrainOfflineAttendUserScore(TrainOfflineAttendUserScore trainOfflineAttendUserScore);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的培训测试成绩主键集合
     * @return 结果
     */
    public boolean deleteTrainOfflineAttendUserScoreByIds(Long[] ids);

    /**
     * 删除信息
     * 
     * @param id 培训测试成绩主键
     * @return 结果
     */
    public boolean deleteTrainOfflineAttendUserScoreById(Long id);

    /**
     * 导入
     *
     */
    public String importTrainOfflineAttendUserScore(List<TrainOfflineAttendUserScore> dataList, boolean updateSupport, String operName, String relatedId);
}

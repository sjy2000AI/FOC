package cn.wilmar.train.mapper;

import java.util.List;
import cn.wilmar.train.domain.TrainOfflineAttendUserScore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 培训测试成绩Mapper接口
 * 
 * @author shijunyi
 * @date 2026-03-30
 */
public interface TrainOfflineAttendUserScoreMapper extends BaseMapper<TrainOfflineAttendUserScore>
{
    /**
     * 查询培训测试成绩
     * 
     * @param id 培训测试成绩主键
     * @return 培训测试成绩
     */
    public TrainOfflineAttendUserScore selectTrainOfflineAttendUserScoreById(Long id);

    /**
     * 查询培训测试成绩列表
     * 
     * @param trainOfflineAttendUserScore 培训测试成绩
     * @return 培训测试成绩集合
     */
    public List<TrainOfflineAttendUserScore> selectTrainOfflineAttendUserScoreList(TrainOfflineAttendUserScore trainOfflineAttendUserScore);

    /**
     * 新增培训测试成绩
     * 
     * @param trainOfflineAttendUserScore 培训测试成绩
     * @return 结果
     */
    public int insertTrainOfflineAttendUserScore(TrainOfflineAttendUserScore trainOfflineAttendUserScore);

    /**
     * 修改培训测试成绩
     * 
     * @param trainOfflineAttendUserScore 培训测试成绩
     * @return 结果
     */
    public int updateTrainOfflineAttendUserScore(TrainOfflineAttendUserScore trainOfflineAttendUserScore);

    /**
     * 删除培训测试成绩
     * 
     * @param id 培训测试成绩主键
     * @return 结果
     */
    public int deleteTrainOfflineAttendUserScoreById(Long id);

    /**
     * 批量删除培训测试成绩
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainOfflineAttendUserScoreByIds(Long[] ids);
}

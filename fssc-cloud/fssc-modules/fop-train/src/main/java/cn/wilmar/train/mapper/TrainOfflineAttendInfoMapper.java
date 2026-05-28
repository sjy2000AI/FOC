package cn.wilmar.train.mapper;

import java.util.List;
import cn.wilmar.train.domain.TrainOfflineAttendInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 培训评估统计信息Mapper接口
 * 
 * @author shijunyi
 * @date 2026-03-30
 */
public interface TrainOfflineAttendInfoMapper extends BaseMapper<TrainOfflineAttendInfo>
{
    /**
     * 查询培训评估统计信息
     * 
     * @param id 培训评估统计信息主键
     * @return 培训评估统计信息
     */
    public TrainOfflineAttendInfo selectTrainOfflineAttendInfoById(Long id);

    /**
     * 查询培训评估统计信息列表
     * 
     * @param trainOfflineAttendInfo 培训评估统计信息
     * @return 培训评估统计信息集合
     */
    public List<TrainOfflineAttendInfo> selectTrainOfflineAttendInfoList(TrainOfflineAttendInfo trainOfflineAttendInfo);

    /**
     * 新增培训评估统计信息
     * 
     * @param trainOfflineAttendInfo 培训评估统计信息
     * @return 结果
     */
    public int insertTrainOfflineAttendInfo(TrainOfflineAttendInfo trainOfflineAttendInfo);

    /**
     * 修改培训评估统计信息
     * 
     * @param trainOfflineAttendInfo 培训评估统计信息
     * @return 结果
     */
    public int updateTrainOfflineAttendInfo(TrainOfflineAttendInfo trainOfflineAttendInfo);

    /**
     * 删除培训评估统计信息
     * 
     * @param id 培训评估统计信息主键
     * @return 结果
     */
    public int deleteTrainOfflineAttendInfoById(Long id);

    /**
     * 批量删除培训评估统计信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainOfflineAttendInfoByIds(Long[] ids);
}

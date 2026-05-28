package cn.wilmar.train.mapper;

import java.util.List;
import java.util.Map;

import cn.wilmar.train.domain.FileInfo;
import cn.wilmar.train.domain.PhotoInfo;
import cn.wilmar.train.domain.TrainOfflineIssueTime;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 培训场次信息Mapper接口
 * 
 * @author shijunyi
 * @date 2026-03-25
 */
public interface TrainOfflineIssueTimeMapper extends BaseMapper<TrainOfflineIssueTime>
{
    /**
     * 查询培训场次信息
     * 
     * @param id 培训场次信息主键
     * @return 培训场次信息
     */
    public TrainOfflineIssueTime selectTrainOfflineIssueTimeById(String id);

    /**
     * 查询培训场次信息列表
     * 
     * @param trainOfflineIssueTime 培训场次信息
     * @return 培训场次信息集合
     */
    public List<TrainOfflineIssueTime> selectTrainOfflineIssueTimeList(TrainOfflineIssueTime trainOfflineIssueTime);

    /**
     * 新增培训场次信息
     * 
     * @param trainOfflineIssueTime 培训场次信息
     * @return 结果
     */
    public int insertTrainOfflineIssueTime(TrainOfflineIssueTime trainOfflineIssueTime);

    /**
     * 修改培训场次信息
     * 
     * @param trainOfflineIssueTime 培训场次信息
     * @return 结果
     */
    public int updateTrainOfflineIssueTime(TrainOfflineIssueTime trainOfflineIssueTime);

    /**
     * 删除培训场次信息
     * 
     * @param id 培训场次信息主键
     * @return 结果
     */
    public int deleteTrainOfflineIssueTimeById(String id);

    /**
     * 批量删除培训场次信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainOfflineIssueTimeByIds(String[] ids);

    List<Map<String, Object>> selectDeptByRelatedIds(@Param("ids")List<String> ids);

    List<FileInfo> getInfos(String id);

    List<PhotoInfo> getInfosPh(String id);

    void delFileLes(String id);

    void delFilePhoto(String id);
}

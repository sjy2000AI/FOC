package cn.wilmar.train.mapper;

import java.util.List;

import cn.wilmar.train.domain.FileInfo;
import cn.wilmar.train.domain.PhotoInfo;
import cn.wilmar.train.domain.TrainOfflineAttendUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 培训签到信息Mapper接口
 * 
 * @author shijunyi
 * @date 2026-03-30
 */
public interface TrainOfflineAttendUserMapper extends BaseMapper<TrainOfflineAttendUser>
{
    /**
     * 查询培训签到信息
     * 
     * @param id 培训签到信息主键
     * @return 培训签到信息
     */
    public TrainOfflineAttendUser selectTrainOfflineAttendUserById(Long id);

    /**
     * 查询培训签到信息列表
     * 
     * @param trainOfflineAttendUser 培训签到信息
     * @return 培训签到信息集合
     */
    public List<TrainOfflineAttendUser> selectTrainOfflineAttendUserList(TrainOfflineAttendUser trainOfflineAttendUser);

    /**
     * 新增培训签到信息
     * 
     * @param trainOfflineAttendUser 培训签到信息
     * @return 结果
     */
    public int insertTrainOfflineAttendUser(TrainOfflineAttendUser trainOfflineAttendUser);

    /**
     * 修改培训签到信息
     * 
     * @param trainOfflineAttendUser 培训签到信息
     * @return 结果
     */
    public int updateTrainOfflineAttendUser(TrainOfflineAttendUser trainOfflineAttendUser);

    /**
     * 删除培训签到信息
     * 
     * @param id 培训签到信息主键
     * @return 结果
     */
    public int deleteTrainOfflineAttendUserById(Long id);

    /**
     * 批量删除培训签到信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainOfflineAttendUserByIds(Long[] ids);

    void addFile(FileInfo fileInfo);

    void addFilePhoto(PhotoInfo photoInfo);
}

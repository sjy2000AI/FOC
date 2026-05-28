package cn.wilmar.train.service;

import java.util.List;
import cn.wilmar.train.domain.TrainOfflineAttendUser;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 培训签到信息Service接口
 * 
 * @author shijunyi
 * @date 2026-03-30
 */
public interface ITrainOfflineAttendUserService extends IService<TrainOfflineAttendUser>
{
    /**
     * 查询
     * 
     * @param id 培训签到信息主键
     * @return 培训签到信息
     */
    public TrainOfflineAttendUser selectTrainOfflineAttendUserById(Long id);

    /**
     * 查询列表
     * 
     * @param trainOfflineAttendUser 培训签到信息
     * @return 培训签到信息集合
     */
    public List<TrainOfflineAttendUser> selectTrainOfflineAttendUserList(TrainOfflineAttendUser trainOfflineAttendUser);

    /**
     * 新增
     * 
     * @param trainOfflineAttendUser 培训签到信息
     * @return 结果
     */
    public boolean insertTrainOfflineAttendUser(TrainOfflineAttendUser trainOfflineAttendUser);

    /**
     * 修改
     * 
     * @param trainOfflineAttendUser 培训签到信息
     * @return 结果
     */
    public boolean updateTrainOfflineAttendUser(TrainOfflineAttendUser trainOfflineAttendUser);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的培训签到信息主键集合
     * @return 结果
     */
    public boolean deleteTrainOfflineAttendUserByIds(Long[] ids);

    /**
     * 删除信息
     * 
     * @param id 培训签到信息主键
     * @return 结果
     */
    public boolean deleteTrainOfflineAttendUserById(Long id);

    /**
     * 导入
     *
     */
    public String importTrainOfflineAttendUser(List<TrainOfflineAttendUser> dataList, boolean updateSupport,
                                               String operName,String relatedId);
}

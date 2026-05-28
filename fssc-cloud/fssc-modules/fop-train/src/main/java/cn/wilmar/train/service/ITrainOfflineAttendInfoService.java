package cn.wilmar.train.service;

import java.util.List;
import cn.wilmar.train.domain.TrainOfflineAttendInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 培训评估统计信息Service接口
 * 
 * @author shijunyi
 * @date 2026-03-30
 */
public interface ITrainOfflineAttendInfoService extends IService<TrainOfflineAttendInfo>
{
    /**
     * 查询
     * 
     * @param id 培训评估统计信息主键
     * @return 培训评估统计信息
     */
    public TrainOfflineAttendInfo selectTrainOfflineAttendInfoById(Long id);

    /**
     * 查询列表
     * 
     * @param trainOfflineAttendInfo 培训评估统计信息
     * @return 培训评估统计信息集合
     */
    public List<TrainOfflineAttendInfo> selectTrainOfflineAttendInfoList(TrainOfflineAttendInfo trainOfflineAttendInfo);

    /**
     * 新增
     * 
     * @param trainOfflineAttendInfo 培训评估统计信息
     * @return 结果
     */
    public boolean insertTrainOfflineAttendInfo(TrainOfflineAttendInfo trainOfflineAttendInfo);

    /**
     * 修改
     * 
     * @param trainOfflineAttendInfo 培训评估统计信息
     * @return 结果
     */
    public boolean updateTrainOfflineAttendInfo(TrainOfflineAttendInfo trainOfflineAttendInfo);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的培训评估统计信息主键集合
     * @return 结果
     */
    public boolean deleteTrainOfflineAttendInfoByIds(Long[] ids);

    /**
     * 删除信息
     * 
     * @param id 培训评估统计信息主键
     * @return 结果
     */
    public boolean deleteTrainOfflineAttendInfoById(Long id);

    /**
     * 导入
     *
     */
    public String importTrainOfflineAttendInfo(List<TrainOfflineAttendInfo> dataList, boolean updateSupport, String operName,String relatedId);
}

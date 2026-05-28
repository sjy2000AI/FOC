package cn.wilmar.train.service;

import cn.wilmar.train.domain.SendDate;
import cn.wilmar.train.domain.TrainOfflineUpload;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 培训记录Service接口
 * 
 * @author shijunyi
 * @date 2024-07-25
 */
public interface ITrainOfflineUploadService extends IService<TrainOfflineUpload>
{
    /**
     * 查询
     * 
     * @param id 培训记录主键
     * @return 培训记录
     */
    public TrainOfflineUpload selectTrainOfflineUploadById(String id);

    /**
     * 查询列表
     * 
     * @param trainOfflineUpload 培训记录
     * @return 培训记录集合
     */
    public List<TrainOfflineUpload> selectTrainOfflineUploadList(TrainOfflineUpload trainOfflineUpload);

    /**
     * 新增
     * 
     * @param trainOfflineUpload 培训记录
     * @return 结果
     */
    public boolean insertTrainOfflineUpload(TrainOfflineUpload trainOfflineUpload);

    /**
     * 修改
     * 
     * @param trainOfflineUpload 培训记录
     * @return 结果
     */
    public boolean updateTrainOfflineUpload(TrainOfflineUpload trainOfflineUpload);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的培训记录主键集合
     * @return 结果
     */
    public boolean deleteTrainOfflineUploadByIds(Long[] ids);

    /**
     * 删除信息
     * 
     * @param id 培训记录主键
     * @return 结果
     */
    public boolean deleteTrainOfflineUploadById(Long id);

    /**
     * 导入
     *
     */
    public String importTrainOfflineUpload(List<TrainOfflineUpload> dataList, boolean updateSupport, String operName);

    void sendDatas(String trainId);

    void sendDate(SendDate sendDate);
}

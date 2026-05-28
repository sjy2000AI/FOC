package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.TrainOfflineUpload;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 培训记录Mapper接口
 * 
 * @author shijunyi
 * @date 2024-07-25
 */
public interface TrainOfflineUploadMapper extends BaseMapper<TrainOfflineUpload>
{
    /**
     * 查询培训记录
     * 
     * @param id 培训记录主键
     * @return 培训记录
     */
    public TrainOfflineUpload selectTrainOfflineUploadById(String id);

    /**
     * 查询培训记录列表
     * 
     * @param trainOfflineUpload 培训记录
     * @return 培训记录集合
     */
    public List<TrainOfflineUpload> selectTrainOfflineUploadList(TrainOfflineUpload trainOfflineUpload);

    /**
     * 新增培训记录
     * 
     * @param trainOfflineUpload 培训记录
     * @return 结果
     */
    public int insertTrainOfflineUpload(TrainOfflineUpload trainOfflineUpload);

    /**
     * 修改培训记录
     * 
     * @param trainOfflineUpload 培训记录
     * @return 结果
     */
    public int updateTrainOfflineUpload(TrainOfflineUpload trainOfflineUpload);

    /**
     * 删除培训记录
     * 
     * @param id 培训记录主键
     * @return 结果
     */
    public int deleteTrainOfflineUploadById(Long id);

    /**
     * 批量删除培训记录
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainOfflineUploadByIds(Long[] ids);
}

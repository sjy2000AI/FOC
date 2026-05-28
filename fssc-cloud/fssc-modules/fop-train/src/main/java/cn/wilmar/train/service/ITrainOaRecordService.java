package cn.wilmar.train.service;

import cn.wilmar.train.domain.TrainOaRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.R;

import java.util.List;

/**
 * 考勤结算Service接口
 *
 * @author shijunyi
 * @date 2024-06-28
 */
public interface ITrainOaRecordService extends IService<TrainOaRecord>
{
    /**
     * 查询
     *
     * @param id 考勤结算主键
     * @return 考勤结算
     */
    public TrainOaRecord selectTrainOaRecordById(String id);

    /**
     * 查询列表
     *
     * @param trainOaRecord 考勤结算
     * @return 考勤结算集合
     */
    public List<TrainOaRecord> selectTrainOaRecordList(TrainOaRecord trainOaRecord);

    /**
     * 新增
     *
     * @param trainOaRecord 考勤结算
     * @return 结果
     */
    public boolean insertTrainOaRecord(TrainOaRecord trainOaRecord);

    /**
     * 修改
     *
     * @param trainOaRecord 考勤结算
     * @return 结果
     */
    public boolean updateTrainOaRecord(TrainOaRecord trainOaRecord);

    /**
     * 批量删除
     *
     * @param ids 需要删除的考勤结算主键集合
     * @return 结果
     */
    public boolean deleteTrainOaRecordByIds(Long[] ids);

    /**
     * 删除信息
     *
     * @param id 考勤结算主键
     * @return 结果
     */
    public boolean deleteTrainOaRecordById(Long id);

    /**
     * 导入
     *
     */
    public String importTrainOaRecord(List<TrainOaRecord> dataList, boolean updateSupport, String operName);

    void getMonthData(String year,String month,String dateString);

    R getinterfile(String dateString);

    R getunfile(String dateString);

    String getColum(String data);
}

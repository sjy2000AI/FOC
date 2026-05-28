package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.TrainOaRecord;
import cn.wilmar.train.domain.TrainUserinfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 考勤结算Mapper接口
 *
 * @author shijunyi
 * @date 2024-06-28
 */
public interface TrainOaRecordMapper extends BaseMapper<TrainOaRecord>
{
    /**
     * 查询考勤结算
     *
     * @param id 考勤结算主键
     * @return 考勤结算
     */
    public TrainOaRecord selectTrainOaRecordById(String id);

    /**
     * 查询考勤结算列表
     *
     * @param trainOaRecord 考勤结算
     * @return 考勤结算集合
     */
    public List<TrainOaRecord> selectTrainOaRecordList(@Param("trainOaRecord") TrainOaRecord trainOaRecord, @Param("fopSystemSchema") String fopSystemSchema);

    /**
     * 新增考勤结算
     *
     * @param trainOaRecord 考勤结算
     * @return 结果
     */
    public int insertTrainOaRecord(TrainOaRecord trainOaRecord);

    /**
     * 修改考勤结算
     *
     * @param trainOaRecord 考勤结算
     * @return 结果
     */
    public int updateTrainOaRecord(TrainOaRecord trainOaRecord);

    /**
     * 删除考勤结算
     *
     * @param id 考勤结算主键
     * @return 结果
     */
    public int deleteTrainOaRecordById(Long id);

    /**
     * 批量删除考勤结算
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainOaRecordByIds(Long[] ids);

    List<TrainUserinfo> getUserList(String fopSystemSchema);

    Integer getMonthWorkDay(@Param("year")String year,@Param("month")String month);


    Map<String, String> getMonthLeaveDay(@Param("systemName") String systemName, @Param("year")String year, @Param("month")String month);


    List<Map<String,String>> getOvberTime(@Param("systemName")String systemName, @Param("year")String year,@Param("month")String month);


    Map<String, String> getappData(@Param("systemName")String systemName,@Param("year")String year, @Param("month")String month,@Param("fopSystemSchema") String fopSystemSchema);

    List<TrainOaRecord> getRecord(@Param("dateString")String dateString);

    String getColum(@Param("data")String data);

    void updateTrainOaRecordbyId(TrainOaRecord trainOaRecord);
}

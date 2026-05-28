package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.TrainOaCheck;
import cn.wilmar.train.domain.TrainOaCheckInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * 考勤记录Mapper接口
 *
 * @author shijunyi
 * @date 2024-06-20
 */
public interface TrainOaCheckMapper extends BaseMapper<TrainOaCheck>
{
    /**
     * 查询考勤记录
     *
     * @param id 考勤记录主键
     * @return 考勤记录
     */
    public TrainOaCheck selectTrainOaCheckById(String id);

    /**
     * 查询考勤记录列表
     *
     * @param trainOaCheck 考勤记录
     * @return 考勤记录集合
     */
    public List<TrainOaCheck> selectTrainOaCheckList(TrainOaCheck trainOaCheck);

    /**
     * 新增考勤记录
     *
     * @param trainOaCheck 考勤记录
     * @return 结果
     */
    public int insertTrainOaCheck(TrainOaCheck trainOaCheck);

    /**
     * 修改考勤记录
     *
     * @param trainOaCheck 考勤记录
     * @return 结果
     */
    public int updateTrainOaCheck(TrainOaCheck trainOaCheck);

    /**
     * 删除考勤记录
     *
     * @param id 考勤记录主键
     * @return 结果
     */
    public int deleteTrainOaCheckById(Long id);

    /**
     * 批量删除考勤记录
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainOaCheckByIds(Long[] ids);

    List<LinkedHashMap<String, Object>> getProc(@Param("startDate") String  startDate,
                                                @Param("endDate")String endDate,
                                                @Param("userName")String userName);


    Long getProcs(@Param("oaSystemName") String  oaSystemName,
                  @Param("nickName")String nickName,
                  @Param("oaDate")String oaDate,
                  @Param("oaTimeFlag")String oaTimeFlag,
                  @Param("id")String id);

    void addFile(TrainOaCheckInfo trainOaCheckInfo);

    void delFile(String id);

    List<TrainOaCheckInfo> getFileDatas(String id1);

    List<LinkedHashMap<String, Object>> getList(@Param("startDate") String startDate, @Param("endDate") String endDate, @Param("userName") String userName);

    List<TrainOaCheck> getCheck(@Param("startDate")String startDate,@Param("endDate") String endDate);

    void batchUpdateReportState(@Param("ids") List<String> ids, @Param("state") int state);

    void updateTrainOaCheckById(TrainOaCheck trainOaCheck);

    List<TrainOaCheck> selectMyCheckList(TrainOaCheck trainOaCheck);

    List<LinkedHashMap<String, Object>> getMyList(String startDate, String endDate);
}

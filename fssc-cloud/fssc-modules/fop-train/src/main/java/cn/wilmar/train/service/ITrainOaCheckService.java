package cn.wilmar.train.service;

import cn.wilmar.train.domain.TrainOaCheck;
import cn.wilmar.train.domain.TrainOaCheckInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.R;
import org.apache.ibatis.annotations.Param;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * 考勤记录Service接口
 *
 * @author shijunyi
 * @date 2024-06-20
 */
public interface ITrainOaCheckService extends IService<TrainOaCheck>
{
    /**
     * 查询
     *
     * @param id 考勤记录主键
     * @return 考勤记录
     */
    public TrainOaCheck selectTrainOaCheckById(String id);

    /**
     * 查询列表
     *
     * @param trainOaCheck 考勤记录
     * @return 考勤记录集合
     */
    public List<TrainOaCheck> selectTrainOaCheckList(TrainOaCheck trainOaCheck);

    /**
     * 新增
     *
     * @param trainOaCheck 考勤记录
     * @return 结果
     */
    public int insertTrainOaCheck(TrainOaCheck trainOaCheck);

    /**
     * 修改
     *
     * @param trainOaCheck 考勤记录
     * @return 结果
     */
    public int updateTrainOaCheck(TrainOaCheck trainOaCheck);

    /**
     * 批量删除
     *
     * @param ids 需要删除的考勤记录主键集合
     * @return 结果
     */
    public boolean deleteTrainOaCheckByIds(Long[] ids);

    /**
     * 删除信息
     *
     * @param id 考勤记录主键
     * @return 结果
     */
    public boolean deleteTrainOaCheckById(Long id);

    /**
     * 导入
     *
     */
    public String importTrainOaCheck(List<TrainOaCheck> dataList, boolean updateSupport, String operName);

    Long getProc(String  oaSystemName,String oaDate,String oaTimeFlag,String id,String nickName);

    void addFile(List<TrainOaCheckInfo> trainOaCheckInfos);

    void delFile(String id);

    List<LinkedHashMap<String, Object>> getList(String startDate, String endDate, String userName);

    R getinterfile(String startDate, String endDate);

    R getunfile(String startDate, String endDate);

    List<TrainOaCheck> selectMyCheckList( TrainOaCheck trainOaCheck);

    Long getMyProc(String oaSystemName, String format, String oaTimeFlag, String zid);

    List<LinkedHashMap<String, Object>> getList(String startDate, String endDate);
}

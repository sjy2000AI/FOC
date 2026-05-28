package cn.wilmar.work.mapper;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.FlawpendingInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 瑕疵分析信息Mapper接口
 * 
 * @author lujunda
 * @date 2025-05-21
 */
public interface FlawpendingInfoMapper extends BaseMapper<FlawpendingInfo>
{
    /**
     * 查询瑕疵分析信息
     * 
     * @param id 瑕疵分析信息主键
     * @return 瑕疵分析信息
     */
    public FlawpendingInfo selectFlawpendingInfoById(String id);

    /**
     * 查询瑕疵分析信息列表
     * 
     * @param flawpendingInfo 瑕疵分析信息
     * @return 瑕疵分析信息集合
     */
    public List<FlawpendingInfo> selectFlawpendingInfoList(FlawpendingInfo flawpendingInfo);

    /**
     * 新增瑕疵分析信息
     * 
     * @param flawpendingInfo 瑕疵分析信息
     * @return 结果
     */
    public int insertFlawpendingInfo(FlawpendingInfo flawpendingInfo);

    /**
     * 修改瑕疵分析信息
     * 
     * @param flawpendingInfo 瑕疵分析信息
     * @return 结果
     */
    public int updateFlawpendingInfo(FlawpendingInfo flawpendingInfo);

    /**
     * 删除瑕疵分析信息
     * 
     * @param id 瑕疵分析信息主键
     * @return 结果
     */
    public int deleteFlawpendingInfoById(String id);

    /**
     * 批量删除瑕疵分析信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFlawpendingInfoByIds(String[] ids);

    List<Map<String, Object>> getHighFrequencyFlawsTop10(        @Param("startDate") String startDate,
                                                                 @Param("endDate") String endDate);

    @Select("SELECT DISTINCT cheak_point FROM work_flawpending_info WHERE process_number = #{processNumber}")
    List<String> selectCheckPointsByProcessNumber(String processNumber);

    List<Map<String, Object>> getMyHighFrequencyFlaws(@Param("ownerId") String ownerId,@Param("startDate") String startDate,@Param("endDate") String endDate);

    /**
     * 根据瑕疵问题大类和业务类型列表查询瑕疵分析信息
     *
     * @param loopIssueMajorType 瑕疵问题大类
     * @param chart2BusinessTypes 业务类型列表
     * @return 瑕疵分析信息列表
     */
    List<FlawpendingInfo> selectFlawpendingInfoByConditions(@Param("loopIssueMajorType") String loopIssueMajorType, @Param("chart2BusinessTypes") List<String> chart2BusinessTypes,@Param("documentType") String documentType);
}

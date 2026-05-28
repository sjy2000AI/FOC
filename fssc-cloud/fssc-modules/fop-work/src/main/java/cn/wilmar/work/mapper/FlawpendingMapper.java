package cn.wilmar.work.mapper;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.Flawpending;
import cn.wilmar.work.domain.vo.FlawpendingAppealVo;
import cn.wilmar.work.domain.vo.FlawpendingVo;
import cn.wilmar.work.domain.vo.ProInfoVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 瑕疵代办Mapper接口
 * 
 * @author lujunda
 * @date 2025-05-13
 */
public interface FlawpendingMapper extends BaseMapper<Flawpending>
{
    /**
     * 查询瑕疵代办
     * 
     * @param id 瑕疵代办主键
     * @return 瑕疵代办
     */
    public Flawpending selectFlawpendingById(String id);

    /**
     * 查询瑕疵代办列表
     * 
     * @param flawpending 瑕疵代办
     * @return 瑕疵代办集合
     */
    public List<Flawpending> selectFlawpendingList(Flawpending flawpending);

    /**
     * 新增瑕疵代办
     * 
     * @param flawpending 瑕疵代办
     * @return 结果
     */
    public int insertFlawpending(Flawpending flawpending);

    /**
     * 修改瑕疵代办
     * 
     * @param flawpending 瑕疵代办
     * @return 结果
     */
    public int updateFlawpending(Flawpending flawpending);

    /**
     * 删除瑕疵代办
     * 
     * @param id 瑕疵代办主键
     * @return 结果
     */
    public int deleteFlawpendingById(String id);

    /**
     * 批量删除瑕疵代办
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFlawpendingByIds(String[] ids);

    /**
     * 获取风险等级分布图标数据
     *
     *
     * @return 结果
     */
    List<Map<String, Object>> selectRiskLevelDistribution(    @Param("documentRisk") String documentRisk,
                                                              @Param("startDate") String startDate,
                                                              @Param("endDate") String endDate);

    /**
     * 查询本月和上个月的高风险单数量
     */
    Map<String, Object> countHighRiskByApproveTime(@Param("currentMonth") String currentMonth,
                                                   @Param("lastMonth") String lastMonth);

    List<Flawpending> selectMyFlawpendingList(Flawpending flawpending);

    List<Flawpending> selectDeptFlawpendingList(Flawpending flawpending);

    Map<String, Object> callGetDocumentXCCount(@Param("userCode") String userCode);

    Map<String, Object> callGetDocumentAccidentCount(@Param("userCode") String usercode);

    List<FlawpendingVo> selectFlawpendingVoList(Flawpending flawpending);

    List<FlawpendingAppealVo> selectFlawpendingAppealVoList(Flawpending flawpending);

    List<Map<String, Object>> getMyDocumentAnalysis(@Param("ownerId") String ownerId,@Param("startDate") String startDate,@Param("endDate") String endDate);

    /**
     * 调用 MySQL 存储过程获取质量事故统计数据
     *
     * @param userCode 用户编码
     * @return 包含两个字段：@x（数量），@involved_amount（金额）
     */
    Map<String, Object> callGetMyDocAccidentCount(@Param("userCode") String userCode);

    Map<String, Object> callGetDocumentXCDays(@Param("processNumber") String processNumber);

    Map<String, Object> callGetDocumentXCNodeList(String processNumber);

    String[] getTip(@Param("documentNumber")String documentNumber,@Param("processNumber") String processNumber);

    int selectDeptFlawpendingCount(Flawpending flawpending);

}

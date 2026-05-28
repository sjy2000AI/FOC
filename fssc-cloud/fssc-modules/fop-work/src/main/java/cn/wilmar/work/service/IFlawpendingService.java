package cn.wilmar.work.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import cn.wilmar.work.domain.Flawpending;
import cn.wilmar.work.domain.vo.FlawpendingAppealVo;
import cn.wilmar.work.domain.vo.FlawpendingVo;
import cn.wilmar.work.domain.vo.ProInfoVo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.web.domain.AjaxResult;

/**
 * 瑕疵代办Service接口
 * 
 * @author lujunda
 * @date 2025-05-13
 */
public interface IFlawpendingService extends IService<Flawpending>
{
    /**
     * 查询
     * 
     * @param id 瑕疵代办主键
     * @return 瑕疵代办
     */
    public Flawpending selectFlawpendingById(String id);

    /**
     * 查询列表
     * 
     * @param flawpending 瑕疵代办
     * @return 瑕疵代办集合
     */
    public List<Flawpending> selectFlawpendingList(Flawpending flawpending);


    /**
     * 新增
     * 
     * @param flawpending 瑕疵代办
     * @return 结果
     */
    public boolean insertFlawpending(Flawpending flawpending);

    /**
     * 修改
     * 
     * @param flawpending 瑕疵代办
     * @return 结果
     */
    public boolean updateFlawpending(Flawpending flawpending);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的瑕疵代办主键集合
     * @return 结果
     */
    public boolean deleteFlawpendingByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 瑕疵代办主键
     * @return 结果
     */
    public boolean deleteFlawpendingById(String id);

    /**
     * 导入
     *
     */
    public String importFlawpending(List<Flawpending> dataList, boolean updateSupport, String operName);

    /**
     * 获取风险等级分布统计信息
     *
     * @return Map<String, Object> 包含 riskLevel / count 的结构
     */
    List<Map<String, Object>> getRiskLevelDistribution(String documentRisk, String startDate, String endDate);

    /**
     * 获取高风险单据日均统计信息（本月 vs 上月）
     *
     * @return Map<String, Object> 包含 current / lastMonth / growthRate 的结构
     */
    Map<String, Object> getHighRiskAvgDescription();

    List<Flawpending> selectMyFlawpendingList(Flawpending flawpending);


    /**
     * 主任经理提交并处理瑕疵逻辑
     *
     * @param dataList 待存储列表
     * @return void
     */
    void batchUpdate(List<Flawpending> dataList);

    /**
     * 创建流程
     * @param flawpending
     * @return
     */
    boolean startProc(Flawpending flawpending);

    /**
     * 主任经理查询待办
     * @param flawpending
     * @return
     */
    List<Flawpending> selectDeptFlawpendingList(Flawpending flawpending);

    boolean resubmit(Flawpending flawpending);
    /**
     * 按流程实例单号查询业务单号
     * @param: flowInsId
     * @return:
     */
    Optional<Flawpending> queryFlowInstanceId(String flowInstanceId);

    /**
     *
     * @param flowInstanceId
     * @return 归档改状态
     */
    boolean changeFocStatus(String flowInstanceId);

    boolean updateDraft(Flawpending flawpending, String procStatus);

    List<Flawpending> selectQuaFlawpendingList(Flawpending flawpending, String startDate, String endDate);


    Map<String, Object> getDocumentXcCount(String usercode);

    Map<String, Object> getDocumentAccidentCount(String usercode);

    List<FlawpendingVo> selectFlawpendingVoList(Flawpending flawpending);

    List<FlawpendingAppealVo> selectFlawpendingAppealVoList(Flawpending flawpending);

    AjaxResult updateAuditFlawpending(Flawpending flawpending, String currentDept);

    AjaxResult updateLeaderFlawpending(Flawpending flawpending, String identity);

    AjaxResult updateAuditFlawpendingTemp(Flawpending flawpending);

    AjaxResult updateLeaderFlawpendingTemp(Flawpending flawpending);

    List<Map<String, Object>> getMyDocumentAnalysis(String ownerId, String startDate, String endDate);

    /**
     * 获取我的瑕疵风险等级分布数据（chart1）
     *
     * @param ownerId    用户ID
     * @param startDate  开始时间
     * @param endDate    结束时间
     * @return 构建好的图表数据 Map
     */
    Map<String, Object> buildMyChart1( String ownerId, String startDate, String endDate);

    Map<String, Object> getMyQualityAccidentCount(String userCode);

    /**
     * 获取倒计时天数
     * @param processNumber 流程编号
     * @return AjaxResult 包含可用天数或错误信息
     */
    AjaxResult getLeftDays(String processNumber);

    AjaxResult getXcNodeOptions(String processNumber);

    String getJumpStatus(String num);

    ProInfoVo getNumInfo(String num);

}

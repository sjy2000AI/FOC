package cn.wilmar.work.service;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.FlawpendingInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 瑕疵分析信息Service接口
 * 
 * @author lujunda
 * @date 2025-05-21
 */
public interface IFlawpendingInfoService extends IService<FlawpendingInfo>
{
    /**
     * 查询
     * 
     * @param id 瑕疵分析信息主键
     * @return 瑕疵分析信息
     */
    public FlawpendingInfo selectFlawpendingInfoById(String id);

    /**
     * 查询列表
     * 
     * @param flawpendingInfo 瑕疵分析信息
     * @return 瑕疵分析信息集合
     */
    public List<FlawpendingInfo> selectFlawpendingInfoList(FlawpendingInfo flawpendingInfo);

    /**
     * 新增
     * 
     * @param flawpendingInfo 瑕疵分析信息
     * @return 结果
     */
    public boolean insertFlawpendingInfo(FlawpendingInfo flawpendingInfo);

    /**
     * 修改
     * 
     * @param flawpendingInfo 瑕疵分析信息
     * @return 结果
     */
    public boolean updateFlawpendingInfo(FlawpendingInfo flawpendingInfo);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的瑕疵分析信息主键集合
     * @return 结果
     */
    public boolean deleteFlawpendingInfoByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 瑕疵分析信息主键
     * @return 结果
     */
    public boolean deleteFlawpendingInfoById(String id);

    /**
     * 导入
     *
     */
    public String importFlawpendingInfo(List<FlawpendingInfo> dataList, boolean updateSupport, String operName);

    /**
     * 获取高频瑕疵列表
     *
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return 高频瑕疵列表
     */
    List<Map<String, Object>> getHighFrequencyFlawsTop10(String startDate, String endDate);

    /**
     * 获取瑕疵总数
     *
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return 瑕疵总数
     */
    long getTotalFlawsCount(String startDate, String endDate);

    /**
     * 根据流程编号查询瑕疵信息
     *
     * @param processNumber 流程编号
     * @return 瑕疵信息列表
     */
    List<FlawpendingInfo> getFlawpendingInfoByProcessNumber(String processNumber);

    /**
     * 根据流程编号获取第一条瑕疵分析信息的单据类型
     * 规则：按 create_time 升序，其次按 id 升序取第一条
     *
     * @param processNumber 流程编号
     * @return 单据类型（可能为空）
     */
    String getFirstDocumentTypeByProcessNumber(String processNumber);

    /**
     * 根据流程编号查询检查点列表
     *
     * @param processNumber 流程编号
     * @return 检查点列表
     */
    List<String> selectCheckPointsByProcessNumber(String processNumber);

    /**
     * 获取我的高频瑕疵列表
     *
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return 高频瑕疵列表
     */
    List<Map<String, Object>> getMyHighFrequencyFlaws(String ownerId, String startDate, String endDate);

    Map<String, Object> buildMyChart2(List<Map<String, Object>> data,String ownerId, String startDate, String endDate);

    /**
     * 根据瑕疵问题大类和业务类型列表查询瑕疵分析信息
     *
     * @param loopIssueMajorType 瑕疵问题大类
     * @param chart2BusinessTypes 业务类型列表
     * @return 瑕疵分析信息列表
     */
    List<FlawpendingInfo> selectFlawpendingInfo(String loopIssueMajorType, List<String> chart2BusinessTypes, String documentType);

}

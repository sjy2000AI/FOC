package cn.wilmar.work.service;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.QualitySamplingInfo;
import cn.wilmar.work.domain.vo.QualitySamplingInfoVo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 质量抽检子表Service接口
 * 
 * @author lujunda
 * @date 2026-01-05
 */
public interface IQualitySamplingInfoService extends IService<QualitySamplingInfo>
{
    /**
     * 查询
     * 
     * @param id 质量抽检子表主键
     * @return 质量抽检子表
     */
    public QualitySamplingInfo selectQualitySamplingInfoById(String id);

    /**
     * 查询列表
     * 
     * @param qualitySamplingInfo 质量抽检子表
     * @return 质量抽检子表集合
     */
    public List<QualitySamplingInfo> selectQualitySamplingInfoList(QualitySamplingInfo qualitySamplingInfo);

    /**
     * 新增
     * 
     * @param qualitySamplingInfo 质量抽检子表
     * @return 结果
     */
    public boolean insertQualitySamplingInfo(QualitySamplingInfo qualitySamplingInfo);

    /**
     * 修改
     * 
     * @param qualitySamplingInfo 质量抽检子表
     * @return 结果
     */
    public boolean updateQualitySamplingInfo(QualitySamplingInfo qualitySamplingInfo);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的质量抽检子表主键集合
     * @return 结果
     */
    public boolean deleteQualitySamplingInfoByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 质量抽检子表主键
     * @return 结果
     */
    public boolean deleteQualitySamplingInfoById(String id);

    /**
     * 导入
     *
     */
    public String importQualitySamplingInfo(List<QualitySamplingInfo> dataList, boolean updateSupport, String operName);

    List<QualitySamplingInfoVo> selectPendingQualitySamplingList(QualitySamplingInfo qualitySamplingInfo);

    /**
     * 查询当前用户质量抽检待办（子表，供分页接口使用）
     */
    List<QualitySamplingInfo> selectQuaSampInfoList(QualitySamplingInfo qualitySamplingInfo);

    /**
     * 待办子表转 VO 并关联主表字段
     */
    List<QualitySamplingInfoVo> buildPendingQualitySamplingVoList(List<QualitySamplingInfo> pendingList);

    /**
     * 暂存质量抽检草稿
     *
     * @param draftData 包含主表和子表数据的对象
     * @return 结果信息
     */
    String saveQuaSamFlawDraft(Map<String, Object> draftData);

    List<Integer> getFlawPushTimesByDocumentNumber(String documentNumber);

    List<Map<String, Object>> getDropdownData(String documentNumber);

    List<QualitySamplingInfo> selectMyQuaSamInfoList(QualitySamplingInfo query);

    Map<String, Object> calculateStatistics(List<QualitySamplingInfo> list);

    /**
     * 稽核岗提交质量抽检
     *
     * @param submitData 包含主表和子表数据的对象
     * @return 结果信息
     */
    String submitQuaSamFlaw(Map<String, Object> submitData);

    /**
     * 获取校验点列表
     *
     * @param documentNumber 单据号
     * @return List<Map<String, Object>> 校验点下拉列表
     */
    List<Map<String, Object>> getCheckpointList(String documentNumber);

    /**
     * 获取瑕疵责任节点下拉选项
     *
     * @param flawPushTimes 瑕疵推送轮次
     * @param documentNumber 单据号
     * @return List<Map<String, Object>> 节点下拉列表
     */
    List<Map<String, Object>> getFlawNodeOptions(String flawPushTimes, String documentNumber);

    /**
     * 转换字段值为友好的显示文本
     *
     * @param list 质量抽检信息列表
     */
    void convertFieldValues(List<QualitySamplingInfo> list);

    /**
     * 更新质量抽检备注
     *
     * @param qualitySamplingInfo 更新备注参数对象
     * @return boolean 更新结果
     */
    boolean updateRemark(QualitySamplingInfo qualitySamplingInfo);
}

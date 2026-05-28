package cn.wilmar.work.service;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.QualitySampling;
import cn.wilmar.work.domain.QualitySamplingInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 质量抽检管理Service接口
 * 
 * @author lujunda
 * @date 2025-12-24
 */
public interface IQualitySamplingService extends IService<QualitySampling>
{
    /**
     * 查询
     * 
     * @param id 质量抽检管理主键
     * @return 质量抽检管理
     */
    public QualitySampling selectQualitySamplingById(String id);

    /**
     * 查询列表
     * 
     * @param qualitySampling 质量抽检管理
     * @return 质量抽检管理集合
     */
    public List<QualitySampling> selectQualitySamplingList(QualitySampling qualitySampling);

    /**
     * 新增
     * 
     * @param qualitySampling 质量抽检管理
     * @return 结果
     */
    public boolean insertQualitySampling(QualitySampling qualitySampling);

    /**
     * 修改
     * 
     * @param qualitySampling 质量抽检管理
     * @return 结果
     */
    public boolean updateQualitySampling(QualitySampling qualitySampling);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的质量抽检管理主键集合
     * @return 结果
     */
    public boolean deleteQualitySamplingByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 质量抽检管理主键
     * @return 结果
     */
    public boolean deleteQualitySamplingById(String id);

    /**
     * 导入
     *
     */
    public String importQualitySampling(List<QualitySampling> dataList, boolean updateSupport, String operName);

    /**
     * 保存质量抽检草稿
     *
     * @param qualitySampling 质量抽检主表数据
     * @return QualitySampling 保存后的数据
     */
    QualitySampling saveQualitySamplingDraft(QualitySampling qualitySampling);

    /**
     * 发布质量抽检任务
     *
     * @param qualitySampling 主表数据
     * @param qualitySamplingInfoList 子表数据列表
     * @return 处理结果
     */
    String publishQualitySamplingTask(QualitySampling qualitySampling, List<QualitySamplingInfo> qualitySamplingInfoList);

    /**
     * 查询历史抽检数据列表
     *
     * @param query 查询条件
     * @return 历史抽检数据列表
     */
    List<QualitySampling> selectHistorySamplingList(QualitySampling query);

    /**
     * 计算虚拟字段：单据量、已完成抽检量、完成率
     *
     * @param qualitySampling 质量抽检对象
     */
    void calculateVirtualFields(QualitySampling qualitySampling);

    /**
     * 终止质量抽检任务
     *
     * @param taskData 包含主表和子表数据的对象
     * @return 操作结果信息
     */
    String endQualitySamplingTask(Map<String, Object> taskData);

    int overdueQualitySamplingJob();

    /**
      * 导出历史抽检数据（按子表记录拆分）
      *
      * @param qualitySampling 查询条件
      * @return 拆分后的导出数据列表
    */
    List<QualitySampling> exportHistorySamplingList(QualitySampling qualitySampling);

    /**
     * 根据抽样任务单号更新瑕疵确认状态
     *
     * @param samplingTaskNo 抽样任务单号
     * @param isXcFlag 瑕疵标记状态 (0:非瑕疵, 1:是瑕疵)
     * @return boolean 更新结果
    */
    boolean updateDefectConfirmation(String samplingTaskNo, String isXcFlag);
}

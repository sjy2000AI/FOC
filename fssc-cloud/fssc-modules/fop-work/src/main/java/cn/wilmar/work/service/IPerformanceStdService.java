package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.PerformanceStd;
import cn.wilmar.work.domain.PerformanceTarget;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 标准单设置Service接口
 * 
 * @author lujunda
 * @date 2026-04-16
 */
public interface IPerformanceStdService extends IService<PerformanceStd>
{
    /**
     * 查询
     * 
     * @param id 标准单设置主键
     * @return 标准单设置
     */
    public PerformanceStd selectPerformanceStdById(String id);

    /**
     * 查询列表
     * 
     * @param performanceStd 标准单设置
     * @return 标准单设置集合
     */
    public List<PerformanceStd> selectPerformanceStdList(PerformanceStd performanceStd);

    /**
     * 新增
     * 
     * @param performanceStd 标准单设置
     * @return 结果
     */
    public boolean insertPerformanceStd(PerformanceStd performanceStd);

    /**
     * 修改
     * 
     * @param performanceStd 标准单设置
     * @return 结果
     */
    public boolean updatePerformanceStd(PerformanceStd performanceStd);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的标准单设置主键集合
     * @return 结果
     */
    public boolean deletePerformanceStdByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 标准单设置主键
     * @return 结果
     */
    public boolean deletePerformanceStdById(String id);

    /**
     * 导入
     *
     */
    public String importPerformanceStd(List<PerformanceStd> dataList, boolean updateSupport, String operName);

    /**
     * 新增/修改时自动处理：
     * - applyBillType（支持用 ; 存多个单据类型）按单据类型拆分入库
     * - 同一单据类型 + currentNode 下生效/失效日期区间不允许冲突
     * - 新增更晚生效的记录时，自动把旧记录失效日期切到新生效日前一秒
     */
    boolean saveOrUpdateWithDateSplit(PerformanceStd performanceStd);

    /**
     * 提交标准单和绩效目标数据（发布）：
     * - 将选中标准单、绩效目标的 status 更新为 1（生效）
     * - 标准单发布时同步刷新关联绩效目标折算系数
     */
    String submitPerformanceData(List<PerformanceStd> stdList, List<PerformanceTarget> targetList);
}

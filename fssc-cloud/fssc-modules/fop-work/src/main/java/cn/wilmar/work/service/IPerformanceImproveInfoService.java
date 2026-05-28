package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.PerformanceImproveInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 绩效改进子表-阶段考核指标Service接口
 * 
 * @author lujunda
 * @date 2025-11-05
 */
public interface IPerformanceImproveInfoService extends IService<PerformanceImproveInfo>
{
    /**
     * 查询
     * 
     * @param id 绩效改进子表-阶段考核指标主键
     * @return 绩效改进子表-阶段考核指标
     */
    public PerformanceImproveInfo selectPerformanceImproveInfoById(String id);

    /**
     * 查询列表
     * 
     * @param performanceImproveInfo 绩效改进子表-阶段考核指标
     * @return 绩效改进子表-阶段考核指标集合
     */
    public List<PerformanceImproveInfo> selectPerformanceImproveInfoList(PerformanceImproveInfo performanceImproveInfo);

    /**
     * 新增
     * 
     * @param performanceImproveInfo 绩效改进子表-阶段考核指标
     * @return 结果
     */
    public boolean insertPerformanceImproveInfo(PerformanceImproveInfo performanceImproveInfo);

    /**
     * 修改
     * 
     * @param performanceImproveInfo 绩效改进子表-阶段考核指标
     * @return 结果
     */
    public boolean updatePerformanceImproveInfo(PerformanceImproveInfo performanceImproveInfo);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的绩效改进子表-阶段考核指标主键集合
     * @return 结果
     */
    public boolean deletePerformanceImproveInfoByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 绩效改进子表-阶段考核指标主键
     * @return 结果
     */
    public boolean deletePerformanceImproveInfoById(String id);

    /**
     * 导入
     *
     */
    public String importPerformanceImproveInfo(List<PerformanceImproveInfo> dataList, boolean updateSupport, String operName);
}

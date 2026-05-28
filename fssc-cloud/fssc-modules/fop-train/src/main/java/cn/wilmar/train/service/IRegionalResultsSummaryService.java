package cn.wilmar.train.service;

import java.util.List;
import cn.wilmar.train.domain.RegionalResultsSummary;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 结果区域汇总Service接口
 * 
 * @author kongjie
 * @date 2024-05-09
 */
public interface IRegionalResultsSummaryService extends IService<RegionalResultsSummary>
{
    /**
     * 查询
     * 
     * @param id 结果区域汇总主键
     * @return 结果区域汇总
     */
    public RegionalResultsSummary selectRegionalResultsSummaryById(String id);

    /**
     * 查询列表
     * 
     * @param regionalResultsSummary 结果区域汇总
     * @return 结果区域汇总集合
     */
    public List<RegionalResultsSummary> selectRegionalResultsSummaryList(RegionalResultsSummary regionalResultsSummary);

    /**
     * 新增
     * 
     * @param regionalResultsSummary 结果区域汇总
     * @return 结果
     */
    public boolean insertRegionalResultsSummary(RegionalResultsSummary regionalResultsSummary);

    /**
     * 修改
     * 
     * @param regionalResultsSummary 结果区域汇总
     * @return 结果
     */
    public boolean updateRegionalResultsSummary(RegionalResultsSummary regionalResultsSummary);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的结果区域汇总主键集合
     * @return 结果
     */
    public boolean deleteRegionalResultsSummaryByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 结果区域汇总主键
     * @return 结果
     */
    public boolean deleteRegionalResultsSummaryById(String id);

    /**
     * 导入
     *
     */
    public String importRegionalResultsSummary(List<RegionalResultsSummary> dataList, boolean updateSupport, String operName);
}

package cn.wilmar.train.service;

import java.util.List;
import cn.wilmar.train.domain.CompanyResultsSummary;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 公司结果汇总Service接口
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
public interface ICompanyResultsSummaryService extends IService<CompanyResultsSummary>
{
    /**
     * 查询
     * 
     * @param id 公司结果汇总主键
     * @return 公司结果汇总
     */
    public CompanyResultsSummary selectCompanyResultsSummaryById(String id);

    /**
     * 查询列表
     * 
     * @param companyResultsSummary 公司结果汇总
     * @return 公司结果汇总集合
     */
    public List<CompanyResultsSummary> selectCompanyResultsSummaryList(CompanyResultsSummary companyResultsSummary);

    /**
     * 新增
     * 
     * @param companyResultsSummary 公司结果汇总
     * @return 结果
     */
    public boolean insertCompanyResultsSummary(CompanyResultsSummary companyResultsSummary);

    /**
     * 修改
     * 
     * @param companyResultsSummary 公司结果汇总
     * @return 结果
     */
    public boolean updateCompanyResultsSummary(CompanyResultsSummary companyResultsSummary);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的公司结果汇总主键集合
     * @return 结果
     */
    public boolean deleteCompanyResultsSummaryByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 公司结果汇总主键
     * @return 结果
     */
    public boolean deleteCompanyResultsSummaryById(String id);

    /**
     * 导入
     *
     */
    public String importCompanyResultsSummary(List<CompanyResultsSummary> dataList, boolean updateSupport, String operName);
}

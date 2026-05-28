package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.CompanyResultsSummary;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 公司结果汇总Mapper接口
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
public interface CompanyResultsSummaryMapper extends BaseMapper<CompanyResultsSummary>
{
    /**
     * 查询公司结果汇总
     * 
     * @param id 公司结果汇总主键
     * @return 公司结果汇总
     */
//    public CompanyResultsSummary selectCompanyResultsSummaryById(String id);

    /**
     * 查询公司结果汇总列表
     * 
     * @param companyResultsSummary 公司结果汇总
     * @return 公司结果汇总集合
     */
    public List<CompanyResultsSummary> selectCompanyResultsSummaryList(CompanyResultsSummary companyResultsSummary,@Param("fopPublishSchema") String fopPublishSchema);

    /**
     * 新增公司结果汇总
     * 
     * @param companyResultsSummary 公司结果汇总
     * @return 结果
     */
    public int insertCompanyResultsSummary(@Param("item") CompanyResultsSummary companyResultsSummary,@Param("fopPublishSchema") String fopPublishSchema);

    /**
     * 修改公司结果汇总
     * 
     * @param companyResultsSummary 公司结果汇总
     * @return 结果
     */
    public int updateCompanyResultsSummary(CompanyResultsSummary companyResultsSummary);

    /**
     * 删除公司结果汇总
     * 
     * @param id 公司结果汇总主键
     * @return 结果
     */
//    public int deleteCompanyResultsSummaryById(String id);

    /**
     * 批量删除公司结果汇总
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCompanyResultsSummaryByIds(String[] ids);

    List<CompanyResultsSummary> getDataByCompany(@Param("CompanyName") String CompanyName, @Param("FiscalMonth") String FiscalMonth, @Param("fopPublishSchema")String fopPublishSchema);

     void updataData(@Param("id")String id, @Param("fopPublishSchema")String fopPublishSchema);
}

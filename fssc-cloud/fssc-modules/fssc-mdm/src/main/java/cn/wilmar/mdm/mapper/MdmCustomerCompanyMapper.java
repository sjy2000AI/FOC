package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmCustomerCompany;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_company(客户公司代码层主数据)】的数据库操作Mapper
 * @createDate 2024-01-15 13:09:26
 * @Entity com.ruoyi.system.domain.MdmCustomerCompany
 */
public interface MdmCustomerCompanyMapper extends BaseMapper<MdmCustomerCompany> {

    int saveOrUpdate(List<MdmCustomerCompany> mdmCustomerCompanies);

    List<MdmCustomerCompany> batchQueryCustBukrs(List<MdmCustomerCompany> input);
}





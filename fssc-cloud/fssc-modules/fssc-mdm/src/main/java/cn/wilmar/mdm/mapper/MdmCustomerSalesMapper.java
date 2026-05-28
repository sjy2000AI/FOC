package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmCustomerSales;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_sales(客户销售组织视图)】的数据库操作Mapper
 * @createDate 2024-01-15 16:12:25
 * @Entity com.ruoyi.system.domain.MdmCustomerSales
 */
public interface MdmCustomerSalesMapper extends BaseMapper<MdmCustomerSales> {

    int saveOrUpdate(List<MdmCustomerSales> customerSalesList);
}





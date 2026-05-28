package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmCustomerSales;
import com.ruoyi.system.mapper.MdmCustomerSalesMapper;
import com.ruoyi.system.service.IMdmCustomerSalesService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_sales(客户销售组织视图)】的数据库操作Service实现
 * @createDate 2024-01-15 16:12:25
 */
@Service
public class MdmCustomerSalesServiceImpl extends ServiceImpl<MdmCustomerSalesMapper, MdmCustomerSales>
        implements IMdmCustomerSalesService {


    @Override
    public int saveOrUpdate(List<MdmCustomerSales> customerSalesList) {
        return getBaseMapper().saveOrUpdate(customerSalesList);
    }

    @Slave
    @Override
    public List<MdmCustomerSales> selectSalesByKunnr(String kunnr) {
        if (StringUtils.isEmpty(kunnr)) {
            throw new IllegalArgumentException("客户编码不能为空");
        }

        LambdaQueryWrapper<MdmCustomerSales> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmCustomerSales::getKunnr, kunnr);
        return getBaseMapper().selectList(wrapper);
    }

    @Slave
    @Override
    public List<MdmCustomerSales> getSalesBatch(List<MdmCustomerSales> salesList) {
        return this.lambdaQuery()
                .and(w ->
                        salesList.forEach(sales ->
                                w.or().and(inner ->
                                        inner.eq(MdmCustomerSales::getKunnr, sales.getKunnr())
                                                .eq(MdmCustomerSales::getVkorg, sales.getVkorg())
                                                .eq(MdmCustomerSales::getSpart, sales.getSpart())
                                )))
                .list();
    }

}





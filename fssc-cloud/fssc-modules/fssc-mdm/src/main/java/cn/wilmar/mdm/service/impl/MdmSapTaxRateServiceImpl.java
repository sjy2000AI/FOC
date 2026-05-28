package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.mapper.MdmSapTaxRateMapper;
import cn.wilmar.mdm.service.IMdmSapTaxRateService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapTaxRate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MdmSapTaxRateServiceImpl extends ServiceImpl<MdmSapTaxRateMapper, MdmSapTaxRate> implements IMdmSapTaxRateService {
    /**
     * @see IMdmSapTaxRateService#receive(List)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean receive(List<MdmSapTaxRate> data) {
        this.lambdaUpdate()
                .remove();
        return this.saveBatch(data);
    }

    /**
     * @see IMdmSapTaxRateService#getByTaxCode(String)
     */
    @Slave
    @Override
    public MdmSapTaxRate getByTaxCode(String taxCode) {
        if (StringUtils.isEmpty(taxCode)) {
            return null;
        }
        return this.lambdaQuery()
                .eq(MdmSapTaxRate::getTaxCode, taxCode)
                .last("LIMIT 1")
                .one();
    }
}

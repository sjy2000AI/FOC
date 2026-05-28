package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormSapDataDele;
import cn.wilmar.acrc.service.IAcrcFormSapDataDeleService;
import cn.wilmar.acrc.mapper.AcrcFormSapDataDeleMapper;
import com.ruoyi.common.datasource.annotation.Slave;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_sap_data_dele(对账我司删除数据)】的数据库操作Service实现
* @createDate 2025-10-27 20:32:16
*/
@Service
public class AcrcFormSapDataDeleServiceImpl extends ServiceImpl<AcrcFormSapDataDeleMapper, AcrcFormSapDataDele>
    implements IAcrcFormSapDataDeleService {

    private final AcrcFormSapDataDeleMapper acrcFormSapDataDeleMapper;

    @Autowired
    public AcrcFormSapDataDeleServiceImpl(AcrcFormSapDataDeleMapper acrcFormSapDataDeleMapper) {
        this.acrcFormSapDataDeleMapper = acrcFormSapDataDeleMapper;
    }

    @Slave
    @Override
    public List<AcrcFormSapDataDele> getDeleSapData(String salesOrg, String cust, String bu, String batchNo) {
        return acrcFormSapDataDeleMapper.selectList(
                new LambdaQueryWrapper<AcrcFormSapDataDele>()
                        .eq(StringUtils.isNotEmpty(salesOrg), AcrcFormSapDataDele::getSalesOrg, salesOrg)
                        .eq(StringUtils.isNotEmpty(cust), AcrcFormSapDataDele::getSaleTo, cust)
                        .eq(StringUtils.isNotEmpty(bu), AcrcFormSapDataDele::getBu, bu)
                        .eq(StringUtils.isNotEmpty(batchNo), AcrcFormSapDataDele::getBatchNo, batchNo)
        );
    }
}





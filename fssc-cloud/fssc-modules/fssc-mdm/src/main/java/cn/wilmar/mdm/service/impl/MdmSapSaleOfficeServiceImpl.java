package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.api.domain.MdmSapSaleOffice;
import cn.wilmar.mdm.mapper.MdmSapSaleOfficeMapper;
import cn.wilmar.mdm.service.IMdmSapSaleOfficeService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_sap_sale_office(SAP客户销售办事处)】的数据库操作Service实现
 * @createDate 2025-08-30 15:44:23
 */
@Service
public class MdmSapSaleOfficeServiceImpl extends ServiceImpl<MdmSapSaleOfficeMapper, MdmSapSaleOffice>
        implements IMdmSapSaleOfficeService {

    @Caching(evict = {
            @CacheEvict(value = CacheConstants.SALE_OFFICE_KEY, key = "#saleOffices.![saleOffice]"),
    })
    @Override
    public boolean saveOrUpdateBatch(List<MdmSapSaleOffice> saleOffices) {
        return getBaseMapper().saveOrUpdateBatch(saleOffices);
    }

    @Slave
    @Cacheable(cacheNames = CacheConstants.SALE_OFFICE_KEY, key = "#saleOffice", unless = "#result == null || #result == ''")
    @Override
    public String getSaleOfficeTxt(String saleOffice) {
        return Optional.ofNullable(
                this.lambdaQuery()
                        .select(MdmSapSaleOffice::getSaleOfficeTxt)
                        .eq(MdmSapSaleOffice::getSaleOffice, saleOffice)
                        .eq(MdmSapSaleOffice::getDeleteFlag, CommonConstants.NORMAL)
                        .one()
        ).orElse(new MdmSapSaleOffice()).getSaleOfficeTxt();
    }

    @CacheEvict(value = CacheConstants.SALE_OFFICE_KEY, allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean fullUpdate(List<MdmSapSaleOffice> saleOffices) {
        //先删除，再插入
        remove(new LambdaUpdateWrapper<>());
        SpringUtils.getAopProxy(this).saveBatch(saleOffices);
        return true;
    }
}





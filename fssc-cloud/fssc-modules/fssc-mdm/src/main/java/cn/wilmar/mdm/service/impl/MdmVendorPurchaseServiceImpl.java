package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.domain.MdmVendorPurchase;
import cn.wilmar.mdm.mapper.MdmVendorPurchaseMapper;
import cn.wilmar.mdm.service.IMdmVendorPurchaseService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MdmVendorPurchaseServiceImpl extends ServiceImpl<MdmVendorPurchaseMapper, MdmVendorPurchase> implements IMdmVendorPurchaseService {
    /**
     * @see IMdmVendorPurchaseService#batchSaveOrUpdate(java.util.List)
     */
    @Override
    public void batchSaveOrUpdate(List<MdmVendorPurchase> mdmVendorPurchaseList) {
        this.baseMapper.batchSaveOrUpdate(mdmVendorPurchaseList);
    }
}

package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.domain.MdmVendorBank;
import cn.wilmar.mdm.mapper.MdmVendorBankMapper;
import cn.wilmar.mdm.service.IMdmVendorBankService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MdmVendorBankServiceImpl extends ServiceImpl<MdmVendorBankMapper, MdmVendorBank> implements IMdmVendorBankService {
    /**
     * @see IMdmVendorBankService#batchSaveOrUpdate(List)
     */
    @Override
    public void batchSaveOrUpdate(List<MdmVendorBank> mdmVendorBankList) {
        this.baseMapper.batchSaveOrUpdate(mdmVendorBankList);
    }
}

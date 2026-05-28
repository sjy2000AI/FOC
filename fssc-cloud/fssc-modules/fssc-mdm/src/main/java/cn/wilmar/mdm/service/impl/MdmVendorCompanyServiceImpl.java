package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.domain.MdmVendorCompany;
import cn.wilmar.mdm.mapper.MdmVendorCompanyMapper;
import cn.wilmar.mdm.service.IMdmVendorCompanyService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MdmVendorCompanyServiceImpl extends ServiceImpl<MdmVendorCompanyMapper, MdmVendorCompany> implements IMdmVendorCompanyService {
    /**
     * @see IMdmVendorCompanyService#batchSaveOrUpdate(java.util.List)
     */
    @Override
    public void batchSaveOrUpdate(List<MdmVendorCompany> mdmVendorCompanyList) {
        this.baseMapper.batchSaveOrUpdate(mdmVendorCompanyList);
    }
}

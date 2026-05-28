package cn.wilmar.mdm.service;

import cn.wilmar.mdm.domain.MdmVendorCompany;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IMdmVendorCompanyService extends IService<MdmVendorCompany> {
    /**
     * 批量保存或更新
     *
     * @param mdmVendorCompanyList 数据
     */
    void batchSaveOrUpdate(List<MdmVendorCompany> mdmVendorCompanyList);
}

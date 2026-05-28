package cn.wilmar.mdm.service;

import cn.wilmar.mdm.domain.MdmVendorBank;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IMdmVendorBankService extends IService<MdmVendorBank> {
    /**
     * 批量保存或更新
     *
     * @param mdmVendorBankList 数据
     */
    void batchSaveOrUpdate(List<MdmVendorBank> mdmVendorBankList);
}

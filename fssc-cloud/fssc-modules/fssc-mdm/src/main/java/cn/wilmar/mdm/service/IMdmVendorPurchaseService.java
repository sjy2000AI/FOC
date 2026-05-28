package cn.wilmar.mdm.service;

import cn.wilmar.mdm.domain.MdmVendorPurchase;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IMdmVendorPurchaseService extends IService<MdmVendorPurchase> {
    /**
     * 批量保存或更新
     *
     * @param mdmVendorPurchaseList 数据
     */
    void batchSaveOrUpdate(List<MdmVendorPurchase> mdmVendorPurchaseList);
}

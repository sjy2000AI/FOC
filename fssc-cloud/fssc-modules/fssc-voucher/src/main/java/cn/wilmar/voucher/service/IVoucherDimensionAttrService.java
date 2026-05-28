package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherDimensionAttr;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证维度属性Service
 */
public interface IVoucherDimensionAttrService extends IService<VoucherDimensionAttr> {
    /**
     * 查询凭证维度属性
     *
     * @param voucherDimensionAttr 查询参数
     * @return List
     */
    List<VoucherDimensionAttr> selectList(VoucherDimensionAttr voucherDimensionAttr);
}

package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherDimensionGroup;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证维度分组Service
 */
public interface IVoucherDimensionGroupService extends IService<VoucherDimensionGroup> {
    /**
     * 查询凭证维度分组
     *
     * @param voucherDimensionGroup 查询参数
     * @return List
     */
    List<VoucherDimensionGroup> selectList(VoucherDimensionGroup voucherDimensionGroup);

    /**
     * 删除凭证维度分组
     *
     * @param id 主键ID
     * @return Boolean
     */
    Boolean deleteById(Long id);

    /**
     * 校验唯一
     *
     * @param voucherDimensionGroup 查询参数
     */
    void checkUnique(VoucherDimensionGroup voucherDimensionGroup);
}

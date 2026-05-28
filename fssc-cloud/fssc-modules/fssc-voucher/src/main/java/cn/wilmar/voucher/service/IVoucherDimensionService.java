package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherDimension;
import cn.wilmar.voucher.dto.CodeName;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证维度Service
 */
public interface IVoucherDimensionService extends IService<VoucherDimension> {
    /**
     * 保存凭证维度
     *
     * @param voucherDimension 凭证维度
     * @return Boolean
     */
    Boolean add(VoucherDimension voucherDimension);

    /**
     * 查询凭证维度
     *
     * @param voucherDimension 查询参数
     * @return List
     */
    List<VoucherDimension> selectList(VoucherDimension voucherDimension);

    /**
     * 删除凭证维度
     *
     * @param groupId 分组ID
     * @return Boolean
     */
    Boolean deleteByGroupId(Long groupId);

    /**
     * 删除凭证维度
     *
     * @param id ID
     * @return Boolean
     */
    Boolean deleteById(Long id);

    /**
     * 校验唯一
     *
     * @param voucherDimension 查询参数
     */
    void checkUnique(VoucherDimension voucherDimension);

    /**
     * 查询凭证维度
     *
     * @return List
     */
    List<CodeName> getValue(String dimensionCode);

    /**
     * 查询凭证维度
     *
     * @return List
     */
    List<CodeName> getValueById(Long dimensionId);
}

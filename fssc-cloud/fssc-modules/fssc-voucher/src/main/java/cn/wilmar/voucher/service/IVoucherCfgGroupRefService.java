package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherCfgGroupRef;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证映射配置Service
 */
public interface IVoucherCfgGroupRefService extends IService<VoucherCfgGroupRef> {
    /**
     * 查询凭证映射配置
     *
     * @param voucherCfgGroupRef 查询参数
     * @return List
     */
    List<VoucherCfgGroupRef> selectList(VoucherCfgGroupRef voucherCfgGroupRef);

    /**
     * 保存凭证映射配置
     *
     * @param voucherCfgGroupRef 凭证映射配置
     * @return Boolean
     */
    Boolean add(VoucherCfgGroupRef voucherCfgGroupRef);

    /**
     * 删除凭证映射配置
     *
     * @param ids id列表
     * @return Boolean
     */
    Boolean delete(List<Long> ids);

    /**
     * 删除凭证映射配置
     *
     * @param groupId 分组ID
     * @return Boolean
     */
    Boolean deleteByGroupId(Long groupId);

    /**
     * 查询凭证映射配置
     *
     * @param id id
     * @return Boolean
     */
    VoucherCfgGroupRef selectById(Long id);
}

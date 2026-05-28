package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherCfgGroup;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证映射分组Service
 */
public interface IVoucherCfgGroupService extends IService<VoucherCfgGroup> {
    /**
     * 查询凭证映射分组
     *
     * @param voucherCfgGroup 查询参数
     * @return List
     */
    List<VoucherCfgGroup> selectList(VoucherCfgGroup voucherCfgGroup);


    /**
     * 删除凭证映射分组
     *
     * @param id id
     * @return Boolean
     */
    Boolean delete(Long id);

    /**
     * 校验唯一
     *
     * @param voucherCfgGroup 查询参数
     */
    void checkUnique(VoucherCfgGroup voucherCfgGroup);
}

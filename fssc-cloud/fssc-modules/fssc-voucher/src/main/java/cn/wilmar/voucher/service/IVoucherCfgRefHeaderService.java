package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherCfgRefHeader;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证映射配置表头字段Service
 */
public interface IVoucherCfgRefHeaderService extends IService<VoucherCfgRefHeader> {
    /**
     * 查询列表
     *
     * @param voucherCfgRefHeader 查询参数
     * @return List
     */
    List<VoucherCfgRefHeader> selectList(VoucherCfgRefHeader voucherCfgRefHeader);

    /**
     * 保存凭证映射配置表头字段
     *
     * @param voucherCfgRefHeader 凭证映射配置表头字段
     * @return Boolean
     */
    Boolean add(VoucherCfgRefHeader voucherCfgRefHeader);
}

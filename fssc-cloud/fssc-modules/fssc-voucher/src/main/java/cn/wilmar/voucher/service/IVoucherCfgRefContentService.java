package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherCfgRefContent;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证映射配置内容Service
 */
public interface IVoucherCfgRefContentService extends IService<VoucherCfgRefContent> {
    /**
     * 查询列表
     *
     * @param voucherCfgRefContent 查询参数
     * @return List
     */
    List<VoucherCfgRefContent> selectList(VoucherCfgRefContent voucherCfgRefContent);

    long countList(VoucherCfgRefContent voucherCfgRefContent);

    /**
     * 保存凭证映射配置内容
     *
     * @param voucherCfgRefContent 凭证映射配置内容
     * @return Boolean
     */
    Boolean add(VoucherCfgRefContent voucherCfgRefContent);
}

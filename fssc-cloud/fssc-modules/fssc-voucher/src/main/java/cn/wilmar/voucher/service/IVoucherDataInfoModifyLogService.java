package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherDataInfoModifyLog;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证数据信息修改日志Service
 */
public interface IVoucherDataInfoModifyLogService extends IService<VoucherDataInfoModifyLog> {
    /**
     * 根据凭证ID查询凭证数据信息修改日志
     *
     * @param voucherId 凭证ID
     * @return List
     */
    List<VoucherDataInfoModifyLog> getByVoucherId(Long voucherId);

    /**
     * 根据业务ID查询凭证数据信息修改日志
     *
     * @param businessId 业务ID
     * @return List
     */
    List<VoucherDataInfoModifyLog> getByBusinessId(String businessId);
}

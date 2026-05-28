package cn.wilmar.voucher.service.impl;

import cn.wilmar.voucher.domain.VoucherDataInfoModifyLog;
import cn.wilmar.voucher.mapper.VoucherDataInfoModifyLogMapper;
import cn.wilmar.voucher.service.IVoucherDataInfoModifyLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VoucherDataInfoModifyLogServiceImpl extends ServiceImpl<VoucherDataInfoModifyLogMapper, VoucherDataInfoModifyLog> implements IVoucherDataInfoModifyLogService {
    /**
     * @see #getByVoucherId(Long)
     */
    @Slave
    @Override
    public List<VoucherDataInfoModifyLog> getByVoucherId(Long voucherId) {
        return this.lambdaQuery()
                .eq(VoucherDataInfoModifyLog::getVoucherId, voucherId)
                .orderByDesc(VoucherDataInfoModifyLog::getCreateTime)
                .list();
    }

    /**
     * @see #getByBusinessId(String)
     */
    @Slave
    @Override
    public List<VoucherDataInfoModifyLog> getByBusinessId(String businessId) {
        return this.lambdaQuery()
                .eq(VoucherDataInfoModifyLog::getBusinessId, businessId)
                .orderByDesc(VoucherDataInfoModifyLog::getCreateTime)
                .list();
    }
}

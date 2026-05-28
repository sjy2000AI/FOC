package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.domain.StacFormBillFeeVoucher;
import cn.wilmar.acrc.mapper.StacFormBillFeeVoucherMapper;
import cn.wilmar.acrc.service.IStacFormBillFeeVoucherService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * 针对表【stac_form_bill_fee_voucher(账扣费用凭证表)】的数据库操作Service实现
 *
 * @author xinpu
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class StacFormBillFeeVoucherServiceImpl extends ServiceImpl<StacFormBillFeeVoucherMapper, StacFormBillFeeVoucher>
        implements IStacFormBillFeeVoucherService {

    private final StacFormBillFeeVoucherMapper stacFormBillFeeVoucherMapper;

    /**
     * 保存凭证列表（批量插入）
     *
     * @param voucherList 凭证列表
     * @return 是否保存成功
     */
    @Override
    public boolean saveVoucherList(List<StacFormBillFeeVoucher> voucherList) {
        if (CollUtil.isEmpty(voucherList)) {
            return true;
        }
        return this.saveBatch(voucherList);
    }

    /**
     * 根据费用明细id查询凭证列表
     *
     * @param feeItemId 费用明细id
     * @return 凭证列表
     */
    @Override
    public List<StacFormBillFeeVoucher> queryByFeeItemId(Long feeItemId) {
        if (feeItemId == null) {
            return Collections.emptyList();
        }
        return stacFormBillFeeVoucherMapper.selectByFeeItemId(feeItemId);
    }

    /**
     * 根据业务单号查询凭证列表
     *
     * @param businessId 业务单号
     * @return 凭证列表
     */
    @Override
    public List<StacFormBillFeeVoucher> queryByBusinessId(String businessId, String applyUuid) {
        if (businessId == null || businessId.isEmpty()) {
            return Collections.emptyList();
        }
        return stacFormBillFeeVoucherMapper.selectByBusinessId(businessId, applyUuid);
    }

    /**
     * 根据费用明细id列表批量查询凭证列表
     *
     * @param feeItemIds 费用明细id列表
     * @return 凭证列表
     */
    @Override
    public List<StacFormBillFeeVoucher> queryByFeeItemIds(List<Long> feeItemIds) {
        if (CollUtil.isEmpty(feeItemIds)) {
            return Collections.emptyList();
        }
        return stacFormBillFeeVoucherMapper.selectByFeeItemIds(feeItemIds);
    }

    /**
     * 判断指定业务单下指定凭证类型的所有凭证记录是否均已回写 belnr
     * 用于多批次回调幂等保护，仅当全部批次均已回写时才触发下一阶段记账
     *
     * @param businessId  业务单号
     * @param voucherType 凭证类型（StacBillFeeVoucherTypeEnum.code）
     * @return true-全部已回写；false-存在未回写记录
     */
    @Override
    public boolean isAllVouchersWrittenBack(String businessId, int voucherType) {
        long count = lambdaQuery()
                .eq(StacFormBillFeeVoucher::getBusinessId, businessId)
                .eq(StacFormBillFeeVoucher::getVoucherType, voucherType)
                .isNull(StacFormBillFeeVoucher::getBelnr)
                .count();
        return count == 0;
    }
}

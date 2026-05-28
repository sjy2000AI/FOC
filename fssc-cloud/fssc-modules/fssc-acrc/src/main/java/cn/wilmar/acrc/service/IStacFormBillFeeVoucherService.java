package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.StacFormBillFeeVoucher;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 针对表【stac_form_bill_fee_voucher(账扣费用凭证表)】的数据库操作Service
 *
 * @author xinpu
 */
public interface IStacFormBillFeeVoucherService extends IService<StacFormBillFeeVoucher> {

    /**
     * 保存凭证列表（批量插入）
     *
     * @param voucherList 凭证列表
     * @return 是否保存成功
     */
    boolean saveVoucherList(List<StacFormBillFeeVoucher> voucherList);

    /**
     * 根据费用明细id查询凭证列表
     *
     * @param feeItemId 费用明细id
     * @return 凭证列表
     */
    List<StacFormBillFeeVoucher> queryByFeeItemId(Long feeItemId);

    /**
     * 根据业务单号查询凭证列表
     *
     * @param businessId 业务单号
     * @param applyUuid 记账申请uuid
     * @return 凭证列表
     */
    List<StacFormBillFeeVoucher> queryByBusinessId(String businessId, String applyUuid);

    /**
     * 根据费用明细id列表批量查询凭证列表
     *
     * @param feeItemIds 费用明细id列表
     * @return 凭证列表
     */
    List<StacFormBillFeeVoucher> queryByFeeItemIds(List<Long> feeItemIds);

    /**
     * 判断指定业务单下指定凭证类型的所有凭证记录是否均已回写 belnr
     * 用于多批次回调幂等保护，仅当全部批次均已回写时才触发下一阶段记账
     *
     * @param businessId  业务单号
     * @param voucherType 凭证类型（StacBillFeeVoucherTypeEnum.code）
     * @return true-全部已回写；false-存在未回写记录
     */
    boolean isAllVouchersWrittenBack(String businessId, int voucherType);
}

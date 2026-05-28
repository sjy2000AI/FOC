package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.StacFormBillFeeVoucher;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 针对表【stac_form_bill_fee_voucher(账扣费用凭证表)】的数据库操作Mapper
 *
 * @author xinpu
 */
public interface StacFormBillFeeVoucherMapper extends BaseMapper<StacFormBillFeeVoucher> {

    /**
     * 根据费用明细id查询凭证列表
     *
     * @param feeItemId 费用明细id
     * @return 凭证列表
     */
    List<StacFormBillFeeVoucher> selectByFeeItemId(@Param("feeItemId") Long feeItemId);

    /**
     * 根据业务单号查询凭证列表
     *
     * @param businessId 业务单号
     * @return 凭证列表
     */
    List<StacFormBillFeeVoucher> selectByBusinessId(@Param("businessId") String businessId, @Param("applyUuid") String applyUuid);

    /**
     * 根据费用明细id列表批量查询凭证列表
     *
     * @param feeItemIds 费用明细id列表
     * @return 凭证列表
     */
    List<StacFormBillFeeVoucher> selectByFeeItemIds(@Param("feeItemIds") List<Long> feeItemIds);
}

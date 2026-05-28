package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.Fssc2ReimbInfo;
import cn.wilmar.acrc.domain.StacFormBillFeeItem;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author xinpu
* @description 针对表【stac_form_bill_fee_items(账扣费用明细表)】的数据库操作Service
* @createDate 2026-03-02 15:02:29
*/
public interface IStacFormBillFeeItemService extends IService<StacFormBillFeeItem> {
    /**
     * @Description 处理2.0报销单流程信息
     * @param fssc2ReimbInfo 2.0报销单流程信息
     * @return boolean
     */
    boolean handleBillReimburseProc(Fssc2ReimbInfo fssc2ReimbInfo);

}

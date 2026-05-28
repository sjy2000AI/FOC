package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.domain.StacFormBillFeeHead;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author xinpu
* @description 针对表【stac_form_bill_fee_head(账扣费用抬头表)】的数据库操作Service
* @createDate 2026-03-04 01:04:04
*/
public interface IStacFormBillFeeHeadService extends IService<StacFormBillFeeHead> {
    /**
     * @Description 根据业务单号查询账扣费用抬头数据
     * @param businessId 业务单号
     * @return cn.wilmar.acrc.api.domain.DiffFormBatchHead
     * @Author xinpu
     * @Date 2026-03-07 11:19
     */
    StacFormBillFeeHead searchByBusinessId(String businessId);
}

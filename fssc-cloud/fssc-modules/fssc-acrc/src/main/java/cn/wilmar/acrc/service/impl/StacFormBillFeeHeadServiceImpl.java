package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.StacFormBillFeeHead;
import cn.wilmar.acrc.service.IStacFormBillFeeHeadService;
import cn.wilmar.acrc.mapper.StacFormBillFeeHeadMapper;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

/**
* @author xinpu
* @description 针对表【stac_form_bill_fee_head(账扣费用抬头表)】的数据库操作Service实现
* @createDate 2026-03-04 01:04:04
*/
@Service
public class StacFormBillFeeHeadServiceImpl extends ServiceImpl<StacFormBillFeeHeadMapper, StacFormBillFeeHead>
    implements IStacFormBillFeeHeadService {

    @Override
    @Slave
    public StacFormBillFeeHead searchByBusinessId(String businessId) {
        return getOne(new LambdaUpdateWrapper<StacFormBillFeeHead>()
                .eq(StacFormBillFeeHead::getBusinessId, businessId)
                .last("limit 1"));
    }
}





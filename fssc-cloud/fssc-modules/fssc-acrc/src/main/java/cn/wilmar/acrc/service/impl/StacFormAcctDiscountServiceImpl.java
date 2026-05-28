package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.StacFormAcctDiscount;
import cn.wilmar.acrc.service.IStacFormAcctDiscountService;
import cn.wilmar.acrc.mapper.StacFormAcctDiscountMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【stac_form_acct_discount(卖场对账数据—回款账扣)】的数据库操作Service实现
* @createDate 2024-01-30 11:15:00
*/
@Service
public class StacFormAcctDiscountServiceImpl extends ServiceImpl<StacFormAcctDiscountMapper, StacFormAcctDiscount>
    implements IStacFormAcctDiscountService {

    @Autowired
    StacFormAcctDiscountMapper zkMapper;

    @Override
    public int updateBatch(List<StacFormAcctDiscount> list) {
        return zkMapper.updateBatch(list);
    }
}





package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.StacFormAcctDiscount;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【stac_form_acct_discount(卖场对账数据—回款账扣)】的数据库操作Mapper
* @createDate 2024-01-30 11:15:00
* @Entity cn.wilmar.acrc.domain.StacFormAcctDiscount
*/
public interface StacFormAcctDiscountMapper extends BaseMapper<StacFormAcctDiscount> {
    /**
     * @MethodName: updateBatch
     * @Description: 批量更新回款账扣
     * @Author: guof
     * @Date: 2024年2月1日08:57:35
     * @param: list
     * @return: int
     */
    int updateBatch(List<StacFormAcctDiscount> list);
}





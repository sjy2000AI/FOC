package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcMarketGrossProfit;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【acrc_market_gross_profit(数据平台营销毛利表)】的数据库操作Mapper
 * @createDate 2025-06-23 11:00:21
 * @Entity cn.wilmar.acrc.domain.AcrcMarketGrossProfit
 */
public interface AcrcMarketGrossProfitMapper extends BaseMapper<AcrcMarketGrossProfit> {

    /**
     * 批量保存
     *
     * @param acrcMarketGrossProfits 保存的列表
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2025/9/19 16:33
     */
    boolean saveBatch(List<AcrcMarketGrossProfit> acrcMarketGrossProfits);
}





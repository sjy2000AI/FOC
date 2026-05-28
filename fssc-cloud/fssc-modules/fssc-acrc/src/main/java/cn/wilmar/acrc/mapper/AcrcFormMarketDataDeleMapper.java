package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_market_data_dele(对账平台-客户数据)】的数据库操作Mapper
* @createDate 2024-09-20 14:05:37
* @Entity cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele
*/
public interface AcrcFormMarketDataDeleMapper extends BaseMapper<AcrcFormMarketDataDele> {

    /**
     * @MethodName: coverMarketDataDele
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/9/20 14:19
     * @param: list
     * @return: int
     */
    int coverMarketDataDele(List<AcrcFormMarketDataDele> list);

}





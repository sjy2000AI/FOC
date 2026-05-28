package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele;
import cn.wilmar.acrc.service.IAcrcFormMarketDataDeleService;
import cn.wilmar.acrc.mapper.AcrcFormMarketDataDeleMapper;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_market_data_dele(对账平台-客户数据)】的数据库操作Service实现
* @createDate 2024-09-20 14:05:37
*/
@Service
public class AcrcFormMarketDataDeleServiceImpl extends ServiceImpl<AcrcFormMarketDataDeleMapper, AcrcFormMarketDataDele>
    implements IAcrcFormMarketDataDeleService {

    private final AcrcFormMarketDataDeleMapper acrcFormMarketDataDeleMapper;

    @Autowired
    public AcrcFormMarketDataDeleServiceImpl(AcrcFormMarketDataDeleMapper acrcFormMarketDataDeleMapper){
        this.acrcFormMarketDataDeleMapper = acrcFormMarketDataDeleMapper;
    }

    @Override
    public int coverMarketDataDele(List<AcrcFormMarketDataDele> list) {
        return acrcFormMarketDataDeleMapper.coverMarketDataDele(list);
    }

    @Slave
    @Override
    public List<AcrcFormMarketDataDele> queryData(String batchNo, String sourceType) {
        return acrcFormMarketDataDeleMapper.selectList(
                new LambdaQueryWrapper<AcrcFormMarketDataDele>()
                        //对账批次号
                        .eq(AcrcFormMarketDataDele::getBatchNo, batchNo)
                        //数据来源：U-未匹配；MD-已匹配
                        .eq(StringUtils.isNotEmpty(sourceType), AcrcFormMarketDataDele::getSourceType, sourceType)
        );
    }

    @Override
    public List<AcrcFormMarketDataDele> queryDataFromMaster(String batchNo, String sourceType) {
        return acrcFormMarketDataDeleMapper.selectList(
                new LambdaQueryWrapper<AcrcFormMarketDataDele>()
                        //对账批次号
                        .eq(AcrcFormMarketDataDele::getBatchNo, batchNo)
                        //数据来源：U-未匹配；MD-已匹配
                        .eq(StringUtils.isNotEmpty(sourceType), AcrcFormMarketDataDele::getSourceType, sourceType)
        );
    }

    @Override
    public int deleteDataByBatchNo(String batchNo) {
        return acrcFormMarketDataDeleMapper.delete(
                new LambdaQueryWrapper<AcrcFormMarketDataDele>()
                        //对账批次号
                        .eq(AcrcFormMarketDataDele::getBatchNo, batchNo)
        );
    }
}





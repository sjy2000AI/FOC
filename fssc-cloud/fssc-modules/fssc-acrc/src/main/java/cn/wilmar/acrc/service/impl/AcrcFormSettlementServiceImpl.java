package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormSettlement;
import cn.wilmar.acrc.service.IAcrcFormSettlementService;
import cn.wilmar.acrc.mapper.AcrcFormSettlementMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_settlement(云砺财务基础数据-结算单)】的数据库操作Service实现
* @createDate 2024-08-20 22:12:04
*/
@Service
public class AcrcFormSettlementServiceImpl extends ServiceImpl<AcrcFormSettlementMapper, AcrcFormSettlement>
    implements IAcrcFormSettlementService {

    private final AcrcFormSettlementMapper acrcFormSettlementMapper;

    @Autowired
    public AcrcFormSettlementServiceImpl(AcrcFormSettlementMapper acrcFormSettlementMapper) {
        this.acrcFormSettlementMapper = acrcFormSettlementMapper;
    }

    @Override
    public int coverData(List<AcrcFormSettlement> list) {
        return acrcFormSettlementMapper.coverData(list);
    }
}





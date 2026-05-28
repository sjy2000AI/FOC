package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormReturnOrder;
import cn.wilmar.acrc.service.IAcrcFormReturnOrderService;
import cn.wilmar.acrc.mapper.AcrcFormReturnOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_return_order(云砺财务基础数据-退货单)】的数据库操作Service实现
* @createDate 2024-08-20 22:11:11
*/
@Service
public class AcrcFormReturnOrderServiceImpl extends ServiceImpl<AcrcFormReturnOrderMapper, AcrcFormReturnOrder>
    implements IAcrcFormReturnOrderService {

    private final AcrcFormReturnOrderMapper returnOrderMapper;

    @Autowired
    public AcrcFormReturnOrderServiceImpl(AcrcFormReturnOrderMapper returnOrderMapper) {
        this.returnOrderMapper = returnOrderMapper;
    }

    @Override
    public int coverData(List<AcrcFormReturnOrder> list) {
        return returnOrderMapper.coverData(list);
    }
}




